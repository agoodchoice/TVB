package com.etnet.newsscreen;

import java.awt.BorderLayout;

import javax.swing.JPanel;

/**
 * @classname : CenterPanel.java
 * @author : chris
 * @version :
 * @data : 2010-5-19
 */
public class CenterPanel extends JPanel {
    NewsScreen parent;
    private JPanel container = new JPanel();
    CenterPane centerPane;

    CenterSearchPanel searchPanel;

    CenterNewsPane myNewsPane;

    // CenterNewsPane eventPane;
    EventScreen eventScreen;

    public CenterPanel(NewsScreen parent) {
        this.parent = parent;
        init();

    }

    public void init() {
        initUI();
    }

    public void initUI() {
        this.setLayout(new BorderLayout());
        container.setLayout(new BorderLayout());
        centerPane = new CenterPane(parent);
        // centerBottomPanel.setPreferredSize(new Dimension(950, 16));
        container.add(centerPane, BorderLayout.CENTER);
        this.add(container, BorderLayout.CENTER);

        searchPanel = new CenterSearchPanel(parent);
        myNewsPane = new CenterNewsPane(parent);
        eventScreen = new EventScreen(parent);
        parent.alertScreens.add(eventScreen);

    }

    public void changeState(int state) {
        this.remove(container);
        this.remove(searchPanel);
        this.remove(myNewsPane);
        this.remove(eventScreen);
        // centerBottomPanel.displayData(false);
        // searchPanel.setVisible(false);
        // container.setVisible(false);
        switch (state) {
        case NewsScreen.STATE_NEWS_SEARCH:
            this.add(searchPanel, BorderLayout.CENTER);
            break;

        case NewsScreen.STATE_MY_NEWS:
            this.add(myNewsPane, BorderLayout.CENTER);
            parent.displayMyNews();
            break;

        case NewsScreen.STATE_EVENT_NEWS:
            this.add(eventScreen, BorderLayout.CENTER);
            break;

        case NewsScreen.STATE_ETNEWS_CHI:
        case NewsScreen.STATE_ETNEWS_ENG:
            this.add(container, BorderLayout.CENTER);
            break;

        default:
            this.add(container, BorderLayout.CENTER);
            break;
        }
        centerPane.changeState(state);
        this.validate();
        repaint();
    }

    public void setFont() {
        centerPane.setFont();
        searchPanel.setFont();
        myNewsPane.setFont();
    }

    public void setText() {
        centerPane.setText();
        searchPanel.setText();
        myNewsPane.setText();
    }

    public void setColor() {
        centerPane.setColor();
        searchPanel.setColor();
        myNewsPane.setColor();

    }

    public void setTableModel(HLTableModel tabelModel, int state) {
        centerPane.setTableModel(tabelModel, state);
    }

    public void setContent(ContentInfo info) {
        centerPane.setContent(info);
    }
}
