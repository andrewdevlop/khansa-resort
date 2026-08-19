package com.tera.hoteltv.domain.model

/**
 * Clean domain models — independent of DTOs and of the JSON/asset shape.
 * The presentation layer only ever sees these.
 */

/** Drives the home grid. Order, label, icon and visibility all come from data (admin-customizable). */
data class MenuItem(
    val id: String,
    val label: String,
    val icon: String,
    val route: String,
    val order: Int,
    val enabled: Boolean
)

data class HotelProfile(
    val name: String,
    val tagline: String,
    val description: String,
    val logoUrl: String,
    val phone: String,
    val email: String,
    val address: String,
    val checkInTime: String,
    val checkOutTime: String,
    val receptionHours: String,
    val highlights: List<String>,
    val gallery: List<String>
)

data class TvChannel(
    val id: String,
    val channelName: String,
    val channelNumber: Int,
    val logoUrl: String,
    val streamUrl: String?,
    val inputSourceId: String?
)

/**
 * Generic content card used by the list-style domains (restaurant, facility,
 * nearby place, promo, event, room type). They share a uniform shape per the brief,
 * so one model + one repository serves all of them while keeping the API contract clear.
 */
data class ContentItem(
    val id: String,
    val name: String,
    val imageUrl: String,
    val description: String,
    val infoLine: String? = null, // openHours / date / distance / validUntil
    val location: String? = null,
    val category: String? = null, // grouping (e.g. "All Day Dining", "Bar & Lounge")
    val tags: List<String> = emptyList()
)

enum class ContentCategory(val asset: String) {
    RESTAURANT("restaurants.json"),
    FACILITY("facilities.json"),
    NEARBY("nearby_places.json"),
    PROMO("promos.json"),
    EVENT("events.json"),
    ROOM_TYPE("room_types.json")
}

data class AppShortcut(
    val id: String,
    val name: String,
    val iconUrl: String,
    val packageName: String,
    val launchType: LaunchType,
    val deepLinkUrl: String?
)

enum class LaunchType { NATIVE_APP, WEBVIEW_FALLBACK }

data class WifiInfo(
    val ssid: String,
    val password: String,
    val qrCodeUrl: String?
)

data class BannerAd(
    val id: String,
    val type: String, // "image" | "video"
    val url: String,
    val title: String?,
    val durationSec: Int
)

/**
 * App-wide presentation config sourced from the backend "App Initialization" screen
 * (background image, welcome text, setting password, rolling interval). Admin-customizable.
 */
data class AppConfig(
    val logoText: String = "HOTEL",
    val guestName: String = "",
    val backgroundUrl: String = "",
    val backgroundMorning: String? = null,
    val backgroundAfternoon: String? = null,
    val backgroundEvening: String? = null,
    val backgroundNight: String? = null,
    val welcomeTitle: String = "Dear Guest",
    val welcomeSubtitle: String = "Welcome",
    val welcomeVideoUrl: String? = null,
    val settingPin: String = "1234",
    val rollingIntervalSec: Int = 6
) {
    /** Optional theme rotation: pick the background for the current hour, else the default. */
    fun backgroundForHour(hour: Int): String {
        val u = when (hour) {
            in 5..10 -> backgroundMorning
            in 11..15 -> backgroundAfternoon
            in 16..19 -> backgroundEvening
            else -> backgroundNight
        }
        return u?.takeIf { it.isNotBlank() } ?: backgroundUrl
    }
}

/** Device/property configuration captured by the Setup Wizard, persisted in DataStore. */
data class DeviceConfig(
    val language: String = "id",
    val baseUrl: String = "",
    val hotelCode: String = "",
    val roomNumber: String = "",
    val roomType: String = "",
    val deviceId: String = "",
    val deviceName: String = "",
    val isSetupComplete: Boolean = false
)
