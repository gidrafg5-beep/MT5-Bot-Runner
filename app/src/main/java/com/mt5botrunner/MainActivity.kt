package com.mt5botrunner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
    var broker by remember { mutableStateOf("Deriv") }
    var server by remember { mutableStateOf("") }
    var accountLogin by remember { mutableStateOf("") }
    var bridgeAddress by remember { mutableStateOf("") }
    var symbol by remember { mutableStateOf("XAUUSD") }
    var timeframe by remember { mutableStateOf("M5") }
    var risk by remember { mutableStateOf("0.5") }
    var feedback by remember { mutableStateOf("Connection is not configured.") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("MT5 Bot Runner", style = MaterialTheme.typography.headlineMedium)
        Text("Configure your MT5 setup from your phone.")

        Card {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Connection setup", style = MaterialTheme.typography.titleLarge)
                Text("Status: Not connected", color = MaterialTheme.colorScheme.error)
                OutlinedTextField(
                    value = broker,
                    onValueChange = { broker = it },
                    label = { Text("Broker") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = server,
                    onValueChange = { server = it },
                    label = { Text("MT5 server name (from Deriv)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = accountLogin,
                    onValueChange = { accountLogin = it },
                    label = { Text("MT5 account number (optional for setup)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = bridgeAddress,
                    onValueChange = { bridgeAddress = it },
                    label = { Text("Secure VPS bridge address (not available yet)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Text(
                    "This is a setup form only. A secure bridge service must be built and hosted before this app can connect to MT5.",
                    style = MaterialTheme.typography.bodySmall
                )
                Button(
                    onClick = {
                        feedback = when {
                            server.isBlank() -> "Enter the exact MT5 server name shown in your Deriv account."
                            else -> "Details noted on this screen only. No connection has been made or saved."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Check setup details") }
                Text(feedback, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Never enter your Deriv password or investor password in this starter app.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Card {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Bot configuration", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = symbol,
                    onValueChange = { symbol = it },
                    label = { Text("Trading symbol") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = timeframe,
                    onValueChange = { timeframe = it },
                    label = { Text("Timeframe") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = risk,
                    onValueChange = { risk = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                    label = { Text("Risk per trade (%)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Text("Requested setup: XAUUSD, M5, 0.5% risk. These fields do not place trades.")
                Text("EA strategy source in the repository: EMA 20/50/200, RSI and ADX filters, ATR stop loss.")
            }
        }

        Card {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("What is still needed", style = MaterialTheme.typography.titleLarge)
                Text("1. A Windows MT5 terminal or Windows VPS to run the Expert Advisor.")
                Text("2. A separately developed, secured bridge service.")
                Text("3. Testing with a Deriv demo account before any live use.")
                Text("The official MT5 Android app does not run desktop Expert Advisors. This app does not currently connect to a trading server or control a VPS.")
            }
        }
        Text("MT5 Bot Runner • Starter build")
    }
}
