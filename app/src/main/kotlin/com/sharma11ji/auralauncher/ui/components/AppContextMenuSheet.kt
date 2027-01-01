package com.sharma11ji.auralauncher.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharma11ji.auralauncher.model.InstalledApp
import com.sharma11ji.auralauncher.ui.theme.LocalAuraTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContextMenuSheet(
  app: InstalledApp,
  isPinnedHome: Boolean,
  isPinnedDock: Boolean,
  isHidden: Boolean,
  onDismiss: () -> Unit,
  onTogglePinHome: () -> Unit,
  onTogglePinDock: () -> Unit,
  onToggleHidden: () -> Unit,
  onRename: (String?) -> Unit,
  onOpenAppInfo: () -> Unit,
  onUninstall: () -> Unit,
) {
  val tokens = LocalAuraTokens.current
  var showRenameDialog by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = tokens.cardContainerElevated,
    contentColor = tokens.textPrimary,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
      Text(
        text = app.displayLabel,
        color = tokens.textPrimary,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = app.packageName,
        color = tokens.textSecondary,
        fontSize = 12.sp,
      )
      Spacer(modifier = Modifier.height(14.dp))
      HorizontalDivider(color = tokens.borderPrimary.copy(alpha = 0.3f))

      ContextActionRow(
        icon = Icons.Rounded.PushPin,
        label = if (isPinnedHome) "Unpin from Home Screen" else "Pin to Home Screen",
        tint = tokens.accent,
        onClick = {
          onTogglePinHome()
          onDismiss()
        },
      )
      ContextActionRow(
        icon = Icons.Rounded.Dock,
        label = if (isPinnedDock) "Remove from Dock" else "Pin to Bottom Dock",
        tint = tokens.secondaryAccent,
        onClick = {
          onTogglePinDock()
          onDismiss()
        },
      )
      ContextActionRow(
        icon = Icons.Rounded.DriveFileRenameOutline,
        label = "Rename App Label",
        tint = tokens.textPrimary,
        onClick = { showRenameDialog = true },
      )
      ContextActionRow(
        icon = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
        label = if (isHidden) "Unhide from Vault" else "Hide in Vault",
        tint = tokens.textPrimary,
        onClick = {
          onToggleHidden()
          onDismiss()
        },
      )
      ContextActionRow(
        icon = Icons.Rounded.Info,
        label = "App Info",
        tint = tokens.textPrimary,
        onClick = {
          onOpenAppInfo()
          onDismiss()
        },
      )
      if (!app.isSystemApp) {
        ContextActionRow(
          icon = Icons.Rounded.DeleteOutline,
          label = "Uninstall App",
          tint = tokens.danger,
          onClick = {
            onUninstall()
            onDismiss()
          },
        )
      }
      Spacer(modifier = Modifier.height(16.dp))
    }
  }

  if (showRenameDialog) {
    var draft by remember(app.packageName) { mutableStateOf(app.displayLabel) }
    AlertDialog(
      onDismissRequest = { showRenameDialog = false },
      title = { Text("Rename ${app.defaultLabel}") },
      text = {
        OutlinedTextField(
          value = draft,
          onValueChange = { draft = it },
          singleLine = true,
          label = { Text("Custom label") },
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            val cleaned = draft.trim()
            onRename(if (cleaned == app.defaultLabel || cleaned.isEmpty()) null else cleaned)
            showRenameDialog = false
            onDismiss()
          }
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            onRename(null)
            showRenameDialog = false
            onDismiss()
          }
        ) {
          Text("Reset")
        }
      },
    )
  }
}

@Composable
private fun ContextActionRow(
  icon: ImageVector,
  label: String,
  tint: Color,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    Text(text = label, color = tint, fontSize = 15.sp, fontWeight = FontWeight.Medium)
  }
}
