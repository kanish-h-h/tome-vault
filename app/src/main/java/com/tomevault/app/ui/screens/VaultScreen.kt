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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tomevault.app.model.Book
import com.tomevault.app.model.Folder
import com.tomevault.app.ui.components.Bar
import com.tomevault.app.ui.components.Cover
import com.tomevault.app.ui.components.GoldButton
import com.tomevault.app.ui.components.PanelButton
import com.tomevault.app.ui.theme.Background
import com.tomevault.app.ui.theme.Gold
import com.tomevault.app.ui.theme.Line
import com.tomevault.app.ui.theme.Panel
import com.tomevault.app.ui.theme.PanelRaised
import com.tomevault.app.ui.theme.Red
import com.tomevault.app.ui.theme.RedDeep
import com.tomevault.app.ui.theme.TextDim
import com.tomevault.app.ui.theme.TextPrimary
import com.tomevault.app.ui.theme.hsl

@Composable
fun VaultScreen(
    vm: com.tomevault.app.ui.LibraryViewModel,
    onOpenFolder: (Folder) -> Unit,
    onOpenBook: (Book) -> Unit,
    onPlay: (Book) -> Unit,
    onListing: (String) -> Unit
) {
    val folders by vm.folders.collectAsState()
    val allBooks by vm.allBooks.collectAsState()
    val cont = allBooks.filter { it.progress > 0f && it.progress < 1f }
    val featured = cont.firstOrNull()
    val recent = allBooks.take(5)
    val pods = allBooks.filter { b -> folders.firstOrNull { it.id == b.folderId }?.type == "podcasts" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
    ) {
        Header()
        featured?.let { FeaturedBanner(it, folderName = folders.firstOrNull { f -> f.id == it.folderId }?.name ?: "", onOpenBook = onOpenBook, onPlay = onPlay) }
        Shelf(title = "CONTINUE LISTENING", onView = { onListing("Continue Listening") }) {
            cont.forEach { b ->
                ShelfItem(b, subtitle = "${(b.progress * 100).toInt()}% · ${folders.firstOrNull { f -> f.id == b.folderId }?.name}") {
                    onOpenBook(b)
                }
            }
        }
        Shelf(title = "RECENTLY ADDED", onView = { onListing("Recently Added") }) {
            recent.forEach { b -> ShelfItem(b, subtitle = b.author) { onOpenBook(b) } }
        }
        Shelf(title = "SERIES FOLDERS", onView = { onListing("All Items") }) {
            folders.forEach { f -> FolderCard(f) { onOpenFolder(f) } }
        }
        Shelf(title = "PODCASTS", onView = { onListing("Podcasts") }) {
            pods.forEach { b ->
                ShelfItem(b, subtitle = "${b.chapters.size} episodes") { onOpenBook(b) }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun Header() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PanelRaised)
            .padding(horizontal = 12.dp)
            .padding(top = 12.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TOMEVAULT",
                color = Gold,
                letterSpacing = 3.sp,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(text = "≡", color = Gold, fontSize = 14.sp)
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel, RoundedCornerShape(6.dp))
                .border(1.dp, Line, RoundedCornerShape(6.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(text = "⌕  Search your vault…", color = TextDim, fontSize = 10.sp)
        }
    }
}

@Composable
private fun FeaturedBanner(book: Book, folderName: String, onOpenBook: (Book) -> Unit, onPlay: (Book) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .background(
                androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(hsl(book.hue, 0.35f, 0.16f), Background)
                ),
                RoundedCornerShape(10.dp)
            )
            .border(1.dp, Line, RoundedCornerShape(10.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Cover(book = book, width = 82, height = 122)
        Column(Modifier.weight(1f)) {
            Text(
                text = "▶ FEATURED · ${folderName.uppercase()}",
                color = Red,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = book.title,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Serif
            )
            Text(
                text = "${book.author} · ${book.hours}",
                color = TextDim,
                fontSize = 9.sp,
                fontStyle = FontStyle.Italic
            )
            Spacer(Modifier.height(8.dp))
            Bar(progress = book.progress, height = 2)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldButton(text = "▶ Resume", onClick = { onPlay(book) })
                PanelButton(text = "Details", onClick = { onOpenBook(book) })
            }
        }
    }
}

@Composable
private fun Shelf(title: String, onView: () -> Unit, content: @Composable () -> Unit) {
    Column(Modifier.padding(top = 16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            Text(
                text = "VIEW ALL ❯",
                color = Red,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onView)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun ShelfItem(book: Book, subtitle: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(86.dp)
            .clickable(onClick = onClick)
    ) {
        Cover(book = book, width = 86, height = 130)
        Spacer(Modifier.height(4.dp))
        Text(
            text = book.title,
            color = TextPrimary,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            color = TextDim,
            fontSize = 8.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FolderCard(folder: Folder, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(150.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .background(Panel, RoundedCornerShape(8.dp))
                .border(1.dp, Line, RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                folder.books.take(3).forEach { b ->
                    Box(Modifier.weight(1f)) {
                        Cover(book = b, width = 40, height = 80)
                    }
                }
            }
            Text(
                text = if (folder.type == "podcasts") "PODCAST" else "BOOKS",
                color = if (folder.type == "podcasts") TextPrimary else TextDim,
                fontSize = 6.sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .background(
                        if (folder.type == "podcasts") RedDeep else PanelRaised,
                        RoundedCornerShape(2.dp)
                    )
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "📁", fontSize = 10.sp)
            Spacer(Modifier.width(4.dp))
            Text(
                text = folder.name,
                color = TextPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        val avg = folder.books.sumOf { it.progress.toDouble() } / folder.count
        Text(
            text = "${folder.count} items · ${(avg * 100).toInt()}% done",
            color = TextDim,
            fontSize = 8.sp
        )
    }
}
