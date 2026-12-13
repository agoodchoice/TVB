package com.etnet.storage.struct.fieldstruct;

import java.util.HashMap;
import java.util.Map;

/**
 * @classname : FutureMap.java
 * @author : chris
 * @version :
 * @data : 2010-4-20
 */
public class FutureDepthMap implements FieldStruct {

    private Map<String, FutureDepthStruct> futureMap = new HashMap<String, FutureDepthStruct>();

    public void updateMap(String spreadNo, FutureDepthStruct updateData) {
        FutureDepthStruct future = futureMap.get(spreadNo);
        if (future == null) {
            future = new FutureDepthStruct();
            futureMap.put(spreadNo, future);
        }
        if (updateData.getAskPrice() != null) {
            future.setAskPrice(updateData.getAskPrice());
        }
        if (updateData.getAskQty() != null) {
            future.setAskQty(updateData.getAskQty());
        }
        if (updateData.getBidPrice() != null) {
            future.setBidPrice(updateData.getBidPrice());
        }
        if (updateData.getBidQty() != null) {
            future.setBidQty(updateData.getBidQty());
        }
    }

    public void addToMap(String spreadNo, FutureDepthStruct futureDepthStruct) {
        futureMap.put(spreadNo, futureDepthStruct);
    }

    public Map<String, FutureDepthStruct> getMap() {
        return this.futureMap;
    }

    public FutureDepthStruct getStruct(String spreadNo) {
        return this.futureMap.get(spreadNo);
    }

    public int size() {
        return this.futureMap.size();
    }
}
