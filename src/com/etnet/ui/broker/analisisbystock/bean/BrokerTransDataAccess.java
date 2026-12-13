package com.etnet.ui.broker.analisisbystock.bean;

import java.util.ArrayList;
import java.util.List;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeStkQueueStruct;
import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeStkStruct;

public class BrokerTransDataAccess {
    List<BrokerTransInfo> dataList = new ArrayList<BrokerTransInfo>();

    public void clearData() {
        code = "";
        dataList.clear();
    }

    public BrokerTransInfo getData(int row) {
        if (dataList != null && row < dataList.size()) {
            return dataList.get(row);
        }
        return null;
    }

    public List getDataList() {
        return dataList;
    }

    String fieldID = "";

    public String getFieldID() {
        return fieldID;
    }

    public void setFieldID(String fieldID) {
        this.fieldID = fieldID;
    }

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
                SpeStkQueueStruct stockData = (SpeStkQueueStruct) struct.getFieldValueMap().get(fieldID);
                if (stockData != null) {
                    List<SpeStkStruct> list = stockData.getSpeCodeQueueStruct();
                    clearData();
                    for (int j = 0; j < list.size(); j++) {
                        SpeStkStruct eachData = list.get(j);
                        updateData(eachData);
                    }
                }
            }
        }
    }

    public void updateData(SpeStkStruct struct) {
        if (struct != null) {
            String brokerCode = struct.getBrokerCode();
            BrokerTransInfo info = new BrokerTransInfo();
            info.setBrokerCode(brokerCode);
            info.update(struct);
            dataList.add(info);
        }
    }
}
