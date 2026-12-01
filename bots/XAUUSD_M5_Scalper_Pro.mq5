// MT5 Bot Runner - XAUUSD M5 EA starter
// Demo-test and validate broker contract specifications before live use.
#property strict
#property version "1.00"
#include <Trade/Trade.mqh>
CTrade trade;
input double RiskPercent=0.5;
input int FastEMA=20, MidEMA=50, SlowEMA=200, RSIPeriod=14, ADXPeriod=14, ATRPeriod=14;
input double MinADX=20.0, ATRMultiplier=1.5, RiskReward=1.0;
input int MaxSpreadPoints=80, SlippagePoints=30;
input ulong MagicNumber=20261201;
input bool OneTradePerDay=true;
int hFast=INVALID_HANDLE,hMid=INVALID_HANDLE,hSlow=INVALID_HANDLE,hRSI=INVALID_HANDLE,hADX=INVALID_HANDLE,hATR=INVALID_HANDLE;
datetime lastBar=0;
int OnInit(){
 hFast=iMA(_Symbol,PERIOD_M5,FastEMA,0,MODE_EMA,PRICE_CLOSE); hMid=iMA(_Symbol,PERIOD_M5,MidEMA,0,MODE_EMA,PRICE_CLOSE); hSlow=iMA(_Symbol,PERIOD_M5,SlowEMA,0,MODE_EMA,PRICE_CLOSE);
 hRSI=iRSI(_Symbol,PERIOD_M5,RSIPeriod,PRICE_CLOSE); hADX=iADX(_Symbol,PERIOD_M5,ADXPeriod); hATR=iATR(_Symbol,PERIOD_M5,ATRPeriod);
 if(hFast==INVALID_HANDLE||hMid==INVALID_HANDLE||hSlow==INVALID_HANDLE||hRSI==INVALID_HANDLE||hADX==INVALID_HANDLE||hATR==INVALID_HANDLE) return INIT_FAILED;
 trade.SetExpertMagicNumber(MagicNumber); trade.SetDeviationInPoints(SlippagePoints); return INIT_SUCCEEDED;
}
void OnDeinit(const int reason){ if(hFast!=INVALID_HANDLE)IndicatorRelease(hFast); if(hMid!=INVALID_HANDLE)IndicatorRelease(hMid); if(hSlow!=INVALID_HANDLE)IndicatorRelease(hSlow); if(hRSI!=INVALID_HANDLE)IndicatorRelease(hRSI); if(hADX!=INVALID_HANDLE)IndicatorRelease(hADX); if(hATR!=INVALID_HANDLE)IndicatorRelease(hATR); }
bool ReadValue(int h,int buffer,double &v){ double a[]; ArraySetAsSeries(a,true); if(CopyBuffer(h,buffer,1,1,a)!=1)return false; v=a[0]; return true; }
bool NewBar(){ datetime t=iTime(_Symbol,PERIOD_M5,0); if(t==0||t==lastBar)return false; lastBar=t; return true; }
string DayKey(){ MqlDateTime d; TimeToStruct(TimeCurrent(),d); return "MT5BR_"+_Symbol+"_"+(string)MagicNumber+"_"+(string)d.year+"_"+(string)d.mon+"_"+(string)d.day; }
bool TradedToday(){ return OneTradePerDay && GlobalVariableCheck(DayKey()); }
bool HasOwnPosition(){ for(int i=PositionsTotal()-1;i>=0;i--){ ulong ticket=PositionGetTicket(i); if(ticket>0 && PositionGetString(POSITION_SYMBOL)==_Symbol && (ulong)PositionGetInteger(POSITION_MAGIC)==MagicNumber)return true; } return false; }
double LotsForRisk(double entry,double sl,ENUM_ORDER_TYPE type){
 double equity=AccountInfoDouble(ACCOUNT_EQUITY),money=equity*RiskPercent/100.0,ts=SymbolInfoDouble(_Symbol,SYMBOL_TRADE_TICK_SIZE),tv=SymbolInfoDouble(_Symbol,SYMBOL_TRADE_TICK_VALUE);
 double dist=MathAbs(entry-sl); if(equity<=0||money<=0||ts<=0||tv<=0||dist<=0)return 0;
 double raw=money/((dist/ts)*tv),step=SymbolInfoDouble(_Symbol,SYMBOL_VOLUME_STEP),minv=SymbolInfoDouble(_Symbol,SYMBOL_VOLUME_MIN),maxv=SymbolInfoDouble(_Symbol,SYMBOL_VOLUME_MAX);
 if(step<=0||raw<minv)return 0; double lots=MathMin(maxv,MathFloor(raw/step)*step); lots=NormalizeDouble(lots,2); double margin=0;
 if(lots<minv||!OrderCalcMargin(type,_Symbol,lots,entry,margin)||margin>AccountInfoDouble(ACCOUNT_MARGIN_FREE))return 0; return lots;
}
void OnTick(){
 if(_Period!=PERIOD_M5||!NewBar()||TradedToday()||HasOwnPosition())return;
 MqlTick q; if(!SymbolInfoTick(_Symbol,q))return; if(MaxSpreadPoints>0&&(q.ask-q.bid)/_Point>MaxSpreadPoints)return;
 double f,m,s,r,adx,atr; if(!ReadValue(hFast,0,f)||!ReadValue(hMid,0,m)||!ReadValue(hSlow,0,s)||!ReadValue(hRSI,0,r)||!ReadValue(hADX,0,adx)||!ReadValue(hATR,0,atr)||atr<=0||adx<MinADX)return;
 bool buy=f>m&&m>s&&r>50, sell=f<m&&m<s&&r<50; if(!buy&&!sell)return;
 double stop=MathMax(atr*ATRMultiplier,(double)SymbolInfoInteger(_Symbol,SYMBOL_TRADE_STOPS_LEVEL)*_Point+2*_Point);
 if(buy){ double entry=q.ask,sl=NormalizeDouble(entry-stop,_Digits),tp=NormalizeDouble(entry+stop*RiskReward,_Digits),lots=LotsForRisk(entry,sl,ORDER_TYPE_BUY); if(lots<=0)return; if(trade.Buy(lots,_Symbol,0,sl,tp,"MT5BR buy")&&trade.ResultRetcode()==TRADE_RETCODE_DONE)GlobalVariableSet(DayKey(),(double)TimeCurrent()); }
 else if(sell){ double entry=q.bid,sl=NormalizeDouble(entry+stop,_Digits),tp=NormalizeDouble(entry-stop*RiskReward,_Digits),lots=LotsForRisk(entry,sl,ORDER_TYPE_SELL); if(lots<=0)return; if(trade.Sell(lots,_Symbol,0,sl,tp,"MT5BR sell")&&trade.ResultRetcode()==TRADE_RETCODE_DONE)GlobalVariableSet(DayKey(),(double)TimeCurrent()); }
}
