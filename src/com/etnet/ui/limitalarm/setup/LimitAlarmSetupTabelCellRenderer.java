package com.etnet.ui.limitalarm.setup;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.text.DecimalFormat;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.limitalarm.setup.bean.LimitAlarmConfig;
import com.etnet.ui.limitalarm.setup.bean.LimitAlarmSetupDataAccess;
import com.etnet.ui.translog.Util;

public class LimitAlarmSetupTabelCellRenderer extends DefaultTableCellRenderer {
    Font nameFont = null;
    Font valueFont = null;
    Font font;
    Color headerBgColor = null;
    Color blackColor = null;
    Color shadowColor = null;
    Color cellBordColor = null;
    Color secNameBgColor = null;
    Color tableBgColor = null;
    private Color valueColor;
    Border headerBorder = null;
    Border cellBorder = null;
    private static final DecimalFormat doubleFormat = new DecimalFormat("0.000");
    private IQLabel ashareLable;
    private JLabel ashareCodeLabel;
    private JLabel asharePreLabel;
    private LimitAlarmSetupDataAccess dataAccess;
    double autoResizeRatio = IQController.monitorRatio;

    public LimitAlarmSetupTabelCellRenderer() {
        ashareLable = new IQLabel();
        ashareCodeLabel = new JLabel();
        asharePreLabel = new JLabel();
        double[][] layoutSize = { { 2*autoResizeRatio, TableLayout.PREFERRED, 1*autoResizeRatio, TableLayout.FILL }, { TableLayout.FILL } };
//        double[][] layoutSize = { { 2, TableLayout.PREFERRED, 1, TableLayout.FILL }, { TableLayout.FILL } };
        ashareLable.setLayout(new TableLayout(layoutSize));
        ashareLable.add(asharePreLabel, "1,0");
        ashareLable.add(ashareCodeLabel, "3,0");
        ashareLable.setOpaque(true);
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        if (row == -1) {
            font = nameFont;
            this.setHorizontalAlignment(SwingConstants.CENTER);
            this.setBackground(headerBgColor);
            this.setBorder(headerBorder);
            this.setIcon(null);
        } else {
            if (column == 0 && value != null && dataAccess != null) {
                LimitAlarmConfig.CodeConfig info = dataAccess.getViewRowValue(row);

                if (Util.isAShareCodeWhenNotAShareRight(info.getCode())) {
                
                    asharePreLabel.setText(Util.getDisplayTypeWhenAShare(info.getCode()));
                    asharePreLabel.setFont(nameFont);
                    asharePreLabel.setForeground(valueColor);
                    ashareCodeLabel.setFont(valueFont);
                    ashareCodeLabel.setText(value.toString());
                    ashareCodeLabel.setForeground(valueColor);
                    ashareLable.setBackground(tableBgColor);
                    ashareLable.setBorder(cellBorder);
                    return ashareLable;
                }
            }

            if (column != 12 && !table.getModel().isCellEditable(row, column)) {
                this.setBackground(secNameBgColor);
            } else {
                this.setBackground(tableBgColor);
            }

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
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
            case 11:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                font = valueFont;
                break;
            case 12:
                this.setHorizontalAlignment(SwingConstants.CENTER);
                break;
            }
            this.setBorder(cellBorder);
        }

        this.setFont(font);
        this.setForeground(valueColor);
        this.setValue(value);
        if (row >= 0 && value instanceof Double) {
            this.setText(doubleFormat.format(value));
        }

        if (row >= 0 && column == 12 && value != null) {
            this.setIcon(ResManager.getIcon(StaticConst.ICON_DEL));
        } else {
            this.setIcon(null);
        }
        return this;
    }

    public void setDataAccess(LimitAlarmSetupDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public void setText() {
    }

    public void setColor() {
        // headerBgColor = ResManager.getColor("Colume_Title_BG");
        headerBgColor = new Color(240, 240, 240);
        // valueColor = ResManager.getColor("TextColor");
        valueColor = new Color(0, 0, 0);
        cellBordColor = ResManager.getColor("AlarmSetup_TableBorderColor");
        secNameBgColor = ResManager.getColor("AlarmSetup_TableRCellBgColor");
        // tableBgColor = ResManager.getColor("Row_BG2");
        tableBgColor = new Color(255, 255, 255);
        // shadowColor = ResManager.getColor("ShadowColor");
        shadowColor = new Color(121, 139, 155);
        headerBorder = BorderFactory.createMatteBorder(0, 0, 1, 1, shadowColor);
        cellBorder = BorderFactory.createMatteBorder(0, 0, 1, 1, cellBordColor);
    }

    public void setFont() {
        nameFont = ResManager.getFont("AlarmTableNameFont",autoResizeRatio);
        valueFont = ResManager.getFont("AlarmTableValueFont",autoResizeRatio);
    }
}
