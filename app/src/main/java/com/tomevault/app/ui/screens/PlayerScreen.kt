package com.tomevault.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tomevault.app.model.Book
import com.tomevault.app.model.SampleData
import com.tomevault.app.ui.components.Bar
import com.tomevault.app.ui.components.Cover
import com.tomevault.app.ui.components.TopBar
import com.tomevault.app.ui.theme.Background
import com.tomevault.app.ui.theme.Gold
import com.tomevault.app.ui.theme.GoldDim
import com.tomevault.app.ui.theme.Line
import com.tomevault.app.ui.theme.PanelRaised
import com.tomevault.app.ui.theme.Red
import com.tomevault.app.ui.theme.RedDeep
import com.tomevault.app.ui.theme.TextDim
import com.tomevault.app.ui.theme.TextPrimary
import com.tomevault.app.ui.theme.TrackDark
import kotlinx.coroutines.delay

@Composable
fun PlayerScreen(
    book: Book,
    chapterIndex: Int,
    onBack: () -> Unit
) {
    var playing by remember { mutableStateOf(true) }
    var pos by remember { mutableFloatStateOf(book.progress.takeIf { it > 0f } ?: 0.05f) }
    var showChapters by rememberSaveable { mutableStateOf(false) }
    var rate by remember { mutableFloatStateOf(1f) }
    var sleepMinutes by remember { mutableStateOf<Int?>(null) }
    var sleepLeft by remember { mutableIntStateOf(0) }
    val bookmarks = remember { mutableStateListOf<Pair<Int, Float>>() }
    val chapter = book.chapters[(chapterIndex - 1).coerceIn(0, book.chapters.lastIndex)]

    LaunchedEffect(playing) {
        while (playing) {
            delay(150)
            pos = if (pos >= 1f) 0f else pos + 0.002f
        }
    }
    LaunchedEffect(sleepMinutes) {
        if (sleepMinutes == null) return@LaunchedEffect
        sleepLeft = sleepMinutes ?: 0
        while (sleepLeft > 0) {
            delay(3000)
            sleepLeft -= 1
        }
        playing = false
        sleepMinutes = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1c1a14), Background)
                )
            )
    ) {
        TopBar(
            title = SampleData.findFolder(book.folderId)?.name ?: "",
            sub = "Now Playing",
            onBack = onBack,
            right = { Text(text = "⌄", color = TextDim, fontSize = 12.sp) }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(20.dp))
            Box {
                Cover(book = book, width = 170, height = 255)
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(CircleShape)
                        .background(Gold.copy(alpha = 0.08f))
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = book.title,
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center
            )
            Text(
                text = book.author,
                color = TextDim,
                fontSize = 10.sp,
                fontStyle = FontStyle.Italic
            )
            Spacer(Modifier.height(20.dp))
            SeekBar(progress = pos, onSeek = { pos = it })
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val seconds = (pos * 1800).toInt()
                Text(
                    text = "%d:%02d".format(seconds / 60, seconds % 60),
                    color = TextDim,
                    fontSize = 9.sp
                )
                Text(
                    text = chapter.t,
                    color = Gold,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(text = chapter.dur, color = TextDim, fontSize = 9.sp)
            }
            Spacer(Modifier.height(20.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text(text = "⟲15", color = TextDim, fontSize = 13.sp)
                Text(text = "⏮", color = Gold, fontSize = 17.sp)
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Red, RedDeep)))
                        .border(2.dp, Gold, CircleShape)
                        .clickable { playing = !playing },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (playing) "❚❚" else "▶",
                        color = TextPrimary,
                        fontSize = 20.sp
                    )
                }
                Text(text = "⏭", color = Gold, fontSize = 17.sp)
                Text(text = "15⟳", color = TextDim, fontSize = 13.sp)
            }
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .background(PanelRaised, RoundedCornerShape(4.dp))
                    .border(1.dp, Line, RoundedCornerShape(4.dp))
                    .clickable { showChapters = !showChapters }
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "☰ CHAPTERS ${if (showChapters) "▲" else "▼"}",
                    color = Gold,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                )
            }
            AnimatedVisibility(visible = showChapters) {
                Column(Modifier.fillMaxWidth()) {
                    book.chapters.forEach { c ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (c.n == chapter.n) Gold.copy(alpha = 0.07f) else Color.Transparent)
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (c.n == chapter.n) "▶" else c.n.toString(),
                                color = if (c.n == chapter.n) Gold else GoldDim,
                                fontSize = 8.5.sp,
                                modifier = Modifier.width(16.dp)
                            )
                            Text(
                                text = c.t,
                                color = if (c.n == chapter.n) TextPrimary else TextDim,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(text = c.dur, color = TextDim, fontSize = 8.5.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                UtilityBox(
                    label = "RATE",
                    value = String.format("%.2f×", rate),
                    active = true,
                    onClick = { rate = if (rate >= 2f) 1f else rate + 0.25f }
                )
                UtilityBox(
                    label = "SLEEP",
                    value = if (sleepMinutes != null) "${sleepLeft}m" else "OFF",
                    active = sleepMinutes != null,
                    onClick = {
                        sleepMinutes = when (sleepMinutes) {
                            null -> 15
                            15 -> 30
                            30 -> 60
                            60 -> 5
                            else -> null
                        }
                    }
                )
                UtilityBox(
                    label = "BOOKMARK",
                    value = if (bookmarks.isEmpty()) "☆" else "★ ${bookmarks.size}",
                    active = bookmarks.isNotEmpty(),
                    onClick = { bookmarks.add(chapter.n to pos) }
                )
            }
            if (bookmarks.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Column(Modifier.fillMaxWidth()) {
                    Text(
                        text = "BOOKMARKS",
                        color = TextDim,
                        fontSize = 8.sp,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    bookmarks.forEach { (ch, at) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = "★", color = Gold, fontSize = 9.sp)
                            Text(
                                text = "Ch. $ch · at ${(at * 100).toInt()}%",
                                color = TextPrimary,
                                fontSize = 9.5.sp
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SeekBar(progress: Float, onSeek: (Float) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(20.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onSeek((offset.x / size.width).coerceIn(0f, 1f))
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(TrackDark, RoundedCornerShape(3.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(5.dp)
                    .background(Brush.horizontalGradient(listOf(Red, Gold)))
            )
        }
    }
}

@Composable
private fun UtilityBox(label: String, value: String, active: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .background(PanelRaised, RoundedCornerShape(4.dp))
            .border(1.dp, Line, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = TextDim,
            fontSize = 6.5.sp,
            letterSpacing = 1.sp
        )
        Text(
            text = value,
            color = if (active) Gold else TextDim,
            fontSize = 10.sp
        )
    }
}
