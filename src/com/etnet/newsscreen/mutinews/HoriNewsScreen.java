package com.etnet.newsscreen.mutinews;

import info.clearthought.layout.TableLayout;

import java.util.ArrayList;
import java.util.List;

import javax.swing.SwingConstants;

import com.etnet.newsscreen.ContentInfo;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.MutiQuoteScreen;

/**
 * @classname : HoriNewsScreen.java
 * @author : chris
 * @version :
 * @data : 2010-12-20
 */
public class HoriNewsScreen extends MutiNewsScreen {
    private HoriCenterPane centerPane;

    public HoriNewsScreen(IQViewPortControlBar controlBar, int position, int viewType, boolean enableLock) {
        super(controlBar, position, viewType);
        headPanel = new MutiHeadPanel(this, controlBar, enableLock, posViewTarget);
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    protected void initTableModel() {
        tableModel = new HoriTableModel(this);
        tableModel.setList(listForScreen);
    }

    protected void createGUI() {
        centerPane = new HoriCenterPane(this);
        final double BW = MutiQuoteScreen.getViewPortSize(IQViewPort.HORIZONTAL_VIEW_PORT).getWidth();
        final double BH = MutiQuoteScreen.getViewPortSize(IQViewPort.HORIZONTAL_VIEW_PORT).getHeight();

        double[][] size = { { TableLayout.FILL }, { 40 / BH, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(headPanel, "0, 0");
        this.add(centerPane, "0, 1");
    }

    public void headLineClicked(int column, NewsInfo info, boolean isDouble) {
        String newsID = info.getNewsID();
        // if (column == 1) {
        // info.changeMyNews();
        // if (info.isMyNews()) {
        // addMyNews(newsID);
        // } else {
        // removeMyNews(newsID);
        // }
        // }
        sendGetContent(info);
    }

    @Override
    public void destroy() {
        headPanel.setParent(null);
        this.centerPane.setParent(null);
        this.tableModel.setParent(null);
        centerPane.removeAll();
        this.headPanel.removeAll();
        centerPane = null;
        this.headPanel = null;
        this.removeAll();
    }

    private void sendGetContent(NewsInfo info) {
        long t4 = System.currentTimeMillis();
        String newsID;
        String headLine;
        String newsTime;
        String content;
        if (info == null) {
            newsID = "";
            headLine = "";
            newsTime = "";
            content = "";
        } else {
            newsID = info.getNewsID();
            headLine = info.getNewsHeadLine();
            newsTime = info.getNewsDateTime();

            content = commandController.sendGetNewsContent(newsID, this);
        }
        if (content == null) {
            return;
        }
        ContentInfo infoC = new ContentInfo();
        List<String> list = new ArrayList<String>();
        int row;

        row = content.split("\r").length;

        infoC.setContent(content);
        infoC.setHeadLine(headLine);
        infoC.setTime(newsTime);
        infoC.setRow(row);

        centerPane.contentPanel.setContent(infoC);

        // currContentInfo = infoC;
    }

    @Override
    protected void setTableSelected() {
        centerPane.hlPanel.setRowSelectionInterval(0, 0);
    }

    public void setZoomFont() {
        centerPane.setZoomFont();
    }

    protected void clearNewsData() {
        listForScreen.clear();
        centerPane.hlPanel.repaint();
        centerPane.contentPanel.setContent(null);
    }

    public void setFocus() {
        headPanel.setFocus();
    }

    protected void scrollHlPanel(int position) {
        centerPane.hlJsp.scroll(SwingConstants.VERTICAL, position);
    }

}
