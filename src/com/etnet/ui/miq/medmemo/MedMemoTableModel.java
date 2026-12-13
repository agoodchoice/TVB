package com.etnet.ui.miq.medmemo;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.etnet.ui.ResManager;
import com.etnet.ui.memo.bean.DataAccess;
import com.etnet.ui.memo.bean.Info;
import com.etnet.ui.translog.Util;

public class MedMemoTableModel extends AbstractTableModel {
    private List<String> columnNameList = new ArrayList<String>();
    private DataAccess dataAccess;
    private int type = MiqMemoScreen.CALLING_CBBC_TAG;
    private static final String BLANK_STRING = "  ";

    public MedMemoTableModel(int type) {
        this.type = type;
    }

    public DataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(DataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public void resetData() {
        this.fireTableDataChanged();
    }

    public String getColumnName(int i) {
        return columnNameList.get(i);
    }

    public int getColumnCount() {
        return columnNameList.size();
    }

    public int getRowCount() {

        if (dataAccess != null) {
            return dataAccess.getDataList().size();
        } else {
            return 0;
        }
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex >= 0) {
            Info info = dataAccess.getData(rowIndex);
            if (info != null) {
                switch (type) {
                case MiqMemoScreen.CALLING_CBBC_TAG:
                    return this.getCallingCBBCValue(columnIndex, info);
                case MiqMemoScreen.CALLED_CBBC_TAG:
                    return this.getCalledCBBCValue(columnIndex, info);
                case MiqMemoScreen.EXPIRING_CBBC_TAG:
                    return this.getExpiringCBBCValue(columnIndex, info);
                case MiqMemoScreen.NEW_LISTING_CBBC_TAG:
                    return this.getNewListingCBBCValue(columnIndex, info);
                case MiqMemoScreen.EXPIRING_WAR_TAG:
                    return this.getExpiringWarValue(columnIndex, info);
                case MiqMemoScreen.NEW_LISTING_WAR_TAG:
                    return this.getNewListingWarValue(columnIndex, info);
                }
            }
            return "";
        } else
            return "";

    }

    private String getCallingCBBCValue(int columnIndex, Info info) {
        switch (columnIndex) {
        case 0:
            // return BLANK_STRING + Util.formatCode(info.getCode());
            return Util.formatCode(info.getCode());
        case 1:
            return info.getName();
        case 2:
            return Util.getWarCBBCTypeValue(info.getType());
        case 3:
            return info.getUnderlyingInfo().getName();
        case 4:
            return Util.priceFormat(info.getExercisePrice(), 3);
        case 5:
            // return Util.priceFormat(info.getUnderlyingInfo().getNominal(), 3);
            return Util.priceFormat(info.getCallPrice(), 3);
        case 6:
            return Util.priceFormat(info.getChgToCallPrice(), 3);
        case 7:
            return Util.priceFormat(info.getPerChgToCallPrice(), 3) + BLANK_STRING;
            // case 8:
        default:
            return "";
        }
    }

    private String getCalledCBBCValue(int columnIndex, Info info) {
        switch (columnIndex) {
        case 0:
            // return BLANK_STRING + Util.formatCode(info.getCode());
            return Util.formatCode(info.getCode());
        case 1:
            return info.getName();
        case 2:
            return Util.getWarCBBCTypeValue(info.getType());
        case 3:
            return Util.priceFormat(info.getExercisePrice(), 3);
        case 4:
            return Util.priceFormat(info.getCallPrice(), 3) + BLANK_STRING;
        default:
            return "";
        }
    }

    private String getExpiringCBBCValue(int columnIndex, Info info) {
        switch (columnIndex) {
        case 0:
            // return BLANK_STRING + Util.formatCode(info.getCode());
            return Util.formatCode(info.getCode());
        case 1:
            return info.getName();
        case 2:
            return Util.getWarCBBCTypeValue(info.getType());
        case 3:
            return info.getLastTranDay();
        case 4:
            return Util.priceFormat(info.getExercisePrice(), 3);
        case 5:
            return Util.priceFormat(info.getCallPrice(), 3);
        case 6:
            return Util.priceFormat(info.getGRatio(), 3) + BLANK_STRING;
        default:
            return "";
        }
    }

    private String getNewListingCBBCValue(int columnIndex, Info info) {
        switch (columnIndex) {
        case 0:
            // return BLANK_STRING + Util.formatCode(info.getCode());
            return Util.formatCode(info.getCode());
        case 1:
            return info.getName();
        case 2:
            return Util.getWarCBBCTypeValue(info.getType());
        case 3:
            // return Util.bigNumVolumeFormatToM(info.getIssueQty());
            return trimUnitM(Util.bigNumVolumeFormatToM(info.getIssueQty()));
        case 4:
            return Util.priceFormat(info.getIssuePrice(), 3);
        case 5:
            return Util.priceFormat(info.getExercisePrice(), 3);
        case 6:
            return Util.priceFormat(info.getERatio(), 3) + BLANK_STRING;
        default:
            return "";
        }
    }

    private String getExpiringWarValue(int columnIndex, Info info) {
        switch (columnIndex) {
        case 0:
            // return BLANK_STRING + Util.formatCode(info.getCode());
            return Util.formatCode(info.getCode());
        case 1:
            return info.getName();
        case 2:
            return Util.getWarCBBCTypeValue(info.getType());
        case 3:
            return info.getLastTranDay();
        case 4:
            return Util.priceFormat(info.getExercisePrice(), 3);
        case 5:
            return Util.priceFormat(info.getPerIV(), 3);
        case 6:
            return Util.priceFormat(info.getPerMoneyness(), 3) + BLANK_STRING;
        default:
            return "";
        }
    }

    private String getNewListingWarValue(int columnIndex, Info info) {
        switch (columnIndex) {
        case 0:
            // return BLANK_STRING + Util.formatCode(info.getCode());
            return Util.formatCode(info.getCode());
        case 1:
            return info.getName();
        case 2:
            return Util.getWarCBBCTypeValue(info.getType());
        case 3:
            // return Util.bigNumVolumeFormatToM(info.getIssueQty());
            return trimUnitM(Util.bigNumVolumeFormatToM(info.getIssueQty()));
        case 4:
            return Util.priceFormat(info.getExercisePrice(), 3);
        case 5:
            return Util.priceFormat(info.getERatio(), 3) + BLANK_STRING;
        default:
            return "";
        }
    }

    private String trimUnitM(String value) {
        String txt = "";
        if ((value != null) && (value.trim().length() > 0)) {
            int pos = value.indexOf('M');
            if (pos >= 1) {
                txt = value.substring(0, pos);
            }
        }
        return txt;
    }

    public void setText() {
        columnNameList.clear();
        switch (type) {
        case MiqMemoScreen.CALLING_CBBC_TAG:
            // columnNameList.add(BLANK_STRING + ResManager.getText("MemoScreen.Code"));
            columnNameList.add(ResManager.getText("MemoScreen.Code"));
            columnNameList.add(ResManager.getText("MemoScreen.Name"));
            columnNameList.add(ResManager.getText("MemoScreen.Type"));
            columnNameList.add(ResManager.getText("MemoScreen.Underlying"));
            columnNameList.add(ResManager.getText("MemoScreen.ExercisePrice"));
            columnNameList.add(ResManager.getText("MemoScreen.CallPrice"));
            columnNameList.add(ResManager.getText("MemoScreen.ChgToCallPrice"));
            columnNameList.add(ResManager.getText("MemoScreen.PerChgToCallPrice") + BLANK_STRING);
            // columnNameList.add(ResManager.getText("MemoScreen.UnderlyingLast"));
            break;
        case MiqMemoScreen.CALLED_CBBC_TAG:
            // columnNameList.add(BLANK_STRING + ResManager.getText("MemoScreen.Code"));
            columnNameList.add(ResManager.getText("MemoScreen.Code"));
            columnNameList.add(ResManager.getText("MemoScreen.Name"));
            columnNameList.add(ResManager.getText("MemoScreen.Type"));
            columnNameList.add(ResManager.getText("MemoScreen.ExercisePrice"));
            columnNameList.add(ResManager.getText("MemoScreen.CallPrice") + BLANK_STRING);
            break;
        case MiqMemoScreen.EXPIRING_CBBC_TAG:
            // columnNameList.add(BLANK_STRING + ResManager.getText("MemoScreen.Code"));
            columnNameList.add(ResManager.getText("MemoScreen.Code"));
            columnNameList.add(ResManager.getText("MemoScreen.Name"));
            columnNameList.add(ResManager.getText("MemoScreen.Type"));
            columnNameList.add(ResManager.getText("MemoScreen.LastTranDay"));
            columnNameList.add(ResManager.getText("MemoScreen.ExercisePrice"));
            columnNameList.add(ResManager.getText("MemoScreen.CallPrice"));
            columnNameList.add(ResManager.getText("MemoScreen.GearingRatio") + BLANK_STRING);
            break;
        case MiqMemoScreen.NEW_LISTING_CBBC_TAG:
            // columnNameList.add(BLANK_STRING + ResManager.getText("MemoScreen.Code"));
            columnNameList.add(ResManager.getText("MemoScreen.Code"));
            columnNameList.add(ResManager.getText("MemoScreen.Name"));
            columnNameList.add(ResManager.getText("MemoScreen.Type"));
            columnNameList.add(ResManager.getText("MemoScreen.IssueVolume"));
            columnNameList.add(ResManager.getText("MemoScreen.IssuePrice"));
            columnNameList.add(ResManager.getText("MemoScreen.ExercisePrice"));
            columnNameList.add(ResManager.getText("MemoScreen.ShareRatio") + BLANK_STRING);
            break;
        case MiqMemoScreen.EXPIRING_WAR_TAG:
            // columnNameList.add(BLANK_STRING + ResManager.getText("MemoScreen.Code"));
            columnNameList.add(ResManager.getText("MemoScreen.Code"));
            columnNameList.add(ResManager.getText("MemoScreen.Name"));
            columnNameList.add(ResManager.getText("MemoScreen.Type"));
            columnNameList.add(ResManager.getText("MemoScreen.LastTranDay"));
            columnNameList.add(ResManager.getText("MemoScreen.ExercisePrice"));
            columnNameList.add(ResManager.getText("MemoScreen.IV"));
            columnNameList.add(ResManager.getText("MemoScreen.Moneyness") + BLANK_STRING);
            break;
        case MiqMemoScreen.NEW_LISTING_WAR_TAG:
            // columnNameList.add(BLANK_STRING + ResManager.getText("MemoScreen.Code"));
            columnNameList.add(ResManager.getText("MemoScreen.Code"));
            columnNameList.add(ResManager.getText("MemoScreen.Name"));
            columnNameList.add(ResManager.getText("MemoScreen.Type"));
            columnNameList.add(ResManager.getText("MemoScreen.IssueVolume"));
            columnNameList.add(ResManager.getText("MemoScreen.ExercisePrice"));
            columnNameList.add(ResManager.getText("MemoScreen.ShareRatio") + BLANK_STRING);
            break;
        }

        this.fireTableRowsUpdated(-1, -1);
    }
}
