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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tomevault.app.model.Book
import com.tomevault.app.model.Folder
import com.tomevault.app.ui.components.Chip
import com.tomevault.app.ui.components.Cover
import com.tomevault.app.ui.components.TopBar
import com.tomevault.app.ui.theme.Background
import com.tomevault.app.ui.theme.Line
import com.tomevault.app.ui.theme.PanelRaised
import com.tomevault.app.ui.theme.GoldDim
import com.tomevault.app.ui.theme.TextDim
import com.tomevault.app.ui.theme.TextPrimary

@Composable
fun SearchScreen(
    vm: com.tomevault.app.ui.LibraryViewModel,
    onOpenFolder: (Folder) -> Unit,
    onOpenBook: (Book) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf("all") }
    val folders by vm.folders.collectAsState()
    val allBooks by vm.allBooks.collectAsState()
    val q = query.lowercase()
    val matchingFolders = folders.filter { f ->
        (type == "all" || f.type == type) && f.name.lowercase().contains(q)
    }
    val folderIds = matchingFolders.map { it.id }.toSet()
    val books = allBooks.filter { b ->
        (type == "all" || folders.firstOrNull { it.id == b.folderId }?.type == type) &&
            ("${b.title} ${b.author}").lowercase().contains(q) &&
            b.folderId !in folderIds
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
    ) {
        TopBar(title = "Search", sub = "Folders, books, chapters")
        Column(Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PanelRaised, RoundedCornerShape(6.dp))
                    .border(1.dp, Line, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "⌕", color = TextDim, fontSize = 11.sp)
                Spacer(Modifier.width(8.dp))
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    textStyle = TextStyle(color = TextPrimary, fontSize = 11.sp),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            Box {
                                Text(
                                    text = "Search your vault…",
                                    color = TextDim,
                                    fontSize = 11.sp
                                )
                                inner()
                            }
                        } else {
                            inner()
                        }
                    }
                )
            }
            Row(
                modifier = Modifier.padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Chip(label = "All", active = type == "all", onClick = { type = "all" })
                Chip(label = "Audiobooks", active = type == "audiobooks", onClick = { type = "audiobooks" })
                Chip(label = "Podcasts", active = type == "podcasts", onClick = { type = "podcasts" })
            }

            if (matchingFolders.isNotEmpty()) {
                SectionHeader("FOLDERS")
                matchingFolders.forEach { f ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenFolder(f) }
                            .padding(horizontal = 4.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = "📁", fontSize = 14.sp)
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = f.name,
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(text = f.desc, color = TextDim, fontSize = 8.5.sp)
                        }
                        Text(text = "❯", color = GoldDim, fontSize = 10.sp)
                    }
                }
            }

            if (books.isNotEmpty()) {
                SectionHeader("ITEMS")
                books.forEach { b ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenBook(b) }
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Cover(book = b, width = 38, height = 56)
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = b.title,
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${folders.firstOrNull { it.id == b.folderId }?.name} · ${b.author}",
                                color = TextDim,
                                fontSize = 8.5.sp,
                                fontStyle = FontStyle.Italic,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(text = "❯", color = GoldDim, fontSize = 10.sp)
                    }
                }
            }

            if (query.isNotEmpty() && matchingFolders.isEmpty() && books.isEmpty()) {
                Text(
                    text = "No matches in your vault.",
                    color = TextDim,
                    fontSize = 10.sp,
                    fontStyle = FontStyle.Italic,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(label: String) {
    Text(
        text = label,
        color = TextPrimary,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(vertical = 6.dp)
    )
}
