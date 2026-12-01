#!/usr/bin/env python3
import json, os, secrets, threading, time, hmac
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
PORT=8765
BASE=Path(os.environ.get("APPDATA",str(Path.home())))/"MetaQuotes"/"Terminal"/"Common"/"Files"/"MT5BotRunner"
BASE.mkdir(parents=True,exist_ok=True)
CONFIG=Path(__file__).with_name("config.json")
if not CONFIG.exists(): CONFIG.write_text(json.dumps({"token":secrets.token_urlsafe(32)},indent=2),encoding="utf-8")
TOKEN=json.loads(CONFIG.read_text(encoding="utf-8"))["token"]
COMMAND=BASE/"command.txt"; STATUS=BASE/"status.txt"; ALLOWED={"START","STOP","CLOSE_ALL"}
class Handler(BaseHTTPRequestHandler):
 def log_message(self,fmt,*args): print("%s - %s"%(self.address_string(),fmt%args))
 def reply(self,code,obj):
  raw=json.dumps(obj).encode(); self.send_response(code); self.send_header("Content-Type","application/json"); self.send_header("Content-Length",str(len(raw))); self.send_header("Cache-Control","no-store"); self.end_headers(); self.wfile.write(raw)
 def auth(self): return hmac.compare_digest(self.headers.get("Authorization",""),"Bearer "+TOKEN)
 def do_GET(self):
  if not self.auth(): return self.reply(401,{"error":"unauthorized"})
  if self.path!="/status": return self.reply(404,{"error":"not_found"})
  data={"connected":False,"state":"WAITING_FOR_EA","symbol":"-","balance":"-","equity":"-","open_positions":"-","updated":"-"}
  try:
   p=dict(x.split("=",1) for x in STATUS.read_text(encoding="utf-8").splitlines() if "=" in x)
   if time.time()-float(p.get("epoch","0"))<15: data.update(connected=True,state=p.get("state","STOPPED"),symbol=p.get("symbol","-"),balance=p.get("balance","-"),equity=p.get("equity","-"),open_positions=p.get("positions","-"),updated=p.get("updated","-"))
  except (OSError,ValueError): pass
  self.reply(200,data)
 def do_POST(self):
  if not self.auth(): return self.reply(401,{"error":"unauthorized"})
  if self.path!="/command": return self.reply(404,{"error":"not_found"})
  try:
   n=int(self.headers.get("Content-Length","0"))
   if n>1000: return self.reply(413,{"error":"too_large"})
   cmd=json.loads(self.rfile.read(n) or b"{}").get("command","")
  except Exception: return self.reply(400,{"error":"bad_request"})
  if cmd not in ALLOWED: return self.reply(400,{"error":"invalid_command"})
  COMMAND.write_text(cmd,encoding="ascii"); self.reply(202,{"accepted":True,"command":cmd,"note":"EA must be running on XAUUSD M5 to receive command."})
 def do_OPTIONS(self): self.reply(405,{"error":"method_not_allowed"})
print("MT5 Bot Runner bridge on port",PORT)
print("Shared MT5 folder:",BASE)
print("PRIVATE TOKEN (paste into Android app; do not share):",TOKEN)
print("Use laptop Tailscale 100.x address. Do not public-port-forward.")
ThreadingHTTPServer(("0.0.0.0",PORT),Handler).serve_forever()
