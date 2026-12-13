package com.etnet.ui.miq.turnover;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.etnet.ui.ResManager;
import com.etnet.ui.translog.Util;
import com.etnet.ui.turnover.bean.DataAccess;
import com.etnet.ui.turnover.bean.StockInfo;

public class MedTurnoverTableModel extends AbstractTableModel {
    /* Warrant column name */
    private List<String> warTranColNameList = new ArrayList<String>();
    /* CBBC column name */
    private List<String> cbbcTranColNameList = new ArrayList<String>();
    private List<String> columnNameList = warTranColNameList;

    /* it will be true if the model is for Warrant, false for CBBC */
    private boolean isWarrant = true;
    private DataAccess dataAccess;

    public MedTurnoverTableModel(boolean isWarrant) {
        this.isWarrant = isWarrant;
        columnNameList = isWarrant ? warTranColNameList : cbbcTranColNameList;
        this.setText();
    }

    public DataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(DataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    /**
     * Accord to current language getting column name.
     */
    public void setText() {
        String empty = ResManager.getText("TurnoverScreen.empty");
        String code = ResManager.getText("TurnoverScreen.code");
        String realtedAsset = ResManager.getText("TurnoverScreen.relatedAsset");
        String callTurnover = ResManager.getText("MedTurnoverScreen.callTurnover");
        String putTurnover = ResManager.getText("MedTurnoverScreen.putTurnover");
        String bullTurnover = ResManager.getText("MedTurnoverScreen.bullTurnover");
        String bearTurnover = ResManager.getText("MedTurnoverScreen.bearTurnover");
        String allTurnover = ResManager.getText("MedTurnoverScreen.allTurnover");

        /* Warrant columns */
        warTranColNameList.clear();
        warTranColNameList.add(empty);
        warTranColNameList.add(code);
        warTranColNameList.add(realtedAsset);
        warTranColNameList.add(callTurnover);
        warTranColNameList.add(putTurnover);
        warTranColNameList.add(allTurnover);
        warTranColNameList.add(empty);

        /* CBBC columns */
        cbbcTranColNameList.clear();
        cbbcTranColNameList.add(empty);
        cbbcTranColNameList.add(code);
        cbbcTranColNameList.add(realtedAsset);
        cbbcTranColNameList.add(bullTurnover);
        cbbcTranColNameList.add(bearTurnover);
        cbbcTranColNameList.add(allTurnover);
        cbbcTranColNameList.add(empty);

        this.fireTableCellUpdated(-1, -1);
    }

    public String getColumnName(int i) {
        return columnNameList.get(i);
    }

    public int getColumnCount() {
        return columnNameList.size();
    }

    public int getRowCount() {
        if (dataAccess.getDataList() != null) {
            int size = dataAccess.getDataList().size();
            if (size < 19)
                return 19;
            else
                return dataAccess.getDataList().size();
        } else {
            return 19;
        }
    }

    public Object getValueAt(int rowIndex, int columnIndex) {

        if (rowIndex >= 0) {
            StockInfo info = dataAccess.getData(rowIndex);

            if (info != null) {
                Long allTurnover = isWarrant ? info.getWarAllTurnover() : info.getCbbcAllTurnover();
                if ((allTurnover == null) || (allTurnover <= 0)) {
                    if (info.getCode().matches("[0-9]+")) {
                        return "";
                    }
                }

                switch (columnIndex) {
                case 1: {
                    String code = info.getCode();
                    if (code != null) {
                        if (code.matches("[0-9]+")) {
                            return Util.formatCode(code);
                        } else {
                            return code.substring(code.indexOf(".") + 1);
                        }
                    } else {
                        return "";
                    }
                }
                case 2: {
                    return this.getSecName(info);
                }
                case 3: {
                    Long value = isWarrant ? info.getCallTurnover() : info.getBullTurnover();
                    return Util.bigNumVolumeFormat(value);
                }
                case 4: {
                    Long value = isWarrant ? info.getPutTurnover() : info.getBearTurnover();
                    return Util.bigNumVolumeFormat(value);
                }
                case 5: {
                    Long value = isWarrant ? info.getWarAllTurnover() : info.getCbbcAllTurnover();
                    return Util.bigNumVolumeFormat(value);
                }
                default:
                    return "";
                }
            } else
                return "";
        } else
            return "";
    }

    private String getSecName(StockInfo info) {
        int currLang = ResManager.getLanguage();
        String secName = null;
        switch (currLang) {
        case ResManager.ENG: {
            // secName = info.getEnName();

            String code = info.getCode();
            if ((code != null) && (!code.matches("[0-9]+"))) {
                secName = code.substring(code.indexOf(".") + 1);
            } else {
                secName = info.getEnName();
            }
            break;
        }
        case ResManager.SC:
            secName = info.getScName();
            break;
        case ResManager.TC:
            secName = info.getTcName();
            break;
        default:
            secName = info.getTcName();
            break;
        }
        return secName;
    }
}