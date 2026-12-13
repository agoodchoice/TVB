package com.etnet.ui.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.IndexBaseInfo;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;

public class IndexFutureUtil {

    protected static Map<String, IndexFutStruct> fullName2IndexFutStruct = new HashMap<String, IndexFutStruct>();
    private static ArrayList<IndexFutStruct> indexFutStructList = new ArrayList<IndexFutStruct>();
    private static Map<String, IndexBaseInfo> displayCode2IndexBaseInfo = new HashMap<String, IndexBaseInfo>();
    private static Map<String, IndexFutStruct> displayCode2IndexFutStruct = new HashMap<String, IndexFutStruct>();
    private static Map<String, String> realCode2DisplayCode = new HashMap<String, String>();
    private static int currLanguage = ResManager.getLanguage();

    // private static Map<Integer, IndexFutStruct> codeSearchMap = new TreeMap<Integer, IndexFutStruct>();
    // private static ArrayList<IndexFutStruct> codeSearchList = new ArrayList<IndexFutStruct>();

    public static void initIndexFuture() {
        fullName2IndexFutStruct.clear();
        displayCode2IndexFutStruct.clear();
        realCode2DisplayCode.clear();
        displayCode2IndexBaseInfo.clear();
        indexFutStructList.clear();

        //List<IndexBaseInfo> underlyCodeList = StaticDataController.getIndexInfoList();
        List<IndexBaseInfo> underlyCodeList =   DataLoadScreen.getScreenList(DataLoadScreen.ChartCode_Name_TV3);
        List<String> monthList = StaticDataController.getFutureMonth("HSI");
        if (monthList != null) {
            Collections.sort(monthList);
        }
        if ((underlyCodeList != null) && (underlyCodeList.size() > 0)) {
            for (IndexBaseInfo indexBaseInfo : underlyCodeList) {
                // Step 1: process codeMap of chart
                IndexFutStruct istruct = new IndexFutStruct();
                IndexFutStruct codeSearchStruct = null;
                String code = indexBaseInfo.getCode();
                String key = indexBaseInfo.getPosition();
                String sscode = null;
                String hscode = null;

                sscode = code;
                hscode = indexBaseInfo.getDisplayCode();

                istruct.setSSCode(sscode);
                istruct.setHSCode(hscode);

                istruct.setengName(indexBaseInfo.getEnName());

                istruct.settcName(indexBaseInfo.getTcName());
                istruct.setchiName(indexBaseInfo.getScName());

                displayCode2IndexFutStruct.put(hscode, istruct);
                displayCode2IndexBaseInfo.put(hscode, indexBaseInfo);

                // Set Code Type
                SetCodeType(sscode, istruct, monthList);// Added by Rocky with a dedicated function to set Code type
                //
                codeSearchStruct = istruct.copy();
                indexFutStructList.add(codeSearchStruct);

                fullName2IndexFutStruct.put(indexBaseInfo.getFullName(), istruct);
                String realCode = getIndexFutRealCode(istruct);
                if (realCode != null && !realCode.equals("")) {
                    realCode2DisplayCode.put(realCode, indexBaseInfo.getDisplayCode());
                }
            }
        }
    }

    public static ArrayList<IndexFutStruct> getIndexFutStructList() {
        return indexFutStructList;
    }

    public static Integer getFutureDecimal(String realCode) {
        if (realCode == null) {
            return null;
        }
        int index = realCode.lastIndexOf(".");
        String tempCode = realCode;
        if (index > 0) {
            tempCode = realCode.substring(0, index);
        }
        String deci = StaticDataController.getDeci(tempCode);
        if (com.etnet.ui.formatter.Util.isInteger(deci)) {
            return Integer.parseInt(deci);
        }
        return null;
    }

    public static void SetCodeType(String sscode, IndexFutStruct istruct, List monthList) {
        String month = "";
        istruct.setType(2);
        if (!isIndexFuture(sscode)) {
            return;
        }

        istruct.setType(1);
        String tempcode = sscode;
        sscode = sscode.substring(1, 4);
        month = tempcode.substring(4);
        istruct.setSSCode(sscode);

        if (month.equals("2")) {
            istruct.setmonth(1);
            if (monthList != null) {
                istruct.setType(3);// future nextmonth
            }
        }

        boolean isAhftCode = DataLoadScreen.isAHFTIndex(sscode);
        istruct.setAhftCode(isAhftCode);
    }

    // Added by Rocky, to check if code is Future code(its type equal to 1 or 3) or Index code(its type equal to 2).
    public static boolean isIndexFuture(String sscode) {
        boolean bRet = false;
        int len = sscode.length();
        String inital = "";
        String end = "";

        if (len == 5) {
            inital = sscode.substring(0, 1);
            end = sscode.substring(4);
            if (inital.equalsIgnoreCase("F")) {
                if (end.equalsIgnoreCase("2") || end.equalsIgnoreCase("1"))
                    bRet = true;
            }
        }

        return bRet;
    }

    public static boolean containDisplayCodeOrRealCode(String displayCodeOrRealCode) {
        if (displayCodeOrRealCode == null) {
            return false;
        }
        return displayCode2IndexFutStruct.keySet().contains(displayCodeOrRealCode.toUpperCase())
                || realCode2DisplayCode.keySet().contains(displayCodeOrRealCode.toUpperCase());
    }

    public static IndexFutStruct displayCode2IndexFutStruct(String displayCode) {
        if (displayCode != null) {
            return displayCode2IndexFutStruct.get(displayCode.toUpperCase());
        }
        return null;
    }

    public static String realCode2DisplayCode(String readCode) {
        return realCode2DisplayCode.get(readCode);
    }

    public static String getIndexFutRealCode(IndexFutStruct istruct) {
        if (istruct == null)
            return "";
        String newcode = "";
        if (istruct.getType() == 2)// index
        {
            newcode = istruct.getSSCode();
        } else {
            String FutCode = istruct.getHSCode();
            if (FutCode.startsWith("F")) {
                FutCode = istruct.getSSCode();
            }
            List<String> monthList = StaticDataController.getFutureMonth(FutCode);
            if (monthList != null) {
                Collections.sort(monthList);
                newcode = FutCode + "." + monthList.get(istruct.getmonth());
            }
        }
        return newcode;
    }

    public static IndexBaseInfo displayCode2IndexBaseInfo(String displayCode) {
        return displayCode2IndexBaseInfo.get(displayCode);
    }

    public static IndexFutStruct fullName2FuStruct(String fullName) {
        if (ResManager.getLanguage() != currLanguage) {
            synchronized (IndexFutureUtil.class) {
                if (ResManager.getLanguage() != currLanguage) {
                    initIndexFuture();
                    currLanguage = ResManager.getLanguage();
                }
            }
        }
        // initIndexFuture();
        return fullName2IndexFutStruct.get(fullName);
    }
}
