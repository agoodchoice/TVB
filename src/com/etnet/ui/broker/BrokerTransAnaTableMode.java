package com.etnet.ui.broker;

import javax.swing.table.AbstractTableModel;

import com.etnet.ui.ResManager;
import com.etnet.ui.broker.bean.IndustryAnaDataAccess;
import com.etnet.ui.broker.bean.IndustryAnaInfo;
import com.etnet.ui.translog.Util;

public class BrokerTransAnaTableMode extends AbstractTableModel {
    final String[] columnNames = new String[5];

    public int dataRow = 30;

    public int getDataRow() {
        return dataRow;
    }

    public void setDataRow(int dataRow) {
        this.dataRow = dataRow;
    }

    IndustryAnaDataAccess dataAccess;

    public IndustryAnaDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(IndustryAnaDataAccess dataAccess) {
        this.dataAccess = dataAccess;
        this.dataRow = 30;
    }

    public String getColumnName(int i) {
        return columnNames[i];
    }

    public int getColumnCount() {
        return 5;
    }

    public int getRowCount() {
        this.dataRow = dataAccess.getIndCount();
        if (dataRow > 30)
            return dataRow;
        else
            return 30;
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        // if (dataRow == rowIndex) {
        // switch (columnIndex) {
        // case 0:
        // return ResManager.getText("BrokerTransScreen.Remark") + dataAccess.getTimeStr();
        // case 1:
        // return null;
        // case 2:
        // return null;
        // case 3:
        // return null;
        // case 4:
        // return null;
        // }
        // }

        if (rowIndex >= 0) {
            IndustryAnaInfo info = dataAccess.getData(rowIndex);

            if (info != null) {
                switch (columnIndex) {
                case 0:
                    return " " + info.getIndustryName();
                case 1:
                    return Util.bigNumVolumeFormat(Util.toLong(info.getFundInflow()));
                case 2:
                    return info.getRegionList();
                case 3:
                    return Util.bigNumVolumeFormat(Util.toLong(info.getTurnover()));
                case 4:
                    return Util.bigNumVolumeFormat(Util.toLong(info.getFiveDayAvgTurnover())) + " ";
                }
            }
        }
        return "";
    }

    public void setText() {
        // ResManager rm = ResManager.getInstance();
        columnNames[0] = ResManager.getText("BrokerTransScreen.IndTableIndustry");
        columnNames[1] = ResManager.getText("BrokerTransScreen.IndTableNetCapitalInflow");
        columnNames[2] = ResManager.getText("BrokerTransScreen.IndTableRegion");
        columnNames[3] = ResManager.getText("BrokerTransScreen.IndTableTurnover");
        columnNames[4] = ResManager.getText("BrokerTransScreen.IndTableFiveDayTurnover");
    }
}
