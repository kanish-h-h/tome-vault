package com.tomevault.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tomevault.app.ui.theme.TextDim

@Composable
fun PlayerScreen(modifier: Modifier = Modifier) {
    var playing by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(1f) }
    var sleepMinutes by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Now Playing",
            style = MaterialTheme.typography.labelMedium,
            color = TextDim,
            modifier = Modifier.padding(top = 32.dp)
        )
        Text(
            text = "No book loaded",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 8.dp)
        )
        Spacer(Modifier.height(32.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "COVER", style = MaterialTheme.typography.labelMedium, color = TextDim)
        }
        Spacer(Modifier.height(32.dp))
        Slider(value = 0f, onValueChange = {}, modifier = Modifier.fillMaxWidth())
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "00:00", style = MaterialTheme.typography.labelMedium, color = TextDim)
            Text(text = "--:--", style = MaterialTheme.typography.labelMedium, color = TextDim)
        }
        Spacer(Modifier.height(16.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = {}) {
                Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous chapter")
            }
            IconButton(onClick = {}) {
                Icon(Icons.Filled.Replay10, contentDescription = "Back 15 seconds")
            }
            IconButton(onClick = { playing = !playing }) {
                Icon(
                    if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (playing) "Pause" else "Play",
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = {}) {
                Icon(Icons.Filled.SkipNext, contentDescription = "Next chapter")
            }
            IconButton(onClick = {}) {
                Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Chapters")
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            IconButton(onClick = { speed = if (speed >= 2f) 0.5f else speed + 0.25f }) {
                Icon(Icons.Filled.Speed, contentDescription = "Playback speed")
            }
            Text(
                text = String.format("%.2fx", speed),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            IconButton(onClick = { sleepMinutes = nextSleepOption(sleepMinutes) }) {
                Icon(Icons.Filled.Bedtime, contentDescription = "Sleep timer")
            }
            Text(
                text = sleepMinutes?.let { "$it min" } ?: "SLEEP",
                style = MaterialTheme.typography.labelMedium,
                color = TextDim
            )
            IconButton(onClick = {}) {
                Icon(Icons.Filled.Bookmark, contentDescription = "Add bookmark")
            }
        }
        Spacer(Modifier.height(24.dp))
        LinearProgressIndicator(
            progress = { 0f },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Bookmarks will be listed here",
            style = MaterialTheme.typography.labelMedium,
            color = TextDim,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

private fun nextSleepOption(current: Int?): Int? = when (current) {
    null -> 15
    15 -> 30
    30 -> 60
    60 -> 5
    else -> null
}
