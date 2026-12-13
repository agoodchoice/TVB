package com.etnet.listener.newslistener;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.etnet.newsscreen.NewsScreen;
import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.storage.struct.newsstruct.NewsFilterInfo;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.storage.structformatter.newsformatter.NewsTimeComparator;
import com.etnet.ui.comm.Screen;

/**
 * @classname : NewsListener.java
 * @author : chris
 * @version :
 * @data : 2010-6-3
 */
public class NewsListener {

    Map<String, List<Screen>> typeScreenMap;
    private static NewsListener newsListener;

    private NewsListener() {

    }

    public static NewsListener getInstance() {
        if (newsListener == null) {
            newsListener = new NewsListener();
        }
        return newsListener;
    }

    public synchronized void informNews(NewsInfoList update) {
        if (typeScreenMap == null || typeScreenMap.keySet() == null)
            return;
        Iterator<String> typeIterator = typeScreenMap.keySet().iterator();
        synchronized (typeScreenMap) {

            for (int i = 0; typeIterator.hasNext(); i++) {
                String type = typeIterator.next();
                List<Screen> screens = typeScreenMap.get(type);
                NewsInfoList newsInfoList = new NewsInfoList();
                for (int j = 0; j < update.size(); j++) {
                    NewsInfo info = update.get(j);
                    //info != null && !info.isRestricted() && 
                    if (needToUpdate(info, type)) {
                        newsInfoList.add(info);
                        if (info.getNewsHeadLine() == null || info.getNewsHeadLine().trim().equals("")) {
                            // System.out.println("-------------------------");
                            // System.out.println(update);
                        }
                    }
                }

                if (newsInfoList.size() != 0 && screens != null) {
                    Comparator comparator = new NewsTimeComparator(false);
                    newsInfoList.sort(comparator);
                    for (int j = 0; j < screens.size(); j++) {
                    	// System.err.println("----screens.get(j)=" + screens.get(j) );
                        screens.get(j).update(newsInfoList);  //let us see see how to update
                    }
                }
            }
        }
        
        if (update!= null &&  update.size() == 1) {
            NewsInfo info = update.get(0);
            for (int i = 0; i < NewsScreen.alertList.size(); i++) {
                NewsFilterInfo alert = NewsScreen.alertList.get(i);
                if (needToUpdate(info, alert)) {
                    NewsInfoList list = new NewsInfoList();
                    list.add(info);
                    for (int j = 0; j < NewsScreen.alertScreens.size(); j++) {
                    	
                    	// System.err.println("----NewsScreen.alertScreens.get(j)=" + NewsScreen.alertScreens.get(j) );
                    	
                        NewsScreen.alertScreens.get(j).update(list);
                    }

                }
            }
        }
    }

    // public void informNews(NewsInfoList update) {
    // if (typeScreenMap == null || typeScreenMap.keySet() == null)
    // return;
    // for (int i = 0; i < update.size(); i++) {
    // NewsInfo info = update.get(i);
    // Iterator<String> typeIterator = typeScreenMap.keySet().iterator();
    // for (int j = 0; typeIterator.hasNext(); j++) {
    // String type = typeIterator.next();
    // List<Screen> screens = typeScreenMap.get(type);
    // if (needToUpdate(info, type)) {
    // if (info.getNewsHeadLine() == null || info.getNewsHeadLine().trim().equals("")) {
    // System.out.println("-------------------------");
    // System.out.println(update);
    // }
    // }
    //
    // }
    // }
    // Iterator<String> typeIterator = typeScreenMap.keySet().iterator();
    // }
    /** For news filter */
    public boolean needToUpdate(NewsInfo info, String judge) {
        if (judge == null)
            return false;
        String[] values = judge.split("  ");
        String keyword = values[0].trim();
        String target = values[1].trim();
        if (target.indexOf(NewsStorage.TARGET_KEYWORD) != -1) {
            if (info.getNewsHeadLine().indexOf(keyword) != -1) {
                return true;
            }

        } else if (target.indexOf(NewsStorage.TARGET_CODE) != -1) {
            if (info.getRelatedStocks() != null && Arrays.asList(info.getRelatedStocks()).contains(keyword)) {
                return true;
            }

        } else {
            if (info.getNewsBelong().contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /** For news alert */
    public boolean needToUpdate(NewsInfo info, NewsFilterInfo alert) {

        String target = alert.getTarget();
        String code = alert.getCodeStruct().toCode();
        String keyword = alert.getKeyword();
        if (target.equals(NewsStorage.TARGET_TOPIC)) {
            if (info.getNewsHeadLine().contains(keyword))
                return true;
        } else if (target.equals(NewsStorage.TARGET_MUTI)) {
            if (info.getRelatedStocks() == null || info.getRelatedStocks().length == 0) {
                return false;
            }
            if (info.getNewsBelong().contains(keyword) && Arrays.asList(info.getRelatedStocks()).contains(code))
                return true;
        }
        return false;
    }

    public void setTypeScreenMap(Map<String, List<Screen>> typeScreenMap) {
        this.typeScreenMap = typeScreenMap;
    }

}
