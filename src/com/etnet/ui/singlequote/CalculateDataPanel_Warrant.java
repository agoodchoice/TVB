package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;

import javax.swing.JPanel;

import com.etnet.client.StaticConst;

import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLabel4FontFactor;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.translog.Util;


/**
 * This panel display Warrant calculate data.
 * 
 * @author IQ team
 */
public class CalculateDataPanel_Warrant extends IQPanel {
    /* name-labels */
    private IQLabel4FontFactor exercisePriceName;
    private IQLabel4FontFactor IV_Name;
    private IQLabel4FontFactor percentMoneynessName;
    private IQLabel4FontFactor effectiveGearingRatioName;
    private IQLabel4FontFactor deltaName;
    private IQLabel4FontFactor percentPremiumName;
    
    private IQLabel4FontFactor upperStrikeName;
    private IQLabel4FontFactor lowerStrikeName;
    private IQLabel4FontFactor distanceToUpperName;
    private IQLabel4FontFactor distanceToLowerName;
    private IQLabel4FontFactor potentialReturnName;
    private IQLabel4FontFactor distanceToStrikeName;
    private InlineWarrantListener limitStrikeListener;


    private IQLabel4FontFactor availableTrandingDayName;
    private IQLabel4FontFactor lastTrandingDayName;
    private IQLabel4FontFactor expiryDateName;
    private IQLabel4FontFactor entitlementRatioName;
    // private IQLabel4FontFactor underlyingNameName;
    private IQLabel4FontFactor underlyingNominalName;
    private IQLabel4FontFactor underlyingPerChgName;

    /* value-labels */
    private IQLabel4FontFactor exercisePriceValue;
    private IQLabel4FontFactor IV_Value;
    private IQLabel4FontFactor percentMoneynessValue;
    private IQLabel4FontFactor effectiveGearingRatioValue;
    private IQLabel4FontFactor deltaValue;
    private IQLabel4FontFactor percentPremiumValue;
    
    private IQLabel4FontFactor upperStrikeValue;
    private IQLabel4FontFactor lowerStrikeValue;
    private IQLabel4FontFactor distanceToUpperValue;
    private IQLabel4FontFactor distanceToLowerValue;
    private IQLabel4FontFactor potentialReturnValue;
    private IQLabel4FontFactor distanceToStrikeValue;
    
    private Double distanceToUpperOrgnialValue = null; 
    private Double distanceToLowerOrgnialValue = null;
    
    // private IQLabel4FontFactor flucValue;
    // private IQLabel4FontFactor wtAvgValue;
    private IQLabel4FontFactor availableTrandingDayValue;
    private IQLabel4FontFactor lastTrandingDayValue;
    private IQLabel4FontFactor expiryDateValue;
    private IQLabel4FontFactor entitlementRatioValue;
    // private IQLabel4FontFactor underlyingNameValue;
    private IQLabel4FontFactor underlyingNominalValue;
    private IQLabel4FontFactor underlyingPerChgValue;

    private SimpleDateFormat srcLastTranDayDateFormat = new SimpleDateFormat("dd/MM/yy");
    private SimpleDateFormat srcExpiryDateFormat = new SimpleDateFormat("MM/dd/yy");
    private SimpleDateFormat desDateFormat = new SimpleDateFormat("dd/MM/yyyy");

    private JPanel[] nameLabelPanel = new JPanel[12];
    private JPanel[] valueLabelPanel = new JPanel[12];
    
    private JPanel  stricePricePanel = new JPanel();
    
    
    
    		
    private UnderlyingPanel underlyingPanel;

    private Color priceUpColor = null;
    private Color priceDnColor = null;
    private Color unchangeColor = null;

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

    public CalculateDataPanel_Warrant(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    public void active() {
    	super.active();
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
    
    @Override
    public void clearData() {
        exercisePriceValue.setText("");
        IV_Value.setText("");
        deltaValue.setText("");
        effectiveGearingRatioValue.setText("");
        percentPremiumValue.setText("");
        // flucValue.setText("");
        // wtAvgValue.setText("");
        availableTrandingDayValue.setText("");
        expiryDateValue.setText("");
        lastTrandingDayValue.setText("");
        entitlementRatioValue.setText("");
        percentMoneynessValue.setText("");
        underlyingPanel.clearData();
        
        
        upperStrikeValue.setText("");
        lowerStrikeValue.setText("");
        distanceToUpperValue.setText("");
        distanceToLowerValue.setText("");
        potentialReturnValue.setText("");
        distanceToStrikeValue.setText("");
        
        distanceToUpperOrgnialValue = null; 
        distanceToLowerOrgnialValue = null;
    }

    
    private void createGUI() {
        createNameLabels();
        createValueLabels();


        for(int i=0; i< 12; i++) {
	        nameLabelPanel[i] = new JPanel();
	        valueLabelPanel[i] = new JPanel();
        }
        
        underlyingPanel = new UnderlyingPanel(this.screen);

        boolean isInlineWarrant = false;
        this.changeLayout(isInlineWarrant);
    }
    
    private void changeLayout(boolean isInlineWarrant) {
    	
    	this.removeAll();
    	this.stricePricePanel.removeAll();
    	this.stricePricePanel.setVisible(false);
    	
    	this.setColor();
    	
        double[] rowSize = new double[12];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == (rowSize.length - 1)) {
                rowSize[i] = TableLayoutConstants.FILL;
                continue;
            } else {
                rowSize[i] = 1.0 / rowSize.length;
            }
        }
        
        double[][] size2 = { { 5, TableLayoutConstants.FILL }, rowSize };
        
        double[][] size = { { 5, TableLayoutConstants.FILL, 5, TableLayoutConstants.FILL }, rowSize };
        
       // double[][] size = { { TableLayoutConstants.FILL}, rowSize };
        
        TableLayout tableLayout = new TableLayout(size);
        //nameLabelPanel.setLayout(tableLayout);
        //valueLabelPanel.setLayout(tableLayout);
        this.setLayout(tableLayout);

        int col = 1;
        int row = 0;
        String dot = ", ";

        /* add name label */
        if(isInlineWarrant) {
	        this.add(upperStrikeName, col + dot + (row++));
	        this.add(lowerStrikeName, col + dot + (row++));
	        this.add(distanceToUpperName, col + dot + (row++));
	        
	        this.add(distanceToLowerName, col + dot + (row++));
	        this.add(potentialReturnName, col + dot + (row++));
	        this.add(distanceToStrikeName, col + dot + (row++));
        	
        } else {
        	this.add(exercisePriceName, col + dot + (row++));
        	this.add(IV_Name, col + dot + (row++));
        	this.add(percentMoneynessName, col + dot + (row++));
	        
        	this.add(effectiveGearingRatioName, col + dot + (row++));
        	this.add(deltaName, col + dot + (row++));
        	this.add(percentPremiumName, col + dot + (row++));
        }
        // nameLabelPanel.add(flucName, col + dot + (row++));
        // nameLabelPanel.add(wtAvgName, col + dot + (row++));
        this.add(availableTrandingDayName, col + dot + (row++));
        this.add(lastTrandingDayName, col + dot + (row++));
        this.add(expiryDateName, col + dot + (row++));
        this.add(entitlementRatioName, col + dot + (row++));
        // nameLabelPanel.add(underlyingNameName, col + dot + (row++));
        this.add(underlyingNominalName, col + dot + (row++));
        this.add(underlyingPerChgName, col + dot + (row++));

        /* add value label */
        col = 3;
        row = 0;
        if(isInlineWarrant) {
        	this.add(upperStrikeValue, col + dot + (row++));
        	this.add(lowerStrikeValue, col + dot + (row++));
        	this.add(distanceToUpperValue, col + dot + (row++));
	        
        	this.add(distanceToLowerValue, col + dot + (row++));
        	this.add(potentialReturnValue, col + dot + (row++));
        	this.add(distanceToStrikeValue, col + dot + (row++));
        	
        } else {

        	this.add(exercisePriceValue, col + dot + (row++));
        	this.add(IV_Value, col + dot + (row++));
        	this.add(percentMoneynessValue, col + dot + (row++));
	        
        	this.add(effectiveGearingRatioValue, col + dot + (row++));
        	this.add(deltaValue, col + dot + (row++));
        	this.add(percentPremiumValue, col + dot + (row++));
        }
        // valueLabelPanel.add(flucValue, col + dot + (row++));
        // valueLabelPanel.add(wtAvgValue, col + dot + (row++));
        this.add(availableTrandingDayValue, col + dot + (row++));
        this.add(lastTrandingDayValue, col + dot + (row++));
        this.add(expiryDateValue, col + dot + (row++));
        this.add(entitlementRatioValue, col + dot + (row++));
        // valueLabelPanel.add(underlyingNameValue, col + dot + (row++));
        this.add(underlyingNominalValue, col + dot + (row++));
        this.add(underlyingPerChgValue, col + dot + (row++));
        
        
        for(int i = 0; i < 12; i++) {
        	 this.add(nameLabelPanel[i], 0 + dot + i);
        	 this.add(valueLabelPanel[i], 2 + dot + i);
        }
        
        if(isInlineWarrant) {
        	stricePricePanel.setVisible(true);
	        this.add(stricePricePanel,"0,0,3,1");
	        
	        double[][] size4StricePricePanel = { { 5, TableLayoutConstants.FILL, 5, TableLayoutConstants.FILL },
	        		{TableLayoutConstants.FILL, TableLayoutConstants.FILL} };
	        
	        TableLayout tableLayout4StricePricePanel = new TableLayout(size4StricePricePanel);
	        stricePricePanel.setLayout(tableLayout4StricePricePanel);
	        
	        col = 1;
	        row = 0;
	        stricePricePanel.add(upperStrikeName, col + dot + (row++));
	        stricePricePanel.add(lowerStrikeName, col + dot + (row++));
	
	        col = 3;
	        row = 0;
	        stricePricePanel.add(upperStrikeValue, col + dot + (row++));
	        stricePricePanel.add(lowerStrikeValue, col + dot + (row++));
        }
    //    this.add(nameLabelPanel, col + dot + (row++));
        

//        this.setLayout(new TableLayout(new double[][] { { 0.5, TableLayoutConstants.FILL },
//                { TableLayoutConstants.FILL } }));
//        this.add(nameLabelPanel, "0, 0");
//        this.add(valueLabelPanel, "1, 0");

    }
    
    private void createNameLabels() {
        exercisePriceName = new IQLabel4FontFactor();
        IV_Name = new IQLabel4FontFactor();
        deltaName = new IQLabel4FontFactor();
        
        effectiveGearingRatioName = new IQLabel4FontFactor();
        percentPremiumName = new IQLabel4FontFactor();
        availableTrandingDayName = new IQLabel4FontFactor();
        
        expiryDateName = new IQLabel4FontFactor();
        lastTrandingDayName = new IQLabel4FontFactor();
        entitlementRatioName = new IQLabel4FontFactor();
        percentMoneynessName = new IQLabel4FontFactor();
        // underlyingNameName = new IQLabel4FontFactor();
        underlyingNominalName = new IQLabel4FontFactor();
        underlyingPerChgName = new IQLabel4FontFactor();
        
        upperStrikeName = new IQLabel4FontFactor();
        lowerStrikeName = new IQLabel4FontFactor();
        limitStrikeListener = new InlineWarrantListener(lowerStrikeName);
        distanceToUpperName = new IQLabel4FontFactor();
        distanceToLowerName = new IQLabel4FontFactor();
        potentialReturnName = new IQLabel4FontFactor();
        distanceToStrikeName = new IQLabel4FontFactor();
        
    }

    private void setUpdownColor() {
	    Color textColor = ResManager.getColor("TextColor");
    	distanceToLowerValue.setForeground(textColor);
    	distanceToUpperValue.setForeground(textColor);
        if(distanceToUpperOrgnialValue != null && distanceToLowerOrgnialValue != null) {
        	if(distanceToUpperOrgnialValue < distanceToLowerOrgnialValue) {
        		distanceToUpperValue.setForeground(ResManager.getColor(StaticConst.COLOR_UP));
        	}else if(distanceToUpperOrgnialValue > distanceToLowerOrgnialValue) {
        		distanceToLowerValue.setForeground(ResManager.getColor(StaticConst.COLOR_UP));
        	}
        }
    }
    
    private void createValueLabels() {
        exercisePriceValue = new IQLabel4FontFactor();
        IV_Value = new IQLabel4FontFactor();
        deltaValue = new IQLabel4FontFactor();
        effectiveGearingRatioValue = new IQLabel4FontFactor();
        percentPremiumValue = new IQLabel4FontFactor();
		

        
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
        percentMoneynessValue = new IQLabel4FontFactor();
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

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        exercisePriceValue.setFormatter(formatter);
        IV_Value.setFormatter(formatter);
        effectiveGearingRatioValue.setFormatter(formatter);

        // wtAvgValue.setFormatter(formatter);
        underlyingNominalValue.setFormatter(formatter);
        entitlementRatioValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PN_SIGN);
        percentPremiumValue.setFormatter(formatter);
        deltaValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITHOUT_SIGN);
        // flucValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);
        percentMoneynessValue.setFormatter(formatter);
        underlyingPerChgValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        availableTrandingDayValue.setFormatter(formatter);
        
        upperStrikeValue = new IQLabel4FontFactor();
        lowerStrikeValue = new IQLabel4FontFactor();
        potentialReturnValue = new IQLabel4FontFactor();
        

        distanceToUpperValue = new IQLabel4FontFactor(){
        	Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
            public void refresh(String fieldID, Object value) {
            	String showText = formatter.format(value);
            	this.setText(showText);
                distanceToUpperOrgnialValue = (Double)value;
                setUpdownColor();
            }
        };
		
        distanceToLowerValue = new IQLabel4FontFactor(){
        	Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
            public void refresh(String fieldID, Object value) {
            	String showText = formatter.format(value);
            	this.setText(showText);
            	distanceToLowerOrgnialValue = (Double)value;
            	setUpdownColor();
            }
        };
        
        distanceToStrikeValue = new IQLabel4FontFactor() {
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

        this.stricePricePanel.addMouseListener(limitStrikeListener);
//        this.upperStrikeName.addMouseListener(limitStrikeListener);
//        this.upperStrikeValue.addMouseListener(limitStrikeListener);
//        this.lowerStrikeName.addMouseListener(limitStrikeListener);
//        this.lowerStrikeValue.addMouseListener(limitStrikeListener);
        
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
        
        fieldToComponentMap.put(ResManager.getFieldID("D_UpperStrikePrice"), upperStrikeValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_LowerStrikePrice"), lowerStrikeValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_UpperStrikeDistance"), distanceToUpperValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_LowerStrikeDistance"), distanceToLowerValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_PotentialReturn"), potentialReturnValue);
        
        fieldToComponentMap.put(ResManager.getFieldID("D_StrikeDistanceRate"), distanceToStrikeValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_isInTheRange"), distanceToStrikeValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_StrikeWidth"), distanceToStrikeValue);
		
        // fieldToComponentMap.put(ResManager.getFieldID("Fluctuation"), flucValue);
        // fieldToComponentMap.put(ResManager.getFieldID("weightedAverage"), wtAvgValue);
        fieldToComponentMap.put(ResManager.getFieldID("availableTradingDay"), availableTrandingDayValue);
        fieldToComponentMap.put(ResManager.getFieldID("lastTradingDate"), lastTrandingDayValue);
        fieldToComponentMap.put(ResManager.getFieldID("expiryDate"), expiryDateValue);
        fieldToComponentMap.put(ResManager.getFieldID("entitlementRatio"), entitlementRatioValue);
        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color captionBGColor = ResManager.getColor("CaptionBGColor");
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("TextColor");
        priceUpColor = ResManager.getColor(StaticConst.COLOR_UP);
        priceDnColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        unchangeColor = ResManager.getColor("TextColor");

        this.setBackground(captionBGColor);
        stricePricePanel.setOpaque(false); 
        
        for(int i=0; i< 12; i++) {
	        nameLabelPanel[i].setBackground(captionBGColor);
	        valueLabelPanel[i].setBackground(valueBGColor);
	        
	        nameLabelPanel[i].setForeground(textColor);
	        valueLabelPanel[i].setForeground(textColor);
	        
	        valueLabelPanel[i].setOpaque(true);
	        nameLabelPanel[i].setOpaque(true);
	        
        }

//        nameLabelPanel.setBackground(captionBGColor);
//        valueLabelPanel.setBackground(valueBGColor);

        exercisePriceName.setForeground(textColor);
        IV_Name.setForeground(textColor);
        percentMoneynessName.setForeground(textColor);
        effectiveGearingRatioName.setForeground(textColor);
        deltaName.setForeground(textColor);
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
        IV_Value.setForeground(textColor);
        percentMoneynessValue.setForeground(textColor);
        effectiveGearingRatioValue.setForeground(textColor);
        deltaValue.setForeground(textColor);
        percentPremiumValue.setForeground(textColor);
        // flucValue.setForeground(textColor);
        // wtAvgValue.setForeground(textColor);
        availableTrandingDayValue.setForeground(textColor);
        lastTrandingDayValue.setForeground(textColor);
        expiryDateValue.setForeground(textColor);
        entitlementRatioValue.setForeground(textColor);
        // underlyingNameValue.setForeground(textLinkColor);
        underlyingNominalValue.setForeground(textColor);
        underlyingPerChgValue.setForeground(textColor);
        
        
        distanceToUpperName.setForeground(textColor);
        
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
        
        
        exercisePriceValue.setBackground(valueBGColor);
        IV_Value.setBackground(valueBGColor);
        percentMoneynessValue.setBackground(valueBGColor);
        effectiveGearingRatioValue.setBackground(valueBGColor);
        deltaValue.setBackground(valueBGColor);
        percentPremiumValue.setBackground(valueBGColor);
        upperStrikeValue.setBackground(valueBGColor);
        lowerStrikeValue.setBackground(valueBGColor);
        distanceToUpperValue.setBackground(valueBGColor);
        distanceToLowerValue.setBackground(valueBGColor);
        potentialReturnValue.setBackground(valueBGColor);
        distanceToStrikeValue.setBackground(valueBGColor);
        availableTrandingDayValue.setBackground(valueBGColor);
        lastTrandingDayValue.setBackground(valueBGColor);
        expiryDateValue.setBackground(valueBGColor);
        entitlementRatioValue.setBackground(valueBGColor);
        underlyingNominalValue.setBackground(valueBGColor);
        underlyingPerChgValue.setBackground(valueBGColor);

        exercisePriceValue.setOpaque(true);
        IV_Value.setOpaque(true);
        percentMoneynessValue.setOpaque(true);
        effectiveGearingRatioValue.setOpaque(true);
        deltaValue.setOpaque(true);
        percentPremiumValue.setOpaque(true);
        upperStrikeValue.setOpaque(true);
        lowerStrikeValue.setOpaque(true);
        distanceToUpperValue.setOpaque(true);
        distanceToLowerValue.setOpaque(true);
        potentialReturnValue.setOpaque(true);
        distanceToStrikeValue.setOpaque(true);
        availableTrandingDayValue.setOpaque(true);
        lastTrandingDayValue.setOpaque(true);
        expiryDateValue.setOpaque(true);
        entitlementRatioValue.setOpaque(true);
        underlyingNominalValue.setOpaque(true);
        underlyingPerChgValue.setOpaque(true);

        upperStrikeName.setBackground(captionBGColor);
        lowerStrikeName.setBackground(captionBGColor);
        
        upperStrikeName.setOpaque(true);
        lowerStrikeName.setOpaque(true);

        
    }

    public void setFont() {
        nameFont = ResManager.getFont("FieldNameFont");
        valueFont = ResManager.getFont("LargeValueFontForSQ");

        /* set font for name-label */
        exercisePriceName.setBaseFont(nameFont);
        IV_Name.setBaseFont(nameFont);
        deltaName.setBaseFont(nameFont);
        effectiveGearingRatioName.setBaseFont(nameFont);
        percentPremiumName.setBaseFont(nameFont);
        // flucName.setBaseFont(nameFont);
        // wtAvgName.setBaseFont(nameFont);
        availableTrandingDayName.setBaseFont(nameFont);
        expiryDateName.setBaseFont(nameFont);
        lastTrandingDayName.setBaseFont(nameFont);
        entitlementRatioName.setBaseFont(nameFont);
        percentMoneynessName.setBaseFont(nameFont);
        // underlyingNameName.setBaseFont(nameFont);
        underlyingNominalName.setBaseFont(nameFont);
        underlyingPerChgName.setBaseFont(nameFont);

        /* set font for value-label */
        exercisePriceValue.setBaseFont(valueFont);
        IV_Value.setBaseFont(valueFont);
        deltaValue.setBaseFont(valueFont);
        effectiveGearingRatioValue.setBaseFont(valueFont);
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
        percentMoneynessValue.setBaseFont(valueFont);
        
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
        deltaName.setText(ResManager.getText("SingleQuoteScreen.deltaName"));
        effectiveGearingRatioName.setText(ResManager.getText("SingleQuoteScreen.effectiveGearingName"));
        percentPremiumName.setText(ResManager.getText("SingleQuoteScreen.percentPremiumName"));
        // flucName.setText(ResManager.getText("SingleQuoteScreen.flucName"));
        // wtAvgName.setText(ResManager.getText("SingleQuoteScreen.wtAvgName"));
        availableTrandingDayName.setText(ResManager.getText("SingleQuoteScreen.availableTrandingDayName"));
        expiryDateName.setText(ResManager.getText("SingleQuoteScreen.expiryDateName"));
        lastTrandingDayName.setText(ResManager.getText("SingleQuoteScreen.lastTrandingDayName"));
        entitlementRatioName.setText(ResManager.getText("SingleQuoteScreen.entitlementRatioName"));
        percentMoneynessName.setText(ResManager.getText("SingleQuoteScreen.percentMoneynessName"));
        // underlyingNameName.setText(ResManager.getText("SingleQuoteScreen.underlyingName"));
        underlyingNominalName.setText(ResManager.getText("SingleQuoteScreen.UnderlyingPriceName"));
        underlyingPerChgName.setText(ResManager.getText("SingleQuoteScreen.UnderlyingPercentChgName"));
        
        upperStrikeName.setText(ResManager.getText("SingleQuoteScreen.UpperStrike"));
        lowerStrikeName.setText(ResManager.getText("SingleQuoteScreen.LowerStrike"));
        distanceToUpperName.setText(ResManager.getText("SingleQuoteScreen.DistanceToUpper"));
        distanceToLowerName.setText(ResManager.getText("SingleQuoteScreen.DistanceToLower"));
        potentialReturnName.setText(ResManager.getText("SingleQuoteScreen.PotentialReturn"));
        distanceToStrikeName.setText(ResManager.getText("SingleQuoteScreen.DistanceToStrike"));
        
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
