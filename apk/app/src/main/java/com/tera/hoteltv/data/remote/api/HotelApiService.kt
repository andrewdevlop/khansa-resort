package com.tera.hoteltv.data.remote.api

import com.tera.hoteltv.data.remote.dto.AppConfigDto
import com.tera.hoteltv.data.remote.dto.AppShortcutDto
import com.tera.hoteltv.data.remote.dto.BannerAdDto
import com.tera.hoteltv.data.remote.dto.ContentItemDto
import com.tera.hoteltv.data.remote.dto.HotelProfileDto
import com.tera.hoteltv.data.remote.dto.MenuItemDto
import com.tera.hoteltv.data.remote.dto.TvChannelDto
import com.tera.hoteltv.data.remote.dto.WifiInfoDto
import retrofit2.http.GET

/**
 * Retrofit contract for the real backend. Fully defined so the mock→remote swap is
 * mechanical (implement a RemoteDataSource that calls these), but NOT invoked in the
 * mock phase.
 */
interface HotelApiService {
    @GET(ApiEndpoints.APP_CONFIG)
    suspend fun getAppConfig(): AppConfigDto

    @GET(ApiEndpoints.MENU_CONFIG)
    suspend fun getMenu(): List<MenuItemDto>

    @GET(ApiEndpoints.HOTEL_PROFILE)
    suspend fun getHotelProfile(): HotelProfileDto

    @GET(ApiEndpoints.TV_CHANNELS)
    suspend fun getTvChannels(): List<TvChannelDto>

    @GET(ApiEndpoints.RESTAURANTS)
    suspend fun getRestaurants(): List<ContentItemDto>

    @GET(ApiEndpoints.FACILITIES)
    suspend fun getFacilities(): List<ContentItemDto>

    @GET(ApiEndpoints.NEARBY_PLACES)
    suspend fun getNearbyPlaces(): List<ContentItemDto>

    @GET(ApiEndpoints.PROMOS)
    suspend fun getPromos(): List<ContentItemDto>

    @GET(ApiEndpoints.EVENTS)
    suspend fun getEvents(): List<ContentItemDto>

    @GET(ApiEndpoints.ROOM_TYPES)
    suspend fun getRoomTypes(): List<ContentItemDto>

    @GET(ApiEndpoints.APPS)
    suspend fun getApps(): List<AppShortcutDto>

    @GET(ApiEndpoints.WIFI_INFO)
    suspend fun getWifiInfo(): WifiInfoDto

    @GET(ApiEndpoints.TICKER_NEWS)
    suspend fun getTickerNews(): List<String>

    @GET(ApiEndpoints.BANNER_ADS)
    suspend fun getBannerAds(): List<BannerAdDto>
}
