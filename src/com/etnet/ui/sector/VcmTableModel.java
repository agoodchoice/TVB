package com.etnet.ui.sector;
import javax.swing.table.AbstractTableModel;

import com.etnet.ui.ResManager;
import com.etnet.ui.sector.bean.VcmDataAccess;
import com.etnet.ui.sector.bean.VcmDataAccess.VcmRecordStruct;
import com.etnet.ui.translog.Util;

public class VcmTableModel extends AbstractTableModel {

    private String[] columnNames;
    private VcmDataAccess dataAccess;
    public int dataRow = 22;

    public VcmTableModel() {
        columnNames = new String[7];
    }

    public int getDataRow() {
        return dataRow;
    }

    public void setDataRow(int dataRow) {
        this.dataRow = dataRow;
    }

    public VcmDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(VcmDataAccess dataAccess) {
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
            VcmRecordStruct info = dataAccess.getData(rowIndex);
            return getVcmValue(info, columnIndex);
        }
        return "";
    }

    public Object getVcmValue(VcmRecordStruct info, int columnIndex) {
        if (info != null) {
            switch (columnIndex) {
            case 0:
                return " " + info.getStartTime() +"-" + info.getEndTime();
                //return Util.formatCode(info.getCode());
            case 1:
                return Util.formatCode(info.getDisplayCode());
            case 2:
                return Util.getSecName(info.getDisplayCode());
            case 3:
                return info.getRefPrice();
                //return Util.priceFormat(info.getStockChange(), 3, Util.WITHNEGATIVESIGN, true);
            case 4:
                return info.getUpperPrice();
            case 5:
                return info.getLowPrice();
            default:
                return "";
            }
        }
        return "";
    }


    
    public void setText() {
        columnNames[0] = ResManager.getText("SectorScreen.vcm.Period");
        columnNames[1] = ResManager.getText("SectorScreen.Code");
        columnNames[2] = ResManager.getText("SectorScreen.Name");
        
        columnNames[3] = ResManager.getText("SectorScreen.vcm.ReferencePrice");
        columnNames[4] = ResManager.getText("SectorScreen.vcm.UpperPrice");
        columnNames[5] = ResManager.getText("SectorScreen.vcm.LowPrice");
        columnNames[6] = "";
        
        this.fireTableRowsUpdated(-1, -1);
    }
}
