package com.etnet.ui.portfolio.multiQuotePortfolio;

import info.clearthought.layout.TableLayout;

import java.util.Vector;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.portfolio.defaultscreen.PortfolioPanel.UpdateType;

public class MultiPortfolioPanel extends InnerPanel {
    public MultiPortfolioPanel(MultiPortfolioScreen screen) {
        this.screen = screen;
        createGUI();
    }

    private int portfolioCode;

    TablePanel tablePanel;
    TopPanel topPanel;

    public void createGUI() {
        double height = 0;
        MultiPortfolioScreen multiScreen = (MultiPortfolioScreen) screen;
        this.portfolioCode = multiScreen.getPortfolioCode();
        if (multiScreen.getViewType() == IQViewPort.VERTICAL_VIEW_PORT) {
            height = 590;
        } else {
            height = (590 - MutiQuoteScreen.getDividerSize()) / 2;
        }
        double[][] size = { { TableLayout.FILL }, { 40 / height, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        tablePanel = new TablePanel(this);
        topPanel = new TopPanel(this);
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
    }

    public void changePortfolio() {
        // if (this.getTopPanel() != null) {
        // int portfolioCode = this.getTopPanel().getPortfolioCode();
        // topPanel.changePortfolio(portfolioCode);
        // tablePanel.changePortfolio(portfolioCode);
        // }
        changePortfolio(UpdateType.ALL);
    }

    public void changePortfolio(UpdateType type) {
        if (this.getTopPanel() != null) {
            int portfolioCode = this.getTopPanel().getPortfolioCode();
            topPanel.changePortfolio(portfolioCode);
            tablePanel.changePortfolio(portfolioCode, type);
        }
    }

    public void setPortfolioCode(int portfolioCode) {
        this.portfolioCode = portfolioCode;
        topPanel.changePortfolio(portfolioCode);
        tablePanel.changePortfolio(portfolioCode, UpdateType.ALL); // newlly added for the fix by Stephen
    }

    public int getPortfolioCode() {
        return this.portfolioCode;
    }

    public void setComboBox(int portfolioCode) {
        topPanel.setComboBox(portfolioCode);
    }

    public void setPosViewTarget(String posViewTarget) {
        topPanel.setPosViewTarget(posViewTarget);
    }

    public void update(DataStruct dataStruct) {
        try {
            tablePanel.update(dataStruct);
        } catch (Exception e) {
            e.printStackTrace();
        }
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

    public TopPanel getTopPanel() {
        return topPanel;
    }

    public void setTopPanel(TopPanel topPanel) {
        this.topPanel = topPanel;
    }

    // public void changeMode() {
    // tablePanel.changeMode();
    // }
    //
    public void addStock(final String stockCode, final int portfolioCode) {
        // Thread t = new Thread(new Runnable() {
        // public void run() {
        tablePanel.addStock(stockCode, portfolioCode);
        // }
        // });
        // t.start();
    }

    public TablePanel getTablePanel() {
        return tablePanel;
    }

    public void setTablePanel(TablePanel tablePanel) {
        this.tablePanel = tablePanel;
    }

    // public void deleteStock() {
    // Thread t = new Thread(new Runnable() {
    // public void run() {
    // tablePanel.deleteStock(topPanel.getPortfolioCode());
    // }
    // });
    // t.start();
    // }

    // public void moveStocks(final int portfolioCode, final int newPortCode) {
    // Thread t = new Thread(new Runnable() {
    // public void run() {
    // tablePanel.moveStocks(portfolioCode, newPortCode);
    // }
    // });
    // t.start();
    // }

    public void showSetupDialog() {
        topPanel.showSetupDialog();
    }

    // public void updateScreen() {
    // if (this.isActive) {
    // setPortfolioCode(this.getTopPanel().getSetupPanel().getPortfolioCode());
    // }
    // }

    public void updateScreen(UpdateType type) {
        if (this.isActive) {
            int code = this.getTopPanel().getSetupPanel().getPortfolioCode();
            setPortfolio(code, type);
        }
    }

    public void setPortfolio(int portfolioCode, UpdateType type) {
        topPanel.setPortfolioCode(portfolioCode, type);
    }

    // public void updateScreen() {
    // updateScreen(UpdateType.ALL);
    // }
    //
    // public void updateScreen(UpdateType type) {
    // if (this.isActive) {
    // int code = this.getTopPanel().getSetupPanel().getPortfolioCode();
    // setPortfolio(code, type);
    // } else {
    // PortfolioScreen screen = (PortfolioScreen) this.getScreen();
    // screen.getSummaryPanel().setActive(false);
    // screen.getSummaryPanel().setActive(true);
    // }
    // }

    public void setFocus() {
        topPanel.stockField.requestFocusInWindow();

    }

    public void destory() {
        topPanel.destory();
        tablePanel.removeAll();
        this.screen = null;
        this.removeAll();
    }
}
