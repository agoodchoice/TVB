package com.etnet.ui.sector.dtdc;

import javax.swing.table.AbstractTableModel;

import com.etnet.ui.sector.bean.DTDCDataAccess;
import com.etnet.ui.sector.bean.DTDCInfo;
import com.etnet.ui.translog.Util;

public class DTDCTableModel extends AbstractTableModel {
    private DTDCDataAccess dataAccess = new DTDCDataAccess();

    public DTDCTableModel(DTDCDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        if (row < 0) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public String getColumnName(int col) {
        return "";
    }

    public int getColumnCount() {
        return 10;
    }

    public Object getValueAt(int row, int col) {
        if (row > getRowCount() - 1 || row < 0) {
            return "";
        }
        DTDCInfo info = dataAccess.get(row);
        if (info == null) {
            return "";
        }
        switch (col) {
        case 0:
            return info.getName();
        case 1:
            return Util.formatCode(info.getCode());
        case 2:
            return info.getCnyCode();
        case 3:
            return Util.priceFormat(info.getHkdNominal(), 3, Util.NORMALNEGATIVESIGN, true);
        case 4:
            return Util.priceFormat(info.getCnyNominal(), 3, Util.NORMALNEGATIVESIGN, true);
        case 5:
            return Util.priceFormat(info.getHkd(), 3, Util.NORMALNEGATIVESIGN, true);
        case 6:
            if (dataAccess.isAToH()) {
                return Util.priceFormat(info.getPremAToH(), 3, Util.WITHNEGATIVESIGN, true);
            } else {
                return Util.priceFormat(info.getPremHToA(), 3, Util.WITHNEGATIVESIGN, true);
            }
        case 7:
            return Util.bigNumVolumeFormatEx(info.getTurnover());
        case 8:
            return "";
        case 9:
            return "";
        default:
            return "";
        }
    }

    public int getRowCount() {
        return dataAccess.getSize();
    }

    public void setText() {
        this.fireTableRowsUpdated(-1, -1);
    }
}
