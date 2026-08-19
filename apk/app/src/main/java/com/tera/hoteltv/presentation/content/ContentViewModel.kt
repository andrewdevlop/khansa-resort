package com.tera.hoteltv.presentation.content

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tera.hoteltv.domain.model.ContentCategory
import com.tera.hoteltv.domain.model.ContentItem
import com.tera.hoteltv.domain.repository.ContentRepository
import com.tera.hoteltv.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContentViewModel @Inject constructor(
    private val repository: ContentRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<ContentItem>>>(UiState.Loading)
    val state: StateFlow<UiState<List<ContentItem>>> = _state.asStateFlow()

    private var loaded = false

    fun load(category: ContentCategory) {
        if (loaded) return
        loaded = true
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = runCatching { repository.getItems(category) }
                .fold(
                    onSuccess = { if (it.isEmpty()) UiState.Error("Belum ada data.") else UiState.Success(it) },
                    onFailure = { UiState.Error(it.message ?: "Gagal memuat data") }
                )
        }
    }
}
