package com.etnet.storage.iqstorage;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import com.etnet.storage.struct.newsstruct.NewsFilterInfo;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.storage.struct.newsstruct.NewsInfoMap;
import com.etnet.ui.ResManager;
import com.etnet.ui.translog.Util;

/**
 * @classname : NewsStorage.java
 * @author : chris
 * @version :
 * @data : 2010-5-25
 */
public class NewsStorage {
    public final static int NEWS_STATE_ADD = 0;
    public final static int NEWS_STATE_UPDATE = 1;
    public final static int NEWS_STATE_REMOVE = 2;

    public final static String LANG_EN = "E";
    public final static String LANG_CH = "T";

    public final static String ETN = "ETN";
    public final static String TIP = "TIP";
    public final static String ETR = "ETR";
    public final static String EXC = "EXC";
    public final static String LTC = "LTC";
    public final static String GLC = "GLC";
    public final static String ETE = "ETE";
    public final static String EXN = "EXN";
    public final static String LTN = "LTN";
    public final static String GLN = "GLN";

    /** Judged by News language */
    public static String TARGET_KEYWORD = "\u95dc\u9375\u5b57";
    public static String TARGET_CODE = "\u4ee3\u865f";
    public static String TARGET_TOPIC = "\u6b04\u76ee";
    public static String TARGET_INDUSTRY = "\u884c\u696d";
    public static String TARGET_TYPE = "\u5206\u985e";
    public static String TARGET_MUTI = "\u7d9c\u5408";

    public static String CONTENT_DEFAULT = "\u5167\u5bb9\u5373\u5c07\u5831\u5c0e";

    public static String REARCH_ALL = "\u5168\u90e8";
    public static String ETNET = "\u7d93\u6fdf\u901a\u65b0\u805e";
    public static String HKEX = "\u6e2f\u4ea4\u6240\u65b0\u805e";
    /** Top Menu */
    public final static String ETNET_NEWS = "\u7d93\u6fdf\u901a\u65b0\u805e";
    public final static String EN_ETNET_NEWS = "ET Net News";
    public final static String COMMENTARY = "\u8a55\u8ad6";
    public final static String EN_COMMENTARY = "Commentary";
    public final static String TIPS = "\u8cbc\u58eb";
    public final static String EN_TIPS = "Tips";
    public final static String ALL_RUMOUR = "\u6240\u6709\u50b3\u805e";
    public final static String ALL_TIPS = "\u6240\u6709\u8cbc\u58eb";
    public final static String EN_ALL_RUMOUR = "All Rumour";
    public final static String MY_NEWS = "My News";
    public final static String RUMOUR = "\u50b3\u805e";
    public final static String SUBRUMOUR = "\u50b3\u805e ";
    public final static String EN_RUMOUR = "Rumour";
    public final static String YUGANG = "\u9b5a\u7f38\u535a\u5ba2";
    public final static String HKEX_NEWS = "\u6e2f\u4ea4\u6240\u65b0\u805e";
    public final static String EXCHANGE_NEWS = "\u4ea4\u6613\u6240\u8a0a\u606f";
    public final static String LISTING_NEWS = "\u4e0a\u5e02\u516c\u53f8\u8a0a\u606f";
    public final static String GEM_NEWS = "\u5275\u696d\u677f\u4e0a\u5e02\u516c\u53f8";
    public final static String EN_HKEX_NEWS = "HKEx News";
    public final static String EN_EXCHANGE_NEWS = "Exchange News";
    public final static String EN_LISTING_NEWS = "Listing News";
    public final static String EN_GEM_NEWS = "GEM News";

    /** Tree Menu */
    public final static String ALL_ETN = "\u5168\u90e8";
    public final static String ALL_ETE = "All";
    public final static String ALL_HK_CHI = "\u5168\u90e8";
    public final static String ALL_HK_ENG = "All";
    public final static String EDITOR_CHOICE = "\u7de8\u8f2f\u63a8\u4ecb";
    public final static String HOT_TOPICS = "\u7126\u9ede\u5c08\u984c";
    public final static String ASHARE_NEWS = "A \u80A1\u65B0\u805E";
    public final static String HOT_TOPICS_1 = "\u3010";
    public final static String HOT_TOPICS_2 = "\u3011";
    public final static String CHINA_NEWS = "\u570b\u4f01\u7d05\u7c4c";
    public final static String CHINA_NEWS_C1 = "\u4e2d\u570b\u7d93\u6fdf";
    public final static String CHINA_NEWS_L6 = "\u4e2d\u570b\u696d\u52d9";
    public final static String EN_CHINA_NEWS = "China News";
    public final static String EN_CHINA_NEWS_C1 = "China Economic";
    public final static String EN_CHINA_NEWS_L6 = "\u4e2d\u570b\u696d\u52d9";
    public final static String BLOCK_TRADE = "\u5927\u624b\u7570\u52d5";
    public final static String BLOCK_TRADE_1 = "\u7570\u52d5\u80a1";
    public final static String BLOCK_TRADE_2 = "\u5927\u624b\u6210\u4ea4";
    public final static String BLOCK_TRADE_3 = "\u4e2d\u8cc7\u7570\u52d5";
    public final static String EN_BLOCK_TRADE = "Block Trade";
    public final static String EN_BLOCK_TRADE_1 = "BLOCK TRADE";
    public final static String RESULT_AN = "\u696d\u7e3e\u516c\u5e03";
    public final static String RESULT_AN_1 = "\u696d\u7e3e\u516c\u5e03";
    public final static String EN_RESULT_AN = "Result Announcements";
    public final static String RESEARCH_RE = "\u7814\u7a76\u5831\u544a";
    public final static String RESEARCH_RE_L17 = "\u5238\u5546\u5831\u544a";
    public final static String RESEARCH_RE_L5 = "\u7d93\u7d00\u6d3b\u52d5";
    public final static String EN_RESEARCH_RE = "Research Report";
    public final static String EN_RESEARCH_RE_L17 = "Brokerage Report";
    public final static String EN_RESEARCH_RE_L5 = "Brokerage Activities";
    public final static String COMPANY_NEWS = "\u516c\u53f8\u6d88\u606f";
    public final static String COMPANY_NEWS_L2 = "\u696d\u52d9\u72c0\u6cc1";
    public final static String COMPANY_NEWS_L7 = "\u6d77\u5916\u696d\u52d9";
    public final static String COMPANY_NEWS_L9 = "\u6536\u8cfc\u5408\u4f75";
    public final static String COMPANY_NEWS_L10 = "\u4eba\u4e8b\u67b6\u69cb";
    public final static String COMPANY_NEWS_L11 = "\u80a1\u6b0a\u8b8a\u52d5";
    public final static String COMPANY_NEWS_L13 = "\u878d\u8cc7\u96c6\u8cc7";
    public final static String COMPANY_NEWS_L15 = "\u8ca1\u653f\u7d50\u69cb";
    public final static String COMPANY_NEWS_L16 = "\u8a34\u8a1f\u6f84\u6e05";
    public final static String EN_COMPANY_NEWS = "Company News";
    public final static String EN_COMPANY_NEWS_L2 = "Business Operations";
    public final static String EN_COMPANY_NEWS_L7 = "Overseas Business";
    public final static String EN_COMPANY_NEW0S_L9 = "Merger & Acquisitions";
    public final static String EN_COMPANY_NEWS_L10 = "Personnel Changes";
    public final static String EN_COMPANY_NEWS_L11 = "Sharehoding Changes";
    public final static String EN_COMPANY_NEWS_L13 = "Fund-raisings";
    public final static String EN_COMPANY_NEWS_L15 = "Financial Restructuring";
    public final static String EN_COMPANY_NEWS_L16 = "Lawsuits & Clarifications";
    public final static String MACRO_ECON = "\u5916\u570d\u7d93\u6fdf";
    public final static String MACRO_ECON_1 = "\u5916\u570d\u7d93\u6fdf";
    public final static String EN_MACRO_ECON = "Macro Economy";
    public final static String EN_MACRO_ECON_1 = "Macro Economy";
    public final static String MARKET_TREND = "\u5927\u5e02\u52d5\u5411";
    public final static String MARKET_TREND_L8 = "\u5e02\u5834\u8d70\u52e2";
    public final static String MARKET_TREND_H1 = "\u9999\u6e2f\u7d93\u6fdf";
    public final static String MARKET_TREND_E1 = "\u5b98\u65b9\u76f8\u95dc\u6a5f\u69cb";
    public final static String MARKET_TREND_1 = "u795e\u5dde\u6578\u64da";
    public final static String MARKET_TREND_2 = "u4e2d\u570b\u6578\u64da\u5099\u5fd8";
    public final static String MARKET_TREND_3 = "u62cb\u7a7a\u8ffd\u8e64";
    public final static String MARKET_TREND_4 = "u5fa9\u724c\u5099\u5fd8";
    public final static String MARKET_TREND_5 = "u505c\u724c\u5099\u5fd8";
    public final static String MARKET_TREND_6 = "\u300a\u80a1\u6b0a\u8b8a\u52d5\u300b\u4e3b\u8981\u80a1\u6771\u6301\u80a1\u91cf\u8b8a\u52d5\u4e00\u89bd\u8868";
    public final static String MARKET_TREND_7 = "\u300a\u57fa\u91d1\u8ffd\u8e64\u300b\u57fa\u91d1\u589e\u6e1b\u4e0a\u5e02\u516c\u53f8\u6b0a\u76ca\u6982\u89bd";
    public final static String MARKET_TREND_8 = "\u4eca\u660e\u7d93\u6fdf\u52d5\u5411\u5099\u5fd8";
    public final static String MARKET_TREND_9 = "\u65b0\u80a1\u4e0a\u5e02\u65e5\u671f\u5099\u5fd8";
    public final static String MARKET_TREND_10 = "\u7d0d\u6307\u300c\u4e03\u96c4\u300d\u6628\u665a\u80a1\u50f9\u8868\u73fe\u4e00\u89bd";
    public final static String MARKET_TREND_11 = "\u7d0d\u6307\u300c\u4e03\u96c4\u300d\u4e0a\u5468\u4e94\u80a1\u50f9\u8868\u73fe\u4e00\u89bd";
    public final static String EN_MARKET_TREND = "Market Trends";
    public final static String EN_MARKET_TREND_1 = "Hong Kong Financial Event Memorandum";
    public final static String EN_MARKET_TREND_2 = "News Listings Memorandum";
    public final static String EN_MARKET_TREND_3 = "US-listed HK Stocks/ADR Closing Prices";
    public final static String EN_MARKET_TREND_4 = "HK-listed Nasdaq-Amex Share Prices";
    public final static String EN_MARKET_TREND_5 = "Latest US$ exchange rates";

    public final static String EN_MARKET_TREND_L8 = "Market Trends";
    public final static String EN_MARKET_TREND_H1 = "HK economic indicators";
    public final static String EN_MARKET_TREND_E1 = "Regulatory bodies";

    // public final static String EVENT_MEMO = "\u7d93\u6fdf\u5099\u5fd8";
    // public final static String EVENT_MEMO_1 = "u795e\u5dde\u6578\u64da";
    // public final static String EVENT_MEMO_2 = "u4e2d\u570b\u6578\u64da\u5099\u5fd8";
    // public final static String EVENT_MEMO_3 = "u62cb\u7a7a\u8ffd\u8e64";
    // public final static String EVENT_MEMO_4 = "u5fa9\u724c\u5099\u5fd8";
    // public final static String EVENT_MEMO_5 = "u505c\u724c\u5099\u5fd8";
    // public final static String EVENT_MEMO_6 =
    // "\u300a\u80a1\u6b0a\u8b8a\u52d5\u300b\u4e3b\u8981\u80a1\u6771\u6301\u80a1\u91cf\u8b8a\u52d5\u4e00\u89bd\u8868";
    // public final static String EVENT_MEMO_7 =
    // "\u300a\u57fa\u91d1\u8ffd\u8e64\u300b\u57fa\u91d1\u589e\u6e1b\u4e0a\u5e02\u516c\u53f8\u6b0a\u76ca\u6982\u89bd";
    // public final static String EVENT_MEMO_8 = "\u4eca\u660e\u7d93\u6fdf\u52d5\u5411\u5099\u5fd8";
    // public final static String EVENT_MEMO_9 = "\u65b0\u80a1\u4e0a\u5e02\u65e5\u671f\u5099\u5fd8";
    // public final static String EVENT_MEMO_10 =
    // "\u7d0d\u6307\u300c\u4e03\u96c4\u300d\u6628\u665a\u80a1\u50f9\u8868\u73fe\u4e00\u89bd";
    // public final static String EVENT_MEMO_11 =
    // "\u7d0d\u6307\u300c\u4e03\u96c4\u300d\u4e0a\u5468\u4e94\u80a1\u50f9\u8868\u73fe\u4e00\u89bd";
    // public final static String EN_EVENT_MEMO = "Financial Event Memo";
    // public final static String EN_EVENT_MEMO_1 = "Hong Kong Financial Event Memorandum";
    // public final static String EN_EVENT_MEMO_2 = "News Listings Memorandum";
    public final static String IPO = "\u65b0\u80a1\u4e0a\u5e02";
    public final static String IPO_1 = "\u4e0a\u5e02\u639b\u724c";
    public final static String EN_IPO = "IPO";
    // public final static String ETF = "\u300a\uff25\uff34\uff26\u300b";
    public final static String ETF = "\uff25\uff34\uff26\u65b0\u805e";
    public final static String ETF_SEARCH = "\uff25\uff34\uff26";
    public final static String ETF_1 = "\u300a\uff25\uff34\uff26\u300b";
    public final static String EN_ETF = "ETF";
    public final static String EN_ETF_1 = "ETF";
    public final static String WARRANT_NEWS = "\u6b0a\u8b49/\u725b\u718a\u8b49";
    public final static String WARRANT_CBBC = "\u6b0a\u8b49/\u725b\u718a\u8b49";
    public final static String WARRANT_CBBC_L14 = "\u767c\u5099\u514c\u8b49";
    public final static String EN_WARRANT_CBBC = "Warrant/CBBC";
    public final static String EN_WARRANT_CBBC_L14 = "Warrant Issues";
    public final static String FOREX_METALS = "\u9ec3\u91d1\u5916\u532f";
    public final static String FOREX_METALS_M1 = "\u8ca8\u5e63";
    public final static String FOREX_METALS_M8 = "\u5916\u532f";
    public final static String FOREX_METALS_M6 = "\u8cb4\u91d1\u5c6c";
    public final static String EN_FOREX_METALS = "Forex/Metals";
    public final static String EN_FOREX_METALS_M1 = "Money Market";
    public final static String EN_FOREX_METALS_M8 = "Forex";
    public final static String EN_FOREX_METALS_M6 = "Precious Metal";
    public final static String GLOBAL_STOCK_MARKET = "\u5916\u570d\u7d93\u6fdf";
    public final static String GLOBAL_STOCK_MARKET_F1 = "\u5916\u570b\u7d93\u6fdf";
    public final static String GLOBAL_STOCK_MARKET_L19 = "\u7d93\u6fdf\u6578\u64da";
    public final static String EN_GLOBAL_STOCK_MARKET = "Global Stock Market";
    public final static String EN_GLOBAL_STOCK_MARKET_F1 = "Overseas Economic Indicators";
    public final static String EN_GLOBAL_STOCK_MARKET_L19 = "Economic Data";
    public final static String HK_Economy = "\u7d93\u6fdf\u6d88\u606f";
    public final static String HK_Economy_E1 = "\u5b98\u65b9\u76f8\u95dc\u6a5f\u69cb";
    public final static String HK_Economy_H1 = "\u9999\u6e2f\u7d93\u6fdf";
    public final static String EN_HK_Economy = "HK Economy";
    public final static String PROPERTY_BUSINESS = "\u5730\u7522\u696d\u52d9";
    public final static String PROPERTY_BUSINESS_L4 = "\u5730\u7522\u696d\u52d9";
    public final static String PROPERTY_BUSINESS_L3 = "\u57fa\u5efa\u696d\u52d9";
    public final static String EN_PROPERTY_BUSINESS = "Property Business";
    public final static String EN_PROPERTY_BUSINESS_L4 = "Property Business";
    public final static String EN_PROPERTY_BUSINESS_L3 = "Infrastructures";
    public final static String OTHER = "\u5176\u4ed6\u6b04\u76ee";
    public final static String EN_OTHER = "Others";

    public final static String ALL_EXPERT = "\u6240\u6709\u540d\u5bb6";

    public final static String MED_ETNETEN = "Med ETNet EN";
    public final static String MED_ETNETCH_RUMOURS = "Med ETNEet CH & Rumours";

    /** These are for the news alert setup */
    public final static String ALERT_RESULT = "\u696d\u7e3e\u516c\u5e03";
    public final static String ALERT_RESEARCH = "\u7814\u7a76\u5831\u544a";
    public final static String ALERT_CORPORATE = "\u4f01\u696d\u7ba1\u6cbb";
    public final static String ALERT_CHANGES = "\u80a1\u6b0a\u8b8a\u52d5";
    public final static String ALERT_RUMOURS = "\u50b3\u805e";
    public final static String ALERT_SELECT = "\u9078\u64c7\u540d\u5bb6";

    /**
     * key : type and categorys, value : Set<NewsID>
     */
    private Map<String, Set<String>> typeMap = Collections.synchronizedMap(new HashMap<String, Set<String>>());

    /**
     * key : Commentary names, value : Set<NewsID>
     */
    private Map<String, Set<String>> commMap = Collections.synchronizedMap(new HashMap<String, Set<String>>());
    /** The list for Commentary under the treemenu ALL_COMMENTARY */
    private Set<String> commSet = Collections.synchronizedSet(new HashSet<String>());

    /***/
    /**
     * key : newsID value : newsInfo
     */
    private NewsInfoMap newsInfoMap = new NewsInfoMap();
    /**
     * key : type value : categoryTree
     */
    private Map<String, Map<String, Set<String>>> categoryMap = Collections
            .synchronizedMap(new HashMap<String, Map<String, Set<String>>>());

    private Set<String> industrySet = Collections.synchronizedSet(new HashSet<String>());

    /** The set for all the newsID */
    private Set<String> newsIDSet = new HashSet<String>();

    public Map<String, Set<String>> getTypeMap() {
        return this.typeMap;
    }

    public Map<String, Set<String>> getCommMap() {
        return this.commMap;
    }

    public Set<String> getCommSet() {
        return commSet;
    }

    public List<String> getCommList() {
        List<String> clone = new Vector<String>(commSet);
        Collections.sort(clone);
        return clone;
    }

    public synchronized NewsInfoMap getNewsInfoMap() {
        return this.newsInfoMap;
    }

    public synchronized void addToNewsIDSet(String newsID) {
        newsIDSet.add(newsID);
    }

    public boolean isValidNewsID(String newsID) {
        return newsIDSet.contains(newsID);
    }

    /** Change myNews folder */
    public synchronized void changeMyNewsState(List<String> newsIDs, boolean isAdd) {
        for (int i = 0; i < newsIDs.size(); i++) {
            NewsInfo info = newsInfoMap.getNewsInfo(newsIDs.get(i));
            if (info != null) {
                info.setMyNews(isAdd);
            }
        }
        Set<String> typeSet = typeMap.get(MY_NEWS);
        if (typeSet == null) {
            typeSet = new HashSet<String>();
            typeMap.put(MY_NEWS, typeSet);
        }
        if (isAdd) {
            if (typeSet.size() > 400) {
                // JOptionPane.showMessageDialog(null, ResManager.getText("NewsScreen.MyFolderLimit"), ResManager
                // .getText("NewsScreen.MyFolderLimit"), JOptionPane.INFORMATION_MESSAGE);
                Util.showMessageDialog(null, ResManager.getText("NewsScreen.MyFolderLimit"));
            } else
                typeSet.addAll(newsIDs);
        } else {
            typeSet.removeAll(newsIDs);
        }
    }

    public Map<String, Map<String, Set<String>>> getAllCatMap() {
        return this.categoryMap;
    }

    public Map<String, Set<String>> getCategoryMap(String title) {
        return this.categoryMap.get(title);
    }

    /** Get newsInfos by the key, the key can be type, category and so on */
    /** Most of the types and categorys can be filtered by the typeMap */
    public synchronized NewsInfoList getNewsInfos(String key) {
        NewsInfoList infoList = new NewsInfoList();
        Set<String> keySet = typeMap.get(key);
        if (keySet == null) {
            return null;
        } else {
            Iterator<String> iterator = keySet.iterator();
            for (int i = 0; iterator.hasNext(); i++) {
                String string = iterator.next();
                NewsInfo info = newsInfoMap.getNewsInfo(string);
                NewsInfo clone = null;
                if (info != null && info.getNewsType() != null && info.getNewsHeadLine() != null && info.getNewsHeadLine().trim() != "" 
                        && (!info.isRestricted() && info.getNewsState() != NewsStorage.NEWS_STATE_REMOVE)) {
                    clone = info.clone();
                    infoList.add(clone);
                }
            }
        }

        return infoList;
    }

    /** Commentarys, get to infoList for the categorys */
    public synchronized NewsInfoList getCommInfos(String key) {
        NewsInfoList infoList = new NewsInfoList();
        Set<String> keySet = commMap.get(key);
        if (keySet == null) {
            return null;
        } else {
            Iterator<String> iterator = keySet.iterator();
            for (int i = 0; iterator.hasNext(); i++) {
                String string = iterator.next();
                NewsInfo info = newsInfoMap.getNewsInfo(string);
                NewsInfo clone = null;
                if (info.getNewsType() != null && info.getNewsHeadLine() != null && info.getNewsHeadLine().trim() != ""
                		&& (!info.isRestricted() && info.getNewsState() != NewsStorage.NEWS_STATE_REMOVE)) {
                    clone = info.clone();
                    infoList.add(clone);
                }
            }
        }
        return infoList;
    }

    /** Filter by relatedCode */
    public synchronized NewsInfoList getRelCodeInfos(NewsFilterInfo filterInfo, String lang) {
        NewsInfoList infoList = new NewsInfoList();
        if (filterInfo.getCodeStruct() == null) {
            return null;
        }
        List<String> relatedCodes = filterInfo.getCodeStruct().toList();
        for (int j = 0; j < relatedCodes.size(); j++) {
            String relatedCode = relatedCodes.get(j);
            Set<String> keySet = typeMap.get(relatedCode);
            if (keySet == null) {
                continue;
            } else {
                Iterator<String> iterator = keySet.iterator();
                for (int i = 0; iterator.hasNext(); i++) {
                    String string = iterator.next();
                    NewsInfo info = newsInfoMap.getNewsInfo(string);
                    NewsInfo clone = null;
                    if (info.getNewsType() != null && info.getNewsHeadLine() != null
                            && info.getNewsHeadLine().trim() != "" && info.getNewsLang().equals(lang)
                            && containsRelatedCode(Arrays.asList(info.getRelatedStocks()), relatedCode)
                            && (!info.isRestricted() && info.getNewsState() != NewsStorage.NEWS_STATE_REMOVE)) {
                        clone = info.clone();
                        infoList.add(clone);
                    }
                }
            }
        }
        return infoList;
    }

    private boolean containsRelatedCode(List<String> infoList, String relatedCode) {
        String[] relatedCodes = relatedCode.split("\\$");
        for (int i = 0; i < relatedCodes.length; i++) {
            if (infoList.contains(relatedCodes[i])) {
                return true;
            }
        }
        return false;
    }

    /** Filter the news by keyword */
    public synchronized NewsInfoList getNewsFilterInfos(NewsFilterInfo filterInfo) {
        NewsInfoList infoList = new NewsInfoList();
        String keyword = filterInfo.getKeyword();
        String target = filterInfo.getTarget();
        String type = filterInfo.getType();
        Iterator<String> iterator = newsInfoMap.getMap().keySet().iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            String newsID = iterator.next();
            NewsInfo info = newsInfoMap.getNewsInfo(newsID);
            String headLine = info.getNewsHeadLine();

            if (headLine != null && headLine.toLowerCase().indexOf(keyword.toLowerCase()) != -1) {
                if (type.equals(NewsStorage.COMMENTARY)) {
                    if (info.getNewsTreeMenu().contains(NewsStorage.COMMENTARY)) {
                        infoList.add(info);
                    }
                } else {
                    if (info.getNewsBelong().contains(type)) {
                        infoList.add(info);
                    }
                }
            }
        }
        return infoList;
    }

    public Set<String> getIndustrySet() {
        return this.industrySet;
    }

    public static void setTarget(int newsLang) {
        TARGET_KEYWORD = ResManager.getText("NewsScreen.Target_Keyword", newsLang);
        TARGET_CODE = ResManager.getText("NewsScreen.Target_Code", newsLang);
        TARGET_TOPIC = ResManager.getText("NewsScreen.Target_Topic", newsLang);
        TARGET_INDUSTRY = ResManager.getText("NewsScreen.Target_Industry", newsLang);
        TARGET_TYPE = ResManager.getText("NewsScreen.Target_Type", newsLang);
        TARGET_MUTI = ResManager.getText("NewsScreen.Target_Muti", newsLang);
        // ALL = ResManager.getText("NewsScreen.Type_All", newsLang);
        CONTENT_DEFAULT = ResManager.getText("NewsScreen.Content_Default", newsLang);
        ETNET = ResManager.getText("NewsScreen.ETNetNews", newsLang);
        // HKEX = ResManager.getText("NewsScreen.HKEx", newsLang);
    }

    public NewsInfo getNewsInfo(String newsID) {
        NewsInfo clone = null;
        NewsInfo info = newsInfoMap.getNewsInfo(newsID);
        if (info != null) {
            clone = info.clone();
        }
        return clone;
    }

    public NewsInfoList getNewsInfos(List<String> newsIDs) {
        NewsInfoList infoList = new NewsInfoList();
        for (int i = 0; i < newsIDs.size(); i++) {
            if (newsInfoMap.getNewsInfo(newsIDs.get(i)) != null) {
                if (newsInfoMap.getNewsInfo(newsIDs.get(i)) != null) {
                    NewsInfo info = newsInfoMap.getNewsInfo(newsIDs.get(i)).clone();
                    infoList.add(info);

                }
            }
        }
        return infoList;
    }
}
