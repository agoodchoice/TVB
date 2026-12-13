package com.etnet.ui.portfolio.summary;

import javax.swing.table.AbstractTableModel;

import com.etnet.client.AccessRightController;
import com.etnet.ui.ResManager;
import com.etnet.ui.portfolio.summary.bean.PortfolioInfo;
import com.etnet.ui.portfolio.summary.bean.SummaryDataAccess;
import com.etnet.ui.translog.Util;

public class OverviewTableModel extends AbstractTableModel {
    SummaryDataAccess dataAccess;

    public SummaryDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(SummaryDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    String[] columnNames = new String[5];

    public void setText() {
        columnNames[0] = " ";
        columnNames[1] = ResManager.getText("PortfolioScreen.summary.portfolio");
        columnNames[2] = ResManager.getText("PortfolioScreen.totalMarketValue");
        columnNames[3] = ResManager.getText("PortfolioScreen.profitLoss");
        columnNames[4] = ResManager.getText("PortfolioScreen.profitossPercent") + " ";
    }

    public int getColumnCount() {
        return 5;
    }

    public int getRowCount() {
        int portfolioNum = Util.getPorfolioNum();
        if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
            return (portfolioNum + 1);
        } else {
            return portfolioNum;
        }
    }

    public String getColumnName(int i) {
        return columnNames[i];
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex >= 0) {
            PortfolioInfo info = dataAccess.getPortfolio(rowIndex);
            if (info != null) {
                switch (columnIndex) {
                case 0:
                    return rowIndex + 1 + ".";
                case 1:
                    return info.getName();
                case 2:
                    return Util.bigNumVolumeFormat(Util.toLong(info.getTotalMarketValue()));
                case 3:
                    return Util.plusBigNumVolumeFormat(Util.toLong(info.getProfitLoss()));
                case 4:
                    return Util.percentFormat((Double) info.getPerProfitLoss(), 2, true, false) + " ";
                }
            }
        }
        return null;
    }
}
