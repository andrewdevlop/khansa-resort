package com.tera.hoteltv.data.repository

import com.tera.hoteltv.BuildConfig
import com.tera.hoteltv.data.local.cache.JsonCache
import com.tera.hoteltv.data.local.datastore.ConfigPreferences
import com.tera.hoteltv.data.local.mock.MockDataSource
import com.tera.hoteltv.data.remote.api.HotelApiService
import com.tera.hoteltv.data.remote.dto.AppConfigDto
import com.tera.hoteltv.data.remote.dto.AppShortcutDto
import com.tera.hoteltv.data.remote.dto.BannerAdDto
import com.tera.hoteltv.data.remote.dto.ContentItemDto
import com.tera.hoteltv.data.remote.dto.HotelProfileDto
import com.tera.hoteltv.data.remote.dto.MenuItemDto
import com.tera.hoteltv.data.remote.dto.WifiInfoDto
import com.tera.hoteltv.domain.model.AppConfig
import com.tera.hoteltv.domain.model.AppShortcut
import com.tera.hoteltv.domain.model.BannerAd
import com.tera.hoteltv.domain.model.ContentCategory
import com.tera.hoteltv.domain.model.ContentItem
import com.tera.hoteltv.domain.model.DeviceConfig
import com.tera.hoteltv.domain.model.HotelProfile
import com.tera.hoteltv.domain.model.MenuItem
import com.tera.hoteltv.domain.model.TvChannel
import com.tera.hoteltv.domain.model.WifiInfo
import com.tera.hoteltv.domain.repository.AppConfigRepository
import com.tera.hoteltv.domain.repository.AppShortcutRepository
import com.tera.hoteltv.domain.repository.AuthRepository
import com.tera.hoteltv.domain.repository.BannerRepository
import com.tera.hoteltv.domain.repository.ConfigRepository
import com.tera.hoteltv.domain.repository.ContentRepository
import com.tera.hoteltv.domain.repository.HotelProfileRepository
import com.tera.hoteltv.domain.repository.MenuRepository
import com.tera.hoteltv.domain.repository.TickerRepository
import com.tera.hoteltv.domain.repository.TvChannelRepository
import com.tera.hoteltv.domain.repository.WifiRepository
import dagger.Lazy
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Data-source strategy per repository:
 *   USE_MOCK_DATA=true  → bundled mock JSON only (standalone demo).
 *   USE_MOCK_DATA=false → backend first; on success cache to disk; on network failure serve the
 *                         cached copy; if never synced, fall back to bundled mock (first-run safety).
 * TV channels are intentionally NOT cached — live TV requires a live connection.
 */
private val useMock: Boolean get() = BuildConfig.USE_MOCK_DATA

/** Backend → cache → (cache) → mock, for list endpoints. */
private suspend inline fun <Dto> cachedList(
    cache: JsonCache,
    key: String,
    elementType: Class<Dto>,
    crossinline remote: suspend () -> List<Dto>,
    crossinline mock: suspend () -> List<Dto>,
): List<Dto> {
    if (useMock) return mock()
    return try {
        val fresh = remote()
        cache.saveList(key, elementType, fresh)
        fresh
    } catch (e: Exception) {
        cache.readList<Dto>(key, elementType) ?: mock()
    }
}

/** Backend → cache → (cache) → mock, for singleton object endpoints. */
private suspend inline fun <Dto> cachedObject(
    cache: JsonCache,
    key: String,
    clazz: Class<Dto>,
    crossinline remote: suspend () -> Dto,
    crossinline mock: suspend () -> Dto,
): Dto {
    if (useMock) return mock()
    return try {
        val fresh = remote()
        cache.saveObject(key, clazz, fresh)
        fresh
    } catch (e: Exception) {
        cache.readObject(key, clazz) ?: mock()
    }
}

class AppConfigRepositoryImpl @Inject constructor(
    private val mock: MockDataSource,
    private val api: Lazy<HotelApiService>,
    private val cache: JsonCache,
) : AppConfigRepository {
    override suspend fun getConfig(): AppConfig =
        cachedObject(cache, "app_config", AppConfigDto::class.java,
            remote = { api.get().getAppConfig() }, mock = { mock.appConfig() }).toDomain()
}

class MenuRepositoryImpl @Inject constructor(
    private val mock: MockDataSource,
    private val api: Lazy<HotelApiService>,
    private val cache: JsonCache,
) : MenuRepository {
    override suspend fun getMenu(): List<MenuItem> =
        cachedList(cache, "menu", MenuItemDto::class.java,
            remote = { api.get().getMenu() }, mock = { mock.menu() })
            .filter { it.enabled }.map { it.toDomain() }.sortedBy { it.order }
}

class HotelProfileRepositoryImpl @Inject constructor(
    private val mock: MockDataSource,
    private val api: Lazy<HotelApiService>,
    private val cache: JsonCache,
) : HotelProfileRepository {
    override suspend fun getProfile(): HotelProfile =
        cachedObject(cache, "hotel_profile", HotelProfileDto::class.java,
            remote = { api.get().getHotelProfile() }, mock = { mock.hotelProfile() }).toDomain()
}

class TvChannelRepositoryImpl @Inject constructor(
    private val mock: MockDataSource,
    private val api: Lazy<HotelApiService>,
) : TvChannelRepository {
    // Live TV: no offline cache — requires a live connection.
    override suspend fun getChannels(): List<TvChannel> =
        (if (useMock) mock.tvChannels() else api.get().getTvChannels()).map { it.toDomain() }
}

class ContentRepositoryImpl @Inject constructor(
    private val mock: MockDataSource,
    private val api: Lazy<HotelApiService>,
    private val cache: JsonCache,
) : ContentRepository {
    override suspend fun getItems(category: ContentCategory): List<ContentItem> {
        val key = "content_${category.name.lowercase()}"
        return cachedList(cache, key, ContentItemDto::class.java,
            remote = {
                val svc = api.get()
                when (category) {
                    ContentCategory.RESTAURANT -> svc.getRestaurants()
                    ContentCategory.FACILITY -> svc.getFacilities()
                    ContentCategory.NEARBY -> svc.getNearbyPlaces()
                    ContentCategory.PROMO -> svc.getPromos()
                    ContentCategory.EVENT -> svc.getEvents()
                    ContentCategory.ROOM_TYPE -> svc.getRoomTypes()
                }
            },
            mock = { mock.content(category.asset) }
        ).map { it.toDomain() }
    }
}

class AppShortcutRepositoryImpl @Inject constructor(
    private val mock: MockDataSource,
    private val api: Lazy<HotelApiService>,
    private val cache: JsonCache,
) : AppShortcutRepository {
    override suspend fun getApps(): List<AppShortcut> =
        cachedList(cache, "apps", AppShortcutDto::class.java,
            remote = { api.get().getApps() }, mock = { mock.apps() }).map { it.toDomain() }
}

class WifiRepositoryImpl @Inject constructor(
    private val mock: MockDataSource,
    private val api: Lazy<HotelApiService>,
    private val cache: JsonCache,
) : WifiRepository {
    override suspend fun getWifi(): WifiInfo =
        cachedObject(cache, "wifi", WifiInfoDto::class.java,
            remote = { api.get().getWifiInfo() }, mock = { mock.wifi() }).toDomain()
}

class TickerRepositoryImpl @Inject constructor(
    private val mock: MockDataSource,
    private val api: Lazy<HotelApiService>,
    private val cache: JsonCache,
) : TickerRepository {
    override suspend fun getTicker(): List<String> =
        cachedList(cache, "ticker", String::class.java,
            remote = { api.get().getTickerNews() }, mock = { mock.ticker() })
}

class BannerRepositoryImpl @Inject constructor(
    private val mock: MockDataSource,
    private val api: Lazy<HotelApiService>,
    private val cache: JsonCache,
) : BannerRepository {
    override suspend fun getBanners(): List<BannerAd> =
        cachedList(cache, "banners", BannerAdDto::class.java,
            remote = { api.get().getBannerAds() }, mock = { mock.banners() }).map { it.toDomain() }
}

/** Mock credentials for installation. Swap this impl for an API call — callers don't change. */
class AuthRepositoryImpl @Inject constructor() : AuthRepository {
    override suspend fun login(username: String, password: String): Boolean =
        username.trim() == "admin" && password == "123456"
}

class ConfigRepositoryImpl @Inject constructor(
    private val prefs: ConfigPreferences
) : ConfigRepository {
    override val config: Flow<DeviceConfig> = prefs.config
    override suspend fun save(config: DeviceConfig) {
        if (config.baseUrl.isNotBlank()) com.tera.hoteltv.data.remote.ApiHost.baseUrl = config.baseUrl
        prefs.save(config)
    }
    override suspend fun clear() = prefs.clear()
}
