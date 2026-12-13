package com.etnet.ui.util;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.IndexBaseInfo;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.structformatter.chartformatter.grouping.GroupingController;
import com.etnet.ui.ResManager;
import com.etnet.ui.futures.futuresquotation.bean.QuotationInfo;
import com.etnet.ui.mainwindowbar.indexbar.Componet.AHFTStatusScreen;
import com.etnet.ui.mainwindowbar.indexbar.bean.IndexInfo;
import com.etnet.ui.translog.Util;

public class FutureUtilities {
    private static ResManager rm = ResManager.getInstance();

    public static Double getDoubleValue(QuotationInfo info, String fid) {
        Object value_obj = null;
        Double value_double = null;

        value_obj = info.getValue(rm.getFieldID(fid));
        if (value_obj != null && value_obj instanceof Double) {
            value_double = (Double) value_obj;
        }

        return value_double;
    }

    public static String getStringValue(QuotationInfo info, String fid) {
        Object value_obj = null;
        String value_string = null;

        value_obj = info.getValue(rm.getFieldID(fid));
        if (value_obj != null && value_obj instanceof String) {
            value_string = (String) value_obj;
        }

        return value_string;
    }

    public static Double getDoubleValue(IndexInfo info, String fid) {
        Object value_obj = null;
        Double value_double = null;

        value_obj = info.getValue(fid);
        if (value_obj != null && value_obj instanceof Double) {
            value_double = (Double) value_obj;
        }

        return value_double;
    }

    // public static String getStringValue(IndexInfo info, String fid) {
    // Object value_obj = null;
    // String value_string = null;
    //
    // value_obj = info.getValue(rm.getFieldID(fid));
    // if (value_obj != null && value_obj instanceof String) {
    // value_string = (String) value_obj;
    // }
    //
    // return value_string;
    // }

    public static String calPrem4T(QuotationInfo info, QuotationInfo info_underlying) {
        boolean isT1Code = false;
        return calPrem(info, info_underlying, isT1Code);
    }

    public static String calPrem4T1(QuotationInfo info, QuotationInfo info_underlying) {
        boolean isT1Code = true;

        return calPrem(info, info_underlying, isT1Code);
    }

    // This cal furmula is added by Rocky, to calculate Premium. Two important conditions: isT1Code and isAhftStatus
    public static Double calPrem(Double futLast, Double futLast_underlying, Double prvCls_underlying, boolean bT1Code) {
        Double prem = null;
        Double futLast_underlying_final = futLast_underlying;

        // Step 1, Condition1 : if T1 Code and T market. prvCls_underlying is adopted.
        if (bT1Code) {
            if (!AHFTStatusScreen.isAhftStatus()) {
                futLast_underlying_final = prvCls_underlying;
            }
        }

        // Step 2: If futLast_underlying is not valid, prvCls_underlying is adopted before 9:15 AM.
        if (futLast_underlying == null) {
            futLast_underlying_final = prvCls_underlying;
        }

        // Step 3: common calculation formula: Premium = Future Last - Underlying Last
        if (futLast != null && futLast_underlying_final != null) {
            prem = futLast.doubleValue() - futLast_underlying_final.doubleValue();
        }

        return prem;
    }

    public static Double calPrem(IndexInfo futureIndexInfo, IndexInfo futureUnderlyingInfo) {
        String code = futureIndexInfo.getCode();

        // Double futLast_underlying2 = (Double) futureUnderlyingInfo.getValue(StaticConst.FIELDID_NOMINAL);
        // Double prvCls_underlying2 = (Double) futureUnderlyingInfo.getValue(StaticConst.FIELDID_CLOSE);
        // Double futLast2 = (Double) futureIndexInfo.getValue(StaticConst.FIELDID_NOMINAL);
        //
        Double futLast_underlying = getDoubleValue(futureUnderlyingInfo, StaticConst.FIELDID_NOMINAL);
        Double prvCls_underlying = getDoubleValue(futureUnderlyingInfo, StaticConst.FIELDID_CLOSE);
        Double futLast = getDoubleValue(futureIndexInfo, StaticConst.FIELDID_NOMINAL);
        //
        // System.err.println("==================");
        // System.err.println("futLast_underlying2=" + futLast_underlying2);
        // System.err.println("prvCls_underlying2=" + prvCls_underlying2);
        // System.err.println("futLast2=" + futLast2);
        // System.err.println("_______________________________________");
        // System.err.println("futLast_underlying=" + futLast_underlying);
        // System.err.println("prvCls_underlying1=" + prvCls_underlying);
        // System.err.println("futLast1=" + futLast);
        // System.err.println("==================");
        //        

        Double premium = null;

        boolean bT1Code = false;

        if (code != null && code.length() > 1) {
            bT1Code = isFutureT1Code(code);
        }

        if (futLast != null) {
            premium = calPrem(futLast, futLast_underlying, prvCls_underlying, bT1Code);
        }

        return premium;
    }

    public static boolean isFutureT1Code(String code) {
        if (code == null) {
            return false;
        }
        boolean bRet = false;
        String splitCodes[] = code.split("\\.");

        if (splitCodes.length >= 1) {
            String realCode = splitCodes[0];
            bRet = DataLoadScreen.isAHFTIndex(realCode);
        }

        return bRet;
    }

    public static List<String> getFutureMonth(String futureCode) {
        List<String> monthList = StaticDataController.getFutureMonth(futureCode);
        if (monthList != null) {
            Collections.sort(monthList);
        }
        return monthList;
    }

    public static String getFutureCode4CurrentMonth(String futureCode) {
        String futureCode4CurrentMonth = null;
        List<String> monthList = FutureUtilities.getFutureMonth(futureCode);
        if (monthList != null && monthList.size() > 1) {
            futureCode4CurrentMonth = futureCode + "." + monthList.get(0);
        }

        return futureCode4CurrentMonth;
    }

    public static String getFutureCode4NextMonth(String futureCode) {
        String futureCode4NextMonth = null;
        List<String> monthList = FutureUtilities.getFutureMonth(futureCode);
        if (monthList != null && monthList.size() > 2) {
            futureCode4NextMonth = futureCode + "." + monthList.get(1);
        }

        return futureCode4NextMonth;
    }

    public static void linktoChart(String futureCode) {
        String realcode = FutureUtilities.getFutureCode4CurrentMonth(futureCode);

        if (realcode != null) {
            Map<Object, Object> paramMap = IQController.getInstance().getParamMap(IQClient.CHART_ID);
            paramMap.put("TIME_INTERVAL", "I5S2");
            paramMap.put(StaticConst.SCREENPARAM_CODE, realcode);
            IQController.getInstance().userPressedMenuitem(IQClient.CHART_ID, paramMap);
        }
    }

    // Modified by Rocky.
    public static boolean isFutureIndexCode(String code) {

        int type = GroupingController.getSecurityType(code);

        return type == GroupingController.FUTURE;
    }

    public static boolean isNumeric(String str) {
        Pattern pattern = Pattern.compile("([0-9]|,)*[.]?[0-9]*");
        Matcher isNum = pattern.matcher(str);
        if (isNum.matches()) {
            return true;
        }
        return false;
    }

    public static boolean isFutureIndexCodeInChartScreenList(String futureIndexCode) {

        final String DEFAULT_MONTH_CHART_LINKAGE = "1";
        final String FUTURE_FLAG = "F";

        boolean bRet = false;

        if (futureIndexCode != null && futureIndexCode.trim().length() > 0) {
            String futureCode = FUTURE_FLAG + futureIndexCode + DEFAULT_MONTH_CHART_LINKAGE;
            List<IndexBaseInfo> list = DataLoadScreen.getIndexInfoList();
            if (list == null) {
                return bRet;
            }
            for (IndexBaseInfo info : list) {
                if (futureCode.equalsIgnoreCase(info.getCode())) {
                    bRet = true;
                    break;
                }
            }
        }

        return bRet;
    }

    public static String calPrem(QuotationInfo info, QuotationInfo info_underlying, boolean bT1Code) {
        Double futLast = getDoubleValue(info, "nominal");
        Double futLast_underlying = getDoubleValue(info_underlying, "nominal");
        Double prvCls_underlying = getDoubleValue(info_underlying, "close");

        String code = info.getCode();

        if (code != null && code.length() > 1) {
            bT1Code = isFutureT1Code(code);
        }

        String prem_str = "";
        Double prem = calPrem(futLast, futLast_underlying, prvCls_underlying, bT1Code);

        if (prem != null) {
            prem_str = com.etnet.ui.formatter.Util.formatSign(com.etnet.ui.formatter.Util.formatDecimal(prem, 2));
        }

        return prem_str;
    }

    public static boolean isShowLimitAlarm(String code) {
        // add by silva
        String AHFTCode = null;
        boolean bShow_t_chart = false;
        boolean bShow_t1_chart = false;
        if (Util.isAHFTIndex(code)) {
            AHFTCode = Util.getAHFTKeyByValue(code);
            bShow_t_chart = FutureUtilities.isFutureIndexCodeInChartScreenList(AHFTCode);
            bShow_t1_chart = FutureUtilities.isFutureIndexCodeInChartScreenList(code);
        } else {
            AHFTCode = Util.getAHFTCode(code);
            bShow_t_chart = FutureUtilities.isFutureIndexCodeInChartScreenList(code);
            bShow_t1_chart = FutureUtilities.isFutureIndexCodeInChartScreenList(AHFTCode);
        }

        return bShow_t_chart || bShow_t1_chart;
    }
}
