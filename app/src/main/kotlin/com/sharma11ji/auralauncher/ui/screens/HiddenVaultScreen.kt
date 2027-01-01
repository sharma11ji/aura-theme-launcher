package com.sharma11ji.auralauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharma11ji.auralauncher.model.InstalledApp
import com.sharma11ji.auralauncher.ui.LauncherUiState
import com.sharma11ji.auralauncher.ui.components.AuraCard
import com.sharma11ji.auralauncher.ui.theme.LocalAuraTokens

@Composable
fun HiddenVaultScreen(
  state: LauncherUiState,
  onLaunchApp: (InstalledApp) -> Unit,
  onUnhideApp: (InstalledApp) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalAuraTokens.current
  val requiredPin = state.preferences.vaultPin
  var unlocked by remember(requiredPin) { mutableStateOf(requiredPin.isEmpty()) }
  var enteredPin by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .background(tokens.backgroundPrimary.copy(alpha = 0.95f))
        .statusBarsPadding()
        .navigationBarsPadding(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Back",
          tint = tokens.textPrimary,
        )
      }
      Column {
        Text(
          text = "Hidden Apps Vault",
          color = tokens.textPrimary,
          fontSize = 20.sp,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "${state.hiddenApps.size} concealed applications",
          color = tokens.textSecondary,
          fontSize = 12.sp,
        )
      }
    }

    if (!unlocked) {
      Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Lock,
          contentDescription = null,
          tint = tokens.accent,
          modifier = Modifier.size(40.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = "Enter 4-Digit Vault PIN",
          color = tokens.textPrimary,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
          repeat(4) { idx ->
            val filled = idx < enteredPin.length
            Box(
              modifier =
                Modifier
                  .size(16.dp)
                  .clip(CircleShape)
                  .background(if (filled) tokens.accent else tokens.cardContainerElevated)
                  .border(1.dp, tokens.borderPrimary, CircleShape)
            )
          }
        }

        if (errorText != null) {
          Spacer(modifier = Modifier.height(10.dp))
          Text(text = errorText!!, color = tokens.danger, fontSize = 12.5.sp)
        }

        Spacer(modifier = Modifier.height(26.dp))

        val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
              row.forEach { digit ->
                PinKeyButton(
                  label = digit,
                  onClick = {
                    if (enteredPin.length < 4) {
                      val next = enteredPin + digit
                      enteredPin = next
                      errorText = null
                      if (next.length == 4) {
                        if (next == requiredPin) {
                          unlocked = true
                        } else {
                          enteredPin = ""
                          errorText = "Incorrect PIN. Try again."
                        }
                      }
                    }
                  },
                )
              }
            }
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Spacer(modifier = Modifier.size(66.dp))
            PinKeyButton(
              label = "0",
              onClick = {
                if (enteredPin.length < 4) {
                  val next = enteredPin + "0"
                  enteredPin = next
                  errorText = null
                  if (next.length == 4) {
                    if (next == requiredPin) {
                      unlocked = true
                    } else {
                      enteredPin = ""
                      errorText = "Incorrect PIN. Try again."
                    }
                  }
                }
              },
            )
            Box(
              modifier =
                Modifier
                  .size(66.dp)
                  .clip(CircleShape)
                  .background(tokens.cardContainer)
                  .clickable {
                    if (enteredPin.isNotEmpty()) {
                      enteredPin = enteredPin.dropLast(1)
                    }
                  },
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Backspace",
                tint = tokens.textPrimary,
              )
            }
          }
        }
      }
    } else if (state.hiddenApps.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "No hidden apps yet.\nLong-press any app in Drawer or Home and choose \"Hide in Vault\".",
          color = tokens.textSecondary,
          fontSize = 14.sp,
        )
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(state.hiddenApps, key = { it.packageName }) { app ->
          AuraCard(onClick = { onLaunchApp(app) }) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = app.displayLabel,
                  color = tokens.textPrimary,
                  fontSize = 15.5.sp,
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  text = app.packageName,
                  color = tokens.textSecondary,
                  fontSize = 11.5.sp,
                )
              }
              Row(
                modifier =
                  Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(tokens.cardContainerElevated)
                    .clickable { onUnhideApp(app) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Visibility,
                  contentDescription = "Unhide",
                  tint = tokens.accent,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "Unhide",
                  color = tokens.accent,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PinKeyButton(
  label: String,
  onClick: () -> Unit,
) {
  val tokens = LocalAuraTokens.current
  Box(
    modifier =
      Modifier
        .size(66.dp)
        .clip(CircleShape)
        .background(tokens.cardContainerElevated)
        .border(1.dp, tokens.borderPrimary.copy(alpha = 0.6f), CircleShape)
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      color = tokens.textPrimary,
      fontSize = 22.sp,
      fontWeight = FontWeight.Bold,
      fontFamily = tokens.monoFont,
    )
  }
}
