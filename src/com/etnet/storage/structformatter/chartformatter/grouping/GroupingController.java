package com.etnet.storage.structformatter.chartformatter.grouping;

import java.text.SimpleDateFormat;
import java.util.GregorianCalendar;
import java.util.List;

import com.etnet.client.IQClient;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.staticdata.TradingTimeInfo;
import com.etnet.ui.chart.ETChartUtil;

/**
 * @classname : GroupingController.java
 * @author : chris
 * @version :
 * @data : 2010-4-12
 */
public class GroupingController {

    public final static int STOCK = 0;
    public final static int FUTURE = 1;
    public final static int INDEX = 2;
    public final static int STOCK_SH = 10;
    public final static int INDEX_SH = 11;

    public final static int STOCK_SZ = 20;
    public final static int INDEX_SZ = 21;
    public final static int FOREX = 22;
    

    public final static String STOCK_SH_FLAG = "SH.";
    public final static String STOCK_SZ_FLAG = "SZ.";
    // public final static String STOCK_SH_Prefix = "SH.";
    public final static String INDEX_SH_FLAG = StaticDataController.TRADING_TIME_TYPE_FOR_ASHARE_SH_INDEX + ".";
    public final static String INDEX_SZ_FLAG = StaticDataController.TRADING_TIME_TYPE_FOR_ASHARE_SZ_INDEX + ".";
    public final static String FOREX_FLAG = "FOREX" + ".";
    // public static int MORNING_OPEN = 1000;
    // public static int MORNING_CLOSE = 1230;
    // public static int CUTOFF = 1400;
    // public static int AFTERNOON_OPEN = 1430;
    // public static int AFTERNOON_CLOSE = 1600;
    //
    // public static int MORNING_OPEN_F = 945;
    // public static int MORNING_CLOSE_F = 1230;
    // public static int CUTOFF_F = 1400;
    // public static int AFTERNOON_OPEN_F = 1430;
    // public static int AFTERNOON_CLOSE_F = 1615;
    private static GroupingController groupingController;

    private GroupingController() {

    }

    public static GroupingController getInstance() {
        if (groupingController == null)
            groupingController = new GroupingController();
        return groupingController;
    }

    /**
     * @param : secType : The type can be securities, index, future type The chart type, can be 1,3,5,60 : Rocky to
     *        invoke this funciton. Modify: 10/09/2014 by David
     */
    public static String groupMin(String code, int secType, int chartType, String time) {
        String tradingKey = "";
        switch (secType) {
        case STOCK_SZ:
            String codes_Stock_SZ[] = code.split("\\.");
            if (codes_Stock_SZ.length == 2) {
                tradingKey = StaticDataController.TRADING_TIME_TYPE_FOR_ASHARE_SZ_STOCK + "." + codes_Stock_SZ[1];
            }
            break; // my sql is not ready now. so I comment this line. Warnning........
        case STOCK_SH:
            String codes_Stock_SH[] = code.split("\\.");
            if (codes_Stock_SH.length == 2) {
                tradingKey = StaticDataController.TRADING_TIME_TYPE_FOR_ASHARE_SH_STOCK + "." + codes_Stock_SH[1];
            }
            break;
        case INDEX_SZ:
            String codes_Index_SZ[] = code.split("\\.");
            if (codes_Index_SZ.length == 2) {
                tradingKey = INDEX_SZ_FLAG + codes_Index_SZ[1];
            }
            break;

        case INDEX_SH:
            String codes_Index_SH[] = code.split("\\.");
            if (codes_Index_SH.length == 2) {
                tradingKey = INDEX_SH_FLAG + codes_Index_SH[1];
            }
            break;
        case STOCK:
            tradingKey = StaticDataController.TRADING_TIME_TYPE_FOR_STOCK + "." + code;
            break;
        case FUTURE:
            tradingKey = StaticDataController.TRADING_TIME_TYPE_FOR_FUTURE + "." + code;
            break;
        case INDEX:
            tradingKey = StaticDataController.TRADING_TIME_TYPE_FOR_INDEX + "." + code;
            break;
        }

        if (!tradingKey.equals("")) {
            return baseMinGroup(tradingKey, secType, chartType, time);// 1154 --> 1150
        } else {
            return time;
        }

    }

    private static String baseMinGroup(String key, int secType, int chartType, String timeString) {
        int groupingTime = 0;
        int time = Integer.valueOf(timeString);
        TradingTimeInfo dateInfo = StaticDataController.getTradingTime(key);
        int N_MORNING_OPEN = dateInfo.getAmOpen() == null ? -1 : Integer.parseInt(dateInfo.getAmOpen());
        int N_MORNING_CLOSE = dateInfo.getAmClose() == null ? -1 : Integer.parseInt(dateInfo.getAmClose());
        int N_CUTOFF = dateInfo.getCutOff() == null ? -1 : Integer.parseInt(dateInfo.getCutOff());
        int N_AFTERNOON_OPEN = dateInfo.getPmOpen() == null ? -1 : Integer.parseInt(dateInfo.getPmOpen());
        int N_AFTERNOON_CLOSE = dateInfo.getPmClose() == null ? -1 : Integer.parseInt(dateInfo.getPmClose());
        
        // System.out.println("N_MORNING_OPEN="+N_MORNING_OPEN+" N_MORNING_CLOSE="+N_MORNING_CLOSE
        // + "N_CUTOFF" + N_CUTOFF + "N_AFTERNOON_OPEN" + N_AFTERNOON_OPEN
        // + "N_AFTERNOON_CLOSE" + N_AFTERNOON_CLOSE);
        
        if (N_MORNING_OPEN > 0 && time < N_MORNING_OPEN) {
            if (secType == FUTURE) {
                groupingTime = group4BeforeMorningOpen_F(N_MORNING_OPEN, chartType);// Modified by Rocky for T+1 group.
            } else {
                groupingTime = specialTimeGroup(chartType, N_MORNING_OPEN, false);
            }
        } else if (N_MORNING_CLOSE > 0 && N_CUTOFF > 0 && time >= N_MORNING_CLOSE && time < N_CUTOFF) {
            groupingTime = specialTimeGroup(chartType, N_MORNING_CLOSE, true);
        } else if (N_CUTOFF > 0 && N_AFTERNOON_OPEN > 0 && time >= N_CUTOFF && time < N_AFTERNOON_OPEN) {
            groupingTime = specialTimeGroup(chartType, N_AFTERNOON_OPEN, false);
        } else if (N_AFTERNOON_CLOSE > 0 && time >= N_AFTERNOON_CLOSE) {
            groupingTime = afterCloseTimeGroup(chartType, N_AFTERNOON_CLOSE);
        } else {
            groupingTime = normalTradingTimeGroup(chartType, time);
        }
        groupingTime = checkGroupTime(groupingTime, N_AFTERNOON_CLOSE);
        // System.out.println("Time=" + time + " groupingTime=" + formatGroupTime(groupingTime));
        return formatGroupTime(groupingTime);
    }

    private static String formatGroupTime(int groupingTime) {
        String rsTime = String.valueOf(groupingTime);
        //if(rsTime.length() < 4)
        while (rsTime.length() < 4) //This line is changed by Rocky 
            rsTime = "0" + rsTime;
        return rsTime;
    }

    private static int checkGroupTime(int groupingTime, int N_AFTERNOON_CLOSE) {
        if (groupingTime % 100 >= 60) {
            groupingTime = ((groupingTime / 100) + 1) * 100;
        }
        if (N_AFTERNOON_CLOSE > 0 && groupingTime > N_AFTERNOON_CLOSE)
            groupingTime = N_AFTERNOON_CLOSE;
        return groupingTime;
    }

    private static int normalTradingTimeGroup(int chartType, int time) {
        int ihr = time / 100;
        int imin = time % 100;
        int tem = imin / chartType + 1;
        // below line is changed by Rocky. no charnge any more. 
        // int tem = imin / chartType + (imin % chartType ==0 ? 0:1);
        switch (chartType) {
        case 1: // 1 minute chart
            return time;
        default:
            imin = (int) (tem * chartType);
            if (imin >= 60) {
                ihr++;
                imin = 0;
            }
            return ihr * 100 + imin;
        }
    }

    private static int afterCloseTimeGroup(int chartType, int time) {
        switch (chartType) {
        case 1: // 1 minute chart
            return FormatDate(time);
        default:
            return time;
        }
    }

    private static int specialTimeGroup(int chartType, int time, boolean isForamtTime) {
        switch (chartType) {
        case 1: // 1 minute chart
            return time;
        default:
            if (isForamtTime) {
                time = FormatDate(time);
            }
            return groupTime(time, chartType);
        }
    }

    private static int groupTime(int time, int chartType) {
        int tempHour = time / 100;
        int tempMin = time % 100;
        int tem = tempMin / chartType + 1;
        int imin = (int) (tem * chartType);
        return tempHour * 100 + imin;
    }

    public static int FormatDate(int date) {
        int closeHr = date / 100;
        int closeMin = date % 100 - 1;
        if (closeMin < 0) {
            closeHr--;
            closeMin = 59;
        }
        return closeHr * 100 + closeMin;
    }

    // Added by Rocky for T and T+1 future gruop.
    public static int group4BeforeMorningOpen_F(int N_MORNING_OPEN, int chartType) {
        int groupingTime = 0;

        int open_hour = N_MORNING_OPEN / 100;
        int open_min = N_MORNING_OPEN % 100;

        if (chartType == 1) {// Handle the unusual case
            groupingTime = N_MORNING_OPEN;
            return groupingTime;
        }

        // Step 1: Normal case.
        int group_min = open_min + chartType;

        // Step 2: Adjust Hour Unit, if necessary
        int group_hour = open_hour + group_min / 60;
        // Step 2: Adjust Minuter Unit, if necessary
        group_min = group_min % 60;

        // step 3: adjust Unit position. let the group time at the correct Chart Type Unit position
        group_min = (group_min / chartType) * chartType;

        // Step 4: combine the Hour Unit and Minuter Unit
        groupingTime = group_hour * 100 + group_min;

        return groupingTime;
    }

    public static int getSecurityType(String code) {
    	int secType = GroupingController.STOCK;
    	
        if (DataLoadScreen.isFOREX(code)) {// FOREX currency
            secType = GroupingController.FOREX;
        } else {
	        int nPos = code.indexOf('.');
	        if (nPos >= 0) {
	            String iCode = code.substring(0, nPos);
	            String month = code.substring(nPos + 1);
	            secType = GroupingController.INDEX;
	            if (code.startsWith(GroupingController.INDEX_SZ_FLAG)) {// SZ Index
	                secType = GroupingController.INDEX_SZ;
	            } else if (code.startsWith(GroupingController.STOCK_SZ_FLAG)) {// SZ Stock
	                secType = GroupingController.STOCK_SZ;
	            } else if (code.startsWith(GroupingController.STOCK_SH_FLAG)) {// SH Stock
	                secType = GroupingController.STOCK_SH;
	            } else if (code.startsWith(GroupingController.INDEX_SH_FLAG)) {// SH Index
	                secType = GroupingController.INDEX_SH;
	            } else {
	                List<String> iList = DataLoadScreen.getFutureMonth(iCode);
	                if (iList != null && iList.contains(month)) {
	                    secType = GroupingController.FUTURE;
	                }
	            }
	        }
		}
		
        return secType;
    }

    public static boolean is_HK_Code(String code) {
        int secType = getSecurityType(code);
        return secType == GroupingController.STOCK;
    }

    public static boolean is_SH_Code(String code) {
        int secType = getSecurityType(code);
        return secType == GroupingController.STOCK_SH;
    }

    public static boolean is_SZ_Code(String code) {
        int secType = getSecurityType(code);
        return secType == GroupingController.STOCK_SZ;
    }

    public static boolean is_SH_Index(String code) {
        int secType = getSecurityType(code);
        return secType == GroupingController.INDEX_SH;
    }

    public static boolean is_SZ_Index(String code) {
        int secType = getSecurityType(code);
        return secType == GroupingController.INDEX_SZ;
    }

    // Added by Rocky to test chart group
    public static void TestGroupTiming() {

        String[] codes = { "1398", "HS1.201409", "HSI.201409", "HSI", "SH.601398", "CSI.000001", "SZ.000001" };
        int[] ChartTypeArray = { 1, 5, 15, 30, 60 };

        // String[] codes = {"1398" };
        // int[] ChartTypeArray = { 1, 5, 15, 30, 60 };

        System.err.println("Code,ChartType,StartTime,EndTime, GroupingTime");

        for (int i = 0; i < codes.length; i++) {

            int secType = GroupingController.getSecurityType(codes[i]);

            for (int j = 0; j < ChartTypeArray.length; j++) {
                int chartType = ChartTypeArray[j]; // 5 minuters
                String result_pre = null;
                String timeString_pre = null;
                String timeString_pre2 = null;

                SimpleDateFormat sfd4Minuter = ETChartUtil.getDateFormat_GMT8("HHmm");// yyyyMMddHHmm

                GregorianCalendar startTime = new GregorianCalendar();
                startTime.setTimeZone(IQClient.timeZone_GMT8);
                startTime.setTimeInMillis(startTime.getTimeInMillis());

                GregorianCalendar endTime = new GregorianCalendar();
                endTime.setTimeZone(IQClient.timeZone_GMT8);
                endTime.setTimeInMillis(startTime.getTimeInMillis());

                startTime.set(GregorianCalendar.YEAR, 2014);
                startTime.set(GregorianCalendar.HOUR_OF_DAY, 0);
                startTime.set(GregorianCalendar.MINUTE, 1);
                startTime.set(GregorianCalendar.MILLISECOND, 0);

                endTime.set(GregorianCalendar.YEAR, 2014);
                endTime.set(GregorianCalendar.HOUR_OF_DAY, 23);
                endTime.set(GregorianCalendar.MINUTE, 59);
                endTime.set(GregorianCalendar.MILLISECOND, 59);

                while (startTime.getTimeInMillis() < endTime.getTimeInMillis()) {
                    String timeString = sfd4Minuter.format(startTime.getTime());
                    if (timeString_pre == null) {
                        timeString_pre = timeString;
                    }

                    startTime.add(GregorianCalendar.MINUTE, 1);
                    startTime.setTimeZone(IQClient.timeZone_GMT8);
                    endTime.setTimeZone(IQClient.timeZone_GMT8);
                    String result = GroupingController.groupMin(codes[i], secType, chartType, timeString);

                    if (result_pre == null) {
                        result_pre = result;
                    }

                    // System.err.println("--imeString ="+timeString +"\t result=" + result +"\t result_pre="
                    // + result_pre +"\t timeString_pre=" + timeString_pre);

                    if (!result.equalsIgnoreCase(result_pre)
                            || startTime.getTimeInMillis() == endTime.getTimeInMillis()) {
                        String output = codes[i] + "," + chartType + "," + timeString_pre + "," + timeString_pre2 + ","
                                + result_pre;

                        System.err.println(output);

                        timeString_pre = timeString;
                        result_pre = result;
                    }

                    timeString_pre2 = timeString;

                }// End of Time duration loop

                String output = codes[i] + "," + chartType + "," + timeString_pre + "," + timeString_pre2 + ","
                        + result_pre;
                System.err.println(output);
            }// End of Chart ChartTypeArray loop
        }
    }

    // public static void main(String[] args) {
    // TestGroupTiming();
    // }

}
