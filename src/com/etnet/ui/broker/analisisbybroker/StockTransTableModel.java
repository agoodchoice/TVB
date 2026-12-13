package com.etnet.ui.broker.analisisbybroker;

import javax.swing.table.AbstractTableModel;

import com.etnet.ui.ResManager;
import com.etnet.ui.broker.analisisbybroker.bean.StockTransDataAccess;
import com.etnet.ui.broker.analisisbybroker.bean.StockTransInfo;
import com.etnet.ui.translog.Util;

public class StockTransTableModel extends AbstractTableModel {
    StockTransDataAccess dataAccess;
    private String brokerturnoverrank;
    private String brokerturnovercode;
    private String brokerturnoverstock;
    private String brokerturnovershares;
    private String brokerturnoverturnover;
    private String brokerturnoveraverage;
    private String brokerturnoverbuyshare;
    private String brokerturnoversellshare;
    private String brokerturnovernetbuyshare;
    private String brokerturnoverbuyamount;
    private String brokerturnoversellamount;
    private String brokerturnovernetbuyamount;

    private static final String BLANK_STR = " ";
    int secType = 0;

    public StockTransDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(StockTransDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    String[] columnNames_CH = { brokerturnoverrank, brokerturnovercode, brokerturnoverstock, brokerturnovershares,
            brokerturnoverturnover, brokerturnoveraverage, brokerturnoverbuyshare, brokerturnoversellshare,
            brokerturnovernetbuyshare, brokerturnoverbuyamount, brokerturnoversellamount, brokerturnovernetbuyamount };

    public String getColumnName(int i) {
        return columnNames_CH[i];
    }

    public int getColumnCount() {
        return 12;
    }

    public int getRowCount() {
        // if (ResManager.getLanguage() == 0) {
        // return 12;
        // } else {
        return 11;
        // }
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex > 0) {
            StockTransInfo info = dataAccess.getData(rowIndex - 1);
            if (info != null)
                switch (columnIndex) {
                case 0:
                    return BLANK_STR + Integer.toString(rowIndex) + ".";
                case 1:
                    return Util.formatCode(info.getStockCode());
                case 2:
                    return info.getStockName();
                case 3:
                    return Util.bigNumVolumeFormat(info.getFlowInfo().getVolume());
                case 4:
                    return Util.bigNumVolumeFormat(Util.toLong(info.getFlowInfo().getTurnover()));
                case 5:
                    return Util.priceFormat(info.getFlowInfo().getAverage(), 2);
                case 6:
                    return Util.bigNumVolumeFormat(info.getFlowInfo().getBuyVolume());
                case 7:
                    return Util.bigNumVolumeFormat(info.getFlowInfo().getSellVolume());
                case 8:
                    return Util.bigNumVolumeFormat(info.getFlowInfo().getDifferVolume());
                case 9:
                    return Util.bigNumVolumeFormat(Util.toLong(info.getFlowInfo().getBuyTurnover()));
                case 10:
                    return Util.bigNumVolumeFormat(Util.toLong(info.getFlowInfo().getSellTurnover()));
                case 11:
                    return Util.bigNumVolumeFormat(Util.toLong(info.getFlowInfo().getDifferTurnover()));
                case 12:
                    break;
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
        brokerturnoverrank = ResManager.getText("BrokerTransScreen.broker.turnover.rank");
        brokerturnovercode = ResManager.getText("BrokerTransScreen.broker.turnover.code");
        brokerturnoverstock = ResManager.getText("BrokerTransScreen.broker.turnover.stock");
        brokerturnovershares = ResManager.getText("BrokerTransScreen.broker.turnover.shares");
        brokerturnoverturnover = ResManager.getText("BrokerTransScreen.broker.turnover.turnover");
        brokerturnoveraverage = ResManager.getText("BrokerTransScreen.broker.turnover.average");
        brokerturnoverbuyshare = ResManager.getText("BrokerTransScreen.broker.turnover.buyshare");
        brokerturnoversellshare = ResManager.getText("BrokerTransScreen.broker.turnover.sellshare");
        brokerturnovernetbuyshare = ResManager.getText("BrokerTransScreen.broker.turnover.netbuyshare");
        brokerturnoverbuyamount = ResManager.getText("BrokerTransScreen.broker.turnover.buyamount");
        brokerturnoversellamount = ResManager.getText("BrokerTransScreen.broker.turnover.sellamount");
        brokerturnovernetbuyamount = ResManager.getText("BrokerTransScreen.broker.turnover.netbuyamount");
        columnNames_CH[0] = brokerturnoverrank;
        columnNames_CH[1] = brokerturnovercode;
        columnNames_CH[2] = brokerturnoverstock;
        columnNames_CH[3] = brokerturnovershares;
        columnNames_CH[4] = brokerturnoverturnover;
        columnNames_CH[5] = brokerturnoveraverage;
        columnNames_CH[6] = brokerturnoverbuyshare;
        columnNames_CH[7] = brokerturnoversellshare;
        columnNames_CH[8] = brokerturnovernetbuyshare;
        columnNames_CH[9] = brokerturnoverbuyamount;
        columnNames_CH[10] = brokerturnoversellamount;
        columnNames_CH[11] = brokerturnovernetbuyamount;
        this.fireTableRowsUpdated(-1, -1);
    }

    public void setSecType(int secType) {
        this.secType = secType;

        switch (secType) {
        case TopTenTurnoverStockPanel.TYPE_STK: {
            break;
        }
        case TopTenTurnoverStockPanel.TYPE_WAR_CBBC: {
            break;
        }
        default: {
            break;
        }
        }
    }
}
