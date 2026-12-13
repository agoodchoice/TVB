package com.etnet.ui.broker.analisisbystock;

import javax.swing.table.AbstractTableModel;

import com.etnet.ui.ResManager;
import com.etnet.ui.broker.analisisbystock.bean.InOutFlowDataAccess;
import com.etnet.ui.broker.analisisbystock.bean.InOutFlowInfo;
import com.etnet.ui.translog.Util;

public class InOutFlowTableModel extends AbstractTableModel {
    public InOutFlowTableModel(boolean isBrokerName) {
        this.isBrokerName = isBrokerName;
    }

    InOutFlowDataAccess dataAccess;
    boolean isBrokerName;

    public InOutFlowDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(InOutFlowDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    private String brokernetrank;
    private String brokernetstock;
    private String brokernetnetbuy;
    private String brokernetnetsell;
    private String brokernetaverage;
    private String brokernettransshare;
    private String brokernettranspervol;
    private String brokernettransper;
    private String brokernettransturnover;
    private String stocknetbroker;
    private String stocknetnetbuy;
    private String stocknetnetsell;
    private String stocknetaverage;
    private String stocknettransshare;
    private String stocknettranspervol;
    private String stocknettransper;
    private String stocknettransturnover;
    private static final String BLANK_STR = " ";

    String[] columnNames_CH_BROKER_INFLOW = { brokernetrank, stocknetbroker, stocknetnetbuy, "", stocknetaverage,
            stocknettransshare, stocknettranspervol, stocknettransturnover, stocknettransper };
    String[] columnNames_CH_BROKER_OUTFLOW = { brokernetrank, stocknetbroker, stocknetnetsell, "", stocknetaverage,
            stocknettransshare, stocknettranspervol, stocknettransturnover, stocknettransper };
    String[] columnNames_CH_STOCK_INFLOW = { brokernetrank, brokernetstock, brokernetnetbuy, "", brokernetaverage,
            brokernettransshare, brokernettranspervol, brokernettransturnover, brokernettransper };
    String[] columnNames_CH_STOCK_OUTFLOW = { brokernetrank, brokernetstock, brokernetnetsell, "", brokernetaverage,
            brokernettransshare, brokernettranspervol, brokernettransturnover, brokernettransper };

    public int getColumnCount() {
        return 9;
    }

    public int getRowCount() {
        return 11;
    }

    public String getColumnName(int i) {
        if (dataAccess.getType() == InOutFlowDataAccess.BROKERTYPE)
            if (dataAccess.getINOUTTYPE() == InOutFlowDataAccess.INTYPE)
                return columnNames_CH_BROKER_INFLOW[i];
            else
                return columnNames_CH_BROKER_OUTFLOW[i];
        else {
            if (dataAccess.getINOUTTYPE() == InOutFlowDataAccess.INTYPE)
                return columnNames_CH_STOCK_INFLOW[i];
            else
                return columnNames_CH_STOCK_OUTFLOW[i];
        }
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex > 0) {
            InOutFlowInfo info = dataAccess.getData(rowIndex - 1);
            if (info != null) {
                switch (columnIndex) {
                case 0:
                    return BLANK_STR + Integer.toString(rowIndex) + ".";
                case 1:
                    return info.getName();
                case 2:
                    return Util.bigNumVolumeFormat(Util.toLong(info.getFlow()));
                case 3:
                    if (this.isBrokerName) {
                        String bCode = info.getCode();
                        if (bCode != null) {
                            return "##" + getRegionColor(Util.getGroupedRegion(bCode)) + "##"
                                    + (info.getFlow()).doubleValue();
                        } else {
                            return "##OT##" + (info.getFlow()).doubleValue();
                        }
                    } else {
                        return info.getFlow();
                    }
                case 4:
                    return Util.priceFormat(info.getAverage(), 2);
                case 5:
                    return Util.bigNumVolumeFormat(info.getVolume());
                case 6:
                    return Util.percentFormat(info.getVolumeRate(), 2, true, false);
                case 7:
                    return Util.bigNumVolumeFormat(Util.toLong(info.getTurnover()));
                case 8:
                    return Util.percentFormat(info.getTurnoverRate(), 2, true, false);
                }
            }
        }
        if (rowIndex == 0) {
            return getColumnName(columnIndex);
        }
        return "";
    }

    private String getRegionColor(String regionName) {
        if (regionName == null) {
            return "OT";
        }

        if (regionName.equals("EU")) {
            return "EU";
        } else if (regionName.equals("CN")) {
            return "CN";
        } else if (regionName.equals("US")) {
            return "US";
        } else if (regionName.equals("HK")) {
            return "HK";
        } else if (regionName.equals("TW")) {
            return "TW";
        } else {
            return "OT";
        }
    }

    public void setColor() {

    }

    public void setFont() {

    }

    public void setText() {
        // toptenLabel.setText(ResManager.getText("BrokerTransScreen.broker.turnover.tenturnover"));
        // toptenStockChart.setChartTitle("BrokerTransScreen.broker.turnover.tenturnover");
        // noteTextLabel.setText(ResManager.getText("BrokerTransScreen.Remark"));

        brokernetrank = ResManager.getText("BrokerTransScreen.broker.net.rank");
        brokernetstock = ResManager.getText("BrokerTransScreen.broker.net.stock");
        brokernetnetbuy = ResManager.getText("BrokerTransScreen.broker.net.netbuy");
        brokernetnetsell = ResManager.getText("BrokerTransScreen.broker.net.netsell");
        brokernetaverage = ResManager.getText("BrokerTransScreen.broker.net.average");
        brokernettransshare = ResManager.getText("BrokerTransScreen.broker.net.transshare");
        brokernettranspervol = ResManager.getText("BrokerTransScreen.broker.net.transpervol");
        brokernettransper = ResManager.getText("BrokerTransScreen.broker.net.transper");
        brokernettransturnover = ResManager.getText("BrokerTransScreen.broker.net.transturnover");
        stocknetbroker = ResManager.getText("BrokerTransScreen.stock.net.broker");
        stocknetnetbuy = ResManager.getText("BrokerTransScreen.stock.net.netbuy");
        stocknetnetsell = ResManager.getText("BrokerTransScreen.stock.net.netsell");
        stocknetaverage = ResManager.getText("BrokerTransScreen.stock.net.average");
        stocknettransshare = ResManager.getText("BrokerTransScreen.stock.net.transshare");
        stocknettranspervol = ResManager.getText("BrokerTransScreen.stock.net.transpervol");
        stocknettransper = ResManager.getText("BrokerTransScreen.stock.net.transper");
        stocknettransturnover = ResManager.getText("BrokerTransScreen.stock.net.transturnover");
        columnNames_CH_BROKER_INFLOW[0] = brokernetrank;
        columnNames_CH_BROKER_INFLOW[1] = stocknetbroker;
        columnNames_CH_BROKER_INFLOW[2] = stocknetnetbuy;
        columnNames_CH_BROKER_INFLOW[3] = "";
        columnNames_CH_BROKER_INFLOW[4] = stocknetaverage;
        columnNames_CH_BROKER_INFLOW[5] = stocknettransshare;
        columnNames_CH_BROKER_INFLOW[6] = stocknettranspervol;
        columnNames_CH_BROKER_INFLOW[7] = stocknettransturnover;
        columnNames_CH_BROKER_INFLOW[8] = stocknettransper;
        columnNames_CH_BROKER_OUTFLOW[0] = brokernetrank;
        columnNames_CH_BROKER_OUTFLOW[1] = stocknetbroker;
        columnNames_CH_BROKER_OUTFLOW[2] = stocknetnetsell;
        columnNames_CH_BROKER_OUTFLOW[3] = "";
        columnNames_CH_BROKER_OUTFLOW[4] = stocknetaverage;
        columnNames_CH_BROKER_OUTFLOW[5] = stocknettransshare;
        columnNames_CH_BROKER_OUTFLOW[6] = stocknettranspervol;
        columnNames_CH_BROKER_OUTFLOW[7] = stocknettransturnover;
        columnNames_CH_BROKER_OUTFLOW[8] = stocknettransper;
        columnNames_CH_STOCK_INFLOW[0] = brokernetrank;
        columnNames_CH_STOCK_INFLOW[1] = brokernetstock;
        columnNames_CH_STOCK_INFLOW[2] = brokernetnetbuy;
        columnNames_CH_STOCK_INFLOW[3] = "";
        columnNames_CH_STOCK_INFLOW[4] = brokernetaverage;
        columnNames_CH_STOCK_INFLOW[5] = brokernettransshare;
        columnNames_CH_STOCK_INFLOW[6] = brokernettranspervol;
        columnNames_CH_STOCK_INFLOW[7] = brokernettransturnover;
        columnNames_CH_STOCK_INFLOW[8] = brokernettransper;
        columnNames_CH_STOCK_OUTFLOW[0] = brokernetrank;
        columnNames_CH_STOCK_OUTFLOW[1] = brokernetstock;
        columnNames_CH_STOCK_OUTFLOW[2] = brokernetnetsell;
        columnNames_CH_STOCK_OUTFLOW[3] = "";
        columnNames_CH_STOCK_OUTFLOW[4] = brokernetaverage;
        columnNames_CH_STOCK_OUTFLOW[5] = brokernettransshare;
        columnNames_CH_STOCK_OUTFLOW[6] = brokernettranspervol;
        columnNames_CH_STOCK_OUTFLOW[7] = brokernettransturnover;
        columnNames_CH_STOCK_OUTFLOW[8] = brokernettransper;
        this.fireTableRowsUpdated(-1, -1);
    }
}
