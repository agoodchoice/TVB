package com.etnet.ui.miq.medsinglequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;

import javax.swing.JPanel;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;

public class AnalyticalDataPanel_CBBC extends IQPanel {
    /* name labels */
    private IQLabel high_1M_name;
    private IQLabel low_1M_name;
    private IQLabel availableTrandingDayName;
    private IQLabel lastTrandingDayName;
    private IQLabel outQtyName;

    /* value labels */
    private IQLabel high_1M_value;
    private IQLabel low_1M_value;
    private IQLabel availableTrandingDayValue;
    private IQLabel lastTrandingDayValue;
    private IQLabel outQtyValue;

    private JPanel nameLabelPanel;
    private JPanel valueLabelPanel;

    private SimpleDateFormat srcLastTranDayDateFormat = new SimpleDateFormat("dd/MM/yy");
    private SimpleDateFormat desDateFormat = new SimpleDateFormat("dd/MM/yyyy");

    public AnalyticalDataPanel_CBBC(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    @Override
    public void clearData() {
        high_1M_value.setText("");
        low_1M_value.setText("");
        availableTrandingDayValue.setText("");
        lastTrandingDayValue.setText("");
        outQtyValue.setText("");
    }

    private void createGUI() {
        high_1M_name = new IQLabel();
        low_1M_name = new IQLabel();
        availableTrandingDayName = new IQLabel();
        lastTrandingDayName = new IQLabel();
        outQtyName = new IQLabel();

        high_1M_value = new IQLabel("999.999");
        low_1M_value = new IQLabel("999.999");
        availableTrandingDayValue = new IQLabel("999");
        outQtyValue = new IQLabel("999.999M");
        lastTrandingDayValue = new IQLabel() {
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                String lastTranDay = "";
                try {
                    lastTranDay = desDateFormat.format(srcLastTranDayDateFormat.parse(formatter.format(value)));
                } catch (ParseException e) {
                    System.out.println("LastTrandingDay format err ! ");
                    // e.printStackTrace();
                }
                this.setText(lastTranDay);
            }
        };

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        high_1M_value.setFormatter(formatter);
        low_1M_value.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        availableTrandingDayValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
        outQtyValue.setFormatter(formatter);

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
        nameLabelPanel.add(high_1M_name, col + dot + (row++));
        nameLabelPanel.add(low_1M_name, col + dot + (row++));
        nameLabelPanel.add(availableTrandingDayName, col + dot + (row++));
        nameLabelPanel.add(lastTrandingDayName, col + dot + (row++));
        nameLabelPanel.add(outQtyName, col + dot + (row++));

        /* add value label */
        row = 0;
        valueLabelPanel.add(high_1M_value, col + dot + (row++));
        valueLabelPanel.add(low_1M_value, col + dot + (row++));
        valueLabelPanel.add(availableTrandingDayValue, col + dot + (row++));
        valueLabelPanel.add(lastTrandingDayValue, col + dot + (row++));
        valueLabelPanel.add(outQtyValue, col + dot + (row++));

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
        fieldToComponentMap.put(ResManager.getFieldID("1mthHigh"), high_1M_value);
        fieldToComponentMap.put(ResManager.getFieldID("1mthLow"), low_1M_value);
        fieldToComponentMap.put(ResManager.getFieldID("availableTradingDay"), availableTrandingDayValue);
        fieldToComponentMap.put(ResManager.getFieldID("lastTradingDate"), lastTrandingDayValue);
        fieldToComponentMap.put(ResManager.getFieldID("outstandingQuantity"), outQtyValue);
        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("ColNameColor");

        nameLabelPanel.setBackground(valueBGColor);
        valueLabelPanel.setBackground(valueBGColor);

        high_1M_name.setForeground(textColor);
        low_1M_name.setForeground(textColor);
        availableTrandingDayName.setForeground(textColor);
        lastTrandingDayName.setForeground(textColor);
        outQtyName.setForeground(textColor);

        high_1M_value.setForeground(textColor);
        low_1M_value.setForeground(textColor);
        availableTrandingDayValue.setForeground(textColor);
        lastTrandingDayValue.setForeground(textColor);
        outQtyValue.setForeground(textColor);
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("MedSingleQuoteScreen.FieldNameFont");
        Font valueFont = ResManager.getFont("MedSingleQuoteScreen.FieldValueFont");

        high_1M_name.setBaseFont(nameFont);
        low_1M_name.setBaseFont(nameFont);
        availableTrandingDayName.setBaseFont(nameFont);
        lastTrandingDayName.setBaseFont(nameFont);
        outQtyName.setBaseFont(nameFont);

        high_1M_value.setBaseFont(valueFont);
        low_1M_value.setBaseFont(valueFont);
        availableTrandingDayValue.setBaseFont(valueFont);
        lastTrandingDayValue.setBaseFont(valueFont);
        outQtyValue.setBaseFont(valueFont);
    }

    public void setText() {
        high_1M_name.setText(ResManager.getText("MedSingleQuoteScreen.1M_HighText"));
        low_1M_name.setText(ResManager.getText("MedSingleQuoteScreen.1M_LowText"));
        availableTrandingDayName.setText(ResManager.getText("MedSingleQuoteScreen.availableTrandingDayName"));
        lastTrandingDayName.setText(ResManager.getText("MedSingleQuoteScreen.lastTrandingDayName"));
        outQtyName.setText(ResManager.getText("MedSingleQuoteScreen.OutQtyName"));
    }
}
