package com.tomevault.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tomevault.app.model.Book
import com.tomevault.app.model.Folder
import com.tomevault.app.ui.components.Bar
import com.tomevault.app.ui.components.Breadcrumb
import com.tomevault.app.ui.components.Cover
import com.tomevault.app.ui.components.GoldButton
import com.tomevault.app.ui.components.PanelButton
import com.tomevault.app.ui.components.TopBar
import com.tomevault.app.ui.theme.Background
import com.tomevault.app.ui.theme.Gold
import com.tomevault.app.ui.theme.GoldDim
import com.tomevault.app.ui.theme.Line
import com.tomevault.app.ui.theme.Panel
import com.tomevault.app.ui.theme.TextDim
import com.tomevault.app.ui.theme.TextPrimary

@Composable
fun FolderScreen(
    folder: Folder,
    onOpenBook: (Book) -> Unit,
    onPlay: (Book) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
    ) {
        TopBar(
            title = folder.name,
            sub = "${folder.count} items · ${folder.desc}",
            onBack = onBack,
            right = { Text(text = "⇅", color = Gold, fontSize = 13.sp) }
        )
        Breadcrumb(trail = listOf("AudioBooks", folder.name))
        Column(Modifier.padding(12.dp)) {
            folder.books.forEach { b ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .background(Panel, RoundedCornerShape(8.dp))
                        .border(1.dp, Line, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Cover(
                        book = b, width = 54, height = 82,
                        modifier = Modifier.clickable { onOpenBook(b) }
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = b.title,
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${b.author} · ${b.chapters.size} chapters",
                            color = TextDim,
                            fontSize = 9.sp,
                            fontStyle = FontStyle.Italic
                        )
                        Text(text = b.hours, color = GoldDim, fontSize = 8.5.sp)
                        Text(
                            text = b.desc,
                            color = TextDim,
                            fontSize = 8.sp,
                            fontStyle = FontStyle.Italic,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(6.dp))
                        Bar(progress = b.progress, height = 2)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GoldButton(
                                text = "▶ ${if (b.progress > 0f) "Resume" else "Play"}",
                                onClick = { onPlay(b) }
                            )
                            PanelButton(text = "Chapters", onClick = { onOpenBook(b) })
                        }
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .background(Panel, RoundedCornerShape(8.dp))
                    .border(1.dp, Line, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "FOLDER STRUCTURE",
                    color = TextDim,
                    fontSize = 8.sp,
                    letterSpacing = 1.sp,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "📁 AudioBooks/ (device root)",
                        color = Gold,
                        fontSize = 8.5.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "  📁 ${folder.name}/",
                        color = Gold,
                        fontSize = 8.5.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    folder.books.forEach { b ->
                        Text(
                            text = "    └─ 🎙 ${b.title}/ (${b.chapters.size} files)",
                            color = TextDim,
                            fontSize = 8.5.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}
