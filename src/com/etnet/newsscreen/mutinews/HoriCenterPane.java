package com.etnet.newsscreen.mutinews;

import java.awt.Color;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.JSplitPane;

import com.etnet.newsscreen.NewsScrollPane;

/**
 * @classname : HoriCenterPane.java
 * @author : chris
 * @version :
 * @data : 2010-12-20
 */
public class HoriCenterPane extends JSplitPane {
    private HoriNewsScreen parent;
    NewsScrollPane hlJsp = new NewsScrollPane();
    HoriHlPanel hlPanel;
    HoriContentPanel contentPanel;

    public HoriCenterPane(HoriNewsScreen parent) {
        this.parent = parent;
        createGUI();
    }

    protected void createGUI() {
        hlPanel = new HoriHlPanel(parent);
        contentPanel = new HoriContentPanel(parent);
        this.setOneTouchExpandable(true);
        this.setDividerSize(10);
        hlJsp.setMinimumSize(new Dimension(0, 0));
        hlJsp.getViewport().add(hlPanel, null);
        hlJsp.getVerticalScrollBar().setValue(0);
        // hlJsp.getViewport().setLayout(new BorderLayout());
        // hlJsp.getViewport().add(hlPanel, BorderLayout.CENTER);
        // hlJsp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        contentPanel.setMinimumSize(new Dimension(0, 0));
        this.setOrientation(JSplitPane.VERTICAL_SPLIT);
        this.setTopComponent(hlJsp);
        this.setBorder(BorderFactory.createEmptyBorder());
        hlJsp.setBorder(BorderFactory.createEmptyBorder());
        this.setBottomComponent(contentPanel);
        this.setDividerLocation(124);
        setColor();
    }

    public void setText() {

    }

    public void setFont() {

    }

    public void setColor() {
        hlJsp.getViewport().setBackground(Color.WHITE);
    }

    public void setZoomFont() {
        hlPanel.setColumeWidth();
//        hlPanel.repaint();
        contentPanel.setZoomFont();
        
    }

    public void setParent(HoriNewsScreen parent) {
        this.parent = parent;
    }
    
    private HoriContentPanel getContentPanel() {
        return contentPanel;
    }

}
