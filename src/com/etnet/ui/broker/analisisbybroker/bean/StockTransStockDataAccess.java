package com.etnet.ui.broker.analisisbybroker.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeBroQueueStruct;
import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeBroStruct;
import com.etnet.ui.broker.analisisbybroker.TopTenTurnoverStockPanel;

public class StockTransStockDataAccess extends StockTransDataAccess {
    // public class StockTransStockDataAccess {
    List<StockTransInfo> dataList = new ArrayList<StockTransInfo>();

    HashMap<String, StockTransInfo> dataListMap = new HashMap<String, StockTransInfo>();

    public void clearData() {
        dataList.clear();
        dataListMap.clear();
        code = "";
    }

    public StockTransInfo getData(int row) {
        if (dataList != null && row < dataList.size()) {
            return dataList.get(row);
        }
        return null;
    }

    public List getDataList() {
        return dataList;
    }

    public String getFieldID() {
        return fieldID;
    }

    public void setFieldID(String fieldID) {
        this.fieldID = fieldID;
    }

    String fieldID;

    String code = "";

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void updateData(QuoteQueue queue) {
        for (int i = 0; i < queue.size(); i++) {
            QuoteStruct struct = queue.getStruct(i);
            if (struct != null && code.equals(struct.getCode())) {
                SpeBroQueueStruct brokerData = (SpeBroQueueStruct) struct.getFieldValueMap().get(fieldID);
                if (brokerData != null) {
                    List<SpeBroStruct> list = brokerData.getSpeBrokerQueueStruct();
                    for (int j = 0; j < list.size(); j++) {
                        SpeBroStruct eachData = list.get(j);
                        updateData(eachData);
                    }
                }
            }
        }
    }

    public void updateData(SpeBroStruct struct) {
        if (struct != null) {
            String stockCode = struct.getStockCode();
            if (dataListMap.containsKey(stockCode)) {
                StockTransInfo info = dataListMap.get(stockCode);
                info.update(struct);
            } else {
                StockTransInfo info = new StockTransInfo();
                // System.out.println("data update1's type="+struct.getType());
                if (TopTenTurnoverStockPanel.isStock(struct.getType())) {
                    info.setStockCode(stockCode);
                    info.update(struct);
                    dataListMap.put(stockCode, info);
                    dataList.add(info);
                }
            }
        }
    }
}
