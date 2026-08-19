package com.tera.hoteltv.di

import com.tera.hoteltv.data.repository.AppConfigRepositoryImpl
import com.tera.hoteltv.data.repository.AppShortcutRepositoryImpl
import com.tera.hoteltv.data.repository.AuthRepositoryImpl
import com.tera.hoteltv.data.repository.BannerRepositoryImpl
import com.tera.hoteltv.data.repository.ConfigRepositoryImpl
import com.tera.hoteltv.data.repository.ContentRepositoryImpl
import com.tera.hoteltv.data.repository.HotelProfileRepositoryImpl
import com.tera.hoteltv.data.repository.MenuRepositoryImpl
import com.tera.hoteltv.data.repository.TickerRepositoryImpl
import com.tera.hoteltv.data.repository.TvChannelRepositoryImpl
import com.tera.hoteltv.data.repository.WifiRepositoryImpl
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
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds each domain interface to its implementation. This is the single place that
 * decides which concrete repository the whole app uses — the swap point for backend wiring.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAppConfigRepository(impl: AppConfigRepositoryImpl): AppConfigRepository

    @Binds
    @Singleton
    abstract fun bindMenuRepository(impl: MenuRepositoryImpl): MenuRepository

    @Binds
    @Singleton
    abstract fun bindHotelProfileRepository(impl: HotelProfileRepositoryImpl): HotelProfileRepository

    @Binds
    @Singleton
    abstract fun bindTvChannelRepository(impl: TvChannelRepositoryImpl): TvChannelRepository

    @Binds
    @Singleton
    abstract fun bindContentRepository(impl: ContentRepositoryImpl): ContentRepository

    @Binds
    @Singleton
    abstract fun bindAppShortcutRepository(impl: AppShortcutRepositoryImpl): AppShortcutRepository

    @Binds
    @Singleton
    abstract fun bindWifiRepository(impl: WifiRepositoryImpl): WifiRepository

    @Binds
    @Singleton
    abstract fun bindTickerRepository(impl: TickerRepositoryImpl): TickerRepository

    @Binds
    @Singleton
    abstract fun bindBannerRepository(impl: BannerRepositoryImpl): BannerRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindConfigRepository(impl: ConfigRepositoryImpl): ConfigRepository
}
