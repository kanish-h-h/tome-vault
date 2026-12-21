package com.tomevault.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tomevault.app.ui.CoverPlaceholderBox
import com.tomevault.app.ui.ShelfHeader

@Composable
fun VaultScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "TomeVault",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 24.dp, bottom = 16.dp)
        )
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {}
        Spacer(Modifier.height(24.dp))
        Shelf(title = "Continue Listening")
        Shelf(title = "Recently Added")
        Shelf(title = "Series Folders")
        Shelf(title = "Podcasts", trailingSpace = false)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun Shelf(title: String, trailingSpace: Boolean = true) {
    Column {
        ShelfHeader(title = title)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CoverPlaceholderBox(modifier = Modifier.weight(1f))
            CoverPlaceholderBox(modifier = Modifier.weight(1f))
            CoverPlaceholderBox(modifier = Modifier.weight(1f))
        }
        if (trailingSpace) Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun SearchScreen(modifier: Modifier = Modifier) {
    com.tomevault.app.ui.PlaceholderScreen(
        title = "Search",
        subtitle = "Search folders and items — coming in Week 6",
        modifier = modifier
    )
}
