package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage

private val RescuePureBlackScheme = darkColorScheme(
    primary = RescueLime,
    onPrimary = RescueTextOnAccent,
    primaryContainer = RescueLimeDim,
    onPrimaryContainer = RescueLime,
    secondary = RescueTextPrimary,
    onSecondary = RescueBlack,
    secondaryContainer = RescueSurfaceHighest,
    onSecondaryContainer = RescueTextPrimary,
    tertiary = RescueTextSecondary,
    onTertiary = RescueBlack,
    tertiaryContainer = RescueSurfaceElevated,
    onTertiaryContainer = RescueTextSecondary,
    background = RescueBlack,
    onBackground = RescueTextPrimary,
    surface = RescueSurface,
    onSurface = RescueTextPrimary,
    surfaceVariant = RescueSurfaceElevated,
    onSurfaceVariant = RescueTextSecondary,
    surfaceContainerLowest = RescueBlack,
    surfaceContainerLow = RescueObsidian,
    surfaceContainer = RescueSurface,
    surfaceContainerHigh = RescueSurfaceElevated,
    surfaceContainerHighest = RescueSurfaceHighest,
    outline = RescueBorderActive,
    outlineVariant = RescueBorderSubtle,
    error = RescueLime,
    onError = RescueTextOnAccent,
    errorContainer = RescueSurfaceHighest,
    onErrorContainer = RescueTextPrimary
)

private val RescueCharcoalScheme = RescuePureBlackScheme.copy(
    background = RescueCharcoalBg,
    surface = Color(0xFF141414),
    surfaceContainerLowest = RescueCharcoalBg,
    surfaceContainerLow = Color(0xFF111111),
    surfaceContainer = Color(0xFF141414),
    surfaceContainerHigh = Color(0xFF1B1B1B),
    surfaceContainerHighest = Color(0xFF252525)
)

val RescueShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Immutable
data class RescueDesignTokens(
    val pagePaddingCompact: Dp = 16.dp,
    val pagePaddingWide: Dp = 28.dp,
    val cardPadding: Dp = 16.dp,
    val sectionGap: Dp = 16.dp,
    val itemGap: Dp = 10.dp,
    val maxContentWidth: Dp = 980.dp,
    val subtleBorder: Color = RescueBorderSubtle,
    val activeBorder: Color = RescueBorderActive,
    val textMuted: Color = RescueTextMuted,
    val sidebarBg: Color = RescueSidebarBg,
    val cardBrush: Brush = SolidColor(RescueSurface),
    val elevatedCardBrush: Brush = SolidColor(RescueSurfaceElevated),
    val isPureBlack: Boolean = true
)

val LocalRescueTokens = staticCompositionLocalOf { RescueDesignTokens() }

@Composable
fun RescueTheme(
    themeMode: String = "BLACK",
    language: AppLanguage = AppLanguage.AR,
    content: @Composable () -> Unit
) {
    val isPureBlack = themeMode != "CHARCOAL"
    val colorScheme = if (isPureBlack) RescuePureBlackScheme else RescueCharcoalScheme
    val surfaceColor = if (isPureBlack) RescueSurface else Color(0xFF141414)
    val tokens = RescueDesignTokens(
        cardBrush = SolidColor(surfaceColor),
        elevatedCardBrush = SolidColor(if (isPureBlack) RescueSurfaceElevated else Color(0xFF1C1C1C)),
        sidebarBg = if (isPureBlack) Color(0xFF060606) else Color(0xFF0D0D0D),
        isPureBlack = isPureBlack
    )
    CompositionLocalProvider(LocalRescueTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = rescueTypographyFor(language),
            shapes = RescueShapes,
            content = content
        )
    }
}

object RescueThemeExtras {
    val tokens: RescueDesignTokens
        @Composable get() = LocalRescueTokens.current
}
