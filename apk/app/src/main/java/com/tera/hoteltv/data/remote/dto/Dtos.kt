package com.tera.hoteltv.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.tera.hoteltv.domain.model.AppConfig
import com.tera.hoteltv.domain.model.AppShortcut
import com.tera.hoteltv.domain.model.BannerAd
import com.tera.hoteltv.domain.model.ContentItem
import com.tera.hoteltv.domain.model.HotelProfile
import com.tera.hoteltv.domain.model.LaunchType
import com.tera.hoteltv.domain.model.MenuItem
import com.tera.hoteltv.domain.model.TvChannel
import com.tera.hoteltv.domain.model.WifiInfo

/**
 * DTOs mirror the mock JSON exactly — and, crucially, the future backend response shape.
 * `toDomain()` mappers keep the domain layer clean of transport concerns.
 */

@JsonClass(generateAdapter = true)
data class MenuItemDto(
    val id: String,
    val label: String,
    val icon: String,
    val route: String? = null,
    val order: Int = 0,
    val enabled: Boolean = true
) {
    fun toDomain() = MenuItem(id, label, icon, route ?: id, order, enabled)
}

@JsonClass(generateAdapter = true)
data class HotelProfileDto(
    val name: String,
    val tagline: String = "",
    val description: String = "",
    val logoUrl: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val checkInTime: String = "",
    val checkOutTime: String = "",
    val receptionHours: String = "",
    val highlights: List<String> = emptyList(),
    val gallery: List<String> = emptyList()
) {
    fun toDomain() = HotelProfile(
        name, tagline, description, logoUrl, phone, email, address,
        checkInTime, checkOutTime, receptionHours, highlights, gallery
    )
}

@JsonClass(generateAdapter = true)
data class TvChannelDto(
    val id: String,
    val channelName: String,
    val channelNumber: Int = 0,
    val logoUrl: String = "",
    val streamUrl: String? = null,
    val inputSourceId: String? = null
) {
    fun toDomain() = TvChannel(id, channelName, channelNumber, logoUrl, streamUrl, inputSourceId)
}

@JsonClass(generateAdapter = true)
data class ContentItemDto(
    val id: String,
    val name: String,
    val imageUrl: String = "",
    val description: String = "",
    val openHours: String? = null,
    val date: String? = null,
    val distance: String? = null,
    val validUntil: String? = null,
    val location: String? = null,
    val category: String? = null,
    val tags: List<String> = emptyList()
) {
    fun toDomain() = ContentItem(
        id = id,
        name = name,
        imageUrl = imageUrl,
        description = description,
        // Collapse whichever "info" field the domain provided into one display line.
        infoLine = openHours ?: date ?: distance ?: validUntil,
        location = location,
        category = category,
        tags = tags
    )
}

@JsonClass(generateAdapter = true)
data class AppShortcutDto(
    val id: String,
    val name: String,
    val iconUrl: String = "",
    val packageName: String,
    val launchType: String = "native_app",
    val deepLinkUrl: String? = null
) {
    fun toDomain() = AppShortcut(
        id = id,
        name = name,
        iconUrl = iconUrl,
        packageName = packageName,
        launchType = if (launchType == "webview_fallback") LaunchType.WEBVIEW_FALLBACK else LaunchType.NATIVE_APP,
        deepLinkUrl = deepLinkUrl
    )
}

@JsonClass(generateAdapter = true)
data class AppConfigDto(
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
    fun toDomain() = AppConfig(
        logoText, guestName, backgroundUrl,
        backgroundMorning, backgroundAfternoon, backgroundEvening, backgroundNight,
        welcomeTitle, welcomeSubtitle, welcomeVideoUrl, settingPin, rollingIntervalSec
    )
}

@JsonClass(generateAdapter = true)
data class WifiInfoDto(
    val ssid: String,
    val password: String,
    val qrCodeUrl: String? = null
) {
    fun toDomain() = WifiInfo(ssid, password, qrCodeUrl)
}

@JsonClass(generateAdapter = true)
data class BannerAdDto(
    val id: String,
    val type: String = "image",
    val url: String,
    val title: String? = null,
    @Json(name = "durationSec") val durationSec: Int = 6
) {
    fun toDomain() = BannerAd(id, type, url, title, durationSec)
}
