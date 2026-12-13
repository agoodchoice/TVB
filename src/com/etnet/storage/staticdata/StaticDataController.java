package com.etnet.storage.staticdata;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import com.etnet.storage.struct.newsstruct.IndustryCode;
import com.etnet.ui.ResManager;

/**
 * @classname : StaticDataController.java
 * @author : chris
 * @version :
 * @data : 2010-3-18
 */
public class StaticDataController {

    public final static String TRADING_TIME_TYPE_FOR_STOCK = "MDF";
    public final static String TRADING_TIME_TYPE_FOR_FUTURE = "PRS";
    public final static String TRADING_TIME_TYPE_FOR_INDEX = "HSIL";
    public final static String TRADING_TIME_TYPE_FOR_ASHARE_SH_INDEX = "CSI";
    public final static String TRADING_TIME_TYPE_FOR_ASHARE_SH_STOCK = "CIIS";
    public final static String TRADING_TIME_TYPE_FOR_ASHARE_SZ_INDEX = "SZSE";
    public final static String TRADING_TIME_TYPE_FOR_ASHARE_SZ_STOCK = "SSCC";
    public final static String DEFAULT_TRADING_TIME = "DEFAULT";
    public static Map<String, StockInfo> aShareStockInfo = null;

    private static StaticDataController staticDataController;

    private StaticDataController() {
    }

    public StaticDataController getInstance() {
        if (staticDataController == null) {
            staticDataController = new StaticDataController();
        }
        return staticDataController;
    }


    /** Get stock info map */
    public static Map<String, StockInfo> getStockInfoMap() {
        return DataLoadScreen.getStockInfoMap();
    }

    /** Get stock info map  for PY-sarch*/
    public static Map<String, StockInfo> getStockInfoMap_PY_Search() {
        return DataLoadScreen.getStockInfoMap_PY_Search();
    }

    
    /** Get aShare stock info map */
    public static Map<String, StockInfo> getAShareStockInfoMap() {
        if (aShareStockInfo == null) {
            aShareStockInfo = new HashMap<String, StockInfo>();
            aShareStockInfo.putAll(getSHShareStockInfoMap());
            aShareStockInfo.putAll(getSZShareStockInfoMap());
        }
        return aShareStockInfo;
    }

    /** Get SZShare stock info map */
    public static Map<String, StockInfo> getSZShareStockInfoMap() {
        return DataLoadScreen.getSZShareStockInfoMap();
    }

    /** Get SZShare stock info map */
    public static Map<String, StockInfo> getSHShareStockInfoMap() {
        return DataLoadScreen.getSHShareStockInfoMap();
    }

    /** Get data from warrant expiring */
    public static String[] getWarrExpiring() {
        return DataLoadScreen.getWarrExpiring();
    }

    /** Get data from cbbc expiring */
    public static String[] getCBBCExpiring() {
        return DataLoadScreen.getCBBCExpiring();
    }

    /** Get data from AHMAP 4 */
    public static String getAShareCode(String hCode) {
        return DataLoadScreen.getAShareCode(hCode);
    }

    public static String getHShareCode(String aCode) {
        return DataLoadScreen.getHShareCode(aCode);
    }

    // Edited By Kenneth, For DTDC v6.9
    public static String getDTDCCode(String mainCode) {
        return DataLoadScreen.getDTDCCode(mainCode);
    }

    // End Edited

    public static List<String> getAHShareCodes() {
        return DataLoadScreen.getAHShareCodes();
    }

    public static int getSZorSH(String aCode) {
        return DataLoadScreen.getSZorSH(aCode);
    }

    /** Get data from BROKERMAP 5 */
    /** Get filtered data from UNGBROKER */
    public static List<BrokerSrchStruct> getUngBrokerList(String condition) {
        List<BrokerSrchStruct> list = new ArrayList<BrokerSrchStruct>();
        list = DataLoadScreen.getUngBrokerList(condition);
        return list;
    }

    /** Get grouplist from GROBROKER */
    /** Get groupList */
    public static List<BrokerSrchStruct> getGroBrokerList(String condition) {
        return DataLoadScreen.getGroBrokerList(condition);
    }

    /**
     * Get BrokerName language = 0, English name = 1, Chinese name isGourp : if is groupBroker code
     */
    public static String getBrokerName(String brkCode, int language, boolean isGroup) {
        return DataLoadScreen.getBrokerName(brkCode, language, isGroup);
    }

    /** Get region by grouped broker code */
    public static String getGroupedRegion(String groupedCode) {
        return DataLoadScreen.getGroupedRegion(groupedCode);
    }

    /** Get broker list in a broker firm */
    public static List<String> getFirmList(String code) {
        return DataLoadScreen.getFirmList(code);
    }

    /** Get broker firm for one broker */
    public static String getFirmCode(String code) {
        return DataLoadScreen.getFirmCode(code);
    }

    /** Get data from RELATE_STOCKMAP 6 */
    /** Get related codes */
    public static String[] getRelatedCode(String code) {
        String[] relatedStock = DataLoadScreen.getRelatedCode(code);
        return relatedStock;
    }

    /** Get data from SPREADTABLE 7 */
    public static Double getSpreadPrice(String type, Double price, int spread) {
        return DataLoadScreen.getSpreadPrice(type, price, spread);
    }

    /** Get data from UNDERLINEMAP 8 */
    /**
     * Get the underlying for each stock. type: CALL, PUT, BULL, BEAR
     */
    public static List<String> getSpeUnderList() {
        return DataLoadScreen.getSpeUnderList();
    }

    /** Get secType */
    public static int getSecType(String secCode) {
        return DataLoadScreen.getSecType(secCode);
    }

    /** Get WarrantType */
    public static int getWarrantType(String code) {
        return DataLoadScreen.getWarrantType(code);
    }

    /** Get CBBCType */
    public static int getCBBCType(String code) {
        return DataLoadScreen.getCBBCType(code);
    }

    /** Get CBBC NR type */
    public static int getCBBCNRType(String code) {
        return DataLoadScreen.getCBBCNRType(code);
    }

    /** Get the underlying for each warr and cbbc */
    public static String getUnderlyingCode(String secCode) {
        return DataLoadScreen.getUnderlyingCode(secCode);
    }

    public static boolean isValidSecCode(String secCode) {
        return DataLoadScreen.isValidSecCode(secCode);
    }

    /** Get ADRList 9 */
    public static String[] getADRList() {
        return DataLoadScreen.getADRList();
    }

    public static boolean hasADR(String code) {
        return DataLoadScreen.hasADR(code);
    }

    /** Get secName */
    public static String getSecName(String code, int language) {
        if (DataLoadScreen.getSecName(code, language) == null
                || DataLoadScreen.getSecName(code, language).trim().equals("")) {
            return DataLoadScreen.getSecName(code, ResManager.ENG);
        }
        return DataLoadScreen.getSecName(code, language);
    }

    /** Get Industry info 11 */
    /** Get industry codes */
    public static List<String> getIndustryCodes() {
        return DataLoadScreen.getIndustryCodes();
    }

    public static List<IndustryCode> getIndustryCodeList() {
        return DataLoadScreen.getIndustryCodeList();
    }

    /** Get the Industry code for the stock */
    public static String getIndustryCode(String code) {
        return DataLoadScreen.getIndustryCode(code);
    }

    /** Get industry names */
    public static List<String> getIndustryNames(int language) {
        return DataLoadScreen.getIndustryNames(language);
    }

    /** Get industry name */
    public static String getIndustryName(String code, int language) {
        return DataLoadScreen.getIndustryName(code, language);
    }

    public static String[] getIndustryStockCodeList(String industryCode) {
        return DataLoadScreen.getIndustryStockCodeList(industryCode);
    }

    public static Long getBlockTrade() {
        return DataLoadScreen.getBlockTrade();
    }
    
    public static List<String> getFutureMonth(String future) {
        return DataLoadScreen.getFutureMonth(future);
    }

    /** Get deci for future and option from 13,15 */
    public static String getDeci(String indCode) {
        return DataLoadScreen.getDeci(indCode);
    }

    /** Get future underling 14 */
    public static String getFutureUnderlying(String index) {
        return DataLoadScreen.getFutureUnderlying(index);
    }

    /** Get option data from 15 */
    public static List<String> getOptionMonth(String option) {
        return DataLoadScreen.getOptionMonth(option);
    }

    /** Get future underling 16 */
    public static String getOptionUnderlying(String index) {
        return DataLoadScreen.getOptionUnderlying(index);
    }

    /** Get Trading time from 18 */
    public static TradingTimeInfo getTradingTime(String key) {
        return DataLoadScreen.getTradingTime(key);
    }

    public static String getStockDefCutoff() {
        return DataLoadScreen.getStockDefCutoff();
    }

    /** Get ETF info from 19 */
    public static boolean isETF(String code) {
        return DataLoadScreen.isETF(code);
    }

    /** Get Tips Name from 25 */
    public static String getTipsName(String code) {
        return DataLoadScreen.getTipsName(code);
    }

    /** Get the tradingday */
    public static Vector<String> getTradingDay() {

        return DataLoadScreen.getTradingDay();
    }

    public static String getToday_HK() {
        String today = null;

        Vector<String> tradeDay = getTradingDay();
        if (tradeDay != null && tradeDay.size() >= 6) {
            today = tradeDay.get(tradeDay.size() - 6);
        }

        return today;
    }

    public static String getT1_TMR() {
        String T1_TMR = null;
        String today = getToday_HK();
        java.util.Date date = null; 
        java.text.SimpleDateFormat format = new java.text.SimpleDateFormat("yyyyMMdd");
        if(today != null){
            try {
                date= format.parse(today);
                long oneDay =1000*60*60*24;
                T1_TMR = format.format(date.getTime() + oneDay);
            } catch (Exception e) {
                // TODO Auto-generated catch block
                T1_TMR = null;
                e.printStackTrace();
            } 
        }
        return T1_TMR;
    }
    
    /** Get SH TradingDay from 65 */
    public static String getToday_SH() {
        String today = null;

        Vector<String> tradeDay = DataLoadScreen.getTradingDay_SH();
        if (tradeDay != null && tradeDay.size() >= 6) {
            today = tradeDay.get(tradeDay.size() - 6);
        }
        return today;
    }

    /** Get SZ TradingDay from 75 */
    public static String getToday_SZ() {
        String today = null;

        Vector<String> tradeDay = DataLoadScreen.getTradingDay_SZ();
        if (tradeDay != null && tradeDay.size() >= 6) {
            today = tradeDay.get(tradeDay.size() - 6);
        }
        return today;
    }

    public static List<IndexBaseInfo> getCeiBarList() {
        // return DataLoadScreen.getCeiBarList();

        List<IndexBaseInfo> list = DataLoadScreen.getScreenList(DataLoadScreen.IndexBar4LocalIndex_ScreenList);
        // System.err.println("getCeiBarList= " + list);

        return DataLoadScreen.getScreenList(DataLoadScreen.IndexBar4LocalIndex_ScreenList);
    }

    public static List<IndexBaseInfo> getFhsiBarList() {
        // return DataLoadScreen.getFhsiBarList();

        List<IndexBaseInfo> list = DataLoadScreen.getScreenList(DataLoadScreen.IndexBar4Future_ScreenList);
        // System.err.println("getFhsiBarList.size= " + list.size());
        // System.err.println("getFhsiBarList= " + list);

        return DataLoadScreen.getScreenList(DataLoadScreen.IndexBar4Future_ScreenList);
    }
    public static List<IndexBaseInfo> getGlobalBarList() {
        return DataLoadScreen.getScreenList(DataLoadScreen.IndexBar4GlobalBarList_ScreenList);
    }

    public static Set<String> getIssueSet(int lang) {
        return DataLoadScreen.getIssueSet(lang);
    }

    /** Get the index info from 30 */
    public static List<IndexBaseInfo> getIndexInfoList() {
        return DataLoadScreen.getIndexInfoList();
    }

    /** Get IE info from 31 */
    public static IEInfoStruct getIEInfoStruct(String key) {
        return DataLoadScreen.getIEInfoStruct(key);
    }

    public static String getRiskFree() {
        return DataLoadScreen.getRiskFree();
    }

    // Edited By Kenneth, For AHFT v6.9
    public static String getAHFTCode(String indexCode) {
        return DataLoadScreen.getAHFTCode(indexCode);
    }

    public static boolean isAHFTIndex(String indexCode) {
        return DataLoadScreen.isAHFTIndex(indexCode);
    }

    public static String getAHFTKeyByValue(String indexCode) {
        return DataLoadScreen.getAHFTKeyByValue(indexCode);
    }

    /** 60 AShareCodeList */
    public static List<String> getSHShareCodeList() {
        return DataLoadScreen.getSHShareCodeList();
    }

    public static List<String> getSZShareCodeList() {
        return DataLoadScreen.getSZShareCodeList();
    }

    public static boolean isAShareCode(String code) {
        return DataLoadScreen.isSHShareCode(code) || DataLoadScreen.isSZShareCode(code);
    }

    public static boolean isSZShareCode(String code) {
        return DataLoadScreen.isSZShareCode(code);
    }

    public static boolean isSHShareCode(String code) {
        return DataLoadScreen.isSHShareCode(code);
    }

    public static List<StockInfo> getSHShareInfoList() {
        return DataLoadScreen.getSHShareInfoList();
    }

    public static List<StockInfo> getSZShareInfoList() {
        return DataLoadScreen.getSZShareInfoList();
    }

    /** 61 AShareState */
    /**
     */

    public static boolean isA_AShare(String code) {
        return DataLoadScreen.isA_AShare(code);
    }

    public static List<String> getSHShare_ConState_AList() {
        return DataLoadScreen.getSHShare_ConState_AList();
    }

    public static List<String> getSZShare_ConState_AList() {
        return DataLoadScreen.getSZShare_ConState_AList();
    }

    public static List<String> getSHShare_ConState_HList() {
        return DataLoadScreen.getSHShare_ConState_HList();
    }

    public static List<String> getSZShare_ConState_HList() {
        return DataLoadScreen.getSZShare_ConState_HList();
    }

    public static Boolean getSHShareConState(String code) {
        return DataLoadScreen.getSHShareConState(code);
    }

    public static Boolean getSZShareConState(String code) {
        return DataLoadScreen.getSZShareConState(code);
    }

    /** 63 AShareIndustry */
    /** Get industry codes */
    public static List<String> getSHShareIndustryCodes() {
        return DataLoadScreen.getSHShareIndustryCodes();
    }

    public static List<String> getSZShareIndustryCodes() {
        return DataLoadScreen.getSZShareIndustryCodes();
    }

    public static List<IndustryStruct> getSHShareIndustryInfoList() {
        return DataLoadScreen.getSHShareIndustryInfoList();
    }

    public static List<IndustryStruct> getSZShareIndustryInfoList() {
        return DataLoadScreen.getSZShareIndustryInfoList();
    }

    /** Get the Industry code for the stock */
    public static String getAShareIndustryCode(String code) {
        String industryCode = DataLoadScreen.getSHShareIndustryCode(code);
        if (industryCode == null) {
            industryCode = DataLoadScreen.getSZShareIndustryCode(code);
        }
        return industryCode;
    }

    /** Get industry names as a list */
    // public static List<String> getAShareIndustryNames(int language) {
    // return DataLoadScreen.getAShareIndustryNames(language);
    //
    // }
    /** Get industry name */
    public static String getAShareIndustryName(String code, int language) {
        String industryName = DataLoadScreen.getSHShareIndustryName(code, language);
        if (industryName == null) {
            industryName = DataLoadScreen.getSZShareIndustryName(code, language);
        }
        return industryName;
    }

    /** Get the codes for one industry */
    public static String[] getAShareIndustryStockCodeList(String industryCode) {
        String[] stockList = DataLoadScreen.getSHShareIndustryStockCodeList(industryCode);
        if (stockList == null) {
            stockList = DataLoadScreen.getSZShareIndustryStockCodeList(industryCode);
        }
        return stockList;
    }

    /** Get the AShare code number for industry */
    public static int getAShareNumForIndustry(String industryCode) {
        Integer num = DataLoadScreen.getSHShareNumForIndustry(industryCode);
        if (num == null) {
            num = DataLoadScreen.getSZShareNumForIndustry(industryCode);
        }
        return num == null ? 0 : num;
    }

    // End Edited

    public static boolean isAShareIndustryCode(String industryCode) {
        return DataLoadScreen.isSHShareIndustryCode(industryCode) || DataLoadScreen.isSZShareIndustryCode(industryCode);
    }

    public static boolean isSHShareIndustryCode(String industryCode) {
        return DataLoadScreen.isSHShareIndustryCode(industryCode);
    }

    public static boolean isSZShareIndustryCode(String industryCode) {
        return DataLoadScreen.isSZShareIndustryCode(industryCode);
    }
}
