package com.etnet.ui.broker.brokerlist;

import javax.swing.table.AbstractTableModel;

import com.etnet.ui.ResManager;
import com.etnet.ui.broker.brokerlist.bean.BrokerDataAccess;
import com.etnet.ui.broker.brokerlist.bean.BrokerInfo;

public class BrokerListTableModel extends AbstractTableModel {
    private String codeLabel = "";
    private String engNameLabel = "";
    private String chiNameLabel = "";
    private String[] columnNames_Ungroup = { codeLabel, engNameLabel, chiNameLabel };
    private String[] columnNames_Group = { " ", engNameLabel, chiNameLabel };
    private int lang = 2;

    public int dataRow;

    public int getDataRow() {
        return dataRow;
    }

    public void setDataRow(int dataRow) {
        this.dataRow = dataRow;
    }

    BrokerDataAccess dataAccess;

    public BrokerDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(BrokerDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public String getColumnName(int i) {
        if (dataAccess != null && dataAccess.isGroupFlag())
            return columnNames_Group[i];
        else
            return columnNames_Ungroup[i];
    }

    public int getColumnCount() {
        return 3;
    }

    public int getRowCount() {
        if (dataRow > 27)
            return dataRow;
        else
            return 27;
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex >= 0) {
            BrokerInfo info = dataAccess.getData(rowIndex);

            if (info != null) {
                switch (columnIndex) {
                case 0:
                    if (dataAccess != null && !dataAccess.isGroupFlag())
                        return info.getCode();
                    else
                        return "";
                case 1:
                    return "  " + info.getEngName();
                case 2:
                    if (this.lang == 1) {
                        return "  " + info.getScName();
                    } else {
                        return "  " + info.getChiName();
                    }
                case 3:
                    return info.getRegionName();
                }
            }
        }
        return "";
    }

    public int getLanguage() {
        return this.lang;
    }

    public void setLanguage(int lang) {
        this.lang = lang;
    }

    public void setColor() {

    }

    public void setFont() {

    }

    public void setText() {
        codeLabel = ResManager.getText("BrokerListScreen.code");
        engNameLabel = ResManager.getText("BrokerListScreen.engName");
        chiNameLabel = ResManager.getText("BrokerListScreen.chiName");
        columnNames_Ungroup[0] = codeLabel;
        columnNames_Ungroup[1] = engNameLabel;
        columnNames_Ungroup[2] = chiNameLabel;
        columnNames_Group[0] = " ";
        columnNames_Group[1] = engNameLabel;
        columnNames_Group[2] = chiNameLabel;
        this.fireTableRowsUpdated(-1, -1);
    }
}
