package com.etnet.ui.futures.options;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.table.AbstractTableModel;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.futures.options.bean.OptionsDataAccess;
import com.etnet.ui.futures.options.bean.OptionsInfo;
import com.etnet.ui.translog.Util;

public class OptionsTableModel extends AbstractTableModel {
    OptionsDataAccess dataAccess;

    protected String[] columnNames_A = new String[15];
    protected String[] columnNames_B = new String[15];
    protected String[] columnNames_C = new String[15];
    protected String[] columnNames_D = new String[15];
    protected String[] columnNames_E = new String[15];
    protected String[] columnNames_F = new String[15];
    protected String[] columnNames_G = new String[15];
    protected String[] columnNames_H = new String[15];
    protected String[][] columnNamesArray = { columnNames_A, columnNames_B, columnNames_C, columnNames_D,
            columnNames_E, columnNames_F, columnNames_G, columnNames_H };

    protected static final List<String> dataFieldidA = new ArrayList<String>();
    protected static final List<String> dataFieldidB = new ArrayList<String>();
    protected static final List<String> dataFieldidC = new ArrayList<String>();
    protected static final List<String> dataFieldidD = new ArrayList<String>();
    protected static final List<String> dataFieldidE = new ArrayList<String>();
    protected static final List<String> dataFieldidF = new ArrayList<String>();
    protected static final List<String> dataFieldidG = new ArrayList<String>();
    protected static final List<String> dataFieldidH = new ArrayList<String>();
    protected static final List[] dataFieldidArray = { dataFieldidA, dataFieldidB, dataFieldidC, dataFieldidD,
            dataFieldidE, dataFieldidF, dataFieldidG, dataFieldidH };

    static {
        ResManager rm = ResManager.getInstance();
        dataFieldidA.add("OPTIONCALL" + rm.getFieldID("Option_Vol"));
        dataFieldidA.add("OPTIONCALL" + rm.getFieldID("Option_nominal"));
        dataFieldidA.add("OPTIONCALL" + rm.getFieldID("Option_FutureLastQty"));

        dataFieldidB.add("OPTIONCALL" + rm.getFieldID("Option_open"));
        dataFieldidB.add("OPTIONCALL" + rm.getFieldID("Option_high"));
        dataFieldidB.add("OPTIONCALL" + rm.getFieldID("Option_low"));

        dataFieldidC.add("OPTIONCALL" + rm.getFieldID("Option_close"));
        dataFieldidC.add("OPTIONCALL" + rm.getFieldID("Option_nominal"));
        dataFieldidC.add("OPTIONCALL" + rm.getFieldID("Option_change"));

        dataFieldidD.add("OPTIONCALL" + rm.getFieldID("Option_FuturePrvVol"));
        dataFieldidD.add("OPTIONCALL" + rm.getFieldID("Option_Vol"));
        dataFieldidD.add("OPTIONCALL" + rm.getFieldID("Option_FutureChgVol"));

        dataFieldidE.add("OPTIONCALL" + "TD_PRVGOI");
        dataFieldidE.add("OPTIONCALL" + rm.getFieldID("Option_FutureGOI"));
        dataFieldidE.add("OPTIONCALL" + rm.getFieldID("Option_FutureChgGOI"));

        dataFieldidF.add("OPTIONCALL" + "TD_PRVNOI");
        dataFieldidF.add("OPTIONCALL" + rm.getFieldID("Option_FutureNOI"));
        dataFieldidF.add("OPTIONCALL" + rm.getFieldID("Option_FutureChgNOI"));

        dataFieldidG.add("OPTIONCALL" + "I.V.");
        dataFieldidG.add("OPTIONCALL" + "Delta");
        dataFieldidG.add("OPTIONCALL" + "Gamma");

        dataFieldidH.add("OPTIONCALL" + "Theta");
        dataFieldidH.add("OPTIONCALL" + "T.V.");
        dataFieldidH.add("OPTIONCALL" + "%T.V.");

        for (int i = 0; i < dataFieldidArray.length; i++) {
            dataFieldidArray[i].add("OPTIONCALL" + "TD_BIDQTY");
            dataFieldidArray[i].add("OPTIONCALL" + rm.getFieldID("Option_bid"));
            dataFieldidArray[i].add("OPTIONCALL" + rm.getFieldID("Option_ask"));
            dataFieldidArray[i].add("OPTIONCALL" + "TD_ASKQTY");

            dataFieldidArray[i].add("OPTION_STRIKE");

            dataFieldidArray[i].add("OPTIONPUT" + "TD_BIDQTY");
            dataFieldidArray[i].add("OPTIONPUT" + rm.getFieldID("Option_bid"));
            dataFieldidArray[i].add("OPTIONPUT" + rm.getFieldID("Option_ask"));
            dataFieldidArray[i].add("OPTIONPUT" + "TD_ASKQTY");
        }

        dataFieldidA.add("OPTIONPUT" + rm.getFieldID("Option_nominal"));
        dataFieldidA.add("OPTIONPUT" + rm.getFieldID("Option_FutureLastQty"));
        dataFieldidA.add("OPTIONPUT" + rm.getFieldID("Option_Vol"));

        dataFieldidB.add("OPTIONPUT" + rm.getFieldID("Option_open"));
        dataFieldidB.add("OPTIONPUT" + rm.getFieldID("Option_high"));
        dataFieldidB.add("OPTIONPUT" + rm.getFieldID("Option_low"));

        dataFieldidC.add("OPTIONPUT" + rm.getFieldID("Option_nominal"));
        dataFieldidC.add("OPTIONPUT" + rm.getFieldID("Option_change"));
        dataFieldidC.add("OPTIONPUT" + rm.getFieldID("Option_close"));

        dataFieldidD.add("OPTIONPUT" + rm.getFieldID("Option_Vol"));
        dataFieldidD.add("OPTIONPUT" + rm.getFieldID("Option_FutureChgVol"));
        dataFieldidD.add("OPTIONPUT" + rm.getFieldID("Option_FuturePrvVol"));

        dataFieldidE.add("OPTIONPUT" + rm.getFieldID("Option_FutureGOI"));
        dataFieldidE.add("OPTIONPUT" + rm.getFieldID("Option_FutureChgGOI"));
        dataFieldidE.add("OPTIONPUT" + "TD_PRVGOI");

        dataFieldidF.add("OPTIONPUT" + rm.getFieldID("Option_FutureNOI"));
        dataFieldidF.add("OPTIONPUT" + rm.getFieldID("Option_FutureChgNOI"));
        dataFieldidF.add("OPTIONPUT" + "TD_PRVNOI");

        dataFieldidG.add("OPTIONPUT" + "I.V.");
        dataFieldidG.add("OPTIONPUT" + "Delta");
        dataFieldidG.add("OPTIONPUT" + "Gamma");

        dataFieldidH.add("OPTIONPUT" + "Theta");
        dataFieldidH.add("OPTIONPUT" + "T.V.");
        dataFieldidH.add("OPTIONPUT" + "%T.V.");

    }

    public OptionsTableModel() {
        setText();
    }

    public OptionsDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(OptionsDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public int getColumnCount() {
        return 15;
    }

    public int getRowCount() {
        if (dataAccess != null && dataAccess.getRowCount() > 20) {
            return dataAccess.getRowCount();
        } else
            return 20;
    }

    ResManager rm = ResManager.getInstance();
    private static Random rdm = new Random();

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (dataAccess != null) {
            OptionsInfo info = dataAccess.getData(rowIndex);
            int mode = dataAccess.getMode();
            List<String> tempList = dataFieldidArray[mode];
            int decpt = 0;
            String deci = StaticDataController.getDeci(dataAccess.getCode());
            if (com.etnet.ui.formatter.Util.isInteger(deci)) {
                decpt = Integer.parseInt(deci);
            }
            if (info != null) {
                if (columnIndex == 7) {

                    if (com.etnet.ui.formatter.Util.isInteger(deci)) {
                        decpt = Integer.parseInt(deci);
                        Object objValue = info.getValue(tempList.get(columnIndex));
                        if (objValue != null) {
                            if (com.etnet.ui.formatter.Util.isNumeric(objValue.toString())) {
                                return com.etnet.ui.formatter.Util.formatDecimal(Double
                                        .parseDouble(objValue.toString()), decpt);
                            } else {

                            }
                        }
                    }
                } else if ((dataAccess.getMode() == OptionsDataAccess.STANDARDMODE || dataAccess.getMode() == OptionsDataAccess.PRVCLSMODE)
                        && (columnIndex == 1 || columnIndex == 12)) {
                    String preStr = "OPTIONCALL";
                    if (columnIndex == 12) {
                        preStr = "OPTIONPUT";
                    }
                    String futureLastIndicator = com.etnet.ui.formatter.Util.formatString((String) info.getValue(preStr
                            + rm.getFieldID("Option_LastIndicator")));
                    Object valueTemp = info.getValue(tempList.get(columnIndex));
                    if (valueTemp != null && com.etnet.ui.formatter.Util.isDouble(valueTemp.toString())) {
                        if (futureLastIndicator.equals("1")) {
                            // System.out.println("futureLastIndicator:" + futureLastIndicator);
                            return "C"
                                    + com.etnet.ui.formatter.Util.formatDecimal(Double
                                            .parseDouble(valueTemp.toString()), decpt);
                        } else if (futureLastIndicator.equals("2")) {
                            // System.out.println("futureLastIndicator:" +
                            // futureLastIndicator+"==="+valueTemp.toString()+"=="+decpt+"=="+dataAccess.getCode());
                            return "S"
                                    + com.etnet.ui.formatter.Util.formatDecimal(Double
                                            .parseDouble(valueTemp.toString()), decpt);
                        } else {
                            return com.etnet.ui.formatter.Util.formatDecimal(Double.parseDouble(valueTemp.toString()),
                                                                             decpt);
                        }
                    }
                    return Util.toString(valueTemp);
                }
                return info.getValue(tempList.get(columnIndex));
            }
        }
        return "";
    }

    public String getColumnName(int i) {
        int mode = 0;
        if (dataAccess != null) {
            mode = dataAccess.getMode();
        }
        return columnNamesArray[mode][i];
    }

    public void setText() {
        for (int i = 0; i < columnNames_A.length; i++) {
            if (i >= 3 && i <= 11) {
                columnNames_A[i] = ResManager.getText("OptionsScreen.column" + i);
            } else {
                columnNames_A[i] = ResManager.getText("OptionsScreen.columnA" + i);
            }
        }
        for (int i = 0; i < columnNames_B.length; i++) {
            if (i >= 3 && i <= 11) {
                columnNames_B[i] = ResManager.getText("OptionsScreen.column" + i);
            } else {
                columnNames_B[i] = ResManager.getText("OptionsScreen.columnB" + i);
            }
        }
        for (int i = 0; i < columnNames_C.length; i++) {
            if (i >= 3 && i <= 11) {
                columnNames_C[i] = ResManager.getText("OptionsScreen.column" + i);
            } else {
                columnNames_C[i] = ResManager.getText("OptionsScreen.columnC" + i);
            }
        }
        for (int i = 0; i < columnNames_D.length; i++) {
            if (i >= 3 && i <= 11) {
                columnNames_D[i] = ResManager.getText("OptionsScreen.column" + i);
            } else {
                columnNames_D[i] = ResManager.getText("OptionsScreen.columnD" + i);
            }
        }
        for (int i = 0; i < columnNames_E.length; i++) {
            if (i >= 3 && i <= 11) {
                columnNames_E[i] = ResManager.getText("OptionsScreen.column" + i);
            } else {
                columnNames_E[i] = ResManager.getText("OptionsScreen.columnE" + i);
            }
        }
        for (int i = 0; i < columnNames_F.length; i++) {
            if (i >= 3 && i <= 11) {
                columnNames_F[i] = ResManager.getText("OptionsScreen.column" + i);
            } else {
                columnNames_F[i] = ResManager.getText("OptionsScreen.columnF" + i);
            }
        }
        for (int i = 0; i < columnNames_G.length; i++) {
            if (i >= 3 && i <= 11) {
                columnNames_G[i] = ResManager.getText("OptionsScreen.column" + i);
            } else {
                columnNames_G[i] = ResManager.getText("OptionsScreen.columnG" + i);
            }
        }
        for (int i = 0; i < columnNames_H.length; i++) {
            if (i >= 3 && i <= 11) {
                columnNames_H[i] = ResManager.getText("OptionsScreen.column" + i);
            } else {
                columnNames_H[i] = ResManager.getText("OptionsScreen.columnH" + i);
            }
        }

    }
}
