@file:OptIn(ExperimentalFoundationApi::class)

package com.tera.hoteltv.presentation.common

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tera.hoteltv.presentation.theme.AccentGold
import com.tera.hoteltv.presentation.theme.SurfaceDark
import com.tera.hoteltv.presentation.theme.SurfaceFocused
import com.tera.hoteltv.presentation.theme.TextSecondary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Ticks once per second so the header clock is live. */
@Composable
fun rememberClock(): State<Long> = produceState(initialValue = System.currentTimeMillis()) {
    while (true) {
        value = System.currentTimeMillis()
        delay(1000L)
    }
}

fun formatTime(millis: Long): String =
    SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(millis))

fun formatDate(millis: Long): String =
    SimpleDateFormat("EEE, dd MMM yyyy", Locale("id", "ID")).format(Date(millis))

/**
 * Base focusable/clickable container for TV. Handles D-pad focus visuals (accent border +
 * subtle scale) and DPAD_CENTER click. `content` receives the current focus state.
 */
@Composable
fun FocusableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
    enabled: Boolean = true,
    content: @Composable (focused: Boolean) -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (focused) 1.05f else 1f, label = "focusScale")

    // Frosted, translucent surfaces so the hotel background shows through (reference style).
    val bg = if (focused) Color(0xE6222833) else Color(0x59121620)
    val borderColor = if (focused) AccentGold else Color(0x33FFFFFF)
    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(bg)
            .border(BorderStroke(if (focused) 3.dp else 1.dp, borderColor), shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
    ) {
        content(focused)
    }
}

/** Coil image with placeholder/error fallback — all imagery is URL-driven for admin/CMS. */
@Composable
fun NetworkImage(
    url: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: androidx.compose.ui.layout.ContentScale = androidx.compose.ui.layout.ContentScale.Crop
) {
    Box(modifier = modifier.background(Color(0xFF15171D)), contentAlignment = Alignment.Center) {
        if (url.isNullOrBlank()) {
            Icon(
                imageVector = Icons.Filled.BrokenImage,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(40.dp)
            )
        } else {
            AsyncImage(
                model = ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                    .data(url)
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/** Big home-grid tile with icon + label (matches the reference layout). */
@Composable
fun MenuTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    FocusableSurface(onClick = onClick, modifier = modifier) { focused ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (focused) AccentGold else Color.White,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Large featured home tile: big centered icon above label (reference "Hotel Profile" style). */
@Composable
fun FeaturedTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    FocusableSurface(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(18.dp)) { focused ->
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (focused) AccentGold else Color.White,
                modifier = Modifier.size(50.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** List/grid content card: image on top, title + info below. Used across content screens. */
@Composable
fun ContentCard(
    title: String,
    imageUrl: String?,
    subtitle: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    FocusableSurface(onClick = onClick, modifier = modifier) {
        Column(Modifier.fillMaxSize()) {
            NetworkImage(
                url = imageUrl,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            )
            Column(Modifier.padding(14.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** Auto-sliding, non-focusable promo banner (top-right on home). */
@Composable
fun BannerCarousel(
    imageUrls: List<String>,
    titles: List<String?>,
    modifier: Modifier = Modifier,
    intervalMs: Long = 6000L
) {
    if (imageUrls.isEmpty()) {
        Box(modifier.background(SurfaceDark))
        return
    }
    val index by produceState(initialValue = 0, imageUrls) {
        while (true) {
            delay(intervalMs)
            value = (value + 1) % imageUrls.size
        }
    }
    Box(modifier.clip(RoundedCornerShape(14.dp))) {
        Crossfade(targetState = index, label = "banner") { i ->
            Box(Modifier.fillMaxSize()) {
                NetworkImage(url = imageUrls[i], modifier = Modifier.fillMaxSize())
                titles.getOrNull(i)?.let { t ->
                    Text(
                        text = t,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .background(Color(0xAA000000))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

/** Footer marquee — auto-scrolls, never grabs D-pad focus. */
@Composable
fun TickerBar(items: List<String>, modifier: Modifier = Modifier) {
    val text = remember(items) { items.joinToString("      •      ") }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xCC000000))
            .padding(vertical = 8.dp, horizontal = 24.dp)
    ) {
        Text(
            text = if (text.isBlank()) "" else text,
            color = TextSecondary,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            modifier = Modifier.fillMaxWidth().basicMarquee(iterations = Int.MAX_VALUE)
        )
    }
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = AccentGold)
    }
}

@Composable
fun MessageBox(message: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(48.dp), contentAlignment = Alignment.Center) {
        Text(message, color = TextSecondary, style = MaterialTheme.typography.titleMedium)
    }
}
