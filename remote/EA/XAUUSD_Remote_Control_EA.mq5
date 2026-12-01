#property strict
#property version "1.10"
#property description "XAUUSD M5 EMA/RSI/ADX/ATR EA with remote START/STOP/CLOSE_ALL bridge"
#include <Trade/Trade.mqh>
CTrade trade;
input double RiskPercent=0.5;
input int FastEMA=20, MidEMA=50, SlowEMA=200, RSIPeriod=14, ADXPeriod=14, ATRPeriod=14;
input double MinADX=20.0, ATRMultiplier=1.5, RiskReward=1.0;
input int MaxSpreadPoints=80, SlippagePoints=30;
input double MaxDailyLossPercent=2.0;
input ulong MagicNumber=20261201;
input bool OneTradePerDay=true;
input bool StartEnabled=false;
input int PollSeconds=2;
int hFast=INVALID_HANDLE,hMid=INVALID_HANDLE,hSlow=INVALID_HANDLE,hRSI=INVALID_HANDLE,hADX=INVALID_HANDLE,hATR=INVALID_HANDLE;
datetime lastBar=0; bool tradingEnabled=false; double dayStartEquity=0; int dayOfYear=-1;
string folder="MT5BotRunner";
int OnInit(){
 if(_Period!=PERIOD_M5){Print("Attach EA to M5 chart.");return INIT_PARAMETERS_INCORRECT;}
 if(StringFind(_Symbol,"XAUUSD")<0){Print("Attach to broker XAUUSD symbol.");return INIT_PARAMETERS_INCORRECT;}
 hFast=iMA(_Symbol,PERIOD_M5,FastEMA,0,MODE_EMA,PRICE_CLOSE); hMid=iMA(_Symbol,PERIOD_M5,MidEMA,0,MODE_EMA,PRICE_CLOSE); hSlow=iMA(_Symbol,PERIOD_M5,SlowEMA,0,MODE_EMA,PRICE_CLOSE);
 hRSI=iRSI(_Symbol,PERIOD_M5,RSIPeriod,PRICE_CLOSE); hADX=iADX(_Symbol,PERIOD_M5,ADXPeriod); hATR=iATR(_Symbol,PERIOD_M5,ATRPeriod);
 if(hFast==INVALID_HANDLE||hMid==INVALID_HANDLE||hSlow==INVALID_HANDLE||hRSI==INVALID_HANDLE||hADX==INVALID_HANDLE||hATR==INVALID_HANDLE)return INIT_FAILED;
 trade.SetExpertMagicNumber(MagicNumber); trade.SetDeviationInPoints(SlippagePoints); tradingEnabled=StartEnabled;
 ResetDailyEquity(); EventSetTimer(MathMax(1,PollSeconds)); WriteStatus(); return INIT_SUCCEEDED;
}
void OnDeinit(const int reason){EventKillTimer(); if(hFast!=INVALID_HANDLE)IndicatorRelease(hFast);if(hMid!=INVALID_HANDLE)IndicatorRelease(hMid);if(hSlow!=INVALID_HANDLE)IndicatorRelease(hSlow);if(hRSI!=INVALID_HANDLE)IndicatorRelease(hRSI);if(hADX!=INVALID_HANDLE)IndicatorRelease(hADX);if(hATR!=INVALID_HANDLE)IndicatorRelease(hATR);}
void OnTimer(){ReadRemoteCommand();CheckDailyReset();WriteStatus();}
void OnTick(){
 ReadRemoteCommand();CheckDailyReset();
 if(!tradingEnabled||DailyLossHit()||!NewBar()||TradedToday()||HasOwnPosition())return;
 MqlTick q;if(!SymbolInfoTick(_Symbol,q))return;if(MaxSpreadPoints>0&&(q.ask-q.bid)/_Point>MaxSpreadPoints)return;
 double f,m,s,r,adx,atr;if(!ReadValue(hFast,0,f)||!ReadValue(hMid,0,m)||!ReadValue(hSlow,0,s)||!ReadValue(hRSI,0,r)||!ReadValue(hADX,0,adx)||!ReadValue(hATR,0,atr)||atr<=0||adx<MinADX)return;
 bool buy=f>m&&m>s&&r>50,sell=f<m&&m<s&&r<50;if(!buy&&!sell)return;
 double stop=MathMax(atr*ATRMultiplier,(double)SymbolInfoInteger(_Symbol,SYMBOL_TRADE_STOPS_LEVEL)*_Point+2*_Point);
 if(buy)PlaceTrade(ORDER_TYPE_BUY,q.ask,stop);if(sell)PlaceTrade(ORDER_TYPE_SELL,q.bid,stop);
}
void ReadRemoteCommand(){
 int h=FileOpen(folder+"\\command.txt",FILE_READ|FILE_TXT|FILE_ANSI|FILE_COMMON);if(h==INVALID_HANDLE)return;
 string cmd=FileReadString(h);FileClose(h);FileDelete(folder+"\\command.txt",FILE_COMMON);
 if(cmd=="START"){tradingEnabled=true;Print("Remote START received.");}
 else if(cmd=="STOP"){tradingEnabled=false;Print("Remote STOP received; open trades retain SL/TP.");}
 else if(cmd=="CLOSE_ALL"){tradingEnabled=false;CloseOwnPositions();Print("Emergency stop: disabled and EA positions closed.");}
}
void WriteStatus(){
 FolderCreate(folder,FILE_COMMON);int h=FileOpen(folder+"\\status.txt",FILE_WRITE|FILE_TXT|FILE_ANSI|FILE_COMMON);if(h==INVALID_HANDLE)return;
 FileWrite(h,"state="+(tradingEnabled?"RUNNING":"STOPPED"));FileWrite(h,"symbol="+_Symbol);
 FileWrite(h,"balance="+DoubleToString(AccountInfoDouble(ACCOUNT_BALANCE),2));FileWrite(h,"equity="+DoubleToString(AccountInfoDouble(ACCOUNT_EQUITY),2));
 FileWrite(h,"positions="+IntegerToString(CountOwnPositions()));FileWrite(h,"epoch="+DoubleToString((double)TimeLocal(),0));FileWrite(h,"updated="+TimeToString(TimeLocal(),TIME_DATE|TIME_SECONDS));FileClose(h);
}
void ResetDailyEquity(){MqlDateTime d;TimeToStruct(TimeCurrent(),d);dayOfYear=d.day_of_year;dayStartEquity=AccountInfoDouble(ACCOUNT_EQUITY);}
void CheckDailyReset(){MqlDateTime d;TimeToStruct(TimeCurrent(),d);if(d.day_of_year!=dayOfYear)ResetDailyEquity();}
bool DailyLossHit(){if(MaxDailyLossPercent<=0||dayStartEquity<=0)return false;return AccountInfoDouble(ACCOUNT_EQUITY)<=dayStartEquity*(1.0-MaxDailyLossPercent/100.0);}
bool ReadValue(int h,int b,double &v){double a[];ArraySetAsSeries(a,true);if(CopyBuffer(h,b,1,1,a)!=1)return false;v=a[0];return true;}
bool NewBar(){datetime t=iTime(_Symbol,PERIOD_M5,0);if(t==0||t==lastBar)return false;lastBar=t;return true;}
string DayKey(){MqlDateTime d;TimeToStruct(TimeCurrent(),d);return "MT5BR_"+_Symbol+"_"+(string)MagicNumber+"_"+(string)d.year+"_"+(string)d.mon+"_"+(string)d.day;}
bool TradedToday(){return OneTradePerDay&&GlobalVariableCheck(DayKey());}
int CountOwnPositions(){int n=0;for(int i=PositionsTotal()-1;i>=0;i--){ulong t=PositionGetTicket(i);if(t>0&&PositionGetString(POSITION_SYMBOL)==_Symbol&&(ulong)PositionGetInteger(POSITION_MAGIC)==MagicNumber)n++;}return n;}
bool HasOwnPosition(){return CountOwnPositions()>0;}
void CloseOwnPositions(){for(int i=PositionsTotal()-1;i>=0;i--){ulong t=PositionGetTicket(i);if(t>0&&PositionGetString(POSITION_SYMBOL)==_Symbol&&(ulong)PositionGetInteger(POSITION_MAGIC)==MagicNumber)trade.PositionClose(t);}}
double LotsForRisk(ENUM_ORDER_TYPE type,double entry,double sl){
 double risk=AccountInfoDouble(ACCOUNT_EQUITY)*RiskPercent/100.0,loss=0;if(risk<=0||!OrderCalcProfit(type,_Symbol,1.0,entry,sl,loss)||loss>=0)return 0;
 double raw=risk/MathAbs(loss),step=SymbolInfoDouble(_Symbol,SYMBOL_VOLUME_STEP),minv=SymbolInfoDouble(_Symbol,SYMBOL_VOLUME_MIN),maxv=SymbolInfoDouble(_Symbol,SYMBOL_VOLUME_MAX);
 if(step<=0||raw<minv)return 0;double lots=NormalizeDouble(MathMin(maxv,MathFloor(raw/step)*step),8);double margin=0;
 if(lots<minv||!OrderCalcMargin(type,_Symbol,lots,entry,margin)||margin>AccountInfoDouble(ACCOUNT_MARGIN_FREE))return 0;return lots;
}
void PlaceTrade(ENUM_ORDER_TYPE type,double entry,double stop){
 double sl=NormalizeDouble(type==ORDER_TYPE_BUY?entry-stop:entry+stop,_Digits),tp=NormalizeDouble(type==ORDER_TYPE_BUY?entry+stop*RiskReward:entry-stop*RiskReward,_Digits);
 double lots=LotsForRisk(type,entry,sl);if(lots<=0){Print("Skipped: risk size below broker minimum or insufficient margin.");return;}
 bool ok=type==ORDER_TYPE_BUY?trade.Buy(lots,_Symbol,0,sl,tp,"MT5BR remote buy"):trade.Sell(lots,_Symbol,0,sl,tp,"MT5BR remote sell");
 if(ok&&(trade.ResultRetcode()==TRADE_RETCODE_DONE||trade.ResultRetcode()==TRADE_RETCODE_PLACED))GlobalVariableSet(DayKey(),(double)TimeCurrent());else Print("Order failed: ",trade.ResultRetcodeDescription());
}
