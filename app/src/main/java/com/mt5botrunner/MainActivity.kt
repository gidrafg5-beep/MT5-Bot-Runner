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
    var symbol by remember { mutableStateOf("XAUUSD") }
    var timeframe by remember { mutableStateOf("M5") }
    var risk by remember { mutableStateOf("0.5") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("MT5 Bot Runner", style = MaterialTheme.typography.headlineMedium)
        Text("Mobile companion for configuring and monitoring an MT5 Expert Advisor")
        Card { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Connection", style = MaterialTheme.typography.titleLarge)
            Text("Not connected to a trading server")
            Text("A secure Windows VPS bridge is required before remote monitoring or controls can work.")
        } }
        Card { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Bot configuration", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(symbol, { symbol = it }, label = { Text("Trading symbol") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(timeframe, { timeframe = it }, label = { Text("Timeframe") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(risk, { risk = it }, label = { Text("Risk per trade (%)") }, modifier = Modifier.fillMaxWidth())
            Text("Included strategy: EMA 20/50/200, RSI and ADX filters, ATR stop loss, 1:1 target.")
        } }
        Card { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Important", style = MaterialTheme.typography.titleLarge)
            Text("The official MT5 Android app cannot run desktop Expert Advisors. The included EA must run in MetaTrader 5 on Windows or a Windows VPS. This first app version is a configuration screen, not a live remote controller.")
        } }
        Text("Version 1.0.0")
    }
}
