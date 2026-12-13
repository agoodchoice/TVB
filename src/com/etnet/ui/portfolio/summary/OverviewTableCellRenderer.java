package com.etnet.ui.portfolio.summary;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.portfolio.summary.bean.PortfolioInfo;
import com.etnet.ui.portfolio.summary.bean.SummaryDataAccess;
import com.etnet.ui.translog.Util;

public class OverviewTableCellRenderer extends DefaultTableCellRenderer {
    Color whiteColor = null;
    Color grayColor = null;
    Color redColor = null;
    Color greenColor = null;
    Color blackColor = null;
    Font smallwordFont = null;
    Font numberFont = null;
    Font portfolioNameFont;
    Font font;

    public OverviewTableCellRenderer() {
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
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            } else if (column == 3 || column == 4) {
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            }
            this.setForeground(blackColor);
        } else {
            if (column == 0) {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.CENTER);
                this.setForeground(blackColor);
            } else if (column == 1) {
                font = portfolioNameFont;
                this.setHorizontalAlignment(SwingConstants.LEFT);
                this.setForeground(blackColor);
            } else if (column == 2) {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                this.setForeground(blackColor);
            } else if (column == 3 || column == 4) {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                PortfolioInfo info = dataAccess.getPortfolio(row);
                double profit = 0;
                if (info != null) {
                    profit = Util.todouble(info.getProfitLoss());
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
    }

    public void setFont() {
        smallwordFont = ResManager.getFont("PortfolioScreen.summaryTabelText");
        numberFont = ResManager.getFont("PortfolioScreen.summaryOverviewNumber");
        portfolioNameFont = ResManager.getFont("PortfolioScreen.summary.portfolioFont");
    }

}
