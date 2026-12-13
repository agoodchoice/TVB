package com.etnet.ui.sector.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.BuySellBarStruct;
import com.etnet.storage.struct.sortedstruct.SortFieldInfo;
import com.etnet.ui.ResManager;

/**
 * 2010-05-05 Rockyo, To Improve Jtable performance
 */

public class StockDataAccess {
    List<StockInfo> dataList = new ArrayList<StockInfo>();
    HashMap<String, StockInfo> dataListMap = new HashMap<String, StockInfo>();
    private String highlightCode = null;
    private int accessType = 0;

    public com.etnet.ui.util.GeneralSort generalSort = new com.etnet.ui.util.GeneralSort();

    public synchronized String getHighlightCode() {
        return highlightCode;
    }

    public synchronized void setHighlightCode(String highlightCode) {
        this.highlightCode = highlightCode;
    }

    public StockDataAccess() {
        comparator.setOrder(StockInfoComparator.ORDERBY_CODE);
        comparator.setAsc(true);
    }

    public StockDataAccess(int accessType) {
        this.accessType = accessType;
        comparator.setOrder(StockInfoComparator.ORDERBY_CODE);
        comparator.setAsc(true);
        if (accessType == 1) {
            initHotMapValue();
        }
    }

    public synchronized void clearData() {
        dataList.clear();
        this.setStartIndex(0);
    }

    public synchronized List<StockInfo> getDataList() {
        return dataList;
    }

    int startIndex;

    public synchronized int getOrder() {
        return comparator.getOrder();
    }

    public synchronized void setOrder(int order) {
        comparator.setOrder(order);
    }

    public synchronized boolean isAsc() {
        return comparator.isAsc();
    }

    public synchronized void setAsc(boolean isAsc) {
        comparator.setAsc(isAsc);
    }

    StockInfoComparator comparator = new StockInfoComparator();

    public synchronized int getStartIndex() {
        return startIndex;
    }

    public synchronized void setStartIndex(int startIndex) {
        this.startIndex = startIndex;
    }

    public synchronized List<String>[] changeCodeList(List<String> codeList) {
        if (dataList != null && codeList != null) {
            List<String>[] retArray = new ArrayList[2];
            HashSet<String> newCodeSet = new HashSet(codeList);
            HashSet<String> oldCodeSet = new HashSet();
            List<String> removeList = new ArrayList();
            List<String> addList = new ArrayList();
            for (int i = 0; i < dataList.size(); i++) {
                StockInfo si = dataList.get(i);
                oldCodeSet.add(si.getCode());
                if (newCodeSet.contains(si.getCode())) {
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
                    dataListMap.put(si.getCode(), si);
                    addList.add(code);
                }
            }
            orderValueHasChanged = new boolean[12];
            dataList.clear();
            for (int i = 0; i < codeList.size(); i++) {
                String code = codeList.get(i);
                dataList.add(dataListMap.get(code));
            }
            retArray[0] = removeList;
            retArray[1] = addList;
            return retArray;
        }
        return null;
    }

    boolean[] orderValueHasChanged = new boolean[12];

    public synchronized StockInfo getData(int row) {
        if (dataList != null) {
            int index = row - startIndex;
            if (index >= 0 && index < dataList.size())
                return dataList.get(index);
            else
                return null;
        } else
            return null;
    }

    public synchronized void updateData(QuoteQueue queue) {
        if (queue != null) {
            for (int i = 0; i < queue.size(); i++) {
                this.updateData(queue.getStruct(i));
            }
        }
    }

    /*
     * set: which rows should be update in the Jtable.
     */
    public synchronized boolean updateData(QuoteQueue queue, Set<Integer> set) {
        // Set<Integer> set = new TreeSet<Integer>();
        Integer row = null;
        boolean isNeedSort = false;

        if (queue != null) {
            for (int i = 0; i < queue.size(); i++) {
                row = this.updateData(queue.getStruct(i));
                if (row != null) {
                    set.add(row);
                }
            }

            if (orderValueHasChanged[comparator.getOrder()]) {
                if (accessType == 1) {
                    hotStockSort();
                }
                isNeedSort = true;
            }
        }

        return isNeedSort;
    }

    ResManager resManger = ResManager.getInstance();

    public synchronized void reOrder() {
    }

    public synchronized void generalOrder() {
        generalSort.sort(dataList, comparator);
    }

    /*
     * return value: which row should be update in the Jtable
     */
    public synchronized Integer updateData(QuoteStruct struct) {

        Integer rowIndexinArray = null;

        if (struct != null) {
            Map map = struct.getFieldValueMap();
            String code = struct.getCode();
            if (dataList != null) {
                StockInfo stockInfo = dataListMap.get(code);
                if (stockInfo != null) {
                    // Step1: To get the row in the array for the update of JTable.
                    for (int i = 0; i < dataList.size(); i++) {
                        if (stockInfo == dataList.get(i)) {
                            rowIndexinArray = new Integer(i);
                            break;
                        }
                    }

                    // Step 2: To set the value

                    String profInvtor =  (String) map.get(ResManager.getFieldID("S_SZ_ProfInvestor"));
                    

                    
                    Double nominal = (Double) map.get(ResManager.getFieldID("nominal"));
                    Double stockChange = (Double) map.get(ResManager.getFieldID("change"));
                    Double stockChangePercent = (Double) map.get(ResManager.getFieldID("perChange"));
                    BuySellBarStruct barStruct = (BuySellBarStruct) map.get(ResManager
                            .getFieldID("buySellTurnoverRatioBar"));
                    Long turnover = (Long) map.get(ResManager.getFieldID("turnover"));
                    Double highNominal = (Double) map.get(ResManager.getFieldID("high"));
                    Double lowNominal = (Double) map.get(ResManager.getFieldID("low"));
                    Double wkHigh52 = (Double) map.get(ResManager.getFieldID("52WkHigh"));
                    Double wkLow52 = (Double) map.get(ResManager.getFieldID("52WkLow"));
                    Double marketCap = (Double) map.get(ResManager.getFieldID("marketCap"));
                    Double peRatio = (Double) map.get(ResManager.getFieldID("PERatio"));
                    String stockConnectShType = (String) map.get(ResManager.getFieldID("stockConnect"));
                    String eventReminderVal = (String) map.get(ResManager.getFieldID("prefixGBName"));
                    
                    String stockConnectSzType = (String) map.get(ResManager.getFieldID("S_HK_SZ_StockConnect"));
                    
                    if(profInvtor != null){
                    	stockInfo.setProfInvtor(profInvtor);
                    }
                    
                    if(stockConnectSzType != null){
                    	stockInfo.setStockConnectSZType(stockConnectSzType);
                    }
                    
                    if (stockInfo.getTcName() == null) {
                        String tcName = (String) map.get(ResManager.getFieldID("nameTChi"));
                        stockInfo.setTcName(tcName);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_NAME] = true;
                    }
                    if (stockInfo.getScName() == null) {
                        String scName = (String) map.get(ResManager.getFieldID("nameSChi"));
                        stockInfo.setScName(scName);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_NAME] = true;
                    }
                    if (stockInfo.getEnName() == null) {
                        String enName = (String) map.get(ResManager.getFieldID("nameEng"));
                        stockInfo.setEnName(enName);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_NAME] = true;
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
                    if (barStruct != null) {
                        stockInfo.setBarStruct(barStruct);
                    }
                    if (turnover != null) {
                        stockInfo.setTurnover(turnover);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_TURNOVER] = true;
                    }
                    if (highNominal != null) {
                        stockInfo.setHighNominal(highNominal);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_HIGHNOMINAL] = true;
                    }
                    if (lowNominal != null) {
                        stockInfo.setLowNominal(lowNominal);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_LOWNOMINAL] = true;
                    }

                    if (wkHigh52 != null) {
                        stockInfo.setWkHigh52(wkHigh52);
                    }
                    if (wkLow52 != null) {
                        stockInfo.setWkLow52(wkLow52);
                    }

                    if (marketCap != null) {
                        stockInfo.setMarketCap(marketCap.longValue());
                        orderValueHasChanged[StockInfoComparator.ORDERBY_MARKETCAP] = true;
                    }
                    if (peRatio != null) {
                        stockInfo.setPeRatio(peRatio);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_PERATIO] = true;
                    }

                    if (stockConnectShType != null) {
                        stockInfo.setStockConnectSHType(stockConnectShType);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_STOCKCONNECTTYPE] = true;
                    }
                    if (eventReminderVal != null) {
                        stockInfo.setEventReminder(eventReminderVal);
                        orderValueHasChanged[StockInfoComparator.ORDERBY_EVENT_REMINDER] = true;
                    }
                }
            }
        }
        return rowIndexinArray;
    }

    public int sortType = 4;
    private static HashMap<String, String> colHotADMap = new HashMap<String, String>();

    public void hotStockSort() {
        synchronized (dataList) {
            List<StockInfo> tempList = new ArrayList<StockInfo>();
            tempList.addAll(dataList);
            comparator.order = sortType;
            comparator.setAsc(colHotADMap.get(sortType + "").equals(SortFieldInfo.SORT_ASC));
            Collections.sort(tempList, comparator);
            dataList = tempList;
        }
    }

    public void changeSortAD(int col) {
        String ad = colHotADMap.get(col + "");
        if (ad.equals(SortFieldInfo.SORT_DES)) {
            ad = SortFieldInfo.SORT_ASC;
        } else {
            ad = SortFieldInfo.SORT_DES;
        }
        colHotADMap.put(col + "", ad);
    }

    private void initHotMapValue() {
        // code
        colHotADMap.put("0", SortFieldInfo.SORT_ASC);
        // name
        colHotADMap.put("9", SortFieldInfo.SORT_ASC);
        // nominal
        colHotADMap.put("1", SortFieldInfo.SORT_DES);
        // stockchange
        colHotADMap.put("2", SortFieldInfo.SORT_DES);
        colHotADMap.put("3", SortFieldInfo.SORT_DES);
        colHotADMap.put("4", SortFieldInfo.SORT_DES);
        colHotADMap.put("5", SortFieldInfo.SORT_DES);
		//Low
        colHotADMap.put("6", SortFieldInfo.SORT_ASC);
		//Mkt.Cap
        colHotADMap.put("7", SortFieldInfo.SORT_DES);
        colHotADMap.put("8", SortFieldInfo.SORT_DES);
    }
}
