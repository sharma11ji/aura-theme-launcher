package com.sharma11ji.auralauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharma11ji.auralauncher.model.AppCategory
import com.sharma11ji.auralauncher.model.InstalledApp
import com.sharma11ji.auralauncher.ui.LauncherUiState
import com.sharma11ji.auralauncher.ui.components.AuraAppTile
import com.sharma11ji.auralauncher.ui.components.AuraCard
import com.sharma11ji.auralauncher.ui.theme.LocalAuraTokens
import kotlinx.coroutines.launch

@Composable
fun AppDrawerSheet(
  state: LauncherUiState,
  iconLoader: suspend (String) -> ImageBitmap?,
  onLaunchApp: (InstalledApp) -> Unit,
  onLongPressApp: (InstalledApp) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onCategorySelect: (AppCategory) -> Unit,
  onWebSearch: (String) -> Unit,
  onOpenHiddenVault: () -> Unit,
  onOpenThemeStudio: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalAuraTokens.current
  val prefs = state.preferences
  val gridState = rememberLazyGridState()
  val coroutineScope = rememberCoroutineScope()

  val alphabetIndexMap =
    remember(state.drawerApps) {
      val map = mutableMapOf<Char, Int>()
      state.drawerApps.forEachIndexed { idx, app ->
        map.putIfAbsent(app.initialChar, idx)
      }
      map
    }
  val activeLetters = remember(alphabetIndexMap) { alphabetIndexMap.keys.toList() }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .background(tokens.backgroundPrimary.copy(alpha = 0.88f))
        .statusBarsPadding()
        .navigationBarsPadding()
        .imePadding(),
  ) {
    // Top bar with handle, Vault & Theme Studio shortcuts, Close
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier =
          Modifier
            .clip(tokens.pillShape)
            .background(tokens.cardContainer)
            .border(1.dp, tokens.borderPrimary.copy(alpha = 0.5f), tokens.pillShape)
            .clickable(onClick = onDismiss)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.KeyboardArrowDown,
          contentDescription = "Back to Home",
          tint = tokens.accent,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Home",
          color = tokens.textPrimary,
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
        )
      }

      Text(
        text = "ALL APPS (${state.drawerApps.size})",
        color = tokens.textSecondary,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
        fontFamily = tokens.monoFont,
      )

      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        IconButton(
          onClick = onOpenHiddenVault,
          modifier =
            Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(tokens.cardContainer),
        ) {
          Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = "Hidden Vault",
            tint = tokens.accent,
            modifier = Modifier.size(18.dp),
          )
        }
        IconButton(
          onClick = onOpenThemeStudio,
          modifier =
            Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(tokens.cardContainer),
        ) {
          Icon(
            imageVector = Icons.Rounded.Palette,
            contentDescription = "Theme Studio",
            tint = tokens.secondaryAccent,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

    // Instant Search Bar
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 6.dp)
          .clip(tokens.pillShape)
          .background(tokens.cardContainerElevated)
          .border(1.dp, tokens.borderPrimary.copy(alpha = 0.7f), tokens.pillShape)
          .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Search,
        contentDescription = null,
        tint = tokens.accent,
        modifier = Modifier.size(20.dp),
      )
      Box(modifier = Modifier.weight(1f)) {
        if (state.searchQuery.isEmpty()) {
          Text(
            text = "Search apps or web…",
            color = tokens.textSecondary,
            fontSize = 15.sp,
          )
        }
        BasicTextField(
          value = state.searchQuery,
          onValueChange = onSearchQueryChange,
          singleLine = true,
          textStyle = TextStyle(color = tokens.textPrimary, fontSize = 15.sp),
          cursorBrush = SolidColor(tokens.accent),
          modifier = Modifier.fillMaxWidth(),
        )
      }
      if (state.searchQuery.isNotEmpty()) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = "Clear search",
          tint = tokens.textSecondary,
          modifier = Modifier.size(18.dp).clickable { onSearchQueryChange("") },
        )
      }
    }

    // Category Filter Chips
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      AppCategory.entries.forEach { category ->
        val selected = state.selectedCategory == category
        Box(
          modifier =
            Modifier
              .clip(tokens.pillShape)
              .background(
                if (selected) tokens.accent.copy(alpha = 0.24f) else tokens.cardContainer
              )
              .border(
                width = 1.dp,
                color = if (selected) tokens.accent else tokens.borderPrimary.copy(alpha = 0.45f),
                shape = tokens.pillShape,
              )
              .clickable { onCategorySelect(category) }
              .padding(horizontal = 14.dp, vertical = 7.dp),
        ) {
          Text(
            text = category.displayName,
            color = if (selected) tokens.accent else tokens.textPrimary,
            fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          )
        }
      }
    }

    // Apps Grid + A-Z Fast Scroller Rail
    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      if (state.drawerApps.isEmpty()) {
        Column(
          modifier = Modifier.fillMaxSize().padding(28.dp),
          verticalArrangement = Arrangement.Center,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = "No matching apps installed",
            color = tokens.textPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
          )
          Spacer(modifier = Modifier.height(10.dp))
          if (state.searchQuery.isNotBlank()) {
            AuraCard(
              modifier = Modifier.width(240.dp),
              onClick = { onWebSearch(state.searchQuery) },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.TravelExplore,
                  contentDescription = null,
                  tint = tokens.accent,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Search \"${state.searchQuery}\" on Web",
                  color = tokens.accent,
                  fontSize = 13.5.sp,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      } else {
        Row(modifier = Modifier.fillMaxSize()) {
          LazyVerticalGrid(
            columns = GridCells.Fixed(prefs.gridColumns.coerceIn(4, 5)),
            state = gridState,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            contentPadding = PaddingValues(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(state.drawerApps, key = { it.packageName }) { app ->
              AuraAppTile(
                app = app,
                iconLoader = iconLoader,
                iconShapeStyle = prefs.iconShape,
                monochromeIcons = prefs.monochromeIcons,
                iconScale = prefs.iconScale,
                showLabel = prefs.showAppLabels,
                onClick = {
                  onLaunchApp(app)
                  onDismiss()
                },
                onLongClick = { onLongPressApp(app) },
              )
            }
          }

          // A-Z Fast Scroller Rail
          if (activeLetters.size > 3) {
            Column(
              modifier =
                Modifier
                  .fillMaxHeight()
                  .padding(end = 6.dp, top = 8.dp, bottom = 16.dp)
                  .clip(tokens.pillShape)
                  .background(tokens.cardContainer.copy(alpha = 0.7f))
                  .padding(horizontal = 4.dp, vertical = 6.dp),
              verticalArrangement = Arrangement.SpaceEvenly,
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              activeLetters.forEach { letter ->
                Text(
                  text = letter.toString(),
                  color = tokens.accent,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = tokens.monoFont,
                  modifier =
                    Modifier
                      .clickable {
                        val targetIdx = alphabetIndexMap[letter] ?: return@clickable
                        coroutineScope.launch { gridState.animateScrollToItem(targetIdx) }
                      }
                      .padding(horizontal = 4.dp, vertical = 1.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}
