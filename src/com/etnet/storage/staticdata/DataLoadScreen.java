package com.etnet.storage.staticdata;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.commandcontroller.CommandController;
import com.etnet.network.Sender;
import com.etnet.network.tcp.TCPConnectController;
import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.FieldInfoList;
import com.etnet.storage.struct.fieldstruct.FieldInfoStruct;
import com.etnet.storage.struct.newsstruct.IndustryCode;
import com.etnet.storage.structformatter.Formatter;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

import com.etnet.utilities.StringUtil;

/**
 * This screen stores data when loading, and offers the methods for each screen to get data.
 * 
 * @classname : DataScreen.java
 * @author : chris
 * @version :1.3
 * @data : 2010-3-15
 */
public class DataLoadScreen extends Screen {
    private static Map<String, IndexFutStruct> DataMap;
    public final static int SEC_TYPE_NONE = -1;
    public final static int SEC_TYPE_STOCK = 0;
    public final static int SEC_TYPE_WARR = 1;
    public final static int SEC_TYPE_CBBC = 2;
    public final static int SEC_TYPE_PUT = 3;
    public final static int SEC_TYPE_CALL = 4;
    
    public final static int SEC_TYPE_BULL = 5;
    public final static int SEC_TYPE_BEAR = 6;
    public final static int SEC_TYPE_ETF = 7;
    public final static int SEC_TYPE_ADR = 8;
    public final static int SEC_TYPE_Bull_N = 9;
    public final static int SEC_TYPE_Bull_R = 10;
    public final static int SEC_TYPE_BEAR_N = 11;
    public final static int SEC_TYPE_BEAR_R = 12;
    public final static int SEC_ASHARE = 13;
    
    public final static int SEC_TYPE_WAR_INL = 14;

    public final static int AH_TYPE_NONE = -1;
    public final static int AH_TYPE_SZ = 0;
    public final static int AH_TYPE_SH = 1;

    public final static String FuturesQuote_ScreenList = "FuturesQuote";
    public final static String FuturesPriceDepth_ScreenList = "FuturesPriceDepth";
    public final static String OptionsQuote_ScreenList = "OptionsQuote";
    public final static String DualFuturesQuote_ScreenList = "DualFuturesQuote";
    public final static String SectorIndexList_ScreenList = "SectorIndexList";
    public final static String ShHkSectorIndexList_ScreenList = "ShHkSectorIndexList";

    public final static String SectorSHIndexList_ScreenList = "SectorSHIndexList"; // Added in V7.6
    public final static String SectorSZIndexList_ScreenList = "SectorSZIndexList"; // Added in V7.6

    public final static String IndexBar4Future_ScreenList = "IndexBar4Future";
    public final static String IndexBar4LocalIndex_ScreenList = "IndexBar4LocalIndex";
    public final static String IndexBar4GlobalIndex_ScreenList = "IndexBar4LocalIndex";
    public final static String IndexBar4GlobalBarList_ScreenList = "IndexBar4GlobalBar";

    public final static String IndexForexList_Name = "ForexList";
    public final static String CommodityList_Name = "CommodityList";
    public final static String IndexLocalList_Name = "LocalIndex";
    public final static String IndexChinaList_Name = "ChinaIndex";
    public final static String IndexGlobalList_Name = "GlobalIndexNoCn";
    public final static String IndexGlobalList_Name_Miq = "GlobalIndex";
    public final static String ChartCode_Name = "Chart";
    public final static String ChartCode_Name_TV3 = "Chart_TV3";

    /** For testing load time */
    public static List<String> LOADINGCODE = new ArrayList<String>();
    public static List<Long> LOADING_TIME_START_LIST = new ArrayList<Long>();
    
    /** The struct list for StockInfo in code 10, 11, 8 */
    private static Map<String, StockInfo> STOCK_INFO_MAP = new HashMap<String, StockInfo>();
    private static Map<String, StockInfo> STOCK_INFO_MAP_HK_PY_Search = new HashMap<String, StockInfo>();
    
    private static Map<String, StockInfo> SH_SHARE_STOCK_INFO_MAP = new HashMap<String, StockInfo>();
    private static Map<String, StockInfo> SZ_SHARE_STOCK_INFO_MAP = new HashMap<String, StockInfo>();

    /** Trading day */
    private final static String RESOURCE_WAR_NEWLISTING = "0";
//    private static String[] WARR_NEW_LIST;
    private final static String RESOURCE_CBBC_NEWLISTING = "1";
    private static String[] CBBC_NEW_LIST;
    private final static String RESOURCE_WAR_EXPIRING = "2";
    private static String[] WARR_EXP_LIST;
    private final static String RESOURCE_CBBC_EXPIRING = "3";
    private static String[] CBBC_EXP_LIST;
    /** AHShare */
    private final static String RESOURCE_AHMAPPING = "4";
    private static Map<String, String> H2AMAP = new HashMap();
    private static Map<String, String> A2HMAP = new HashMap();
    // The map is for sz or hk type
    private static Map<String, Integer> SZORSHMAP = new HashMap<String, Integer>();
    /** Info for Brokers */
    private final static String RESOURCE_BROKER = "5";
    private static Map<String, Object> BROKERMAP = new HashMap();
    private static List<BrokerSrchStruct> UNGBROKER = new ArrayList<BrokerSrchStruct>();
    private static List<BrokerSrchStruct> GROBROKER = new ArrayList<BrokerSrchStruct>();
    private static Map<String, BrokerSrchStruct> UNGBROSCHMAP = new HashMap<String, BrokerSrchStruct>();
    private static Map<String, BrokerSrchStruct> GRUBROSCHMAP = new HashMap<String, BrokerSrchStruct>();
    private static Map<String, List<String>> FIRMMAP = new HashMap<String, List<String>>();
    private static Map<String, String> CODEFIRM_MAP = new HashMap<String, String>();
    /** The info for related code */
    private final static String RESOURCE_STOCK_LINK_CODE = "6";
    private static Map<String, String[]> RELATE_STOCKMAP = new HashMap();
    /** The spread price for each code */
    private final static String RESOURCE_SPREAD_TABLE = "7";
    /** To check the price is in which range */
    private static Map<String, List<Double>> SPREAD_KEY_MAP = new HashMap<String, List<Double>>();
    private static Map<String, Map<Double, Double>> SPREAD_MAP = new HashMap<String, Map<Double, Double>>();
    /** The CBBC and warrant for each stock */
    private final static String RESOURCE_SECURITY_RELATED = "8";
    private static Map<String, Map<String, List<String>>> UNDERLYINGMAP = new HashMap();
    private static Map<String, String> UNDERLYINGCODE = new HashMap<String, String>();
    private static Map<String, Integer> UNDERLYINGDETIAL = new HashMap<String, Integer>();
    private static Map<String, Integer> STKTYPEMAP = new HashMap<String, Integer>();
    private static Map<String, Integer> CBBC_RN_MAP = new HashMap<String, Integer>();
    private static Set<String> VALIDCODE = new HashSet<String>();
    private static List<String> SPECIAL_UNDERLYING_LIST = new Vector<String>();// For special underlying which is not
    // security.
    /** The ADR code list */
    private final static String RESOURCE_ADRLIST = "9";
    private static String[] ADR_LIST;
    /** The stock name */
    private final static String RESOURCE_STOCK_NAME = "10";
    /** The industry info */
    private final static String RESOURCE_INDUSTRY = "11";
    private static Map<String, IndustryStruct> INDUSTRY_MAP = new HashMap<String, IndustryStruct>();
    private static List<String> INDUSTRY_LIST = new Vector<String>();
    private static List<String> INDUSTRY_SC_LIST = new Vector<String>();
    private static List<String> INDUSTRY_TC_LIST = new Vector<String>();
    private static List<String> INDUSTRY_EN_LIST = new Vector<String>();
    public static List<IndustryCode> INDUSTRY_CODE_LIST = new Vector<IndustryCode>();
    private static Map<String, String> INDUSTRY_CODE_MAP = new HashMap<String, String>();
    private static Map<String, String[]> INDUSTRY_CODES_MAP = new HashMap<String, String[]>();
    /** Block trade */
    private final static String RESOURCE_BLOCK_TRADE = "12";
    private static Long BLOCKTRADE = 0l;
    /** The info for Future */
    private final static String RESOURCE_FUTURE_CODE_LIST = "13";
//    private static List<String> FUTURE_LIST = new ArrayList<String>();
   // private static Map<String, List<String>> FUTURE_MAP = new HashMap<String, List<String>>();
    /** The deci for Future and Option */
    private static Map<String, String> DECI_MAP = new HashMap<String, String>();
    /** The deci for Future and Option from ASA */

    // The map is for the underlyingCode to get future and option.Ex: 66 to get MTR
    // It's only used for getting deci
    private static Map<String, String[]> DECI_RELATED_MAP = new HashMap<String, String[]>();

   // private final static String RESOURCE_FUTURE_RELATED_LIST = "14";
  //  private static Map<String, String> FUTURE_UNDERLYING_MAP = new HashMap<String, String>();

    private final static String RESOURCE_OPTION_CODE_LIST = "15";
//    private static List<String> OPTION_LIST = new ArrayList<String>();
    private static Map<String, List<String>> OPTION_MAP = new HashMap<String, List<String>>();

//    private final static String RESOURCE_OPTION_RELATED_LIST = "16";
//    private static Map<String, String> OPTION_UNDERLYING_MAP = new HashMap<String, String>();
    /** Trading day */
    private final static String RESOURCE_TRADING_DAY = "17";

    private static Vector<String> TRADING_DAY_LIST = new Vector<String>();

    /** Trading time */
    private final static String RESOURCE_TRADING_TIME = "18";
    private static Map<String, Map<String, TradingTimeInfo>> TRADING_TIME_MAP = new HashMap<String, Map<String, TradingTimeInfo>>();
    private static String STOCK_DEF_CUTOFF = "1230";
    /** The ETF list */
    private final static String RESOURCE_ETF = "19";
    private static List<String> ETF_LIST = new ArrayList<String>();
    private static List<String> FOREX_LIST = new ArrayList<String>();
    
    private static List<String> FOREX_Mondey_LIST = new ArrayList<String>();
    
//    /** local index code list */
//    private final static String RESOURCE_LOCAL_INDEX_CODE_LIST = "21";
//    private static List<IndexBaseInfo> LOCAL_BASE_INFO_LIST = new ArrayList<IndexBaseInfo>();
//    /** global index code list */
//    private final static String RESOURCE_GLOBAL_INDEX_CODE_LIST = "22";
//    private static List<IndexBaseInfo> GLOBAL_BASE_INFO_LIST = new ArrayList<IndexBaseInfo>();
//    /** forex code list */
//    private final static String RESOURCE_FOREX_CODE_LIST = "23";
//    private static List<ForexBaseInfo> FOREX_BASE_INFO_LIST = new ArrayList<ForexBaseInfo>();

    /** TipsRecommendatorName */
    private final static String RESOURCE_TIPS_REC_NAME = "25";
    // key : tipsCode, value : tipsName
    private static Map<String, String> TIPS_NAME_MAP = new HashMap<String, String>();

    private static int LOADCONTENT = 23;

    private static Map<String, Formatter> formatterMap = new LinkedHashMap<String, Formatter>();
    // private static Map<String, Map> storageMap = new HashMap<String, Map>();

    public final static String DATA_FIELD = "108";

    private final static String SINGLE_RESOURCE_CEI_BARLIST = "26";
    private static List<IndexBaseInfo> CEI_BARLIST = new ArrayList<IndexBaseInfo>();

    private final static String SINGLE_RESOURCE_FHSI_BARLIST = "27";
    private static List<IndexBaseInfo> FHSI_BARLIST = new ArrayList<IndexBaseInfo>();

    private final static String SINGLE_RESOURCE_GLOBAL_BARLIST = "28";
    private static List<IndexBaseInfo> GLOBAL_BARLIST = new ArrayList<IndexBaseInfo>();

    private final static String RESOURCE_ISSUE = "29";
    private static Map<Integer, Set<String>> ISSUMAP = new HashMap<Integer, Set<String>>();

    private final static String INDEX_INFO = "30";
    private static List<String> INDEX_INFO_LIST = new ArrayList<String>();

    private final static String URL_INFO = "31";
    private static Map<String, IEInfoStruct> URL_INFO_MAP = new HashMap<String, IEInfoStruct>();

    private final static String RISK_FREE = "RFR";
    private static String RISK_FREE_VALUE = "";
    private CommandController commandController;

    private Map<String, Map> codeFieldScreenMap = new ConcurrentHashMap();

    private final static String SCREEN_INDEX_LIST = "36"; // /--->Done
    private final static Map<String, List<IndexBaseInfo>> INDEX_BASE_INFO_MAP = new HashMap<String, List<IndexBaseInfo>>();

    private final static String SINGLE_RESOURCE_FUTURE_CODE_LIST_ASA = "37";
    private static Map<String, List<String>> FUTURE_MONTH_MAP_FROM_ASA = new HashMap<String, List<String>>();
    private static Map<String, String> DECI_MAP_FROM_ASA = new HashMap<String, String>();

    private final static String SINGLE_RESOURCE_OPTION_CODE_LIST_ASA = "38";
    // private static List<String> OPTION_LIST_FROM_ASA = new ArrayList<String>();
    private static Map<String, List<String>> OPTION_MONTH_MAP_FROM_ASA = new HashMap<String, List<String>>();

    // Edited By Kenneth, For AHFT

    private final static String SINGLE_RESOURCE_AHFT_MAPPING = "39";
    private static Map<String, String> AHFT_MAP = new HashMap<String, String>();// Rocky
    private static Map<String, String> AHFT_VALUE_MAP = new HashMap<String, String>();// Rocky
    // Map AHFT_Map = new Map { key -->value }

    // End Edited

    private final static String SINGLE_RESOURCE_DTDC_MAPPING = "40";
    private static Map<String, String> DTDC_MAP = new HashMap<String, String>();
    private static Map<String, String> DTDC_VALUE_MAP = new HashMap<String, String>();

    private final static String RESOURCE_FUTURE_RELATED_LIST_FROM_ASA = "41";// same format with code=14. F38 is related
    // to F41
    private static Map<String, String> FUTURE_UNDERLYING_MAP_FROM_ASA = new HashMap<String, String>();
    private static Map<String, String[]> DECI_RELATED_MAP_FROM_ASA = new HashMap<String, String[]>();

    private final static String RESOURCE_OPTION_RELATED_LIST_FROM_ASA = "42";// same format with code=16
    private static Map<String, String> OPTION_UNDERLYING_MAP_FROM_ASA = new HashMap<String, String>();

    private final static String RESOURCE_SH_CODE_LIST = "60";
    private final static String RESOURCE_SZ_CODE_LIST = "70";

    private final static String RESOURCE_SH_STATE_LIST = "61";
    private final static String RESOURCE_SZ_STATE_LIST = "71";
    private static List<String> SH_Share_ConState_AList = new ArrayList<String>();
    private static List<String> SH_Share_ConState_HList = new ArrayList<String>();
    private static Map<String, Boolean> SH_Share_Connect_States_map = new HashMap<String, Boolean>();

    private static List<String> SZ_Share_ConState_AList = new ArrayList<String>();
    private static List<String> SZ_Share_ConState_HList = new ArrayList<String>();
    private static Map<String, Boolean> SZ_Share_Connect_States_map = new HashMap<String, Boolean>();

    private final static String RESOURCE_SH_INDEX = "62";
    private final static String RESOURCE_SH_INDUSTRY = "63";
    private final static String RESOURCE_SZ_INDUSTRY = "73";
    private static Map<String, IndustryStruct> SH_SHARE_CODE_INDUSTRYINFO_MAP = new HashMap<String, IndustryStruct>();
    private static Map<String, String> SH_SHARE_CODE_INDUSTRY_MAP = new HashMap<String, String>();
    private static Map<String, String[]> SH_SHARE_INDUSTRY_CODES_MAP = new HashMap<String, String[]>();
    private static Map<String, Integer> SH_SHARE_NUMBER_FOR_INDUSTRY_MAP = new HashMap<String, Integer>();

    private static Map<String, IndustryStruct> SZ_SHARE_CODE_INDUSTRYINFO_MAP = new HashMap<String, IndustryStruct>();
    private static Map<String, String> SZ_SHARE_CODE_INDUSTRY_MAP = new HashMap<String, String>();
    private static Map<String, String[]> SZ_SHARE_INDUSTRY_CODES_MAP = new HashMap<String, String[]>();
    private static Map<String, Integer> SZ_SHARE_NUMBER_FOR_INDUSTRY_MAP = new HashMap<String, Integer>();

    private final static String RESOURCE_SH_TRADINGDAY = "64";
    private final static String RESOURCE_ASHARE_SH_TRADINGDAY_PLUS = "65";
    private final static String RESOURCE_ASHARE_SZ_TRADINGDAY_PLUS = "75";
    
    public final static String RESOURCE_SHORTSELLDATE = "24";
    
    public final static String RESOURCE_VCM_CAS_POS_LIST = "92";
    
    private static String  shortSellDate  = null;
    
//    private static String TRADING_DAY_SH = null;
//    private static String TRADING_DAY_SZ = null;
    private static Vector<String> ASHARE_SH_TRADINGDAY_LIST = new Vector<String>();
    private static Vector<String> ASHARE_SZ_TRADINGDAY_LIST = new Vector<String>();
    // private final static String D_FutMktSatus="292";
    // public final static String SINGLE_RESOURCE_FUTURE_CODE_LIST_ASA = "37";
    // public final static String SINGLE_RESOURCE_OPTION_CODE_LIST_ASA = "38";
    //
    // public final static String SINGLE_RESOURCE_AHFT_MAPPING = "39";
    // public final static String SINGLE_RESOURCE_DTDC_MAPPING = "40";

    private IQStorageController iqStorageController;
    private TCPConnectController tcpConnectController;

    private static DataLoadScreen dataScreen;

    private IQClient iqClient;


//    public static final boolean NOT_FREE_AH = true; 

    
    private DataLoadScreen() {
    }

    public static DataLoadScreen getInstance() {
        if (dataScreen == null)
            dataScreen = new DataLoadScreen();
        return dataScreen;
    }

    public static boolean loadComplete = false;
    int loadIndex = 0;

    public void active(String code) {

        loadIndex = 0;

        codeFieldScreenMap = commandController.getCodeFieldScreenMap();
        Formatter4 formatter4 = new Formatter4();
        Formatter5 formatter5 = new Formatter5();
        Formatter6 formatter6 = new Formatter6();
        Formatter7 formatter7 = new Formatter7();
        Formatter8 formatter8 = new Formatter8();
        Formatter9 formatter9 = new Formatter9();
        Formatter10 formatter10 = new Formatter10();
        Formatter11 formatter11 = new Formatter11();
        Formatter12 formatter12 = new Formatter12();
//        Formatter13 formatter13 = new Formatter13();
//        Formatter14 formatter14 = new Formatter14();
//        Formatter15 formatter15 = new Formatter15();
//        Formatter16 formatter16 = new Formatter16();
        Formatter17 formatter17 = new Formatter17();
        Formatter18 formatter18 = new Formatter18();
        Formatter19 formatter19 = new Formatter19();
//        Formatter21 formatter21 = new Formatter21();
//        Formatter22 formatter22 = new Formatter22();
//        Formatter23 formatter23 = new Formatter23();
        Formatter25 formatter25 = new Formatter25();
     
        Formatter29 formatter29 = new Formatter29();
//        Formatter30 formatter30 = new Formatter30();
        Formatter31 formatter31 = new Formatter31();
        Formatter36 formatter36 = new Formatter36();

        Formatter41 formatter41 = new Formatter41();
        Formatter42 formatter42 = new Formatter42();

        Formatter37 formatter37 = new Formatter37();
        Formatter38 formatter38 = new Formatter38();
        Formatter39 formatter39 = new Formatter39(); // For AHFT v6.9
        Formatter40 formatter40 = new Formatter40();

        FormatterRFR formatterRFR = new FormatterRFR();
        Formatter60 formatter60 = new Formatter60();
        Formatter61 formatter61 = new Formatter61();
        Formatter62 formatter62 = new Formatter62();
        Formatter63 formatter63 = new Formatter63();
        // Formatter64 formatter64 = new Formatter64();
        Formatter65 formatter65 = new Formatter65();
        Formatter75 formatter75 = new Formatter75();

        Formatter70 formatter70 = new Formatter70();
        Formatter71 formatter71 = new Formatter71();
        Formatter73 formatter73 = new Formatter73();
        
        Formatter24 formatter24 = new Formatter24();
        Formatter92 formatter92 = new Formatter92();
        
        
//        formatterMap.put(RESOURCE_WAR_NEWLISTING, formatter0);
//        formatterMap.put(RESOURCE_CBBC_NEWLISTING, formatter1);
//        formatterMap.put(RESOURCE_WAR_EXPIRING, formatter2);
//        formatterMap.put(RESOURCE_CBBC_EXPIRING, formatter3);
        formatterMap.put(RESOURCE_TRADING_DAY, formatter17);
        formatterMap.put(RESOURCE_AHMAPPING, formatter4);
        formatterMap.put(RESOURCE_BROKER, formatter5);
        formatterMap.put(RESOURCE_STOCK_LINK_CODE, formatter6);
        formatterMap.put(RESOURCE_SPREAD_TABLE, formatter7);
        formatterMap.put(RESOURCE_SECURITY_RELATED, formatter8);
        formatterMap.put(RESOURCE_ADRLIST, formatter9);
        formatterMap.put(RESOURCE_STOCK_NAME, formatter10);
        formatterMap.put(RESOURCE_INDUSTRY, formatter11);
        formatterMap.put(RESOURCE_BLOCK_TRADE, formatter12);
      //  formatterMap.put(RESOURCE_FUTURE_CODE_LIST, formatter13);
        // formatterMap.put(RESOURCE_FUTURE_RELATED_LIST, formatter14);
//        formatterMap.put(RESOURCE_OPTION_CODE_LIST, formatter15);
        // formatterMap.put(RESOURCE_OPTION_RELATED_LIST, formatter16);
        
        formatterMap.put(RESOURCE_TRADING_TIME, formatter18);
        formatterMap.put(RESOURCE_ETF, formatter19);
//        formatterMap.put(RESOURCE_LOCAL_INDEX_CODE_LIST, formatter21);
//        formatterMap.put(RESOURCE_GLOBAL_INDEX_CODE_LIST, formatter22);
//        formatterMap.put(RESOURCE_FOREX_CODE_LIST, formatter23);
        formatterMap.put(RESOURCE_TIPS_REC_NAME, formatter25);
//        formatterMap.put(SINGLE_RESOURCE_CEI_BARLIST, formatter26);
//        formatterMap.put(SINGLE_RESOURCE_FHSI_BARLIST, formatter26);
//        formatterMap.put(SINGLE_RESOURCE_GLOBAL_BARLIST, formatter26);
        formatterMap.put(RESOURCE_ISSUE, formatter29);
//        formatterMap.put(INDEX_INFO, formatter30);
        formatterMap.put(URL_INFO, formatter31);
        formatterMap.put(RISK_FREE, formatterRFR);
        formatterMap.put(SCREEN_INDEX_LIST, formatter36);// it should be 36

        formatterMap.put(RESOURCE_FUTURE_RELATED_LIST_FROM_ASA, formatter41);
        formatterMap.put(RESOURCE_OPTION_RELATED_LIST_FROM_ASA, formatter42);

        formatterMap.put(SINGLE_RESOURCE_FUTURE_CODE_LIST_ASA, formatter37);// 37
        formatterMap.put(SINGLE_RESOURCE_OPTION_CODE_LIST_ASA, formatter38);// 38
        formatterMap.put(SINGLE_RESOURCE_AHFT_MAPPING, formatter39);// For AHFT v6.9
        formatterMap.put(SINGLE_RESOURCE_DTDC_MAPPING, formatter40);// 40

        formatterMap.put(RESOURCE_SH_STATE_LIST, formatter61);
        formatterMap.put(RESOURCE_SZ_STATE_LIST, formatter71);
        
        formatterMap.put(RESOURCE_SHORTSELLDATE, formatter24);
        

        if (AccessRightController.getInstance().isHaveSHShareAccessRight()) {
            formatterMap.put(RESOURCE_SH_CODE_LIST, formatter60);
            formatterMap.put(RESOURCE_SH_INDEX, formatter62);
            formatterMap.put(RESOURCE_SH_INDUSTRY, formatter63);
            // formatterMap.put(RESOURCE_ASHARE_TRADINGDAY, formatter64);
            formatterMap.put(RESOURCE_ASHARE_SH_TRADINGDAY_PLUS, formatter65);
        }

        if (AccessRightController.getInstance().isHaveSZShareAccessRight()) {
            formatterMap.put(RESOURCE_SZ_CODE_LIST, formatter70);
            formatterMap.put(RESOURCE_SZ_INDUSTRY, formatter73);
            // if (!formatterMap.containsKey(RESOURCE_ASHARE_SH_TRADINGDAY_PLUS)) {
            // formatterMap.put(RESOURCE_ASHARE_SH_TRADINGDAY_PLUS, formatter65);
            // }

            formatterMap.put(RESOURCE_ASHARE_SZ_TRADINGDAY_PLUS, formatter75);

        }
        formatterMap.put(RESOURCE_VCM_CAS_POS_LIST, formatter92);
        

        Iterator<String> iterator = formatterMap.keySet().iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            String codeString = iterator.next();
            LOADINGCODE.add(codeString);
            LOADING_TIME_START_LIST.add(System.currentTimeMillis());
            if (codeString.equals("7") || codeString.equals("13") || codeString.equals("15")
                    || codeString.equals("RFR")|| codeString.equals(RESOURCE_SHORTSELLDATE)
                    ||codeString.equals(RESOURCE_VCM_CAS_POS_LIST))
                commandController.subscribeCode(codeString, DATA_FIELD, this, Sender.COMMAND_ADD_BOTH);
            else {
                commandController.subscribeCode(codeString, DATA_FIELD, this, Sender.COMMAND_ADD_SNAPSHOT);
            }
        }
    }

    public synchronized void update(DataStruct dataStruct) {
        QuoteQueue quoteQueue = (QuoteQueue) dataStruct;
        loadIndex++;
        String code = null;
        for (int i = 0; i < quoteQueue.size(); i++) {

            QuoteStruct quoteStruct = quoteQueue.getStruct(i);
            code = quoteStruct.getCode();
            FieldInfoList list = (FieldInfoList) quoteStruct.getFieldValueMap().get(DATA_FIELD);
            if (list == null)
                return;
            FieldInfoStruct valueStruct = list.getStruct(i);
            long t11 = System.currentTimeMillis();
            // if (!code.equals(RESOURCE_STOCK_NAME))
            // System.out.println("value : " + valueStruct.getValue());
            Object value;
            value = formatterMap.get(code).formatData(code, DATA_FIELD, valueStruct);
            long t22 = System.currentTimeMillis();
            // System.out.println("code : " + code + ", time : " + (t22 - LOADING_TIME_START_LIST.get(loadIndex - 1)));

            // System.out.println("code : " + code + ", time : " + (t22 - t11));
            LOADCONTENT = formatterMap.size();

            if (Parameters.isTest && loadIndex == LOADCONTENT) {
                synchronized (tcpConnectController) {
                    tcpConnectController.notifyAll();
                }
            }
        }

        if (Parameters.loadingTest) {

            Long starttime = DataLoadScreen.LOADING_TIME_START_LIST.get(loadIndex - 1);
            long endtime = System.currentTimeMillis();
            // System.err.println("Process : " + "Code : " + code + ", usetime : " + (endtime - starttime));

        }
    }

    public void initData() {
        IndexFutureUtil.initIndexFuture();
    }

    public void setCommandController(CommandController commandController) {
        this.commandController = commandController;
    }

    /** Get stock info map */
    public static Map<String, StockInfo> getStockInfoMap() {
        return STOCK_INFO_MAP;
    }

    /** Get stock info map  for PY-sarch*/
    public static Map<String, StockInfo> getStockInfoMap_PY_Search() {
        return STOCK_INFO_MAP_HK_PY_Search;
    }    
    
    
    /** Get aShare stock info map */
    public static Map<String, StockInfo> getSHShareStockInfoMap() {
        return SH_SHARE_STOCK_INFO_MAP;
    }

    /** Get SZShare stock info map */
    public static Map<String, StockInfo> getSZShareStockInfoMap() {
        return SZ_SHARE_STOCK_INFO_MAP;
    }

    /** Get data from warrant newlisting */
//    public static String[] getWarrNewlisting() {
//        return WARR_NEW_LIST;
//    }

    /** Get data from the cbbc newlisting */
    public static String[] getCBBCNewlisting() {
        return CBBC_NEW_LIST;
    }

    /** Get data from warrant expiring */
    public static String[] getWarrExpiring() {
        return WARR_EXP_LIST;
    }

    /** Get data from cbbc expiring */
    public static String[] getCBBCExpiring() {
        return CBBC_EXP_LIST;
    }

    /** Get data from AHMAP 4 */
    public static String getAShareCode(String hCode) {
        if (H2AMAP.size() == 0)
            return null;
        return H2AMAP.get(hCode);
    }

    public static String getHShareCode(String aCode) {
        if (A2HMAP.size() == 0)
            return null;
        return A2HMAP.get(aCode);
    }


    public static List<String> getAHShareCodes() {
        Set<String> keyIterator = H2AMAP.keySet();
        List<String> list = new ArrayList<String>(keyIterator);
        return list;
    }

    // Edited By Kenneth, For DTDC v6.9
    public static String getDTDCCode(String mainCode) {
        // For Test
        if ((mainCode == null) || (mainCode.equals(""))) {
            return null;
        }
        // if (DTDC_MAP.size() == 0) {
        // In this if case, the data is used for testing only, please delete this if loop before release
        // if (mainCode.equals("83188"))
        // return "66";
        // if (mainCode.equals("80941"))
        // return "941";
        // if (mainCode.equals("87001"))
        // return "1288";
        // if (mainCode.equals("82318"))
        // return "2318";
        // if (mainCode.equals("66"))
        // return "83188";
        // if (mainCode.equals("941"))
        // return "80941";
        // if (mainCode.equals("1288"))
        // return "87001";
        // if (mainCode.equals("2318"))
        // return "82318";
        if (DTDC_MAP.size() > 0) {
            if ((!DTDC_MAP.containsKey(mainCode)) && (!DTDC_VALUE_MAP.containsKey(mainCode))) {
                return null;
            } else if (DTDC_MAP.containsKey(mainCode)) {
                return DTDC_MAP.get(mainCode);
            } else if (DTDC_VALUE_MAP.containsKey(mainCode)) {
                return DTDC_VALUE_MAP.get(mainCode);
            }
            // } else if (DTDC_MAP.containsValue(mainCode)) {
            // Iterator IT = DTDC_MAP.entrySet().iterator();
            // while (IT.hasNext()) {
            // Map.Entry mapEntry = (Map.Entry) IT.next();
            // String keyValue = (String) mapEntry.getKey();
            // String value = (String) mapEntry.getValue();
            // if (value.equals(mainCode)) {
            // return keyValue;
            // }
            // }
            // }
            return null;
        }
        return null;
    }

    // End Edited
    public static int getSZorSH(String aCode) {
        Integer type = SZORSHMAP.get(aCode);
        int type_I = -1;
        if (type == null) {

            return AH_TYPE_NONE;
        } else {
            return type;
        }
    }

    /**
     * 
     */
    /** filtered single broker data in TC or SC from UNGBROKER */
    public static boolean filterSingleBrokerInCh(BrokerSrchStruct brokerSrchStruct, String condition) {
        char[] stringArray = condition.toCharArray();
        String engSubStr = "";
        String tcSubStr = "";
        String scSubStr = "";

        boolean[] isFilter = new boolean[stringArray.length];
        boolean advMatch = false;
        for (int j = 0; j < stringArray.length; j++) {
            if (j == 0) {
                if ((brokerSrchStruct.getScName() == null ? false : (brokerSrchStruct.getScName()
                        .indexOf(stringArray[j]) != -1))
                        || (brokerSrchStruct.getTcName() == null ? false : (brokerSrchStruct.getTcName()
                                .indexOf(stringArray[j]) != -1))) {
                    isFilter[j] = true;
                } else {
                    isFilter[j] = false;
                }
                if (brokerSrchStruct.getTcName() != null && brokerSrchStruct.getTcName().indexOf(stringArray[j]) != -1)
                    tcSubStr = brokerSrchStruct.getTcName() == null ? "" : brokerSrchStruct.getTcName()
                            .substring(brokerSrchStruct.getTcName().indexOf(stringArray[j]) + 1);
                if (brokerSrchStruct.getScName() != null && brokerSrchStruct.getScName().indexOf(stringArray[j]) != -1)
                    scSubStr = brokerSrchStruct.getScName() == null ? "" : brokerSrchStruct.getScName()
                            .substring(brokerSrchStruct.getScName().indexOf(stringArray[j]) + 1);
            } else {
                if (engSubStr.indexOf(stringArray[j]) != -1 || tcSubStr.indexOf(stringArray[j]) != -1
                        || scSubStr.indexOf(stringArray[j]) != -1) {
                    isFilter[j] = true;
                } else
                    isFilter[j] = false;
                if (tcSubStr.indexOf(stringArray[j]) != -1)
                    tcSubStr = tcSubStr.substring(tcSubStr.indexOf(stringArray[j]) + 1);
                if (scSubStr.indexOf(stringArray[j]) != -1)
                    scSubStr = scSubStr.substring(scSubStr.indexOf(stringArray[j]) + 1);
            }
        }
        for (int y = 0; y < isFilter.length; y++) {
            advMatch = isFilter[y];
            if (!advMatch)
                break;
        }
        return advMatch;
    }

    /**
     * 
     */
    /** Get filtered data from UNGBROKER */
    public static List<BrokerSrchStruct> getUngBrokerList(String condition) {
        List<BrokerSrchStruct> list = new ArrayList<BrokerSrchStruct>();
        if (UNGBROKER.size() == 0)
            return null;
        if (condition == null || condition.equals("")) {
            return UNGBROKER;
        }
        for (int i = 0; i < UNGBROKER.size(); i++) {
            BrokerSrchStruct brokerSrchStruct = UNGBROKER.get(i);

            if (isStockNamewithSymbol(condition)) {
                if (brokerSrchStruct.getCode().contains(condition)
                        || brokerSrchStruct.getNoSpecialSymbolBrokerEngName().contains(condition.toUpperCase())
                        || brokerSrchStruct.getNoSpecialSymbolBrokerTcName().contains(condition)
                        || brokerSrchStruct.getnoSpecialSymbolBrokerScName().contains(condition)
                        || filterSingleBrokerInCh(brokerSrchStruct, condition)) {
                    list.add(brokerSrchStruct);
                }
            } else {
                if (brokerSrchStruct.getCode().contains(condition)
                        || brokerSrchStruct.getNoAllSymbolBrokerEngName().contains(condition.toUpperCase())
                        || brokerSrchStruct.getNoAllSymbolBrokerTcName().contains(condition)
                        || brokerSrchStruct.getnoAllSymbolBrokerScName().contains(condition)
                        || filterSingleBrokerInCh(brokerSrchStruct, condition)) {
                    list.add(brokerSrchStruct);
                }
            }
        }
        return list;
    }

    public static boolean isStockNamewithSymbol(String filterStr) {
        String[] symbol = ResManager.getIgnorKeys(new Integer(1012));
        boolean inputSymbolFlag = false;
        for (int i = 0; i < symbol.length; i++) {
            if (filterStr.contains(symbol[i])) {
                inputSymbolFlag = true;
                break;
            }
        }
        return inputSymbolFlag;
    }

    /** Get grouplist from GROBROKER */
    /** Get groupList */
    public static List<BrokerSrchStruct> getGroBrokerList(String condition) {
        List<BrokerSrchStruct> list = new ArrayList<BrokerSrchStruct>();
        if (GROBROKER.size() == 0)
            return null;
        if (condition == null || condition.equals("")) {
            return GROBROKER;
        }
        for (int i = 0; i < GROBROKER.size(); i++) {
            BrokerSrchStruct brokerSrchStruct = GROBROKER.get(i);
            if (isStockNamewithSymbol(condition)) {
                if (brokerSrchStruct.getNoSpecialSymbolBrokerEngName().contains(condition.toUpperCase())
                        || brokerSrchStruct.getNoSpecialSymbolBrokerTcName().contains(condition)
                        || brokerSrchStruct.getnoSpecialSymbolBrokerScName().contains(condition)
                        || filterSingleBrokerInCh(brokerSrchStruct, condition)) {
                    list.add(brokerSrchStruct);
                }
            } else {
                if (brokerSrchStruct.getNoAllSymbolBrokerEngName().contains(condition.toUpperCase())
                        || brokerSrchStruct.getNoAllSymbolBrokerTcName().contains(condition)
                        || brokerSrchStruct.getnoAllSymbolBrokerScName().contains(condition)
                        || filterSingleBrokerInCh(brokerSrchStruct, condition)) {
                    list.add(brokerSrchStruct);
                }
                // BrokerSrchStructComparator BComparator = new
                // BrokerSrchStructComparator(BrokerSrchStructComparator.ORDERBY_ENNAME, true);// By EnName NoSpace
                // Collections.sort(tempList, BComparator);
                // list.
            }

        }

        // End of Sorting
        return list;
    }

    /**
     * Get BrokerName language = 2, English name = 1, Chinese name
     */
    public static String getBrokerName(String brkCode, int language, boolean isGroup) {
        String name = null;
        if (GRUBROSCHMAP.size() == 0 || UNGBROKER.size() == 0)
            return null;
        BrokerSrchStruct brokerSrchStruct = null;
        if (!isGroup) {
            brokerSrchStruct = UNGBROSCHMAP.get(brkCode);
        } else {
            brokerSrchStruct = GRUBROSCHMAP.get(brkCode);
        }
        if (brokerSrchStruct == null) {
            // System.err.println("The Brokercode Wrong : " + brkCode);
            return null;
        }
        switch (language) {
        case ResManager.ENG:
            name = brokerSrchStruct.getEngName();
            break;
        case ResManager.SC:
            name = brokerSrchStruct.getScName();
            break;
        case ResManager.TC:
            name = brokerSrchStruct.getTcName();
            break;

        }
        return name;
    }

    /** Get region by grouped broker code */
    public static String getGroupedRegion(String groupedCode) {
        BrokerSrchStruct brokerSrchStruct = GRUBROSCHMAP.get(groupedCode);

        if (brokerSrchStruct == null) {
            // System.err.println("The Brokercode Wrong : " + groupedCode);
            return null;
        }
        return brokerSrchStruct.getRegion();
    }

    /** Get broker list in a broker firm */
    public static List<String> getFirmList(String code) {
        List<String> firmList = FIRMMAP.get(code);
        return firmList;
    }

    /** Get broker firm for one broker */
    public static String getFirmCode(String code) {
        return CODEFIRM_MAP.get(code);
    }

    /**
     * Get data from RELATE_STOCKMAP 6 882,828 8035 3382|
     */
    /** Get related codes */
    public static String[] getRelatedCode(String code) {
        if (RELATE_STOCKMAP.size() == 0)
            return null;
        String[] relatedStock = RELATE_STOCKMAP.get(code);
        return relatedStock;
    }

    /**
     * Get data from spread table
     */
    private static double getDoubleValue(double value) {
        return (Math.round(value * 1000)) / 1000d;
    }

    public static Double getSpreadPrice(String type, Double price, int spread) {
        List<Double> keyList = SPREAD_KEY_MAP.get(type);
        Double spreadKey = getSpreadKey(keyList, price, spread);
        Double nextSpreadKey;
        if (spreadKey == null) {
            return null;
        }
        Double spreadPrice = SPREAD_MAP.get(type).get(spreadKey);
        Double nextSpreadPrice;
        Double realPrice = price;
        if (spread > 0) {
            for (int i = 0; i < spread; i++) {
                spreadKey = getSpreadKey(keyList, realPrice, spread);
                spreadPrice = SPREAD_MAP.get(type).get(spreadKey);
                realPrice = getDoubleValue(realPrice + spreadPrice);
            }
        } else {
            for (int i = 0; i > spread; i--) {
                spreadKey = getSpreadKey(keyList, realPrice, spread);
                spreadPrice = SPREAD_MAP.get(type).get(spreadKey);
                if (spreadPrice != null)
                    realPrice = getDoubleValue(realPrice - spreadPrice);
            }
        }
        return realPrice;

    }

    public static Double getSpreadKey(List<Double> keyList, Double price, int spread) {
        Double key;
        if (keyList == null) {
            return null;
        }
        for (int i = 0; i < keyList.size(); i++) {
            if (spread < 0) {

                if (price <= keyList.get(i)) {
                    return keyList.get(i);
                }
            } else {
                if (price < keyList.get(i)) {
                    return keyList.get(i);
                }
            }
        }
        return null;
    }

    /**
     * Get data from UNDERLINGMAP 8 338,21231 CALL,20639 CALL|
     */
    /**
     * Get the underlying for each stock. type: CALL, PUT, BULL, BEAR
     */
//    public static List<String> getUnderLying(String code, String type) {
//        List<String> list = null;
//        if (UNDERLYINGMAP.size() == 0)
//            return null;
//        Map<String, List<String>> relatedMap = UNDERLYINGMAP.get(code);
//        if (relatedMap != null)
//            list = relatedMap.get(type);
//        return list;
//    }

    public static List<String> getSpeUnderList() {
        return SPECIAL_UNDERLYING_LIST;
    }

    /** Get underlying code */
    public static String getUnderlyingCode(String secCode) {
        if (UNDERLYINGCODE.size() == 0)
            return null;
        return UNDERLYINGCODE.get(secCode);
    }

    /** Get Warrant type */
    public static Integer getWarrantType(String code) {
        if (UNDERLYINGDETIAL.size() == 0 || UNDERLYINGCODE.get(code) == null)
            return SEC_TYPE_NONE;
        return UNDERLYINGDETIAL.get(code);
    }

    /** Get CBBC type */
    public static int getCBBCType(String code) {
        if (UNDERLYINGDETIAL.size() == 0 || UNDERLYINGCODE.get(code) == null)
            return SEC_TYPE_NONE;
        return UNDERLYINGDETIAL.get(code);
    }

    /** Get CBBCNRTYpe */
    public static int getCBBCNRType(String code) {
        if (CBBC_RN_MAP.get(code) == null) {
            return SEC_TYPE_NONE;
        }
        return CBBC_RN_MAP.get(code);
    }

    /** Get stock type */
    public static int getSecType(String code) {
        if (STKTYPEMAP.size() == 0 || STKTYPEMAP.get(code) == null)
            return 0;
        int type;
        type = STKTYPEMAP.get(code);
        return type;
    }

    /** Check the code if is valid */
    public static boolean isValidSecCode(String secCode) {
        if (VALIDCODE.size() == 0)
            return true;
        return VALIDCODE.contains(secCode);
    }

    public static Set<String> getValidSecCodeSet() {
        return VALIDCODE;
    }
    
    /** Get ADRList 9 */
    public static String[] getADRList() {
        return ADR_LIST;
    }

    public static boolean hasADR(String code) {
        for (int i = 0; i < ADR_LIST.length; i++) {
            if (ADR_LIST[i].equals(code)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get stock name 10
     * 
     * @param : 0 : engName, 1 : simpName, 2 : traName
     */
    public static String getSecName(String code, int language) {
        String name = null;
        name = (String) IQStorageController.getIQStorage(code).getFieldValueMap().get(String.valueOf(4 - language));
        return name;
    }

    /**
     */
    /** Get industry codes */
    public static List<String> getIndustryCodes() {
        return INDUSTRY_LIST;
    }

    public static List<IndustryCode> getIndustryCodeList() {
        return INDUSTRY_CODE_LIST;
    }

    /** Get the Industry code for the stock */
    public static String getIndustryCode(String code) {
        return INDUSTRY_CODE_MAP.get(code);
    }

    /** Get industry names as a list */
    public static List<String> getIndustryNames(int language) {
        List<String> list = null;
        switch (language) {
        case ResManager.TC:
            list = INDUSTRY_TC_LIST;
            break;
        case ResManager.SC:
            list = INDUSTRY_SC_LIST;
            break;
        case ResManager.ENG:
            list = INDUSTRY_EN_LIST;
            break;

        default:
            break;
        }
        return list;

    }

    /** Get industry name */
    public static String getIndustryName(String code, int language) {
        String name = null;
        IndustryStruct industryStruct = INDUSTRY_MAP.get(code);
        if (industryStruct == null) {
            return name;
        }
        name = getIndustryNameByLanguage(language, name, industryStruct);
        return name;
    }

    /** Get the codes for one industry */
    public static String[] getIndustryStockCodeList(String industryCode) {
        return INDUSTRY_CODES_MAP.get(industryCode);
    }

    /** Get Blocktrade from 12 */
    public static Long getBlockTrade() {
        return BLOCKTRADE;
    }

    /** Get future data from 13 */
    // public static List<String> getFutureList() {
    // return FUTURE_LIST;
    // }
    // /** Get future data from 36 */
    // public static List<IndexBaseInfo> getFutureIndexList() {// Rocky
    // // return INDEX_BASE_INFO_MAP.get(FuturesQuote_ScreenList);
    // return getScreenList(FuturesQuote_ScreenList);
    // // return FUTURE_LIST;
    // }
    public static List<IndexBaseInfo> getScreenList(String screenID) {

        List<IndexBaseInfo> list = INDEX_BASE_INFO_MAP.get(screenID);
        if (list != null)
            IQClient.printDataLoading("in DataLoadScreen, screenID=" + screenID);
        return list;
    }

    public static List<String> getFutureMonth(String future) {
        // return FUTURE_MAP.get(future);
        // List<String> a = FUTURE_MAP.get(FUTURE_MONTH_MAP_FROM_ASA);

        // return FUTURE_MAP.get(FUTURE_MONTH_MAP_FROM_ASA);// Rocky
        return FUTURE_MONTH_MAP_FROM_ASA.get(future);// Rocky
    }

    /** Get deci for future and option from 13,15 */
    public static String getDeci(String indCode) {

        // return DECI_MAP.get(indCode);
        return DECI_MAP_FROM_ASA.get(indCode);

    }

    /** Get future underling 14 */
    public static String getFutureUnderlying(String index) {
        // return FUTURE_UNDERLYING_MAP.get(index);
        if (isAHFTIndex(index)) {
            // index = getFutureUnderlying(getAHFTKeyByValue(index));
            index = getAHFTKeyByValue(index);
        }
        return FUTURE_UNDERLYING_MAP_FROM_ASA.get(index);
    }

    /** Get option data from 15 */

    // public static List<String> getOptionList() {
    // // return INDEX_BASE_INFO_MAP.get(OptionsQuote_ScreenList);
    // //return OPTION_LIST;
    // return getScreenList(OptionsQuote_ScreenList);
    // }
    /** Get future underling 16 */
    public static String getOptionUnderlying(String index) {
        // return OPTION_UNDERLYING_MAP.get(index);

        return OPTION_UNDERLYING_MAP_FROM_ASA.get(index);
    }

    public static List<String> getOptionMonth(String option) {
        // return OPTION_MAP.get(option);
        return OPTION_MONTH_MAP_FROM_ASA.get(option);

    }

    /** Get the tradingday 17 */
    public static Vector<String> getTradingDay() {
        Collections.sort(TRADING_DAY_LIST);
        return TRADING_DAY_LIST;
    }

    /** Get local index base info list */
    public static List<IndexBaseInfo> getLocalIndexBaseInfoList() {
        List<IndexBaseInfo> localIndexList = INDEX_BASE_INFO_MAP.get(IndexLocalList_Name);
        if (localIndexList == null) {
            return null;
        }
        return localIndexList;
    }

    /** Get china index base info list */
    public static List<IndexBaseInfo> getChinaIndexBaseInfoList() {
        List<IndexBaseInfo> globalIndexList = INDEX_BASE_INFO_MAP.get(IndexChinaList_Name);
        if (globalIndexList == null) {
            return null;
        }
        return globalIndexList;
    }

    public static List<IndexBaseInfo> getBaseInfoList(String screenName) {
        List<IndexBaseInfo> screenList = INDEX_BASE_INFO_MAP.get(screenName);
        return screenList;
    }
    
    /** Get global index base info list */
    public static List<IndexBaseInfo> getGlobalIndexBaseInfoList() {
        List<IndexBaseInfo> globalIndexList = INDEX_BASE_INFO_MAP.get(IndexGlobalList_Name);
        if (globalIndexList == null) {
            return null;
        }
        return globalIndexList;
    }

    /** Get global index base info list */
    public static List<IndexBaseInfo> getGlobalIndexForMiqList() {
        List<IndexBaseInfo> globalIndexList = INDEX_BASE_INFO_MAP.get(IndexGlobalList_Name_Miq);
        if (globalIndexList == null) {
            return null;
        }
        return globalIndexList;
    }

    /** Get forex base info list */
    public static List<IndexBaseInfo> getForexBaseInfoList() {
        List<IndexBaseInfo> forexIndexList = INDEX_BASE_INFO_MAP.get(IndexForexList_Name);
        if (forexIndexList == null) {
            return null;
        }
        return forexIndexList;
    }

    /** Get forex base info list */
    public static List<IndexBaseInfo> getCommodityBaseInfoList() {
        List<IndexBaseInfo> commodityList_Name = INDEX_BASE_INFO_MAP.get(CommodityList_Name);
        if (commodityList_Name == null) {
            return null;
        }
        return commodityList_Name;
    }

    /** Get Trading time from 18 */
    public static TradingTimeInfo getTradingTime(String key) {
        TradingTimeInfo info = null;
        if (key != null && !key.trim().equals("")) {

            String type = key.split("\\.")[0];
            String code = key.split("\\.")[1];
            Map<String, TradingTimeInfo> map = TRADING_TIME_MAP.get(type);
            info = map.get(code);
            if (info == null) {
                info = map.get(StaticDataController.DEFAULT_TRADING_TIME);
            }
        }
        return info;
    }

    public static String getStockDefCutoff() {
        return STOCK_DEF_CUTOFF;
    }

    /** Get ETF info from 19 */
    public static boolean isETF(String code) {
        if (ETF_LIST == null) {
            return false;
        }
        return ETF_LIST.contains(code);
    }

    public static synchronized boolean isFOREX(String code) {
        if (FOREX_LIST == null) {
            return false;
        }
        return FOREX_LIST.contains(code);
    }

    public static synchronized boolean isFOREX_Money(String code) {
        if (FOREX_Mondey_LIST == null) {
            return false;
        }
        return FOREX_Mondey_LIST.contains(code);
    }

    
    
    
    
    
    
    /** Get Tips Name from 25 */
    public static Map<String, String> getTipsMap() {
        return TIPS_NAME_MAP;
    }

    public static String getTipsName(String code) {
        return TIPS_NAME_MAP.get(code);
    }

    /** Get Index from 26 */
    // public static List<IndexBaseInfo> getCeiBarList() {
    // return CEI_BARLIST;
    // }
    /** Get Future from 27 */
    // public static List<IndexBaseInfo> getFhsiBarList() {
    // return FHSI_BARLIST;
    // }
    /** Get Global Index from 27 */
    // public static List<IndexBaseInfo> getGlobalBarList() {
    // return GLOBAL_BARLIST;
    // }
    /** Get Issue list from 29 */
    public static Set<String> getIssueSet(int lang) {
        return ISSUMAP.get(lang);
    }

    /** Get the index info from 30 */
    public static List<IndexBaseInfo> getIndexInfoList() {
        return INDEX_BASE_INFO_MAP.get(ChartCode_Name);
    }

    /** Get IE info from 31 */
    public static IEInfoStruct getIEInfoStruct(String key) {
        return URL_INFO_MAP.get(key);
    }

    /** Get RFR from RFR */
    public static String getRiskFree() {
        return RISK_FREE_VALUE;
    }

    /** 60 AShareCodeList */
    public static List<String> getSHShareCodeList() {
        List<String> codeList = new ArrayList<String>();
        codeList.addAll(SH_SHARE_STOCK_INFO_MAP.keySet());
        return codeList;
    }

    private static String formatAShareShareCode(String code, String prefix) {
        if (code != null && !code.startsWith(prefix)) {
            code = prefix + code;
        }
        return code;
    }

    public static boolean isSHShareCode(String code) {
        return SH_SHARE_STOCK_INFO_MAP.containsKey(formatAShareShareCode(code, Util.ASHARE_SH));
    }

    public static List<StockInfo> getSHShareInfoList() {
        List<StockInfo> stockInfoList = new ArrayList<StockInfo>();
        stockInfoList.addAll(SH_SHARE_STOCK_INFO_MAP.values());
        return stockInfoList;
    }

    /** 70 AShareCodeList */
    public static List<String> getSZShareCodeList() {
        List<String> codeList = new ArrayList<String>();
        codeList.addAll(SZ_SHARE_STOCK_INFO_MAP.keySet());
        return codeList;
    }

    public static boolean isSZShareCode(String code) {
        return SZ_SHARE_STOCK_INFO_MAP.containsKey(formatAShareShareCode(code, Util.ASHARE_SZ));
    }

    public static List<StockInfo> getSZShareInfoList() {
        List<StockInfo> stockInfoList = new ArrayList<StockInfo>();
        stockInfoList.addAll(SZ_SHARE_STOCK_INFO_MAP.values());
        return stockInfoList;
    }

    /** 61 AShareState */
    /**
     */
    public static boolean isA_AShare(String code) {
        return SH_Share_ConState_AList.contains(code);
    }

    public static List<String> getSHShare_ConState_AList() {
        return SH_Share_ConState_AList;
    }

    public static List<String> getSHShare_ConState_HList() {
        return SH_Share_ConState_HList;
    }

    public static Boolean getSHShareConState(String code) {
        return SH_Share_Connect_States_map.get(code);
    }

    /** 71 AShareState */
    /**
     */
    public static List<String> getSZShare_ConState_AList() {
        return SZ_Share_ConState_AList;
    }

    public static List<String> getSZShare_ConState_HList() {
        return SZ_Share_ConState_HList;
    }

    public static Boolean getSZShareConState(String code) {
        return SZ_Share_Connect_States_map.get(code);
    }

    public static boolean isSHShareIndustryCode(String industryCode) {
        return SH_SHARE_CODE_INDUSTRYINFO_MAP.containsKey(industryCode);
    }

    public static boolean isSZShareIndustryCode(String industryCode) {
        return SZ_SHARE_CODE_INDUSTRYINFO_MAP.containsKey(industryCode);
    }

    /** 61 AShareIndustry */
    /** Get industry codes */
    public static List<String> getSHShareIndustryCodes() {
        List<String> industryCodeList = new ArrayList<String>();
        industryCodeList.addAll(SH_SHARE_CODE_INDUSTRYINFO_MAP.keySet());
        return industryCodeList;
    }

    public static List<String> getSZShareIndustryCodes() {
        List<String> industryCodeList = new ArrayList<String>();
        industryCodeList.addAll(SZ_SHARE_CODE_INDUSTRYINFO_MAP.keySet());
        return industryCodeList;
    }

    public static List<IndustryStruct> getSHShareIndustryInfoList() {
        List<IndustryStruct> industryIndustryStructList = new ArrayList<IndustryStruct>();
        industryIndustryStructList.addAll(SH_SHARE_CODE_INDUSTRYINFO_MAP.values());
        return industryIndustryStructList;
    }

    public static List<IndustryStruct> getSZShareIndustryInfoList() {
        List<IndustryStruct> industryIndustryStructList = new ArrayList<IndustryStruct>();
        industryIndustryStructList.addAll(SZ_SHARE_CODE_INDUSTRYINFO_MAP.values());
        return industryIndustryStructList;
    }

    /** Get the Industry code for the stock */
    public static String getSHShareIndustryCode(String code) {
        return SH_SHARE_CODE_INDUSTRY_MAP.get(code);
    }

    /** 73 Get the Industry code for the stock */
    public static String getSZShareIndustryCode(String code) {
        return SZ_SHARE_CODE_INDUSTRY_MAP.get(code);
    }

    // /** Get industry names as a list */
    // public static List<String> getAShareIndustryNames(int language) {
    // List<String> list = null;
    // switch (language) {
    // case ResManager.TC:
    // list = INDUSTRY_TC_LIST;
    // break;
    // case ResManager.SC:
    // list = INDUSTRY_SC_LIST;
    // break;
    // case ResManager.ENG:
    // list = INDUSTRY_EN_LIST;
    // break;
    //
    // default:
    // break;
    // }
    // return list;
    //
    // }

    /** Get industry name */
    public static String getSHShareIndustryName(String indCode, int language) {
        String name = null;
        IndustryStruct struct = SH_SHARE_CODE_INDUSTRYINFO_MAP.get(indCode);
        if (struct == null) {
            return name;
        }
        return getIndustryNameByLanguage(language, name, struct);
    }

    /** 73 Get industry name */
    public static String getSZShareIndustryName(String indCode, int language) {
        String name = null;
        IndustryStruct struct = SZ_SHARE_CODE_INDUSTRYINFO_MAP.get(indCode);
        if (struct == null) {
            return name;
        }
        return getIndustryNameByLanguage(language, name, struct);
    }

    private static String getIndustryNameByLanguage(int language, String name, IndustryStruct struct) {
        switch (language) {
        case ResManager.TC:
            name = struct.getTraName();
            break;
        case ResManager.SC:
            name = struct.getSimName();
            break;
        case ResManager.ENG:
            name = struct.getEngName();
            break;
        default:
            break;
        }
        return name;
    }

    /** Get the codes for one industry */
    public static String[] getSHShareIndustryStockCodeList(String industryCode) {
        return SH_SHARE_INDUSTRY_CODES_MAP.get(industryCode);
    }

    /** Get the codes for one industry */
    public static String[] getSZShareIndustryStockCodeList(String industryCode) {
        return SZ_SHARE_INDUSTRY_CODES_MAP.get(industryCode);
    }

    public static Integer getSHShareNumForIndustry(String industryCode) {
        return SH_SHARE_NUMBER_FOR_INDUSTRY_MAP.get(industryCode);
    }

    public static Integer getSZShareNumForIndustry(String industryCode) {
        return SZ_SHARE_NUMBER_FOR_INDUSTRY_MAP.get(industryCode);
    }

    /** Get the aShareTradingday from 65 */
    public static Vector<String> getTradingDay_SH() {
        // TRADING_DAY_LIST for ASHare
        Collections.sort(ASHARE_SH_TRADINGDAY_LIST);
        return ASHARE_SH_TRADINGDAY_LIST;
    }

    /** Get the aShareTradingday from 75 */
    public static Vector<String> getTradingDay_SZ() {
        // TRADING_DAY_LIST for ASHare
        Collections.sort(ASHARE_SZ_TRADINGDAY_LIST);
        return ASHARE_SZ_TRADINGDAY_LIST;
    }

    /***
     * // /** Loading for test
     */
    // public static String getSpreadPrice(String secCode, String currPrice) {
    // String price = "98";
    // return price;
    // }
    //
    // public static List<String> getIndustryCode() {
    // List<String> industryCode = new ArrayList<String>();
    // industryCode.add("0001");
    // industryCode.add("0002");
    // industryCode.add("2001");
    // industryCode.add("2002");
    // return industryCode;
    // }
    //
    // public static String getIndexName(String indexCode, int language) {
    // String indexName = null;
    // switch (language) {
    // case 0:
    // indexName = "HSI";
    // break;
    // case 1:
    // break;
    // case 2:
    // break;
    // }
    // return indexName;
    // }
    public void clearData() {

    }

    public void inactive() {

    }

    public void regFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {

    }

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {

    }


    class Formatter4 implements Formatter {

        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                String[] values = string.split("\\|");
                for (int i = 0; i < values.length; i++) {
                    String hCode = values[i].split(",")[0];
                    String aCode = values[i].split(",")[1];
                    String target = values[i].split(",")[2];
                    if (target.equals("SSE")) {
                    	if(AccessRightController.getInstance().isHaveSHShareAccessRight()) {
                   			aCode = aCode.replace("A.", "SH.");

                    	}
                    	
                        SZORSHMAP.put(aCode, AH_TYPE_SH);

                        
                    } else if (target.equals("SZSE")) {
                    	if(AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                   			aCode = aCode.replace("A.", "SZ.");

                    	}
                        SZORSHMAP.put(aCode, AH_TYPE_SZ);
                    	
                    }
                    
                    H2AMAP.put(hCode, aCode);
                    A2HMAP.put(aCode, hCode);
                    
                    //IQClient.printDataLoading("NotFreeAHDate=" +Parameters.NotFreeAHDate +  ",NOT_FREE_AH=" + NOT_FREE_AH  + ",hCode=" + hCode  +",aCode=" + aCode);
                }
            }
            return null;
        }

        public String getField() {
            return null;
        }

    }

    class Formatter5 implements Formatter {

        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                Map<String, Object> map = new HashMap<String, Object>();
                String[] values = string.split("\\|");
                if(Parameters.isClearDataload){
                    GROBROKER.clear();
                    UNGBROKER.clear();
                }
                for (int i = 0; i < values.length; i++) {
                    BrokerSrchStruct groupStruct = new BrokerSrchStruct();
                    String[] data = values[i].split(",");
                    String groupCode = data[0];
                    groupStruct.setCode(groupCode);
                    String engName = data[1];
                    groupStruct.setEngName(engName);
                    String tcName = data[2];
                    groupStruct.setTcName(tcName);
                    String scName = data[3];
                    groupStruct.setScName(scName);
                    String region = data[4];
                    groupStruct.setRegion(region);
                    String[] brokers = data[5].split(" ");
                    groupStruct.setBrokersStrings(brokers);
                    GROBROKER.add(groupStruct);
                    List<String> firmList = new Vector<String>();

                    for (int j = 0; j < brokers.length; j++) {
                        BrokerSrchStruct ungroupStruct = new BrokerSrchStruct();
                        String ungCode = brokers[j];
                        ungroupStruct.setCode(ungCode);
                        ungroupStruct.setScName(scName);
                        ungroupStruct.setTcName(tcName);
                        ungroupStruct.setEngName(engName);
                        UNGBROKER.add(ungroupStruct);
                        CODEFIRM_MAP.put(ungCode, groupCode);
                        UNGBROSCHMAP.put(ungCode, groupStruct);
                        firmList.add(ungCode);
                    }
                    Collections.sort(firmList);
                    FIRMMAP.put(groupCode, firmList);
                    GRUBROSCHMAP.put(groupCode, groupStruct);
                }
                return map;
            }
        }

        public String getField() {
            return null;
        }

    }

    class Formatter6 implements Formatter {

        /** 897,1222 2992 2996|898,430|896,480| */
        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                String[] values = string.split("\\|");
                for (int i = 0; i < values.length; i++) {
                    String[] valueCodes = values[i].split(",");
                    String[] relatedCodes = valueCodes[1].split(" ");
                    RELATE_STOCKMAP.put(valueCodes[0], relatedCodes);
                }
                return null;
            }
        }

        public String getField() {
            return null;
        }

    }

    class Formatter7 implements Formatter {
        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                String[] values = string.split("\\$");
                for (int i = 0; i < values.length; i++) {
                    String spreadType = values[i].split(":")[0];
                    List<Double> keyList = SPREAD_KEY_MAP.get(spreadType);
                    if (keyList == null) {
                        keyList = new ArrayList<Double>();
                        SPREAD_KEY_MAP.put(spreadType, keyList);
                    }
                    Map<Double, Double> valueMap = SPREAD_MAP.get(spreadType);
                    if (valueMap == null) {
                        valueMap = new HashMap<Double, Double>();
                        SPREAD_MAP.put(spreadType, valueMap);
                    }
                    String[] arrays = values[i].split(":")[1].split("\\|");
                    for (int j = 0; j < arrays.length; j++) {
                        String array = arrays[j];
                        String[] tables = array.split("&");
                        for (int m = 0; m < tables.length; m++) {
                            String table = tables[m];
                            String content;
                            if (table.indexOf(",") != -1) {
                                content = table.split(",")[2];
                            } else {
                                content = table;
                            }
                            try {

                                Double key = Double.valueOf(content.split(" ")[0]);
                                Double price = Double.valueOf(content.split(" ")[1]);
                                keyList.add(key);
                                valueMap.put(key, price);
                            } catch (java.lang.NumberFormatException e) {
                                System.err.println("formatter7: " + string);
                            }
                        }

                    }
                }
            }

            // Map<String, List<Double>> SPREAD_KEY_MAP

            // sortSpredTable(SPREAD_KEY_MAP);

            return null;
        }

        public String getField() {
            return null;
        }

    }

    // private static void sortSpredTable(Map<String, List<Double>> map) {
    // Iterator iter = map.entrySet().iterator();
    // while (iter.hasNext()) {
    // Map.Entry entry = (Map.Entry) iter.next();
    // String key = (String) entry.getKey();
    // List<Double> values = (List<Double>) entry.getValue();
    // Collections.sort(values);
    // }
    // }

    class Formatter8 implements Formatter {

        /** 8225|8010|8227|338,21231 CALL,20639 CALL| */
        public Object formatData(String code, String field, Object value) {
            int c = 0;
            int cbbc = 0;
            int w = 0;
            
            if(Parameters.isClearDataload){
                SPECIAL_UNDERLYING_LIST.clear();
            }

            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                String[] values = string.split("\\|");
                for (int i = 0; i < values.length; i++) {
                    String[] valueCodes = values[i].split(",");
                    Map<String, List<String>> relatedMap = new HashMap<String, List<String>>();
                    String codeString = valueCodes[0];
                    String co = codeString.split(" ")[0];
                    String ty = codeString.split(" ")[1];
                    STKTYPEMAP.put(co, SEC_TYPE_STOCK);
                    VALIDCODE.add(co);
                    StockInfo stockInfo = STOCK_INFO_MAP.get(co);
                    if (stockInfo == null) {
                        stockInfo = new StockInfo();
                        STOCK_INFO_MAP.put(co, stockInfo);
                    }
                    stockInfo.setType(SEC_TYPE_STOCK);
                    java.util.regex.Pattern p = java.util.regex.Pattern.compile("[0-9]+");
                    if (valueCodes.length == 1) {
                        UNDERLYINGMAP.put(co, null);
                    }

                    else {
                        if (!p.matcher(co).matches()) {

                            SPECIAL_UNDERLYING_LIST.add(co);
                        }
                        c++;
                        List<String> allList = new ArrayList<String>();
                        List<String> callList = new ArrayList<String>();
                        List<String> putList = new ArrayList<String>();
                        List<String> inlineList = new ArrayList<String>();
                        
                        List<String> bullList = new ArrayList<String>();
                        List<String> bearList = new ArrayList<String>();
                        for (int j = 1; j < valueCodes.length; j++) {
                            String typeString = valueCodes[j];
                            String[] types = typeString.split(" ");
                            VALIDCODE.add(types[0]);
                            UNDERLYINGCODE.put(types[0], co);
                            RELATE_STOCKMAP.put(types[0], new String[] { co });
                            allList.add(types[0]);
                            

                            
                            if (typeString.contains("WAR_OTHER")) {
                                STKTYPEMAP.put(types[0], SEC_TYPE_WARR);
                                StockInfo info = STOCK_INFO_MAP.get(types[0]);
                                if (info == null) {
                                    info = new StockInfo();
                                    STOCK_INFO_MAP.put(types[0], info);
                                }
                                info.setType(SEC_TYPE_WARR);
                            } else if (typeString.contains("CALL")) {
                            	
                                callList.add(types[0]);
                                STKTYPEMAP.put(types[0], SEC_TYPE_WARR);
                                UNDERLYINGDETIAL.put(types[0], SEC_TYPE_CALL);
                                StockInfo info = STOCK_INFO_MAP.get(types[0]);
                                if (info == null) {
                                    info = new StockInfo();
                                    STOCK_INFO_MAP.put(types[0], info);
                                }
                                info.setType(SEC_TYPE_CALL);
                                w++;
                            } else if (typeString.contains("PUT")) {
                                putList.add(types[0]);
                                STKTYPEMAP.put(types[0], SEC_TYPE_WARR);
                                UNDERLYINGDETIAL.put(types[0], SEC_TYPE_PUT);
                                StockInfo info = STOCK_INFO_MAP.get(types[0]);
                                if (info == null) {
                                    info = new StockInfo();
                                    STOCK_INFO_MAP.put(types[0], info);
                                }
                                info.setType(SEC_TYPE_PUT);
                                w++;
                            } else if (typeString.contains("WAR_INL")) {

                                inlineList.add(types[0]);
                                //STKTYPEMAP.put(types[0], SEC_TYPE_WAR_INL);
                                STKTYPEMAP.put(types[0], SEC_TYPE_WARR);
                                UNDERLYINGDETIAL.put(types[0], SEC_TYPE_WAR_INL);
                                StockInfo info = STOCK_INFO_MAP.get(types[0]);
                                if (info == null) {
                                    info = new StockInfo();
                                    info.setCode(types[0]);
                                    STOCK_INFO_MAP.put(types[0], info);
                                }
                                info.setType(SEC_TYPE_WAR_INL);
                                w++;
                            } else if (typeString.contains("BULL")) {
                                bullList.add(types[0]);
                                STKTYPEMAP.put(types[0], SEC_TYPE_CBBC);
                                UNDERLYINGDETIAL.put(types[0], SEC_TYPE_BULL);
                                if (types.length == 3 && types[2].equals("R")) {
                                    CBBC_RN_MAP.put(types[0], new Integer(SEC_TYPE_Bull_R));
                                } else if (types.length == 3 && types[2].equals("N")) {
                                    CBBC_RN_MAP.put(types[0], new Integer(SEC_TYPE_Bull_N));
                                }
                                StockInfo info = STOCK_INFO_MAP.get(types[0]);
                                if (info == null) {
                                    info = new StockInfo();
                                    STOCK_INFO_MAP.put(types[0], info);
                                }
                                info.setType(SEC_TYPE_BULL);
                                cbbc++;
                            } else if (typeString.contains("BEAR")) {
                                bearList.add(types[0]);
                                STKTYPEMAP.put(types[0], SEC_TYPE_CBBC);
                                UNDERLYINGDETIAL.put(types[0], SEC_TYPE_BEAR);
                                if (types.length == 3 && types[2].equals("R")) {
                                    CBBC_RN_MAP.put(types[0], new Integer(SEC_TYPE_BEAR_R));
                                } else if (types.length == 3 && types[2].equals("N")) {
                                    CBBC_RN_MAP.put(types[0], new Integer(SEC_TYPE_BEAR_N));
                                }
                                StockInfo info = STOCK_INFO_MAP.get(types[0]);
                                if (info == null) {
                                    info = new StockInfo();
                                    STOCK_INFO_MAP.put(types[0], info);
                                }
                                info.setType(SEC_TYPE_BEAR);
                                cbbc++;
                            }
                        }
                        if (allList.size() != 0) {
                            relatedMap.put("ALL", allList);
                        }
                        if (callList.size() != 0) {
                            relatedMap.put("CALL", callList);
                        }
                        if (putList.size() != 0) {
                            relatedMap.put("PUT", putList);
                        }
                        if (inlineList.size() != 0) {
                            relatedMap.put("WAR_INL", inlineList);
                        }
                        
                        if (bullList.size() != 0) {
                            relatedMap.put("BULL", bullList);
                        }
                        if (bearList.size() != 0) {
                            relatedMap.put("BEAR", bearList);
                        }
                        UNDERLYINGMAP.put(co, relatedMap);
                    }

                    StockInfo stockInfo_PY = STOCK_INFO_MAP.get(co);
                    if(stockInfo_PY.getType() == SEC_TYPE_STOCK) {
                    	STOCK_INFO_MAP_HK_PY_Search.put(co, stockInfo_PY);
                    	
                    }
                }
                
                return null;
            }
        }

        public String getField() {
            return null;
        }

    }

    class Formatter9 implements Formatter {

        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                ADR_LIST = string.split("\\|");
            }
            return null;
        }

        public String getField() {
            return null;
        }

    }

    class Formatter10 implements Formatter {

        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                String[] values = string.split("\\|");
                for (int i = 0; i < values.length; i++) {
                    String[] valuess = values[i].split(",", -1);
                    if (valuess.length <= 0) {
                        continue;
                    }
                    String stockCode = valuess[0];
                    String traName = "";
                    String simName = "";
                    String engName = "";
                    if (valuess.length == 2) {
                        traName = valuess[1];
                    } else if (valuess.length == 3) {
                        traName = valuess[1];
                        simName = valuess[2];
                    } else if (valuess.length >= 4) {
                        traName = valuess[1];
                        simName = valuess[2];
                        engName = valuess[3];
                    } else {
                        System.err.println("get name have some errors in DataLoadScreen's Formatter10. data = "
                                + values[i]);
                    }
                    StockInfo info = STOCK_INFO_MAP.get(stockCode);
                    if (info == null) {
                        info = new StockInfo();
                        STOCK_INFO_MAP.put(stockCode, info);
                    }
                    info.setTcName(traName);
                    info.setScName(simName);
                    info.setEnName(engName);
                    if (valuess.length >= 5) {
                        String pyName = valuess[4];
                        // System.out.println("stockCode : " + stockCode + ",pyName : " + pyName);
                        info.setPyName(pyName);
                        // String pyShortName = null;
                        // pyShortName = getShortName(pyName);
                        // info.setPyShortName(pyShortName);
                    }

                    Map<String, List<Screen>> fieldScreenMap = codeFieldScreenMap.get(stockCode);
                    if (fieldScreenMap == null) {
                        fieldScreenMap = new HashMap();
                        ((ConcurrentHashMap) codeFieldScreenMap).putIfAbsent(stockCode, fieldScreenMap);
                    }
                    List<Screen> screenList2 = fieldScreenMap.get("2");
                    if (screenList2 == null) {
                        screenList2 = new Vector<Screen>();
                        fieldScreenMap.put("2", screenList2);
                    }
                    screenList2.add(DataLoadScreen.this);

                    List<Screen> screenList3 = fieldScreenMap.get("3");
                    if (screenList3 == null) {
                        screenList3 = new Vector<Screen>();
                        fieldScreenMap.put("3", screenList3);
                    }
                    screenList3.add(DataLoadScreen.this);

                    List<Screen> screenList4 = fieldScreenMap.get("4");
                    if (screenList4 == null) {
                        screenList4 = new Vector<Screen>();
                        fieldScreenMap.put("4", screenList4);
                    }
                    screenList4.add(DataLoadScreen.this);

                    QuoteStruct quoteStruct = iqStorageController.getIQStorage(stockCode);
                    Map<String, Object> fieldVMap = quoteStruct.getFieldValueMap();
                    if (fieldVMap.get("2") == null)
                        fieldVMap.put("2", traName);
                    if (fieldVMap.get("3") == null)
                        fieldVMap.put("3", simName);
                    if (fieldVMap.get("4") == null)
                        fieldVMap.put("4", engName);
                }
                


            }
            return null;
        }

        public String getField() {
            return null;
        }

    }

    class Formatter11 implements Formatter {

        int codesN = 0;

        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                String[] values = string.split("\\|");

                if(Parameters.isClearDataload){
                    INDUSTRY_SC_LIST.clear();
                    INDUSTRY_TC_LIST.clear();
                    INDUSTRY_EN_LIST.clear();
                    INDUSTRY_LIST.clear();
                    INDUSTRY_CODE_LIST.clear();
                }
                for (int i = 0; i < values.length; i++) {
                    IndustryStruct industryStruct = new IndustryStruct();
                    String[] valuess = values[i].split(",");
                    String indCode = valuess[0];
                    String traName = valuess[1];
                    String simName = valuess[2];
                    String engName = valuess[3];
                    if (indCode.length() != 2) {
                        INDUSTRY_SC_LIST.add(simName);
                        INDUSTRY_TC_LIST.add(traName);
                        INDUSTRY_EN_LIST.add(engName);

                        INDUSTRY_LIST.add(indCode);

                        IndustryCode industryCode = new IndustryCode();
                        industryCode.setScName(simName);
                        industryCode.setTcName(traName);
                        industryCode.setEnName(engName);
                        industryCode.setCode(indCode);
                        INDUSTRY_CODE_LIST.add(industryCode);
                    }
                    String[] codeList = null;
                    if (valuess.length == 5) {
                        codeList = valuess[4].split(" ");
                        codesN = codesN + codeList.length;
                        INDUSTRY_CODES_MAP.put(indCode, codeList);
                        for (int j = 0; j < codeList.length; j++) {
                            INDUSTRY_CODE_MAP.put(codeList[j], indCode);
                            StockInfo info = STOCK_INFO_MAP.get(codeList[j]);
                            if (info == null) {
                                info = new StockInfo();
                                STOCK_INFO_MAP.put(codeList[j], info);
                            }
                            info.setIndustryCode(indCode);
                        }
                    }
                    industryStruct.setTraName(traName);
                    industryStruct.setSimName(simName);
                    industryStruct.setEngName(engName);
                    industryStruct.setCodeList(codeList);
                    INDUSTRY_MAP.put(indCode, industryStruct);
                }
            }
            return null;
        }

        public String getField() {
            return null;
        }

    }

    class Formatter12 implements Formatter {

        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                BLOCKTRADE = Long.valueOf(string);
                Util.changeBlockTradeNum(BLOCKTRADE);
            }
            return null;
        }

        public String getField() {
            return null;
        }

    }

//    class Formatter13 implements Formatter {
//
//        private Map<String, List<String>> tempFuture = new HashMap<String, List<String>>();
//
//        public Object formatData(String code, String field, Object value) {
//            if (value == null)
//                return null;
//            else {
//                String string = ((FieldInfoStruct) value).getValue();
//                if (string.trim().equals("")) {
//                    return null;
//                }
//                // System.err.println("Future month : " + string);
//                String[] values = string.split("\\$");
//                
//                for (int i = 0; i < values.length; i++) {
//                    String future = values[i].split(":")[0];
////                    if (!FUTURE_LIST.contains(future)) {
////                        FUTURE_LIST.add(future);
////                    }
//                    String monthDate = values[i].split(":")[1];
//                    String[] monthDates = monthDate.split("\\|");
//                    List<String> monthList = FUTURE_MAP.get(future);
//                    if (monthList == null) {
//                        monthList = tempFuture.get(future);
//                        if (monthList == null) {
//                            monthList = new ArrayList<String>();
//                        } else {
//                            tempFuture.remove(future);
//                        }
//                    }
//                    for (int j = 0; j < monthDates.length; j++) {
//                        String monthDi = monthDates[j].split("\\.")[1];
//                        if (monthDi.split("\\,").length == 2) {
//                            String month = monthDi.split("\\,")[0];
//                            String di = monthDi.split("\\,")[1];
//                            DECI_MAP.put(future, di);
//                            if (!monthList.contains(month))
//                                monthList.add(month);
//                        } else {
//                            String month = monthDi;
//                            if (!monthList.contains(month))
//                                monthList.add(month);
//                        }
//                    }
//
//                    if (future.equals("GLD") || future.equals("HKA") || future.equals("HLA") || future.equals("SWB")
//                            || future.equals("BCA") || future.equals("VHS") || future.equals("CUS")) {
//                        if (monthList.size() < 3) {
//                            tempFuture.put(future, monthList);
//                        } else {
//                            FUTURE_MAP.put(future, monthList);
//                        }
//                    } else {
//                        if (monthList.size() < 4) {
//                            tempFuture.put(future, monthList);
//                        } else {
//                            FUTURE_MAP.put(future, monthList);
//                        }
//                    }
//                }
//
//            }
//            return null;
//        }
//
//        public String getField() {
//            // TODO Auto-generated method stub
//            return null;
//        }
//
//    }

//    class Formatter15 implements Formatter {
//        public Object formatData(String code, String field, Object value) {
//            if (value == null)
//                return null;
//            else {
//                String string = ((FieldInfoStruct) value).getValue();
//                if (string.trim().equals("")) {
//                    return null;
//                }
//                String[] values = string.split("\\$");
//
//                for (int i = 0; i < values.length; i++) {
//                    String option = values[i].split(":")[0];
//                    if (!OPTION_LIST.contains(option)) {
//                        OPTION_LIST.add(option);
//                    }
//                    String monthDate = values[i].split(":")[1];
//                    String[] monthDates = monthDate.split("\\|");
//                    List<String> monthList = new ArrayList<String>();
//                    for (int j = 0; j < monthDates.length; j++) {
//                        String monthDi = monthDates[j].split("\\.")[1];
//                        if (monthDi.split("\\,").length == 2) {
//                            String month = monthDi.split("\\,")[0];
//                            String di = monthDi.split("\\,")[1];
//                            DECI_MAP.put(option, di);
//                            monthList.add(month);
//                        } else {
//                            String month = monthDi;
//                            monthList.add(month);
//                        }
//                    }
//                    OPTION_MAP.put(option, monthList);
//                }
//            }
//            return null;
//        }
//
//        public String getField() {
//            return null;
//        }
//
//    }

    class Formatter17 implements Formatter {

        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string0 = ((FieldInfoStruct) value).getValue();
                if (string0.trim().equals("")) {
                    return null;
                }
                String[] values = string0.split("\\|");
                if(Parameters.isClearDataload){
                    TRADING_DAY_LIST.clear();
                }
                for (int i = 0; i < values.length; i++) {
                    Date date = new Date(Long.parseLong(values[i]));
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
                    String string = sdf.format(date);
                    TRADING_DAY_LIST.add(string);
                    // System.out.println(string);
                }
                
    			Collections.sort(TRADING_DAY_LIST);
    			
//                if (TRADING_DAY_LIST.size() >= 6) {
//                    String TRADINGDAY_HK = TRADING_DAY_LIST.get(TRADING_DAY_LIST.size() - 6);
//					
//					if(Parameters.NotFreeAHDate != null && Parameters.NotFreeAHDate.length() > 0) {
//	                	// AH_NOT_FREE_VALID_DAY = Parameters.NotFreeAHDate;  //20181201
//                	
//	                	if(Parameters.NotFreeAHDate.compareTo(TRADINGDAY_HK)  <= 0) {
//	                		NOT_FREE_AH = true;
//	                	}else {
//	                		NOT_FREE_AH = false;
//	                	}
//                	}	
//                }

            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }

    }

    class Formatter18 implements Formatter {

        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                String[] values = string.split("\\|");
                for (int i = 0; i < values.length; i++) {
                    String valueString = values[i];
                    String[] valuess = valueString.split(",");
                    String typeKey = valuess[0];
                    String codeKey = valuess[1];
                    String amOpen;
                    String amClose;
                    String cutOff;
                    String pmOpen;
                    String pmClose;
                    if (valuess.length == 7) {
                        amOpen = valuess[2];
                        amClose = valuess[3];
                        cutOff = valuess[4];
                        pmOpen = valuess[5];
                        pmClose = valuess[6];
                    } else {
                        amOpen = "";
                        amClose = "";
                        cutOff = "";
                        pmOpen = "";
                        pmClose = "";
                    }
                    Map<String, TradingTimeInfo> map = TRADING_TIME_MAP.get(typeKey);

                    if (map == null) {
                        map = new HashMap<String, TradingTimeInfo>();
                        TRADING_TIME_MAP.put(typeKey, map);
                    }

                    TradingTimeInfo info = map.get(codeKey);

                    if (info == null) {
                        info = new TradingTimeInfo();
                        map.put(codeKey, info);
                    }
                    if (!cutOff.equals("")) {
                        STOCK_DEF_CUTOFF = cutOff;
                    }
                    info.setAmOpen(amOpen);
                    info.setAmClose(amClose);
                    info.setCutOff(cutOff);
                    info.setPmOpen(pmOpen);
                    info.setPmClose(pmClose);
                }

            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }

    }

    class Formatter19 implements Formatter {

        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                String[] values = string.split("\\|");
                if(Parameters.isClearDataload){
                    ETF_LIST.clear();
                }
                for (int i = 0; i < values.length; i++) {
                    // STKTYPEMAP.put(values[i], new Integer(SEC_TYPE_STOCK));
                    ETF_LIST.add(values[i]);
                    StockInfo info = STOCK_INFO_MAP.get(values[i]);
                    if (info == null) {
                        info = new StockInfo();
                        STOCK_INFO_MAP.put(values[i], info);
                    }
                    info.setType(SEC_TYPE_STOCK);

                }
            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }

    }


    class Formatter25 implements Formatter {

        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                // System.out.println("ForexCodeList = " + string);

                if (string.trim().equals("")) {
                    return null;
                }
                String[] values = string.split("\\$");
                for (int i = 0; i < values.length; i++) {
                    String[] codeName = values[i].split(":");
                    try {
                        String tipsCode = codeName[0];
                        String tipsName = codeName[1];
                        TIPS_NAME_MAP.put(tipsCode, tipsName);
                    } catch (ArrayIndexOutOfBoundsException e) {
                        // TODO: handle exception
                        System.out.println("TIPS ArrayIndexOutOfBoundsException : " + values[i]);
                    }
                }
            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }

    }


    class Formatter29 implements Formatter {
        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();

                if (string.trim().equals("")) {
                    return null;
                }
                String[] values = string.split("&&");
                Set<String> engList = new LinkedHashSet<String>();
                Set<String> scList = new LinkedHashSet<String>();
                Set<String> tcList = new LinkedHashSet<String>();
                ISSUMAP.put(ResManager.ENG, engList);
                ISSUMAP.put(ResManager.TC, tcList);
                ISSUMAP.put(ResManager.SC, scList);
                for (int i = 0; i < values.length; i++) {
                    String[] names = values[i].split(",");
                    if (names != null && names.length == 3) {

                        String engName = names[0];
                        String scName = names[1];
                        String tcName = names[2];
                        engList.add(engName);
                        scList.add(scName);
                        tcList.add(tcName);

                    }
                }

            }
            return null;
        }

        public String getField() {
            return null;
        }
    }

    class Formatter31 implements Formatter {

        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                try {
                    String values[] = StringUtil.buildCsvArray(string);
                    if (values != null && values.length != 0) {
                        for (int i = 0; i < values.length; i++) {
                            String[] links = values[i].split(",");

                            String urlKey = links[0];
                            IEInfoStruct struct = URL_INFO_MAP.get(urlKey);
                            if (struct == null) {
                                struct = new IEInfoStruct(links);
                                URL_INFO_MAP.put(urlKey, struct);
                            }
                        }
                    }
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }

            }
            return null;
        }

        public String getField() {
            return null;
        }

    }

    class FormatterRFR implements Formatter {
        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();

                if (string.trim().equals("")) {
                    return null;
                }
                RISK_FREE_VALUE = string.trim();

            }
            return null;
        }

        public String getField() {
            return null;
        }
    }
    
    public static boolean isalreadyInList( List<IndexBaseInfo> screenList, IndexBaseInfo indexInfo ){
        boolean isalreadyInList = false;
        if(screenList != null){
            for(IndexBaseInfo info:screenList){
                if(indexInfo.isSame4Filter(info)){
                    isalreadyInList = true;
                    break;
                }
            }
        }
        
        return isalreadyInList;
    }
    
    class Formatter36 implements Formatter {
        public Object formatData(String code, String field, Object value) {
            // System.err.println("Formatter36 is called!!!!");
            IQClient.printDataLoading("Formatter36 is called!");
            //Chart3_Forex_TVB
//            final String Chart3_Forex_TVB_Flag = "= - ";
//            final String Chart3_Forex_TVB_Flag_temp = "__AA_";
//            //Chart3_TR_TVB
//            final String Chart3_Forex_TVB_RR_Flag = "=RR - ";//=RR - 
//            final String Chart3_Forex_TVB_Flag_RR_temp = "RR__BB_";
            
            		
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                
                
                		
                IQClient.printDataLoading("From ASA, Screen List value1=" + string + "\n\n");
				// IQClient.printDataLoading("From ASA sql");
               // System.err.println(string);
                String screenListFromCfg = ResManager.getInstance().getSystemCfg("ScreenList");
               // System.err.println("screenListFromCfg=" + screenListFromCfg);
                IQClient.printDataLoading("From screenListFromCfg, screenListFromCfg=" + screenListFromCfg + "\n\n"); 
                if(screenListFromCfg != null && screenListFromCfg.trim().length() > 0){
                	string = screenListFromCfg;
                }
                
                IQClient.printDataLoading("From ASA and cfg, Screen List value2=" + string + "\n\n");
                IQClient.printDataLoading("Final ASA sql");
				//System.err.println(string);
                
//                string = string.replaceAll(Chart3_Forex_TVB_RR_Flag, Chart3_Forex_TVB_Flag_RR_temp);
//				string = string.replaceAll(Chart3_Forex_TVB_Flag, Chart3_Forex_TVB_Flag_temp);
				
				
                String[] products = string.split(":");
                String productName = products[0];
                String productInfo = products[1];
                String[] screens = productInfo.split("#");

                for (int i = 0; i < screens.length; i++) {
                    List<IndexBaseInfo> indexInfoList = new ArrayList<IndexBaseInfo>();
                    String screenInfoTotal = screens[i];

                    String[] screenInfos = screenInfoTotal.split("@");
                    String screenName = screenInfos[0];
                    String screenInfo = screenInfos[1];
                    String[] levels = screenInfo.split("\\$"); // level

                    
                    List<IndexBaseInfo> screenList = INDEX_BASE_INFO_MAP.get(screenName);
                    for (int k = 0; k < levels.length; k++) {
                        String levelInfoTotal = levels[k];
                        String[] levelInfos = levelInfoTotal.split("=");
                        String levleName = levelInfos[0];
                        String levleInfo = levelInfos[1];

                        String[] indexs = levleInfo.split(",");// should be common
                        for (int j = 0; j < indexs.length; j++) {
                            IndexBaseInfo indexInfo = new IndexBaseInfo();
                            String posString = indexs[j];
                            
                            String[] names = posString.split("\\|");// variable name should be changed later.
                            

                            
                            if(names!= null && names.length >= 5) {
	                            String posInfo = names[0];
	                            String indexCode = names[1];
	                            String tcName = names[2];
	                            String scName = names[3];
	                            String enName = names[4];
	                            
	                            indexInfo.setLevel(levleName);
	                            indexInfo.setPosition(posInfo);
	                            indexInfo.setCode(indexCode);
	                            indexInfo.setFullTcName(tcName);
	                            indexInfo.setFullScName(scName);
	                            indexInfo.setFullEnName(enName);
	                            
	                            if(!isalreadyInList(screenList,indexInfo) || !Parameters.isClearDataload){
	                                indexInfoList.add(indexInfo);
	                            }
                            } 
                        }

                    }// END OF LEVEL

                    java.util.Collections.sort(indexInfoList);

                    
                    if (screenList != null) {
                        screenList.addAll(0, indexInfoList);
                    } else {
                        screenList = indexInfoList;
                    }
                    INDEX_BASE_INFO_MAP.put(screenName, screenList);
                    IQClient.printDataLoading("screenName=" + screenName + "\t screen List=" + screenList);
                    
                    
                    // list = INDEX_BASE_INFO_MAP.get(screenName);

                    // handle dual future screen. is it same to future price depth
                }// end of loop for Screens

                mergeTVBChart();
                mergeTVBChart_TV3();
                copyHandle(FuturesPriceDepth_ScreenList, DualFuturesQuote_ScreenList);
                copyHandle(FuturesPriceDepth_ScreenList, FuturesQuote_ScreenList);

            }
            
      //      System.out.println("-------------------------------------------------------------"); 
            return null;
        }

        /** If TVB model and has AShareAccessRight, will combine "Chart" and "ChartTVB" screen list for "Chart type" */
        //    public static boolean isalreadyInList( List<IndexBaseInfo> screenList, IndexBaseInfo indexInfo ){
        private void mergeTVBChart() {
            if (AccessRightController.getInstance().isTVB_Mode()
                    && AccessRightController.getInstance().isHaveAShareAccessRight()) {
            	
                List<IndexBaseInfo> chartList = INDEX_BASE_INFO_MAP.get("Chart");
                List<IndexBaseInfo> chartTVBList = INDEX_BASE_INFO_MAP.get("Chart_TVB");
                
                List<IndexBaseInfo> chartTVBList_gi = INDEX_BASE_INFO_MAP.get("Chart3_GI_TVB");
                List<IndexBaseInfo> chartTVBList_forex = INDEX_BASE_INFO_MAP.get("Chart3_Forex_TVB");
                
                List<IndexBaseInfo> chartTVBList_tr = INDEX_BASE_INFO_MAP.get("Chart3_TR_TVB");
                
                if (chartList != null && chartTVBList != null) {
                    for(IndexBaseInfo indexInfo:chartTVBList){
                        if(!isalreadyInList(chartList,indexInfo) ||!Parameters.isClearDataload){
                            chartList.add(indexInfo);
                        }
                    }
//                    if (chartList == null || !chartList.contains(chartTVBList)) {
//                        chartList.addAll(chartTVBList);
//                    }
                    
                }
                

                
//                if (chartList != null && chartTVBList_gi != null) {
//                    for(IndexBaseInfo indexInfo:chartTVBList_gi){
//                        if(!isalreadyInList(chartList,indexInfo) ||!Parameters.isClearDataload){
//                            chartList.add(indexInfo);
//                        }
//                    }
//                }
//                
//                if (chartList != null && chartTVBList_forex != null) {
//                    for(IndexBaseInfo indexInfo:chartTVBList_forex){
//                        if(!isalreadyInList(chartList,indexInfo) ||!Parameters.isClearDataload){
//                            chartList.add(indexInfo);
//                        }
//                    }
//                }
//                
//                if (chartList != null && chartTVBList_tr != null) {
//                    for(IndexBaseInfo indexInfo:chartTVBList_tr){
//                        if(!isalreadyInList(chartList,indexInfo) ||!Parameters.isClearDataload){
//                            chartList.add(indexInfo);
//                        }
//                    }
//                }
                
            }
        }

        private void mergeTVBChart_TV3() {
            List<IndexBaseInfo> chartList = INDEX_BASE_INFO_MAP.get("Chart");
        	List<IndexBaseInfo> chartList_TV3 = INDEX_BASE_INFO_MAP.get(ChartCode_Name_TV3);
        	if(chartList_TV3 == null) {
        		chartList_TV3 = new ArrayList<IndexBaseInfo>(); 
        		INDEX_BASE_INFO_MAP.put(ChartCode_Name_TV3, chartList_TV3);
        	}
        	
            if(Parameters.isClearDataload){
            	chartList_TV3.clear();
            	FOREX_LIST.clear();
            	FOREX_Mondey_LIST.clear();
            }

            
            if (chartList != null ) {
                for(IndexBaseInfo indexInfo:chartList){
                    if(!isalreadyInList(chartList_TV3,indexInfo) ||!Parameters.isClearDataload){
                    	chartList_TV3.add(indexInfo);
                    }
                }
            }

            if (AccessRightController.getInstance().isTVB3_Mode()) {
                List<IndexBaseInfo> chartTVBList_gi = INDEX_BASE_INFO_MAP.get("Chart3_GI_TVB");
                List<IndexBaseInfo> chartTVBList_forex = INDEX_BASE_INFO_MAP.get("Chart3_Forex_TVB");
                
                List<IndexBaseInfo> chartTVBList_tr = INDEX_BASE_INFO_MAP.get("Chart3_TR_TVB");
                
                
                if (chartList_TV3 != null && chartTVBList_gi != null) {
                    for(IndexBaseInfo indexInfo:chartTVBList_gi){
                        if(!isalreadyInList(chartList_TV3,indexInfo) ||!Parameters.isClearDataload){
                        	chartList_TV3.add(indexInfo);
                        	FOREX_LIST.add(indexInfo.getCode());
                        }
                    }
                }
                
                if (chartList_TV3 != null && chartTVBList_forex != null) {
                    for(IndexBaseInfo indexInfo:chartTVBList_forex){
                        if(!isalreadyInList(chartList_TV3,indexInfo) ||!Parameters.isClearDataload){
                        	chartList_TV3.add(indexInfo);
                        	FOREX_LIST.add(indexInfo.getCode());
                        	FOREX_Mondey_LIST.add(indexInfo.getCode());
                        }
                    }
                }
                
                if (chartList_TV3 != null && chartTVBList_tr != null) {
                    for(IndexBaseInfo indexInfo:chartTVBList_tr){
                        if(!isalreadyInList(chartList_TV3,indexInfo) ||!Parameters.isClearDataload){
                        	chartList_TV3.add(indexInfo);
                        	FOREX_LIST.add(indexInfo.getCode());
                        }
                    }
                }
                
            }
                	
        }        
        
        
        private void copyHandle(String fromScreen, String toScreen) {
            List<IndexBaseInfo> fromList = INDEX_BASE_INFO_MAP.get(fromScreen);
            List<IndexBaseInfo> toList = INDEX_BASE_INFO_MAP.get(toScreen);

            if (fromList != null && toList == null) {
                toList = new ArrayList<IndexBaseInfo>();
                for (IndexBaseInfo info : fromList) {
                    String code = info.getCode();
                    if (!com.etnet.ui.formatter.Util.isNumeric(code)) {
                        toList.add(info);
                    }
                }
                INDEX_BASE_INFO_MAP.put(toScreen, toList);
                IQClient.printDataLoading("copyHandle from  FuturesPriceDepth_ScreenList, DualFuturesQuote_ScreenList");
                IQClient.printDataLoading("In copyHandle, list.size=" + toList.size());
            } else if (fromList != null && toList != null) {
                toList.clear();
                for (IndexBaseInfo info : fromList) {
                    String code = info.getCode();
                    if (!com.etnet.ui.formatter.Util.isNumeric(code)) {
                        toList.add(info);
                    }
                }
                INDEX_BASE_INFO_MAP.put(toScreen, toList);
            }
            return;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }
    }

    class Formatter37 implements Formatter {
        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                // System.err.println("Future month : " + string);
                String[] values = string.split("\\$");
                for (int i = 0; i < values.length; i++) {
                    String future = values[i].split(":")[0];
                    String monthDate = values[i].split(":")[1];
                    String[] monthDates = monthDate.split("\\|");
                    List<String> monthList = new ArrayList<String>();

                    for (int j = 0; j < monthDates.length; j++) {
                        String monthDi = monthDates[j].split("\\.")[1];
                        if (monthDi.split("\\,").length == 2) {
                            String month = monthDi.split("\\,")[0];
                            String di = monthDi.split("\\,")[1];
                            DECI_MAP_FROM_ASA.put(future, di);
                            // /** GLI is the t+1 name for GLD, need for Future t+1 */
                            // if (future.equals("GLD")) {
                            // DECI_MAP_FROM_ASA.put("GLI", di);
                            // DECI_MAP_FROM_ASA.put("GL1", di);
                            // }
                            // System.err.println("ASA future=" + future + "\t di=" + di);
                            IQClient.printDataLoading("In Formatter37 ,ASA future=" + future + "\t month=" + month
                                    + "\t di=" + di);
                            monthList.add(month);
                        } else {
                            String month = monthDi;
                            monthList.add(month);
                        }
                    }

                    if (monthList.size() > 0) {
                        FUTURE_MONTH_MAP_FROM_ASA.put(future, monthList);
                        IQClient
                                .printDataLoading("In Formatter37 , ASA future=" + future + "\t monthList=" + monthList);
                        // System.err.println("ASA future=" + future + "\t monthList=" + monthList);
                    }

                }// end of for

                // To handle stock future
                boolean isOption = false;
                futureOptionListHandler(FUTURE_MONTH_MAP_FROM_ASA, DataLoadScreen.FuturesQuote_ScreenList, isOption);
                futureOptionListHandler(FUTURE_MONTH_MAP_FROM_ASA, DataLoadScreen.DualFuturesQuote_ScreenList, isOption);
            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            // FUTURE_MONTH_MAP_FROM_ASA.put(future, monthList);
            return null;
        }

    }

    class Formatter38 implements Formatter {
        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }

                IQClient.printDataLoading("In Formatter38 ,  value" + string);
                // System.err.println("In Formatter38 ,  string" + string);

                String[] values = string.split("\\$");
                for (int i = 0; i < values.length; i++) {
                    String option = values[i].split(":")[0];
                    // if (!OPTION_LIST.contains(option)) {
                    // OPTION_LIST.add(option);
                    // }
                    String monthDate = values[i].split(":")[1];
                    String[] monthDates = monthDate.split("\\|");
                    List<String> monthList = new ArrayList<String>();
                    for (int j = 0; j < monthDates.length; j++) {
                        String monthDi = monthDates[j].split("\\.")[1];
                        if (monthDi.split("\\,").length == 2) {
                            String month = monthDi.split("\\,")[0];
                            String di = monthDi.split("\\,")[1];

                            if (Parameters.isTest_3dp) {
                                if ("2".equalsIgnoreCase(di)) { // Added by Rocky for 3dp of strike price of Option
                                    di = "3";
                                }
                            }

                            DECI_MAP_FROM_ASA.put(option, di);
                            // System.err.println("ASA option=" + option + "\t monthList=" + di);
                            monthList.add(month);

                            IQClient.printDataLoading("In Formatter38 ,ASA option=" + option + "\t month=" + month
                                    + "\t di=" + di);
                        } else {
                            String month = monthDi;
                            monthList.add(month);
                        }
                    }
                    OPTION_MONTH_MAP_FROM_ASA.put(option, monthList);
                    IQClient.printDataLoading("In Formatter38 , ASA option=" + option + "\t monthList=" + monthList);

                }

                // To handle stock option
                boolean isOption = true;
                futureOptionListHandler(OPTION_MONTH_MAP_FROM_ASA, DataLoadScreen.OptionsQuote_ScreenList, isOption);
            }
            return null;
        }

        public String getField() {
            return null;
        }

    }

    // To handle Stock future: abstract Stock Future from Future Month List
    synchronized public void futureOptionListHandler(Map<String, List<String>> monthListMap, String screenID,
            boolean isOption) {
        // FUTURE_LIST.add(future);//Future code.

        // public final static String FuturesQuote_ScreenList = "FuturesQuote";
        // public final static String FuturesPriceDepth_ScreenList = "FuturesPriceDepth";
        // public final static String OptionsQuote_ScreenList = "OptionsQuote";

        // System.err.println("futureListHandlerbyMonthList is called!!!");

        // Iterator iter = FUTURE_MONTH_MAP_FROM_ASA.entrySet().iterator(); //Map<String, List<String>>
        Iterator iter = monthListMap.entrySet().iterator();
        ArrayList<String> futureOptionCodelist = new ArrayList<String>();
        // Step 1: get the future list from the future month list
        while (iter.hasNext()) {
            Map.Entry entry = (Map.Entry) iter.next();
            String future = (String) entry.getKey();
            futureOptionCodelist.add(future);
        }

        // Step 2: Sort the future list
        Collections.sort(futureOptionCodelist);

        IQClient.printDataLoading("screenID= " + screenID);
        IQClient.printDataLoading("futureOptionCodelist=" + futureOptionCodelist);

        ArrayList<String> stockFutureScreenlist = new ArrayList<String>();

        // List<IndexBaseInfo> existingList = INDEX_BASE_INFO_MAP.get(this.FuturesQuote_ScreenList);
        List<IndexBaseInfo> existingList = INDEX_BASE_INFO_MAP.get(screenID);
        List<IndexBaseInfo> indexInfoList = new ArrayList<IndexBaseInfo>();
        // Step 3: make the screen list( for drop-down List) for future screen
        for (String futureOptionCode : futureOptionCodelist) {
            // String underlyingCode = Util.getFutureUnderlying(stockFutureCode);
            String underlyingCode = null;
            if (isOption) {
                underlyingCode = Util.getOptionUnderlying(futureOptionCode);
            } else {
                underlyingCode = Util.getFutureUnderlying(futureOptionCode);
            }

            IQClient.printDataLoading("isOption=" + isOption + "\t futureOptionCode= " + futureOptionCode
                    + "\t underlyingCode=" + underlyingCode);

            // SingleFutureListInfo info = new SingleFutureListInfo();
            // info.setCode(str);
            if (com.etnet.ui.formatter.Util.isNumeric(underlyingCode)) {
                String enName = makeFutureOptionName(futureOptionCode, underlyingCode, ResManager.ENG, screenID);
                String scName = makeFutureOptionName(futureOptionCode, underlyingCode, ResManager.SC, screenID);
                String tcName = makeFutureOptionName(futureOptionCode, underlyingCode, ResManager.TC, screenID);
                Integer stockCode = Integer.parseInt(underlyingCode);

                String posInfo = "1";
                String levleName = "1";

                IndexBaseInfo indexInfo = new IndexBaseInfo();
                indexInfo.setLevel(levleName);
                indexInfo.setPosition(posInfo);
                indexInfo.setCode(futureOptionCode);
                indexInfo.setFullTcName(tcName);
                indexInfo.setFullScName(scName);
                indexInfo.setFullEnName(enName);
                indexInfo.setUnderlyingStockCode(stockCode);

                // step 4: handle reconnection issue of duplicated items
                if (existingList == null || !existingList.contains(indexInfo)) {
                    indexInfoList.add(indexInfo);
                    // System.err.println("indexInfo= " + indexInfo.toString());
                }
            } else {
                IQClient.printDataLoading("isOption=" + isOption + "\t WARN: futureOptionCode= " + futureOptionCode
                        + "\t underlyingCode=" + underlyingCode);
            }
        }// end of for stockFutureList

        Collections.sort(indexInfoList, new IndexBaseInfo.SortByStockCode());

        if (existingList != null) {
            // System.err.println("Original size =" + existingList.size());
            existingList.addAll(indexInfoList);
        } else {
            existingList = indexInfoList;
        }

        INDEX_BASE_INFO_MAP.put(screenID, existingList);
        // System.err.println("screenID=" + screenID + "\t current size =" + existingList.size());// Added to the end.
        // INDEX_BASE_INFO_MAP.put(this.s, indexInfoList);
    }

    // stockFutureCode,underlyingCode
    private String makeFutureOptionName(String stockCode, String underlyingCode, int language, String screenID) {
        String name = StaticDataController.getSecName(underlyingCode, language);
        final String SEPARTOR = "-";

        String grammarWordLink = "";
        if (language == ResManager.ENG) {
            grammarWordLink = " ";// There is a space between English words; this is a common grammar
        }

        String futureWord = ResManager.getText("FuturesScreen.futureName", language);

        if (screenID.equalsIgnoreCase(this.OptionsQuote_ScreenList)) {
            futureWord = ResManager.getText("OptionsScreen.optionName", language);
        }

        String stockFutureNameInScreen = com.etnet.ui.formatter.Util
                .formatDecimal((Double.parseDouble(underlyingCode)), "00000")
                + " " + stockCode + " " + SEPARTOR + " " + name;

        stockFutureNameInScreen += grammarWordLink + futureWord;

        return stockFutureNameInScreen;
    }

    public CommandController getCommandController() {
        // TODO Auto-generated method stub
        return null;
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public void setTCPConnectController(TCPConnectController tcpConnectController) {
        this.tcpConnectController = tcpConnectController;
    }

    // Edited By Kenneth, For AHFT
    class Formatter39 implements Formatter {
        public Object formatData(String code, String field, Object value) {
            // System.err.println("Formatter39 is called!!!!");
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }

                // System.out.println(string.trim());

                IQClient.printDataLoading("In Formatter39 ,  AHFT value=" + string);
                String[] ahft = string.split("#");
                for (int i = 0; i < ahft.length; i++) {

                    String info = ahft[i];

                    String[] infos = info.split("\\|");
                    if (infos.length >= 3) {
                        String t_Stock = infos[0];
                        String t1_Stock = infos[1];
                        IQClient.printDataLoading("In Formatter39, t_Stock=" + t_Stock + "\t t1_Stock=" + t1_Stock);

                        AHFT_MAP.put(t_Stock, t1_Stock);
                        AHFT_VALUE_MAP.put(t1_Stock, t_Stock);
                    }
                }// end of loop for AH mapping

            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }
    }

    public static String getAHFTCode(String indexCode) {
        // For Test

        // if(indexCode== null) return null;
        // if (indexCode.equalsIgnoreCase("HSI") || indexCode.equalsIgnoreCase("MCH"))
        // return "HHI";
        // else
        // return null;

        // End For Test

        // if ((AHFT_MAP.size() == 0) || (AHFT_MAP.get(indexCode) == null)) {
        // return null;
        // }

        return AHFT_MAP.get(indexCode);

    }

    // if indexCode = HS1, then return true;
    public static boolean isAHFTIndex(String indexCode) {
        // For Test
        // if (indexCode == null)
        // return false;
        // if (indexCode.equalsIgnoreCase("HS1"))
        // return true;
        // else
        // return false;
        // End For Test

        // System.err.println("in DataLoadScreen-->isAHFTIndex, incoming_code=" + indexCode +"\t is T+1_Code=" +
        // AHFT_MAP.containsValue(indexCode));
        //
        // boolean bRet = false;
        // if ((indexCode == null) || (AHFT_MAP.size() == 0)) {
        // // return false;
        // bRet = false;
        // } else {
        // bRet = AHFT_MAP.containsValue(indexCode);
        // }

        String t1_code = AHFT_VALUE_MAP.get(indexCode);
        return t1_code != null;
    }

    // rocky, it should be changed.
    public static String getAHFTKeyByValue(String indexCode) {
        return AHFT_VALUE_MAP.get(indexCode);
    }

    public static String getDTDCHShareCode(String HCode) {
        return DTDC_VALUE_MAP.get(HCode);
    }

    public static String getDTDCAShareCode(String ACode) {
        return DTDC_MAP.get(ACode);
    }

    public static List<String> getDTDCACodeList() {
        List<String> codeList = new ArrayList<String>();
        codeList.addAll(DTDC_VALUE_MAP.keySet());
        return codeList;
    }

    public static List<String> getDTDCCodeList() {
        List<String> codeList = new ArrayList<String>();
        codeList.addAll(DTDC_MAP.keySet());
        return codeList;
    }

    // End Edited

    class Formatter40 implements Formatter {
        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }

                IQClient.printDataLoading("In Formatter40,  AHFT value=" + string);

                String[] dtdc = string.split("#");
                for (int i = 0; i < dtdc.length; i++) {

                    String info = dtdc[i];

                    String[] infos = info.split("\\|");
                    if (infos.length >= 4) {
                        String aStock = infos[0];
                        String hStock = infos[2];
                        DTDC_MAP.put(aStock, hStock);
                        DTDC_VALUE_MAP.put(hStock, aStock);
                    }
                }// end of loop for AH mapping

            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }
    }

    class Formatter41 implements Formatter {// Same format with 14
        public Object formatData(String code, String field, Object value) {
            // System.err.println(".....Formatter41 is called!" + "\t code =" + code +"\t field=" + field +"\t value=" +
            // value.toString());

            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();

                // System.err.println(" fid=" + field);
                // System.err.println(" value=" + string);
                IQClient.printDataLoading("In Formatter41,  FUTURE_RELATED_LIST value=" + string);

                if (string.trim().equals("")) {
                    return null;
                }
                String[] values = string.split("\\$");
                for (int i = 0; i < values.length; i++) {
                    String v = values[i].split(":")[0];
                    String[] keys = values[i].split(":")[1].split("\\|");
                    DECI_RELATED_MAP_FROM_ASA.put(v, keys);

                    IQClient.printDataLoading("In Formatter41, in  DECI_RELATED_MAP_ASA:" + "\t key = " + v
                            + "\t Values=" + Arrays.asList(keys));

                    for (int j = 0; j < keys.length; j++) {
                        FUTURE_UNDERLYING_MAP_FROM_ASA.put(keys[j], v);
                    }
                }
            }
            return null;
        }

        public String getField() {
            return null;
        }

    }

    class Formatter42 implements Formatter {// Same format with 16

        public Object formatData(String code, String field, Object value) {
            // System.err.println("Formatter42 is called!");
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                IQClient.printDataLoading("In Formatter42,  OPTION_RELATED_LIST_FROM_ASA  value=" + string);
                String[] values = string.split("\\$");
                for (int i = 0; i < values.length; i++) {
                    String v = values[i].split(":")[0];
                    String[] keys = values[i].split(":")[1].split("\\|");
                    DECI_RELATED_MAP_FROM_ASA.put(v, keys);
                    IQClient.printDataLoading("In Formatter42, in  DECI_RELATED_MAP_FROM_ASA:" + "\t key = " + v
                            + "\t Values=" + Arrays.asList(keys));
                    for (int j = 0; j < keys.length; j++) {
                        OPTION_UNDERLYING_MAP_FROM_ASA.put(keys[j], v);
                    }
                }
            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }

    }

    /***/
    class Formatter60 implements Formatter {// Same format with 16

        public Object formatData(String code, String field, Object value) {
            // System.err.println("Formatter42 is called!");
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                IQClient.printDataLoading("In Formatter60, value=" + string);
                String[] values = string.split("\\|");
                for (String codeInfo : values) {
                    String[] info = codeInfo.split(",", -1);
                    if (info.length <= 0) {
                        continue;
                    }
                    String ACode = info[0];
                    if (!ACode.contains(".")) {
                        continue;
                    }
                    String ACodeTrim = ACode.split("\\.")[1];
                    String target = info[1];
                    VALIDCODE.add(ACodeTrim);
                    STKTYPEMAP.put(ACode, SEC_TYPE_STOCK);
//                    if (!target.equals("A")) {
//                        System.err.println("Format60 : " + ACode);
//                    }

                    StockInfo infoS = SH_SHARE_STOCK_INFO_MAP.get(ACode);
                    // StockInfo infoS = STOCK_INFO_MAP.get(ACode);
                    if (infoS == null) {
                        infoS = new StockInfo();
                        SH_SHARE_STOCK_INFO_MAP.put(ACode, infoS);
                        // STOCK_INFO_MAP.put(ACode, infoS);
                    }

                    String traName = "";
                    String simName = "";
                    String engName = "";
                    if (info.length == 3) {
                        traName = info[2];
                    } else if (info.length == 4) {
                        traName = info[2];
                        simName = info[3];
                    } else if (info.length >= 5) {
                        traName = info[2];
                        simName = info[3];
                        engName = info[4];
                    } else {
                        System.err.println("get name have some errors in DataLoadScreen's Formatter60. data = "
                                + codeInfo);
                    }
                    infoS.setTcName(traName);
                    infoS.setScName(simName);
                    infoS.setEnName(engName);
                    infoS.setType(SEC_TYPE_STOCK);
                    if (info.length >= 6) {
                        String pyName = info[5];
                        // System.out.println("stockCode : " + stockCode + ",pyName : " + pyName);
                        infoS.setPyName(pyName);
                        // String pyShortName = null;
                        // pyShortName = getShortName(pyName);
                        // info.setPyShortName(pyShortName);
                    }
                    Map<String, List<Screen>> fieldScreenMap = codeFieldScreenMap.get(ACode);
                    if (fieldScreenMap == null) {
                        fieldScreenMap = new HashMap();
                        ((ConcurrentHashMap) codeFieldScreenMap).putIfAbsent(ACode, fieldScreenMap);
                    }
                    List<Screen> screenList2 = fieldScreenMap.get("2");
                    if (screenList2 == null) {
                        screenList2 = new Vector<Screen>();
                        fieldScreenMap.put("2", screenList2);
                    }
                    screenList2.add(DataLoadScreen.this);

                    List<Screen> screenList3 = fieldScreenMap.get("3");
                    if (screenList3 == null) {
                        screenList3 = new Vector<Screen>();
                        fieldScreenMap.put("3", screenList3);
                    }
                    screenList3.add(DataLoadScreen.this);

                    List<Screen> screenList4 = fieldScreenMap.get("4");
                    if (screenList4 == null) {
                        screenList4 = new Vector<Screen>();
                        fieldScreenMap.put("4", screenList4);
                    }
                    screenList4.add(DataLoadScreen.this);

                    QuoteStruct quoteStruct = iqStorageController.getIQStorage(ACode);
                    Map<String, Object> fieldVMap = quoteStruct.getFieldValueMap();
                    if (fieldVMap.get("2") == null)
                        fieldVMap.put("2", traName);
                    if (fieldVMap.get("3") == null)
                        fieldVMap.put("3", simName);
                    if (fieldVMap.get("4") == null)
                        fieldVMap.put("4", engName);

                }
            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }

    }

    class Formatter61 implements Formatter {// Same format with 16
        public Object formatData(String code, String field, Object value) {
            // System.err.println("Formatter42 is called!");
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                IQClient.printDataLoading("In Formatter61, value=" + string);
                String[] values = string.split("\\|");
                if(Parameters.isClearDataload){
                    SH_Share_ConState_HList.clear();
                    SH_Share_ConState_AList.clear();
                }
                for (String codeInfo : values) {
                    String[] infos = codeInfo.split(",");
                    String AShareCode = infos[0];
                    String AShareType = infos[1];
                    String connectType = infos[2];
                    if (AShareType.equals("HKEX")) {
                        SH_Share_ConState_HList.add(AShareCode);
                    } else if (AShareType.equals("SSE")) {
                        SH_Share_ConState_AList.add(AShareCode);
                    } else {
                        // System.err.println("Formatter61 DataMissing : " + codeInfo);
                    }
                    Boolean connected = null;
                    if (connectType.equals("C")) {
                        connected = true;
                    } else if (connectType.equals("E")) {
                        connected = false;
                    }
                    SH_Share_Connect_States_map.put(AShareCode, connected);
                }
            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }

    }

    class Formatter62 implements Formatter {// Same format with 16

        public Object formatData(String code, String field, Object value) {
            // System.err.println("Formatter42 is called!");
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                IQClient.printDataLoading("In Formatter62,  value=" + string);
                String[] values = string.split("\\$");
                for (int i = 0; i < values.length; i++) {

                }
            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }

    }

    class Formatter63 implements Formatter {// Same format with 16

        public Object formatData(String code, String field, Object value) {
            // System.err.println("Formatter42 is called!");
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                IQClient.printDataLoading("In Formatter63, value=" + string);
                String[] values = string.split("\\|");
                for (String industryInfo : values) {
                    String[] infos = industryInfo.split(",");
                    String indCode = infos[0];
                    String tcName = infos[1];
                    String scName = infos[2];
                    String enName = infos[3];
                    String codesInfo = null;
                    try {
                        codesInfo = infos[4];
                    } catch (java.lang.ArrayIndexOutOfBoundsException e) {
                        // TODO: handle exception
                        // System.err.println("industryInfo : " + industryInfo);
                    }
                    IndustryStruct info = new IndustryStruct();
                    info.setIndustryCode(indCode);
                    info.setTraName(tcName);
                    info.setEngName(enName);
                    info.setSimName(scName);

                    int i = 0;
                    if (codesInfo != null) {
                        String[] aCodeList = codesInfo.split(" ");

                        info.setCodeList(aCodeList);
                        for (String aCode : aCodeList) {
                            StockInfo infoAShare = SH_SHARE_STOCK_INFO_MAP.get(aCode);
                            if (infoAShare == null) {
                                infoAShare = new StockInfo();
                                SH_SHARE_STOCK_INFO_MAP.put(aCode, infoAShare);
                            }
                            info.setIndustryCode(indCode);

                            SH_SHARE_CODE_INDUSTRY_MAP.put(aCode, indCode);
                            if (SH_Share_ConState_AList.contains(aCode) && getSHShareConState(aCode)) {
                                i++;

                            }
                        }
                        SH_SHARE_NUMBER_FOR_INDUSTRY_MAP.put(indCode, i);
                        SH_SHARE_INDUSTRY_CODES_MAP.put(indCode, aCodeList);
                    } else {
                        SH_SHARE_NUMBER_FOR_INDUSTRY_MAP.put(indCode, 0);
                    }
                    SH_SHARE_CODE_INDUSTRYINFO_MAP.put(indCode, info);
                }
            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }

    }

    class Formatter75 implements Formatter {
        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string0 = ((FieldInfoStruct) value).getValue();
                if (string0.trim().equals("")) {
                    return null;
                }

                String[] values = string0.split("\\|");
                if(Parameters.isClearDataload){
                    ASHARE_SZ_TRADINGDAY_LIST.clear();
                }
                for (int i = 0; i < values.length; i++) {
                    Date date = new Date(Long.parseLong(values[i]));
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
                    String string = sdf.format(date);
                    ASHARE_SZ_TRADINGDAY_LIST.add(string);
                }
            }

            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }

    }

    class Formatter65 implements Formatter {
        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string0 = ((FieldInfoStruct) value).getValue();
                if (string0.trim().equals("")) {
                    return null;
                }
                String[] values = string0.split("\\|");
                if(Parameters.isClearDataload){
                    ASHARE_SH_TRADINGDAY_LIST.clear();
                }
                for (int i = 0; i < values.length; i++) {
                    Date date = new Date(Long.parseLong(values[i]));
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
                    String string = sdf.format(date);
                    ASHARE_SH_TRADINGDAY_LIST.add(string);
                }

            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }

    }
   
    class Formatter24 implements Formatter {// Short sell date
        public Object formatData(String code, String field, Object value) {
            
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                IQClient.printDataLoading("In Formatter24,  value=" + string);
                shortSellDate = string;
            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }
    }
    
    class Formatter70 implements Formatter {// Same format with 16

        public Object formatData(String code, String field, Object value) {
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                IQClient.printDataLoading("In Formatter70, value=" + string);
                String[] values = string.split("\\|");
                for (String codeInfo : values) {
                    String[] info = codeInfo.split(",", -1);
                    if (info.length <= 0) {
                        continue;
                    }
                    String SZCode = info[0];
                    if (!SZCode.contains(".")) {
                        continue;
                    }
                    String SZCodeTrim = SZCode.split("\\.")[1];
                    String target = info[1];
                    VALIDCODE.add(SZCodeTrim);
                    STKTYPEMAP.put(SZCode, SEC_TYPE_STOCK);
                    
//                    if (!target.equals("CHA") && !target.equals("A") && !target.equals("SMA")) {
//                        System.err.println("Format70 : " + SZCode + "/" + target);
//                    }

                    StockInfo infoS = SZ_SHARE_STOCK_INFO_MAP.get(SZCode);
                    if (infoS == null) {
                        infoS = new StockInfo();
                        SZ_SHARE_STOCK_INFO_MAP.put(SZCode, infoS);
                    }

                    String traName = "";
                    String simName = "";
                    String engName = "";
                    if (info.length == 3) {
                        traName = info[2];
                    } else if (info.length == 4) {
                        traName = info[2];
                        simName = info[3];
                    } else if (info.length >= 5) {
                        traName = info[2];
                        simName = info[3];
                        engName = info[4];
                    } else {
                        System.err.println("get name have some errors in DataLoadScreen's Formatter60. data = "
                                + codeInfo);
                    }
                    infoS.setTcName(traName);
                    infoS.setScName(simName);
                    infoS.setEnName(engName);
                    infoS.setType(SEC_TYPE_STOCK);
                    if (info.length >= 6) {
                        String pyName = info[5];
                        infoS.setPyName(pyName);
                    }
                    Map<String, List<Screen>> fieldScreenMap = codeFieldScreenMap.get(SZCode);
                    if (fieldScreenMap == null) {
                        fieldScreenMap = new HashMap();
                        ((ConcurrentHashMap) codeFieldScreenMap).putIfAbsent(SZCode, fieldScreenMap);
                    }
                    List<Screen> screenList2 = fieldScreenMap.get("2");
                    if (screenList2 == null) {
                        screenList2 = new Vector<Screen>();
                        fieldScreenMap.put("2", screenList2);
                    }
                    screenList2.add(DataLoadScreen.this);

                    List<Screen> screenList3 = fieldScreenMap.get("3");
                    if (screenList3 == null) {
                        screenList3 = new Vector<Screen>();
                        fieldScreenMap.put("3", screenList3);
                    }
                    screenList3.add(DataLoadScreen.this);

                    List<Screen> screenList4 = fieldScreenMap.get("4");
                    if (screenList4 == null) {
                        screenList4 = new Vector<Screen>();
                        fieldScreenMap.put("4", screenList4);
                    }
                    screenList4.add(DataLoadScreen.this);

                    QuoteStruct quoteStruct = iqStorageController.getIQStorage(SZCode);
                    Map<String, Object> fieldVMap = quoteStruct.getFieldValueMap();
                    if (fieldVMap.get("2") == null)
                        fieldVMap.put("2", traName);
                    if (fieldVMap.get("3") == null)
                        fieldVMap.put("3", simName);
                    if (fieldVMap.get("4") == null)
                        fieldVMap.put("4", engName);

                }
            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }

    }

    class Formatter71 implements Formatter {// Same format with 16
        public Object formatData(String code, String field, Object value) {
            // System.err.println("Formatter42 is called!");
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                IQClient.printDataLoading("In Formatter71, value=" + string);
                String[] values = string.split("\\|");
                
                if(Parameters.isClearDataload){
                    SZ_Share_ConState_HList.clear();
                    SZ_Share_ConState_AList.clear();
                }
                for (String codeInfo : values) {
                    String[] infos = codeInfo.split(",");
                    String AShareCode = infos[0];
                    String AShareType = infos[1];
                    String connectType = infos[2];
                    if (AShareType.equals("HKEXSZ")) {
                        SZ_Share_ConState_HList.add(AShareCode);
                    } else if (AShareType.equals("SZSE")) {
                        SZ_Share_ConState_AList.add(AShareCode);
                    } else {
                        // System.err.println("Formatter61 DataMissing : " + codeInfo);
                    }
                    Boolean connected = null;
                    if (connectType.equals("C")) {
                        connected = true;
                    } else if (connectType.equals("E")) {
                        connected = false;
                    }
                    SZ_Share_Connect_States_map.put(AShareCode, connected);
                }
            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }

    }

    class Formatter73 implements Formatter {// Same format with 16

        public Object formatData(String code, String field, Object value) {
            // System.err.println("Formatter42 is called!");
            if (value == null)
                return null;
            else {
                String string = ((FieldInfoStruct) value).getValue();
                if (string.trim().equals("")) {
                    return null;
                }
                IQClient.printDataLoading("In Formatter73, value=" + string);
                String[] values = string.split("\\|");
                for (String industryInfo : values) {
                    String[] infos = industryInfo.split(",");
                    String indCode = infos[0];
                    String tcName = infos[1];
                    String scName = infos[2];
                    String enName = infos[3];
                    String codesInfo = null;
                    try {
                        codesInfo = infos[4];
                    } catch (java.lang.ArrayIndexOutOfBoundsException e) {
                        // TODO: handle exception
                        // System.err.println("industryInfo : " + industryInfo);
                    }
                    IndustryStruct info = new IndustryStruct();
                    info.setIndustryCode(indCode);
                    info.setTraName(tcName);
                    info.setEngName(enName);
                    info.setSimName(scName);

                    int i = 0;
                    if (codesInfo != null) {
                        String[] aCodeList = codesInfo.split(" ");

                        info.setCodeList(aCodeList);
                        for (String aCode : aCodeList) {
                            StockInfo infoAShare = SZ_SHARE_STOCK_INFO_MAP.get(aCode);
                            if (infoAShare == null) {
                                infoAShare = new StockInfo();
                                SZ_SHARE_STOCK_INFO_MAP.put(aCode, infoAShare);
                            }
                            info.setIndustryCode(indCode);

                            SZ_SHARE_CODE_INDUSTRY_MAP.put(aCode, indCode);
                            if (SZ_Share_ConState_AList.contains(aCode) && getSZShareConState(aCode)) {
                                i++;
                            }
                        }
                        SZ_SHARE_NUMBER_FOR_INDUSTRY_MAP.put(indCode, i);
                        SZ_SHARE_INDUSTRY_CODES_MAP.put(indCode, aCodeList);
                    } else {
                        SZ_SHARE_NUMBER_FOR_INDUSTRY_MAP.put(indCode, 0);
                    }
                    SZ_SHARE_CODE_INDUSTRYINFO_MAP.put(indCode, info);
                }
            }
            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }

    }

    
    class Formatter92 implements Formatter {

        public Object formatData(String code, String field, Object value) {
 
            if (value == null){
                return null;
            }

            String string = ((FieldInfoStruct) value).getValue();
            if (string.trim().equals("")) {
                return null;
            }
            
            // System.err.println("In Formatter83, value=" + string);
            
            IQClient.printDataLoading("In Formatter92, value=" + string);
            String[] values = string.split(",");
            for (String record : values) {
                String[] infos = record.split(":");
                
                if(infos != null && infos.length >= 2){
                    String stockCode = infos[0];
                    String stockType = infos[1];
                    
                    String[] types = stockType.split("\\|");
                    
                    if(types != null && types.length >= 1 ) {
                        
                        StockInfo stockInfo = STOCK_INFO_MAP.get(stockCode);
                        if (stockInfo == null) {
                            stockInfo = new StockInfo();
                            STOCK_INFO_MAP.put(stockCode, stockInfo);
                        }
                        
                        stockInfo.setVCM(false);
                        stockInfo.setCAS(false);
                        stockInfo.setPOS(false);
                        
                        for(int i =0; i < types.length; i++ ) {
                        	if("1".equalsIgnoreCase(types[i])) {
                        		stockInfo.setVCM(true);
                        	} else if("2".equalsIgnoreCase(types[i])) {
                        		stockInfo.setCAS(true);
                        	} else if("3".equalsIgnoreCase(types[i])) {
                        		stockInfo.setPOS(true);
                        	}
                        }
                    }   
                }
            }

            return null;
        }

        public String getField() {
            // TODO Auto-generated method stub
            return null;
        }

    }
    

    
    
    @Override
    public void setColor() {
        // TODO Auto-generated method stub

    }

    @Override
    public void setFont() {
        // TODO Auto-generated method stub

    }

    @Override
    public void setText() {
        // TODO Auto-generated method stub

    }

    private static void mapingUnderlyCodeList() {
        Map<Integer, IndexFutStruct> codeMap = new TreeMap<Integer, IndexFutStruct>();
        Vector<String> underlyCodeVector = new Vector<String>();
        DataMap = new HashMap<String, IndexFutStruct>();
        List<IndexBaseInfo> underlyCodeList = getIndexInfoList();
        List<String> monthList = StaticDataController.getFutureMonth("HSI");
        if (monthList != null) {
            Collections.sort(monthList);
        }
        if ((underlyCodeList != null) && (underlyCodeList.size() > 0)) {
            for (IndexBaseInfo indexBaseInfo : underlyCodeList) {
                IndexFutStruct istruct = new IndexFutStruct();
                int pos1 = -1;
                String code = indexBaseInfo.getCode();
                String key = indexBaseInfo.getPosition();
                String sscode = null;
                String hscode = null;
                String month = null;
                pos1 = code.indexOf('_');
                if (pos1 >= 0) {

                    sscode = code.substring(0, pos1);
                    hscode = code.substring(pos1 + 1);
                } else {
                    sscode = code;
                    hscode = code;
                }
                istruct.setSSCode(sscode);
                istruct.setHSCode(hscode);
                istruct.setengName(indexBaseInfo.getEnName());
                istruct.settcName(indexBaseInfo.getTcName());
                istruct.setchiName(indexBaseInfo.getScName());
                if (sscode.length() == 5 && sscode.substring(0, 1).equals("F")
                        && (sscode.substring(4).equals("1") || sscode.substring(4).equals("2"))) {
                    istruct.setType(1);
                    String tempcode = sscode;
                    sscode = sscode.substring(1, 4);
                    month = tempcode.substring(4);
                    istruct.setSSCode(sscode);
                    istruct.setHSCode(sscode);
                    if (month.equals("2")) {
                        istruct.setmonth(1);
                        if (monthList != null) {
                            istruct.setType(3);// future nextmonth
                        }
                    }
                }
                codeMap.put(Integer.parseInt(key), istruct);
            }
            Iterator<Integer> dates = codeMap.keySet().iterator();
            for (int i = 0; dates.hasNext(); i++) {
                int keyNum = dates.next();
                IndexFutStruct istruct1 = codeMap.get(keyNum);
                if (istruct1 == null)
                    continue;
                DataMap.put(istruct1.getSSCode(), istruct1);
            }
        }
    }

    public static int getTypeFromCode(String code) {
        if (DataMap == null) {
            mapingUnderlyCodeList();
        }
        IndexFutStruct struct = DataMap.get(code);
        if (struct != null) {
            return struct.getType();
        } else {
            return -1;
        }
    }

    public static List<String> getEtfDataList() {
        return ETF_LIST;
    }

    public static String getShortSellDate() {
        return shortSellDate;
    }
}
