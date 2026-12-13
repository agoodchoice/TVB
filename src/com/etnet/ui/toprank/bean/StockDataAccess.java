package com.etnet.ui.toprank.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;

public class StockDataAccess {

    List<StockInfo> blankList = new ArrayList<StockInfo>();
    List<StockInfo> dataList = blankList;
    HashMap<String, StockInfo> dataListMap = new HashMap<String, StockInfo>();
    int startIndex = 0;

    public com.etnet.ui.util.GeneralSort generalSort = new com.etnet.ui.util.GeneralSort();
    private String highlightCode = null;

    public synchronized int getStartIndex() {
        return startIndex;
    }

    public synchronized void setStartIndex(int startIndex) {
        this.startIndex = startIndex;
    }

    public String getHighlightCode() {
        return highlightCode;
    }

    public void setHighlightCode(String highlightCode) {
        this.highlightCode = highlightCode;
    }

    public synchronized List<StockInfo> getDataList() {
        return dataList;
    }

    StockInfoComparator comparator = new StockInfoComparator(0, true);

    public int getOrder() {
        return comparator.getOrder();
    }

    public void setOrder(int order) {
        comparator.setOrder(order);
    }

    public boolean isAsc() {
        return comparator.isAsc();
    }

    public synchronized void setAsc(boolean isAsc) {
        comparator.setAsc(isAsc);
    }

    boolean showBlankData = false;

    public void setShowBlankData() {
        showBlankData = true;
    }

    public synchronized List<String>[] changeCodeList(List<String> codeList) {
        showBlankData = false;
        if (dataList != null && codeList != null) {
            List<String>[] retArray = new ArrayList[2];
            HashSet<String> newCodeSet = new HashSet(codeList);
            HashSet<String> oldCodeSet = new HashSet();
            // List<StockInfo> newDataList = new ArrayList();
            List<String> removeList = new ArrayList();
            List<String> addList = new ArrayList();
            // dataListMap.clear();
            for (int i = 0; i < dataList.size(); i++) {
                StockInfo si = dataList.get(i);
                oldCodeSet.add(si.getCode());
                if (newCodeSet.contains(si.getCode())) {
                    // newDataList.add(si);
                    dataListMap.put(si.getCode(), si);
                } else {
                    removeList.add(si.getCode());
                    dataListMap.remove(si.getCode());
                }
            }
            for (int i = 0; i < codeList.size(); i++) {
                String code = codeList.get(i);
                if (!oldCodeSet.contains(code)) {
                    StockInfo si = new StockInfo();
                    si.setCode(code);
                    // newDataList.add(si);
                    dataListMap.put(si.getCode(), si);
                    addList.add(code);
                }
            }
            orderValueHasChanged = new boolean[11];
            dataList.clear();
            for (int i = 0; i < codeList.size(); i++) {
                String code = codeList.get(i);
                dataList.add(dataListMap.get(code));
            }
            // this.dataList = newDataList;
            if (this.getOrder() == StockInfoComparator.ORDERBY_CODE) {
                // generalSort.sort(dataList, comparator);
                // Collections.sort(dataList, comparator);
            }
            retArray[0] = removeList;
            retArray[1] = addList;
            return retArray;
        }
        return null;
    }

    boolean[] orderValueHasChanged = new boolean[11];

    public synchronized void reOrder() {
        // generalSort.sort(dataList, comparator);
        // Collections.sort(dataList, comparator);
    }

    public synchronized void generalOrder() {
        generalSort.sort(dataList, comparator);
        // Collections.sort(dataList, comparator);
    }

    public synchronized boolean updateData(QuoteQueue queue, Set<Integer> set) {
        Integer row = null;
        boolean isNeedSort = false;

        if (queue != null) {
            for (int i = 0; i < queue.size(); i++) {
                // this.updateData(queue.getStruct(i));
                row = this.updateData(queue.getStruct(i));
                if (row != null) {
                    set.add(row);
                }
            }
            if (orderValueHasChanged[comparator.getOrder()]) {
                // System.err.println("Do not call sort function.");
                // Collections.sort(dataList, comparator);
                // generalSort.sort(dataList, comparator);
                // System.err.println("comparator order ==" + comparator.getOrder());
                isNeedSort = true;
            }
        }

        return isNeedSort;
    }

    public synchronized StockInfo getData(int row) {
        if (showBlankData) {
            return null;
        } else {
            // if (dataList != null && row >= 0 && row < dataList.size()) {
            // return dataList.get(row);
            // } else
            // return null;
            int index = row - startIndex;
            // System.err.println("row=" + row + "\t startIndex=" +startIndex +
            // "\t index=" + index );

            if (dataList != null && index >= 0 && index < dataList.size()) {
                return dataList.get(index);
            } else
                return null;
        }
    }

    public synchronized Integer updateData(QuoteStruct struct) {
        Integer rowIndexinArray = null;

        if (struct != null) {
            Map<String, Object> map = struct.getFieldValueMap();
            String code = (String) struct.getCode();
            if (dataList != null) {
                StockInfo stockInfo = dataListMap.get(code);
                if (stockInfo != null) {
                    // Step1: To get the row in the array for the update of JTable.
                    for (int i = 0; i < dataList.size(); i++) {
                        if (stockInfo == dataList.get(i)) {
                            rowIndexinArray = new Integer(i);
                        }
                    }

                    // Step 2: To set the value
                    String tcName = (String) map.get(ResManager.getFieldID("nameTChi"));
                    String scName = (String) map.get(ResManager.getFieldID("nameSChi"));
                    String enName = (String) map.get(ResManager.getFieldID("nameEng"));
                    Double nominal = (Double) map.get(ResManager.getFieldID("nominal"));
                    Double stockChange = (Double) map.get(ResManager.getFieldID("change"));
                    Double stockChangePercent = (Double) map.get(ResManager.getFieldID("perChange"));
                    Long turnover = (Long) map.get(ResManager.getFieldID("turnover"));
                    Long volume = (Long) map.get(ResManager.getFieldID("volume"));
                    Long noOfTrans = (Long) map.get(ResManager.getFieldID("noOfTransaction"));
                    String currencyType = (String) map.get(ResManager.getFieldID("currency"));
                    Long turnover_HKD = (Long) map.get(ResManager.getFieldID("Turnover_Sort4Top50"));
                    
                    String stkConnectType = (String) map.get(ResManager.getFieldID("stockConnect"));
                    String profInvtor =  (String) map.get(ResManager.getFieldID("S_SZ_ProfInvestor"));
                    
                    String eventReminderVal = (String) map.get(ResManager.getFieldID("prefixGBName"));

                    if (currencyType != null && currencyType.length() >= 3) {
                        stockInfo.setCurrencyType(currencyType.substring(0, 3));
                    }
                    if (turnover_HKD != null) {
                        stockInfo.setTurnover_HKD(turnover_HKD);
                    }

                    if (tcName != null) {
                        stockInfo.setTcName(tcName);
                    }
                    if (scName != null) {
                        stockInfo.setScName(scName);
                    }
                    if (enName != null) {
                        stockInfo.setEnName(enName);
                    }
                    if (nominal != null) {
                        stockInfo.setNominal(nominal);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_NOMINAL] = true;
                    }
                    if (stockChange != null) {
                        stockInfo.setStockChange(stockChange);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_STOCKCHANGE] = true;
                    }
                    if (stockChangePercent != null) {
                        stockInfo.setStockChangePercent(stockChangePercent / 100);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_STOCKCHANGEPERCENT] = true;
                    }
                    if (turnover != null) {
                        stockInfo.setTurnover(turnover);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_TURNOVER] = true;
                    }
                    if (volume != null) {
                        stockInfo.setVolume(volume);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_VOLUMN] = true;
                    }
                    if (noOfTrans != null) {
                        stockInfo.setNoOfTrans(noOfTrans);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_NOOFTRANS] = true;
                    }

                    Double high = (Double) map.get(ResManager.getFieldID("high"));
                    Double low = (Double) map.get(ResManager.getFieldID("low"));
                    if (high != null) {
                        stockInfo.setHigh(high);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_HIGH] = true;
                    }

                    if (low != null) {
                        stockInfo.setLow(low);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_LOW] = true;
                    }
                    
                    if (stkConnectType != null) {
                        stockInfo.setStockConnectType(stkConnectType);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_STOCK_CONNECT] = true;
                    }

                    if (profInvtor  != null) {
                        stockInfo.setProfInvtor(profInvtor);
                    }

                    
                    if (eventReminderVal != null) {
                        stockInfo.setEventReminder(eventReminderVal);
                    }

                    // add on 2010-3-4, to get CBBC called or not
                    Long called = (Long) map.get(ResManager.getFieldID("Called"));
                    if (called != null) {
                        called = called % 2;
                        stockInfo.setCalled((called == 1) ? true : false);
                    }
                }
            }
        }

        return rowIndexinArray;
    }
}
