package com.etnet.newsscreen;

import java.util.ArrayList;
import java.util.List;

/**
 * It will be used in SearchInforStruct to keep the info for the category.
 * 
 * @classname : SearchCatInfo.java
 * @author : chris
 * @version :
 * @data : 2010-6-24
 */
public class SearchCatInfo {

    private String type;// can be CATEGORY, TOPIC, TYPE;
    private List<String> infoList = new ArrayList<String>();
    private String key;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<String> getInfoList() {
        return infoList;
    }

    public void setInfoList(List<String> infoList) {
        this.infoList = infoList;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

}
