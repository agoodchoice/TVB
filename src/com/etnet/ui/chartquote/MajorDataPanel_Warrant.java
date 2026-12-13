package com.etnet.ui.chartquote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;

import javax.swing.JPanel;

import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.RefreshableObj;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;

import com.etnet.ui.singlequote.InlineWarrantListener;
import com.etnet.ui.singlequote.InlineWarrantPopup;
import com.etnet.ui.util.GeneralUtilities;
import com.etnet.ui.translog.Util;

public class MajorDataPanel_Warrant extends IQPanel {
    /* name-labels */
    private IQLabel openName;
    private IQLabel highName;
    private IQLabel lowName;
    private IQLabel closeName;
    private IQLabel sharesName;
    private IQLabel turnoverName;
    private IQLabel transName;
    private IQLabel lotsizeName;
    private IQLabel currencyName;
    private IQLabel spreadName;
    private IQLabel exercisePriceName;
    private IQLabel IV_Name;
    private IQLabel percentMoneynessName;
    private IQLabel effectiveGearingRatioName;
    
    private IQLabel upperStrikeName;
    private IQLabel lowerStrikeName;
    private IQLabel distanceToUpperName;
    private IQLabel distanceToLowerName;
    private InlineWarrantListener limitStrikeListener;
    
    private Double distanceToUpperOrgnialValue = null; 
    private Double distanceToLowerOrgnialValue = null;

    /* value-labels */
    private IQLabel openValue;
    private IQLabel highValue;
    private IQLabel lowValue;
    private IQLabel closeValue;
    private IQLabel sharesValue;
    private IQLabel turnoverValue;
    private IQLabel transValue;
    private IQLabel lotsizeValue;
    private IQLabel currencyValue;
    private IQLabel spreadValue;
    private IQLabel exercisePriceValue;
    private IQLabel IV_Value;
    private IQLabel percentMoneynessValue;
    private IQLabel effectiveGearingRatioValue;

    private RefreshableObj high52WeekObj;
    private RefreshableObj low52WeekObj;
    private Double high52Week;
    private Double low52Week;
    private Double high;
    private Double low;

//    private JPanel nameLabelPanel;
//    private JPanel valueLabelPanel;
    private Color textColor;

    private RefreshableObj lowMonthlyObj;
    private RefreshableObj highMonthlyObj;
    private Double highMonthly;
    private Double lowMonthly;

    private IQLabel upperStrikeValue;
    private IQLabel lowerStrikeValue;
    private IQLabel distanceToUpperValue;
    private IQLabel distanceToLowerValue;
    private JPanel  stricePricePanel = new JPanel();
    
    public MajorDataPanel_Warrant(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    @Override
    public void clearData() {
        openValue.setText("");
        highValue.setText("");
        lowValue.setText("");
        closeValue.setText("");
        sharesValue.setText("0");
        turnoverValue.setText("0");
        transValue.setText("0");
        lotsizeValue.setText("");
        currencyValue.setText("");
        spreadValue.setText("");

        exercisePriceValue.setText("");
        IV_Value.setText("");
        percentMoneynessValue.setText("");
        effectiveGearingRatioValue.setText("");

        high52Week = null;
        low52Week = null;
        high = null;
        low = null;

        upperStrikeValue.setText("");
        lowerStrikeValue.setText("");
        distanceToUpperValue.setText("");
        distanceToLowerValue.setText("");
        
        distanceToUpperOrgnialValue = null; 
        distanceToLowerOrgnialValue = null;
        
        setHighLowTextAndColor();
    }
    
    
    private void createGUI() {
//        nameLabelPanel = new JPanel();
//        valueLabelPanel = new JPanel();
        
        createNameLabels();
        createValueLabels();
        boolean isInlineWarrant = false;
        
        this.changeLayout(isInlineWarrant);
    }

    private void changeLayout(boolean isInlineWarrant) {
    	
    	//this.setColor();
    	
    	this.removeAll();
    	this.stricePricePanel.removeAll();
//    	nameLabelPanel.removeAll();
//    	valueLabelPanel.removeAll();
    	
        double[] rowSize = new double[14];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == 0) {
                rowSize[i] = TableLayout.FILL;
                continue;
            } else {
                rowSize[i] = 1.0 / rowSize.length;
            }
        }
        
        double[][] size = { { 5, 0.52,  5, TableLayout.FILL }, rowSize };
        TableLayout tableLayout = new TableLayout(size);
        this.setLayout(tableLayout);
        //valueLabelPanel.setLayout(tableLayout);

        int col = 1;
        int row = 0;
        String dot = ", ";
        this.add(openName, col + dot + (row++));
        this.add(highName, col + dot + (row++));
        this.add(lowName, col + dot + (row++));
        this.add(closeName, col + dot + (row++));
        this.add(sharesName, col + dot + (row++));
        this.add(turnoverName, col + dot + (row++));
        this.add(transName, col + dot + (row++));
        this.add(lotsizeName, col + dot + (row++));
        this.add(currencyName, col + dot + (row++));
        this.add(spreadName, col + dot + (row++));
        if(isInlineWarrant) {
        	this.add(upperStrikeName, col + dot + (row++));
        	this.add(lowerStrikeName, col + dot + (row++));
        	this.add(distanceToUpperName, col + dot + (row++));
        	this.add(distanceToLowerName, col + dot + (row++));
        } else {
        	this.add(exercisePriceName, col + dot + (row++));
        	this.add(IV_Name, col + dot + (row++));
        	this.add(percentMoneynessName, col + dot + (row++));
        	this.add(effectiveGearingRatioName, col + dot + (row++));
        }

        col = 3;
        row = 0;
        this.add(openValue, col + dot + (row++));
        this.add(highValue, col + dot + (row++));
        this.add(lowValue, col + dot + (row++));
        this.add(closeValue, col + dot + (row++));
        this.add(sharesValue, col + dot + (row++));
        this.add(turnoverValue, col + dot + (row++));
        this.add(transValue, col + dot + (row++));
        this.add(lotsizeValue, col + dot + (row++));
        this.add(currencyValue, col + dot + (row++));
        this.add(spreadValue, col + dot + (row++));
        
        if(isInlineWarrant) {
        	this.add(upperStrikeValue, col + dot + (row++));
        	this.add(lowerStrikeValue, col + dot + (row++));
        	this.add(distanceToUpperValue, col + dot + (row++));
	        
        	this.add(distanceToLowerValue, col + dot + (row++));
        } else {
        	this.add(exercisePriceValue, col + dot + (row++));
        	this.add(IV_Value, col + dot + (row++));
        	this.add(percentMoneynessValue, col + dot + (row++));
        	this.add(effectiveGearingRatioValue, col + dot + (row++));
        }
        
        
        
        stricePricePanel.setVisible(false);
        if(isInlineWarrant) {
        	stricePricePanel.setVisible(true);
        	// this.add(stricePricePanel,"0,0,3,1");
        	this.add(stricePricePanel,"0,10,3,11");
        	
	        
	        double[][] size4StricePricePanel = { {  5, 0.52, TableLayout.FILL, 5  },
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

        
//        this.setLayout(new TableLayout(new double[][] { { 0.52, TableLayout.FILL }, { TableLayout.FILL } }));
//        this.add(nameLabelPanel, "0, 0");
//        this.add(valueLabelPanel, "1, 0");    	
    	
    }

    private void createNameLabels() {
        openName = new IQLabel();
        highName = new IQLabel();
        lowName = new IQLabel();
        closeName = new IQLabel();
        sharesName = new IQLabel();
        turnoverName = new IQLabel();
        transName = new IQLabel();
        lotsizeName = new IQLabel();
        currencyName = new IQLabel();
        spreadName = new IQLabel();

        exercisePriceName = new IQLabel();
        IV_Name = new IQLabel();
        percentMoneynessName = new IQLabel();
        effectiveGearingRatioName = new IQLabel();
        
        upperStrikeName = new IQLabel();
        lowerStrikeName = new IQLabel();
        limitStrikeListener = new InlineWarrantListener(lowerStrikeName);
        distanceToUpperName = new IQLabel();
        distanceToLowerName = new IQLabel();

       
    }

    private void createValueLabels() {
        openValue = new IQLabel("");
        highValue = new IQLabel("") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                high = (value != null) ? ((Double) value) : null;
                MajorDataPanel_Warrant.this.setHighLowTextAndColor();
            }
        };
        lowValue = new IQLabel("") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                low = (value != null) ? ((Double) value) : null;
                MajorDataPanel_Warrant.this.setHighLowTextAndColor();
            }
        };
        high52WeekObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                high52Week = (value != null) ? ((Double) value) : null;
                MajorDataPanel_Warrant.this.setHighLowTextAndColor();
            }
        };
        low52WeekObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                low52Week = (value != null) ? ((Double) value) : null;
                MajorDataPanel_Warrant.this.setHighLowTextAndColor();
            }
        };

        lowMonthlyObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                lowMonthly = (value != null) ? ((Double) value) : null;
                // judge52WeekHighLow();
                MajorDataPanel_Warrant.this.setHighLowTextAndColor();
            }
        };

        highMonthlyObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                highMonthly = (value != null) ? ((Double) value) : null;
                // judge52WeekHighLow();
                MajorDataPanel_Warrant.this.setHighLowTextAndColor();
            }
        };

        closeValue = new IQLabel("");
        sharesValue = new IQLabel("");
        turnoverValue = new IQLabel("");
        transValue = new IQLabel("");
        lotsizeValue = new IQLabel("");
        currencyValue = new IQLabel("") {
            @Override
            public void refresh(String fieldID, Object value) {
                String currency = "";
                if (value != null) {
                    try {
                        currency = GeneralUtilities.formmaterCurrency(this.formatter.format(value));
                    } catch (Exception e) {
                        currency = value.toString();
                    }
                }
                this.setText(currency);
            }
        };
        spreadValue = new IQLabel("") {
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                String result = "";
                if (value != null) {
                    Double bid = null;
                    Double ask = null;
                    String txt = value.toString();

                    int pos = txt.indexOf("|");
                    if (pos >= 0) {
                        try {
                            ask = Double.parseDouble(txt.substring(0, pos));
                        } catch (NumberFormatException e) {
                            ask = null;
                        }

                        try {
                            bid = Double.parseDouble(txt.substring(pos + 1));
                        } catch (NumberFormatException e) {
                            bid = null;
                        }
                    }
                    result = formatter.format(bid) + "/" + formatter.format(ask);
                }

                this.setText(result);
            }
        };

        exercisePriceValue = new IQLabel();
        IV_Value = new IQLabel();
        percentMoneynessValue = new IQLabel() {
            @Override
            public void refresh(String fieldID, Object value) {
                String perMoneyness = "";
                String moneyness = "";
                if (value != null) {
                    try {
                        perMoneyness = this.formatter.format(value);
                        Double d = (Double) value;
                        moneyness = (d > 0) ? ResManager.getText("IQ.MoneynessIn") : ResManager
                                .getText("IQ.MoneynessOut");
                    } catch (Exception e) {
                    }
                }
                this.setText(moneyness + "(" + perMoneyness + ")");
            }
        };
        effectiveGearingRatioValue = new IQLabel();

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        openValue.setFormatter(formatter);
        highValue.setFormatter(formatter);
        lowValue.setFormatter(formatter);
        closeValue.setFormatter(formatter);

        exercisePriceValue.setFormatter(formatter);
        IV_Value.setFormatter(formatter);
        effectiveGearingRatioValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);
        percentMoneynessValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
        sharesValue.setFormatter(formatter);
        turnoverValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        transValue.setFormatter(formatter);
        lotsizeValue.setFormatter(formatter);
        currencyValue.setFormatter(formatter);

        openValue.setHorizontalAlignment(IQLabel.LEFT);
        highValue.setHorizontalAlignment(IQLabel.LEFT);
        lowValue.setHorizontalAlignment(IQLabel.LEFT);
        closeValue.setHorizontalAlignment(IQLabel.LEFT);
        sharesValue.setHorizontalAlignment(IQLabel.LEFT);
        turnoverValue.setHorizontalAlignment(IQLabel.LEFT);
        transValue.setHorizontalAlignment(IQLabel.LEFT);
        lotsizeValue.setHorizontalAlignment(IQLabel.LEFT);
        currencyValue.setHorizontalAlignment(IQLabel.LEFT);
        spreadValue.setHorizontalAlignment(IQLabel.LEFT);
        
        
        upperStrikeValue = new IQLabel();
        lowerStrikeValue = new IQLabel();
        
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
        
        upperStrikeValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));
        lowerStrikeValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));
        distanceToUpperValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));
        distanceToLowerValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));
        
        this.upperStrikeName.addMouseListener(limitStrikeListener);
        this.upperStrikeValue.addMouseListener(limitStrikeListener);
        this.lowerStrikeName.addMouseListener(limitStrikeListener);
        this.lowerStrikeValue.addMouseListener(limitStrikeListener);
    }

    private void setHighLowTextAndColor() {
        highName.setText(ResManager.getText("SingleQuoteScreen.highName"));
        lowName.setText(ResManager.getText("SingleQuoteScreen.lowName"));

        highName.setForeground(textColor);
        lowName.setForeground(textColor);

        highValue.setForeground(textColor);
        lowValue.setForeground(textColor);

        if ((high != null) && (high52Week != null) && (high.doubleValue() > high52Week.doubleValue())) {// Yearly High
            highValue.setForeground(ResManager.getColor(StaticConst.COLOR_UP));
            this.highName.setForeground(ResManager.getColor(StaticConst.COLOR_UP));
            this.highName.setText(ResManager.getText("SingleQuoteScreen.YearlyHighName"));// Yearly High
        } else if ((high != null) && (this.highMonthly != null)
                && (high.doubleValue() > this.highMonthly.doubleValue())) {// Monthly High
            highValue.setForeground(ResManager.getColor(StaticConst.COLOR_UP));
            this.highName.setForeground(ResManager.getColor(StaticConst.COLOR_UP));
            this.highName.setText(ResManager.getText("SingleQuoteScreen.MonthlyHighName"));// Yearly High
        }

        if ((low != null) && (low52Week != null) && (low.doubleValue() < low52Week.doubleValue())) {// Monthly Low
            lowValue.setForeground(ResManager.getColor(StaticConst.COLOR_DOWN));
            this.lowName.setForeground(ResManager.getColor(StaticConst.COLOR_DOWN));
            this.lowName.setText(ResManager.getText("SingleQuoteScreen.YearlyLowName"));// Monthly Low
        } else if ((low != null) && (lowMonthly != null) && (low.doubleValue() < this.lowMonthly.doubleValue())) {
            lowValue.setForeground(ResManager.getColor(StaticConst.COLOR_DOWN));
            this.lowName.setForeground(ResManager.getColor(StaticConst.COLOR_DOWN));
            this.lowName.setText(ResManager.getText("SingleQuoteScreen.MonthlyLowName"));// Monthly Low
        }

    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("open"), openValue);
        fieldToComponentMap.put(ResManager.getFieldID("high"), highValue);
        fieldToComponentMap.put(ResManager.getFieldID("low"), lowValue);
        fieldToComponentMap.put(ResManager.getFieldID("close"), closeValue);
        fieldToComponentMap.put(ResManager.getFieldID("volume"), sharesValue);
        fieldToComponentMap.put(ResManager.getFieldID("turnover"), turnoverValue);
        fieldToComponentMap.put(ResManager.getFieldID("noOfTransaction"), transValue);
        fieldToComponentMap.put(ResManager.getFieldID("boardLot"), lotsizeValue);
        fieldToComponentMap.put(ResManager.getFieldID("currency"), currencyValue);
        fieldToComponentMap.put(ResManager.getFieldID("spread"), spreadValue);
        fieldToComponentMap.put(ResManager.getFieldID("52WkHigh"), high52WeekObj);
        fieldToComponentMap.put(ResManager.getFieldID("52WkLow"), low52WeekObj);

        fieldToComponentMap.put(ResManager.getFieldID("exercsePrice"), exercisePriceValue);
        fieldToComponentMap.put(ResManager.getFieldID("perIV"), IV_Value);
        fieldToComponentMap.put(ResManager.getFieldID("PerMoneyness"), percentMoneynessValue);
        fieldToComponentMap.put(ResManager.getFieldID("effectiveGearingRatio"), effectiveGearingRatioValue);

        // add monthly high /low FID here in V7.7.
        fieldToComponentMap.put(ResManager.getFieldID("S_1mthHigh"), this.highMonthlyObj);
        fieldToComponentMap.put(ResManager.getFieldID("S_1mthLow"), this.lowMonthlyObj);

        fieldToComponentMap.put(ResManager.getFieldID("D_UpperStrikePrice"), upperStrikeValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_LowerStrikePrice"), lowerStrikeValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_UpperStrikeDistance"), distanceToUpperValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_LowerStrikeDistance"), distanceToLowerValue);
        
        
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color captionBGColor = ResManager.getColor("ChartQuoteScreen.CaptionBGColor");
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        textColor = ResManager.getColor("TextColor");

//        nameLabelPanel.setBackground(captionBGColor);
//        valueLabelPanel.setBackground(valueBGColor);

        this.setBackground(captionBGColor);
        stricePricePanel.setBackground(captionBGColor);
        openName.setForeground(textColor);
        highName.setForeground(textColor);
        lowName.setForeground(textColor);
        closeName.setForeground(textColor);
        sharesName.setForeground(textColor);
        turnoverName.setForeground(textColor);
        transName.setForeground(textColor);
        lotsizeName.setForeground(textColor);
        currencyName.setForeground(textColor);
        spreadName.setForeground(textColor);

        exercisePriceName.setForeground(textColor);
        IV_Name.setForeground(textColor);
        percentMoneynessName.setForeground(textColor);
        effectiveGearingRatioName.setForeground(textColor);

        openValue.setForeground(textColor);
        highValue.setForeground(textColor);
        lowValue.setForeground(textColor);
        closeValue.setForeground(textColor);
        sharesValue.setForeground(textColor);
        turnoverValue.setForeground(textColor);
        transValue.setForeground(textColor);
        lotsizeValue.setForeground(textColor);
        currencyValue.setForeground(textColor);
        spreadValue.setForeground(textColor);

        exercisePriceValue.setForeground(textColor);
        IV_Value.setForeground(textColor);
        percentMoneynessValue.setForeground(textColor);
        effectiveGearingRatioValue.setForeground(textColor);

        lowerStrikeName.setForeground(textColor);
        distanceToUpperName.setForeground(textColor);
        upperStrikeName.setForeground(textColor);
        distanceToLowerName.setForeground(textColor);

        
        lowerStrikeValue.setForeground(textColor);
        distanceToUpperValue.setForeground(textColor);
        upperStrikeValue.setForeground(textColor);
        distanceToLowerValue.setForeground(textColor);
        
		Color strikeTextColor = ResManager.getColor("Strike.textColor");
        lowerStrikeName.setForeground(strikeTextColor);
        upperStrikeName.setForeground(strikeTextColor);
        
        setHighLowTextAndColor();
        
        //stricePricePanel.setBackground(captionBGColor);
        
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("FieldNameFont");
        // Font valueFont = ResManager.getFont("FieldValueFont");
        Font valueFont = ResManager.getFont("FieldValueMQFont");

        /* set font for name-label */
        openName.setBaseFont(nameFont);
        highName.setBaseFont(nameFont);
        lowName.setBaseFont(nameFont);
        closeName.setBaseFont(nameFont);
        sharesName.setBaseFont(nameFont);
        turnoverName.setBaseFont(nameFont);
        transName.setBaseFont(nameFont);
        lotsizeName.setBaseFont(nameFont);
        currencyName.setBaseFont(nameFont);
        spreadName.setBaseFont(nameFont);

        exercisePriceName.setBaseFont(nameFont);
        IV_Name.setBaseFont(nameFont);
        effectiveGearingRatioName.setBaseFont(nameFont);
        percentMoneynessName.setBaseFont(nameFont);

        /* set font for value-label */
        openValue.setBaseFont(valueFont);
        highValue.setBaseFont(valueFont);
        lowValue.setBaseFont(valueFont);
        closeValue.setBaseFont(valueFont);
        sharesValue.setBaseFont(valueFont);
        turnoverValue.setBaseFont(valueFont);
        transValue.setBaseFont(valueFont);
        lotsizeValue.setBaseFont(valueFont);
        currencyValue.setBaseFont(valueFont);
        spreadValue.setBaseFont(valueFont);

        exercisePriceValue.setBaseFont(valueFont);
        IV_Value.setBaseFont(valueFont);
        // percentMoneynessValue.setBaseFont(valueFont);
        percentMoneynessValue.setBaseFont(nameFont);
        // percentMoneynessValue.setBaseFont(new Font("宋体",Font.BOLD,15));
        effectiveGearingRatioValue.setBaseFont(valueFont);
        
        lowerStrikeName.setBaseFont(nameFont);
        distanceToUpperName.setBaseFont(nameFont);
        upperStrikeName.setBaseFont(nameFont);
        distanceToLowerName.setBaseFont(nameFont);
        
        lowerStrikeValue.setBaseFont(valueFont);
        distanceToUpperValue.setBaseFont(valueFont);
        upperStrikeValue.setBaseFont(valueFont);
        distanceToLowerValue.setBaseFont(valueFont);
    }

    public void setText() {
        openName.setText(ResManager.getText("SingleQuoteScreen.openName"));
        highName.setText(ResManager.getText("SingleQuoteScreen.highName"));
        lowName.setText(ResManager.getText("SingleQuoteScreen.lowName"));
        closeName.setText(ResManager.getText("SingleQuoteScreen.closeName"));
        sharesName.setText(ResManager.getText("SingleQuoteScreen.sharesName"));
        turnoverName.setText(ResManager.getText("SingleQuoteScreen.turnoverName"));
        transName.setText(ResManager.getText("SingleQuoteScreen.transName"));
        lotsizeName.setText(ResManager.getText("ChartQuoteScreen.lotsizeName"));
        currencyName.setText(ResManager.getText("ChartQuoteScreen.currencyName"));
        spreadName.setText(ResManager.getText("SingleQuoteScreen.spreadName"));

        exercisePriceName.setText(ResManager.getText("SingleQuoteScreen.exercisePriceName"));
        IV_Name.setText(ResManager.getText("SingleQuoteScreen.IV_Name"));
        percentMoneynessName.setText(ResManager.getText("ChartQuoteScreen.percentMoneynessName"));
        effectiveGearingRatioName.setText(ResManager.getText("SingleQuoteScreen.effectiveGearingName"));

        upperStrikeName.setText(ResManager.getText("SingleQuoteScreen.UpperStrike"));
        lowerStrikeName.setText(ResManager.getText("SingleQuoteScreen.LowerStrike"));
        distanceToUpperName.setText(ResManager.getText("SingleQuoteScreen.DistanceToUpper"));
        distanceToLowerName.setText(ResManager.getText("SingleQuoteScreen.DistanceToLower"));
        
        setHighLowTextAndColor();
    }
    
    public void active() {
    	super.active();
    }

    public void inactive() {
    	InlineWarrantPopup.getInstance().inactive();
        InlineWarrantPopup.getInstance().setVisible(false);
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
