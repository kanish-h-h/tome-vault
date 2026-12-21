package com.tomevault.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlayArrow
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tomevault.app.ui.screens.PlayerScreen
import com.tomevault.app.ui.screens.SearchScreen
import com.tomevault.app.ui.screens.VaultScreen
import com.tomevault.app.ui.theme.TextDim

enum class TomeVaultDestination(val label: String, val icon: ImageVector) {
    Vault("Vault", Icons.Filled.LibraryBooks),
    Search("Search", Icons.Filled.Search),
    Player("Player", Icons.Filled.PlayCircle)
}

@Composable
fun TomeVaultApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination?.route?.let { route ->
        TomeVaultDestination.entries.firstOrNull { it.name == route }
    } ?: TomeVaultDestination.Vault

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NavHost(
            navController = navController,
            startDestination = TomeVaultDestination.Vault.name,
            modifier = Modifier.weight(1f)
        ) {
            composable(TomeVaultDestination.Vault.name) { VaultScreen() }
            composable(TomeVaultDestination.Search.name) { SearchScreen() }
            composable(TomeVaultDestination.Player.name) { PlayerScreen() }
        }
        MiniPlayer(
            onOpenPlayer = { navController.navigate(TomeVaultDestination.Player.name) },
            showProgress = currentDestination != TomeVaultDestination.Player
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            TomeVaultDestination.entries.forEach { destination ->
                NavigationBarItem(
                    selected = destination == currentDestination,
                    onClick = {
                        navController.navigate(destination.name) {
                            popUpTo(TomeVaultDestination.Vault.name) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        Icon(destination.icon, contentDescription = destination.label)
                    },
                    label = { Text(destination.label) },
                    alwaysShowLabel = true
                )
            }
        }
    }
}

@Composable
private fun MiniPlayer(onOpenPlayer: () -> Unit, showProgress: Boolean) {
    if (!showProgress) return
    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp)
        ) {
            Icon(
                Icons.AutoMirrored.Filled.PlayArrow,
                contentDescription = "Play",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                text = "Nothing playing yet",
                style = MaterialTheme.typography.bodyMedium,
                color = TextDim,
                modifier = Modifier.padding(start = 12.dp, top = 18.dp)
            )
        }
        LinearProgressIndicator(
            progress = { 0f },
            modifier = Modifier.fillMaxWidth().height(2.dp)
        )
    }
}
