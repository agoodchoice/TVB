package com.etnet.ui.sector;

import javax.swing.table.AbstractTableModel;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.sector.panel.AShareTopFiftySecPanel;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.toprank.bean.StockDataAccess;
import com.etnet.ui.toprank.bean.StockInfo;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.SectorUtil;

public class TopFiftyTableModel extends AbstractTableModel {
    private int colCount_stk_common = 11;
    private int colCount_stk_52w = 12;
    private int colCount_war_cbbc = 10;
    private int colCount_ashare = 13;
    private String[] columnNames_stk_common = new String[colCount_stk_common + 1];
    private String[] columnNames_stk_52w_high = new String[colCount_stk_52w + 1];
    private String[] columnNames_stk_52w_low = new String[colCount_stk_52w + 1];
    private String[] columnNames_war_cbbc = new String[colCount_war_cbbc + 1];
    private String[] columnNames_ashare = new String[colCount_ashare];
    private String[] columnNames;

    int secType;
    int columnCount;

    StockDataAccess dataAccess;
    private static final String BLANK_STR = " ";
    private ScreenViewType screenViewType = ScreenViewType.FIQ_MQ;
    private int totalRowCount = 0;

    public TopFiftyTableModel() {
        super();
    }

    public TopFiftyTableModel(ScreenViewType screenViewType) {
        super();
        this.screenViewType = screenViewType;
        if (this.screenViewType == ScreenViewType.FIQ) {
            colCount_stk_common = colCount_stk_common + 1;
            colCount_stk_52w = colCount_stk_52w + 1;
            colCount_war_cbbc = colCount_war_cbbc + 1;
        }
    }

    public ScreenViewType getScreenViewType() {
        return screenViewType;
    }

    public StockDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(StockDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public void resetData() {
        this.fireTableDataChanged();
    }

    public int getColumnCount() {
        return columnCount;
    }

    public String getColumnName(int i) {
        return columnNames[i];
    }

    public synchronized int getRowCount() {
        // if (dataAccess.getDataList().size() < 22)
        // return 22;
        // else
        // return dataAccess.getDataList().size();
        int retRowCount = this.totalRowCount;

        if (retRowCount < 22) {
            retRowCount = 22;
        }

        return retRowCount;
    }

    public synchronized Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex >= 0) {
            StockInfo si = dataAccess.getData(rowIndex);
            if (si != null) {
                switch (secType) {
                case TopFiftySecPanel.TYPE_STK_COMMON: {
                    return getValueAtStkCommon(rowIndex, columnIndex, si);
                }
                case TopFiftySecPanel.TYPE_STK_52W_HIGHT: {
                    return getValueAtStk52wHigh(rowIndex, columnIndex, si);
                }
                case TopFiftySecPanel.TYPE_STK_52W_LOW: {
                    return getValueAtStk52wLow(rowIndex, columnIndex, si);
                }
                case TopFiftySecPanel.TYPE_WAR_CBBC: {
                    return getValueAtWarCBBC(rowIndex, columnIndex, si);
                }
                case AShareTopFiftySecPanel.TYPE_ASHARE:
                case AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_HIGHT:
                case AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_LOW:
                case AShareTopFiftySecPanel.TYPE_ASHARE_STK_UP_LIMIT:
                case AShareTopFiftySecPanel.TYPE_ASHARE_STK_DOWN_LIMIT: {
                    return getValueAtStkAShare(rowIndex, columnIndex, si);
                }
                default:
                }
            }
            return "";
        } else
            return "";
    }

    private Object getValueAtWarCBBC(int rowIndex, int columnIndex, StockInfo si) {
        if (screenViewType != ScreenViewType.FIQ && columnIndex >= 8) {
            columnIndex = columnIndex + 1;
        }

        switch (columnIndex) {
        case 0:
            return BLANK_STR + Integer.toString(rowIndex + 1) + ".";
        case 1:
            return Util.formatCode(si.getCode());
        case 2:
            return si.getName();
        case 3:
            return Util.priceFormat(si.getNominal(), 3);
        case 4:
            return Util.priceFormat(si.getStockChange(), 3, Util.WITHNEGATIVESIGN, true);
        case 5:
            return Util.percentFormat(si.getStockChangePercent(), 3, true, true);
        case 6:
            // return Util.bigNumVolumeFormat(si.getTurnover());
            return Util.bigNumVolumeFormatEx(si.getTurnover());
        case 7:
            // return Util.bigNumVolumeFormat(si.getVolume());
            return Util.bigNumVolumeFormatEx(si.getVolume());
        case 8:
            // return Util.bigNumVolumeFormat(si.getVolume());
            return si.getCurrencyType(); // Added by Rocky

        case 9:
            return Util.formatLong(si.getNoOfTrans());
        case 10:
            return "";
        default:
            return "";
        }
    }

    private Object getValueAtStk52wLow(int rowIndex, int columnIndex, StockInfo si) {
        if (screenViewType != ScreenViewType.FIQ && columnIndex >= 8) {
            columnIndex = columnIndex + 1;
        }

        switch (columnIndex) {
        case 0:
            return BLANK_STR + Integer.toString(rowIndex + 1) + ".";
        case 1:
            return Util.formatCode(si.getCode());
        case 2:
            return si.getName();
        case 3:
            return Util.priceFormat(si.getNominal(), 3);
        case 4:
            return Util.priceFormat(si.getStockChange(), 3, Util.WITHNEGATIVESIGN, true);
        case 5:
            return Util.percentFormat(si.getStockChangePercent(), 3, true, true);
        case 6:
            return Util.priceFormat(si.getLow(), 3);
        case 7:
            // return Util.bigNumVolumeFormat(si.getTurnover());
            return Util.bigNumVolumeFormatEx(si.getTurnover());
        case 8:
            // return Util.bigNumVolumeFormat(si.getVolume());
            return si.getCurrencyType(); // Added by Rocky

        case 9:
            // return Util.bigNumVolumeFormat(si.getVolume());
            return Util.bigNumVolumeFormatEx(si.getVolume());
        case 10:
            return Util.formatLong(si.getNoOfTrans());
        case 11:
            return BLANK_STR + Util.getIndustryNameBySecCode(si.getCode());
        case 12:
            return "";
        default:
            return "";
        }
    }

    private Object getValueAtStk52wHigh(int rowIndex, int columnIndex, StockInfo si) {
        if (screenViewType != ScreenViewType.FIQ && columnIndex >= 8) {
            columnIndex = columnIndex + 1;
        }

        switch (columnIndex) {
        case 0:
            return BLANK_STR + Integer.toString(rowIndex + 1) + ".";
        case 1:
            return Util.formatCode(si.getCode());
        case 2:
            return si.getName();
        case 3:
            return Util.priceFormat(si.getNominal(), 3);
        case 4:
            return Util.priceFormat(si.getStockChange(), 3, Util.WITHNEGATIVESIGN, true);
        case 5:
            return Util.percentFormat(si.getStockChangePercent(), 3, true, true);
        case 6:
            return Util.priceFormat(si.getHigh(), 3);
        case 7:
            // return Util.bigNumVolumeFormat(si.getTurnover());
            return Util.bigNumVolumeFormatEx(si.getTurnover());

        case 8:
            // return Util.bigNumVolumeFormat(si.getVolume());
            return si.getCurrencyType(); // Added by Rocky

        case 9:
            // return Util.bigNumVolumeFormat(si.getVolume());
            return Util.bigNumVolumeFormatEx(si.getVolume());
        case 10:
            return Util.formatLong(si.getNoOfTrans());
        case 11:
            return BLANK_STR + Util.getIndustryNameBySecCode(si.getCode());
        case 12:
            return "";
        default:
            return "";
        }
    }

    private Object getValueAtStkCommon(int rowIndex, int columnIndex, StockInfo si) {

        if (screenViewType != ScreenViewType.FIQ && columnIndex >= 8) {
            columnIndex = columnIndex + 1;
        }

        switch (columnIndex) {
        case 0:
            return BLANK_STR + Integer.toString(rowIndex + 1) + ".";
        case 1:
            return Util.formatCode(si.getCode());
        case 2:
            return si.getName();
        case 3:
            return Util.priceFormat(si.getNominal(), 3);
        case 4:
            return Util.priceFormat(si.getStockChange(), 3, Util.WITHNEGATIVESIGN, true);
        case 5:
            return Util.percentFormat(si.getStockChangePercent(), 3, true, true);
        case 6:
            // return Util.bigNumVolumeFormat(si.getTurnover());
            return Util.bigNumVolumeFormatEx(si.getTurnover());
        case 7:
            // return Util.bigNumVolumeFormat(si.getVolume());
            return Util.bigNumVolumeFormatEx(si.getVolume());
        case 8:
            // return Util.bigNumVolumeFormat(si.getVolume());
            return si.getCurrencyType();// .substring(1,3); //Added by Rokcy to handle Currency type
        case 9:
            return Util.formatLong(si.getNoOfTrans());
        case 10:
            return BLANK_STR + Util.getIndustryNameBySecCode(si.getCode());
        case 11:
            return "";
        default:
            return "";
        }
    }

    private Object getValueAtStkAShare(int rowIndex, int columnIndex, StockInfo si) {
        switch (columnIndex) {
        case 0:
            return BLANK_STR + Integer.toString(rowIndex + 1) + ".";
        case 1:
            return Util.getDisCode(si.getCode());
        case 2:
            return SectorUtil.getInstance().getTopFiftyStockName(si);
        case 3:
            return Util.priceFormat(si.getNominal(), 3);
        case 4:
            return Util.priceFormat(si.getStockChange(), 3, Util.WITHNEGATIVESIGN, true);
        case 5:
            return Util.percentFormat(si.getStockChangePercent(), 3, true, true);
        case 6:
            return Util.bigNumVolumeFormatEx(si.getTurnover());
        case 7:
            return Util.bigNumVolumeFormatEx(si.getVolume());
        case 8:
            return Util.formatLong(si.getNoOfTrans());
        case 9:
            return si.getStockConnectType() == null ? "" : si.getStockConnectType();
        case 10:
            String industryCode = StaticDataController.getAShareIndustryCode(si.getCode());
            if (industryCode == null) {
                return "";
            }
            return BLANK_STR + StaticDataController.getAShareIndustryName(industryCode, ResManager.getLanguage());
        case 11:
            return si.getCurrencyType();
        case 12:
            return "";
        default:
            return "";
        }
    }

    public void setText() {
        /* stock common */
        int colIndex = 0;
        if (secType == AShareTopFiftySecPanel.TYPE_ASHARE
                || secType == AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_HIGHT
                || secType == AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_LOW
                || secType == AShareTopFiftySecPanel.TYPE_ASHARE_STK_UP_LIMIT
                || secType == AShareTopFiftySecPanel.TYPE_ASHARE_STK_DOWN_LIMIT) {
            colIndex = 0;
            columnNames_ashare[colIndex++] = ResManager.getText("SectorScreen.Empty");
            columnNames_ashare[colIndex++] = ResManager.getText("SectorScreen.Code");
            columnNames_ashare[colIndex++] = ResManager.getText("SectorScreen.Name");
            columnNames_ashare[colIndex++] = ResManager.getText("ShHkSectorScreen.Last");
            columnNames_ashare[colIndex++] = ResManager.getText("SectorScreen.Change");
            columnNames_ashare[colIndex++] = ResManager.getText("SectorScreen.PercentChange");
            columnNames_ashare[colIndex++] = ResManager.getText("SectorScreen.Turnover");
            columnNames_ashare[colIndex++] = ResManager.getText("SectorScreen.TranShares");
            columnNames_ashare[colIndex++] = ResManager.getText("SectorScreen.NumberOfTran");
            columnNames_ashare[colIndex++] = ResManager.getText("ShHkSectorScreen.AShareType");
            columnNames_ashare[colIndex++] = BLANK_STR + ResManager.getText("SectorScreen.Industry");
            columnNames_ashare[colIndex++] = ResManager.getText("SectorScreen.Currency"); // Added by Rocky
            columnNames_ashare[colIndex++] = ResManager.getText("SectorScreen.RelatedInfo");
        } else {
            colIndex = 0;
            columnNames_stk_common[colIndex++] = ResManager.getText("SectorScreen.Empty");
            columnNames_stk_common[colIndex++] = ResManager.getText("SectorScreen.Code");
            columnNames_stk_common[colIndex++] = ResManager.getText("SectorScreen.Name");
            columnNames_stk_common[colIndex++] = ResManager.getText("SectorScreen.Nominal");
            columnNames_stk_common[colIndex++] = ResManager.getText("SectorScreen.Change");
            columnNames_stk_common[colIndex++] = ResManager.getText("SectorScreen.PercentChange");
            columnNames_stk_common[colIndex++] = ResManager.getText("SectorScreen.Turnover");
            columnNames_stk_common[colIndex++] = ResManager.getText("SectorScreen.TranShares");
            if (this.screenViewType == ScreenViewType.FIQ) {
                columnNames_stk_common[colIndex++] = ResManager.getText("SectorScreen.Currency"); // Added by Rocky
            }
            columnNames_stk_common[colIndex++] = ResManager.getText("SectorScreen.NumberOfTran");
            columnNames_stk_common[colIndex++] = BLANK_STR + ResManager.getText("SectorScreen.Industry");
            columnNames_stk_common[colIndex++] = ResManager.getText("SectorScreen.RelatedInfo");

            /* warrant & CBBC */
            colIndex = 0;
            columnNames_war_cbbc[colIndex++] = ResManager.getText("SectorScreen.Empty");
            columnNames_war_cbbc[colIndex++] = ResManager.getText("SectorScreen.Code");
            columnNames_war_cbbc[colIndex++] = ResManager.getText("SectorScreen.Name");
            columnNames_war_cbbc[colIndex++] = ResManager.getText("SectorScreen.Nominal");
            columnNames_war_cbbc[colIndex++] = ResManager.getText("SectorScreen.Change");
            columnNames_war_cbbc[colIndex++] = ResManager.getText("SectorScreen.PercentChange");
            columnNames_war_cbbc[colIndex++] = ResManager.getText("SectorScreen.Turnover");
            columnNames_war_cbbc[colIndex++] = ResManager.getText("SectorScreen.TranShares");
            if (this.screenViewType == ScreenViewType.FIQ) {
                columnNames_war_cbbc[colIndex++] = ResManager.getText("SectorScreen.Currency"); // Added by Rocky
            }
            columnNames_war_cbbc[colIndex++] = ResManager.getText("SectorScreen.NumberOfTran");
            columnNames_war_cbbc[colIndex++] = ResManager.getText("SectorScreen.RelatedInfo");
        }

        /* stock 52 week high */
        colIndex = 0;
        columnNames_stk_52w_high[colIndex++] = ResManager.getText("SectorScreen.Empty");
        columnNames_stk_52w_high[colIndex++] = ResManager.getText("SectorScreen.Code");
        columnNames_stk_52w_high[colIndex++] = ResManager.getText("SectorScreen.Name");
        columnNames_stk_52w_high[colIndex++] = ResManager.getText("SectorScreen.Nominal");
        columnNames_stk_52w_high[colIndex++] = ResManager.getText("SectorScreen.Change");
        columnNames_stk_52w_high[colIndex++] = ResManager.getText("SectorScreen.PercentChange");
        columnNames_stk_52w_high[colIndex++] = ResManager.getText("SectorScreen.High");
        columnNames_stk_52w_high[colIndex++] = ResManager.getText("SectorScreen.Turnover");
        if (this.screenViewType == ScreenViewType.FIQ) {
            columnNames_stk_52w_high[colIndex++] = ResManager.getText("SectorScreen.Currency"); // Added by Rocky
        }
        columnNames_stk_52w_high[colIndex++] = ResManager.getText("SectorScreen.TranShares");
        columnNames_stk_52w_high[colIndex++] = ResManager.getText("SectorScreen.NumberOfTran");
        columnNames_stk_52w_high[colIndex++] = BLANK_STR + ResManager.getText("SectorScreen.Industry");
        columnNames_stk_52w_high[colIndex++] = ResManager.getText("SectorScreen.RelatedInfo");

        /* stock 52 week low */
        colIndex = 0;
        columnNames_stk_52w_low[colIndex++] = ResManager.getText("SectorScreen.Empty");
        columnNames_stk_52w_low[colIndex++] = ResManager.getText("SectorScreen.Code");
        columnNames_stk_52w_low[colIndex++] = ResManager.getText("SectorScreen.Name");
        columnNames_stk_52w_low[colIndex++] = ResManager.getText("SectorScreen.Nominal");
        columnNames_stk_52w_low[colIndex++] = ResManager.getText("SectorScreen.Change");
        columnNames_stk_52w_low[colIndex++] = ResManager.getText("SectorScreen.PercentChange");
        columnNames_stk_52w_low[colIndex++] = ResManager.getText("SectorScreen.Low");
        columnNames_stk_52w_low[colIndex++] = ResManager.getText("SectorScreen.Turnover");
        if (this.screenViewType == ScreenViewType.FIQ) {
            columnNames_stk_52w_low[colIndex++] = ResManager.getText("SectorScreen.Currency"); // Added by Rocky
        }
        columnNames_stk_52w_low[colIndex++] = ResManager.getText("SectorScreen.TranShares");
        columnNames_stk_52w_low[colIndex++] = ResManager.getText("SectorScreen.NumberOfTran");
        columnNames_stk_52w_low[colIndex++] = BLANK_STR + ResManager.getText("SectorScreen.Industry");
        columnNames_stk_52w_low[colIndex++] = ResManager.getText("SectorScreen.RelatedInfo");

        this.fireTableRowsUpdated(-1, -1);
    }

    public int getSecType() {
        return secType;
    }

    public void setSecType(int secType) {
        this.secType = secType;

        switch (secType) {
        case TopFiftySecPanel.TYPE_STK_COMMON: {
            columnCount = colCount_stk_common;
            columnNames = columnNames_stk_common;
            break;
        }
        case TopFiftySecPanel.TYPE_STK_52W_HIGHT: {
            columnCount = colCount_stk_52w;
            columnNames = columnNames_stk_52w_high;
            break;
        }
        case TopFiftySecPanel.TYPE_STK_52W_LOW: {
            columnCount = colCount_stk_52w;
            columnNames = columnNames_stk_52w_low;
            break;
        }
        case TopFiftySecPanel.TYPE_WAR_CBBC: {
            columnCount = colCount_war_cbbc;
            columnNames = columnNames_war_cbbc;
            break;
        }
        case AShareTopFiftySecPanel.TYPE_ASHARE:
        case AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_HIGHT:
        case AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_LOW:
        case AShareTopFiftySecPanel.TYPE_ASHARE_STK_UP_LIMIT:
        case AShareTopFiftySecPanel.TYPE_ASHARE_STK_DOWN_LIMIT: {
            columnCount = colCount_ashare;
            columnNames = columnNames_ashare;
            break;
        }
        default: {
            columnCount = 0;
            columnNames = null;
            break;
        }
        }
    }

    public int getTotalRowCount() {
        return totalRowCount;
    }

    public void setTotalRowCount(int total) {
        this.totalRowCount = total;
    }

}
