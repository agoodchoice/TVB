package com.etnet.ui.sector;

import javax.swing.table.AbstractTableModel;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.sector.bean.IndustryDataAccess;
import com.etnet.ui.sector.bean.IndustryInfo;
import com.etnet.ui.translog.Util;

public class IndustryTableModel extends AbstractTableModel {
    private static final String BLANK_STR = " ";
    String[] columnName = new String[8];
    IndustryDataAccess dataAccess;
    public int allIndustryNum = 26;
    public int outstandingIndustryNum = 5;
    public int szIndustryNum = 26;

    private int dataType = 0;

    private String industryType = IndustryConstituentsPanel.INDUSTRY_CONSTITUENT;

    private boolean isSZShare = false;

    public IndustryTableModel(String industryType) {
        this.industryType = industryType;
    }

    public void setDataType(int dataType) {
        this.dataType = dataType;
    }

    public int getIndustryNum() {
        return allIndustryNum;
    }

    public void setIndustryNum(int allIndustryNum) {
        this.allIndustryNum = allIndustryNum;
    }

    public int getSzIndustryNum() {
        return szIndustryNum;
    }

    public void setSzIndustryNum(int szIndustryNum) {
        this.szIndustryNum = szIndustryNum;
    }

    public IndustryDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(IndustryDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public int getColumnCount() {
        if (industryType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
            return 6;
        }
        return 8;
    }

    public String getColumnName(int columnIndex) {
        return columnName[columnIndex];
    }

    public int getRowCount() {
        int ret = allIndustryNum;
        if (dataType != IndustryTablePanel.CommonType) {
            ret = outstandingIndustryNum;
        } else {
            if (isSZShare) {
                ret = szIndustryNum;
            }
        }

        return ret;
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex >= 0) {
            IndustryInfo info = dataAccess.getData(rowIndex, this.dataType);
            if (industryType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT)) {
                return getIndustryVal(info, columnIndex);
            } else {
                return getIndustryAShareVal(info, columnIndex);
            }
        }
        return "";
    }

    public Object getIndustryAShareVal(IndustryInfo info, int columnIndex) {
        if (info != null) {
            switch (columnIndex) {
            case 0:
                return BLANK_STR
                        + StaticDataController.getAShareIndustryName(info.getIndustryCode(), ResManager.getLanguage());
            case 1:
                return Util.percentFormat(info.getAvgChange(), 2, true, true);
            case 2:
                return info.getUpDownStockNum();
            case 3:
                return Util.bigNumVolumeFormatEx(info.getTurnover());
            case 4:
                String industryCode = info.getIndustryCode();
                try {
                    return StaticDataController.getAShareNumForIndustry(industryCode) + " ";
                } catch (Exception e) {
                    return 0 + "";
                }
            case 5:
                return info.getBuySellRatio();
            default:
                return "";
            }
        }
        return "";
    }

    public Object getIndustryVal(IndustryInfo info, int columnIndex) {
        if (info != null) {
            switch (columnIndex) {
            case 0:
                return BLANK_STR + info.getIndustryName();
            case 1:
                return Util.percentFormat(info.getAvgChange(), 2, true, true);
            case 2:
                return info.getUpDownStockNum();
            case 3:
                return Util.bigNumVolumeFormatEx(info.getTurnover());
            case 4:
                return Util.percentFormat(info.getPerOfMarket(), 3, false, false);
            case 5:
                return Util.bigNumVolumeFormatEx(info.getLastDayTurnover());
            case 6:
                return Util.percentFormat(info.getLastDayPerOfMarket(), 3, false, false);
            case 7:
                return info.getBuySellRatio();
            default:
                return "";
            }
        }
        return "";
    }

    public void setText() {
        columnName[0] = BLANK_STR + ResManager.getText("SectorScreen.Industry");
        if (dataType == IndustryTablePanel.CommonType) {
            columnName[1] = ResManager.getText("SectorScreen.AvgChg");
        } else if (dataType == IndustryTablePanel.Top5DownChangeType) {
            columnName[1] = ResManager.getText("SectorScreen.AvgChg4Loster");
        } else if (dataType == IndustryTablePanel.Top5UpChangeType) {
            columnName[1] = ResManager.getText("SectorScreen.AvgChg4Gainer");
        }
        columnName[2] = ResManager.getText("SectorScreen.UpDownStock");
        columnName[3] = ResManager.getText("SectorScreen.Turnover");
        if (industryType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
            if (isSZShare) {
                columnName[4] = ResManager.getText("ShHkSectorScreen.NoOfSZHK");
            } else {
                columnName[4] = ResManager.getText("ShHkSectorScreen.NoOfSHHK");
            }
            columnName[5] = ResManager.getText("SectorScreen.SummaryBidAskRatio");
        } else {
            columnName[4] = ResManager.getText("SectorScreen.PerOfMarket");
            columnName[5] = ResManager.getText("SectorScreen.LastDayTurnover");
            columnName[6] = ResManager.getText("SectorScreen.PerOfMarket");
            columnName[7] = ResManager.getText("SectorScreen.SummaryBidAskRatio");
        }
        this.fireTableRowsUpdated(-1, -1);
    }

    public void changeColomnName(boolean isSZShare) {
        if (industryType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
            this.isSZShare = isSZShare;
            if (isSZShare) {
                columnName[4] = ResManager.getText("ShHkSectorScreen.NoOfSZHK");
            } else {
                columnName[4] = ResManager.getText("ShHkSectorScreen.NoOfSHHK");
            }
        } else {
            columnName[4] = ResManager.getText("SectorScreen.PerOfMarket");
        }
    }

}
