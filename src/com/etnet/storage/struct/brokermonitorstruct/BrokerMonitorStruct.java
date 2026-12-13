package com.etnet.storage.struct.brokermonitorstruct;

import java.util.Map;
import java.util.TreeMap;

/**
 * The struct is for Broker Monitor Screen
 * 
 * @classname : BrokerMonitorStruct.java
 * @author : chris
 * @version :
 * @data : 2010-4-6
 */
public class BrokerMonitorStruct {
    private String spreadNo;
    // private Map<String, CodeInfo> bidCodeInfo = new HashMap<String, CodeInfo>();
    // private Map<String, CodeInfo> askCodeInfo = new HashMap<String, CodeInfo>();
    private Map<Integer, CodeInfo> bidCodeInfo = new TreeMap<Integer, CodeInfo>();
    private Map<Integer, CodeInfo> askCodeInfo = new TreeMap<Integer, CodeInfo>();

    public String getSpreadNo() {
        return spreadNo;
    }

    public void setSpreadNo(String spreadNo) {
        this.spreadNo = spreadNo;
    }

    public Map<Integer, CodeInfo> getBidCodeInfo() {
        return this.bidCodeInfo;
    }

    public void setBidCodeInfo(Map<Integer, CodeInfo> bidCodeInfo) {
        this.bidCodeInfo = bidCodeInfo;
    }

    public void updateBidMap(Integer code, Integer count) {
        CodeInfo info = this.bidCodeInfo.get(code);
        if (info == null) {
            info = new CodeInfo();
            info.setCount(0);
            bidCodeInfo.put(code, info);
        }
        info.setCount(info.getCount() + count);
        info.setCode(String.valueOf(code.intValue()));
    }

    public Map<Integer, CodeInfo> getAskCodeInfo() {
        return this.askCodeInfo;
    }

    public void setAskCodeInfo(Map<Integer, CodeInfo> askCodeInfo) {
        this.askCodeInfo = askCodeInfo;
    }

    public void updateAskMap(Integer code, Integer count) {
        CodeInfo info = this.askCodeInfo.get(code);
        if (info == null) {
            info = new CodeInfo();
            info.setCount(0);
            askCodeInfo.put(code, info);
        }
        info.setCount(info.getCount() + count);
        info.setCode(String.valueOf(code.intValue()));
    }

}
