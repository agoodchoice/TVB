package com.etnet.ui.marketoverview.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import com.etnet.storage.staticdata.IndexBaseInfo;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;

public class IndexDataAccess {
    private List<IndexInfo> dataList = new ArrayList<IndexInfo>();
    private HashMap<String, IndexInfo> dataListMap = new HashMap<String, IndexInfo>();
    private List<String> linkableIndexCodeList = new ArrayList<String>();

    public IndexDataAccess() {
        linkableIndexCodeList.add("HSIS.HSI");
        linkableIndexCodeList.add("HSIS.CEI");
        linkableIndexCodeList.add("HSIS.CCI");
        linkableIndexCodeList.add("HSIS.MLH");
    }

    public List<String>[] changeCodeList(List<String> codeList) {
        if (dataList != null && codeList != null) {
            List<String>[] retArray = new ArrayList[2];
            HashSet<String> newCodeSet = new HashSet<String>(codeList);
            HashSet<String> oldCodeSet = new HashSet<String>();
            List<IndexInfo> newDataList = new ArrayList<IndexInfo>();
            List<String> removeList = new ArrayList<String>();
            List<String> addList = new ArrayList<String>();

            dataListMap.clear();
            for (int i = 0; i < dataList.size(); i++) {
                IndexInfo info = dataList.get(i);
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
                    IndexInfo info = new IndexInfo();
                    info.setCode(code);
                    newDataList.add(info);
                    dataListMap.put(info.getCode(), info);
                    addList.add(code);
                }
            }
            this.dataList = newDataList;
            retArray[0] = removeList;
            retArray[1] = addList;
            return retArray;
        }
        return null;
    }

    public List<String> addCodeList(List<IndexBaseInfo> indexBaseInfo) {
        List<String> addList = new ArrayList<String>();
        if (indexBaseInfo != null) {
            for (IndexBaseInfo baseInfo : indexBaseInfo) {
                IndexInfo info = new IndexInfo();
                info.setCode(baseInfo.getCode());
                info.setLevel(baseInfo.getLevel());
                info.setEnName(baseInfo.getEnName());
                info.setScName(baseInfo.getScName());
                info.setTcName(baseInfo.getTcName());
                dataList.add(info);

                String code = info.getCode();
                if ((code != null) && (!code.trim().equals(""))) {
                    dataListMap.put(code, info);
                    addList.add(code);
                }
            }
        }
        return addList;
    }

    public List<String> removeCodeList() {
        List<String> removeList = null;
        if (dataListMap != null) {
            removeList = new ArrayList<String>();
            removeList.addAll(dataListMap.keySet());
            dataListMap.clear();
            dataList.clear();
        }
        return removeList;
    }

    public void updateData(QuoteQueue queue) {
        if (queue != null) {
            for (int i = 0; i < queue.size(); i++) {
                this.updateData(queue.getStruct(i));
            }
        }
    }

    public void updateData(QuoteStruct struct) {
        if (struct != null) {
            String code = struct.getCode();
            if (dataList != null) {
                if (dataListMap.containsKey(code)) {
                    dataListMap.get(code).update(struct);
                }
            }
        }
    }

    public IndexInfo getData(int row) {
        if (dataList != null && row < dataList.size()) {
            return dataList.get(row);
        } else {
            return null;
        }
    }

    public List<IndexInfo> getDataList() {
        return dataList;
    }

    public List<String> getLinkableIndexCodeList() {
        return linkableIndexCodeList;
    }

    public void setLinkableIndexCodeList(List<String> linkableIndexCodeList) {
        this.linkableIndexCodeList = linkableIndexCodeList;
    }
}
