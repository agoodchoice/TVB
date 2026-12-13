package com.etnet.newsscreen;

import java.awt.Color;
import java.awt.Dimension;

import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.ScrollPaneConstants;

import com.etnet.client.IQController;
import com.etnet.ui.ResManager;

/**
 * @classname : CenterNewsPane.java
 * @author : chris
 * @version :
 * @data : 2010-5-20
 */
public class CenterNewsPane extends JSplitPane {

    NewsScreen parent;
    JScrollPane hlJsp = new JScrollPane();
    CenterHLPanel hlPanel;
    CenterContentPanel contentPanel;
    double autoResizeRatio = IQController.monitorRatio;

    public CenterNewsPane(NewsScreen parent) {
        this.parent = parent;
        init();
    }

    public void init() {
        initUI();
        setColor();
        setFont();
        setColor();
    }

    public void initUI() {
        hlPanel = new CenterHLPanel(parent);
        
        contentPanel = new CenterContentPanel(parent);
        this.setOneTouchExpandable(true);
        this.setDividerSize(10);
        hlJsp.setPreferredSize(new Dimension((int)(666*autoResizeRatio), (int)(130*autoResizeRatio)));
        hlJsp.setSize(new Dimension((int)(666*autoResizeRatio), (int)(130*autoResizeRatio)));
        hlJsp.setMinimumSize(new Dimension(0, 0));
        hlJsp.getViewport().add(hlPanel, null);
        hlJsp.getVerticalScrollBar().setValue(0);
        // hlJsp.getViewport().setLayout(new BorderLayout());
        // hlJsp.getViewport().add(hlPanel, BorderLayout.CENTER);
        //hlJsp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        hlJsp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        contentPanel.setMinimumSize(new Dimension(0, 0));
        // contentPanel.setPreferredSize(new Dimension(666, 330));
        this.setOrientation(JSplitPane.VERTICAL_SPLIT);
        this.setTopComponent(hlJsp);
        this.setBottomComponent(contentPanel);
        this.setDividerLocation(124);
    }

    public void setTableModel(HLTableModel tableModel, int state) {
        hlPanel.setTableModel(tableModel, state);
    }

    public void setContent(ContentInfo info) {
        contentPanel.setContent(info);
    }

    Color bgColor;

    public void setColor() {
        bgColor = ResManager.getColor("TreeBGColor");
        this.setBackground(bgColor);
        hlJsp.setBackground(bgColor);
        hlJsp.getViewport().setBackground(bgColor);
        hlPanel.setColor();
        contentPanel.setColor();
    }

    public void setFont() {
        hlPanel.setFont();
        contentPanel.setFont();
    }

    public void setText() {

    }
    
//    private CenterHLPanel getHlPanel() {
//        return hlPanel;
//    }
    
    public JScrollPane getHlJsp() {
        return hlJsp;
    }
}
