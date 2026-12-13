package com.etnet.ui.mainwindowbar.newsbar.bean;

import java.util.Arrays;

import javax.swing.SwingUtilities;

import com.etnet.client.IQClient;
import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.newsstruct.NewsFilterInfo;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.mainwindowbar.newsbar.NewsBarScreen;

public class NewsDataAccess {

    Screen screen;
    NewsInfo newsInfo;
    NewsInfo rumourInfo;
    boolean isUserSwapNewsLang = false;
    boolean isUserSwapRumourLang = false;
    boolean isHSBCNewsFound = false;
    boolean isHSBCRumourFound = false;
    boolean requestNewsDataDone = false;
    boolean requestRumourDataDone = false;
    String newsType = NewsStorage.ETNET_NEWS;

    NewsFilterInfo infoRum = new NewsFilterInfo();

    String[] newsFilterItems = null;
    String[] rumourFilterItems = null;
    String newsFilter = null;
    String rumourFilter = null;
    String[] newsFilterItems_ENG = ResManager.getText("NewsBarScreen.NEWS_HSBC_FILTER", ResManager.ENG).split("\\|");
    String[] rumourFilterItems_ENG = ResManager.getText("NewsBarScreen.RUMOUR_HSBC_FILTER", ResManager.ENG)
            .split("\\|");

    String[] newsFilterItems_TC = ResManager.getText("NewsBarScreen.NEWS_HSBC_FILTER", ResManager.TC).split("\\|");
    String[] rumourFilterItems_TC = ResManager.getText("NewsBarScreen.RUMOUR_HSBC_FILTER", ResManager.TC).split("\\|");

    public void requestRumourData() {
        if (!requestRumourDataDone) {
            infoRum = new NewsFilterInfo();
            infoRum.setTarget(NewsStorage.TARGET_TOPIC);
            infoRum.setKeyword(NewsStorage.RUMOUR);
            screen.getCommandController().addNewsData(infoRum, screen);
            // System.out.println("sub rumour");
            requestRumourDataDone = true;
        }
    }

    public void unRequestRumourData() {
        if (requestRumourDataDone) {
            // NewsFilterInfo info = new NewsFilterInfo();
            // info.setTarget(NewsStorage.TARGET_TOPIC);
            // info.setKeyword(NewsStorage.RUMOUR);
            // screen.getCommandController().removeNewsData(info, screen);
            screen.getCommandController().removeNewsData(infoRum, screen);
            // System.out.println("unsub rumour");
            requestRumourDataDone = false;
            rumourInfo = null;
        }
    }

    NewsFilterInfo infoTopic = new NewsFilterInfo();

    public void requestNewsData() {
        if (!requestNewsDataDone) {
            infoTopic = new NewsFilterInfo();
            infoTopic.setTarget(NewsStorage.TARGET_TOPIC);
            infoTopic.setKeyword(newsType);
            screen.getCommandController().addNewsData(infoTopic, screen);
            // System.out.println("sub news:" + newsType);
            requestNewsDataDone = true;
        }
    }

    public void unRequestNewsData() {
        if (requestNewsDataDone) {
            // infoTopic = new NewsFilterInfo();
            // infoTopic.setTarget(NewsStorage.TARGET_TOPIC);
            // infoTopic.setKeyword(newsType);
            screen.getCommandController().removeNewsData(infoTopic, screen);
            requestNewsDataDone = false;
            // System.out.println("unsub news:" + newsType);
            newsInfo = null;
        }
    }

    String[] newsCategorys = null;
    String newsTopic = null;

    
    public void checkNewsDeleting(NewsInfoList list) {
    	int size  =list.size();
    	
    	for(int i=0; i < size ; i++ ) {
    		NewsInfo info = list.get(i);
    		if(info!= null &&( info.isRestricted() || info.getNewsState() == NewsStorage.NEWS_STATE_REMOVE)) {
    			if(newsInfo != null ) {
    				if(info.getNewsID() != null &&  newsInfo.getNewsID() != null && info.getNewsID().equals(newsInfo.getNewsID()) ) {
    					newsInfo = null;
    			        SwingUtilities.invokeLater(new Runnable() {
    			            public void run() {
    	    			        ((NewsBarScreen) screen).refreshNews(null);
    	    		        	((NewsBarScreen) screen).setActive(false);
    	    		        	((NewsBarScreen) screen).setActive(true);

    			            }});
    				}
    				
    				list.remove(i);
    				size--;
    				i--;
    			}
    		}
    	}
    }
    

    public void update(DataStruct dataStruct) {
        if (dataStruct == null)
            return;
        
        NewsInfoList list = (NewsInfoList) dataStruct;
        // System.err.println("Step A01 newsInfo=" + newsInfo);
        
        checkNewsDeleting(list);
        
        // System.err.println("Step A02 newsInfo=" + newsInfo);
        
        update(list);
        
        // System.err.println("Step A03 newsInfo=" + newsInfo);
        
    }    
    
    
    public void update(NewsInfoList list) {

        if (!IQClient.isHsbcNewsFilter) {

            if (list.size() > 0) {
                NewsInfo info = list.get(0);
                // System.out.println("type:" + info.getNewsType());
                String updateType;
                if (newsType.equals(NewsStorage.EN_ETNET_NEWS)) {
                    updateType = "ETE";
                } else {
                    updateType = "ETN";
                }
                // if (updateType.equals(info.getNewsType()) && info.getNewsState() == NewsStorage.NEWS_STATE_ADD) {
                if (updateType.equals(info.getNewsType())) {
                    if (newsInfo != null) {
                        String oldTime = newsInfo.getNewsDateTime();
                        if (oldTime != null && info.getNewsDateTime() != null &&  oldTime.compareTo(info.getNewsDateTime()) <= 0) {
                            newsInfo = info;
                            // System.out.println("oldTime:" + oldTime);
                            // System.out.println("newTime:" + info.getNewsDateTime());
                        } else if (oldTime == null) {
                            newsInfo = info;
                        } else {
                            // System.out.println("early news");
                            // System.out.println("oldTime:" + oldTime);
                            // System.out.println("newTime:" + info.getNewsDateTime());
                            return;
                        }
                    } else {
                        newsInfo = info;
                    }
                    ((NewsBarScreen) screen).refreshNews(info);
                } else if ("ETR".equals(info.getNewsType())) {
                    // System.out.println("update rumour");
                    // System.out.println("rumour Time:" + info.getNewsDateTime());
                    if (rumourInfo != null) {
                        String oldTime = rumourInfo.getNewsDateTime();
                        if (oldTime != null && info.getNewsDateTime() != null && oldTime.compareTo(info.getNewsDateTime()) <= 0) {
                            rumourInfo = info;
                        } else if (oldTime == null) {
                            rumourInfo = info;
                            // System.out.println("rumour update");
                            // System.out.println("rumour Time:" + info.getNewsDateTime());
                        } else {
                            // System.out.println("early rumour");
                            // System.out.println("oldTime:" + oldTime);
                            // System.out.println("newTime:" + info.getNewsDateTime());
                            return;
                        }
                    } else {
                        rumourInfo = info;
                        // System.out.println("rumour update");
                        // System.out.println("rumour Time:" + info.getNewsDateTime());
                    }
                    ((NewsBarScreen) screen).getRumourPanel().refreshRumour(info);
                }
            }
        } else { // filter News for HSBC's two News Panels
            // System.out.println("================== All News Type:================");
            // System.out.println("NewsInfoList.size()=" + list.size());
            String updateType;
            if (newsType.equals(NewsStorage.EN_ETNET_NEWS)) {
                updateType = "ETE";
                // NewsBarScreen.NEWS_HSBC_FILTER={L4}|{L8}|{L14}|{L19} //for English News
                newsFilterItems = newsFilterItems_ENG;
                rumourFilterItems = rumourFilterItems_ENG;
            } else {
                updateType = "ETN";
                // NewsBarScreen.NEWS_HSBC_FILTER=�Ї�Ҫ?|�������|���Ȼ���|����r�u|�۽������|{L4}|{L8}|{L14}|{L19} //for
                newsFilterItems = newsFilterItems_TC;
                rumourFilterItems = rumourFilterItems_TC;
            }
            // for (int k = 0; k < newsFilterItems.length; k++) {
            // System.err.println("*********newsFilterItems["+k+"]:" + newsFilterItems[k]);
            // }
            // for (int k = 0; k < rumourFilterItems.length; k++) {
            // System.err.println("*********rumourFilterItems["+k+"]:" + rumourFilterItems[k]);
            // }

            isHSBCNewsFound = false;
            isHSBCRumourFound = false;

            for (int i = 0; i < list.size(); i++) {
                NewsInfo info = list.get(i);
                newsCategorys = info.getNewsCategorys();
                newsTopic = info.getNewsTopic();

                // if (updateType.equals(info.getNewsType())) {
                if (!(newsTopic == null && newsCategorys == null) && updateType.equals(info.getNewsType())) {

                    if (!isUserSwapNewsLang && newsInfo != null) {
                        String oldTime = newsInfo.getNewsDateTime();
                        if (oldTime != null && oldTime.compareTo(info.getNewsDateTime()) <= 0) {

                            for (int k = 0; k < newsFilterItems.length; k++) {

                                if (newsFilterItems[k].indexOf("{") != -1 && newsFilterItems[k].indexOf("}") != -1) {
                                    // To Do Category filter
                                    newsFilter = newsFilterItems[k].substring(1, newsFilterItems[k].length() - 1);

                                    if (newsCategorys != null && Arrays.asList(newsCategorys).contains(newsFilter)) {

                                        newsInfo = info;
                                        // System.out.println("==================");
                                        // System.out.println("Up News Type:" + info.getNewsType());
                                        // System.out.println("Up News Topic:" + newsTopic);
                                        // System.out.println("Up newsBelong:" + info.getNewsBelong().toString());
                                        // System.out.println("Up News Categorys contains "+newsFilterItems[k]);
                                        // for (int c = 0; c < newsCategorys.length; c++) {
                                        // System.out.println("Up News Category items:" + newsCategorys[c]);
                                        // }

                                        ((NewsBarScreen) screen).refreshNews(info);
                                        isUserSwapNewsLang = false;
                                        isHSBCNewsFound = true;
                                        break;
                                    }
                                } else {
                                    // To Do Topic filter
                                    if (newsTopic != null && newsTopic.equalsIgnoreCase(newsFilterItems[k])) {
                                        newsInfo = info;
                                        // System.out.println("==================");
                                        // System.out.println("Up News Type:" + info.getNewsType());
                                        // System.out.println("Up News Topic:" + newsTopic);
                                        // System.out.println("Up newsBelong:" + info.getNewsBelong().toString());
                                        //
                                        // if (newsCategorys!=null)
                                        // for (int c = 0; c < newsCategorys.length; c++) {
                                        // System.out.println("Up News Category items:" + newsCategorys[c]);
                                        // }

                                        ((NewsBarScreen) screen).refreshNews(info);
                                        isUserSwapNewsLang = false;
                                        isHSBCNewsFound = true;
                                        break;
                                    }
                                }
                            }
                        } else if (oldTime == null) {
                            newsInfo = info;
                        }
                    } else {
                        // (!isUserSwapNewsLang && newsInfo == null) case:
                        for (int k = 0; k < newsFilterItems.length; k++) {
                            if (newsFilterItems[k].indexOf("{") != -1 && newsFilterItems[k].indexOf("}") != -1) {
                                // To Do Category filter
                                newsFilter = newsFilterItems[k].substring(1, newsFilterItems[k].length() - 1);

                                if (newsCategorys != null && Arrays.asList(newsCategorys).contains(newsFilter)) {
                                    newsInfo = info;
                                    // System.out.println("==================");
                                    // System.out.println("Up News Type 0:" + info.getNewsType());
                                    // System.out.println("Up News Topic 0:" + newsTopic);
                                    // System.out.println("Up newsBelong 0:" + info.getNewsBelong().toString());
                                    // System.out.println("Up News NewsCategorys contains "+newsFilterItems[k]);
                                    // for (int c = 0; c < newsCategorys.length; c++) {
                                    // System.out.println("Up News Category items:" + newsCategorys[c]);
                                    // }

                                    ((NewsBarScreen) screen).refreshNews(info);
                                    isUserSwapNewsLang = false;
                                    isHSBCNewsFound = true;
                                    break;
                                }
                            } else {
                                // To Do Topic filter
                                if (newsTopic != null && newsTopic.equalsIgnoreCase(newsFilterItems[k])) {
                                    newsInfo = info;
                                    // System.out.println("==================");
                                    // System.out.println("Up News Type 0:" + info.getNewsType());
                                    // System.out.println("Up News Topic 0:" + newsTopic);
                                    // System.out.println("Up newsBelong 0:" + info.getNewsBelong().toString());
                                    // if (newsCategorys!=null)
                                    // for (int c = 0; c < newsCategorys.length; c++) {
                                    // System.out.println("Up News Category items:" + newsCategorys[c]);
                                    // }

                                    ((NewsBarScreen) screen).refreshNews(info);
                                    isUserSwapNewsLang = false;
                                    isHSBCNewsFound = true;
                                    break;
                                }
                            }
                        }
                    }

                    // 2nd Row Rumour Panel
                    // if (newsCategorys != null
                    // && (Arrays.asList(newsCategorys).contains("L1")
                    // || Arrays.asList(newsCategorys).contains("L9")
                    // || Arrays.asList(newsCategorys).contains("L11")
                    // || Arrays.asList(newsCategorys).contains("L12")
                    // || Arrays.asList(newsCategorys).contains("L13")
                    // || Arrays.asList(newsCategorys).contains("L17"))) {
                    // System.out.println("==================");
                    // System.out.println("News Type:" + info.getNewsType());
                    // System.out.println("News Topic:" + info.getNewsTopic());
                    // System.out.println("NewsBelong:" + info.getNewsBelong().toString());
                    // System.out.println("News Category:" + newsCategorys);
                    // System.out.println("News HeadLine:" + info.getNewsHeadLine());
                    // System.out.println("NewsItem(" + i + ")'s DateTime()=" + info.getNewsDateTime());
                    // if (newsCategorys != null)
                    // for (int k = 0; k < newsCategorys.length; k++) {
                    // System.out.println("*** News Category items:" + newsCategorys[k]);
                    // }
                    // }

                    if (!isUserSwapRumourLang && rumourInfo != null) {
                        String oldTime = rumourInfo.getNewsDateTime();
                        if (oldTime != null && oldTime.compareTo(info.getNewsDateTime()) <= 0) {

                            for (int k = 0; k < rumourFilterItems.length; k++) {
                                if (rumourFilterItems[k].indexOf("{") != -1 && rumourFilterItems[k].indexOf("}") != -1) {
                                    // To Do Category filter
                                    rumourFilter = rumourFilterItems[k].substring(1, rumourFilterItems[k].length() - 1);

                                    if (newsCategorys != null
                                            && Arrays.asList(info.getNewsCategorys()).contains(rumourFilter)) {

                                        rumourInfo = info;
                                        // System.out.println("==================");
                                        // System.err.println("Down News Category items contains " + rumourFilter);
                                        // System.out.println("Down News Type:" + info.getNewsType());
                                        // System.out.println("Down News Topic:" + newsTopic);
                                        // System.out.println("Down News Headline=" + info.getNewsHeadLine());
                                        // System.out.println("Down News Time=" + info.getNewsDateTime());
                                        // System.out.println("Down newsBelong:" + info.getNewsBelong().toString());
                                        // for (int c = 0; c < newsCategorys.length; c++) {
                                        // System.out.println("Down News Category items:" + newsCategorys[c]);
                                        // }

                                        ((NewsBarScreen) screen).getRumourPanel().refreshRumour(info);
                                        isUserSwapRumourLang = false;
                                        isHSBCRumourFound = true;
                                        break;
                                    }
                                } else {
                                    // To Do Topic filter
                                    if (newsTopic != null && newsTopic.equalsIgnoreCase(rumourFilterItems[k])) {
                                        rumourInfo = info;
                                        // System.out.println("==================");
                                        // System.out.println("Down News Type:" + info.getNewsType());
                                        // System.out.println("Down News Topic:" + newsTopic);
                                        // System.out.println("Down newsBelong:" + info.getNewsBelong().toString());
                                        // if (newsCategorys!=null)
                                        // for (int c = 0; c < newsCategorys.length; c++) {
                                        // System.out.println("Down News Category items:" + newsCategorys[c]);
                                        // }

                                        ((NewsBarScreen) screen).getRumourPanel().refreshRumour(info);
                                        isUserSwapRumourLang = false;
                                        isHSBCRumourFound = true;
                                        break;
                                    }
                                }
                            }
                        } else if (oldTime == null) {
                            rumourInfo = info;
                        }
                    } else {
                        // (!isUserSwapRumourLang && rumourInfo == null) case:
                        for (int k = 0; k < rumourFilterItems.length; k++) {
                            if (rumourFilterItems[k].indexOf("{") != -1 && rumourFilterItems[k].indexOf("}") != -1) {
                                // To Do Category filter
                                rumourFilter = rumourFilterItems[k].substring(1, rumourFilterItems[k].length() - 1);

                                if (newsCategorys != null && Arrays.asList(newsCategorys).contains(rumourFilter)) {

                                    rumourInfo = info;
                                    // System.out.println("==================");
                                    // System.out.println("Down News Categorys items contains "+rumourFilter);
                                    // System.out.println("Down News Type 0:" + info.getNewsType());
                                    // System.out.println("Down News Topic 0:" + newsTopic);
                                    // System.out.println("It's News Headline="+info.getNewsHeadLine());
                                    // System.out.println("It's News Time="+info.getNewsDateTime());
                                    // System.out.println("Down newsBelong 0:" + info.getNewsBelong().toString());
                                    // for (int c = 0; c < newsCategorys.length; c++) {
                                    // System.out.println("Down News Category items:" + newsCategorys[c]);
                                    // }

                                    ((NewsBarScreen) screen).getRumourPanel().refreshRumour(info);
                                    isUserSwapRumourLang = false;
                                    isHSBCRumourFound = true;
                                    break;
                                }
                            } else {
                                // To Do Topic filter
                                if (newsTopic != null && newsTopic.equalsIgnoreCase(rumourFilterItems[k])) {
                                    rumourInfo = info;
                                    // System.out.println("==================");
                                    // System.out.println("Down News Type 0:" + info.getNewsType());
                                    // System.out.println("Down News Topic 0:" + newsTopic);
                                    // System.out.println("Down newsBelong 0:" + info.getNewsBelong().toString());
                                    // if (newsCategorys!=null)
                                    // for (int c = 0; c < newsCategorys.length; c++) {
                                    // System.out.println("Down News Category items:" + newsCategorys[c]);
                                    // }

                                    ((NewsBarScreen) screen).getRumourPanel().refreshRumour(info);
                                    isUserSwapRumourLang = false;
                                    isHSBCRumourFound = true;
                                    break;
                                }
                            }
                        }
                    }
                } else {
                    // Case: (newsTopic==null && newsCategorys==null) || !updateType.equals(info.getNewsType()))
                    // System.out.println("==========");
                    // System.out.println("NewsInfoList.size()="+list.size());
                    // System.out.println("NewsInfoItem["+i+"] newsTopic = " + newsTopic);
                    // System.out.println("NewsInfoItem["+i+"] newsCategorys = "+ newsCategorys);
                    // System.out.println("NewsInfoItem["+i+"] info.getNewsType() = "+ info.getNewsType());
                }

                if (isHSBCNewsFound && isHSBCRumourFound) {
                    break;
                }

            }
            // System.out.println("================== End of All News ================");

            if (isUserSwapNewsLang) {
                newsInfo = null;
                ((NewsBarScreen) screen).refreshNews(null);
            }
            if (isUserSwapRumourLang) {
                rumourInfo = null;
                ((NewsBarScreen) screen).getRumourPanel().refreshRumour(null);
            }

        }
    }

    public Screen getScreen() {
        return screen;
    }

    public void setScreen(Screen screen) {
        this.screen = screen;
    }

    public String getNewsType() {
        return newsType;
    }

    public void setNewsType(String newsType) {
        this.newsType = newsType;
    }

    public NewsInfo getNewsInfo() {
        return newsInfo;
    }

    public void setNewsInfo(NewsInfo newsInfo) {
        this.newsInfo = newsInfo;
    }

    public NewsInfo getRumourInfo() {
        return rumourInfo;
    }

    public void setRumourInfo(NewsInfo rumourInfo) {
        this.rumourInfo = rumourInfo;
    }

    public boolean isUserSwapNewsLang() {
        return isUserSwapNewsLang;
    }

    public void setUserSwapNewsLang(boolean isUserSwapNewsLang) {
        this.isUserSwapNewsLang = isUserSwapNewsLang;
    }

    public boolean isUserSwapRumourLang() {
        return isUserSwapRumourLang;
    }

    public void setUserSwapRumourLang(boolean isUserSwapRumourLang) {
        this.isUserSwapRumourLang = isUserSwapRumourLang;
    }
}