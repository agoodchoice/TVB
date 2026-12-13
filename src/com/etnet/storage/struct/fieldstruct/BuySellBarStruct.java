package com.etnet.storage.struct.fieldstruct;

/**
 * The struct is for formatting the data for BuySellForceBar. FieldID : 88
 * 
 * @classname : BuySellBarStruct.java
 * @author : Chris
 * @version :
 * @date : 2009-12-7
 */

public class BuySellBarStruct implements FieldStruct {

    private Double askPer;
    private Double bidPer;
    private Double askAMPer;
    private Double askPMPer;
    private Double bidAMPer;
    private Double bidPMPer;

    public Double getAskAMPer() {
        return askAMPer;
    }

    public Double getAskPer() {
        return askPer;
    }

    public Double getAskPMPer() {
        return askPMPer;
    }

    public Double getBidAMPer() {
        return bidAMPer;
    }

    public Double getBidPer() {
        return bidPer;
    }

    public Double getBidPMPer() {
        return bidPMPer;
    }

    public void setAskAMPer(Double askAMPer) {
        this.askAMPer = askAMPer;
    }

    public void setAskPer(Double askPer) {
        this.askPer = askPer;
    }

    public void setAskPMPer(Double askPMPer) {
        this.askPMPer = askPMPer;
    }

    public void setBidAMPer(Double bidAMPer) {
        this.bidAMPer = bidAMPer;
    }

    public void setBidPer(Double bidPer) {
        this.bidPer = bidPer;
    }

    public void setBidPMPer(Double bidPMPer) {
        this.bidPMPer = bidPMPer;
    }

}
