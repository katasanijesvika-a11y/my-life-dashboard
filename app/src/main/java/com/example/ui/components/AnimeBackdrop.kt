package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.ui.theme.AnimeArtworks
import com.example.ui.theme.LocalNeonPalette

@Composable
fun AnimeBackdrop(
    artworkKey: String,
    dimLevel: Float,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonPalette.current
    val artwork = AnimeArtworks.byKey(artworkKey)
    val scrimBase = palette.backdropScrimBase

    Box(modifier = modifier.fillMaxSize().background(scrimBase)) {
        Crossfade(
            targetState = artwork.drawableRes,
            animationSpec = tween(durationMillis = 550),
            label = "anime_backdrop_crossfade"
        ) { resId ->
            Image(
                painter = painterResource(id = resId),
                contentDescription = stringResource(R.string.cd_anime_backdrop),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Layered atmospheric scrim calibrated for both Dark Neon and Light Sakura modes
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = if (palette.isDark) {
                            arrayOf(
                                0.0f to scrimBase.copy(alpha = (dimLevel * 0.72f).coerceIn(0.25f, 0.85f)),
                                0.35f to scrimBase.copy(alpha = (dimLevel * 0.82f).coerceIn(0.32f, 0.90f)),
                                0.75f to scrimBase.copy(alpha = (dimLevel * 0.94f).coerceIn(0.45f, 0.96f)),
                                1.0f to scrimBase.copy(alpha = 0.97f)
                            )
                        } else {
                            arrayOf(
                                0.0f to scrimBase.copy(alpha = (dimLevel * 0.86f).coerceIn(0.60f, 0.90f)),
                                0.35f to scrimBase.copy(alpha = (dimLevel * 0.92f).coerceIn(0.68f, 0.94f)),
                                0.75f to scrimBase.copy(alpha = 0.95f),
                                1.0f to scrimBase.copy(alpha = 0.98f)
                            )
                        }
                    )
                )
        )

        // Subtle purple/pink neon ambient top-right lighting wash
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            palette.neonPrimary.copy(alpha = if (palette.isDark) 0.14f else 0.10f),
                            palette.neonPink.copy(alpha = if (palette.isDark) 0.06f else 0.05f),
                            Color.Transparent
                        ),
                        radius = 1100f
                    )
                )
        )
    }
}
