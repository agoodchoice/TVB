package com.etnet.commandcontroller;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.network.Sender;
import com.etnet.network.http.HTTPConnectController;
import com.etnet.network.tcp.TCPConnectController;
import com.etnet.newsscreen.AlertStruct;
import com.etnet.newsscreen.SearchCatInfo;
import com.etnet.newsscreen.SearchInfoStruct;
import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.newsstruct.NewsFilterInfo;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.storage.structformatter.newsformatter.NewsFormatter;
import com.etnet.storage.structformatter.newsformatter.NewsTimeComparator;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;

/**
 * @classname : NewsCommand.java
 * @author : chris
 * @version :
 * @data : 2010-5-24
 */
public class NewsCommand {
    Map<String, List<Screen>> typeScreenMap;
    TCPConnectController tcpConnectController;
    IQStorageController iqStorageController;
    HTTPConnectController httpConnectController;

    public void subscribeNews(List<String> codes, Screen screen) {
        if (!Parameters.isTest) {
            tcpConnectController.getTCPSender().sendAddQuoteCommand(Sender.REQID_NEWS, codes, null, screen,
                                                                    Sender.COMMAND_ADD_BOTH);

        }
    }

    public void subscribeNewsBC(List<String> codes, Screen screen) {
        if (!Parameters.isTest) {
            tcpConnectController.getTCPSender().sendAddQuoteCommand(Sender.REQID_NEWS, codes, null, screen,
                                                                    Sender.COMMAND_ADD_BROADCAST);
        }
    }

    /** key can be type, category, topic */
    public synchronized void addNewsData(NewsFilterInfo info, Screen screen) {
        List<Screen> screenList = typeScreenMap.get(info.toString());
        long t1 = System.currentTimeMillis();
        if (screenList == null) {
            screenList = new ArrayList<Screen>();
            typeScreenMap.put(info.toString(), screenList);
        }
        screenList.add(screen);
        NewsInfoList list = iqStorageController.getNewsInfos(info.getKeyword());
        Comparator comparator = new NewsTimeComparator(false);
        if (list != null && list.size() != 0) {
            list.sort(comparator);
            screen.update(list);
        }
        long t2 = System.currentTimeMillis();
        // System.out.println("addcategory : " + info + " time:" + (t2 - t1));
    }

    public synchronized void addCommData(NewsFilterInfo info, Screen screen) {
        long t1 = System.currentTimeMillis();
        List<Screen> screenList = typeScreenMap.get(info.toString());
        if (screenList == null) {
            screenList = new ArrayList<Screen>();
            typeScreenMap.put(info.toString(), screenList);
        }
        screenList.add(screen);
        NewsInfoList list = iqStorageController.getCommInfos(info.getKeyword());
        Comparator comparator = new NewsTimeComparator(false);
        if (list != null && list.size() != 0) {
            list.sort(comparator);
            screen.update(list);
        }
        long t2 = System.currentTimeMillis();
        // System.out.println("addcomm : " + info + " time:" + (t2 - t1));
    }

    public synchronized void addRelCodeData(NewsFilterInfo info, String lang, Screen screen) {
        long t1 = System.currentTimeMillis();
        String key = info.getKeyword();
        List<Screen> screenList = typeScreenMap.get(info.toString());
        if (screenList == null) {
            screenList = new ArrayList<Screen>();
            typeScreenMap.put(info.toString(), screenList);
        }
        screenList.add(screen);
        NewsInfoList list = iqStorageController.getRelCodeInfos(info, lang);
        Comparator comparator = new NewsTimeComparator(false);
        if (list != null && list.size() != 0) {
            list.sort(comparator);
            screen.update(list);
        }
        long t2 = System.currentTimeMillis();
        // System.out.println("addrel : " + info + " time:" + (t2 - t1));
    }

    public synchronized void filterNewsStorage(NewsFilterInfo info, Screen screen) {
        long t1 = System.currentTimeMillis();
        String key = info.getKeyword();
        List<Screen> screenList = typeScreenMap.get(info.toString());
        if (screenList == null) {
            screenList = new ArrayList<Screen>();
            typeScreenMap.put(info.toString(), screenList);
        }
        screenList.add(screen);
        NewsInfoList list = iqStorageController.getNewsFilterInfos(info);
        Comparator comparator = new NewsTimeComparator(false);
        list.sort(comparator);
        if (list != null && list.size() != 0) {
            screen.update(list);
        }
        long t2 = System.currentTimeMillis();
        // System.out.println("addkeyword : " + info + " time:" + (t2 - t1));
    }

    /** Search news from httpserver */
    public int getSearchNews(SearchInfoStruct infoStruct, boolean isChi, boolean needToSend, Screen screen) {
        /** Orgnize URL */
        String keyWord = infoStruct.getKeyWord();
        String relatedCode = infoStruct.getRelatedCode();
        // Set<String> categorySet = infoStruct.getCategorySet();
        String startTime = infoStruct.getStartTime();
        String endTime = infoStruct.getEndTime();
        String urlString = HTTPConnectController.NEWSSEARCH_URL;
        String postString = "";
        NewsInfoList infoList = new NewsInfoList();
        boolean searchByKey = false;
        if (!needToSend) {
            screen.update(infoList);
            return 0;
        }

        Pattern p = Pattern.compile("[0-9]+");
        boolean isCode = false;
        if (p.matcher(keyWord).matches()) {
            isCode = true;
        }
        if (!keyWord.trim().equals("") && isCode == false) {
            try {
                postString = orgnizeKeyword(infoStruct, isChi);
                searchByKey = true;
            } catch (UnsupportedEncodingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            postString = orgnizeRelated(infoStruct, isChi);
        }
        postString = postString + HTTPConnectController.ENCODE + HTTPConnectController.BIG5;
        postString = postString + HTTPConnectController.UID + IQClient.USER;
        List<String> data = httpConnectController.getData(urlString, postString, HTTPConnectController.BIG5HK, true);

        JSONObject object0;
        try {
            if (data.size() > 0) {
                object0 = new JSONObject(data.get(0));
                JSONArray array = new JSONArray(object0.getString("result"));
                if (array.length() != 0) {
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject object = (JSONObject) array.get(i);
                        if(NewsFormatter.isRestrictedNews(object)) {
                        	IQClient.printHttpReq("--ZZ- newsValue = " + object);
                        	continue;
                        }
                        
                        NewsInfo info = new NewsInfo();
                        String time = object.getString("timestamp");
                        String headline = object.getString("headline");
                        String newsID = object.getString("newsID");
                        info.setNewsDateTime(time);
                        info.setNewsTimeL(Long.parseLong(time));
                        info.setNewsHeadLine(headline);
                        info.setNewsID(newsID);
                        if (searchByKey == false) {
                            infoList.add(info);
                        } else if (!isChi
                                && (newsID.contains(NewsStorage.ETE) || newsID.contains(NewsStorage.EXN)
                                        || newsID.contains(NewsStorage.LTN) || newsID.contains(NewsStorage.GLN))) {
                            infoList.add(info);
                        } else if (isChi && !newsID.contains(NewsStorage.ETE) && !newsID.contains(NewsStorage.EXN)
                                && !newsID.contains(NewsStorage.LTN) && !newsID.contains(NewsStorage.GLN)) {
                            infoList.add(info);
                        }
                    }
                }
            }
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        screen.update(infoList);
        return infoList.size();
    }

    /** Get editor choice */
    public void sendGetEditorChoice(Screen screen) {
        String urlString = HTTPConnectController.EDITORCHOICE;
        String postString = HTTPConnectController.UID + IQClient.USER;
        postString = postString.substring(1);
        List<String> data = httpConnectController.getData(urlString, postString, true);
        if (data.size() == 1) {
            String value = data.get(0);
            NewsInfoList infoList = new NewsInfoList();
            List<String> newsIds = new ArrayList<String>();
            try {
                JSONArray array = new JSONArray(value);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject object = array.getJSONObject(i);
                    
                    // IQClient.printHttpReq("--EditorChoice- newsValue = " + object);
                    if(NewsFormatter.isRestrictedNews(object)) {
                    	IQClient.printHttpReq("--ZZ in EditorChoice- newsValue = " + object);
                    	continue;
                    }
                    
                    String priority = object.getString("priority");
                    String newsID = object.getString("newsid");
                    String time = object.getString("timestamp");
                    String headline = object.getString("headline");
                    NewsInfo infoForIsmynews = iqStorageController.getNewsInfo(newsID);
                    boolean ismyNews = false;
                    if (infoForIsmynews != null) {
                        ismyNews = infoForIsmynews.isMyNews();
                    }
                    NewsInfo info = new NewsInfo();
                    info.setNewsID(newsID);
                    info.setNewsDateTime(time);
                    info.setNewsHeadLine(headline);
                    info.setMyNews(ismyNews);
                    infoList.add(info);
                }
                screen.update(infoList);

                // JSONArray array = new JSONArray(value);
                // for (int i = 0; i < array.length(); i++) {
                // JSONObject object = array.getJSONObject(i);
                // String newsID = object.getString("newsid");
                // newsIds.add(newsID);
                // }
                // infoList = iqStorageController.getNewsInfos(newsIds);
                // screen.update(infoList);
            } catch (JSONException e) {
                // TODO Auto-generated catch block
                System.err.println("Get editor choice wrong!");
                return;
            }
        }
    }

    /**
     * If search with keyword, it will ignor categorys
     * 
     * @throws UnsupportedEncodingException
     */
    private String orgnizeKeyword(SearchInfoStruct infoStruct, boolean isChi) throws UnsupportedEncodingException {
        String url = null;
        StringBuilder sb = new StringBuilder();
        StringBuilder sb1 = new StringBuilder();
        String key = infoStruct.getKeyWord();
        String startTime = infoStruct.getStartTime();
        String endTime = infoStruct.getEndTime();
        sb1.append(HTTPConnectController.KEY);
        if (key.length() > 20) {
            key = key.substring(0, 20);
        }
        sb1.append(URLEncoder.encode(key, "UTF-8"));
        sb1.append(HTTPConnectController.TYPE);
        sb1.append(HTTPConnectController.KEYWORD);

        /** Add otherthings like : time */

        // =&timeStart=20100603&timeEnd=20100603&limit=&groupID=rt
        if (startTime != null && !startTime.trim().equals("")) {
            sb1.append(HTTPConnectController.TIMESTART);
            sb1.append(startTime);
        }
        if (endTime != null && !endTime.trim().equals("")) {
            sb1.append(HTTPConnectController.TIMEEND);
            sb1.append(endTime);
        }
        sb1.append(HTTPConnectController.ENDNEWS);
        if (sb1.length() != 0)
            sb1.deleteCharAt(0);
        sb.append(sb1);
        url = sb.toString();
        return url;
    }

    /** If search with related stock, it will contains the categorys */
    private String orgnizeRelated(SearchInfoStruct infoStruct, boolean isChi) {
        String url = null;
        StringBuilder all = new StringBuilder();
        StringBuilder sb = new StringBuilder();
        StringBuilder sbKey = new StringBuilder();
        StringBuilder sbType = new StringBuilder();
        StringBuilder sborAnd = new StringBuilder();

        List<SearchCatInfo> cateList = infoStruct.getCategoryList();
        String relatedCode = infoStruct.getKeyWord();
        String startTime = infoStruct.getStartTime();
        String endTime = infoStruct.getEndTime();

        // The count for the "&or"
        int orIndex = 0;
        // if ((cateList.size() != 0 && !infoStruct.isAll()) || !relatedCode.trim().equals("")) {
        if ((cateList.size() != 0) || !relatedCode.trim().equals("")) {

            sbKey.append(HTTPConnectController.KEY);
            sbType.append(HTTPConnectController.TYPE);
        }

        /** Data from checkBox */
        // if (cateList.size() != 0 && !infoStruct.isAll()) {
        if (cateList.size() != 0) {
            for (int i = 0; i < cateList.size(); i++) {
                SearchCatInfo cate = cateList.get(i);
                List<String> list = cate.getInfoList();
                String type = cate.getType();
                if (list != null && list.size() != 0)
                    for (int j = 0; j < list.size(); j++) {
                        orIndex++;
                        if (orIndex > 1) {

                            sborAnd.append(HTTPConnectController.OR);
                        }
                        String value = list.get(j);
                        sbKey.append(value);
                        if (type.equals(HTTPConnectController.CATEGORY)) {
                            if (isChi) {
                                sbKey.append(HTTPConnectController.CHI);
                            } else {
                                sbKey.append(HTTPConnectController.ENG);
                            }
                        }

                        sbKey.append(",");

                        sbType.append(type);
                        if (type.equals(HTTPConnectController.CATEGORY)) {

                            if (isChi) {
                                sbType.append(HTTPConnectController.CHI);
                            } else {
                                sbType.append(HTTPConnectController.ENG);
                            }
                        }
                        sbType.append(",");

                    }
            }
        }

        /** data from keyword */
        if (!relatedCode.trim().equals("")) {
            // sbKey.append(HTTPConnectController.KEY);
            sbKey.append(relatedCode);
            if (isChi) {
                sbKey.append(HTTPConnectController.CHI);
            } else {
                sbKey.append(HTTPConnectController.ENG);
            }
            sbKey.append(",");
            sbType.append(HTTPConnectController.RELATEDSTOCK);
            if (isChi) {
                sbType.append(HTTPConnectController.CHI);
            } else {
                sbType.append(HTTPConnectController.ENG);
            }
            sborAnd.append(HTTPConnectController.AND);
            sbType.append(",");
        }
        if (sbKey.length() != 0) {
            sbKey.deleteCharAt(sbKey.length() - 1);
            sbType.deleteCharAt(sbType.length() - 1);
            sbType.append(HTTPConnectController.JOINTYPE);

            // StringBuilder sbor = new StringBuilder();
            // for (int k = 0; k < orIndex; k++) {
            // sbor.append(HTTPConnectController.OR);
            // }
            if (sborAnd.length() > 0)
                sborAnd.deleteCharAt(0);
            sbType.append(sborAnd);
            sb.append(sbKey);
            sb.append(sbType);
        }

        /** Time */
        if (sbKey.length() == 0) {
            sb = new StringBuilder();
            // sb.append(HTTPConnectController.DEFAULTNEWS);
            if (isChi) {
                sb.append(HTTPConnectController.DEFAULTNEWS_CHI);
            } else {
                sb.append(HTTPConnectController.DEFAULTNEWS_ENG);
            }
            sb.append(HTTPConnectController.JOINTYPE);
        }
        if (startTime != null && !startTime.trim().equals("")) {
            sb.append(HTTPConnectController.TIMESTART);
            sb.append(startTime);
        }
        if (endTime != null && !endTime.trim().equals("")) {
            sb.append(HTTPConnectController.TIMEEND);
            sb.append(endTime);
        }
        sb.deleteCharAt(0);
        all.append(sb);
        all.append(HTTPConnectController.ENDNEWS);
        url = all.toString();
        return url;
    }

    public synchronized void removeNewsData(NewsFilterInfo info, Screen screen) {
        List<Screen> screenlList = typeScreenMap.get(info.toString());
        // System.out.println("remove : " + info);
        try {

            screenlList.remove(screen);
            if (screenlList.size() == 0)
                typeScreenMap.remove(info.toString());
        } catch (java.lang.NullPointerException e) {
            System.out.println("info: " + info.toString());
        }
    }

    /** Send HTTPCommand to get NewsContent */
    /** Get News Content */
    public String sendGetNewsContent(String newsID, Screen screen) {
    	String isRestricted = "N";
    	if(Parameters.isCN) {
    		isRestricted = "Y";
    	}
    	//at present, news Sever ignore isCN parameter. 
        StringBuilder content = new StringBuilder();
        String urlString = HTTPConnectController.NEWSURL;
        String postString = HTTPConnectController.GET_CONTENT + newsID + HTTPConnectController.ENCODE
                + HTTPConnectController.BIG5 + HTTPConnectController.UID + IQClient.USER + HTTPConnectController.ISRESTRICTED + isRestricted;
        postString = postString.substring(1);
        List<String> list = httpConnectController.getData(urlString, postString, HTTPConnectController.BIG5, true);
        if (list != null && list.size() != 0) {
            try {
                JSONObject object = new JSONObject(list.get(0));
                JSONArray array = new JSONArray(object.getString("result"));
                if (array.length() != 0) {
                    JSONObject object1 = (JSONObject) array.get(0);
                    String content1 = object1.getString("content");
                    
                    // boolean isRestrictedNews = NewsFormatter.isRestrictedNews(object1);
                    // if(isRestrictedNews) {
                    //	return "";
                    // }
                    
                    // IQClient.printHttpReq("--one- newsValue = " + object1
                    //		+"\t \n isRestrictedNews=" + isRestrictedNews);
                    
                    
                    JSONObject content1Ob = object1.optJSONObject("marketAnalysis");
                    if (content1Ob != null) {
                        String support1 = content1Ob.getString("support");
                        String resistant1 = content1Ob.getString("resistant");
                        String prediction1 = content1Ob.getString("prediction");
                        content.append("\u5927\u5e02\u5206\u6790\n");
                        content.append("\u9810\u6e2c \uff1a");
                        content.append(prediction1 + "\n");
                        content.append("\u652f\u6301\u4f4d \uff1a");
                        content.append(support1 + "\n");
                        content.append("\u963b\u529b\u4f4d \uff1a");
                        content.append(resistant1 + "\n");
                        content.append("\u7406\u7531 \uff1a\n");
                    }
                    content.append(content1);
                    content.append("\n");
                    JSONArray subArray = object1.optJSONArray("recommendStock");
                    if (subArray != null && subArray.length() != 0) {
                        for (int i = 0; i < subArray.length(); i++) {
                            String subContent = subArray.optJSONObject(i).getString("content");
                            String recommendStock = subArray.optJSONObject(i).getString("recommendStock");
                            String support = subArray.optJSONObject(i).getString("support");
                            String target = subArray.optJSONObject(i).getString("target");
                            String suggestion = subArray.optJSONObject(i).getString("suggestion");
                            content.append("\n");
                            content.append("\u80a1\u4efd\u63a8\u4ecb\n");
                            content.append(StaticDataController.getSecName(recommendStock, ResManager.TC));
                            content.append("(" + recommendStock + ")\n");
                            content.append("\u5efa\u8b70 \uff1a");
                            content.append(suggestion + "\n");
                            content.append("\u652f\u6301\u4f4d \uff1a");
                            content.append(support + "\n");
                            content.append("\u76ee\u6a19 \uff1a");
                            content.append(target + "\n");
                            content.append("\u7406\u7531 \uff1a\n");
                            content.append(subContent);
                        }
                    }
                } else {
                    content.append("");
                }

            } catch (JSONException e) {
                // TODO Auto-generated catch block
                // e.printStackTrace();
            }
        }
        return content.toString();
    }

    /** Add the newsID to myNews */
    public boolean addMyNews(String newsID) {
        String urlString = HTTPConnectController.MYNEWSURL + HTTPConnectController.MYNEWS;
        StringBuilder post = new StringBuilder();
        post.append(HTTPConnectController.UID);
        post.append(IQClient.USER);
        post.append(HTTPConnectController.METHOD);
        post.append(HTTPConnectController.ADD);
        post.append(HTTPConnectController.NEWSCODE);
        post.append(newsID);
        String postString = post.deleteCharAt(0).toString();

        String result = httpConnectController.getData(urlString, postString, true).get(0);
        if (result != null && result.equalsIgnoreCase("true")) {
            return true;
        }
        return false;
    }

    /** Remove the newsID to myNews */
    public boolean removeMyNews(String newsID) {
        String urlString = HTTPConnectController.MYNEWSURL + HTTPConnectController.MYNEWS;
        StringBuilder post = new StringBuilder();
        post.append(HTTPConnectController.UID);
        post.append(IQClient.USER);
        post.append(HTTPConnectController.METHOD);
        post.append(HTTPConnectController.REMOVE);
        post.append(HTTPConnectController.NEWSCODE);
        post.append(newsID);

        String postString = post.deleteCharAt(0).toString();

        String result = httpConnectController.getData(urlString, postString, true).get(0);
        if (result != null && result.equalsIgnoreCase("true")) {
            return true;
        }
        return false;
    }

    /** Get MyNews list from the HttpServer */
    public List<String> getMyNewsList() {
        List<String> list = new ArrayList<String>();
        String urlString = HTTPConnectController.MYNEWSURL + HTTPConnectController.MYNEWS;
        // try {
        StringBuilder post = new StringBuilder();
        post.append(HTTPConnectController.UID);
        post.append(IQClient.USER);
        post.append(HTTPConnectController.METHOD);
        post.append(HTTPConnectController.LIST);
        String postString = post.deleteCharAt(0).toString();

        List<String> urlList = httpConnectController.getData(urlString, postString, true);
        if (urlList != null && urlList.size() != 0) {
            String[] results = urlList.get(0).split(",");
            if (results != null && results.length != 0) {
                for (int i = 0; i < results.length; i++) {
                    String newsID = results[i];
                    if (iqStorageController.isValidNewsID(newsID)) {
                        list.add(newsID);
                    }
                }
            }
        }
        return list;
    }

    /** Alert Setup */
    /** Change alertlist */
    public boolean changeNewsAlert(List<AlertStruct> list) {
        try {
            StringBuilder url = new StringBuilder();
            url.append(HTTPConnectController.MYNEWSURL + HTTPConnectController.ALERTNEWS + "?"
                    + HTTPConnectController.UID);
            url.append(IQClient.USER);

            Map<Object, Object> map = new HashMap<Object, Object>();
            StringBuilder ccode = new StringBuilder();
            StringBuilder corderNO = new StringBuilder();
            StringBuilder calertType = new StringBuilder();
            StringBuilder ccriteria = new StringBuilder();

            for (AlertStruct info : list) {
                corderNO.append(info.getOrderNum() + ",");
                if (info.getCode() != null) {
                    ccode.append(info.getCode() + ",");
                } else {
                    ccode.append("null,");
                }
                if (info.getTarget() != null) {
                    calertType.append(info.getTarget() + ",");
                } else {
                    calertType.append("null,");
                }
                if (info.getCriterias() != null) {
                    for (int i = 0; i < info.getCriterias().size(); i++) {
                        ccriteria.append(info.getCriterias().get(i) + ",");
                    }

                } else {
                    ccriteria.append("null,");
                }
            }
            if (corderNO.length() > 0) {
                corderNO = corderNO.deleteCharAt(corderNO.length() - 1);
            }
            if (ccode.length() > 0) {
                ccode = ccode.deleteCharAt(ccode.length() - 1);
            }
            if (calertType.length() > 0) {
                calertType = calertType.deleteCharAt(calertType.length() - 1);
            }
            if (ccriteria.length() > 0) {
                ccriteria = ccriteria.deleteCharAt(ccriteria.length() - 1);
            }
            map.put("corderNO", corderNO.toString());
            map.put("ccode", ccode.toString());
            // map.put("calertType", calertType.toString());
            // map.put("ccriteria", ccriteria.toString());

            map.put("calertType", URLEncoder.encode(calertType.toString(), "UTF-8"));
            map.put("ccriteria", URLEncoder.encode(ccriteria.toString(), "UTF-8"));

            // String result = getUrl(url.toString(), token, map);
            String result = httpConnectController.sendGetPostData(url.toString(), getmap(map).toString().getBytes());

            if (result != null && result.equalsIgnoreCase("true")) {
                return true;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** Get Alertlist from httpserver */
    public List<AlertStruct> queryNewsAlert() {
        List<AlertStruct> list = new ArrayList<AlertStruct>();
        String urlString = HTTPConnectController.MYNEWSURL + HTTPConnectController.ALERTLIST;
        StringBuilder post = new StringBuilder();
        post.append(HTTPConnectController.UID);
        post.append(IQClient.USER);

        String postString = post.deleteCharAt(0).toString();

        List<String> result = httpConnectController.getData(urlString, postString, true);
        if (result != null && result.size() > 0) {
            for (int i = 0; i < result.size(); i++) {

                AlertStruct alertStruct = new AlertStruct();
                String[] values = result.get(i).split(",");
                if (values.length >= 4) {
                    String code = values[0];
                    String orderN = values[1];
                    String target = values[2];
                    String cris = values[3];
                    List<String> criList = new ArrayList<String>();
                    if (values.length == 4) {
                        criList.add(cris);
                    } else {
                        String crisSep = result.get(i).split("\"")[1];
                        criList = Arrays.asList(crisSep.split(","));
                    }
                    alertStruct.setCode(code);
                    alertStruct.setOrderNum(Integer.parseInt(orderN));
                    alertStruct.setTarget(target);
                    alertStruct.setCriterias(criList);
                    list.add(alertStruct);
                }
            }
        }
        return list;
    }

    private static String getmap(Map<Object, Object> parameters) throws UnsupportedEncodingException {
        StringBuffer params = new StringBuffer();
        for (Entry<Object, Object> entry : parameters.entrySet()) {
            params.append(entry.getKey().toString());
            params.append("=");
            params.append(URLEncoder.encode(entry.getValue().toString(), "UTF-8"));
            params.append("&");
        }
        if (params.length() > 0) {
            params = params.deleteCharAt(params.length() - 1);
        }
        return params.toString();
    }

    public void setTypeScreenMap(Map<String, List<Screen>> typeScreenMap) {
        this.typeScreenMap = typeScreenMap;
    }

    public void setTCPConnectController(TCPConnectController tcpConnectController) {
        this.tcpConnectController = tcpConnectController;
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public void setHTTPConnectController(HTTPConnectController httpConnectController) {
        this.httpConnectController = httpConnectController;
    }
}
