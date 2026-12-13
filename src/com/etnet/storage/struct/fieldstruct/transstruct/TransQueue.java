package com.etnet.storage.struct.fieldstruct.transstruct;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import com.etnet.storage.struct.fieldstruct.BuySellBarStruct;
import com.etnet.storage.struct.fieldstruct.FieldStruct;

/**
 * It’s the whole dataStruct for FieldID = 82S1, the transScreen will receive one dataStruct as a TransQueue to purse
 * and display.
 * 
 * @classname : TransQueue.java
 * @author : Chris
 * @version :
 * @date : 2009-12-11
 */

public class TransQueue implements FieldStruct {
    String code;

    /** The list for the TransRecords not be filtered */
    List<TransRecord> allRecords = new ArrayList();
    /** The list for the TransRecords been filtered */
    List<TransRecord> filteredRecords = new ArrayList();
    /** The list for the TransSummarys */
    List<TransSummary> filteredSummarys = new ArrayList();
    /** The list for the blockTrade summarys */
    List<TransSummary> blockSummarys = new ArrayList();
    /** The struct for counting the blockTradeBar */
    BlockTrade blockTrade = new BlockTrade();

    /** The filter records the filte condition */
    TransFilter transFilter = new TransFilter();
    /** The time to divide AM/PM trading periods */
    private Integer midTime;
    /** The judgement for blockTrade */
    private Long blockTradeNumber;

    /** These data will be got from allRecords */
    private Integer VWAP = Integer.valueOf(0);
    private Long allTurnover = Long.valueOf(0);
    private Long allVolume = Long.valueOf(0);
    private Integer blockTradeVWAP = Integer.valueOf(0);
    /** The bar for the whole day transaction ratio */
    BuySellBarStruct wholeDayRatio = new BuySellBarStruct();
    /** The bar for block trade transaction ratio */
    BuySellBarStruct blockTradeRatio = new BuySellBarStruct();
    /** The first 5 trans */
    private Integer[] topBigPrice = null;
    /** For counting broadcast data */
    private TopFiveQueue topFiveQueue = new TopFiveQueue();

    /** These data will be got from filteredSummarys */
    /** The transSummary offers total info */
    TransSummary filteredTotalSummary = new TransSummary();
    /** Three kinds of filtered VWAPs */
    private Integer filteredVWAP = Integer.valueOf(0);
    private Integer autoFilteredVWAP = Integer.valueOf(0);
    private Integer manualFilteredVWAP = Integer.valueOf(0);
    /** Three kinds of volume */
    private Long filteredTotalVolume = Long.valueOf(0);
    private Long autoTotalVolume = Long.valueOf(0);
    private Long manualTotalVolume = Long.valueOf(0);
    private Double autoRatio = Double.valueOf(0.0);
    private Double manulRatio = Double.valueOf(0.0);
    /** Three kinds of turnover */
    private Long filteredTurnover = Long.valueOf(0);
    private Long autoTurnover = Long.valueOf(0);
    private Long manualTurnover = Long.valueOf(0);
    /** The bar for filtered bid ask ratio */
    BuySellBarStruct filteredBidAskRatio = new BuySellBarStruct();
    Long filteredBidTurnover = Long.valueOf(0);
    Long filteredAskTurnover = Long.valueOf(0);
    /** The price for most active trade */
    Integer filteredMostActivePrice = Integer.valueOf(0);
    Integer filteredAutoMatchMostActivePrice = Integer.valueOf(0);
    Integer filteredManualMatchMostActivePrice = Integer.valueOf(0);

    // Long top20MostActivePrice = Long.valueOf(0L);
    Integer top20AutoMatchMostActivePrice = Integer.valueOf(-1);
    Integer top20ManualMatchMostActivePrice = Integer.valueOf(-1);
    Integer top20MostActivePrice = Integer.valueOf(-1);

    public Integer getTop20AutoMatchMostActivePrice() {
        return this.top20AutoMatchMostActivePrice;
    }

    public Integer getTop20ManualMatchMostActivePrice() {
        return this.top20ManualMatchMostActivePrice;
    }

    public Integer getTop20MostActivePrice() {
        return this.top20MostActivePrice;
    }

    // 

    public List<TransRecord> getAllRecords() {
        return allRecords;
    }

    public Integer getAutoFilteredVWAP() {
        if (autoTurnover != null && autoTotalVolume != null && autoTotalVolume != 0) {
            autoFilteredVWAP = Integer.valueOf((int) Math.rint((autoTurnover / autoTotalVolume.doubleValue())));
        } else
            autoFilteredVWAP = null;
        return autoFilteredVWAP;
    }

    public Double getAutoRatio() {
        return autoRatio;
    }

    public Long getAutoTotalVolume() {
        return autoTotalVolume;
    }

    public Long getAutoTurnover() {
        return autoTurnover;
    }

    public List<TransSummary> getBlockSummarys() {
        return blockSummarys;
    }

    private boolean isAutoAsm(String transType) {
        boolean retVal = false;

        if (transType.equals(" ") || (transType.equals("U")) || transType.equals("Y")) {
            retVal = true;
        }

        return retVal;
    }

    // top 20 including NO-Asm and Asm
    public List<TransSummary> getTop20() {
        List<TransRecord> allRecords = this.getAllRecords();
        // Map<Integer, TransSummary> formatMap = new TreeMap();
        HashMap<Integer, TransSummary> map = new HashMap<Integer, TransSummary>();
        List<TransSummary> allSummaryList = new ArrayList<TransSummary>();

        for (int i = 0; i < allRecords.size(); i++) {
            TransRecord record = allRecords.get(i);
            if (record != null) {
                Integer price = record.getPrice();
                if (isAutoAsm(record.getTransType())) {
                    TransSummary summary = null;
                    if (map.containsKey(price)) {
                        summary = map.get(price);
                    } else {
                        summary = new TransSummary();
                        summary.setPrice(price);
                        allSummaryList.add(summary);
                        map.put(price, summary);
                    }
                    Long volume = record.getVolume();
                    summary.setAutoMatchVolume(summary.getAutoMatchVolume() + volume);
                    summary.setAllVolume(summary.getAutoMatchVolume() + summary.getManualMatchVolume());
                } else {
                    TransSummary summary = null;
                    if (map.containsKey(price)) {
                        summary = map.get(price);
                    } else {
                        summary = new TransSummary();
                        summary.setPrice(price);
                        allSummaryList.add(summary);
                        map.put(price, summary);
                    }
                    Long volume = record.getVolume();
                    summary.setManualMatchVolume(summary.getManualMatchVolume() + volume);
                    summary.setAllVolume(summary.getAutoMatchVolume() + summary.getManualMatchVolume());
                }
            }
        }

        Collections.sort(allSummaryList);

        /*
         * if (allSummaryList.size() > 0) { autoMatchMostActivePrice = allSummaryList.get(allSummaryList.size() -
         * 1).getPrice(); if (allSummaryList.size() > 1) { long tempLong = allSummaryList.get(allSummaryList.size() -
         * 1).getAutoMatchVolume() - allSummaryList.get(allSummaryList.size() - 2).getAutoMatchVolume(); if (tempLong ==
         * 0) doubleAutoMatchMostActivePrice = true; else doubleAutoMatchMostActivePrice = false; } } else
         * autoMatchMostActivePrice = null;
         */

        List<TransSummary> top20SummaryList = new ArrayList<TransSummary>();
        List<Integer> priceList = new ArrayList<Integer>();

        this.top20AutoMatchMostActivePrice = -1;
        this.top20ManualMatchMostActivePrice = -1;
        this.top20MostActivePrice = -1;

        Long top20AutoMatchMostActiveVol = -1L;
        boolean autoMatchMostActivePriceDuplicated = false;
        // this.top20MostActivePrice = -1;

        Long top20ManualMatchMostActiveVol = -1L;
        boolean manualMostActivePriceDuplicated = false;

        Long top20MostActiveVol = -1L;

        int mount = 0;
        for (int i = 0; i < allSummaryList.size(); i++) {
            TransSummary ts = allSummaryList.get(allSummaryList.size() - 1 - i);
            // calculate the mostActive for non-ASM
            if (ts.getManualMatchVolume().longValue() > top20ManualMatchMostActiveVol.longValue()) {
                top20ManualMatchMostActiveVol = ts.getManualMatchVolume();
                this.top20ManualMatchMostActivePrice = ts.getPrice();
                manualMostActivePriceDuplicated = false;
            } else if (ts.getManualMatchVolume().longValue() == top20ManualMatchMostActiveVol.longValue()) {
                manualMostActivePriceDuplicated = true;
            }

            // System.err.println("Price=" +ts.getPrice() + "Duplicated=" + manualMostActivePriceDuplicated);
            //            
            // System.err.println("manualMostActivePriceDuplicated=" + manualMostActivePriceDuplicated);
            // Select out Top20
            if (mount < 20) {
                if (ts.getAutoMatchVolume() > 0) {
                    priceList.add(ts.getPrice());

                    if (ts.getAllVolume().longValue() > top20MostActiveVol) {
                        top20MostActiveVol = ts.getAllVolume();
                        this.top20MostActivePrice = ts.getPrice();
                    }

                    // calculate the mostActive for ASM
                    if (ts.getAutoMatchVolume().longValue() > top20AutoMatchMostActiveVol.longValue()) {
                        top20AutoMatchMostActiveVol = ts.getAutoMatchVolume();
                        this.top20AutoMatchMostActivePrice = ts.getPrice();
                        autoMatchMostActivePriceDuplicated = false;

                    } else if (ts.getAutoMatchVolume().longValue() == top20AutoMatchMostActiveVol.longValue()) {
                        autoMatchMostActivePriceDuplicated = true;
                    }

                    // System.err.println("*****auto=" + top20AutoMatchMostActivePrice +"\t manual=" +
                    // top20ManualMatchMostActivePrice
                    // +"\t Active=" + top20MostActivePrice);

                    mount = mount + 1;
                }
            }
        }

        // if most active Price is Duplicated, then there is no most active price
        if (autoMatchMostActivePriceDuplicated) {
            this.top20AutoMatchMostActivePrice = -1;
        }
        if (manualMostActivePriceDuplicated) {
            this.top20ManualMatchMostActivePrice = -1;
        }

        Collections.sort(priceList);

        for (int i = 0; i < priceList.size(); i++) {
            TransSummary ts = map.get(priceList.get(priceList.size() - 1 - i));
            top20SummaryList.add(ts);
        }

        return top20SummaryList;
    }

    boolean doubleAutoMatchMostActivePrice = false;

    Integer autoMatchMostActivePrice;
    Integer manualMatchMostActivePrice;

    private boolean isContainAllRecord = false;

    public boolean isContainAllRecord() {
        return isContainAllRecord;
    }

    public Integer getAutoMatchMostActivePrice() {
        return autoMatchMostActivePrice;
    }

    public Integer getManualMatchMostActivePrice() {
        return manualMatchMostActivePrice;
    }

    public BlockTrade getBlockTrade() {
        return blockTrade;
    }

    public Long getBlockTradeNumber() {
        return blockTradeNumber;
    }

    public BuySellBarStruct getBlockTradeRatio() {
        return blockTradeRatio;
    }

    public Integer getBlockTradeVWAP() {
        return blockTradeVWAP;
    }

    public String getCode() {
        return code;
    }

    public Integer getFilteredAutoMatchMostActivePrice() {
        return filteredAutoMatchMostActivePrice;
    }

    public BuySellBarStruct getFilteredBidAskRatio() {
        return filteredBidAskRatio;
    }

    public Integer getFilteredManualMatchMostActivePrice() {
        return filteredManualMatchMostActivePrice;
    }

    public Integer getFilteredMostActivePrice() {
        return filteredMostActivePrice;
    }

    public List<TransRecord> getFilteredRecords() {
        return filteredRecords;
    }

    public List<TransSummary> getFilteredSummarys() {
        return filteredSummarys;
    }

    public TransSummary getFilteredTotalSummary() {
        return filteredTotalSummary;
    }

    public Long getFilteredTotalVolume() {
        return filteredTotalVolume;
    }

    public Long getFilteredTurnover() {
        return filteredTurnover;
    }

    public Integer getFilteredVWAP() {
        if (filteredTurnover != null && filteredTotalVolume != null && filteredTotalVolume != 0) {
            filteredVWAP = Integer.valueOf((int) Math.rint((filteredTurnover / filteredTotalVolume.doubleValue())));
        } else
            filteredVWAP = 0;
        return filteredVWAP;
    }

    public Integer getManualFilteredVWAP() {
        if (manualTurnover != null && manualTotalVolume != null && manualTotalVolume != 0) {
            manualFilteredVWAP = Integer.valueOf((int) Math.rint(manualTurnover / manualTotalVolume.doubleValue()));
        } else
            manualFilteredVWAP = 0;
        return manualFilteredVWAP;
    }

    public Long getManualTotalVolume() {
        return manualTotalVolume;
    }

    public Long getManualTurnover() {
        return manualTurnover;
    }

    public Double getManulRatio() {
        return manulRatio;
    }

    public Integer getMidTime() {
        return midTime;
    }

    public Integer[] getTopBigPrice() {
        return topBigPrice;
    }

    public TopFiveQueue getTopFiveQueue() {
        return topFiveQueue;
    }

    public TransFilter getTransFilter() {
        return transFilter;
    }

    public Integer getVWAP() {
        if (allTurnover != null && this.allVolume != null && this.allVolume != 0)
            VWAP = Integer.valueOf((int) Math.rint((allTurnover / allVolume.doubleValue())));
        else
            VWAP = null;
        return VWAP;
    }

    public BuySellBarStruct getWholeDayRatio() {
        return wholeDayRatio;
    }

    public void setAllRecords(List<TransRecord> allRecords) {
        this.allRecords = allRecords;
    }

    public void setAutoFilteredVWAP(Integer autoFilteredVWAP) {
        this.autoFilteredVWAP = autoFilteredVWAP;
    }

    public void setAutoRatio(Double autoRatio) {
        this.autoRatio = autoRatio;
    }

    public void setAutoTotalVolume(Long autoTotalVolume) {
        this.autoTotalVolume = autoTotalVolume;
    }

    public void setAutoTurnover(Long autoTurnover) {
        this.autoTurnover = autoTurnover;
    }

    public void setBlockSummarys(List<TransSummary> blockSummarys) {
        this.blockSummarys = blockSummarys;
    }

    public void setBlockTrade(BlockTrade blockTrade) {
        this.blockTrade = blockTrade;
    }

    public void setBlockTradeNumber(Long blockTradeNumber) {
        this.blockTradeNumber = blockTradeNumber;
    }

    public void setBlockTradeRatio(BuySellBarStruct blockTradeRatio) {
        this.blockTradeRatio = blockTradeRatio;
    }

    public void setBlockTradeVWAP(Integer blockTradeVWAP) {
        this.blockTradeVWAP = blockTradeVWAP;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setFilteredAutoMatchMostActivePrice(Integer filteredAutoMatchMostActivePrice) {
        this.filteredAutoMatchMostActivePrice = filteredAutoMatchMostActivePrice;
    }

    public void setFilteredBidAskRatio(BuySellBarStruct filteredBidAskRatio) {
        this.filteredBidAskRatio = filteredBidAskRatio;
    }

    public void setFilteredManualMatchMostActivePrice(Integer filteredManualMatchMostActivePrice) {
        this.filteredManualMatchMostActivePrice = filteredManualMatchMostActivePrice;
    }

    public void setFilteredMostActivePrice(Integer filteredMostActivePrice) {
        this.filteredMostActivePrice = filteredMostActivePrice;
    }

    public void setFilteredRecords(List<TransRecord> filteredRecords) {
        this.filteredRecords = filteredRecords;
    }

    public void setFilteredSummarys(List<TransSummary> filteredSummarys) {
        this.filteredSummarys = filteredSummarys;
    }

    public void setFilteredTotalSummary(TransSummary filteredTotalSummary) {
        this.filteredTotalSummary = filteredTotalSummary;
    }

    public void setFilteredTotalVolume(Long filteredTotalVolume) {
        this.filteredTotalVolume = filteredTotalVolume;
    }

    public void setFilteredTurnover(Long allTurnover) {
        filteredTurnover = allTurnover;
    }

    public void setFilteredVWAP(Integer filteredVWAP) {
        this.filteredVWAP = filteredVWAP;
    }

    public void setManualFilteredVWAP(Integer manualFilteredVWAP) {
        this.manualFilteredVWAP = manualFilteredVWAP;
    }

    public void setManualTotalVolume(Long manualTotalVolume) {
        this.manualTotalVolume = manualTotalVolume;
    }

    public void setManualTurnover(Long manualTurnover) {
        this.manualTurnover = manualTurnover;
    }

    public void setManulRatio(Double manulRatio) {
        this.manulRatio = manulRatio;
    }

    public void setMidTime(Integer midTime) {
        this.midTime = midTime;
    }

    public void setTopBigPrice(Integer[] topBigPrice) {
        this.topBigPrice = topBigPrice;
    }

    public void setTopFiveQueue(TopFiveQueue topFiveQueue) {
        this.topFiveQueue = topFiveQueue;
    }

    public void setTransFilter(TransFilter transFilter) {
        this.transFilter = transFilter;
    }

    public void setVWAP(Integer vwap) {
        VWAP = vwap;
    }

    public void setWholeDayRatio(BuySellBarStruct wholeDayRatio) {
        this.wholeDayRatio = wholeDayRatio;
    }

    // public void updateAllRecords(List<TransRecord> addRecords) {
    // if (addRecords != null) {
    // addRecords.removeAll(allRecords);
    // allRecords.addAll(addRecords);
    // }
    //
    // }

    /** The added data is from SS */
    public void updateSSRecords(List<TransRecord> addRecords) {
        if (addRecords != null && addRecords.size() != 0) {
            if (allRecords.size() == 0) {
                allRecords.addAll(addRecords);
            } else {
                TransRecord lastRecord = allRecords.get(allRecords.size() - 1);
                for (int i = 0; i < addRecords.size(); i++) {
                    if (lastRecord == null || lastRecord.getTransNo() == null || addRecords.get(i) == null
                            || addRecords.get(i).getTransNo() > lastRecord.getTransNo()) {
                        allRecords.add(addRecords.get(i));
                    }
                }
            }
        }
    }

    /** The added data is from HTTPS */
    // public void updateHTTPRecords(List<TransRecord> addRecords) {
    // if (addRecords != null && addRecords.size() != 0)
    // if (allRecords != null && allRecords.size() != 0) {
    // TransRecord lastRecord = addRecords.get(addRecords.size() - 1);
    // for (int i = 0; i < allRecords.size(); i++) {
    // if (allRecords.get(i).getTransNo() > lastRecord.getTransNo()) {
    // addRecords.add(allRecords.get(i));
    // }
    // }
    // } else {
    // allRecords.addAll(addRecords);
    // }
    // }
    public void updateHTTPRecords(List<TransRecord> addRecords) {
        if (addRecords != null && addRecords.size() != 0)
            if (allRecords != null && allRecords.size() != 0) {
                TransRecord firstRecord = allRecords.get(0);
                TransRecord lastRecord = allRecords.get(allRecords.size() - 1);
                for (int i = 0; i < addRecords.size(); i++) {
                    if (addRecords.get(i).getTransNo() > lastRecord.getTransNo()
                            || addRecords.get(i).getTransNo() < firstRecord.getTransNo()) {
                        allRecords.add(addRecords.get(i));
                    }
                }
                Collections.sort(allRecords);
            } else {
                allRecords.addAll(addRecords);
            }
    }

    public void updateAutoTotalVolume(Long autoTotalVol) {
        if (autoTotalVolume == null)
            autoTotalVolume = Long.valueOf(0);
        autoTotalVolume += autoTotalVol;
    }

    public void updateAutoTurnover(Long turnover) {
        if (autoTurnover == null)
            autoTurnover = Long.valueOf(0);
        autoTurnover = autoTurnover + turnover;
    }

    public void updateFilteredTurnover(Long turnover) {
        if (filteredTurnover == null)
            filteredTurnover = Long.valueOf(0);
        filteredTurnover = filteredTurnover + turnover;
    }

    public void updateFilteredVolume(Long filteredTotalVol) {
        if (filteredTotalVolume == null)
            filteredTotalVolume = Long.valueOf(0);
        filteredTotalVolume += filteredTotalVol;
    }

    public void updateManualTotalVolume(Long manualTotalVol) {
        if (manualTotalVolume == null)
            manualTotalVolume = Long.valueOf(0);
        manualTotalVolume += manualTotalVol;
    }

    public void updateManualTurnover(Long turnover) {
        if (manualTurnover == null)
            manualTurnover = Long.valueOf(0);
        manualTurnover = manualTurnover + turnover;
    }

    public Long getAllTurnover() {
        return allTurnover;
    }

    public void setAllTurnover(Long allTurnover) {
        this.allTurnover = allTurnover;
    }

    public void updateAllTurnover(Long turnover) {
        if (allTurnover == null) {
            allTurnover = Long.valueOf(0);
        }
        this.allTurnover += turnover;
    }

    public Long getAllVolume() {
        return allVolume;
    }

    public void setAllVolume(Long allVolume) {
        this.allVolume = allVolume;
    }

    public void updateAllVolume(Long volume) {
        if (allVolume == null)
            allVolume = Long.valueOf(0);
        this.allVolume += volume;
    }

    public Long getFilteredBidTurnover() {
        return filteredBidTurnover;
    }

    public void setFilteredBidTurnover(Long filteredBidTurnover) {
        this.filteredBidTurnover = filteredBidTurnover;
    }

    public void updateFilteredBidTurnover(Long turnover) {
        if (filteredBidTurnover == null)
            filteredBidTurnover = Long.valueOf(0);
        this.filteredBidTurnover += turnover;
    }

    public Long getFilteredAskTurnover() {
        return filteredAskTurnover;
    }

    public void setFilteredAskTurnover(Long filteredAskTurnover) {
        if (this.filteredAskTurnover == null)
            this.filteredAskTurnover = Long.valueOf(0);
        this.filteredAskTurnover = filteredAskTurnover;
    }

    public void updateFilteredAskTurnover(Long turnover) {
        if (filteredAskTurnover == null)
            filteredAskTurnover = Long.valueOf(0);
        this.filteredAskTurnover += turnover;
    }

    public void cleanTotalSummary() {
        this.filteredTotalSummary.clean();
    }

    public boolean isDoubleAutoMatchMostActivePrice() {
        return doubleAutoMatchMostActivePrice;
    }

    public void setDoubleAutoMatchMostActivePrice(boolean doubleAutoMatchMostActivePrice) {
        this.doubleAutoMatchMostActivePrice = doubleAutoMatchMostActivePrice;
    }

    public void setAutoMatchMostActivePrice(Integer autoMatchMostActivePrice) {
        this.autoMatchMostActivePrice = autoMatchMostActivePrice;
    }

    public void setContainAllRecord(boolean isContainAllRecord) {
        this.isContainAllRecord = isContainAllRecord;
    }
}
