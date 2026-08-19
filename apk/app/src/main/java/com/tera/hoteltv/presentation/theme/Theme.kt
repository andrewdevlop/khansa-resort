package com.tera.hoteltv.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Branding — in production these would come from a HotelBranding model fetched per property.
val AccentGold = Color(0xFFE0A33E)
val HotelBg = Color(0xFF0E0F12)
val SurfaceDark = Color(0xFF1C1F26)
val SurfaceFocused = Color(0xFF2A2E38)
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFB9BEC9)

private val HotelColorScheme = darkColorScheme(
    primary = AccentGold,
    onPrimary = Color.Black,
    secondary = AccentGold,
    background = HotelBg,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceFocused,
    onSurfaceVariant = TextSecondary
)

// 10-foot UI: larger type than mobile defaults.
private val HotelTypography = Typography(
    displayLarge = TextStyle(fontSize = 44.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 18.sp),
    bodyMedium = TextStyle(fontSize = 16.sp),
    labelLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun HotelTvTheme(content: @Composable () -> Unit) {
    @Suppress("UNUSED_EXPRESSION")
    isSystemInDarkTheme() // TV is always dark-themed; kept for API symmetry.
    MaterialTheme(
        colorScheme = HotelColorScheme,
        typography = HotelTypography,
        content = content
    )
}
