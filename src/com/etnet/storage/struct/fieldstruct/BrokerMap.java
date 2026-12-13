package com.etnet.storage.struct.fieldstruct;

import java.util.Map;
import java.util.TreeMap;

/**
 * The struct is for get the info for broker FieldID : 83
 * 
 * @classname : BrokerQueueStruct.java
 * @author : Chris
 * @version :
 * @date : 2009-12-7
 */

public class BrokerMap implements FieldStruct {

    private int askLim = 0;
    private int bidLim = 0;
    private Map<Integer, BrokerStruct> brokerMap = new TreeMap<Integer, BrokerStruct>();

    public void updateMap(Integer spreadNo, BrokerStruct update) {
        BrokerStruct brokerStruct = brokerMap.get(spreadNo);
        if (brokerStruct == null) {
            brokerMap.put(spreadNo, update);
        } else {
            if (update.getAskBrokers() != null) {
                brokerStruct.setAskBrokers(update.getAskBrokers());
            } else {
                brokerStruct.setAskBrokers(null);
            }
            if (update.getBidBrokers() != null) {
                brokerStruct.setBidBrokers(update.getBidBrokers());
            } else {
                brokerStruct.setBidBrokers(null);
            }
        }
    }

    public void addToMap(Integer spreadNo, BrokerStruct brokerStruct) {
        brokerMap.put(spreadNo, brokerStruct);
    }

    public Map<Integer, BrokerStruct> getMap() {
        return this.brokerMap;
    }

    public BrokerStruct getStruct(Integer spreadNo) {
        return this.brokerMap.get(spreadNo);
    }

    public int size() {
        return brokerMap.size();
    }

    public int getAskLim() {
        return askLim;
    }

    public void setAskLim(int askLim) {
        if (askLim > this.askLim)
            this.askLim = askLim;
    }

    public void reduceAskLim(int reduceLim) {
        for (int i = this.askLim; i > reduceLim; i--) {
            BrokerStruct struct = brokerMap.get(i);
            if (struct != null)
                struct.setAskBrokers(null);
        }
        this.askLim = reduceLim;
    }

    public int getBidLim() {
        return bidLim;
    }

    public void setBidLim(int bidLim) {
        if (bidLim > this.bidLim)
            this.bidLim = bidLim;
    }

    public void reduceBidLim(int reduceLim) {
        for (int i = this.bidLim; i > reduceLim; i--) {
            BrokerStruct struct = brokerMap.get(i);
            if (struct != null)
                struct.setBidBrokers(null);
        }
        this.bidLim = reduceLim;
    }

}
