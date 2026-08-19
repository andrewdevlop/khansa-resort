package com.tera.hoteltv.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tera.hoteltv.presentation.theme.AccentGold
import com.tera.hoteltv.presentation.theme.HotelBg
import com.tera.hoteltv.presentation.theme.TextSecondary

/**
 * Persistent top bar. Room + date + signal + temperature + clock, with the clock/date
 * driven by [rememberClock] so they update live from the device.
 */
@Composable
fun HeaderBar(
    logo: String,
    roomNumber: String,
    modifier: Modifier = Modifier,
    temperatureC: Int = 29, // mock; wire to a weather API later
    signal: String = "N/A"
) {
    val now by rememberClock()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0x55000000))
            .padding(horizontal = 28.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = logo.uppercase(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = AccentGold
        )
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            HeaderChip("Room ${roomNumber.ifBlank { "-" }}", emphasize = true)
            HeaderChip(formatDate(now))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.SignalCellularAlt, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                HeaderChip(signal)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Thermostat, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(2.dp))
                HeaderChip("$temperatureC°C")
            }
            HeaderChip(formatTime(now), emphasize = true)
        }
    }
}

@Composable
private fun HeaderChip(text: String, emphasize: Boolean = false) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = if (emphasize) Color.White else TextSecondary,
        fontWeight = if (emphasize) FontWeight.SemiBold else FontWeight.Normal
    )
}

/**
 * Consistent sub-screen frame: header + back-labelled title row + content.
 * Every sub-screen looks the same and keeps the header visible per the brief.
 */
@Composable
fun ScreenScaffold(
    title: String,
    roomNumber: String,
    logo: String,
    backgroundUrl: String,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    HotelBackground(backgroundUrl = backgroundUrl, modifier = modifier) {
    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBar(logo = logo, roomNumber = roomNumber)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FocusableSurface(
                onClick = onBack,
                modifier = Modifier.height(44.dp)
            ) {
                Row(
                    Modifier.fillMaxHeight().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.ArrowBack, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Back", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(Modifier.width(20.dp))
            Text(title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
        }
        Box(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 28.dp).padding(top = 4.dp)) {
            content(PaddingValues(0.dp))
        }
    }
    }
}
