package com.etnet.storage.struct.fieldstruct;

/**
 * @classname : FutureDataStruct.java
 * @author : chris
 * @version :
 * @data : 2010-4-20
 */
public class FutureDepthStruct {

    private String bidPrice;
    private String bidQty;
    private String askPrice;
    private String askQty;
    private String spreadNo;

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

    public String getSpreadNo() {
        return spreadNo;
    }

    public void setSpreadNo(String spreadNo) {
        this.spreadNo = spreadNo;
    }

}
