package com.tera.hoteltv.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tera.hoteltv.domain.model.ContentCategory
import com.tera.hoteltv.domain.model.ContentItem
import com.tera.hoteltv.domain.model.MenuItem
import com.tera.hoteltv.domain.repository.BannerRepository
import com.tera.hoteltv.domain.repository.ContentRepository
import com.tera.hoteltv.domain.repository.MenuRepository
import com.tera.hoteltv.domain.repository.TickerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainUiState(
    val menu: List<MenuItem> = emptyList(),
    val bannerUrls: List<String> = emptyList(),
    val bannerTitles: List<String?> = emptyList(),
    val ticker: List<String> = emptyList(),
    val highlights: List<ContentItem> = emptyList(), // right floating card (restoran)
    val loading: Boolean = true
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val menuRepository: MenuRepository,
    private val bannerRepository: BannerRepository,
    private val tickerRepository: TickerRepository,
    private val contentRepository: ContentRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MainUiState())
    val state: StateFlow<MainUiState> = _state.asStateFlow()

    init { load() }

    private fun load() {
        viewModelScope.launch {
            val menu = runCatching { menuRepository.getMenu() }.getOrDefault(emptyList())
            val banners = runCatching { bannerRepository.getBanners() }.getOrDefault(emptyList())
            val ticker = runCatching { tickerRepository.getTicker() }.getOrDefault(emptyList())
            val highlights = runCatching { contentRepository.getItems(ContentCategory.RESTAURANT) }
                .getOrDefault(emptyList())
            _state.value = MainUiState(
                menu = menu,
                bannerUrls = banners.map { it.url },
                bannerTitles = banners.map { it.title },
                ticker = ticker,
                highlights = highlights.take(3),
                loading = false
            )
        }
    }
}
