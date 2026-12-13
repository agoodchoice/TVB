package com.etnet.ui.futures.futurespricedepth;

import javax.swing.table.AbstractTableModel;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.futures.futurespricedepth.bean.DepthDataAccess;
import com.etnet.ui.futures.futuresquotation.bean.QuotationInfo;
import com.etnet.ui.translog.Util;

public class EasTableModel extends AbstractTableModel {
    String[] columnNames_B = new String[14];
    DepthDataAccess dataAccess;

    public EasTableModel() {
        setText();
    }

    public DepthDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(DepthDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public int getColumnCount() {
        return 14;
    }

    public String getColumnName(int i) {
        return columnNames_B[i];
    }

    public int getRowCount() {

        if (dataAccess != null && dataAccess.getMonthCodeList() != null) {
            if (dataAccess.getMonthCodeList().size() >= 5) {
                return dataAccess.getMonthCodeList().size() + 3;
            }
        }
        return 7;
    }

    ResManager rm = ResManager.getInstance();

    public Object getValueAt(int rowIndex, int columnIndex) {

        if (rowIndex == 0) {
            if (getDataAccess() != null) {
                if (getDataAccess().getShowAHFT()) {
                    if (columnIndex == 1)
                        return ResManager.getText("FuturesScreen.AHFT.columnB1");
                }
            }
            return getColumnName(columnIndex);
        }

        if (rowIndex > 0) {
            QuotationInfo infoUnderly = dataAccess.getUnderlyingInfo();
            int decpt = 0;
            if (infoUnderly != null) {
                String deci = StaticDataController.getDeci(infoUnderly.getName());
                if (com.etnet.ui.formatter.Util.isInteger(deci)) {
                    decpt = Integer.parseInt(deci);
                }
            }
            if (rowIndex == 1) {
                if (infoUnderly != null) {
                    switch (columnIndex) {
                    case 0:
                        return infoUnderly.getRealCode();
                    case 1:
                        // if (getDataAccess().getShowAHFT()) {
                        // return com.etnet.ui.formatter.Util.formatDecimal((Double) infoUnderly.getValue(rm
                        // .getFieldID("nominal")), decpt);
                        // }
                        return com.etnet.ui.formatter.Util.formatDecimal((Double) infoUnderly.getValue(rm
                                .getFieldID("close")), decpt);
                        // return Util.formatNominal((Double) infoUnderly.getValue(rm.getFieldID("close")));
                    case 2:
                        return com.etnet.ui.formatter.Util.formatDecimal((Double) infoUnderly.getValue(rm
                                .getFieldID("open")), decpt);
                        // return Util.formatNominal((Double) infoUnderly.getValue(rm.getFieldID("open")));
                    case 3:
                        return com.etnet.ui.formatter.Util.formatDecimal((Double) infoUnderly.getValue(rm
                                .getFieldID("high")), decpt);
                        // return Util.formatNominal((Double) infoUnderly.getValue(rm.getFieldID("high")));
                    case 4:
                        return com.etnet.ui.formatter.Util.formatDecimal((Double) infoUnderly.getValue(rm
                                .getFieldID("low")), decpt);
                        // return Util.formatNominal((Double) infoUnderly.getValue(rm.getFieldID("low")));
                    case 5:
                        return "";
                    case 6:
                        return "";
                    case 7:
                        return "";
                    case 8:
                        return "";
                    case 9:
                        return "";
                    case 10:
                        return "";
                    case 11:
                        return "";
                    case 12:
                        return "";
                    case 13:
                        return "";
                    }
                }
            } else {
                QuotationInfo info = dataAccess.getData(rowIndex - 2);
                if (info != null) {
                    switch (columnIndex) {
                    case 0:
                        return info.getName();
                    case 1:
                        if (info.getValue(rm.getFieldID("close")) == null
                                || "".equals(info.getValue(rm.getFieldID("close")))) {
                            return "";
                        }

                        return com.etnet.ui.formatter.Util
                                .formatDecimal((Double) info.getValue(rm.getFieldID("close")), decpt);
                        // return Util.formatNominal((Double) info.getValue(rm.getFieldID("close")));
                    case 2:
                        if (info.getValue(rm.getFieldID("open")) == null
                                || "".equals(info.getValue(rm.getFieldID("open")))) {
                            return "";
                        }

                        return com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm.getFieldID("open")),
                                                                         decpt);
                        // return Util.formatNominal((Double) info.getValue(rm.getFieldID("open")));
                    case 3:
                        if (info.getValue(rm.getFieldID("high")) == null
                                || "".equals(info.getValue(rm.getFieldID("high")))) {
                            return "";
                        }

                        return com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm.getFieldID("high")),
                                                                         decpt);
                        // return Util.formatNominal((Double) info.getValue(rm.getFieldID("high")));
                    case 4:
                        if (info.getValue(rm.getFieldID("low")) == null
                                || "".equals(info.getValue(rm.getFieldID("low")))) {
                            return "";
                        }

                        return com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm.getFieldID("low")),
                                                                         decpt);
                        // return Util.formatNominal((Double) info.getValue(rm.getFieldID("low")));
                    case 5:
                        return com.etnet.ui.formatter.Util.formatDecimal((Double) info
                                .getValue(rm.getFieldID("SLHigh")), decpt);
                        // return Util.formatNominal((Double) info.getValue(rm.getFieldID("SLHigh")));
                    case 6:
                        return com.etnet.ui.formatter.Util
                                .formatDecimal((Double) info.getValue(rm.getFieldID("SLLow")), decpt);
                        // return Util.formatNominal((Double) info.getValue(rm.getFieldID("SLLow")));
                    case 7:
                        return com.etnet.ui.formatter.Util.formatString((String) info.getValue(rm
                                .getFieldID("FuturePrvVol")));
                    case 8:
                        return Util.formatSign((String) info.getValue(rm.getFieldID("FutureChgVol")));
                    case 9:
                        return Util.formatLong((Long) info.getValue(rm.getFieldID("FutureGOI")));
                    case 10:
                        return Util.formatSign((Long) info.getValue(rm.getFieldID("FutureChgGOI")));
                    case 11:
                        return Util.formatLong((Long) info.getValue(rm.getFieldID("FutureNOI")));
                    case 12:
                        return Util.formatSign((Long) info.getValue(rm.getFieldID("FutureChgNOI")));
                    case 13:
                        return com.etnet.ui.formatter.Util.formatDate(info.getValue(rm.getFieldID("expiryDate")),
                                                                      "MM/dd/yyyy", "dd/MM/yyyy");
                    }
                }
            }
        }
        return "";
    }

    public void setText() {
        for (int i = 0; i < columnNames_B.length; i++) {
            columnNames_B[i] = ResManager.getText("FuturesScreen.columnB" + i);
        }
    }
}
