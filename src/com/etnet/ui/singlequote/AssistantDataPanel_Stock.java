package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTextArea;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.translog.Util;

/**
 * This panel display Stock assistant data.
 * 
 * @author IQ team
 */
public class AssistantDataPanel_Stock extends IQPanel {
    /* name-labels */
    private IQLabel ASCname;
    private IQLabel ISCname;
    private IQLabel netProfitName;
    private IQLabel E_EPS_Name;
    private IQLabel E_DPS_Name;
    private IQLabel E_NetProfitName;

    /* value-labels */
    private IQLabel ASCvalue;
    private IQLabel ISCvalue;
    private IQLabel netProfitValue;
    private IQLabel E_EPS_Value;
    private IQLabel E_DPS_Value;
    private IQLabel E_NetProfitValue;

    private String netProfitText = "";
    private String currency = "()";

    private String EEPSText = "";
    private String EDPSText = "";
    private String ENetProfitText = "";
    private String eCurrency = "()";

    // ETF is a special stock.

    private IQLabel ETF_CapitalTypeName;
    private IQLabel ETF_CapitalRelativeName;

    private IQLabel ETF_CapitalTypeValue; // We will get the value according to Language;
    private IQTextArea ETF_CapitalRelativeValue; // We will get the value according to Language;

    private String ETF_CapitalTypeText;
    private String ETF_CapitalRelativeText;

    // Added by Rocky in V7.7 for ETF layout and FID
    public void changeSecCode(String newCode) {
    	this.clearData();
        this.changeLayout(newCode);
        this.changeFID();
    }

    public void changeLayout(String code) {
        this.removeAll();

        double[] rowSize = new double[6];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == (rowSize.length - 1)) {
                rowSize[i] = TableLayoutConstants.FILL;
                continue;
            } else {
                rowSize[i] = 1.0 / rowSize.length;
            }
        }
        double[][] size = { { 5, TableLayout.FILL, 5, TableLayout.FILL }, rowSize };
        TableLayout tableLayout = new TableLayout(size);
        setLayout(tableLayout);

        if (code != null && Util.isETF(code)) {
            this.add(ASCname, "1,0");
            this.add(ISCname, "1,1");
            this.add(this.ETF_CapitalTypeName, "1,2");
            this.add(this.ETF_CapitalRelativeName, "1,3");

            this.add(ASCvalue, "3,0");
            this.add(ISCvalue, "3,1");

            this.add(this.ETF_CapitalTypeValue, "3,2");

            this.add(this.ETF_CapitalRelativeValue, "3,3,3,5"); // Three lines occupied
        } else {

            int col = 1;
            int row = 0;
            String dot = ", ";

            /* add name label */
            this.add(ASCname, col + dot + (row++));
            this.add(ISCname, col + dot + (row++));
            this.add(netProfitName, col + dot + (row++));
            this.add(E_EPS_Name, col + dot + (row++));
            this.add(E_DPS_Name, col + dot + (row++));
            this.add(E_NetProfitName, col + dot + (row++));

            /* add value label */
            col = 3;
            row = 0;
            this.add(ASCvalue, col + dot + (row++));
            this.add(ISCvalue, col + dot + (row++));
            this.add(netProfitValue, col + dot + (row++));
            this.add(E_EPS_Value, col + dot + (row++));
            this.add(E_DPS_Value, col + dot + (row++));
            this.add(E_NetProfitValue, col + dot + (row++));

        }
    }

    public void changeFID() {
        // we do not need to change it.
        mappingFieldToComponent();
    }

    public AssistantDataPanel_Stock(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    private void createGUI() {
        ASCname = new IQLabel();
        ISCname = new IQLabel();
        netProfitName = new IQLabel() {
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                currency = "(" + formatter.format(value) + ")";
                this.setText(netProfitText + currency);
            }
        };
        E_EPS_Name = new IQLabel() {
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                eCurrency = "(" + formatter.format(value) + ")";
                this.setText(EEPSText + eCurrency);
                E_DPS_Name.setText(EDPSText + eCurrency);
                E_NetProfitName.setText(ENetProfitText + eCurrency);
            }
        };
        E_DPS_Name = new IQLabel();
        E_NetProfitName = new IQLabel();

        ASCvalue = new IQLabel();
        ISCvalue = new IQLabel();
        netProfitValue = new IQLabel();
        E_EPS_Value = new IQLabel();
        E_DPS_Value = new IQLabel();
        E_NetProfitValue = new IQLabel();

        ETF_CapitalTypeName = new IQLabel();
        ETF_CapitalRelativeName = new IQLabel();

        ETF_CapitalTypeValue = new IQLabel();
        ETF_CapitalRelativeValue = new IQTextArea();
        ETF_CapitalRelativeValue.setLineWrap(true);

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_COMMA);
        ASCvalue.setFormatter(formatter);
        ISCvalue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        E_EPS_Value.setFormatter(formatter);
        E_DPS_Value.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
        netProfitValue.setFormatter(formatter);
        E_NetProfitValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        this.ETF_CapitalTypeValue.setFormatter(formatter);
        this.ETF_CapitalRelativeValue.setFormatter(formatter);

        this.changeLayout(this.screen.getCode());
    }

    public void setColor() {
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("ColNameColor");

        this.setBackground(valueBGColor);
        ASCname.setForeground(textColor);
        ISCname.setForeground(textColor);
        netProfitName.setForeground(textColor);
        E_EPS_Name.setForeground(textColor);
        E_DPS_Name.setForeground(textColor);
        E_NetProfitName.setForeground(textColor);
        ASCvalue.setForeground(textColor);
        ISCvalue.setForeground(textColor);
        netProfitValue.setForeground(textColor);
        E_EPS_Value.setForeground(textColor);
        E_DPS_Value.setForeground(textColor);
        E_NetProfitValue.setForeground(textColor);
        // ================
        ETF_CapitalTypeName.setForeground(textColor);
        ETF_CapitalRelativeName.setForeground(textColor);

        ETF_CapitalTypeValue.setForeground(textColor);
        ETF_CapitalRelativeValue.setForeground(textColor);
        ETF_CapitalRelativeValue.setOpaque(false);

    }

    public void setFont() {
        Font nameFont = ResManager.getFont("FieldNameFont");
        Font valueFont = ResManager.getFont("FieldValueFont");

        ASCname.setBaseFont(nameFont);
        ISCname.setBaseFont(nameFont);
        netProfitName.setBaseFont(nameFont);
        E_EPS_Name.setBaseFont(nameFont);
        E_DPS_Name.setBaseFont(nameFont);
        E_NetProfitName.setBaseFont(nameFont);

        ETF_CapitalTypeName.setBaseFont(nameFont);
        ETF_CapitalRelativeName.setBaseFont(nameFont);

        ASCvalue.setBaseFont(valueFont);
        ISCvalue.setBaseFont(valueFont);
        netProfitValue.setBaseFont(valueFont);
        E_EPS_Value.setBaseFont(valueFont);
        E_DPS_Value.setBaseFont(valueFont);
        E_NetProfitValue.setBaseFont(valueFont);

        ETF_CapitalTypeValue.setBaseFont(nameFont);
        ETF_CapitalRelativeValue.setBaseFont(nameFont);
    }

    @Override
    public void clearData() {
        ASCvalue.setText("");
        ISCvalue.setText("");
        netProfitValue.setText("");
        E_EPS_Value.setText("");
        E_DPS_Value.setText("");
        E_NetProfitValue.setText("");

        currency = "()";
        netProfitName.setText(netProfitText + currency);

        eCurrency = "()";
        E_EPS_Name.setText(EEPSText + eCurrency);
        E_DPS_Name.setText(EDPSText + eCurrency);
        E_NetProfitName.setText(ENetProfitText + eCurrency);

        ETF_CapitalTypeValue.setText("");
        ETF_CapitalRelativeValue.setText("");
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();

        fieldToComponentMap.put(ResManager.getFieldID("ASC"), ASCvalue);
        fieldToComponentMap.put(ResManager.getFieldID("ISC"), ISCvalue);

        // Add FID for ETF in IQ V7.7

        if (screen.getCode() != null) {
            if (Util.isETF(screen.getCode())) {
                if (ResManager.getLanguage() == ResManager.ENG) {
                    fieldToComponentMap.put(ResManager.getFieldID("Etf_En_Asset"), this.ETF_CapitalTypeValue);
                    fieldToComponentMap
                            .put(ResManager.getFieldID("Etf_En_UnderlyAsset"), this.ETF_CapitalRelativeValue);
                } else if (ResManager.getLanguage() == ResManager.SC) {
                    fieldToComponentMap.put(ResManager.getFieldID("Etf_Sc_Asset"), this.ETF_CapitalTypeValue);
                    fieldToComponentMap
                            .put(ResManager.getFieldID("Etf_Sc_UnderlyAsset"), this.ETF_CapitalRelativeValue);
                } else {
                    fieldToComponentMap.put(ResManager.getFieldID("Etf_Tc_Asset"), this.ETF_CapitalTypeValue);
                    fieldToComponentMap
                            .put(ResManager.getFieldID("Etf_Tc_UnderlyAsset"), this.ETF_CapitalRelativeValue);
                }
            } else {
                fieldToComponentMap.put(ResManager.getFieldID("NetProfit"), netProfitValue);
                fieldToComponentMap.put(ResManager.getFieldID("EEPS"), E_EPS_Value);
                fieldToComponentMap.put(ResManager.getFieldID("EDPS"), E_DPS_Value);
                fieldToComponentMap.put(ResManager.getFieldID("ENetProfit"), E_NetProfitValue);

                fieldToComponentMap.put(ResManager.getFieldID("CurrencyFinStmt"), netProfitName);
                fieldToComponentMap.put(ResManager.getFieldID("CurrencyProfitEstSummary"), E_EPS_Name);

            }
        }

        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setText() {
        ASCname.setText(ResManager.getText("SingleQuoteScreen.ASCname"));
        ISCname.setText(ResManager.getText("SingleQuoteScreen.ISCname"));

        netProfitText = ResManager.getText("SingleQuoteScreen.netProfitName");
        netProfitName.setText(netProfitText + currency);

        EEPSText = ResManager.getText("SingleQuoteScreen.E_EPS_Name");
        E_EPS_Name.setText(EEPSText + eCurrency);

        EDPSText = ResManager.getText("SingleQuoteScreen.E_DPS_Name");
        E_DPS_Name.setText(EDPSText + eCurrency);

        ENetProfitText = ResManager.getText("SingleQuoteScreen.E_NetProfitName");
        E_NetProfitName.setText(ENetProfitText + eCurrency);

        ETF_CapitalTypeName.setText(ResManager.getText("SectorScreen.Asset"));
        ETF_CapitalRelativeName.setText(ResManager.getText("SectorScreen.UnderlyingAsset"));

        this.changeFID();
    }
}
