package com.etnet.ui.limitalarm.setup;

import java.awt.Font;
import java.text.DecimalFormat;
import java.util.List;

import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.table.AbstractTableModel;

import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.limitalarm.report.LimitAlarmReportTabelModel;
import com.etnet.ui.limitalarm.setup.bean.LimitAlarmConfig;
import com.etnet.ui.limitalarm.setup.bean.LimitAlarmSetupDataAccess;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

public class LimitAlarmSetupTabelModel extends AbstractTableModel {
    LimitAlarmSetupDataAccess dataAccess;
    JTable table;
    final String[] columnNames = { "", "", "", "", "", "", "", " ", "", "", "","", "" };
    private DecimalFormat codeFormat = new DecimalFormat("00000");
    private LimitAlarmSetupPanel limitAlarmSetupPanel;
    // static int MaxShortValue = 1000000;
    static int MaxShortValue = 100000; // 12345 is valid,
    // static Long MaxLongValue = 10000000000000L; //14 digits
    static Long MaxLongValue = 1000000000000L; // 12 digits allowed
    // static Double CBBCMaxValue = 9999999999.999;
    static Double CBBCMaxValue = 10000000.000; // 7 digits allowed
    public static int MAX_ROW = 50;
    static double autoResizeRatio = IQController.monitorRatio;
    static {
        MAX_ROW = Parameters.limitAlarmRecords;
    }

    public LimitAlarmSetupTabelModel(LimitAlarmSetupPanel limitAlarmSetupPanel) {
        this.limitAlarmSetupPanel = limitAlarmSetupPanel;
    }

    public LimitAlarmSetupDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(LimitAlarmSetupDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public int getColumnCount() {
        return columnNames.length;
    }

    public int getRowCount() {
        int rows = (dataAccess != null) ? (dataAccess.getRowCount() + 1) : 1;
        if (rows > MAX_ROW) {
            rows = MAX_ROW;
        }
        return rows;
    }

    public boolean isCellEditable(int row, int col) {
        if ((col == 1) || (col == 12)) {
            return false;
        }
        LimitAlarmConfig.CodeConfig info = dataAccess.getViewRowValue(row);
        if (info != null) {
            String code = info.getCode();
            int secType = Util.getSecType(code);
            if ((secType == DataLoadScreen.SEC_TYPE_WARR || secType == DataLoadScreen.SEC_ASHARE || secType == DataLoadScreen.SEC_TYPE_STOCK)
                    && col == 11) {
                return false;
            } else if (IndexFutureUtil.containDisplayCodeOrRealCode(code)) {
                if (IndexFutureUtil.displayCode2IndexFutStruct(info.getCode()).getType() == 2) {
                    if (col == 2 || col == 3 || col == 6 || col == 10 || col == 11) { // index
                        return false;
                    } else {
                        return true;
                    }
                } else if (col == 7 || col == 10 || col == 11) { // future
                    return false;
                }
            }
        }
        return true;
    }

    static boolean warnedWhenLastEdit = false;

    public void setValueAt(Object value, int row, int column) {
        warnedWhenLastEdit = false;
        if (row >= 0) {
            LimitAlarmConfig.CodeConfig info = dataAccess.getViewRowValue(row);
            if (info == null) {
                info = new LimitAlarmConfig.CodeConfig();
            } else {
                if (!Util.checkCodeIfHaveRightToRequest(info.getCode()) && column > 0) {
                    return;
                }
            }

            String str = String.valueOf(value);
            str = str.trim();
            int deci = 3;
            if (info.getCode() != null) {
                deci = LimitAlarmReportTabelModel.getValueDecimal(info.getCode());
            }
            switch (column) {
            case 0: {
                String newStr = str;
                if (isEmptyStr(newStr) || newStr == null) {
                    if (isEmptyStr(info.getCode()) || newStr == null) {
                        return;
                    }
                    warnedWhenLastEdit = true;
                    return;
                }
                // if code not change, do not operation.
                if (newStr.equals(Util.getDisCode(info.getCode()))) {
                    return;
                }
                if (!StaticDataController.isAShareCode(newStr)) {
                    newStr = Util.codeTrim(newStr);
                }
                // check code if valid
                if (!StaticDataController.isValidSecCode(newStr)
                        && !(IndexFutureUtil.containDisplayCodeOrRealCode(newStr) && Util.limitAlarmWithIndexFut())) {
                    showMessage(warning_invalid_code);
                    return;
                }
                // if input code exist.
                newStr = Util.formatAShareCode(newStr);
                if (dataAccess.isViewExisted(newStr)) {
                    String msg = ResManager.getText("LimitAlarm.setup_tableWarnCodeAlreadyExisted");
                    showMessage(msg.replaceAll("@Sec Code@", Util.getDisCode(newStr)));
                    this.limitAlarmSetupPanel.fireExistHandler();
                    return;
                }
                // add a new code.

                // if input newStr is index or future real code, change to it's display code.
                if (IndexFutureUtil.realCode2DisplayCode(newStr) != null) {
                    newStr = IndexFutureUtil.realCode2DisplayCode(newStr);
                }
                info.setCode(newStr);
                info.clearDataByChangeCode();
                List<LimitAlarmConfig.CodeConfig> list = dataAccess.getViewConfigList();
                if ((list != null) && (!list.contains(info))) {
                    list.add(info);
                    this.fireTableRowsUpdated(row, row);
                    if (list.size() < MAX_ROW) {
                        this.fireTableRowsInserted(list.size(), list.size());
                    }
                }
                break;
            }
            case 2: {
                if (info.getCode() == null) {
                    return;
                }
                if (isEmptyStr(str)) {
                    info.setBid(null);
                    break;
                }
                if (Util.validateDouble(str, true, false) < 0) {
                    showMessage(warning_invalid_value);
                    return;
                }
                double newValue = Double.parseDouble(str);
                if (equalsDouble(info.getBid(), newValue)) {
                    return;
                }
                if ((Double.valueOf(str) >= MaxShortValue)) {
                    showMessage(warning_invalid_value);
                    return;
                }
                if (!Util.validateCode(info.getCode()) && !StaticDataController.isAShareCode(info.getCode())
                        && StaticDataController.isValidSecCode(info.getCode())) { // is index code
                    showMessage(warning_not_index);
                    return;
                }
                info.setBid(Double.parseDouble(Util.highAccuracyFormat(newValue, deci)));
                break;
            }
            case 3: {
                if (info.getCode() == null) {
                    return;
                }
                if (isEmptyStr(str)) {
                    info.setAsk(null);
                    break;
                }
                if (Util.validateDouble(str, true, false) < 0) {
                    showMessage(warning_invalid_value);
                    return;
                }
                double newValue = Double.parseDouble(str);
                if (equalsDouble(info.getAsk(), newValue)) {
                    return;
                }
                if ((Double.valueOf(str) >= MaxShortValue)) {
                    showMessage(warning_invalid_value);
                    return;
                }
                if (!Util.validateCode(info.getCode()) && !StaticDataController.isAShareCode(info.getCode())
                        && StaticDataController.isValidSecCode(info.getCode())) { // is index code
                    showMessage(warning_not_index);
                    return;
                }
                info.setAsk(Double.parseDouble(Util.highAccuracyFormat(newValue, deci)));
                break;
            }
            case 4: {
                if (info.getCode() == null) {
                    return;
                }
                if (isEmptyStr(str)) {
                    info.setChange(null);
                    break;
                }
                if (Util.validateDouble(str, true, true) < 0) {
                    showMessage(warning_invalid_value);
                    return;
                }
                double newValue = Double.parseDouble(str);
                if (equalsDouble(info.getChange(), newValue)) {
                    return;
                }
                if ((Math.abs(Double.valueOf(str)) >= MaxShortValue)) {
                    showMessage(warning_invalid_value);
                    return;
                }
                info.setChange(Double.parseDouble(Util.highAccuracyFormat(newValue, deci)));
                break;
            }
            case 5: {
                if (info.getCode() == null) {
                    return;
                }
                if (isEmptyStr(str)) {
                    info.setPercentChange(null);
                    break;
                }
                if (Util.validateDouble(str, true, true) < 0) {
                    showMessage(warning_invalid_value);
                    return;
                }
                double newValue = Double.parseDouble(str);
                if (equalsDouble(info.getPercentChange(), newValue)) {
                    return;
                }
                if ((Math.abs(Double.valueOf(str)) >= MaxShortValue)) {
                    showMessage(warning_invalid_value);
                    return;
                }
                info.setPercentChange(Double.parseDouble(Util.highAccuracyFormat(newValue, 3)));
                break;
            }
            case 6: {
                if (info.getCode() == null) {
                    return;
                }
                if (isEmptyStr(str)) {
                    info.setVolume(null);
                    break;
                }
                if (Util.validateLong(str, true, false) < 0) {
                    showMessage(warning_invalid_value);
                    return;
                }
                long newValue = Long.parseLong(str);
                if (equalsLong(info.getVolume(), newValue)) {
                    return;
                }
                if (newValue >= MaxLongValue) {
                    showMessage(warning_invalid_value);
                    return;
                }
                if (!Util.validateCode(info.getCode()) && !StaticDataController.isAShareCode(info.getCode())
                        && StaticDataController.isValidSecCode(info.getCode())) { // is index code
                    showMessage(warning_not_index);
                    return;
                }
                info.setVolume(newValue);
                break;
            }
            case 7: {
                if (info.getCode() == null) {
                    return;
                }
                if (isEmptyStr(str)) {
                    info.setTurnover(null);
                    break;
                }
                // 123456789012 need allow and display well
                if (Util.validateLong(str, true, false) < 0) {
                    showMessage(warning_invalid_value);
                    return;
                }
                long newValue = Long.parseLong(str);
                if (equalsLong(info.getTurnover(), newValue)) {
                    return;
                }
                if (newValue >= MaxLongValue) {
                    showMessage(warning_invalid_value);
                    return;
                }
                info.setTurnover(newValue);
                break;
            }
            case 8: {
                if (info.getCode() == null) {
                    return;
                }
                if (isEmptyStr(str)) {
                    info.setMaxLast(null);
                    break;
                }
                if (Util.validateDouble(str, true, false) < 0) {
                    showMessage(warning_invalid_value);
                    return;
                }
                double newValue = Double.parseDouble(str);
                if (equalsDouble(info.getMaxLast(), newValue)) {
                    return;
                }
                if (newValue >= MaxShortValue) {
                    showMessage(warning_invalid_value);
                    return;
                }
                info.setMaxLast(Double.parseDouble(Util.highAccuracyFormat(newValue, deci)));
                break;

            }
            case 9: {
                if (info.getCode() == null) {
                    return;
                }
                if (isEmptyStr(str)) {
                    info.setMinLast(null);
                    break;
                }
                if (Util.validateDouble(str, true, false) < 0) {
                    showMessage(warning_invalid_value);
                    return;
                }
                double newValue = Double.parseDouble(str);
                if (equalsDouble(info.getMinLast(), newValue)) {
                    return;
                }
                if (newValue >= MaxShortValue) {
                    showMessage(warning_invalid_value);
                    return;
                }
                info.setMinLast(Double.parseDouble(Util.highAccuracyFormat(newValue, deci)));
                break;

            }
            case 10: {
                if (info.getCode() == null) {
                    return;
                }
                if (isEmptyStr(str)) {
                    info.setQuantityLast(null);
                    break;
                }
                if (Util.validateLong(str, true, false) < 0) {
                    showMessage(warning_invalid_value);
                    return;
                }
                long newValue = Long.parseLong(str);
                if (equalsLong(info.getQuantityLast(), newValue)) {
                    return;
                }
                if (newValue >= MaxLongValue) {
                    showMessage(warning_invalid_value);
                    return;
                }
                if (IndexFutureUtil.containDisplayCodeOrRealCode(info.getCode())) { // is index code
                    showMessage(warning_not_index_future);
                    return;
                }
                info.setQuantityLast(newValue);
                break;
            }
            case 11: {
                if (info.getCode() == null) {
                    return;
                }
                if (isEmptyStr(str)) {
                    info.setChange2CallPrice(null);
                    break;
                }
                int typeId = DataLoadScreen.getCBBCType(info.getCode());
                if (typeId != DataLoadScreen.SEC_TYPE_BEAR && typeId != DataLoadScreen.SEC_TYPE_BEAR_N
                        && typeId != DataLoadScreen.SEC_TYPE_BEAR_R && typeId != DataLoadScreen.SEC_TYPE_BULL
                        && typeId != DataLoadScreen.SEC_TYPE_Bull_N && typeId != DataLoadScreen.SEC_TYPE_Bull_R) {
                    showMessage(warning_not_bear_bull);
                    return;
                }
                if (Util.validateDouble(str, true, true) < 0) {
                    showMessage(warning_invalid_value);
                    return;
                }
                double newValue = Double.parseDouble(str);
                if (equalsDouble(info.getChange2CallPrice(), newValue)) {
                    return;
                }
                if ((Math.abs(Double.valueOf(str)) >= CBBCMaxValue)) {
                    showMessage(warning_invalid_value);
                    return;
                }
                info.setChange2CallPrice(Math.abs(newValue));
                break;
            }
            }

            dataAccess.modiCodeConfig(info);
            fireTableRowsUpdated(row, row);
        }
    }

    public static void showMessage(String message) {
        warnedWhenLastEdit = true;
        String[] options = { ResManager.getText("ConfirmDialog.Ok") };
        String title = ResManager.getText("ConfirmDialog.Message");
        Util.showMessageDialog(null, message);

    }

    public boolean isWarnedWhenLastEdit() {
        return warnedWhenLastEdit;
    }

    public boolean isEmptyStr(String str) {
        return str == null || str.trim().equals("");
    }

    public boolean equalsStr(String str1, String str2) {
        if (str1 == null) {
            return str2 == null;
        }
        return str1.equals(str2);
    }

    public boolean equalsDouble(Double d1, Double d2) {
        if (d1 == null) {
            return d2 == null;
        }
        if (d2 == null) {
            return false;
        }
        return d1.doubleValue() == d2.doubleValue();
    }

    public boolean equalsLong(Long d1, Long d2) {
        if (d1 == null) {
            return d2 == null;
        }
        if (d2 == null) {
            return false;
        }
        return d1.doubleValue() == d2.doubleValue();
    }

    public String getColumnName(int i) {
        return columnNames[i];
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (dataAccess != null) {
            LimitAlarmConfig.CodeConfig info = dataAccess.getViewRowValue(rowIndex);
            if (info != null) {
                if (!Util.checkCodeIfHaveRightToRequest(info.getCode())) {
                    if (columnIndex == 0) {
                        return Util.getDisCode(info.getCode());
                    } else if (columnIndex != 12) {
                        return null;
                    }
                }
                int deci = LimitAlarmReportTabelModel.getValueDecimal(info.getCode());
                switch (columnIndex) {
                case 0:
                    return Util.getDisCode(info.getCode());
                case 1:
                    String code = info.getCode();
                    if (code == null) {
                        return null;
                    }
                    if ((Util.validateCode(code) && StaticDataController.isValidSecCode(code))
                            || StaticDataController.isAShareCode(code)) {
                        if (ResManager.getLanguage() == ResManager.TC) {
                            return Util.getSecName(code, ResManager.TC);
                        } else if (ResManager.getLanguage() == ResManager.SC) {
                            return Util.getSecName(code, ResManager.SC);
                        } else if (ResManager.getLanguage() == ResManager.ENG) {
                            return Util.getSecName(code, ResManager.ENG);
                        }
                    } else if (IndexFutureUtil.containDisplayCodeOrRealCode(info.getCode())) {
                        IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(info.getCode());
                        if (struct != null) {
                            return struct.getName();
                        }
                    }
                    return null;
                case 2:
                    return Util.highAccuracyFormat(info.getBid(), deci);
                case 3:
                    return Util.highAccuracyFormat(info.getAsk(), deci);
                case 4:
                    return Util.highAccuracyFormat(info.getChange(), deci);
                case 5:
                    return Util.highAccuracyPercentFormat(info.getPercentChange(), 3);
                case 6:
                    return info.getVolume();
                case 7:
                    return info.getTurnover() == null ? null : info.getTurnover();
                case 8:
                    if (info.getMaxLast() != null) {
                        return Util.highAccuracyFormat(info.getMaxLast(), deci);
                    }
                    return null;
                case 9:
                    if (info.getMinLast() != null) {
                        return Util.highAccuracyFormat(info.getMinLast(), deci);
                    }
                    return null;
                case 10:
                    return info.getQuantityLast();
                case 11:
                    return info.getChange2CallPrice();
                case 12: {
                    String result = null;
                    if (info != null && info.getCode() != null) {
                        result = "";
                    }
                    return result;
                }
                }
            }
        }
        return null;
    }

    public JTable getTable() {
        return table;
    }

    public void setTable(JTable table) {
        this.table = table;
    }

    private String confirm_del;
    private String confirm_dialog_title;
    private String warning_invalid_code;
    private String warning_invalid_value;
    private String warning_not_bear_bull;
    private String warning_code_existed;
    private String warning_not_index;
    private String warning_not_index_future;

    public void setText() {
        columnNames[0] = ResManager.getText("LimitAlarm.setup_tableCode");
        columnNames[1] = ResManager.getText("LimitAlarm.setup_tableName");
        columnNames[2] = ResManager.getText("LimitAlarm.setup_tableBid");
        columnNames[3] = ResManager.getText("LimitAlarm.setup_tableAsk");
        columnNames[4] = ResManager.getText("LimitAlarm.setup_tableChg");
        columnNames[5] = ResManager.getText("LimitAlarm.setup_tablePctChg");
        columnNames[6] = ResManager.getText("LimitAlarm.setup_tableVolume");
        columnNames[7] = ResManager.getText("LimitAlarm.setup_tableTurnover");
        columnNames[8] = ResManager.getText("LimitAlarm.setup_tableMaxLast");
        columnNames[9] = ResManager.getText("LimitAlarm.setup_tableMinLast");
        columnNames[10] = ResManager.getText("LimitAlarm.setup_tableTransQuantity");
        columnNames[11] = ResManager.getText("LimitAlarm.setup_tableCallPriceChg");
        columnNames[12] = ResManager.getText("LimitAlarm.setup_tableDelete");

        confirm_del = ResManager.getText("LimitAlarm.setup_tableCfmMsgDel");
        confirm_dialog_title = ResManager.getText("LimitAlarm.setup_tableCfmTitle");
        warning_invalid_code = ResManager.getText("LimitAlarm.setup_tableWarnInvalidCode");
        warning_invalid_value = ResManager.getText("LimitAlarm.setup_tableWarnInvalidValue");
        warning_not_index = ResManager.getText("LimitAlarm.setup_tableWarnIndex");
        warning_not_bear_bull = ResManager.getText("LimitAlarm.setup_tableWarnNotBearBull");
        warning_code_existed = ResManager.getText("LimitAlarm.setup_tableWarnCodeAlreadyExisted");
        warning_not_index_future = ResManager.getText("LimitAlarm.setup_tableWarnIndex");
    }

}
