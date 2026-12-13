package com.etnet.ui.broker.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class BrokerSearchDataAccess {
    List<Object> dataList = new ArrayList<Object>();
    HashMap<String, Object> dataListMap = new HashMap<String, Object>();

    public void clearData() {
        dataList.clear();
        dataListMap.clear();
    }

    public Object getData(int row) {
        if (dataList != null && row < dataList.size()) {
            return dataList.get(row);
        }
        return null;
    }

    public List<Object> getDataList() {
        return dataList;
    }

    public void updateData(List<Object> brokerList) {
        clearData();
        boolean isInteger = false;
        for (int i = 0; i < brokerList.size(); i++) {
            dataList.add(brokerList.get(i));
        }
    }
}
