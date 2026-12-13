package com.etnet.ui.broker.analisisbystock;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.ui.ResManager;
import com.etnet.ui.broker.analisisbystock.bean.BrokerTransDataAccess;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.RectBorder;

public class BrokerTransTableCellRender extends DefaultTableCellRenderer {
    Color whiteColor = Color.WHITE;
    Color grayColor = new Color(238, 238, 238);
    Color blackColor = Color.BLACK;
    Color titleColor = new Color(119, 119, 119);
    Color shadowColor;
    Font smallwordFont = new Font("新體明細", Font.PLAIN, 13);
    Font numberFont = new Font("Arial", Font.PLAIN, 13);
    Font font;

    BrokerTransDataAccess dataAccess;

    public BrokerTransDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(BrokerTransDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        if (row > 0) {
            if (column == 1) {
                font = smallwordFont;
                this.setHorizontalAlignment(SwingConstants.LEFT);
            } else if (column != 0) {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            } else {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.LEFT);
            }
            this.setForeground(blackColor);
            if (column == 4 || column == 7) {
                this.setBorder(new RectBorder(shadowColor, 1, false, true, false, false));
                value = (String) value + " ";
            } else {
                this.setBorder(new RectBorder(shadowColor, 1, false, false, false, false));
            }

        } else {
            if (column == 0) {
                this.setHorizontalAlignment(SwingConstants.LEFT);
            } else if (column == 1) {
                this.setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            }
            font = smallwordFont;
            this.setForeground(titleColor);
            if (column == 4 || column == 7) {
                this.setBorder(new RectBorder(shadowColor, 1, false, true, true, true));
                value = (String) value + " ";
            } else {
                this.setBorder(new RectBorder(shadowColor, 1, false, false, true, true));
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
        shadowColor = ResManager.getColor("TableTitleBorderColor");
    }

    public void setFont() {
        smallwordFont = ResManager.getFont("BrokerTransScreen.TableContentNameFont");
    }

    public void setText() {

    }
}
