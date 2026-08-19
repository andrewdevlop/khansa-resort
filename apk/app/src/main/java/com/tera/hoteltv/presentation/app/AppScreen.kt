package com.tera.hoteltv.presentation.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tera.hoteltv.domain.model.AppShortcut
import com.tera.hoteltv.domain.model.LaunchType
import com.tera.hoteltv.domain.repository.AppShortcutRepository
import com.tera.hoteltv.presentation.common.FocusableSurface
import com.tera.hoteltv.presentation.common.HeaderInfo
import com.tera.hoteltv.presentation.common.LoadingBox
import com.tera.hoteltv.presentation.common.MessageBox
import com.tera.hoteltv.presentation.common.NetworkImage
import com.tera.hoteltv.presentation.common.ScreenScaffold
import com.tera.hoteltv.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    private val repository: AppShortcutRepository
) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<AppShortcut>>>(UiState.Loading)
    val state: StateFlow<UiState<List<AppShortcut>>> = _state
    init {
        viewModelScope.launch {
            _state.value = runCatching { repository.getApps() }
                .fold(
                    { if (it.isEmpty()) UiState.Error("Belum ada aplikasi.") else UiState.Success(it) },
                    { UiState.Error(it.message ?: "Gagal memuat aplikasi") }
                )
        }
    }
}

@Composable
fun AppScreen(
    header: HeaderInfo,
    onBack: () -> Unit,
    viewModel: AppViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ScreenScaffold("App", header.roomNumber, header.logoText, header.backgroundUrl, onBack = onBack) {
        when (val s = state) {
            is UiState.Loading -> LoadingBox()
            is UiState.Error -> MessageBox(s.message)
            is UiState.Success -> LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(s.data, key = { it.id }) { app ->
                    AppTile(app) { launchApp(context, app) }
                }
            }
        }
    }
}

/**
 * Launch logic: if the package is installed, open it; otherwise, for webview_fallback apps
 * open the deep link (browser/WebView), else inform the guest it isn't installed.
 * This list is admin-controlled (apps.json), so hotels add/remove apps without an APK update.
 */
private fun launchApp(context: Context, app: AppShortcut) {
    val pm = context.packageManager
    val launch = runCatching { pm.getLaunchIntentForPackage(app.packageName) }.getOrNull()
    when {
        launch != null -> {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(launch) }
                .onFailure { Toast.makeText(context, "Tidak bisa membuka ${app.name}", Toast.LENGTH_SHORT).show() }
        }
        app.launchType == LaunchType.WEBVIEW_FALLBACK && !app.deepLinkUrl.isNullOrBlank() -> {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(app.deepLinkUrl)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }.onFailure {
                Toast.makeText(context, "${app.name}: ${app.deepLinkUrl}", Toast.LENGTH_SHORT).show()
            }
        }
        else -> Toast.makeText(context, "${app.name} belum terinstall di device ini", Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun AppTile(app: AppShortcut, onClick: () -> Unit) {
    FocusableSurface(onClick = onClick, modifier = Modifier.aspectRatio(1.3f)) {
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            NetworkImage(
                url = app.iconUrl,
                modifier = Modifier.size(72.dp)
            )
            androidx.compose.foundation.layout.Spacer(Modifier.size(12.dp))
            Text(
                app.name,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
