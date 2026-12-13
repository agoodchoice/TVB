package com.etnet.ui.portfolio.summary;

import javax.swing.table.AbstractTableModel;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.portfolio.CurrencyExchange;
import com.etnet.ui.portfolio.summary.bean.SummaryDataAccess;
import com.etnet.ui.portfolio.summary.bean.SummaryStockInfo;
import com.etnet.ui.translog.Util;

public class TopTenTableModel extends AbstractTableModel {
    private int showMode;
    private int profitOrLoss;

    String[] columnNames_Profit = new String[6];
    String[] columnNames_Loss = new String[6];

    SummaryDataAccess dataAccess;

    public SummaryDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(SummaryDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public int getColumnCount() {
        return 5;
    }

    public int getRowCount() {
        return 10;
    }

    CurrencyExchange currencyExchange = CurrencyExchange.getInstance();

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (dataAccess != null) {
            SummaryStockInfo info = dataAccess.getTopData(rowIndex, profitOrLoss, showMode);
            if (info != null) {
                switch (columnIndex) {
                case 0:
                    return rowIndex + 1 + ".";
                case 1:
                    return Util.getDisCode(Util.formatCode(info.getCode()));
                case 2:
                    return info.getValue(StaticConst.FIELDID_NAMETCHI);
                case 3:
                    return info.getName();
                case 4:
                    if (showMode == TopTenPanel.SHOWPERCENT) {
                        return info.getShowValue(SummaryStockInfo.PROFITLOSSPER) + " ";
                    } else if (showMode == TopTenPanel.SHOWPROFITLOSS) {
                        // System.err.println(info.getShowValue("U_ProfitLoss"));
                        // return info.getShowValue("U_ProfitLoss") + " ";

                        String code = info.getCode();
                        String profitLossString = (String) info.getShowValue("U_ProfitLoss");
                        if (!profitLossString.trim().equals("")) {
                            // format +3,999-> 3999
                            // StringBuffer sb = new StringBuffer();
                            // for (int i = 0; i < profitLossString.length(); i++) {
                            // char charP = profitLossString.charAt(i);
                            //
                            // if ("-0123456789".indexOf(String.valueOf(charP)) != -1) {
                            // sb.append(charP);
                            // }
                            // }
                            // profitLossString = sb.toString();
                            profitLossString = getLongValue(profitLossString);

                            Double profitLoss = Double.valueOf(profitLossString);

                            String currency = (String) info.getValue(StaticConst.FIELDID_CURRENCY);
                            if (currency != null) {
                                currency = currency.substring(0, 3);
                                if (!currency.equals(CurrencyExchange.HKD)) {
                                    profitLoss = currencyExchange.exchange(currency, profitLoss, false);
                                }
                            }
                            profitLossString = Util.plusBigNumVolumeFormat(Util.toLong((Double) profitLoss));
                        }
                        return profitLossString + " ";
                    }
                }
            }
        }
        return null;
    }

    private static String getLongValue(String profitLossString) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < profitLossString.length(); i++) {
            char charP = profitLossString.charAt(i);

            if ("-0123456789.".indexOf(String.valueOf(charP)) != -1) {
                sb.append(charP);
            }
        }
        String value = sb.toString();
        Double valueD = Double.valueOf(value);
        if (profitLossString.contains(".")) {
            if (profitLossString.contains("K")) {
                valueD = Util.highAccuracyMultiply(valueD, 1000d);
            } else if (profitLossString.contains("M")) {
                valueD = Util.highAccuracyMultiply(valueD, 1000000d);
            } else if (profitLossString.contains("B")) {
                valueD = Util.highAccuracyMultiply(valueD, 1000000000d);
            }
        }
        profitLossString = String.valueOf(valueD);
        return profitLossString;
    }

    public String getColumnName(int i) {
        if (profitOrLoss == TopTenPanel.LOSS) {
            if (i != 4) {
                return columnNames_Loss[i];
            } else {
                if (showMode == TopTenPanel.SHOWPERCENT)
                    return columnNames_Loss[4];
                else
                    return columnNames_Loss[5];
            }
        } else {
            if (i != 4) {
                return columnNames_Profit[i];
            } else {
                if (showMode == TopTenPanel.SHOWPERCENT)
                    return columnNames_Profit[4];
                else
                    return columnNames_Profit[5];
            }
        }
    }

    public void setText() {
        columnNames_Profit[0] = " ";
        columnNames_Profit[1] = ResManager.getText("PortfolioScreen.summary.code");
        columnNames_Profit[2] = ResManager.getText("PortfolioScreen.summary.name");
        columnNames_Profit[3] = ResManager.getText("PortfolioScreen.summary.portfolio");
        columnNames_Profit[4] = ResManager.getText("PortfolioScreen.summary.perProfit") + " ";
        columnNames_Profit[5] = ResManager.getText("PortfolioScreen.summary.profit") + " ";

        columnNames_Loss[0] = " ";
        columnNames_Loss[1] = ResManager.getText("PortfolioScreen.summary.code");
        columnNames_Loss[2] = ResManager.getText("PortfolioScreen.summary.name");
        columnNames_Loss[3] = ResManager.getText("PortfolioScreen.summary.portfolio");
        columnNames_Loss[4] = ResManager.getText("PortfolioScreen.summary.perLoss") + " ";
        columnNames_Loss[5] = ResManager.getText("PortfolioScreen.summary.Loss") + " ";
    }

    public int getShowMode() {
        return showMode;
    }

    public void setShowMode(int showMode) {
        this.showMode = showMode;
    }

    public int getProfitOrLoss() {
        return profitOrLoss;
    }

    public void setProfitOrLoss(int profitOrLoss) {
        this.profitOrLoss = profitOrLoss;
    }
}
