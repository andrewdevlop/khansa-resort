package com.tera.hoteltv.domain.repository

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
import kotlinx.coroutines.flow.Flow

/**
 * Domain contracts. UI/ViewModels depend only on these interfaces, so swapping the
 * mock implementation for a Retrofit-backed one is a DI change — no UI edits.
 */

interface AppConfigRepository {
    suspend fun getConfig(): AppConfig
}

interface MenuRepository {
    suspend fun getMenu(): List<MenuItem>
}

interface HotelProfileRepository {
    suspend fun getProfile(): HotelProfile
}

interface TvChannelRepository {
    suspend fun getChannels(): List<TvChannel>
}

/** Serves all list-style content domains, keyed by category. */
interface ContentRepository {
    suspend fun getItems(category: ContentCategory): List<ContentItem>
}

interface AppShortcutRepository {
    suspend fun getApps(): List<AppShortcut>
}

interface WifiRepository {
    suspend fun getWifi(): WifiInfo
}

interface TickerRepository {
    suspend fun getTicker(): List<String>
}

interface BannerRepository {
    suspend fun getBanners(): List<BannerAd>
}

/** Technician/admin auth used during device installation (not guest login). */
interface AuthRepository {
    suspend fun login(username: String, password: String): Boolean
}

/** Persisted device/property configuration. */
interface ConfigRepository {
    val config: Flow<DeviceConfig>
    suspend fun save(config: DeviceConfig)
    suspend fun clear()
}
