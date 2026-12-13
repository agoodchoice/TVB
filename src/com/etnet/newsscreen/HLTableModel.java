package com.etnet.newsscreen;

import java.awt.Image;
import java.util.List;

import javax.swing.ImageIcon;
import javax.swing.table.AbstractTableModel;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.ui.ResManager;

/**
 * @classname : HLTableModel.java
 * @author : chris
 * @version :
 * @data : 2010-6-4
 */
class HLTableModel extends AbstractTableModel {
    NewsScreen parent;

    // Icon contentReadyIc = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/contentready.gif"));
    // Icon mynewsOnIc = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/folder_on.gif"));
    // Icon mynewsOffIc = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/folder_off.gif"));
    // Icon alertOnIc = new ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/alerton.gif"));
    // Icon alertOffIc = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/alertoff.gif"));
    ImageIcon contentReadyIc = ResManager.getIcon(StaticConst.ICON_CONTENT_READY);
    ImageIcon mynewsOnIc = ResManager.getIcon(StaticConst.ICON_FOLDER_ON);
    
    ImageIcon mynewsOffIc = ResManager.getIcon(StaticConst.ICON_FOLDER_OFF);
    ImageIcon alertOnIc = ResManager.getIcon(StaticConst.ICON_ALTER_ON);
    ImageIcon alertOffIc = ResManager.getIcon(StaticConst.ICON_ALTER_OFF);
    ImageIcon imageOnIc = new ImageIcon();
    ImageIcon imageOffIc = new ImageIcon();
    
    
 

    private List<NewsInfo> infoList;
    private NewsInfo m_currentNewsInfo;
    double autoResizeRatio = IQController.monitorRatio;

    public HLTableModel(NewsScreen parent) {
        this.parent = parent;
    }

    /**
     * is be called by event thread
     */
    public Object getValueAt(int row, int column) {

        // synchronized (lock) {
        if (infoList == null || row < 0 || row >= infoList.size()) {
            return "";
        }
        if (infoList.get(row) instanceof NewsInfo) {
            return formatNewsDataAtColumn((NewsInfo) infoList.get(row), row, column);
        } else {
            return "";
        }
        // }
    }

    private Object formatNewsDataAtColumn(NewsInfo news, int row, int columnIndex) {
        Object result = null;
        boolean contentReady = news.getIsContentReady();
        switch (columnIndex) {
        case 0:
            if (parent.isEditorChoice())
                result = contentReady + "--- " + String.valueOf(row + 1);
            break;
        case 1:
            if (parent.state_I == NewsScreen.STATE_NEWS_SEARCH) {
                result = contentReady + "---" + getddmmyy(news.getNewsDateTime());
            } else if (parent.state_I == NewsScreen.STATE_EVENT_NEWS) {
                boolean isReaded = news.isReaded();
                if (isReaded) {
                    result = alertOffIc;
                } else {
                    result = alertOnIc;
                }
            } else {
                boolean isMyNews = news.isMyNews();
                if (isMyNews) {
                	imageOnIc.setImage(mynewsOnIc.getImage()
                            .getScaledInstance(Math.max((int) (mynewsOnIc.getIconWidth() * autoResizeRatio), 1),
                                               Math.max((int) (mynewsOnIc.getIconHeight() * autoResizeRatio), 1),
                                               Image.SCALE_DEFAULT));
                	
                    result = imageOnIc;
                } else {
                	imageOffIc.setImage(mynewsOffIc.getImage()
                            .getScaledInstance(Math.max((int) (mynewsOffIc.getIconWidth() * autoResizeRatio), 1),
                                               Math.max((int) (mynewsOffIc.getIconHeight() * autoResizeRatio), 1),
                                               Image.SCALE_DEFAULT));
                	
                    result = imageOffIc;
                    
                }
            }
            break;

        case 2:
            if (parent.state_I == NewsScreen.STATE_NEWS_SEARCH) {
                String hhmm = news.getNewsDateTime();
                result = contentReady + "---" + gethhmm(hhmm);
            } else {
                String hhmm = news.getNewsDateTime();
                result = contentReady + "---" + getddmmyy(hhmm);
            }
            break;

        case 3:
            if (parent.state_I == NewsScreen.STATE_NEWS_SEARCH) {
                result = contentReady + "---" + news.getNewsHeadLine();
            } else {
                String time = news.getNewsDateTime();
                String hhmm = "";
                if (time != null && time.trim() != "")
                    hhmm = gethhmm(time);
                result = contentReady + "---" + hhmm;
            }

            break;

        case 4:
            if (parent.state_I != NewsScreen.STATE_NEWS_SEARCH) {
                result = contentReady + "---" + news.getNewsHeadLine();
            }
            break;

        default:
            result = null;
            break;
        }

        return result;
    }

    void userChangedHeadlineSelection(int newRow, int column, boolean isDouble) {
        if (newRow > -1 && newRow < infoList.size()) {
            m_currentNewsInfo = (NewsInfo) infoList.get(newRow);
            String newsID = m_currentNewsInfo.getNewsID();
            switch (parent.getState()) {
            case NewsScreen.STATE_NEWS_SEARCH:
                break;
            case NewsScreen.STATE_EVENT_NEWS:
                m_currentNewsInfo.setReaded(true);
                break;

            default:
                if (column == 1) {
                    m_currentNewsInfo.changeMyNews();
                    if (m_currentNewsInfo.isMyNews()) {
                        parent.addMyNews(newsID);
                    } else {
                        parent.removeMyNews(newsID);
                    }
                } else {
                    // parent.headLineClicked(m_currentNewsInfo);
                }
                break;
            }
            parent.headLineClicked(m_currentNewsInfo);
            parent.repaint();
        }
    }

    public String getEngColumnName(int col) {
        String headerName = "";

        switch (col) {
        case 0:
            headerName = "Date";
            break;

        case 1:
            headerName = "Time";
            break;

        case 2:
            headerName = "Headlines";
            break;

        default:
            headerName = "";
            break;
        }

        return headerName;
    }

    public String getB5ColumnName(int col) {
        String headerName = "";

        switch (col) {
        case 0:
            headerName = "\u65e5\u671f";
            break;

        case 1:
            headerName = "\u6642\u9593";
            break;

        case 2:
            headerName = "\u6a19\u984c";
            break;

        default:
            headerName = "";
            break;
        }

        return headerName;
    }

    public String getGBColumnName(int col) {
        String headerName = "";

        switch (col) {
        case 0:
            headerName = "\u65e5\u671f";
            break;

        case 1:
            headerName = "\u65f6\u95f4";
            break;

        case 2:
            headerName = "\u6807\u9898";
            break;

        default:
            headerName = "";
            break;
        }

        return headerName;
    }

    public int getRowCount() {
        if (infoList == null || infoList.size() <= 0) {
            return 0;
        } else {
            return infoList.size();
        }
    }

    public int getColumnCount() {
        if (parent.state_I == NewsScreen.STATE_NEWS_SEARCH)
            return 4;
        else
            return 5;
    }

    public String gethhmm(String time) {
        String hhmm = "";
        if (time.length() != 12)
            return "";
        String hh = time.substring(8, 10);
        String mm = time.substring(10, 12);
        hhmm = hh + ":" + mm;
        return hhmm;
    }

    public String getddmmyy(String time) {
        String ddmmyy = "";
        if (time.length() != 12)
            return "";
        String yy = time.substring(0, 4);
        String mm = time.substring(4, 6);
        String dd = time.substring(6, 8);
        ddmmyy = dd + "/" + mm + "/" + yy;
        return ddmmyy;
    }

    public void setList(List<NewsInfo> infoList) {
        this.infoList = infoList;
    }

    public NewsInfo getMCurrentInfo() {
        return this.m_currentNewsInfo;
    }

    public NewsInfo getSelectedInfo(int row) {
        if (row == -1 || infoList == null || row >= infoList.size()) {
            return null;
        } else
            return infoList.get(row);
    }

}
