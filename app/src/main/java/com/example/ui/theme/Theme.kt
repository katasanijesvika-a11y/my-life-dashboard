package com.example.ui.theme

import androidx.compose.runtime.Composable

@Composable
fun LifeDashboardTheme(
    themeMode: AnimeThemeMode = AnimeThemeMode.DARK,
    accentStyle: NeonAccentStyle = NeonAccentStyle.VIOLET_PULSE,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    ThemeProvider(
        themeMode = themeMode,
        accentStyle = accentStyle,
        dynamicColor = dynamicColor,
        content = content
    )
}
