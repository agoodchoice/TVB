package com.etnet.storage.struct.fieldstruct.transstruct;

/**
 * It's the filter that the TransCommand will send.
 * 
 * @classname : TransFilter.java
 * @author : Chris
 * @version :
 * @date : 2009-12-11
 */

public class TransFilter {

    String starttime = "00:00";
    String endtime = "23:59";
    int bidAskFlag;// 0(all),1(ask),2(bid)
    int tradeType;// 0(all),1(autoMatch),2(manualMatch)
    int volume;
    long turnover;
    int tradingPeriod;// 0,1,2

    public final static int TRADINGPERIOD_AFTERNOON = 2;
    public final static int TRADINGPERIOD_MORNING = 1;
    public final static int TRADINGPERIOD_WHOLEDAY = 0;

    public final static int BIDASK_ALLTYPE = 0;
    public final static int BIDASK_ASKTYPE = 2;
    public final static int BIDASK_BIDTYPE = 1;

    public final static int MATCH_All_TYPE = 0;
    public final static int MATCH_AUTO_TYPE = 1;
    public final static int MATCH_MANUAL_TYPE = 2;

    public int getBidAskFlag() {
        return bidAskFlag;
    }

    public String getEndtime() {
        return endtime;
    }

    // public int getStarttime() {
    // return starttime;
    // }

    public String getStarttime() {
        return starttime;
    }

    public int getTradeType() {
        return tradeType;
    }

    public int getTradingPeriod() {
        return tradingPeriod;
    }

    public long getTurnover() {
        return turnover;
    }

    public int getVolume() {
        return volume;
    }

    public void setBidAskFlag(int bidAskFlag) {
        this.bidAskFlag = bidAskFlag;
    }

    public void setEndtime(String endtime) {
        this.endtime = endtime;
    }

    public void setStarttime(String starttime) {
        this.starttime = starttime;
    }

    public void setTradeType(int tradeType) {
        this.tradeType = tradeType;
    }

    public void setTradingPeriod(int tradingPeriod) {
        this.tradingPeriod = tradingPeriod;
    }

    public void setTurnover(long turnover) {
        this.turnover = turnover * 1000;
    }

    public void setVolume(int volume) {
        this.volume = volume;
    }

    public boolean hasChanged() {
        if (starttime.equals("00:00") && endtime.endsWith("23:59") && bidAskFlag == 0 && tradeType == 0 && volume == 0
                && turnover == 0 && tradingPeriod == 0)
            return false;
        return true;
    }
}