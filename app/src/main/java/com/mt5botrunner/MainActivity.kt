package com.mt5botrunner
import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { MaterialTheme { GoldControlScreen() } } }
}
private data class BotStatus(val connected:Boolean=false,val state:String="NOT CONNECTED",val symbol:String="-",val balance:String="-",val equity:String="-",val positions:String="-",val updated:String="-")
private fun api(base:String,token:String,command:String?=null):JSONObject {
 val path=if(command==null) "/status" else "/command"
 val c=URL(base.trimEnd('/')+path).openConnection() as HttpURLConnection
 c.connectTimeout=5000;c.readTimeout=5000;c.requestMethod=if(command==null)"GET" else "POST"
 c.setRequestProperty("Authorization","Bearer $token");c.setRequestProperty("Accept","application/json")
 if(command!=null){c.doOutput=true;c.setRequestProperty("Content-Type","application/json");c.outputStream.use{it.write(JSONObject().put("command",command).toString().toByteArray())}}
 return try { val code=c.responseCode;val stream=if(code in 200..299)c.inputStream else c.errorStream;val body=stream?.bufferedReader()?.use{it.readText()}?:"{}";if(code !in 200..299)throw IllegalStateException("HTTP $code: $body");JSONObject(body) } finally { c.disconnect() }
}
@Composable private fun GoldControlScreen(){
 val context=LocalContext.current
 val prefs=remember{context.getSharedPreferences("gold_remote",Context.MODE_PRIVATE)}
 var address by remember{mutableStateOf(prefs.getString("address","")?:"")}
 var token by remember{mutableStateOf(prefs.getString("token","")?:"")}
 var status by remember{mutableStateOf(BotStatus())}
 var message by remember{mutableStateOf("Enter your laptop Tailscale URL and private bridge token.")}
 var busy by remember{mutableStateOf(false)}
 var confirmClose by remember{mutableStateOf(false)}
 val scope=rememberCoroutineScope()
 suspend fun refresh(){
  if(address.isBlank()||token.isBlank())return
  try{
   val j=withContext(Dispatchers.IO){api(address,token)}
   status=BotStatus(j.optBoolean("connected"),j.optString("state","UNKNOWN"),j.optString("symbol","-"),j.optString("balance","-"),j.optString("equity","-"),j.optString("open_positions","-"),j.optString("updated","-"))
   message=if(status.connected)"EA heartbeat received from laptop." else "Bridge reachable, but EA heartbeat missing. Check MT5 and the attached EA."
  }catch(e:Exception){status=BotStatus();message=e.message?:"Connection failed. Check Tailscale, URL, token and laptop agent."}
 }
 suspend fun send(cmd:String){
  if(address.isBlank()||token.isBlank()){message="Save laptop URL and token first.";return}
  busy=true
  try{val j=withContext(Dispatchers.IO){api(address,token,cmd)};message="Command accepted: "+j.optString("command")+". Waiting for EA acknowledgement.";delay(700);refresh()}
  catch(e:Exception){message=e.message?:"Command failed."}finally{busy=false}
 }
 LaunchedEffect(address,token){while(true){refresh();delay(5000)}}
 if(confirmClose)AlertDialog(
  onDismissRequest={confirmClose=false},
  title={Text("Emergency close EA trades?")},
  text={Text("This disables new entries and asks MT5 to close positions opened by this EA only. Manual trades are not affected.")},
  confirmButton={TextButton(onClick={confirmClose=false;scope.launch{send("CLOSE_ALL")}}){Text("CONFIRM CLOSE")}},
  dismissButton={TextButton(onClick={confirmClose=false}){Text("Cancel")}}
 )
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(13.dp)){
  Text("GOLD REMOTE CONTROL",style=MaterialTheme.typography.headlineSmall)
  Text("XAUUSD • MetaTrader 5 • Deriv")
  Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
   Text(if(status.connected)"EA HEARTBEAT ONLINE" else "EA NOT CONFIRMED",style=MaterialTheme.typography.titleMedium)
   Text("State: ${status.state}");Text("Symbol: ${status.symbol}")
   Text("Balance: ${status.balance}     Equity: ${status.equity}")
   Text("EA positions: ${status.positions}");Text("Updated: ${status.updated}")
  }}
  OutlinedTextField(address,{address=it},Modifier.fillMaxWidth(),label={Text("Laptop Tailscale URL")},placeholder={Text("http://100.x.x.x:8765")},singleLine=true)
  OutlinedTextField(token,{token=it},Modifier.fillMaxWidth(),label={Text("Private bridge token")},singleLine=true)
  Button(onClick={prefs.edit().putString("address",address.trim()).putString("token",token.trim()).apply();message="Connection details saved on this phone."},modifier=Modifier.fillMaxWidth()){Text("SAVE CONNECTION")}
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){
   Button(onClick={scope.launch{send("START")}},enabled=!busy,modifier=Modifier.weight(1f)){Text("START BOT")}
   OutlinedButton(onClick={scope.launch{send("STOP")}},enabled=!busy,modifier=Modifier.weight(1f)){Text("STOP NEW TRADES")}
  }
  Button(onClick={confirmClose=true},enabled=!busy,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=MaterialTheme.colorScheme.error)){Text("EMERGENCY STOP + CLOSE EA TRADES")}
  OutlinedButton(onClick={scope.launch{refresh()}},enabled=!busy,modifier=Modifier.fillMaxWidth()){Text("REFRESH STATUS")}
  Text(message,style=MaterialTheme.typography.bodySmall)
  Card(Modifier.fillMaxWidth()){Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
   Text("TRADING SAFETY",style=MaterialTheme.typography.titleMedium)
   Text("Risk per trade: 0.5% of equity")
   Text("Daily loss guard: 2% (blocks new entries)")
   Text("Strategy: EMA 20/50/200 + RSI + ADX + ATR on M5")
   Text("STOP leaves existing positions open with their SL/TP. Emergency close affects only this EA's positions.")
   Text("Demo-test first. Keep laptop, MT5 and Tailscale online. Never share the bridge token.")
  }}
 }
}
