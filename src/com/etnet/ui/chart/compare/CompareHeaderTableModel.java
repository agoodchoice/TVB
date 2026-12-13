package com.etnet.ui.chart.compare;

import javax.swing.table.AbstractTableModel;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.chart.commchart.bean.MainChartDataAccess.DataType;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

public class CompareHeaderTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    private String[] columnName = new String[8];
    private CompareHeaderDataHandler handler;
    private IQCompareHeaderPanel compareHeaderPanel;

    public CompareHeaderTableModel(CompareHeaderDataHandler handler, IQCompareHeaderPanel compareHeaderPanel) {
        this.handler = handler;
        this.compareHeaderPanel = compareHeaderPanel;
    }

    public String getColumnName(int column) {
        return columnName[column];
    }

    public int getColumnCount() {
        return columnName.length;
    }

    public int getRowCount() {
        return 6;
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        DataType dataType = IQCompareChartController.getDataTypeByIndex(compareHeaderPanel.getCurrIndex());
        if (dataType == DataType.price) {
            if (columnIndex == 1 && rowIndex < 2) {
                return true;
            }
        } else {
            if (columnIndex == 1 && rowIndex <= this.handler.getRowCount()) {
                return true;
            }
        }
        return super.isCellEditable(rowIndex, columnIndex);
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        CompareTableDataInfo info = handler.getDataByRow(rowIndex);
        if (info != null) {
            DataType dataType = IQCompareChartController.getDataTypeByIndex(compareHeaderPanel.getCurrIndex());
            if (info.getCode() == null || (!info.isDisplay() && columnIndex > 2)
                    || (dataType == DataType.price && columnIndex > 2 && rowIndex > 1)) {
                return null;
            }
            Integer decimal = 3;
            if (IndexFutureUtil.containDisplayCodeOrRealCode(info.getCode())) {
                decimal = IndexFutureUtil.getFutureDecimal(info.getCode());
                if (decimal == null) {
                    decimal = 2;
                }
            }
            switch (columnIndex) {
            case 1:
                if (Util.validateCode(info.getCode())) {
                    return Util.formatCode(info.getCode());
                } else if (IndexFutureUtil.containDisplayCodeOrRealCode(info.getCode())) {
                    return IndexFutureUtil.realCode2DisplayCode(info.getCode());
                } else {
                    return Util.getDisCode(info.getCode());
                }
            case 2:
                if (IndexFutureUtil.containDisplayCodeOrRealCode(info.getCode())) {
                    IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(IndexFutureUtil
                            .realCode2DisplayCode(info.getCode()));
                    if (struct.getName() != null) {
                        return struct.getName();
                    }
                    return null;
                } else {
                    return StaticDataController.getSecName(info.getCode(), ResManager.getLanguage());
                }
            case 3:
                return Util.highAccuracyFormat(info.getNowPrice(), decimal);
            case 4:
                return Util.highAccuracyFormat(info.getGatherChange(), 3, Util.WITHNEGATIVESIGN, false);
            case 5:
                return Util.highAccuracyPercentFormat(info.getGatherChangePer(), 3, true, true);
            case 6:
                return info.getHighValueAndTime();
            case 7:
                return info.getLowValueAndTime() == null ? null : info.getLowValueAndTime() + "  ";
            }
        }
        return null;
    }

    public void setText() {
        columnName[0] = "";
        columnName[1] = "";
        columnName[2] = "";
        columnName[3] = ResManager.getText("CompareChart.Table_Nominal");
        columnName[4] = ResManager.getText("CompareChart.Table_Change");
        columnName[5] = ResManager.getText("CompareChart.Table_ChangePer");
        columnName[6] = ResManager.getText("CompareChart.Table_High");
        columnName[7] = ResManager.getText("CompareChart.Table_Low");
    }
}
