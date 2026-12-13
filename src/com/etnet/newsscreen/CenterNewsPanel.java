package com.etnet.newsscreen;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.JPanel;

import com.etnet.client.IQController;
import com.sun.media.sound.AutoConnectSequencer;

/**
 * @classname : CenterNewPanel.java
 * @author : chris
 * @version :
 * @data : 2010-5-19
 */
public class CenterNewsPanel extends JPanel {

    NewsScreen parent;
    CenterFilterPanel filterPanel;
    CenterNewsPane centerNewsPane;
    double autoResizeRatio = IQController.monitorRatio;

    public CenterNewsPanel(NewsScreen parent) {
        this.parent = parent;
        init();
    }

    public void init() {
        initUI();
    }

    public void initUI() {
        this.setLayout(new BorderLayout());
        filterPanel = new CenterFilterPanel(parent);
        centerNewsPane = new CenterNewsPane(parent);
        this.add(filterPanel, BorderLayout.NORTH);
        this.add(centerNewsPane, BorderLayout.CENTER);
        filterPanel.setPreferredSize(new Dimension((int)(666*autoResizeRatio), (int)(30*autoResizeRatio)));
    }

    public void changeState(int i) {
        filterPanel.changeState(i);
    }

    public void setTableModel(HLTableModel tabelModel, int state) {
        centerNewsPane.setTableModel(tabelModel, state);
    }

    public void setContent(ContentInfo info) {
        centerNewsPane.setContent(info);
    }

    public void setColor() {
        filterPanel.setColor();
        centerNewsPane.setColor();
    }

    public void setFont() {
        filterPanel.setFont();
        centerNewsPane.setFont();
    }

    public void setText() {
        filterPanel.setText();
        centerNewsPane.setText();
    }
}
