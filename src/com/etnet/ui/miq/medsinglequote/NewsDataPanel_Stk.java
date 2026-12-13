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

public class NewsDataPanel_Stk extends IQPanel {
    private JPanel quotePanel;
    private IQLabel listingPriceName;
    private IQLabel listingDateName;
    private IQLabel EPS_Name;
    private IQLabel DPS_Name;
    private IQLabel listingPriceValue;
    private IQLabel listingDateValue;
    private IQLabel EPS_Value;
    private IQLabel DPS_Value;
    private String EPSText = "";
    private String DPSText = "";
    private String currency = "()";
    private String listPriceText = "";
    private String listPriceCurrency = "";
    private SimpleDateFormat srcListDateFormat = new SimpleDateFormat("MM/dd/yyyy");
    private SimpleDateFormat desListDateFormat = new SimpleDateFormat("dd/MM/yyyy");

    public NewsDataPanel_Stk(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    private void createGUI() {
        quotePanel = this.createQuotePanel();

        double n = 7.0d;
        double[][] layoutSize = new double[][] { { TableLayout.FILL }, { 2.0 / n, 4.0 / n, TableLayout.FILL } };
        this.setLayout(new TableLayout(layoutSize));
        this.add(quotePanel, "0, 0");
    }

    private JPanel createQuotePanel() {
        listingPriceName = new IQLabel();
        listingDateName = new IQLabel();
        EPS_Name = new IQLabel();
        DPS_Name = new IQLabel() {
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                currency = "(" + formatter.format(value) + ")";
                this.setText(DPSText + currency);
                EPS_Name.setText(EPSText + currency);
            }
        };

        listingPriceValue = new IQLabel("999.999") {
            Formatter currencyFormatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
            Formatter listPriceFormatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("ListPrice"))) {
                    listPriceText = listPriceFormatter.format(value);
                } else if (fieldID.equals(ResManager.getFieldID("ListPriceCurrency"))) {
                    listPriceCurrency = currencyFormatter.format(value);
                }

                if ((listPriceText != null) && (!listPriceText.trim().equals(""))) {
                    this.setText(listPriceText + " " + listPriceCurrency);
                }
            }
        };
        listingDateValue = new IQLabel("01/05/2010") {
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                String expiryDate = "";
                try {
                    expiryDate = desListDateFormat.format(srcListDateFormat.parse(formatter.format(value)));
                } catch (ParseException e) {
                    System.out.println("list date format err ! ");
                }
                this.setText(expiryDate);
            }
        };

        EPS_Value = new IQLabel();
        DPS_Value = new IQLabel();

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_4_DECIMAL);
        EPS_Value.setFormatter(formatter);
        DPS_Value.setFormatter(formatter);

        double[] rowSize = new double[2];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == (rowSize.length - 1)) {
                rowSize[i] = TableLayoutConstants.FILL;
                continue;
            } else {
                rowSize[i] = 1.0 / rowSize.length;
            }
        }
        double[][] size = { { 2, 0.21, 0.27, 2, 0.35, TableLayout.FILL }, { TableLayout.FILL, TableLayout.FILL } };
        JPanel panel = new JPanel(new TableLayout(size));

        int col = 1;
        int row = 0;
        String dot = ",";

        panel.add(listingPriceName, col + dot + (row++));
        panel.add(listingDateName, col + dot + (row++));

        col = 2;
        row = 0;
        panel.add(listingPriceValue, col + dot + (row++));
        panel.add(listingDateValue, col + dot + (row++));

        col = 4;
        row = 0;
        panel.add(EPS_Name, col + dot + (row++));
        panel.add(DPS_Name, col + dot + (row++));

        col = 5;
        row = 0;
        panel.add(EPS_Value, col + dot + (row++));
        panel.add(DPS_Value, col + dot + (row++));

        return panel;
    }

    @Override
    public void clearData() {
        listingPriceValue.setText("");
        listingDateValue.setText("");
        EPS_Value.setText("");
        DPS_Value.setText("");

        listPriceCurrency = "";
        listPriceText = "";
        currency = "()";
        EPS_Name.setText(EPSText + currency);
        DPS_Name.setText(DPSText + currency);
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.put(ResManager.getFieldID("ListPriceCurrency"), listingPriceValue);
        fieldToComponentMap.put(ResManager.getFieldID("ListPrice"), listingPriceValue);
        fieldToComponentMap.put(ResManager.getFieldID("ListDate"), listingDateValue);
        fieldToComponentMap.put(ResManager.getFieldID("EPS"), EPS_Value);
        fieldToComponentMap.put(ResManager.getFieldID("CurrencyFinStmt"), DPS_Name);
        fieldToComponentMap.put(ResManager.getFieldID("DPS"), DPS_Value);
        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("ColNameColor");

        this.setBackground(valueBGColor);

        quotePanel.setBackground(valueBGColor);
        listingPriceName.setForeground(textColor);
        listingDateName.setForeground(textColor);
        EPS_Name.setForeground(textColor);
        DPS_Name.setForeground(textColor);
        listingPriceValue.setForeground(textColor);
        listingDateValue.setForeground(textColor);
        EPS_Value.setForeground(textColor);
        DPS_Value.setForeground(textColor);
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("MedSingleQuoteScreen.FieldNameFont");
        Font valueFont = ResManager.getFont("MedSingleQuoteScreen.FieldValueFont");

        listingPriceName.setBaseFont(nameFont);
        listingDateName.setBaseFont(nameFont);
        EPS_Name.setBaseFont(nameFont);
        DPS_Name.setBaseFont(nameFont);

        listingPriceValue.setBaseFont(valueFont);
        listingDateValue.setBaseFont(valueFont);
        EPS_Value.setBaseFont(valueFont);
        DPS_Value.setBaseFont(valueFont);
    }

    public void setText() {
        listingDateName.setText(ResManager.getText("SingleQuoteScreen.listingDateName"));
        listingPriceName.setText(ResManager.getText("SingleQuoteScreen.listingPriceName"));
        EPSText = ResManager.getText("SingleQuoteScreen.EPS_Name");
        EPS_Name.setText(EPSText + currency);
        DPSText = ResManager.getText("SingleQuoteScreen.DPS_Name");
        DPS_Name.setText(DPSText + currency);
    }
}
