package com.tera.hoteltv.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tera.hoteltv.BuildConfig
import com.tera.hoteltv.domain.model.DeviceConfig
import com.tera.hoteltv.domain.model.WifiInfo
import com.tera.hoteltv.domain.repository.ConfigRepository
import com.tera.hoteltv.domain.repository.WifiRepository
import com.tera.hoteltv.presentation.common.FocusableSurface
import com.tera.hoteltv.presentation.common.HeaderInfo
import com.tera.hoteltv.presentation.common.NetworkImage
import com.tera.hoteltv.presentation.common.ScreenScaffold
import com.tera.hoteltv.presentation.theme.AccentGold
import com.tera.hoteltv.presentation.theme.SurfaceDark
import com.tera.hoteltv.presentation.theme.TextSecondary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val ADMIN_PIN = "123456"

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val wifiRepository: WifiRepository,
    private val configRepository: ConfigRepository
) : ViewModel() {

    private val _wifi = MutableStateFlow<WifiInfo?>(null)
    val wifi: StateFlow<WifiInfo?> = _wifi

    val config: StateFlow<DeviceConfig> =
        configRepository.config.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DeviceConfig())

    init {
        viewModelScope.launch {
            _wifi.value = runCatching { wifiRepository.getWifi() }.getOrNull()
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch { configRepository.save(config.value.copy(language = lang)) }
    }

    fun verifyPin(pin: String) = pin == ADMIN_PIN

    /** Reset (logout) clears config so the app returns to the Setup Wizard. */
    fun resetDevice(onDone: () -> Unit) {
        viewModelScope.launch {
            configRepository.clear()
            onDone()
        }
    }
}

@Composable
fun SettingsScreen(
    header: HeaderInfo,
    onBack: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val wifi by viewModel.wifi.collectAsStateWithLifecycle()
    val config by viewModel.config.collectAsStateWithLifecycle()

    var pinAction by remember { mutableStateOf<String?>(null) } // "reset" | "logout" | null

    ScreenScaffold("Settings", header.roomNumber, header.logoText, header.backgroundUrl, onBack = onBack) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Language
            Section("Bahasa") {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Pill("Bahasa Indonesia", config.language == "id") { viewModel.setLanguage("id") }
                    Pill("English", config.language == "en") { viewModel.setLanguage("en") }
                }
            }

            // WIFI — large, readable from across the room
            Section("WIFI") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                    Column {
                        BigInfo("SSID", wifi?.ssid ?: "-")
                        Spacer(Modifier.height(12.dp))
                        BigInfo("Password", wifi?.password ?: "-")
                    }
                    wifi?.qrCodeUrl?.let { qr ->
                        NetworkImage(url = qr, modifier = Modifier.size(160.dp).clip(RoundedCornerShape(12.dp)))
                    }
                }
            }

            // Volume / brightness (informational on emulator)
            Section("Volume & Kecerahan") {
                Text(
                    "Gunakan tombol volume pada remote. Kecerahan diatur di pengaturan sistem TV.",
                    color = TextSecondary, style = MaterialTheme.typography.bodyLarge
                )
            }

            // About
            Section("Tentang Aplikasi") {
                BigInfo("Versi", "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                Spacer(Modifier.height(8.dp))
                BigInfo("Device ID", config.deviceId.ifBlank { "-" })
                Spacer(Modifier.height(8.dp))
                BigInfo("Hotel Code", config.hotelCode.ifBlank { "-" })
            }

            // Device setup / logout (PIN protected)
            Section("Perangkat") {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Pill("Setup Ulang Device", false) { pinAction = "reset" }
                    Pill("Logout", false) { pinAction = "logout" }
                }
            }
        }
    }

    if (pinAction != null) {
        PinDialog(
            onDismiss = { pinAction = null },
            onConfirm = { pin ->
                // Setting password is backend-configurable (AppConfig.settingPin, default 1234).
                if (pin == header.settingPin) {
                    pinAction = null
                    viewModel.resetDevice(onLoggedOut)
                }
            }
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(SurfaceDark).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = AccentGold, fontWeight = FontWeight.SemiBold)
        content()
    }
}

@Composable
private fun BigInfo(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = TextSecondary, modifier = Modifier.width(140.dp), style = MaterialTheme.typography.bodyLarge)
        Text(value, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Pill(label: String, selected: Boolean, onClick: () -> Unit) {
    FocusableSurface(onClick = onClick, modifier = Modifier.height(48.dp)) {
        Box(Modifier.fillMaxHeight().padding(horizontal = 22.dp), contentAlignment = Alignment.Center) {
            Text(
                label,
                color = if (selected) AccentGold else Color.White,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun PinDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Masukkan PIN Admin") },
        text = {
            OutlinedTextField(
                value = pin,
                onValueChange = { pin = it.filter { c -> c.isDigit() }.take(6) },
                label = { Text("PIN Admin (default: 1234)") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
            )
        },
        confirmButton = { TextButton(onClick = { onConfirm(pin) }) { Text("Konfirmasi") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
