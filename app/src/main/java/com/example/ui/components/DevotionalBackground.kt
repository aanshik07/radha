package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.ui.theme.LocalNaamTokens

@Composable
fun DevotionalBackground(
    customWallpaperUri: String?,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = LocalNaamTokens.current
    val wallpaperRes = tokens.preset.wallpaperRes

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.background),
    ) {
        when {
            !customWallpaperUri.isNullOrBlank() -> {
                AsyncImage(
                    model = Uri.parse(customWallpaperUri),
                    contentDescription = "Custom devotional wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    alpha = 0.88f,
                )
                // Soft veil preserves text legibility on any user-chosen photo
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    tokens.background.copy(alpha = 0.62f),
                                    tokens.background.copy(alpha = 0.45f),
                                    tokens.background.copy(alpha = 0.68f),
                                )
                            )
                        )
                )
            }

            wallpaperRes != null -> {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(wallpaperRes)
                } else {
                    null
                }
                AsyncImage(
                    model = wallpaperRes,
                    contentDescription = null,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                // Gentle radial center clarity wash
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    tokens.background.copy(alpha = 0.30f),
                                    tokens.background.copy(alpha = 0.08f),
                                )
                            )
                        )
                )
            }

            else -> {
                // Pure Minimal subtle cream warmth
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    tokens.background,
                                    tokens.surface,
                                    tokens.background,
                                )
                            )
                        )
                )
            }
        }

        content()
    }
}
