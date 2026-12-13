package com.etnet.ui.limitalarm.report;

import java.text.DecimalFormat;

import javax.swing.table.AbstractTableModel;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.limitalarm.report.bean.LimitAlarmReport;
import com.etnet.ui.limitalarm.report.bean.LimitAlarmReportDataAccess;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

public class LimitAlarmReportTabelModel extends AbstractTableModel {
    LimitAlarmReportDataAccess dataAccess;

    final String[] columnNames = { "", "", "", "", "" };

    private static DecimalFormat bigNumFormater = new DecimalFormat("####0.000");
    public static final DecimalFormat priceFormater = new DecimalFormat("###,###");
    public static final DecimalFormat priceFormater1 = new DecimalFormat("###,###.000");
    private static final DecimalFormat doubleFormat = new DecimalFormat("0.000");
    private static final DecimalFormat codeFormat = new DecimalFormat("00000");

    public LimitAlarmReportDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(LimitAlarmReportDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public int getColumnCount() {
        return columnNames.length;
    }

    public int getRowCount() {
        if (dataAccess != null) {
            int rowCount = dataAccess.getRowCount();
            if (rowCount < 50)
                return 50;
            else
                return rowCount;
        }
        return 50;
    }

    public boolean isCellEditable(int row, int col) {
        return false;
    }

    public String getColumnName(int i) {
        return columnNames[i];
    }

    public static int getValueDecimal(String code) {
        int deci = 3;
        IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(code);
        if (StaticDataController.isAShareCode(code)) {
            deci = 2;
        } else if (struct != null) {
            if (struct.getType() == 2) {
                deci = 2;
            } else {
                Integer tempDeci = IndexFutureUtil.getFutureDecimal(IndexFutureUtil.getIndexFutRealCode(struct));
                if (tempDeci != null) {
                    deci = tempDeci;
                }
            }
        }
        return deci;
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (dataAccess != null) {
            LimitAlarmReport info = dataAccess.getData(rowIndex);
            if (info != null) {
                int deci = getValueDecimal(info.getCode());
                switch (columnIndex) {
                case 0:
                    return info.getTime();
                case 1:
                    if (StaticDataController.isAShareCode(info.getCode())) {
                        return Util.getDisplayTypeWhenAShare(info.getCode())
                                + Util.formatAShareCodeAddZero(info.getCode());
                    } else if (Util.validateCode(info.getCode())) {
                        return codeFormat.format(Integer.valueOf(info.getCode()).intValue());
                    } else {
                        return info.getCode();
                    }
                case 2:
                    if (Util.validateCode(info.getCode()) || StaticDataController.isAShareCode(info.getCode())) {
                        if (ResManager.getLanguage() == ResManager.TC) {
                            return Util.getSecName(Util.formatAShareCode(info.getCode()), ResManager.TC);
                        } else if (ResManager.getLanguage() == ResManager.SC) {
                            return Util.getSecName(Util.formatAShareCode(info.getCode()), ResManager.SC);
                        } else if (ResManager.getLanguage() == ResManager.ENG) {
                            return Util.getSecName(Util.formatAShareCode(info.getCode()), ResManager.ENG);
                        }
                    } else if (IndexFutureUtil.containDisplayCodeOrRealCode(info.getCode())) {
                        IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(info.getCode());
                        if (struct != null) {
                            return struct.getName();
                        }
                    }
                    return null;
                case 3:
                    return info.getAlarmTypeStringValue();
                case 4:
                    if (info.getAlarmTypeID() == LimitAlarmReport.Alarm_Type_Volume) {
                        return Util.bigNumVolumeFormatEx((info.getVolume()));
                    } else if (info.getAlarmTypeID() == LimitAlarmReport.Alarm_Type_Quantity_Last) {
                        return Util.bigNumVolumeFormatEx(info.getQuantityLast());
                    } else if (info.getAlarmTypeID() == LimitAlarmReport.Alarm_Type_Change_Call_Price) {
                        return Util.highAccuracyPercentFormat(info.getChange2CallPrice(), 3, false, true);
                    } else if (info.getAlarmTypeID() == LimitAlarmReport.Alarm_Type_Change) {
                        return Util.highAccuracyFormat(info.getChange(), deci);
                    } else if (info.getAlarmTypeID() == LimitAlarmReport.Alarm_Type_Change_Percent) {
                        return Util.highAccuracyFormat(info.getPercentChange(), 3) + "%";
                    } else if (info.getAlarmTypeID() == LimitAlarmReport.Alarm_Type_Turnover) {
                        return Util.bigNumVolumeFormatEx(info.getTurnover());
                    } else if (info.getAlarmTypeID() == LimitAlarmReport.Alarm_Type_MaxLast) {
                        return Util.highAccuracyFormat(info.getMaxLast(), deci);
                    } else if (info.getAlarmTypeID() == LimitAlarmReport.Alarm_Type_MinLast) {
                        return Util.highAccuracyFormat(info.getMinLast(), deci);
                    }
                    return Util.highAccuracyFormat(info.getPrice(), deci);
                }
            }
        }
        return null;
    }

    public void setText() {
        columnNames[0] = ResManager.getText("LimitAlarm.report_tableTime");
        columnNames[1] = ResManager.getText("LimitAlarm.report_tableCode");
        columnNames[2] = ResManager.getText("LimitAlarm.report_tableName");
        columnNames[3] = ResManager.getText("LimitAlarm.report_tableType");
        columnNames[4] = ResManager.getText("LimitAlarm.report_tableValue");
    }

}
