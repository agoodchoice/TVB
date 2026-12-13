package com.etnet.ui.sector.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.translog.Util;

public class AHShareDataAccess {
    List<HShareStockInfo> blankList = new ArrayList<HShareStockInfo>();
    List<HShareStockInfo> dataList = blankList;
    
    private String highlightCode = null;
    int startIndex = 0;
    boolean isADRData = false;
    boolean isADRDataEmpty = true;
    private Double ahRatio = null;
    
    HashMap<String, HShareStockInfo> dataListMap = new HashMap<String, HShareStockInfo>();
    
    HashMap<String, AShareStockInfo> aShareDataListMap = new HashMap<String, AShareStockInfo>();
    
    AHShareStockInfoComparator comparator = new AHShareStockInfoComparator(0, true);

    public void setAhRatio(Double ahRatio) {
    	this.ahRatio = ahRatio;

    	for(String stockCode : aShareDataListMap.keySet()) {
        	String hcode = Util.getHShareCode(stockCode);
        	if(hcode != null && this.ahRatio != null) {
        		calculateAhPremium(stockCode,hcode);
        	}
    	}
    }

    public boolean isADRDataEmpty() {
        return isADRDataEmpty;
    }

    public com.etnet.ui.util.GeneralSort generalSort = new com.etnet.ui.util.GeneralSort();

    public int getStartIndex() {
        return startIndex;
    }

    public void setStartIndex(int startIndex) {
        this.startIndex = startIndex;
    }

    public String getHighlightCode() {
        return highlightCode;
    }

    public void setHighlightCode(String highlightCode) {
        this.highlightCode = highlightCode;
    }

    public void CleanData() {
        this.isADRDataEmpty = true;
    }

    public void setDataList(List<HShareStockInfo> dataList) {
        this.dataList = dataList;
    }

    public List<HShareStockInfo> getDataList() {
        return dataList;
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
            List<HShareStockInfo> newDataList = new ArrayList();
            List<String> removeList = new ArrayList();
            List<String> addList = new ArrayList();
            dataListMap.clear();
            if (isAShareData) {
                aShareDataListMap.clear();
            }
            for (int i = 0; i < dataList.size(); i++) {
                HShareStockInfo hShareStockInfo = dataList.get(i);
                oldCodeSet.add(hShareStockInfo.getStockCode());
                if (newCodeSet.contains(hShareStockInfo.getStockCode())) {
                    newDataList.add(hShareStockInfo);
                    dataListMap.put(hShareStockInfo.getStockCode(), hShareStockInfo);
                } else {
                    removeList.add(hShareStockInfo.getStockCode());
                }
            }
            for (int i = 0; i < codeList.size(); i++) {
                String code = codeList.get(i);
                if (!oldCodeSet.contains(code)) {
                    HShareStockInfo hShareStockInfo = new HShareStockInfo();
                    hShareStockInfo.setStockCode(code);
                    newDataList.add(hShareStockInfo);
                    dataListMap.put(hShareStockInfo.getStockCode(), hShareStockInfo);
                    addList.add(code);
                    if (isAShareData) {
                        String aShareCode = Util.getAShareCode(code);
                        if (aShareCode != null) {
                            AShareStockInfo aShareStockInfo = new AShareStockInfo();
                            // aShareStockInfo.setRealCode("A." + aShareCode);
                            aShareStockInfo.setRealCode(aShareCode);
                            // aShareStockInfo.setShowCode(aShareCode);
                            String showCode = aShareCode;
                            int dotIndex = aShareCode.indexOf(".");
                            if(dotIndex > 0 ) {
                            	showCode = aShareCode.substring(dotIndex +1);
                            }
                            
                            //aShareStockInfo.setShowCode(aShareCode.substring(2));
                            aShareStockInfo.setShowCode(showCode);
                            aShareDataListMap.put(aShareStockInfo.getRealCode(), aShareStockInfo);
                            hShareStockInfo.setAShareInfo(aShareStockInfo);
                        }
                    }
                }
            }
            // orderValueHasChanged = new boolean[12];
            this.dataList = newDataList;
            if (this.getOrder() == AHShareStockInfoComparator.ORDERBY_STOCKCODE) {
                generalSort.sort(dataList, comparator);
            }
            retArray[0] = removeList;
            retArray[1] = addList;
            return retArray;
        }
        return null;
    }

    // boolean[] orderValueHasChanged;

    public void reOrder() {
        generalSort.sort(dataList, comparator);
    }

    public boolean updateData(QuoteQueue queue, Set<Integer> set) {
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

            // if (orderValueHasChanged[comparator.getOrder()]) {
            // System.err.println("Do not call sort function.");
            // Collections.sort(dataList, comparator);
            generalSort.sort(dataList, comparator);
            // System.err.println("comparator order ==" + comparator.getOrder());
            isNeedSort = true;
            // }
        }

        return isNeedSort;
    }

    public void updateData(QuoteQueue queue) {
        if (queue != null) {
            for (int i = 0; i < queue.size(); i++) {
                this.updateData(queue.getStruct(i));
            }
            // if (orderValueHasChanged[comparator.getOrder()]) {
            generalSort.sort(dataList, comparator);
            // }
        }
    }

    public HShareStockInfo getData(int row) {
        if (showBlankData) {
            return null;
        } else {
            if (dataList != null && row >= 0 && row < dataList.size()) {
                return dataList.get(row);
            } else
                return null;
        }
    }

    public boolean isADRData() {
        return isADRData;
    }

    public void setADRData(boolean isADRData) {
        this.isADRData = isADRData;
    }

    public boolean isAShareData() {
        return isAShareData;
    }

    public void setAShareData(boolean isAShareData) {
        this.isAShareData = isAShareData;
    }

    boolean isAShareData = false;

    public Integer updateData(QuoteStruct struct) {
        Integer rowIndexinArray = null;
        if (struct != null) {
            String stockCode = (String) struct.getCode();

            if (dataList != null) {
                if (dataListMap.containsKey(stockCode)) {
                    HShareStockInfo hShareStockInfo = dataListMap.get(stockCode);
                    // Step1: To get the row in the array for the update of JTable.
                    for (int i = 0; i < dataList.size(); i++) {
                        if (hShareStockInfo == dataList.get(i)) {
                            rowIndexinArray = new Integer(i);
                        }
                    }
                    // Step 2: To set the value
                    boolean isNominalChanged = hShareStockInfo.update(struct);
                    if(isNominalChanged) {
	                	String acode = Util.getAShareCode(stockCode);
	                	if(acode != null) {
	                		calculateAhPremium(acode, stockCode);
	                	}
                    }
                    
                    if (isADRData) {
                        boolean isADRDataEmpty_temp = hShareStockInfo.getAdrPerformanceInfo().update(struct);
                        if (this.isADRDataEmpty) {
                            this.isADRDataEmpty = isADRDataEmpty_temp;
                            // System.err.println("isADRDataEmpty=" + isADRDataEmpty);
                        }
                    }
                } else if (isAShareData && aShareDataListMap.containsKey(stockCode)) {
                    AShareStockInfo aShareStockInfo = aShareDataListMap.get(stockCode);
                    boolean isNominalChanged = aShareStockInfo.update(struct);
                    if(isNominalChanged) {
	                	String hcode = Util.getHShareCode(stockCode);
	                	if(hcode != null) {
	                		calculateAhPremium(stockCode, hcode);
	                	}
                    }
                }
            }
        }
        return rowIndexinArray;
    }
    
    public void calculateAhPremium(String acode, String hcode) {
    	
    	AShareStockInfo aShareStockInfo = aShareDataListMap.get(acode);
    	HShareStockInfo hShareStockInfo = dataListMap.get(hcode);
    	if(aShareStockInfo!= null && hShareStockInfo != null) {
    		Double aPrice = aShareStockInfo.getNominal();
    		Double hPrice = hShareStockInfo.getNominal();
    		Double premiumPrice = Util.calcPremium(hPrice, aPrice, ahRatio);
    		if(premiumPrice != null) {
    			aShareStockInfo.setPremiumPrice(premiumPrice);
    		}
    	}
    }

}
