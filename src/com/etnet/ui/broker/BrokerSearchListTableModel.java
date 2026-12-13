package com.etnet.ui.broker;

import javax.swing.table.AbstractTableModel;

import com.etnet.storage.staticdata.BrokerSrchStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.bean.BrokerSearchDataAccess;
import com.etnet.ui.translog.Util;

public class BrokerSearchListTableModel extends AbstractTableModel {
    // final String[] columnNames = new String[3];
    final String[] columnNames = new String[3];

    public int dataRow;
    public int page;

    public int getDataRow() {
        return dataRow;
    }

    public void setDataRow(int dataRow) {
        this.dataRow = dataRow;
    }

    BrokerSearchDataAccess dataAccess;

    public BrokerSearchDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(BrokerSearchDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    // public String getColumnName(int i) {
    // return columnNames[i];
    // }

    public int getColumnCount() {
        // return 3;
        return 3;
    }

    public int getRowCount() {
        return 10;
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex >= 0) {
            BrokerSrchStruct brokerInfo = null;

            if (dataAccess.getData(rowIndex) instanceof BrokerSrchStruct) {
                brokerInfo = (BrokerSrchStruct) dataAccess.getData(rowIndex);
            }

            if (brokerInfo != null) {
                switch (columnIndex) {
                case 0:
                    return "  " + Util.formatCode(brokerInfo.getCode());
                    // return (page*10)+rowIndex;
                case 1:
                    // return "  " + getNotNullValue(secInfo.getSecChiName());
                    // return getNotNullValue(brokerInfo.getBrokerName());
                    return getNotNullValue(brokerInfo.getBrokerChiName());
                case 2:
                    return getNotNullValue(brokerInfo.getBrokerEngName());
                    // case 3:
                    // return getNotNullValue(secInfo.getIndustryName());
                }
            }
        }
        return "";
    }

    private static String getNotNullValue(String str) {
        if (str == null) {
            return "";
        }
        return str;
    }

    public void setText() {
        columnNames[0] = ResManager.getText("SecurityListScreen.Code");
        columnNames[1] = ResManager.getText("SecurityListScreen.ChiName");
        columnNames[2] = ResManager.getText("SecurityListScreen.EnglishName");
        // columnNames[4] = ResManager.getText("SecurityListScreen.Industry");
    }

    public void setPage(int page) {
        this.page = page;
    }

}
