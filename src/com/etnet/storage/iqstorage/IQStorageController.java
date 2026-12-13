package com.etnet.storage.iqstorage;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.newsstruct.NewsFilterInfo;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.storage.struct.newsstruct.NewsInfoMap;

/**
 * It controls the IQStorage.
 * 
 * @classname : IQStorage.java
 * @author : Chris
 * @version :
 * @date : 2009-11-15
 */

public class IQStorageController {

    private static IQStorageController iqsStorageController;
    public static IQStorage iqStorage = new IQStorage();
    NewsStorage newsStorage = new NewsStorage();

    private ChartConfigStorage chartConfigStorage = new ChartConfigStorage();

    private IQStorageController() {

    }

    public static IQStorageController getInstance() {
        if (iqsStorageController == null) {
            iqsStorageController = new IQStorageController();
        }
        return iqsStorageController;
    }

    public static QuoteStruct getIQStorage(String code) {
        QuoteStruct quoteStruct = (QuoteStruct) iqStorage.getMap().get(code);
        if (quoteStruct == null) {
            quoteStruct = new QuoteStruct(code);
            iqStorage.put(code, quoteStruct);
        }
        return quoteStruct;
    }

    public static Object getData(String code, String fid) {
        Object obj = null;
        QuoteStruct quoteStruct = getIQStorage(code);

        if (quoteStruct != null) {
            Map<String, Object> map = quoteStruct.getFieldValueMap();
            if (map != null) {
                obj = map.get(fid);
            }
        }

        return obj;
    }

    public NewsStorage getNewsStorage() {
        return this.newsStorage;
    }

    public Map<String, Set<String>> getTypeMap() {
        return newsStorage.getTypeMap();
    }

    public Map<String, Set<String>> getCommMap() {
        return newsStorage.getCommMap();
    }

    public List<String> getCommList() {
        return newsStorage.getCommList();
    }

    public Set<String> getCommSet() {
        return newsStorage.getCommSet();
    }

    public NewsInfoMap getNewsInfoMap() {
        return newsStorage.getNewsInfoMap();
    }

    public void addToNewsIDSet(String newsID) {
        newsStorage.addToNewsIDSet(newsID);
    }

    public boolean isValidNewsID(String newsID) {
        return newsStorage.isValidNewsID(newsID);
    }

    public Map<String, Map<String, Set<String>>> getAllCatMap() {
        return newsStorage.getAllCatMap();
    }

    public synchronized void changeMyNewsState(List<String> newsIDs, boolean isAdd) {
        newsStorage.changeMyNewsState(newsIDs, isAdd);
    }

    public Map<String, Set<String>> getCategoryMap(String title) {
        return newsStorage.getCategoryMap(title);
    }

    public NewsInfoList getNewsInfos(String key) {
        return newsStorage.getNewsInfos(key);
    }

    public NewsInfoList getCommInfos(String key) {
        return newsStorage.getCommInfos(key);
    }

    public NewsInfoList getRelCodeInfos(NewsFilterInfo info, String lang) {
        return newsStorage.getRelCodeInfos(info, lang);
    }

    public NewsInfoList getNewsFilterInfos(NewsFilterInfo info) {
        return newsStorage.getNewsFilterInfos(info);
    }

    public NewsInfo getNewsInfo(String newsID) {
        return newsStorage.getNewsInfo(newsID);
    }

    public NewsInfoList getNewsInfos(List<String> newsIDs) {
        return newsStorage.getNewsInfos(newsIDs);
    }

    public Set<String> getIndustrySet() {
        return newsStorage.getIndustrySet();
    }

    public void resetMap() {
        iqStorage.resetMap();
    }

}
