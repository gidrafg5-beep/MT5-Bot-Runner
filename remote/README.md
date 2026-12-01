# XAUUSD MT5 Remote Control (Windows 10 + Android)

Demo-first starter. The EA starts disabled. It trades only on an XAUUSD-named M5 chart, sizes risk at 0.5% of equity using OrderCalcProfit, checks minimum volume and free margin, limits to one entry per broker day, and stops new entries after a 2% daily equity drawdown. STOP prevents new entries. CLOSE_ALL disables trading and closes only positions matching this EA's symbol and magic number.

## Architecture
- MT5 EA reads/writes files in Common Files/MT5BotRunner.
- Windows Python bridge provides authenticated status/command endpoints on port 8765.
- Android companion app connects over Tailscale VPN. No public port forwarding.
- Never share the bearer token or put broker passwords in the app.

## Windows setup
1. Install MetaTrader 5 and sign in to a Deriv demo account.
2. Install Tailscale on laptop and Android; sign into the same Tailscale account.
3. Install Python 3.10+ on Windows with the Python launcher enabled.
4. Run remote/agent/start-agent.bat. First run creates config.json with a private token; keep it secret.
5. Open PowerShell as Administrator and run remote/agent/setup-firewall.ps1.
6. In MT5 press F4, open remote/EA/XAUUSD_Remote_Control_EA.mq5 in MetaEditor, compile, then attach the EA to the Deriv XAUUSD M5 chart. Enable Algo Trading. It remains STOPPED until START is sent.
7. Find the laptop's Tailscale 100.x address. In the Android app enter http://100.x.x.x:8765 and the token printed by the agent.
8. Test status, START, STOP and CLOSE ALL on demo. Check MT5 Experts/Journal logs and positions.

## Important limitations
- The Android APK is a remote control panel, not an MT5 terminal.
- Laptop, MT5 and Tailscale must remain online. Keep Windows awake.
- Bridge HTTP is safe only inside the encrypted Tailscale VPN. Do not public-port-forward port 8765.
- Risk is not guaranteed: slippage, gaps, commissions, execution and broker contract specifications can change actual loss.
- The daily loss stop blocks new entries but does not liquidate an open trade. Emergency close affects only this EA's positions.
- Source has not been compiled in MetaEditor or tested on Deriv. Verify symbol suffix, stops, volume step, market hours and all commands on demo before any live use.
