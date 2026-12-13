package com.etnet.storage.struct.fieldstruct;

/**
 * It will be added to BidAskSummaryQueueStruct
 * 
 * @classname : BidAskSummaryStruct.java
 * @author : Chris
 * @version :
 * @date : 2009-12-8
 */
public class BidAskSummaryStruct {

    private Integer spreadNo;
    private String askVolume;
    private String askNumber;
    private String askPrice;
    private String bidVolume;
    private String bidNumber;
    private String bidPrice;

    public Integer getSpreadNo() {
        return spreadNo;
    }

    public void setSpreadNo(Integer spreadNo) {
        this.spreadNo = spreadNo;
    }

    public String getAskVolume() {
        return askVolume;
    }

    public void setAskVolume(String askVolume) {
        this.askVolume = askVolume;
    }

    public String getAskNumber() {
        return askNumber;
    }

    public void setAskNumber(String askNumber) {
        this.askNumber = askNumber;
    }

    public String getBidVolume() {
        return bidVolume;
    }

    public void setBidVolume(String bidVolume) {
        this.bidVolume = bidVolume;
    }

    public String getBidNumber() {
        return bidNumber;
    }

    public void setBidNumber(String bidNumber) {
        this.bidNumber = bidNumber;
    }

    public String getAskPrice() {
        return askPrice;
    }

    public void setAskPrice(String askPrice) {
        this.askPrice = askPrice;
    }

    public String getBidPrice() {
        return bidPrice;
    }

    public void setBidPrice(String bidPrice) {
        this.bidPrice = bidPrice;
    }

    public String toString() {
        return "\t" + spreadNo + "\t" + askVolume + "\t " + askNumber + "\t " + bidVolume + "\t" + bidNumber + "\t"
                + bidPrice + "\t" + askPrice;
    }
}
