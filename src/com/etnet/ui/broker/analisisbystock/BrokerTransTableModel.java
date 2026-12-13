package com.etnet.ui.broker.analisisbystock;

import javax.swing.table.AbstractTableModel;

import com.etnet.ui.ResManager;
import com.etnet.ui.broker.analisisbystock.bean.BrokerTransDataAccess;
import com.etnet.ui.broker.analisisbystock.bean.BrokerTransInfo;
import com.etnet.ui.translog.Util;

public class BrokerTransTableModel extends AbstractTableModel {
    BrokerTransDataAccess dataAccess;
    private String stockturnoverrank;
    private String stockturnoverbroker;
    private String stockturnovershares;
    private String stockturnoverturnover;
    private String stockturnoveraverage;
    private String stockturnoverbuyshare;
    private String stockturnoversellshare;
    private String stockturnovernetbuyshare;
    private String stockturnoverbuyamount;
    private String stockturnoversellamount;
    private String stockturnovernetbuyamount;

    private static final String BLANK_STR = " ";

    public BrokerTransDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(BrokerTransDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    String[] columnNames_CH = { stockturnoverrank, stockturnoverbroker, stockturnovershares, stockturnoverturnover,
            stockturnoveraverage, stockturnoverbuyshare, stockturnoversellshare, stockturnovernetbuyshare,
            stockturnoverbuyamount, stockturnoversellamount, stockturnovernetbuyamount };

    public String getColumnName(int i) {
        return columnNames_CH[i];
    }

    public int getColumnCount() {
        return 11;
    }

    public int getRowCount() {
        return 11;
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex > 0) {
            BrokerTransInfo info = dataAccess.getData(rowIndex - 1);
            if (info != null)
                switch (columnIndex) {
                case 0:
                    return BLANK_STR + Integer.toString(rowIndex) + ".";
                    // case 1:
                    // return rowIndex;
                    // break;
                case 1:
                    return info.getBrokerName();
                case 2:
                    return Util.bigNumVolumeFormat(info.getFlowInfo().getVolume());
                case 3:
                    return Util.bigNumVolumeFormat(Util.toLong(info.getFlowInfo().getTurnover()));
                case 4:
                    return Util.priceFormat(info.getFlowInfo().getAverage(), 2);
                case 5:
                    return Util.bigNumVolumeFormat(info.getFlowInfo().getBuyVolume());
                case 6:
                    return Util.bigNumVolumeFormat(info.getFlowInfo().getSellVolume());
                case 7:
                    return Util.bigNumVolumeFormat(info.getFlowInfo().getDifferVolume());
                case 8:
                    return Util.bigNumVolumeFormat(Util.toLong(info.getFlowInfo().getBuyTurnover()));
                case 9:
                    return Util.bigNumVolumeFormat(Util.toLong(info.getFlowInfo().getSellTurnover()));
                case 10:
                    return Util.bigNumVolumeFormat(Util.toLong(info.getFlowInfo().getDifferTurnover()));
                    // case 11:
                    // break;
                }
        } else if (rowIndex == 0) {
            return getColumnName(columnIndex);
        }
        return "";
    }

    public void setColor() {

    }

    public void setFont() {

    }

    public void setText() {
        stockturnoverrank = ResManager.getText("BrokerTransScreen.stock.turnover.rank");
        stockturnoverbroker = ResManager.getText("BrokerTransScreen.stock.turnover.broker");
        stockturnovershares = ResManager.getText("BrokerTransScreen.stock.turnover.shares");
        stockturnoverturnover = ResManager.getText("BrokerTransScreen.stock.turnover.turnover");
        stockturnoveraverage = ResManager.getText("BrokerTransScreen.stock.turnover.average");
        stockturnoverbuyshare = ResManager.getText("BrokerTransScreen.stock.turnover.buyshare");
        stockturnoversellshare = ResManager.getText("BrokerTransScreen.stock.turnover.sellshare");
        stockturnovernetbuyshare = ResManager.getText("BrokerTransScreen.stock.turnover.netbuyshare");
        stockturnoverbuyamount = ResManager.getText("BrokerTransScreen.stock.turnover.buyamount");
        stockturnoversellamount = ResManager.getText("BrokerTransScreen.stock.turnover.sellamount");
        stockturnovernetbuyamount = ResManager.getText("BrokerTransScreen.stock.turnover.netbuyamount");
        columnNames_CH[0] = stockturnoverrank;
        columnNames_CH[1] = stockturnoverbroker;
        columnNames_CH[2] = stockturnovershares;
        columnNames_CH[3] = stockturnoverturnover;
        columnNames_CH[4] = stockturnoveraverage;
        columnNames_CH[5] = stockturnoverbuyshare;
        columnNames_CH[6] = stockturnoversellshare;
        columnNames_CH[7] = stockturnovernetbuyshare;
        columnNames_CH[8] = stockturnoverbuyamount;
        columnNames_CH[9] = stockturnoversellamount;
        columnNames_CH[10] = stockturnovernetbuyamount;
        this.fireTableRowsUpdated(-1, -1);
    }
}
