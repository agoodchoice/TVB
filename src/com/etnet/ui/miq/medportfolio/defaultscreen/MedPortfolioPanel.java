package com.etnet.ui.miq.medportfolio.defaultscreen;

import info.clearthought.layout.TableLayout;

import java.util.Vector;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.translog.Util;

public class MedPortfolioPanel extends InnerPanel {

    // public MedPortfolioPanel(Screen screen, Integer id) {
    // this.screen = screen;
    // // createGUI();
    // }

    public MedPortfolioPanel(Screen screen) {
        this.screen = screen;
        topPanel = new MedPortfolioTopPanel(screen, this);
        tablePanel = new MedPortfolioTablePanel(this);
        createGUI();
    }

    MedPortfolioTablePanel tablePanel;
    MedPortfolioTopPanel topPanel;

    public void createGUI() {
        // double height = 350;
        // double[][] size = { { TableLayout.FILL }, { 26 / height, TableLayout.FILL } };
        double height = 310;
        double[][] size = { { TableLayout.FILL }, { 20 / height, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(topPanel, "0,0");
        this.add(tablePanel, "0,1");
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                getTopPanel().dataInit();
                tablePanel.setActive(true);
            } else {
                tablePanel.setActive(false);
            }
        }
        boolean isFocus = topPanel.portfolioComboBox.requestFocusInWindow();
        if (!isFocus || !topPanel.portfolioComboBox.isFocusable()) {
            topPanel.portfolioComboBox.requestFocus();
        }
    }

    public void changePortfolio(boolean isChangeComboBox) {
        int portfolioCode = this.getTopPanel().getPortfolioCode();
        topPanel.changePortfolio(portfolioCode);
        tablePanel.changePortfolio(portfolioCode, isChangeComboBox);
    }

    public void setPortfolio(int portfolioCode) {
        topPanel.setPortfolioCode(portfolioCode);
    }

    public void setComboBox(int portfolioCode) {
        topPanel.setComboBox(portfolioCode);
    }

    public void update(DataStruct dataStruct) {
        try {
            tablePanel.update(dataStruct);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        MiqPortfolioScreen screen = new MiqPortfolioScreen(null);
        Util.testPanel(screen, 890, 593);
    }

    public void clearData() {
    }

    public void regFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public void setColor() {
        tablePanel.setColor();
        topPanel.setColor();
    }

    public void setFont() {
        tablePanel.setFont();
        topPanel.setFont();
    }

    public void setText() {
        tablePanel.setText();
        topPanel.setText();
    }

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public MedPortfolioTopPanel getTopPanel() {
        return topPanel;
    }

    public void setTopPanel(MedPortfolioTopPanel topPanel) {
        this.topPanel = topPanel;
    }

    public void changeMode() {
        tablePanel.changeMode();
    }

    public void addStock(final String stockCode, final int portfolioCode) {
        tablePanel.addStock(stockCode, portfolioCode);
    }

    public MedPortfolioTablePanel getTablePanel() {
        return tablePanel;
    }

    public void setTablePanel(MedPortfolioTablePanel tablePanel) {
        this.tablePanel = tablePanel;
    }

    public void deleteStock() {
        tablePanel.deleteStock(topPanel.getPortfolioCode());
    }

    public void moveStocks(final int portfolioCode, final int newPortCode) {
        tablePanel.moveStocks(portfolioCode, newPortCode);
    }

    public void showSetupDialog() {
        topPanel.showSetupDialog();
    }

    public void updateScreen() {
        if (this.isActive) {
            setPortfolio(this.getTopPanel().getSetupPanel().getPortfolioCode());
        } else {
            MiqPortfolioScreen screen = (MiqPortfolioScreen) this.getScreen();
            // screen.getSummaryPanel().setActive(false);
            // screen.getSummaryPanel().setActive(true);
        }
    }

    // public void printTable() {
    // tablePanel.printTable();
    // }
}
