package com.etnet.ui.miq.news;

import info.clearthought.layout.TableLayout;

import java.util.Map;

import javax.swing.SwingConstants;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.ui.miq.dualquote.MiqDQScreen;
import com.etnet.ui.mutiquote.temp.NewsScreenBuilder;

/**
 * @classname : QuarterNews.java
 * @author : chris
 * @version :
 * @data : 2010-12-14
 */
public class MiqQuarterNewsScreen extends MiqMutiNewsScreen {
    private MiqQuarterCenterPanel centerPanel;

    public MiqQuarterNewsScreen(MiqDQScreen parent, int position, int viewType) {
        super(parent, position, viewType);
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    protected void initTableModel() {
        tableModel = new MiqQuarterTableModel(this);
        tableModel.setList(listForScreen);
    }

    protected void createGUI() {
        headPanel = new MiqMutiHeadPanel(this, posViewTarget);
        centerPanel = new MiqQuarterCenterPanel(this);
        // final double BW = MutiQuoteScreen.getViewPortSize(IQViewPort.QUARTER_VIEW_PORT).getWidth();
        // final double BH = MutiQuoteScreen.getViewPortSize(IQViewPort.QUARTER_VIEW_PORT).getHeight();
        final double BW = 580 - 20;
        final double BH = 310 / 2;

        double[][] size = { { TableLayout.FILL }, { 20 / BH, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(headPanel, "0, 0");
        this.add(centerPanel, "0, 1");
    }

    public void setColor() {
        headPanel.setColor();
        centerPanel.setColor();
    }

    public void setFont() {
        headPanel.setFont();
        centerPanel.setFont();
    }

    public void setText() {
        headPanel.setText();
        centerPanel.setText();
    }

    public void headLineClicked(int column, NewsInfo info, boolean isDouble) {
        String newsID = info.getNewsID();
        String newsType = info.getNewsType();
        if (isDouble) {

            switch (state) {
            case NewsScreenBuilder.RELATED_NEWS:
                if (newsID != null && !newsID.equals("") && newsType != null && !newsType.equals("")) {
                    Map<Object, Object> map = IQController.getInstance().getParamMap(IQClient.NEWS_ID);
                    map.put(StaticConst.SCREENPARAM_NEWSID, newsID);
                    map.put(StaticConst.SCREENPARAM_NEWSTYPE, newsType);
                    map.put(StaticConst.SCREENPARAM_CODE, constructRelatedCode(parent.getCode(),
                                                                               getUnderlyingCode(parent.getCode())));
                    IQController.getInstance().userPressedMenuitem(IQClient.NEWS_ID, map);
                }
                break;
            case NewsScreenBuilder.CHI_NEWS:
            case NewsScreenBuilder.ENG_NEWS:
                if (info != null) {
                    // System.out.println("NewsID: " + info.getNewsID());
                    // System.out.println("NewsType: " + info.getNewsType());
                    Map map = IQController.getInstance().getParamMap(IQClient.NEWS_ID);
                    map.put(StaticConst.SCREENPARAM_NEWSID, info.getNewsID());
                    map.put(StaticConst.SCREENPARAM_NEWSTYPE, info.getNewsType());
                    IQController.getInstance().userPressedMenuitem(IQClient.NEWS_ID, map);
                }
                break;
            }
        }
    }

    @Override
    protected void setTableSelected() {
        centerPanel.hlTable.setRowSelectionInterval(0, 0);
    }

    public void setZoomFont() {
        centerPanel.setZoomFont();
    }

    protected void clearNewsData() {
        listForScreen.clear();
        centerPanel.hlTable.repaint();
    }

    public void setFocus() {
        headPanel.setFocus();
    }

    protected void scrollHlPanel(int position) {
        centerPanel.hlJsp.scroll(SwingConstants.VERTICAL, position);
    }
}
