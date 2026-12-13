package com.etnet.ui.securitylist.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import com.etnet.ui.translog.Util;

public class SecurityDataAccess {
    List<SecurityInfo> dataList = new ArrayList<SecurityInfo>();
    SecurityInfoComparator comparator = new SecurityInfoComparator(0, true);
    HashMap<String, SecurityInfo> dataListMap = new HashMap<String, SecurityInfo>();

    // Edited By Kenneth for Security List Hightlight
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

    public synchronized void updateData(List<SecurityInfo> secList) {
        clearData();
        boolean isInteger = false;
        for (int i = 0; i < secList.size(); i++) {
            // updateData(dataList.get(i));

            // modified by Stephen
            try {
                int tmpCode = Integer.parseInt(Util.getDisCode(secList.get(i).getCode()));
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
