package com.etnet.storage.struct.newsstruct;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Vector;

import com.etnet.storage.struct.DataStruct;

/**
 * @classname : NewsInfoList.java
 * @author : chris
 * @version :
 * @data : 2010-6-3
 */
public class NewsInfoList implements DataStruct {
    List<NewsInfo> newsInfoList = new Vector<NewsInfo>();

    public String toString() {
    	return newsInfoList.toString();
    }
    
    public void add(NewsInfo info) {
        newsInfoList.add(info);
    }

    public NewsInfo get(int i) {
        return newsInfoList.get(i);
    }

    public List<NewsInfo> getList() {
        return this.newsInfoList;
    }

    public void sort(Comparator comparator) {
        Collections.sort(newsInfoList, comparator);
    }

    public int size() {
        return newsInfoList.size();
    }

    public void remove(int i) {
        newsInfoList.remove(i);
    }
}
