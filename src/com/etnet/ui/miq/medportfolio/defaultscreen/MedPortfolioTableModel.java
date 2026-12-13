package com.etnet.ui.miq.medportfolio.defaultscreen;

import javax.swing.table.AbstractTableModel;

import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.miq.medportfolio.dualquote.MiqPortfolioPanel4DQ;
import com.etnet.ui.portfolio.defaultscreen.bean.PortfolioDataAccess;
import com.etnet.ui.portfolio.defaultscreen.bean.StockInfo;

public class MedPortfolioTableModel extends AbstractTableModel {
    boolean dummyRow = true;
    PortfolioDataAccess dataAccess;
    InnerPanel outterPanel;

    public MedPortfolioTableModel() {
        super();
        // TODO Auto-generated constructor stub
    }

    public MedPortfolioTableModel(InnerPanel outterPanel) {
        super();
        this.outterPanel = outterPanel;
    }

    public PortfolioDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(PortfolioDataAccess dataAccess2) {
        this.dataAccess = dataAccess2;
    }

    public int getColumnCount() {
        if (dataAccess != null)
            return dataAccess.getColumnCount();
        return 25;
    }

    public int getRowCount() {
        if (outterPanel instanceof MedPortfolioPanel) {
            if (dataAccess != null) {
                int rowCount = dataAccess.getRowCount();

                if (dummyRow && rowCount < 15)
                    return 15;
                else
                    return rowCount;
            }
        } else if (outterPanel instanceof MiqPortfolioPanel4DQ) {
            if (dataAccess != null) {
                int rowCount = dataAccess.getRowCount();

                if (dummyRow && rowCount < 6)
                    return 6;
                else
                    return rowCount;
            }
        }
        return 15;
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (dataAccess != null) {
            if (columnIndex != 0)
                return dataAccess.getData(rowIndex, columnIndex);
            else {
                String columnStr = dataAccess.getColumnRealName(columnIndex);
                if ("checkbox".equals(columnStr)) {
                    StockInfo info = dataAccess.getData(rowIndex);
                    if (info != null)
                        return dataAccess.getData(rowIndex).isSelected();
                } else {
                    return dataAccess.getData(rowIndex, columnIndex);
                }
            }
        }
        return null;
    }

    public boolean isCellEditable(int row, int col) {
        if (col == 0) {
            if (dataAccess.getDataMode() == PortfolioDataAccess.NEW_ORDER_MODE)
                return false;
            String columnStr = dataAccess.getColumnRealName(col);
            if (columnStr == null || !columnStr.equals("checkbox"))
                return false;
            else {
                StockInfo info = dataAccess.getData(row);
                if (info != null) {
                    return true;
                } else
                    return false;
            }
        } else {
            return false;
        }
    }

    public void setValueAt(Object value, int row, int column) {
        if (column == 0) {
            StockInfo info = dataAccess.getData(row);
            if (info != null) {
                if (value instanceof Boolean) {
                    info.setSelected((Boolean) value);
                    if ((Boolean) value) {
                        if (checkIfAllSelected() && !dataAccess.isAllSelected()) {
                            dataAccess.setAllSelected(true);
                            repaintHeaderCheckBox();
                        }
                    } else if (dataAccess.isAllSelected()) {
                        dataAccess.setAllSelected(false);
                        repaintHeaderCheckBox();
                    }
                    fireTableCellUpdated(row, column);
                }
            }
        }
    }

    private void repaintHeaderCheckBox() {
        if (outterPanel instanceof MedPortfolioPanel) {
            MedPortfolioPanel portfolioPanel = (MedPortfolioPanel) outterPanel;
            portfolioPanel.getTablePanel().fireChangeTableHeaderCheckBox();
        } else if (outterPanel instanceof MiqPortfolioPanel4DQ) {
            MiqPortfolioPanel4DQ portfolioPanel = (MiqPortfolioPanel4DQ) outterPanel;
            portfolioPanel.getTablePanel().fireChangeTableHeaderCheckBox();
        }
    }

    private boolean checkIfAllSelected() {
        for (int i = 0; i < dataAccess.getRowCount(); i++) {
            StockInfo info = dataAccess.getData(i);
            if (info != null && !info.isSelected()) {
                return false;
            }
        }
        return true;
    }

    // String[] columnName = { "1", "1", "1", "1", "1", "1", "1", "1", "1", "1", "1", "1", "1", "1", "1", "1", "1", "1",
    // "1", "1", "1", "1", "1", "1", "1", "1" };

    public String getColumnName(int i) {
        if (dataAccess != null) {
            if (i != 0)
                return dataAccess.getColumnsName()[i];
            else {
                String columnStr = dataAccess.getColumnRealName(i);
                if ("checkbox".equals(columnStr)) {
                    if (dataAccess.getDataMode() != PortfolioDataAccess.NEW_ORDER_MODE)
                        return " ";
                    else {
                        return dataAccess.getColumnsName()[i];
                    }
                } else {
                    return dataAccess.getColumnsName()[i];
                }
            }
        }
        return null;
    }

    public void removeDummyRow() {
        dummyRow = false;
    }

    public void addDummyRow() {
        dummyRow = true;
    }
}
