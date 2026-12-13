package com.etnet.storage.structformatter;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.BuySellBarStruct;
import com.etnet.storage.struct.fieldstruct.FieldInfoList;
import com.etnet.storage.struct.fieldstruct.transstruct.BlockTrade;
import com.etnet.storage.struct.fieldstruct.transstruct.TopFiveQueue;
import com.etnet.storage.struct.fieldstruct.transstruct.TopFiveStruct;
import com.etnet.storage.struct.fieldstruct.transstruct.TransFilter;
import com.etnet.storage.struct.fieldstruct.transstruct.TransQueue;
import com.etnet.storage.struct.fieldstruct.transstruct.TransRecord;
import com.etnet.storage.struct.fieldstruct.transstruct.TransSummary;
import com.etnet.ui.translog.Util;

/**
 * The class is to format the data for the TransactionSceen
 * 
 * @classname : TransFormatter.java
 * @author : Chris
 * @version :
 * @date : 2009-12-14
 */

public class TransFormatter extends FieldFormatter {

    TransQueue transQueue;
    TransFilter transFilter = new TransFilter();
    IQStorageController iqsStorageController;
    String code = "";

    String[] bidAskString = { "All", "A", "B" };

    private static TransFormatter transFormatter;
    String field;

    private TransFormatter() {

    }

    public static TransFormatter getInstance() {
        if (transFormatter == null)
            transFormatter = new TransFormatter();
        return transFormatter;
    }

    /** Override the method */
    public synchronized Object formatData(String code, String field, Object value) {
        // List<String> list = new ArrayList<String>();
        // list.add((String)value);
        //
        // return formatList(list);
        this.field = field;
        if (value instanceof FieldInfoList) {
            this.code = code;
            List<String> list = new ArrayList<String>();
            String string = ((FieldInfoList) value).getStruct(0).getValue();
            // String formatValue = formatString(string);
            List<String> formatValue = formatString(string);
            if (formatValue != null && !formatValue.equals(""))
                list.addAll(formatValue);

            return formatList(list, transFilter, true);
        } else if (value instanceof List) {
            this.code = code;
            return formatList(value, transFilter, false);
        }
        return null;

    }

    /** Format the data from SS */
    public List<String> formatString(String s) {
        // System.err.println("string from ss : " + s);
        List<String> list = new ArrayList<String>();
        String[] values = s.split("#");
        if (values.length != 0)
            for (int i = 0; i < values.length; i++) {

                String[] datas = values[i].split("\\|");
                StringBuilder sb = new StringBuilder();
                if (datas.length == 6) {
                    sb.append(code);
                    sb.append(",");
                    if (datas[4] != null && !datas[1].equals("")) {
                        String time = datas[4];
                        // String formatTime = time.substring(0, 2) +
                        // time.substring(3,5)+time.substring(6,time.length());
                        sb.append(time);
                        sb.append(",");
                    }
                    if (datas[5] != null && !datas[5].equals("")) {
                        sb.append(datas[5]);
                        sb.append(",");
                    }
                    if (datas[2] != null) {
                        sb.append(datas[2]);
                        sb.append(",");
                    }
                    if (datas[3] != null && !datas[3].equals("")) {
                        sb.append(datas[3]);
                        sb.append(",");
                    }
                    if (datas[1] != null && !datas[1].equals("")) {
                        sb.append(datas[1]);
                        sb.append(",");
                    }
                    if (datas[0] != null && !datas[0].equals("")) {
                        String price = datas[0];
                        sb.append(price);
                    }
                }
                list.add(sb.toString());
            }
        return list;
    }

    /**
     * The data processed from HS, can be formatted directly, else, will be format to a list first
     */
    public synchronized Object formatList(Object value, TransFilter transFilter, boolean fromSS) {
        // cleanAllSummary();
        // TODO Auto-generated method stub
        List<String> transList;

        transList = (List<String>) value;
        transQueue = (TransQueue) iqsStorageController.getIQStorage(code).getFieldValueMap().get(this.field);
        if (value == null && transFilter == null)
            return transQueue;
        if (transQueue == null) {
            transQueue = new TransQueue();
            iqsStorageController.getIQStorage(code).getFieldValueMap().put(this.field, transQueue);
        }
        // System.out.println("transQueueSize : " + transQueue.getAllRecords().size() + ", valuseSize : " +
        // transList.size());
        this.transFilter = transFilter;
        List<TransRecord> formatRecords = transQueue.getAllRecords();
        formatRecords = formatRecordList(transList, fromSS);
        // System.out.println(formatRecords);
        if (fromSS) {
            transQueue.updateSSRecords(formatRecords);
        } else {
            transQueue.updateHTTPRecords(formatRecords);
        }

        List<TransRecord> fitleredFormatRecords = transQueue.getFilteredRecords();
        fitleredFormatRecords = filterRecordsList(transQueue.getAllRecords());
        transQueue.setFilteredRecords(fitleredFormatRecords);

        List<TransSummary> filteredSummarys = transQueue.getFilteredSummarys();
        filteredSummarys = formatSummarys(fitleredFormatRecords);
        transQueue.setFilteredSummarys(filteredSummarys);
        // System.out.println("transQueue : " + transQueue.getAllRecords().size());

        return transQueue;
    }

    /** Construct the recordsList not filtered , from string[] to list */
    protected List<TransRecord> formatRecordList(List<String> transList, boolean fromSS) {
        if (transList == null)
            return null;
        List<TransRecord> formatList = new ArrayList();
        for (int i = 0; i < transList.size(); i++) {
            String recordsString = transList.get(i);
            // System.out.println("transList.size()="+transList.size());
            // System.out.println("recordsString="+recordsString);
            TransRecord formatRecord = formatRecord(recordsString, fromSS);
            formatList.add(formatRecord);
        }
        return formatList;
    }

    protected TransRecord formatRecord(String record, boolean fromSS) {
        TransRecord formatRecord = new TransRecord();
        String[] records = record.split(",");
        if (records.length == 7) {
            if (records[0] != null && !records[0].equals("")) {
                formatRecord.setCode(records[0]);
                this.code = records[0];
            }
            if (records[1] != null && !records[1].equals("")) {
                if (fromSS) {
                    formatRecord.setTime(records[1]);
                } else {
                    if (records[1].length() == 4 || records[1].length() == 3) {
                        String formatTime;
                        if (records[1].length() == 3) {
                            formatTime = "0" + records[1].substring(0, 1) + ":" + records[1].substring(1, 3);
                        } else {
                            formatTime = records[1].substring(0, 2) + ":" + records[1].substring(2, 4);
                        }
                        formatRecord.setTime(formatTime);
                    } else if (records[1].length() == 6 || records[1].length() == 5) {
                        String formatTime;
                        if (records[1].length() == 5) {
                            formatTime = "0" + records[1].substring(0, 1) + ":" + records[1].substring(1, 3) + ":"
                                    + records[1].substring(3, 5);
                        } else {
                            formatTime = records[1].substring(0, 2) + ":" + records[1].substring(2, 4) + ":"
                                    + records[1].substring(4, 6);
                        }
                        formatRecord.setTime(formatTime);
                    } else if (records[1].length() == 8 || records[1].length() == 7) {
                        String formatTime;
                        if (records[1].length() == 7) {
                            formatTime = "0" + records[1].substring(0, 1) + ":" + records[1].substring(1, 3) + ":"
                                    + records[1].substring(3, 5);
                        } else {
                            formatTime = records[1].substring(0, 2) + ":" + records[1].substring(2, 4) + ":"
                                    + records[1].substring(4, 6);
                        }
                        formatRecord.setTime(formatTime);
                    } else {
                        System.err.println("format time fail in formatRecord method, need change code logic");
                    }
                }
            }
            if (records[2] != null && !records[2].equals(""))
                formatRecord.setTransNo(Integer.parseInt(records[2]));
            if (records[3] != null)
                if (code.contains("SH")) {
                    formatRecord.setTransType(" ");// AShare code value "-", need to be autu type.
                } else {
                    formatRecord.setTransType(records[3]);
                }
            if (records[4] != null && (records[4].equals("A") || records[4].equals("B"))) {
                formatRecord.setBidAskFlg(records[4]);
            } else {
                /** Test start */
                // Random r = new Random();
                // int num = r.nextInt(2);
                // String testTarget = "";
                // if (num == 0) {
                // testTarget = "A";
                // } else {
                // testTarget = "B";
                // }
                // formatRecord.setBidAskFlg(testTarget);
                /** Test end */
                formatRecord.setBidAskFlg("-");
            }
            if (records[5] != null && !records[5].equals(""))
                formatRecord.setVolume(Long.parseLong(records[5]));
            if (records[6] != null && !records[6].equals(""))
                formatRecord.setPrice((int) Math.rint(Double.parseDouble(records[6]) * 1000));
        }
        return formatRecord;
    }

    /** Filter the recordsList */
    protected List<TransRecord> filterRecordsList(List<TransRecord> recordsList) {
        List<TransRecord> filteredRecords = new ArrayList<TransRecord>();
        /** do something here */
        filteredRecords = constructFilterList(recordsList);

        return filteredRecords;
    }

    protected List<TransRecord> constructFilterList(List<TransRecord> recordsList) {
        transQueue.setAllVolume(0l);
        transQueue.setAllTurnover(0l);
        List<TransRecord> filteredRecords = new ArrayList();
        Map<Integer, TransSummary> blockMap = new TreeMap();
        BlockTrade blockTrade = new BlockTrade();
        transQueue.setBlockTrade(blockTrade);
        String starttimeF = transFilter.getStarttime();
        String endtimeF = transFilter.getEndtime();
        int volumeF = transFilter.getVolume();
        long turnoverF = transFilter.getTurnover();
        long filterAskTurnoverAM = 0;
        long filterAskTurnoverPM = 0;
        long filterBidTurnoverAM = 0;
        long filterBidTurnoverPM = 0;

        long recordCountBeforeFilter = 0;
        long recordCountAfterFilter = 0;
        for (int i = 0; i < recordsList.size(); i++) {
            TransRecord record = recordsList.get(i);
            if (record.getPrice() == null || record.getVolume() == null) {
                continue;
            }
            int price = record.getPrice();
            long volume = record.getVolume();
            transQueue.updateAllVolume(volume);
            record.setTurnover((long) record.getVolume() * (long) price);
            transQueue.updateAllTurnover(record.getTurnover());
            // System.out.println("volume : " + transQueue.getAllVolume() + ", turnover :" +
            // transQueue.getAllTurnover());
            /** Filter */
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
            String time = record.getTime();
            // filter time,begin time format is : HH:mm:00. end time format is :HH:mm:59
            Date reallyRecordTime;
            Date reallyStartTimeF;
            Date reallyEndTimeF;
            Date reallyCutoff;
            try {
                if (time.length() == 8) {
                    reallyRecordTime = timeFormat.parse(time);
                } else if (time.length() == 5) {
                    // change time from HH:mm to HH:mm:ss, example,if
                    // time is 09:48,we change it to 09:48:00
                    reallyRecordTime = timeFormat.parse(time + ":00");
                } else {
                    continue;
                }
                reallyStartTimeF = timeFormat.parse(starttimeF + ":00");
                reallyEndTimeF = timeFormat.parse(endtimeF + ":59");

                String cutoff = StaticDataController.getStockDefCutoff();
                if (cutoff.length() != 4) {
                    System.err.println("cutoff format is changed, need to chang code logic");
                }
                String formatCuttoff = cutoff.substring(0, 2) + ":" + cutoff.substring(2, cutoff.length()) + ":00";
                reallyCutoff = timeFormat.parse(formatCuttoff);
            } catch (ParseException e) {
                System.err.println("format time have some errors in constructFilterList method");
                continue;
            }
            recordCountBeforeFilter++;
            if ((reallyRecordTime.after(reallyStartTimeF) || reallyRecordTime.equals(reallyStartTimeF))
                    && (endtimeF.equals("") || reallyRecordTime.before(reallyEndTimeF) || reallyRecordTime
                            .equals(reallyEndTimeF)) && matchBidAsk(record.getBidAskFlg())
                    && record.getVolume() >= volumeF && record.getTurnover() >= turnoverF
                    && matchPeriod(reallyRecordTime) && matchTradeType(record.getTransType())) {
                filteredRecords.add(record);
                if (reallyRecordTime.before(reallyCutoff) && record.getBidAskFlg().equals("A")) {
                    filterAskTurnoverAM += record.getTurnover();
                } else if (reallyRecordTime.before(reallyCutoff) && record.getBidAskFlg().equals("B")) {
                    filterBidTurnoverAM += record.getTurnover();
                } else if (reallyRecordTime.after(reallyCutoff) && record.getBidAskFlg().equals("A")) {
                    filterAskTurnoverPM += record.getTurnover();
                } else if (reallyRecordTime.after(reallyCutoff) && record.getBidAskFlg().equals("B")) {
                    filterBidTurnoverPM += record.getTurnover();
                }
                recordCountAfterFilter++;
            }

            /** Count blockTrade */
            // if ((long) price * (long) volume >= Util.BLOCKTRADENUM
            // && (record.getTransType().equals(" ") || (record.getTransType().equals("U")) || record
            // .getTransType().equals("Y"))) {
            if ((long) price * (long) volume >= Util.BLOCKTRADENUM) {
                TransSummary summary = blockMap.get(price);
                if (summary == null) {
                    summary = new TransSummary();
                    summary.setPrice(price);
                }
                // blockTrade = transQueue.getBlockTrade();
                summary.updateAllVolume(record.getVolume());
                blockTrade.updateAllVolume(record.getVolume());
                blockTrade.updateAllTurnover((long) price * (long) record.getVolume());

                if (record.getBidAskFlg().equals("A") && reallyRecordTime.before(reallyCutoff)) {
                    blockTrade.updateAskAMTurnover((long) price * (long) record.getVolume());
                } else if (record.getBidAskFlg().equals("A") && reallyRecordTime.after(reallyCutoff)) {
                    blockTrade.updateAskPMTurnover((long) price * (long) record.getVolume());
                } else if (record.getBidAskFlg().equals("B") && reallyRecordTime.before(reallyCutoff)) {
                    blockTrade.updateBidAMTurnover((long) price * (long) record.getVolume());
                } else if (record.getBidAskFlg().equals("B") && reallyRecordTime.after(reallyCutoff)) {
                    blockTrade.updateBidPMTurnover((long) price * (long) record.getVolume());
                }
                blockMap.put(price, summary);
            }

        }

        BuySellBarStruct filterBuySellRatio = BuySellFormatter.getInstance().formatData(filterBidTurnoverAM,
                                                                                        filterBidTurnoverPM,
                                                                                        filterAskTurnoverAM,
                                                                                        filterAskTurnoverPM);
        transQueue.setFilteredBidAskRatio(filterBuySellRatio);
        if (recordCountBeforeFilter == recordCountAfterFilter) {
            transQueue.setContainAllRecord(true);
        } else {
            transQueue.setContainAllRecord(false);
        }
        /** To count the TopFive price */
        TopFiveQueue topFiveQueue = transQueue.getTopFiveQueue();
        Iterator iterator = blockMap.entrySet().iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            Entry entry = (Entry) iterator.next();
            TransSummary topSummary = (TransSummary) entry.getValue();
            int topPrice = topSummary.getPrice();
            long topVolume = topSummary.getAllVolume();
            TopFiveStruct topStruct = new TopFiveStruct(topPrice, topVolume);
            topFiveQueue.addToTopQueue(topStruct);
        }
        Integer[] topBigPrice = { 0, 0, 0, 0, 0 };
        for (int i = 0; i < topFiveQueue.size(); i++) {
            topBigPrice[i] = topFiveQueue.get(i).getPrice();
        }
        transQueue.setTopBigPrice(topBigPrice);
        /** To count the blockTradeBar */
        if (blockTrade != null) {
            long bidAMTurnover = blockTrade.getBidAMTurnover();
            long bidPMTurnover = blockTrade.getBidPMTurnover();
            long askAMTurnover = blockTrade.getAskAMTurnover();
            long askPMTurnover = blockTrade.getAskPMTurnover();
            BuySellBarStruct blockTradeRatio = BuySellFormatter.getInstance().formatData(bidAMTurnover, bidPMTurnover,
                                                                                         askAMTurnover, askPMTurnover);
            transQueue.setBlockTradeRatio(blockTradeRatio);
            int blockTradeVWAP = 0;
            if (blockTrade.getAllVolume() != 0)
                blockTradeVWAP = (int) Math
                        .rint((blockTrade.getAllTurnover() / blockTrade.getAllVolume().doubleValue()));
            transQueue.setBlockTradeVWAP(blockTradeVWAP);
        }
        return filteredRecords;
    }

    /** If match the filter by bidAskFlag */
    protected boolean matchBidAsk(String bidAskFlag) {
        int bidAskF = transFilter.getBidAskFlag();
        String flag = this.bidAskString[bidAskF];
        if (flag.equals("All"))
            return true;
        else {
            if (bidAskFlag.equals(flag)) {
                return true;
            } else {
                return false;
            }
        }

    }

    /** If match the filter by tradingPeriod */
    protected boolean matchPeriod(Date time) {
        int tradingPeriod = transFilter.getTradingPeriod();
        String cutoff = StaticDataController.getStockDefCutoff();
        String formatCuttoff = cutoff.substring(0, 2) + ":" + cutoff.substring(2, cutoff.length()) + ":00";
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        Date reallyCutoff;
        Date timePointOne;
        Date timePointTwo;
        try {
            reallyCutoff = timeFormat.parse(formatCuttoff);
            timePointOne = timeFormat.parse("09:29:59");
            timePointTwo = timeFormat.parse("17:00:01");
        } catch (ParseException e) {
            System.err.println("format time hava some error, in matchPeriod method");
            return false;
        }
        boolean match = false;
        switch (tradingPeriod) {
        case 0:
            match = true;
            break;
        case 1:
            if (time.after(timePointOne) && time.before(reallyCutoff))
                match = true;
            else {
                match = false;
            }
            break;
        case 2:
            if (time.after(reallyCutoff) && time.before(timePointTwo))
                match = true;
            else {
                match = false;
            }
            break;
        default:
            break;
        }
        return match;
    }

    public boolean matchTradeType(String transType) {
        int tradeType = transFilter.getTradeType();
        if (tradeType == TransFilter.MATCH_All_TYPE) {
            return true;
        } else if (tradeType == TransFilter.MATCH_AUTO_TYPE) {
            return transType.equals(" ") || transType.equals("U") || transType.equals("Y");
        } else if (tradeType == TransFilter.MATCH_MANUAL_TYPE) {
            return !(transType.equals(" ") || transType.equals("U") || transType.equals("Y"));
        }
        return false;
    }

    /** Format TransSummarys */
    protected List<TransSummary> formatSummarys(List<TransRecord> recordsList) {
        List<TransSummary> formatSummarys = new ArrayList<TransSummary>();

        Map<Integer, TransSummary> formatMap;
        formatMap = constructMap(recordsList);

        formatSummarys = constructList(formatMap);

        return formatSummarys;

    }

    /** Construct a HashTable to receive the data, price as a key. */
    protected Map<Integer, TransSummary> constructMap(List<TransRecord> recordsList) {
        Map<Integer, TransSummary> formatMap = new TreeMap();
        transQueue.setFilteredTotalVolume(null);
        transQueue.setFilteredTurnover(null);
        transQueue.setFilteredBidTurnover(null);
        transQueue.setFilteredAskTurnover(null);
        transQueue.setAutoTotalVolume(null);
        transQueue.setAutoTurnover(null);
        transQueue.setManualTotalVolume(null);
        transQueue.setManualTurnover(null);

        for (int i = 0; i < recordsList.size(); i++) {
            TransRecord record = recordsList.get(i);
            int price = recordsList.get(i).getPrice();
            TransSummary summary = formatMap.get(price);
            if (summary == null) {
                summary = new TransSummary();
                summary.setPrice(price);
            }

            summary.updateAllVolume(record.getVolume());
            transQueue.updateFilteredVolume(record.getVolume());
            transQueue.updateFilteredTurnover((long) price * (long) record.getVolume());

            if (record.getTransType().equals(" ") || record.getTransType().equals("U")
                    || record.getTransType().equals("Y")) {
                if (record.getBidAskFlg().equals("A")) {
                    transQueue.updateFilteredAskTurnover((long) price * (long) record.getVolume());
                } else if (record.getBidAskFlg().equals("B")) {
                    transQueue.updateFilteredBidTurnover((long) price * (long) record.getVolume());
                }
                summary.updateAutoMatchVolume(record.getVolume());
                transQueue.updateAutoTotalVolume(record.getVolume());
                transQueue.updateAutoTurnover((long) price * (long) record.getVolume());
            } else {
                summary.updateManualMatchVolume(record.getVolume());
                transQueue.updateManualTotalVolume(record.getVolume());
                transQueue.updateManualTurnover((long) price * (long) record.getVolume());
            }
            formatMap.put(price, summary);
        }

        // BidAskBarStruct filteredBidAskRatio = new BidAskBarStruct();
        // filteredBidAskRatio = BidAskFormatter.getInstance().formatData(transQueue.getFilteredBidTurnover(),
        // transQueue.getFilteredAskTurnover());
        //
        // if (filteredBidAskRatio != null)
        // transQueue.setFilteredBidAskRatio(filteredBidAskRatio);
        return formatMap;
    }

    protected List<TransSummary> constructList(Map<Integer, TransSummary> formatMap) {
        List<TransSummary> formatSummarys = new ArrayList();
        Iterator<Integer> iterator = formatMap.keySet().iterator();
        /** The three transSummarys are used to find out the most active price */
        TransSummary activeVol = new TransSummary();
        TransSummary activeAMS = new TransSummary();
        TransSummary activeMS = new TransSummary();
        boolean severalSameActiveAMS = false;
        boolean severalSameActiveMS = false;
        for (int i = 0; iterator.hasNext(); i++) {
            int entry = iterator.next();
            TransSummary summary = formatMap.get(entry);
            if (transQueue.getFilteredTotalVolume() != null && transQueue.getFilteredTotalVolume() != 0
                    && summary.getAllVolume() != null && summary.getAllVolume() != 0)
                summary.setRatioInAll((double) summary.getAllVolume() / (double) transQueue.getFilteredTotalVolume());
            if (transQueue.getAutoTotalVolume() != null && transQueue.getAutoTotalVolume() != 0
                    && summary.getAutoMatchVolume() != null && summary.getAutoMatchVolume() != 0)
                summary.setAutoMatchRadio((double) summary.getAutoMatchVolume()
                        / (double) transQueue.getAutoTotalVolume());
            if (transQueue.getFilteredTotalVolume() != null && transQueue.getFilteredTotalVolume() != 0
                    && summary.getAutoMatchVolume() != null && summary.getAutoMatchVolume() != 0)
                summary.setAutoMatchRatioInAll((double) summary.getAutoMatchVolume()
                        / (double) transQueue.getFilteredTotalVolume());
            if (transQueue.getManualTotalVolume() != null && transQueue.getManualTotalVolume() != 0
                    && summary.getManualMatchVolume() != null && summary.getManualMatchVolume() != 0)
                summary.setManualMatchRatio((double) summary.getManualMatchVolume()
                        / (double) transQueue.getManualTotalVolume());
            if (transQueue.getFilteredTotalVolume() != null && transQueue.getFilteredTotalVolume() != 0
                    && summary.getManualMatchVolume() != null && summary.getManualMatchVolume() != 0)
                summary.setManualMatchRatioInAll((double) summary.getManualMatchVolume()
                        / (double) transQueue.getFilteredTotalVolume());
            if (activeVol.getAllVolume() == null || activeVol.getAllVolume() <= summary.getAllVolume()) {
                activeVol = summary;
            }
            if (activeAMS.getAutoMatchVolume() == null
                    || (summary.getAutoMatchVolume() != null && activeAMS.getAutoMatchVolume() <= summary
                            .getAutoMatchVolume())) {
                if (activeAMS.getAutoMatchVolume().equals(summary.getAutoMatchVolume())) {
                    severalSameActiveAMS = true;
                } else {
                    severalSameActiveAMS = false;
                }
                activeAMS = summary;
            }
            if (activeMS.getManualMatchRatio() == null
                    || (summary.getManualMatchVolume() != null && activeMS.getManualMatchVolume() <= summary
                            .getManualMatchVolume())) {
                if (activeMS.getManualMatchVolume() == summary.getManualMatchVolume()) {
                    severalSameActiveMS = true;
                } else {
                    severalSameActiveMS = false;
                }
                activeMS = summary;
            }
            formatSummarys.add(summary);

        }
        List<TransSummary> retSummarys = new ArrayList();
        for (int i = 0; i < formatSummarys.size(); i++) {
            retSummarys.add(formatSummarys.get(formatSummarys.size() - 1 - i));
        }

        TransSummary totleSummary = new TransSummary();
        totleSummary.setAllVolume(transQueue.getFilteredTotalVolume());
        totleSummary.setAutoMatchVolume(transQueue.getAutoTotalVolume());
        totleSummary.setManualMatchVolume(transQueue.getManualTotalVolume());
        if (transQueue.getFilteredTotalVolume() != null && transQueue.getFilteredTotalVolume() != 0) {
            double totolRatio = 1.00;
            totleSummary.setRatioInAll(totolRatio);
            double autoRatio = 0.0;
            double manualRatio = 0.0;
            if (transQueue.getAutoTotalVolume() != null && transQueue.getFilteredTotalVolume() != null
                    && transQueue.getFilteredTotalVolume() != 0)
                autoRatio = (double) transQueue.getAutoTotalVolume() / (double) transQueue.getFilteredTotalVolume();
            totleSummary.setAutoMatchRadio(1.00);
            totleSummary.setAutoMatchRatioInAll(autoRatio);
            if (transQueue.getManualTotalVolume() != null && transQueue.getFilteredTotalVolume() != null
                    && transQueue.getFilteredTotalVolume() != 0)
                manualRatio = (double) transQueue.getManualTotalVolume() / (double) transQueue.getFilteredTotalVolume();
            totleSummary.setManualMatchRatioInAll(manualRatio);
            totleSummary.setManualMatchRatio(1.00);
            transQueue.setFilteredTotalSummary(totleSummary);

        }

        transQueue.setFilteredMostActivePrice(activeVol.getPrice());
        if (!severalSameActiveAMS)
            transQueue.setFilteredAutoMatchMostActivePrice(activeAMS.getPrice());
        else
            transQueue.setFilteredAutoMatchMostActivePrice(null);
        if (!severalSameActiveMS)
            transQueue.setFilteredManualMatchMostActivePrice(activeMS.getPrice());
        else
            transQueue.setFilteredManualMatchMostActivePrice(null);
        return retSummarys;
    }

    public String getField() {
        // TODO Auto-generated method stub
        return field;
    }

    public void initTransQueue() {
        this.transQueue = new TransQueue();
    }

    public TransFilter getTransFilter() {
        return transFilter;
    }

    public void setTransFilter(TransFilter transFilter) {
        this.transFilter = transFilter;
    }

    public void setIQStorageController(IQStorageController iqsStorageController) {
        this.iqsStorageController = iqsStorageController;
    }

    public String getCode() {
        return this.code;
    }

    public void cleanAllSummary() {
        transQueue.setAllTurnover(null);
        transQueue.setAllVolume(null);
        transQueue.setAutoTotalVolume(null);
        transQueue.setAutoTurnover(null);
        transQueue.setManualTotalVolume(null);
        transQueue.setManualTurnover(null);
        transQueue.setFilteredAskTurnover(null);
        transQueue.setFilteredBidTurnover(null);
        transQueue.setFilteredTotalVolume(null);
        transQueue.setFilteredTurnover(null);

    }

    public void cleanFilteredSummary() {
        if (transQueue != null) {
            transQueue.setAllTurnover(null);
            transQueue.setAllVolume(null);
            transQueue.setAutoTotalVolume(null);
            transQueue.setAutoTurnover(null);
            transQueue.setManualTotalVolume(null);
            transQueue.setManualTurnover(null);
            transQueue.setFilteredAskTurnover(null);
            transQueue.setFilteredBidTurnover(null);
            transQueue.setFilteredTotalVolume(null);
            transQueue.setFilteredTurnover(null);
            transQueue.cleanTotalSummary();
        }
    }

    public static void main(String[] args) {
        getInstance();
        // HTTPConnectController httpcConnectController = new HTTPConnectController();
        // List<String> list = httpcConnectController
        // .sendGetData(HTTPConnectController.TRANS,
        // "http://192.168.1.204:8080/TransServer/servlet/TransServlet?code=5");
        // transFormatter.formatData("5", list);
    }

    @Override
    public Object formatList(List value) {
        // TODO Auto-generated method stub
        return null;
    }

}
