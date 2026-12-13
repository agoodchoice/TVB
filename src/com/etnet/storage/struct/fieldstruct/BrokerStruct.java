package com.etnet.storage.struct.fieldstruct;

/**
 * It will be added to BrokerStruct
 * 
 * @classname : BrokerStruct.java
 * @author : Chris
 * @version :
 * @date : 2009-12-8
 */
public class BrokerStruct {
    /** the spreadNo for the brokerlist */
    private Integer spreadNo;
    /** the brokercodes for each spreadNo */
    private String[] bidBrokers;
    private String[] askBrokers;

    public Integer getSpreadNo() {
        return spreadNo;
    }

    public void setSpreadNo(Integer spreadNo) {
        this.spreadNo = spreadNo;
    }

    public String[] getBidBrokers() {
        return bidBrokers;
    }

    public void setBidBrokers(String[] bidBrokers) {
        this.bidBrokers = bidBrokers;
    }

    public String[] getAskBrokers() {
        return askBrokers;
    }

    public void setAskBrokers(String[] askBrokers) {
        this.askBrokers = askBrokers;
    }

}
