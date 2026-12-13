package com.etnet.storage.struct.brokermonitorstruct;

import java.util.HashMap;
import java.util.Map;

import com.etnet.storage.struct.DataStruct;

/**
 * @classname : BrokerMonitor.java
 * @author : chris
 * @version :
 * @data : 2010-4-6
 */
public class BrokerMonitorQueue implements DataStruct {
    Map<String, BrokerMonitorStruct> monitorMap = new HashMap<String, BrokerMonitorStruct>();
    private String seqNo;

    public void put(String spreadNo, BrokerMonitorStruct monitor) {
        monitorMap.put(spreadNo, monitor);
    }

    public void setSeqNo(String seqNo) {
        this.seqNo = seqNo;
    }

    public Map<String, BrokerMonitorStruct> getMonitorMap() {
        return this.monitorMap;
    }

    public BrokerMonitorStruct getMonitorStruct(String spreadNo) {
        return monitorMap.get(spreadNo);
    }

    public String getSeqNo() {
        return this.seqNo;
    }

    public int size() {
        return this.monitorMap.size();
    }

}
