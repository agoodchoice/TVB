package com.etnet.storage.structformatter.chartformatter;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainStruct;
import com.etnet.storage.structformatter.FieldFormatter;
import com.etnet.storage.structformatter.LongFormatter;
import com.etnet.storage.structformatter.chartformatter.grouping.GroupingController;
import com.etnet.ti.TiChandler;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.drawtools.ChartFileUtil;
import com.etnet.ui.chart.tvchart.TVDynamicTabController;

/**
 * Chart Formatter To process dayly, monthly chart
 * 
 * @classname : ChartFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-4-2 Rocky Add stock-code into CharData 2014-11-03 chartData.setHttpDataFlag()---> added by 2010-JUN-03
 *       Rocky in IQ V7.41 to fix the bug in Mutli-Q chart bugID=11641 2010-NOV-11 Rocky in IQ V7.42 to fix the bug ,
 *       bugID=11584 (New-added China index can't update at minute time-interval )
 */
public class D_ChartFormatter extends FieldFormatter implements ChartFormatter {

    // public static String TRADINGDAY_HK = null;
    public static String TRADINGDAY_HK = null;
    public static String TRADINGDAY_SH = null;
    public static String TRADINGDAY_SZ = null;

    public final static String MAINTI = "MAIN";
    public final static String RSI = "RSI";

    private IQStorageController iqStorageController;

    private Map<String, Map<String, Set<String>>> tiMap = Collections
            .synchronizedMap(new HashMap<String, Map<String, Set<String>>>());
    private static D_ChartFormatter chartFormatter;

    private static SimpleDateFormat sfd4Day_GMT8 = ETChartUtil.getDateFormat_GMT8("yyyyMMdd");
    private static SimpleDateFormat sfd4Day_GMT0 = ETChartUtil.getDateFormat_GMT0("yyyyMMdd");
    
    public final static int validPrice = 1;
    public final static int validVol = 2;
    public final static int validBoth = 3;
    
    
    public static String logfile = TVDynamicTabController.TVB_SAVE_BASE_PATH + "_M_ChartFormatter.log2";
    private D_ChartFormatter() {
    	String testchartlog = ResManager.getInstance().getSystemCfg("testchartlog");
    	if(testchartlog != null && testchartlog.length() > 0) {
    		logfile = TVDynamicTabController.TVB_SAVE_BASE_PATH + IQClient.USER + testchartlog;
    	}
    }

    public static D_ChartFormatter getInstance() {
        if (chartFormatter == null) {
            chartFormatter = new D_ChartFormatter();
        }

        getTradingDay();

        return chartFormatter;
    }

    public static void getTradingDay() {
        chartFormatter.TRADINGDAY_HK = StaticDataController.getToday_HK();
        chartFormatter.TRADINGDAY_SH = StaticDataController.getToday_SH();
        chartFormatter.TRADINGDAY_SZ = StaticDataController.getToday_SZ();
    }

    /*
     * #Daily, weekly, monthly for stk and future I100=38,34,54,41,42 I101=38,34,54,41,42 I102=38,34,54,41,42 #for
     * Future real time chart I1001=82 #Daily, weekly, monthly for index I103=37,34,54,41,42 I104=37,34,54,41,42
     * I105=37,34,54,41,42
     */

    private static boolean isDailyChart(String fid) {
        boolean bRet = true;
        // if ("I101".equalsIgnoreCase(fid) != true && "I102".equalsIgnoreCase(fid) != true
        // && "I104".equalsIgnoreCase(fid) != true && "I105".equalsIgnoreCase(fid) != true) {
        // bRet = false;
        // }
        fid = CommandController.convertToOldChartField(fid);
        if ("I101".equalsIgnoreCase(fid) || "I102".equalsIgnoreCase(fid) || "I104".equalsIgnoreCase(fid)
                || "I105".equalsIgnoreCase(fid)) {
            // DailyGroup(chartData, this.field);
            bRet = false;
        }

        return bRet;
    }

    private static boolean isDailyChart_new(String fid) {
        boolean bRet = true;
        String[] weeklyMonethlyChartFid = { "I101", "I102", "I104", "I105" };
        for (int i = 0; i < weeklyMonethlyChartFid.length; i++) {
            String comparedFid = weeklyMonethlyChartFid[i];
            comparedFid = CommandController.convertToOldChartField(comparedFid);
            if (comparedFid.equalsIgnoreCase(fid)) {
                bRet = false;
                break;
            }
        }
        // if ("CI_101_Weekly".equalsIgnoreCase(fid) != true && "CI_102_Monthly".equalsIgnoreCase(fid) != true
        // && "CI_104_Index".equalsIgnoreCase(fid) != true && "CI_105_Index".equalsIgnoreCase(fid) != true) {
        // bRet = false;
        // }

        return bRet;
    }

    /*
     * if (chartMainStruct1.getHigh().doubleValue() - chartMainStruct2.getHigh().doubleValue() > 0.00001d) {
     * chartMainStruct2.setHigh(chartMainStruct1.getHigh()); } if (chartMainStruct1.getLow().doubleValue() -
     * chartMainStruct2.getLow().doubleValue() < -0.00001d) { chartMainStruct2.setLow(chartMainStruct1.getLow()); }
     */

    private static Double getMaxPrice(Double prvPrice, Double todayPrice) {
        Double dRet = prvPrice;
        if (todayPrice.doubleValue() - prvPrice.doubleValue() > 0.00001d) {
            if (todayPrice.doubleValue() > 0.00001d) {
                dRet = todayPrice;
            }
        }
        return dRet;
    }

    private static Double getMinPrice(Double prvPrice, Double todayPrice) {
        Double dRet = prvPrice;
        if ((todayPrice.doubleValue() - prvPrice.doubleValue() < -0.00001d)) {
            if (todayPrice.doubleValue() > 0.00001d) {
                dRet = todayPrice;
            }
        }
        return dRet;
    }

    private static boolean isValidRecord(ChartMainStruct struct) {
        boolean bRet = false;
        // / ChartMainStruct chartMainStruct2 = chartData.getMainMap().getStruct(max2[1]);

        // if the data is with integrity, then combination will be processed.
        if (struct.getOpen().doubleValue() > 0.00001d && struct.getClose().doubleValue() > 0.00001d
                && struct.getHigh().doubleValue() > 0.00001d && struct.getLow().doubleValue() > 0.00001d) {
            bRet = true;
        }

        if (struct.getVolume().longValue() > 0L) {
            bRet = true;
        }

        return bRet;
    }

    /*
     * public final static int validPrice = 1; public final static int validVol = 2; public final static int validBoth =
     * 3;
     */
    private static int getValidType(ChartMainStruct struct) {
        // boolean bRet = false;
        // boolean bPrice = false;
        // boolean bVol = false;
        int iValidType = 0;
        // / ChartMainStruct chartMainStruct2 = chartData.getMainMap().getStruct(max2[1]);

        // if the data is with integrity, then combination will be processed.
        if (struct.getOpen().doubleValue() > 0.00001d && struct.getClose().doubleValue() > 0.00001d
                && struct.getHigh().doubleValue() > 0.00001d && struct.getLow().doubleValue() > 0.00001d) {
            // bPrice = true;
            iValidType = iValidType + validPrice;
        }

        if (struct.getVolume().longValue() > 0L) {
            iValidType = iValidType + validVol;
        }

        return iValidType;
    }

    // DailyGroup for weekly chart and monthly chart
    private synchronized void DailyGroup(ChartData chartData, String fid, SimpleDateFormat sfd4Day) {
        boolean isNeed2Combine = false;
        GregorianCalendar time1 = new GregorianCalendar();
        GregorianCalendar time2 = new GregorianCalendar();

        // fid = CommandController.convertToOldChartField(fid);
        if (isDailyChart(fid)) {
            return;
        }

        // Step 1. the max two dates of keys, because of tree map
        String max2[] = chartData.getLatestTwoDate();
        if (max2 == null || max2.length != 2) {
            return;
        }

        // Step 2. compare the two dates . does them belong to same week or month.
        try {
            Date date1 = sfd4Day.parse(max2[0]);
            time1.setTime(date1);
            Date date2 = sfd4Day.parse(max2[1]);
            time2.setTime(date2);
        } catch (ParseException e) {
            // TODO Auto-generated catch block
            max2 = null;
            e.printStackTrace();
        }

        if (max2 != null) {

            long day_diff = (time2.getTimeInMillis() - time1.getTimeInMillis()) / (24 * 60 * 60 * 1000);
            int week_diff = time2.get(GregorianCalendar.WEEK_OF_YEAR) - time1.get(GregorianCalendar.WEEK_OF_YEAR);
            int month_diff = time2.get(GregorianCalendar.MONTH) - time1.get(GregorianCalendar.MONTH);
            int year_diff = time2.get(GregorianCalendar.YEAR) - time1.get(GregorianCalendar.YEAR);

            boolean isSameWeek = (week_diff == 0 && day_diff <= 7);

            boolean isSameMonth = (month_diff == 0 && year_diff == 0);

            fid = CommandController.convertToOldChartField(fid);
            if ("I101".equalsIgnoreCase(fid)) {// weekly

                // if (time1.get(GregorianCalendar.WEEK_OF_YEAR) == time2.get(GregorianCalendar.WEEK_OF_YEAR)
                // && time1.get(GregorianCalendar.YEAR) == time2.get(GregorianCalendar.YEAR)) {
                // isNeed2Combine = true;
                // }
                if (isSameWeek) {
                    isNeed2Combine = true;
                }
            } else if ("I102".equalsIgnoreCase(fid)) {// monthly chart
                // if (time1.get(GregorianCalendar.MONTH) == time2.get(GregorianCalendar.MONTH)
                // && time1.get(GregorianCalendar.YEAR) == time2.get(GregorianCalendar.YEAR)) {
                // isNeed2Combine = true;
                // }
                if (isSameMonth) {
                    isNeed2Combine = true;
                }

            } else if ("I104".equalsIgnoreCase(fid)) {
                // if (time1.get(GregorianCalendar.WEEK_OF_YEAR) == time2.get(GregorianCalendar.WEEK_OF_YEAR)
                // && time1.get(GregorianCalendar.YEAR) == time2.get(GregorianCalendar.YEAR)) {
                // isNeed2Combine = true;
                // }
                if (isSameWeek) {
                    isNeed2Combine = true;
                }

            } else if ("I105".equalsIgnoreCase(fid)) {
                // if (time1.get(GregorianCalendar.MONTH) == time2.get(GregorianCalendar.MONTH)
                // && time1.get(GregorianCalendar.YEAR) == time2.get(GregorianCalendar.YEAR)) {
                // isNeed2Combine = true;
                // }
                if (isSameMonth) {
                    isNeed2Combine = true;
                }
            }
        }

        // step 3. combine the two dates, if yes.

        if (isNeed2Combine) {
            ChartMainStruct chartMainStruct1 = chartData.getMainMap().getStruct(max2[0]);
            ChartMainStruct chartMainStruct2 = chartData.getMainMap().getStruct(max2[1]);

            // if the data is with integrity, then combination will be processed.
            // if(isValidRecord(chartMainStruct2)) {
            int type1 = getValidType(chartMainStruct1);
            int type2 = getValidType(chartMainStruct2);

            if (type1 == type2) {

                chartMainStruct2.setOpen(chartMainStruct1.getOpen().doubleValue());

                if (chartMainStruct1.getHigh().doubleValue() - chartMainStruct2.getHigh().doubleValue() > 0.00001d) {
                    chartMainStruct2.setHigh(chartMainStruct1.getHigh());
                }

                if (chartMainStruct1.getLow().doubleValue() - chartMainStruct2.getLow().doubleValue() < -0.00001d) {
                    chartMainStruct2.setLow(chartMainStruct1.getLow());
                }

                chartData.removeOneFromMainChart(max2[0]);
                chartMainStruct2.setVolume(chartMainStruct1.getVolume() + chartMainStruct2.getVolume());
                chartData.setPrvVol(chartMainStruct1.getVolume());
                chartData.setRealtime4LastRecord(max2[1]);

            }
        }
    }

    /**
     * From SS
     */
    public synchronized Object formatString(String value) {

        // if (TRADINGDAY_HK == null || TRADINGDAY_SH == null) {
        // getTradingDay();
        // }

        if (TRADINGDAY_HK == null) {
            TRADINGDAY_HK = StaticDataController.getToday_HK();
        }

        String currentTradingDay = TRADINGDAY_HK;

        if (GroupingController.is_SH_Code(this.code)) {
            if (TRADINGDAY_SH == null) {
                TRADINGDAY_SH = StaticDataController.getToday_SH();
            }
            currentTradingDay = TRADINGDAY_SH;
        } else if (GroupingController.is_SZ_Code(this.code)) {
            if (TRADINGDAY_SZ == null) {
                TRADINGDAY_SZ = StaticDataController.getToday_SZ();
            }
            currentTradingDay = TRADINGDAY_SZ;
        }

        String valueString = (String) value;

        if (!dataField.equals("34")) {
            IQClient.print_update("Daily Get value: " + valueString + "\t Fid:" + dataField);
        }

        ChartData chartData = (ChartData) iqStorageController.getIQStorage(this.code).getFieldValueMap().get(field);
        ChartData data = new ChartData();
        if (chartData == null) {
            chartData = new ChartData();
            chartData.setStockStock(code);
            chartData.setRealtime4LastRecord(currentTradingDay);
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, chartData);
        }

        if (value == null || valueString.trim().equals("")) {
            IQClient.print_update("Daily Get NUll value: " + valueString + "\t Fid:" + dataField);
            chartData.setTcpDataFlag();// added by Rocky in IQ V7.41
            return null;
        }
        ChartMainMap mainMap = chartData.getMainMap();
        Set<String> refreshKeySet = chartData.getRefreshKeySet();
        // ChartMainStruct chartMainStruct = mainMap.getStruct(TRADINGDAY);
        ChartMainStruct struct = new ChartMainStruct();

        // if (chartMainStruct == null) {
        // chartMainStruct = new ChartMainStruct();
        // chartMainStruct.setNewLine(true);
        // mainMap.addToMap(TRADINGDAY, chartMainStruct);
        // } else {
        // chartMainStruct.setNewLine(false);
        // }
        if (dataField.equals("34")) {
            Double valueD = Double.valueOf(value);
            // if (struct.getOpen() < 0.000001)
            // struct.setOpen(valueD);
            // if (struct.getHigh() < valueD)
            // struct.setHigh(valueD);
            // if (valueD != 0d && (struct.getLow() > valueD || struct.getLow() == 0d))
            // struct.setLow(valueD);
            if (valueD != 0d)
                struct.setClose(valueD);
        } else if (dataField.equals("37")) {
            // Long valueL = Long.valueOf(value);
            Long valueL = LongFormatter.formatLong(value);
            struct.setVolume(valueL);
        } else if (dataField.equals("38")) {
            // Long valueL = Long.valueOf(value);
            Long valueL = LongFormatter.formatLong(value);
            struct.setVolume(valueL);
        } else if (dataField.equals("54")) {
            Double valueD = Double.valueOf(value);
            struct.setOpen(valueD);
        } else if (dataField.equals("41")) {
            Double valueD = Double.valueOf(value);
            if (struct.getHigh() < valueD)
                struct.setHigh(valueD);
        } else if (dataField.equals("42")) {
            Double valueD = Double.valueOf(value);
            if (valueD != 0d && (struct.getLow() > valueD || struct.getLow() == 0d))
                struct.setLow(valueD);
        }

        if (struct.getVolume() > 0 && mainMap != null) {
            long totalVol = chartData.getPrvVol() + struct.getVolume();
            struct.setVolume(totalVol);

        }
        struct.setDate(currentTradingDay);

        boolean needUpdate = mainMap.updateMap(currentTradingDay, struct);
        ChartMainStruct chartMainStruct = mainMap.getStruct(currentTradingDay);


        ChartData chartTiData = null;

        // if (this.tiMap.get(code) != null) {
        // Set<String> tiList = tiMap.get(code).get(field);
        // }

        if (!isDailyChart(this.field)) {
          	DailyGroup(chartData, this.field, sfd4Day_GMT8);// group for weekly and monthly
        }

        // if (needUpdate) {
        refreshKeySet.add(currentTradingDay);

        /** Send chartData to TiFormatter */
        if (needUpdate) {
            if (this.tiMap.get(code) != null) {
                Set<String> tiList = tiMap.get(code).get(field);
                if (tiList != null && tiList.size() > 0) {
                    chartData.setDisTI(true);
                    com.etnet.ti.TiChandler.TiHnaler(false, chartData, tiList);
                }
            }
        }

        if (chartData != null) {
            chartData.setDisTI(true);
            chartData.setStockStock(code);
            chartData.setRealtime4LastRecord(currentTradingDay);
            chartData.setTcpDataFlag();// added by Rocky in IQ V7.41
            chartTiData = chartData.copy();

        }
        return chartTiData;
    }

    public ChartData getClone(ChartData chartData) {
        ChartData clone = new ChartData();

        clone.setStockStock(chartData.getStockStock());

        ChartMainMap cloneMain = clone.getMainMap();
        ChartMainMap main = chartData.getMainMap();
        Map<String, ChartMainStruct> mainMap = main.getMap();
        Iterator<String> keyit = mainMap.keySet().iterator();
        for (int i = 0; keyit.hasNext(); i++) {
            String key = keyit.next();
            ChartMainStruct chartMainStruct = mainMap.get(key);
            if (chartMainStruct.getClose() != 0 && chartMainStruct.getHigh() != 0 && chartMainStruct.getLow() != 0
                    && chartMainStruct.getOpen() != 0 && chartMainStruct.getVolume() != 0) {

                ChartMainStruct cloneStruct = new ChartMainStruct();
                cloneStruct.setClose(chartMainStruct.getClose());
                cloneStruct.setDate(chartMainStruct.getDate());
                cloneStruct.setHigh(chartMainStruct.getHigh());
                cloneStruct.setLow(chartMainStruct.getLow());
                cloneStruct.setNewLine(chartMainStruct.isNewLine());
                cloneStruct.setOpen(chartMainStruct.getOpen());
                cloneStruct.setVolume(chartMainStruct.getVolume());
                cloneMain.addToMap(key, cloneStruct);
            }
        }
        return clone;

    }
    
    public synchronized Object formatList(List<String> value) {
    	
        boolean isForx = DataLoadScreen.isFOREX(this.code);
        if(isForx) {
        	return formatList_Forex(value);
        }
        
        
        List<String> chartList;

        chartList = (List<String>) value;

        ChartData chartData = (ChartData) iqStorageController.getIQStorage(code).getFieldValueMap().get(field);

        if (chartData == null) {
            chartData = new ChartData();
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, chartData);
        }

        if (value == null) {
            chartData.setHttpDataFlag();// added by Rocky in IQ V7.41
            return null;
        }
        String realTime4Max = chartData.getRealtime4LastRecord();
        ChartMainMap chartMainMap = chartData.getMainMap();
        Set<String> refreshKeysSet = chartData.getRefreshKeySet();
        for (int i = 0; i < chartList.size(); i++) {
            ChartMainStruct chartMainStruct = new ChartMainStruct();
            // if(i == (chartList.size() - 1)){
            // chartMainStruct = chartMainMap.getStruct(TRADINGDAY);
            // if(chartMainStruct == null){
            // chartMainStruct = new ChartMainStruct();
            // chartMainMap.addToMap(TRADINGDAY, chartMainStruct);
            // } else{
            //
            // }
            // }else{
            // chartMainStruct = new ChartMainStruct();
            // }

            String valueString = chartList.get(i);
            String[] values = valueString.split(",");
            String dateString = values[0];

            Date date = new Date(Long.parseLong(dateString));
            SimpleDateFormat format = ETChartUtil.getDateFormat_GMT8("yyyyMMdd");
            String realDate = format.format(date);
            if (realTime4Max == null)
                realTime4Max = realDate;
            if (realDate.compareTo(realTime4Max) > 0) {
                realTime4Max = realDate;
            }
            refreshKeysSet.add(realDate);

            chartMainStruct.setDate(realDate);
            String open = values[1];
            chartMainStruct.setOpen(Double.valueOf(open));
            String high = values[2];
            chartMainStruct.setHigh(Double.valueOf(high));
            String low = values[3];
            chartMainStruct.setLow(Double.valueOf(low));
            String close = values[4];
            chartMainStruct.setClose(Double.valueOf(close));
            
            String volume = "0";
            if(values.length > 5) {
            	volume = values[5];
            }
            
            chartMainStruct.setVolume(Long.valueOf(volume));

            chartMainStruct.setNewLine(true);

            chartMainStruct.setUpdateFromHS(true); // Added by Rocky

            chartMainMap.updateMap(realDate, chartMainStruct);

        }

        if (!isDailyChart(this.field)) {
            DailyGroup(chartData, this.field, sfd4Day_GMT8);
        }

        if (realTime4Max != null) {
            chartData.setRealtime4LastRecord(realTime4Max);
        }

        ChartData chartTiData = null;
        /** Send chartData to TiFormatter */
        if (this.tiMap.get(code) != null) {
            Set<String> tiList = tiMap.get(code).get(field);
            if (tiList != null && tiList.size() > 0) {
                chartData.setDisTI(true);
                com.etnet.ti.TiChandler.TiHnaler(true, chartData, tiList);
            }
        }
        if (chartData != null) {
            chartData.setStockStock(code);
            chartData.setHttpDataFlag();// added by Rocky in IQ V7.41 to fix the bug in Mutli-Q chart bugID=11641
            chartTiData = chartData.copy();
        }

        // ChartData chartTiData = null;
        // chartTiData = getClone(chartData);
        // Set<String> tiList = tiMap.get(code).get(field);
        /** Send chartData to TiFormatter */
        // chartTiData.setHttpDataReady(true);
        return chartTiData;
    }
    
    
    public synchronized Object formatList_Forex(List<String> value) {
        List<String> chartList;

        chartList = (List<String>) value;

        ChartData chartData = (ChartData) iqStorageController.getIQStorage(code).getFieldValueMap().get(field);

        String daily_2_fid = StaticConst.DAILY_LAST2_FID;
        long HHmmss_width = 24 * 60 * 60 * 1000; //86400000
        
        boolean isForx = true;
        // if (chartData == null || !daily_2_fid.equalsIgnoreCase(this.field)) {
        if (chartData == null || isForx) {
            chartData = new ChartData();
            chartData.setFieldID(field);
            chartData.setStockStock(code);
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, chartData);
        }

        if (value == null) {
            chartData.setHttpDataFlag();// added by Rocky in IQ V7.41
            return null;
        }
        String realTime4Max = chartData.getRealtime4LastRecord();
        long maxDate_long = 0;
        ChartMainMap chartMainMap = chartData.getMainMap();
        Set<String> refreshKeysSet = chartData.getRefreshKeySet();
        
        for (int i = 0; i < chartList.size(); i++) {
            ChartMainStruct chartMainStruct = new ChartMainStruct();

            String valueString = chartList.get(i);
            String[] values = valueString.split(",");
            String dateString = values[0];

            long  date_long = Long.parseLong(dateString);
            Date date = new Date(date_long);
             
            SimpleDateFormat format = ETChartUtil.getDateFormat_GMT8("yyyyMMdd");
            
//            Long createTime = new Date().getTime();
//            Long time = createTime - ((createTime + 28800000) % (86400000));
            // 28800000 is 8 hours
            // 86400000 = HHmmss
            
        	if(isForx) {
        		format = ETChartUtil.getDateFormat_GMT0("yyyyMMdd");
        		
        		
            	//TimeZone tz = ETChartUtil.getTimeZone(this.code);
            	//format2.setTimeZone(tz); 
            	
            	// format2.setTimeZone(IQClient.timeZone_GMT0);
            	date = new Date(date_long);
            	
            	// date_long =  date_long - date_long % 86400000 + 86400000 -1 ;
//            	if(field.endsWith("Monthly")){
//            		
//            	} else if(field.endsWith("Weekly")){
//            		
//            	} else if(field.endsWith("Daily")){
//            		
//            	}
            	
            	
            	
            	if (!daily_2_fid.equalsIgnoreCase(this.field)) {
            	
            		date_long =  date_long - date_long % HHmmss_width;  // cut of HH:mm:ss
            	}
            	
//            	Date date_new  = new Date(date_long);
//            	if (i < 14) {
//            	    System.err.println("GMT-0: " + format_print.format(date) + " --> " + format_print.format(date_new)
//            	     +" (Trim HH:mm:ss");
//            	} else if (i < 30) {
//					System.err.print(".");  //better print it, as to know real data has not only 14 row
//				}
            	


            	
        	}
        	
        	SimpleDateFormat format_print = ETChartUtil.getDateFormat_GMT0("E yyyyMMdd HH:mm:ss");
        	Date date_new  = new Date(date_long);
        	
            String realDate = format.format(date);
            if (realTime4Max == null)
                realTime4Max = realDate;
            if (realDate.compareTo(realTime4Max) > 0) {
                realTime4Max = realDate;
            }
            
            if(date_long > maxDate_long) {
            	maxDate_long = date_long;
            }
            
            refreshKeysSet.add(realDate);

            chartMainStruct.setDate(realDate);
			chartMainStruct.setDate_long(date_long);
            String open = values[1];
            chartMainStruct.setOpen(Double.valueOf(open));
            String high = values[2];
            chartMainStruct.setHigh(Double.valueOf(high));
            String low = values[3];
            chartMainStruct.setLow(Double.valueOf(low));
            String close = values[4];
            chartMainStruct.setClose(Double.valueOf(close));
            
            String volume = "1";
            if(values.length > 5) {
            	volume = values[5];
            }
            
            chartMainStruct.setVolume(Long.valueOf(volume));
            chartMainStruct.setNewLine(true);
            chartData.setVol_1_mock(true);
            
            chartMainStruct.setUpdateFromHS(true); // Added by Rocky

            chartMainMap.updateMap(realDate, chartMainStruct);
            if(Parameters.isTestForxPrevLastPrice) {
	            
	        	if(daily_2_fid.equalsIgnoreCase(this.field)) {
	        		String logSting = "forx.code=" + this.code + ", close=" + close + ", " 
	        				+ "GMT-0: " + format_print.format(date) + " --> " + format_print.format(date_new) + " (Trim HH:mm:ss)" 
	        				+", fid=" + this.field;
	        		ChartFileUtil.saveStringLog(logfile, logSting, true);
	        	}
            }
        }

        if (!isDailyChart(this.field) && !isForx) {
            DailyGroup(chartData, this.field, sfd4Day_GMT8);
        }

        
        if (realTime4Max != null) {
            chartData.setRealtime4LastRecord(realTime4Max);
        }
        chartData.realtime4LastRecord_long  = maxDate_long;
        
        ChartData chartTiData = null;
        /** Send chartData to TiFormatter */
        if (this.tiMap.get(code) != null) {
            Set<String> tiList = tiMap.get(code).get(field);
            if (tiList != null && tiList.size() > 0) {
                chartData.setDisTI(true);
                com.etnet.ti.TiChandler.TiHnaler(true, chartData, tiList);
            }
        }
        
        
        
        if (daily_2_fid.equalsIgnoreCase(this.field) && DataLoadScreen.isFOREX_Money(this.code)) {
			String[] latestTwoDate_normal  = chartData.getLatestTwoDate();
			if(latestTwoDate_normal != null) {
				
				ChartMainMap chartMainMap_2days =  chartData.getMainMap();
				
				long last = chartMainMap_2days.getStruct(latestTwoDate_normal[1]).getDate_long();
				long pre_last = chartMainMap_2days.getStruct(latestTwoDate_normal[0]).getDate_long();
				long diff = last - pre_last;
				String logSting =  "diff=" + diff +", last=" + last +", pre_last=" + pre_last
						+", half-day=" + (HHmmss_width / 2) +", 2days=" + Arrays.asList(latestTwoDate_normal);
				

				if(Parameters.isTestForxPrevLastPrice) {
					ChartFileUtil.saveStringLog(logfile, logSting, true);
				}

//				if(last - pre_last < HHmmss_width / 2 ) {
//					logSting ="remove yesterday http date..";
//					// logSting ="Never remove yesterday http date..";
//					if(Parameters.isTestForxPrevLastPrice) {
//						ChartFileUtil.saveStringLog(logfile, logSting, true);
//					}
//					
//					// chartMainMap_2days.getMap().remove(latestTwoDate_normal[0]);
//				} else {
//					logSting ="keep all daily records..";
//					if(Parameters.isTestForxPrevLastPrice) {
//						ChartFileUtil.saveStringLog(logfile, logSting, true);
//					}
//				}
			}
        }
        
        if (chartData != null) {
            chartData.setStockStock(code);
            chartData.setHttpDataFlag();// added by Rocky in IQ V7.41 to fix the bug in Mutli-Q chart bugID=11641
            chartTiData = chartData.copy();
        }

        
        // ChartData chartTiData = null;
        // chartTiData = getClone(chartData);
        // Set<String> tiList = tiMap.get(code).get(field);
        /** Send chartData to TiFormatter */
        // chartTiData.setHttpDataReady(true);
        return chartTiData;

    }
    
    /**
     * From HS 1995-05-16 16:06:00,4.592,5.008,4.425,4.508,5308092 1995-05-17 16:06:00,4.425,4.842,4.258,4.758,3053401
     */

    public synchronized ChartData setTI(String code, String field, List<String> tiNames) {
        ChartData chartTiData = null;
        Map<String, Set<String>> map = tiMap.get(code);
        if (map == null) {
            map = new HashMap<String, Set<String>>();
            tiMap.put(code, map);
        }
        Set<String> set = new HashSet<String>();
        set.addAll(tiNames);
        map.put(field, set);

        ChartData chartData = (ChartData) iqStorageController.getIQStorage(code).getFieldValueMap().get(field);
        if (chartData == null) {
            return null;
        }
        /**
         * Send chartData to TiFormatter When setTi the refreshKeySet is no use instead, it will use a target to tell
         * the TI all the date need to refresh ti
         */
        if (this.tiMap.get(code) != null && tiNames.size() > 0) {
            Set<String> tiList = tiMap.get(code).get(field);
            TiChandler.setTime(0);
            chartData.setDisTI(true);
            com.etnet.ti.TiChandler.TiHnaler(true, chartData, tiList);
        }
        chartTiData = chartData.copy();

        return chartTiData;
    }

    public String getField() {
        return null;
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }




}
