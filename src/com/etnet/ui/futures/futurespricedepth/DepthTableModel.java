package com.etnet.ui.futures.futurespricedepth;

import javax.swing.table.AbstractTableModel;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.VcmTriggeStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.futures.futurespricedepth.bean.DepthDataAccess;
import com.etnet.ui.futures.futurespricedepth.bean.DepthInfo;
import com.etnet.ui.futures.futuresquotation.bean.QuotationInfo;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;

public class DepthTableModel extends AbstractTableModel {
    String[] columnNames_A = new String[14];

    public DepthTableModel() {
        setText();
    }

    DepthDataAccess dataAccess;

    public DepthDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(DepthDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public int getColumnCount() {
        return 13;
    }

    public String getColumnName(int i) {
        return columnNames_A[i];
    }

    public int getRowCount() {
        if (dataAccess != null && dataAccess.getMonthCodeList() != null) {
            if (dataAccess.getMonthCodeList().size() >= 5) {
                return dataAccess.getMonthCodeList().size() + 12;
            }
        }
        return 16;
    }

    ResManager rm = ResManager.getInstance();

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex == 0) {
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
                        return "";
                    case 2:
                        return "";
                    case 3:
                        return "";
                    case 4:
                        return "";
                    case 5:
                        // return Util.formatNominal((Double) info.getValue(rm.getFieldID("nominal")));
                        return com.etnet.ui.formatter.Util.formatDecimal((Double) infoUnderly.getValue(rm
                                .getFieldID("nominal")), decpt);
                    case 6:
                        return "";
                    case 7:
                        // return (Double) infoUnderly.getValue(rm.getFieldID("change"));
                        return com.etnet.ui.formatter.Util.formatSign(com.etnet.ui.formatter.Util
                                .formatDecimal((Double) infoUnderly.getValue(rm.getFieldID("change")), decpt));
                    case 8:
                        return com.etnet.ui.formatter.Util.formatSign(Util.priceFormat((Double) infoUnderly.getValue(rm
                                .getFieldID("perChange")), 3));
                    case 9:
                        return "";
                    case 10:
                        return Util.bigNumVolumeFormat((Long) infoUnderly.getValue(rm.getFieldID("turnover")));
                    case 11:
                        return (Long) infoUnderly.getValue(rm.getFieldID("noOfTransaction"));
                    case 12:
                        return "";
                    }
                }
            } else {
                int pos = getRowPos(rowIndex);
                // System.err.println("Test depth, pos="+pos);
                if (pos != 0) {
                    QuotationInfo info = dataAccess.getData(getDataIndex(rowIndex));
                    // QuotationInfo infoForRef = null;
                    Double result = null;
                    // if (info != null) {
                    // infoForRef = dataAccess.getDataForRef(info.getCode());
                    // }
                    if (info != null) {

                        if (info.getName() != null && getDataAccess().getNextMonth() != null
                                && info.getName().toString().equals(Util.getMonthAbb(getDataAccess().getNextMonth()))) {
                            // dataAccess.setNeedUnderBorder(true);

                            // Fix same month share underline and express icon issue
                            int index = getDataIndex(rowIndex) - 1;

                            // System.err.println("getDataIndex("+rowIndex+")="+index+" and currentMonthIndex="+getDataAccess().getCurrentMonthIndex());
                            if (index != getDataAccess().getCurrentMonthIndex()) {
                                dataAccess.setNeedUnderBorder(false);
                            } else {
                                dataAccess.setNeedUnderBorder(true);
                            }
                        } else {
                            dataAccess.setNeedUnderBorder(false);
                        }

                        switch (columnIndex) {
                        case 0:
                            return info.getName();
                        case 1:
                            // return Util.formatQuantity(info.getBidVolume(), 10);
                            return info.getBidVolume();
                        case 2:
                            Double bid = (Double) info.getValue(rm.getFieldID("bid"));
                            if (bid != null && bid == 0 && info.getBidVolume() != null) {
                                if (info.getBidVolume().toString().length() > 0
                                        && com.etnet.ui.formatter.Util.isNumeric(info.getBidVolume())) {
                                    if (Long.parseLong(info.getBidVolume().toString()) > 0) {
                                        return "A.O.";
                                    }
                                }
                            }
                            // return Util.formatNominal(bid);
                            return com.etnet.ui.formatter.Util.formatDecimal(bid, decpt);
                        case 3:
                            Double ask = (Double) info.getValue(rm.getFieldID("ask"));
                            if (ask != null && ask == 0 && info.getAskVolume() != null) {
                                if (info.getAskVolume().toString().length() > 0
                                        && com.etnet.ui.formatter.Util.isNumeric(info.getAskVolume())) {
                                    if (Long.parseLong(info.getAskVolume().toString()) > 0) {
                                        return "A.O.";
                                    }
                                }
                            }
                            // return Util.formatNominal((Double) info.getValue(rm.getFieldID("ask")));
                            return com.etnet.ui.formatter.Util.formatDecimal(ask, decpt);
                        case 4:
                            // return Util.formatQuantity(info.getAskVolume(), 10);
                            return info.getAskVolume();
                        case 5:
                            if (info.getValue(rm.getFieldID("nominal")) == null
                                    || "".equals(info.getValue(rm.getFieldID("nominal")))) {
                                return "";
                            }

                            String futureLastIndicator = com.etnet.ui.formatter.Util.formatString((String) info
                                    .getValue(rm.getFieldID("FutureLastIndicator")));

                            // VCM trigger case
                            String VcmEligibleStatus = (String) info.getValue(rm.getFieldID("S_VCMIndicator"));
                            VcmTriggeStruct VcmTriggerStr = (VcmTriggeStruct) info.getValue(rm
                                    .getFieldID("D_VcmTrigger"));

                            if (VcmEligibleStatus != null && VcmTriggerStr != null && VcmEligibleStatus.equals("1")
                                    && VcmTriggerStr.isVCMIndicator()) {
                                return "V"
                                        + com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm
                                                .getFieldID("nominal")), decpt);

                            } else if (futureLastIndicator.equals("1")) {
                                return "C"
                                        + com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm
                                                .getFieldID("nominal")), decpt);
                                // Util.formatNominal((Double) info.getValue(rm.getFieldID("nominal")));
                            } else if (futureLastIndicator.equals("2")) {
                                return "S"
                                        + com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm
                                                .getFieldID("nominal")), decpt);
                                // Util.formatNominal((Double) info.getValue(rm.getFieldID("nominal")));
                            }
                            return com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm
                                    .getFieldID("nominal")), decpt);
                        case 6:
                            // return Util.formatQuantity((String) info.getValue(rm.getFieldID("FutureLastQty")), 10);
                            return (String) info.getValue(rm.getFieldID("FutureLastQty"));
                        case 7:
                            if (info.getValue(rm.getFieldID("change")) == null
                                    || "".equals(info.getValue(rm.getFieldID("change")))) {
                                return "";
                            }
                            return com.etnet.ui.formatter.Util.formatSign(com.etnet.ui.formatter.Util
                                    .formatDecimal((Double) info.getValue(rm.getFieldID("change")), decpt));

                        case 8:
                            if (info.getValue(rm.getFieldID("perChange")) == null
                                    || "".equals(info.getValue(rm.getFieldID("perChange")))) {
                                return "";
                            }

                            return com.etnet.ui.formatter.Util.formatSign(Util.priceFormat((Double) info.getValue(rm
                                    .getFieldID("perChange")), 3));
                        case 9:
                            // if (infoUnderly.getValue(rm.getFieldID("nominal")) != null
                            // && info.getValue(rm.getFieldID("nominal")) != null) {
                            // if (infoUnderly.getValue(rm.getFieldID("nominal")).equals("")
                            // || info.getValue(rm.getFieldID("nominal")).equals(""))
                            // return "";
                            // return com.etnet.ui.formatter.Util.formatSign(com.etnet.ui.formatter.Util
                            // .formatDecimal((Double) info.getValue(rm.getFieldID("nominal"))
                            // - (Double) infoUnderly.getValue(rm.getFieldID("nominal")), 2));
                            // }
                            String prem_str = FutureUtilities.calPrem4T(info, infoUnderly);
                            return prem_str;
                        case 10:
                            // return Util.bigNumVolumeFormat((Long) info.getValue(rm.getFieldID("volume")));
                            return Util.formatLong((Long) info.getValue(rm.getFieldID("volume")));

                        case 11:
                            return (Long) info.getValue(rm.getFieldID("noOfTransaction"));
                        case 12:
                            if (info.getValue(rm.getFieldID("volume")) != null
                                    && info.getValue(rm.getFieldID("noOfTransaction")) != null) {
                                if (com.etnet.ui.formatter.Util.isNumeric(info
                                        .getValue(rm.getFieldID("noOfTransaction")).toString())) {
                                    if ((Long) info.getValue(rm.getFieldID("noOfTransaction")) != 0) {
                                        return Util.priceFormat(Double.parseDouble(info
                                                .getValue(rm.getFieldID("volume")).toString())
                                                / (Long) info.getValue(rm.getFieldID("noOfTransaction")), 3,
                                                                Util.NORMALNEGATIVESIGN, false);
                                    }
                                }
                            }
                            return "";
                        }
                    }
                } else {
                    DepthInfo info = dataAccess.getDepthData(getDataIndex(rowIndex));
                    if (info != null) {
                        switch (columnIndex) {
                        case 0:
                            return "";
                        case 1:
                            // return Util.formatQuantity(info.getBidQty(), 10);
                            return info.getBidQty();
                        case 2:
                            String bidString = info.getBidPrice();
                            if (bidString != null && !bidString.trim().equals("")) {
                                double bidD = Double.parseDouble(bidString);
                                return com.etnet.ui.formatter.Util.formatDecimal(bidD, decpt);
                            }

                            return info.getBidPrice();
                        case 3:
                            String askString = info.getAskPrice();
                            if (askString != null && !askString.trim().equals("")) {
                                double askD = Double.parseDouble(askString);
                                return com.etnet.ui.formatter.Util.formatDecimal(askD, decpt);
                            }
                            return info.getAskPrice();
                        case 4:
                            // return Util.formatQuantity(info.getAskQty(), 10);
                            return info.getAskQty();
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
                        }
                    }
                }
            }
        }
        return "";
    }

    public int getRowPos(int row) {
        int currentMonthIndex = dataAccess.getCurrentMonthIndex();
        if (row < (currentMonthIndex + 3)) {
            return -1;
        } else if (row > (currentMonthIndex + 11))
            return 1;
        return 0;
    }

    public int getDataIndex(int row) {
        int state = getRowPos(row);
        int currentMonthIndex = dataAccess.getCurrentMonthIndex();
        if (state == -1) {
            return row - 2;
        } else if (state == 1) {
            return row - 11;
        } else {
            return row - 3 - currentMonthIndex;
        }
    }

    public void setText() {
        for (int i = 0; i < columnNames_A.length; i++) {
            columnNames_A[i] = ResManager.getText("FuturesScreen.columnA" + i);
        }
    }
}
