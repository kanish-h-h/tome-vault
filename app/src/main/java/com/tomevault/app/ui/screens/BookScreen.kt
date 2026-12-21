package com.tomevault.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tomevault.app.model.Book
import com.tomevault.app.model.SampleData
import com.tomevault.app.ui.components.CircleMarker
import com.tomevault.app.ui.components.Cover
import com.tomevault.app.ui.components.GoldButton
import com.tomevault.app.ui.components.TopBar
import com.tomevault.app.ui.theme.Background
import com.tomevault.app.ui.theme.Gold
import com.tomevault.app.ui.theme.GoldDim
import com.tomevault.app.ui.theme.Line
import com.tomevault.app.ui.theme.PanelRaised
import com.tomevault.app.ui.theme.TextDim
import com.tomevault.app.ui.theme.TextPrimary

@Composable
fun BookScreen(
    book: Book,
    onPlay: (Book, Int) -> Unit,
    onBack: () -> Unit
) {
    var tab by rememberSaveable { mutableStateOf("chapters") }
    val folder = SampleData.findFolder(book.folderId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
    ) {
        TopBar(
            title = folder?.name ?: "",
            sub = book.title,
            onBack = onBack,
            right = { Text(text = "♡", color = Gold, fontSize = 12.sp) }
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Cover(book = book, width = 140, height = 210)
            Spacer(Modifier.height(12.dp))
            Text(
                text = book.title,
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center
            )
            Text(
                text = "by ${book.author}",
                color = TextDim,
                fontSize = 10.sp,
                fontStyle = FontStyle.Italic
            )
            Text(
                text = "${book.hours} · ${book.chapters.size} CHAPTERS",
                color = GoldDim,
                fontSize = 8.5.sp,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = book.desc,
                color = TextDim,
                fontSize = 9.5.sp,
                fontStyle = FontStyle.Italic
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoldButton(
                    text = "▶ ${if (book.progress > 0f) "Resume" else "Play"}",
                    onClick = { onPlay(book, 1) },
                    modifier = Modifier.weight(1f)
                )
                PanelSquare(text = "↓")
                PanelSquare(text = "+")
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Line, RoundedCornerShape(4.dp)),
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                TabButton("chapters", "Chapters", tab, Modifier.weight(1f)) { tab = it }
                TabButton("info", "Info", tab, Modifier.weight(1f)) { tab = it }
            }
            if (tab == "chapters") {
                book.chapters.forEach { c ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlay(book, c.n) }
                            .padding(horizontal = 4.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircleMarker(text = c.n.toString())
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = c.t,
                                color = TextPrimary,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(text = c.dur, color = TextDim, fontSize = 8.5.sp)
                        }
                        Text(text = "▶", color = GoldDim, fontSize = 10.sp)
                    }
                }
            } else {
                Column(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    InfoRow("Narrator", "Various")
                    InfoRow("Description", book.desc)
                    InfoRow("Format", "MP3 · local files")
                    InfoRow("Source", "AudioBooks/ (device root)")
                    InfoRow("Imported", "Dec 2026")
                }
            }
        }
    }
}

@Composable
private fun PanelSquare(text: String) {
    Box(
        modifier = Modifier
            .background(PanelRaised, RoundedCornerShape(5.dp))
            .border(1.dp, Line, RoundedCornerShape(5.dp))
            .clickable {}
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Text(text = text, color = Gold, fontSize = 12.sp)
    }
}

@Composable
private fun TabButton(key: String, label: String, current: String, modifier: Modifier = Modifier, onSelect: (String) -> Unit) {
    val active = key == current
    Box(
        modifier = modifier
            .background(if (active) Background else PanelRaised)
            .clickable { onSelect(key) }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label.uppercase(),
            color = if (active) Gold else TextDim,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
private fun InfoRow(key: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = key.uppercase(),
            color = TextDim,
            fontSize = 9.sp,
            letterSpacing = 0.6.sp
        )
        Text(
            text = value,
            color = TextPrimary,
            fontSize = 10.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth(0.6f)
        )
    }
}
