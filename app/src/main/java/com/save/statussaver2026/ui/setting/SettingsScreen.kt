package com.save.statussaver2026.ui.setting

import android.R.attr.data
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.save.statussaver2026.ui.resuableComponant.SettingsHeader
import com.save.statussaver2026.ui.resuableComponant.SettingsItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val appVersion = "1.0.0" // You can get this from BuildConfig

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Info") },

            )
        }
    ) { padding ->
        Column (
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

                // --- SECTION: APP INFO ---
                SettingsHeader(title = "Information")
                SettingsItem(
                    icon = Icons.Default.Info,
                    title = "How it works",
                    subtitle = "Open WhatsApp, view a status, then come here to save it."
                )
                SettingsItem(
                    icon = Icons.Default.LocationOn,
                    title = "Storage Location",
                    subtitle = "Pictures/StatusSaver"
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                // --- SECTION: ACTIONS ---
                SettingsHeader(title = "Actions")
                SettingsItem(
                    icon = Icons.Default.Share,
                    title = "Share App",
                    subtitle = "Invite friends to use Status Saver 2026",
                    onClick = { /* Implement App Sharing Intent */ }
                )
                SettingsItem(
                    icon = Icons.Default.Delete,
                    title = "Clear Cache",
                    subtitle = "Delete temporary thumbnail files",
                    onClick = {
                        Toast.makeText(context, "Cache Cleared", Toast.LENGTH_SHORT).show()
                    }
                )

                SettingsItem(
                    icon = Icons.Default.Lock,
                    title = "Privacy Policy",
                    subtitle = "View our data handling rules",
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data =
                                Uri.parse("https://lalitlande261.github.io/status-saver-privacy/")
                        }
                        context.startActivity(intent)
                    }
                )


                Text(
                    text = "Version $appVersion",
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

        }
    }
}