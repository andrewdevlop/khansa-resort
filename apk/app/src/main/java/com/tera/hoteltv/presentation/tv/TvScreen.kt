package com.tera.hoteltv.presentation.tv

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tera.hoteltv.domain.model.TvChannel
import com.tera.hoteltv.domain.repository.TvChannelRepository
import com.tera.hoteltv.presentation.common.FocusableSurface
import com.tera.hoteltv.presentation.common.HeaderInfo
import com.tera.hoteltv.presentation.common.LoadingBox
import com.tera.hoteltv.presentation.common.MessageBox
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
class TvViewModel @Inject constructor(
    private val repository: TvChannelRepository
) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<TvChannel>>>(UiState.Loading)
    val state: StateFlow<UiState<List<TvChannel>>> = _state
    init {
        viewModelScope.launch {
            _state.value = runCatching { repository.getChannels() }
                .fold(
                    { if (it.isEmpty()) UiState.Error("Belum ada channel.") else UiState.Success(it) },
                    { UiState.Error(it.message ?: "Gagal memuat channel") }
                )
        }
    }
}

@Composable
fun TvScreen(
    header: HeaderInfo,
    onBack: () -> Unit,
    viewModel: TvViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ScreenScaffold("TV Channels", header.roomNumber, header.logoText, header.backgroundUrl, onBack = onBack) {
        when (val s = state) {
            is UiState.Loading -> LoadingBox()
            is UiState.Error -> MessageBox(s.message)
            is UiState.Success -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(s.data, key = { it.id }) { ch ->
                    ChannelRow(ch) { selectChannel(context, ch) }
                }
            }
        }
    }
}

/**
 * Live-TV switching logic. IPTV/streaming channels open via VIEW intent (ExoPlayer/other
 * player picks it up); tuner/HDMI channels attempt a TV-input switch. On mock hardware we
 * surface a Toast describing the action rather than failing silently.
 */
private fun selectChannel(context: android.content.Context, ch: TvChannel) {
    when {
        !ch.streamUrl.isNullOrBlank() -> {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(ch.streamUrl)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }.onFailure {
                Toast.makeText(context, "Streaming ${ch.channelName} (mock): ${ch.streamUrl}", Toast.LENGTH_SHORT).show()
            }
        }
        !ch.inputSourceId.isNullOrBlank() -> {
            // Real deployment: switch to the TV input for this channel.
            Toast.makeText(
                context,
                "Beralih ke input ${ch.inputSourceId} untuk ${ch.channelName}",
                Toast.LENGTH_SHORT
            ).show()
        }
        else -> Toast.makeText(context, "Channel ${ch.channelName} tidak tersedia", Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun ChannelRow(ch: TvChannel, onClick: () -> Unit) {
    FocusableSurface(onClick = onClick, modifier = Modifier.fillMaxWidth().height(84.dp)) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                ch.channelNumber.toString().padStart(2, '0'),
                color = AccentGold,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(64.dp)
            )
            NetworkImage(
                url = ch.logoUrl,
                modifier = Modifier.size(96.dp, 54.dp).clip(RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.width(20.dp))
            Column {
                Text(ch.channelName, color = Color.White, style = MaterialTheme.typography.titleMedium)
                Text(
                    if (!ch.streamUrl.isNullOrBlank()) "IPTV / Streaming" else "Input: ${ch.inputSourceId ?: "-"}",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
