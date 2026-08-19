package com.tera.hoteltv.presentation.hotelprofile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tera.hoteltv.domain.model.HotelProfile
import com.tera.hoteltv.domain.repository.HotelProfileRepository
import com.tera.hoteltv.presentation.common.HeaderInfo
import com.tera.hoteltv.presentation.common.LoadingBox
import com.tera.hoteltv.presentation.common.NetworkImage
import com.tera.hoteltv.presentation.common.ScreenScaffold
import com.tera.hoteltv.presentation.common.UiState
import com.tera.hoteltv.presentation.theme.AccentGold
import com.tera.hoteltv.presentation.theme.TextSecondary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HotelProfileViewModel @Inject constructor(
    private val repository: HotelProfileRepository
) : ViewModel() {
    private val _state = MutableStateFlow<UiState<HotelProfile>>(UiState.Loading)
    val state: StateFlow<UiState<HotelProfile>> = _state
    init {
        viewModelScope.launch {
            _state.value = runCatching { repository.getProfile() }
                .fold({ UiState.Success(it) }, { UiState.Error(it.message ?: "Gagal memuat") })
        }
    }
}

@Composable
fun HotelProfileScreen(
    header: HeaderInfo,
    onBack: () -> Unit,
    viewModel: HotelProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ScreenScaffold("Hotel Profile", header.roomNumber, header.logoText, header.backgroundUrl, onBack = onBack) {
        when (val s = state) {
            is UiState.Loading -> LoadingBox()
            is UiState.Error -> com.tera.hoteltv.presentation.common.MessageBox(s.message)
            is UiState.Success -> ProfileContent(s.data)
        }
    }
}

@Composable
private fun ProfileContent(p: HotelProfile) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Text(p.name, style = MaterialTheme.typography.displayLarge, color = Color.White, fontWeight = FontWeight.Bold)
        if (p.tagline.isNotBlank()) {
            Text(p.tagline, style = MaterialTheme.typography.titleMedium, color = AccentGold)
        }
        Spacer(Modifier.height(16.dp))

        // Gallery
        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(p.gallery) { url ->
                NetworkImage(
                    url = url,
                    modifier = Modifier.width(360.dp).height(202.dp).clip(RoundedCornerShape(12.dp))
                )
            }
        }
        Spacer(Modifier.height(20.dp))

        Text(p.description, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
        Spacer(Modifier.height(20.dp))

        // Highlights
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            p.highlights.take(5).forEach { h ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, null, tint = AccentGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(h, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(48.dp)) {
            InfoBlock("Kontak", listOf(p.phone, p.email, p.address))
            InfoBlock("Operasional", listOf("Check-in: ${p.checkInTime}", "Check-out: ${p.checkOutTime}", "Resepsionis: ${p.receptionHours}"))
        }
    }
}

@Composable
private fun InfoBlock(title: String, lines: List<String>) {
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium, color = AccentGold, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        lines.filter { it.isNotBlank() }.forEach {
            Text(it, style = MaterialTheme.typography.bodyLarge, color = Color.White)
        }
    }
}
