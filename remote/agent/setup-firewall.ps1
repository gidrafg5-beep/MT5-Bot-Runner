New-NetFirewallRule -DisplayName "MT5 Bot Runner (Tailscale only)" -Direction Inbound -Action Allow -Protocol TCP -LocalPort 8765 -RemoteAddress 100.64.0.0/10 -Profile Any
Write-Host "Firewall rule created for Tailscale addresses only."
