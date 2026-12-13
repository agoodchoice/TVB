package com.etnet.newsscreen;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The struct will be sended from screen to CommandController
 * 
 * @classname : SearchInfoStruct.java
 * @author : chris
 * @version :
 * @data : 2010-6-22
 */
public class SearchInfoStruct {

    private String keyWord;
    private String relatedCode;
    private List<SearchCatInfo> categoryList = new ArrayList<SearchCatInfo>();
    private Set<String> categorySet = new HashSet<String>();
    private String startTime;
    private String endTime;
    private boolean isAll;

    public String getKeyWord() {
        return keyWord;
    }

    public void setKeyWord(String keyWord) {
        this.keyWord = keyWord;
    }

    public List<SearchCatInfo> getCategoryList() {
        return categoryList;
    }

    public void setCategoryList(List<SearchCatInfo> categoryList) {
        this.categoryList = categoryList;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getRelatedCode() {
        return relatedCode;
    }

    public void setRelatedCode(String relatedCode) {
        this.relatedCode = relatedCode;
    }

    public Set<String> getCategorySet() {
        return categorySet;
    }

    public void setCategorySet(Set<String> categorySet) {
        this.categorySet = categorySet;
    }

    public boolean isAll() {
        return isAll;
    }

    public void setAll(boolean isAll) {
        this.isAll = isAll;
    }

    public SearchInfoStruct clone() {
        SearchInfoStruct searchInfoStruct = new SearchInfoStruct();
        searchInfoStruct.setKeyWord(this.getKeyWord());
        searchInfoStruct.setRelatedCode(relatedCode);
        searchInfoStruct.setStartTime(startTime);
        searchInfoStruct.setEndTime(endTime);
        searchInfoStruct.setAll(isAll);
        searchInfoStruct.setCategoryList(new ArrayList<SearchCatInfo>(categoryList));
        searchInfoStruct.setCategorySet(new HashSet<String>(categorySet));
        return searchInfoStruct;
    }

}
