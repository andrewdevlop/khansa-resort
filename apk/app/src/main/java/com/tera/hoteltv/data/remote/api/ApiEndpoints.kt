package com.tera.hoteltv.data.remote.api

/**
 * Single source of truth for backend paths. Defined now (mock phase) as a clear contract
 * for the backend team; not actively called until DATA_SOURCE_MODE switches to remote.
 */
object ApiEndpoints {
    const val APP_CONFIG = "app-config"
    const val MENU_CONFIG = "menu-config"
    const val HOTEL_PROFILE = "hotel-profile"
    const val TV_CHANNELS = "tv-channels"
    const val RESTAURANTS = "restaurants"
    const val FACILITIES = "facilities"
    const val NEARBY_PLACES = "nearby-places"
    const val PROMOS = "promos"
    const val EVENTS = "events"
    const val ROOM_TYPES = "room-types"
    const val APPS = "apps"
    const val WIFI_INFO = "wifi-info"
    const val TICKER_NEWS = "ticker-news"
    const val BANNER_ADS = "banner-ads"

    // Headers sent with every authenticated request once backend is wired up.
    const val HEADER_HOTEL_CODE = "X-Hotel-Code"
    const val HEADER_ROOM_NUMBER = "X-Room-Number"
    const val HEADER_DEVICE_ID = "X-Device-Id"
}
