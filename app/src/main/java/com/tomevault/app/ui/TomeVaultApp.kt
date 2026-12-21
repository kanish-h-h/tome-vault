package com.tomevault.app.ui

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tomevault.app.model.Book
import com.tomevault.app.ui.components.Bar
import com.tomevault.app.ui.components.Cover
import com.tomevault.app.ui.screens.BookScreen
import com.tomevault.app.ui.screens.FolderPickerScreen
import com.tomevault.app.ui.screens.FolderScreen
import com.tomevault.app.ui.screens.ListingScreen
import com.tomevault.app.ui.screens.PlayerScreen
import com.tomevault.app.ui.screens.SearchScreen
import com.tomevault.app.ui.screens.VaultScreen
import com.tomevault.app.ui.theme.Gold
import com.tomevault.app.ui.theme.GoldDim
import com.tomevault.app.ui.theme.Line
import com.tomevault.app.ui.theme.Panel
import com.tomevault.app.ui.theme.PanelRaised
import com.tomevault.app.ui.theme.TextDim
import com.tomevault.app.ui.theme.TextPrimary

enum class TomeVaultDestination(val label: String, val icon: ImageVector) {
    Vault("VAULT", Icons.Filled.LibraryBooks),
    Search("SEARCH", Icons.Filled.Search),
    Player("PLAYER", Icons.Filled.PlayArrow)
}

@Composable
fun TomeVaultApp(vm: LibraryViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "vault"
    val rootPath by vm.rootPath.collectAsState()
    val folders by vm.folders.collectAsState()
    val allBooks by vm.allBooks.collectAsState()
    val scanning by vm.scanning.collectAsState()
    var miniBookId by remember { mutableStateOf<String?>(null) }
    val miniBook = miniBookId?.let { id -> allBooks.firstOrNull { it.id == id } }

    fun openFolder(id: String) = navController.navigate("folder/$id")
    fun openBook(id: String) = navController.navigate("book/$id")
    fun play(book: Book, chapter: Int = 1) {
        miniBookId = book.id
        navController.navigate("player/${book.id}/$chapter") { launchSingleTop = true }
    }

    if (rootPath == null) {
        FolderPickerScreen(onFolderChosen = { vm.setRoot(it) })
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NavHost(
            navController = navController,
            startDestination = "vault",
            modifier = Modifier.weight(1f)
        ) {
            composable("vault") {
                VaultScreen(
                    vm = vm,
                    onOpenFolder = { openFolder(it.id) },
                    onOpenBook = { openBook(it.id) },
                    onPlay = { play(it) },
                    onListing = { navController.navigate("listing/$it") }
                )
            }
            composable(
                route = "listing/{title}",
                arguments = listOf(navArgument("title") { type = NavType.StringType })
            ) { entry ->
                val title = entry.arguments?.getString("title") ?: "All Items"
                ListingScreen(
                    title = title,
                    vm = vm,
                    onOpenBook = { openBook(it.id) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "folder/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                val folder = folders.firstOrNull { it.id == entry.arguments?.getString("id") }
                if (folder != null) {
                    FolderScreen(
                        folder = folder,
                        onOpenBook = { openBook(it.id) },
                        onPlay = { play(it) },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable(
                route = "book/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                val book = allBooks.firstOrNull { it.id == entry.arguments?.getString("id") }
                if (book != null) {
                    BookScreen(
                        book = book,
                        folderName = folders.firstOrNull { it.id == book.folderId }?.name ?: "",
                        onPlay = { b, ch -> play(b, ch) },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable(
                route = "player/{id}/{chapter}",
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType },
                    navArgument("chapter") { type = NavType.IntType }
                )
            ) { entry ->
                val book = allBooks.firstOrNull { it.id == entry.arguments?.getString("id") }
                if (book != null && book.chapters.isNotEmpty()) {
                    PlayerScreen(
                        book = book,
                        folderName = folders.firstOrNull { it.id == book.folderId }?.name ?: "",
                        chapterIndex = entry.arguments?.getInt("chapter") ?: 1,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable("search") {
                SearchScreen(
                    vm = vm,
                    onOpenFolder = { openFolder(it.id) },
                    onOpenBook = { openBook(it.id) }
                )
            }
        }

        if (scanning) {
            Text(
                text = "Scanning your vault…",
                color = Gold,
                fontSize = 9.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PanelRaised)
                    .padding(vertical = 6.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
        if (miniBook != null && currentRoute.startsWith("player").not()) {
            MiniPlayer(
                book = miniBook,
                onOpen = { play(miniBook) }
            )
        }
        NavigationBar(
            containerColor = PanelRaised,
            tonalElevation = 0.dp
        ) {
            TomeVaultDestination.entries.forEach { destination ->
                val selected = when (destination) {
                    TomeVaultDestination.Vault -> currentRoute == "vault"
                    TomeVaultDestination.Search -> currentRoute == "search"
                    TomeVaultDestination.Player -> currentRoute.startsWith("player")
                }
                val enabled = destination != TomeVaultDestination.Player || miniBook != null
                NavigationBarItem(
                    selected = selected,
                    enabled = enabled,
                    onClick = {
                        when (destination) {
                            TomeVaultDestination.Vault -> navController.navigate("vault") {
                                popUpTo("vault") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                            TomeVaultDestination.Search -> navController.navigate("search") {
                                popUpTo("vault") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                            TomeVaultDestination.Player -> miniBook?.let { play(it) }
                        }
                    },
                    icon = {
                        Icon(
                            destination.icon,
                            contentDescription = destination.label,
                            tint = if (selected) Gold else TextDim
                        )
                    },
                    label = {
                        Text(
                            text = destination.label,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = if (selected) Gold else TextDim
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun MiniPlayer(book: Book, onOpen: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().background(PanelRaised)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(PanelRaised, Panel)),
                    RoundedCornerShape(6.dp)
                )
                .border(1.dp, GoldDim, RoundedCornerShape(6.dp))
                .clickable(onClick = onOpen)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Cover(book = book, width = 32, height = 48)
            Column(Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    color = TextPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Bar(progress = if (book.progress > 0f) book.progress else 0.3f, height = 2)
            }
            Text(text = "▶", color = Gold, fontSize = 13.sp)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
    }
}
