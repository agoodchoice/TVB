package com.etnet.ui.futures.options;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.futures.options.bean.OptionsDataAccess;
import com.etnet.ui.futures.options.bean.OptionsInfo;
import com.etnet.ui.translog.Util;

public class OptionsTableModelEx extends AbstractTableModel {
    OptionsDataAccess dataAccess;

    protected String[] columnNames_G = new String[17];
    protected static final List<String> dataFieldidG = new ArrayList<String>();
    protected static final List[] dataFieldidArray = { dataFieldidG };

    static {
        ResManager rm = ResManager.getInstance();
        dataFieldidG.add("OPTIONCALL" + "%T.V.");
        dataFieldidG.add("OPTIONCALL" + "T.V.");
        dataFieldidG.add("OPTIONCALL" + "Delta");
        dataFieldidG.add("OPTIONCALL" + "I.V.");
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
        dataFieldidG.add("OPTIONPUT" + "I.V.");
        dataFieldidG.add("OPTIONPUT" + "Delta");
        dataFieldidG.add("OPTIONPUT" + "T.V.");
        dataFieldidG.add("OPTIONPUT" + "%T.V.");
    }

    public OptionsTableModelEx() {
        setText();
    }

    public OptionsDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(OptionsDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public int getColumnCount() {
        return 17;
    }

    public int getRowCount() {
        if (dataAccess != null && dataAccess.getRowCount() > 20) {
            return dataAccess.getRowCount();
        } else
            return 20;
    }

    ResManager rm = ResManager.getInstance();

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (dataAccess != null) {
            OptionsInfo info = dataAccess.getData(rowIndex);
            List<String> tempList = dataFieldidArray[0];
            int decpt = 0;
            String deci = StaticDataController.getDeci(dataAccess.getCode());
            if (com.etnet.ui.formatter.Util.isInteger(deci)) {
                decpt = Integer.parseInt(deci);
            }
            if (info != null) {
                if (columnIndex == 8) {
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
                }
                if (columnIndex < 4 || columnIndex > 12) {
                    String underlyingCode = Util.getOptionUnderlying(dataAccess.getCode());
                    if (underlyingCode == null || underlyingCode.length() < 1) {

                    } else if (com.etnet.ui.formatter.Util.isNumeric(underlyingCode)) {
                        if (columnIndex == 0) {
                            return info.getValue("");
                        } else if (columnIndex == 1) {
                            return info.getValue("");
                        } else if (columnIndex == 2) {
                            return info.getValue(tempList.get(0));
                        } else if (columnIndex == 3) {
                            return info.getValue(tempList.get(1));
                        } else if (columnIndex == 13) {
                            return info.getValue(tempList.get(15));
                        } else if (columnIndex == 14) {
                            return info.getValue(tempList.get(16));
                        } else if (columnIndex == 15) {
                            return info.getValue("");
                        } else if (columnIndex == 16) {
                            return info.getValue("");
                        }
                    }
                }
                return info.getValue(tempList.get(columnIndex));
            }
        }
        return "";
    }

    public String getColumnName(int i) {
        return columnNames_G[i];
    }

    public void updateColumnName(boolean isStock) {
        if (isStock) {
            columnNames_G[0] = "";
            columnNames_G[1] = "";
            columnNames_G[2] = ResManager.getText("OptionsScreen.columnG0");
            columnNames_G[3] = ResManager.getText("OptionsScreen.columnG1");
            columnNames_G[13] = ResManager.getText("OptionsScreen.columnG15");
            columnNames_G[14] = ResManager.getText("OptionsScreen.columnG16");
            columnNames_G[15] = "";
            columnNames_G[16] = "";
        } else {
            for (int i = 0; i < columnNames_G.length; i++) {
                if (i >= 4 && i <= 12) {
                    // columnNames_G[i] = ResManager.getText("OptionsScreen.column" + (i - 1));
                } else {
                    columnNames_G[i] = ResManager.getText("OptionsScreen.columnG" + i);
                }
            }
        }
    }

    public void setText() {
        for (int i = 0; i < columnNames_G.length; i++) {
            if (i >= 4 && i <= 12) {
                columnNames_G[i] = ResManager.getText("OptionsScreen.column" + (i - 1));
            } else {
                columnNames_G[i] = ResManager.getText("OptionsScreen.columnG" + i);
            }
        }
    }
}
