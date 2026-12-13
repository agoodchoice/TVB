package com.etnet.ui.broker.brokerlist.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import com.etnet.storage.staticdata.BrokerSrchStruct;

public class BrokerDataAccess {
    List<BrokerInfo> dataList = new ArrayList<BrokerInfo>();
    BrokerInfoComparator comparator = new BrokerInfoComparator(0, true);
    HashMap<String, BrokerInfo> dataListMap = new HashMap<String, BrokerInfo>();

    // Edited By Kenneth for BrokerList Hightlight
    private String highlightCode = null;
    private int highlightRow = -1;

    public void resetHighlight() {
        setHighlightCode(null);
        highlightRow = 0;
        if (getData(highlightRow) != null) {
            setHighlightCode(getData(highlightRow).getCode());
        }
    }

    public void doMouseClick(int rowIndex) {
        if (rowIndex == highlightRow) {
            highlightRow = -1;
            highlightCode = null;
        } else {
            if (getData(rowIndex) != null) {
                highlightRow = rowIndex;
                setMouseHighlightCode(getData(highlightRow).getCode());
            }
        }
    }

    public int getRowCount() {
        return dataList.size();
    }

    public void setMouseHighlightCode(String highlightString) {
        if ((highlightString == null) || (highlightString.equals(this.getHighlightCode()))) {
            this.highlightCode = null;
            highlightRow = -1;
            return;
        } else {
            this.highlightCode = highlightString;
            this.setHighlightRow();
        }
    }

    public void setHighlightCode(String highlightString) {
        if (highlightString == null) {
            this.highlightCode = null;
            highlightRow = -1;
            return;
        } else {
            this.highlightCode = highlightString;
            this.setHighlightRow();
        }
    }

    public String getHighlightCode() {
        return this.highlightCode;
    }

    public void setHighlightRow() {
        if (this.highlightCode == null)
            return;
        for (int i = 0; i < dataList.size(); i++) {
            if (this.highlightCode.equals(dataList.get(i).getCode())) {
                this.highlightRow = i;
                break;
            }
        }
    }

    public int getHighlightRow() {
        return this.highlightRow;
    }

    public void codeUP() {
        if (this.highlightRow > 0)
            this.highlightRow--;
        if (this.highlightRow <= 0)
            this.highlightRow = 0;
        if (getData(highlightRow) != null) {
            setHighlightCode(getData(highlightRow).getCode());
        }
    }

    public void codeDown() {
        // if(this.highlightRow<100)
        if (this.highlightRow < 0)
            this.highlightRow = 0;
        else if (this.highlightRow < dataList.size() - 1)
            this.highlightRow++;
        if (getData(highlightRow) != null) {
            setHighlightCode(getData(highlightRow).getCode());
        }
    }

    // End Edited

    public void clearData() {
        dataList.clear();
        dataListMap.clear();
    }

    public BrokerInfo getData(int row) {
        if (row != -1 && dataList != null && row < dataList.size()) {
            return dataList.get(row);
        }
        return null;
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

    public void reOrder() {
        Collections.sort(dataList, comparator);
    }

    public void setAsc(boolean isAsc) {
        comparator.setAsc(isAsc);
    }

    public void setOrder(int order) {
        comparator.setOrder(order);
    }

    boolean groupFlag;

    public boolean isGroupFlag() {
        return groupFlag;
    }

    public void setGroupFlag(boolean groupFlag) {
        this.groupFlag = groupFlag;
    }

    public void updateData(List<BrokerSrchStruct> brokerList) {
        clearData();
        for (int i = 0; i < brokerList.size(); i++) {
            updateData(brokerList.get(i));
        }
        Collections.sort(dataList, comparator);
    }

    public void updateData(BrokerSrchStruct struct) {
        if (struct != null) {
            String code = struct.getCode();
            if (dataListMap.containsKey(code)) {
                BrokerInfo info = dataListMap.get(code);
                info.update(struct);
            } else {
                BrokerInfo info = new BrokerInfo();
                info.setCode(code);
                info.update(struct);
                dataListMap.put(code, info);
                dataList.add(info);
            }
        }
    }

}
