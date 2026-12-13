package com.etnet.ui.sector.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.BuySellBarStruct;
import com.etnet.storage.struct.fieldstruct.PriceUDStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.sector.IndustryTablePanel;
import com.etnet.ui.util.GeneralSort;

public class IndustryDataAccess {

    List<IndustryInfo> dataList = new ArrayList<IndustryInfo>();

    // Added by Rocky
    List<IndustryInfo> dataList4Top5ofAvgChange = new ArrayList<IndustryInfo>();

    boolean isChangeOfTop5ofAvgChange = true;

    String highlightCode = null;

    private boolean isNeedInitNoOfShHk = false;

    public GeneralSort generalSort = new GeneralSort();

    public String getHighlightCode() {
        return highlightCode;
    }

    public void setHighlightCode(String highlightCode) {
        this.highlightCode = highlightCode;
    }

    public void setDataList(List<IndustryInfo> dataList) {
        this.dataList = dataList;
    }

    HashMap<String, IndustryInfo> dataListMap = new HashMap<String, IndustryInfo>();

    boolean[] orderValueHasChanged = new boolean[9];;

    public List<IndustryInfo> getDataList() {
        return dataList;
    }

    public void clean() {
        dataList.clear();
        dataListMap.clear();
        dataList4Top5ofAvgChange.clear();
    }

    IndustryInfoComparator comparator = new IndustryInfoComparator(IndustryInfoComparator.ORDERBY_AVGCHG, false);

    IndustryInfoComparator comparator4Top5OfAvgChange = new IndustryInfoComparator(
            IndustryInfoComparator.ORDERBY_AVGCHG, false);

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

    boolean showBlankData = false;

    public void setShowBlankData() {
        showBlankData = true;
    }

    public List<String>[] changeCodeList(List<String> codeList) {
        showBlankData = false;
        if (dataList != null && codeList != null) {
            List<String>[] retArray = new ArrayList[2];
            HashSet<String> newCodeSet = new HashSet(codeList);
            HashSet<String> oldCodeSet = new HashSet();
            List<IndustryInfo> newDataList = new ArrayList();
            List<String> removeList = new ArrayList();
            List<String> addList = new ArrayList();
            dataListMap.clear();
            for (int i = 0; i < dataList.size(); i++) {
                IndustryInfo industryInfo = dataList.get(i);
                oldCodeSet.add(industryInfo.getIndustryCode());
                if (newCodeSet.contains(industryInfo.getIndustryCode())) {
                    newDataList.add(industryInfo);
                    dataListMap.put(industryInfo.getIndustryCode(), industryInfo);
                } else {
                    removeList.add(industryInfo.getIndustryCode());
                }
            }
            for (int i = 0; i < codeList.size(); i++) {
                String code = codeList.get(i);
                if (!oldCodeSet.contains(code)) {
                    IndustryInfo industryInfo = new IndustryInfo();
                    industryInfo.setIndustryCode(code);
                    newDataList.add(industryInfo);
                    dataListMap.put(industryInfo.getIndustryCode(), industryInfo);
                    addList.add(code);
                }
            }

            for (int i = 0; i < orderValueHasChanged.length; i++) {
                orderValueHasChanged[i] = false;
            }

            List<IndustryInfo> industrys = newDataList;
            if (isNeedInitNoOfShHk) {
                for (IndustryInfo industryInfo : industrys) {
                    int noOfShHk = 0;
                    try {
                        noOfShHk = StaticDataController.getAShareNumForIndustry(industryInfo.getIndustryCode());
                    } catch (Exception e) {
                    }
                    industryInfo.setNoOfShHK(noOfShHk);
                }
            }

            this.dataList = newDataList;

            Collections.sort(dataList, comparator);
            retArray[0] = removeList;
            retArray[1] = addList;
            return retArray;
        }
        return null;
    }

    public void reOrder() {
        Collections.sort(dataList, comparator);
    }

    // reOrder Top5 ...
    public synchronized void reOrder4Top5OfAvgChange() {
        if (dataList4Top5ofAvgChange.size() != dataList.size()) {
            this.dataList4Top5ofAvgChange.clear();
            for (int i = 0; i < this.dataList.size(); i++) {
                IndustryInfo info = this.dataList.get(i);
                // System.err.println("In reOrder4Top5OfAvgChange info.getAvgChange() "
                // + info.getAvgChange());
                if (info.getAvgChange() != null) {
                    this.dataList4Top5ofAvgChange.add(info);
                }
            }
        }
        try {
            Collections.sort(this.dataList4Top5ofAvgChange, this.comparator4Top5OfAvgChange);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public boolean updateData(QuoteQueue queue, Set<Integer> updatedRows) {// read the source code carefully
        boolean isNeedSort = false;
        if (queue != null) {
            for (int i = 0; i < queue.size(); i++) {
                Integer rowIndex = this.updateData(queue.getStruct(i));
                if (rowIndex != null) {
                    updatedRows.add(rowIndex);
                }
            }
            if (orderValueHasChanged[comparator.getOrder()]) {
                isNeedSort = true;
                generalSort.sort(dataList, comparator);
                orderValueHasChanged[comparator.getOrder()] = false;
            }
            // handle Top5
            if (this.isChangeOfTop5ofAvgChange) {// check it later
                // System.err.println("isChangeOfTop5ofAvgChange =" +
                // isChangeOfTop5ofAvgChange +
                // " we will call reOrder4Top5OfAvgChange soon...");
                this.reOrder4Top5OfAvgChange();

            }
        }
        return isNeedSort;
    }

    public IndustryInfo getData(int row) {
        if (showBlankData) {
            return null;
        } else {
            if (dataList != null && row >= 0 && row < dataList.size()) {
                return dataList.get(row);
            } else
                return null;
        }
    }

    private IndustryInfo getData4TopChange(int row) {
        if (showBlankData) {
            return null;
        } else {
            try {
                if (dataList4Top5ofAvgChange != null && row >= 0 && row < dataList4Top5ofAvgChange.size()) {
                    return dataList4Top5ofAvgChange.get(row);
                } else
                    return null;
            } catch (Exception e) {
                System.out.println("data list size : " + dataList4Top5ofAvgChange.size() + " ;  row idx : " + row);
                return null;
            }
        }
    }

    // avgChange = dataList.get(listSize -i -1).getAvgChange();

    public IndustryInfo getData(int row, int dataType) {

        if (showBlankData) {
            return null;
        }

        if (dataType == IndustryTablePanel.CommonType) { // Existing logic
            // before Top 5
            // Up/Down Change
            return this.getData(row);
        }

        IndustryInfo info = null;
        Double avgChange = null;
        int listSize = dataList4Top5ofAvgChange.size();

        if (listSize == 0) {
            this.reOrder4Top5OfAvgChange();
            listSize = dataList4Top5ofAvgChange.size();
        }

        if (dataType == IndustryTablePanel.Top5DownChangeType) {
            int index = listSize - row - 1;
            info = this.getData4TopChange(index);
            if (info != null) {
                avgChange = info.getAvgChange();
            }

            if (avgChange == null || avgChange > -StaticConst.ZERO) {
                info = null;
            }
        } else if (dataType == IndustryTablePanel.Top5UpChangeType) {
            info = this.getData4TopChange(row);
            if (info != null) {
                avgChange = info.getAvgChange();
            }
            if (avgChange == null || avgChange < StaticConst.ZERO) {
                info = null;
            }
        }

        return info;
    }

    public Integer updateData(QuoteStruct struct) {
        Integer rowIdx = null;
        if (struct != null) {
            this.isChangeOfTop5ofAvgChange = false;
            Map<String, Object> map = struct.getFieldValueMap();
            String industryCode = (String) struct.getCode();
            if (dataList != null) {
                IndustryInfo industryInfo = dataListMap.get(industryCode);
                if (industryInfo != null) {
                    for (int i = 0; i < dataList.size(); i++) {
                        if (industryInfo == dataList.get(i)) {
                            rowIdx = i;
                            break;
                        }
                    }
                    // Double avgPerChange = (Double)
                    // map.get(ResManager.getFieldID("D_AvgPerChange"));
                    PriceUDStruct upDownStockNum = (PriceUDStruct) map.get(ResManager.getFieldID("PriceUpDown"));
                    Long turnover = (Long) map.get(ResManager.getFieldID("IndustryTurnover"));
                    Double perOfMarket = (Double) map.get(ResManager.getFieldID("IndustryPerMT"));

                    Double avgChange = (Double) map.get(ResManager.getFieldID("AvgPerChange")); // Added by Rocky

                    Long lastDayTurnover = (Long) map.get(ResManager.getFieldID("PreviousDayTurnover"));
                    Double lastDayPerOfMarket = (Double) map.get(ResManager.getFieldID("PerPreviousDayTurnoverOfMT"));
                    BuySellBarStruct buySellRatio = (BuySellBarStruct) map.get(ResManager
                            .getFieldID("IndustryBuySellTurnoverRatioBar"));

                    if (avgChange != null) {

                        if (Math.abs(avgChange) < 0.01d) { // only 2 decimal
                            // point is in need.We can ask SS to do it.
                            avgChange = 0.00D;
                        }

                        industryInfo.setAvgChange(avgChange / 100.00d);
                        orderValueHasChanged[IndustryInfoComparator.ORDERBY_AVGCHG] = true;
                        this.isChangeOfTop5ofAvgChange = true;
                    }
                    if (upDownStockNum != null) {
                        industryInfo.setUpDownStockNum(upDownStockNum);
                    }
                    if (turnover != null) {
                        industryInfo.setTurnover(turnover);
                        orderValueHasChanged[IndustryInfoComparator.ORDERBY_TURNOVER] = true;
                    }
                    if (perOfMarket != null) {
                        industryInfo.setPerOfMarket(perOfMarket / 100);
                        orderValueHasChanged[IndustryInfoComparator.ORDERBY_PEROFMARKET] = true;
                    }
                    if (lastDayTurnover != null) {
                        industryInfo.setLastDayTurnover(lastDayTurnover);
                        orderValueHasChanged[IndustryInfoComparator.ORDERBY_LASTDAYTURNOVER] = true;
                    }
                    if (lastDayPerOfMarket != null) {
                        industryInfo.setLastDayPerOfMarket(lastDayPerOfMarket / 100);
                        orderValueHasChanged[IndustryInfoComparator.ORDERBY_LASTDAYPEROFMARKET] = true;
                    }
                    if (buySellRatio != null) {
                        industryInfo.setBuySellRatio(buySellRatio);
                    }
                }
            }
        }
        return rowIdx;
    }

    public boolean isChangeOfTop5ofAvgChange() {
        return this.isChangeOfTop5ofAvgChange;
    }

    public void setChangeOfTop5ofAvgChange(boolean isChangeOfTop5ofAvgChange) {
        this.isChangeOfTop5ofAvgChange = isChangeOfTop5ofAvgChange;
    }

    public List<IndustryInfo> getDataList4Top5ofAvgChange() {
        return this.dataList4Top5ofAvgChange;
    }

    public void setNeedInitNoOfShHk(boolean isNeedInitNoOfShHk) {
        this.isNeedInitNoOfShHk = isNeedInitNoOfShHk;
    }

}
