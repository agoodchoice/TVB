package com.etnet.ui.turnover;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTable;

public class TurnoverTableRenderer extends DefaultTableCellRenderer {
    private Color colNameBgColor = null;
    private Color colNameFgColor = null;
    private Color oddRowBgColor = null;
    private Color evenRowBgColor = null;
    private Color borderColor = null;
    private Color turnoverCallPutBullBearFgColor = null;
    private Color turnoverTotalFgColor = null;
    private Color textColor = null;
    private Color secNameFgColor = null;
    private Color fgColor = null;
    private Font nameFont = null;
    private Font contentNameFont = null;
    private Font valueFont = null;
    private Font font;

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        String text = null;
        if (value != null) {
            text = value.toString();
        } else {
            text = "";
        }

        double ratio = 1.0;
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            ratio = t.getRatio();
        }

        // this.setForeground(textColor);

        if (row < 0) /* table header */
        {
            font = nameFont;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * ratio));
            this.setBorder(null);
            this.setBackground(colNameBgColor);
            this.setForeground(colNameFgColor);
        } else
        /* table body */
        {
            if (column == 2) {
                font = contentNameFont;
            } else {
                font = valueFont;
            }

            if (column == 2) {
                fgColor = secNameFgColor;
            } else if ((column == 3) || (column == 4)) {
                fgColor = turnoverCallPutBullBearFgColor;
            } else if (column == 5) {
                fgColor = turnoverTotalFgColor;
            } else {
                fgColor = textColor;
            }

            this.setForeground(fgColor);

            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * ratio));

            /* split line between Index and Securities */
            if (row == 2) {
                this.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, borderColor));
            } else {
                this.setBorder(null);
            }

            if (row % 2 == 0) {
                this.setBackground(evenRowBgColor);
            } else {
                this.setBackground(oddRowBgColor);
            }
        }

        if (column < 3) {
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else {
            this.setHorizontalAlignment(SwingConstants.RIGHT);
        }

        this.setFont(font);
        this.setText(text);
        this.setIcon(null);

        return this;
    }

    public void setColor() {
        colNameBgColor = ResManager.getColor("TurnoverScreen.ColumnTitleBgColor");
        colNameFgColor = ResManager.getColor("TurnoverScreen.ColumnTitleFgColor");
        oddRowBgColor = ResManager.getColor("TurnoverScreen.RowBGColor_1");
        evenRowBgColor = ResManager.getColor("TurnoverScreen.RowBGColor_2");
        textColor = ResManager.getColor("TurnoverScreen.TextColor");
        secNameFgColor = ResManager.getColor("TurnoverScreen.SecNameFgColor");
        turnoverCallPutBullBearFgColor = ResManager.getColor("TurnoverScreen.TurnoverCallPutBullBear");
        turnoverTotalFgColor = ResManager.getColor("TurnoverScreen.TurnoverTotal");
        borderColor = ResManager.getColor("TurnoverScreen.GridLineColor");
    }

    public void setFonts(Font nameFont, Font contentNameFont, Font valueFont) {
        this.nameFont = nameFont;
        this.contentNameFont = contentNameFont;
        this.valueFont = valueFont;
    }
}