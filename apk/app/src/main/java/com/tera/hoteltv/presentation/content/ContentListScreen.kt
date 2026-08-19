package com.tera.hoteltv.presentation.content

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tera.hoteltv.domain.model.ContentCategory
import com.tera.hoteltv.presentation.common.ContentCard
import com.tera.hoteltv.presentation.common.HeaderInfo
import com.tera.hoteltv.presentation.common.LoadingBox
import com.tera.hoteltv.presentation.common.MessageBox
import com.tera.hoteltv.presentation.common.ScreenScaffold
import com.tera.hoteltv.presentation.common.UiState

/**
 * One screen serves Restaurant, Facility and Nearby Place — they share the ContentItem
 * shape, so only the category/title differs.
 */
@Composable
fun ContentListScreen(
    title: String,
    category: ContentCategory,
    header: HeaderInfo,
    onBack: () -> Unit,
    viewModel: ContentViewModel = hiltViewModel()
) {
    LaunchedEffect(category) { viewModel.load(category) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    ScreenScaffold(title = title, roomNumber = header.roomNumber, logo = header.logoText, backgroundUrl = header.backgroundUrl, onBack = onBack) { pad ->
        when (val s = state) {
            is UiState.Loading -> LoadingBox()
            is UiState.Error -> MessageBox(s.message)
            is UiState.Success -> LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(s.data, key = { it.id }) { item ->
                    ContentCard(
                        title = item.name,
                        imageUrl = item.imageUrl,
                        subtitle = listOfNotNull(item.infoLine, item.location).firstOrNull(),
                        modifier = Modifier.aspectRatio(0.82f)
                    )
                }
            }
        }
    }
}
