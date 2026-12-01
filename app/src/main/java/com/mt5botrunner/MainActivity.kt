package com.mt5botrunner

import android.app.ActivityManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { RunnerHome() } }
    }
}

private fun displayName(context: Context, uri: Uri): String? {
    return context.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null
    )?.use { cursor ->
        if (cursor.moveToFirst()) {
            cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
        } else null
    }
}

private fun gb(bytes: Long): String =
    String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))

@Composable
private fun RunnerHome() {
    val context = LocalContext.current
    val preferences = remember(context) {
        context.getSharedPreferences("ea_library", Context.MODE_PRIVATE)
    }
    val memoryInfo = remember(context) {
        ActivityManager.MemoryInfo().also { info ->
            (context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager)
                .getMemoryInfo(info)
        }
    }
    val glVersion = remember(context) {
        val raw = (context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager)
            .deviceConfigurationInfo.reqGlEsVersion
        "${raw shr 16}.${raw and 0xffff}"
    }

    var selectedUri by remember {
        mutableStateOf(preferences.getString("selected_ea_uri", null)?.let(Uri::parse))
    }
    var selectedName by remember {
        mutableStateOf(preferences.getString("selected_ea_name", null) ?: "No file selected")
    }
    var feedback by remember {
        mutableStateOf(
            if (selectedUri == null) "No EA file selected yet."
            else "Saved file reference restored. It has NOT been executed."
        )
    }

    val eaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) {
            feedback = "File selection cancelled."
        } else {
            val name = displayName(context, uri) ?: uri.lastPathSegment ?: "Selected file"
            val supported = name.lowercase().endsWith(".ex5") ||
                name.lowercase().endsWith(".mq5")

            if (!supported) {
                feedback = "Unsupported file. Please choose an .ex5 or .mq5 file."
            } else {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                    selectedUri = uri
                    selectedName = name
                    preferences.edit()
                        .putString("selected_ea_uri", uri.toString())
                        .putString("selected_ea_name", name)
                        .apply()
                    feedback = "File reference saved on this phone. The EA has NOT been executed."
                } catch (error: SecurityException) {
                    feedback = "Android did not allow lasting file access. Please select the file again when needed."
                }
            }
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
                Text("Device diagnostics", style = MaterialTheme.typography.titleLarge)
                Text("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                Text("Processor ABI: ${Build.SUPPORTED_ABIS.joinToString()}")
                Text("Hardware: ${Build.HARDWARE}")
                Text("Total memory: ${gb(memoryInfo.totalMem)}")
                Text("Available memory now: ${gb(memoryInfo.availMem)}")
                Text("OpenGL ES: $glVersion")
                Text(
                    "These readings help assess compatibility. OpenGL ES is not the same as Vulkan support."
                )
            }
        }

        Card {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("EA file library", style = MaterialTheme.typography.titleLarge)
                Text("Select an Expert Advisor file from your phone.")
                Button(
                    onClick = { eaPicker.launch(arrayOf("*/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Choose .ex5 or .mq5 file")
                }
                Text(selectedName, style = MaterialTheme.typography.bodyMedium)
                Text(feedback, style = MaterialTheme.typography.bodySmall)
                if (selectedUri != null) {
                    OutlinedButton(
                        onClick = {
                            selectedUri?.let { uri ->
                                try {
                                    context.contentResolver.releasePersistableUriPermission(
                                        uri,
                                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                                    )
                                } catch (_: SecurityException) { }
                            }
                            selectedUri = null
                            selectedName = "No file selected"
                            preferences.edit()
                                .remove("selected_ea_uri")
                                .remove("selected_ea_name")
                                .apply()
                            feedback = "Saved file reference cleared."
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Remove selected file")
                    }
                }
                Text(
                    "This saves access to the selected file. It does not compile or run the EA.",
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
                    "The next milestone is testing a compatible MT5 desktop runtime on Android. " +
                        "Wine/Winlator compatibility is experimental, and installation alone " +
                        "would not prove stable automated trading."
                )
            }
        }

        Card {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Trading safety", style = MaterialTheme.typography.titleLarge)
                Text("• This build cannot place trades.")
                Text("• Never enter your Deriv password into this prototype.")
                Text("• Any future runner must include demo testing, risk limits, and a stop control.")
                Text("• Phone sleep, heat, battery limits, and internet interruptions must be tested.")
            }
        }

        Text("MT5 Bot Runner • On-device development build")
    }
}
