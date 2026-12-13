package com.etnet.storage.struct.fieldstruct;

/**
 * It's a struct offers 2 double value. Used for fieldID: 87
 * 
 * @classname : BidAskBarStruct.java
 * @author : Chris
 * @version :
 * @date : 2009-12-7
 */

public class BidAskBarStruct implements FieldStruct {

    /** bid percent */
    private Double bidPer;
    /** ask percent */
    private Double askPer;

    public Double getAskPer() {
        return askPer;
    }

    public Double getBidPer() {
        return bidPer;
    }

    public void setAskPer(Double askPer) {
        this.askPer = askPer;
    }

    public void setBidPer(Double bidPer) {
        this.bidPer = bidPer;
    }

}
