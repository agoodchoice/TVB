package com.etnet.ui.singlequote;

import java.awt.BorderLayout;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

public class StockSelectionTabPanel extends TabPanel {

    private static final long serialVersionUID = 1L;
    StockSelectionPanel stockSelectionPanel;

    public StockSelectionTabPanel(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        stockSelectionPanel = new StockSelectionPanel(screen);
        setLayout(new BorderLayout());
        this.add(stockSelectionPanel, BorderLayout.CENTER);
    }

    public void setFont() {
        stockSelectionPanel.setFont();
    }

    public void setText() {
        stockSelectionPanel.setText();
    }

    public void setColor() {
        stockSelectionPanel.setColor();
    }

    public StockSelectionPanel getRelatedSecPanel() {
        return stockSelectionPanel;
    }
}
