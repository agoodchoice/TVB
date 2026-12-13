package com.etnet.ui.chart.commchart.panel;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.etnet.client.IQClient;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.staticdata.TradingTimeInfo;
import com.etnet.ui.translog.Util;

/**
 * Generate time range for stock and future
 * 
 * @author David
 * @version 1.0
 */
public class GenerateTimeRange {

    private static Map<Object, List<Date>> cachedMap = new HashMap<Object, List<Date>>();

    /**
     * this way generate time according to begin time, end time and time gap
     * 
     * @param beginDate
     * @param endDate
     * @param millisecondsGap
     * @return
     */
    public static List<Date> generate(Date beginDate, Date endDate, Long millisecondsGap) {
        StringBuilder bulid = new StringBuilder();
        Object cahedKey = bulid.append(beginDate.getTime()).append(",").append(endDate.getTime()).append(",")
                .append(millisecondsGap).toString();
        List<Date> dateList = cachedMap.get(cahedKey);
        if (dateList == null) {
            synchronized (GenerateTimeRange.class) {
                if (dateList == null) {
                    dateList = new ArrayList<Date>();
                    long tempTime = beginDate.getTime();
                    long end = endDate.getTime();
                    dateList.add(beginDate);
                    tempTime = tempTime + millisecondsGap;
                    while (tempTime < end) {
                        Date temDate = new Date();
                        temDate.setTime(tempTime);
                        dateList.add(temDate);
                        tempTime = tempTime + millisecondsGap;
                    }
                    dateList.add(endDate);
                    cachedMap.put(cahedKey, dateList);
                }
            }
        }
        return Collections.unmodifiableList(dateList);
    }

    /**
     * if Next day trade day changed, Must call this way to clear the cache, otherwise it will be out of memory day
     * after day. IQ not need to call this way, because IQ will be relogined in next day.
     */
    public static void clearTimeRangeCached() {
        cachedMap.clear();
    }

    /**
     * generate time range according to trade day and trade time.
     * 
     * @param tradeDay
     * @param tradeTimeKey
     * @param type
     * @param isRemoveSpecialTime
     * @return time list
     */
    private static List<Date> commonGenerate(String tradeDay, String tradeTimeKey, int type, boolean isRemoveSpecialTime) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmm");
        dateFormat.setTimeZone(IQClient.timeZone_GMT8);
        TradingTimeInfo tradeTimeInfo = StaticDataController.getTradingTime(tradeTimeKey);
        if (tradeTimeInfo.getAmOpen() == null || tradeTimeInfo.getAmClose() == null
                || tradeTimeInfo.getPmOpen() == null || tradeTimeInfo.getPmClose() == null) {
            if (tradeTimeInfo.getAmOpen() != null && tradeTimeInfo.getPmClose() != null) {
                Date beginDate = null;
                Date endDate = null;
                try {
                    beginDate = dateFormat.parse(tradeDay + formatTime(tradeTimeInfo.getAmOpen(), 4));
                    endDate = dateFormat.parse(tradeDay + tradeTimeInfo.getPmClose());
                } catch (ParseException e) {
                    // e.printStackTrace();
                }
                List<Date> resultList = new ArrayList<Date>();
                resultList.addAll(GenerateTimeRange.generate(beginDate, endDate, type * 60000L));
                return resultList;
            } else {
                System.err.println("trade time is Null! in method of commonGenerate "
                        + GenerateTimeRange.class.getName());
            }
            return null;
        }
        Date ambeginDate = null;
        Date amEndDate = null;
        Date pmbeginDate = null;
        Date pmEndDate = null;
        try {
            ambeginDate = dateFormat.parse(tradeDay + formatTime(tradeTimeInfo.getAmOpen(), 4));
            amEndDate = dateFormat.parse(tradeDay + tradeTimeInfo.getAmClose());
            pmbeginDate = dateFormat.parse(tradeDay + tradeTimeInfo.getPmOpen());
            pmEndDate = dateFormat.parse(tradeDay + tradeTimeInfo.getPmClose());
        } catch (ParseException e) {
            // e.printStackTrace();
        }
        List<Date> amDateList = GenerateTimeRange.generate(ambeginDate, amEndDate, type * 60000L);
        List<Date> pmDateList = GenerateTimeRange.generate(pmbeginDate, pmEndDate, type * 60000L);
        List<Date> resultList = new ArrayList<Date>();
        resultList.addAll(amDateList);
        if (isRemoveSpecialTime) {
            resultList.addAll(pmDateList.subList(1, pmDateList.size()));
        } else {
            resultList.addAll(pmDateList);
        }
        return resultList;
    }

    /**
     * @param futureCode
     *            Can be simple code or real code
     * @param type
     *            e.g. five minute can be 5.
     * @return time range list
     */
    public static List<Date> generateFutureTimeRange(String futureCode, int type) {
        String key = StaticDataController.TRADING_TIME_TYPE_FOR_FUTURE + "." + futureCode;
        String tradeDay = StaticDataController.getToday_HK();
        if (tradeDay == null) {
            System.err.println("HongKong trade day is Null! in method of generateFutureTimeRange "
                    + GenerateTimeRange.class.getName());
            return null;
        }
        return commonGenerate(tradeDay, key, type, true);
    }

    /**
     * @param stockCode
     *            Can be stock code
     * @param type
     *            e.g. five minute can be 5.
     * @return time range list
     */
    public static List<Date> generateStockTimeRange(String stockCode, int type) {
        String tradeTimeKey;
        String tradeDay;
        boolean removeSpecialTime = false;
        String tipText;
        if (StaticDataController.isSZShareCode(stockCode)) {
            tradeDay = StaticDataController.getToday_SZ();
            tipText = "SZ";
            tradeTimeKey = StaticDataController.TRADING_TIME_TYPE_FOR_ASHARE_SZ_STOCK + "."
                    + Util.getDisCode(stockCode);
        } else if (StaticDataController.isSHShareCode(stockCode)) {
            tradeDay = StaticDataController.getToday_SH();
            tipText = "SH";
            tradeTimeKey = StaticDataController.TRADING_TIME_TYPE_FOR_ASHARE_SH_STOCK + "."
                    + Util.getDisCode(stockCode);
        } else {
            tradeDay = StaticDataController.getToday_HK();
            tipText = "HongKong";
            tradeTimeKey = StaticDataController.TRADING_TIME_TYPE_FOR_STOCK + "." + stockCode;
            removeSpecialTime = true;
        }
        if (tradeDay == null) {
            System.err.println(tipText + " trade day is Null! in method of generateStockTimeRange "
                    + GenerateTimeRange.class.getName());
            return null;
        }
        return commonGenerate(tradeDay, tradeTimeKey, type, removeSpecialTime);
    }

    private static String formatTime(String time, int length) {
        if (time.length() < length) {
            int size = length - time.length();
            for (int i = 0; i < size; i++) {
                time = "0" + time;
            }
        }
        return time;
    }

    public static Date getBeginTradingTimeByIndexOrStockCode(String code) {
        String tradeTimeKey;
        if (Util.validateCode(code)) {
            tradeTimeKey = StaticDataController.TRADING_TIME_TYPE_FOR_STOCK + "." + code;
        } else {
            tradeTimeKey = StaticDataController.TRADING_TIME_TYPE_FOR_INDEX + "." + code;
        }
        String tradeDay = StaticDataController.getToday_HK();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmm");
        dateFormat.setTimeZone(IQClient.timeZone_GMT8);
        TradingTimeInfo tradeTimeInfo = StaticDataController.getTradingTime(tradeTimeKey);
        if (tradeTimeInfo.getAmOpen() != null) {
            try {
                return dateFormat.parse(tradeDay + formatTime(tradeTimeInfo.getAmOpen(), 4));
            } catch (ParseException e) {
                //
            }
        }
        return null;
    }

}
