package com.tomevault.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tomevault.app.model.Book
import com.tomevault.app.ui.components.Bar
import com.tomevault.app.ui.components.Breadcrumb
import com.tomevault.app.ui.components.Chip
import com.tomevault.app.ui.components.Cover
import com.tomevault.app.ui.components.TopBar
import com.tomevault.app.ui.theme.Background
import com.tomevault.app.ui.theme.Gold
import com.tomevault.app.ui.theme.TextDim
import com.tomevault.app.ui.theme.TextPrimary

@Composable
fun ListingScreen(
    title: String,
    vm: com.tomevault.app.ui.LibraryViewModel,
    onOpenBook: (Book) -> Unit,
    onBack: () -> Unit
) {
    var filter by rememberSaveable { mutableStateOf("all") }
    val folders by vm.folders.collectAsState()
    val allBooks by vm.allBooks.collectAsState()
    val books = allBooks.filter { b ->
        val folder = folders.firstOrNull { it.id == b.folderId }
        filter == "all" || folder?.type == filter || folder?.id == filter
    }

    Column(modifier = Modifier.fillMaxSize().background(Background)) {
        TopBar(
            title = title,
            sub = "${books.size} items · AudioBooks/",
            onBack = onBack,
            right = { Text(text = "⇅", color = Gold, fontSize = 13.sp) }
        )
        Breadcrumb(trail = listOf("AudioBooks", title))
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Chip(label = "All", active = filter == "all", onClick = { filter = "all" })
            folders.forEach { f ->
                Chip(label = f.name, active = filter == f.id, onClick = { filter = f.id })
            }
            Chip(label = "Audiobooks", active = filter == "audiobooks", onClick = { filter = "audiobooks" })
            Chip(label = "Podcasts", active = filter == "podcasts", onClick = { filter = "podcasts" })
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(books) { b ->
                Column(modifier = Modifier.clickable { onOpenBook(b) }) {
                    Cover(book = b, width = 104, height = 140)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = b.title,
                        color = TextPrimary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = folders.firstOrNull { it.id == b.folderId }?.name ?: "",
                        color = TextDim,
                        fontSize = 7.5.sp,
                        fontStyle = FontStyle.Italic,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Bar(progress = b.progress, height = 2)
                }
            }
        }
    }
}
