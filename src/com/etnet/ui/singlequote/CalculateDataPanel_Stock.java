package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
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
import com.etnet.storage.struct.fieldstruct.FluctuationStruct;
import com.etnet.storage.struct.fieldstruct.OrderRatioStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel4FontFactor;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.mutiquote.quote.special.AssistantDataPanel_Stock_M;
import com.etnet.ui.translog.Util;

/**
 * This panel display Stock calculate data.
 * 
 * @author IQ team
 */
public class CalculateDataPanel_Stock extends IQPanel {
    /* name-labels */
    private IQLabel4FontFactor PE_Name;
    private IQLabel4FontFactor percentYieldName;
    private IQLabel4FontFactor EPE_Name;
    private IQLabel4FontFactor estPercentYieldName;
    private IQLabel4FontFactor hvExJLabelName;
    private IQLabel4FontFactor flucName;
    private IQLabel4FontFactor wtAvgName;
    private IQLabel4FontFactor volRatioName;
    private IQLabel4FontFactor orderRatioName;
    private IQLabel4FontFactor NBVname;
    private IQLabel4FontFactor NAVname;
    private IQLabel4FontFactor EPS_Name;
    private IQLabel4FontFactor DPS_Name;
    private IQLabel4FontFactor DPS_ETF_Name;
    private IQLabel4FontFactor prem_Name;

    /* value-labels */
    private IQLabel4FontFactor PE_Value;
    private IQLabel4FontFactor EPE_Value;
    private IQLabel4FontFactor percentYieldValue;
    private IQLabel4FontFactor estPercentYieldValue;
    private IQLabel4FontFactor hvValue;
    private IQLabel4FontFactor flucValue;
    private IQLabel4FontFactor wtAvgValue;
    private IQLabel4FontFactor volRatioValue;
    private IQLabel4FontFactor orderRatioValue;
    private IQLabel4FontFactor NBVvalue;
    private AssistantDataPanel_Stock_M.NAV_Label NAVvalue;
    private IQLabel4FontFactor EPS_Value;
    private IQLabel4FontFactor DPS_Value;
    private IQLabel4FontFactor DPS_ETF_Value;
    private IQLabel4FontFactor prem_Value;

    private JPanel nameLabelPanel;
    private JPanel valueLabelPanel;

    private String EPSText = "";
    private String DPSText = "";
    private String DPS_ETF_Text = "";
    
    private String currency = "()";
    private String DSP_ETF_currency = "()";

    private ImageIcon moreIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_01);
    private ImageIcon infoIcon = ResManager.getIcon(StaticConst.ICON_INFO);

    private MouseListener linkListener = new HandCursorLabelMouseListener() {
        @Override
        public void mouseClicked(MouseEvent e) {
            if (e.getSource() == EPE_Name) {
                String key = StaticConst.URL_CI_PROFIT_ESTIMATION;
                String[] params = { screen.getCode() };
                IQController.openWebLink(key, params);
            } else if (e.getSource() == estPercentYieldName) {
                String key = StaticConst.URL_CI_PL;
                String[] params = { screen.getCode() };
                IQController.openWebLink(key, params);
            }
        }
    };

    public CalculateDataPanel_Stock(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    @Override
    public void clearData() {
        PE_Value.setText("");
        percentYieldValue.setText("");
        EPE_Value.setText("");
        estPercentYieldValue.setText("");
        hvValue.setText("");
        flucValue.setText("");
        wtAvgValue.setText("");
        volRatioValue.setText("");
        orderRatioValue.setText("");
        NBVvalue.setText("");
        //NAVvalue.setText("");
        EPS_Value.setText("");
        DPS_Value.setText("");
    
        DPS_ETF_Value.setText("");
        prem_Value.setText("");

        currency = "()";
        
        EPS_Name.setText(EPSText + currency);
        DPS_Name.setText(DPSText + currency);
        
        DSP_ETF_currency = "()";
        DPS_ETF_Name.setText(DPS_ETF_Text + DSP_ETF_currency);
        
        isGetETFIOPV = false;
        
        NAVvalue.clearData();
       // this.setText();
    }

    private void createGUI() {
        createNameLabels();
        createValueLabels();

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
        nameLabelPanel.add(PE_Name, col + dot + (row++));
        nameLabelPanel.add(percentYieldName, col + dot + (row++));
        nameLabelPanel.add(EPE_Name, col + dot + (row++));
        nameLabelPanel.add(estPercentYieldName, col + dot + (row++));
        nameLabelPanel.add(hvExJLabelName, col + dot + (row++));
        nameLabelPanel.add(flucName, col + dot + (row++));
        nameLabelPanel.add(wtAvgName, col + dot + (row++));
        nameLabelPanel.add(volRatioName, col + dot + (row++));
        nameLabelPanel.add(orderRatioName, col + dot + (row++));
        if (Util.isETF(screen.getCode())) {
            valueLabelPanel.add(NAVname, col + dot + (row++));
        } else {
            valueLabelPanel.add(NBVname, col + dot + (row++));
        }
        nameLabelPanel.add(EPS_Name, col + dot + (row++));
        

        if (Util.isETF(screen.getCode())) {
        	nameLabelPanel.add(DPS_ETF_Name, col + dot + (row++));
        } else {
        	nameLabelPanel.add(DPS_Name, col + dot + (row++));
        }

        

        /* add value label */
        col = 1;
        row = 0;
        valueLabelPanel.add(PE_Value, col + dot + (row++));
        valueLabelPanel.add(percentYieldValue, col + dot + (row++));
        valueLabelPanel.add(EPE_Value, col + dot + (row++));
        valueLabelPanel.add(estPercentYieldValue, col + dot + (row++));
        valueLabelPanel.add(hvValue, col + dot + (row++));
        valueLabelPanel.add(flucValue, col + dot + (row++));
        valueLabelPanel.add(wtAvgValue, col + dot + (row++));
        valueLabelPanel.add(volRatioValue, col + dot + (row++));
        valueLabelPanel.add(orderRatioValue, col + dot + (row++));
        if (Util.isETF(screen.getCode())) {
            valueLabelPanel.add(NAVvalue, col + dot + (row++));
            valueLabelPanel.add(prem_Value, col + dot + (row++));
            valueLabelPanel.add(DPS_ETF_Value, col + dot + (row++));
        } else {
            valueLabelPanel.add(NBVvalue, col + dot + (row++));
            valueLabelPanel.add(EPS_Value, col + dot + (row++));
            valueLabelPanel.add(DPS_Value, col + dot + (row++));
        }

        // valueLabelPanel.add(DPS_Value, col + dot + (row++));

        this.setLayout(new TableLayout(new double[][] { { 0.5, TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(nameLabelPanel, "0, 0");
        this.add(valueLabelPanel, "1, 0");
    }

    public void changeDisplayLabel(String code) {
        if (Util.isETF(code)) {
            NAVname.setVisible(true);
            NAVvalue.setVisible(true);
            NBVname.setVisible(false);
            NBVvalue.setVisible(false);

            EPS_Name.setVisible(false);
            EPS_Value.setVisible(false);

            prem_Name.setVisible(true);
            prem_Value.setVisible(true);

            DPS_Value.setVisible(false);
            DPS_ETF_Value.setVisible(true);
            
            DPS_Name.setVisible(false);
            DPS_ETF_Name.setVisible(true);

            
            nameLabelPanel.add(NAVname, "1,9");
            valueLabelPanel.add(NAVvalue, "1,9");

            nameLabelPanel.add(prem_Name, "1,10");
            valueLabelPanel.add(prem_Value, "1,10");
            
            valueLabelPanel.add(DPS_ETF_Value, "1,11");
            
            nameLabelPanel.add(DPS_ETF_Name, "1,11");

        } else {
            NAVname.setVisible(false);
            NAVvalue.setVisible(false);
            NBVname.setVisible(true);
            NBVvalue.setVisible(true);

            EPS_Name.setVisible(true);
            EPS_Value.setVisible(true);

            prem_Name.setVisible(false);
            prem_Value.setVisible(false);

            DPS_Value.setVisible(true);
            DPS_ETF_Value.setVisible(false);

            DPS_Name.setVisible(true);
            DPS_ETF_Name.setVisible(false);
            
            nameLabelPanel.add(NBVname, "1,9");
            valueLabelPanel.add(NBVvalue, "1,9");

            nameLabelPanel.add(EPS_Name, "1,10");
            valueLabelPanel.add(EPS_Value, "1,10");
            valueLabelPanel.add(DPS_Value, "1,11");
            
            nameLabelPanel.add(DPS_Name, "1,11");
        }
    }

    private void createNameLabels() {
        PE_Name = new IQLabel4FontFactor();
        percentYieldName = new IQLabel4FontFactor();

        EPE_Name = new IQLabel4FontFactor(moreIcon);
        EPE_Name.setHorizontalAlignment(SwingConstants.LEFT);
        EPE_Name.setHorizontalTextPosition(SwingConstants.LEFT);
        estPercentYieldName = new IQLabel4FontFactor(moreIcon);
        estPercentYieldName.setHorizontalAlignment(SwingConstants.LEFT);
        estPercentYieldName.setHorizontalTextPosition(SwingConstants.LEFT);

        EPE_Name.addMouseListener(linkListener);
        estPercentYieldName.addMouseListener(linkListener);

        hvExJLabelName = new IQLabel4FontFactor();
        flucName = new IQLabel4FontFactor();
        wtAvgName = new IQLabel4FontFactor();
        volRatioName = new IQLabel4FontFactor();
        volRatioName.setIcon(infoIcon);
        volRatioName.setIconTextGap(3);
        volRatioName.setHorizontalTextPosition(SwingConstants.LEFT);
        volRatioName.addMouseListener(new HandCursorMouseListener());
        orderRatioName = new IQLabel4FontFactor();
        orderRatioName.setIcon(infoIcon);
        orderRatioName.setIconTextGap(3);
        orderRatioName.setHorizontalTextPosition(SwingConstants.LEFT);
        orderRatioName.addMouseListener(new HandCursorMouseListener());
        NBVname = new IQLabel4FontFactor();
        NAVname = new IQLabel4FontFactor();
        // NAVname.setHorizontalTextPosition(SwingConstants.LEFT);
        EPS_Name = new IQLabel4FontFactor();
        
        prem_Name = new IQLabel4FontFactor();

        DPS_Name = new IQLabel4FontFactor() {
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                currency = "(" + formatter.format(value) + ")";
                this.setText(DPSText + currency);
                EPS_Name.setText(EPSText + currency);
            }
        };
        
        DPS_ETF_Name = new IQLabel4FontFactor() {
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);

            @Override
            public void refresh(String fieldID, Object value) {

            	String tempCurrency  = formatter.format(value);
            	tempCurrency = tempCurrency.replace("(", "").replace(")", "");
            	DSP_ETF_currency = "(" + tempCurrency + ")";
                this.setText(DPS_ETF_Text + DSP_ETF_currency);

            }
        };

    }

    private String navValueStr = "";
    private String navDateStr = "";
    private SimpleDateFormat navDateFormat = new SimpleDateFormat("dd/MM");
    private SimpleDateFormat srcNavDateFormat = new SimpleDateFormat("MM/dd/yyyy");
    protected boolean isGetETFIOPV =false;

    private void createValueLabels() {
        PE_Value = new IQLabel4FontFactor();
        EPE_Value = new IQLabel4FontFactor();
        percentYieldValue = new IQLabel4FontFactor();
        estPercentYieldValue = new IQLabel4FontFactor();
        hvValue = new IQLabel4FontFactor();
        flucValue = new IQLabel4FontFactor() {
            @Override
            public void refresh(String fieldID, Object value) {
                if (value != null) {
                    super.refresh(fieldID, ((FluctuationStruct) value).getFluctuation());
                }
            }
        };
        wtAvgValue = new IQLabel4FontFactor();
        volRatioValue = new IQLabel4FontFactor();
        orderRatioValue = new IQLabel4FontFactor() {
            @Override
            public void refresh(String fieldID, Object value) {
                if (value != null) {
                    super.refresh(fieldID, ((OrderRatioStruct) value).getOrderRatio());
                }
            }
        };
        NBVvalue = new IQLabel4FontFactor();
        NAVvalue = new AssistantDataPanel_Stock_M.NAV_Label(this.NAVname, true);


        EPS_Value = new IQLabel4FontFactor();
        DPS_Value = new IQLabel4FontFactor();
        DPS_ETF_Value = new IQLabel4FontFactor(); //only for ETF 
        prem_Value = new IQLabel4FontFactor();

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        PE_Value.setFormatter(formatter);
        EPE_Value.setFormatter(formatter);
        wtAvgValue.setFormatter(formatter);
        volRatioValue.setFormatter(formatter);
        NBVvalue.setFormatter(formatter);

        // NAVvalue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_4_DECIMAL);
        EPS_Value.setFormatter(formatter);
        DPS_Value.setFormatter(formatter);
        DPS_ETF_Value.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        orderRatioValue.setFormatter(formatter);
        prem_Value.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_P_SIGN);
        percentYieldValue.setFormatter(formatter);
        estPercentYieldValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITHOUT_SIGN);
        hvValue.setFormatter(formatter);
        flucValue.setFormatter(formatter);
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("PERatio"), PE_Value);
        fieldToComponentMap.put(ResManager.getFieldID("perYield"), percentYieldValue);
        fieldToComponentMap.put(ResManager.getFieldID("EPE"), EPE_Value);
        fieldToComponentMap.put(ResManager.getFieldID("perEYield"), estPercentYieldValue);
        fieldToComponentMap.put(ResManager.getFieldID("HV20"), hvValue);
        fieldToComponentMap.put(ResManager.getFieldID("Fluctuation"), flucValue);
        fieldToComponentMap.put(ResManager.getFieldID("weightedAverage"), wtAvgValue);
        fieldToComponentMap.put(ResManager.getFieldID("volumeRatio"), volRatioValue);
        fieldToComponentMap.put(ResManager.getFieldID("OrderRatio"), orderRatioValue);
        fieldToComponentMap.put(ResManager.getFieldID("NBV"), NBVvalue);
        fieldToComponentMap.put(ResManager.getFieldID("Etf_Nav"), NAVvalue);
        fieldToComponentMap.put(ResManager.getFieldID("Etf_Nav_Date"), NAVvalue);
        
        fieldToComponentMap.put(ResManager.getFieldID("D_ETF_IOPV"), NAVvalue);
        
        
        fieldToComponentMap.put(ResManager.getFieldID("EPS"), EPS_Value);
        
        //fieldToComponentMap.put(ResManager.getFieldID("currency"), currencyValue);
        fieldToComponentMap.put(ResManager.getFieldID("currency"), DPS_ETF_Name);
        
        fieldToComponentMap.put(ResManager.getFieldID("CurrencyFinStmt"), DPS_Name);
        
        fieldToComponentMap.put(ResManager.getFieldID("DPS"), DPS_Value);
        fieldToComponentMap.put(ResManager.getFieldID("D_DPS_ETF"), DPS_ETF_Value);
        fieldToComponentMap.put(ResManager.getFieldID("S_Etf_Prem"), prem_Value);

        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color captionBGColor = ResManager.getColor("CaptionBGColor");
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textLinkColor = ResManager.getColor("TextLinkColor");
        Color colNameColor = ResManager.getColor("ColNameColor");

        nameLabelPanel.setBackground(captionBGColor);
        valueLabelPanel.setBackground(valueBGColor);

        PE_Name.setForeground(colNameColor);
        percentYieldName.setForeground(colNameColor);
        EPE_Name.setForeground(textLinkColor);
        estPercentYieldName.setForeground(textLinkColor);
        hvExJLabelName.setForeground(colNameColor);
        flucName.setForeground(colNameColor);
        wtAvgName.setForeground(colNameColor);
        volRatioName.setForeground(colNameColor);
        orderRatioName.setForeground(colNameColor);
        NBVname.setForeground(colNameColor);
        NAVname.setForeground(colNameColor);
        EPS_Name.setForeground(colNameColor);
        DPS_Name.setForeground(colNameColor);
        DPS_ETF_Name.setForeground(colNameColor);
        prem_Name.setForeground(colNameColor);

        PE_Value.setForeground(colNameColor);
        EPE_Value.setForeground(colNameColor);
        percentYieldValue.setForeground(colNameColor);
        estPercentYieldValue.setForeground(colNameColor);
        hvValue.setForeground(colNameColor);
        flucValue.setForeground(colNameColor);
        wtAvgValue.setForeground(colNameColor);
        volRatioValue.setForeground(colNameColor);
        orderRatioValue.setForeground(colNameColor);
        NBVvalue.setForeground(colNameColor);
        //NAVvalue.setForeground(colNameColor);
        EPS_Value.setForeground(colNameColor);
        DPS_Value.setForeground(colNameColor);
        DPS_ETF_Value.setForeground(colNameColor);
        prem_Value.setForeground(colNameColor);

        NAVvalue.setColor();
        this.setIcon();
    }

    private void setIcon() {
        moreIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_01);
        EPE_Name.setIcon(moreIcon);
        estPercentYieldName.setIcon(moreIcon);

        infoIcon = ResManager.getIcon(StaticConst.ICON_INFO);
        volRatioName.setIcon(infoIcon);
        orderRatioName.setIcon(infoIcon);
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("FieldNameFont");
        Font valueFont = ResManager.getFont("LargeValueFontForSQ");

        /* set font for name-label */
        PE_Name.setBaseFont(nameFont);
        percentYieldName.setBaseFont(nameFont);
        EPE_Name.setBaseFont(nameFont);
        estPercentYieldName.setBaseFont(nameFont);
        hvExJLabelName.setBaseFont(nameFont);
        flucName.setBaseFont(nameFont);
        wtAvgName.setBaseFont(nameFont);
        orderRatioName.setBaseFont(nameFont);
        volRatioName.setBaseFont(nameFont);
        NBVname.setBaseFont(nameFont);
        NAVname.setBaseFont(nameFont);
        EPS_Name.setBaseFont(nameFont);
        DPS_Name.setBaseFont(nameFont);
        DPS_ETF_Name.setBaseFont(nameFont);

        prem_Name.setBaseFont(nameFont);

        /* set font for value-label */
        PE_Value.setBaseFont(valueFont);
        EPE_Value.setBaseFont(valueFont);
        percentYieldValue.setBaseFont(valueFont);
        estPercentYieldValue.setBaseFont(valueFont);
        hvValue.setBaseFont(valueFont);
        flucValue.setBaseFont(valueFont);
        wtAvgValue.setBaseFont(valueFont);
        volRatioValue.setBaseFont(valueFont);
        orderRatioValue.setBaseFont(valueFont);
        NBVvalue.setBaseFont(valueFont);
        // NAVvalue.setBaseFont(valueFont);
        EPS_Value.setBaseFont(valueFont);
        DPS_Value.setBaseFont(valueFont);
        DPS_ETF_Value.setBaseFont(valueFont);
        prem_Value.setBaseFont(valueFont);
        //setFont(Font nameFont, Font valueFont)
        
        NAVvalue.setFont(nameFont, valueFont);
    }

    public void setText() {
        PE_Name.setText(ResManager.getText("SingleQuoteScreen.PE_Name"));
        percentYieldName.setText(ResManager.getText("SingleQuoteScreen.percentYieldName"));
        EPE_Name.setText(ResManager.getText("SingleQuoteScreen.EPE_Name"));
        estPercentYieldName.setText(ResManager.getText("SingleQuoteScreen.estPercentYieldName"));
        hvExJLabelName.setText(ResManager.getText("SingleQuoteScreen.hvName"));
        flucName.setText(ResManager.getText("SingleQuoteScreen.flucName"));
        wtAvgName.setText(ResManager.getText("SingleQuoteScreen.wtAvgName"));

        volRatioName.setText(ResManager.getText("SingleQuoteScreen.volRatioName"));
        volRatioName.setToolTipText(ResManager.getText("SingleQuoteScreen.volRatioTooltip"));

        orderRatioName.setText(ResManager.getText("SingleQuoteScreen.orderRatioName"));
        orderRatioName.setToolTipText(ResManager.getText("SingleQuoteScreen.orderRatioTooltip"));

        NBVname.setText(ResManager.getText("SingleQuoteScreen.NBVname"));
//        NAVname.setText(ResManager.getText("SingleQuoteScreen.NAVname"));

        EPSText = ResManager.getText("SingleQuoteScreen.EPS_Name");
        EPS_Name.setText(EPSText + currency);
        DPSText = ResManager.getText("SingleQuoteScreen.DPS_Name");
        
        DPS_Name.setText(DPSText + currency);
        
        DPS_ETF_Text = ResManager.getText("SingleQuoteScreen.DPS_Name");
        DPS_ETF_Name.setText(DPS_ETF_Text + DSP_ETF_currency);

        prem_Name.setText(ResManager.getText("SectorScreen.Prem"));
        NAVvalue.setText();

    }
}
