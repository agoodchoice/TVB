package com.etnet.ui.sector.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.sector.etf.EtfStockInfoComparator;

public class EtfDataAccess {
    private List<EtfStockInfo> dataList = new ArrayList<EtfStockInfo>();
    private HashMap<String, EtfStockInfo> dataListMap = new HashMap<String, EtfStockInfo>();
    private String highlightCode = null;

    public com.etnet.ui.util.GeneralSort generalSort = new com.etnet.ui.util.GeneralSort();

    public synchronized String getHighlightCode() {
        return highlightCode;
    }

    public synchronized void setHighlightCode(String highlightCode) {
        this.highlightCode = highlightCode;
    }

    public EtfDataAccess() {
        comparator.setOrder(StockInfoComparator.ORDERBY_CODE);
        comparator.setAsc(true);
    }

    public synchronized void clearData() {
        dataList.clear();
        this.setStartIndex(0);
    }

    public synchronized List<EtfStockInfo> getDataList() {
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

    EtfStockInfoComparator comparator = new EtfStockInfoComparator();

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
                EtfStockInfo si = dataList.get(i);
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
                    EtfStockInfo si = new EtfStockInfo();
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

    public synchronized EtfStockInfo getData(int row) {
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
                EtfStockInfo stockInfo = dataListMap.get(code);
                if (stockInfo != null) {
                    // Step1: To get the row in the array for the update of JTable.
                    for (int i = 0; i < dataList.size(); i++) {
                        if (stockInfo == dataList.get(i)) {
                            rowIndexinArray = new Integer(i);
                            break;
                        }
                    }

                    // Step 2: To set the value
                    Double nominal = (Double) map.get(ResManager.getFieldID("nominal"));
                    Double stockChange = (Double) map.get(ResManager.getFieldID("change"));
                    Double stockChangePercent = (Double) map.get(ResManager.getFieldID("perChange"));
                    Double navValue = (Double) map.get(ResManager.getFieldID("Etf_Nav"));
                    Double premValue = (Double) map.get(ResManager.getFieldID("Etf_Prem"));
                    if (stockInfo.getTcName() == null) {
                        String tcName = (String) map.get(ResManager.getFieldID("nameTChi"));
                        stockInfo.setTcName(tcName);
                        orderValueHasChanged[EtfStockInfoComparator.ORDERBY_NAME] = true;
                    }
                    if (stockInfo.getScName() == null) {
                        String scName = (String) map.get(ResManager.getFieldID("nameSChi"));
                        stockInfo.setScName(scName);
                        orderValueHasChanged[EtfStockInfoComparator.ORDERBY_NAME] = true;
                    }
                    if (stockInfo.getEnName() == null) {
                        String enName = (String) map.get(ResManager.getFieldID("nameEng"));
                        stockInfo.setEnName(enName);
                        orderValueHasChanged[EtfStockInfoComparator.ORDERBY_NAME] = true;
                    }
                    if (nominal != null) {
                        stockInfo.setNominal(nominal);
                        orderValueHasChanged[EtfStockInfoComparator.ORDERBY_NOMINAL] = true;
                    }
                    if (stockChange != null) {
                        stockInfo.setStockChange(stockChange);
                        orderValueHasChanged[EtfStockInfoComparator.ORDERBY_STOCKCHANGE] = true;
                    }
                    if (stockChangePercent != null) {
                        stockInfo.setStockChangePercent(stockChangePercent / 100);
                        orderValueHasChanged[EtfStockInfoComparator.ORDERBY_STOCKCHANGEPERCENT] = true;
                    }
                    if (navValue != null) {
                        stockInfo.setNav(navValue);
                        orderValueHasChanged[EtfStockInfoComparator.ORDERBY_NAV] = true;
                    }
                    if (premValue != null) {
                        // stockInfo.setPrem(premValue);
                        stockInfo.setPrem(premValue / 100);
                        orderValueHasChanged[EtfStockInfoComparator.ORDERBY_PREM] = true;
                    }

                    if (stockInfo.getTcUnderlyAsset() == null) {
                        String tcName = (String) map.get(ResManager.getFieldID("Tc_UnderlyAsset"));
                        stockInfo.setTcUnderlyAsset(tcName);
                        orderValueHasChanged[EtfStockInfoComparator.ORDERBY_NAME] = true;
                    }
                    if (stockInfo.getScUnderlyAsset() == null) {
                        String scName = (String) map.get(ResManager.getFieldID("Sc_UnderlyAsset"));
                        stockInfo.setScUnderlyAsset(scName);
                        orderValueHasChanged[EtfStockInfoComparator.ORDERBY_NAME] = true;
                    }
                    if (stockInfo.getEnUnderlyAsset() == null) {
                        String enName = (String) map.get(ResManager.getFieldID("En_UnderlyAsset"));
                        stockInfo.setEnUnderlyAsset(enName);
                        orderValueHasChanged[EtfStockInfoComparator.ORDERBY_NAME] = true;
                    }

                    if (stockInfo.getTcAsset() == null) {
                        String tcName = (String) map.get(ResManager.getFieldID("Tc_Asset"));
                        stockInfo.setTcAsset(tcName);
                        orderValueHasChanged[EtfStockInfoComparator.ORDERBY_NAME] = true;
                    }
                    if (stockInfo.getScAsset() == null) {
                        String scName = (String) map.get(ResManager.getFieldID("Sc_Asset"));
                        stockInfo.setScAsset(scName);
                        orderValueHasChanged[EtfStockInfoComparator.ORDERBY_NAME] = true;
                    }
                    if (stockInfo.getEnAsset() == null) {
                        String enName = (String) map.get(ResManager.getFieldID("En_Asset"));
                        stockInfo.setEnAsset(enName);
                        orderValueHasChanged[EtfStockInfoComparator.ORDERBY_NAME] = true;
                    }

                }
            }
        }
        return rowIndexinArray;
    }
}
