package com.etnet.ui;

import java.applet.Applet;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import javax.swing.ImageIcon;
import javax.swing.RootPaneContainer;

import com.etnet.actions.bean.KeyboardStruct;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.popup.PopupInfoStruct;
import com.etnet.utilities.LoadConfig;

/**
 * This class do follow works:<br>
 * 1.read color configuration file <br>
 * 2.read font configuration file <br>
 * 3.read text configuration file <br>
 * 4.read system configuration file <br>
 * 5.read field configuration file <br>
 * 6.set/get language of IQ Client <br>
 * 
 * @author IQ team
 */
public class ResManager {

    private static final String FIELD_ID_SERVER_FILE = "resource/config/fieldMapping.properties";
    private static final String FIELD_ID_CLIENT_FILE = "resource/config/clientFieldMapping.properties";

    private static final String STANDARD_COLOR_FILE = "resource/config/ColorStyle_Standard.properties";
    private static final String SOFT_COLOR_FILE = "resource/config/ColorStyle_Soft.properties";
    private static final String DARK_COLOR_FILE = "resource/config/ColorStyle_Dark.properties";

    private static final String STANDARD_IMAGE_FILE = "resource/config/Image_Standard.properties";
    private static final String SOFT_IMAGE_FILE = "resource/config/Image_Soft.properties";
    private static final String DARK_IMAGE_FILE = "resource/config/Image_Dark.properties";

    private static final String ENG_FONT_FILE = "resource/config/Font_EN.properties";
    private static final String SC_FONT_FILE = "resource/config/Font_SC.properties";
    private static final String TC_FONT_FILE = "resource/config/Font_TC.properties";

    private static final String ENG_TEXT_FILE = "resource/config/Text_EN.properties";
    private static final String SC_TEXT_FILE = "resource/config/Text_SC.properties";
    private static final String TC_TEXT_FILE = "resource/config/Text_TC.properties";

    private static final String SYSTEM_FILE = "resource/config/systemCfg.properties";
    public static final String DISCLAIMERS_FILE = "resource/config/Disclaimers.properties";
    private static final String SCREENCOMPINFO_URL_FILE = "resource/config/screencompinfoURLs.properties";

    // field id of all fields
    private static Map<String, String> fieldIdMap = new HashMap<String, String>();
    // key to key map for read fieldMapping.properties file
    private static final Map<String, String> key2KeyMap = new HashMap<String, String>();

    // Traditional Chinese
    public static final int ENG = 0;
    // Simple Chinese
    public static final int SC = 1;
    // English
    public static final int TC = 2;
    // current language of IQ
    private static int LANGUAGE = TC;

    // Traditional Chinese text map
    private static Map<String, String> tcTextMap = new HashMap<String, String>();
    // Simple Chinese text map
    private static Map<String, String> scTextMap = new HashMap<String, String>();
    // English text map
    private static Map<String, String> engTextMap = new HashMap<String, String>();

    private static Map<String, Font> engFontMap = new HashMap<String, Font>();
    private static Map<String, Font> scFontMap = new HashMap<String, Font>();
    private static Map<String, Font> tcFontMap = new HashMap<String, Font>();

    public static final int STANDARD_COLOR_STYLE = 0;
    public static final int SOFT_COLOR_STYLE = 1;
    public static final int DARK_COLOR_STYLE = 2;
    private static int COLOR = STANDARD_COLOR_STYLE;
    private static Map<String, Color> standardColorMap = new HashMap<String, Color>();
    private static Map<String, Color> softColorMap = new HashMap<String, Color>();
    private static Map<String, Color> darkColorMap = new HashMap<String, Color>();

    private static Map<String, ImageIcon> standardImageMap = new HashMap<String, ImageIcon>();
    private static Map<String, ImageIcon> softImageMap = new HashMap<String, ImageIcon>();
    private static Map<String, ImageIcon> darkImageMap = new HashMap<String, ImageIcon>();

    // a static instance of ResManager
    private static ResManager resManager;

    private static boolean isUpdateIndicate = true;
    public static final int UPD_IND_ON = 0;
    public static final int UPD_IND_OFF = 1;
    private static boolean isLimitAlarmInside = true;
    public static final int ALARM_INSIDE = 0;
    public static final int ALARM_OUTSIDE = 1;

    public static final String Animation_Time_Key = "AnimationTimeKey";
    
    public static final String TVB3_ChartShow_Key = "TVB3_ChartShow_Key";
    
	public static final int TV3_HIGH_PRICE = 1<<0;
	public static final int TV3_LOW_PRICE = 1<<1;
	public static final int TV3_LAST_PRICE = 1<<2;
	public static final int TV3_SHOW_TIME = 1<<3;
	public static final int TV3_SHOW_OHLC = 1<<4;
	
	public static final int TV3_MAIN_TI_NAME = 1<<8;
	public static final int TV3_MAIN_TI_VALUE = 1<<9;
	
	public static final int TV3_SUB_TI_NAME = 1<<16;
	public static final int TV3_SUB_TI_VALUE = 1<<17;

	public final static int getdefaultValue_TV3() {
		int retVal = 0;
		retVal |= TV3_HIGH_PRICE;
		retVal |= TV3_LOW_PRICE;
		retVal |= TV3_LAST_PRICE;
		retVal |= TV3_SHOW_TIME;
		// retVal |= TV3_SHOW_OHLC;
		
		retVal |= TV3_MAIN_TI_NAME;
		retVal |= TV3_MAIN_TI_VALUE;
		
		retVal |= TV3_SUB_TI_NAME;
		retVal |= TV3_SUB_TI_VALUE;
		
		return retVal;
	}
	
	public final int setValue_TV3(int retVal, int setValue) {
		retVal |= setValue;
		return retVal;
	}

	public final boolean isValueSet_TV3(int retVal, int setValue) {
		retVal &= setValue;
		return !(retVal == 0);
	}

    // mapping key to key
    static {
        key2KeyMap.put("code", "S_Code");
        key2KeyMap.put("nameTChi", "S_NameTChi");
        key2KeyMap.put("nameSChi", "S_NameSChi");
        key2KeyMap.put("nameEng", "S_NameEng");
        key2KeyMap.put("SMA10", "S_SMA10");
        key2KeyMap.put("SMA20", "S_SMA20");
        key2KeyMap.put("SMA50", "S_SMA50");
        key2KeyMap.put("SMA250", "S_SMA250");
        key2KeyMap.put("1mthHigh", "S_1mthHigh");
        key2KeyMap.put("1mthLow", "S_1mthLow");
        key2KeyMap.put("52WkHigh", "QOS_52WkHigh");
        key2KeyMap.put("52WkLow", "QOS_52WkLow");
        key2KeyMap.put("market", "S_Market");
        key2KeyMap.put("industryRelation", "S_IndustryRelation");
        key2KeyMap.put("indexRelation", "S_IndexRelation");
        key2KeyMap.put("secType", "S_SecurityType");
        key2KeyMap.put("HV20", "S_HV20");
        key2KeyMap.put("marketCap", "QOS_MarketCap");
        key2KeyMap.put("MNAV", "S_M.NAV");
        key2KeyMap.put("exercsePrice", "S_ExercsePrice");
        key2KeyMap.put("expiryDate", "S_ExpiryDate");
        key2KeyMap.put("entitlementRatio", "S_EntitlementRatio");
        key2KeyMap.put("issuerNameTChi", "S_IssuerNameTChi");
        key2KeyMap.put("issuerNameSChi", "S_IssuerNameSChi");
        key2KeyMap.put("issuerNameEng", "S_IssuerNameEng");
        key2KeyMap.put("LPCode", "S_LPCode");
        key2KeyMap.put("WARType", "S_WarrantType");
        key2KeyMap.put("callPrice", "S_CallPrice");
        key2KeyMap.put("CBBCType", "S_CBBCType");
        key2KeyMap.put("ETF", "S_ETF");
        key2KeyMap.put("SR_RU", "S_SR/RU");
        key2KeyMap.put("CBBCRelation", "S_CBBCRelation");
        key2KeyMap.put("warrantRelation", "S_WarrantRelation");
        key2KeyMap.put("nominal", "QOD_Nominal");
        key2KeyMap.put("ADR", "S_ADR");
        key2KeyMap.put("perChange", "QOD_%Change");
        key2KeyMap.put("turnover", "QOD_Turnover");
        key2KeyMap.put("Turnover_Sort4Top50", "QOD_Turnover_Sort4Top50");
        key2KeyMap.put("volume", "QOD_Volume");
        key2KeyMap.put("noOfTransaction", "QOD_NoOfTransaction");
        key2KeyMap.put("change", "QOD_Change");
        key2KeyMap.put("high", "QOD_High");
        key2KeyMap.put("low", "QOD_Low");
        key2KeyMap.put("PERatio", "QOD_P/ERatio");
        key2KeyMap.put("DPS", "QOS_DPS");
        key2KeyMap.put("EPS", "S_EPS");
        key2KeyMap.put("EEPS", "S_E.EPS");
        key2KeyMap.put("EDPS", "S_E.DPS");
        key2KeyMap.put("EMNAV", "S_E.M.NAV");
        key2KeyMap.put("close", "D_Close");
        key2KeyMap.put("IEP", "D_IEP");
        key2KeyMap.put("IEV", "D_IEV");
        key2KeyMap.put("ask", "D_Ask");
        key2KeyMap.put("bid", "D_Bid");
        key2KeyMap.put("open", "D_Open");
        key2KeyMap.put("perYield", "D_%Yield");
        key2KeyMap.put("perEYield", "D_%EYield");
        key2KeyMap.put("EPE", "D_E.P/E");
        key2KeyMap.put("weightedAverage", "QOD_WeightedAverage");
        key2KeyMap.put("volumeRatio", "D_VolumeRatio");
        key2KeyMap.put("volT", "D_Vol/T");
        key2KeyMap.put("amtT", "D_Amt/T");
        key2KeyMap.put("PMNAV", "D_P/M.NAV");
        key2KeyMap.put("ENetProfit", "S_E.NetProfit");
        key2KeyMap.put("perIV", "D_%I.V.");
        key2KeyMap.put("conversionCost", "D_ConversionCost");
        key2KeyMap.put("delta", "D_Delta");
        key2KeyMap.put("gearingRatio", "D_GearingRatio");
        key2KeyMap.put("effectiveGearingRatio", "D_EffectiveGearingRatio");
        key2KeyMap.put("daysToExpiry", "D_DaysToExpiry");
        key2KeyMap.put("lastTradingDate", "D_LastTradingDate");
        key2KeyMap.put("LPBuyVolume", "D_LPBuyVolume");
        key2KeyMap.put("LPBuyPrice", "D_LPBuyPrice");
        key2KeyMap.put("LPSoldVolume", "D_LPSoldVolume");
        key2KeyMap.put("LPSoldPrice", "D_LPSoldPrice");
        key2KeyMap.put("outstandingQuantity", "D_OutstandingQuantity");
        key2KeyMap.put("perOutstandingQuantity", "D_%OutstandingQuantity");
        key2KeyMap.put("unitsIssued", "D_UnitsIssued");
        key2KeyMap.put("ISC", "S_ISC");
        key2KeyMap.put("shortSell", "S_ShortSell");
        key2KeyMap.put("shortSellPercent", "S_ShortSellPercent");
        key2KeyMap.put("perPremium", "D_%Premium");
        key2KeyMap.put("availableTradingDay", "D_AvailableTradingDay");
        key2KeyMap.put("summaryQueue", "D_SummaryQueue");
        key2KeyMap.put("transQueue", "D_TransQueue");
        key2KeyMap.put("transQueue_1", "D_TransQueue_1");
        key2KeyMap.put("brokerQueue", "D_BrokerQueue");
        key2KeyMap.put("boardLot", "D_BoardLot");
        key2KeyMap.put("currency", "D_Currency");
        key2KeyMap.put("spread", "D_Spread");
        key2KeyMap.put("bidAskForceBar", "D_BidAskForceBar");
        // add by silva
        key2KeyMap.put("bidAskForceBarNormal", "D_BidAskForceBarNormal");
        key2KeyMap.put("buySellTurnoverRatioBar", "D_BuySellTurnoverRatioBar");
        key2KeyMap.put("registrarCd", "S_RegistrarCd");

        key2KeyMap.put("ADRCloseHKD", "S_ADRCloseHKD");
        key2KeyMap.put("ADRPerChg", "S_ADRPerChg");

        key2KeyMap.put("AvgPerChange", "D_AvgPerChange");
        key2KeyMap.put("PriceUpDown", "D_IndustryPriceUpDown");
        key2KeyMap.put("UnderlyingCBBCTurnover", "D_UnderlyingCBBCTurnover");
        key2KeyMap.put("UnderlyingWARTurnover", "D_UnderlyingWARTurnover");
        key2KeyMap.put("52WeekNHigh", "QOD_52WeekNHigh");
        key2KeyMap.put("52WeekNLow", "QOD_52WeekNLow");
        key2KeyMap.put("FreeText", "D_FreeText");
        key2KeyMap.put("NormalCodeList", "S_NormalCodeList");
        key2KeyMap.put("IndustryBuySellTurnoverRatioBar", "D_IndustryBuySellTurnoverRatioBar");
        key2KeyMap.put("WarPerOutQty", "QOD_WARPerOutstandingQuantity");
        key2KeyMap.put("CBBCPerOutQty", "QOD_CBBCPerOutstandingQuantity");
        key2KeyMap.put("WarOutQty", "D_WAROutstandingQuantity");
        key2KeyMap.put("CBBCOutQty", "D_CBBCOutstandingQuantity");
        key2KeyMap.put("IndustryTurnover", "QOD_IndustryTurnover");
        key2KeyMap.put("IndustryPerMT", "QOD_IndustryPerMT");
        key2KeyMap.put("Rate", "S_Rate");
        key2KeyMap.put("Premium", "S_Premium");
        key2KeyMap.put("Resources", "S_Resources");
        key2KeyMap.put("WarNewListing", "S_WarNewListing");
        key2KeyMap.put("CBBCNewListing", "S_CBBCNewListing");
        key2KeyMap.put("WarExpiring", "S_WarExpiring");
        key2KeyMap.put("CBBCExpiring", "S_CBBCExpiring");
        key2KeyMap.put("CBBCKnockOuts", "D_CBBCKnockOuts");
        key2KeyMap.put("CBBCHighRisk", "D_CBBCHighRisk");
        key2KeyMap.put("PreviousDayTurnover", "QOS_PreviousDayTurnover");
        key2KeyMap.put("PerPreviousDayTurnoverOfMT", "QOS_PerPreviousDayTurnoverOfMT");
        key2KeyMap.put("FutureSingleQty", "D_SingleQty");
        key2KeyMap.put("FutureQueue", "D_FutureQueue");
        key2KeyMap.put("FutureLastQty", "D_LastQty");
        key2KeyMap.put("FutureLastIndicator", "D_LastIndicator");
        key2KeyMap.put("FuturePrvVol", "D_PrvVol");
        key2KeyMap.put("FutureChgVol", "D_ChgVol");
        key2KeyMap.put("FutureGOI", "D_G.O.I");
        key2KeyMap.put("FutureNOI", "D_N.O.I");
        key2KeyMap.put("FutureChgGOI", "D_ChgGOI");
        key2KeyMap.put("FutureChgNOI", "D_ChgNOI");
        key2KeyMap.put("FutureEAS", "D_EAS");

        key2KeyMap.put("OrderRatio", "C_OrderRatio");
        key2KeyMap.put("ShortSell5SMA", "S_ShortSell5SMA");
        key2KeyMap.put("RSI_9", "S_RSI9");
        key2KeyMap.put("RSI_14", "S_RSI14");
        key2KeyMap.put("Fluctuation", "C_Fluctuation");
        key2KeyMap.put("PerMoneyness", "QOD_PerMoneyness");
        key2KeyMap.put("ChgToCallPrice", "D_ChgToCallPrc");
        key2KeyMap.put("PerChgToCallPrice", "QOD_PerChgToCallPrc");
        key2KeyMap.put("ModalPoint", "D_ProsticksModalPoint");
        key2KeyMap.put("Modalcount", "D_ProsticksModalCount");
        key2KeyMap.put("ActiveRangeUp", "D_ProsticksActiveRangeUP");
        key2KeyMap.put("ActiveRangeLow", "D_ProsticksActiveRangeLow");
        key2KeyMap.put("HistoryHigh", "S_NoAdjHistHigh");
        key2KeyMap.put("HistoryLow", "S_NoAdjHistLow");
        key2KeyMap.put("ListPriceCurrency", "S_ListCurrency");
        key2KeyMap.put("CurrencyFinStmt", "S_CurrencyFinStmt");
        key2KeyMap.put("CurrencyProfitEstSummary", "S_CurrencyProfitEstSummary");
        key2KeyMap.put("ListPrice", "S_ListPrice");
        key2KeyMap.put("ListDate", "S_ListDate");
        key2KeyMap.put("NBV", "S_NBV");
        key2KeyMap.put("ASC", "S_ASC");
        key2KeyMap.put("NetProfit", "S_NetProfit");
        key2KeyMap.put("Rights", "Rights");
        key2KeyMap.put("PerPremium5Day", "PerPremium5Day");
        key2KeyMap.put("UpLimit", "C_Limit_Up");
        key2KeyMap.put("DownLimit", "C_Limit_Down");
        key2KeyMap.put("SMA5", "SMA5");

        key2KeyMap.put("Option_FutureSingleQty", "O_BidAsk");
        key2KeyMap.put("Option_FutureLastQty", "O_Last_Qty");
        key2KeyMap.put("Option_FuturePrvVol", "O_Pre_Vol");
        key2KeyMap.put("Option_FutureChgVol", "O_ChgVol");
        key2KeyMap.put("Option_FutureGOI", "O_GOI");
        key2KeyMap.put("Option_FutureNOI", "O_NOI");
        key2KeyMap.put("Option_FutureChgGOI", "O_ChgGOI");
        key2KeyMap.put("Option_FutureChgNOI", "O_ChgNOI");

        key2KeyMap.put("Option_Vol", "O_Vol");
        key2KeyMap.put("Option_ask", "O_Ask");
        key2KeyMap.put("Option_bid", "O_Bid");
        key2KeyMap.put("Option_nominal", "O_Norminal");
        key2KeyMap.put("Option_change", "O_Chg");
        key2KeyMap.put("Option_close", "O_Prv_Close");
        key2KeyMap.put("Option_open", "O_Open");
        key2KeyMap.put("Option_high", "O_High");
        key2KeyMap.put("Option_low", "O_Low");
        key2KeyMap.put("Option_LastIndicator", "O_LastIndicator");
        key2KeyMap.put("Option_TtlVol", "D_TtlVol");
        key2KeyMap.put("Option_TtlPrvVol", "D_TtlPrvVol");
        key2KeyMap.put("Option_TtlGOI", "D_TtlGOI");
        key2KeyMap.put("Option_TtlNOI", "D_TtlNOI");
        key2KeyMap.put("Option_TtlChgGOI", "D_TtlChgGOI");
        key2KeyMap.put("Option_TtlChgNOI", "D_TtlChgNOI");

        key2KeyMap.put("Top5TranPrice", "H_Top5Price");
        key2KeyMap.put("IssuePrice", "S_IssuerPrice");
        key2KeyMap.put("Time", "D_Time");
        key2KeyMap.put("ExDate", "S_EventRemindar_ExDate");
        key2KeyMap.put("PayDate", "S_EventRemindar_PayDate");
        key2KeyMap.put("AnnDate", "S_EventRemindar_AnnDate");
        key2KeyMap.put("ResultDate", "S_EventRemindar_ResultDate");
        key2KeyMap.put("EventReminder", "E_EventRemindar");
        key2KeyMap.put("StkSuspendReminder", "E_StkSuspendReminder"); // newly add for stock suspend in event reminder
        //key2KeyMap.put("DividendAnnouncement", "S_DividendAnnouncement");
        key2KeyMap.put("DividendAnnouncement", "S_AllDividendAnnouncement");  // one year's Dividend Announcement
        key2KeyMap.put("DisclosureofInterests", "S_DisclosureofInterests");
        key2KeyMap.put("FundRaising", "S_FundRaising");
        key2KeyMap.put("AShare_SMA", "C_AShare_SMA");
        key2KeyMap.put("Premium4AH", "C_Premium4AH");
        key2KeyMap.put("Data4H", "C_Data4H");
        key2KeyMap.put("Data4A", "C_Data4A");
        key2KeyMap.put("Data4Warrant", "C_Data4Warrant");
        key2KeyMap.put("Stock2SpreadTable", "D_Stock2SpreadTable");
        key2KeyMap.put("IssuerShortEnName", "S_IssuerInitEng");
        key2KeyMap.put("IssuerShortScName", "S_IssuerInitSChi");
        key2KeyMap.put("IssuerShortTcName", "S_IssuerInitTChi");

        key2KeyMap.put("S_UpLimit", "S_UpLimit");
        key2KeyMap.put("S_DownLimit", "S_DownLimit");
        key2KeyMap.put("Called", "Called");

        // follow fields only for EtfPanel
        key2KeyMap.put("Etf_Nav", "S_Etf_Nav");
        key2KeyMap.put("Etf_Nav_Date", "S_Etf_Nav_Date");
        key2KeyMap.put("Etf_Prem", "S_Etf_Prem");

        key2KeyMap.put("Tc_UnderlyAsset", "Etf_Tc_UnderlyAsset");
        key2KeyMap.put("Sc_UnderlyAsset", "Etf_Sc_UnderlyAsset");
        key2KeyMap.put("En_UnderlyAsset", "Etf_En_UnderlyAsset");

        key2KeyMap.put("Tc_Asset", "Etf_Tc_Asset");
        key2KeyMap.put("Sc_Asset", "Etf_Sc_Asset");
        key2KeyMap.put("En_Asset", "Etf_En_Asset");

        // follow fields only test for RelatedSecPanel
        key2KeyMap.put("testField_01", "testField_01");
        key2KeyMap.put("testField_02", "testField_02");
        key2KeyMap.put("testField_03", "testField_03");

        // follow fields only test for ProSticksDataPanel
        key2KeyMap.put("testField_04", "testField_04");
        key2KeyMap.put("testField_05", "testField_05");
        key2KeyMap.put("testField_06", "testField_06");

        // follow fields only test for AShareQuotePanel
        key2KeyMap.put("testField_07", "testField_07");
        key2KeyMap.put("testField_08", "testField_08");
        key2KeyMap.put("testField_09", "testField_09");

        // follow fields only test for FiveMinChartPanel
        key2KeyMap.put("testField_10", "testField_10");
        key2KeyMap.put("testField_11", "testField_11");
        key2KeyMap.put("testField_12", "testField_12");

        // follow fields only test for WarrantChartPanel
        key2KeyMap.put("testField_13", "testField_13");
        key2KeyMap.put("testField_14", "testField_14");
        key2KeyMap.put("testField_15", "testField_15");

        // follow fields only test for CBBCChartPanel
        key2KeyMap.put("testField_16", "testField_16");
        key2KeyMap.put("testField_17", "testField_17");
        key2KeyMap.put("testField_18", "testField_18");

        // follow fields only test for TransactionChart
        key2KeyMap.put("testField_19", "testField_19");
        key2KeyMap.put("testField_20", "testField_20");
        key2KeyMap.put("testField_21", "testField_21");
        key2KeyMap.put("SLHigh", "S_L.High");
        key2KeyMap.put("SLLow", "S_L.Low");
        key2KeyMap.put("AHFTMktStatus", "AHFTMktStatus");
        key2KeyMap.put("stockConnect", "S_StockConnect");
        key2KeyMap.put("prefixGBName", "D_PrefixGBName");
    }

    public static ResManager getInstance() {
        if (resManager == null) {
            resManager = new ResManager();
        }
        return resManager;
    }

    private ResManager() {
        loadFieldIDsCfg();
        loadColorCfg();
        loadImageCfg();
        loadFontCfg();
        loadTextCfg();
        loadSystemCfg();
        loadCompInfoURLCfg();
        initKeyBoardConfig();
        loadKeyIgnorCfg();
        loadkeyPadDes();

        swapUpDown(ResManager.UP_RED_DOWN_GREEN);
    }

    /**
     * @return the language
     */
    public static int getLanguage() {
        return LANGUAGE;
    }

    /**
     * @param language
     *            the language to set
     */
    public static void setLanguage(int language) {
        if (ResManager.LANGUAGE != language) {
            ResManager.LANGUAGE = language;
        }
    }

    public static int getColor() {
        return COLOR;
    }

    public static void setColor(int color) {
        if (ResManager.COLOR != color) {
            ResManager.COLOR = color;
        }
    }

    /**
     * Get the special field id by special field name.
     * 
     * @param fieldName
     * @return field id
     */
    public static String getFieldID(String fieldName) {
        String fieldID = fieldIdMap.get(key2KeyMap.get(fieldName));
        if ((fieldID == null) || (fieldID.trim().equals(""))) {
            fieldID = fieldIdMap.get(fieldName);
        }
        return fieldID;
    }

    /**
     * Get color by special key.
     * 
     * @param key
     * @return
     */
    public static Color getColor(String key) {
        Color color = null;
        switch (COLOR) {
        case STANDARD_COLOR_STYLE:
            color = standardColorMap.get(key);
            break;
        case SOFT_COLOR_STYLE:
            color = softColorMap.get(key);
            break;
        case DARK_COLOR_STYLE:
            color = darkColorMap.get(key);
            break;
        default:
            color = standardColorMap.get(key);
            break;
        }
        return color;
    }

    /**
     * Get color by special key and colorStyle
     * 
     * @param key
     *            , colorStyle
     * @return
     */
    public static Color getColor(String key, int colorStyle) {
        Color color = null;
        switch (colorStyle) {
        case STANDARD_COLOR_STYLE:
            color = standardColorMap.get(key);
            break;
        case SOFT_COLOR_STYLE:
            color = softColorMap.get(key);
            break;
        case DARK_COLOR_STYLE:
            color = darkColorMap.get(key);
            break;
        default:
            color = standardColorMap.get(key);
            break;
        }
        return color;
    }

    public static int UP_RED_DOWN_GREEN = 0;
    public static int UP_GREEN_DOWN_RED = 1;
    private static int UP_DOWN_STYLE = -1;

    public static int getUpDownStyle() {
        return UP_DOWN_STYLE;
    }

    public static void swapUpDown(int style) {
        if ((style != UP_DOWN_STYLE) && ((style == UP_RED_DOWN_GREEN) || (style == UP_GREEN_DOWN_RED))) {
            swapUpDownColor(style);
            swapUpDownArrow(style);
            UP_DOWN_STYLE = style;
        }
    }

    public static void swapUpdateInd(boolean status) {
        isUpdateIndicate = status;
    }

    private static void swapUpDownColor(int style) {
        if ((style != UP_DOWN_STYLE) && ((style == UP_RED_DOWN_GREEN) || (style == UP_GREEN_DOWN_RED))) {

            if (style == ResManager.UP_RED_DOWN_GREEN) {
                standardColorMap.put(StaticConst.COLOR_UP, standardColorMap.get(StaticConst.COLOR_RED));
                standardColorMap.put(StaticConst.COLOR_DOWN, standardColorMap.get(StaticConst.COLOR_GREEN));

                standardColorMap.put(StaticConst.TVB_COLOR_UP, standardColorMap.get(StaticConst.TVB_COLOR_RED));
                standardColorMap.put(StaticConst.TVB_COLOR_DOWN, standardColorMap.get(StaticConst.TVB_COLOR_GREEN));

                standardColorMap.put(StaticConst.COLOR_UP_SHARP, standardColorMap.get(StaticConst.COLOR_RED_SHARP));
                standardColorMap.put(StaticConst.COLOR_DOWN_SHARP, standardColorMap.get(StaticConst.COLOR_GREEN_SHARP));

                standardColorMap.put(StaticConst.COLOR_UP_RATIO, standardColorMap.get(StaticConst.COLOR_RED_RATIO));
                standardColorMap.put(StaticConst.COLOR_DOWN_RATIO, standardColorMap.get(StaticConst.COLOR_GREEN_RATIO));

                softColorMap.put(StaticConst.COLOR_UP, softColorMap.get(StaticConst.COLOR_RED));
                softColorMap.put(StaticConst.COLOR_DOWN, softColorMap.get(StaticConst.COLOR_GREEN));

                softColorMap.put(StaticConst.TVB_COLOR_UP, softColorMap.get(StaticConst.TVB_COLOR_RED));
                softColorMap.put(StaticConst.TVB_COLOR_DOWN, softColorMap.get(StaticConst.TVB_COLOR_GREEN));

                softColorMap.put(StaticConst.COLOR_UP_SHARP, softColorMap.get(StaticConst.COLOR_RED_SHARP));
                softColorMap.put(StaticConst.COLOR_DOWN_SHARP, softColorMap.get(StaticConst.COLOR_GREEN_SHARP));

                softColorMap.put(StaticConst.COLOR_UP_RATIO, softColorMap.get(StaticConst.COLOR_RED_RATIO));
                softColorMap.put(StaticConst.COLOR_DOWN_RATIO, softColorMap.get(StaticConst.COLOR_GREEN_RATIO));

                darkColorMap.put(StaticConst.COLOR_UP, darkColorMap.get(StaticConst.COLOR_RED));
                darkColorMap.put(StaticConst.COLOR_DOWN, darkColorMap.get(StaticConst.COLOR_GREEN));

                darkColorMap.put(StaticConst.TVB_COLOR_UP, darkColorMap.get(StaticConst.TVB_COLOR_RED));
                darkColorMap.put(StaticConst.TVB_COLOR_DOWN, darkColorMap.get(StaticConst.TVB_COLOR_GREEN));

                darkColorMap.put(StaticConst.COLOR_UP_SHARP, darkColorMap.get(StaticConst.COLOR_RED_SHARP));
                darkColorMap.put(StaticConst.COLOR_DOWN_SHARP, darkColorMap.get(StaticConst.COLOR_GREEN_SHARP));

                darkColorMap.put(StaticConst.COLOR_UP_RATIO, darkColorMap.get(StaticConst.COLOR_RED_RATIO));
                darkColorMap.put(StaticConst.COLOR_DOWN_RATIO, darkColorMap.get(StaticConst.COLOR_GREEN_RATIO));

            } else if (style == ResManager.UP_GREEN_DOWN_RED) {
                standardColorMap.put(StaticConst.COLOR_UP, standardColorMap.get(StaticConst.COLOR_GREEN));
                standardColorMap.put(StaticConst.COLOR_DOWN, standardColorMap.get(StaticConst.COLOR_RED));

                standardColorMap.put(StaticConst.TVB_COLOR_UP, standardColorMap.get(StaticConst.TVB_COLOR_GREEN));
                standardColorMap.put(StaticConst.TVB_COLOR_DOWN, standardColorMap.get(StaticConst.TVB_COLOR_RED));

                standardColorMap.put(StaticConst.COLOR_UP_SHARP, standardColorMap.get(StaticConst.COLOR_GREEN_SHARP));
                standardColorMap.put(StaticConst.COLOR_DOWN_SHARP, standardColorMap.get(StaticConst.COLOR_RED_SHARP));

                standardColorMap.put(StaticConst.COLOR_UP_RATIO, standardColorMap.get(StaticConst.COLOR_GREEN_RATIO));
                standardColorMap.put(StaticConst.COLOR_DOWN_RATIO, standardColorMap.get(StaticConst.COLOR_RED_RATIO));

                softColorMap.put(StaticConst.COLOR_UP, softColorMap.get(StaticConst.COLOR_GREEN));
                softColorMap.put(StaticConst.COLOR_DOWN, softColorMap.get(StaticConst.COLOR_RED));

                softColorMap.put(StaticConst.TVB_COLOR_UP, softColorMap.get(StaticConst.TVB_COLOR_GREEN));
                softColorMap.put(StaticConst.TVB_COLOR_DOWN, softColorMap.get(StaticConst.TVB_COLOR_RED));

                softColorMap.put(StaticConst.COLOR_UP_SHARP, softColorMap.get(StaticConst.COLOR_GREEN_SHARP));
                softColorMap.put(StaticConst.COLOR_DOWN_SHARP, softColorMap.get(StaticConst.COLOR_RED_SHARP));

                softColorMap.put(StaticConst.COLOR_UP_RATIO, softColorMap.get(StaticConst.COLOR_GREEN_RATIO));
                softColorMap.put(StaticConst.COLOR_DOWN_RATIO, softColorMap.get(StaticConst.COLOR_RED_RATIO));

                darkColorMap.put(StaticConst.COLOR_UP, darkColorMap.get(StaticConst.COLOR_GREEN));
                darkColorMap.put(StaticConst.COLOR_DOWN, darkColorMap.get(StaticConst.COLOR_RED));

                darkColorMap.put(StaticConst.TVB_COLOR_UP, darkColorMap.get(StaticConst.TVB_COLOR_GREEN));
                darkColorMap.put(StaticConst.TVB_COLOR_DOWN, darkColorMap.get(StaticConst.TVB_COLOR_RED));

                darkColorMap.put(StaticConst.COLOR_UP_SHARP, darkColorMap.get(StaticConst.COLOR_GREEN_SHARP));
                darkColorMap.put(StaticConst.COLOR_DOWN_SHARP, darkColorMap.get(StaticConst.COLOR_RED_SHARP));

                darkColorMap.put(StaticConst.COLOR_UP_RATIO, darkColorMap.get(StaticConst.COLOR_GREEN_RATIO));
                darkColorMap.put(StaticConst.COLOR_DOWN_RATIO, darkColorMap.get(StaticConst.COLOR_RED_RATIO));
            } else {
                System.err.println("[" + ResManager.class.getSimpleName() + "] err UpDownStyle = " + style);
            }
        }
    }

    private static void swapUpDownArrow(int style) {
        if ((style != UP_DOWN_STYLE) && ((style == UP_RED_DOWN_GREEN) || (style == UP_GREEN_DOWN_RED))) {

            if (style == ResManager.UP_RED_DOWN_GREEN) {
                /* standard */
                standardImageMap.put(StaticConst.ICON_ARROW_UP, standardImageMap.get(StaticConst.ICON_ARROW_UP_RED));
                standardImageMap.put(StaticConst.ICON_ARROW_DOWN, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_GREEN));
                standardImageMap.put(StaticConst.ICON_ARROW_UP_LIMIT, standardImageMap
                        .get(StaticConst.ICON_ARROW_UP_LIMIT_RED));
                standardImageMap.put(StaticConst.ICON_ARROW_DOWN_LIMIT, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_LIMIT_GREEN));

                standardImageMap.put(StaticConst.ICON_ARROW_UP_02, standardImageMap
                        .get(StaticConst.ICON_ARROW_UP_RED_02));
                standardImageMap.put(StaticConst.ICON_ARROW_DOWN_02, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_GREEN_02));

                standardImageMap.put(StaticConst.ICON_ARROW_UP_4_MIQ_DQ, standardImageMap
                        .get(StaticConst.ICON_ARROW_UP_RED_4_MIQ_DQ));
                standardImageMap.put(StaticConst.ICON_ARROW_DOWN_4_MIQ_DQ, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_GREEN_4_MIQ_DQ));

                /* soft */
                softImageMap.put(StaticConst.ICON_ARROW_UP, standardImageMap.get(StaticConst.ICON_ARROW_UP_RED));
                softImageMap.put(StaticConst.ICON_ARROW_DOWN, standardImageMap.get(StaticConst.ICON_ARROW_DOWN_GREEN));
                softImageMap.put(StaticConst.ICON_ARROW_UP_LIMIT, standardImageMap
                        .get(StaticConst.ICON_ARROW_UP_LIMIT_RED));
                softImageMap.put(StaticConst.ICON_ARROW_DOWN_LIMIT, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_LIMIT_GREEN));

                softImageMap.put(StaticConst.ICON_ARROW_UP_02, standardImageMap.get(StaticConst.ICON_ARROW_UP_RED_02));
                softImageMap.put(StaticConst.ICON_ARROW_DOWN_02, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_GREEN_02));

                softImageMap.put(StaticConst.ICON_ARROW_UP_4_MIQ_DQ, standardImageMap
                        .get(StaticConst.ICON_ARROW_UP_RED_4_MIQ_DQ));
                softImageMap.put(StaticConst.ICON_ARROW_DOWN_4_MIQ_DQ, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_GREEN_4_MIQ_DQ));

                /* dark */
                darkImageMap.put(StaticConst.ICON_ARROW_UP, standardImageMap.get(StaticConst.ICON_ARROW_UP_RED));
                darkImageMap.put(StaticConst.ICON_ARROW_DOWN, standardImageMap.get(StaticConst.ICON_ARROW_DOWN_GREEN));
                darkImageMap.put(StaticConst.ICON_ARROW_UP_LIMIT, standardImageMap
                        .get(StaticConst.ICON_ARROW_UP_LIMIT_RED));
                darkImageMap.put(StaticConst.ICON_ARROW_DOWN_LIMIT, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_LIMIT_GREEN));

                darkImageMap.put(StaticConst.ICON_ARROW_UP_02, standardImageMap.get(StaticConst.ICON_ARROW_UP_RED_02));
                darkImageMap.put(StaticConst.ICON_ARROW_DOWN_02, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_GREEN_02));
                darkImageMap
                        .put(StaticConst.ICON_CODESEARCH_ASC, standardImageMap.get(StaticConst.ICON_CODESEARCH_ASC));
                darkImageMap.put(StaticConst.ICON_CODESEARCH_DESC, standardImageMap
                        .get(StaticConst.ICON_CODESEARCH_DESC));

                darkImageMap.put(StaticConst.ICON_ARROW_UP_4_MIQ_DQ, standardImageMap
                        .get(StaticConst.ICON_ARROW_UP_RED_4_MIQ_DQ));
                darkImageMap.put(StaticConst.ICON_ARROW_DOWN_4_MIQ_DQ, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_GREEN_4_MIQ_DQ));
            } else if (style == ResManager.UP_GREEN_DOWN_RED) {
                /* standard */
                standardImageMap.put(StaticConst.ICON_ARROW_UP, standardImageMap.get(StaticConst.ICON_ARROW_UP_GREEN));
                standardImageMap
                        .put(StaticConst.ICON_ARROW_DOWN, standardImageMap.get(StaticConst.ICON_ARROW_DOWN_RED));
                standardImageMap.put(StaticConst.ICON_ARROW_UP_LIMIT, standardImageMap
                        .get(StaticConst.ICON_ARROW_UP_LIMIT_GREEN));
                standardImageMap.put(StaticConst.ICON_ARROW_DOWN_LIMIT, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_LIMIT_RED));

                standardImageMap.put(StaticConst.ICON_ARROW_UP_02, standardImageMap
                        .get(StaticConst.ICON_ARROW_UP_GREEN_02));
                standardImageMap.put(StaticConst.ICON_ARROW_DOWN_02, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_RED_02));

                standardImageMap.put(StaticConst.ICON_ARROW_UP_4_MIQ_DQ, standardImageMap
                        .get(StaticConst.ICON_ARROW_UP_GREEN_4_MIQ_DQ));
                standardImageMap.put(StaticConst.ICON_ARROW_DOWN_4_MIQ_DQ, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_RED_4_MIQ_DQ));

                /* soft */
                softImageMap.put(StaticConst.ICON_ARROW_UP, standardImageMap.get(StaticConst.ICON_ARROW_UP_GREEN));
                softImageMap.put(StaticConst.ICON_ARROW_DOWN, standardImageMap.get(StaticConst.ICON_ARROW_DOWN_RED));
                softImageMap.put(StaticConst.ICON_ARROW_UP_LIMIT, standardImageMap
                        .get(StaticConst.ICON_ARROW_UP_LIMIT_GREEN));
                softImageMap.put(StaticConst.ICON_ARROW_DOWN_LIMIT, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_LIMIT_RED));

                softImageMap
                        .put(StaticConst.ICON_ARROW_UP_02, standardImageMap.get(StaticConst.ICON_ARROW_UP_GREEN_02));
                softImageMap.put(StaticConst.ICON_ARROW_DOWN_02, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_RED_02));

                softImageMap.put(StaticConst.ICON_ARROW_UP_4_MIQ_DQ, standardImageMap
                        .get(StaticConst.ICON_ARROW_UP_GREEN_4_MIQ_DQ));
                softImageMap.put(StaticConst.ICON_ARROW_DOWN_4_MIQ_DQ, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_RED_4_MIQ_DQ));

                /* dark */
                darkImageMap.put(StaticConst.ICON_ARROW_UP, standardImageMap.get(StaticConst.ICON_ARROW_UP_GREEN));
                darkImageMap.put(StaticConst.ICON_ARROW_DOWN, standardImageMap.get(StaticConst.ICON_ARROW_DOWN_RED));
                darkImageMap.put(StaticConst.ICON_ARROW_UP_LIMIT, standardImageMap
                        .get(StaticConst.ICON_ARROW_UP_LIMIT_GREEN));
                darkImageMap.put(StaticConst.ICON_ARROW_DOWN_LIMIT, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_LIMIT_RED));

                darkImageMap
                        .put(StaticConst.ICON_ARROW_UP_02, standardImageMap.get(StaticConst.ICON_ARROW_UP_GREEN_02));
                darkImageMap.put(StaticConst.ICON_ARROW_DOWN_02, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_RED_02));
                darkImageMap
                        .put(StaticConst.ICON_CODESEARCH_ASC, standardImageMap.get(StaticConst.ICON_CODESEARCH_ASC));
                darkImageMap.put(StaticConst.ICON_CODESEARCH_DESC, standardImageMap
                        .get(StaticConst.ICON_CODESEARCH_DESC));

                darkImageMap.put(StaticConst.ICON_ARROW_UP_4_MIQ_DQ, standardImageMap
                        .get(StaticConst.ICON_ARROW_UP_GREEN_4_MIQ_DQ));
                darkImageMap.put(StaticConst.ICON_ARROW_DOWN_4_MIQ_DQ, standardImageMap
                        .get(StaticConst.ICON_ARROW_DOWN_RED_4_MIQ_DQ));
            } else {
                System.err.println("[" + ResManager.class.getSimpleName() + "] err UpDownStyle = " + style);
            }
        }
    }
   

    public static Font getFont(String key, double autoResizeRatio) {
        Font font = getFont(key);
        if (font != null) {
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * autoResizeRatio));
        }

        return font;
    }

    /**
     * Get Font by special key.
     * 
     * @param key
     * @return
     */
    public static Font getFont(String key) {
        Font font = null;
        switch (LANGUAGE) {
        case ENG:
            font = engFontMap.get(key);
            break;
        case SC:
            font = scFontMap.get(key);
            break;
        case TC:
            font = tcFontMap.get(key);
            break;
        default:
            font = tcFontMap.get(key);
            break;
        }

        if (font == null) {
            System.err.println("[" + ResManager.class.getSimpleName() + "] get font failed, key = " + key);
            font = new Font("", Font.PLAIN, 30);
        }

        return font;
    }

    /**
     * Get Font by special key.
     * 
     * @param key
     * @return
     */
    public static Font getFont(String key, int language) {
        Font font = null;
        switch (language) {
        case ENG:
            font = engFontMap.get(key);
            break;
        case SC:
            font = scFontMap.get(key);
            break;
        case TC:
            font = tcFontMap.get(key);
            break;
        default:
            font = tcFontMap.get(key);
            break;
        }

        if (font == null) {
            System.err.println("[" + ResManager.class.getSimpleName() + "] get font failed, key = " + key);
            font = new Font("", Font.PLAIN, 30);
        }

        return font;
    }
    
    public static Font getFont(String key, int language, double autoResizeRatio) {   
        Font font = null;
        switch (language) {
        case ENG:
            font = engFontMap.get(key);
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * autoResizeRatio));
            break;
        case SC:
            font = scFontMap.get(key);
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * autoResizeRatio));
            break;
        case TC:
            font = tcFontMap.get(key);
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * autoResizeRatio));
            break;
        default:
            font = tcFontMap.get(key);
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * autoResizeRatio));
            break;
            }
        if (font == null) {
            System.err.println("[" + ResManager.class.getSimpleName() + "] get font failed, key = " + key);
            font = new Font("", Font.PLAIN, (int)(30 * autoResizeRatio));
        }
        return font;
    }
            


    /**
     * Get multi language text by special key.
     * 
     * @param key
     * @return
     */
    public static String getText(String key) {
        String text = null;
        switch (LANGUAGE) {
        case ENG:
            text = engTextMap.get(key);
            break;
        case SC:
            text = scTextMap.get(key);
            break;
        case TC:
            text = tcTextMap.get(key);
            break;
        default:
            text = tcTextMap.get(key);
            break;
        }
        return text;
    }

    /**
     * Get multi language text by special key and language.
     * 
     * @param key
     * @param lang
     * @return
     */
    public static String getText(String key, int lang) {
        String text = null;
        if (lang == TC) {
            text = tcTextMap.get(key);
        } else if (lang == SC) {
            text = scTextMap.get(key);
        } else if (lang == ENG) {
            text = engTextMap.get(key);
        } else {
            System.err.println("There is something wrong with IQ language !");
        }
        return text;
    }

    /**
     * Read field id config file, and save file id of all fields.
     */
    private void loadFieldIDsCfg() {
        fieldIdMap = loadFile(ResManager.FIELD_ID_SERVER_FILE);
        fieldIdMap.putAll(loadFile(ResManager.FIELD_ID_CLIENT_FILE));
    }

    /**
     * Loading the special file and save it to map
     * 
     * @param fileName
     * @param map
     * @return
     */
    private Map<String, String> loadFile(String fileName) {
        Map<String, String> map = new HashMap<String, String>();
        InputStream is = this.getClass().getClassLoader().getResourceAsStream(fileName);
        Properties prop = new Properties();
        try {
            prop.load(is);
            Set<String> nameSet = (Set) (prop.keySet());
            Iterator<String> iter = nameSet.iterator();
            String name = null;
            String value = null;
            while (iter.hasNext()) {
                name = (String) iter.next();
                value = prop.getProperty(name);

                map.put(name, value);
            }
            is.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return map;
    }

    /**
     * Read color config file.<br>
     * There are many kinds color config files for IQ, such as Standard, Soft, Dark.
     */
    private void loadColorCfg() {
        standardColorMap = parseColor(loadFile(ResManager.STANDARD_COLOR_FILE));
        softColorMap = parseColor(loadFile(ResManager.SOFT_COLOR_FILE));
        darkColorMap = parseColor(loadFile(ResManager.DARK_COLOR_FILE));
    }

    private Map<String, Color> parseColor(Map<String, String> map) {
        if (map == null) {
            return null;
        }

        Map<String, Color> colorMap = new HashMap<String, Color>();
        Set set = map.entrySet();
        Iterator iter = set.iterator();

        Map.Entry<String, String> entry = null;
        String key = null;
        String value = null;
        String[] rgb = null;
        Color color = null;
        int red = 0;
        int green = 0;
        int blue = 0;

        Map<String, Color> colorTable = new HashMap<String, Color>();
        String colorTableKey = "";

        while (iter.hasNext()) {
            entry = (Map.Entry) iter.next();
            key = entry.getKey();
            value = entry.getValue();
            rgb = value.split(",");
            red = Integer.parseInt(rgb[0].trim());
            green = Integer.parseInt(rgb[1].trim());
            blue = Integer.parseInt(rgb[2].trim());

            colorTableKey = "" + red + green + blue;
            if (colorTable.containsKey(colorTableKey)) {
                // System.err.println("---> ignore create duplicate color " + colorTableKey);
                color = colorTable.get(colorTableKey);
            } else {
                color = new Color(red, green, blue);
                colorTable.put(colorTableKey, color);
            }

            colorMap.put(key, color);
        }

        return colorMap;
    }

    private void loadImageCfg() {
        // Step 01: load image from files
        standardImageMap = parseImageIcon(loadFile(ResManager.STANDARD_IMAGE_FILE));
        softImageMap = parseImageIcon(loadFile(ResManager.SOFT_IMAGE_FILE));
        darkImageMap = parseImageIcon(loadFile(ResManager.DARK_IMAGE_FILE));

        // Step 02: load image brawn by Java
        loadDrawImage();
    }

    private void loadDrawImage() {
        // Icon 02: subMenu Double Arrow
        ImageIcon subMenuDoubleArrowIcon = cerateDoubleTriangleIcon(null, Color.WHITE, 10, 10, 5);
        standardImageMap.put(StaticConst.ICON_SUB_MENU_DOUBLE_ARROW, subMenuDoubleArrowIcon);
        softImageMap.put(StaticConst.ICON_SUB_MENU_DOUBLE_ARROW, subMenuDoubleArrowIcon);
        darkImageMap.put(StaticConst.ICON_SUB_MENU_DOUBLE_ARROW, subMenuDoubleArrowIcon);

        ImageIcon subMenuTransparentIcon = cerateTransparentIcon(3, 3);
        standardImageMap.put(StaticConst.ICON_SUB_MENU_ARROW_TRANSPARENT, subMenuTransparentIcon);
        softImageMap.put(StaticConst.ICON_SUB_MENU_ARROW_TRANSPARENT, subMenuTransparentIcon);
        darkImageMap.put(StaticConst.ICON_SUB_MENU_ARROW_TRANSPARENT, subMenuTransparentIcon);
    }

    // default width = 6; height= 11;
    public static ImageIcon cerateTriangleIcon(Color bg, Color filledColor, int width, int height) {
        // width = 6+5;
        BufferedImage iconImage = new BufferedImage(width + 2, height + 2, BufferedImage.TRANSLUCENT);
        Graphics2D g2 = iconImage.createGraphics();
        Point p1 = new Point(0, 0);
        Point p2 = new Point(0, 9);

        // Point p3 = new Point(width-1,height/2);
        int h = 5;// (int)(height/2.0+0.5);
        Point p3 = new Point(5, 5);

        g2.setColor(filledColor);
        g2.translate(1, 2);

        Polygon filledPolygon = new Polygon();
        filledPolygon.addPoint(p1.x, p1.y);
        filledPolygon.addPoint(p2.x, p2.y);
        filledPolygon.addPoint(p3.x, p3.y);

        g2.drawPolygon(filledPolygon);

        g2.setColor(filledColor);
        g2.fill(filledPolygon);
        g2.dispose();

        return new ImageIcon(iconImage);
    }

    // default width = 6 +5; height= 11; space = 5;
    public static ImageIcon cerateDoubleTriangleIcon(Color bg, Color filledColor, int width, int height, int space) {
        // width = 6+5;
        BufferedImage iconImage = new BufferedImage(width, height, BufferedImage.TRANSLUCENT);
        Graphics2D g2 = iconImage.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        Point p1 = new Point(0, height);
        Point p2 = new Point(0, 0);
        Point p3 = new Point(width / 2, height / 2); // Adjusted by Stephen in HK.;

        g2.setColor(filledColor);

        Polygon filledPolygon = new Polygon();
        filledPolygon.addPoint(p1.x, p1.y - 1);
        filledPolygon.addPoint(p2.x, p2.y);
        filledPolygon.addPoint(p3.x, p3.y - 1);

        Polygon filledPolygon2 = new Polygon();
        filledPolygon2.addPoint(p1.x, p1.y + 1);
        filledPolygon2.addPoint(p2.x, p2.y);
        filledPolygon2.addPoint(p3.x, p3.y + 1);

        g2.drawPolygon(filledPolygon);

        g2.setColor(filledColor);
        g2.fill(filledPolygon);
        g2.translate(space - 1, -1);
        g2.fill(filledPolygon2);
        g2.dispose();

        return new ImageIcon(iconImage);
    }

    public static ImageIcon cerateTransparentIcon(int width, int height) {
        BufferedImage iconImage = new BufferedImage(width, height, BufferedImage.TRANSLUCENT);
        return new ImageIcon(iconImage);
    }

    public static ImageIcon cerateTriangleImageIcon(Color bg, Color filledColor, int width, int height) {
        width = 6 + 5;
        BufferedImage iconImage = new BufferedImage(width, height, BufferedImage.TRANSLUCENT);
        Graphics2D g2 = iconImage.createGraphics();
        Point p1 = new Point(0, height);
        Point p2 = new Point(0, 0);
        // Point p3 = new Point(width-1,height/2);
        Point p3 = new Point(6, height / 2);

        g2.setColor(filledColor);

        Polygon filledPolygon = new Polygon();
        filledPolygon.addPoint(p1.x, p1.y);
        filledPolygon.addPoint(p2.x, p2.y);
        filledPolygon.addPoint(p3.x, p3.y);

        g2.drawPolygon(filledPolygon);

        g2.setColor(filledColor);
        g2.fill(filledPolygon);
        g2.translate(5, 0);
        g2.fill(filledPolygon);
        // g2.translate(50, 100);
        g2.dispose();

        return new ImageIcon(iconImage);
    }

    private Map<String, ImageIcon> parseImageIcon(Map<String, String> map) {
        if (map == null) {
            return null;
        }

        Map<String, ImageIcon> imageIconMap = new HashMap<String, ImageIcon>();
        Set set = map.entrySet();
        Iterator iter = set.iterator();

        Map.Entry<String, String> entry = null;
        String key = null;
        String value = null;
        ImageIcon icon = null;

        while (iter.hasNext()) {
            entry = (Map.Entry) iter.next();
            key = entry.getKey();
            value = entry.getValue();
            if ((value != null) && (!value.trim().equals(""))) {
                try {
                    icon = new ImageIcon(this.getClass().getClassLoader().getResource(value));
                } catch (Exception e) {
                    System.err.println("[" + this.getClass().getSimpleName() + "] parse icon err, key = " + key
                            + ", value = " + value);
                }
                if (imageIconMap.containsValue(icon)) {
                    System.err.println("[" + this.getClass().getSimpleName() + "] duplicate icon, key = " + key
                            + ", value = " + value);
                }
                imageIconMap.put(key, icon);
            }
        }
        return imageIconMap;
    }

    public static ImageIcon getIcon(String key) {
        ImageIcon icon = null;
        switch (COLOR) {
        case STANDARD_COLOR_STYLE:
            icon = standardImageMap.get(key);
            break;
        case SOFT_COLOR_STYLE:
            icon = softImageMap.get(key);
            break;
        case DARK_COLOR_STYLE:
            icon = darkImageMap.get(key);
            break;
        default:
            icon = standardImageMap.get(key);
            break;
        }
        
        if(icon == null){
        	icon = standardImageMap.get(key);
        }
        
        return icon;
    }

    /**
     * Read font config file.<br>
     * There are many kinds font config files for IQ, such as eng, sc, tc.
     */
    private void loadFontCfg() {
        engFontMap = parseFont(loadFile(ResManager.ENG_FONT_FILE));
        scFontMap = parseFont(loadFile(ResManager.SC_FONT_FILE));
        tcFontMap = parseFont(loadFile(ResManager.TC_FONT_FILE));
    }

    private Map<String, Font> parseFont(Map<String, String> map) {
        if (map == null) {
            return null;
        }

        Map<String, Font> fontMap = new HashMap<String, Font>();
        Set set = map.entrySet();
        Iterator iter = set.iterator();

        Map.Entry<String, String> entry = null;
        String key = null;
        String value = null;

        Font font = null;
        String[] fontStrs = null;
        String fontName = null;
        int fontStyle = Font.PLAIN;
        int fontSize = 100;

        Map<String, Font> fontTable = new HashMap<String, Font>();
        String fontTableKey = "";

        while (iter.hasNext()) {
            entry = (Map.Entry) iter.next();
            key = entry.getKey();
            value = entry.getValue();
            // value = value.trim();
            fontStrs = value.split(",");
            if (fontStrs.length != 3) {
                throw new RuntimeException("parse font error !");
            }

            fontName = fontStrs[0];
            String str = fontStrs[1].trim().toUpperCase();
            if (str.equals("PLAIN")) {
                fontStyle = Font.PLAIN;
            } else if (str.equals("BOLD")) {
                fontStyle = Font.BOLD;
            } else if (str.equals("ITALIC")) {
                fontStyle = Font.ITALIC;
            }
            fontSize = Integer.parseInt(fontStrs[2]);

            fontTableKey = "" + fontName + fontStyle + fontSize;
            if (fontTable.containsKey(fontTableKey)) {
                // System.err.println("---> ignore create duplicate font " + fontTableKey);
                font = fontTable.get(fontTableKey);
            } else {
                font = new Font(fontName, fontStyle, fontSize);
                fontTable.put(fontTableKey, font);
            }

            fontMap.put(key, font);
        }

        return fontMap;
    }

    /**
     * Read multi language config file.<br>
     * There are 3 multi language config fiels for IQ, such as Traditional Chinese, Simple Chinese, English.
     */
    private void loadTextCfg() {
        engTextMap = loadFile(ResManager.ENG_TEXT_FILE);
        scTextMap = loadFile(ResManager.SC_TEXT_FILE);
        tcTextMap = loadFile(ResManager.TC_TEXT_FILE);
    }

    // system config info map
    private Map<String, String> systemConfigMap = new HashMap<String, String>();

    /**
     * Read system config file.<br>
     */
    private void loadSystemCfg() {
        systemConfigMap = loadFile(ResManager.SYSTEM_FILE);

    }

    /**
     * Get system config info, such as IP,Port.
     * 
     * @param key
     * @return
     */
    public String getSystemCfg(String key) {
        return systemConfigMap.get(key);
    }

    // screen compinfo url
    private Map<String, String> screenCompInfoURLMap = new HashMap<String, String>();

    private void loadCompInfoURLCfg() {
        screenCompInfoURLMap = loadFile(SCREENCOMPINFO_URL_FILE);
    }

    public String getCompInfoUrlCfg(String key) {
        return screenCompInfoURLMap.get(key);
    }

    /**
     * The data for keyboard operation loading from config
     */
    /** The map constructed by 3 infoMaps */
    public static Map<String, KeyboardStruct> infoMap;
    /** map that the key is a single Num, and the value is a list start with the key */
    public static Map<String, List<String>> infoOrderMap = new HashMap<String, List<String>>();
    /** The mao store the mapping with keyboardvalue and ScreenIDs */
    public static Map<String, Integer> keyScreenIDMap = new HashMap<String, Integer>();
    public static Map<String, Object> keyScreenObjMap = new HashMap<String, Object>();

    public static List<String> keyList = new ArrayList<String>();

    private void initKeyBoardConfig() {
        /** The map load from config */
        Map<String, String> baseInfoMap = null;
        baseInfoMap = LoadConfig.readValues("keyboardtext.properties");
        infoMap = constructInfoMap(baseInfoMap);
        constructInfoOrderMap(baseInfoMap);
        constructScreenIDMap();
    }

    protected Map<String, KeyboardStruct> constructInfoMap(Map<String, String> baseInfoMap) {
        Map<String, KeyboardStruct> infoMap = new HashMap<String, KeyboardStruct>();
        Iterator<String> iterator = baseInfoMap.keySet().iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            KeyboardStruct keyboardStruct = new KeyboardStruct();
            String key = iterator.next();
            String value = baseInfoMap.get(key);
            String[] values = value.split("\\|");
            String tcName = values[0];
            String scName = values[1];
            String enName = values[2];
            keyboardStruct.setNameTc(tcName);
            keyboardStruct.setNameSc(scName);
            keyboardStruct.setNameEn(enName);
            keyboardStruct.setKey(key);
            infoMap.put(key, keyboardStruct);
        }
        return infoMap;
    }

    /** Construct the map that the key is a single Num, and the value is a list start with the key */
    protected void constructInfoOrderMap(Map<String, String> baseInfoMap) {
        Iterator<String> iterator = baseInfoMap.keySet().iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            String num = iterator.next();
            keyList.add(num);
            if (num.length() == 2) {
                String key = num.substring(0, 1);
                List<String> valueList = infoOrderMap.get(key);
                if (valueList == null) {
                    valueList = new ArrayList<String>();
                    infoOrderMap.put(key, valueList);
                }
                valueList.add(num);
            }
        }
        Collections.sort(keyList);
        String first = keyList.get(0);
        keyList.remove(0);
        keyList.add(first);
    }

    /**
     * Get the structList example : input 1, get 1,11,12...
     */
    public static List<KeyboardStruct> getStructList(String num) {
        List<KeyboardStruct> keyBoardList = new ArrayList<KeyboardStruct>();
        KeyboardStruct currKeyboardStruct = null;
        for (int i = 0; i < keyList.size(); i++) {
            if (keyList.get(i).equals(num.trim())) {
                currKeyboardStruct = infoMap.get(keyList.get(i));
            } else if (keyList.get(i).startsWith(num) && (keyList.get(i).length() == num.trim().length() + 1)) {
                if (!keyList.get(i).endsWith("T")) {
                    keyBoardList.add(infoMap.get(keyList.get(i)));
                }
            }
        }
        if (keyBoardList.size() == 0 && currKeyboardStruct != null) {
            keyBoardList.add(currKeyboardStruct);
        }
        return keyBoardList;
    }

    public static KeyboardStruct getKeyboardStruct(String num) {
        return infoMap.get(num);
    }

    /***/
    public static List<KeyboardStruct> getDefaultStructList() {
        List<KeyboardStruct> keyBoardList = new ArrayList<KeyboardStruct>();
        for (int i = 0; i < keyList.size(); i++) {
            if (keyList.get(i).length() == 1) {
                if (keyList.get(i) != null && !keyList.get(i).endsWith("T")) {
                    keyBoardList.add(infoMap.get(keyList.get(i)));
                }
            }
        }
        return keyBoardList;
    }

    private void constructScreenIDMap() {
        Map<String, Integer> map = new HashMap<String, Integer>();
        keyScreenIDMap.put("1", IQClient.SINGLE_QUOTE_ID);
        keyScreenIDMap.put("11", IQClient.SINGLE_QUOTE_ID);
        keyScreenIDMap.put("12", IQClient.MUTI_QUOTE_ID);
        keyScreenIDMap.put("13", IQClient.MUTI_QUOTE_ID);
        keyScreenIDMap.put("14", IQClient.MUTI_QUOTE_ID);
        keyScreenIDMap.put("15", IQClient.MUTI_QUOTE_ID);
        keyScreenIDMap.put("16", IQClient.MUTI_QUOTE_ID);
        keyScreenIDMap.put("17", IQClient.TRANSACTION_ID);
        keyScreenIDMap.put("18", IQClient.SECURITY_LIST_ID);
        // keyScreenIDMap.put("19", IQClient.LIMIT_ALARM_REPORT_ID);
        keyScreenIDMap.put("19", IQClient.PORTFOLIO_ID);
        keyScreenIDMap.put("1T", IQClient.PORTFOLIO_ID);
        keyScreenIDMap.put("2", IQClient.WAR_CBBC_MONITORING_ID);
        keyScreenIDMap.put("21", IQClient.WAR_CBBC_MONITORING_ID);
        keyScreenIDMap.put("22", IQClient.WAR_CBBC_MONITORING_ID);// ?
        keyScreenIDMap.put("23", IQClient.WAR_CBBC_TURNOVER_ID);
        keyScreenIDMap.put("24", IQClient.WAR_CBBC_MEMO_ID);

        keyScreenIDMap.put("3", IQClient.FUTURE_ID);
        keyScreenIDMap.put("31", IQClient.FUTURE_ID);
        keyScreenIDMap.put("32", IQClient.DUAL_FUTURE_ID);
        keyScreenIDMap.put("33", IQClient.FUTURE_PRICE_DEPTH_ID);
        keyScreenIDMap.put("34", IQClient.OPTION_INDEX_ID);
        keyScreenIDMap.put("4", IQClient.MKT_OVERVIEW_ID);
        keyScreenIDMap.put("41", IQClient.SECTOR_ID);
        keyScreenIDMap.put("42", IQClient.SECTOR_ID);
        keyScreenIDMap.put("43", IQClient.SECTOR_ID);
        keyScreenIDMap.put("44", IQClient.SECTOR_ID);
        keyScreenIDMap.put("45", IQClient.SECTOR_ID);
        keyScreenIDMap.put("46", IQClient.SECTOR_ID);
        keyScreenIDMap.put("47", IQClient.MKT_OVERVIEW_ID);
        keyScreenIDMap.put("48", IQClient.MKT_OVERVIEW_ID);
        keyScreenIDMap.put("49", IQClient.MKT_OVERVIEW_ID);
        keyScreenIDMap.put("5", IQClient.BROKER_MONITORING_ID);
        keyScreenIDMap.put("51", IQClient.BROKER_LIST_ID);
        keyScreenIDMap.put("52", IQClient.BROKER_MONITORING_ID);
        keyScreenIDMap.put("53", IQClient.BROKER_TRANSACTION_ID);
        keyScreenIDMap.put("6", IQClient.NEWS_ID);
        keyScreenIDMap.put("61", IQClient.NEWS_ID);
        keyScreenIDMap.put("62", IQClient.NEWS_ID);
        keyScreenIDMap.put("63", IQClient.NEWS_ID);
        keyScreenIDMap.put("64", IQClient.NEWS_ID);
        // keyScreenIDMap.put("65", IQClient.NEWS_ID);
        // keyScreenIDMap.put("66", IQClient.NEWS_ID);
        // keyScreenIDMap.put("67", IQClient.NEWS_ID);
        // keyScreenIDMap.put("68", IQClient.NEWS_ID);
        keyScreenIDMap.put("7", IQClient.CHART_ID);
        keyScreenIDMap.put("71", IQClient.CHART_ID);
        // map.put("72", IQClient.);
        keyScreenIDMap.put("8", IQClient.SH_ASHARES_QUOTE_ID);
        // keyScreenIDMap.put("81", IQClient.PORTFOLIO_ID);
        // keyScreenIDMap.put("82", IQClient.PORTFOLIO_ID);
        keyScreenIDMap.put("81", IQClient.SH_ASHARES_QUOTE_ID);
        keyScreenIDMap.put("82", IQClient.SH_ASHARES_TRANS_ID);
        keyScreenIDMap.put("83", IQClient.SH_ASHARES_SECTORE_ID);
        keyScreenIDMap.put("841", IQClient.SH_ASHARES_SECTORE_ID);
        keyScreenIDMap.put("842", IQClient.SH_ASHARES_SECTORE_ID);
        keyScreenIDMap.put("843", IQClient.SH_ASHARES_SECTORE_ID);
        keyScreenIDMap.put("844", IQClient.SH_ASHARES_SECTORE_ID);
        keyScreenIDMap.put("851", IQClient.SH_ASHARES_SECTORE_ID);
        keyScreenIDMap.put("852", IQClient.SH_ASHARES_SECTORE_ID);
        keyScreenIDMap.put("853", IQClient.SH_ASHARES_SECTORE_ID);
        keyScreenIDMap.put("854", IQClient.SH_ASHARES_SECTORE_ID);
        keyScreenIDMap.put("86", IQClient.SH_ASHARES_SECTORE_ID);
        keyScreenIDMap.put("87", IQClient.SH_ASHARES_SECURITY_LIST_ID);
        keyScreenIDMap.put("88", IQClient.SH_ASHARES_COMP_INFO_ID);
        // map.put("95", IQClient.);
        // Company Info V6.9.1
        keyScreenIDMap.put("9", IQClient.COMPINFO_ID);
        keyScreenIDMap.put("91", IQClient.COMPINFO_ID);
        keyScreenIDMap.put("92", IQClient.COMPINFO_ID);
        keyScreenIDMap.put("93", IQClient.COMPINFO_ID);
        keyScreenIDMap.put("94", IQClient.COMPINFO_ID);
        keyScreenIDMap.put("95", IQClient.COMPINFO_ID);
        keyScreenIDMap.put("96", IQClient.COMPINFO_ID);

        keyScreenIDMap.put("0", IQClient.SYSTEM_ID);
        keyScreenIDMap.put("01", IQClient.SYSTEM_ID);
        keyScreenIDMap.put("02", IQClient.SYSTEM_ID);
        keyScreenIDMap.put("03", IQClient.SETUP_ID);

        keyScreenObjMap.put("1", null);
        keyScreenObjMap.put("11", null);
        keyScreenObjMap.put("12", StaticConst.SCREENOPTION_MUTIQUOTE_LAYOUT01);
        keyScreenObjMap.put("13", StaticConst.SCREENOPTION_MUTIQUOTE_LAYOUT02);
        keyScreenObjMap.put("14", StaticConst.SCREENOPTION_MUTIQUOTE_LAYOUT03);
        keyScreenObjMap.put("15", StaticConst.SCREENOPTION_MUTIQUOTE_LAYOUT04);
        keyScreenObjMap.put("16", StaticConst.SCREENOPTION_MUTIQUOTE_LAYOUT05);
        keyScreenObjMap.put("17", null);
        keyScreenObjMap.put("18", null);
        keyScreenObjMap.put("19", StaticConst.SCREENOPTION_PORTFOLIO_DEFAULTSCREEN);
        keyScreenObjMap.put("1T", StaticConst.SCREENOPTION_PORTFOLIO_SUMMARY);
        keyScreenObjMap.put("2", StaticConst.SCREENOPTION_WARCBBC_WARMONITORING);
        keyScreenObjMap.put("21", StaticConst.SCREENOPTION_WARCBBC_WARMONITORING);
        keyScreenObjMap.put("22", StaticConst.SCREENOPTION_WARCBBC_CBBCMONITORING);// ?
        keyScreenObjMap.put("23", StaticConst.SCREENOPTION_WARCBBC_TOP10UNDERLYINGTURNOVER);
        keyScreenObjMap.put("24", StaticConst.SCREENOPTION_WARCBBC_WARCBBCMEMO);
        keyScreenObjMap.put("3", null);
        keyScreenObjMap.put("31", null);
        keyScreenObjMap.put("32", null);
        keyScreenObjMap.put("33", null);
        keyScreenObjMap.put("4", StaticConst.SCREENOPTION_MKTOVERVIEW_LOCALINDEX);
        keyScreenObjMap.put("41", StaticConst.SCREENOPTION_SECTOR_TOP50);
        keyScreenObjMap.put("42", StaticConst.SCREENOPTION_SECTOR_INDEXCONSTITUENT);
        keyScreenObjMap.put("43", StaticConst.SCREENOPTION_SECTOR_INDUSTRY);
        keyScreenObjMap.put("44", StaticConst.SCREENOPTION_SECTOR_ASHARE);
        keyScreenObjMap.put("45", StaticConst.SCREENOPTION_SECTOR_HKSH);
        keyScreenObjMap.put("46", StaticConst.SCREENOPTION_SECTOR_OTHERS);
        keyScreenObjMap.put("47", StaticConst.SCREENOPTION_MKTOVERVIEW_LOCALINDEX);
        keyScreenObjMap.put("48", StaticConst.SCREENOPTION_MKTOVERVIEW_GLOBALINDEX);
        keyScreenObjMap.put("49", StaticConst.SCREENOPTION_MKTOVERVIEW_FOREX);
        keyScreenObjMap.put("5", null);
        keyScreenObjMap.put("51", null);
        keyScreenObjMap.put("52", null);
        keyScreenObjMap.put("53", null);
        keyScreenObjMap.put("6", StaticConst.SCREENOPTION_NEWS_ETNETNEWS);
        keyScreenObjMap.put("61", StaticConst.SCREENOPTION_NEWS_ETNETNEWS);
        keyScreenObjMap.put("62", StaticConst.SCREENOPTION_NEWS_COMMENTARYANDTIPS);
        keyScreenObjMap.put("63", StaticConst.SCREENOPTION_NEWS_RUMOURS);
        keyScreenObjMap.put("64", StaticConst.SCREENOPTION_NEWS_HKEXNEWS);
        // keyScreenObjMap.put("65", StaticConst.SCREENOPTION_NEWS_NEWSSEARCH);
        // keyScreenObjMap.put("66", StaticConst.SCREENOPTION_NEWS_MYNEWSFOLDER);
        keyScreenObjMap.put("7", null);
        keyScreenObjMap.put("71", null);
        // map.put("72", IQClient.);
        keyScreenObjMap.put("8", null);
        keyScreenObjMap.put("81", null);
        keyScreenObjMap.put("82", null);
        keyScreenObjMap.put("83", StaticConst.SCREENOPTION_ASHARE_SECTOR_INDEXCONSTITUENT);
        keyScreenObjMap.put("841", StaticConst.SCREENOPTION_SH_SHARE_SECTOR_SHHK);
        keyScreenObjMap.put("842", StaticConst.SCREENOPTION_SH_SHARE_SECTOR_TOP50);
        keyScreenObjMap.put("843", StaticConst.SCREENOPTION_SH_SHARE_SECTOR_INDUSTRY);
        keyScreenObjMap.put("844", StaticConst.SCREENOPTION_SH_SHARE_SECTOR_ST);
        keyScreenObjMap.put("851", StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_SZHK);
        keyScreenObjMap.put("852", StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_TOP50);
        keyScreenObjMap.put("853", StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_INDUSTRY);
        keyScreenObjMap.put("854", StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_ST);
        keyScreenObjMap.put("86", StaticConst.SCREENOPTION_ASHARE_SECTOR_AHSHARE);
        keyScreenObjMap.put("87", StaticConst.SCREEN_TYPE_ASHARE_SEC_LIST);
        keyScreenObjMap.put("88", null);

        // Company Info V6.9.1
        keyScreenObjMap.put("9", StaticConst.SCREENOPTION_COMPINFO_OVERVIEW);
        keyScreenObjMap.put("91", StaticConst.SCREENOPTION_COMPINFO_OVERVIEW);
        keyScreenObjMap.put("92", StaticConst.SCREENOPTION_COMPINFO_DIVIDEND);
        keyScreenObjMap.put("93", StaticConst.SCREENOPTION_COMPINFO_RESULTANNOUNCEMENT);
        keyScreenObjMap.put("94", StaticConst.SCREENOPTION_COMPINFO_SHORTSELL);
        keyScreenObjMap.put("95", StaticConst.SCREENOPTION_COMPINFO_IPOOVERVIEW);
        keyScreenObjMap.put("96", StaticConst.SCREENOPTION_COMPINFO_ECONDATA);

        // Disclaimer V7.3
        keyScreenObjMap.put("03", StaticConst.SCREENOPTION_SETUP_DISCLAIMER);
    }

    public static Integer getScreenID(String actionKey) {
        return keyScreenIDMap.get(actionKey);
    }

    public static Object getScreenObject(String actionKey) {
        return keyScreenObjMap.get(actionKey);
    }

    /** Load key ingnor in the textfield in each screen */
    static Map<Integer, String[]> keyIgnorMap = new HashMap<Integer, String[]>();

    public static void loadKeyIgnorCfg() {
        keyIgnorMap = LoadConfig.readKeyIgnor("keyignor.properties");
    }

    public static String[] getIgnorKeys(Integer screenID) {
        return keyIgnorMap.get(screenID);
    }

    /** The description of the key operation for each screen */
    public final static String MULTIPLY1 = "Multiply1";
    public final static String UP_DOWN1 = "Up_Down1";
    public final static String ADD_SUBTRACT1 = "Add_Subtract";
    private static Map<String, PopupInfoStruct> keyPadDesMap = new HashMap<String, PopupInfoStruct>();
    private static Map<String, String> screenIDInfoMap = new HashMap<String, String>();
    private static Map<String, List<PopupInfoStruct>> screenIDInfoStructMap = new HashMap<String, List<PopupInfoStruct>>();

    private void loadkeyPadDes() {
        keyPadDesMap = LoadConfig.readKeyPadInfo("keypadinfo.properties");
        screenIDInfoMap = LoadConfig.readValues("screenkeypad.properties");
        Iterator<String> iterator = screenIDInfoMap.keySet().iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            String screenKey = iterator.next();
            String[] keypadInfo = screenIDInfoMap.get(screenKey).split("\\|");
            List<PopupInfoStruct> list = new ArrayList<PopupInfoStruct>();
            for (int j = 0; j < keypadInfo.length; j++) {
                String padKey = keypadInfo[j];
                PopupInfoStruct popupInfoStruct = keyPadDesMap.get(padKey);
                list.add(popupInfoStruct);
            }
            screenIDInfoStructMap.put(screenKey, list);
        }
    }

    public static List<PopupInfoStruct> getScreenPopupInfo(String screenID) {
        return screenIDInfoStructMap.get(screenID);
    }

    public static Point getRBPoint(RootPaneContainer topContainer, Component comp) {
        if (comp == null) {
            return new Point(330, 120);
        }
        Container container = null;
        if (topContainer instanceof Window) {
            container = (Window) topContainer;
        } else if (topContainer instanceof Applet) {
            container = (Applet) topContainer;
        }
        if (!container.isShowing()) {
            return new Point(330, 120);
        }
        Point p = container.getLocationOnScreen();
        IQController iqController = IQController.getInstance();
        int iqMode = iqController.getIQMode();
        Frame frame = IQPanel.findParentFrame(comp);
        int insetY = frame.getInsets().top;
        int insetX = frame.getInsets().left;
        if (!IQClient.startFromMIQ && iqMode == IQClient.FIQ_MODE && IQClient.startFromApplet) {
            return new Point((int) (comp.getLocationOnScreen().getX() - p.getX() + comp.getWidth()), (int) (comp
                    .getLocationOnScreen().getY() - p.getY())
                    + insetY + 32);
        } else if (!IQClient.startFromMIQ && iqMode == IQClient.FIQ_MODE && !IQClient.startFromApplet) {
            return new Point((int) (comp.getLocationOnScreen().getX() - p.getX() + comp.getWidth()), (int) (comp
                    .getLocationOnScreen().getY() - p.getY())
                    + insetY);
        } else if (IQClient.startFromMIQ && iqMode == IQClient.FIQ_MODE) {
            return new Point((int) (comp.getLocationOnScreen().getX() - p.getX() + comp.getWidth() - insetX),
                    (int) (comp.getLocationOnScreen().getY() - p.getY()));
        } else {
            return new Point((int) (comp.getLocationOnScreen().getX() - p.getX() + comp.getWidth()), (int) (comp
                    .getLocationOnScreen().getY() - p.getY()));
        }
    }

    public static boolean isUpdateIndicate() {
        return isUpdateIndicate;
    }

    public static void setUpdateIndicate(boolean isUpdateIndicate) {
        ResManager.isUpdateIndicate = isUpdateIndicate;
    }

    public static boolean isLimitAlarmInside() {
        return isLimitAlarmInside;
    }

    public static void setLimitAlarmInside(boolean isLimitAlarmInside) {
        ResManager.isLimitAlarmInside = isLimitAlarmInside;
    }

}
