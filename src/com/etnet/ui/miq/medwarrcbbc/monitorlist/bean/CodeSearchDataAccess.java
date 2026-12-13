package com.etnet.ui.miq.medwarrcbbc.monitorlist.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class CodeSearchDataAccess {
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

    public void updateData(List<Object> secList) {
        clearData();
        boolean isInteger = false;
        for (int i = 0; i < secList.size(); i++) {
            dataList.add(secList.get(i));
        }
    }
}
