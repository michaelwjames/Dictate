package net.devemperor.dictate.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.wear.compose.material.*

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SettingsScreen()
        }
    }
}

@Composable
fun SettingsScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var apiKey by remember { mutableStateOf(Preferences.getApiKey(context) ?: "") }
    var hapticFeedback by remember { mutableStateOf(Preferences.getHapticFeedback(context)) }

    Scaffold(
        vignette = { VignettePosition.TopAndBottom },
    ) {
        ScalingLazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text("API Key")
            }
            item {
                TextField(
                    value = apiKey,
                    onValueChange = {
                        apiKey = it
                        Preferences.setApiKey(context, it)
                    },
                    label = { Text("Groq API Key") }
                )
            }
            item {
                ToggleChip(
                    checked = hapticFeedback,
                    onCheckedChange = {
                        hapticFeedback = it
                        Preferences.setHapticFeedback(context, it)
                    },
                    label = { Text("Haptic Feedback") }
                )
            }
            item {
                Chip(
                    onClick = { /* TODO: Implement model selection */ },
                    label = { Text("AI Model") }
                )
            }
        }
    }
}
