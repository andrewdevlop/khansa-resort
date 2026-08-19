package com.tera.hoteltv.presentation.main

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tera.hoteltv.domain.model.ContentItem
import com.tera.hoteltv.presentation.common.BannerCarousel
import com.tera.hoteltv.presentation.common.HeaderInfo
import com.tera.hoteltv.presentation.common.HotelBackground
import com.tera.hoteltv.presentation.common.LoadingBox
import com.tera.hoteltv.presentation.common.NetworkImage
import com.tera.hoteltv.presentation.common.formatDate
import com.tera.hoteltv.presentation.common.formatTime
import com.tera.hoteltv.presentation.common.menuIconFor
import com.tera.hoteltv.presentation.common.rememberClock
import com.tera.hoteltv.presentation.theme.AccentGold
import com.tera.hoteltv.presentation.theme.TextSecondary

/**
 * Home screen — an immersive full-screen hotel background with a transparent top bar
 * (logo + greeting on the left, room + live clock on the right), contextual floating cards
 * (promo on the left, restaurant highlights on the right), a thin marquee ticker, and the
 * main menu rendered as a horizontal row of round, focus-scaling icons along the bottom.
 * Background image, menu order and icons all come from AppConfig / menu_config.json (admin).
 */
@Composable
fun MainMenuScreen(
    header: HeaderInfo,
    onOpen: (route: String) -> Unit,
    viewModel: MainViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val firstItem = remember { FocusRequester() }
    val now by rememberClock()

    HotelBackground(backgroundUrl = header.backgroundUrl) {
        if (state.loading) {
            LoadingBox()
        } else {
            Box(Modifier.fillMaxSize()) {

                // ── Top bar overlay ───────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth()
                        .padding(horizontal = 40.dp, vertical = 26.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            header.logoText.uppercase(),
                            color = AccentGold,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            buildString {
                                append("Selamat datang di ${header.hotelName}")
                                if (header.guestName.isNotBlank()) append(", ${header.guestName}")
                            },
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "Room ${header.roomNumber.ifBlank { "-" }}",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            formatTime(now),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.displayLarge
                        )
                        Text(formatDate(now), color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                // ── Bottom: round icon menu row ───────────────────────────────
                LazyRow(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(Color(0x66000000))
                        .padding(vertical = 16.dp),
                    contentPadding = PaddingValues(horizontal = 36.dp),
                    horizontalArrangement = Arrangement.spacedBy(26.dp)
                ) {
                    itemsIndexed(state.menu, key = { _, it -> it.id }) { index, item ->
                        CircleMenuItem(
                            icon = menuIconFor(item.icon),
                            label = item.label,
                            onClick = { onOpen(item.route) },
                            modifier = if (index == 0) Modifier.focusRequester(firstItem) else Modifier
                        )
                    }
                }
            }
        }
    }

    LaunchedEffect(state.loading, state.menu) {
        if (!state.loading && state.menu.isNotEmpty()) runCatching { firstItem.requestFocus() }
    }
}

/** Round menu icon that scales up + turns gold when focused (D-pad). Label sits below. */
@Composable
private fun CircleMenuItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (focused) 1.18f else 1f, label = "iconScale")

    Column(
        modifier = modifier.width(104.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(if (focused) AccentGold else Color(0x59121620))
                .border(2.dp, if (focused) AccentGold else Color(0x44FFFFFF), CircleShape)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (focused) Color.Black else Color.White,
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = label,
            color = if (focused) AccentGold else Color.White,
            fontWeight = if (focused) FontWeight.SemiBold else FontWeight.Normal,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

