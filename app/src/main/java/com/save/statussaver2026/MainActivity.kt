package com.save.statussaver2026

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.save.statussaver2026.ui.root.MainScaffold
import com.save.statussaver2026.ui.theme.StatusSaver2026Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StatusSaver2026Theme {
                MainScaffold()
            }
        }
    }
}

