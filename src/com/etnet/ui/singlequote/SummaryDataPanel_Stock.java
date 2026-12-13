package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;

import javax.swing.JPanel;

import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.singlequote.screen.ShHkQuoteScreen;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;

/**
 * This panel display Stock summary data.
 * 
 * @author IQ team
 */
public class SummaryDataPanel_Stock extends IQPanel {
    /* name-labels */
    private IQLabel avg_10_name;
    private IQLabel avg_20_name;
    private IQLabel avg_50_name;
    private IQLabel avg_250_name;
    private IQLabel RSI_name;

    /* value-labels */
    private IQLabel avg_10_value;
    private IQLabel avg_20_value;
    private IQLabel avg_50_value;
    private IQLabel avg_250_value;
    private IQLabel RSI_value;

    private JPanel[] panels = new JPanel[2];

    private Font valueFont;
    private Font nameFont;

    public SummaryDataPanel_Stock(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    @Override
    public void clearData() {
        avg_10_value.setText("");
        avg_20_value.setText("");
        avg_50_value.setText("");
        avg_250_value.setText("");
        RSI_value.setText("");
    }

    private void createGUI() {
        /* name-labels */
        avg_10_name = new IQLabel();
        avg_20_name = new IQLabel();
        avg_50_name = new IQLabel();
        avg_250_name = new IQLabel();
        RSI_name = new IQLabel();
        /* value-labels */
        avg_10_value = new IQLabel("9999");
        avg_20_value = new IQLabel("9999");
        avg_50_value = new IQLabel("9999");
        avg_250_value = new IQLabel("9999");

        RSI_value = new SummaryDataPanel_CBBC.RSI_Label();

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        avg_10_value.setFormatter(formatter);
        avg_20_value.setFormatter(formatter);
        avg_50_value.setFormatter(formatter);
        avg_250_value.setFormatter(formatter);

        double[][] size = { { 5, 1.0 / 6, 1.0 / 6, 1.0 / 6, 1.0 / 6, 1.0 / 6, TableLayoutConstants.FILL, 5 },
                { TableLayoutConstants.FILL } };
        TableLayout tableLayout = new TableLayout(size);

        panels[0] = new JPanel();
        panels[0].setLayout(tableLayout);
        panels[1] = new JPanel();
        panels[1].setLayout(tableLayout);

        panels[0].add(avg_10_name, "1, 0");
        panels[0].add(avg_10_value, "2, 0");
        panels[0].add(avg_50_name, "3, 0");
        panels[0].add(avg_50_value, "4, 0");
        panels[0].add(RSI_name, "5, 0");
        panels[0].add(RSI_value, "6, 0");

        panels[1].add(avg_20_name, "1, 0");
        panels[1].add(avg_20_value, "2, 0");
        panels[1].add(avg_250_name, "3, 0");
        panels[1].add(avg_250_value, "4, 0");

        this.setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL },
                { 1.0 / 2, TableLayoutConstants.FILL } }));
        this.add(panels[0], "0, 0");
        this.add(panels[1], "0, 1");
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.put(ResManager.getFieldID("SMA10"), avg_10_value);
        fieldToComponentMap.put(ResManager.getFieldID("SMA20"), avg_20_value);
        fieldToComponentMap.put(ResManager.getFieldID("SMA50"), avg_50_value);
        fieldToComponentMap.put(ResManager.getFieldID("SMA250"), avg_250_value);
        fieldToComponentMap.put(ResManager.getFieldID("RSI_14"), RSI_value);

        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color backgroundColour = ResManager.getColor("BackgroundColour");
        Color captionBGColor = ResManager.getColor("CaptionBGColor");
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("ColNameColor");

        this.setBackground(backgroundColour);
        if (this.screen instanceof SingleQuoteScreen || this.screen instanceof ShHkQuoteScreen) {
            panels[0].setBackground(valueBGColor);
        } else {
            panels[0].setBackground(captionBGColor);
        }
        panels[1].setBackground(valueBGColor);

        /* set font for name-labels */
        avg_10_name.setForeground(textColor);
        avg_20_name.setForeground(textColor);
        avg_50_name.setForeground(textColor);
        avg_250_name.setForeground(textColor);
        RSI_name.setForeground(textColor);

        /* set font for value-labels */
        avg_10_value.setForeground(textColor);
        avg_20_value.setForeground(textColor);
        avg_50_value.setForeground(textColor);
        avg_250_value.setForeground(textColor);
        RSI_value.setForeground(textColor);
    }

    public void setFont() {
        nameFont = ResManager.getFont("SMANameFont");
        valueFont = ResManager.getFont("SMAValueFont");

        /* set font for name-labels */
        avg_10_name.setBaseFont(nameFont);
        avg_20_name.setBaseFont(nameFont);
        avg_50_name.setBaseFont(nameFont);
        avg_250_name.setBaseFont(nameFont);
        RSI_name.setBaseFont(nameFont);

        /* set font for value-labels */
        avg_10_value.setBaseFont(valueFont);
        avg_20_value.setBaseFont(valueFont);
        avg_50_value.setBaseFont(valueFont);
        avg_250_value.setBaseFont(valueFont);
        RSI_value.setBaseFont(valueFont);
    }

    public void setText() {
        avg_10_name.setText(ResManager.getText("SingleQuoteScreen.avg_10_name"));
        avg_20_name.setText(ResManager.getText("SingleQuoteScreen.avg_20_name"));
        avg_50_name.setText(ResManager.getText("SingleQuoteScreen.avg_50_name"));
        avg_250_name.setText(ResManager.getText("SingleQuoteScreen.avg_250_name"));
        RSI_name.setText(ResManager.getText("SingleQuoteScreen.RSI_name14"));
    }
}
