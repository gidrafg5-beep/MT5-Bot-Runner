# MT5 Bot Runner — XAUUSD Remote Control

This repository now includes a **Windows 10 MT5 Expert Advisor plus an Android remote-control companion** for XAUUSD (Gold). The laptop runs MT5 and the EA; the Android app sends START, STOP and emergency-close commands over a private Tailscale VPN.

## What is included
- Android Jetpack Compose control panel in app/ (status, START, STOP NEW TRADES, emergency close).
- Windows bridge in remote/agent/ (Python standard library; bearer-token authentication).
- MT5 EA in remote/EA/XAUUSD_Remote_Control_EA.mq5 (M5 EMA 20/50/200, RSI, ADX, ATR).
- Windows setup, firewall and demo-testing instructions in remote/README.md.
- Existing experimental on-device Android runtime research remains in docs/ and older bots/ sample source.

## Risk and safeguards
- EA default risk: 0.5% of account equity per trade.
- Daily equity loss guard: 2%; blocks new entries after threshold.
- Minimum broker volume and free-margin checks; if the minimum lot would exceed calculated risk, trade is skipped.
- One entry per broker day; one EA position at a time.
- EA starts STOPPED. The phone must explicitly send START.
- STOP blocks new entries but leaves existing EA trades protected by their stop-loss/take-profit.
- Emergency CLOSE_ALL disables new entries and closes positions matching this EA's symbol and magic number. It does not close manual trades.

## Security
The Android app is intended to connect to the laptop only through Tailscale. Do not expose port 8765 to the public internet or configure router port forwarding. Keep the generated bridge token private. The bridge uses HTTP inside Tailscale's encrypted VPN; it is not intended for public-network exposure.

## Build
Every push to main triggers GitHub Actions to build a debug APK named MT5-Bot-Runner-debug-apk. Download it from the successful workflow run's Artifacts section. The APK is a remote-control panel, not an MT5 trading terminal.

## Critical disclaimer
This is an uncompiled/unforward-tested starter until validated in MetaEditor and on a Deriv demo account. Verify symbol naming/suffix, tick and volume specifications, spread, stops level, market hours and remote commands. Slippage, gaps, commission and execution can make actual losses differ from the 0.5% estimate. No profitability or uptime is guaranteed. Do not use live funds until independent demo testing is complete.
