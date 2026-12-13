package com.etnet.newsscreen;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import com.etnet.client.IQController;

/**
 * @classname : CenterSearchPanel.java
 * @author : chris
 * @version :
 * @data : 2010-5-19
 */
public class CenterSearchPanel extends JPanel {

    NewsScreen parent;
    SearchBarPanel searchBarPanel;
    CenterNewsPane centerNewsPane;
    double autoResizeRatio = IQController.monitorRatio;

    public CenterSearchPanel(NewsScreen parent) {
        this.parent = parent;
        init();
    }

    public void init() {
        initUI();
    }

    public void initUI() {
        this.setLayout(new BorderLayout());
        this.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.BLACK));
        searchBarPanel = new SearchBarPanel(parent);
        centerNewsPane = new CenterNewsPane(parent);
        // centerNewsPane.setPreferredSize(preferredSize);
        searchBarPanel.setPreferredSize(new Dimension((int)(830*autoResizeRatio), (int)(100*autoResizeRatio)));
        this.add(searchBarPanel, BorderLayout.NORTH);
        this.add(centerNewsPane, BorderLayout.CENTER);
    }

    public void setColor() {
        searchBarPanel.setColor();
        centerNewsPane.setColor();
    }

    public void setFont() {
        searchBarPanel.setFont();
        centerNewsPane.setFont();
    }

    public void setText() {
        searchBarPanel.setText();
        centerNewsPane.setText();
    }
}
