package com.etnet.ui.ashare.singlequote.panel;

import info.clearthought.layout.TableLayout;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;

public class LeftPanel extends IQPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private LeftTopPanel leftTopPanel;
    private LeftBottomPanel leftBottomPanel;

    public LeftPanel(Screen screen) {
        this.screen = screen;
        createGUI();
    }

    private void createGUI() {
        leftTopPanel = new LeftTopPanel(screen, true);
        leftBottomPanel = new LeftBottomPanel(this.screen);

        final double BH = 550D;
        TableLayout tableLayout = new TableLayout(new double[][] { { TableLayout.FILL },
                { 286 / BH, 1, TableLayout.FILL } });
        this.setLayout(tableLayout);
        this.add(leftTopPanel, "0,0");
        this.add(leftBottomPanel, "0,2");
    }

    public void changeSecCode(String newCode) {
        this.leftTopPanel.regFieldsToScreen(false);
        this.leftBottomPanel.regFieldsToScreen(false);
    }

    @Override
    public void clearData() {
        leftTopPanel.clearData();
        leftBottomPanel.clearData();
    }

    public void setFont() {
        leftTopPanel.setFont();
        leftBottomPanel.setFont();
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("SingleQuoteScreen.GridLineColor"));
        leftTopPanel.setColor();
        leftBottomPanel.setColor();
    }

    public void setText() {
        leftTopPanel.setText();
        leftBottomPanel.setText();
    }
}
