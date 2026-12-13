package com.etnet.ui.monitorlist;

import javax.swing.table.AbstractTableModel;

import com.etnet.storage.staticdata.IndexBaseInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.futures.futuresquotation.bean.SingleFutureListInfo;
import com.etnet.ui.futures.options.bean.SingleOptionListInfo;
import com.etnet.ui.monitorlist.bean.CodeSearchDataAccess;
import com.etnet.ui.monitorlist.bean.WarrantListInfo;
import com.etnet.ui.singlequote.bean.SecurityInfo;
import com.etnet.ui.translog.Util;

public class CodeSearchListTableModel extends AbstractTableModel {
    // final String[] columnNames = new String[3];
    final String[] columnNames = new String[3];

    public int dataRow;
    public int page;

    public int getDataRow() {
        return dataRow;
    }

    public void setDataRow(int dataRow) {
        this.dataRow = dataRow;
    }

    CodeSearchDataAccess dataAccess;

    private int pageSize = 10;

    public CodeSearchDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(CodeSearchDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public String getColumnName(int i) {
        return columnNames[i];
    }

    public int getColumnCount() {
        // return 3;
        return 3;
    }

    public int getRowCount() {
        return pageSize;
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex >= 0) {
            SecurityInfo secInfo = null;
            IndexBaseInfo indexInfo = null;
            SingleFutureListInfo futureInfo = null;
            WarrantListInfo warrantInfo = null;
            SingleOptionListInfo optionInfo = null;
            IndexFutStruct chartInfo = null;

            if (dataAccess.getData(rowIndex) instanceof SecurityInfo) {
                secInfo = (SecurityInfo) dataAccess.getData(rowIndex);
            } else if (dataAccess.getData(rowIndex) instanceof IndexBaseInfo) {
                indexInfo = (IndexBaseInfo) dataAccess.getData(rowIndex);
            } else if (dataAccess.getData(rowIndex) instanceof SingleFutureListInfo) {
                futureInfo = (SingleFutureListInfo) dataAccess.getData(rowIndex);
            } else if (dataAccess.getData(rowIndex) instanceof WarrantListInfo) {
                warrantInfo = (WarrantListInfo) dataAccess.getData(rowIndex);
            } else if (dataAccess.getData(rowIndex) instanceof SingleOptionListInfo) {
                optionInfo = (SingleOptionListInfo) dataAccess.getData(rowIndex);
            } else if (dataAccess.getData(rowIndex) instanceof IndexFutStruct) {
                chartInfo = (IndexFutStruct) dataAccess.getData(rowIndex);
            }

            if (secInfo != null) {
                switch (columnIndex) {
                case 0:
                    return "  " + Util.getDisCode(Util.formatCode(secInfo.getCode()));
                    // return (page*10)+rowIndex;
                case 1:
                    // return "  " + getNotNullValue(secInfo.getSecChiName());
                    return getNotNullValue(secInfo.getSecChiName());
                case 2:
                    return getNotNullValue(secInfo.getSecEngName());
                    // case 3:
                    // return getNotNullValue(secInfo.getIndustryName());
                }
            } else if (indexInfo != null) {
                switch (columnIndex) {
                case 0:
                    // return info.getCode();
                    return "  " + Util.formatCode(indexInfo.getCode());
                    // return (page*10)+rowIndex;
                case 1:
                    // return "  " + getNotNullValue(indexInfo.getTcName());
                    return getNotNullValue(indexInfo.getTcName());
                case 2:
                    // return "  " + getNotNullValue(indexInfo.getEnName());
                    return getNotNullValue(indexInfo.getEnName());
                }
            } else if (futureInfo != null) {
                switch (columnIndex) {
                case 0:
                    // return "  " + futureInfo.getCode();
                    return "  " + futureInfo.getDispCode();
                    // return (page*10)+rowIndex;
                case 1:
                    if (ResManager.getLanguage() == 1) {
                        return getNotNullValue(futureInfo.getSecChiSCName());
                    } else {
                        return getNotNullValue(futureInfo.getSecChiName());
                    }
                case 2:
                    return getNotNullValue(futureInfo.getSecEngName());
                }
            } else if (warrantInfo != null) {
                switch (columnIndex) {
                case 0:
                    return "  " + warrantInfo.getCode();
                case 1:
                    if (ResManager.getLanguage() == 1) {
                        return getNotNullValue(warrantInfo.getSecChiSCName());
                    } else {
                        return getNotNullValue(warrantInfo.getSecChiName());
                    }
                case 2:
                    return getNotNullValue(warrantInfo.getSecEngName());
                }
            } else if (optionInfo != null) {
                switch (columnIndex) {
                case 0:
                    return "  " + optionInfo.getCode();
                    // return (page*10)+rowIndex;
                case 1:
                    if (ResManager.getLanguage() == 1) {
                        return getNotNullValue(optionInfo.getSecChiSCName());
                    } else {
                        return getNotNullValue(optionInfo.getSecChiName());
                    }
                case 2:
                    return getNotNullValue(optionInfo.getSecEngName());
                }
            } else if (chartInfo != null) {
                switch (columnIndex) {
                case 0:
                    return "  " + chartInfo.getHSCode();
                    // return (page*10)+rowIndex;
                case 1:
                    if (ResManager.getLanguage() == 1)
                        // return "  " + getNotNullValue(chartInfo.getchiName());
                        return getNotNullValue(chartInfo.getchiName());
                    else
                        return getNotNullValue(chartInfo.gettcName());
                case 2:
                    return getNotNullValue(chartInfo.getengName());
                }
            }
        }
        return "";
    }

    private static String getNotNullValue(String str) {
        if (str == null) {
            return "";
        }
        return str;
    }

    public void setText() {
        columnNames[0] = ResManager.getText("SecurityListScreen.Code");
        columnNames[1] = ResManager.getText("SecurityListScreen.EnglishName");
        columnNames[2] = ResManager.getText("SecurityListScreen.ChiName");
        // columnNames[4] = ResManager.getText("SecurityListScreen.Industry");
    }

    public void setPage(int page) {
        this.page = page;
    }
    
    public void setPageSize(int pageSize){
        this.pageSize  = pageSize;
    }

}
