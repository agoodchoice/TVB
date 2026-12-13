package com.etnet.ui.turnover.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.TurnoverCBBCStruct;
import com.etnet.storage.struct.fieldstruct.TurnoverWarrStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.turnover.TurnoverScreen;

public class DataAccess {
    List<StockInfo> blankList = new ArrayList<StockInfo>();
    List<StockInfo> dataList = blankList;
    HashMap<String, StockInfo> dataListMap = new HashMap<String, StockInfo>();

    public void clearData() {
        dataList = blankList;
        this.setStartIndex(0);
        this.setOrder(StockInfoComparator.ORDERBY_CBBC_ALL_TURNOVER);
        this.setAsc(true);
    }

    public List<StockInfo> getDataList() {
        return dataList;
    }

    public void setDataList(List<StockInfo> dataList) {
        this.dataList = dataList;
    }

    int startIndex;
    int order = StockInfoComparator.ORDERBY_CBBC_ALL_TURNOVER;

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
        comparator.setOrder(order);
    }

    boolean isAsc = false;

    public boolean isAsc() {
        return isAsc;
    }

    public void setAsc(boolean isAsc) {
        this.isAsc = isAsc;
        comparator.setAsc(isAsc);
    }

    StockInfoComparator comparator = new StockInfoComparator(order, isAsc);

    public int getStartIndex() {
        return startIndex;
    }

    public void setStartIndex(int startIndex) {
        this.startIndex = startIndex;
    }

    public List<String>[] changeCodeList(List<String> codeList) {
        if (dataList != null && codeList != null) {
            List<String>[] retArray = new ArrayList[2];
            HashSet<String> newCodeSet = new HashSet(codeList);
            HashSet<String> oldCodeSet = new HashSet();
            List<StockInfo> newDataList = new ArrayList();
            List<String> removeList = new ArrayList();
            List<String> addList = new ArrayList();
            dataListMap.clear();
            for (int i = 0; i < dataList.size(); i++) {
                StockInfo si = dataList.get(i);
                oldCodeSet.add(si.getCode());
                if (newCodeSet.contains(si.getCode())) {
                    newDataList.add(si);
                    dataListMap.put(si.getCode(), si);
                } else {
                    removeList.add(si.getCode());
                }
            }
            for (int i = 0; i < codeList.size(); i++) {
                String code = codeList.get(i);
                if (!oldCodeSet.contains(code)) {
                    StockInfo si = new StockInfo();
                    si.setCode(code);
                    newDataList.add(si);
                    dataListMap.put(si.getCode(), si);
                    addList.add(code);
                }
            }
            orderValueHasChanged = new boolean[4];
            this.dataList = newDataList;
            retArray[0] = removeList;
            retArray[1] = addList;
            return retArray;
        }
        return null;
    }

    boolean[] orderValueHasChanged = new boolean[4];

    public StockInfo getData(int row) {
        if (dataList != null) {
            int index = row - startIndex;
            if (index >= 0 && index < dataList.size()) {
                // only for temp test // TODO
                // if (index >= 10)
                // {
                // System.out.println("index = " + index + ", size = " + dataList.size());
                // }
                return dataList.get(index);
            } else
                return null;
        } else
            return null;
    }

    public void updateData(QuoteQueue queue) {
        if (queue != null) {
            for (int i = 0; i < queue.size(); i++) {
                this.updateData(queue.getStruct(i));
            }
            if (orderValueHasChanged[comparator.getOrder()]) {
                Collections.sort(dataList, comparator);
                filterIndexData(dataList);
            }
        }
    }

    public void filterIndexData(List<StockInfo> data) {
        StockInfo info = null;
        info = dataListMap.get(TurnoverScreen.HSI_CODE);
        if (info != null) {
            data.remove(info);
            data.add(0, info);
        }
        info = dataListMap.get(TurnoverScreen.CEI_CODE);
        if (info != null) {
            data.remove(info);
            data.add(1, info);
        }
    }

    public void updateData(QuoteStruct struct) {
        if ((struct != null) && (dataList != null)) {
            String code = struct.getCode();
            StockInfo stockInfo = dataListMap.get(code);
            if (stockInfo != null) {
                Map<String, Object> map = struct.getFieldValueMap();
                Object obj = null;
                String enName = null;
                String scName = null;
                String tcName = null;
                TurnoverWarrStruct warStruct = null;
                TurnoverCBBCStruct cbbcStruct = null;
                Long callTurnover = null;
                Long putTurnover = null;
                Long warAllTurnover = null;
                Long bullTurnover = null;
                Long bearTurnover = null;
                Long cbbcAllTurnover = null;

                obj = map.get(ResManager.getFieldID("nameEng"));
                if (obj != null)
                    enName = (String) obj;
                obj = map.get(ResManager.getFieldID("nameSChi"));
                if (obj != null)
                    scName = (String) obj;
                obj = map.get(ResManager.getFieldID("nameTChi"));
                if (obj != null)
                    tcName = (String) obj;

                obj = map.get(ResManager.getFieldID("UnderlyingWARTurnover"));
                if (obj != null)
                    warStruct = (TurnoverWarrStruct) obj;

                obj = map.get(ResManager.getFieldID("UnderlyingCBBCTurnover"));
                if (obj != null)
                    cbbcStruct = (TurnoverCBBCStruct) obj;

                if (warStruct != null) {
                    warAllTurnover = warStruct.getAllTurnover();
                    callTurnover = warStruct.getCallTurnover();
                    putTurnover = warStruct.getPutTurnover();
                }
                if (cbbcStruct != null) {
                    cbbcAllTurnover = cbbcStruct.getAllTurnover();
                    bullTurnover = cbbcStruct.getBullTurnover();
                    bearTurnover = cbbcStruct.getBearTurnover();
                }

                // temp test
                // System.out.println("code = " + code);
                // System.out.println("warAllTurnover = " + warAllTurnover);
                // System.out.println("callTurnover = " + callTurnover);
                // System.out.println("putTurnover = " + putTurnover);
                // System.out.println("cbbcAllTurnover = " + cbbcAllTurnover);
                // System.out.println("bullTurnover = " + bullTurnover);
                // System.out.println("bearTurnover = " + bearTurnover);

                if (enName != null) {
                    stockInfo.setEnName(enName);
                }
                if (scName != null) {
                    stockInfo.setScName(scName);
                }
                if (tcName != null) {
                    stockInfo.setTcName(tcName);
                }

                if (warAllTurnover != null) {
                    stockInfo.setWarAllTurnover(warAllTurnover);
                    orderValueHasChanged[0] = true;
                }
                if (callTurnover != null) {
                    stockInfo.setCallTurnover(callTurnover);
                }
                if (putTurnover != null) {
                    stockInfo.setPutTurnover(putTurnover);
                }
                if (cbbcAllTurnover != null) {
                    stockInfo.setCbbcAllTurnover(cbbcAllTurnover);
                    orderValueHasChanged[1] = true;
                }
                if (bullTurnover != null) {
                    stockInfo.setBullTurnover(bullTurnover);
                }
                if (bearTurnover != null) {
                    stockInfo.setBearTurnover(bearTurnover);
                }
            }
        }
    }
}
