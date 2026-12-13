package com.etnet.ui.portfolio.setup;

import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;

import com.etnet.client.AccessRightController;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.portfolio.defaultscreen.bean.StockInfo;
import com.etnet.ui.portfolio.setup.been.AddInfo;
import com.etnet.ui.portfolio.setup.been.SetUpDataAccess;
import com.etnet.ui.translog.Util;

public class PortfolioSetTabelModel extends AbstractTableModel {
    SetUpDataAccess dataAccess;
    JTable table;
    int portfolioCode = 1;

    public PortfolioSetTabelModel() {
        setText();
    }

    public SetUpDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(SetUpDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public int getColumnCount() {
        return 8;
    }

    public int getRowCount() {
        int defaultRow = 13;
        if (Parameters.isBOC) {
            defaultRow = 15;
        }
        if (dataAccess != null) {
            int rowCount = dataAccess.getRowCount() + 1;
            if (rowCount < defaultRow)
                return defaultRow;
            else
                return rowCount;
        }
        return defaultRow;
    }

    public boolean isCellEditable(int row, int col) {
        if (col == 2 || col == 3 || col == 4 || col == 5 || col == 6) {
            if (row >= 0 && row < dataAccess.getRowCount())
                return true;
            else
                return false;
        } else {
            if (col == 0 && row >= dataAccess.getRowCount())
                return true;
            return false;
        }
    }

    public void setValueAt(Object value, int row, int column) {
        try {
            if (row >= 0) {
                StockInfo info = dataAccess.getData(row);
                if (info != null) {
                    if (!Util.checkCodeIfHaveRightToRequest(info.getCode()) && column > 0) {
                        return;
                    }
                    String str = (String) value;
                    str = str.trim();
                    String key = null;
                    Object newValue = null;
                    if (column == 2) {
                        key = "U_HoldingShares";
                        Long l = (Long) info.getValue(key);
                        if (l != null && l.toString().equals(str)) {
                            return;
                        }
                        int validataValue = Util.validateLong(str, true, false, true);
                        if (validataValue < 0) {
                            Util.showMessageDialog(table, validNumStr);
                            return;
                        } else if (validataValue > 0) {
                            Object oldValue = info.getValue(key);
                            if (oldValue != null) {
                                info.setNullValue(key);
                                dataAccess.modiStock(info);
                                fireTableCellUpdated(row, column);
                            }
                            return;
                        } else {
                            if (str.length() >= 11) {
                                long volume = Long.parseLong(str);
                                if (volume >= 10000000000l) {
                                    Util.showMessageDialog(table, validNumStr);
                                    return;
                                }
                            }
                            newValue = Long.parseLong(str);
                        }
                    } else if (column == 3) {
                        key = "U_AveragePrice";
                        Double l = (Double) info.getValue(key);
                        if (l != null && l.toString().equals(str)) {
                            return;
                        }
                        int validataValue = Util.validateDouble(str, true, false, true);
                        if (validataValue < 0) {
                            Util.showMessageDialog(table, validNumStr);
                            return;
                        } else if (validataValue > 0) {
                            Object oldValue = info.getValue(key);
                            if (oldValue != null) {
                                info.setNullValue(key);
                                dataAccess.modiStock(info);
                                fireTableCellUpdated(row, column);
                            }
                            return;
                        } else {
                            Double price = Double.parseDouble(str);
                            if (price >= 10000000) {
                                Util.showMessageDialog(table, validNumStr);
                                return;
                            }
                            newValue = Double.parseDouble(str);
                        }
                    } else if (column == 4) {
                        key = "U_HandingFee";
                        Double l = (Double) info.getValue(key);
                        if (l != null && l.toString().equals(str)) {
                            return;
                        }
                        int validataValue = Util.validateDouble(str, true, false, true);
                        if (validataValue < 0) {
                            Util.showMessageDialog(table, validNumStr);
                            return;
                        } else if (validataValue > 0) {
                            Object oldValue = info.getValue(key);
                            if (oldValue != null) {
                                info.setNullValue(key);
                                dataAccess.modiStock(info);
                                fireTableCellUpdated(row, column);
                            }
                            return;
                        } else {
                            Double price = Double.parseDouble(str);
                            if (price >= 10000000) {
                                Util.showMessageDialog(table, validNumStr);
                                return;
                            }
                            newValue = Double.parseDouble(str);
                        }
                    } else if (column == 5) {
                        key = "U_TransDate";
                        int validataValue = Util.validateDate(str, true);
                        if (validataValue < 0) {
                            Util.showMessageDialog(table, validDateStr);
                            return;
                        } else {
                            newValue = str;
                        }
                    } else if (column == 6) {
                        if (str.length() < 100) {
                            key = "U_Remarks";
                            newValue = str;
                        } else {
                            Util.showMessageDialog(table, ResManager
                                    .getText("PortfolioScreen.setup.remarkLengthValidate"));
                            return;
                        }
                    }
                    Object oldValue = info.getValue(key);
                    if (newValue.equals(oldValue) || (newValue.equals("") && oldValue == null)) {
                        return;
                    }

                    info.setValue(key, newValue);
                    dataAccess.modiStock(info);
                    fireTableCellUpdated(row, column);
                } else if (column == 0) {
                    String str = (String) value;
                    str = str.trim();
                    if (!str.equals("")) {
                        if (Util.validateCode(str)) {
                            if (portfolioCode != Util.getPortfolioAShareCode()) {
                                str = Util.codeTrim(str);
                                if (!StaticDataController.isValidSecCode(str) || StaticDataController.isAShareCode(str)) {
                                    Util.showMessageDialog(table, validStockStr_HK);
                                    return;
                                }
                            } else {
                                str = Util.formatAShareCode(Util.formatAShareCodeAddZero(str));
                                if (!StaticDataController.isAShareCode(str) || !Util.checkCodeIfHaveRightToRequest(str)) {
                                    String showText = "";
                                    if (AccessRightController.getInstance().isHaveAShareAllAccessRight()) {
                                        showText = validStockStr_AShare;
                                    } else if (AccessRightController.getInstance().isHaveSHShareAccessRight()) {
                                        showText = validStockStr_SH;
                                    } else if (AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                                        showText = validStockStr_SZ;
                                    }
                                    Util.showMessageDialog(table, showText);
                                    return;
                                }
                            }
                            if (dataAccess.getDataMap().containsKey(str)) {
                                Util.showMessageDialog(table, secAlreadExistStr);
                                return;
                            }
                            AddInfo addInfo = new AddInfo();
                            addInfo.setCode(str);
                            addInfo.setBuyOrSell(true);
                            if (dataAccess.getRowCount() > 49) {
                                Util.showMessageDialog(table, maxNumStr);
                                return;
                            }
                            dataAccess.addStock(addInfo);
                            this.fireTableDataChanged();
                        } else {
                            if (portfolioCode != Util.getPortfolioAShareCode()) {
                                Util.showMessageDialog(table, validStockStr_HK);
                                return;
                            } else {
                                Util.showMessageDialog(table, validStockStr_SH);
                                return;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            return;
        }
    }

    String[] columnNames = new String[8];
    String validNumStr;
    String validDateStr;
    String secNotExistStr;
    String validStockStr_HK;
    String validStockStr_SH;
    String secAlreadExistStr;
    String maxNumStr;
    private String validStockStr_SZ;
    private String validStockStr_AShare;

    public void setText() {
        validNumStr = ResManager.getText("PortfolioScreen.setup.validNum");
        validDateStr = ResManager.getText("PortfolioScreen.setup.validDate");
        columnNames[0] = ResManager.getText("PortfolioScreen.setup.code");
        columnNames[1] = ResManager.getText("PortfolioScreen.summary.name");
        columnNames[2] = ResManager.getText("PortfolioScreen.setup.handingShares");
        columnNames[3] = ResManager.getText("PortfolioScreen.setup.AvgPrice");
        columnNames[4] = ResManager.getText("PortfolioScreen.setup.HandFee");
        columnNames[5] = ResManager.getText("PortfolioScreen.setup.transDate");
        columnNames[6] = ResManager.getText("PortfolioScreen.setup.remark");
        columnNames[7] = ResManager.getText("PortfolioScreen.setup.del");
        secNotExistStr = ResManager.getText("PortfolioScreen.setup.secNotExist");
        validStockStr_HK = ResManager.getText("PortfolioScreen.setup.validHKStock");
        validStockStr_SH = ResManager.getText("PortfolioScreen.setup.validSHStock");
        validStockStr_SZ = ResManager.getText("PortfolioScreen.setup.validSZStock");
        validStockStr_AShare = ResManager.getText("PortfolioScreen.setup.validAShareStock");
        secAlreadExistStr = ResManager.getText("PortfolioScreen.setup.secAlreadExist");
        maxNumStr = ResManager.getText("PortfolioScreen.setup.maxNum");
    }

    public String getColumnName(int i) {
        return columnNames[i];
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (dataAccess != null) {
            StockInfo info = dataAccess.getData(rowIndex);
            if (info != null) {
                if (!Util.checkCodeIfHaveRightToRequest(info.getCode()) && columnIndex > 0) {
                    return null;
                }
                switch (columnIndex) {
                case 0:
                    return info.getShowValue(StaticConst.FIELDID_CODE);
                case 1:
                    return info.getShowValue(StaticConst.FIELDID_NAMETCHI);
                case 2:
                    return info.getShowValue(StockInfo.HOLDINGSHARES);
                case 3:
                    return info.getShowValue(StockInfo.AVERAGEPRICE);
                case 4:
                    return info.getShowValue(StockInfo.HANDINGFEE);
                case 5:
                    return info.getShowValue(StockInfo.TRANSDATE);
                case 6:
                    return info.getShowValue(StockInfo.REMARKS);
                }
            }
        }
        return null;
    }

    public Object getRealValueAt(int rowIndex, int columnIndex) {
        if (dataAccess != null) {
            StockInfo info = dataAccess.getData(rowIndex);
            if (info != null) {
                if (!Util.checkCodeIfHaveRightToRequest(info.getCode()) && columnIndex > 0) {
                    return null;
                }
                switch (columnIndex) {
                case 0:
                    return info.getValue(StaticConst.FIELDID_CODE);
                case 1:
                    return info.getValue(StaticConst.FIELDID_NAMETCHI);
                case 2:
                    return info.getValue(StockInfo.HOLDINGSHARES);
                case 3:
                    return info.getValue(StockInfo.AVERAGEPRICE);
                case 4:
                    return info.getValue(StockInfo.HANDINGFEE);
                case 5:
                    return info.getValue(StockInfo.TRANSDATE);
                case 6:
                    return info.getValue(StockInfo.REMARKS);
                }
            }
        }
        return null;
    }

    public JTable getTable() {
        return table;
    }

    public void setTable(JTable table) {
        this.table = table;
    }

    /**
     * @return the portfolioCode
     */
    public int getPortfolioCode() {
        return portfolioCode;
    }

    /**
     * @param portfolioCode
     *            the portfolioCode to set
     */
    public void setPortfolioCode(int portfolioCode) {
        this.portfolioCode = portfolioCode;
    }

}
