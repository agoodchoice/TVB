package com.etnet.storage.struct.fieldstruct;

/**
 * @classname : LimitUDStruct.java
 * @author : chris
 * @version :
 * @data : 2010-9-7
 */
public class LimitUDStruct {

    private Double preClose;
    private Double rate;
    private Double limPrice;
    private String remindType;

    public Double getPreClose() {
        return preClose;
    }

    public void setPreClose(Double preClose) {
        this.preClose = preClose;
    }

    public Double getRate() {
        return rate;
    }

    public void setRate(Double rate) {
        this.rate = rate;
    }

    public Double getLimPrice() {
        return limPrice;
    }

    public void setLimPrice(Double limPrice) {
        this.limPrice = limPrice;
    }

    public String getRemindType() {
        return remindType;
    }

    public void setRemindType(String remindType) {
        this.remindType = remindType;
    }

}
