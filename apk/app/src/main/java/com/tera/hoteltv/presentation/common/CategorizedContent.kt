package com.tera.hoteltv.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tera.hoteltv.domain.model.ContentItem
import com.tera.hoteltv.presentation.theme.AccentGold

enum class TabPosition { TOP, LEFT }

/** Group items by their category (fallback: first tag), preserving first-seen order. */
fun List<ContentItem>.groupedByCategory(): List<Pair<String, List<ContentItem>>> =
    groupBy { it.category ?: it.tags.firstOrNull() ?: "Lainnya" }.toList()

/**
 * Reusable categorized browser: category tabs + a grid/row of square cards.
 * [TabPosition.TOP] = underline tabs on top with a horizontal card row (Restaurant, Promo & Event).
 * [TabPosition.LEFT] = a vertical tab column on the left with a card grid on the right (Nearby, Facility).
 */
@Composable
fun CategorizedContentScreen(
    title: String,
    header: HeaderInfo,
    onBack: () -> Unit,
    loading: Boolean,
    error: String?,
    categories: List<Pair<String, List<ContentItem>>>,
    tabPosition: TabPosition
) {
    var selected by remember { mutableIntStateOf(0) }

    ScreenScaffold(title, header.roomNumber, header.logoText, header.backgroundUrl, onBack = onBack) {
        when {
            loading -> LoadingBox()
            error != null -> MessageBox(error)
            categories.isEmpty() -> MessageBox("Belum ada data.")
            else -> {
                val idx = selected.coerceIn(0, categories.lastIndex)
                val items = categories[idx].second
                if (tabPosition == TabPosition.TOP) {
                    Column(Modifier.fillMaxSize().padding(top = 6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            categories.forEachIndexed { i, (cat, _) ->
                                UnderlineTab(cat, i == idx) { selected = i }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(items, key = { it.id }) { SquareContentCard(it, Modifier.width(250.dp)) }
                        }
                    }
                } else {
                    Row(Modifier.fillMaxSize().padding(top = 6.dp)) {
                        Column(
                            Modifier.width(260.dp).padding(end = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            categories.forEachIndexed { i, (cat, _) ->
                                SideTab(cat, i == idx) { selected = i }
                            }
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            contentPadding = PaddingValues(bottom = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            gridItems(items, key = { it.id }) { SquareContentCard(it, Modifier.fillMaxWidth()) }
                        }
                    }
                }
            }
        }
    }
}

/** Convenience overload: maps a [UiState] list into categories and renders the browser. */
@Composable
fun CategorizedContentScreen(
    title: String,
    header: HeaderInfo,
    onBack: () -> Unit,
    state: UiState<List<ContentItem>>,
    tabPosition: TabPosition
) {
    val loading = state is UiState.Loading
    val error = (state as? UiState.Error)?.message
    val categories = (state as? UiState.Success)?.data?.groupedByCategory().orEmpty()
    CategorizedContentScreen(title, header, onBack, loading, error, categories, tabPosition)
}

/** Horizontal tab: plain text with a gold underline when active. No rounded background. */
@Composable
private fun UnderlineTab(label: String, selected: Boolean, onSelect: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val active = selected || focused
    Column(
        modifier = Modifier
            .onFocusChanged { if (it.isFocused) onSelect() }
            .clickable(interactionSource = interaction, indication = null, onClick = onSelect)
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .width(IntrinsicSize.Max),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            label,
            color = if (active) AccentGold else Color.White,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(if (active) AccentGold else Color.Transparent)
        )
    }
}

/** Vertical (left) tab: text with a gold left accent bar when active. No rounded background. */
@Composable
private fun SideTab(label: String, selected: Boolean, onSelect: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val active = selected || focused
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { if (it.isFocused) onSelect() }
            .clickable(interactionSource = interaction, indication = null, onClick = onSelect)
            .background(if (focused) Color(0x22FFFFFF) else Color.Transparent)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.width(4.dp).height(26.dp)
                .background(if (active) AccentGold else Color.Transparent)
        )
        Spacer(Modifier.width(14.dp))
        Text(
            label,
            color = if (active) AccentGold else Color.White,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Square card: full-bleed photo with a tag chip and name/hours overlaid at the bottom. */
@Composable
fun SquareContentCard(item: ContentItem, modifier: Modifier = Modifier) {
    FocusableSurface(onClick = {}, modifier = modifier.aspectRatio(1f), shape = RoundedCornerShape(16.dp)) {
        Box(Modifier.fillMaxSize()) {
            NetworkImage(url = item.imageUrl, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color(0x00000000), Color(0x55000000), Color(0xF0000000)))
                )
            )
            item.tags.firstOrNull()?.let { tag ->
                Text(
                    tag,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AccentGold)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                Text(
                    item.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                item.infoLine?.let { info ->
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Schedule, null, tint = Color(0xFFE0E0E0), modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            info + (item.location?.let { "  ·  $it" } ?: ""),
                            color = Color(0xFFE0E0E0),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
