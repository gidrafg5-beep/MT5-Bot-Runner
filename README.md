# MT5 Bot Runner

**Project goal:** build an Android app that can run MetaTrader 5 Expert Advisors on the phone itself, without requiring the user to own or operate a separate PC or VPS.

## Important distinction

The official MetaTrader 5 Android app does not load or execute desktop Expert Advisors. An `.ex5` file is not an Android app and cannot be executed directly by Android.

The project is investigating an **on-device Windows compatibility runtime**: Wine plus x86/x64 translation (for example, the open-source Winlator/Box64 approach) to attempt to run the Windows MT5 terminal on Android. This is experimental. MetaQuotes documents Wine installation for desktop Linux, not Android. Winlator's published guidance emphasizes ARM64 and Vulkan-capable devices and recommends more memory for demanding workloads. Do not assume the Redmi A5 or any specific phone can run MT5 reliably until tested.

## Current repository contents

- Kotlin and Jetpack Compose Android app scaffold.
- Device diagnostics showing Android version, supported CPU ABIs, hardware identifier, total/available memory, and OpenGL ES version.
- EA file selection for `.mq5` and `.ex5` files, with a persisted Android file permission and saved selection.
- `bots/XAUUSD_M5_Scalper_Pro.mq5`: sample MQL5 EA source.
- The app does **not** currently compile or execute EAs, connect to Deriv, or place trades. The EA library currently saves a file reference; it is not a complete file-copy/import system.

## Development milestones

1. **Device/runtime feasibility:** inspect real device diagnostics and confirm ABI, memory, graphics APIs and available storage.
2. **Windows runtime proof of concept:** establish whether a compatible Windows environment can start on the target Android device without unsafe downloads or unsupported modifications.
3. **MT5 compatibility test:** install a legitimate MT5 Windows terminal inside that environment; verify launch, chart loading, Deriv demo connectivity and EA execution. Test long-running behavior separately.
4. **EA file manager:** implement safe file copying, validation, organization and transfer into the tested MT5 data directory.
5. **Runner interface:** add runtime status, launch/stop controls, logs, resource/battery status and recovery after Android suspends the app.
6. **Trading safeguards:** demo-only defaults, explicit risk limits, symbol/volume checks, duplicate-trade protection and emergency stop.
7. **Device testing and release:** test thermal load, network interruptions, Android background restrictions and long-running stability before any live-trading claim.

## Safety and reliability

- Never request or store a broker password in an unsecured form or in source code.
- Use demo accounts while testing. Do not enable live trading by default.
- Phone sleep, Android battery management, overheating, memory pressure and network loss can interrupt execution. A phone-based runner cannot promise VPS-like uptime.
- A configured risk percentage does not guarantee a fixed loss; slippage, gaps, execution and broker contract specifications matter.
- No win rate or profit is guaranteed.

## Build the Android app

The repository includes a GitHub Actions workflow that builds a debug APK on pushes to `main`. After a successful run, download the `MT5-Bot-Runner-debug-apk` artifact from the Actions run. The APK is not a trading runtime; it is the current app prototype.
