package com.etnet.ui.miq.medsinglequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;

import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;

import javax.swing.JPanel;
import javax.swing.JSeparator;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.RefreshableObj;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLabel4FontFactor;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.singlequote.ExNominalLabel;
import com.etnet.ui.singlequote.InlineWarrantListener;
import com.etnet.ui.singlequote.InlineWarrantPopup;
import com.etnet.ui.util.GeneralUtilities;
import com.etnet.ui.translog.Util;
public class CommonDataPanel_War extends IQPanel {
    /* name-labels */
    private IQLabel nominalName;
    private IQLabel chgName;
    private IQLabel percentChgName;
    private JSeparator nameSplitLine_01;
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
    private IQLabel IEP_IEV_Name;

    private IQLabel exercisePriceName;
    private IQLabel IV_Name;
    private IQLabel effectiveGearingRatioName;
    private IQLabel percentPremiumName;
    
    private IQLabel upperStrikeName;
    private IQLabel lowerStrikeName;
    private IQLabel potentialReturnName;
    private IQLabel distanceToStrikeName;
    private InlineWarrantListener limitStrikeListener;
	
	private JPanel[] nameLabelEmpty = new JPanel[17];
    private JPanel[] valueLabelEmpty = new JPanel[17];
    
    private JPanel  stricePricePanel = new JPanel();

    /* value-labels */
    private ExNominalLabel nominalValue;
    private IQLabel chgValue;
    private IQLabel percentChgValue;
    private JSeparator valueSplitLine_01;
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
    private IQLabel IEP_IEV_Value;

    private IQLabel exercisePriceValue;
    private IQLabel IV_Value;
    private IQLabel effectiveGearingRatioValue;
    private IQLabel percentPremiumValue;

    private IQLabel upperStrikeValue;
    private IQLabel lowerStrikeValue;
    private IQLabel potentialReturnValue;
    private IQLabel distanceToStrikeValue;
    
    private RefreshableObj high52WeekObj;
    private RefreshableObj low52WeekObj;
    private Double high52Week;
    private Double low52Week;
    private Double high;
    private Double low;

    private String IEP = "";
    private String IEV = "";

    private JPanel nameLabelPanel;
    private JPanel valueLabelPanel;

    private Color colNameColor = null;
    private RefreshableObj CASTriggerRefreshObj;
    protected boolean isDayCloseFieldReturn;

    public CommonDataPanel_War(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    @Override
    public void clearData() {
        nominalValue.clearData();
        chgValue.setText("");
        percentChgValue.setText("");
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
        IEP_IEV_Value.setText("/0");

        exercisePriceValue.setText("");
        IV_Value.setText("");
        effectiveGearingRatioValue.setText("");
        percentPremiumValue.setText("");

        IEP = "";
        IEV = "";

        high52Week = null;
        low52Week = null;
        high = null;
        low = null;

        highValue.setForeground(colNameColor);
        lowValue.setForeground(colNameColor);
        isDayCloseFieldReturn = false;
        
        
        upperStrikeValue.setText("");
        lowerStrikeValue.setText("");
        potentialReturnValue.setText("");
        distanceToStrikeValue.setText("");
    }

    private void createGUI() {
        createNameLabels();
        createValueLabels();

        nameLabelPanel = new JPanel();
        valueLabelPanel = new JPanel();

        for(int i=0; i< nameLabelEmpty.length; i++) {
	        nameLabelEmpty[i] = new JPanel();
	        valueLabelEmpty[i] = new JPanel();
        }
		
        boolean isInlineWarrant = false;
        this.changeLayout(isInlineWarrant);
    }
    
    private void changeLayout(boolean isInlineWarrant) {
    	// this.setColor();
    	this.removeAll();
//    	nameLabelPanel.removeAll();
//    	valueLabelPanel.removeAll();    
        double[] rowSize = new double[19];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == 3) {
                rowSize[i] = 2;
            } else if (i == (rowSize.length - 1)) {
                rowSize[i] = TableLayout.FILL;
                continue;
            } else {
                rowSize[i] = 1.0 / (rowSize.length - 1);
            }
        }
        // double[][] size = { { 2, TableLayout.FILL }, rowSize };
        //double[][] size = { { 0, TableLayout.FILL }, rowSize };
        double[][] size = { { 0, TableLayout.FILL, 0, TableLayout.FILL  }, rowSize };
        TableLayout tableLayout = new TableLayout(size);
        this.setLayout(tableLayout);
        
//        nameLabelPanel.setLayout(tableLayout);
//        valueLabelPanel.setLayout(tableLayout);
//        chgName.setBackground(Color.RED);
//        chgName.setOpaque(true);
//        chgName.setForeground(Color.yellow);
        //chgName.setOpaque(false);
        
        int col = 1;
        int row = 0;
        String dot = ",";
        this.add(nominalName, col + dot + (row++));
        this.add(chgName, col + dot + (row++));
        this.add(percentChgName, col + dot + (row++));
        this.add(nameSplitLine_01, "0, " + row + dot + col + dot + (row++));
        this.add(openName, col + dot + (row++));
        this.add(highName, col + dot + (row++));
        this.add(lowName, col + dot + (row++));
        this.add(closeName, col + dot + (row++));
        this.add(sharesName, col + dot + (row++));
        this.add(turnoverName, col + dot + (row++));
        this.add(transName, col + dot + (row++));
        this.add(lotsizeName, col + dot + (row++));
        this.add(currencyName, col + dot + (row++));
        this.add(IEP_IEV_Name, col + dot + (row++));
        this.add(spreadName, col + dot + (row++));
        if(isInlineWarrant) {
        	this.add(upperStrikeName, col + dot + (row++));
        	this.add(lowerStrikeName, col + dot + (row++));
        	this.add(potentialReturnName, col + dot + (row++));
        	this.add(distanceToStrikeName, col + dot + (row++));
        } else {
        	this.add(exercisePriceName, col + dot + (row++));
        	this.add(IV_Name, col + dot + (row++));
        	this.add(effectiveGearingRatioName, col + dot + (row++));
        	this.add(percentPremiumName, col + dot + (row++));
        }
        col = 3;
        row = 0;
        this.add(nominalValue, col + dot + (row++));
        this.add(chgValue, col + dot + (row++));
        this.add(percentChgValue, col + dot + (row++));
        this.add(valueSplitLine_01, "0, " + row + dot + col + dot + (row++));
        this.add(openValue, col + dot + (row++));
        this.add(highValue, col + dot + (row++));
        this.add(lowValue, col + dot + (row++));
        this.add(closeValue, col + dot + (row++));
        this.add(sharesValue, col + dot + (row++));
        this.add(turnoverValue, col + dot + (row++));
        this.add(transValue, col + dot + (row++));
        this.add(lotsizeValue, col + dot + (row++));
        this.add(currencyValue, col + dot + (row++));
        this.add(IEP_IEV_Value, col + dot + (row++));
        this.add(spreadValue, col + dot + (row++));
        
        if(isInlineWarrant) {
        	this.add(upperStrikeValue, col + dot + (row++));
        	this.add(lowerStrikeValue, col + dot + (row++));
        	this.add(potentialReturnValue, col + dot + (row++));
        	this.add(distanceToStrikeValue, col + dot + (row++));
        } else {
        	this.add(exercisePriceValue, col + dot + (row++));
        	this.add(IV_Value, col + dot + (row++));
        	this.add(effectiveGearingRatioValue, col + dot + (row++));
        	this.add(percentPremiumValue, col + dot + (row++));
        }
        
        this.stricePricePanel.removeAll();
        
		stricePricePanel.setVisible(false);
        if(isInlineWarrant) {
        	// stricePricePanel.removeAll();
        	stricePricePanel.setVisible(true);
	        this.add(stricePricePanel,"0,15,3,16");
	        
	        double[][] size4StricePricePanel = { { 0, TableLayoutConstants.FILL, 0, TableLayoutConstants.FILL },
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
		
        
//        this.setLayout(new TableLayout(new double[][] { { 0.5	, TableLayout.FILL }, { TableLayout.FILL } }));
//        this.add(nameLabelPanel, "0, 0");
//        this.add(valueLabelPanel, "1, 0");
    }
    


    private void createNameLabels() {
        nominalName = new IQLabel();
        chgName = new IQLabel();
        percentChgName = new IQLabel();
        nameSplitLine_01 = new JSeparator();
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
        IEP_IEV_Name = new IQLabel();

        exercisePriceName = new IQLabel();
        IV_Name = new IQLabel();
        effectiveGearingRatioName = new IQLabel();
        percentPremiumName = new IQLabel();
        
        upperStrikeName = new IQLabel();
        lowerStrikeName = new IQLabel();
        double ratio  = 1.0;
        limitStrikeListener = new InlineWarrantListener(lowerStrikeName, ratio);
        potentialReturnName = new IQLabel();
        distanceToStrikeName = new IQLabel();
        
        CASTriggerRefreshObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                String[] flag;
                if (value != null && (flag = value.toString().split("\\|")).length == 2) {
                    isDayCloseFieldReturn = true;
                    if ("C".equalsIgnoreCase(flag[1])) {
                        nominalName.setText(ResManager.getText("SingleQuoteScreen.Closing"));
                    } else {
                        nominalName.setText(ResManager.getText("SingleQuoteScreen.nominalName"));
                    }
                }
            }
        };
    }

    private void createValueLabels() {
        nominalValue = new ExNominalLabel(false);
        chgValue = new IQLabel("") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                nominalValue.setChange((Double) value);
            }
        };
        openValue = new IQLabel("");
        highValue = new IQLabel("") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                high = (value != null) ? ((Double) value) : null;
                judge52WeekHighLow(true);
            }
        };
        lowValue = new IQLabel("") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                low = (value != null) ? ((Double) value) : null;
                judge52WeekHighLow(false);
            }
        };
        high52WeekObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                high52Week = (value != null) ? ((Double) value) : null;
                judge52WeekHighLow(true);
            }
        };
        low52WeekObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                low52Week = (value != null) ? ((Double) value) : null;
                judge52WeekHighLow(false);
            }
        };
        valueSplitLine_01 = new JSeparator();
        closeValue = new IQLabel("");
        sharesValue = new IQLabel("");
        turnoverValue = new IQLabel("");
        transValue = new IQLabel("");
        lotsizeValue = new IQLabel("");
        percentChgValue = new IQLabel("");
        currencyValue = new IQLabel("") {
            @Override
            public void refresh(String fieldID, Object value) {
                if (value != null) {
                    if (!isDayCloseFieldReturn) {
                        // this add in 7.8 version, discuss with stephen and andrew, they agree do this.
                        // this logic maybe not good , but if can make business good, because of it can fix flash , when nominal text be change.
                        // if this code is valid code, because of only currency field value can be get always in client(if not currency , it also come back "()").
                        nominalName.setText(ResManager.getText("SingleQuoteScreen.nominalName"));
                    }
                    String currency = "";
                    try {
                        currency = GeneralUtilities.formmaterCurrency(this.formatter.format(value));
                    } catch (Exception e) {
                        currency = value.toString();
                    }
                    this.setText(currency);
                }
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

        IEP_IEV_Value = new IQLabel("") {
            Formatter iepFormatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
            Formatter ievFormatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);

            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("IEP"))) {
                    IEP = iepFormatter.format(value);
                } else if (fieldID.equals(ResManager.getFieldID("IEV"))) {
                    IEV = ievFormatter.format(value);
                }
                this.setText(IEP + "/" + IEV);
            }
        };

        exercisePriceValue = new IQLabel();
        IV_Value = new IQLabel();
        effectiveGearingRatioValue = new IQLabel();
        percentPremiumValue = new IQLabel();

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        chgValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);
        percentChgValue.setFormatter(formatter);
        percentPremiumValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL_NONCOMMA);
        nominalValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        openValue.setFormatter(formatter);
        highValue.setFormatter(formatter);
        lowValue.setFormatter(formatter);
        closeValue.setFormatter(formatter);
        exercisePriceValue.setFormatter(formatter);
        IV_Value.setFormatter(formatter);
        effectiveGearingRatioValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
        sharesValue.setFormatter(formatter);
        turnoverValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        transValue.setFormatter(formatter);
        lotsizeValue.setFormatter(formatter);
        currencyValue.setFormatter(formatter);

        nominalValue.setHorizontalAlignment(IQLabel.LEFT);
        chgValue.setHorizontalAlignment(IQLabel.LEFT);
        percentChgValue.setHorizontalAlignment(IQLabel.LEFT);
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
        IEP_IEV_Value.setHorizontalAlignment(IQLabel.LEFT);
        
        
        upperStrikeValue = new IQLabel();
        lowerStrikeValue = new IQLabel();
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
        potentialReturnValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));
        distanceToStrikeValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));        

        this.stricePricePanel.addMouseListener(limitStrikeListener);
    }

    private void judge52WeekHighLow(boolean isJudgeHigh) {
        if (isJudgeHigh && (high != null) && (high52Week != null) && (high > high52Week)) {
            highValue.setForeground(ResManager.getColor(StaticConst.COLOR_UP));
        } else if ((low != null) && (low52Week != null) && (low < low52Week)) {
            lowValue.setForeground(ResManager.getColor(StaticConst.COLOR_DOWN));
        }
    }
    
    public void active() {
    	super.active();
    }

    public void inactive() {
	   	InlineWarrantPopup.getInstance().inactive();
    	InlineWarrantPopup.getInstance().setVisible(false);
    	// this.limitStrikeListener.setCode(null, null);
    }
    
    public void changeSecCode(String newCode) {
    	int newSecType = Util.getWarrantType(newCode);
        boolean isInlineWarrant = false;
    	String inlineCode = null;
    	String underlyingCode = null;
    
        if(newSecType == DataLoadScreen.SEC_TYPE_WAR_INL) {
        	isInlineWarrant = true;
        	inlineCode = newCode;
        	underlyingCode = Util.getUnderlyingCode(inlineCode);
        }
        
        
        InlineWarrantPopup.getInstance().setVisible(false);
        
	    this.limitStrikeListener.setCode(underlyingCode, inlineCode);
        
        this.changeLayout(isInlineWarrant);
    }
    
    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("nominal"), nominalValue);
        fieldToComponentMap.put(ResManager.getFieldID("change"), chgValue);
        fieldToComponentMap.put(ResManager.getFieldID("perChange"), percentChgValue);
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
        fieldToComponentMap.put(ResManager.getFieldID("IEP"), IEP_IEV_Value);
        fieldToComponentMap.put(ResManager.getFieldID("IEV"), IEP_IEV_Value);
        fieldToComponentMap.put(ResManager.getFieldID("52WkHigh"), high52WeekObj);
        fieldToComponentMap.put(ResManager.getFieldID("52WkLow"), low52WeekObj);
        fieldToComponentMap.put(ResManager.getFieldID("exercsePrice"), exercisePriceValue);
        fieldToComponentMap.put(ResManager.getFieldID("perIV"), IV_Value);
        fieldToComponentMap.put(ResManager.getFieldID("effectiveGearingRatio"), effectiveGearingRatioValue);
        fieldToComponentMap.put(ResManager.getFieldID("perPremium"), percentPremiumValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_DayClose"), this.CASTriggerRefreshObj);
		
        fieldToComponentMap.put(ResManager.getFieldID("D_UpperStrikePrice"), upperStrikeValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_LowerStrikePrice"), lowerStrikeValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_PotentialReturn"), potentialReturnValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_StrikeDistanceRate"), distanceToStrikeValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_isInTheRange"), distanceToStrikeValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_StrikeWidth"), distanceToStrikeValue);
        
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color gridLineColor = ResManager.getColor("GridLineColor");
        colNameColor = ResManager.getColor("ColNameColor");

//        nameLabelPanel.setBackground(colNameColor);
//        valueLabelPanel.setBackground(colNameColor);

        nominalName.setForeground(colNameColor);
        chgName.setForeground(colNameColor);
        percentChgName.setForeground(colNameColor);
        openName.setForeground(colNameColor);
        highName.setForeground(colNameColor);
        lowName.setForeground(colNameColor);
        closeName.setForeground(colNameColor);
        sharesName.setForeground(colNameColor);
        turnoverName.setForeground(colNameColor);
        transName.setForeground(colNameColor);
        lotsizeName.setForeground(colNameColor);
        currencyName.setForeground(colNameColor);
        spreadName.setForeground(colNameColor);
        IEP_IEV_Name.setForeground(colNameColor);

        exercisePriceName.setForeground(colNameColor);
        IV_Name.setForeground(colNameColor);
        effectiveGearingRatioName.setForeground(colNameColor);
        percentPremiumName.setForeground(colNameColor);

        nominalValue.setColor();
        nominalValue.setBackground(valueBGColor);
        chgValue.setForeground(colNameColor);
        percentChgValue.setForeground(colNameColor);
        openValue.setForeground(colNameColor);
        highValue.setForeground(colNameColor);
        lowValue.setForeground(colNameColor);
        closeValue.setForeground(colNameColor);
        sharesValue.setForeground(colNameColor);
        turnoverValue.setForeground(colNameColor);
        transValue.setForeground(colNameColor);
        lotsizeValue.setForeground(colNameColor);
        currencyValue.setForeground(colNameColor);
        spreadValue.setForeground(colNameColor);
        IEP_IEV_Value.setForeground(colNameColor);

        exercisePriceValue.setForeground(colNameColor);
        IV_Value.setForeground(colNameColor);
        effectiveGearingRatioValue.setForeground(colNameColor);
        percentPremiumValue.setForeground(colNameColor);

        nameSplitLine_01.setForeground(gridLineColor);
        nameSplitLine_01.setBackground(valueBGColor);
        valueSplitLine_01.setForeground(gridLineColor);
        valueSplitLine_01.setBackground(valueBGColor);
        
        Color textColor  = colNameColor;
        
        
       
        
        potentialReturnName.setForeground(textColor);
        distanceToStrikeName.setForeground(textColor);
        
        lowerStrikeValue.setForeground(textColor);
        
        upperStrikeValue.setForeground(textColor);
        
        potentialReturnValue.setForeground(textColor);
        distanceToStrikeValue.setForeground(textColor);

		Color strikeTextColor = ResManager.getColor("Strike.textColor");
        lowerStrikeName.setForeground(strikeTextColor);
        upperStrikeName.setForeground(strikeTextColor);
        
		
		this.setBackground(valueBGColor);
		stricePricePanel.setBackground(valueBGColor);
		stricePricePanel.setOpaque(true);
		//stricePricePanel.setOpaque(false);
        //stricePricePanel.setOpaque(false); 
        
        for(int i=0; i< nameLabelEmpty.length; i++) {
	        nameLabelEmpty[i].setBackground(valueBGColor);
	        valueLabelEmpty[i].setBackground(valueBGColor);
	        
	        nameLabelEmpty[i].setForeground(textColor);
	        valueLabelEmpty[i].setForeground(textColor);
	        
	        valueLabelEmpty[i].setOpaque(true);
	        nameLabelEmpty[i].setOpaque(true);
        }
		
		upperStrikeName.setBackground(valueBGColor);
        lowerStrikeName.setBackground(valueBGColor);
        
        upperStrikeName.setOpaque(true);
        lowerStrikeName.setOpaque(true);
        
		upperStrikeValue.setBackground(valueBGColor);
        lowerStrikeValue.setBackground(valueBGColor);
        
        upperStrikeValue.setOpaque(true);
        lowerStrikeValue.setOpaque(true);
        
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("MedSingleQuoteScreen.FieldNameFont");
        Font valueFont = ResManager.getFont("MedSingleQuoteScreen.FieldValueFont");
        Font nominalValueBigFont = ResManager.getFont("MedSingleQuoteScreen.NominalValueBigFont");

        /* set font for name-label */
        nominalName.setBaseFont(nameFont);
        chgName.setBaseFont(nameFont);
        percentChgName.setBaseFont(nameFont);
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
        IEP_IEV_Name.setBaseFont(nameFont);

        exercisePriceName.setBaseFont(nameFont);
        IV_Name.setBaseFont(nameFont);
        effectiveGearingRatioName.setBaseFont(nameFont);
        percentPremiumName.setBaseFont(nameFont);

        /* set font for value-label */
        nominalValue.setBaseFont(nominalValueBigFont);
        chgValue.setBaseFont(valueFont);
        percentChgValue.setBaseFont(valueFont);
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
        IEP_IEV_Value.setBaseFont(valueFont);

        exercisePriceValue.setBaseFont(valueFont);
        IV_Value.setBaseFont(valueFont);
        effectiveGearingRatioValue.setBaseFont(valueFont);
        percentPremiumValue.setBaseFont(valueFont);
        
        
        
        lowerStrikeName.setBaseFont(nameFont);
        
        upperStrikeName.setBaseFont(nameFont);
        
        potentialReturnName.setBaseFont(nameFont);
        distanceToStrikeName.setBaseFont(nameFont);
        
        lowerStrikeValue.setBaseFont(valueFont);
        
        upperStrikeValue.setBaseFont(valueFont);
        
        potentialReturnValue.setBaseFont(valueFont);
        distanceToStrikeValue.setBaseFont(valueFont);
    }

    public void setText() {
        nominalName.setText(ResManager.getText("SingleQuoteScreen.nominalName"));
        chgName.setText(ResManager.getText("SingleQuoteScreen.chgName"));
        percentChgName.setText(ResManager.getText("SingleQuoteScreen.percentChgName"));
        openName.setText(ResManager.getText("SingleQuoteScreen.openName"));
        highName.setText(ResManager.getText("SingleQuoteScreen.highName"));
        lowName.setText(ResManager.getText("SingleQuoteScreen.lowName"));
        closeName.setText(ResManager.getText("SingleQuoteScreen.closeName"));
        sharesName.setText(ResManager.getText("SingleQuoteScreen.sharesName"));
        turnoverName.setText(ResManager.getText("SingleQuoteScreen.turnoverName"));
        transName.setText(ResManager.getText("SingleQuoteScreen.transName"));
        lotsizeName.setText(ResManager.getText("MedSingleQuoteScreen.LotsizeText"));
        currencyName.setText(ResManager.getText("MedSingleQuoteScreen.CurrencyText"));
        spreadName.setText(ResManager.getText("SingleQuoteScreen.spreadName"));
        IEP_IEV_Name.setText(ResManager.getText("MedSingleQuoteScreen.IEP_IEV_Text"));

        exercisePriceName.setText(ResManager.getText("MedSingleQuoteScreen.exercisePriceName"));
        IV_Name.setText(ResManager.getText("SingleQuoteScreen.IV_Name"));
        effectiveGearingRatioName.setText(ResManager.getText("MedSingleQuoteScreen.effectiveGearingName"));
        percentPremiumName.setText(ResManager.getText("SingleQuoteScreen.percentPremiumName"));
        
        upperStrikeName.setText(ResManager.getText("SingleQuoteScreen.UpperStrike"));
        lowerStrikeName.setText(ResManager.getText("SingleQuoteScreen.LowerStrike"));
        potentialReturnName.setText(ResManager.getText("SingleQuoteScreen.PotentialReturn"));
        distanceToStrikeName.setText(ResManager.getText("SingleQuoteScreen.DistanceToStrike2"));
        
    }
}
