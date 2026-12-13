package com.etnet.ui.broker.analisisbybroker;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.ui.ResManager;
import com.etnet.ui.broker.analisisbybroker.bean.StockTransDataAccess;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.RectBorder;

public class StockTransTableCellRender extends DefaultTableCellRenderer {
    Color whiteColor;
    Color grayColor;
    Color blackColor;
    Color titleColor;
    Color shadowColor;
    Font smallwordFont;
    Font numberFont;
    Font font;

    StockTransDataAccess dataAccess;

    public StockTransDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(StockTransDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        if (row > 0) {
            if (column == 1 || column == 2) {
                font = smallwordFont;
                if (column == 2)
                    this.setHorizontalAlignment(SwingConstants.LEFT);
                else
                    this.setHorizontalAlignment(SwingConstants.CENTER);
            } else if (column != 0) {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            } else {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.LEFT);
            }
            this.setForeground(blackColor);

            if (column == 5 || column == 8) {
                this.setBorder(new RectBorder(shadowColor, 1, false, true, false, false));
                value = (String) value + " ";
            } else {
                this.setBorder(new RectBorder(shadowColor, 1, false, false, false, false));
            }
        } else {
            if (column == 1 || column == 2) {
                this.setHorizontalAlignment(SwingConstants.CENTER);
            } else if (column == 0) {
                this.setHorizontalAlignment(SwingConstants.LEFT);
            } else {
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            }
            font = smallwordFont;
            this.setForeground(titleColor);
            // this.setBorder(new RectBorder(shadowColor, 1, false, false, true, true));
            if (column != 5 && column != 8) {
                this.setBorder(new RectBorder(shadowColor, 1, false, false, true, true));
            } else {
                this.setBorder(new RectBorder(shadowColor, 1, false, true, true, true));
                value = (String) value + " ";
            }

        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }

        if (row % 2 == 0) {
            this.setBackground(grayColor);
        } else
            this.setBackground(whiteColor);

        this.setFont(font);
        this.setValue(value);

        return this;
    }

    public void setColor() {
        whiteColor = ResManager.getColor("Background_colour");
        grayColor = ResManager.getColor("OddRowBgColor_2");
        blackColor = ResManager.getColor("Text");
        titleColor = new Color(119, 119, 119);
        shadowColor = ResManager.getColor("TableTitleBorderColor");
    }

    public void setFont() {
        smallwordFont = ResManager.getFont("BrokerTransScreen.TableContentNameFont");
        numberFont = ResManager.getFont("BrokerTransScreen.TableContentValueFont");
    }

    public void setText() {

    }
}
