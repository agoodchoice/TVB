package com.etnet.ui.broker.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.brokerstruct.AnaQueueStruct;
import com.etnet.storage.struct.fieldstruct.brokerstruct.AnaStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.sector.bean.DataAccess;

public class IndustryAnaDataAccess extends DataAccess {

    List<IndustryAnaInfo> dataList = new ArrayList<IndustryAnaInfo>();
    IndustryAnaInfoComparator comparator = new IndustryAnaInfoComparator(IndustryAnaInfo.ORDERBY_FUNDINFLOW, false,
            ResManager.getLanguage());
    HashMap<String, IndustryAnaInfo> dataListMap = new HashMap<String, IndustryAnaInfo>();
    int indCount = 0;

    public void setDataList(List<IndustryAnaInfo> dataList) {
        this.dataList = dataList;
    }

    public void clearData() {
        dataList.clear();
        dataListMap.clear();
    }

    public List getDataList() {
        return dataList;
    }

    public int getOrder() {
        return comparator.getOrder();
    }

    public boolean isAsc() {
        return comparator.isAsc();
    }

    public void setAsc(boolean isAsc) {
        comparator.setAsc(isAsc);
    }

    public void setOrder(int order) {
        comparator.setOrder(order);
    }

    public void setLang(int myLanguage) {
        comparator.setLang(myLanguage);
    }

    public IndustryAnaInfo getData(int row) {
        if (dataList != null && row < dataList.size()) {
            return dataList.get(row);
        }
        return null;
    }

    String fieldID = "B1";

    public void reOrder() {
        Collections.sort(dataList, comparator);
    }

    public void updateData(QuoteQueue queue) {
        for (int i = 0; i < queue.size(); i++) {
            QuoteStruct struct = queue.getStruct(i);
            if (struct != null && struct.getCode() == null) {
                AnaQueueStruct industryData = (AnaQueueStruct) struct.getFieldValueMap().get(fieldID);
                if (industryData != null) {
                    List<AnaStruct> list = industryData.getAnaQueueStruct();
                    indCount = industryData.getIndustryCount();
                    for (int j = 0; j < list.size(); j++) {
                        AnaStruct eachData = list.get(j);
                        updateData(eachData);
                    }
                }
            }
        }
        Collections.sort(dataList, comparator);
    }

    public void updateData(AnaStruct struct) {
        if (struct != null) {
            String industryCode = struct.getIndCode();
            if (dataListMap.containsKey(industryCode)) {
                IndustryAnaInfo info = dataListMap.get(industryCode);
                info.update(struct);
            } else {
                IndustryAnaInfo info = new IndustryAnaInfo();
                info.setIndustryCode(industryCode);
                info.update(struct);
                dataListMap.put(industryCode, info);
                dataList.add(info);
            }
        }
    }

    public int getIndCount() {
        return this.indCount;
    }
}
