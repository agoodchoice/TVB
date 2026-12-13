package com.etnet.ui.chart.tvchart;

import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

public class TVPortfolioTableModel extends AbstractTableModel {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    TVPortfolioDataAccess dataAccess;
    JTable table;
    final String[] columnNames = { "Code", "Name", "Nominal", "Change", "%Change" };
    private String warning_invalid_code;
    public static int MAX_ROW = 10;
    private String blank = " ";

    public void setDataAccess(TVPortfolioDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public int getColumnCount() {
        return columnNames.length;
    }

    public int getRowCount() {
        return MAX_ROW;
    }

    public void setTable(JTable table) {
        this.table = table;
    }

    public boolean isCellEditable(int row, int col) {
        if (col == 0 && row <= this.dataAccess.getDataCount()) {
            return true;
        } else {
            return false;
        }
    }

    public void setValueAt(Object value, final int row, int column) {
        if (column == 0 && value != null && !"".equals(value)) {
            String code = value.toString();
            if (StaticDataController.isAShareCode(code)) {
                code = Util.formatAShareCode(code);
            } else {
                code = Util.codeTrim(code);
            }
            TVBPortfolioDataInfo dataInfo = this.dataAccess.getDataInfoAccordingToRowIndex(row);
            if (dataInfo != null) {
            	String dataInfoCode= Util.codeTrim((dataInfo.getCode()));
                if (code.equals(dataInfoCode)) {
                    return;
                } else {
                    if (!StaticDataController.isValidSecCode(Util.getDisCode(code))
                            && !IndexFutureUtil.containDisplayCodeOrRealCode(code)) {
                        Util.showMessageDialog(null, warning_invalid_code);
                        SwingUtilities.invokeLater(new Runnable() {
                            public void run() {
                                table.editCellAt(row, 0);
                            }
                        });
                        return;
                    }
                    if (this.dataAccess.saveCodeToServer(row, code)) {
                        dataInfo.clearData();
                        String oldCode = dataInfo.getCode();
                        this.dataAccess.changeCode(row, code);
                        if (!this.dataAccess.containCode(oldCode)) {
                            this.dataAccess.stopRequest(oldCode);
                        }
                        this.dataAccess.sendRequest(code);
                    } else {
                        Util.showMessageDialog(null, "save code to server fail!");
                    }
                }
            } else {
                if (!StaticDataController.isValidSecCode(Util.getDisCode(code))
                        && !IndexFutureUtil.containDisplayCodeOrRealCode(code)) {
                    Util.showMessageDialog(null, warning_invalid_code);
                    return;
                }
                if (this.dataAccess.saveCodeToServer(row, code)) {
                    this.dataAccess.addCode(code, row);
                } else {
                    Util.showMessageDialog(null, "save code to server fail!");
                }
            }
        }
        this.fireTableDataChanged();
    }

    public String getColumnName(int i) {
        return columnNames[i];
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (dataAccess != null) {
            TVBPortfolioDataInfo dataInfo = this.dataAccess.getDataInfoAccordingToRowIndex(rowIndex);
            if (dataInfo != null) {
                if ("-1".equals(dataInfo.getCode())) { // -1 let this row show blank
                    return null;
                }
                switch (columnIndex) {
                case 0:
                    if (Util.validateCode(dataInfo.getCode())) {
                        return Util.formatCode(dataInfo.getCode());
                    } else if (StaticDataController.isSHShareCode(Util.getDisCode(dataInfo.getCode()))) {
                        return Util.getDisCode(dataInfo.getCode());
                    } else if (StaticDataController.isSZShareCode(Util.getDisCode(dataInfo.getCode()))) {
                        return Util.getDisCode(dataInfo.getCode());
                    }
                    return Util.getDisCode(dataInfo.getCode());
                case 1:
                    if (IndexFutureUtil.containDisplayCodeOrRealCode(dataInfo.getCode())) {
                        String name = IndexFutureUtil.displayCode2IndexFutStruct(dataInfo.getCode()).getName();
                        return name == null ? null : " " + name;
                    }
                    String name = dataInfo.getName();
                    return name == null ? null : " " + name;
                case 2:
                    return dataInfo.getNominal() == null ? null : dataInfo.getNominal() + blank;
                case 3:
                    return dataInfo.getChange() == null ? null : dataInfo.getChange() + blank;
                case 4:
                    return dataInfo.getChangePercent() == null ? null : dataInfo.getChangePercent() + blank;
                }
            }
        }
        return null;
    }

    public void setText() {
        columnNames[0] = ResManager.getText("TVBChartScreen.PorfolioHeaderCode");
        columnNames[1] = ResManager.getText("TVBChartScreen.PorfolioHeaderName");
        columnNames[2] = ResManager.getText("TVBChartScreen.PorfolioHeaderNominal");
        columnNames[3] = ResManager.getText("TVBChartScreen.PorfolioHeaderChange");
        columnNames[4] = ResManager.getText("TVBChartScreen.PorfolioHeaderChangePer");
        warning_invalid_code = ResManager.getText("LimitAlarm.setup_tableWarnInvalidCode");
    }
}
