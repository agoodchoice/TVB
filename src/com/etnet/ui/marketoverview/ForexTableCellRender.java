package com.etnet.ui.marketoverview;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.ui.componets.IQTable;
import com.etnet.ui.marketoverview.bean.ForexDataAccess;

public class ForexTableCellRender extends DefaultTableCellRenderer {
    private Color evenRowBgColor = null;
    private Color oddRowBgColor = null;
    private Color colTitleBgColor = null;
    private Color colTitleTextColor = null;
    private Color textColor = null;
    private Color fgColor;
    private Color bgColor;
    private Font font;
    private Font headerFont = null;
    private Font wordsFont = null;
    private Font numberFont = null;
    boolean isTopTable = true;
    private ForexDataAccess dataAccess;

    public ForexTableCellRender() {
    }

    public ForexTableCellRender(boolean isTopTable) {
        this.isTopTable = isTopTable;
    }

    public ForexDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(ForexDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        String text = (String) value;
        if (row == -1) {
            font = headerFont;
        } else if (column == 0) {
            font = wordsFont;
        } else {
            font = numberFont;
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }

        /* set alignment */
        switch (column) {
        case 0:
            this.setHorizontalAlignment(SwingConstants.LEFT);
            break;
        case 1:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 2:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 3:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 4:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 5:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 6:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 7:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        }

        if (row < 0) {
            bgColor = colTitleBgColor;
            fgColor = colTitleTextColor;

            this.setIcon(null);
            this.setIconTextGap(0);
            this.setHorizontalTextPosition(SwingConstants.LEFT);

        } else {
            if (row % 2 == 0) {
                bgColor = evenRowBgColor;
                fgColor = textColor;
            } else {
                bgColor = oddRowBgColor;
                ;
                fgColor = textColor;
            }
        }

        this.setBackground(bgColor);
        this.setForeground(fgColor);
        this.setFont(font);
        this.setText(text);
        this.setIcon(null);
        return this;
    }

    public void setFonts(Font headerFont, Font wordsFont, Font numberFont) {
        this.headerFont = headerFont;
        this.wordsFont = wordsFont;
        this.numberFont = numberFont;
    }

    public void setColors(Color evenRowBgColor, Color oddRowBgColor, Color colTitleBgColor, Color colTitleTextColor,
            Color textColor) {
        this.evenRowBgColor = evenRowBgColor;
        this.oddRowBgColor = oddRowBgColor;
        this.colTitleBgColor = colTitleBgColor;
        this.colTitleTextColor = colTitleTextColor;
        this.textColor = textColor;
    }
}
