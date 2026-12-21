package com.tomevault.app.ui.screens

import android.content.Intent
import android.os.Environment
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.tomevault.app.ui.components.TopBar
import com.tomevault.app.ui.theme.Background
import com.tomevault.app.ui.theme.Gold
import com.tomevault.app.ui.theme.Line
import com.tomevault.app.ui.theme.Panel
import com.tomevault.app.ui.theme.TextDim
import com.tomevault.app.ui.theme.TextPrimary
import java.io.File

@Composable
fun FolderPickerScreen(
    onFolderChosen: (String) -> Unit
) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(Environment.isExternalStorageManager())
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPermission = Environment.isExternalStorageManager()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var current by rememberSaveable {
        mutableStateOf(Environment.getExternalStorageDirectory()?.absolutePath ?: "/storage/emulated/0")
    }
    val dirs = remember(current) {
        File(current).listFiles()?.filter { it.isDirectory && !it.name.startsWith(".") }
            ?.sortedBy { it.name.lowercase() } ?: emptyList()
    }

    Column(modifier = Modifier.fillMaxSize().background(Background)) {
        TopBar(
            title = "Choose your vault",
            sub = "Pick the folder that holds your audiobooks"
        )
        if (!hasPermission) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = "TomeVault needs permission to read your audio files. " +
                        "Grant \"All files access\" in the next screen, then come back.",
                    color = TextDim,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
                Spacer(Modifier.height(12.dp))
                com.tomevault.app.ui.components.GoldButton(
                    text = "GRANT PERMISSION",
                    onClick = {
                        try {
                            context.startActivity(Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
                        } catch (_: Exception) {
                            context.startActivity(Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                android.net.Uri.parse("package:${context.packageName}")))
                        }
                    }
                )
            }
        } else {
            Column(Modifier.padding(horizontal = 12.dp)) {
                Text(
                    text = current,
                    color = Gold,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                if (File(current).parentFile != null) {
                    Text(
                        text = "📁 ../",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { current = File(current).parent!! }
                            .padding(vertical = 10.dp)
                    )
                }
                LazyColumn {
                    items(dirs) { dir ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { current = dir.absolutePath }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = "📁", fontSize = 12.sp)
                            Text(
                                text = dir.name,
                                color = TextPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }
                    item {
                        if (dirs.isEmpty()) {
                            Text(
                                text = "No folders here.",
                                color = TextDim,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Panel, RoundedCornerShape(8.dp))
                        .border(1.dp, Line, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Use this folder as your vault?",
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "It becomes the single source of truth — scan happens now.",
                            color = TextDim,
                            fontSize = 8.5.sp
                        )
                    }
                    com.tomevault.app.ui.components.GoldButton(
                        text = "USE ${File(current).name.uppercase()}",
                        onClick = { onFolderChosen(current) }
                    )
                }
            }
        }
    }
}
