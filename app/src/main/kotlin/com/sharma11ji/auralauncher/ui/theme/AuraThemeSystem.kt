package com.sharma11ji.auralauncher.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sharma11ji.auralauncher.model.AccentPreset
import com.sharma11ji.auralauncher.model.BackdropMode
import com.sharma11ji.auralauncher.model.IconShapeStyle
import com.sharma11ji.auralauncher.model.LauncherThemeStyle
import com.sharma11ji.auralauncher.model.SurfacePolarity

@Immutable
data class AuraTokens(
  val themeStyle: LauncherThemeStyle,
  val isDark: Boolean,
  val backdropMode: BackdropMode,
  val backgroundPrimary: Color,
  val backgroundSecondary: Color,
  val cardContainer: Color,
  val cardContainerElevated: Color,
  val dockContainer: Color,
  val borderPrimary: Color,
  val borderSecondary: Color,
  val accent: Color,
  val secondaryAccent: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val danger: Color,
  val cardShape: Shape,
  val pillShape: Shape,
  val dockShape: Shape,
  val cardBorderWidth: Dp,
  val displayFont: FontFamily,
  val monoFont: FontFamily,
) {
  val cardBorderBrush: Brush
    get() = Brush.linearGradient(listOf(borderPrimary, borderSecondary))
}

val LocalAuraTokens = staticCompositionLocalOf<AuraTokens> {
  error("AuraTokens not provided")
}

fun iconShapeFor(style: IconShapeStyle): Shape =
  when (style) {
    IconShapeStyle.SQUIRCLE -> RoundedCornerShape(percent = 28)
    IconShapeStyle.CIRCLE -> CircleShape
    IconShapeStyle.ROUNDED_SQUARE -> RoundedCornerShape(14.dp)
    IconShapeStyle.CYBER_HEX -> CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 4.dp, bottomStart = 4.dp)
    IconShapeStyle.PILL -> RoundedCornerShape(percent = 42)
  }

fun resolveAccentColor(style: LauncherThemeStyle, preset: AccentPreset, isDark: Boolean): Color {
  if (preset != AccentPreset.THEME_DEFAULT) {
    return Color(preset.hexArgb)
  }
  return when (style) {
    LauncherThemeStyle.GLASSMORPHISM -> if (isDark) Color(0xFF5CE1E6) else Color(0xFF2563EB)
    LauncherThemeStyle.CYBERPUNK_NEON -> if (isDark) Color(0xFF00F0FF) else Color(0xFF0088AA)
    LauncherThemeStyle.MINIMAL_DOT_MATRIX -> Color(0xFFD71921)
    LauncherThemeStyle.MATERIAL_YOU -> if (isDark) Color(0xFFA8C7FA) else Color(0xFF3461B6)
  }
}

@Composable
fun ProvideAuraTheme(
  themeStyle: LauncherThemeStyle,
  accentPreset: AccentPreset,
  polarity: SurfacePolarity,
  backdropMode: BackdropMode,
  content: @Composable () -> Unit,
) {
  val isDark = polarity == SurfacePolarity.DARK
  val context = LocalContext.current
  val dynamicScheme: ColorScheme? =
    if (themeStyle == LauncherThemeStyle.MATERIAL_YOU && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
      null
    }

  val accent =
    if (themeStyle == LauncherThemeStyle.MATERIAL_YOU &&
      accentPreset == AccentPreset.THEME_DEFAULT &&
      dynamicScheme != null
    ) {
      dynamicScheme.primary
    } else {
      resolveAccentColor(themeStyle, accentPreset, isDark)
    }

  val secondaryAccent =
    when (themeStyle) {
      LauncherThemeStyle.GLASSMORPHISM -> if (isDark) Color(0xFF9D7BFF) else Color(0xFF7C3AED)
      LauncherThemeStyle.CYBERPUNK_NEON -> Color(0xFFFF2A85)
      LauncherThemeStyle.MINIMAL_DOT_MATRIX -> if (isDark) Color(0xFFE5E5EA) else Color(0xFF222226)
      LauncherThemeStyle.MATERIAL_YOU -> dynamicScheme?.tertiary ?: Color(0xFF6DD58C)
    }

  val tokens =
    when (themeStyle) {
      LauncherThemeStyle.GLASSMORPHISM ->
        if (isDark) {
          AuraTokens(
            themeStyle = themeStyle,
            isDark = true,
            backdropMode = backdropMode,
            backgroundPrimary = Color(0xFF090E1D),
            backgroundSecondary = Color(0xFF141B36),
            cardContainer = Color.White.copy(alpha = 0.11f),
            cardContainerElevated = Color.White.copy(alpha = 0.17f),
            dockContainer = Color.White.copy(alpha = 0.14f),
            borderPrimary = Color.White.copy(alpha = 0.34f),
            borderSecondary = Color.White.copy(alpha = 0.08f),
            accent = accent,
            secondaryAccent = secondaryAccent,
            textPrimary = Color(0xFFF6F9FF),
            textSecondary = Color(0xFFB7C4E0),
            danger = Color(0xFFFF6B81),
            cardShape = RoundedCornerShape(24.dp),
            pillShape = RoundedCornerShape(50),
            dockShape = RoundedCornerShape(28.dp),
            cardBorderWidth = 1.dp,
            displayFont = FontFamily.SansSerif,
            monoFont = FontFamily.Monospace,
          )
        } else {
          AuraTokens(
            themeStyle = themeStyle,
            isDark = false,
            backdropMode = backdropMode,
            backgroundPrimary = Color(0xFFE9F0FA),
            backgroundSecondary = Color(0xFFD7E4F8),
            cardContainer = Color.White.copy(alpha = 0.68f),
            cardContainerElevated = Color.White.copy(alpha = 0.84f),
            dockContainer = Color.White.copy(alpha = 0.74f),
            borderPrimary = Color.White.copy(alpha = 0.92f),
            borderSecondary = Color(0xFF93B0DC).copy(alpha = 0.35f),
            accent = accent,
            secondaryAccent = secondaryAccent,
            textPrimary = Color(0xFF0E172A),
            textSecondary = Color(0xFF475569),
            danger = Color(0xFFDC2626),
            cardShape = RoundedCornerShape(24.dp),
            pillShape = RoundedCornerShape(50),
            dockShape = RoundedCornerShape(28.dp),
            cardBorderWidth = 1.dp,
            displayFont = FontFamily.SansSerif,
            monoFont = FontFamily.Monospace,
          )
        }

      LauncherThemeStyle.CYBERPUNK_NEON ->
        if (isDark) {
          AuraTokens(
            themeStyle = themeStyle,
            isDark = true,
            backdropMode = backdropMode,
            backgroundPrimary = Color(0xFF050711),
            backgroundSecondary = Color(0xFF0C1224),
            cardContainer = Color(0xFF0E1428).copy(alpha = 0.84f),
            cardContainerElevated = Color(0xFF151E3B).copy(alpha = 0.92f),
            dockContainer = Color(0xFF0D1326).copy(alpha = 0.92f),
            borderPrimary = accent.copy(alpha = 0.85f),
            borderSecondary = secondaryAccent.copy(alpha = 0.55f),
            accent = accent,
            secondaryAccent = secondaryAccent,
            textPrimary = Color(0xFFF0FBFF),
            textSecondary = Color(0xFF8FB4CE),
            danger = Color(0xFFFF3864),
            cardShape = CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp, topEnd = 4.dp, bottomStart = 4.dp),
            pillShape = CutCornerShape(8.dp),
            dockShape = CutCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 6.dp, bottomEnd = 6.dp),
            cardBorderWidth = 1.25.dp,
            displayFont = FontFamily.Monospace,
            monoFont = FontFamily.Monospace,
          )
        } else {
          AuraTokens(
            themeStyle = themeStyle,
            isDark = false,
            backdropMode = backdropMode,
            backgroundPrimary = Color(0xFFE7ECF4),
            backgroundSecondary = Color(0xFFD6DFED),
            cardContainer = Color(0xFFF8FAFC).copy(alpha = 0.88f),
            cardContainerElevated = Color.White,
            dockContainer = Color(0xFFF8FAFC).copy(alpha = 0.94f),
            borderPrimary = accent.copy(alpha = 0.85f),
            borderSecondary = secondaryAccent.copy(alpha = 0.55f),
            accent = accent,
            secondaryAccent = secondaryAccent,
            textPrimary = Color(0xFF0A1020),
            textSecondary = Color(0xFF475569),
            danger = Color(0xFFE11D48),
            cardShape = CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp, topEnd = 4.dp, bottomStart = 4.dp),
            pillShape = CutCornerShape(8.dp),
            dockShape = CutCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 6.dp, bottomEnd = 6.dp),
            cardBorderWidth = 1.25.dp,
            displayFont = FontFamily.Monospace,
            monoFont = FontFamily.Monospace,
          )
        }

      LauncherThemeStyle.MINIMAL_DOT_MATRIX ->
        if (isDark) {
          AuraTokens(
            themeStyle = themeStyle,
            isDark = true,
            backdropMode = backdropMode,
            backgroundPrimary = Color(0xFF0A0A0C),
            backgroundSecondary = Color(0xFF121215),
            cardContainer = Color(0xFF17171B).copy(alpha = 0.92f),
            cardContainerElevated = Color(0xFF212127),
            dockContainer = Color(0xFF17171B).copy(alpha = 0.94f),
            borderPrimary = Color(0xFF33333A),
            borderSecondary = Color(0xFF24242A),
            accent = accent,
            secondaryAccent = secondaryAccent,
            textPrimary = Color(0xFFF4F4F6),
            textSecondary = Color(0xFF9C9CA6),
            danger = Color(0xFFD71921),
            cardShape = RoundedCornerShape(22.dp),
            pillShape = RoundedCornerShape(50),
            dockShape = RoundedCornerShape(26.dp),
            cardBorderWidth = 1.dp,
            displayFont = FontFamily.Monospace,
            monoFont = FontFamily.Monospace,
          )
        } else {
          AuraTokens(
            themeStyle = themeStyle,
            isDark = false,
            backdropMode = backdropMode,
            backgroundPrimary = Color(0xFFF2F1ED),
            backgroundSecondary = Color(0xFFE7E5DF),
            cardContainer = Color(0xFFFFFFFF).copy(alpha = 0.92f),
            cardContainerElevated = Color(0xFFFFFFFF),
            dockContainer = Color(0xFFFFFFFF).copy(alpha = 0.95f),
            borderPrimary = Color(0xFFD3D0C8),
            borderSecondary = Color(0xFFE4E1DA),
            accent = accent,
            secondaryAccent = secondaryAccent,
            textPrimary = Color(0xFF111113),
            textSecondary = Color(0xFF63636B),
            danger = Color(0xFFD71921),
            cardShape = RoundedCornerShape(22.dp),
            pillShape = RoundedCornerShape(50),
            dockShape = RoundedCornerShape(26.dp),
            cardBorderWidth = 1.dp,
            displayFont = FontFamily.Monospace,
            monoFont = FontFamily.Monospace,
          )
        }

      LauncherThemeStyle.MATERIAL_YOU ->
        if (isDark) {
          val bg = dynamicScheme?.surface ?: Color(0xFF11131A)
          val surfaceHi = dynamicScheme?.surfaceContainerHigh ?: Color(0xFF1E222E)
          val surfaceMax = dynamicScheme?.surfaceContainerHighest ?: Color(0xFF282D3C)
          val onSurface = dynamicScheme?.onSurface ?: Color(0xFFE5E8F0)
          val onSurfaceVar = dynamicScheme?.onSurfaceVariant ?: Color(0xFFA7B0C4)
          AuraTokens(
            themeStyle = themeStyle,
            isDark = true,
            backdropMode = backdropMode,
            backgroundPrimary = bg,
            backgroundSecondary = surfaceHi,
            cardContainer = surfaceHi.copy(alpha = 0.88f),
            cardContainerElevated = surfaceMax,
            dockContainer = surfaceMax.copy(alpha = 0.92f),
            borderPrimary = accent.copy(alpha = 0.30f),
            borderSecondary = onSurface.copy(alpha = 0.08f),
            accent = accent,
            secondaryAccent = secondaryAccent,
            textPrimary = onSurface,
            textSecondary = onSurfaceVar,
            danger = dynamicScheme?.error ?: Color(0xFFFFB4AB),
            cardShape = RoundedCornerShape(28.dp),
            pillShape = RoundedCornerShape(50),
            dockShape = RoundedCornerShape(32.dp),
            cardBorderWidth = 1.dp,
            displayFont = FontFamily.SansSerif,
            monoFont = FontFamily.Monospace,
          )
        } else {
          val bg = dynamicScheme?.surface ?: Color(0xFFF6F8FD)
          val surfaceHi = dynamicScheme?.surfaceContainerHigh ?: Color(0xFFE9EEF9)
          val surfaceMax = dynamicScheme?.surfaceContainerHighest ?: Color(0xFFDFE6F5)
          val onSurface = dynamicScheme?.onSurface ?: Color(0xFF171C26)
          val onSurfaceVar = dynamicScheme?.onSurfaceVariant ?: Color(0xFF4F596E)
          AuraTokens(
            themeStyle = themeStyle,
            isDark = false,
            backdropMode = backdropMode,
            backgroundPrimary = bg,
            backgroundSecondary = surfaceHi,
            cardContainer = surfaceHi.copy(alpha = 0.90f),
            cardContainerElevated = Color.White,
            dockContainer = surfaceMax.copy(alpha = 0.94f),
            borderPrimary = accent.copy(alpha = 0.28f),
            borderSecondary = onSurface.copy(alpha = 0.06f),
            accent = accent,
            secondaryAccent = secondaryAccent,
            textPrimary = onSurface,
            textSecondary = onSurfaceVar,
            danger = dynamicScheme?.error ?: Color(0xFFBA1A1A),
            cardShape = RoundedCornerShape(28.dp),
            pillShape = RoundedCornerShape(50),
            dockShape = RoundedCornerShape(32.dp),
            cardBorderWidth = 1.dp,
            displayFont = FontFamily.SansSerif,
            monoFont = FontFamily.Monospace,
          )
        }
    }

  val m3Scheme =
    dynamicScheme
      ?: if (isDark) {
        darkColorScheme(
          primary = tokens.accent,
          secondary = tokens.secondaryAccent,
          background = tokens.backgroundPrimary,
          surface = tokens.cardContainerElevated,
          onBackground = tokens.textPrimary,
          onSurface = tokens.textPrimary,
          onSurfaceVariant = tokens.textSecondary,
        )
      } else {
        lightColorScheme(
          primary = tokens.accent,
          secondary = tokens.secondaryAccent,
          background = tokens.backgroundPrimary,
          surface = tokens.cardContainerElevated,
          onBackground = tokens.textPrimary,
          onSurface = tokens.textPrimary,
          onSurfaceVariant = tokens.textSecondary,
        )
      }

  CompositionLocalProvider(LocalAuraTokens provides tokens) {
    MaterialTheme(
      colorScheme = m3Scheme,
      typography = Typography,
      content = content,
    )
  }
}
