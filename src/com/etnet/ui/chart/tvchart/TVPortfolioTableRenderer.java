package com.etnet.ui.chart.tvchart;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTable;

public class TVPortfolioTableRenderer extends DefaultTableCellRenderer {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    Font nameFont = null;
    Font valueFont = null;
    Font font;
    Color headerBgColor = null;
    Color blackColor = null;
    Color shadowColor = null;
    Color cellBordColor = null;
    Color secNameBgColor = null;
    private Color valueColor;
    private TVPortfolioDataAccess dataAccess;
    private Color codeColor;
    private Color oddRowBgColor;
    private Color evenRowBgColor;
    private TVLabel codeLabel;

    public TVPortfolioTableRenderer() {
        codeLabel = new TVLabel();
        codeLabel.setOpaque(true);
        codeLabel.setHorizontalAlignment(SwingConstants.CENTER);
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        if (row == -1) {
            font = nameFont;
            this.setHorizontalAlignment(SwingConstants.CENTER);
            this.setBackground(headerBgColor);
            this.setBorder(BorderFactory.createEmptyBorder());
            this.setForeground(this.codeColor);
        } else {
            switch (column) {
            case 0:
                this.setHorizontalAlignment(SwingConstants.CENTER);
                font = valueFont;
                break;
            case 1:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                if (ResManager.getLanguage() == ResManager.ENG) {
                    font = valueFont;
                } else {
                    font = nameFont;
                }
                break;
            case 2:
            case 3:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                font = valueFont;
                break;
            }
            setRowColor(this, row, column);
            setRowColor(this.codeLabel, row, column);
            dynamicSetColor(column, row, table);
        }
        this.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 2, cellBordColor));
        this.codeLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 2, cellBordColor));
        if (column == 0 && row > -1) {
            this.codeLabel.setCodeTypeFont(nameFont);
            this.codeLabel.setTextFont(font);
            this.codeLabel.setRatio(((IQTable) table).getRatio(), 1, 1);
            this.codeLabel.setText(value == null ? "" : value.toString());
            return this.codeLabel;
        }
        Font resizeFont = font;
        if (table instanceof IQTable) {
            resizeFont = new Font(font.getFamily(), font.getStyle(), (int) Math.rint(font.getSize()
                    * ((IQTable) table).getRatio()));
        }
        this.setFont(resizeFont);
        this.setValue(value);
        return this;
    }

    private void setRowColor(JLabel label, int row, int column) {
        if (column == 0) {
            label.setForeground(codeColor);
        } else {
            label.setForeground(this.valueColor);
        }
        if (row % 2 != 0) {
            label.setBackground(this.oddRowBgColor);
        } else {
            label.setBackground(this.evenRowBgColor);
        }
    }

    private void dynamicSetColor(int column, int row, JTable table) {
        if (column < 2) {
            if (column == 1) {
                this.setForeground(ResManager.getColor("TextColor"));
            }
            return;
        }
        TVBPortfolioDataInfo info = dataAccess.getDataInfoAccordingToRowIndex(row);
        if (info != null && info.getNominal() != null) {
            if (info.isFlash()) {
                this.setForeground(Color.white);
                if (column == table.getColumnCount() - 1 && !info.getNominal().equals(info.getOldNominal())) {
                    info.setFlashBeginTime(System.currentTimeMillis());
                    info.setOldNominal(info.getNominal());
                }
                if (info.isUp()) {
                    this.setBackground(ResManager.getColor(StaticConst.COLOR_UP));
                } else {
                    this.setBackground(ResManager.getColor(StaticConst.COLOR_DOWN));
                }
            } else {
                if (info.getChange() != null) {
                    if (Double.parseDouble(info.getChange()) > 0) {
                        this.setForeground(ResManager.getColor(StaticConst.COLOR_UP));
                    } else if (Double.parseDouble(info.getChange()) < 0) {
                        this.setForeground(ResManager.getColor(StaticConst.COLOR_DOWN));
                    } else {
                        this.setForeground(ResManager.getColor("TextColor"));
                    }
                }
            }
        }
    }

    public void setDataAccess(TVPortfolioDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public void setText() {
    }

    public void setColor() {
        headerBgColor = ResManager.getColor("TVBPort.HeaderBgColor");
        codeColor = ResManager.getColor("TVBPort.CodeColor");
        valueColor = ResManager.getColor("TVBPort.ValueColor");
        oddRowBgColor = ResManager.getColor("TVBPort.OddRowBgColor");
        evenRowBgColor = ResManager.getColor("TVBPort.EvenRowBgColor");
        cellBordColor = ResManager.getColor("TVBPort.CellBorderColor");
    }

    public void setFont() {
        nameFont = ResManager.getFont("TVBPortfolioTableNameFont");
        valueFont = ResManager.getFont("TVBPortfolioTableValueFont");
    }
}
