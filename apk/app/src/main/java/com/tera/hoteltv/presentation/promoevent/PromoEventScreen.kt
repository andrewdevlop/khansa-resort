package com.tera.hoteltv.presentation.promoevent

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tera.hoteltv.domain.model.ContentCategory
import com.tera.hoteltv.domain.model.ContentItem
import com.tera.hoteltv.domain.repository.ContentRepository
import com.tera.hoteltv.presentation.common.CategorizedContentScreen
import com.tera.hoteltv.presentation.common.HeaderInfo
import com.tera.hoteltv.presentation.common.TabPosition
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PromoEventState(
    val loading: Boolean = true,
    val promos: List<ContentItem> = emptyList(),
    val events: List<ContentItem> = emptyList()
)

@HiltViewModel
class PromoEventViewModel @Inject constructor(
    private val repository: ContentRepository
) : ViewModel() {
    private val _state = MutableStateFlow(PromoEventState())
    val state: StateFlow<PromoEventState> = _state
    init {
        viewModelScope.launch {
            val promos = runCatching { repository.getItems(ContentCategory.PROMO) }.getOrDefault(emptyList())
            val events = runCatching { repository.getItems(ContentCategory.EVENT) }.getOrDefault(emptyList())
            _state.value = PromoEventState(false, promos, events)
        }
    }
}

/** Promo & Event — two tabs on top ("Promo" / "Event"), square cards. Same style as Restaurant. */
@Composable
fun PromoEventScreen(
    header: HeaderInfo,
    onBack: () -> Unit,
    viewModel: PromoEventViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val categories = buildList {
        if (state.promos.isNotEmpty()) add("Promo" to state.promos)
        if (state.events.isNotEmpty()) add("Event" to state.events)
    }
    CategorizedContentScreen(
        title = "Promo & Event",
        header = header,
        onBack = onBack,
        loading = state.loading,
        error = null,
        categories = categories,
        tabPosition = TabPosition.TOP
    )
}
