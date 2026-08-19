package com.tera.hoteltv.presentation.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.tera.hoteltv.domain.repository.ConfigRepository
import com.tera.hoteltv.presentation.navigation.Routes
import com.tera.hoteltv.presentation.theme.AccentGold
import com.tera.hoteltv.presentation.theme.HotelBg
import com.tera.hoteltv.presentation.theme.TextSecondary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val configRepository: ConfigRepository
) : ViewModel() {
    // null = still deciding; otherwise the next route.
    private val _destination = MutableStateFlow<String?>(null)
    val destination: StateFlow<String?> = _destination

    init {
        viewModelScope.launch {
            delay(2500) // brief welcome, per spec (2–3s)
            val cfg = configRepository.config.first()
            _destination.value = if (cfg.isSetupComplete) Routes.WELCOME else Routes.SETUP
        }
    }
}

@Composable
fun SplashScreen(
    onDone: (String) -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val destination by viewModel.destination.collectAsStateWithLifecycle()

    LaunchedEffect(destination) {
        destination?.let(onDone)
    }

    Box(
        modifier = Modifier.fillMaxSize().background(HotelBg),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Filled.Business,
                contentDescription = null,
                tint = AccentGold,
                modifier = Modifier.size(96.dp)
            )
            Spacer(Modifier.height(20.dp))
            Text(
                "ASTON CANGGU",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.ui.graphics.Color.White
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Selamat Datang",
                style = MaterialTheme.typography.titleLarge,
                color = TextSecondary
            )
            Spacer(Modifier.height(36.dp))
            CircularProgressIndicator(color = AccentGold)
        }
    }
}
