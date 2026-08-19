package com.tera.hoteltv.presentation.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Luggage
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Maps the `icon` string from menu_config.json to a scalable, thin outline icon
 * (matches the reference 10-foot style). Vectors are crisp and easy to tint per branding.
 */
fun menuIconFor(icon: String): ImageVector = when (icon) {
    "ic_tv" -> Icons.Outlined.Tv
    "ic_hotel_profile" -> Icons.Outlined.Business
    "ic_restaurant" -> Icons.Outlined.Restaurant
    "ic_nearby" -> Icons.Outlined.Place
    "ic_facility" -> Icons.Outlined.Luggage
    "ic_promo_event" -> Icons.Outlined.LocalOffer
    "ic_settings" -> Icons.Outlined.Settings
    "ic_apps" -> Icons.Outlined.Apps
    else -> Icons.Outlined.Restaurant
}
