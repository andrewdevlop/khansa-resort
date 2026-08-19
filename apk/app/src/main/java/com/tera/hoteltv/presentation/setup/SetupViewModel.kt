package com.tera.hoteltv.presentation.setup

import android.content.Context
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tera.hoteltv.BuildConfig
import com.tera.hoteltv.domain.model.DeviceConfig
import com.tera.hoteltv.domain.repository.AuthRepository
import com.tera.hoteltv.domain.repository.ConfigRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class TestState { IDLE, TESTING, SUCCESS }

data class SetupForm(
    val step: Int = 0,
    val language: String = "id",
    val username: String = "",
    val password: String = "",
    val loginError: String? = null,
    val baseUrl: String = BuildConfig.DEFAULT_BASE_URL,
    val hotelCode: String = "",
    val testState: TestState = TestState.IDLE,
    val roomNumber: String = "",
    val roomType: String = "Deluxe Room",
    val deviceId: String = "",
    val deviceName: String = "",
    val saved: Boolean = false
) {
    val totalSteps get() = 6
}

@HiltViewModel
class SetupViewModel @Inject constructor(
    @ApplicationContext context: Context,
    private val authRepository: AuthRepository,
    private val configRepository: ConfigRepository
) : ViewModel() {

    val roomTypes = listOf("Deluxe Room", "Premier Suite", "Family Room")

    private val _form = MutableStateFlow(
        SetupForm(
            deviceId = runCatching {
                Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
            }.getOrNull().orEmpty().ifBlank { "unknown-device" }
        )
    )
    val form: StateFlow<SetupForm> = _form.asStateFlow()

    fun setLanguage(lang: String) = _form.update { it.copy(language = lang) }
    fun setUsername(v: String) = _form.update { it.copy(username = v, loginError = null) }
    fun setPassword(v: String) = _form.update { it.copy(password = v, loginError = null) }
    fun setBaseUrl(v: String) = _form.update { it.copy(baseUrl = v, testState = TestState.IDLE) }
    fun setHotelCode(v: String) = _form.update { it.copy(hotelCode = v) }
    fun setRoomNumber(v: String) = _form.update { it.copy(roomNumber = v.filter { c -> c.isDigit() }) }
    fun setRoomType(v: String) = _form.update { it.copy(roomType = v) }
    fun setDeviceName(v: String) = _form.update { it.copy(deviceName = v) }

    fun back() = _form.update { it.copy(step = (it.step - 1).coerceAtLeast(0)) }

    /** Advances through the wizard, gating step 1 (login) behind auth. */
    fun next() {
        val f = _form.value
        when (f.step) {
            1 -> viewModelScope.launch {
                val ok = authRepository.login(f.username, f.password)
                if (ok) _form.update { it.copy(step = it.step + 1, loginError = null) }
                else _form.update { it.copy(loginError = "Username atau password salah") }
            }
            else -> _form.update { it.copy(step = (it.step + 1).coerceAtMost(it.totalSteps - 1)) }
        }
    }

    fun testConnection() {
        viewModelScope.launch {
            _form.update { it.copy(testState = TestState.TESTING) }
            delay(1200) // mock: always succeeds; real path would ping baseUrl
            _form.update { it.copy(testState = TestState.SUCCESS) }
        }
    }

    fun finish() {
        viewModelScope.launch {
            val f = _form.value
            configRepository.save(
                DeviceConfig(
                    language = f.language,
                    baseUrl = f.baseUrl,
                    hotelCode = f.hotelCode,
                    roomNumber = f.roomNumber,
                    roomType = f.roomType,
                    deviceId = f.deviceId,
                    deviceName = f.deviceName,
                    isSetupComplete = true
                )
            )
            _form.update { it.copy(saved = true) }
        }
    }
}
