package com.etnet.ui.chartquote;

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
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.singlequote.InlineWarrantPopup;
import com.etnet.ui.translog.Util;

public class AnalyticalDataPanel_Warrant extends IQPanel {
    /* name labels */
    // private IQLabel betaCoefficient_name;
    private IQLabel RSI9_name;
    private IQLabel high_low_1M_name;
    private IQLabel high_low_52W_name;
    private IQLabel deltaName;
    private IQLabel percentPremiumName;
    private IQLabel availableTrandingDayName;
    private IQLabel perOutQtyName;
    
    private IQLabel potentialReturnName;
    private IQLabel distanceToStrikeName;
    
    /* value labels */
    // private IQLabel betaCoefficient_value;
    private IQLabel RSI9_value;
    private IQLabel high_low_1M_value;
    private IQLabel high_low_52W_value;
    private IQLabel deltaValue;
    private IQLabel percentPremiumValue;
    private IQLabel availableTrandingDayValue;
    private IQLabel perOutQtyValue;
    
    private IQLabel potentialReturnValue;
    private IQLabel distanceToStrikeValue;

    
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

    private JPanel nameLabelPanel;
    private JPanel valueLabelPanel;
    private boolean isActive = false;

    // private ImageIcon moreIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_01);


    public AnalyticalDataPanel_Warrant(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    public void regFieldsToScreen(boolean bSubmit) {
        super.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        super.unRegFieldsToScreen(bSubmit);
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
        // betaCoefficient_value.setText("");
        RSI9_value.setText("");
        high_low_1M_value.setText("");
        high_low_52W_value.setText("");
        deltaValue.setText("");
        percentPremiumValue.setText("");
        availableTrandingDayValue.setText("");
        perOutQtyValue.setText("");

        potentialReturnValue.setText("");
        distanceToStrikeValue.setText("");
        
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
    }

    private void createGUI() {
        boolean isInlineWarrant = false;
        
        
        nameLabelPanel = new JPanel();
        valueLabelPanel = new JPanel();
        // betaCoefficient_name = new IQLabel();
        RSI9_name = new IQLabel();
        
        perOutQtyName = new IQLabel();

        high_low_1M_name = new IQLabel();
        high_low_52W_name = new IQLabel();
        deltaName = new IQLabel();
        percentPremiumName = new IQLabel();
        availableTrandingDayName = new IQLabel();

//        betaCoefficient_name.addMouseListener(linkListener);
//        RSI_name14_name.addMouseListener(linkListener);

        high_low_1M_value = new IQLabel("999.999 - 999.999") {
            @Override
            public void refresh(String fieldID, Object value) {
                // System.out.println("[refresh] fieldID = " + fieldID + ", value = " + value);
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
        // betaCoefficient_value = new IQLabel();
        RSI9_value = new IQLabel();
        
        deltaValue = new IQLabel();
        percentPremiumValue = new IQLabel();
        availableTrandingDayValue = new IQLabel();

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

        potentialReturnName = new IQLabel();
        distanceToStrikeName = new IQLabel();
        potentialReturnValue = new IQLabel();
		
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
                            showText = "0" + inRange;
                        }else{
                          showText = formatter.format(value) + outRange;
                        }
                    }
                    
                	this.setText(showText);

                }

        }};
        
        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        RSI9_value.setFormatter(formatter);
        high_low_1M_value.setFormatter(formatter);
        high_low_52W_value.setFormatter(formatter);
        deltaValue.setFormatter(formatter);
        
        // formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        // betaCoefficient_value.setFormatter(formatter);
        
        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PN_SIGN);
        percentPremiumValue.setFormatter(formatter);
        
        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        
        availableTrandingDayValue.setFormatter(formatter);   
        
        potentialReturnValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));


        this.changeLayout(isInlineWarrant);
    }

    private void changeLayout(boolean isInlineWarrant) {
    	this.removeAll();
    	nameLabelPanel.removeAll();
    	valueLabelPanel.removeAll();
    	
        double[] rowSize = new double[8];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == (rowSize.length - 1)) {
                rowSize[i] = TableLayoutConstants.FILL;
                continue;
            } else {
                rowSize[i] = 1.0 / rowSize.length;
            }
        }

        nameLabelPanel.setLayout(new TableLayout(new double[][] { { 5, TableLayoutConstants.FILL }, rowSize }));
        valueLabelPanel.setLayout(new TableLayout(new double[][] { { 0, TableLayoutConstants.FILL }, rowSize }));

        int col = 1;
        int row = 0;
        String dot = ", ";

        /* add name label */
        nameLabelPanel.add(high_low_1M_name, col + dot + (row++));
        nameLabelPanel.add(high_low_52W_name, col + dot + (row++));
        if(isInlineWarrant) {
        	nameLabelPanel.add(potentialReturnName, col + dot + (row++));
        	nameLabelPanel.add(distanceToStrikeName, col + dot + (row++));
        } else {
	        nameLabelPanel.add(deltaName, col + dot + (row++));
	        nameLabelPanel.add(percentPremiumName, col + dot + (row++));
        }
        nameLabelPanel.add(availableTrandingDayName, col + dot + (row++));
        nameLabelPanel.add(perOutQtyName, col + dot + (row++));
        // nameLabelPanel.add(betaCoefficient_name, col + dot + (row++));
        nameLabelPanel.add(RSI9_name, col + dot + (row++));

        /* add value label */
        row = 0;
        valueLabelPanel.add(high_low_1M_value, col + dot + (row++));
        valueLabelPanel.add(high_low_52W_value, col + dot + (row++));
        if(isInlineWarrant) {
        	valueLabelPanel.add(potentialReturnValue, col + dot + (row++));
        	valueLabelPanel.add(distanceToStrikeValue, col + dot + (row++));
        }else {
	        valueLabelPanel.add(deltaValue, col + dot + (row++));
	        valueLabelPanel.add(percentPremiumValue, col + dot + (row++));
        }
        valueLabelPanel.add(availableTrandingDayValue, col + dot + (row++));
        valueLabelPanel.add(perOutQtyValue, col + dot + (row++));
        // valueLabelPanel.add(betaCoefficient_value, col + dot + (row++));
        valueLabelPanel.add(RSI9_value, col + dot + (row++));

        double[][] layoutSize = new double[][] { { 0.46, TableLayout.FILL }, { TableLayout.FILL } };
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
        fieldToComponentMap.put(ResManager.getFieldID("52WkHigh"), high_low_52W_value);
        fieldToComponentMap.put(ResManager.getFieldID("52WkLow"), high_low_52W_value);
        fieldToComponentMap.put(ResManager.getFieldID("delta"), deltaValue);
        fieldToComponentMap.put(ResManager.getFieldID("perPremium"), percentPremiumValue);
        fieldToComponentMap.put(ResManager.getFieldID("availableTradingDay"), availableTrandingDayValue);
        fieldToComponentMap.put(ResManager.getFieldID("outstandingQuantity"), perOutQtyValue);
        fieldToComponentMap.put(ResManager.getFieldID("perOutstandingQuantity"), perOutQtyValue);
        
        fieldToComponentMap.put(ResManager.getFieldID("D_PotentialReturn"), potentialReturnValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_StrikeDistanceRate"), distanceToStrikeValue);
        
        fieldToComponentMap.put(ResManager.getFieldID("D_isInTheRange"), distanceToStrikeValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_StrikeWidth"), distanceToStrikeValue);
        
        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color captionBGColor = ResManager.getColor("ChartQuoteScreen.CaptionBGColor");
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("TextColor");
        Color textLinkColor = ResManager.getColor("TextLinkColor");
        Color askTextColor = ResManager.getColor("AskTextColor");

        // nameLabelPanel.setBackground(valueBGColor);
        // valueLabelPanel.setBackground(valueBGColor);
        nameLabelPanel.setBackground(captionBGColor);
        valueLabelPanel.setBackground(valueBGColor);

        // betaCoefficient_name.setForeground(textColor);
        RSI9_name.setForeground(textColor);
        high_low_1M_name.setForeground(textColor);
        high_low_52W_name.setForeground(textColor);
        deltaName.setForeground(textColor);
        percentPremiumName.setForeground(textColor);
        availableTrandingDayName.setForeground(textColor);
        perOutQtyName.setForeground(textColor);

        // betaCoefficient_value.setForeground(textColor);
        RSI9_value.setForeground(textColor);
        high_low_1M_value.setForeground(textColor);
        high_low_52W_value.setForeground(textColor);
        deltaValue.setForeground(textColor);
        percentPremiumValue.setForeground(textColor);
        availableTrandingDayValue.setForeground(textColor);
        perOutQtyValue.setForeground(textColor);

        potentialReturnName.setForeground(textColor);
        distanceToStrikeName.setForeground(textColor);
        potentialReturnValue.setForeground(textColor);
        distanceToStrikeValue.setForeground(textColor);

        this.setIcon();
    }

    private void setIcon() {
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("AnalyticalDataFieldNameFont");
        // Font valueFont = ResManager.getFont("FieldValueFont");
        Font valueFont = ResManager.getFont("FieldValueMQFont");

        // betaCoefficient_name.setBaseFont(nameFont);
        RSI9_name.setBaseFont(nameFont);
        high_low_1M_name.setBaseFont(nameFont);
        high_low_52W_name.setBaseFont(nameFont);
        deltaName.setBaseFont(nameFont);
        percentPremiumName.setBaseFont(nameFont);
        availableTrandingDayName.setBaseFont(nameFont);
        perOutQtyName.setBaseFont(nameFont);

        // betaCoefficient_value.setBaseFont(valueFont);
        RSI9_value.setBaseFont(valueFont);
        high_low_1M_value.setBaseFont(valueFont);
        high_low_52W_value.setBaseFont(valueFont);
        deltaValue.setBaseFont(valueFont);
        percentPremiumValue.setBaseFont(valueFont);
        availableTrandingDayValue.setBaseFont(valueFont);
        perOutQtyValue.setBaseFont(valueFont);
        
        potentialReturnName.setBaseFont(nameFont);
        distanceToStrikeName.setBaseFont(nameFont);
        potentialReturnValue.setBaseFont(valueFont);
        distanceToStrikeValue.setBaseFont(valueFont);

    }

    public void setText() {
        // betaCoefficient_name.setText(ResManager.getText("SingleQuoteScreen.BetaCoefficient"));
        RSI9_name.setText(ResManager.getText("SingleQuoteScreen.RSI_name9"));
        high_low_1M_name.setText(ResManager.getText("SingleQuoteScreen.high_low_1M_name"));
        high_low_52W_name.setText(ResManager.getText("SingleQuoteScreen.high_low_52W_name"));
        deltaName.setText(ResManager.getText("SingleQuoteScreen.deltaName"));
        percentPremiumName.setText(ResManager.getText("SingleQuoteScreen.percentPremiumName"));
        availableTrandingDayName.setText(ResManager.getText("SingleQuoteScreen.availableTrandingDayName"));
        perOutQtyName.setText(ResManager.getText("SingleQuoteScreen.perOutQtyName"));
        
        potentialReturnName.setText(ResManager.getText("SingleQuoteScreen.PotentialReturn"));
        distanceToStrikeName.setText(ResManager.getText("SingleQuoteScreen.DistanceToStrike"));

    }
    
    public void changeSecCode(String newCode) {
    	int newSecType = Util.getWarrantType(newCode);
        boolean isInlineWarrant = false;
        if(newSecType == DataLoadScreen.SEC_TYPE_WAR_INL) {
        	isInlineWarrant = true;
        	String inlineCode = newCode;
        	String underlyingCode = Util.getUnderlyingCode(inlineCode);
        	// InlineWarrantPopup.getInstance().active(underlyingCode, inlineCode);
        	//InlineWarrantPopup.getInstance().active(underlyingCode, inlineCode);
        	// this.limitStrikeListener.setCode(underlyingCode, inlineCode);
        	// InlineWarrantPopup.getInstance().setVisible(false);
        }
        
        this.changeLayout(isInlineWarrant);
    } 
}
