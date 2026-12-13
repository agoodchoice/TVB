package com.etnet.ui.broker.analisisbystock.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeFlowQueueStruct;
import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeFlowStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.translog.Util;

public class InOutFlowDataAccess {
    List<InOutFlowInfo> dataList = new ArrayList<InOutFlowInfo>();
    HashMap<String, InOutFlowInfo> dataMap = new HashMap<String, InOutFlowInfo>();

    public void clearData() {
        dataList.clear();
        dataMap.clear();
        code = "";
    }

    public Double getMaxValue() {
        InOutFlowInfo info = getData(0);
        if (info != null) {
            return info.getFlow();
        } else
            return 0d;
    }

    public InOutFlowInfo getData(int row) {
        if (dataList != null && row < dataList.size()) {
            return dataList.get(row);
        }
        return null;
    }

    public List getDataList() {
        return dataList;
    }

    String fieldID;
    String code;

    public String getFieldID() {
        return fieldID;
    }

    public void setFieldID(String fieldID) {
        this.fieldID = fieldID;
    }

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
                SpeFlowQueueStruct stockData = (SpeFlowQueueStruct) struct.getFieldValueMap().get(fieldID);
                if (stockData != null) {
                    List<SpeFlowStruct> list = stockData.getSepFlowQueue();
                    for (int j = 0; j < list.size(); j++) {
                        SpeFlowStruct eachData = list.get(j);
                        updateData(eachData);
                    }
                }
            }
        }
    }

    int type;

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public static final int BROKERTYPE = 0;
    public static final int STOCKTYPE = 1;

    int INOUTTYPE;

    public int getINOUTTYPE() {
        return INOUTTYPE;
    }

    public void setINOUTTYPE(int inouttype) {
        INOUTTYPE = inouttype;
    }

    public static final int INTYPE = 0;
    public static final int OUTTYPE = 1;

    public void updateData(SpeFlowStruct struct) {
        if (struct != null) {
            String code = struct.getCode();
            InOutFlowInfo info = new InOutFlowInfo();
            info.setCode(code);

            if (this.type == BROKERTYPE) {
                info.setName(Util.getBrokerName(code));
            } else if (this.type == STOCKTYPE) {
                info.setName(Util.getSecName(code, ResManager.getLanguage()));
            }
            info.update(struct);
            if (dataMap.keySet().contains(code)) {
                dataList.remove(dataMap.get(code));
                dataMap.remove(code);
            }
            dataList.add(info);
            dataMap.put(code, info);
        }
    }
}
