package com.etnet.ui.miq.medsinglequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;

import javax.swing.JPanel;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;

public class AnalyticalDataPanel_Stk extends IQPanel {
    /* name labels */
    private IQLabel wtAvgName;
    private IQLabel high_1M_name;
    private IQLabel low_1M_name;
    private IQLabel high_52W_name;
    private IQLabel low_52W_name;

    /* value labels */
    private IQLabel wtAvgValue;
    private IQLabel high_1M_value;
    private IQLabel low_1M_value;
    private IQLabel high_52W_value;
    private IQLabel low_52W_value;

    private JPanel nameLabelPanel;
    private JPanel valueLabelPanel;

    public AnalyticalDataPanel_Stk(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    @Override
    public void clearData() {
        wtAvgValue.setText("");
        high_1M_value.setText("");
        low_1M_value.setText("");
        high_52W_value.setText("");
        low_52W_value.setText("");
    }

    private void createGUI() {
        wtAvgName = new IQLabel();
        high_1M_name = new IQLabel();
        low_1M_name = new IQLabel();
        high_52W_name = new IQLabel();
        low_52W_name = new IQLabel();

        wtAvgValue = new IQLabel();
        high_1M_value = new IQLabel("999.999");
        low_1M_value = new IQLabel("999.999");
        high_52W_value = new IQLabel("999.999");
        low_52W_value = new IQLabel("999.999");

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        wtAvgValue.setFormatter(formatter);
        high_1M_value.setFormatter(formatter);
        low_1M_value.setFormatter(formatter);
        high_52W_value.setFormatter(formatter);
        low_52W_value.setFormatter(formatter);

        double[] rowSize = new double[5];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == (rowSize.length - 1)) {
                rowSize[i] = TableLayoutConstants.FILL;
                continue;
            } else {
                rowSize[i] = 1.0 / rowSize.length;
            }
        }

        nameLabelPanel = new JPanel();
        valueLabelPanel = new JPanel();
        nameLabelPanel.setLayout(new TableLayout(new double[][] { { 2, TableLayout.FILL }, rowSize }));
        valueLabelPanel.setLayout(new TableLayout(new double[][] { { 2, TableLayout.FILL }, rowSize }));

        int col = 1;
        int row = 0;
        String dot = ",";

        /* add name label */
        nameLabelPanel.add(wtAvgName, col + dot + (row++));
        nameLabelPanel.add(high_1M_name, col + dot + (row++));
        nameLabelPanel.add(low_1M_name, col + dot + (row++));
        nameLabelPanel.add(high_52W_name, col + dot + (row++));
        nameLabelPanel.add(low_52W_name, col + dot + (row++));

        /* add value label */
        row = 0;
        valueLabelPanel.add(wtAvgValue, col + dot + (row++));
        valueLabelPanel.add(high_1M_value, col + dot + (row++));
        valueLabelPanel.add(low_1M_value, col + dot + (row++));
        valueLabelPanel.add(high_52W_value, col + dot + (row++));
        valueLabelPanel.add(low_52W_value, col + dot + (row++));

        double[][] layoutSize = new double[][] { { 0.5, TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(layoutSize));
        this.add(nameLabelPanel, "0, 0");
        this.add(valueLabelPanel, "1, 0");
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("weightedAverage"), wtAvgValue);
        fieldToComponentMap.put(ResManager.getFieldID("1mthHigh"), high_1M_value);
        fieldToComponentMap.put(ResManager.getFieldID("1mthLow"), low_1M_value);
        fieldToComponentMap.put(ResManager.getFieldID("52WkHigh"), high_52W_value);
        fieldToComponentMap.put(ResManager.getFieldID("52WkLow"), low_52W_value);
        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("ColNameColor");

        nameLabelPanel.setBackground(valueBGColor);
        valueLabelPanel.setBackground(valueBGColor);

        wtAvgName.setForeground(textColor);
        high_1M_name.setForeground(textColor);
        low_1M_name.setForeground(textColor);
        high_52W_name.setForeground(textColor);
        low_52W_name.setForeground(textColor);

        wtAvgValue.setForeground(textColor);
        high_1M_value.setForeground(textColor);
        low_1M_value.setForeground(textColor);
        high_52W_value.setForeground(textColor);
        low_52W_value.setForeground(textColor);
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("MedSingleQuoteScreen.FieldNameFont");
        Font valueFont = ResManager.getFont("MedSingleQuoteScreen.FieldValueFont");

        wtAvgName.setBaseFont(nameFont);
        high_1M_name.setBaseFont(nameFont);
        low_1M_name.setBaseFont(nameFont);
        high_52W_name.setBaseFont(nameFont);
        low_52W_name.setBaseFont(nameFont);

        wtAvgValue.setBaseFont(valueFont);
        high_1M_value.setBaseFont(valueFont);
        low_1M_value.setBaseFont(valueFont);
        high_52W_value.setBaseFont(valueFont);
        low_52W_value.setBaseFont(valueFont);
    }

    public void setText() {
        wtAvgName.setText(ResManager.getText("SingleQuoteScreen.wtAvgName"));
        high_1M_name.setText(ResManager.getText("MedSingleQuoteScreen.1M_HighText"));
        low_1M_name.setText(ResManager.getText("MedSingleQuoteScreen.1M_LowText"));
        high_52W_name.setText(ResManager.getText("MedSingleQuoteScreen.52W_HighText"));
        low_52W_name.setText(ResManager.getText("MedSingleQuoteScreen.52W_LowText"));
    }
}
