package com.etnet.ui.futures.futurespricedepth.bean;

import com.etnet.storage.struct.fieldstruct.FutureDepthStruct;

public class DepthInfo {
    private String bidPrice;
    private String bidQty;
    private String askPrice;
    private String askQty;

    public String getBidPrice() {
        return bidPrice;
    }

    public void setBidPrice(String bidPrice) {
        this.bidPrice = bidPrice;
    }

    public String getBidQty() {
        return bidQty;
    }

    public void setBidQty(String bidQty) {
        this.bidQty = bidQty;
    }

    public String getAskPrice() {
        return askPrice;
    }

    public void setAskPrice(String askPrice) {
        this.askPrice = askPrice;
    }

    public String getAskQty() {
        return askQty;
    }

    public void setAskQty(String askQty) {
        this.askQty = askQty;
    }

    public void update(FutureDepthStruct depthStruct) {
        String askPrice = depthStruct.getAskPrice();
        if (askPrice != null)
            this.askPrice = askPrice;
        String bidPrice = depthStruct.getBidPrice();
        if (bidPrice != null)
            this.bidPrice = bidPrice;
        String bidQty = depthStruct.getBidQty();
        if (bidQty != null)
            this.bidQty = bidQty;
        String askQty = depthStruct.getAskQty();
        if (askQty != null)
            this.askQty = askQty;
    }

    public String toString() {
        return "askPrice:" + askPrice + "  bidPrice:" + bidPrice + "  bidQty:" + bidQty + "  askQty:" + askQty;
    }
}
