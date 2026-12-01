package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class AnimeThemeMode(val id: String, val label: String) {
    DARK("DARK", "Dark Neon"),
    LIGHT("LIGHT", "Light Sakura"),
    SYSTEM("SYSTEM", "System Auto");

    companion object {
        fun fromId(id: String): AnimeThemeMode =
            entries.firstOrNull { it.id == id } ?: DARK
    }
}

enum class NeonAccentStyle(val id: String, val label: String) {
    VIOLET_PULSE("VIOLET_PULSE", "Violet Pulse"),
    CYBER_SAKURA("CYBER_SAKURA", "Cyber Sakura"),
    MIDNIGHT_AMETHYST("MIDNIGHT_AMETHYST", "Midnight Amethyst");

    companion object {
        fun fromId(id: String): NeonAccentStyle =
            entries.firstOrNull { it.id == id } ?: VIOLET_PULSE
    }
}

@Immutable
data class AnimeColorPalette(
    val isDark: Boolean = true,
    val neonPrimary: Color = NeonViolet,
    val neonSecondary: Color = ElectricPurple,
    val neonPink: Color = NeonPink,
    val glassSurface: Color = CharcoalCard,
    val glassSurfaceElevated: Color = Color(0xE01F1831),
    val glassBorder: Color = Color(0x4DA855F7),
    val backdropScrimBase: Color = ObsidianBlack,
    val subtleFill: Color = Color(0x0DFFFFFF),
    val subtleBorder: Color = Color(0x28FFFFFF),
    val waterGlow: Color = NeonCyanWater,
    val successGlow: Color = NeonEmerald,
    val warningGlow: Color = NeonAmber
)

typealias NeonThemePalette = AnimeColorPalette

val LocalNeonPalette = staticCompositionLocalOf { AnimeColorPalette() }
val LocalAnimePalette = LocalNeonPalette
val LocalIsDarkTheme = staticCompositionLocalOf { true }

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

fun buildAnimePalette(
    isDark: Boolean,
    accentStyle: NeonAccentStyle
): AnimeColorPalette {
    return if (isDark) {
        when (accentStyle) {
            NeonAccentStyle.VIOLET_PULSE -> AnimeColorPalette(
                isDark = true,
                neonPrimary = NeonViolet,
                neonSecondary = ElectricPurple,
                neonPink = NeonPink,
                glassSurface = CharcoalCard,
                glassSurfaceElevated = Color(0xE61E182D),
                glassBorder = Color(0x52A855F7),
                backdropScrimBase = ObsidianBlack,
                subtleFill = Color(0x0DFFFFFF),
                subtleBorder = Color(0x28FFFFFF),
                waterGlow = NeonCyanWater,
                successGlow = NeonEmerald,
                warningGlow = NeonAmber
            )
            NeonAccentStyle.CYBER_SAKURA -> AnimeColorPalette(
                isDark = true,
                neonPrimary = NeonPink,
                neonSecondary = SakuraPink,
                neonPink = NeonViolet,
                glassSurface = CharcoalCard,
                glassSurfaceElevated = Color(0xE622162A),
                glassBorder = Color(0x52EC4899),
                backdropScrimBase = ObsidianBlack,
                subtleFill = Color(0x0DFFFFFF),
                subtleBorder = Color(0x28FFFFFF),
                waterGlow = NeonCyanWater,
                successGlow = NeonEmerald,
                warningGlow = NeonAmber
            )
            NeonAccentStyle.MIDNIGHT_AMETHYST -> AnimeColorPalette(
                isDark = true,
                neonPrimary = ElectricPurple,
                neonSecondary = SoftLavender,
                neonPink = Color(0xFFD946EF),
                glassSurface = CharcoalCard,
                glassSurfaceElevated = Color(0xE61B1630),
                glassBorder = Color(0x528B5CF6),
                backdropScrimBase = ObsidianBlack,
                subtleFill = Color(0x0DFFFFFF),
                subtleBorder = Color(0x28FFFFFF),
                waterGlow = NeonCyanWater,
                successGlow = NeonEmerald,
                warningGlow = NeonAmber
            )
        }
    } else {
        when (accentStyle) {
            NeonAccentStyle.VIOLET_PULSE -> AnimeColorPalette(
                isDark = false,
                neonPrimary = AnimeVioletLight,
                neonSecondary = ElectricIndigoLight,
                neonPink = SakuraMagentaLight,
                glassSurface = SakuraGlassCard,
                glassSurfaceElevated = Color(0xF5FFFFFF),
                glassBorder = Color(0x4D7C3AED),
                backdropScrimBase = SakuraMistWhite,
                subtleFill = Color(0x125B21B6),
                subtleBorder = Color(0x245B21B6),
                waterGlow = DaylightCyanWater,
                successGlow = DaylightEmerald,
                warningGlow = DaylightAmber
            )
            NeonAccentStyle.CYBER_SAKURA -> AnimeColorPalette(
                isDark = false,
                neonPrimary = SakuraMagentaLight,
                neonSecondary = Color(0xFFF43F5E),
                neonPink = AnimeVioletLight,
                glassSurface = Color(0xDDFFF5FB),
                glassSurfaceElevated = Color(0xF5FFF9FC),
                glassBorder = Color(0x4DDB2777),
                backdropScrimBase = SakuraMistWhite,
                subtleFill = Color(0x12DB2777),
                subtleBorder = Color(0x24DB2777),
                waterGlow = DaylightCyanWater,
                successGlow = DaylightEmerald,
                warningGlow = DaylightAmber
            )
            NeonAccentStyle.MIDNIGHT_AMETHYST -> AnimeColorPalette(
                isDark = false,
                neonPrimary = ElectricIndigoLight,
                neonSecondary = Color(0xFF9333EA),
                neonPink = Color(0xFFC026D3),
                glassSurface = Color(0xDDF4EEFF),
                glassSurfaceElevated = Color(0xF5FAF7FF),
                glassBorder = Color(0x4D6D28D9),
                backdropScrimBase = SakuraMistWhite,
                subtleFill = Color(0x126D28D9),
                subtleBorder = Color(0x246D28D9),
                waterGlow = DaylightCyanWater,
                successGlow = DaylightEmerald,
                warningGlow = DaylightAmber
            )
        }
    }
}

fun buildAnimeDarkColorScheme(palette: AnimeColorPalette): ColorScheme = darkColorScheme(
    primary = palette.neonPrimary,
    onPrimary = Color.White,
    primaryContainer = DeepRoyalViolet,
    onPrimaryContainer = SoftLavender,
    secondary = palette.neonPink,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF4A1238),
    onSecondaryContainer = Color(0xFFFBCFE8),
    tertiary = palette.waterGlow,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = CharcoalDeep,
    onSurface = TextPrimary,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = CharcoalDeep,
    surfaceContainer = CharcoalBase,
    surfaceContainerHigh = CharcoalElevated,
    surfaceContainerHighest = Color(0xFF28203B),
    outline = palette.glassBorder,
    outlineVariant = palette.subtleBorder,
    error = NeonRoseError,
    onError = ObsidianBlack
)

fun buildAnimeLightColorScheme(palette: AnimeColorPalette): ColorScheme = lightColorScheme(
    primary = palette.neonPrimary,
    onPrimary = Color.White,
    primaryContainer = SoftVioletContainer,
    onPrimaryContainer = Color(0xFF3B0764),
    secondary = palette.neonPink,
    onSecondary = Color.White,
    secondaryContainer = SoftRoseContainer,
    onSecondaryContainer = Color(0xFF831843),
    tertiary = palette.waterGlow,
    onTertiary = Color.White,
    background = SakuraMistWhite,
    onBackground = LightTextPrimary,
    surface = LavenderCloud,
    onSurface = LightTextPrimary,
    surfaceVariant = SakuraBlushSurface,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = SakuraMistWhite,
    surfaceContainer = LavenderCloud,
    surfaceContainerHigh = SakuraElevated,
    surfaceContainerHighest = SakuraBlushSurface,
    outline = palette.glassBorder,
    outlineVariant = palette.subtleBorder,
    error = DaylightRoseError,
    onError = Color.White
)

@Composable
fun ThemeProvider(
    themeMode: AnimeThemeMode = AnimeThemeMode.DARK,
    accentStyle: NeonAccentStyle = NeonAccentStyle.VIOLET_PULSE,
    dynamicColor: Boolean = false,
    typography: Typography = AppTypography,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDarkTheme = when (themeMode) {
        AnimeThemeMode.DARK -> true
        AnimeThemeMode.LIGHT -> false
        AnimeThemeMode.SYSTEM -> systemDark
    }

    val palette = buildAnimePalette(isDark = isDarkTheme, accentStyle = accentStyle)
    val context = LocalContext.current

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDarkTheme -> buildAnimeDarkColorScheme(palette)
        else -> buildAnimeLightColorScheme(palette)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !isDarkTheme
                    isAppearanceLightNavigationBars = !isDarkTheme
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalNeonPalette provides palette,
        LocalIsDarkTheme provides isDarkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = AppShapes,
            content = content
        )
    }
}
