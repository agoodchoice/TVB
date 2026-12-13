package com.etnet.ui.singlequote.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class SecurityDataAccess {
    List<SecurityInfo> dataList = new ArrayList<SecurityInfo>();
    SecurityInfoComparator comparator = new SecurityInfoComparator(0, true);
    HashMap<String, SecurityInfo> dataListMap = new HashMap<String, SecurityInfo>();

    public void clearData() {
        dataList.clear();
        dataListMap.clear();
    }

    public SecurityInfo getData(int row) {
        if (dataList != null && row < dataList.size()) {
            return dataList.get(row);
        }
        return null;
    }

    public List<SecurityInfo> getDataList() {
        return dataList;
    }

    public int getOrder() {
        return comparator.getOrder();
    }

    public boolean isAsc() {
        return comparator.isAsc();
    }

    public void reOrder() {
        Collections.sort(dataList, comparator);
    }

    public void setAsc(boolean isAsc) {
        comparator.setAsc(isAsc);
    }

    public void setOrder(int order) {
        comparator.setOrder(order);
    }

    public void updateData(List<SecurityInfo> secList) {
        clearData();
        boolean isInteger = false;
        for (int i = 0; i < secList.size(); i++) {
            // updateData(dataList.get(i));

            // modified by Stephen
            try {
                int tmpCode = Integer.parseInt(secList.get(i).getCode());
                isInteger = true;
            } catch (NumberFormatException e) {
                // e.printStackTrace();
                isInteger = false;
            }
            if (isInteger) {
                dataListMap.put(secList.get(i).getCode(), secList.get(i));
                dataList.add(secList.get(i));
            }
        }
        Collections.sort(dataList, comparator);
    }

    // public void updateData(BrokerSrchStruct struct) {
    // if (struct != null) {
    // String code = struct.getCode();
    // if (dataListMap.containsKey(code)) {
    // SecurityInfo info = dataListMap.get(code);
    // info.update(struct);
    // } else {
    // SecurityInfo info = new SecurityInfo();
    // info.setCode(code);
    // info.update(struct);
    // dataListMap.put(code, info);
    // dataList.add(info);
    // }
    // }
    // }

}
