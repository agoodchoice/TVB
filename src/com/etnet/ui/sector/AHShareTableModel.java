package com.etnet.ui.sector;

import javax.swing.table.AbstractTableModel;

import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.ui.sector.bean.AHShareDataAccess;
import com.etnet.ui.sector.bean.HShareStockInfo;
import com.etnet.ui.translog.Util;

public class AHShareTableModel extends AbstractTableModel {
    AHShareDataAccess dataAccess;
    public int allstockNum = 30;
    private static final String BLANK_STR = " ";

    public int getAllstockNum() {
        return allstockNum;
    }

    public void setAllstockNum(int allstockNum) {
        this.allstockNum = allstockNum;
    }

    public AHShareDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(AHShareDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public int getColumnCount() {
        // return 10;

        int columnCount = 0;
        if (dataAccess != null) {
            if (dataAccess.isAShareData()) {
                columnCount = 11;
            } else if (dataAccess.isADRData()) {
                columnCount = 8;
            }
        }
        return columnCount;
    }

    public int getRowCount() {
        if (allstockNum > 26)
            return allstockNum;
        else
            return 26;
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex >= 0) {
            HShareStockInfo info = dataAccess.getData(rowIndex);
            if (info != null) {
                if (dataAccess.isAShareData()) {
                    switch (columnIndex) {
                    case 0:
                        return BLANK_STR + info.getName();
                    case 1:
                        return Util.formatCode(info.getStockCode());
                    case 2:
                        return Util.priceFormat(info.getNominal(), 3);
                    case 3:
                        return Util.percentFormat(info.getPerChange(), 3, true, true) + BLANK_STR;
                    case 4:
                        // return Util.bigNumVolumeFormat(info.getAShareInfo().getTurnover()) + BLANK_STR;
                        return Util.bigNumVolumeFormatEx(info.getTurnover()) + BLANK_STR;
                    case 5:
                        // if (info.getAShareInfo().getShowCode() != null)
                        // return ashareString + info.getAShareInfo().getShowCode();
                        if (info.getAShareInfo().getShowCode() != null) {
                            // return this.getAShareTypeStr(info.getAShareInfo().getRealCode()) + " " +
                            // info.getAShareInfo().getShowCode();
                        	String delayType = " ";
                        	if(info.getAShareInfo().getRealCode().startsWith("A.")) {
                        		delayType = "*"; 
                        	}
                        		
                            return Util.getAShareTypeStr(info.getAShareInfo().getRealCode()) + " "
                                    + info.getAShareInfo().getShowCode() + delayType;
                        }
                    case 6:
                        return Util.priceFormat(info.getAShareInfo().getNominal(), 3);
                    case 7:
                        return Util.percentFormat(info.getAShareInfo().getPerChange(), 3, true, true);
                    case 8:
                        // return Util.bigNumVolumeFormat(info.getAShareInfo().getTurnover()) + BLANK_STR;
                        return Util.bigNumVolumeFormatEx(info.getAShareInfo().getTurnover()) + BLANK_STR;
                    case 9:
                        return Util.percentFormat(info.getAShareInfo().getPremiumPrice(), 3, true, false);
                    case 10:
                        return info.getStockCode();
                    default:
                        return "";
                    }
                } else if (dataAccess.isADRData()) {
                    switch (columnIndex) {
                    case 0:
                        return BLANK_STR + info.getName();
                    case 1:
                        return Util.formatCode(info.getStockCode());
                    case 2:
                        return Util.priceFormat(info.getNominal(), 3);
                    case 3:
                        return Util.percentFormat(info.getPerChange(), 3, true, true) + BLANK_STR;
                    case 4:
                        return Util.priceFormat(info.getAdrPerformanceInfo().getClosingPrice(), 3);
                    case 5:
                        return Util.percentFormat(info.getAdrPerformanceInfo().getPerChange(), 3, true, true)
                                + BLANK_STR;
                    case 6:
                        return Util.percentFormat(info.getAdrPerformanceInfo().getPremiumPrice(), 3, true, false);
                    default:
                        return "";
                    }
                }
            }
        }
        return "";
    }

    // private String getAShareTypeStr(String aShareCode)
    // {
    // String typeStr = "";
    // if (aShareCode != null)
    // {
    // int type = Util.getAShareType(aShareCode);
    // if (type == DataLoadScreen.AH_TYPE_SH)
    // {
    // typeStr = BLANK_STR + ResManager.getText("SectorScreen.SH") + BLANK_STR;
    // }
    // else if (type == DataLoadScreen.AH_TYPE_SZ)
    // {
    // typeStr = BLANK_STR + ResManager.getText("SectorScreen.SZ") + BLANK_STR;
    // }
    // }
    // return typeStr;
    // }

    public void setText() {
        this.fireTableRowsUpdated(-1, -1);
    }
}
