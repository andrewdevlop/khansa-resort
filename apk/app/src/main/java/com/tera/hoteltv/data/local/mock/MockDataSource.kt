package com.tera.hoteltv.data.local.mock

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.tera.hoteltv.data.remote.dto.AppConfigDto
import com.tera.hoteltv.data.remote.dto.AppShortcutDto
import com.tera.hoteltv.data.remote.dto.BannerAdDto
import com.tera.hoteltv.data.remote.dto.ContentItemDto
import com.tera.hoteltv.data.remote.dto.HotelProfileDto
import com.tera.hoteltv.data.remote.dto.MenuItemDto
import com.tera.hoteltv.data.remote.dto.TvChannelDto
import com.tera.hoteltv.data.remote.dto.WifiInfoDto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.lang.reflect.Type
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reads the bundled JSON in assets/mock and decodes it into DTOs with Moshi.
 * Because DTOs mirror the backend contract, the mock and remote paths return
 * identical shapes — repositories don't care which one produced the data.
 */
@Singleton
class MockDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val moshi: Moshi
) {
    private suspend fun readAsset(fileName: String): String = withContext(Dispatchers.IO) {
        context.assets.open("mock/$fileName").bufferedReader().use { it.readText() }
    }

    private suspend fun <T> decodeObject(fileName: String, clazz: Class<T>): T {
        val json = readAsset(fileName)
        return moshi.adapter(clazz).fromJson(json)
            ?: error("Failed to parse mock asset: $fileName")
    }

    private suspend fun <T> decodeList(fileName: String, elementType: Type): List<T> {
        val json = readAsset(fileName)
        val listType = Types.newParameterizedType(List::class.java, elementType)
        val adapter = moshi.adapter<List<T>>(listType)
        return adapter.fromJson(json) ?: emptyList()
    }

    suspend fun menu(): List<MenuItemDto> = decodeList("menu_config.json", MenuItemDto::class.java)
    suspend fun hotelProfile(): HotelProfileDto = decodeObject("hotel_profile.json", HotelProfileDto::class.java)
    suspend fun tvChannels(): List<TvChannelDto> = decodeList("tv_channels.json", TvChannelDto::class.java)
    suspend fun content(assetFile: String): List<ContentItemDto> = decodeList(assetFile, ContentItemDto::class.java)
    suspend fun apps(): List<AppShortcutDto> = decodeList("apps.json", AppShortcutDto::class.java)
    suspend fun wifi(): WifiInfoDto = decodeObject("wifi_info.json", WifiInfoDto::class.java)
    suspend fun banners(): List<BannerAdDto> = decodeList("banner_ads.json", BannerAdDto::class.java)
    suspend fun ticker(): List<String> = decodeList("ticker_news.json", String::class.java)
    suspend fun appConfig(): AppConfigDto = decodeObject("app_config.json", AppConfigDto::class.java)
}
