package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.HashMap;

import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;

/**
 * This class display analytical data.
 * 
 * @author IQ team
 */
public class AnalyticalDataPanel_CBBC extends IQPanel {
    /* name labels */
    // private IQLabel betaCoefficient_name;
    private IQLabel RSI9_name;
    private IQLabel high_low_1M_name;
    // private IQLabel high_low_52W_name;
    private IQLabel issuerName;
    private IQLabel LPBuyVolumeName;
    // private IQLabel LPBuyPriceName;
    private IQLabel LPSoldVolumeName;
    // private IQLabel LPSoldPriceName;
    private IQLabel perOutQtyName;
    // private IQLabel SR_RU_Name;
    private IQLabel unitIssuedName;

    /* value labels */
    // private IQLabel betaCoefficient_value;
    private IQLabel RSI9_value;
    private IQLabel high_low_1M_value;
    // private IQLabel high_low_52W_value;
    private IQLabel issuerValue;
    private IQLabel LPBuyVolumeValue;
    // private IQLabel LPBuyPriceValue;
    private IQLabel LPSoldVolumeValue;
    // private IQLabel LPSoldPriceValue;
    private IQLabel perOutQtyValue;
    private IQLabel SR_RU_Value;
    private IQLabel unitIssuedValue;

    private String modalPoint = "";
    private String modalCount = "";
    private String activeRangeHigh = "";
    private String activeRangeLow = "";

    private String LPBuyVolume = "";
    private String LPBuyPrice = "";

    private String LPSoldVolume = "";
    private String LPSoldPrice = "";

    private String high_1M = "";
    private String low_1M = "";
    private String high_52W = "";
    private String low_52W = "";
    private String outQty = "";
    private String perOutQty = "";

    private String engIssuerName = "";
    private String scIssuerName = "";
    private String tcIssuerName = "";

    private JPanel nameLabelPanel;
    private JPanel valueLabelPanel;
    private boolean isActive = false;

    private ImageIcon moreIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_01);

    public AnalyticalDataPanel_CBBC() {
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    @Override
    public void active() {
        if (isActive) {
            return;
        } else {
            // screen.regFields(fieldVector, this);
            isActive = true;
        }
    }

    @Override
    public void inactive() {
        if (isActive) {
            clearData();
            // screen.unRegfields(fieldVector, this);
            isActive = false;
        } else {
            return;
        }
    }

    @Override
    public void clearData() {
        // betaCoefficient_value.setText(""); // 1 line
        RSI9_value.setText(""); // 2 line
        high_low_1M_value.setText(""); // 3 line
        // high_low_52W_value.setText(""); // 4 line
        issuerValue.setText(""); // 5 line

        LPBuyVolumeValue.setText(""); // 6 line
        // LPBuyPriceValue.setText(""); //6 line
        LPSoldVolumeValue.setText(""); // 7 line
        // LPSoldPriceValue.setText(""); // 7 line
        perOutQtyValue.setText(""); // 8 line
        SR_RU_Value.setText(""); // 9 line
        unitIssuedValue.setText(""); // 10 line

        modalPoint = "";
        modalCount = "";
        activeRangeHigh = "";
        activeRangeLow = "";
        high_1M = "";
        low_1M = "";
        high_52W = "";
        low_52W = "";
        outQty = "";
        perOutQty = "";
        engIssuerName = "";
        scIssuerName = "";
        tcIssuerName = "";
    }

    private void createGUI() {
        // betaCoefficient_name = new IQLabel();
        RSI9_name = new IQLabel();

        high_low_1M_name = new IQLabel();
        // high_low_52W_name = new IQLabel();
        issuerName = new IQLabel();
        LPBuyVolumeName = new IQLabel();
        // LPBuyPriceName = new IQLabel(); //Modified by Rocky
        LPSoldVolumeName = new IQLabel();
        // LPSoldPriceName = new IQLabel(); //Modified by Rocky
        perOutQtyName = new IQLabel();
        // SR_RU_Name = new IQLabel();
        unitIssuedName = new IQLabel();

        // betaCoefficient_value = new IQLabel();
        LPBuyVolumeValue = new IQLabel() {
            public void refresh(String fieldID, Object value) {
                // System.out.println("[refresh] fieldID = " + fieldID +
                // ", value = " + value);
                Formatter priceFormatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
                Formatter volumeFormatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);

                if (fieldID.equals(ResManager.getFieldID("LPBuyVolume"))) {
                    LPBuyVolume = volumeFormatter.format(value);
                } else if (fieldID.equals(ResManager.getFieldID("LPBuyPrice"))) {
                    LPBuyPrice = priceFormatter.format(value);
                }
                this.setText(LPBuyVolume + "/" + LPBuyPrice);
            }

        };
        // LPBuyPriceValue = new IQLabel("999.999");
        LPSoldVolumeValue = new IQLabel("999.999") {
            public void refresh(String fieldID, Object value) {
                // System.out.println("[refresh] fieldID = " + fieldID +
                // ", value = " + value);
                Formatter priceFormatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
                Formatter volumeFormatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);

                if (fieldID.equals(ResManager.getFieldID("LPSoldVolume"))) {
                    LPSoldVolume = volumeFormatter.format(value);
                } else if (fieldID.equals(ResManager.getFieldID("LPSoldPrice"))) {//
                    LPSoldPrice = priceFormatter.format(value);
                }
                this.setText(LPSoldVolume + "/" + LPSoldPrice);
            }
        };
        // LPSoldPriceValue = new IQLabel("999.999");
        SR_RU_Value = new IQLabel("9999");
        unitIssuedValue = new IQLabel("9999");
        RSI9_value = new IQLabel();
        
        high_low_1M_value = new IQLabel("999.999 - 999.999") {
            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("1mthHigh"))) {
                    high_1M = this.formatter.format(value);
                } else if (fieldID.equals(ResManager.getFieldID("1mthLow"))) {
                    low_1M = this.formatter.format(value);
                }
                this.setText(low_1M + "-" + high_1M);
            }
        };
        
        issuerValue = new IQLabel() {
            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("IssuerShortEnName"))) {
                    engIssuerName = this.formatter.format(value);
                    if (ResManager.getLanguage() == ResManager.ENG) {
                        this.setText(engIssuerName);
                    }
                } else if (fieldID.equals(ResManager.getFieldID("IssuerShortScName"))) {
                    scIssuerName = this.formatter.format(value);
                    if (ResManager.getLanguage() == ResManager.SC) {
                        this.setText(scIssuerName);
                    }
                } else if (fieldID.equals(ResManager.getFieldID("IssuerShortTcName"))) {
                    tcIssuerName = this.formatter.format(value);
                    if (ResManager.getLanguage() == ResManager.TC) {
                        this.setText(tcIssuerName);
                    }
                }
            }
        };
        perOutQtyValue = new IQLabel("999(99.99%)") {
            Formatter outQtyFormatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
            Formatter perOutQtyFormatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_P_SIGN);

            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("outstandingQuantity"))) {
                    outQty = outQtyFormatter.format(value);
                } else if (fieldID.equals(ResManager.getFieldID("perOutstandingQuantity"))) {
                    perOutQty = perOutQtyFormatter.format(value);
                }
                this.setText(outQty + "(" + perOutQty + ")");
            }
        };

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        RSI9_value.setFormatter(formatter);
        high_low_1M_value.setFormatter(formatter);
        // high_low_52W_value.setFormatter(formatter);
        // LPSoldPriceValue.setFormatter(formatter);
        // LPBuyPriceValue.setFormatter(formatter);
        SR_RU_Value.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
        LPBuyVolumeValue.setFormatter(formatter);
        LPSoldVolumeValue.setFormatter(formatter);

        // formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        // betaCoefficient_value.setFormatter(formatter);
        
        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        issuerValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_COMMA);
        unitIssuedValue.setFormatter(formatter);

        double[] rowSize = new double[8];
        for (int i = 0; i < rowSize.length; i++) {
            // if (i == (rowSize.length - 1)) {
            // rowSize[i] = TableLayoutConstants.FILL;
            // continue;
            // } else {
            // rowSize[i] = 1.0 / rowSize.length;
            // }
            rowSize[i] = TableLayoutConstants.FILL;
        }
        double[][] size = { { 5, TableLayoutConstants.FILL }, rowSize };
        TableLayout tableLayout = new TableLayout(size);

        nameLabelPanel = new JPanel();
        valueLabelPanel = new JPanel();
        nameLabelPanel.setLayout(tableLayout);
        valueLabelPanel.setLayout(tableLayout);

        int col = 1;
        int row = 0;
        String dot = ", ";

        /* add name label */
        nameLabelPanel.add(high_low_1M_name, col + dot + (row++));
        // nameLabelPanel.add(high_low_52W_name, col + dot + (row++));
        nameLabelPanel.add(issuerName, col + dot + (row++));

        nameLabelPanel.add(LPBuyVolumeName, col + dot + (row++));
        // nameLabelPanel.add(LPBuyPriceName, col + dot + (row++));
        nameLabelPanel.add(LPSoldVolumeName, col + dot + (row++));
        // meLabelPanel.add(LPSoldPriceName, col + dot + (row++));
        nameLabelPanel.add(perOutQtyName, col + dot + (row++));

        nameLabelPanel.add(unitIssuedName, col + dot + (row++));
        // nameLabelPanel.add(SR_RU_Name, col + dot + (row++));
        // nameLabelPanel.add(betaCoefficient_name, col + dot + (row++));
        nameLabelPanel.add(RSI9_name, col + dot + (row++));

        /* add value label */
        row = 0;
        valueLabelPanel.add(high_low_1M_value, col + dot + (row++));
        // valueLabelPanel.add(high_low_52W_value, col + dot + (row++));
        valueLabelPanel.add(issuerValue, col + dot + (row++));

        valueLabelPanel.add(LPBuyVolumeValue, col + dot + (row++));
        // valueLabelPanel.add(LPBuyPriceValue, col + dot + (row++));
        valueLabelPanel.add(LPSoldVolumeValue, col + dot + (row++));
        // valueLabelPanel.add(LPSoldPriceValue, col + dot + (row++));
        valueLabelPanel.add(perOutQtyValue, col + dot + (row++));
        valueLabelPanel.add(unitIssuedValue, col + dot + (row++));
        // valueLabelPanel.add(SR_RU_Value, col + dot + (row++));
        // valueLabelPanel.add(betaCoefficient_value, col + dot + (row++));
        valueLabelPanel.add(RSI9_value, col + dot + (row++));

        double[][] layoutSize = new double[][] { { 0.44, TableLayout.FILL }, { TableLayout.FILL } };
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
        // fieldToComponentMap.put(ResManager.getFieldID("S_Beta"), betaCoefficient_value);
        fieldToComponentMap.put(ResManager.getFieldID("S_RSI9"), RSI9_value);

        fieldToComponentMap.put(ResManager.getFieldID("1mthHigh"), high_low_1M_value);
        fieldToComponentMap.put(ResManager.getFieldID("1mthLow"), high_low_1M_value);

        // fieldToComponentMap.put(ResManager.getFieldID("52WkHigh"), high_low_52W_value);
        // fieldToComponentMap.put(ResManager.getFieldID("52WkLow"), high_low_52W_value);

        fieldToComponentMap.put(ResManager.getFieldID("IssuerShortEnName"), issuerValue);
        fieldToComponentMap.put(ResManager.getFieldID("IssuerShortScName"), issuerValue);
        fieldToComponentMap.put(ResManager.getFieldID("IssuerShortTcName"), issuerValue);

        fieldToComponentMap.put(ResManager.getFieldID("LPBuyVolume"), LPBuyVolumeValue);
        fieldToComponentMap.put(ResManager.getFieldID("LPBuyPrice"), LPBuyVolumeValue);// modified by Rocky
        fieldToComponentMap.put(ResManager.getFieldID("LPSoldVolume"), LPSoldVolumeValue);
        fieldToComponentMap.put(ResManager.getFieldID("LPSoldPrice"), LPSoldVolumeValue);// Modified by Rocky
        fieldToComponentMap.put(ResManager.getFieldID("outstandingQuantity"), perOutQtyValue);
        fieldToComponentMap.put(ResManager.getFieldID("perOutstandingQuantity"), perOutQtyValue);
        fieldToComponentMap.put(ResManager.getFieldID("SR_RU"), SR_RU_Value);
        fieldToComponentMap.put(ResManager.getFieldID("unitsIssued"), unitIssuedValue);
        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("ColNameColor");
        Color textLinkColor = ResManager.getColor("TextLinkColor");
        Color askTextColor = ResManager.getColor("AskTextColor");

        nameLabelPanel.setBackground(valueBGColor);
        valueLabelPanel.setBackground(valueBGColor);

        // betaCoefficient_name.setForeground(textColor);
        RSI9_name.setForeground(textColor);
        high_low_1M_name.setForeground(textColor);
        // high_low_52W_name.setForeground(textColor);
        issuerName.setForeground(textColor);
        LPBuyVolumeName.setForeground(textColor);
        // LPBuyPriceName.setForeground(textColor);
        LPSoldVolumeName.setForeground(textColor);
        // LPSoldPriceName.setForeground(textColor);
        perOutQtyName.setForeground(textColor);
        // SR_RU_Name.setForeground(textColor);
        unitIssuedName.setForeground(textColor);

        // betaCoefficient_value.setForeground(textColor);
        RSI9_value.setForeground(textColor);
        high_low_1M_value.setForeground(textColor);
        // high_low_52W_value.setForeground(textColor);
        issuerValue.setForeground(textColor);
        LPBuyVolumeValue.setForeground(textColor);
        // LPBuyPriceValue.setForeground(textColor);
        LPSoldVolumeValue.setForeground(textColor);
        // LPSoldPriceValue.setForeground(textColor);
        perOutQtyValue.setForeground(textColor);
        SR_RU_Value.setForeground(textColor);
        unitIssuedValue.setForeground(textColor);

        this.setIcon();
    }

    private void setIcon() {
//        moreIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_01);
//        betaCoefficient_name.setIcon(moreIcon);
//        RSI_name14_name.setIcon(moreIcon);
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("AnalyticalDataFieldNameFont");
        Font valueFont = ResManager.getFont("FieldValueFont");

        // betaCoefficient_name.setBaseFont(nameFont);
        RSI9_name.setBaseFont(nameFont);
        high_low_1M_name.setBaseFont(nameFont);
        // high_low_52W_name.setBaseFont(nameFont);
        issuerName.setBaseFont(nameFont);
        LPBuyVolumeName.setBaseFont(nameFont);
        // LPBuyPriceName.setBaseFont(nameFont);
        LPSoldVolumeName.setBaseFont(nameFont);
        // LPSoldPriceName.setBaseFont(nameFont);
        perOutQtyName.setBaseFont(nameFont);
        // SR_RU_Name.setBaseFont(nameFont);
        unitIssuedName.setBaseFont(nameFont);

        // betaCoefficient_value.setBaseFont(valueFont);
        RSI9_value.setBaseFont(valueFont);
        high_low_1M_value.setBaseFont(valueFont);
        // high_low_52W_value.setBaseFont(valueFont);
        // issuerValue.setBaseFont(nameFont);
        issuerValue.setBaseFont((ResManager.getLanguage() == ResManager.ENG) ? valueFont : nameFont);
        LPBuyVolumeValue.setBaseFont(valueFont);
        // LPBuyPriceValue.setBaseFont(valueFont);
        LPSoldVolumeValue.setBaseFont(valueFont);
        // LPSoldPriceValue.setBaseFont(valueFont);
        perOutQtyValue.setBaseFont(valueFont);
        SR_RU_Value.setBaseFont(valueFont);
        unitIssuedValue.setBaseFont(valueFont);
    }

    public void setText() {
        // betaCoefficient_name.setText(ResManager.getText("SingleQuoteScreen.BetaCoefficient"));
        RSI9_name.setText(ResManager.getText("SingleQuoteScreen.RSI_name9"));
        high_low_1M_name.setText(ResManager.getText("SingleQuoteScreen.high_low_1M_name"));
        // high_low_52W_name.setText(ResManager.getText("SingleQuoteScreen.high_low_52W_name"));
        issuerName.setText(ResManager.getText("SingleQuoteScreen.issuerName"));
        LPBuyVolumeName.setText(ResManager.getText("SingleQuoteScreen.LPBuyVolumeName"));
        // LPBuyPriceName.setText(ResManager
        // .getText("SingleQuoteScreen.LPBuyPriceName"));
        LPSoldVolumeName.setText(ResManager.getText("SingleQuoteScreen.LPSoldVolumeName"));
        // LPSoldPriceName.setText(ResManager
        // .getText("SingleQuoteScreen.LPSoldPriceName"));
        perOutQtyName.setText(ResManager.getText("SingleQuoteScreen.perOutQtyName"));
        // SR_RU_Name.setText(ResManager.getText("SingleQuoteScreen.SR_RU_Name"));
        unitIssuedName.setText(ResManager.getText("SingleQuoteScreen.unitsIssuedName"));
    }
}
