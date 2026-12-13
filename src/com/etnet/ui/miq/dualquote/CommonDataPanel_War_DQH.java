package com.etnet.ui.miq.dualquote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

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
import com.etnet.ui.singlequote.ExNominalLabel;
import com.etnet.ui.singlequote.InlineWarrantListener;
import com.etnet.ui.singlequote.InlineWarrantPopup;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.GeneralUtilities;

public class CommonDataPanel_War_DQH extends IQPanel {
    /* name-labels */
    private IQLabel nominalName;
    private IQLabel chgName;
    private IQLabel openName;
    private IQLabel highName;
    private IQLabel closeName;
    private IQLabel sharesName;
    private IQLabel turnoverName;
    private IQLabel transName;
    private IQLabel lotsizeName;
    // private IQLabel PE_Name;
    // private IQLabel percentYieldName;
    private IQLabel exercisePriceName;
    private IQLabel percentPremiumName;

    /* value-labels */
    private ExNominalLabel nominalValue;
    private IQLabel chgValue;
    private IQLabel openValue;

    private JPanel highLowPanel;
    private IQLabel highValue;
    private IQLabel lowValue;

    private IQLabel closeValue;
    private IQLabel sharesValue;
    private IQLabel turnoverValue;
    private IQLabel transValue;
    private IQLabel lotsizeValue;
    // private IQLabel PE_Value;
    // private IQLabel percentYieldValue;
    private IQLabel exercisePriceValue;
    private IQLabel percentPremiumValue;

    private RefreshableObj high52WeekObj;
    private RefreshableObj low52WeekObj;
    private Double high52Week;
    private Double low52Week;
    private Double high;
    private Double low;

    private String chg = "";
    private String perChg = "";
    private String highStr = "";
    private String lowStr = "";

    private JPanel nameLabelPanel;
    private JPanel valueLabelPanel;
    private Color colNameColor = null;

    private JPanel  stricePricePanel = new JPanel();
    private IQLabel upperStrikeName;
    private IQLabel lowerStrikeName;
    private IQLabel upperStrikeValue;
    private IQLabel lowerStrikeValue;    
    private InlineWarrantListener limitStrikeListener;
    
    public CommonDataPanel_War_DQH(Screen screen) {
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
        openValue.setText("");
        highValue.setText("");
        lowValue.setText("");
        closeValue.setText("");
        sharesValue.setText("0");
        turnoverValue.setText("0");
        transValue.setText("0");
        lotsizeValue.setText("");
        // PE_Value.setText("");
        // percentYieldValue.setText("");
        exercisePriceValue.setText("");
        percentPremiumValue.setText("");
        
        upperStrikeValue.setText("");
        lowerStrikeValue.setText(""); 

        chg = "";
        perChg = "";
        highStr = "";
        lowStr = "";

        high52Week = null;
        low52Week = null;
        high = null;
        low = null;

        highValue.setForeground(colNameColor);
        lowValue.setForeground(colNameColor);
    }
    
    private void createGUI() {
        createNameLabels();
        createValueLabels();
        
        boolean isInlineWarrant = false;
        this.changeLayout(isInlineWarrant);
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
        
        InlineWarrantPopup.getInstance().setVisible(false);
    }
    
    
    private void changeLayout(boolean isInlineWarrant) {
    	this.removeAll();
        double[] rowSize = new double[11];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == (rowSize.length - 1)) {
                rowSize[i] = TableLayout.FILL;
                continue;
            } else {
                rowSize[i] = 1.0 / (rowSize.length);
            }
        }

        double[][] size = { {0, 0.4, 0, TableLayout.FILL }, rowSize };
        TableLayout tableLayout = new TableLayout(size);
        this.setLayout(tableLayout);

        int col = 1;
        int row = 0;
        String dot = ",";
        this.add(nominalName, col + dot + (row++));
        this.add(chgName, col + dot + (row++));
        this.add(openName, col + dot + (row++));
        this.add(highName, col + dot + (row++));
        this.add(closeName, col + dot + (row++));
        this.add(sharesName, col + dot + (row++));
        this.add(turnoverName, col + dot + (row++));
        this.add(transName, col + dot + (row++));
        this.add(lotsizeName, col + dot + (row++));
        if(isInlineWarrant) {
        	this.add(upperStrikeName, col + dot + (row++));
        	this.add(lowerStrikeName, col + dot + (row++));
        }else{
	        this.add(exercisePriceName, col + dot + (row++));
	        this.add(percentPremiumName, col + dot + (row++));
        }

        col = 3;
        row = 0;
        this.add(nominalValue, col + dot + (row++));
        this.add(chgValue, col + dot + (row++));
        this.add(openValue, col + dot + (row++));

        this.add(highLowPanel, col + dot + (row++));

        this.add(closeValue, col + dot + (row++));
        this.add(sharesValue, col + dot + (row++));
        this.add(turnoverValue, col + dot + (row++));
        this.add(transValue, col + dot + (row++));
        this.add(lotsizeValue, col + dot + (row++));
        if(isInlineWarrant) {
        	this.add(upperStrikeValue, col + dot + (row++));
        	this.add(lowerStrikeValue, col + dot + (row++));
        }else {
	        this.add(exercisePriceValue, col + dot + (row++));
	        this.add(percentPremiumValue, col + dot + (row++));
        }
        
        // 9., 10.
        this.stricePricePanel.removeAll();
		stricePricePanel.setVisible(false);
        if(isInlineWarrant) {
        	// stricePricePanel.removeAll();
        	stricePricePanel.setVisible(true);
	        this.add(stricePricePanel,"0,9,3,10");
	        
	        double[][] size4StricePricePanel = { { 0, 0.4, 0, TableLayout.FILL },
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

    }
    
    private void createNameLabels() {
        nominalName = new IQLabel();
        chgName = new IQLabel();
        openName = new IQLabel();
        highName = new IQLabel();
        closeName = new IQLabel();
        sharesName = new IQLabel();
        turnoverName = new IQLabel();
        transName = new IQLabel();
        lotsizeName = new IQLabel();
        // PE_Name = new IQLabel();
        // percentYieldName = new IQLabel();
        exercisePriceName = new IQLabel();
        percentPremiumName = new IQLabel();
        
        upperStrikeName = new IQLabel();
        lowerStrikeName = new IQLabel();
        limitStrikeListener = new InlineWarrantListener(lowerStrikeName);
        
    }

    private void createValueLabels() {
        nominalValue = new ExNominalLabel(false);
        chgValue = new IQLabel("") {
            Formatter chgFormatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
            Formatter perChgFormatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);

            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("change"))) {
                    chg = chgFormatter.format(value);
                    nominalValue.setChange((Double) value);
                } else if (fieldID.equals(ResManager.getFieldID("perChange"))) {
                    perChg = perChgFormatter.format(value);
                }
                this.setText(chg + " / " + perChg);
            }
        };

        highLowPanel = new JPanel();
        openValue = new IQLabel("");
        highValue = new IQLabel("") {
            @Override
            public void refresh(String fieldID, Object value) {
                // super.refresh(fieldID, value);
                // high = (value != null) ? ((Double) value) : null;
                // judge52WeekHighLow(true);
                // Double high = (value != null) ? ((Double) value) : null;
                Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
                if (fieldID.equals(ResManager.getFieldID("high"))) {
                    high = (value != null) ? ((Double) value) : null;
                    if (high != null && high.doubleValue() > 1000.00) {
                        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_1_DECIMAL);
                    }
                    highStr = formatter.format(value);
                    // System.err.println("highStr=" + highStr);
                    // nominalValue.setChange((Double) value);
                }

                double highValueSize = CommonDataPanel_DQH.getLayoutSize(highStr);
                double[][] highLowLayoutSize = new double[][] { { highValueSize, TableLayout.FILL },
                        { TableLayout.FILL } };
                highLowPanel.setLayout(new TableLayout(highLowLayoutSize));
                highLowPanel.add(highValue, "0, 0");
                highLowPanel.add(lowValue, "1, 0");

                this.setText(highStr); // + " / " + lowStr);

                // this.setText(highStr + " / " + lowStr);
                judge52WeekHighLow(true);
            }
        };

        lowValue = new IQLabel("") {
            @Override
            public void refresh(String fieldID, Object value) {
                // super.refresh(fieldID, value);
                // high = (value != null) ? ((Double) value) : null;
                // judge52WeekHighLow(true);

                Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
                if (fieldID.equals(ResManager.getFieldID("low"))) {
                    low = (value != null) ? ((Double) value) : null;
                    if (low != null && low.doubleValue() > 1000.00) {
                        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_1_DECIMAL);
                    }

                    lowStr = formatter.format(value);

                }

                this.setText("/ " + lowStr);

                judge52WeekHighLow(true);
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
        closeValue = new IQLabel("");
        sharesValue = new IQLabel("");
        turnoverValue = new IQLabel("");
        transValue = new IQLabel("");
        lotsizeValue = new IQLabel("") {
            private String currency = "";
            private String lotsizeStr = "";

            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("boardLot"))) {
                    if (formatter != null) {
                        lotsizeStr = formatter.format(value);
                    }
                } else if (fieldID.equals(ResManager.getFieldID("currency"))) {
                    if (value != null) {
                        try {
                            currency = GeneralUtilities.formmaterCurrency(this.formatter.format(value));
                        } catch (Exception e) {
                            currency = value.toString();
                        }
                    }
                }
                this.setText(lotsizeStr + " / " + currency);
            }
        };

        // PE_Value = new IQLabel();
        // percentYieldValue = new IQLabel();
        exercisePriceValue = new IQLabel();
        percentPremiumValue = new IQLabel();

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL_NONCOMMA);
        nominalValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        openValue.setFormatter(formatter);
        closeValue.setFormatter(formatter);
        // PE_Value.setFormatter(formatter);
        exercisePriceValue.setFormatter(formatter);

        // formatter =
        // FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_P_SIGN);
        // percentYieldValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);
        percentPremiumValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
        sharesValue.setFormatter(formatter);
        turnoverValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        transValue.setFormatter(formatter);
        lotsizeValue.setFormatter(formatter);

        nominalValue.setHorizontalAlignment(IQLabel.LEFT);
        chgValue.setHorizontalAlignment(IQLabel.LEFT);
        openValue.setHorizontalAlignment(IQLabel.LEFT);
        highValue.setHorizontalAlignment(IQLabel.LEFT);
        closeValue.setHorizontalAlignment(IQLabel.LEFT);
        sharesValue.setHorizontalAlignment(IQLabel.LEFT);
        turnoverValue.setHorizontalAlignment(IQLabel.LEFT);
        transValue.setHorizontalAlignment(IQLabel.LEFT);
        lotsizeValue.setHorizontalAlignment(IQLabel.LEFT);
        
        upperStrikeValue = new IQLabel();
        lowerStrikeValue = new IQLabel();
        upperStrikeValue.setHorizontalAlignment(IQLabel.LEFT);
        lowerStrikeValue.setHorizontalAlignment(IQLabel.LEFT);
        
        upperStrikeValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));
        lowerStrikeValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));
        this.stricePricePanel.addMouseListener(limitStrikeListener);
    }

    private void judge52WeekHighLow(boolean isJudgeHigh) {
        if (isJudgeHigh && (high != null) && (high52Week != null) && (high > high52Week)) {
            highValue.setForeground(ResManager.getColor(StaticConst.COLOR_UP));
        } else if ((low != null) && (low52Week != null) && (low < low52Week)) {
            lowValue.setForeground(ResManager.getColor(StaticConst.COLOR_DOWN));
        }
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("nominal"), nominalValue);
        fieldToComponentMap.put(ResManager.getFieldID("change"), chgValue);
        fieldToComponentMap.put(ResManager.getFieldID("perChange"), chgValue);
        fieldToComponentMap.put(ResManager.getFieldID("open"), openValue);
        fieldToComponentMap.put(ResManager.getFieldID("high"), highValue);
        fieldToComponentMap.put(ResManager.getFieldID("low"), lowValue);
        fieldToComponentMap.put(ResManager.getFieldID("close"), closeValue);
        fieldToComponentMap.put(ResManager.getFieldID("volume"), sharesValue);
        fieldToComponentMap.put(ResManager.getFieldID("turnover"), turnoverValue);
        fieldToComponentMap.put(ResManager.getFieldID("noOfTransaction"), transValue);
        fieldToComponentMap.put(ResManager.getFieldID("boardLot"), lotsizeValue);
        fieldToComponentMap.put(ResManager.getFieldID("currency"), lotsizeValue);
        fieldToComponentMap.put(ResManager.getFieldID("52WkHigh"), high52WeekObj);
        fieldToComponentMap.put(ResManager.getFieldID("52WkLow"), low52WeekObj);
        // fieldToComponentMap.put(ResManager.getFieldID("PERatio"), PE_Value);
        // fieldToComponentMap.put(ResManager.getFieldID("perYield"),
        // percentYieldValue);
        fieldToComponentMap.put(ResManager.getFieldID("exercsePrice"), exercisePriceValue);
        fieldToComponentMap.put(ResManager.getFieldID("perPremium"), percentPremiumValue);
        
        fieldToComponentMap.put(ResManager.getFieldID("D_UpperStrikePrice"), upperStrikeValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_LowerStrikePrice"), lowerStrikeValue);

        
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        colNameColor = ResManager.getColor("ColNameColor");
        this.setBackground(valueBGColor);
        stricePricePanel.setBackground(valueBGColor);
//        nameLabelPanel.setBackground(valueBGColor);
//        valueLabelPanel.setBackground(valueBGColor);

      
        nominalName.setForeground(colNameColor);
        chgName.setForeground(colNameColor);
        openName.setForeground(colNameColor);
        highName.setForeground(colNameColor);
        closeName.setForeground(colNameColor);
        sharesName.setForeground(colNameColor);
        turnoverName.setForeground(colNameColor);
        transName.setForeground(colNameColor);
        lotsizeName.setForeground(colNameColor);

        // PE_Name.setForeground(colNameColor);
        // percentYieldName.setForeground(colNameColor);
        exercisePriceName.setForeground(colNameColor);
        percentPremiumName.setForeground(colNameColor);

        nominalValue.setColor();
        nominalValue.setBackground(valueBGColor);
        nominalValue.setUpImage(ResManager.getIcon(StaticConst.ICON_ARROW_UP_4_MIQ_DQ));
        nominalValue.setDownImage(ResManager.getIcon(StaticConst.ICON_ARROW_DOWN_4_MIQ_DQ));
        chgValue.setForeground(colNameColor);
        openValue.setForeground(colNameColor);

        highValue.setForeground(colNameColor);
        lowValue.setForeground(colNameColor);
        closeValue.setForeground(colNameColor);
        highLowPanel.setBackground(valueBGColor);

        sharesValue.setForeground(colNameColor);
        turnoverValue.setForeground(colNameColor);
        transValue.setForeground(colNameColor);
        lotsizeValue.setForeground(colNameColor);

        // PE_Value.setForeground(colNameColor);
        // percentYieldValue.setForeground(colNameColor);
        exercisePriceValue.setForeground(colNameColor);
        percentPremiumValue.setForeground(colNameColor);
        
        Color textColor = colNameColor;
        lowerStrikeValue.setForeground(textColor);
        //distanceToUpperValue.setForeground(textColor);
        upperStrikeValue.setForeground(textColor);
        //distanceToLowerValue.setForeground(textColor);
        
		Color strikeTextColor = ResManager.getColor("Strike.textColor");
        lowerStrikeName.setForeground(strikeTextColor);
        upperStrikeName.setForeground(strikeTextColor);
        
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("MiqMQ.FieldNameFont");
        Font valueFont = ResManager.getFont("MiqMQ.FieldValueFont");
        Font nominalValueBigFont = ResManager.getFont("MiqMQ.NominalValueBigFont");

        /* set font for name-label */
        nominalName.setBaseFont(nameFont);
        chgName.setBaseFont(nameFont);
        openName.setBaseFont(nameFont);
        highName.setBaseFont(nameFont);
        closeName.setBaseFont(nameFont);
        sharesName.setBaseFont(nameFont);
        turnoverName.setBaseFont(nameFont);
        transName.setBaseFont(nameFont);
        lotsizeName.setBaseFont(nameFont);

        // PE_Name.setBaseFont(nameFont);
        // percentYieldName.setBaseFont(nameFont);
        exercisePriceName.setBaseFont(nameFont);
        percentPremiumName.setBaseFont(nameFont);

        /* set font for value-label */
        nominalValue.setBaseFont(nominalValueBigFont);
        chgValue.setBaseFont(valueFont);
        openValue.setBaseFont(valueFont);
        highValue.setBaseFont(valueFont);
        lowValue.setBaseFont(valueFont);
        closeValue.setBaseFont(valueFont);
        sharesValue.setBaseFont(valueFont);
        turnoverValue.setBaseFont(valueFont);
        transValue.setBaseFont(valueFont);
        lotsizeValue.setBaseFont(valueFont);

        // PE_Value.setBaseFont(valueFont);
        // percentYieldValue.setBaseFont(valueFont);
        exercisePriceValue.setBaseFont(valueFont);
        percentPremiumValue.setBaseFont(valueFont);
        
        
        lowerStrikeName.setBaseFont(nameFont);
        upperStrikeName.setBaseFont(nameFont);
        lowerStrikeValue.setBaseFont(valueFont);
        upperStrikeValue.setBaseFont(valueFont);
        
    }

    public void setText() {
        nominalName.setText(ResManager.getText("SingleQuoteScreen.nominalName"));
        chgName.setText(ResManager.getText("SingleQuoteScreen.chgName"));
        openName.setText(ResManager.getText("SingleQuoteScreen.openName"));
        highName.setText(ResManager.getText("MiqDQ.HighLowName"));
        closeName.setText(ResManager.getText("SingleQuoteScreen.closeName"));
        sharesName.setText(ResManager.getText("SingleQuoteScreen.sharesName"));
        turnoverName.setText(ResManager.getText("SingleQuoteScreen.turnoverName"));
        transName.setText(ResManager.getText("SingleQuoteScreen.transName"));
        lotsizeName.setText(ResManager.getText("MedMultiQuoteScreen.LotsizeText"));

        // PE_Name.setText(ResManager.getText("SingleQuoteScreen.PE_Name"));
        // percentYieldName.setText(ResManager.getText("SingleQuoteScreen.percentYieldName"));
        exercisePriceName.setText(ResManager.getText("MedSingleQuoteScreen.exercisePriceName"));
        percentPremiumName.setText(ResManager.getText("SingleQuoteScreen.percentPremiumName"));
        
        upperStrikeName.setText(ResManager.getText("SingleQuoteScreen.UpperStrike"));
        lowerStrikeName.setText(ResManager.getText("SingleQuoteScreen.LowerStrike"));
    }
}
