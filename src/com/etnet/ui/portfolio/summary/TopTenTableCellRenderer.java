package com.etnet.ui.portfolio.summary;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.portfolio.summary.bean.SummaryDataAccess;
import com.etnet.ui.portfolio.summary.bean.SummaryStockInfo;
import com.etnet.ui.translog.Util;

public class TopTenTableCellRenderer extends DefaultTableCellRenderer {
    Color whiteColor = null;
    Color grayColor = null;
    Color redColor = null;
    Color greenColor = null;
    Color blackColor = null;
    Color titleColor = null;
    Font smallwordFont = null;
    Font numberFont = null;
    Font font;
    Font portfolioNameFont;
    int profitOrLoss = 0;
    private int showMode;
    private IQLabel ashareLable;
    private IQLabel ashareCodeLabel;
    private IQLabel asharePreLabel;

    public TopTenTableCellRenderer() {
        ashareLable = new IQLabel();
        ashareCodeLabel = new IQLabel();
        asharePreLabel = new IQLabel();
        double[][] layoutSize = { { 0.3, 1, TableLayout.FILL }, { TableLayout.FILL } };
        ashareLable.setLayout(new TableLayout(layoutSize));
        ashareLable.add(asharePreLabel, "0,0");
        ashareLable.add(ashareCodeLabel, "2,0");
        ashareLable.setOpaque(true);
        setFont();
        setColor();
    }

    SummaryDataAccess dataAccess;

    public SummaryDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(SummaryDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        if (row == -1) {
            font = smallwordFont;
            if (column == 0) {
                this.setHorizontalAlignment(SwingConstants.CENTER);
            } else if (column == 1) {
                this.setHorizontalAlignment(SwingConstants.LEFT);
            } else if (column == 2) {
                this.setHorizontalAlignment(SwingConstants.LEFT);
            } else if (column == 3) {
                this.setHorizontalAlignment(SwingConstants.LEFT);
            } else if (column == 4) {
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            }
            this.setForeground(titleColor);
        } else {
            if (column == 0) {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.CENTER);
                this.setForeground(blackColor);
            } else if (column == 1) {
                if (row % 2 == 0) {
                    ashareLable.setBackground(grayColor);
                } else {
                    ashareLable.setBackground(whiteColor);
                }
                ashareCodeLabel.setHorizontalAlignment(SwingConstants.LEFT);
                if (value != null && StaticDataController.isAShareCode(value.toString())) {
                    if (ResManager.getLanguage() == ResManager.ENG) {
                        font = numberFont;
                    } else {
                        font = smallwordFont;
                    }
                    asharePreLabel.setBaseFont(font);
                    asharePreLabel.setForeground(blackColor);
                    asharePreLabel.setText(Util.getDisplayTypeWhenAShare(value.toString()));
                    ashareCodeLabel.setBaseFont(numberFont);
                    ashareCodeLabel.setText(value.toString());
                    ashareCodeLabel.setForeground(blackColor);
                    asharePreLabel.setHorizontalAlignment(SwingConstants.CENTER);
                    return ashareLable;
                } else {
                    asharePreLabel.setText("");
                    ashareCodeLabel.setBaseFont(numberFont);
                    ashareCodeLabel.setText(value == null ? "" : value.toString());
                    ashareCodeLabel.setForeground(blackColor);
                    return ashareLable;
                }
            } else if (column == 2) {
                font = smallwordFont;
                this.setHorizontalAlignment(SwingConstants.LEFT);
                this.setForeground(blackColor);
            } else if (column == 3) {
                font = portfolioNameFont;
                this.setHorizontalAlignment(SwingConstants.LEFT);
                this.setForeground(blackColor);
            } else if (column == 4) {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                Double profit = 0d;
                if (dataAccess != null) {
                    SummaryStockInfo info = dataAccess.getTopData(row, profitOrLoss, showMode);
                    if (info != null) {
                        if (showMode == TopTenPanel.SHOWPERCENT)
                            profit = Util.todouble((Double) info.getValue(SummaryStockInfo.PROFITLOSSPER));
                        else
                            profit = Util.todouble((Double) info.getValue("U_ProfitLoss"));
                    }
                }
                if (profit > 0) {
                    this.setForeground(redColor);
                } else if (profit < 0) {
                    this.setForeground(greenColor);
                } else {
                    this.setForeground(blackColor);
                }
            }
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }
        this.setFont(font);

        if (row % 2 == 0) {
            this.setBackground(grayColor);
        } else
            this.setBackground(whiteColor);
        this.setValue(value);

        return this;
    }

    public void setColor() {
        whiteColor = ResManager.getColor("Row_BG2");
        grayColor = ResManager.getColor("Row_BG1");
        int upDwonStyle = ResManager.getUpDownStyle();
        if (upDwonStyle == 0) {
            redColor = ResManager.getColor("ProfitColor");
            greenColor = ResManager.getColor("LossColor");
        } else if (upDwonStyle == 1) {
            greenColor = ResManager.getColor("ProfitColor");
            redColor = ResManager.getColor("LossColor");
        }
        blackColor = ResManager.getColor("Text");
        titleColor = ResManager.getColor("PortfolioSummaryTop10TableTitle");
    }

    public void setText() {
    }

    public void setFont() {
        smallwordFont = ResManager.getFont("PortfolioScreen.summaryTabelText");
        numberFont = ResManager.getFont("PortfolioScreen.summaryTabelNumber");
        portfolioNameFont = ResManager.getFont("PortfolioScreen.summary.portfolioFont");
    }

    public int getProfitOrLoss() {
        return profitOrLoss;
    }

    public void setProfitOrLoss(int profitOrLoss) {
        this.profitOrLoss = profitOrLoss;
    }

    public int getShowMode() {
        return showMode;
    }

    public void setShowMode(int showMode) {
        this.showMode = showMode;
    }
}
