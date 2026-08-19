package com.tera.hoteltv.presentation.navigation

/** All navigation destinations in one place. */
object Routes {
    const val SPLASH = "splash"
    const val SETUP = "setup"
    const val WELCOME = "welcome"
    const val MAIN = "main"
    const val TV = "tv"
    const val HOTEL_PROFILE = "hotel_profile"
    const val RESTAURANT = "restaurant"
    const val NEARBY = "nearby_place"
    const val FACILITY = "facility"
    const val PROMO_EVENT = "promo_event"
    const val SETTINGS = "settings"
    const val APP = "app"

    /** Maps a MenuItem.route (from menu_config.json) to a nav destination. */
    fun fromMenuRoute(route: String): String = when (route) {
        "tv" -> TV
        "hotel_profile" -> HOTEL_PROFILE
        "restaurant" -> RESTAURANT
        "nearby_place" -> NEARBY
        "facility" -> FACILITY
        "promo_event" -> PROMO_EVENT
        "settings" -> SETTINGS
        "app" -> APP
        else -> MAIN
    }
}
