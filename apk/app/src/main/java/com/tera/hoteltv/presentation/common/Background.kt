package com.tera.hoteltv.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tera.hoteltv.presentation.theme.HotelBg

/**
 * Full-screen branded background: the hotel/room photo (from AppConfig.backgroundUrl,
 * admin-configurable) with a dark gradient scrim so foreground content stays legible.
 * Falls back to the solid dark theme colour when no image is set.
 */
@Composable
fun HotelBackground(
    backgroundUrl: String?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier.fillMaxSize().background(HotelBg)) {
        if (!backgroundUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(backgroundUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        // Vertical scrim: readable header at top, readable ticker at bottom.
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xBB000000), Color(0x55000000), Color(0xDD000000)))
            )
        )
        // Left scrim: the menu column sits on the darker left side (matches reference).
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(listOf(Color(0x99000000), Color(0x11000000)))
            )
        )
        content()
    }
}
