package com.etnet.storage.struct.newsstruct;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * @classname : NewsInfo.java
 * @author : chris
 * @version :
 * @data : 2010-5-25
 */
public class NewsInfo {
    private String fullInfo;
    private String newsID;
    private long id = 0;
    private boolean isContentReady = true;
    private boolean isMyNews;
    private boolean isReaded = false;
    private int newsState;// add, update, remove
    private String newsType;
    private String newsLang;
    private String newsDateTime;
    private long newsTimeL;
    private String newsHeadLine;
    /** The list includes news belongs to the topic, menutree, type */
    private Set<String> newsBelong;
    private String newsTopic;
    private String[] newsCategorys;
    private boolean isRestricted = false;
    
    public String toString(){
    	
    	String retVal  = "isRestricted=" + this.isRestricted;
    	
    	if(newsCategorys != null) {
    		retVal += ",Caterogy="+ Arrays.asList(newsCategorys);
    	}
    	
    	retVal  += ",newsID=[" + newsID+"],newsDateTime=" + newsDateTime +",newsHeadLine=" + newsHeadLine +"\t, newsState=" + this.newsState;

    	return retVal;
    }
    
    public boolean isRestricted() {
		return this.isRestricted;
	}

	public void setRestricted(boolean isRestricted) {
		this.isRestricted = isRestricted;
	}

	/**
     * The news belongs to which treeMenus like : Hot Topic, China News
     */
    private Set<String> newsTreeMenu = new HashSet<String>();

    private String[] relatedStocks;
    private Set<String> relatedIndustrys;

    public String getNewsID() {
        return newsID;
    }

    public void setNewsID(String newsID) {
        this.newsID = newsID;
    }

    public boolean getIsContentReady() {
        return isContentReady;
    }

    public void setIsContentReady(boolean isContentReady) {
        this.isContentReady = isContentReady;
    }

    public int getNewsState() {
        return newsState;
    }

    public void setNewsState(int newsState) {
        this.newsState = newsState;
    }

    public String getNewsType() {
        return newsType;
    }

    public void setNewsType(String newsType) {
        this.newsType = newsType;
    }

    public String getNewsLang() {
        return newsLang;
    }

    public void setNewsLang(String newsLang) {
        this.newsLang = newsLang;
    }

    public String getNewsDateTime() {
        return newsDateTime;
    }

    public void setNewsDateTime(String newsDateTime) {
        this.newsDateTime = newsDateTime;
    }

    public String getNewsHeadLine() {
        return newsHeadLine;
    }

    public void setNewsHeadLine(String newsHeadLine) {
        this.newsHeadLine = newsHeadLine;
    }

    public String[] getRelatedStocks() {
        return relatedStocks;
    }

    public void setRelatedStocks(String[] relatedStocks) {
        this.relatedStocks = relatedStocks;
    }

    public Set<String> getRelatedIndustrys() {
        return relatedIndustrys;
    }

    public void setRelatedIndustrys(Set<String> relatedIndustrys) {
        this.relatedIndustrys = relatedIndustrys;
    }

    public String getNewsTopic() {
        return newsTopic;
    }

    public void setNewsTopic(String newsTopic) {
        this.newsTopic = newsTopic;
    }

    public String[] getNewsCategorys() {
        return newsCategorys;
    }

    public void setNewsCategorys(String[] newsCategorys) {
        this.newsCategorys = newsCategorys;
    }

    public Set<String> getNewsTreeMenu() {
        return newsTreeMenu;
    }

    public void setNewsTreeMenu(Set<String> newsTreeMenu) {
        this.newsTreeMenu = newsTreeMenu;
    }

    public void setContentReady(boolean isContentReady) {
        this.isContentReady = isContentReady;
    }

    public Set<String> getNewsBelong() {
        return newsBelong;
    }

    public void setNewsBelong(Set<String> newsBelong) {
        this.newsBelong = newsBelong;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getNewsTimeL() {
        return newsTimeL;
    }

    public void setNewsTimeL(long newsTimeL) {
        this.newsTimeL = newsTimeL;
    }

    public boolean isMyNews() {
        return isMyNews;
    }

    public void setMyNews(boolean isMyNews) {
        this.isMyNews = isMyNews;
    }

    public void changeMyNews() {
        this.isMyNews = !isMyNews;
    }

    public boolean isReaded() {
        return isReaded;
    }

    public void setReaded(boolean isReaded) {
        this.isReaded = isReaded;
    }

    public String getFullInfo() {
        return fullInfo;
    }

    public void setFullInfo(String fullInfo) {
        this.fullInfo = fullInfo;
    }

    public NewsInfo clone() {
        NewsInfo newsInfo = new NewsInfo();
        newsInfo.setFullInfo(fullInfo);
        newsInfo.setNewsID(newsID);
        newsInfo.setId(id);
        newsInfo.setIsContentReady(isContentReady);
        newsInfo.setNewsState(newsState);
        newsInfo.setNewsType(newsType);
        newsInfo.setNewsLang(newsLang);
        newsInfo.setNewsDateTime(newsDateTime);
        newsInfo.setNewsTimeL(newsTimeL);
        newsInfo.setNewsHeadLine(newsHeadLine);
        newsInfo.setNewsBelong(newsBelong);
        newsInfo.setNewsTopic(newsTopic);
        // newsInfo.setNewsCategorys(newsCategorys);
        newsInfo.setNewsCategorys(newsCategorys);
        newsInfo.setNewsTreeMenu(newsTreeMenu);
        newsInfo.setRelatedStocks(relatedStocks);
        newsInfo.setRelatedIndustrys(relatedIndustrys);
        newsInfo.setMyNews(isMyNews);
        newsInfo.setReaded(isReaded);
        newsInfo.setRestricted(isRestricted);

        return newsInfo;
    }

    public void clone(NewsInfo info) {
        this.setNewsID(info.getNewsID());
        this.setId(info.getId());
        this.setIsContentReady(info.getIsContentReady());
        this.setNewsState(info.getNewsState());
        this.setNewsType(info.getNewsType());
        this.setNewsLang(info.getNewsLang());
        this.setNewsDateTime(info.getNewsDateTime());
        this.setNewsTimeL(info.getNewsTimeL());
        this.setNewsHeadLine(info.getNewsHeadLine());
        this.setNewsBelong(info.getNewsBelong());
        this.setNewsTopic(info.getNewsTopic());
        // newsInfo.setNewsCategorys(newsCategorys);
        this.setNewsCategorys(info.getNewsCategorys());
        this.setNewsTreeMenu(info.getNewsTreeMenu());
        this.setRelatedStocks(info.getRelatedStocks());
        this.setRelatedIndustrys(info.getRelatedIndustrys());
        this.setMyNews(info.isMyNews());
        this.setReaded(info.isReaded());
        this.setFullInfo(info.getFullInfo());
        this.setRestricted(info.isRestricted());
    }

    // public String toString() {
    // System.out.println("newsID : " + newsID);
    // System.out.println("id : " + id);
    // System.out.println("newsState : " + newsState);
    // System.out.println("newsType : " + newsType);
    // System.out.println("newsLang : " + newsLang);
    // System.out.println("newsHeadLine : " + newsHeadLine);
    // System.out.println("newsBelongto : " + newsBelong);
    // System.out.println("newsTopic : " + newsTopic);
    // System.out.println("newsCategorys : ");
    // if (newsCategorys != null)
    // for (int i = 0; i < newsCategorys.length; i++) {
    // System.out.print(newsCategorys[i] + ",");
    //
    // }
    // System.out.println();
    // System.out.println("newsTreeMenu : " + newsTreeMenu);
    // System.out.println("newsRalatedCode : " + relatedStocks);
    // System.out.println("relatedIndustrys : " + relatedIndustrys);
    // return null;
    // }

}
