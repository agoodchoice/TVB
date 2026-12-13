package com.etnet.ui.sector.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.VcmTriggePeriodStruct;
import com.etnet.ui.ResManager;

//interface BasicRecord{
//    public String getCode();
//    public void setCode(String code);
//   // public BasicRecord getInstance();
//}

public class VcmDataAccess {

    private List<VcmRecordStruct> dataList = new ArrayList<VcmRecordStruct>();
    private Map<String, VcmRecordStruct> dataMap = new HashMap<String, VcmRecordStruct>();
    private String highlightCode = null;
    int startIndex = 0;
    String sortOrder = "D";

    public String getSortOrder() {
        return sortOrder;
    }

    public boolean isAsc() {
        return this.sortOrder.equalsIgnoreCase("A");
    }

    public void reverseSortOrder() {
        if (isAsc()) {
            this.sortOrder = "D";
        } else {
            this.sortOrder = "A";
        }
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }

    public synchronized List<VcmRecordStruct> getDataList() {
        return dataList;
    }

    public synchronized VcmRecordStruct getData(int row) {
        if (dataList != null) {
            int index = row - startIndex;
            if (index >= 0 && index < dataList.size())
                return dataList.get(index);
            else
                return null;
        } else
            return null;
    }

    public synchronized String getHighlightCode() {
        return highlightCode;
    }

    public synchronized void setHighlightCode(String highlightCode) {
        this.highlightCode = highlightCode;
    }

    public synchronized VcmRecordStruct getData(String key) {
        return dataMap.get(key);
    }

    public synchronized void clearData() {
        dataList.clear();
        dataMap.clear();
        this.setStartIndex(0);
    }

    public synchronized int getStartIndex() {
        return startIndex;
    }

    public synchronized void setStartIndex(int startIndex) {
        this.startIndex = startIndex;
    }

    public synchronized void updateData(QuoteQueue queue) {
        if (queue != null) {
            for (int i = 0; i < queue.size(); i++) {
                this.updateData(queue.getStruct(i));
            }
        }
    }

    public synchronized Integer updateData(QuoteStruct struct) {

        Integer rowIndexinArray = null;

        if (struct != null) {
            Map map = struct.getFieldValueMap();
            String code = struct.getCode();
            if (dataList != null) {
                VcmRecordStruct stockInfo = dataMap.get(code);
                if (stockInfo != null) {

                    // Step 2: To set the value
                    Object obj = map.get(ResManager.getFieldID("D_VcmTriggerPeriod"));
                    if (obj != null && (obj instanceof VcmTriggePeriodStruct)) {
                        VcmTriggePeriodStruct vcmRecord = (VcmTriggePeriodStruct) obj;

                        stockInfo.setValid(vcmRecord.isValid());
                        stockInfo.setEndTime(vcmRecord.getEndTime());
                        stockInfo.setStartTime(vcmRecord.getStartTime());

                        stockInfo.setRefPrice(vcmRecord.getRefPrice());
                        stockInfo.setUpperPrice(vcmRecord.getUpperPrice());
                        stockInfo.setLowPrice(vcmRecord.getLowPrice());
                    }

                    //                    fieldIds.add(ResManager.getFieldID("nameSChi"));
                    //                    fieldIds.add(ResManager.getFieldID("nameTChi"));
                    //                    fieldIds.add(ResManager.getFieldID("S_NameEng"));

                    obj = map.get(ResManager.getFieldID("S_NameEng"));
                    if (obj != null && (obj instanceof String)) {
                        stockInfo.setEnName(obj.toString());
                    }

                    obj = map.get(ResManager.getFieldID("nameTChi"));
                    if (obj != null && (obj instanceof String)) {
                        stockInfo.setTcName(obj.toString());
                    }

                    obj = map.get(ResManager.getFieldID("nameSChi"));
                    if (obj != null && (obj instanceof String)) {
                        stockInfo.setScName(obj.toString());
                    }

                }
            }
        }
        return rowIndexinArray;
    }

    public synchronized List<String>[] changeCodeList(List<String> codeList) {
        if (dataList != null && codeList != null) {
            List<String>[] retArray = new ArrayList[2];
            HashSet<String> newCodeSet = new HashSet(codeList);
            HashSet<String> oldCodeSet = new HashSet();
            List<String> removeList = new ArrayList();
            List<String> addList = new ArrayList();

            for (int i = 0; i < dataList.size(); i++) {
                VcmRecordStruct si = dataList.get(i);
                oldCodeSet.add(si.getCode());
                if (newCodeSet.contains(si.getCode())) {
                    dataMap.put(si.getCode(), si);
                } else {
                    removeList.add(si.getCode());
                    dataMap.remove(si.getCode());
                }
            }
            for (int i = 0; i < codeList.size(); i++) {
                String code = codeList.get(i);
                if (!oldCodeSet.contains(code)) {
                    VcmRecordStruct si = new VcmRecordStruct();
                    si.setCode(code);
                    dataMap.put(si.getCode(), si);
                    addList.add(code);
                }
            }

            //            orderValueHasChanged = new boolean[12];
            dataList.clear();
            for (int i = 0; i < codeList.size(); i++) {
                String code = codeList.get(i);
                dataList.add(dataMap.get(code));
            }
            retArray[0] = removeList;
            retArray[1] = addList;
            return retArray;
        }
        return null;
    }

    public static class VcmRecordStruct extends VcmTriggePeriodStruct {
        private String code;
        private String enName;
        private String scName;
        private String tcName;
        private String stockName;

        public String getDisplayCode() {
            String retCode = this.code;
            if (retCode.indexOf("_") > 0) {
                retCode = retCode.split("_")[0];
            }
            return retCode;
        }

        public String getCode() {
            return this.code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getName() {
            String name = null;
            int lang = ResManager.getLanguage();
            if (lang == ResManager.TC) {
                name = this.getTcName();
                if ((name == null) || ((name.trim().equalsIgnoreCase("")))) {
                    name = this.getEnName();
                }
            } else if (lang == ResManager.SC) {
                name = this.getScName();
                if ((name == null) || ((name.trim().equalsIgnoreCase("")))) {
                    name = this.getEnName();
                }
            } else if (lang == ResManager.ENG) {
                name = this.getEnName();
            }

            if (name == null) {
                name = "";
            }
            return name;
        }

        public String getEnName() {
            return enName;
        }

        public void setEnName(String enName) {
            this.enName = enName;
        }

        public String getScName() {
            return scName;
        }

        public void setScName(String scName) {
            this.scName = scName;
        }

        public String getTcName() {
            return tcName;
        }

        public void setTcName(String tcName) {
            this.tcName = tcName;
        }

        public String getStockName() {
            return stockName;
        }

    }

}
