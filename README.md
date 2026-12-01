# MT5 Bot Runner

**Project goal:** build an Android app that can run MetaTrader 5 Expert Advisors on the phone itself, without requiring the user to own or operate a separate PC or VPS.

## Important distinction

The official MetaTrader 5 Android app does not load or execute desktop Expert Advisors. An `.ex5` file is not an Android app and cannot be executed directly by Android.

The project is therefore investigating an **on-device Windows compatibility runtime**: Wine plus x86/x64 translation (for example, the open-source Winlator/Box64 approach) to attempt to run the Windows MT5 terminal on supported Android devices. This is a research and compatibility target, not a working feature yet. Success with MT5, broker connectivity, Expert Advisors, and uninterrupted background execution must be demonstrated on real devices before it can be advertised.

## Current repository contents

- Android app scaffold built with Kotlin and Jetpack Compose.
- `bots/XAUUSD_M5_Scalper_Pro.mq5`: a sample MQL5 EA source file.
- A basic settings screen. It does **not** currently execute EAs, connect to Deriv, or control a trading terminal.

## Development milestones

1. **Device/runtime feasibility:** identify device CPU ABI, Android version, RAM and graphics support; build a proof of concept that starts a Windows environment on-device.
2. **MT5 compatibility test:** install a legitimate MT5 Windows terminal inside that environment; verify login to a Deriv demo account, chart loading, MetaEditor/EA installation and Strategy Tester where supported.
3. **EA file manager:** add safe import, storage, validation and management for `.mq5` and `.ex5` files. Do not promise that arbitrary EX5 files work until verified.
4. **Runner interface:** add runtime status, launch/stop controls, logs, resource/battery status and clear recovery after Android suspends the app.
5. **Trading safeguards:** demo-only defaults, explicit risk limits, symbol/volume checks, duplicate-trade protection and emergency stop.
6. **Device testing and release:** test supported phone models, thermal load, network interruptions, Android background restrictions and long-running stability before any live-trading claim.

## Safety and reliability

- Never request or store a broker password in an unsecured form or in source code.
- Use demo accounts while testing. Do not enable live trading by default.
- Phone sleep, Android battery management, overheating, memory pressure and network loss can interrupt execution. A phone-based runner cannot promise VPS-like uptime.
- A configured risk percentage does not guarantee a fixed loss; slippage, gaps, execution and broker contract specifications matter.
- No win rate or profit is guaranteed.

## Build the Android app

Open the repository in Android Studio, configure the Gradle wrapper for the project, then run `assembleDebug`. The APK is produced at `app/build/outputs/apk/debug/app-debug.apk` after a successful build.
