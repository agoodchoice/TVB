package com.etnet.ui.mutiquote.quote.special;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;

import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.singlequote.SummaryDataPanel_CBBC;

/**
 * This panel display Stock summary data.
 * 
 * @author IQ team
 */
public class SummaryDataPanel_M extends IQPanel {
    /* name-labels */
    private IQLabel high_1M_name;
    private IQLabel low_1M_name;
    private IQLabel high_52W_name;
    private IQLabel low_52W_name;
    private IQLabel avg_10_name;
    private IQLabel avg_20_name;
    private IQLabel avg_50_name;
    private IQLabel avg_250_name;
    private IQLabel RSI_name;

    /* value-labels */
    private IQLabel high_1M_value;
    private IQLabel low_1M_value;
    private IQLabel high_52W_value;
    private IQLabel low_52W_value;
    private IQLabel avg_10_value;
    private IQLabel avg_20_value;
    private IQLabel avg_50_value;
    private IQLabel avg_250_value;
    private IQLabel RSI_value;

    private String RSI_9 = "";
    private String RSI_14 = "";
    private JPanel[] panels = new JPanel[4];
    private boolean isStock = true;

    public SummaryDataPanel_M(boolean isStock) {
        this.isStock = isStock;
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
        high_52W_value.setText("");
        low_52W_value.setText("");
        avg_10_value.setText("");
        avg_20_value.setText("");
        avg_50_value.setText("");
        avg_250_value.setText("");
        RSI_value.setText("");
    }

    private void createGUI() {
        /* name-labels */
        high_1M_name = new IQLabel();
        low_1M_name = new IQLabel();
        high_52W_name = new IQLabel();
        low_52W_name = new IQLabel();
        avg_10_name = new IQLabel();
        avg_20_name = new IQLabel();
        avg_50_name = new IQLabel();
        avg_250_name = new IQLabel();
        RSI_name = new IQLabel();

        high_1M_name.setHorizontalAlignment(SwingConstants.LEFT);
        low_1M_name.setHorizontalAlignment(SwingConstants.LEFT);
        high_52W_name.setHorizontalAlignment(SwingConstants.LEFT);
        low_52W_name.setHorizontalAlignment(SwingConstants.LEFT);
        avg_10_name.setHorizontalAlignment(SwingConstants.LEFT);
        avg_20_name.setHorizontalAlignment(SwingConstants.LEFT);
        avg_50_name.setHorizontalAlignment(SwingConstants.LEFT);
        avg_250_name.setHorizontalAlignment(SwingConstants.LEFT);
        RSI_name.setHorizontalAlignment(SwingConstants.LEFT);

        /* value-labels */
        high_1M_value = new IQLabel("9999");
        low_1M_value = new IQLabel("9999");
        high_52W_value = new IQLabel("9999");
        low_52W_value = new IQLabel("9999");
        avg_10_value = new IQLabel("9999");
        avg_20_value = new IQLabel("9999");
        avg_50_value = new IQLabel("9999");
        avg_250_value = new IQLabel("9999");

        RSI_value = new SummaryDataPanel_CBBC.RSI_Label();

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        high_1M_value.setFormatter(formatter);
        low_1M_value.setFormatter(formatter);
        high_52W_value.setFormatter(formatter);
        low_52W_value.setFormatter(formatter);
        avg_10_value.setFormatter(formatter);
        avg_20_value.setFormatter(formatter);
        avg_50_value.setFormatter(formatter);
        avg_250_value.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        RSI_value.setFormatter(formatter);

        high_1M_value.setHorizontalAlignment(SwingConstants.LEFT);
        low_1M_value.setHorizontalAlignment(SwingConstants.LEFT);
        high_52W_value.setHorizontalAlignment(SwingConstants.LEFT);
        low_52W_value.setHorizontalAlignment(SwingConstants.LEFT);
        avg_10_value.setHorizontalAlignment(SwingConstants.LEFT);
        avg_20_value.setHorizontalAlignment(SwingConstants.LEFT);
        avg_50_value.setHorizontalAlignment(SwingConstants.LEFT);
        avg_250_value.setHorizontalAlignment(SwingConstants.LEFT);
        RSI_value.setHorizontalAlignment(SwingConstants.LEFT);

        double[][] size = { { 5, 1.0 / 4, 1.0 / 4, 1.0 / 4, TableLayoutConstants.FILL, 5 },
                { TableLayoutConstants.FILL } };
        TableLayout tableLayout = new TableLayout(size);
        for (int i = 0; i < panels.length; i++) {
            panels[i] = new JPanel();
            panels[i].setLayout(tableLayout);
        }

        panels[0].add(high_1M_name, "1, 0");
        panels[0].add(high_1M_value, "2, 0");
        panels[0].add(avg_10_name, "3, 0");
        panels[0].add(avg_10_value, "4, 0");

        panels[1].add(low_1M_name, "1, 0");
        panels[1].add(low_1M_value, "2, 0");
        panels[1].add(avg_20_name, "3, 0");
        panels[1].add(avg_20_value, "4, 0");

        panels[2].add(high_52W_name, "1, 0");
        panels[2].add(high_52W_value, "2, 0");
        panels[2].add(avg_50_name, "3, 0");
        panels[2].add(avg_50_value, "4, 0");

        panels[3].add(low_52W_name, "1, 0");
        panels[3].add(low_52W_value, "2, 0");

        if (isStock) {
            panels[3].add(avg_250_name, "3, 0");
            panels[3].add(avg_250_value, "4, 0");
        } else {
            panels[3].add(RSI_name, "3, 0");
            panels[3].add(RSI_value, "4, 0");
        }

        this.setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL },
                { 1.0 / 4, 1.0 / 4, 1.0 / 4, TableLayoutConstants.FILL } }));
        this.add(panels[0], "0, 0");
        this.add(panels[1], "0, 1");
        this.add(panels[2], "0, 2");
        this.add(panels[3], "0, 3");
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }
        fieldToComponentMap.clear();

        fieldToComponentMap.put(ResManager.getFieldID("1mthHigh"), high_1M_value);
        fieldToComponentMap.put(ResManager.getFieldID("1mthLow"), low_1M_value);
        fieldToComponentMap.put(ResManager.getFieldID("52WkHigh"), high_52W_value);
        fieldToComponentMap.put(ResManager.getFieldID("52WkLow"), low_52W_value);
        fieldToComponentMap.put(ResManager.getFieldID("SMA10"), avg_10_value);
        fieldToComponentMap.put(ResManager.getFieldID("SMA20"), avg_20_value);
        fieldToComponentMap.put(ResManager.getFieldID("SMA50"), avg_50_value);

        if (isStock) {
            fieldToComponentMap.put(ResManager.getFieldID("SMA250"), avg_250_value);
        } else {
            fieldToComponentMap.put(ResManager.getFieldID("RSI_9"), RSI_value);
            fieldToComponentMap.put(ResManager.getFieldID("RSI_14"), RSI_value);
        }

        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        // Color evenRowColor = ResManager.getColor("MutiQuoteScreen.SMAEvenRowBgColor");
        // Color oddRowColor = ResManager.getColor("MutiQuoteScreen.SMAOddRowBgColor");
        Color evenRowColor = ResManager.getColor("CaptionBGColor");
        Color oddRowColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("TextColor");

        this.setBackground(ResManager.getColor("ValueBGColor"));
        for (int i = 0; i < panels.length; i++) {
            if (i % 2 == 0) {
                panels[i].setBackground(oddRowColor);
            } else {
                panels[i].setBackground(evenRowColor);
            }
        }

        high_1M_name.setForeground(textColor);
        low_1M_name.setForeground(textColor);
        high_52W_name.setForeground(textColor);
        low_52W_name.setForeground(textColor);
        avg_10_name.setForeground(textColor);
        avg_20_name.setForeground(textColor);
        avg_50_name.setForeground(textColor);
        avg_250_name.setForeground(textColor);
        RSI_name.setForeground(textColor);

        high_1M_value.setForeground(textColor);
        low_1M_value.setForeground(textColor);
        high_52W_value.setForeground(textColor);
        low_52W_value.setForeground(textColor);
        avg_10_value.setForeground(textColor);
        avg_20_value.setForeground(textColor);
        avg_50_value.setForeground(textColor);
        avg_250_value.setForeground(textColor);
        RSI_value.setForeground(textColor);
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("SMANameFont");
        Font valueFont = ResManager.getFont("SMAValueFont");

        high_1M_name.setBaseFont(nameFont);
        low_1M_name.setBaseFont(nameFont);
        high_52W_name.setBaseFont(nameFont);
        low_52W_name.setBaseFont(nameFont);
        avg_10_name.setBaseFont(nameFont);
        avg_20_name.setBaseFont(nameFont);
        avg_50_name.setBaseFont(nameFont);
        avg_250_name.setBaseFont(nameFont);
        RSI_name.setBaseFont(nameFont);

        high_1M_value.setBaseFont(valueFont);
        low_1M_value.setBaseFont(valueFont);
        high_52W_value.setBaseFont(valueFont);
        low_52W_value.setBaseFont(valueFont);
        avg_10_value.setBaseFont(valueFont);
        avg_20_value.setBaseFont(valueFont);
        avg_50_value.setBaseFont(valueFont);
        avg_250_value.setBaseFont(valueFont);
        RSI_value.setBaseFont(valueFont);
    }

    public void setText() {
        high_1M_name.setText(ResManager.getText("SingleQuoteScreen.high_1M_name"));
        low_1M_name.setText(ResManager.getText("SingleQuoteScreen.low_1M_name"));
        high_52W_name.setText(ResManager.getText("SingleQuoteScreen.high_52W_name"));
        low_52W_name.setText(ResManager.getText("SingleQuoteScreen.low_52W_name"));
        avg_10_name.setText(ResManager.getText("SingleQuoteScreen.avg_10_name"));
        avg_20_name.setText(ResManager.getText("SingleQuoteScreen.avg_20_name"));
        avg_50_name.setText(ResManager.getText("SingleQuoteScreen.avg_50_name"));
        avg_250_name.setText(ResManager.getText("SingleQuoteScreen.avg_250_name"));
        RSI_name.setText(ResManager.getText("SingleQuoteScreen.RSI_name9"));
    }
}
