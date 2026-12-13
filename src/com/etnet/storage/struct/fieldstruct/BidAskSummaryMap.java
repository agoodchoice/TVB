package com.etnet.storage.struct.fieldstruct;

import java.util.HashMap;
import java.util.Map;

/**
 * The class is for getting the info for the bidAsksummary FieldID: 81
 * 
 * @classname : BidAskSummaryQueueStruct.java
 * @author : Chris
 * @version :
 * @date : 2009-12-7
 */

public class BidAskSummaryMap implements FieldStruct {
    private Map<Integer, BidAskSummaryStruct> bidAskSummaryMap = new HashMap<Integer, BidAskSummaryStruct>();

    // public boolean isSnapshort = false;

    public void updateMap(Integer spreadNo, BidAskSummaryStruct updateData) {
        BidAskSummaryStruct summary = bidAskSummaryMap.get(spreadNo);
        if (summary == null) {
            summary = new BidAskSummaryStruct();
            bidAskSummaryMap.put(spreadNo, summary);
        }
        if (updateData.getSpreadNo() != null) {
            summary.setSpreadNo(updateData.getSpreadNo());
        }
        if (updateData.getAskVolume() != null) {
            summary.setAskVolume(updateData.getAskVolume());
        }
        if (updateData.getAskNumber() != null) {
            summary.setAskNumber(updateData.getAskNumber());
        }
        if (updateData.getBidVolume() != null) {
            summary.setBidVolume(updateData.getBidVolume());
        }
        if (updateData.getBidNumber() != null) {
            summary.setBidNumber(updateData.getBidNumber());
        }
        if (updateData.getBidPrice() != null) {
            summary.setBidPrice(updateData.getBidPrice());
        }
        if (updateData.getAskPrice() != null) {
            summary.setAskPrice(updateData.getAskPrice());
        }
    }

    public void addToMap(Integer spreadNo, BidAskSummaryStruct bidAskSummaryStruct) {
        this.bidAskSummaryMap.put(spreadNo, bidAskSummaryStruct);
    }

    public Map<Integer, BidAskSummaryStruct> getMap() {
        return this.bidAskSummaryMap;
    }

    public BidAskSummaryStruct getStruct(Integer spreadNo) {
        return this.bidAskSummaryMap.get(spreadNo);
    }

    public int size() {
        return this.bidAskSummaryMap.size();
    }
}
