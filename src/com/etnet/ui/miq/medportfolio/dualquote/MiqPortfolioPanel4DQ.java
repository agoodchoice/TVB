package com.etnet.ui.miq.medportfolio.dualquote;

import info.clearthought.layout.TableLayout;

import java.util.Vector;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.IQPanel;

public class MiqPortfolioPanel4DQ extends InnerPanel {
    public MiqPortfolioPanel4DQ(MiqPortfolioScreen4DQ screen) {
        this.screen = screen;
        createGUI();
    }

    private int portfolioCode;

    // TablePanel tablePanel;
    MiqPortfolioTablePanel4DQ tablePanel;
    // TopPanel topPanel;
    MiqPortfolioTopPanel4DQ topPanel;

    public void createGUI() {
        double height = 0;
        // MiqPortfolioScreen4DQ multiScreen = (MiqPortfolioScreen4DQ) screen;
        // this.portfolioCode = multiScreen.getPortfolioCode();
        // if (multiScreen.getViewType() == IQViewPort.VERTICAL_VIEW_PORT) {
        // height = 590;
        // } else {
        // height = (590 - MutiQuoteScreen.getDividerSize()) / 2;
        // }
        height = 310 / 2;
        double[][] size = { { TableLayout.FILL }, { 20 / height, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        // tablePanel = new TablePanel(this);
        tablePanel = new MiqPortfolioTablePanel4DQ(this);
        // topPanel = new TopPanel(this);
        topPanel = new MiqPortfolioTopPanel4DQ(screen, this);
        this.add(topPanel, "0,0");
        this.add(tablePanel, "0,1");
        // this.add(tablePanel, "0,1");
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
    }

    public void changePortfolio(boolean isChangeComboBox) {
        int portfolioCode = this.getTopPanel().getPortfolioCode();
        topPanel.changePortfolio(portfolioCode);
        tablePanel.changePortfolio(portfolioCode, isChangeComboBox);
    }

    public void setPortfolioCode(int portfolioCode) {
        this.portfolioCode = portfolioCode;
        // topPanel.changePortfolio(portfolioCode);
        topPanel.setPortfolioCode(portfolioCode);
        // tablePanel.changePortfolio(portfolioCode); // newlly added for the fix by Stephen
    }

    public int getPortfolioCode() {
        return this.portfolioCode;
    }

    public void setComboBox(int portfolioCode) {
        topPanel.setComboBox(portfolioCode);
    }

    public void setPosViewTarget(String posViewTarget) {
        // topPanel.setPosViewTarget(posViewTarget);
    }

    public void update(DataStruct dataStruct) {
        try {
            tablePanel.update(dataStruct);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // MiqPortfolioScreen4DQ screen = new MiqPortfolioScreen4DQ(this);
        // Util.testPanel(screen, 890, 593);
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

    // public TopPanel getTopPanel() {
    // return topPanel;
    // }
    //
    // public void setTopPanel(TopPanel topPanel) {
    // this.topPanel = topPanel;
    // }

    public MiqPortfolioTopPanel4DQ getTopPanel() {
        return topPanel;
    }

    public void setTopPanel(MiqPortfolioTopPanel4DQ topPanel) {
        this.topPanel = topPanel;
    }

    public void changeMode() {
        tablePanel.changeMode();
    }

    public void addStock(final String stockCode, final int portfolioCode) {
        Thread t = new Thread(new Runnable() {
            public void run() {
                tablePanel.addStock(stockCode, portfolioCode);
            }
        });
        t.start();
    }

    // public TablePanel getTablePanel() {
    // return tablePanel;
    // }

    // MiqPortfolioTablePanel4DQ
    public MiqPortfolioTablePanel4DQ getTablePanel() {
        return tablePanel;
    }

    public void setTablePanel(MiqPortfolioTablePanel4DQ tablePanel) {
        this.tablePanel = tablePanel;
    }

    // public void setTablePanel(TablePanel tablePanel) {
    // this.tablePanel = tablePanel;
    // }

    public void deleteStock() {
        Thread t = new Thread(new Runnable() {
            public void run() {
                tablePanel.deleteStock(topPanel.getPortfolioCode());
            }
        });
        t.start();
    }

    public void moveStocks(final int portfolioCode, final int newPortCode) {
        Thread t = new Thread(new Runnable() {
            public void run() {
                tablePanel.moveStocks(portfolioCode, newPortCode);
            }
        });
        t.start();
    }

    public void showSetupDialog() {
        topPanel.showSetupDialog();
    }

    public void updateScreen() {
        if (this.isActive) {
            setPortfolioCode(this.getTopPanel().getSetupPanel().getPortfolioCode());
        } else {
            // PortfolioScreen screen = (PortfolioScreen) this.getScreen();
            // screen.getSummaryPanel().setActive(false);
            // screen.getSummaryPanel().setActive(true);
        }
    }

    // public void setFocus() {
    // System.err.println("topPanel.stockField.requestFocus");
    // topPanel.stockField.requestFocusInWindow();
    // }
    public void setFocus() {
        // textField.requestFocusInWindow();
        // System.err.println("topPanel.stockField.requestFocus");
        topPanel.stockField.requestFocusInWindow();

    }
}
