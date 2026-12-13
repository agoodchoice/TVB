package com.etnet.ui.memo.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.translog.Util;

public class DataAccess {
    private List<Info> dataList = new ArrayList<Info>();
    private HashMap<String, Info> dataListMap = new HashMap<String, Info>();
    private HashMap<String, UnderlyingInfo> underlyingDataListMap = new HashMap<String, UnderlyingInfo>();
    private boolean isCallingCBBC = false;
    private InfoComparator comparator = new InfoComparator(InfoComparator.ORDER_BY_CODE, true);
    private String highlightCode = null;

    public HashMap<String, Info> getDataListMap() {
        return dataListMap;
    }

    public void setDataListMap(HashMap<String, Info> dataListMap) {
        this.dataListMap = dataListMap;
    }

    public List<String>[] changeCodeList(List<String> codeList) {
        if (dataList != null && codeList != null) {
            List<String>[] retArray = new ArrayList[2];
            HashSet<String> newCodeSet = new HashSet(codeList);
            HashSet<String> oldCodeSet = new HashSet();
            List<Info> newDataList = new ArrayList();
            List<String> removeList = new ArrayList();
            List<String> addList = new ArrayList();

            dataListMap.clear();
            if (isCallingCBBC) {
                underlyingDataListMap.clear();
            }

            for (int i = 0; i < dataList.size(); i++) {
                Info info = dataList.get(i);
                oldCodeSet.add(info.getCode());
                if (newCodeSet.contains(info.getCode())) {
                    newDataList.add(info);
                    dataListMap.put(info.getCode(), info);
                } else {
                    removeList.add(info.getCode());
                }
            }
            for (int i = 0; i < codeList.size(); i++) {
                String code = codeList.get(i);
                if (!oldCodeSet.contains(code)) {
                    Info info = new Info();
                    info.setCode(code);
                    newDataList.add(info);
                    dataListMap.put(info.getCode(), info);
                    addList.add(code);

                    if (isCallingCBBC) {
                        String underlyingCode = Util.getUnderlyingCode(code);
                        if (underlyingCode != null) {
                            UnderlyingInfo underlyingInfo = null;
                            if (underlyingDataListMap.containsKey(underlyingCode)) {
                                underlyingInfo = underlyingDataListMap.get(underlyingCode);
                            } else {
                                underlyingInfo = new UnderlyingInfo();
                                underlyingInfo.setCode(underlyingCode);
                                underlyingDataListMap.put(underlyingInfo.getCode(), underlyingInfo);
                            }
                            info.setUnderlyingInfo(underlyingInfo);
                        }
                    }
                }
            }
            this.dataList = newDataList;

            if (this.getOrder() == InfoComparator.ORDER_BY_CODE) {
                Collections.sort(dataList, comparator);
            }

            retArray[0] = removeList;
            retArray[1] = addList;
            return retArray;
        }
        return null;
    }

    public void updateData(QuoteQueue queue) {
        if (queue != null) {
            for (int i = 0; i < queue.size(); i++) {
                this.updateData(queue.getStruct(i));
            }
            Collections.sort(dataList, comparator);
        }
    }

    public void updateData(QuoteStruct struct) {
        if (struct != null) {
            String code = struct.getCode();
            if (dataList != null) {
                if (dataListMap.containsKey(code)) {
                    dataListMap.get(code).update(struct);
                } else if (isCallingCBBC && underlyingDataListMap.containsKey(code)) {
                    underlyingDataListMap.get(code).update(struct);
                }
            }
        }
    }

    public void reOrder() {
        Collections.sort(dataList, comparator);
    }

    public Info getData(int row) {
        if (dataList != null && row < dataList.size()) {
            return dataList.get(row);
        } else {
            return null;
        }
    }

    public List<Info> getDataList() {
        return dataList;
    }

    public boolean isCallingCBBC() {
        return isCallingCBBC;
    }

    public void setCallingCBBC(boolean isCallingCBBC) {
        this.isCallingCBBC = isCallingCBBC;
    }

    public int getOrder() {
        return comparator.getOrder();
    }

    public void setOrder(int order) {
        comparator.setOrder(order);
    }

    public boolean isAsc() {
        return comparator.isAsc();
    }

    public void setAsc(boolean isAsc) {
        comparator.setAsc(isAsc);
    }

    public String getHighlightCode() {
        return highlightCode;
    }

    public void setHighlightCode(String highlightCode) {
        this.highlightCode = highlightCode;
    }

}
