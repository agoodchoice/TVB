package com.etnet.ui.marketoverview;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.etnet.ui.ResManager;
import com.etnet.ui.marketoverview.bean.ForexDataAccess;
import com.etnet.ui.marketoverview.bean.ForexInfo;
import com.etnet.ui.translog.Util;

public class ForexTableModel extends AbstractTableModel {
    private List<String> columnNameList = new ArrayList<String>();
    private ForexDataAccess dataAccess;
    private final String blankStr = "  ";
    boolean isTopTable = true;

    public ForexTableModel() {
    }

    public ForexTableModel(boolean isTopTable) {
        this.isTopTable = isTopTable;
    }

    public ForexDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(ForexDataAccess dataAccess) {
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
        // if (dataAccess.getDataList().size() < 21)
        // return 21;
        // modified by Stephen on 14/5/2013 for add Forex screen's disclaimer
        int retCount = dataAccess.getDataList().size() + 1;
        if (!this.isTopTable) {
            retCount = dataAccess.getDataList().size();
            if (retCount < 9) {
                retCount = 9;
            }
        }
        return retCount;
        // if (dataAccess.getDataList().size() < 10)
        // return 10;
        // else
        // return dataAccess.getDataList().size();
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        // if (!this.isTopTable) {
        // if (columnIndex > 2) {
        // columnIndex = columnIndex + 2;
        // }
        // if (columnIndex > 7) {
        // return "";
        // }
        // }
        if (rowIndex >= 0) {
            ForexInfo info = dataAccess.getData(rowIndex);
            if (info != null) {
                switch (columnIndex) {
                case 0:
                    return blankStr + info.getName();
                case 1:
                    return Util.priceFormat(info.getBid(), 4);
                case 2:
                    return Util.priceFormat(info.getAsk(), 4);
                case 3:
                    // return Util.priceFormat(info.getChange(), 4);
                    // Edit by Stephen
                    return Util.priceFormatForMarketView(info.getChange(), 4, Util.WITHNEGATIVESIGN, true);
                case 4:
                    // return Util.priceFormat(info.getPerChg(), 4);
                    // Edit by Stephen
                    return Util.percentFormatForMarketView(info.getPerChg(), 4, true, true);
                case 5:
                    return Util.priceFormat(info.getHighestBid(), 4);
                case 6:
                    return Util.priceFormat(info.getLowestAsk(), 4);
                case 7:
                    // return info.getTime();
                    return this.getFormatTime(info.getTime()) + blankStr;
                default:
                    return "";
                }
            } else {
                return "";
            }
        } else
            return "";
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

        if (this.isTopTable) {
            columnNameList.add(blankStr + ResManager.getText("MktOverviewScreen.ForexName"));
        } else {
            columnNameList.add(blankStr + ResManager.getText("MktOverviewScreen.CommodityName"));
        }
        columnNameList.add(ResManager.getText("MktOverviewScreen.Bid"));
        columnNameList.add(ResManager.getText("MktOverviewScreen.Ask"));

        // if (this.isTopTable)
        {
            columnNameList.add(ResManager.getText("MktOverviewScreen.Change"));
            columnNameList.add(ResManager.getText("MktOverviewScreen.PerChg"));
        }

        columnNameList.add(ResManager.getText("MktOverviewScreen.HighestBid"));
        columnNameList.add(ResManager.getText("MktOverviewScreen.LowestAsk"));
        columnNameList.add(ResManager.getText("MktOverviewScreen.Time") + blankStr);

        // if (!this.isTopTable )
        // {
        // columnNameList.add(blankStr);
        // columnNameList.add(blankStr);
        // }

        this.fireTableRowsUpdated(-1, -1);
    }

}
