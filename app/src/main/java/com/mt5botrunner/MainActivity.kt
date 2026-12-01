package com.mt5botrunner

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { RunnerHome() } }
    }
}

@Composable
private fun RunnerHome() {
    var selectedEa by remember { mutableStateOf<Uri?>(null) }
    var feedback by remember { mutableStateOf("No EA file selected yet.") }

    val eaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        selectedEa = uri
        feedback = if (uri == null) {
            "File selection cancelled."
        } else {
            "EA file selected. It has NOT been executed."
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("MT5 Bot Runner", style = MaterialTheme.typography.headlineMedium)
        Text("On-device Expert Advisor project")

        Card {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Your phone", style = MaterialTheme.typography.titleLarge)
                Text("Redmi A5 • Android 15 • 4 GB RAM")
                Text(
                    "We will test carefully whether an on-device MT5 runtime is practical on this hardware. " +
                        "The app itself can be developed independently of that runtime."
                )
            }
        }

        Card {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("EA file library", style = MaterialTheme.typography.titleLarge)
                Text("Choose an existing Expert Advisor file from your phone.")
                Button(
                    onClick = { eaPicker.launch(arrayOf("*/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Choose .ex5 or .mq5 file")
                }
                Text(
                    selectedEa?.lastPathSegment ?: "No file selected",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(feedback, style = MaterialTheme.typography.bodySmall)
                Text(
                    "Importing a file only selects it. This build does not compile or execute EAs yet.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Card {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Runtime status", style = MaterialTheme.typography.titleLarge)
                Text("Not available yet", color = MaterialTheme.colorScheme.error)
                Text(
                    "The next technical milestone is testing whether a compatible MT5 desktop terminal " +
                        "can run on this Android device. Wine/Winlator compatibility is experimental; " +
                        "successful installation would not guarantee reliable automated trading."
                )
            }
        }

        Card {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Trading safety", style = MaterialTheme.typography.titleLarge)
                Text("• No live trades can be placed by this build.")
                Text("• Never enter your Deriv password into this prototype.")
                Text("• Any future runner must include demo testing, risk limits, and a clear stop control.")
                Text("• Phone sleep, heat, battery limits, and internet interruptions must be tested.")
            }
        }

        Text("MT5 Bot Runner • On-device development build")
    }
}
