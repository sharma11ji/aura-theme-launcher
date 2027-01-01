package com.sharma11ji.auralauncher.data

import android.app.Activity
import android.app.role.RoleManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import com.sharma11ji.auralauncher.model.AppCategory
import com.sharma11ji.auralauncher.model.InstalledApp
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

object AppCategorizer {
  fun categorize(packageName: String, systemCategory: Int): AppCategory {
    when (systemCategory) {
      ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
      ApplicationInfo.CATEGORY_AUDIO,
      ApplicationInfo.CATEGORY_VIDEO,
      ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.MEDIA
      ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.COMMUNICATION
      ApplicationInfo.CATEGORY_PRODUCTIVITY,
      ApplicationInfo.CATEGORY_NEWS -> return AppCategory.PRODUCTIVITY
    }

    val lower = packageName.lowercase()
    return when {
      lower.contains("whatsapp") ||
        lower.contains("telegram") ||
        lower.contains("instagram") ||
        lower.contains("facebook") ||
        lower.contains("snapchat") ||
        lower.contains("discord") ||
        lower.contains("messaging") ||
        lower.contains("mms") ||
        lower.contains("dialer") ||
        lower.contains("contacts") -> AppCategory.COMMUNICATION
      lower.contains("youtube") ||
        lower.contains("spotify") ||
        lower.contains("music") ||
        lower.contains("gallery") ||
        lower.contains("photos") ||
        lower.contains("netflix") ||
        lower.contains("camera") ||
        lower.contains("video") -> AppCategory.MEDIA
      lower.contains("docs") ||
        lower.contains("drive") ||
        lower.contains("gmail") ||
        lower == "com.google.android.gm" ||
        lower.contains("mail") ||
        lower.contains("calendar") ||
        lower.contains("notes") ||
        lower.contains("keep") ||
        lower.contains("office") ||
        lower.contains("notion") ||
        lower.contains("slack") -> AppCategory.PRODUCTIVITY
      lower.contains("game") ||
        lower.contains("play.games") ||
        lower.contains("pubg") ||
        lower.contains("freefire") ||
        lower.contains("minecraft") -> AppCategory.GAMES
      else -> AppCategory.TOOLS
    }
  }
}

class AppRepository(private val context: Context) {

  private val packageManager: PackageManager = context.packageManager
  private val iconCache = ConcurrentHashMap<String, ImageBitmap>()
  private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
  val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

  private var receiverRegistered = false
  private val packageChangeReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(ctx: Context?, intent: Intent?) {
        val pkg = intent?.data?.schemeSpecificPart
        if (pkg != null) {
          iconCache.remove(pkg)
        }
        refreshAppsSync()
      }
    }

  fun startObserving() {
    if (!receiverRegistered) {
      val filter =
        IntentFilter().apply {
          addAction(Intent.ACTION_PACKAGE_ADDED)
          addAction(Intent.ACTION_PACKAGE_REMOVED)
          addAction(Intent.ACTION_PACKAGE_CHANGED)
          addAction(Intent.ACTION_PACKAGE_REPLACED)
          addDataScheme("package")
        }
      ContextCompat.registerReceiver(
        context,
        packageChangeReceiver,
        filter,
        ContextCompat.RECEIVER_NOT_EXPORTED,
      )
      receiverRegistered = true
    }
  }

  fun stopObserving() {
    if (receiverRegistered) {
      runCatching { context.unregisterReceiver(packageChangeReceiver) }
      receiverRegistered = false
    }
  }

  suspend fun loadApps(): List<InstalledApp> =
    withContext(Dispatchers.IO) {
      val apps = queryLaunchableApps()
      _installedApps.value = apps
      apps
    }

  private fun refreshAppsSync() {
    val apps = queryLaunchableApps()
    _installedApps.value = apps
  }

  private fun queryLaunchableApps(): List<InstalledApp> {
    val mainIntent = Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
    val resolveInfos: List<ResolveInfo> =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.queryIntentActivities(
          mainIntent,
          PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong()),
        )
      } else {
        @Suppress("DEPRECATION")
        packageManager.queryIntentActivities(mainIntent, 0)
      }

    val selfPkg = context.packageName
    return resolveInfos
      .asSequence()
      .filter { it.activityInfo != null && it.activityInfo.packageName != selfPkg }
      .distinctBy { it.activityInfo.packageName }
      .map { info ->
        val pkgName = info.activityInfo.packageName
        val appInfo = info.activityInfo.applicationInfo
        val label = info.loadLabel(packageManager).toString().trim().ifEmpty { pkgName }
        val pkgInfo =
          runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
              packageManager.getPackageInfo(pkgName, PackageManager.PackageInfoFlags.of(0))
            } else {
              @Suppress("DEPRECATION")
              packageManager.getPackageInfo(pkgName, 0)
            }
          }.getOrNull()

        val sysCategory =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appInfo?.category ?: ApplicationInfo.CATEGORY_UNDEFINED
          } else {
            ApplicationInfo.CATEGORY_UNDEFINED
          }
        val isSystem =
          appInfo != null &&
            ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
              (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0)

        InstalledApp(
          packageName = pkgName,
          activityName = info.activityInfo.name,
          defaultLabel = label,
          category = AppCategorizer.categorize(pkgName, sysCategory),
          isSystemApp = isSystem,
          firstInstallTime = pkgInfo?.firstInstallTime ?: 0L,
        )
      }
      .sortedBy { it.defaultLabel.lowercase() }
      .toList()
  }

  suspend fun getAppIcon(packageName: String): ImageBitmap? =
    withContext(Dispatchers.IO) {
      iconCache[packageName]?.let { return@withContext it }
      val drawable = runCatching { packageManager.getApplicationIcon(packageName) }.getOrNull()
        ?: return@withContext null
      val bitmap = drawableToBitmap(drawable, sizePx = 144).asImageBitmap()
      iconCache[packageName] = bitmap
      bitmap
    }

  private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
      val src = drawable.bitmap
      if (src.width <= sizePx && src.height <= sizePx) {
        return src
      }
    }
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
  }

  fun launchApp(packageName: String, activityName: String? = null): Boolean {
    return runCatching {
      val intent =
        if (!activityName.isNullOrBlank()) {
          Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(packageName, activityName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
          }
        } else {
          packageManager.getLaunchIntentForPackage(packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
          }
        }
      if (intent != null) {
        context.startActivity(intent)
        true
      } else {
        false
      }
    }.getOrDefault(false)
  }

  fun openAppInfo(packageName: String) {
    runCatching {
      val intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
          data = Uri.fromParts("package", packageName, null)
          flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
      context.startActivity(intent)
    }
  }

  fun uninstallApp(packageName: String) {
    runCatching {
      val intent =
        Intent(Intent.ACTION_DELETE).apply {
          data = Uri.fromParts("package", packageName, null)
          flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
      context.startActivity(intent)
    }
  }

  fun openWebSearch(query: String) {
    runCatching {
      val intent =
        Intent(Intent.ACTION_WEB_SEARCH).apply {
          putExtra("query", query)
          flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
      context.startActivity(intent)
    }
  }

  fun openCalendarApp() {
    runCatching {
      val intent =
        Intent(Intent.ACTION_MAIN).apply {
          addCategory(Intent.CATEGORY_APP_CALENDAR)
          flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
      context.startActivity(intent)
    }
  }

  fun openClockApp() {
    runCatching {
      val intent =
        Intent("android.intent.action.SHOW_ALARMS").apply {
          flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
      context.startActivity(intent)
    }
  }

  fun isDefaultLauncher(): Boolean {
    val intent =
      Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_HOME)
      }
    val resolveInfo =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.resolveActivity(
          intent,
          PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
        )
      } else {
        @Suppress("DEPRECATION")
        packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
      }
    return resolveInfo?.activityInfo?.packageName == context.packageName
  }

  fun buildDefaultLauncherIntent(activity: Activity): Intent? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val roleManager = activity.getSystemService(RoleManager::class.java)
      if (roleManager != null &&
        roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
        !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
      ) {
        return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
      }
    }
    return Intent(Settings.ACTION_HOME_SETTINGS)
  }
}
