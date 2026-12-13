package com.etnet.ui.securitylist;

import javax.swing.table.AbstractTableModel;

import com.etnet.ui.ResManager;
import com.etnet.ui.securitylist.bean.SecurityDataAccess;
import com.etnet.ui.securitylist.bean.SecurityInfo;
import com.etnet.ui.translog.Util;

public class SecurityListTableModel extends AbstractTableModel {
    final String[] columnNames = new String[4];

    public int dataRow;
    private String stockListType = "";

    public SecurityListTableModel(String type) {
        stockListType = type;
    }

    public int getDataRow() {
        return dataRow;
    }

    public void setDataRow(int dataRow) {
        this.dataRow = dataRow;
    }

    SecurityDataAccess dataAccess;

    public SecurityDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(SecurityDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public String getColumnName(int i) {
        return columnNames[i];
    }

    public int getColumnCount() {
        return 4;
    }

    public int getRowCount() {
        if (dataRow > 27)
            return dataRow;
        else
            return 27;
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex >= 0) {
            SecurityInfo info = dataAccess.getData(rowIndex);

            if (info != null) {
                switch (columnIndex) {
                case 0:
                    // return info.getCode();
                    // Edit by Stephen
                    if (stockListType.equals(SecurityListScreen.ASHARE_STOCK_LIST)) {
                        return Util.getDisCode(info.getCode());
                    }
                    return Util.formatCode(info.getCode());
                case 1:
                    return "  " + getNotNullValue(info.getSecEngName());
                case 2:
                    return "  " + getNotNullValue(info.getSecChiName());
                case 3:
                    return getNotNullValue(info.getIndustryName());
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
        columnNames[1] = ResManager.getText("SecurityListScreen.EnglishName");
        columnNames[2] = ResManager.getText("SecurityListScreen.ChiName");
        columnNames[3] = ResManager.getText("SecurityListScreen.Industry");
    }
}
