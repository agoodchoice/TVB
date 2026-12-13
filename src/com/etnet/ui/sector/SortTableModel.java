package com.etnet.ui.sector;

import java.awt.Font;

import javax.swing.table.AbstractTableModel;

import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.sector.panel.RiskAlertBoardPanel;
import com.etnet.ui.sector.bean.StockDataAccess;
import com.etnet.ui.sector.bean.StockInfo;
import com.etnet.ui.translog.TransPercentageBar;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.SectorUtil;

public class SortTableModel extends AbstractTableModel {
    String[] columnNames;
    StockDataAccess dataAccess;
    public int dataRow = 22;

    private String infoType;

    public SortTableModel(String type) {
        infoType = type;
        if (infoType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE)) {
            columnNames = new String[10];
        } else if (infoType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
            columnNames = new String[12];
        } else if (infoType.equals(SHHKConnectOverviewPanel.SH_HK_CONNECT_OVERVIEW)
                || infoType.equals(SHHKConnectOverviewPanel.HK_SH_CONNECT_OVERVIEW)) {
            columnNames = new String[12];
        } else if (infoType.equals(RiskAlertBoardPanel.RISK_ALERT_LIST)) {
            columnNames = new String[11];
        } else {
            columnNames = new String[12];
        }
    }

    public int getDataRow() {
        return dataRow;
    }

    public void setDataRow(int dataRow) {
        this.dataRow = dataRow;
    }

    public StockDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(StockDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public String getColumnName(int i) {
        return columnNames[i];
    }

    public int getColumnCount() {
        return columnNames.length;
    }

    public int getRowCount() {
        if (dataRow > 22)
            return dataRow;
        else
            return 22;
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex >= 0) {
            StockInfo info = dataAccess.getData(rowIndex);
            if (infoType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE)) {
                return getLocalAShareIndex(info, columnIndex);
            } else if (infoType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)
                    || infoType.equals(SHHKConnectOverviewPanel.SH_HK_CONNECT_OVERVIEW)
                    || infoType.equals(SHHKConnectOverviewPanel.HK_SH_CONNECT_OVERVIEW)) {
                return getAShareIndustry(info, columnIndex);
            } else if (infoType.equals(RiskAlertBoardPanel.RISK_ALERT_LIST)) {
                return getSTListValue(info, columnIndex);
            } else if (infoType.equals(ReitsPanel.REITS_LIST) || infoType.equals(HotSectorPanel.HOTSECTOR_LIST)) {
                return getReitsValue(info, columnIndex);
            } else {
                return getCommonValue(info, columnIndex);
            }
        }
        return "";
    }

    public Object getLocalAShareIndex(StockInfo info, int columnIndex) {
        if (info != null) {
            switch (columnIndex) {
            case 0:
                return Util.getDisCode(info.getCode());
            case 1:
                return SectorUtil.getInstance().getStockShowName(info);
            case 2:
                return Util.priceFormat(info.getNominal(), 3);
            case 3:
                return Util.priceFormat(info.getStockChange(), 3, Util.WITHNEGATIVESIGN, true);
            case 4:
                return Util.percentFormat(info.getStockChangePercent(), 3, true, true);
            case 5:
                return Util.bigNumVolumeFormatEx(info.getTurnover());
            case 6:
                return Util.priceFormat(info.getHighNominal(), 3);
            case 7:
                return Util.priceFormat(info.getLowNominal(), 3);
            case 8:
                return Util.priceFormat(info.getPeRatio(), 3) + " ";
            case 9:
            case 10:
                return "";
            default:
                return "";
            }
        }
        return "";
    }

    public Object getAShareIndustry(StockInfo info, int columnIndex) {
        if (info != null) {
            switch (columnIndex) {
            case 0:
                if (infoType.equals(SHHKConnectOverviewPanel.HK_SH_CONNECT_OVERVIEW)) {
                    return Util.formatCode(info.getCode());
                } else {
                    return Util.getDisCode(info.getCode());
                }
            case 1:
                return SectorUtil.getInstance().getStockShowName(info);
            case 2:
                return Util.priceFormat(info.getNominal(), 3);
            case 3:
                return Util.priceFormat(info.getStockChange(), 3, Util.WITHNEGATIVESIGN, true);
            case 4:
                return Util.percentFormat(info.getStockChangePercent(), 3, true, true);
            case 5:
                return info.getBarStruct();
            case 6:
                return Util.bigNumVolumeFormatEx(info.getTurnover());
            case 7:
                return info.getStockConnectSHType() == null ? "" : info.getStockConnectSHType();
            case 8:
                return Util.priceFormat(info.getHighNominal(), 3);
            case 9:
                return Util.priceFormat(info.getLowNominal(), 3);
            case 10:
                return Util.priceFormat(info.getPeRatio(), 3);
            case 11:
                return "";
            default:
                return "";
            }
        }
        return "";
    }

    public Object getSTListValue(StockInfo info, int columnIndex) {
        if (info != null) {
            switch (columnIndex) {
            case 0:
                return Util.getDisCode(info.getCode());
            case 1:
                return SectorUtil.getInstance().getStockShowName(info);
            case 2:
                return Util.priceFormat(info.getNominal(), 3);
            case 3:
                return Util.priceFormat(info.getStockChange(), 3, Util.WITHNEGATIVESIGN, true);
            case 4:
                return Util.percentFormat(info.getStockChangePercent(), 3, true, true);
            case 5:
                return info.getBarStruct();
            case 6:
                return Util.bigNumVolumeFormatEx(info.getTurnover());
            case 7:
                return Util.priceFormat(info.getHighNominal(), 3);
            case 8:
                return Util.priceFormat(info.getLowNominal(), 3);
            case 9:
                return Util.priceFormat(info.getPeRatio(), 3) + " ";
            case 10:
                return "";
            default:
                return "";
            }
        }
        return "";
    }

    public Object getReitsValue(StockInfo info, int columnIndex) {
        if (info != null) {
            switch (columnIndex) {
            case 0:
                return Util.formatCode(info.getCode());
            case 1:
                return SectorUtil.getInstance().getStockShowName(info);
            case 2:
                return Util.priceFormat(info.getNominal(), 3);
            case 3:
                return Util.priceFormat(info.getStockChange(), 3, Util.WITHNEGATIVESIGN, true);
            case 4:
                return Util.percentFormat(info.getStockChangePercent(), 3, true, true);
            case 5:
                return info.getBarStruct();
            case 6:
                return Util.bigNumVolumeFormatEx(info.getTurnover());
            case 7:
                return Util.priceFormat(info.getHighNominal(), 3);
            case 8:
                return Util.priceFormat(info.getLowNominal(), 3);
            case 9:
                return Util.bigNumVolumeFormatEx(info.getMarketCap());
            case 10:
                return Util.priceFormat(info.getPeRatio(), 3) + " ";
            case 11:
                return "";
            default:
                return "";
            }
        }
        return "";
    }

    public Object getLocalAShareIndustry(StockInfo info, int columnIndex) {
        if (info != null) {
            switch (columnIndex) {
            case 0:
                return Util.getDisCode(info.getCode());
            case 1:
                return info.getName();
            case 2:
                return Util.priceFormat(info.getNominal(), 3);
            case 3:
                return Util.priceFormat(info.getStockChange(), 3, Util.WITHNEGATIVESIGN, true);
            case 4:
                return Util.percentFormat(info.getStockChangePercent(), 3, true, true);
            case 5:
                return Util.bigNumVolumeFormatEx(info.getTurnover());
            case 6:
                return Util.priceFormat(info.getHighNominal(), 3);
            case 7:
                return Util.priceFormat(info.getLowNominal(), 3);
            case 8:
                return Util.priceFormat(info.getPeRatio(), 3);
            case 9:
            case 10:
                return "";
            default:
                return "";
            }
        }
        return "";
    }

    public Object getCommonValue(StockInfo info, int columnIndex) {
        if (info != null) {
            switch (columnIndex) {
            case 0:
                return Util.formatCode(info.getCode());
            case 1:
                return info.getName();
            case 2:
                return Util.priceFormat(info.getNominal(), 3);
            case 3:
                return Util.priceFormat(info.getStockChange(), 3, Util.WITHNEGATIVESIGN, true);
            case 4:
                return Util.percentFormat(info.getStockChangePercent(), 3, true, true);
            case 5:
                return info.getBarStruct();
            case 6:
                return Util.bigNumVolumeFormatEx(info.getTurnover());
            case 7:
                return Util.priceFormat(info.getHighNominal(), 3);
            case 8:
                return Util.priceFormat(info.getLowNominal(), 3);
            case 9:
                return Util.bigNumVolumeFormat(info.getMarketCap());
            case 10:
                return Util.priceFormat(info.getPeRatio(), 3);
            case 11:
                return "";
            default:
                return "";
            }
        }
        return "";
    }

    public void setText() {
        columnNames[0] = ResManager.getText("SectorScreen.Code");
        columnNames[1] = ResManager.getText("SectorScreen.Name");
        columnNames[3] = ResManager.getText("SectorScreen.Change");
        columnNames[4] = ResManager.getText("SectorScreen.PercentChange");
        columnNames[2] = ResManager.getText("ShHkSectorScreen.Last");
        if (infoType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE)) {
            columnNames[5] = ResManager.getText("SectorScreen.Turnover");
            columnNames[6] = ResManager.getText("SectorScreen.High");
            columnNames[7] = ResManager.getText("SectorScreen.Low");
            columnNames[8] = ResManager.getText("SectorScreen.PE");
            columnNames[9] = ResManager.getText("SectorScreen.RelatedInfo");
        } else if (infoType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)
                || infoType.equals(SHHKConnectOverviewPanel.SH_HK_CONNECT_OVERVIEW)) {
            columnNames[5] = ResManager.getText("SectorScreen.BidAskRatio");
            columnNames[6] = ResManager.getText("SectorScreen.Turnover");
            columnNames[7] = ResManager.getText("ShHkSectorScreen.AShareType");
            columnNames[8] = ResManager.getText("SectorScreen.High");
            columnNames[9] = ResManager.getText("SectorScreen.Low");
            columnNames[10] = ResManager.getText("SectorScreen.PE");
            columnNames[11] = ResManager.getText("SectorScreen.RelatedInfo");
        } else if (infoType.equals(SHHKConnectOverviewPanel.HK_SH_CONNECT_OVERVIEW)) {
            columnNames[2] = ResManager.getText("SectorScreen.Nominal");
            columnNames[5] = ResManager.getText("SectorScreen.BidAskRatio");
            columnNames[6] = ResManager.getText("SectorScreen.Turnover");
            columnNames[7] = ResManager.getText("ShHkSectorScreen.AShareType");
            columnNames[8] = ResManager.getText("SectorScreen.High");
            columnNames[9] = ResManager.getText("SectorScreen.Low");
            columnNames[10] = ResManager.getText("SectorScreen.PE");
            columnNames[11] = ResManager.getText("SectorScreen.RelatedInfo");
        } else if (infoType.equals(RiskAlertBoardPanel.RISK_ALERT_LIST)) {
            columnNames[5] = ResManager.getText("SectorScreen.BidAskRatio");
            columnNames[6] = ResManager.getText("SectorScreen.Turnover");
            columnNames[7] = ResManager.getText("SectorScreen.High");
            columnNames[8] = ResManager.getText("SectorScreen.Low");
            columnNames[9] = ResManager.getText("SectorScreen.PE");
            columnNames[10] = ResManager.getText("SectorScreen.RelatedInfo");
        } else if (infoType.equals(ReitsPanel.REITS_LIST) || infoType.equals(HotSectorPanel.HOTSECTOR_LIST)) {
            columnNames[2] = ResManager.getText("SectorScreen.Nominal");
            columnNames[5] = ResManager.getText("SectorScreen.BidAskRatio");
            columnNames[6] = ResManager.getText("SectorScreen.Turnover");
            columnNames[7] = ResManager.getText("SectorScreen.High");
            columnNames[8] = ResManager.getText("SectorScreen.Low");
            columnNames[9] = ResManager.getText("SectorScreen.MktCap");
            columnNames[10] = ResManager.getText("SectorScreen.PE");
            columnNames[11] = ResManager.getText("SectorScreen.RelatedInfo");
        } else {
            columnNames[2] = ResManager.getText("SectorScreen.Nominal");
            columnNames[5] = ResManager.getText("SectorScreen.BidAskRatio");
            columnNames[6] = ResManager.getText("SectorScreen.Turnover");
            columnNames[7] = ResManager.getText("SectorScreen.High");
            columnNames[8] = ResManager.getText("SectorScreen.Low");
            columnNames[9] = ResManager.getText("SectorScreen.Market");
            columnNames[10] = ResManager.getText("SectorScreen.PE");
            columnNames[11] = ResManager.getText("SectorScreen.RelatedInfo");
        }

        this.fireTableRowsUpdated(-1, -1);
    }

    public String getInfoType() {
        return infoType;
    }

    public void setInfoType(String infoType) {
        this.infoType = infoType;
    }
}