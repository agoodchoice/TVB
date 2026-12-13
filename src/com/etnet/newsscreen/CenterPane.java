package com.etnet.newsscreen;

import java.awt.Dimension;

import javax.swing.JSplitPane;

import com.etnet.client.IQController;

/**
 * @classname : CenterPane.java
 * @author : chris
 * @version :
 * @data : 2010-5-19
 */
public class CenterPane extends JSplitPane {
    NewsScreen parent;
    CenterSubMenuPanel subMenuPanel;
    CenterNewsPanel newsPanel;
    double autoResizeRatio = IQController.monitorRatio;

    public CenterPane(NewsScreen parent) {
        this.parent = parent;
        init();
    }

    public void init() {
        initUI();
    }

    public void initUI() {
        subMenuPanel = new CenterSubMenuPanel(parent);
        newsPanel = new CenterNewsPanel(parent);
        this.setOneTouchExpandable(true);
        this.setDividerSize(10);

        this.setOrientation(JSplitPane.HORIZONTAL_SPLIT);
        subMenuPanel.setPreferredSize(new Dimension((int)(134*autoResizeRatio), (int)(515*autoResizeRatio)));
        subMenuPanel.setMinimumSize(new Dimension(0, 0));
//        newsPanel.setPreferredSize(new Dimension(640, 515));
        newsPanel.setMinimumSize(new Dimension(0, 0));
        this.setLeftComponent(subMenuPanel);
        this.setRightComponent(newsPanel);
    }

    public void changeState(int state) {
        subMenuPanel.changeState(state);
        newsPanel.changeState(state);
    }

    public void setTableModel(HLTableModel tabelModel, int state) {
        newsPanel.setTableModel(tabelModel, state);
    }

    public void setContent(ContentInfo info) {
        newsPanel.setContent(info);
    }

    public void setColor() {
        subMenuPanel.setColor();
        newsPanel.setColor();
    }

    public void setFont() {
        subMenuPanel.setFont();
        newsPanel.setFont();
    }

    public void setText() {
        subMenuPanel.setText();
        newsPanel.setText();
    }
}
