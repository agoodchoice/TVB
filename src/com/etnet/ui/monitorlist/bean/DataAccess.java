package com.etnet.ui.monitorlist.bean;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.sortedstruct.SortComparator;
import com.etnet.storage.struct.sortedstruct.SortOrder;
import com.etnet.ui.ResManager;

public class DataAccess {
    public com.etnet.ui.util.GeneralSort generalSort = new com.etnet.ui.util.GeneralSort();
    private List<Info> dataList = new ArrayList<Info>();
    private HashMap<String, Info> dataListMap = new HashMap<String, Info>();
    private int startIndex;

    private boolean isWarrant = true;
    private SortOrder sortOrder = null;
    private SortComparator sortComparator = null;
    private String cbbcWarCode;

    private List<String> calledCBBCCodelist = new ArrayList<String>();

    public String toString() {
    	return dataList.toString();
    }
    public String getCbbcWarCode() {
        return cbbcWarCode;
    }

    public void setCbbcWarCode(String cbbcWarCode) {
        this.cbbcWarCode = cbbcWarCode;
    }

    public int getDataIndex(String code) {
        int index = -1;
        if ((code != null) && (dataList != null) && (dataList.size() > 0)) {
            int i = 0;
            Info info = null;
            while (i < dataList.size()) {
                info = dataList.get(i);
                if (info != null) {
                    if (code.equals(info.getCode())) {
                        index = i;
                        break;
                    }
                }
                i++;
            }
        }
        return index;
    }

    /**
     * @return the sortOrder
     */
    public SortOrder getSortOrder() {
        return sortOrder;
    }

    /**
     * @param sortOrder
     *            the sortOrder to set
     */
    public void setSortOrder(SortOrder sortOrder) {
        this.sortOrder = sortOrder;
        sortComparator = new SortComparator(this.sortOrder);
    }

    public void clearData() {
        dataList.clear();
        this.setStartIndex(0);
    }

    public List<Info> getDataList() {
        return dataList;
    }

    public void setDataList(List<Info> dataList) {
        this.dataList = dataList;
    }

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
            List<Info> newDataList = new ArrayList();
            List<String> removeList = new ArrayList();
            List<String> addList = new ArrayList();
            dataListMap.clear();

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
                }
            }

            this.dataList = newDataList;
            // We do not need to sort it. because NSS help us to sort it at this time.
            // if(startIndex != 0) 
			{
            	Collections.sort(dataList, sortComparator);
			}
			
            retArray[0] = removeList;
            retArray[1] = addList;
            return retArray;
        }
        
        return null;
    }

    public Info getData(int row) {
        if (dataList != null) {
            int index = row - startIndex;
            if (index >= 0 && index < dataList.size())
                return dataList.get(index);
            else
                return null;
        } else
            return null;
    }

    public void sortData() {
        if ((dataList != null) && (sortComparator != null)) {
            Collections.sort(dataList, sortComparator);
        }
    }

    private boolean isNeedSort = false;

    /*
     * set: which rows should be update in the Jtable.
     */
    public boolean updateData(QuoteQueue queue, Set<Integer> set) {
        Integer row = null;
        boolean hasSorted = false;
        
        if (queue != null) {
            for (int i = 0; i < queue.size(); i++) {
                row = this.updateData(queue.getStruct(i));
                if (row != null) {
                    set.add(row);
                }
            }

            if (isNeedSort || queue.isSnapShot()) {
                //generalSort.sort(dataList, sortComparator);
                Collections.sort(dataList,sortComparator );
                hasSorted = true;
                isNeedSort = false;
            }
        }
        
        return hasSorted;
    }

    public Integer updateData(QuoteStruct struct) {
        Integer rowIndexinArray = null;
        if (struct != null) {
            Map<String, Object> map = struct.getFieldValueMap();

            String code = struct.getCode();
            if (dataList != null) {
                Info info = dataListMap.get(code);
                if (info != null) {
                    // Step1: To get the row in the array for the update of JTable.
                    for (int i = 0; i < dataList.size(); i++) {
                        if (info == dataList.get(i)) {
                            rowIndexinArray = new Integer(i);
                        }
                    }

                    List<String> allSortFieldIds = sortOrder.getAllSortFieldIds();
                    // boolean isNeedSort = false;
                    String fieldID = null;

                    fieldID = ResManager.getFieldID("nameTChi");
                    String tcName = (String) map.get(fieldID);
                    if (tcName != null) {
                        info.setTcName(tcName);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("nameSChi");
                    String scName = (String) map.get(fieldID);
                    if (scName != null) {
                        info.setScName(scName);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("nameEng");
                    String enName = (String) map.get(fieldID);
                    if (enName != null) {
                        info.setEnName(enName);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("IssuerShortTcName");
                    String tcIssuerName = (String) map.get(fieldID);
                    if (tcIssuerName != null) {
                        info.setTcIssuerName(tcIssuerName);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("IssuerShortScName");
                    String scIssuerName = (String) map.get(fieldID);
                    if (scIssuerName != null) {
                        info.setScIssuerName(scIssuerName);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("IssuerShortEnName");
                    String enIssuerName = (String) map.get(fieldID);
                    if (enIssuerName != null) {
                        info.setEnIssuerName(enIssuerName);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("secType");
                    String type = (String) map.get(fieldID);
                    if (type != null) {
                        info.setType(type);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("nominal");
                    Double nominal = (Double) map.get(fieldID);
                    if (nominal != null) {
                        info.setNominal(nominal);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("change");
                    Double change = (Double) map.get(fieldID);
                    if (change != null) {
                        info.setChg(change);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("perChange");
                    Double perChange = (Double) map.get(fieldID);
                    if (perChange != null) {
                        info.setPercentChg(perChange / 100);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("turnover");
                    Long turnover = (Long) map.get(fieldID);
                    if (turnover != null) {
                        info.setTurnover(turnover);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("noOfTransaction");
                    Long noOfTran = (Long) map.get(fieldID);
                    if (noOfTran != null) {
                        info.setNoOfTran(noOfTran);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("bid");
                    Double bid = (Double) map.get(fieldID);
                    if (bid != null) {
                        info.setBid(bid);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("ask");
                    Double ask = (Double) map.get(fieldID);
                    if (ask != null) {
                        info.setAsk(ask);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("exercsePrice");
                    Double strikePrice = (Double) map.get(fieldID);
                    if (strikePrice != null) {
                        info.setStrikePrice(strikePrice);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("perPremium");
                    Double perPremium = (Double) map.get(fieldID);
                    if (perPremium != null) {
                        info.setPercentPrem(perPremium / 100);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("availableTradingDay");
                    Long availableTradingDay = (Long) map.get(fieldID);
                    if (availableTradingDay != null) {
                        info.setAvailableTrDay(availableTradingDay);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("perOutstandingQuantity");
                    Double perOutQty = (Double) map.get(fieldID);
                    if (perOutQty != null) {
                        info.setPerOutQty(perOutQty / 100);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("outstandingQuantity");
                    Long outQty = (Long) map.get(fieldID);
                    if (outQty != null) {
                        info.setOutQty(outQty);
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    fieldID = ResManager.getFieldID("expiryDate");
                    String expiryDate = (String) map.get(fieldID);
                    if (expiryDate != null) {
                        info.setExpiryDate(this.formatExpiryDate(expiryDate));
                        isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                    }

                    if (this.isWarrant) {
                        fieldID = ResManager.getFieldID("perIV");
                        Double perIV = (Double) map.get(fieldID);
                        if (perIV != null) {
                            info.setIV(perIV / 100);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }

                        fieldID = ResManager.getFieldID("PerMoneyness");
                        Double moneyness = (Double) map.get(fieldID);
                        if (moneyness != null) {
                            info.setPerMoneyness(moneyness / 100);
                            info.setMoneyness(moneyness / 100);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }

                        fieldID = ResManager.getFieldID("effectiveGearingRatio");
                        Double EGRatio = (Double) map.get(fieldID);
                        if (EGRatio != null) {
                            info.setEGratio(EGRatio);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }

                        fieldID = ResManager.getFieldID("entitlementRatio");
                        Double enTitlementRatio = (Double) map.get(fieldID);
                        if (enTitlementRatio != null) {
                            info.setEntitlementRatio(enTitlementRatio);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }

                        fieldID = ResManager.getFieldID("delta");
                        Double delta = (Double) map.get(fieldID);
                        if (delta != null) {
                            info.setDelta(delta / 100);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }
                        
                        fieldID = ResManager.getFieldID("D_isInTheRange");
                        String isInTheRange = (String) map.get(fieldID);
                        if (isInTheRange != null) {
                            info.setInoutofRange(isInTheRange);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
//							System.err.println("allSortFieldIds=" + allSortFieldIds 
//									+"\t fieldID=" + fieldID );
                        }
                        
                        Double doubleValue = null;
                        if ((doubleValue = getDouleFieldValue("D_PotentialReturn", map)) != null) {
                            info.setPotentialReturn(doubleValue);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }

                        if ((doubleValue = getDouleFieldValue("D_StrikeDistanceRate", map)) != null) {
                            info.setDistanceToStrikeRate(doubleValue);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }

                        if ((doubleValue = getDouleFieldValue("D_UpperStrikeDistanceRate", map)) != null) {
                            info.setDistanceToUpperRate(doubleValue);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }
                        
                        if ((doubleValue = getDouleFieldValue("D_LowerStrikeDistanceRate", map)) != null) {
                            info.setDistanceToLowerRate(doubleValue);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }

                        if ((doubleValue = getDouleFieldValue("D_UpperStrikeDistance", map)) != null) {
                            info.setDistanceToUpper(doubleValue);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }
                        
                        if ((doubleValue = getDouleFieldValue("D_LowerStrikeDistance", map)) != null) {
                            info.setDistanceToLower(doubleValue);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }
                        
                        
                        if ((doubleValue = getDouleFieldValue("D_LowerStrikePrice", map)) != null) {
                        	info.setLowerStrike(doubleValue);                             
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }
                        
                        if ((doubleValue = getDouleFieldValue("D_UpperStrikePrice", map)) != null) {
                            info.setUpperStrike(doubleValue);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }
                        
                        if ((doubleValue = getDouleFieldValue("D_StrikeWidth", map)) != null) {
                            info.setRangeWidth(doubleValue);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }

                    } else {
                        fieldID = ResManager.getFieldID("callPrice");
                        Double callPrice = (Double) map.get(fieldID);
                        if (callPrice != null) {
                            info.setCallPrice(callPrice);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }

                        fieldID = ResManager.getFieldID("PerChgToCallPrice");
                        Double perChgToCp = (Double) map.get(fieldID);
                        if (perChgToCp != null) {
                            info.setPerChgToCallPrice(perChgToCp / 100);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }

                        fieldID = ResManager.getFieldID("gearingRatio");
                        Double GRatio = (Double) map.get(fieldID);
                        if (GRatio != null) {
                            info.setGRatio(GRatio);
                            isNeedSort = allSortFieldIds.contains(fieldID) ? true : isNeedSort;
                        }

                        // add on 2010-12-1, to get CBBC called or not
                        fieldID = ResManager.getFieldID("Called");
                        Long called = (Long) map.get(fieldID);
                        if (called != null) {
                            called = called % 2;
                            info.setCalled((called == 1) ? true : false);
                        }
                    }
                }
            }
        }

        return rowIndexinArray;
    }

    private Double getDouleFieldValue(String fieldString, Map<String, Object> map) {
    	 //Double doubleValue = null;
         String fieldID = ResManager.getFieldID(fieldString);
         Double doubleValue = (Double) map.get(fieldID);
    	 return doubleValue;
    }
    public int getEndIndex() {
        if (dataList != null)
            return startIndex + dataList.size() - 1;
        else
            return startIndex;
    }

    public void setWarrant(boolean isWarrant) {
        this.isWarrant = isWarrant;
    }

    public boolean isWarrant() {
        return isWarrant;
    }

    private SimpleDateFormat srcExpiryDateFormat = new SimpleDateFormat("MM/dd/yyyy");
    private SimpleDateFormat desDateFormat = new SimpleDateFormat("yyyy/MM/dd");

    private String formatExpiryDate(String value) {
        String expiryDate = "";
        if ((value != null) && (!value.trim().equalsIgnoreCase(""))) {
            try {
                expiryDate = desDateFormat.format(srcExpiryDateFormat.parse(value));
            } catch (ParseException e) {
                System.out.println("ExpiryDate format err ! ");
            }
        }
        return expiryDate;
    }

    public List<String> getCalledCBBCCodelist() {
        return calledCBBCCodelist;
    }

    public void setCalledCBBCCodelist(List<String> calledCBBCCodelist) {
        this.calledCBBCCodelist = calledCBBCCodelist;
    }
}
