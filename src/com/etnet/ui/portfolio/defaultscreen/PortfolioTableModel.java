package com.etnet.ui.portfolio.defaultscreen;

import javax.swing.table.AbstractTableModel;

import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.portfolio.defaultscreen.bean.PortfolioDataAccess;
import com.etnet.ui.portfolio.defaultscreen.bean.StockInfo;
import com.etnet.ui.portfolio.multiQuotePortfolio.MultiPortfolioPanel;

public class PortfolioTableModel extends AbstractTableModel {
    boolean dummyRow = true;
    PortfolioDataAccess dataAccess;
    InnerPanel outterPanel;

    public PortfolioTableModel() {
        super();
        // TODO Auto-generated constructor stub
    }

    public PortfolioTableModel(InnerPanel outterPanel) {
        super();
        this.outterPanel = outterPanel;
    }

    public PortfolioDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(PortfolioDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public int getColumnCount() {
        if (dataAccess != null)
            return dataAccess.getColumnCount();
        return 25;
    }

    public int getRowCount() {
        if (outterPanel instanceof PortfolioPanel) {
            if (dataAccess != null) {
                int rowCount = dataAccess.getRowCount();

                if (dummyRow && rowCount < 25)
                    return 25;
                else
                    return rowCount;
            }
        } else if (outterPanel instanceof MultiPortfolioPanel) {
            if (dataAccess != null) {
                int rowCount = dataAccess.getRowCount();

                if (dummyRow && rowCount < 11)
                    return 11;
                else
                    return rowCount;
            }
        }
        return 25;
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
        if (outterPanel instanceof PortfolioPanel) {
            PortfolioPanel portfolioPanel = (PortfolioPanel) outterPanel;
            portfolioPanel.getTablePanel().fireChangeTableHeaderCheckBox();
        } else if (outterPanel instanceof MultiPortfolioPanel) {
            MultiPortfolioPanel portfolioPanel = (MultiPortfolioPanel) outterPanel;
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

    public String getColumnName(int i) {
        if (dataAccess != null) {
            return dataAccess.getColumnsName()[i];
        }
        return null;
    }

    public String getColumnCode(int columnIndex) {
        return dataAccess.getColumnsCode(columnIndex);
    }

    public void removeDummyRow() {
        dummyRow = false;
    }

    public void addDummyRow() {
        dummyRow = true;
    }
}
