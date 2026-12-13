package com.etnet.newsscreen.mutinews;

import java.util.List;

import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import com.etnet.storage.struct.newsstruct.NewsInfo;

/**
 * @classname : MutiTableModel.java
 * @author : chris
 * @version :
 * @data : 2010-12-21
 */
public abstract class MutiTableModel extends DefaultTableModel {
    protected List<NewsInfo> infoList;
    protected NewsInfo m_currentNewsInfo;
    protected MutiNewsScreen parent;

    public MutiTableModel(MutiNewsScreen parent) {
        this.parent = parent;
    }

    public abstract Object getValueAt(int row, int column);

    public int getRowCount() {
        if (infoList == null || infoList.size() <= 0) {
            return 0;
        } else {
            return infoList.size();
        }
    }

    public abstract int getColumnCount();

    public String gethhmm(String time) {
        String hhmm = "";
        if (time.length() != 12)
            return "";
        String hh = time.substring(8, 10);
        String mm = time.substring(10, 12);
        hhmm = hh + ":" + mm;
        return hhmm;
    }

    public String getddmm(String time) {
        String ddmm = "";
        if (time.length() != 12)
            return "";
        String mm = time.substring(4, 6);
        String dd = time.substring(6, 8);
        ddmm = dd + "/" + mm;
        return ddmm;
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

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }

    public void setParent(MutiNewsScreen parent) {
        this.parent = parent;
    }

    void userChangedHeadlineSelection(final int newRow, final int column, final boolean isDouble) {

        Runnable runnable = new Runnable() {
            public void run() {
                if (newRow > -1 && newRow < infoList.size()) {
                    m_currentNewsInfo = (NewsInfo) infoList.get(newRow);
                    String newsID = m_currentNewsInfo.getNewsID();
                    parent.headLineClicked(column, m_currentNewsInfo, isDouble);
                    parent.repaint();
                }
            }
        };

        SwingUtilities.invokeLater(runnable);
        // t.start();

    }
    
//    void reSelectionRefresh() {
//
//        Runnable runnable = new Runnable() {
//            public void run() {
//                String newsID = m_currentNewsInfo.getNewsID();
//                parent.headLineClicked(0, m_currentNewsInfo, false);
//                parent.repaint();
//            }
//        };
//
//        SwingUtilities.invokeLater(runnable);
//        // t.start();
//
//    }
}
