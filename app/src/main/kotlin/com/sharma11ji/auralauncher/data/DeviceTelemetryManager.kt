package com.sharma11ji.auralauncher.data

import android.app.ActivityManager
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.sharma11ji.auralauncher.model.DeviceTelemetry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class DeviceTelemetryManager(
  private val context: Context,
  private val appRepository: AppRepository,
) {
  private val _telemetry = MutableStateFlow(DeviceTelemetry())
  val telemetry: StateFlow<DeviceTelemetry> = _telemetry.asStateFlow()

  private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
  private var torchCameraId: String? = null
  private var isObserving = false

  private val batteryReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(ctx: Context?, intent: Intent?) {
        if (intent == null) return
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val percent =
          if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 85
        val charging =
          status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        _telemetry.update { it.copy(batteryPercent = percent, isCharging = charging) }
      }
    }

  private val torchCallback =
    object : CameraManager.TorchCallback() {
      override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
        if (cameraId == torchCameraId) {
          _telemetry.update { it.copy(isTorchOn = enabled) }
        }
      }
    }

  fun start() {
    if (!isObserving) {
      val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
      val sticky =
        ContextCompat.registerReceiver(
          context,
          batteryReceiver,
          filter,
          ContextCompat.RECEIVER_NOT_EXPORTED,
        )
      if (sticky != null) {
        batteryReceiver.onReceive(context, sticky)
      }
      torchCameraId = findFlashCameraId()
      runCatching { cameraManager?.registerTorchCallback(torchCallback, null) }
      isObserving = true
    }
    refreshSnapshot()
  }

  fun stop() {
    if (isObserving) {
      runCatching { context.unregisterReceiver(batteryReceiver) }
      runCatching { cameraManager?.unregisterTorchCallback(torchCallback) }
      isObserving = false
    }
  }

  fun refreshSnapshot() {
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val memInfo = ActivityManager.MemoryInfo()
    activityManager?.getMemoryInfo(memInfo)

    val ramTotal = memInfo.totalMem.coerceAtLeast(1L)
    val ramAvailMb = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(0L)
    val ramUsedPct =
      (((ramTotal - memInfo.availMem).toDouble() / ramTotal.toDouble()) * 100.0)
        .toInt()
        .coerceIn(0, 100)

    val statFs = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
    val totalGb =
      statFs?.let { ((it.blockCountLong * it.blockSizeLong) / (1024L * 1024L * 1024L)).toInt() }
        ?: 128
    val freeGb =
      statFs?.let { ((it.availableBlocksLong * it.blockSizeLong) / (1024L * 1024L * 1024L)).toInt() }
        ?: 64

    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    val wifiActive =
      runCatching {
        val network = cm?.activeNetwork
        val caps = cm?.getNetworkCapabilities(network)
        caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
      }.getOrDefault(false)

    val btEnabled =
      runCatching {
        val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        bm?.adapter?.isEnabled == true
      }.getOrDefault(false)

    _telemetry.update {
      it.copy(
        ramUsedPercent = ramUsedPct,
        ramAvailableMb = ramAvailMb,
        storageFreeGb = freeGb,
        storageTotalGb = totalGb.coerceAtLeast(1),
        isWifiConnected = wifiActive,
        isBluetoothEnabled = btEnabled,
        isDefaultLauncher = appRepository.isDefaultLauncher(),
      )
    }
  }

  fun toggleTorch(): Boolean {
    val camId = torchCameraId ?: findFlashCameraId()?.also { torchCameraId = it } ?: return false
    val nextState = !_telemetry.value.isTorchOn
    return runCatching {
      cameraManager?.setTorchMode(camId, nextState)
      _telemetry.update { it.copy(isTorchOn = nextState) }
      true
    }.getOrDefault(false)
  }

  fun openWifiPanel() {
    runCatching {
      val intent =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        } else {
          Intent(Settings.ACTION_WIFI_SETTINGS)
        }.apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
      context.startActivity(intent)
    }
  }

  fun openBluetoothSettings() {
    runCatching {
      context.startActivity(
        Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
      )
    }
  }

  fun openSystemSettings() {
    runCatching {
      context.startActivity(
        Intent(Settings.ACTION_SETTINGS).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
      )
    }
  }

  fun openWallpaperPicker() {
    runCatching {
      val intent =
        Intent(Intent.ACTION_SET_WALLPAPER).apply {
          flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
      context.startActivity(Intent.createChooser(intent, "Choose Wallpaper").apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
      })
    }
  }

  private fun findFlashCameraId(): String? {
    val cm = cameraManager ?: return null
    return runCatching {
      cm.cameraIdList.firstOrNull { id ->
        val chars = cm.getCameraCharacteristics(id)
        chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
      }
    }.getOrNull()
  }
}
