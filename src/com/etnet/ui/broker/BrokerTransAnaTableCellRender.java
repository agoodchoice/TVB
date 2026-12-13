package com.etnet.ui.broker;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.List;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.ui.ResManager;
import com.etnet.ui.broker.bean.IndustryAnaDataAccess;
import com.etnet.ui.broker.chart.ColorsBar;
import com.etnet.ui.componets.IQTable;

public class BrokerTransAnaTableCellRender extends DefaultTableCellRenderer {
    Color whiteColor;
    Color grayColor;
    Color blackColor;
    Color[] colors = new Color[6];
    Color percentColor;
    Font font;
    IndustryAnaDataAccess dataAccess;
    ColorsBar bar = new ColorsBar();
    double ratio = 1.0;
    double xratio = 1.0;
    double yratio = 1.0;
    Font smallwordFont;
    Font boldSmallwordFont;
    Font numberFont;

    private void setBar() {
        // bar.setBaseFont(ResManager.getFont("BrokerTransScreen.Industry.RatioBar"));
        bar.setShowPercent(true);
    }

    public BrokerTransAnaTableCellRender() {
        super();
        setColor();
        setFont();
        setBar();
    }

    public IndustryAnaDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(IndustryAnaDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {

        // int totalInd = (this.dataAccess).getIndCount();
        // if (totalInd < 30) {
        // totalInd = 30;
        // }

        if (column == 0) {
            font = smallwordFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
            // if (totalInd == row) {
            // font = boldSmallwordFont;
            // }
        } else {
            font = numberFont;
            this.setHorizontalAlignment(SwingConstants.RIGHT);
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
            ratio = t.getRatio();
            xratio = t.getXratio();
            yratio = t.getYratio();
        }

        this.setFont(font);

        if (row % 2 == 0) {
            this.setBackground(grayColor);
        } else
            this.setBackground(whiteColor);

        if (column == 2) {
            bar.setRatio(ratio);
            bar.setXratio(xratio);
            bar.setYratio(yratio);
            if (row % 2 == 0) {
                bar.setBackground(grayColor);
            } else {
                bar.setBackground(whiteColor);
            }
            if (value instanceof List) {
                bar.setRegionList((List<Double>) value);
            } else {
                bar.setRegionList(null);
            }
            return bar;
        } else {
            this.setValue(value);
        }
        this.setForeground(blackColor);

        return this;
    }

    public void setColor() {
        // ResManager rm = ResManager.getInstance();
        whiteColor = ResManager.getColor("Row_BG2");
        grayColor = ResManager.getColor("Row_BG1");
        blackColor = ResManager.getColor("BidAskForceBar_TextColor");
        colors[0] = ResManager.getColor("BrokerTrans_BarColor0");
        colors[1] = ResManager.getColor("BrokerTrans_BarColor1");
        colors[2] = ResManager.getColor("BrokerTrans_BarColor2");
        colors[3] = ResManager.getColor("BrokerTrans_BarColor3");
        colors[4] = ResManager.getColor("BrokerTrans_BarColor4");
        colors[5] = ResManager.getColor("BrokerTrans_BarColor5");
        percentColor = ResManager.getColor("ValueBgColor");
        bar.setColors(colors);
        bar.setPercentColor(percentColor);
    }

    public void setFont() {
        smallwordFont = ResManager.getFont("BrokerTransScreen.Industry.IndustryName");
        boldSmallwordFont = ResManager.getFont("BrokerTransScreen.Industry.IndustryName");
        numberFont = ResManager.getFont("BrokerTransScreen.Industry.Value");
        bar.setBaseFont(ResManager.getFont("BrokerTransScreen.Industry.RatioBar"));
    }

}
