package com.etnet.storage.struct.fieldstruct;

/**
 * It will be added to TransQueueStruct
 * 
 * @classname : TransStruct.java
 * @author : Chris
 * @version :
 * @date : 2009-12-8
 */

public class TransStruct implements FieldStruct {
    /** the time for the transaction */
    private String time;
    /** the flag for bid or ask */
    private String bidAskFlag;
    /** the volume for the transaction */
    private Long volume;
    /** the price for the transaction */
    private Double price;
    /** the type for the transaction */
    private String transType;
    /** the transNo */
    private String transNo;

    public String getBidAskFlag() {
        return bidAskFlag;
    }

    public Double getPrice() {
        return price;
    }

    public String getTime() {
        return time;
    }

    public String getTransNo() {
        return transNo;
    }

    public String getTransType() {
        return transType;
    }

    public Long getVolume() {
        return volume;
    }

    public void setBidAskFlag(String bidAskFlag) {
        this.bidAskFlag = bidAskFlag;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void setTransNo(String transNo) {
        this.transNo = transNo;
    }

    public void setTransType(String transType) {
        this.transType = transType;
    }

    public void setVolume(Long volume) {
        this.volume = volume;
    }

}