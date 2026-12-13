package com.etnet.storage.struct.fieldstruct.chartstruct;

/**
 * @classname : ChartDataStruct4Warrant.java
 * @author : Rocky
 * @version :
 * @data : 2010-6-18
 */

public class ChartDataStruct4Warrant {// extends ChartMainStruct {

    String stockCode;
    String date;
    Double avgpricebuy;
    Long lpbuy;
    Double avgpricesell;
    Long lpsell;
    Long outstanding;
    double outstandingpercent;
    Long sharestraded;
    Long noofwar;
    Double iv;
    Double hv20;
    Double rs19;
    Double rsi14;
    Double underlyhv;
    Double close; // close

    // additional data. cal the field.
    Long others4Common;
    Long others4Further;

    Long furtherBuy;
    Long furtherSell;

    boolean isDraw = true; // true means this data should be drawn in the chart panel.

    public String getStockCode() {
        return stockCode;
    }

    public void setStockCode(String stockCode) {
        this.stockCode = stockCode;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Double getAvgpricebuy() {
        return avgpricebuy;
    }

    public void setAvgpricebuy(Double avgpricebuy) {
        this.avgpricebuy = avgpricebuy;
    }

    public Long getLpbuy() {
        return lpbuy;
    }

    public void setLpbuy(Long lpbuy) {
        this.lpbuy = lpbuy;
    }

    public Double getAvgpricesell() {
        return avgpricesell;
    }

    public void setAvgpricesell(Double avgpricesell) {
        this.avgpricesell = avgpricesell;
    }

    public Long getLpsell() {
        return lpsell;
    }

    public void setLpsell(Long lpsell) {
        this.lpsell = lpsell;
    }

    public Long getOutstanding() {
        return outstanding;
    }

    public void setOutstanding(Long outstanding) {
        this.outstanding = outstanding;
    }

    public double getOutstandingpercent() {
        return outstandingpercent;
    }

    public void setOutstandingpercent(double outstandingpercent) {
        this.outstandingpercent = outstandingpercent;
    }

    public Long getSharestraded() {
        return sharestraded;
    }

    public void setSharestraded(Long sharestraded) {
        this.sharestraded = sharestraded;
    }

    public Long getNoofwar() {
        return noofwar;
    }

    public void setNoofwar(Long noofwar) {
        this.noofwar = noofwar;
    }

    public Double getIv() {
        return iv;
    }

    public void setIv(Double iv) {
        this.iv = iv;
    }

    public Double getHv20() {
        return hv20;
    }

    public void setHv20(Double hv20) {
        this.hv20 = hv20;
    }

    public Double getRs19() {
        return rs19;
    }

    public void setRs19(Double rs19) {
        this.rs19 = rs19;
    }

    public Double getRsi14() {
        return rsi14;
    }

    public void setRsi14(Double rsi14) {
        this.rsi14 = rsi14;
    }

    public Double getUnderlyhv() {
        return underlyhv;
    }

    public void setUnderlyhv(Double underlyhv) {
        this.underlyhv = underlyhv;
    }

    public Double getClose() {
        return close;
    }

    public void setClose(Double close) {
        this.close = close;
    }

    public Long getOthers4Common() {
        return others4Common;
    }

    public void setOthers4Common(Long others4Common) {
        this.others4Common = others4Common;
    }

    public Long getOthers4Further() {
        return others4Further;
    }

    public void setOthers4Further(Long others4Further) {
        this.others4Further = others4Further;
    }

    public Long getFurtherBuy() {
        return furtherBuy;
    }

    public void setFurtherBuy(Long furtherBuy) {
        this.furtherBuy = furtherBuy;
    }

    public Long getFurtherSell() {
        return furtherSell;
    }

    public void setFurtherSell(Long furtherSell) {
        this.furtherSell = furtherSell;
    }

    public boolean isDraw() {
        return isDraw;
    }

    public void setDraw(boolean isDraw) {
        this.isDraw = isDraw;
    }
}