package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;

import javax.swing.JPanel;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.RefreshableObj;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel4FontFactor;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;

/**
 * This panel display CBBC calculate data.
 * 
 * @author IQ team
 */
public class CalculateDataPanel_CBBC extends IQPanel {
    /* name-labels */
    private IQLabel4FontFactor exercisePriceName;
    private IQLabel4FontFactor callPriceName;
    private IQLabel4FontFactor chgToCallPriceName;
    private IQLabel4FontFactor perToCallPriceName;
    private IQLabel4FontFactor gearingRatioName;
    private IQLabel4FontFactor percentPremiumName;
    // private IQLabel4FontFactor flucName;
    // private IQLabel4FontFactor wtAvgName;
    private IQLabel4FontFactor availableTrandingDayName;
    private IQLabel4FontFactor lastTrandingDayName;
    private IQLabel4FontFactor expiryDateName;
    private IQLabel4FontFactor entitlementRatioName;
    // private IQLabel4FontFactor underlyingNameName;
    private IQLabel4FontFactor underlyingNominalName;
    private IQLabel4FontFactor underlyingPerChgName;

    /* value-labels */
    private IQLabel4FontFactor exercisePriceValue;
    private IQLabel4FontFactor callPriceValue;
    private IQLabel4FontFactor chgToCallPriceValue;
    private IQLabel4FontFactor perToCallPriceValue;
    private IQLabel4FontFactor gearingRatioValue;
    private IQLabel4FontFactor percentPremiumValue;
    // private IQLabel4FontFactor flucValue;
    // private IQLabel4FontFactor wtAvgValue;
    private IQLabel4FontFactor availableTrandingDayValue;
    private IQLabel4FontFactor lastTrandingDayValue;
    private IQLabel4FontFactor expiryDateValue;
    private IQLabel4FontFactor entitlementRatioValue;
    // private IQLabel4FontFactor underlyingNameValue;
    private IQLabel4FontFactor underlyingNominalValue;
    private IQLabel4FontFactor underlyingPerChgValue;

    private RefreshableObj calledRefreshableObj;
    private boolean hasCalled = true;

    private SimpleDateFormat srcLastTranDayDateFormat = new SimpleDateFormat("dd/MM/yy");
    private SimpleDateFormat srcExpiryDateFormat = new SimpleDateFormat("MM/dd/yy");
    private SimpleDateFormat desDateFormat = new SimpleDateFormat("dd/MM/yyyy");

    private Color priceUpColor = null;
    private Color priceDnColor = null;
    private Color unchangeColor = null;

    private JPanel nameLabelPanel;
    private JPanel valueLabelPanel;
    private UnderlyingPanel underlyingPanel;

    private Font valueFont;
    private Font nameFont;

    public void regFieldsToScreen(boolean bSubmit) {
        underlyingPanel.regFieldsToScreen(bSubmit);
        super.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        underlyingPanel.unRegFieldsToScreen(bSubmit);
        super.unRegFieldsToScreen(bSubmit);
    }

    public CalculateDataPanel_CBBC(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    @Override
    public void clearData() {
        exercisePriceValue.setText("");
        callPriceValue.setText("");
        chgToCallPriceValue.setText("");
        perToCallPriceValue.setText("");
        gearingRatioValue.setText("");
        percentPremiumValue.setText("");
        // flucValue.setText("");
        // wtAvgValue.setText("");
        availableTrandingDayValue.setText("");
        expiryDateValue.setText("");
        lastTrandingDayValue.setText("");
        entitlementRatioValue.setText("");
        underlyingPanel.clearData();

        hasCalled = false;
        this.setCalledStatus(hasCalled);
    }

    private void setCalledStatus(boolean hasCalled) {
        if (hasCalled) {
            chgToCallPriceValue.setBaseFont((ResManager.getLanguage() == ResManager.ENG) ? valueFont : nameFont);
            chgToCallPriceValue.setText(ResManager.getText("SingleQuoteScreen.HasCalled"));
        } else {
            chgToCallPriceValue.setBaseFont(valueFont);
        }
    }

    private void createGUI() {
        createNameLabels();
        createValueLabels();
        underlyingPanel = new UnderlyingPanel(this.screen);

        nameLabelPanel = new JPanel();
        valueLabelPanel = new JPanel();

        double[] rowSize = new double[12];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == (rowSize.length - 1)) {
                rowSize[i] = TableLayoutConstants.FILL;
                continue;
            } else {
                rowSize[i] = 1.0 / rowSize.length;
            }
        }
        double[][] size = { { 5, TableLayoutConstants.FILL }, rowSize };
        TableLayout tableLayout = new TableLayout(size);
        nameLabelPanel.setLayout(tableLayout);
        valueLabelPanel.setLayout(tableLayout);

        int col = 1;
        int row = 0;
        String dot = ", ";

        /* add name label */
        nameLabelPanel.add(exercisePriceName, col + dot + (row++));
        nameLabelPanel.add(callPriceName, col + dot + (row++));
        nameLabelPanel.add(chgToCallPriceName, col + dot + (row++));
        nameLabelPanel.add(perToCallPriceName, col + dot + (row++));
        nameLabelPanel.add(gearingRatioName, col + dot + (row++));
        nameLabelPanel.add(percentPremiumName, col + dot + (row++));
        // nameLabelPanel.add(flucName, col + dot + (row++));
        // nameLabelPanel.add(wtAvgName, col + dot + (row++));
        nameLabelPanel.add(availableTrandingDayName, col + dot + (row++));
        nameLabelPanel.add(lastTrandingDayName, col + dot + (row++));
        nameLabelPanel.add(expiryDateName, col + dot + (row++));
        nameLabelPanel.add(entitlementRatioName, col + dot + (row++));
        // nameLabelPanel.add(underlyingNameName, col + dot + (row++));
        nameLabelPanel.add(underlyingNominalName, col + dot + (row++));
        nameLabelPanel.add(underlyingPerChgName, col + dot + (row++));

        /* add value label */

        col = 1;
        row = 0;
        valueLabelPanel.add(exercisePriceValue, col + dot + (row++));
        valueLabelPanel.add(callPriceValue, col + dot + (row++));
        valueLabelPanel.add(chgToCallPriceValue, col + dot + (row++));
        valueLabelPanel.add(perToCallPriceValue, col + dot + (row++));
        valueLabelPanel.add(gearingRatioValue, col + dot + (row++));
        valueLabelPanel.add(percentPremiumValue, col + dot + (row++));
        // valueLabelPanel.add(flucValue, col + dot + (row++));
        // valueLabelPanel.add(wtAvgValue, col + dot + (row++));
        valueLabelPanel.add(availableTrandingDayValue, col + dot + (row++));
        valueLabelPanel.add(lastTrandingDayValue, col + dot + (row++));
        valueLabelPanel.add(expiryDateValue, col + dot + (row++));
        valueLabelPanel.add(entitlementRatioValue, col + dot + (row++));
        // valueLabelPanel.add(underlyingNameValue, col + dot + (row++));
        valueLabelPanel.add(underlyingNominalValue, col + dot + (row++));
        valueLabelPanel.add(underlyingPerChgValue, col + dot + (row++));

        setLayout(new TableLayout(new double[][] { { 0.5, TableLayoutConstants.FILL }, { TableLayoutConstants.FILL } }));
        this.add(nameLabelPanel, "0, 0");
        this.add(valueLabelPanel, "1, 0");
    }

    private void createNameLabels() {
        exercisePriceName = new IQLabel4FontFactor();
        callPriceName = new IQLabel4FontFactor();
        chgToCallPriceName = new IQLabel4FontFactor();
        perToCallPriceName = new IQLabel4FontFactor();
        gearingRatioName = new IQLabel4FontFactor();
        percentPremiumName = new IQLabel4FontFactor();
        // flucName = new IQLabel4FontFactor();
        // wtAvgName = new IQLabel4FontFactor();
        availableTrandingDayName = new IQLabel4FontFactor();
        expiryDateName = new IQLabel4FontFactor();
        lastTrandingDayName = new IQLabel4FontFactor();
        entitlementRatioName = new IQLabel4FontFactor();
        // underlyingNameName = new IQLabel4FontFactor();
        underlyingNominalName = new IQLabel4FontFactor();
        underlyingPerChgName = new IQLabel4FontFactor();
    }

    private void createValueLabels() {
        exercisePriceValue = new IQLabel4FontFactor();
        callPriceValue = new IQLabel4FontFactor();
        chgToCallPriceValue = new IQLabel4FontFactor();
        perToCallPriceValue = new IQLabel4FontFactor();
        gearingRatioValue = new IQLabel4FontFactor();
        percentPremiumValue = new IQLabel4FontFactor();
        // flucValue = new IQLabel4FontFactor() {
        // @Override
        // public void refresh(String fieldID, Object value) {
        // if (value != null) {
        // super.refresh(fieldID, ((FluctuationStruct) value).getFluctuation());
        // }
        // }
        // };
        // wtAvgValue = new IQLabel4FontFactor();
        availableTrandingDayValue = new IQLabel4FontFactor();
        expiryDateValue = new IQLabel4FontFactor() {
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                String expiryDate = "";
                try {
                    expiryDate = desDateFormat.format(srcExpiryDateFormat.parse(formatter.format(value)));
                } catch (ParseException e) {
                    System.out.println("ExpiryDate format err ! ");
                    // e.printStackTrace();
                }
                this.setText(expiryDate);
            }
        };
        lastTrandingDayValue = new IQLabel4FontFactor() {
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
        entitlementRatioValue = new IQLabel4FontFactor();
        // underlyingNameValue = new IQLabel4FontFactor()
        // {
        // Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        //
        // @Override
        // public void refresh(String fieldID, Object value)
        // {
        // String underlyingCode = formatter.format(value);
        // if ((underlyingCode != null) && (underlyingCode.trim().length() > 0))
        // {
        // int pos = underlyingCode.indexOf('.');
        // if (pos >= 0)
        // {
        // underlyingCode = underlyingCode.substring(pos + 1);
        // }
        // this.setText(underlyingCode);
        // }
        // }
        // };
        // underlyingNameValue.addMouseListener(new HandCursorLabelMouseListener(true)
        // {
        // @Override
        // public void mouseClicked(MouseEvent e)
        // {
        // if (e.getClickCount() >= 2)
        // {
        // if (!isEmpty(e))
        // {
        // String underlyingCode = getText(e);
        // if (Util.validateCode(underlyingCode))
        // {
        // // System.out.println("Click underlyingCode = " + underlyingCode);
        // // TODO
        // IQController.getInstance().userPressedMenuitem(IQClient.SINGLE_QUOTE_ID,
        // IQController.putCode(IQClient.SINGLE_QUOTE_ID, underlyingCode));
        // }
        // }
        // }
        // }
        //
        // public void mouseEntered(MouseEvent e)
        // {
        // if (!isEmpty(e))
        // {
        // String underlyingCode = getText(e);
        // if (Util.validateCode(underlyingCode))
        // {
        // underlyingNameValue.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // }
        // }
        // }
        // });
        underlyingNominalValue = new IQLabel4FontFactor();
        underlyingPerChgValue = new IQLabel4FontFactor() {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);

                Double perChange = (Double) value;
                if (perChange != null) {
                    if (perChange > 0) {
                        underlyingNominalValue.setForeground(priceUpColor);
                    } else if (perChange < 0) {
                        underlyingNominalValue.setForeground(priceDnColor);
                    } else {
                        underlyingNominalValue.setForeground(unchangeColor);
                    }
                }
            }
        };

        chgToCallPriceValue = new IQLabel4FontFactor() {
            @Override
            public void refresh(String fieldID, Object value) {
                if (!hasCalled) {
                    super.refresh(fieldID, value);
                }
            }
        };
        calledRefreshableObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                if (value != null) {
                    Long called = (Long) value;
                    if (called != null) {
                        // TODO
                        called = called % 2;

                        if (called == 0) {
                            hasCalled = false;
                        } else if (called == 1) {
                            hasCalled = true;
                        }
                        setCalledStatus(hasCalled);
                    }
                }
            }
        };

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        exercisePriceValue.setFormatter(formatter);
        callPriceValue.setFormatter(formatter);
        chgToCallPriceValue.setFormatter(formatter);
        perToCallPriceValue.setFormatter(formatter);
        gearingRatioValue.setFormatter(formatter);
        // wtAvgValue.setFormatter(formatter);
        entitlementRatioValue.setFormatter(formatter);
        underlyingNominalValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PN_SIGN);
        percentPremiumValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITHOUT_SIGN);
        // flucValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);
        underlyingPerChgValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        availableTrandingDayValue.setFormatter(formatter);
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("exercsePrice"), exercisePriceValue);
        fieldToComponentMap.put(ResManager.getFieldID("callPrice"), callPriceValue);
        fieldToComponentMap.put(ResManager.getFieldID("ChgToCallPrice"), chgToCallPriceValue);
        fieldToComponentMap.put(ResManager.getFieldID("PerChgToCallPrice"), perToCallPriceValue);
        fieldToComponentMap.put(ResManager.getFieldID("gearingRatio"), gearingRatioValue);
        fieldToComponentMap.put(ResManager.getFieldID("perPremium"), percentPremiumValue);
        // fieldToComponentMap.put(ResManager.getFieldID("Fluctuation"), flucValue);
        // fieldToComponentMap.put(ResManager.getFieldID("weightedAverage"), wtAvgValue);
        fieldToComponentMap.put(ResManager.getFieldID("availableTradingDay"), availableTrandingDayValue);
        fieldToComponentMap.put(ResManager.getFieldID("lastTradingDate"), lastTrandingDayValue);
        fieldToComponentMap.put(ResManager.getFieldID("expiryDate"), expiryDateValue);
        fieldToComponentMap.put(ResManager.getFieldID("entitlementRatio"), entitlementRatioValue);
        fieldToComponentMap.put(ResManager.getFieldID("Called"), calledRefreshableObj);
        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color captionBGColor = ResManager.getColor("CaptionBGColor");
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("TextColor");
        priceUpColor = ResManager.getColor(StaticConst.COLOR_UP);
        priceDnColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        unchangeColor = ResManager.getColor("TextColor");

        nameLabelPanel.setBackground(captionBGColor);
        valueLabelPanel.setBackground(valueBGColor);

        exercisePriceName.setForeground(textColor);
        callPriceName.setForeground(textColor);
        chgToCallPriceName.setForeground(textColor);
        perToCallPriceName.setForeground(textColor);
        gearingRatioName.setForeground(textColor);
        percentPremiumName.setForeground(textColor);
        // flucName.setForeground(textColor);
        // wtAvgName.setForeground(textColor);
        availableTrandingDayName.setForeground(textColor);
        lastTrandingDayName.setForeground(textColor);
        expiryDateName.setForeground(textColor);
        entitlementRatioName.setForeground(textColor);
        // underlyingNameName.setForeground(textColor);
        underlyingNominalName.setForeground(textColor);
        underlyingPerChgName.setForeground(textColor);

        exercisePriceValue.setForeground(textColor);
        callPriceValue.setForeground(textColor);
        chgToCallPriceValue.setForeground(textColor);
        perToCallPriceValue.setForeground(textColor);
        gearingRatioValue.setForeground(textColor);
        percentPremiumValue.setForeground(textColor);
        // flucValue.setForeground(textColor);
        // wtAvgValue.setForeground(textColor);
        availableTrandingDayValue.setForeground(textColor);
        lastTrandingDayValue.setForeground(textColor);
        expiryDateValue.setForeground(textColor);
        entitlementRatioValue.setForeground(textColor);
        // underlyingNameValue.setForeground(textLinkColor);
        underlyingNominalValue.setForeground(priceUpColor);
        underlyingPerChgValue.setForeground(textColor);
    }

    public void setFont() {
        nameFont = ResManager.getFont("FieldNameFont");
        valueFont = ResManager.getFont("LargeValueFontForSQ");

        /* set font for name-label */
        exercisePriceName.setBaseFont(nameFont);
        callPriceName.setBaseFont(nameFont);
        chgToCallPriceName.setBaseFont(nameFont);
        perToCallPriceName.setBaseFont(nameFont);
        gearingRatioName.setBaseFont(nameFont);
        percentPremiumName.setBaseFont(nameFont);
        // flucName.setBaseFont(nameFont);
        // wtAvgName.setBaseFont(nameFont);
        availableTrandingDayName.setBaseFont(nameFont);
        expiryDateName.setBaseFont(nameFont);
        lastTrandingDayName.setBaseFont(nameFont);
        entitlementRatioName.setBaseFont(nameFont);
        // underlyingNameName.setBaseFont(nameFont);
        underlyingNominalName.setBaseFont(nameFont);
        underlyingPerChgName.setBaseFont(nameFont);

        /* set font for value-label */
        exercisePriceValue.setBaseFont(valueFont);
        callPriceValue.setBaseFont(valueFont);
        chgToCallPriceValue.setBaseFont(valueFont);
        perToCallPriceValue.setBaseFont(valueFont);
        gearingRatioValue.setBaseFont(valueFont);
        percentPremiumValue.setBaseFont(valueFont);
        // flucValue.setBaseFont(valueFont);
        // wtAvgValue.setBaseFont(valueFont);
        availableTrandingDayValue.setBaseFont(valueFont);
        expiryDateValue.setBaseFont(valueFont);
        lastTrandingDayValue.setBaseFont(valueFont);
        entitlementRatioValue.setBaseFont(valueFont);
        // underlyingNameValue.setBaseFont(nameFont);
        // underlyingNameValue.setBaseFont(valueFont);
        underlyingNominalValue.setBaseFont(valueFont);
        underlyingPerChgValue.setBaseFont(valueFont);
    }

    public void setText() {
        exercisePriceName.setText(ResManager.getText("SingleQuoteScreen.exercisePriceName"));
        callPriceName.setText(ResManager.getText("SingleQuoteScreen.callPriceName"));
        chgToCallPriceName.setText(ResManager.getText("SingleQuoteScreen.chgToCallPriceName"));
        perToCallPriceName.setText(ResManager.getText("SingleQuoteScreen.perToCallPriceName"));
        gearingRatioName.setText(ResManager.getText("SingleQuoteScreen.gearingRatioName"));
        percentPremiumName.setText(ResManager.getText("SingleQuoteScreen.percentPremiumName"));
        // flucName.setText(ResManager.getText("SingleQuoteScreen.flucName"));
        // wtAvgName.setText(ResManager.getText("SingleQuoteScreen.wtAvgName"));
        availableTrandingDayName.setText(ResManager.getText("SingleQuoteScreen.availableTrandingDayName"));
        expiryDateName.setText(ResManager.getText("SingleQuoteScreen.expiryDateName"));
        lastTrandingDayName.setText(ResManager.getText("SingleQuoteScreen.lastTrandingDayName"));
        entitlementRatioName.setText(ResManager.getText("SingleQuoteScreen.entitlementRatioName"));
        // underlyingNameName.setText(ResManager.getText("SingleQuoteScreen.underlyingName"));
        underlyingNominalName.setText(ResManager.getText("SingleQuoteScreen.UnderlyingPriceName"));
        underlyingPerChgName.setText(ResManager.getText("SingleQuoteScreen.UnderlyingPercentChgName"));
    }

    public class UnderlyingPanel extends IQPanel {
        public void regFieldsToScreen(boolean bSubmit) {
            this.screen.regFields(this.screen.getUnderlyingCode(), this.getFieldIDs(), this, false);
        }

        public void unRegFieldsToScreen(boolean bSubmit) {
            this.screen.unRegFields(this.screen.getUnderlyingCode(), this.getFieldIDs(), this, false);
        }

        UnderlyingPanel(Screen screen) {
            this.screen = screen;
            this.mappingFieldToComponent();
        }

        @Override
        public void clearData() {
            // underlyingNameValue.setText("");
            underlyingNominalValue.setText("");
            underlyingPerChgValue.setText("");
        }

        @Override
        public void mappingFieldToComponent() {
            if (fieldToComponentMap == null) {
                fieldToComponentMap = new HashMap<String, Refreshable>();
            }

            fieldToComponentMap.clear();
            fieldToComponentMap.put(ResManager.getFieldID("nominal"), underlyingNominalValue);
            fieldToComponentMap.put(ResManager.getFieldID("perChange"), underlyingPerChgValue);
            // fieldToComponentMap.put(ResManager.getFieldID("code"), underlyingNameValue);
            this.fieldVector.addAll(fieldToComponentMap.keySet());
        }
    }
}
