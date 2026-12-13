package com.etnet.newsscreen;

import java.util.LinkedList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.table.AbstractTableModel;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.translog.Util;
import com.etnet.utilities.NumberFormatter;

/**
 * @classname : AlertTableModel.java
 * @author : chris
 * @version :
 * @data : 2010-7-9
 */
public class AlertTableModel extends AbstractTableModel {

    String[] columnNames_CH = new String[5];
    private List<AlertStruct> alertList = new LinkedList<AlertStruct>();
    private AlertStruct m_Alert;
    String toBeDelete;

    public int getColumnCount() {
        return 5;
    }

    public int getRowCount() {
        return alertList.size();
    }

    public Object getValueAt(int row, int column) {
        if (alertList == null || row < 0 || row >= alertList.size()) {
            return "";
        }
        if (alertList.get(row) instanceof AlertStruct) {
            return formatDataAtColumn((AlertStruct) alertList.get(row), row, column);
        } else {
            return "";
        }
    }

    private Object formatDataAtColumn(AlertStruct alertInfo, int row, int col) {
        Object result = null;
        switch (col) {
        case 0:
            result = alertInfo.getCode();
            break;
        case 1:
            String code = alertInfo.getCode();
            if (code != null) {
                code = NumberFormatter.formatShorter(code);
                result = StaticDataController.getSecName(code, ResManager.TC);
            }
            break;
        case 2:
            result = alertInfo.getTarget();
            break;
        case 3:
            List<String> criList = alertInfo.getCriterias();
            result = formatString(criList);
            break;

        default:
            break;
        }
        return result;
    }

    public String formatString(List<String> list) {

        if (list.size() == 0) {
            return "";
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < list.size(); i++) {
                sb.append(list.get(i));
                sb.append(",");
            }
            sb.deleteCharAt(sb.length() - 1);
            return sb.toString();
        }
    }

    void setText() {
        columnNames_CH[0] = ResManager.getText("NewsScreen.Code");
        columnNames_CH[1] = ResManager.getText("NewsScreen.Name");
        columnNames_CH[2] = ResManager.getText("NewsScreen.AlertType");
        columnNames_CH[3] = ResManager.getText("NewsScreen.Criteria");
        columnNames_CH[4] = ResManager.getText("NewsScreen.Delete");
        toBeDelete = ResManager.getText("NewsScreen.ToBeDelete");
        this.fireTableRowsUpdated(-1, -1);
    }

    void userChangedHeadlineSelection(int newRow, int column, boolean isDouble) {
        if (newRow > -1 && newRow < alertList.size()) {
            m_Alert = (AlertStruct) alertList.get(newRow);
            if (column == 4) {
                // int targ = JOptionPane.showConfirmDialog(null, toBeDelete, toBeDelete, JOptionPane.YES_NO_OPTION);
                int targ = Util.showYesNoOptionDialog(null, toBeDelete);
                if (targ == JOptionPane.YES_OPTION) {
                    alertList.remove(newRow);
                    this.fireTableRowsDeleted(newRow, newRow);
                } else {

                }

            }
            // String newsID = m_currentNewsInfo.getNewsID();
            //
            // parent.headLineClicked(m_currentNewsInfo);
            // parent.repaint();
        }
    }

    public String getColumnName(int i) {
        return columnNames_CH[i];
    }

    public void setAlertList(List<AlertStruct> info) {
        this.alertList = info;
    }

    public List<AlertStruct> getAlertList() {
        return alertList;
    }
}
