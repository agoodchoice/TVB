package com.etnet.ui.marketoverview;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.etnet.ui.ResManager;
import com.etnet.ui.marketoverview.bean.IndexDataAccess;
import com.etnet.ui.marketoverview.bean.IndexInfo;
import com.etnet.ui.translog.Util;

public class IndexTableModel extends AbstractTableModel {
    private List<String> columnNameList = new ArrayList<String>();
    private IndexDataAccess dataAccess;
    private boolean isLocalIndex = false;
    private final String blankStr = "  ";

    public IndexTableModel(boolean isLocalIndex) {
        this.isLocalIndex = isLocalIndex;
    }

    public IndexDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(IndexDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public void resetData() {
        this.fireTableDataChanged();
    }

    public String getColumnName(int i) {
        return columnNameList.get(i);
    }

    public int getColumnCount() {
        return columnNameList.size();
    }

    public int getRowCount() {
        if (dataAccess.getDataList().size() < 21)
            return 21;
        else
        // return dataAccess.getDataList().size() - 1;
        // Edit by Stephen
        if (isLocalIndex) { // stephen: add one row for remark note
            return dataAccess.getDataList().size();
        } else {
            return dataAccess.getDataList().size() + 1;
        }
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex >= 0) {
            IndexInfo info = dataAccess.getData(rowIndex);
            if (info != null) {
                if (isLocalIndex) {
                    return getLocalIndexValue(columnIndex, info);
                } else {
                    return getGlobalIndexValue(columnIndex, info);
                }
            } else {
                return "";
            }
        } else
            return "";

    }

    private Object getLocalIndexValue(int columnIndex, IndexInfo info) {
        switch (columnIndex) {
        case 0:
            return blankStr + info.getName();
            // return blankStr + info.getTcName() + " (" + info.getLevel() + ")";
        case 1:
            return Util.priceFormat(info.getNominal(), 2);
        case 2:
            // return Util.priceFormat(info.getChange(), 3);
            // Edit by Stephen
            return Util.priceFormatForMarketView(info.getChange(), 2, Util.WITHNEGATIVESIGN, true);
        case 3:
            // return Util.priceFormat(info.getPerChg(), 3);
            // Edit by Stephen
            return Util.percentFormatForMarketView(info.getPerChg(), 3, true, true);
        case 4:
            // return Util.bigNumVolumeFormat(info.getTurnover());
            // Edit by Stephen
            return (Util.bigNumVolumeFormat(info.getTurnover()).equals("1")) ? "-" : Util.bigNumVolumeFormat(info
                    .getTurnover());
        case 5:
            // Edit by Stephen
            return Util.priceFormat(info.getClose(), 2);
        case 6:
            // Edit by Stephen
            return Util.priceFormat(info.getHigh(), 2);
        case 7:
            // Edit by Stephen
            return Util.priceFormat(info.getLow(), 2);
        case 8:
            return info.getPriceUpDownStruct();
        default:
            return "";
        }
    }

    private Object getGlobalIndexValue(int columnIndex, IndexInfo info) {
        switch (columnIndex) {
        case 0:
            return blankStr + info.getName();
        case 1:
            return Util.priceFormat(info.getNominal(), 2);
        case 2:
            // return Util.priceFormat(info.getChange(), 3);
            // Edit by Stephen
            return Util.priceFormatForMarketView(info.getChange(), 2, Util.WITHNEGATIVESIGN, true);
        case 3:
            // return Util.priceFormat(info.getPerChg(), 3);
            // Edit by Stephen
            return Util.percentFormatForMarketView(info.getPerChg(), 3, true, true);
        case 4:
            // Edit by Stephen
            return Util.priceFormat(info.getClose(), 2);
        case 5:
            // Edit by Stephen
            return Util.priceFormat(info.getHigh(), 2);
        case 6:
            // Edit by Stephen
            return Util.priceFormat(info.getLow(), 2);
        case 7:
            // return info.getHkTime();
            return this.getFormatTime(info.getHkTime()) + blankStr;
        default:
            return "";
        }
    }

    private SimpleDateFormat srcDateFormat = new SimpleDateFormat("HH:mm");
    private SimpleDateFormat desDateFormat = new SimpleDateFormat("HH:mm");

    public String getFormatTime(String time) {
        String timeStr = "";
        try {
            if (time != null) {
                timeStr = desDateFormat.format(srcDateFormat.parse(time));
            }
        } catch (ParseException e) {
            timeStr = "";
            e.printStackTrace();
        }
        return timeStr;
    }

    public void setText() {
        columnNameList.clear();

        // if (isLocalIndex)
        // {
        // columnNameList.add(ResManager.getText("MktOverviewScreen.TopicIndex"));
        // }
        // else
        // {
        // columnNameList.add(ResManager.getText("MktOverviewScreen.China"));
        // }

        columnNameList.add("");

        // IndexInfo info = dataAccess.getData(0);
        // if ((info != null) && ((info.getLevel().equalsIgnoreCase("0"))))
        // {
        // columnNameList.add(blankStr + info.getName());
        // }
        // else
        // {
        // columnNameList.add("");
        // }

        columnNameList.add(ResManager.getText("MktOverviewScreen.Nominal"));
        columnNameList.add(ResManager.getText("MktOverviewScreen.Change"));
        columnNameList.add(ResManager.getText("MktOverviewScreen.PerChg"));
        if (isLocalIndex) {
            columnNameList.add(ResManager.getText("MktOverviewScreen.Turnover"));
        }
        columnNameList.add(ResManager.getText("MktOverviewScreen.Close"));
        columnNameList.add(ResManager.getText("MktOverviewScreen.High"));
        columnNameList.add(ResManager.getText("MktOverviewScreen.Low"));
        if (isLocalIndex) {
            columnNameList.add(ResManager.getText("MktOverviewScreen.UpDownStockNum") + blankStr);
        } else {
            columnNameList.add(ResManager.getText("MktOverviewScreen.HKTime") + blankStr);
        }

        this.fireTableRowsUpdated(-1, -1);
    }
}
