package com.etnet.storage.structformatter.chartformatter;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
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
import java.util.TreeMap;

import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.commandcontroller.CommandController;
import com.etnet.network.http.HTTPConnectController.ReqTypeOfChart;
import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainStruct;
import com.etnet.storage.structformatter.FieldFormatter;
import com.etnet.storage.structformatter.chartformatter.grouping.GroupingController;
import com.etnet.ti.TiChandler;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.drawtools.ChartFileUtil;
import com.etnet.ui.chart.tvchart.TVDynamicTabController;

/**
 * @classname : M_ChartFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-4-6 2010-07-07 Rockyo, Added the function of Group the HS data for 5 minuter
 */
public class M_ChartFormatter extends FieldFormatter implements ChartFormatter {

    // public final static String TRADINGDAY = "20100515";

    public static String TRADINGDAY_HK = null;
    public static String TRADINGDAY_HK_T1_TMR = null;
    public static String TRADINGDAY_SH = null;
    public static String TRADINGDAY_SZ = null;
    public static String CUTOFF_T1 = "0600";
    // public static String TRADINGDAY_HK_T1_TMR

    // Vector<String> tradeDay = StaticDataController.getTradingDay();

    private Map<String, Map<String, Set<String>>> tiMap = Collections
            .synchronizedMap(new HashMap<String, Map<String, Set<String>>>());

    private static IQStorageController iqStorageController = null;

    private static M_ChartFormatter chartFormatter;
    private static SimpleDateFormat sfd4Minuter_GMT8 = ETChartUtil.getDateFormat_GMT8("yyyyMMddHHmm");
    private static SimpleDateFormat sfd4Minuter_GMT0 = ETChartUtil.getDateFormat_GMT0("yyyyMMddHHmmss");
    
    private static ArrayList<String> axis4FutureChart = null;
    private static ArrayList<String> axis4StockChart_HK = null;
    private static ArrayList<String> axis4StockChart_SH = null; // Added by Rocky for Shang-Hai Stock in IQ V7.4
    private static ArrayList<String> axis4StockChart_SZ = null; // Added by Rocky for Shenzhen Stock in IQ V7.6
    public static String logfile = TVDynamicTabController.TVB_SAVE_BASE_PATH + "M_ChartFormatter.log2";
    
    private M_ChartFormatter() {
    	String testchartlog = ResManager.getInstance().getSystemCfg("testchartlog");
    	if(testchartlog != null && testchartlog.length() > 0) {
    		logfile = TVDynamicTabController.TVB_SAVE_BASE_PATH + IQClient.USER + testchartlog;
    	}
    }

    public static M_ChartFormatter getInstance() {
        if (chartFormatter == null) {
            chartFormatter = new M_ChartFormatter();
        }

        getTradingDay();

        return chartFormatter;
    }

    public static void getTradingDay() {
        chartFormatter.TRADINGDAY_HK = StaticDataController.getToday_HK();
        chartFormatter.TRADINGDAY_HK_T1_TMR = StaticDataController.getT1_TMR();
        chartFormatter.TRADINGDAY_SH = StaticDataController.getToday_SH();
        chartFormatter.TRADINGDAY_SZ = StaticDataController.getToday_SZ();
    }

    /**
     * From SS 171.1|5500| |B|10:16|292#171.1|300| |B|10:16|293#
     */
    public synchronized Object formatString(String value) {

        // if (TRADINGDAY_HK == null || TRADINGDAY_SH == null) {
        // getTradingDay();
        // }
        //
        // String currentTradingDay = TRADINGDAY_HK;
        // if (GroupingController.is_SH_Code(this.code) || GroupingController.is_SZ_Code(this.code)) {
        // currentTradingDay = TRADINGDAY_SH;
        // }

        if (TRADINGDAY_HK == null || TRADINGDAY_HK_T1_TMR == null) {
            //TRADINGDAY_HK = StaticDataController.getToday_HK();
            getTradingDay();
            if(TRADINGDAY_HK_T1_TMR == null){
                TRADINGDAY_HK_T1_TMR = TRADINGDAY_HK; 
            }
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

        // System.err.println("TRADINGDAY_HK=" + TRADINGDAY_HK + "\t TRADINGDAY_SH=" + TRADINGDAY_SH
        // +"\t currentTradingDay=" + currentTradingDay);

        String valueString = (String) value;

        ChartData chartData = (ChartData) iqStorageController.getIQStorage(code).getFieldValueMap().get(field);

        // System.err.println("formatString(String), code=" + this.code +"\t fid=" + this.field +"\t datafid=" +
        // this.dataField +"\t value=" + valueString);
        if (chartData == null) {
            chartData = new ChartData();
            chartData.setStockStock(code);
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, chartData);
        }

        // System.err.println("____formatString(String)..... isHttpDataReady=" + chartData.isHttpDataReady()
        // +"\t isTcpDataReady=" + chartData.isTcpDataReady());

        if (value == null || valueString.trim().equals("")) {
            chartData.setTcpDataFlag();
            return null;
        }
        ChartMainMap chartMainMap = chartData.getMainMap();
        Set<String> refreshKeySet = chartData.getRefreshKeySet();
        String[] values = valueString.split("#");
        boolean needUpdate = false;
        String realTime4Max = "";
        String reTime = "";
        boolean bAddNew = false;

        for (int i = 0; i < values.length; i++) {
            boolean isNewLine = false;
            String data = values[i];
            String[] datas = data.split("\\|", 6);

            if (datas.length == 6) {
                String transType = null;
                if (datas[2] != null && !datas[2].equals("")) {
                    transType = datas[2];
                } else {
                    transType = " ";
                }

                if (transType.equals(" ") || transType.equals("U")) {
                    if (datas[4] != null && !datas[4].equals("")) {
                        ChartMainStruct chartMainStruct = new ChartMainStruct();
                        String dateString = datas[4];
                        // Add a function to handle group matter.
                        // handle Date
                        String[] dates = dateString.split(":");
                        // dateString = TimeFormat(dateString);
                        // TimeFormat(String time, String code , String fid)
                        dateString = dates[0] + dates[1];
                        String groupedTime = TimeFormat(dateString, this.code, this.field);
                        // String date = TRADINGDAY + dates[0] + dates[1];
                        if(groupedTime.compareToIgnoreCase(CUTOFF_T1) < 0) {
                            currentTradingDay = TRADINGDAY_HK_T1_TMR;
                        }
                        
                        String date = currentTradingDay + groupedTime;
                        if (reTime.equals(""))
                            reTime = date;
                        String realtime = currentTradingDay + dateString;// dates[0] + dates[1];
                        if (realtime.compareTo(realTime4Max) > 0) {
                            realTime4Max = realtime;
                        }


                        chartMainStruct.setDate(date);
                        refreshKeySet.add(date);

                        ChartMainStruct storageStruct = chartMainMap.getStruct(date);
                        if (storageStruct == null) {
                            storageStruct = new ChartMainStruct();
                            storageStruct.setNewLine(true);
                            storageStruct.setDate(date);
                            chartMainMap.addToMap(date, storageStruct);
                            isNewLine = true;
                            bAddNew = true;
                        }

                        String price = datas[0];

                        chartMainStruct.setPrice(price, this.code);

                        chartMainStruct.setNewLine(true);

                        // if ((datas[5] != null && !datas[5].equals(""))) {// For Stock and future //modified by Rocky
                        if (datas[5] != null && !datas[5].equals("") && !datas[5].equals("0")) {// For Stock and future
                            // //modified by Rocky
                            String transno = datas[5];

                            if (Long.valueOf(transno) > storageStruct.getTransno()) { // modified by Rocky
                                if (datas[1] != null && !datas[1].equals("")) {
                                    String volume = datas[1];
                                    Long oldVolume = storageStruct.getVolume();
                                    if (oldVolume != null && Long.valueOf(oldVolume) > 0) {
                                        volume = String.valueOf(Long.valueOf(volume) + Long.valueOf(oldVolume));
                                    }
                                    chartMainStruct.setVolume(Long.valueOf(volume));
                                    chartMainStruct.setTransno(Long.valueOf(transno));

                                }
                            }
                        } else { // For Index data
                            if (datas[1] != null && !datas[1].equals("")) {
                                String volume = datas[1];
                                Long oldVolume = storageStruct.getVolume();
                                if (oldVolume != null && Long.valueOf(oldVolume) > 0) {
                                    volume = String.valueOf(Long.valueOf(volume) + Long.valueOf(oldVolume));
                                }
                                chartMainStruct.setVolume(Long.valueOf(volume));
                            }
                        }
                        needUpdate = chartMainMap.updateMap(date, chartMainStruct);
                    }
                }
            }
        }
        ChartData chartTiData = null;

        if (realTime4Max.equals(""))
            realTime4Max = reTime;
        chartData.setRealtime4LastRecord(realTime4Max);

        // System.err.println("____ formatString(String)...maxDate=" + realTime4Max +"\t  Realtime4LastRecord= "+
        // chartData.getRealtime4LastRecord());

        if (needUpdate) {
            if (this.tiMap.get(code) != null) {
                Set<String> tiList = tiMap.get(code).get(field);
                if (tiList != null && tiList.size() > 0) {
                    // Date now = new Date();
                    // long lCurTime = now.getTime();
                    // if (lCurTime - TiChandler.getTime() < 5000 && bAddNew == false) {
                    // chartData.setDisTI(false);
                    // } else {
                    // chartData.setDisTI(true);
                    // TiChandler.setTime(lCurTime);
                    // com.etnet.ti.TiChandler.TiHnaler(false,chartData, tiList);
                    // }
                    chartData.setDisTI(true);
                    com.etnet.ti.TiChandler.TiHnaler(false, chartData, tiList);
                    // return null;
                }
            }
        }
        if (chartData != null) {
            chartData.setDisTI(true);
            chartData.setStockStock(code);
            chartData.setTcpDataFlag();
            chartTiData = chartData.copy();

        }
        // }
        // System.err.println("realTime4Max in BC  = " + realTime4Max);
        return chartTiData;
    }

    private static String TimeFormat(String time, String code, String fid) {

        int secType = GroupingController.getSecurityType(code);
        int chartType = GetChartType(fid);
        String result = GroupingController.groupMin(code, secType, chartType, time);

        // System.err.println("Group before= " + hour + ":" + min);
        // System.err.println("Group Result= " + result);

        return result;
    }

    // yyyyMMddHHmm
    private static String DateFormat4HS(String code, String date, String fid) {

        String result = null;// GroupingController.groupMin(0, 5, hour + min);

        if (date.length() == 12) {
            String day = date.substring(0, 8);
            String time = date.substring(8);

            String groupTime = TimeFormat(time, code, fid);
            result = day + groupTime;
        }
        // System.err.println("Group before= " + hour + ":" + min);
        // System.err.println("Group Result= " + result);

        return result;
    }

    private static int GetChartType(String fid) {
        int chartType = 5;
        String fid_Bit[] = fid.split("_");

        if (fid_Bit.length >= 2) {
            chartType = Integer.parseInt(fid_Bit[1]);
        }
        if ("I1".compareToIgnoreCase(fid) == 0) {
            chartType = 1;
        } else if ("I5".compareToIgnoreCase(fid) == 0 || "I5S1".compareToIgnoreCase(fid) == 0
                || "I5S2".compareToIgnoreCase(fid) == 0) {
            chartType = 5;
        } else if ("I15".compareToIgnoreCase(fid) == 0) {
            chartType = 15;
        } else if ("I30".compareToIgnoreCase(fid) == 0) {
            chartType = 30;
        } else if ("I60".compareToIgnoreCase(fid) == 0) {
            chartType = 60;
        }

        return chartType;
    }

    
     /** From HS */
    public synchronized Object formatList(List<String> value) {
    	
        boolean isForx = DataLoadScreen.isFOREX(this.code);
        if(isForx) {
        	return formatList_Forex(value);
        }

        
        List<String> chartList;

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

        chartList = (List<String>) value;
        ChartData chartData = (ChartData) iqStorageController.getIQStorage(code).getFieldValueMap().get(field);

        // System.err.println("From HS\t" + "code=" + code + "\tfield=" + field);

        if (chartData == null) {
            chartData = new ChartData();
            chartData.setStockStock(code);
            chartData.setHttpDataFlag(); // Added by Rocky in V7.41
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, chartData);
        }

        // System.err.println("~~~~~~~~formatList(List)..... isHttpDataReady=" + chartData.isHttpDataReady()
        // +"\t isTcpDataReady=" + chartData.isTcpDataReady());

        if (value == null)
            return null;
        ChartMainMap chartMainMap = chartData.getMainMap();
        Set<String> refreshKeysSet = chartData.getRefreshKeySet();
        // ChartMainMap queue = new ChartMainMap();

        // String realDate = null;
        String maxDate = null;

        for (int i = 0; i < chartList.size(); i++) {
            ChartMainStruct chartMainStruct = new ChartMainStruct();
            String valueString = chartList.get(i);
            String[] values = valueString.split(",");
            String dateString = values[0];
            Date date = new Date(Long.parseLong(dateString));
            // SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmm");
            String realDate = sfd4Minuter_GMT8.format(date);
            // Group the time from HS

            String groupedDate = realDate;
            // if (currentTradingDay != null && realDate.indexOf(currentTradingDay) == 0) {
            if (currentTradingDay != null && realDate.compareToIgnoreCase(currentTradingDay + CUTOFF_T1) > 0) {
                groupedDate = DateFormat4HS(this.code, realDate, this.field);
            }

            if (maxDate == null || realDate.compareTo(maxDate) > 0) {
                maxDate = realDate;
            }

            // if (currentTradingDay != null && realDate.indexOf(currentTradingDay) == 0) {
            // System.err.println("~~~~~~~~M_ formatList(List)....  groupedDate=" + groupedDate +"\t realDate=" +
            // realDate
            // +"\t rowDate=" + dateString +"\t maxDate=" + maxDate);
            // }
            // System.err.println("~~~~~~~~formatList(List), code=" + this.code + "\t fid=" + this.field + "\t datafid="
            // + this.dataField + "\t value=" + valueString);

            refreshKeysSet.add(groupedDate);
            chartMainStruct.setDate(groupedDate);

            String open = values[1];
            chartMainStruct.setOpen(open, this.code);
            String high = values[2];
            chartMainStruct.setHigh(high, this.code);
            String low = values[3];
            chartMainStruct.setLow(low, this.code);
            String close = values[4];
            chartMainStruct.setClose(close, this.code);

            String volume = "0";
            if(values.length > 5) {
            	volume = values[5];
            }
            chartMainStruct.setVolume(Long.valueOf(volume));

            chartMainStruct.setNewLine(true);
            chartMainStruct.setUpdateFromHS(true); // Added by Rocky
            chartMainMap.updateMap(groupedDate, chartMainStruct);
        }

        /** Send chartData to TiFormatter */
        ChartData chartTiData = null;
        String realtime4LastRecord = chartData.getRealtime4LastRecord();
        if (maxDate != null && realtime4LastRecord.length() == 0) {
            chartData.setRealtime4LastRecord(maxDate);
        }

        // System.err.println("~~~~~~~~M_ formatList(List)....~~~~~~~~maxDate=" + maxDate +"\t  Realtime4LastRecord= "+
        // chartData.getRealtime4LastRecord());

        if (this.tiMap.get(code) != null) {
            Set<String> tiList = tiMap.get(code).get(field);
            if (tiList != null && tiList.size() > 0) {
                chartData.setDisTI(true);
                com.etnet.ti.TiChandler.TiHnaler(true, chartData, tiList);
                // System.err.println("have get ti list.");
            }
        }
        if (chartData != null) {
            chartData.setStockStock(code);
            chartData.setHttpDataFlag(); // Added by Rocky in V7.41
            chartTiData = chartData.copy();
        }
        // }
        // System.err.println("realTime4Max in BC  = " + realTime4Max);
        // System.err.println("~~~~~~~~formatList()..." + chartTiData);
        return chartTiData;
        // System.err.println("Max date  = " + maxDate);
    }

    public synchronized Object formatList_Forex(List<String> value) {
    	boolean isForx = true;
    	
        List<String> chartList;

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

        chartList = (List<String>) value;
        ChartData chartData = (ChartData) iqStorageController.getIQStorage(code).getFieldValueMap().get(field);


		
        if (chartData == null || isForx) {
            chartData = new ChartData();
            chartData.setStockStock(code);
            chartData.setHttpDataFlag(); // Added by Rocky in V7.41
            chartData.setRealtime4LastRecord("");
            chartData.realtime4LastRecord_long = 0;
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, chartData);
            

        }


        if (value == null)
            return null;
        ChartMainMap chartMainMap = chartData.getMainMap();
        Set<String> refreshKeysSet = chartData.getRefreshKeySet();
        // ChartMainMap queue = new ChartMainMap();

        // String realDate = null;
        String maxDate = null;
        

        String dateString_Last = ""; 
        long maxDate_long = 0;
        
    	TimeZone tz = ETChartUtil.getTimeZone(this.code);


        for (int i = 0; i < chartList.size(); i++) {
            ChartMainStruct chartMainStruct = new ChartMainStruct();
            String valueString = chartList.get(i);
            String[] values = valueString.split(",");
            String dateString = values[0];

            dateString_Last = dateString;
            
            
            long HHmmss_width = 24 * 60 * 60 * 1000;
            
            int minuteType = GetChartType(this.field);
            long oneMinute_width = 60 * 1000;
            long minute_width = minuteType * oneMinute_width;
            
            long date_long = Long.parseLong(dateString);
            
            long date_long_new = date_long;
            if(date_long % minute_width != 0) {		
            	date_long_new = date_long - date_long % minute_width + minute_width;
            }
            
            Date date = new Date(date_long);
            Date date_new = new Date(date_long_new);
            
            
            String realDate = sfd4Minuter_GMT8.format(date);
            String groupedDate = sfd4Minuter_GMT8.format(date_long_new);
            
            SimpleDateFormat format_print = new SimpleDateFormat("yyyyMMdd HH:mm:ss");
            format_print.setTimeZone(tz);
            
            // Group the time from HS

            if (maxDate == null || realDate.compareTo(maxDate) > 0) {
                maxDate = realDate;
            }
            
            if(date_long > maxDate_long) {
            	maxDate_long = date_long;
            }
            
            // if (currentTradingDay != null && realDate.indexOf(currentTradingDay) == 0) {
            // System.err.println("~~~~~~~~M_ formatList(List)....  groupedDate=" + groupedDate +"\t realDate=" +
            // realDate
            // +"\t rowDate=" + dateString +"\t maxDate=" + maxDate);
            // }
            // System.err.println("~~~~~~~~formatList(List), code=" + this.code + "\t fid=" + this.field + "\t datafid="
            // + this.dataField + "\t value=" + valueString);

            refreshKeysSet.add(groupedDate);
            chartMainStruct.setDate(groupedDate);
            chartMainStruct.setDate_long(date_long_new);
            
            String open = values[1];
            chartMainStruct.setOpen(open, this.code);
            String high = values[2];
            chartMainStruct.setHigh(high, this.code);
            String low = values[3];
            chartMainStruct.setLow(low, this.code);
            String close = values[4];
            chartMainStruct.setClose(close, this.code);

            String volume = "1";
            if(values.length > 5) {
            	volume = values[5];
            }
            chartMainStruct.setVolume(Long.valueOf(volume));

            chartData.setVol_1_mock(true);
            chartMainStruct.setNewLine(true);
            chartMainStruct.setUpdateFromHS(true); // Added by Rocky
            chartMainMap.updateMap(groupedDate, chartMainStruct);
            
            if(isForx) {
            	String realDate_print = sfd4Minuter_GMT0.format(date);
            	String realDate_tz = format_print.format(date);
            	String groupedDate_tz = format_print.format(date_new);
//                if (i < 4) {
//            	    System.err.println(realDate_print + "(GMT-0) --> " + realDate_tz + "( " +  tz.getID() + ") --> " + groupedDate_tz +" (Group)");
//				} else if (i < 30) {
//					System.err.print(".");
//				}
            	if(Parameters.isTestForxPrevLastPrice) {
	            	if(i==0) {
	            		String logSting = "forx.code=" + this.code + ", close=" + close + ", " + realDate_print + "(GMT-0) --> " + realDate_tz + "( " +  tz.getID() + ") --> " + groupedDate_tz +" (Group)" 
	            				+", fid=" + this.field;
	            		ChartFileUtil.saveStringLog(logfile, logSting, true);
	            		//System.err.println(logSting);

	            		String logSting2 = "............................................................................";
	            		ChartFileUtil.saveStringLog(logfile, logSting2, true);
	            		// System.err.println(logSting2);

	            		
	            	}
            	}
            }
        }
        


        
        /** Send chartData to TiFormatter */
        ChartData chartTiData = null;
        String realtime4LastRecord = chartData.getRealtime4LastRecord();
        if (maxDate != null && realtime4LastRecord.length() == 0) {
            chartData.setRealtime4LastRecord(maxDate);
        }
        
        chartData.realtime4LastRecord_long  = maxDate_long;
        // System.err.println("~~~~~~~~M_ formatList(List)....~~~~~~~~maxDate=" + maxDate +"\t  Realtime4LastRecord= "+
        // chartData.getRealtime4LastRecord());

        if (this.tiMap.get(code) != null) {
            Set<String> tiList = tiMap.get(code).get(field);
            if (tiList != null && tiList.size() > 0) {
                chartData.setDisTI(true);
                com.etnet.ti.TiChandler.TiHnaler(true, chartData, tiList);
                // System.err.println("have get ti list.");
            }
        }
        if (chartData != null) {
            chartData.setStockStock(code);
            chartData.setHttpDataFlag(); // Added by Rocky in V7.41
            chartTiData = chartData.copy();
        }
        
        // System.err.println("--chartTiData.getRealtime4LastRecord()=" + chartTiData.getRealtime4LastRecord());

        return chartTiData;
        // System.err.println("Max date  = " + maxDate);
    	
    }
    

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
        /** Send chartData to TiFormatter */

        ChartData chartData = (ChartData) iqStorageController.getIQStorage(code).getFieldValueMap().get(field);
        if (chartData == null) {
            return null;
        }
        if (this.tiMap.get(code) != null && tiNames.size() > 0) {
            Set<String> tiList = tiMap.get(code).get(field);
            TiChandler.setTime(0);
            chartData.setDisTI(true);
            com.etnet.ti.TiChandler.TiHnaler(true, chartData, tiList);
        }
        chartTiData = chartData.copy();

        return chartTiData;
    }

    public static void setIQStorageController(IQStorageController iqStorageController) {
        iqStorageController = iqStorageController;
    }

    public static IQStorageController getIQStorageController() {
        return iqStorageController;
    }

    public String getField() {
        return null;
    }

    // This class is dedicated for 5min Chart of Future Screen
    public static class FurtureChart5Min {
        Double price4Index;
        Double price4Future;
        Double premium;
        String futureCode;

        public Double getPrice4Index() {
            return price4Index;
        }

        public void setPrice4Index(Double price4Index) {
            this.price4Index = price4Index;
        }

        public Double getPrice4Future() {
            return price4Future;
        }

        public void setPrice4Future(Double price4Future) {
            this.price4Future = price4Future;
        }

        public Double getPremium() {
            return premium;
        }

        public void setPremium(Double premium) {
            this.premium = premium;
        }

        public String toString() {

            return "price4Index= " + price4Index + "\tprice4Future= " + price4Future + "\tpremium= " + premium;
        }
    }

    /**
     * this method only use by MQ 5-min future chart after the the 7.9 version
     * 
     * @return
     */
    public synchronized static ArrayList<String> getAxis4FutureChart() {
        if (M_ChartFormatter.axis4FutureChart != null) {
            return M_ChartFormatter.axis4FutureChart;
        }
        if (chartFormatter.TRADINGDAY_HK == null) {
            getTradingDay();
        }
        if (chartFormatter.TRADINGDAY_HK == null) {
            return null;
        }
        ArrayList<String> axis4FutureChart = new ArrayList<String>(60);
        SimpleDateFormat sfd4Temp = ETChartUtil.getDateFormat_GMT8("yyyyMMdd");
        Date date = new Date();
        try {
            date = sfd4Temp.parse(chartFormatter.TRADINGDAY_HK);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        GregorianCalendar time = new GregorianCalendar();
        time.setTimeZone(IQClient.timeZone_GMT8);
        time.setTime(date);
        time.setTimeZone(IQClient.timeZone_GMT8);

        // set the AM start time 9:15
        time.set(GregorianCalendar.HOUR_OF_DAY, 9);
        time.set(GregorianCalendar.MINUTE, 15);
        time.set(GregorianCalendar.MILLISECOND, 0);
        time.setTimeZone(IQClient.timeZone_GMT8);

        GregorianCalendar startTime = new GregorianCalendar();
        startTime.setTimeZone(IQClient.timeZone_GMT8);

        startTime.setTimeInMillis(time.getTimeInMillis());
        startTime.setTimeZone(IQClient.timeZone_GMT8);
        GregorianCalendar endTime = new GregorianCalendar();
        endTime.setTimeZone(IQClient.timeZone_GMT8);
        endTime.setTimeInMillis(time.getTimeInMillis());

        // set the AM end time 12:05
        endTime.set(GregorianCalendar.HOUR_OF_DAY, 12);
        endTime.set(GregorianCalendar.MINUTE, 5);
        endTime.setTimeZone(IQClient.timeZone_GMT8);

        // Fill in the time axis from then start time to the end time
        startTime.setTimeZone(IQClient.timeZone_GMT8);
        endTime.setTimeZone(IQClient.timeZone_GMT8);
        while (startTime.getTimeInMillis() <= endTime.getTimeInMillis()) {
            String timeString = sfd4Minuter_GMT8.format(startTime.getTime());
            axis4FutureChart.add(timeString);
            startTime.add(GregorianCalendar.MINUTE, 5);
            startTime.setTimeZone(IQClient.timeZone_GMT8);
            endTime.setTimeZone(IQClient.timeZone_GMT8);
        }

        // set the PM start time 1:05
        startTime.set(GregorianCalendar.HOUR_OF_DAY, 13);
        startTime.set(GregorianCalendar.MINUTE, 5);

        // set the PM end time 4:30
        endTime.set(GregorianCalendar.HOUR_OF_DAY, 16);
        endTime.set(GregorianCalendar.MINUTE, 30);

        // Fill in the time axis
        startTime.setTimeZone(IQClient.timeZone_GMT8);
        endTime.setTimeZone(IQClient.timeZone_GMT8);
        while (startTime.getTimeInMillis() <= endTime.getTimeInMillis()) {
            String timeString = sfd4Minuter_GMT8.format(startTime.getTime());
            axis4FutureChart.add(timeString);
            startTime.add(GregorianCalendar.MINUTE, 5);

            startTime.setTimeZone(IQClient.timeZone_GMT8);
            endTime.setTimeZone(IQClient.timeZone_GMT8);
        }
        M_ChartFormatter.axis4FutureChart = axis4FutureChart;
        return axis4FutureChart;
    }

    public static Map<String, FurtureChart5Min> getFurtureChart5Min(String indexCode, String futureCode) {

        // System.err.println("indexCode=" + indexCode + "\tfutureCode=" + futureCode);

        Map<String, FurtureChart5Min> tiMap = Collections.synchronizedMap(new TreeMap<String, FurtureChart5Min>());
        // Step 1: incorporate the time axis. From 9:30-- 12:30 and 2:30 -- 4:15

        // Step 2: get date from the storage.
        String fid = "I5S1";

        ReqTypeOfChart chartType4Index = CommandController.getChartType(indexCode);
        ReqTypeOfChart chartType4Future = CommandController.getChartType(futureCode);

        String dataField4Index = CommandController.convertToNewChartField(fid, chartType4Index);
        String dataField4Future = CommandController.convertToNewChartField(fid, chartType4Future);

        if (M_ChartFormatter.axis4FutureChart == null) {
            M_ChartFormatter.axis4FutureChart = getAxis4FutureChart();
        }

        // int size = M_ChartFormatter.axis4FutureChart.size();
        for (int i = 0; i < M_ChartFormatter.axis4FutureChart.size(); i++) {
            tiMap.put(M_ChartFormatter.axis4FutureChart.get(i), null);
        }

        ChartData chartData4Index = (ChartData) iqStorageController.getData(indexCode, dataField4Index);
        ChartData chartData4Furture = (ChartData) iqStorageController.getData(futureCode, dataField4Future);

        // Step3: calculate
        Set tiSet = tiMap.keySet();
        Iterator it = tiSet.iterator();

        // System.err.println("chartData4Index size=" + chartData4Index.getMainMap().getMap().size());
        // System.err.println("chartData4Furture size=" + chartData4Furture.getMainMap().getMap().size());

        while (it.hasNext()) {
            String timeKey = (String) it.next();
            FurtureChart5Min value4Struct = tiMap.get(timeKey);

            Double price4Index = null;
            Double price4Future = null;
            Double premium = null;

            Double previousPrice4Index = null;
            Double previousPrice4Future = null;

            if (chartData4Index != null) {
                price4Index = chartData4Index.getClosePrice(timeKey);
                if (price4Index != null) {
                    previousPrice4Index = price4Index;
                } else {
                    price4Index = previousPrice4Index;
                }
            }

            if (chartData4Furture != null) {
                price4Future = chartData4Furture.getClosePrice(timeKey);
                if (price4Future != null) {
                    previousPrice4Future = price4Future;
                } else {
                    price4Future = previousPrice4Future;
                }
            }

            if (price4Index != null && price4Future != null) {
                premium = price4Future.doubleValue() - price4Index.doubleValue();
            }

            if ((price4Index != null || price4Future != null) && value4Struct == null) {
                value4Struct = new FurtureChart5Min();
            }

            // if (price4Index != null || price4Future != null) {
            // System.err.println("Beofre  price4Index= " + price4Index + "\tprice4Future= " + price4Future
            // + "\tpremium= " + premium);
            // }
            // System.err.println("Beofre  price4Index= " + price4Index + "\tprice4Future= " + price4Future +
            // "\tpremium= " + premium);

            if (value4Struct != null) {
                value4Struct.setPrice4Index(price4Index);
                value4Struct.setPrice4Future(price4Future);
                value4Struct.setPremium(premium);
                tiMap.put(timeKey, value4Struct);

                // System.err.println(value4Struct);
            }
        }

        // System.err.println("Over");
        return tiMap;
    }
}
