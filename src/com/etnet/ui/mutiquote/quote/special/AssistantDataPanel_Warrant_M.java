package com.etnet.ui.mutiquote.quote.special;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;

import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.fieldstruct.FluctuationStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.singlequote.InlineWarrantListener;
import com.etnet.ui.singlequote.InlineWarrantPopup;
import com.etnet.ui.translog.Util;

public class AssistantDataPanel_Warrant_M extends IQPanel {
    private JPanel leftPanel;
    private JPanel rightPanel;
    private UnderlyingPanel underlyingPanel;

    /* name-labels */
    private IQLabel exercisePriceName;
    private IQLabel IV_Name;
    private IQLabel percentMoneynessName;
    private IQLabel effectiveGearingRatioName;
    private IQLabel deltaName;
    private IQLabel percentPremiumName;
    private IQLabel flucName;
    private IQLabel wtAvgName;
    private IQLabel availableTrandingDayName;
    private IQLabel lastTrandingDayName;
    private IQLabel expiryDateName;
    
    // private IQLabel betaCoefficient_name;
    private IQLabel RSI9_name;
    private IQLabel high_low_1M_name;
    private IQLabel high_low_52W_name;
    private IQLabel underlyingNameName;
    private IQLabel underlyingNominalName;
    private IQLabel entitlementRatioName;
    private IQLabel issuerName;
    private IQLabel LPBuyVolumeName;
    private IQLabel LPSoldVolumeName;
    private IQLabel perOutQtyName;

    /* value-labels */
    private IQLabel exercisePriceValue;
    private IQLabel IV_Value;
    private IQLabel percentMoneynessValue;
    private IQLabel effectiveGearingRatioValue;
    private IQLabel deltaValue;
    private IQLabel percentPremiumValue;
    private IQLabel flucValue;
    private IQLabel wtAvgValue;
    private IQLabel availableTrandingDayValue;
    private IQLabel lastTrandingDayValue;
    private IQLabel expiryDateValue;
    
    // private IQLabel betaCoefficient_value;
    private IQLabel RSI9_value;
    private IQLabel high_low_1M_value;
    private IQLabel high_low_52W_value;
    private IQLabel underlyingNameValue;
    private IQLabel underlyingNominalValue;
    private IQLabel entitlementRatioValue;
    private IQLabel issuerValue;
    private IQLabel LPBuyVolumeValue;
    private IQLabel LPSoldVolumeValue;
    private IQLabel perOutQtyValue;

    private SimpleDateFormat srcLastTranDayDateFormat = new SimpleDateFormat("dd/MM/yy");
    private SimpleDateFormat srcExpiryDateFormat = new SimpleDateFormat("MM/dd/yy");
    private SimpleDateFormat desDateFormat = new SimpleDateFormat("dd/MM/yyyy");

    private String modalPoint = "";
    private String modalCount = "";
    private String activeRangeHigh = "";
    private String activeRangeLow = "";
    private String high_1M = "";
    private String low_1M = "";
    private String high_52W = "";
    private String low_52W = "";
    private String outQty = "";
    private String perOutQty = "";
    private String underlyNominal = "";
    private String underlyPerChg = "";

    private String lpBuyVolume = "";
    private String lpBuyprice = "";
    private String lpSoldVolume = "";
    private String lpSoldprice = "";

    private String engIssuerName = "";
    private String scIssuerName = "";
    private String tcIssuerName = "";

    private Color priceUpColor = null;
    private Color priceDnColor = null;
    private Color unchangeColor = null;

    private IQLabel upperStrikeName;
    private IQLabel lowerStrikeName;
    private IQLabel distanceToUpperName;
    private IQLabel distanceToLowerName;
    private IQLabel potentialReturnName;
    private IQLabel distanceToStrikeName;
    private InlineWarrantListener limitStrikeListener;
    
    private IQLabel upperStrikeValue;
    private IQLabel lowerStrikeValue;
    private IQLabel distanceToUpperValue;
    private IQLabel distanceToLowerValue;
    private IQLabel potentialReturnValue;
    private IQLabel distanceToStrikeValue;
    private JPanel  stricePricePanel = new JPanel();
    
    private Double distanceToUpperOrgnialValue = null; 
    private Double distanceToLowerOrgnialValue = null;
    
//    private ImageIcon moreIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_01);

    public void regFieldsToScreen(boolean bSubmit) {
        underlyingPanel.regFieldsToScreen(bSubmit);
        super.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        underlyingPanel.unRegFieldsToScreen(bSubmit);
        super.unRegFieldsToScreen(bSubmit);
    }

    public AssistantDataPanel_Warrant_M(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    private void createGUI() {
        this.createNameLabels();
        this.createValueLabels();

        leftPanel = new JPanel();
        rightPanel = new JPanel();
        underlyingPanel = new UnderlyingPanel(this.screen);

        boolean isInlineWarrant = false;
        this.changeLayout(isInlineWarrant);
        
    }
    
    public void changeLayout(boolean isInlineWarrant) {
    	this.removeAll();
    	this.leftPanel.removeAll();
    	this.rightPanel.removeAll();
    	
        double[] rowSize = new double[11];
        for (int i = 0; i < rowSize.length; i++) {
            rowSize[i] = TableLayout.FILL;
        }
        
        leftPanel.setLayout(new TableLayout(new double[][] { { 5, 0.6, TableLayout.FILL, 5 }, rowSize }));
        rightPanel.setLayout(new TableLayout(new double[][] { { 5, 0.45, TableLayout.FILL, 5 }, rowSize }));

        int col = 1;
        int row = 0;
        String dot = ", ";
        if(isInlineWarrant) {
        	leftPanel.add(upperStrikeName, col + dot + (row++));
        	leftPanel.add(lowerStrikeName, col + dot + (row++));
        	leftPanel.add(distanceToUpperName, col + dot + (row++));
	        
        	leftPanel.add(distanceToLowerName, col + dot + (row++));
        	leftPanel.add(potentialReturnName, col + dot + (row++));
        	leftPanel.add(distanceToStrikeName, col + dot + (row++));
        	
        } else {
	        leftPanel.add(exercisePriceName, col + dot + (row++));
	        leftPanel.add(IV_Name, col + dot + (row++));
	        leftPanel.add(percentMoneynessName, col + dot + (row++));
	        leftPanel.add(effectiveGearingRatioName, col + dot + (row++));
	        leftPanel.add(deltaName, col + dot + (row++));
	        leftPanel.add(percentPremiumName, col + dot + (row++));
        }
        

        
        
        leftPanel.add(flucName, col + dot + (row++));
        leftPanel.add(wtAvgName, col + dot + (row++));
        leftPanel.add(availableTrandingDayName, col + dot + (row++));
        leftPanel.add(lastTrandingDayName, col + dot + (row++));
        leftPanel.add(expiryDateName, col + dot + (row++));

        col = 2;
        row = 0;
        dot = ", ";
        if(isInlineWarrant) {
        	leftPanel.add(upperStrikeValue, col + dot + (row++));
        	leftPanel.add(lowerStrikeValue, col + dot + (row++));
        	leftPanel.add(distanceToUpperValue, col + dot + (row++));
	        
        	leftPanel.add(distanceToLowerValue, col + dot + (row++));
        	leftPanel.add(potentialReturnValue, col + dot + (row++));
        	leftPanel.add(distanceToStrikeValue, col + dot + (row++));
        	
        } else {
	        leftPanel.add(exercisePriceValue, col + dot + (row++));
	        leftPanel.add(IV_Value, col + dot + (row++));
	        leftPanel.add(percentMoneynessValue, col + dot + (row++));
	        leftPanel.add(effectiveGearingRatioValue, col + dot + (row++));
	        leftPanel.add(deltaValue, col + dot + (row++));
	        leftPanel.add(percentPremiumValue, col + dot + (row++));
        }
        leftPanel.add(flucValue, col + dot + (row++));
        leftPanel.add(wtAvgValue, col + dot + (row++));
        leftPanel.add(availableTrandingDayValue, col + dot + (row++));
        leftPanel.add(lastTrandingDayValue, col + dot + (row++));
        leftPanel.add(expiryDateValue, col + dot + (row++));
        
        // this.setColor();
        stricePricePanel.setVisible(false);
        if(isInlineWarrant) {
        	stricePricePanel.setVisible(true);
        	leftPanel.add(stricePricePanel,"0,0,3,1");
	        
	        double[][] size4StricePricePanel = { {  5, 0.6, TableLayout.FILL, 5  },
	        		{TableLayout.FILL, TableLayout.FILL} };
	        
	        TableLayout tableLayout4StricePricePanel = new TableLayout(size4StricePricePanel);
	        stricePricePanel.setLayout(tableLayout4StricePricePanel);
	        
	        col = 1;
	        row = 0;
	        stricePricePanel.add(upperStrikeName, col + dot + (row++));
	        stricePricePanel.add(lowerStrikeName, col + dot + (row++));
	
	        col = 2;
	        row = 0;
	        stricePricePanel.add(upperStrikeValue, col + dot + (row++));
	        stricePricePanel.add(lowerStrikeValue, col + dot + (row++));
	        
        }
        
//					----right panel-----------        
        col = 1;
        row = 0;
        dot = ", ";
        rightPanel.add(high_low_1M_name, col + dot + (row++));
        rightPanel.add(high_low_52W_name, col + dot + (row++));
        rightPanel.add(underlyingNameName, col + dot + (row++));
        rightPanel.add(underlyingNominalName, col + dot + (row++));
        rightPanel.add(entitlementRatioName, col + dot + (row++));
        rightPanel.add(issuerName, col + dot + (row++));
        rightPanel.add(LPBuyVolumeName, col + dot + (row++));
        rightPanel.add(LPSoldVolumeName, col + dot + (row++));
        rightPanel.add(perOutQtyName, col + dot + (row++));
        // rightPanel.add(betaCoefficient_name, col + dot + (row++));
        rightPanel.add(RSI9_name, col + dot + (row++));

        col = 2;
        row = 0;
        dot = ", ";

        rightPanel.add(high_low_1M_value, col + dot + (row++));
        rightPanel.add(high_low_52W_value, col + dot + (row++));
        rightPanel.add(underlyingNameValue, col + dot + (row++));
        rightPanel.add(underlyingNominalValue, col + dot + (row++));
        rightPanel.add(entitlementRatioValue, col + dot + (row++));
        rightPanel.add(issuerValue, col + dot + (row++));
        rightPanel.add(LPBuyVolumeValue, col + dot + (row++));
        rightPanel.add(LPSoldVolumeValue, col + dot + (row++));
        rightPanel.add(perOutQtyValue, col + dot + (row++));
        // rightPanel.add(betaCoefficient_value, col + dot + (row++));
        rightPanel.add(RSI9_value, col + dot + (row++));
        
        this.setLayout(new TableLayout(new double[][] { { 0.43, 1, TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(leftPanel, "0, 0");
        this.add(rightPanel, "2, 0");

    }
    
    private void createNameLabels() {
        exercisePriceName = new IQLabel();
        IV_Name = new IQLabel();
        deltaName = new IQLabel();
        effectiveGearingRatioName = new IQLabel();
        percentPremiumName = new IQLabel();
        flucName = new IQLabel();
        wtAvgName = new IQLabel();
        availableTrandingDayName = new IQLabel();
        expiryDateName = new IQLabel();
        lastTrandingDayName = new IQLabel();
        entitlementRatioName = new IQLabel();
        percentMoneynessName = new IQLabel();
        underlyingNameName = new IQLabel();
        underlyingNominalName = new IQLabel();

        // betaCoefficient_name = new IQLabel();
        RSI9_name = new IQLabel();

        high_low_1M_name = new IQLabel();
        high_low_52W_name = new IQLabel();
        issuerName = new IQLabel();
        LPBuyVolumeName = new IQLabel();
        LPSoldVolumeName = new IQLabel();
        perOutQtyName = new IQLabel();
        
        upperStrikeName = new IQLabel();
        lowerStrikeName = new IQLabel();
        limitStrikeListener = new InlineWarrantListener(lowerStrikeName);
        
        distanceToUpperName = new IQLabel();
        distanceToLowerName = new IQLabel();
        potentialReturnName = new IQLabel();
        distanceToStrikeName = new IQLabel();
        
        this.stricePricePanel.addMouseListener(limitStrikeListener);
        
    }

    private void createValueLabels() {
        exercisePriceValue = new IQLabel();
        IV_Value = new IQLabel();
        deltaValue = new IQLabel();
        effectiveGearingRatioValue = new IQLabel();
        percentPremiumValue = new IQLabel();
        flucValue = new IQLabel() {
            @Override
            public void refresh(String fieldID, Object value) {
                if (value != null) {
                    super.refresh(fieldID, ((FluctuationStruct) value).getFluctuation());
                }
            }
        };
        wtAvgValue = new IQLabel();
        availableTrandingDayValue = new IQLabel();
        expiryDateValue = new IQLabel() {
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                String expiryDate = "";
                try {
                    expiryDate = desDateFormat.format(srcExpiryDateFormat.parse(formatter.format(value)));
                } catch (ParseException e) {
                    expiryDate = "";
                }
                this.setText(expiryDate);
            }
        };
        lastTrandingDayValue = new IQLabel() {
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                String lastTranDay = "";
                try {
                    lastTranDay = desDateFormat.format(srcLastTranDayDateFormat.parse(formatter.format(value)));
                } catch (ParseException e) {
                    lastTranDay = "";
                }
                this.setText(lastTranDay);
            }
        };
        entitlementRatioValue = new IQLabel();
        underlyingNameValue = new IQLabel() {
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                String underlyingCode = formatter.format(value);
                if ((underlyingCode != null) && (underlyingCode.trim().length() > 0)) {
                    int pos = underlyingCode.indexOf('.');
                    if (pos >= 0) {
                        underlyingCode = underlyingCode.substring(pos + 1);
                    }
                    this.setText(underlyingCode);
                }
            }
        };
        underlyingNameValue.addMouseListener(new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() >= 2) {
                    if (!isEmpty(e)) {
                        String underlyingCode = getText(e);
                        if (Util.validateCode(underlyingCode)) {
                            // IQController.getInstance().userPressedMenuitem(IQClient.SINGLE_QUOTE_ID,
                            // IQController.putCode(IQClient.SINGLE_QUOTE_ID, underlyingCode));
                            screen.changeSecCode(underlyingCode);
                        }
                    }
                }
            }

            public void mouseEntered(MouseEvent e) {
                if (!isEmpty(e)) {
                    String underlyingCode = getText(e);
                    if (Util.validateCode(underlyingCode)) {
                        underlyingNameValue.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    }
                }
            }
        });
        percentMoneynessValue = new IQLabel();
        underlyingNominalValue = new IQLabel("999(99.99%)") {
            Formatter nominalFormatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
            Formatter perChgFormatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);

            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("nominal"))) {
                    underlyNominal = nominalFormatter.format(value);
                } else if (fieldID.equals(ResManager.getFieldID("perChange"))) {
                    underlyPerChg = perChgFormatter.format(value);
                    Double perChange = (Double) value;
                    if (perChange != null) {
                        if (perChange > 0) {
                            this.setForeground(priceUpColor);
                        } else if (perChange < 0) {
                            this.setForeground(priceDnColor);
                        } else {
                            this.setForeground(unchangeColor);
                        }
                    }
                }
                this.setText(underlyNominal + "(" + underlyPerChg + ")");
            }
        };

        
        LPBuyVolumeValue = new IQLabel("999(99.99%)") {
            Formatter volumeFormatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
            Formatter priceFormatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("LPBuyVolume"))) {
                    lpBuyVolume = volumeFormatter.format(value);
                } else if (fieldID.equals(ResManager.getFieldID("LPBuyPrice"))) {
                    lpBuyprice = priceFormatter.format(value);
                }
                this.setText(lpBuyVolume + "(" + lpBuyprice + ")");
            }
        };

        LPSoldVolumeValue = new IQLabel("999(99.99%)") {
            Formatter volumeFormatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
            Formatter priceFormatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("LPSoldVolume"))) {
                    lpSoldVolume = volumeFormatter.format(value);
                } else if (fieldID.equals(ResManager.getFieldID("LPSoldPrice"))) {
                    lpSoldprice = priceFormatter.format(value);
                }
                this.setText(lpSoldVolume + "(" + lpSoldprice + ")");
            }
        };

        // betaCoefficient_value = new IQLabel();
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
        high_low_52W_value = new IQLabel("999.999 - 999.999") {
            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("52WkHigh"))) {
                    high_52W = this.formatter.format(value);
                } else if (fieldID.equals(ResManager.getFieldID("52WkLow"))) {
                    low_52W = this.formatter.format(value);
                }
                this.setText(low_52W + "-" + high_52W);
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
        exercisePriceValue.setFormatter(formatter);
        IV_Value.setFormatter(formatter);
        effectiveGearingRatioValue.setFormatter(formatter);
        deltaValue.setFormatter(formatter);
        wtAvgValue.setFormatter(formatter);
        entitlementRatioValue.setFormatter(formatter);
        RSI9_value.setFormatter(formatter);
        high_low_1M_value.setFormatter(formatter);
        high_low_52W_value.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PN_SIGN);
        percentPremiumValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITHOUT_SIGN);
        flucValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);
        percentMoneynessValue.setFormatter(formatter);

        // sformatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        // betaCoefficient_value.setFormatter(formatter);
        
        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        availableTrandingDayValue.setFormatter(formatter);
        
        issuerValue.setFormatter(formatter);
        
        
        upperStrikeValue = new IQLabel();
        lowerStrikeValue = new IQLabel();
        potentialReturnValue = new IQLabel();
        

        distanceToUpperValue = new IQLabel(){
        	Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
            public void refresh(String fieldID, Object value) {
            	String showText = formatter.format(value);
            	this.setText(showText);
                distanceToUpperOrgnialValue = (Double)value;
                setUpdownColor();
            }
        };
		
        distanceToLowerValue = new IQLabel(){
        	Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
            public void refresh(String fieldID, Object value) {
            	String showText = formatter.format(value);
            	this.setText(showText);
            	distanceToLowerOrgnialValue = (Double)value;
            	setUpdownColor();
            }
        };
        
        distanceToStrikeValue = new IQLabel() {
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_2_DECIMAL);
            String inRange = ResManager.getText("SingleQuoteScreen.InRange");
            String outRange=ResManager.getText("SingleQuoteScreen.OutRange");
            
            @Override
            public void refresh(String fieldID, Object value) {
            	String showText = ""; 
            	if (ResManager.getFieldID("D_StrikeDistanceRate").equals(fieldID)) {
                    if (value != null) {
                        Double dbValue = (Double) value;
                        if(dbValue == 0) {
                            showText = "0"+inRange;
                        }else{
                          showText = formatter.format(value)+outRange;
                        }
                    }
                    
                	this.setText(showText);

                }

        }};
        
        upperStrikeValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));
        lowerStrikeValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));
        distanceToUpperValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));
        distanceToLowerValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));
        potentialReturnValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));

        this.upperStrikeName.addMouseListener(limitStrikeListener);
        this.upperStrikeValue.addMouseListener(limitStrikeListener);
        this.lowerStrikeName.addMouseListener(limitStrikeListener);
        this.lowerStrikeValue.addMouseListener(limitStrikeListener);
    }

    @Override
    public void clearData() {
        exercisePriceValue.setText("");
        IV_Value.setText("");
        deltaValue.setText("");
        effectiveGearingRatioValue.setText("");
        percentPremiumValue.setText("");
        flucValue.setText("");
        wtAvgValue.setText("");
        availableTrandingDayValue.setText("");
        expiryDateValue.setText("");
        lastTrandingDayValue.setText("");
        entitlementRatioValue.setText("");
        percentMoneynessValue.setText("");
        underlyingPanel.clearData();

        // betaCoefficient_value.setText("");
        RSI9_value.setText("");
        high_low_1M_value.setText("");
        high_low_52W_value.setText("");
        issuerValue.setText("");
        LPBuyVolumeValue.setText("");
        LPSoldVolumeValue.setText("");
        perOutQtyValue.setText("");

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
        underlyNominal = "";
        underlyPerChg = "";
        lpBuyVolume = "";
        lpBuyprice = "";
        lpSoldVolume = "";
        lpSoldprice = "";
        engIssuerName = "";
        scIssuerName = "";
        tcIssuerName = "";
        
        upperStrikeValue.setText("");
        lowerStrikeValue.setText("");
        distanceToUpperValue.setText("");
        distanceToLowerValue.setText("");
        potentialReturnValue.setText("");
        distanceToStrikeValue.setText("");
        
        distanceToUpperOrgnialValue = null; 
        distanceToLowerOrgnialValue = null;
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("exercsePrice"), exercisePriceValue);
        fieldToComponentMap.put(ResManager.getFieldID("perIV"), IV_Value);
        fieldToComponentMap.put(ResManager.getFieldID("PerMoneyness"), percentMoneynessValue);
        fieldToComponentMap.put(ResManager.getFieldID("effectiveGearingRatio"), effectiveGearingRatioValue);
        fieldToComponentMap.put(ResManager.getFieldID("delta"), deltaValue);
        fieldToComponentMap.put(ResManager.getFieldID("perPremium"), percentPremiumValue);
        fieldToComponentMap.put(ResManager.getFieldID("Fluctuation"), flucValue);
        fieldToComponentMap.put(ResManager.getFieldID("weightedAverage"), wtAvgValue);
        fieldToComponentMap.put(ResManager.getFieldID("availableTradingDay"), availableTrandingDayValue);
        fieldToComponentMap.put(ResManager.getFieldID("lastTradingDate"), lastTrandingDayValue);
        fieldToComponentMap.put(ResManager.getFieldID("expiryDate"), expiryDateValue);
        fieldToComponentMap.put(ResManager.getFieldID("entitlementRatio"), entitlementRatioValue);
        
        // fieldToComponentMap.put(ResManager.getFieldID("S_Beta"), betaCoefficient_value);
        fieldToComponentMap.put(ResManager.getFieldID("S_RSI9"), RSI9_value);
        
        fieldToComponentMap.put(ResManager.getFieldID("1mthHigh"), high_low_1M_value);
        fieldToComponentMap.put(ResManager.getFieldID("1mthLow"), high_low_1M_value);
        fieldToComponentMap.put(ResManager.getFieldID("52WkHigh"), high_low_52W_value);
        fieldToComponentMap.put(ResManager.getFieldID("52WkLow"), high_low_52W_value);
        fieldToComponentMap.put(ResManager.getFieldID("IssuerShortEnName"), issuerValue);
        fieldToComponentMap.put(ResManager.getFieldID("IssuerShortScName"), issuerValue);
        fieldToComponentMap.put(ResManager.getFieldID("IssuerShortTcName"), issuerValue);
        fieldToComponentMap.put(ResManager.getFieldID("LPBuyVolume"), LPBuyVolumeValue);
        fieldToComponentMap.put(ResManager.getFieldID("LPBuyPrice"), LPBuyVolumeValue);
        fieldToComponentMap.put(ResManager.getFieldID("LPSoldVolume"), LPSoldVolumeValue);
        fieldToComponentMap.put(ResManager.getFieldID("LPSoldPrice"), LPSoldVolumeValue);
        fieldToComponentMap.put(ResManager.getFieldID("outstandingQuantity"), perOutQtyValue);
        fieldToComponentMap.put(ResManager.getFieldID("perOutstandingQuantity"), perOutQtyValue);
		
		fieldToComponentMap.put(ResManager.getFieldID("D_UpperStrikePrice"), upperStrikeValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_LowerStrikePrice"), lowerStrikeValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_UpperStrikeDistance"), distanceToUpperValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_LowerStrikeDistance"), distanceToLowerValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_PotentialReturn"), potentialReturnValue);
        
        
        fieldToComponentMap.put(ResManager.getFieldID("D_StrikeDistanceRate"), distanceToStrikeValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_isInTheRange"), distanceToStrikeValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_StrikeWidth"), distanceToStrikeValue);
		
        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("BigTabbedPanelBgColor");
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("TextColor");
        Color textLinkColor = ResManager.getColor("TextLinkColor");
        Color askTextColor = ResManager.getColor("AskTextColor");
        priceUpColor = ResManager.getColor(StaticConst.COLOR_UP);
        priceDnColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        unchangeColor = ResManager.getColor("TextColor");

        this.setBackground(bgColor);
        leftPanel.setBackground(valueBGColor);
        rightPanel.setBackground(valueBGColor);

        exercisePriceName.setForeground(textColor);
        IV_Name.setForeground(textColor);
        percentMoneynessName.setForeground(textColor);
        effectiveGearingRatioName.setForeground(textColor);
        deltaName.setForeground(textColor);
        percentPremiumName.setForeground(textColor);
        flucName.setForeground(textColor);
        wtAvgName.setForeground(textColor);
        availableTrandingDayName.setForeground(textColor);
        lastTrandingDayName.setForeground(textColor);
        expiryDateName.setForeground(textColor);
        entitlementRatioName.setForeground(textColor);
        underlyingNameName.setForeground(textColor);
        underlyingNominalName.setForeground(textColor);

        exercisePriceValue.setForeground(textColor);
        IV_Value.setForeground(textColor);
        percentMoneynessValue.setForeground(textColor);
        effectiveGearingRatioValue.setForeground(textColor);
        deltaValue.setForeground(textColor);
        percentPremiumValue.setForeground(textColor);
        flucValue.setForeground(textColor);
        wtAvgValue.setForeground(textColor);
        availableTrandingDayValue.setForeground(textColor);
        lastTrandingDayValue.setForeground(textColor);
        expiryDateValue.setForeground(textColor);
        entitlementRatioValue.setForeground(textColor);
        underlyingNameValue.setForeground(textLinkColor);
        underlyingNominalValue.setForeground(textColor);

        // betaCoefficient_name.setForeground(textColor);
        RSI9_name.setForeground(textColor);
        high_low_1M_name.setForeground(textColor);
        high_low_52W_name.setForeground(textColor);
        issuerName.setForeground(textColor);
        LPBuyVolumeName.setForeground(textColor);
        LPSoldVolumeName.setForeground(textColor);
        perOutQtyName.setForeground(textColor);

        // betaCoefficient_value.setForeground(textColor);
        RSI9_value.setForeground(textColor);
        high_low_1M_value.setForeground(textColor);
        high_low_52W_value.setForeground(textColor);
        issuerValue.setForeground(textColor);
        LPBuyVolumeValue.setForeground(textColor);
        LPSoldVolumeValue.setForeground(textColor);
        perOutQtyValue.setForeground(textColor);


        lowerStrikeName.setForeground(textColor);
        distanceToUpperName.setForeground(textColor);
        upperStrikeName.setForeground(textColor);
        distanceToLowerName.setForeground(textColor);
        potentialReturnName.setForeground(textColor);
        distanceToStrikeName.setForeground(textColor);
        
        lowerStrikeValue.setForeground(textColor);
        distanceToUpperValue.setForeground(textColor);
        upperStrikeValue.setForeground(textColor);
        distanceToLowerValue.setForeground(textColor);
        potentialReturnValue.setForeground(textColor);
        distanceToStrikeValue.setForeground(textColor);

		Color strikeTextColor = ResManager.getColor("Strike.textColor");
        lowerStrikeName.setForeground(strikeTextColor);
        upperStrikeName.setForeground(strikeTextColor);
        
        this.setIcon();
        
        
        this.setBackground(bgColor);
        stricePricePanel.setOpaque(false);
        
//        upperStrikeName.setBackground(bgColor);
//        lowerStrikeName.setBackground(bgColor);
//        upperStrikeName.setBackground(bgColor);
//        lowerStrikeName.setBackground(bgColor);
        
        upperStrikeName.setOpaque(false);
        lowerStrikeName.setOpaque(false);
        
        upperStrikeValue.setOpaque(false);
        lowerStrikeValue.setOpaque(false);
        
    }

    private void setIcon() {
    	
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("FieldNameFont");
        // Font valueFont = ResManager.getFont("FieldValueFont");
        Font valueFont = ResManager.getFont("FieldValueMQFont");

        /* set font for name-label */
        exercisePriceName.setBaseFont(nameFont);
        IV_Name.setBaseFont(nameFont);
        deltaName.setBaseFont(nameFont);
        effectiveGearingRatioName.setBaseFont(nameFont);
        percentPremiumName.setBaseFont(nameFont);
        flucName.setBaseFont(nameFont);
        wtAvgName.setBaseFont(nameFont);
        availableTrandingDayName.setBaseFont(nameFont);
        expiryDateName.setBaseFont(nameFont);
        lastTrandingDayName.setBaseFont(nameFont);
        entitlementRatioName.setBaseFont(nameFont);
        percentMoneynessName.setBaseFont(nameFont);
        underlyingNameName.setBaseFont(nameFont);
        underlyingNominalName.setBaseFont(nameFont);

        // betaCoefficient_name.setBaseFont(nameFont);
        RSI9_name.setBaseFont(nameFont);
        high_low_1M_name.setBaseFont(nameFont);
        high_low_52W_name.setBaseFont(nameFont);
        issuerName.setBaseFont(nameFont);
        LPBuyVolumeName.setBaseFont(nameFont);
        LPSoldVolumeName.setBaseFont(nameFont);
        perOutQtyName.setBaseFont(nameFont);

        /* set font for value-label */
        exercisePriceValue.setBaseFont(valueFont);
        IV_Value.setBaseFont(valueFont);
        deltaValue.setBaseFont(valueFont);
        effectiveGearingRatioValue.setBaseFont(valueFont);
        percentPremiumValue.setBaseFont(valueFont);
        flucValue.setBaseFont(valueFont);
        wtAvgValue.setBaseFont(valueFont);
        availableTrandingDayValue.setBaseFont(valueFont);
        expiryDateValue.setBaseFont(valueFont);
        lastTrandingDayValue.setBaseFont(valueFont);
        entitlementRatioValue.setBaseFont(valueFont);
        underlyingNameValue.setBaseFont(valueFont);
        underlyingNominalValue.setBaseFont(valueFont);
        percentMoneynessValue.setBaseFont(valueFont);

        // betaCoefficient_value.setBaseFont(valueFont);
        RSI9_value.setBaseFont(valueFont);
        high_low_1M_value.setBaseFont(valueFont);
        high_low_52W_value.setBaseFont(valueFont);
        issuerValue.setBaseFont((ResManager.getLanguage() == ResManager.ENG) ? valueFont : nameFont);
        LPBuyVolumeValue.setBaseFont(valueFont);
        LPSoldVolumeValue.setBaseFont(valueFont);
        perOutQtyValue.setBaseFont(valueFont);
        
        lowerStrikeName.setBaseFont(nameFont);
        distanceToUpperName.setBaseFont(nameFont);
        upperStrikeName.setBaseFont(nameFont);
        distanceToLowerName.setBaseFont(nameFont);
        potentialReturnName.setBaseFont(nameFont);
        distanceToStrikeName.setBaseFont(nameFont);
        
        lowerStrikeValue.setBaseFont(valueFont);
        distanceToUpperValue.setBaseFont(valueFont);
        upperStrikeValue.setBaseFont(valueFont);
        distanceToLowerValue.setBaseFont(valueFont);
        potentialReturnValue.setBaseFont(valueFont);
        distanceToStrikeValue.setBaseFont(valueFont);
        
    }

    public void setText() {
        exercisePriceName.setText(ResManager.getText("SingleQuoteScreen.exercisePriceName"));
        IV_Name.setText(ResManager.getText("SingleQuoteScreen.IV_Name"));
        percentMoneynessName.setText(ResManager.getText("SingleQuoteScreen.percentMoneynessName"));
        effectiveGearingRatioName.setText(ResManager.getText("MutiQuoteScreen.effectiveGearingName"));
        deltaName.setText(ResManager.getText("SingleQuoteScreen.deltaName"));
        percentPremiumName.setText(ResManager.getText("SingleQuoteScreen.percentPremiumName"));
        flucName.setText(ResManager.getText("SingleQuoteScreen.flucName"));
        wtAvgName.setText(ResManager.getText("SingleQuoteScreen.wtAvgName"));
        availableTrandingDayName.setText(ResManager.getText("SingleQuoteScreen.availableTrandingDayName"));
        lastTrandingDayName.setText(ResManager.getText("MutiQuoteScreen.lastTrandingDayName"));
        expiryDateName.setText(ResManager.getText("SingleQuoteScreen.expiryDateName"));
        
        // betaCoefficient_name.setText(ResManager.getText("SingleQuoteScreen.BetaCoefficient"));
        RSI9_name.setText(ResManager.getText("SingleQuoteScreen.RSI_name9"));
        high_low_1M_name.setText(ResManager.getText("SingleQuoteScreen.high_low_1M_name"));
        high_low_52W_name.setText(ResManager.getText("SingleQuoteScreen.high_low_52W_name"));
        underlyingNameName.setText(ResManager.getText("SingleQuoteScreen.UnderlyingName"));
        underlyingNominalName.setText(ResManager.getText("MutiQuoteScreen.UnderlyNominalPriceName"));
        entitlementRatioName.setText(ResManager.getText("MutiQuoteScreen.EntitlementRatioName"));
        issuerName.setText(ResManager.getText("SingleQuoteScreen.issuerName"));
        LPBuyVolumeName.setText(ResManager.getText("MutiQuoteScreen.LPBuyVolumePriceName"));
        LPSoldVolumeName.setText(ResManager.getText("MutiQuoteScreen.LPSoldVolumePriceName"));
        perOutQtyName.setText(ResManager.getText("SingleQuoteScreen.perOutQtyName"));
        
        upperStrikeName.setText(ResManager.getText("SingleQuoteScreen.UpperStrike"));
        lowerStrikeName.setText(ResManager.getText("SingleQuoteScreen.LowerStrike"));
        distanceToUpperName.setText(ResManager.getText("SingleQuoteScreen.DistanceToUpper"));
        distanceToLowerName.setText(ResManager.getText("SingleQuoteScreen.DistanceToLower"));
        potentialReturnName.setText(ResManager.getText("SingleQuoteScreen.PotentialReturn"));
        distanceToStrikeName.setText(ResManager.getText("SingleQuoteScreen.DistanceToStrike"));
        
    }

    public class UnderlyingPanel extends IQPanel {
        public void regFieldsToScreen(boolean bSubmit) {
            // this.screen.regFields(this.screen.getUnderlyingCode(), this.getFieldIDs(), this, false);
            this.screen.regFields(this.screen.getUnderlyingCode(), this.getFieldIDs(), this, bSubmit);
        }

        public void unRegFieldsToScreen(boolean bSubmit) {
            // this.screen.unRegFields(this.screen.getUnderlyingCode(), this.getFieldIDs(), this, false);
            this.screen.unRegFields(this.screen.getUnderlyingCode(), this.getFieldIDs(), this, bSubmit);
        }

        UnderlyingPanel(Screen screen) {
            this.screen = screen;
            this.mappingFieldToComponent();
        }

        @Override
        public void clearData() {
            underlyingNameValue.setText("");
            underlyingNominalValue.setText("");
        }

        @Override
        public void mappingFieldToComponent() {
            if (fieldToComponentMap == null) {
                fieldToComponentMap = new HashMap<String, Refreshable>();
            }
            fieldToComponentMap.clear();
            fieldToComponentMap.put(ResManager.getFieldID("nominal"), underlyingNominalValue);
            fieldToComponentMap.put(ResManager.getFieldID("perChange"), underlyingNominalValue);
            fieldToComponentMap.put(ResManager.getFieldID("code"), underlyingNameValue);
            
            fieldToComponentMap.put(ResManager.getFieldID("D_UpperStrikePrice"), upperStrikeValue);
            fieldToComponentMap.put(ResManager.getFieldID("D_LowerStrikePrice"), lowerStrikeValue);
            fieldToComponentMap.put(ResManager.getFieldID("D_UpperStrikeDistance"), distanceToUpperValue);
            fieldToComponentMap.put(ResManager.getFieldID("D_LowerStrikeDistance"), distanceToLowerValue);
            fieldToComponentMap.put(ResManager.getFieldID("D_PotentialReturn"), potentialReturnValue);
            
            
            fieldToComponentMap.put(ResManager.getFieldID("D_StrikeDistanceRate"), distanceToStrikeValue);
            fieldToComponentMap.put(ResManager.getFieldID("D_isInTheRange"), distanceToStrikeValue);
            fieldToComponentMap.put(ResManager.getFieldID("D_StrikeWidth"), distanceToStrikeValue);
            
            this.fieldVector.addAll(fieldToComponentMap.keySet());
        }
    }
    
    public void active() {
    	super.active();
    	String newCode = screen.getCode();
    	changeSecCode(newCode);
    }

    public void inactive() {
    	super.inactive();
    	InlineWarrantPopup.getInstance().inactive();
    	InlineWarrantPopup.getInstance().setVisible(false);
    	this.limitStrikeListener.setCode(null, null);
    }
    
    public void changeSecCode(String newCode) {
        this.distanceToUpperOrgnialValue = null; 
        this.distanceToLowerOrgnialValue = null;
        
    	int newSecType = Util.getWarrantType(newCode);
        boolean isInlineWarrant = false;
    	String inlineCode = null;
    	String underlyingCode = null;
        
        if(newSecType == DataLoadScreen.SEC_TYPE_WAR_INL) {
        	isInlineWarrant = true;
        	inlineCode = newCode;
        	underlyingCode = Util.getUnderlyingCode(inlineCode);
        }
        
        this.limitStrikeListener.setCode(underlyingCode, inlineCode);
        InlineWarrantPopup.getInstance().setVisible(false);
    	
        this.changeLayout(isInlineWarrant);
    }

    private void setUpdownColor() {
    	Color textColor = ResManager.getColor("TextColor");
    	distanceToLowerValue.setForeground(textColor);
    	distanceToUpperValue.setForeground(textColor);
        if(distanceToUpperOrgnialValue != null && distanceToLowerOrgnialValue != null){
        	if(distanceToUpperOrgnialValue < distanceToLowerOrgnialValue) {
        		distanceToUpperValue.setForeground(ResManager.getColor(StaticConst.COLOR_UP));
        	}if(distanceToUpperOrgnialValue > distanceToLowerOrgnialValue) {
        		distanceToLowerValue.setForeground(ResManager.getColor(StaticConst.COLOR_UP));
        	}
        }
    }    
}
