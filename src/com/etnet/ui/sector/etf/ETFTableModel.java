package com.etnet.ui.sector.etf;

import javax.swing.table.AbstractTableModel;

import com.etnet.ui.ResManager;
import com.etnet.ui.sector.bean.EtfDataAccess;
import com.etnet.ui.sector.bean.EtfStockInfo;
import com.etnet.ui.translog.Util;

public class ETFTableModel extends AbstractTableModel {
    private static final long serialVersionUID = 1L;
    private String[] columnNames;
    private EtfDataAccess dataAccess;
    public int dataRow = 22;

    public ETFTableModel() {
        columnNames = new String[9];
    }

    public int getDataRow() {
        return dataRow;
    }

    public void setDataRow(int dataRow) {
        this.dataRow = dataRow;
    }

    public EtfDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(EtfDataAccess dataAccess) {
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
            EtfStockInfo info = dataAccess.getData(rowIndex);
            return getEtfValue(info, columnIndex);
        }
        return "";
    }

    public Object getEtfValue(EtfStockInfo info, int columnIndex) {
        if (info != null) {
            switch (columnIndex) {
            case 0:
                return Util.formatCode(info.getCode());
            case 1:
                return getEtfStockShowName(info);
            case 2:
                return Util.priceFormat(info.getNominal(), 3);
            case 3:
                return Util.priceFormat(info.getStockChange(), 3, Util.WITHNEGATIVESIGN, true);
            case 4:
                return Util.percentFormat(info.getStockChangePercent(), 3, true, true);
            case 5:
                return Util.priceFormat(info.getNav(), 3);
            case 6:
                // return Util.priceFormat(info.getPrem(), 3, Util.WITHNEGATIVESIGN, false) + "%";
                return Util.percentFormat(info.getPrem(), 3, true, true);
            case 7:
                return "  " + info.getUnderlyAssetName();
            case 8:
                return info.getAssetName();
            default:
                return "";
            }
        }
        return "";
    }

    private String getEtfStockShowName(EtfStockInfo info) {
        if (info.getEventReminder() != null && !info.getEventReminder().equals("")) {
            if (info.getEventReminder().length() > 1 && info.getEventReminder().endsWith("2")) {
                return info.getName();
            }
            if (ResManager.getLanguage() == ResManager.ENG) {
                return info.getEventReminder() + " " + info.getName();
            } else {
                return info.getEventReminder() + info.getName();
            }
        }
        return info.getName();
    }

    public void setText() {
        columnNames[0] = ResManager.getText("SectorScreen.Code");
        columnNames[1] = ResManager.getText("SectorScreen.Name");
        columnNames[2] = ResManager.getText("SectorScreen.Nominal");
        columnNames[3] = ResManager.getText("SectorScreen.Change");
        columnNames[4] = ResManager.getText("SectorScreen.PercentChange");
        columnNames[5] = ResManager.getText("SectorScreen.NAV");
        columnNames[6] = ResManager.getText("SectorScreen.Prem");
        columnNames[7] = ResManager.getText("SectorScreen.UnderlyingAsset");
        columnNames[8] = ResManager.getText("SectorScreen.Asset");

        this.fireTableRowsUpdated(-1, -1);
    }
}