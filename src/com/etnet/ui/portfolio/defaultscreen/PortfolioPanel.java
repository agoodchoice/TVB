package com.etnet.ui.portfolio.defaultscreen;

import info.clearthought.layout.TableLayout;

import java.util.List;
import java.util.Vector;

import javax.swing.JTextField;

import com.etnet.client.Parameters;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.translog.Util;

public class PortfolioPanel extends InnerPanel {

    PortfolioTablePanel tablePanel;
    PortfolioTopPanel topPanel;
    JTextField stockField;

    static public enum UpdateType {
        COLUMN(1), RECORD(2), NAME(4), ALL(1 + 2 + 4);

        private UpdateType(int type) {
            this.type = type;
        }

        public int getType() {
            return this.type;
        }

        public boolean contain(UpdateType type) {
            return (this.type & type.getType()) != 0;
        }

        private int type;
    }

    public PortfolioPanel(PortfolioScreen screen) {
        this.screen = screen;
        topPanel = new PortfolioTopPanel(this, screen);
        tablePanel = new PortfolioTablePanel(this);
        tablePanel.setPortfolioComboBox(topPanel.getComboBox());
        createGUI();
    }

    public void setStockField(JTextField stockField) {
        this.stockField = stockField;
    }

    public void createGUI() {
        double height = 593;
        double[][] size = { { TableLayout.FILL }, { 38 / height, 555 / height } };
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
        topPanel.portfolioComboBox.requestFocusInWindow();
    }

    public void changePortfolio(boolean isComboBoxChange) {
        if (isComboBoxChange) {
            tablePanel.clearTempTableColumnWidth();
        }
        changePortfolio(UpdateType.ALL);
    }

    public void changePortfolio(UpdateType type) {
        int portfolioCode = this.getTopPanel().getPortfolioCode();
        topPanel.changePortfolio(portfolioCode);
        tablePanel.changePortfolio(portfolioCode, type);
    }

    public void setPortfolio(int portfolioCode) {
        topPanel.setPortfolioCode(portfolioCode);
    }

    public void setPortfolio(int portfolioCode, UpdateType type) {
        topPanel.setPortfolioCode(portfolioCode, type);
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
        PortfolioScreen screen = new PortfolioScreen(null);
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

    public PortfolioTopPanel getTopPanel() {
        return topPanel;
    }

    public void setTopPanel(PortfolioTopPanel topPanel) {
        this.topPanel = topPanel;
    }

    public void changeMode() {
        tablePanel.changeMode();
    }

    public void addStock(final String stockCode, final int portfolioCode) {
        // Thread t = new Thread(new Runnable() {
        // public void run() {
        // tablePanel.addStock(stockCode, portfolioCode);
        // }
        // });
        // t.start();
        tablePanel.setStockField(stockField);
        tablePanel.addStock(stockCode, portfolioCode);
    }

    public PortfolioTablePanel getTablePanel() {
        return tablePanel;
    }

    public void setTablePanel(PortfolioTablePanel tablePanel) {
        this.tablePanel = tablePanel;
    }

    public void deleteStock() {
        // Thread t = new Thread(new Runnable() {
        // public void run() {
        // tablePanel.deleteStock(topPanel.getPortfolioCode());
        // }
        // });
        // t.start();

        tablePanel.deleteStock(topPanel.getPortfolioCode());
    }

    public void moveStocks(final int portfolioCode, final int newPortCode) {
        // Thread t = new Thread(new Runnable() {
        // public void run() {
        // tablePanel.moveStocks(portfolioCode, newPortCode);
        // }
        // });
        // t.start();
        tablePanel.moveStocks(portfolioCode, newPortCode);
    }

    public void showSetupDialog() {
        topPanel.showSetupDialog();
    }

    public void updateScreen() {
        updateScreen(UpdateType.ALL);
    }

    public void updateScreen(UpdateType type) {
        if (this.isActive) {
            int code = this.getTopPanel().getSetupPanel().getPortfolioCode();
            setPortfolio(code, type);
        } else {
            PortfolioScreen screen = (PortfolioScreen) this.getScreen();
            screen.getSummaryPanel().setActive(false);
            screen.getSummaryPanel().setActive(true);
        }
    }

    public void printTable() {
        tablePanel.printTable();
    }

    public void exportCSV() {
        tablePanel.exportCSV();
    }

    public boolean saveColumnOrder(List<String> list) {
        if ((list == null) || (list.size() == 0)) {
            return false;
        }
        boolean flag = false;
        if (Parameters.isBOC) {
            flag = this.getCommandController().changeFieldsBOC(topPanel.getPortfolioCode(), list);
        } else {
            flag = this.getCommandController().changeFields(topPanel.getPortfolioCode(), list);
        }
        return flag;
    }

}
