package com.tera.hoteltv.presentation.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tera.hoteltv.domain.model.AppConfig
import com.tera.hoteltv.domain.repository.AppConfigRepository
import com.tera.hoteltv.domain.repository.ConfigRepository
import com.tera.hoteltv.domain.repository.HotelProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Shared chrome info for every screen: room, hotel name, branding background & logo. */
data class HeaderInfo(
    val roomNumber: String = "",
    val hotelName: String = "Hotel",
    val guestName: String = "",
    val logoText: String = "HOTEL",
    val backgroundUrl: String = "",
    val settingPin: String = "1234"
)

/**
 * Hoisted once at the nav host so every screen shares the same live room + branding
 * (background image, logo, setting PIN) without each screen re-fetching config.
 */
@HiltViewModel
class HeaderViewModel @Inject constructor(
    configRepository: ConfigRepository,
    private val hotelProfileRepository: HotelProfileRepository,
    private val appConfigRepository: AppConfigRepository
) : ViewModel() {

    private val hotelName = MutableStateFlow("Hotel")
    private val appConfig = MutableStateFlow(AppConfig())

    val header: StateFlow<HeaderInfo> =
        combine(configRepository.config, hotelName, appConfig) { cfg, name, app ->
            val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
            HeaderInfo(
                roomNumber = cfg.roomNumber,
                hotelName = name,
                guestName = app.guestName,
                logoText = app.logoText.ifBlank { name.uppercase() },
                backgroundUrl = app.backgroundForHour(hour),
                settingPin = app.settingPin
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HeaderInfo())

    init {
        viewModelScope.launch {
            runCatching { hotelProfileRepository.getProfile().name }.onSuccess { hotelName.value = it }
        }
        viewModelScope.launch {
            runCatching { appConfigRepository.getConfig() }.onSuccess { appConfig.value = it }
        }
    }
}
