package com.etnet.storage.struct.newsstruct;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * @classname : NewsLinePointer.java
 * @author : chris
 * @version :
 * @data : 2010-5-27
 */
public class NewsInfoMap {
    private Map<String, NewsInfo> newsInfoMap = Collections.synchronizedMap(new HashMap<String, NewsInfo>());

    public void addNews(String newsID, NewsInfo newsInfo) {
        newsInfoMap.put(newsID, newsInfo);
    }

    public NewsInfo getNewsInfo(String newsID) {
        NewsInfo newsInfo = newsInfoMap.get(newsID);
        return newsInfo;
    }

    public Map<String, NewsInfo> getMap() {
        return newsInfoMap;
    }

}
