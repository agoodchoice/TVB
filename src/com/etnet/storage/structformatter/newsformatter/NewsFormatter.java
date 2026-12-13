package com.etnet.storage.structformatter.newsformatter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.json.JSONException;
import org.json.JSONObject;

import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.storage.struct.newsstruct.NewsInfoMap;
import com.etnet.storage.structformatter.Formatter;
import com.etnet.ui.ResManager;
import com.etnet.utilities.JsonReader;

// import com.sun.org.apache.xml.internal.resolver.helpers.PublicId;

/**
 * @classname : NewsFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-5-24
 */
public class NewsFormatter implements Formatter {

    private final static String TYPE = "NewsType";
    private final static String ISCONTENTREADY = "IsContentReady";
    private final static String LANG = "NewsLang";
    private final static String DATETIME = "NewsDatetime";
    private final static String HEADLINE = "NewsHeadline";
    private final static String RELATED_STOCKCODE = "RelatedStockCode";
    private final static String CATEGORY = "NewsCategory";
    private final static String CONTENTREADY = "IsContentReady";
    private final static String RECOMMENDATORID = "RecommendatorID";

    private static String[][] topicDelimiterEng = { { "[", "]" }, { "{", "}" }, { "\u3010", "\u3011" } };
    private static String[][] topicDelimiterChi = { { "\u3010", "\u3011" }, { "\u3014", "\u3015" },
            { "\u300A", "\u300B" } };

//    private static String ZZ_News = ResManager.getText("ZZ_News", ResManager.TC);
    
    private static NewsFormatter newsFormatter;

    /** Judge the news' categorys by categorycode or topic */
    public static Map<String, String> categoryMap_EN = new HashMap<String, String>();
    public static Map<String, String> categoryMap_CH = new HashMap<String, String>();
    /** Judge the news' language by news type */
    private Map<String, String> languageMap = new HashMap<String, String>();
    /** Judge the news typeString by news type */
    public static Map<String, String> typeStringMap = new HashMap<String, String>();
    /** Judge the news category by news type, like hkex and ETR */
    private Map<String, String> treeMenuMap = new HashMap<String, String>();

    private Map<String, NewsFInterface> formatterMap = new LinkedHashMap<String, NewsFInterface>();
    Map<String, Map<String, Set<String>>> allCatMap;
    Map<String, Set<String>> commMap;
    Set<String> commSet;

    IQStorageController iqStorageController;

    private NewsFormatter() {
        initFormatter();
        initType();
    }

    private void initFormatter() {
        TypeFormatter typeFormatter = new TypeFormatter();
        IsContentReadyFormatter readyFormatter = new IsContentReadyFormatter();
        LangFormatter langFormatter = new LangFormatter();
        TimeFormatter timeFormatter = new TimeFormatter();
        HeadLineFormatter hlFormatter = new HeadLineFormatter();
        CategoryFormatter categoryFormatter = new CategoryFormatter();
        RelatedCodeFormatter relatedCodeFormatter = new RelatedCodeFormatter();
        RecommendatorIDFormatter recommendatorIDFormatter = new RecommendatorIDFormatter();
        formatterMap.put(TYPE, typeFormatter);
        formatterMap.put(ISCONTENTREADY, readyFormatter);
        formatterMap.put(LANG, langFormatter);
        formatterMap.put(DATETIME, timeFormatter);
        formatterMap.put(HEADLINE, hlFormatter);
        formatterMap.put(RELATED_STOCKCODE, relatedCodeFormatter);
        formatterMap.put(CATEGORY, categoryFormatter);
        formatterMap.put(RELATED_STOCKCODE, relatedCodeFormatter);
        formatterMap.put(RECOMMENDATORID, recommendatorIDFormatter);

    }

    private void initType() {
        languageMap.put("ETN", "T");
        languageMap.put("ETC", "T");
        languageMap.put("TIP", "T");
        languageMap.put("ETR", "T");
        languageMap.put("EXC", "T");
        languageMap.put("LTC", "T");
        languageMap.put("GLC", "T");
        languageMap.put("ETE", "E");
        languageMap.put("EXN", "E");
        languageMap.put("LTN", "E");
        languageMap.put("GLN", "E");

        treeMenuMap.put("ETR", NewsStorage.RUMOUR);
        treeMenuMap.put("EXC", NewsStorage.EXCHANGE_NEWS);
        treeMenuMap.put("LTC", NewsStorage.LISTING_NEWS);
        treeMenuMap.put("GLC", NewsStorage.GEM_NEWS);
        treeMenuMap.put("EXN", NewsStorage.EN_EXCHANGE_NEWS);
        treeMenuMap.put("LTN", NewsStorage.EN_LISTING_NEWS);
        treeMenuMap.put("GLN", NewsStorage.EN_GEM_NEWS);

        typeStringMap.put("ETN", NewsStorage.ETNET_NEWS);
        // typeStringMap.put("ETC", "OTHER");
        typeStringMap.put("COM", NewsStorage.COMMENTARY);
        typeStringMap.put("TIP", NewsStorage.TIPS);
        typeStringMap.put("ETR", NewsStorage.RUMOUR);
        typeStringMap.put("EXC", NewsStorage.HKEX_NEWS);
        typeStringMap.put("LTC", NewsStorage.HKEX_NEWS);
        typeStringMap.put("GLC", NewsStorage.HKEX_NEWS);
        typeStringMap.put("ETE", NewsStorage.EN_ETNET_NEWS);
        typeStringMap.put("EXN", NewsStorage.EN_HKEX_NEWS);
        typeStringMap.put("LTN", NewsStorage.EN_HKEX_NEWS);
        typeStringMap.put("GLN", NewsStorage.EN_HKEX_NEWS);

        categoryMap_CH.put("C1", NewsStorage.CHINA_NEWS);
        categoryMap_CH.put("L6", NewsStorage.CHINA_NEWS);
        categoryMap_CH.put("L1", NewsStorage.RESULT_AN);
        categoryMap_CH.put("L17", NewsStorage.RESEARCH_RE);
        categoryMap_CH.put("L5", NewsStorage.RESEARCH_RE);
        categoryMap_CH.put("L2", NewsStorage.COMPANY_NEWS);
        categoryMap_CH.put("L7", NewsStorage.COMPANY_NEWS);
        categoryMap_CH.put("L9", NewsStorage.COMPANY_NEWS);
        categoryMap_CH.put("L10", NewsStorage.COMPANY_NEWS);
        categoryMap_CH.put("L11", NewsStorage.COMPANY_NEWS);
        categoryMap_CH.put("L13", NewsStorage.COMPANY_NEWS);
        categoryMap_CH.put("L15", NewsStorage.COMPANY_NEWS);
        categoryMap_CH.put("L16", NewsStorage.COMPANY_NEWS);
        categoryMap_CH.put("F1", NewsStorage.MACRO_ECON);
        categoryMap_CH.put("L12", NewsStorage.IPO);
        categoryMap_CH.put("L14", NewsStorage.WARRANT_CBBC);
        categoryMap_CH.put("M1", NewsStorage.FOREX_METALS);
        categoryMap_CH.put("M8", NewsStorage.FOREX_METALS);
        categoryMap_CH.put("M6", NewsStorage.FOREX_METALS);
        categoryMap_CH.put("L8", NewsStorage.MARKET_TREND);
        categoryMap_CH.put("L18", NewsStorage.MARKET_TREND);
        categoryMap_CH.put("F1", NewsStorage.GLOBAL_STOCK_MARKET);
        categoryMap_CH.put("L19", NewsStorage.GLOBAL_STOCK_MARKET);
        categoryMap_CH.put("E1", NewsStorage.HK_Economy);
        categoryMap_CH.put("H1", NewsStorage.HK_Economy);
        categoryMap_CH.put("L4", NewsStorage.PROPERTY_BUSINESS);
        categoryMap_CH.put("L3", NewsStorage.PROPERTY_BUSINESS);
        categoryMap_CH.put("M12", NewsStorage.ASHARE_NEWS);
        categoryMap_CH.put("M13", NewsStorage.ASHARE_NEWS);
        categoryMap_CH.put("M14", NewsStorage.ASHARE_NEWS);
        categoryMap_CH.put(NewsStorage.BLOCK_TRADE_1, NewsStorage.BLOCK_TRADE);
        categoryMap_CH.put(NewsStorage.BLOCK_TRADE_2, NewsStorage.BLOCK_TRADE);
        categoryMap_CH.put(NewsStorage.BLOCK_TRADE_3, NewsStorage.BLOCK_TRADE);
        categoryMap_CH.put(NewsStorage.MARKET_TREND_1, NewsStorage.MARKET_TREND);
        categoryMap_CH.put(NewsStorage.MARKET_TREND_2, NewsStorage.MARKET_TREND);
        categoryMap_CH.put(NewsStorage.MARKET_TREND_3, NewsStorage.MARKET_TREND);
        categoryMap_CH.put(NewsStorage.MARKET_TREND_4, NewsStorage.MARKET_TREND);
        categoryMap_CH.put(NewsStorage.MARKET_TREND_5, NewsStorage.MARKET_TREND);
        categoryMap_CH.put(NewsStorage.MARKET_TREND_6, NewsStorage.MARKET_TREND);
        categoryMap_CH.put(NewsStorage.MARKET_TREND_7, NewsStorage.MARKET_TREND);
        categoryMap_CH.put(NewsStorage.ETF_1, NewsStorage.ETF);

        categoryMap_EN.put("C1", NewsStorage.EN_CHINA_NEWS);
        categoryMap_EN.put("L6", NewsStorage.EN_CHINA_NEWS);
        categoryMap_EN.put("L1", NewsStorage.EN_RESULT_AN);
        categoryMap_EN.put("L17", NewsStorage.EN_RESEARCH_RE);
        categoryMap_EN.put("L5", NewsStorage.EN_RESEARCH_RE);
        categoryMap_EN.put("L2", NewsStorage.EN_COMPANY_NEWS);
        categoryMap_EN.put("L7", NewsStorage.EN_COMPANY_NEWS);
        categoryMap_EN.put("L9", NewsStorage.EN_COMPANY_NEWS);
        categoryMap_EN.put("L10", NewsStorage.EN_COMPANY_NEWS);
        categoryMap_EN.put("L11", NewsStorage.EN_COMPANY_NEWS);
        categoryMap_EN.put("L13", NewsStorage.EN_COMPANY_NEWS);
        categoryMap_EN.put("L15", NewsStorage.EN_COMPANY_NEWS);
        categoryMap_EN.put("L16", NewsStorage.EN_COMPANY_NEWS);
        categoryMap_EN.put("F1", NewsStorage.EN_MACRO_ECON);
        categoryMap_EN.put("L12", NewsStorage.EN_IPO);
        categoryMap_EN.put("L14", NewsStorage.EN_WARRANT_CBBC);
        categoryMap_EN.put("M1", NewsStorage.EN_FOREX_METALS);
        categoryMap_EN.put("M8", NewsStorage.EN_FOREX_METALS);
        categoryMap_EN.put("M6", NewsStorage.EN_FOREX_METALS);
        categoryMap_EN.put("L8", NewsStorage.EN_MARKET_TREND);
        categoryMap_EN.put("L18", NewsStorage.EN_MARKET_TREND);
        categoryMap_EN.put("F1", NewsStorage.EN_GLOBAL_STOCK_MARKET);
        categoryMap_EN.put("L19", NewsStorage.EN_GLOBAL_STOCK_MARKET);
        categoryMap_EN.put("E1", NewsStorage.EN_HK_Economy);
        categoryMap_EN.put("H1", NewsStorage.EN_HK_Economy);
        categoryMap_EN.put("L4", NewsStorage.EN_PROPERTY_BUSINESS);
        categoryMap_EN.put("L3", NewsStorage.EN_PROPERTY_BUSINESS);
        categoryMap_EN.put(NewsStorage.EN_BLOCK_TRADE_1, NewsStorage.EN_BLOCK_TRADE);
        categoryMap_EN.put(NewsStorage.ETF_1, NewsStorage.ETF);
    }

    public static NewsFormatter getInstance() {
        if (newsFormatter == null) {
            newsFormatter = new NewsFormatter();
        }
        return newsFormatter;
    }

    public static boolean isRestrictedNews(JSONObject jsValue) {
    	boolean retval = false;
    	return retval;
    }
    
    //Is Restricted News in CN? 
    public static boolean isRestrictedNews(JSONObject jsValue, NewsInfo newsInfo) {
    	boolean retval = false; 
    	
    	 //System.err.println(" in  isRestrictedNews, jsValue=" + jsValue);
    	
        if(jsValue != null && jsValue.has(CATEGORY)) {
        	
			try {
				String lineValue = jsValue.getString(CATEGORY);
		         if (lineValue != null) {
		                String[] categorys = lineValue.split(",");
		               if(categorys!= null && Arrays.asList(categorys).contains(Parameters.NewsCategory4Filter)){
		                // if(categorys!= null && Arrays.asList(categorys).size() > 0){
		                	
		                	// System.err.println(" --StepC_01-in  isRestrictedNews, jsValue=" + jsValue);
		                	// System.err.println(" --StepC_01-in  isRestrictedNews, newsInfo=" + newsInfo);
		                	
		                	retval = true;
		                }
		                
		                //  System.err.println("categorys=" + Arrays.asList(categorys) +"\t NewsCategory4Filter=" +
		                //		Parameters.NewsCategory4Filter +"\t retval=" + retval);
//		                if(categorys!= null && Arrays.asList(categorys).size() >=1 ){
//		                	retval = true;
//		                }

		               
		                
		            }
			} catch (JSONException e) {
				e.printStackTrace();
			}
        }
        
//        if(jsValue != null && jsValue.has("content")) {
//			try {
//				String lineValue = jsValue.getString("content");
//				
//				int zzIndex = lineValue.lastIndexOf(ZZ_News); 
//				int enterIndex = lineValue.lastIndexOf("\r\n");
//				
//				// System.err.println("--- zzIndex=" + zzIndex  +"\t enterIndex=" + enterIndex);
//				
//		         if ( zzIndex > 0 &&  enterIndex - zzIndex < 100) {
//                	retval = true;
//		        }
//			} catch (JSONException e) {
//				e.printStackTrace();
//			}
//        }


        return retval && Parameters.isCN;
    }
    
    public synchronized Object formatData(String field, String code, Object value) {
    	
        if (value == null) {
            return null;
        }

        int tar = 0;
        String realValue = (String) value;
        // String[] values = realValue.split("\\$");
        List<String> values = JsonReader.readJson(realValue);
        Map<String, Set<String>> typeMap = iqStorageController.getTypeMap();
        commMap = iqStorageController.getCommMap();
        commSet = iqStorageController.getCommSet();
        allCatMap = iqStorageController.getAllCatMap();
        NewsInfoMap newsInfoMap = iqStorageController.getNewsInfoMap();
        Set<String> industrySet = iqStorageController.getIndustrySet();
        NewsInfoList update = new NewsInfoList();
        for (int i = 0; i < values.size(); i++) {
            String jsString = values.get(i);
            String newsID = jsString.substring(0, jsString.indexOf(":"));
            iqStorageController.addToNewsIDSet(newsID);
            NewsInfo newsInfo = newsInfoMap.getNewsInfo(newsID);
            if (newsInfo == null) {
                newsInfo = new NewsInfo();
                String type = newsID.substring(0, 3);
                if (type.equals("ETC")) {
                    continue;
                }
                newsInfoMap.addNews(newsID, newsInfo);
                newsInfo.setNewsType(type);
                newsInfo.setNewsState(NewsStorage.NEWS_STATE_ADD);
            } else {
            	if(!newsInfo.isRestricted()) {
            		newsInfo.setNewsState(NewsStorage.NEWS_STATE_UPDATE);

            	}else{
            		// IQClient.printHttpReq("--In NewsFormatter, ZZ- newsInfo.update = " + newsInfo);
            		// newsInfo.setNewsState(NewsStorage.NEWS_STATE_UPDATE);
            	}
            	
        		//Below is for Test
        		// newsInfo.setNewsState(NewsStorage.NEWS_STATE_REMOVE);
        		// newsInfo.setRestricted(true);

            }
            newsInfo.setNewsID(newsID);
            newsInfo.setFullInfo(jsString);
            try {
                newsInfo.setId(Long.parseLong(newsID.substring(3)));
            } catch (java.lang.StringIndexOutOfBoundsException e) {
                System.err.println("Jason data format is wrong in NewsFomatter. jsString : " + jsString);
                // e.printStackTrace();
            }

            String newsValue = jsString.substring(jsString.indexOf(":") + 1);
            JSONObject jsValue = null;
            try {
                tar++;
                jsValue = new JSONObject(newsValue);
                if(NewsFormatter.isRestrictedNews(jsValue, newsInfo)) {
                	//IQClient.printHttpReq("--In NewsFormatter, ZZ- newsValue = " + newsValue);
                	newsInfo.setRestricted(true);
                	newsInfo.setNewsState(NewsStorage.NEWS_STATE_REMOVE);
                	// IQClient.printHttpReq("--In NewsFormatter, ZZ- newsInfo = " + newsInfo);
                	//newsInfoMap.getMap().remove(newsInfo.getId());
//                	continue;
                }
            } catch (JSONException e) {
                System.out.println(tar);
                System.out.println(jsString);
                System.out.println(newsValue);
                e.printStackTrace();
            }

            // String[] newsValues = newsValue.split("&");
            String type = null;
            Set<String> treeMenuSet = null;
            String topic = null;
            Set<String> belongTo = null;
            Set<String> industrys = null;
            Iterator<String> iteratorKey = jsValue.keys();
            for (int j = 0; iteratorKey.hasNext(); j++) {
                String key = iteratorKey.next();
                try {
                    String lineValue = jsValue.getString(key);
                    NewsFInterface formatter = formatterMap.get(key);
                    try {
                        formatter.formatNews(newsInfo, lineValue);
                    } catch (java.lang.NullPointerException e) {
                        e.printStackTrace();

                    }

                } catch (JSONException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
            newsID = newsInfo.getNewsID();
            topic = newsInfo.getNewsTopic();
            belongTo = newsInfo.getNewsBelong();
            industrys = newsInfo.getRelatedIndustrys();
            String newsLang = newsInfo.getNewsLang();

            if (industrys != null)
                industrySet.addAll(industrys);

            if (belongTo == null) {
                belongTo = new HashSet<String>();
                newsInfo.setNewsBelong(belongTo);
            }
            /**
             * newsID in topic, China Econnomic
             */
            if (topic != null && !topic.equals("")) {
                Set<String> idList = typeMap.get(topic);
                if (idList == null) {
                    idList = new HashSet<String>();
                    typeMap.put(topic, idList);
                }
                if (topic != null)
                    belongTo.add(topic);
                idList.add(newsID);
            }
            /**
             * newsID in tree menu, China News, Hot Topic
             */
            treeMenuSet = newsInfo.getNewsTreeMenu();
            if (treeMenuSet != null && treeMenuSet.size() != 0) {
                Iterator<String> iterator = treeMenuSet.iterator();
                for (int j = 0; iterator.hasNext(); j++) {
                    String treeMenu = iterator.next();
                    belongTo.add(treeMenu);
                    Set<String> idList = typeMap.get(treeMenu);
                    if (idList == null) {
                        idList = new HashSet<String>();
                        typeMap.put(treeMenu, idList);
                    }
                    idList.add(newsID);

                    /** chris */
                    type = typeStringMap.get(newsInfo.getNewsType());
                    Map<String, Set<String>> categoryMap = allCatMap.get(type);
                    if (categoryMap == null) {
                        categoryMap = new HashMap<String, Set<String>>();
                        allCatMap.put(type, categoryMap);
                    }
                    if (treeMenu != null) {
                        Set<String> topics = categoryMap.get(treeMenu);
                        if (topics == null) {
                            topics = new HashSet<String>();
                            categoryMap.put(treeMenu, topics);
                        }
                        if (!topics.contains(topic) && topic != null && !topic.trim().equals(""))
                            topics.add(topic);
                    }
                    /***/
                }
            } else {
                /** Define to the category OTHER */
                type = typeStringMap.get(newsInfo.getNewsType());

                if (type != null && type.equals(NewsStorage.ETNET_NEWS)) {
                    Map<String, Set<String>> categoryMap = allCatMap.get(type);
                    if (categoryMap == null) {
                        categoryMap = new HashMap<String, Set<String>>();
                        allCatMap.put(type, categoryMap);
                    }
                    // Set<String> topics = categoryMap.get(NewsStorage.OTHER);
                    // if (topics == null) {
                    // topics = new HashSet<String>();
                    // categoryMap.put(NewsStorage.OTHER, topics);
                    // }
                    // if (!topics.contains(topic) && topic != null && !topic.trim().equals(""))
                    // topics.add(topic);
                }

            }
            /** newsID in newspye */
            type = typeStringMap.get(newsInfo.getNewsType());
            if (type != null) {
                belongTo.add(type);
                Set<String> typeSet = typeMap.get(type);
                if (typeSet == null) {
                    typeSet = new HashSet<String>();
                    typeMap.put(type, typeSet);
                }
                typeSet.add(newsID);
                /** news in related code */
                String[] relatedCodes = newsInfo.getRelatedStocks();
                if (relatedCodes != null) {
                    for (int j = 0; j < relatedCodes.length; j++) {
                        String relatedCode = relatedCodes[j];
                        Set<String> codeSet = typeMap.get(relatedCode);
                        if (codeSet == null) {
                            codeSet = new HashSet<String>();
                            typeMap.put(relatedCode, codeSet);
                        }
                        codeSet.add(newsID);

                        String indCode = null;
                        if (newsLang.equals("E")) {
                            indCode = StaticDataController.getIndustryName(StaticDataController
                                    .getIndustryCode(relatedCode), ResManager.ENG);
                            if (indCode != null) {
                                Set<String> indSet = typeMap.get(indCode);
                                if (indSet == null) {
                                    indSet = new HashSet<String>();
                                    typeMap.put(indCode, indSet);
                                }
                                indSet.add(newsID);
                            }
                        } else {
                            indCode = StaticDataController.getIndustryName(StaticDataController
                                    .getIndustryCode(relatedCode), ResManager.TC);
                            String indCodeSc = StaticDataController.getIndustryName(StaticDataController
                                    .getIndustryCode(relatedCode), ResManager.SC);
                            if (indCode != null) {
                                Set<String> indSet = typeMap.get(indCode);
                                if (indSet == null) {
                                    indSet = new HashSet<String>();
                                    typeMap.put(indCode, indSet);
                                }
                                indSet.add(newsID);
                            }
                            if (indCodeSc != null) {
                                Set<String> indSetSc = typeMap.get(indCodeSc);
                                if (indSetSc == null) {
                                    indSetSc = new HashSet<String>();
                                    typeMap.put(indCodeSc, indSetSc);
                                }
                                indSetSc.add(newsID);
                            }
                        }
                    }
                }

            }

            /** The data will be update to screen */
            NewsInfo clone = newsInfo.clone();
            if (clone.getNewsType() != null && clone.getNewsHeadLine() != null && clone.getNewsHeadLine().trim() != "") {
                update.add(clone);
                
                
            }

        }

        return update;
    }

    /** Get the topic from the headline */
    public static String getTopic(String headline, String startSign, String endSign) {
        int fromIndex = headline.indexOf(startSign);
        if (fromIndex < 0) {
            return null;
        } else {
            int toIndex = headline.indexOf(endSign, fromIndex);
            if (toIndex < 0) {
                return null;
            } else {
                String strTopic = headline.substring(fromIndex + startSign.length(), toIndex);
                int nDashIndex = strTopic.indexOf('\uFF0D');
                if (nDashIndex > 0)
                    return strTopic.substring(0, nDashIndex);

                nDashIndex = strTopic.indexOf('\u2013');
                if (nDashIndex > 0)
                    return strTopic.substring(0, nDashIndex);

                nDashIndex = strTopic.indexOf('\u2014');
                if (nDashIndex > 0)
                    return strTopic.substring(0, nDashIndex);

                // nDashIndex = strTopic.indexOf('-');
                // if (nDashIndex > 0)
                // return strTopic.substring(0, nDashIndex);

                return strTopic;
            }
        }
    }

    public static String getCategory(String cateID, int lang) {
        String category = "";
        switch (lang) {
        case ResManager.ENG:
            category = categoryMap_EN.get(cateID);
            break;
        case ResManager.TC:
        case ResManager.SC:
            category = categoryMap_CH.get(cateID);
            break;
        default:
            break;
        }
        return category;
    }

    public String getField() {
        return null;
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    class TypeFormatter implements NewsFInterface {

        public void formatNews(NewsInfo newsInfo, String lineValue) {
            String type = lineValue;
            newsInfo.setNewsType(type);
            String lang = languageMap.get(type);
            newsInfo.setNewsLang(lang);

            Set<String> treeMenuSet = newsInfo.getNewsTreeMenu();
            if (treeMenuSet == null) {
                treeMenuSet = new HashSet<String>();
                newsInfo.setNewsTreeMenu(treeMenuSet);
            }
            /** Set treemenu for some type */
            if (type.equals("ETR") || type.equals("EXC") || type.equals("LTC") || type.equals("GLC")
                    || type.equals("EXN") || type.equals("LTN") || type.equals("GLN")) {
                treeMenuSet.add(treeMenuMap.get(type));
            }
            if (type.equals("ETN") || type.equals("ETR")) {
                treeMenuSet.add(NewsStorage.MED_ETNETCH_RUMOURS);
            }
        }

    }

    class IsContentReadyFormatter implements NewsFInterface {

        public void formatNews(NewsInfo newsInfo, String lineValue) {
            boolean contentReady = false;
            if (lineValue.equals("1")) {
                contentReady = true;
            } else {
                contentReady = false;
            }
            newsInfo.setIsContentReady(contentReady);
        }

    }

    class LangFormatter implements NewsFInterface {

        public void formatNews(NewsInfo newsInfo, String lineValue) {
            String lang = lineValue;
            newsInfo.setNewsLang(lang);
        }

    }

    class TimeFormatter implements NewsFInterface {

        public void formatNews(NewsInfo newsInfo, String lineValue) {
            String dateTime = lineValue;
            newsInfo.setNewsDateTime(dateTime);
            newsInfo.setNewsTimeL(Long.parseLong(dateTime));
        }

    }

    private boolean isHotTiopics(String headLine) {
        boolean isHotTopics = false;
        isHotTopics = (headLine.indexOf(NewsStorage.HOT_TOPICS_1) != -1)
                || (headLine.indexOf(NewsStorage.HOT_TOPICS_1) != -1);
        return isHotTopics;
    }

    private boolean isRumourTopic(String headLine) {
        boolean isRumourTopic = false;
        isRumourTopic = headLine.indexOf(NewsStorage.RUMOUR) != -1;
        return isRumourTopic;
    }

    private boolean isBlockTradeCH(String headLine) {
        boolean isBlockTrade = false;
        isBlockTrade = (headLine.indexOf(NewsStorage.BLOCK_TRADE_1) != -1)
                || (headLine.indexOf(NewsStorage.BLOCK_TRADE_2) != -1)
                || (headLine.indexOf(NewsStorage.BLOCK_TRADE_3) != -1);
        return isBlockTrade;
    }

    private boolean isBlockTradeEN(String headLine) {
        boolean isBlockTradeEN = false;
        isBlockTradeEN = (headLine.indexOf(NewsStorage.EN_BLOCK_TRADE_1) != -1);
        return isBlockTradeEN;
    }

    private boolean isEventMemoCH(String headLine) {
        boolean isEventMemo = false;
        isEventMemo = (headLine.indexOf(NewsStorage.MARKET_TREND_6) != -1)
                || (headLine.indexOf(NewsStorage.MARKET_TREND_7) != -1)
                || (headLine.indexOf(NewsStorage.MARKET_TREND_8) != -1)
                || (headLine.indexOf(NewsStorage.MARKET_TREND_9) != -1)
                || (headLine.indexOf(NewsStorage.MARKET_TREND_10) != -1)
                || (headLine.indexOf(NewsStorage.MARKET_TREND_11) != -1);
        return isEventMemo;
    }

    private boolean isEventMemoEN(String headLine) {
        boolean isEventMemo = false;
        isEventMemo = (headLine.indexOf(NewsStorage.EN_MARKET_TREND_1) != -1)
                || (headLine.indexOf(NewsStorage.EN_MARKET_TREND_2) != -1)
                || (headLine.indexOf(NewsStorage.EN_MARKET_TREND_3) != -1)
                || (headLine.indexOf(NewsStorage.EN_MARKET_TREND_4) != -1)
                || (headLine.indexOf(NewsStorage.EN_MARKET_TREND_5) != -1);
        return isEventMemo;
    }

    private boolean isCommentary(String headLine, String newsID) {
        boolean isCommentary = false;
        String start = "\u300a";
        String end = "\u300b";
        String start1 = "\uff0d";
        String cont = null;
        Map mapCommNameIDKEY;
        int i;
        if (headLine.startsWith(start)) {
            i = headLine.indexOf(end);
            cont = headLine.substring(1, i);
            String s1 = "\u2500";
            if (cont.indexOf(start1) != -1 || cont.indexOf(s1) != -1) {
                String name = cont.substring(cont.indexOf(start1) + 1);
                Set<String> allSet = commMap.get(NewsStorage.COMMENTARY);
                Set<String> commSet = commMap.get(name);
                if (allSet == null) {
                    allSet = new HashSet<String>();
                    commMap.put(NewsStorage.COMMENTARY, allSet);
                }
                if (commSet == null) {
                    commSet = new HashSet<String>();
                    commMap.put(name, commSet);
                }
                allSet.add(newsID);
                commSet.add(newsID);
                this.commSet.add(name);
                return true;
            } else
                return false;
        } else
            return false;

    }

    // private boolean isRumours(){
    //
    // }

    class HeadLineFormatter implements NewsFInterface {

        public void formatNews(NewsInfo newsInfo, String lineValue) {
            String newsID = newsInfo.getNewsID();
            String headLine = lineValue;
            String topic = null;
            String category = null;
            String type = null;
            Set<String> newsTreeMenu = null;
            newsInfo.setNewsHeadLine(headLine);
            newsTreeMenu = newsInfo.getNewsTreeMenu();

            if (headLine != "") {
                type = newsInfo.getNewsType();
                if (type != null
                        && (type.equals("EXC") || type.equals("LTC") || type.equals("GLC") || type.equals("EXN")
                                || type.equals("LTN") || type.equals("GLN"))) {
                    if (headLine.length() > 10) {
                        headLine = headLine.substring(10);
                    }
                    newsInfo.setNewsHeadLine(headLine);
                }
                if (newsInfo.getNewsLang() != null)
                    if (newsInfo.getNewsLang().equals("E")) {
                        if (isBlockTradeEN(headLine)) {
                            // System.out.println("headline : " + headLine);
                            newsTreeMenu.add(NewsStorage.EN_BLOCK_TRADE);
                        }
                        if (isEventMemoEN(headLine)) {
                            newsTreeMenu.add(NewsStorage.EN_MARKET_TREND);
                        }

                        for (int k = 0; k < topicDelimiterEng.length; k++) {
                            topic = getTopic(headLine, topicDelimiterEng[k][0], topicDelimiterEng[k][1]);
                            if (topic != null) {
                                category = categoryMap_EN.get(topic);
                                if (category != null) {
                                    newsTreeMenu.add(category);
                                    // type = typeStringMap.get(newsInfo.getNewsType());
                                    // Map<String, List<String>> categoryMap = allCatMap.get(type);
                                    // if (categoryMap == null) {
                                    // categoryMap = new HashMap<String, List<String>>();
                                    // allCatMap.put(type, categoryMap);
                                    // }
                                    // List<String> topics = categoryMap.get(category);
                                    // if (topics == null) {
                                    // topics = new ArrayList<String>();
                                    // categoryMap.put(category, topics);
                                    // }
                                    // if (!topics.contains(topic))
                                    // topics.add(topic);
                                }
                                break;
                            }
                        }

                    } else if (newsInfo.getNewsLang().equals("T")) {
                        if (isCommentary(headLine, newsID)) {
                            newsTreeMenu.add(NewsStorage.COMMENTARY);
                            // newsInfo.setNewsType("COM");
                        }
                        if (isHotTiopics(headLine)) {
                            newsTreeMenu.add(NewsStorage.HOT_TOPICS);
                        }
                        if (isBlockTradeCH(headLine)) {
                            newsTreeMenu.add(NewsStorage.BLOCK_TRADE);
                        }
                        if (isEventMemoCH(headLine)) {
                            newsTreeMenu.add(NewsStorage.MARKET_TREND);
                        }
                        if (isRumourTopic(headLine)) {
                            newsTreeMenu.add(NewsStorage.SUBRUMOUR);
                        }
                        for (int k = 0; k < topicDelimiterChi.length; k++) {
                            /** Some category is judged by topics, not categoryID */
                            topic = getTopic(headLine, topicDelimiterChi[k][0], topicDelimiterChi[k][1]);
                            if (topic != null) {
                                category = categoryMap_CH.get(topic);
                                if (category != null)
                                    newsTreeMenu.add(category);

                                break;
                            }
                        }
                    }
                newsInfo.setNewsTopic(topic);
            } else {
                newsInfo.setNewsState(NewsStorage.NEWS_STATE_REMOVE);
            }
        }

    }

    class RelatedCodeFormatter implements NewsFInterface {

        public void formatNews(NewsInfo newsInfo, String lineValue) {
            String[] realatedStocks = null;
            if (lineValue != null) {
                realatedStocks = lineValue.split(",");
            }
            Set<String> newsTreeMenu = null;
            newsTreeMenu = newsInfo.getNewsTreeMenu();
            String lang = newsInfo.getNewsLang();
            Set<String> relatedIndustrys = new HashSet<String>();
            for (int i = 0; i < realatedStocks.length; i++) {
                String indCode = StaticDataController.getIndustryCode(realatedStocks[i]);
                if (indCode != null) {
                    // relatedIndustrys.add(StaticDataController.getIndustryName(indCode, ResManager.ENG).substring(0,
                    // 3).toUpperCase());
                    relatedIndustrys.add(indCode);
                }
                if (StaticDataController.isETF(realatedStocks[i])) {
                    if (lang != null && lang.equals("T")) {
                        newsTreeMenu.add(NewsStorage.ETF);
                    } else {
                        newsTreeMenu.add(NewsStorage.EN_ETF);
                    }

                }

            }
            newsInfo.setRelatedStocks(realatedStocks);
            newsInfo.setRelatedIndustrys(relatedIndustrys);

            // if (lineValue != null) {
            // categorys = lineValue.split(",");
            // }
            // newsInfo.setNewsCategorys(categorys);
            // if (categorys != null) {
            // Set<String> menu = newsInfo.getNewsTreeMenu();
            // if (menu == null) {
            // menu = new HashSet<String>();
            // newsInfo.setNewsTreeMenu(menu);
            // }
            // for (int k = 0; k < categorys.length; k++) {
            // String category_ = categorys[k];
            // String categoryKey = null;
            // if (newsInfo.getNewsLang().equals("T")) {
            // category_ = categoryMap_CH.get(category_);
            // } else if (newsInfo.getNewsLang().equals("E")) {
            // category_ = categoryMap_EN.get(category_);
            // }
            // menu.add(category_);
            // }
            // }
        }

    }

    class CategoryFormatter implements NewsFInterface {

        public void formatNews(NewsInfo newsInfo, String lineValue) {
            String[] categorys = null;
            String topic = newsInfo.getNewsTopic();
            if (lineValue != null) {
                categorys = lineValue.split(",");
            }
            newsInfo.setNewsCategorys(categorys);
            if (categorys != null) {
                Set<String> menu = newsInfo.getNewsTreeMenu();
                if (menu == null) {
                    menu = new HashSet<String>();
                    newsInfo.setNewsTreeMenu(menu);
                }
                // if(newsInfo.getNewsLang().equals("E")){
                //
                // if(Arrays.asList(categorys).contains("F1") || Arrays.asList(categorys).contains("L19")){
                // System.err.println("English News Macro: " + newsInfo.getNewsHeadLine());
                // }
                // }
                for (int k = 0; k < categorys.length; k++) {
                    String category_ = categorys[k];// L1,C2
                    String categoryKey = null;
                    try {
                        if (newsInfo.getNewsLang().equals("T")) {
                            category_ = categoryMap_CH.get(category_);
                        } else if (newsInfo.getNewsLang().equals("E")) {
                            category_ = categoryMap_EN.get(category_);
                        }
                    } catch (java.lang.NullPointerException e) {
                        System.err.println("Newsinfo nullexception : " + lineValue + ";" + newsInfo.getNewsID() + ";"
                                + newsInfo.getNewsLang());
                        e.printStackTrace();
                    }

                    if (category_ != null)
                        menu.add(category_);
                }
            }
        }

    }

    class RecommendatorIDFormatter implements NewsFInterface {

        public void formatNews(NewsInfo newsInfo, String value) {
            String tipsName = StaticDataController.getTipsName(value);
            if (tipsName != null) {
                Set<String> menu = newsInfo.getNewsTreeMenu();
                if (menu == null) {
                    menu = new HashSet<String>();
                    newsInfo.setNewsTreeMenu(menu);
                }
                menu.add(tipsName);
            }

        }

    }
}
