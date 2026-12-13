package com.etnet.ui.futures.futuresquotation.AHFT;

import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.VcmTriggeStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.futures.futuresquotation.bean.QuotationInfo;
import com.etnet.ui.limitalarm.setup.LimitAlarmSetupPanel;
import com.etnet.ui.limitalarm.setup.bean.LimitAlarmConfig;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;
import com.etnet.ui.util.IndexFutureUtil;

public class AHFTQuotationTableModel extends AbstractTableModel {

    private static String[] columnNames_A = new String[14];
    private static String[] columnNames_B = new String[14];

    private AHFTFuturesQuotationDataAccess dataAccess;

    private static ResManager rm = ResManager.getInstance();

    public AHFTFuturesQuotationDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(AHFTFuturesQuotationDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public AHFTQuotationTableModel() {
        super();
    }

    public int getColumnCount() {
        return 13;
    }

    public String getColumnName(int i) {
        return columnNames_A[i];
    }

    public int getRowCount() {
        int result = 13;
        if (dataAccess != null && dataAccess.getMonthCodeList() != null) {
            if (dataAccess.getMonthCodeList().size() > 4) {
                result += (dataAccess.getMonthCodeList().size() - 4) * 2;
            }
        }
        return result;
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex == 0) {
            return getColumnName(columnIndex);
        }
        int monthListSize = dataAccess.getMonthCodeList().size();

        if ((rowIndex > 0) && (rowIndex < monthListSize + 2)) {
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
                    String displayCode = "";
                    List<String> monthList = Util.getFutureMonth(infoUnderly.getName());
                    String tmpCode = infoUnderly.getName();
                    if (monthList.size() > 0) {
                        if (!Util.isAHFTIndex(infoUnderly.getName())) {
                            tmpCode = Util.getAHFTCode(infoUnderly.getName());
                        }
                        String anotherCode = tmpCode + "." + monthList.get(0);
                        displayCode = IndexFutureUtil.realCode2DisplayCode(anotherCode);
                    } else {
                        displayCode = "F" + infoUnderly.getName() + "1";
                    }
                    LimitAlarmConfig.CodeConfig oldConfig2 = LimitAlarmSetupPanel.getInstance().getDataAccess()
                            .getCodeConfig(displayCode);
                    // LimitAlarmConfig.CodeConfig oldConfig2 = LimitAlarmSetupPanel.getInstance()
                    // .getPopupConfig(displayCode);

                    switch (columnIndex) {
                    case 0:
                        if (com.etnet.ui.formatter.Util.isNumeric(infoUnderly.getRealCode())) {
                            return com.etnet.ui.formatter.Util.formatDecimal((Double.parseDouble(infoUnderly
                                    .getRealCode())), "00000");
                        }
                        return com.etnet.ui.formatter.Util.formatString(infoUnderly.getRealCode());

                    case 1:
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
                        return com.etnet.ui.formatter.Util.formatDecimal((Double) infoUnderly.getValue(rm
                                .getFieldID("nominal")), decpt);
                    case 6:
                        return "";
                    case 7:
                        return com.etnet.ui.formatter.Util.formatSign(com.etnet.ui.formatter.Util
                                .formatDecimal((Double) infoUnderly.getValue(rm.getFieldID("change")), decpt));
                    case 8:
                        return com.etnet.ui.formatter.Util.formatSign(Util.priceFormat((Double) infoUnderly.getValue(rm
                                .getFieldID("perChange")), 3));
                    case 9:
                        return "";
                    case 10:
                        String realCode = infoUnderly.getRealCode();
                        if (realCode != null) {
                            if (com.etnet.ui.formatter.Util.isNumeric(realCode)) {
                                return Util.bigNumVolumeFormat((Long) infoUnderly.getValue(rm.getFieldID("volume")));
                            } else {
                                return Util.bigNumVolumeFormat((Long) infoUnderly
                                        .getValue(StaticConst.FIELDID_TURNOVER));
                            }
                        }
                        return "";
                    case 11:
                        return (Long) infoUnderly.getValue(rm.getFieldID("noOfTransaction"));
                    case 12:
                        return "";
                    }
                }
            } else {
                QuotationInfo info = dataAccess.getData(rowIndex - 2);
                // QuotationInfo infoForRef = null;
                // if (info != null) {
                // infoForRef = dataAccess.getDataForRef(info.getCode());
                // }
                if (info != null) {
                    switch (columnIndex) {
                    case 0:
                        return info.getName();
                    case 1:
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
                        // String futureLastIndicator = com.etnet.ui.formatter.Util.formatString((String) infoForRef
                        if ("".equals(info.getValue(rm.getFieldID("nominal")))) {
                            return info.getValue(rm.getFieldID("nominal"));
                        }
                     // VCM trigger case
                        String VcmEligibleStatus = (String) info.getValue(rm.getFieldID("S_VCMIndicator"));
                        VcmTriggeStruct VcmTriggerStr = (VcmTriggeStruct) info.getValue(rm
                                .getFieldID("D_VcmTrigger"));

                        if (VcmEligibleStatus != null && VcmTriggerStr != null && VcmEligibleStatus.equals("1")
                                && VcmTriggerStr.isVCMIndicator()) {
                            return "V"
                                    + com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm
                                            .getFieldID("nominal")), decpt);

                        }
                        String futureLastIndicator = com.etnet.ui.formatter.Util.formatString((String) info.getValue(rm
                                .getFieldID("FutureLastIndicator")));
                        if (futureLastIndicator.equals("1")) {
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
                        // if ((info != null) && (infoForRef != null)) {
                        // if ((info.getValue(rm.getFieldID("nominal")) != null)
                        // && (infoForRef.getValue(rm.getFieldID("nominal")) != null)) {
                        // double infoValue = ((Double) info.getValue(rm.getFieldID("nominal")));
                        // double refValue = ((Double) infoForRef.getValue(rm.getFieldID("nominal")));
                        // result = new Double(infoValue - refValue);
                        // }
                        // }
                        // return
                        // com.etnet.ui.formatter.Util.formatSign(com.etnet.ui.formatter.Util.formatDecimal(result,
                        // decpt));
                        if (info.getValue(rm.getFieldID("change")) == null
                                || "".equals(info.getValue(rm.getFieldID("change")))) {
                            return "";
                        }
                        return com.etnet.ui.formatter.Util.formatSign(com.etnet.ui.formatter.Util
                                .formatDecimal((Double) info.getValue(rm.getFieldID("change")), decpt));
                    case 8:
                        // if ((info != null) && (infoForRef != null)) {
                        // if ((info.getValue(rm.getFieldID("nominal")) != null)
                        // && (infoForRef.getValue(rm.getFieldID("nominal")) != null)) {
                        // double infoValue = ((Double) info.getValue(rm.getFieldID("nominal")));
                        // double refValue = ((Double) infoForRef.getValue(rm.getFieldID("nominal")));
                        // result = new Double((infoValue - refValue) / infoValue * 100);
                        // }
                        // }
                        // return com.etnet.ui.formatter.Util.formatSign(Util.priceFormat(result, 3));
                        if (info.getValue(rm.getFieldID("perChange")) == null
                                || "".equals(info.getValue(rm.getFieldID("perChange")))) {
                            return "";
                        }

                        return com.etnet.ui.formatter.Util.formatSign(Util.priceFormat((Double) info.getValue(rm
                                .getFieldID("perChange")), 3));
                    case 9:
                        // infoUnderly.getValue(rm.getFieldID("close"))
                        // if (info.getValue(rm.getFieldID("nominal")) == null
                        // || infoUnderly.getValue(rm.getFieldID("nominal")) == null
                        // || "".equals(info.getValue(rm.getFieldID("nominal")))
                        // || "".equals(infoUnderly.getValue(rm.getFieldID("nominal")))) {
                        // return "";
                        // }
                        //
                        // if (infoUnderly.getValue(rm.getFieldID("nominal")) != null
                        // && info.getValue(rm.getFieldID("nominal")) != null) {
                        // return com.etnet.ui.formatter.Util.formatSign(com.etnet.ui.formatter.Util
                        // .formatDecimal((Double) info.getValue(rm.getFieldID("nominal"))
                        // - (Double) infoUnderly.getValue(rm.getFieldID("nominal")), 2));
                        // }
                        //                        
                        // Double futLast = (Double)infoUnderly.getValue(rm.getFieldID("nominal"));
                        // Double futLast_underlying =(Double) infoUnderly.getValue(rm.getFieldID("nominal"));
                        // Double prvCls_underlying =(Double) infoUnderly.getValue(rm.getFieldID("close"));
                        // Double prem= null;
                        String prem_str = FutureUtilities.calPrem4T1(info, infoUnderly);// Added by Rocky
                        // System.err.println("prem_str=" + prem_str);
                        return prem_str;

                    case 10:
                        // return Util.bigNumVolumeFormatEx((Long) info.getValue(rm.getFieldID("volume")));
                        return Util.formatLong((Long) info.getValue(rm.getFieldID("volume")));
                    case 11:
                        return Util.formatLong((Long) info.getValue(rm.getFieldID("noOfTransaction")));
                    case 12:
                        if (info.getValue(rm.getFieldID("volume")) != null
                                && info.getValue(rm.getFieldID("noOfTransaction")) != null) {
                            if (com.etnet.ui.formatter.Util.isNumeric(info.getValue(rm.getFieldID("noOfTransaction"))
                                    .toString())) {
                                if ((Long) info.getValue(rm.getFieldID("noOfTransaction")) != 0) {
                                    return Util.priceFormat(Double.parseDouble(info.getValue(rm.getFieldID("volume"))
                                            .toString())
                                            / (Long) info.getValue(rm.getFieldID("noOfTransaction")), 3,
                                                            Util.NORMALNEGATIVESIGN, false);
                                }
                            }
                        }
                        return "";
                        // return Util.priceFormat(info.getPerPrice(), 3);
                    }
                }
            }
        } else if (rowIndex == monthListSize + 2) {
            if ((columnIndex == 1)) {
                return ResManager.getText("FuturesScreen.AHFT.columnB1");
            }
            if ((columnIndex >= 2) && (columnIndex <= 4)) {
                return ResManager.getText("FuturesScreen.columnB" + columnIndex);
            }
            if (columnIndex == 9) {
                return ResManager.getText("FuturesScreen.totalText");
            }
            if (columnIndex == 10) {
                return dataAccess.getVolumeCount();
            }
            if (columnIndex == 11) {
                return dataAccess.getNoOfTransactionCount();
            }
            return "";
        } else if (rowIndex >= (monthListSize + 3)) {
            QuotationInfo infoUnderly = dataAccess.getUnderlyingInfo();
            int decpt = 0;
            if (infoUnderly != null) {
                String deci = StaticDataController.getDeci(infoUnderly.getName());
                if (com.etnet.ui.formatter.Util.isInteger(deci)) {
                    decpt = Integer.parseInt(deci);
                }
            }
            if (rowIndex == (monthListSize + 3)) {
                if (infoUnderly != null) {
                    switch (columnIndex) {
                    case 0:
                        if (com.etnet.ui.formatter.Util.isNumeric(infoUnderly.getRealCode())) {
                            return com.etnet.ui.formatter.Util.formatDecimal((Double.parseDouble(infoUnderly
                                    .getRealCode())), "00000");
                        }
                        return com.etnet.ui.formatter.Util.formatString(infoUnderly.getRealCode());

                    case 1:
                        // return Util.formatNominal((Double) infoIndex1.getValue(rm.getFieldID("open")));
                        return com.etnet.ui.formatter.Util.formatDecimal((Double) infoUnderly.getValue(rm
                                .getFieldID("close")), decpt);
                    case 2:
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
                    }

                }
            } else {
                QuotationInfo info = dataAccess.getData(rowIndex - (monthListSize + 4));
                // QuotationInfo infoForRef = null;
                // if (info != null) {
                // infoForRef = dataAccess.getDataForRef(info.getCode());
                // }
                if (info != null) {
                    switch (columnIndex) {
                    case 0:
                        return info.getName();
                    case 1:
                        // return com.etnet.ui.formatter.Util.formatDecimal((Double) infoForRef.getValue(rm
                        // .getFieldID("nominal")), decpt);
                        if (info.getValue(rm.getFieldID("close")) == null
                                || "".equals(info.getValue(rm.getFieldID("close")))) {
                            return "";
                        }

                        return com.etnet.ui.formatter.Util
                                .formatDecimal((Double) info.getValue(rm.getFieldID("close")), decpt);
                    case 2:
                        if (info.getValue(rm.getFieldID("open")) == null
                                || "".equals(info.getValue(rm.getFieldID("open")))) {
                            return "";
                        }
                        return com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm.getFieldID("open")),
                                                                         decpt);
                    case 3:
                        if (info.getValue(rm.getFieldID("high")) == null
                                || "".equals(info.getValue(rm.getFieldID("high")))) {
                            return "";
                        }
                        return com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm.getFieldID("high")),
                                                                         decpt);
                    case 4:
                        if (info.getValue(rm.getFieldID("low")) == null
                                || "".equals(info.getValue(rm.getFieldID("low")))) {
                            return "";
                        }
                        return com.etnet.ui.formatter.Util.formatDecimal((Double) info.getValue(rm.getFieldID("low")),
                                                                         decpt);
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
                    case 14:
                        return "";
                    }
                }
            }
            return "";
        } else {
            return "";
        }
        return "";

    }

    public void setText() {
        for (int i = 0; i < columnNames_A.length; i++) {
            columnNames_A[i] = ResManager.getText("FuturesScreen.columnA" + i);
            if (i == 0) {
                columnNames_A[i] = ResManager.getText("FuturesScreen.AHFT.columnA" + i);
            }

        }
        for (int i = 0; i < columnNames_B.length; i++) {
            columnNames_B[i] = ResManager.getText("FuturesScreen.columnB" + i);
            if (i == 1) {
                columnNames_B[i] = ResManager.getText("FuturesScreen.AHFT.columnB" + i);
            }
        }
    }

}
