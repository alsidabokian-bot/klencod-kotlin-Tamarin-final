package com.tamarin.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.tamarin.app.ui.navigation.AppRoot
import com.tamarin.app.ui.theme.TamarinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TamarinTheme {
                AppRoot()
            }
        }
    }
}