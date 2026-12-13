package com.etnet.ui.futures.futuresquotation;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.util.List;

import com.etnet.ui.MainWindow;
import com.etnet.ui.ResManager;
import com.etnet.ui.translog.Util;

public class SingleFuturesQuotationScreen extends FuturesQuotationScreen {
    private SingleFuturesTopPanel topPanel;
    private SingleFuturesQuotationPanel panelA;
    private SingleFuturesQuotationPanel panelB;

    // Edited By Kenneth, For AHFT v6.9
    boolean enableAHFT = false;
    boolean showAHFT = false;

    public boolean getEnableAHFT() {
        return this.enableAHFT;
    }

    public boolean getShowAHFT() {
        return this.showAHFT;
    }

    public void setShowAHFT(boolean showAHFT) {
        dataAccess.setShowAHFT(showAHFT);
        panelA.revalidate();
        panelA.repaint();
        panelB.revalidate();
        panelB.repaint();
        this.showAHFT = showAHFT;
    }

    // End Edited

    public SingleFuturesQuotationScreen(MainWindow mainWindow) {
        super();
        createGUI();
        setCdSearchJPanel(topPanel.cdSearchJPanel);
        this.setFont();
        this.setColor();
        this.setText();
    }

    public void setFocus() {
        super.setFocus();
        topPanel.getFocus();
    }

    public void setShowHyperLink(boolean showHyperLink) {
        topPanel.setShowHyperLink(showHyperLink);
        if (!showHyperLink) {
            dataAccess.sign = 2010;
        }
    }

    public void createGUI() {
        double height = 294;
        double[][] size = { { TableLayout.FILL }, { 38 / height, 126 / height, 4 / height, 126 / height } };
        this.setLayout(new TableLayout(size));

        topPanel = new SingleFuturesTopPanel(this, false);
        panelA = new SingleFuturesQuotationPanel(this, true, topPanel);
        panelB = new SingleFuturesQuotationPanel(this, false, topPanel);

        this.add(topPanel, "0,0");
        this.add(panelA, "0,1");
        this.add(panelB, "0,3");

        panelA.setDataAccess(dataAccess);
        panelB.setDataAccess(dataAccess);
    }

    // Bug fixing for default dual future quote's HSI displaying T+1 session's gray background color
    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                getTopPanel().dataInit();
                if (getTopPanel().isDataInitDone()) {
                    changeCode();
                }
            } else {
                getDataAccess().closeDataRequest(this);
            }
        }
    }

    public void changeCode() {
        getDataAccess().closeDataRequest(this);
        panelA.refresh();
        panelB.refresh();
        getDataAccess().setUnderlyingCode(getTopPanel().getCode());
        // Edited By Kenneth, For AHFT v6.9
        this.setShowAHFT(Util.isAHFTIndex(getTopPanel().getCode()));
        // End Edited
        List<String> monthList = Util.getFutureMonth(getTopPanel().getCode());
        getDataAccess().setMonthList(monthList);
        getDataAccess().requestData(this);
        topPanel.setSelectedItem();

        // new test
        // repaintPanel();
    }

    // new test
    // public void repaintPanel() {
    //
    // if (dataAccess != null && dataAccess.getUnderlyingInfo() != null) {
    // System.err.println("in Dual FutrQ_screen, dataAccess.getMonthCodeList().size()="+dataAccess.getMonthCodeList().size());
    // if (dataAccess.getMonthCodeList()!=null) {
    // //return 7; //curr only show 4 months for all indexes
    // //return 8; //5 month
    // //return 10; //7 month
    // if (dataAccess.getMonthCodeList().size() <= 4) {
    // panelA.getModel().setRowCount(7);
    // panelB.getModel().setRowCount(7);
    // } else if (dataAccess.getMonthCodeList().size() == 5) {
    // panelA.getModel().setRowCount(8);
    // panelB.getModel().setRowCount(8);
    // } else if (dataAccess.getMonthCodeList().size() == 6) {
    // panelA.getModel().setRowCount(9);
    // panelB.getModel().setRowCount(9);
    // } else if (dataAccess.getMonthCodeList().size() == 7) {
    // panelA.getModel().setRowCount(10);
    // panelB.getModel().setRowCount(10);
    // }
    // }
    // }
    // panelA.refresh();
    // panelB.refresh();
    //
    // //centerpJPanel.add(panelA, "0,0");
    // //centerpJPanel.add(panelB, "0,2");
    // //centerpJPanel.revalidate();
    // //centerpJPanel.repaint();
    //
    // //this.revalidate();
    // //this.repaint();
    //
    // // remark for topPanel combobox can input stock
    // // topPanel.getFocus();
    //
    // }

    public static void main(String[] args) {
        // SingleFuturesQuotationScreen screen=new SingleFuturesQuotationScreen(null);
        // Util.testPanel(screen, 890, height)
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Text");
        this.setBackground(bgColor);
        topPanel.setColor();
        panelA.setColor();
        panelB.setColor();
    }

    public void setFont() {
        topPanel.setFont();
        panelA.setFont();
        panelB.setFont();
    }

    public void setText() {
        topPanel.setText();
        panelA.setText();
        panelB.setText();
    }

    public TopPanel getTopPanel() {
        return topPanel;
    }

    public FuturesQuotationPanel getPanelA() {
        return panelA;
    }

    public FuturesQuotationPanel getPanelB() {
        return panelB;
    }
}
