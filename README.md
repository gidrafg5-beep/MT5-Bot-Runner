# MT5 Bot Runner

An Android companion app scaffold and a MetaTrader 5 Expert Advisor source project.

## Included files
- Android app built with Kotlin and Jetpack Compose.
- `bots/XAUUSD_M5_Scalper_Pro.mq5`: XAUUSD M5 EA starter using EMA 20/50/200, RSI, ADX and ATR.
- Risk-based position sizing using symbol tick values, a broker minimum-volume guard, free-margin check, spread filter and one-trade-per-day guard.

## Important platform limitation
The official MetaTrader 5 Android app cannot execute desktop Expert Advisors. The EA must run inside MetaTrader 5 on Windows or a Windows VPS. The Android app currently provides a basic configuration screen only. It does not yet connect to a trading account or remotely control a VPS; that requires a separately built and secured bridge service.

## Build the Android app
Open this repository in Android Studio, create or add the Gradle wrapper for the installed Gradle version, then run `assembleDebug`. The APK should be produced at `app/build/outputs/apk/debug/app-debug.apk` after a successful build.

## Install the EA
Copy the MQ5 file into the terminal's `MQL5/Experts` folder on a Windows MT5 installation or VPS, open it in MetaEditor and compile it. Attach it to an XAUUSD M5 chart. Start on a demo account and verify the broker's symbol name, tick value, tick size, minimum lot, volume step, stop-distance rules and spread before considering live use.

The EA intentionally skips a trade if the calculated risk-based volume is below the broker minimum. A 0.5% setting does not guarantee a fixed loss: gaps, slippage, execution, contract specifications and trading costs can change outcomes. No win rate or profit is guaranteed.
