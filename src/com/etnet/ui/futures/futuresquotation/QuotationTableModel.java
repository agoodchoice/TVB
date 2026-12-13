package com.etnet.ui.futures.futuresquotation;

import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.VcmTriggeStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.futures.futuresquotation.bean.FuturesQuotationDataAccess;
import com.etnet.ui.futures.futuresquotation.bean.QuotationInfo;
import com.etnet.ui.futures.multQuoteFutures.MultiFuturePanel;
import com.etnet.ui.limitalarm.setup.LimitAlarmSetupPanel;
import com.etnet.ui.limitalarm.setup.bean.LimitAlarmConfig;
import com.etnet.ui.miq.medfutures.futuresquotation.MedSingleFuturePanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;
import com.etnet.ui.util.IndexFutureUtil;

public class QuotationTableModel extends AbstractTableModel {

    static String[] columnNames_A = new String[14];
    static String[] columnNames_B = new String[14];
    int i = 0;

    FuturesQuotationDataAccess dataAccess;

    public FuturesQuotationDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(FuturesQuotationDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    boolean showAOrBTable = true;

    public QuotationTableModel(boolean showAOrBTable) {
        super();
        this.showAOrBTable = showAOrBTable;
    }

    public boolean isShowAOrBTable() {
        return showAOrBTable;
    }

    public void setShowAOrBTable(boolean showAOrBTable) {
        this.showAOrBTable = showAOrBTable;
    }

    public int getColumnCount() {
        if (showAOrBTable) {
            return 13;
        } else {
            return 14;
        }
    }

    public String getColumnName(int i) {
        if (showAOrBTable) {
            return columnNames_A[i];
        } else {
            return columnNames_B[i];
        }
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

    MultiFuturePanel multiFuturePanel = null;

    public void setMultiFuturePanel(MultiFuturePanel multiFuturePanel) {
        this.multiFuturePanel = multiFuturePanel;
    }

    SingleFuturesTopPanel topPanel;

    public void setTopPanel(SingleFuturesTopPanel topPanel) {
        this.topPanel = topPanel;
    }

    MedSingleFuturePanel medSingleFuturePanel;

    public void setMedSingleFuturePanel(MedSingleFuturePanel medSingleFuturePanel) {
        this.medSingleFuturePanel = medSingleFuturePanel;
    }

    public Object getValueAt(int rowIndex, int columnIndex) {

        setText();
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
                    if (showAOrBTable) {
                        String displayCode = "";
                        String code = "";
                        if (medSingleFuturePanel != null) {
                            code = medSingleFuturePanel.getTopPanel().getCode();
                        } else if (topPanel != null) {
                            code = topPanel.getCode();
                        } else if (multiFuturePanel != null) {
                            code = multiFuturePanel.getTopPanel().getCode();
                        } else {
                            code = infoUnderly.getName();
                        }
                        List<String> monthList = Util.getFutureMonth(code);
                        if (monthList.size() > 0) {
                            String anotherCode = code + "." + monthList.get(0);
                            displayCode = IndexFutureUtil.realCode2DisplayCode(anotherCode);
                        } else {
                            displayCode = "F" + code + "1";
                        }

                        LimitAlarmConfig.CodeConfig oldConfig2 = null;
                        if (medSingleFuturePanel != null) {
                            if (displayCode != null) {
                                oldConfig2 = dataAccess.getCodeConfig(displayCode);
                            }
                        } else {
                            oldConfig2 = LimitAlarmSetupPanel.getInstance().getDataAccess().getCodeConfig(displayCode);
                            // oldConfig2 = LimitAlarmSetupPanel.getInstance().getPopupConfig(displayCode);
                        }

                        switch (columnIndex) {
                        case 0:
                            if (com.etnet.ui.formatter.Util.isNumeric(infoUnderly.getRealCode())) {
                                return com.etnet.ui.formatter.Util.formatDecimal((Double.parseDouble(infoUnderly
                                        .getRealCode())), "00000");
                            }
                            return com.etnet.ui.formatter.Util.formatString(infoUnderly.getRealCode());

                        case 1:
                            // return Util.formatQuantity(infoIndex1.getBidVolume(), 10);
                            return "";
                        case 2:
                            if (oldConfig2 != null) {
                                return com.etnet.ui.formatter.Util.formatDecimal(oldConfig2.getBid(), decpt);
                            } else {
                                return com.etnet.ui.formatter.Util.formatDecimal((Double) infoUnderly.getValue(rm
                                        .getFieldID("bid")), decpt);
                            }
                        case 3:
                            if (oldConfig2 != null) {
                                return com.etnet.ui.formatter.Util.formatDecimal(oldConfig2.getAsk(), decpt);
                            } else {
                                return com.etnet.ui.formatter.Util.formatDecimal((Double) infoUnderly.getValue(rm
                                        .getFieldID("ask")), decpt);
                            }
                        case 4:
                            return "";
                        case 5:
                            // return Util.formatNominal((Double) infoIndex1.getValue(rm.getFieldID("nominal")));
                            return com.etnet.ui.formatter.Util.formatDecimal((Double) infoUnderly.getValue(rm
                                    .getFieldID("nominal")), decpt);
                        case 6:
                            return "";
                        case 7:
                            return com.etnet.ui.formatter.Util.formatSign(com.etnet.ui.formatter.Util
                                    .formatDecimal((Double) infoUnderly.getValue(rm.getFieldID("change")), decpt));
                        case 8:
                            return com.etnet.ui.formatter.Util.formatSign(Util.priceFormat((Double) infoUnderly
                                    .getValue(rm.getFieldID("perChange")), 3));
                        case 9:
                            return "";
                        case 10:
                            // return Util.bigNumVolumeFormat((Long) infoIndex1.getValue(rm.getFieldID("turnover")));
                            String realCode = infoUnderly.getRealCode();
                            if (realCode != null) {
                                if (com.etnet.ui.formatter.Util.isNumeric(realCode)) {
                                    return Util
                                            .bigNumVolumeFormat((Long) infoUnderly.getValue(rm.getFieldID("volume")));
                                } else {
                                    return Util.bigNumVolumeFormat((Long) infoUnderly
                                            .getValue(StaticConst.FIELDID_TURNOVER));
                                }
                            }
                            return "";
                            // return Util.bigNumVolumeFormat((Long) infoIndex1.getValue(StaticConst.FIELDID_TURNOVER));
                        case 11:
                            return (Long) infoUnderly.getValue(rm.getFieldID("noOfTransaction"));
                        case 12:

                            return "";
                        }
                    } else {
                        switch (columnIndex) {
                        case 0:
                            if (com.etnet.ui.formatter.Util.isNumeric(infoUnderly.getRealCode())) {
                                return com.etnet.ui.formatter.Util.formatDecimal((Double.parseDouble(infoUnderly
                                        .getRealCode())), "00000");
                            }
                            return com.etnet.ui.formatter.Util.formatString(infoUnderly.getRealCode());
                        case 1:
                            // return Util.formatNominal((Double) infoIndex1.getValue(rm.getFieldID("close")));
                            return com.etnet.ui.formatter.Util.formatDecimal((Double) infoUnderly.getValue(rm
                                    .getFieldID("close")), decpt);
                        case 2:
                            // return Util.formatNominal((Double) infoIndex1.getValue(rm.getFieldID("open")));
                            return com.etnet.ui.formatter.Util.formatDecimal((Double) infoUnderly.getValue(rm
                                    .getFieldID("open")), decpt);
                        case 3:
                            // return Util.formatNominal((Double) infoIndex1.getValue(rm.getFieldID("high")));
                            return com.etnet.ui.formatter.Util.formatDecimal((Double) infoUnderly.getValue(rm
                                    .getFieldID("high")), decpt);
                        case 4:
                            // return Util.formatNominal((Double) infoIndex1.getValue(rm.getFieldID("low")));
                            return com.etnet.ui.formatter.Util.formatDecimal((Double) infoUnderly.getValue(rm
                                    .getFieldID("low")), decpt);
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
                }
            } else {
                QuotationInfo info = dataAccess.getData(rowIndex - 2);
                // QuotationInfo infoForRef = null;
                Double result = null;
                // if (getDataAccess().getShowAHFT()) {
                // if (info != null) {
                // infoForRef = dataAccess.getDataForRef(info.getCode());
                // }
                // }

                if (info != null) {
                    if (showAOrBTable) {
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
                            return com.etnet.ui.formatter.Util.formatDecimal(ask, decpt);
                        case 4:
                            // return Util.formatQuantity(info.getAskVolume(), 10);
                            return info.getAskVolume();
                        case 5:
                            if ("".equals(info.getValue(rm.getFieldID("nominal")))) {
                                return info.getValue(rm.getFieldID("nominal"));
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
                            } else if (futureLastIndicator.equals("2")) {
                                return "S"
                                        + com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm
                                                .getFieldID("nominal")), decpt);
                            }
                            return com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm
                                    .getFieldID("nominal")), decpt);
                        case 6:
                            // return Util.formatQuantity((String) info.getValue(rm.getFieldID("FutureLastQty")), 10);
                            return (String) info.getValue(rm.getFieldID("FutureLastQty"));
                        case 7:
                            // return "1";
                            if ("".equals(info.getValue(rm.getFieldID("change")))) {
                                return info.getValue(rm.getFieldID("change"));
                            }

                            return com.etnet.ui.formatter.Util.formatSign(com.etnet.ui.formatter.Util
                                    .formatDecimal((Double) info.getValue(rm.getFieldID("change")), decpt));
                        case 8:
                            // return "1";
                            if ("".equals(info.getValue(rm.getFieldID("perChange")))) {
                                return info.getValue(rm.getFieldID("perChange"));
                            }

                            return com.etnet.ui.formatter.Util.formatSign(Util.priceFormat((Double) info.getValue(rm
                                    .getFieldID("perChange")), 3));
                        case 9:
                            String prem_str = FutureUtilities.calPrem4T(info, infoUnderly);
                            // System.err.println("T session .......prem_str=" + prem_str);

                            return prem_str;
                        case 10:
                            return Util.formatLong((Long) info.getValue(rm.getFieldID("volume")));
                        case 11:
                            return Util.formatLong((Long) info.getValue(rm.getFieldID("noOfTransaction")));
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
                    } else {
                        switch (columnIndex) {
                        case 0:
                            return info.getName();
                        case 1:
                            if (getDataAccess().getShowAHFT()) {
                                if (info.getValue(rm.getFieldID("close")) == null) {
                                    return "";
                                }
                                if ("".equals(info.getValue(rm.getFieldID("close")))) {
                                    return info.getValue(rm.getFieldID("close"));
                                }
                            }

                            return com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm
                                    .getFieldID("close")), decpt);
                        case 2:
                            if (getDataAccess().getShowAHFT()) {
                                if (info.getValue(rm.getFieldID("open")) == null) {
                                    return "";
                                }
                                if ("".equals(info.getValue(rm.getFieldID("open")))) {
                                    return info.getValue(rm.getFieldID("open"));
                                }
                            }
                            return com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm
                                    .getFieldID("open")), decpt);
                        case 3:
                            if (getDataAccess().getShowAHFT()) {
                                if (info.getValue(rm.getFieldID("high")) == null) {
                                    return "";
                                }
                                if ("".equals(info.getValue(rm.getFieldID("high")))) {
                                    return info.getValue(rm.getFieldID("high"));
                                }
                            }
                            // return Util.formatNominal((Double) info.getValue(rm.getFieldID("high")));
                            return com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm
                                    .getFieldID("high")), decpt);
                        case 4:
                            if (getDataAccess().getShowAHFT()) {
                                if (info.getValue(rm.getFieldID("low")) == null) {
                                    return "";
                                }
                                if ("".equals(info.getValue(rm.getFieldID("low")))) {
                                    return info.getValue(rm.getFieldID("low"));
                                }
                            }
                            // return Util.formatNominal((Double) info.getValue(rm.getFieldID("low")));
                            return com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm
                                    .getFieldID("low")), decpt);
                        case 5:
                            if (getDataAccess().getShowAHFT()) {
                                return com.etnet.ui.formatter.Util.formatDecimal(null, decpt);
                            }
                            // return Util.formatNominal((Double) info.getValue(rm.getFieldID("SLHigh")));
                            return com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm
                                    .getFieldID("SLHigh")), decpt);
                            // return Util.formatSign(info.getLhigh());
                        case 6:
                            if (getDataAccess().getShowAHFT()) {
                                return com.etnet.ui.formatter.Util.formatDecimal(null, decpt);
                            }
                            // return Util.formatNominal((Double) info.getValue(rm.getFieldID("SLLow")));
                            return com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm
                                    .getFieldID("SLLow")), decpt);
                            // return Util.formatSign(info.getLlow());
                        case 7:
                            if (getDataAccess().getShowAHFT()) {
                                return com.etnet.ui.formatter.Util.formatDecimal(null, decpt);
                            }
                            return com.etnet.ui.formatter.Util.formatString((String) info.getValue(rm
                                    .getFieldID("FuturePrvVol")));
                        case 8:
                            if (getDataAccess().getShowAHFT()) {
                                return com.etnet.ui.formatter.Util.formatDecimal(null, decpt);
                            }
                            return Util.formatSign((String) info.getValue(rm.getFieldID("FutureChgVol")));
                        case 9:
                            if (getDataAccess().getShowAHFT()) {
                                return com.etnet.ui.formatter.Util.formatDecimal(null, decpt);
                            }
                            return Util.formatLong((Long) info.getValue(rm.getFieldID("FutureGOI")));
                        case 10:
                            if (getDataAccess().getShowAHFT()) {
                                return com.etnet.ui.formatter.Util.formatDecimal(null, decpt);
                            }
                            return Util.formatSign((Long) info.getValue(rm.getFieldID("FutureChgGOI")));
                        case 11:
                            if (getDataAccess().getShowAHFT()) {
                                return com.etnet.ui.formatter.Util.formatDecimal(null, decpt);
                            }
                            return Util.formatLong((Long) info.getValue(rm.getFieldID("FutureNOI")));
                        case 12:
                            if (getDataAccess().getShowAHFT()) {
                                return com.etnet.ui.formatter.Util.formatDecimal(null, decpt);
                            }
                            return Util.formatSign((Long) info.getValue(rm.getFieldID("FutureChgNOI")));
                        case 13:
                            if (getDataAccess().getShowAHFT()) {
                                return com.etnet.ui.formatter.Util.formatDecimal(null, decpt);
                            }
                            // return info.getFinalDate();
                            return com.etnet.ui.formatter.Util.formatDate(info.getValue(rm.getFieldID("expiryDate")),
                                                                          "MM/dd/yyyy", "dd/MM/yyyy");
                        }
                    }
                }
            }
        }
        return "";
    }

    public void setText() {
        for (int i = 0; i < columnNames_A.length; i++) {
            columnNames_A[i] = ResManager.getText("FuturesScreen.columnA" + i);
        }
        for (int i = 0; i < columnNames_B.length; i++) {
            columnNames_B[i] = ResManager.getText("FuturesScreen.columnB" + i);
        }
        if (getDataAccess() != null) {
            if (getDataAccess().getShowAHFT()) {
                columnNames_A[0] = ResManager.getText("FuturesScreen.AHFT.columnA" + 0);
                columnNames_B[1] = ResManager.getText("FuturesScreen.AHFT.columnB" + 1);
            }
        }
    }
}
