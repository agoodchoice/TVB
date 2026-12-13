package com.etnet.ui.miq.medsinglequote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;

/**
 * @classname : MedAssitantDataPanel_CBBC.java
 * @author : chris
 * @version :
 * @data : 2011-4-25
 */
public class MedAssitantDataPanel_CBBC extends IQPanel {
    private IQLabel LPBoughtVol_Name;
    private IQLabel LPBoughtPrice_Name;
    private IQLabel LPSoldVol_Name;
    private IQLabel LPSoldPrice_Name;
    private IQLabel UnderlyingPrice_Name;
    private IQLabel UnderlyingChange_Name;
    private IQLabel UnderlyingPerChg_Name;
    private IQLabel ChgToCallPrice_Name;
    private IQLabel LPBoughtVol_Value;
    private IQLabel LPBoughtPrice_Value;
    private IQLabel LPSoldVol_Value;
    private IQLabel LPSoldPrice_Value;
    private IQPanel UnderlyingPrice_Value_P;
    private IQPanel UnderlyingChange_Value_P;
    private IQPanel UnderlyingPerChg_Value_P;
    private IQLabel UnderlyingPrice_Value;
    private IQLabel UnderlyingChange_Value;
    private IQLabel UnderlyingPerChg_Value;
    private IQLabel ChgToCallPriceValue;

    private Color priceUpColor = null;
    private Color priceDnColor = null;
    private Color unchangeColor = null;

    // private IQLabel listingPriceName;
    // private IQLabel listingDateName;
    // private IQLabel EPS_Name;
    // private IQLabel DPS_Name;
    // private IQLabel listingPriceValue;
    // private IQLabel listingDateValue;
    // private IQLabel EPS_Value;
    // private IQLabel DPS_Value;
    // private String EPSText = "";
    // private String DPSText = "";
    // private String currency = "()";
    // private String listPriceText = "";
    // private String listPriceCurrency = "";
    // private SimpleDateFormat srcListDateFormat = new SimpleDateFormat("MM/dd/yyyy");
    // private SimpleDateFormat desListDateFormat = new SimpleDateFormat("dd/MM/yyyy");
    Double change;
    Double norminal;

    public MedAssitantDataPanel_CBBC(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    public void regFieldsToScreen(boolean bSubmit) {
        super.regFieldsToScreen(bSubmit);
        UnderlyingPrice_Value_P.regFieldsToScreen(bSubmit);
        UnderlyingChange_Value_P.regFieldsToScreen(bSubmit);
        UnderlyingPerChg_Value_P.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        super.regFieldsToScreen(bSubmit);
        UnderlyingPrice_Value_P.unRegFieldsToScreen(bSubmit);
        UnderlyingChange_Value_P.unRegFieldsToScreen(bSubmit);
        UnderlyingPerChg_Value_P.unRegFieldsToScreen(bSubmit);
    }

    private void createGUI() {

        LPBoughtVol_Name = new IQLabel();
        LPBoughtPrice_Name = new IQLabel();
        LPSoldVol_Name = new IQLabel();
        LPSoldPrice_Name = new IQLabel();
        UnderlyingPrice_Name = new IQLabel();
        UnderlyingChange_Name = new IQLabel();
        UnderlyingPerChg_Name = new IQLabel();
        ChgToCallPrice_Name = new IQLabel();

        LPBoughtVol_Value = new IQLabel("999.999");
        LPBoughtPrice_Value = new IQLabel("999.999");
        LPSoldVol_Value = new IQLabel("999.999");
        LPSoldPrice_Value = new IQLabel("999.999");
        UnderlyingPrice_Value = new IQLabel() {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                norminal = (Double) value;
                if (change != null) {
                    if (change > 0) {
                        UnderlyingPrice_Value.setForeground(priceUpColor);
                    } else if (change < 0) {
                        UnderlyingPrice_Value.setForeground(priceDnColor);
                    } else {
                        UnderlyingPrice_Value.setForeground(unchangeColor);
                    }
                }
            }
        };
        UnderlyingChange_Value = new IQLabel("999.999");
        UnderlyingPerChg_Value = new IQLabel("999.999") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                change = (Double) value;
                UnderlyingPrice_Value.refresh("34", norminal);
            }
        };
        ChgToCallPriceValue = new IQLabel("999.999");

        UnderlyingPrice_Value_P = new MedCBBCPanel(screen, "34", UnderlyingPrice_Value);
        UnderlyingChange_Value_P = new MedCBBCPanel(screen, "40", UnderlyingChange_Value);
        UnderlyingPerChg_Value_P = new MedCBBCPanel(screen, "36", UnderlyingPerChg_Value);

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);

        LPBoughtPrice_Value.setFormatter(formatter);
        LPSoldPrice_Value.setFormatter(formatter);
        UnderlyingPrice_Value.setFormatter(formatter);
        ChgToCallPriceValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        UnderlyingChange_Value.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
        LPBoughtVol_Value.setFormatter(formatter);
        LPSoldVol_Value.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);
        UnderlyingPerChg_Value.setFormatter(formatter);

        // double[] rowSize = new double[2];
        // for (int i = 0; i < rowSize.length; i++) {
        // if (i == (rowSize.length - 1)) {
        // rowSize[i] = TableLayoutConstants.FILL;
        // continue;
        // } else {
        // rowSize[i] = 1.0 / rowSize.length;
        // }
        // }
        double[][] size = { { 2, 0.24, 2, 0.25, 2, 0.26, 2, 0.23, TableLayout.FILL },
                { 1.0 / 4, 1.0 / 4, 1.0 / 4, 1.0 / 4 } };
        this.setLayout(new TableLayout(size));

        double[][] panelSize = { { TableLayout.FILL }, { TableLayout.FILL } };
        UnderlyingPrice_Value_P.setLayout(new TableLayout(panelSize));
        UnderlyingChange_Value_P.setLayout(new TableLayout(panelSize));
        UnderlyingPerChg_Value_P.setLayout(new TableLayout(panelSize));
        UnderlyingPrice_Value_P.add(UnderlyingPrice_Value, "0, 0");
        UnderlyingChange_Value_P.add(UnderlyingChange_Value, "0, 0");
        UnderlyingPerChg_Value_P.add(UnderlyingPerChg_Value, "0, 0");
        this.add(LPBoughtVol_Name, "1, 0");
        this.add(LPBoughtVol_Value, "3, 0");
        this.add(LPBoughtPrice_Name, "5, 0");
        this.add(LPBoughtPrice_Value, "7, 0");
        this.add(LPSoldVol_Name, "1, 1");
        this.add(LPSoldVol_Value, "3, 1");
        this.add(LPSoldPrice_Name, "5, 1");
        this.add(LPSoldPrice_Value, "7, 1");
        this.add(UnderlyingPrice_Name, "1, 2");
        this.add(UnderlyingPrice_Value_P, "3, 2");
        this.add(ChgToCallPrice_Name, "5, 2");
        this.add(ChgToCallPriceValue, "7, 2");
        this.add(UnderlyingChange_Name, "1, 3");
        this.add(UnderlyingChange_Value_P, "3, 3");
        this.add(UnderlyingPerChg_Name, "5, 3");
        this.add(UnderlyingPerChg_Value_P, "7, 3");

    }

    @Override
    public void clearData() {
        LPBoughtPrice_Value.setText("");
        LPSoldPrice_Value.setText("");
        UnderlyingPrice_Value.setText("");
        UnderlyingChange_Value.setText("");
        LPBoughtVol_Value.setText("");
        LPSoldVol_Value.setText("");
        UnderlyingPerChg_Value.setText("");
        ChgToCallPriceValue.setText("");
        change = null;
        norminal = null;
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        LPBoughtPrice_Value.setText("");
        LPSoldPrice_Value.setText("");
        UnderlyingPrice_Value.setText("");
        UnderlyingChange_Value.setText("");
        LPBoughtVol_Value.setText("");
        LPSoldVol_Value.setText("");
        UnderlyingPerChg_Value.setText("");
        ChgToCallPriceValue.setText("");

        fieldToComponentMap.put("71", LPBoughtVol_Value);
        fieldToComponentMap.put("72", LPBoughtPrice_Value);
        fieldToComponentMap.put("73", LPSoldVol_Value);
        fieldToComponentMap.put("74", LPSoldPrice_Value);
        // fieldToComponentMap.put("34", UnderlyingPrice_Value);
        // fieldToComponentMap.put("40", UnderlyingChange_Value);
        // fieldToComponentMap.put("36", UnderlyingPerChg_Value);
        fieldToComponentMap.put("203", ChgToCallPriceValue);

        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        priceUpColor = ResManager.getColor(StaticConst.COLOR_UP);
        priceDnColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        unchangeColor = ResManager.getColor("TextColor");

        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("ColNameColor");

        this.setBackground(valueBGColor);

        LPBoughtPrice_Name.setForeground(textColor);
        LPSoldPrice_Name.setForeground(textColor);
        UnderlyingPrice_Name.setForeground(textColor);
        UnderlyingChange_Name.setForeground(textColor);
        LPBoughtVol_Name.setForeground(textColor);
        LPSoldVol_Name.setForeground(textColor);
        UnderlyingPerChg_Name.setForeground(textColor);
        ChgToCallPrice_Name.setForeground(textColor);

        LPBoughtPrice_Name.setBackground(valueBGColor);
        LPSoldPrice_Name.setBackground(valueBGColor);
        UnderlyingPrice_Name.setBackground(valueBGColor);
        UnderlyingChange_Name.setBackground(valueBGColor);
        LPBoughtVol_Name.setBackground(valueBGColor);
        LPSoldVol_Name.setBackground(valueBGColor);
        UnderlyingPerChg_Name.setBackground(valueBGColor);
        ChgToCallPrice_Name.setBackground(valueBGColor);

        LPBoughtPrice_Value.setForeground(textColor);
        LPSoldPrice_Value.setForeground(textColor);
        // UnderlyingPrice_Value.setForeground(textColor);
        UnderlyingChange_Value.setForeground(textColor);
        LPBoughtVol_Value.setForeground(textColor);
        LPSoldVol_Value.setForeground(textColor);
        UnderlyingPerChg_Value.setForeground(textColor);
        ChgToCallPriceValue.setForeground(textColor);

        UnderlyingPrice_Value_P.setBackground(valueBGColor);
        UnderlyingChange_Value_P.setBackground(valueBGColor);
        UnderlyingPerChg_Value_P.setBackground(valueBGColor);

        LPBoughtPrice_Value.setBackground(valueBGColor);
        LPSoldPrice_Value.setBackground(valueBGColor);
        UnderlyingPrice_Value.setBackground(valueBGColor);
        UnderlyingChange_Value.setBackground(valueBGColor);
        LPBoughtVol_Value.setBackground(valueBGColor);
        LPSoldVol_Value.setBackground(valueBGColor);
        UnderlyingPerChg_Value.setBackground(valueBGColor);
        ChgToCallPriceValue.setBackground(valueBGColor);

    }

    public void setFont() {
        Font nameFont = ResManager.getFont("MedSingleQuoteScreen.FieldNameAssitantFont");
        Font valueFont = ResManager.getFont("MedSingleQuoteScreen.FieldValueAssitantFont");

        LPBoughtPrice_Name.setBaseFont(nameFont);
        LPSoldPrice_Name.setBaseFont(nameFont);
        UnderlyingPrice_Name.setBaseFont(nameFont);
        UnderlyingChange_Name.setBaseFont(nameFont);
        LPBoughtVol_Name.setBaseFont(nameFont);
        LPSoldVol_Name.setBaseFont(nameFont);
        UnderlyingPerChg_Name.setBaseFont(nameFont);
        ChgToCallPrice_Name.setBaseFont(nameFont);

        LPBoughtPrice_Value.setBaseFont(valueFont);
        LPSoldPrice_Value.setBaseFont(valueFont);
        UnderlyingPrice_Value.setBaseFont(valueFont);
        UnderlyingChange_Value.setBaseFont(valueFont);
        LPBoughtVol_Value.setBaseFont(valueFont);
        LPSoldVol_Value.setBaseFont(valueFont);
        UnderlyingPerChg_Value.setBaseFont(valueFont);
        ChgToCallPriceValue.setBaseFont(valueFont);
    }

    public void setText() {
        LPBoughtPrice_Name.setText(ResManager.getText("MedSingleQuoteScreen.LPBuyPriceName"));
        LPSoldPrice_Name.setText(ResManager.getText("MedSingleQuoteScreen.LPSoldPriceName"));
        UnderlyingPrice_Name.setText(ResManager.getText("MedSingleQuoteScreen.UnderlyingPriceName"));
        UnderlyingChange_Name.setText(ResManager.getText("MedSingleQuoteScreen.UnderlyingPriceChgName"));
        LPBoughtVol_Name.setText(ResManager.getText("MedSingleQuoteScreen.LPBuyVolumeName"));
        LPSoldVol_Name.setText(ResManager.getText("MedSingleQuoteScreen.LPSoldVolumeName"));
        UnderlyingPerChg_Name.setText(ResManager.getText("MedSingleQuoteScreen.UnderlyingPercentChgName"));
        ChgToCallPrice_Name.setText(ResManager.getText("MedSingleQuoteScreen.chgToCallPriceName"));
    }

}

class MedCBBCPanel extends IQPanel {
    Screen screen;
    String field;
    IQLabel label;

    public void regFieldsToScreen(boolean bSubmit) {
        screen.regFields(screen.getUnderlyingCode(), getFieldIDs(), this, bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        screen.unRegFields(screen.getUnderlyingCode(), getFieldIDs(), this, bSubmit);
    }

    public MedCBBCPanel(Screen screen, String field, IQLabel label) {
        this.screen = screen;
        this.field = field;
        this.label = label;
        this.mappingFieldToComponent();
    }

    @Override
    public void clearData() {
        // TODO Auto-generated method stub

    }

    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }
        fieldToComponentMap.clear();
        fieldToComponentMap.put(field, label);
        // fieldToComponentMap.put(ResManager.getFieldID("code"), underlyingNameValue);
        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

}
