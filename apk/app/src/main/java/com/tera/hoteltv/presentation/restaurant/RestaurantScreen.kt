package com.tera.hoteltv.presentation.restaurant

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tera.hoteltv.domain.model.ContentCategory
import com.tera.hoteltv.presentation.common.CategorizedContentScreen
import com.tera.hoteltv.presentation.common.HeaderInfo
import com.tera.hoteltv.presentation.common.TabPosition
import com.tera.hoteltv.presentation.content.ContentViewModel

/** Restaurant — category tabs on top (All Day Dining, Bar & Lounge, …) with square cards. */
@Composable
fun RestaurantScreen(
    header: HeaderInfo,
    onBack: () -> Unit,
    viewModel: ContentViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) { viewModel.load(ContentCategory.RESTAURANT) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    CategorizedContentScreen("Restaurant", header, onBack, state, TabPosition.TOP)
}

/** Nearby Place — category tabs on the left (Wisata, Kuliner, Belanja, Kesehatan) with a card grid. */
@Composable
fun NearbyScreen(
    header: HeaderInfo,
    onBack: () -> Unit,
    viewModel: ContentViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) { viewModel.load(ContentCategory.NEARBY) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    CategorizedContentScreen("Nearby Place", header, onBack, state, TabPosition.LEFT)
}

/** Facility — category tabs on the left (Rekreasi, Kebugaran & Spa, Layanan) with a card grid. */
@Composable
fun FacilityScreen(
    header: HeaderInfo,
    onBack: () -> Unit,
    viewModel: ContentViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) { viewModel.load(ContentCategory.FACILITY) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    CategorizedContentScreen("Facility", header, onBack, state, TabPosition.LEFT)
}
