package com.tomevault.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.tomevault.app.ui.TomeVaultApp
import com.tomevault.app.ui.theme.TomeVaultTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TomeVaultTheme {
                TomeVaultApp()
            }
        }
    }
}
