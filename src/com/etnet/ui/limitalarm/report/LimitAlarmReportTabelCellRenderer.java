package com.etnet.ui.limitalarm.report;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.limitalarm.report.bean.LimitAlarmReportDataAccess;

public class LimitAlarmReportTabelCellRenderer extends DefaultTableCellRenderer {
    public LimitAlarmReportTabelCellRenderer() {
        super();
    }

    LimitAlarmReportDataAccess dataAccess;

    public LimitAlarmReportDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(LimitAlarmReportDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    Font valueFont = null;
    Font nameFont = null;
    Font font;
    Color oddRowBgColor = null;
    Color evenRowBgColor = null;
    Color headerBgColor = null;
    Color valueColor = null;
    Color shadowColor = null;
    Color highlightColor = null;
    Border headerBorder = null;
    Border cellBorder = null;
    double autoResizeRatio = IQController.monitorRatio;

    private static final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
    static {
        timeFormat.setTimeZone(IQClient.timeZone_GMT8);
    }
    private static final DecimalFormat doubleFormat = new DecimalFormat("0.000");
    private static final DecimalFormat cpFormat = new DecimalFormat("##.##%");

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        if (row == -1) {
            font = nameFont;
            this.setHorizontalAlignment(SwingConstants.CENTER);
            this.setBackground(headerBgColor);
            this.setBorder(headerBorder);
            this.setIcon(null);
        } else {
            this.setIcon(null);
            switch (column) {
            case 0:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                font = valueFont;
                break;
            case 1:
                this.setHorizontalAlignment(SwingConstants.CENTER);
                font = valueFont;
                break;
            case 2:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                if (ResManager.getLanguage() == ResManager.ENG) {
                    font = valueFont;
                } else {
                    font = nameFont;
                }
                break;
            case 3:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                if (ResManager.getLanguage() == ResManager.ENG) {
                    font = valueFont;
                } else {
                    font = nameFont;
                }
                break;
            case 4:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                font = valueFont;
                break;
            }

            this.setBorder(cellBorder);
            if (row % 2 == 0) {
                this.setBackground(evenRowBgColor);
            } else {
                this.setBackground(oddRowBgColor);
            }
        }

        this.setFont(font);
        this.setValue(value);

        if (row == 0) {
            this.setForeground(highlightColor);
        } else {
            this.setForeground(valueColor);
        }
        if (value == null) {
            this.setText("");
        } else if (value instanceof Date) {
            String timeStr = timeFormat.format((Date) value);
            String transType = dataAccess.getData(row).getTransType();
            if (transType != null) {
                this.setText(timeStr + transType);
            } else {
                this.setText(timeStr);
            }
        } else if (column == 4 && row >= 0) {
            super.setValue(value);
        } else {
            this.setText(value.toString());
        }
        return this;
    }

    public void setColor() {
        oddRowBgColor = ResManager.getColor("Row_BG1");
        evenRowBgColor = ResManager.getColor("Row_BG2");
        headerBgColor = ResManager.getColor("Colume_Title_BG");
        highlightColor = ResManager.getColor("Report_HighlightTextColor");
        valueColor = ResManager.getColor("TextColor");
        shadowColor = ResManager.getColor("ShadowColor");
        headerBorder = BorderFactory.createMatteBorder(0, 0, 1, 1, shadowColor);
        cellBorder = BorderFactory.createMatteBorder(1, 3, 1, 5, (Color) null);

    }

    public void setFont() {
        nameFont = ResManager.getFont("AlarmTableNameFont",autoResizeRatio);
        valueFont = ResManager.getFont("AlarmTableValueFont",autoResizeRatio);
    }

    public void setNameFont(Font font) {
        nameFont = font;
    }

    public void setValueFont(Font font) {
        valueFont = font;
    }
}
