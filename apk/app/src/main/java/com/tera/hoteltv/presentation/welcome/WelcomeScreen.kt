package com.tera.hoteltv.presentation.welcome
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tera.hoteltv.domain.model.AppConfig
import com.tera.hoteltv.domain.repository.AppConfigRepository
import com.tera.hoteltv.domain.repository.ConfigRepository
import com.tera.hoteltv.domain.repository.HotelProfileRepository
import com.tera.hoteltv.presentation.common.HotelBackground
import com.tera.hoteltv.presentation.common.formatDate
import com.tera.hoteltv.presentation.common.formatTime
import com.tera.hoteltv.presentation.common.rememberClock
import com.tera.hoteltv.presentation.theme.AccentGold
import com.tera.hoteltv.presentation.theme.TextSecondary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WelcomeUi(
    val title: String = "KHANSA RESORT",
    val subtitle: String = "Welcome to KHANSA RESORT",
    val backgroundUrl: String = "",
    val language: String = "id"
)

@HiltViewModel
class WelcomeViewModel @Inject constructor(
    private val appConfigRepository: AppConfigRepository,
    private val configRepository: ConfigRepository,
    private val hotelProfileRepository: HotelProfileRepository
) : ViewModel() {

    private val _ui = MutableStateFlow(WelcomeUi())
    val ui: StateFlow<WelcomeUi> = _ui

    init {
        viewModelScope.launch {
            val app = runCatching { appConfigRepository.getConfig() }.getOrDefault(AppConfig())
            val hotel = runCatching { hotelProfileRepository.getProfile().name }.getOrNull()
            val lang = runCatching { configRepository.config.first().language }.getOrDefault("id")
            fun khansaBrand(value: String): String = value
                .replace(Regex("(?i)Aston\\s+Canggu"), "KHANSA RESORT")
                .replace(Regex("(?i)Arta\\s+Hotel"), "KHANSA RESORT")
                .replace(Regex("(?i)Aston"), "KHANSA RESORT")

            _ui.value = WelcomeUi(
                title = khansaBrand(app.welcomeTitle).ifBlank { "KHANSA RESORT" },
                subtitle = khansaBrand(app.welcomeSubtitle).ifBlank {
                    "Welcome to ${khansaBrand(hotel ?: "KHANSA RESORT")}"
                },
                backgroundUrl = app.backgroundUrl,
                language = lang
            )
        }
    }

    fun toggleLanguage() {
        val next = if (_ui.value.language == "id") "en" else "id"
        _ui.value = _ui.value.copy(language = next)
        viewModelScope.launch {
            val cfg = configRepository.config.first()
            configRepository.save(cfg.copy(language = next))
        }
    }
}

/**
 * Welcome page shown after the launcher starts (per IPTV spec). Guest presses OK/Enter to
 * open the main menu; Left/Right switches the language. Purely remote-driven.
 */
@Composable
fun WelcomeScreen(
    onEnter: () -> Unit,
    viewModel: WelcomeViewModel = hiltViewModel()
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val now by rememberClock()
    val focus = remember0()

    HotelBackground(backgroundUrl = ui.backgroundUrl) {
        Box(
            Modifier
                .fillMaxSize()
                // Parent only handles language navigation. The OK button owns activation/focus.
                .onKeyEvent { e ->
                    if (e.type != KeyEventType.KeyDown) return@onKeyEvent false
                    when (e.key) {
                        Key.DirectionLeft, Key.DirectionRight -> { viewModel.toggleLanguage(); true }
                        else -> false
                    }
                }
        ) {
            // Top-right: date · weather · time (live)
            Row(
                modifier = Modifier.align(Alignment.TopEnd).padding(36.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(formatDate(now), color = Color.White, style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Cloud, null, tint = TextSecondary, modifier = Modifier.width(22.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("29°C", color = Color.White, style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    formatTime(now),
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Center-left: greeting
            Column(
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 56.dp),
            ) {
                Text(ui.title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text(
                    ui.subtitle,
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(28.dp))
                Text("Select language:", color = TextSecondary, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    LangChip("Bahasa Indonesia", ui.language == "id") { if (ui.language != "id") viewModel.toggleLanguage() }
                    LangChip("English", ui.language == "en") { if (ui.language != "en") viewModel.toggleLanguage() }
                }
            }

            // Footer hint
            Row(
                modifier = Modifier.align(Alignment.BottomStart).padding(36.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.KeyboardArrowLeft, null, tint = AccentGold, modifier = Modifier.width(26.dp))
                Icon(Icons.Filled.KeyboardArrowRight, null, tint = AccentGold, modifier = Modifier.width(26.dp))
                Spacer(Modifier.width(8.dp))
                Text("Pilih Bahasa", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.width(28.dp))
                Button(
                    onClick = { onEnter() },
                    modifier = Modifier
                        .height(72.dp)
                        .width(420.dp)
                        .focusRequester(focus)
                        .focusable()
                        .onKeyEvent { event ->
                            if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                            when (event.key) {
                                Key.Enter,
                                Key.NumPadEnter,
                                Key.DirectionCenter,
                                Key.ButtonA -> {
                                    onEnter()
                                    true
                                }
                                else -> false
                            }
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentGold,
                        contentColor = Color(0xFF101010)
                    )
                ) {
                    Text(
                        "OK - MASUK KE MENU UTAMA",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }

    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
}

@Composable
private fun remember0(): FocusRequester = androidx.compose.runtime.remember { FocusRequester() }

@Composable
private fun LangChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.height(52.dp),
        shape = RoundedCornerShape(26.dp),
        color = if (selected) Color(0xFF1A1A1A) else Color.Transparent,
        border = BorderStroke(1.dp, if (selected) AccentGold else Color.White.copy(alpha = 0.4f))
    ) {
        Box(Modifier.padding(horizontal = 22.dp), contentAlignment = Alignment.Center) {
            Text(
                label,
                color = if (selected) AccentGold else Color.White,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    }
}
