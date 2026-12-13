package com.etnet.ui.mutiquote.quote.special;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;

import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.DataShareScreen;
import com.etnet.storage.struct.fieldstruct.FieldInfoList;
import com.etnet.storage.struct.fieldstruct.FluctuationStruct;
import com.etnet.storage.struct.fieldstruct.OrderRatioStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.ADRLabel;
import com.etnet.ui.componets.AShareLabel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLabel4FontFactor;
import com.etnet.ui.componets.IQLabel_Extend;
import com.etnet.ui.componets.PopTimingTip;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.translog.Util;

/**
 * This panel display Stock assistant data.
 * 
 * @author IQ team
 */
public class AssistantDataPanel_Stock_M extends IQPanel {
    private JPanel leftPanel;
    private JPanel rightPanel;
    private JPanel ADRPanel;
    private JPanel ASharePanel;

    private MiniASharePanel miniASharePanel;

    /* name-labels */
    private IQLabel PE_Name;
    private IQLabel percentYieldName;
    private IQLabel EPE_Name;
    private IQLabel estPercentYieldName;
    private IQLabel hvExJLabelName;
    private IQLabel flucName;
    private IQLabel wtAvgName;
    private IQLabel volRatioName;
    private IQLabel orderRatioName;
    private IQLabel sharePerTranName;
    private IQLabel turnoverPerTranName;

    private IQLabel betaCoefficient_name;
    private IQLabel RSI14_name;
    private IQLabel high_low_1M_name;
    private IQLabel high_low_52W_name;
    private IQLabel NBVname;
    private IQLabel NAVname;
    private IQLabel EPS_Name;
    private IQLabel DPS_Name;
    private IQLabel DPS_ETF_Name;
    private IQLabel shortSellName;
    private IQLabel AShareName;
    private IQLabel ADRName;
    private IQLabel marketCapName;
    private IQLabel premName;
    /* end */

    /* value-labels */
    private IQLabel PE_Value;
    private IQLabel EPE_Value;
    private IQLabel percentYieldValue;
    private IQLabel estPercentYieldValue;
    private IQLabel hvValue;
    private IQLabel flucValue;
    private IQLabel wtAvgValue;
    private IQLabel volRatioValue;
    private IQLabel orderRatioValue;
    private IQLabel sharePerTranValue;
    private IQLabel turnoverPerTranValue;

    private IQLabel betaCoefficient_value;
    private IQLabel RSI14_value;
    private IQLabel high_low_1M_value;
    private IQLabel high_low_52W_value;
    private IQLabel NBVvalue;
    private AssistantDataPanel_Stock_M.NAV_Label NAVvalue;
    private IQLabel EPS_Value;
    private IQLabel DPS_Value;
    private IQLabel DPS_ETF_Value;
    
    
    private IQLabel shortSellValue;
    private AShareLabel AShareValue;
    private ADRLabel ADRValue;
    private IQLabel ADRPerChangeValue;
    private IQLabel ASharePerChangeValue;
    private IQLabel marketCapValue;
    private IQLabel premValue;
    

    /* end */

    private String EPSText = "";
    private String DPSText = "";
    private String currency = "()";
    
    private String DSP_ETF_currency = "()";
    private String DPS_ETF_Text = "";

    private String modalPoint = "";
    private String modalCount = "";
    private String activeRangeHigh = "";
    private String activeRangeLow = "";
    private String high_1M = "";
    private String low_1M = "";
    private String high_52W = "";
    private String low_52W = "";

    private String ADRCloseHKD = "";
    private String ADRPerChg = "";

    private String AShareNominal = "";
    private String ASharePerChg = "";

    private String shortSellDate = "";
    private String shortSell = "";

    private String appendStr = "";
    private Long shortValue = 0l;
    private Long fiveSmaValue = 0l;
    private Long shortValue_20M = 20 * 1000 * 1000l;
    private boolean isHighSell = false;

    private SimpleDateFormat srcShortSellDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    private SimpleDateFormat desShortSellDateFormat = new SimpleDateFormat("dd/MM");

    DataShareScreen miniScreen4ShortSell = null;
    private ImageIcon moreIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_01);
    private ImageIcon infoIcon = ResManager.getIcon(StaticConst.ICON_INFO);
    
    public static class NAV_Label extends IQLabel4FontFactor
    {
        private static final long serialVersionUID = 1L;
        Formatter valueFormatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_2_OR_3_DECIMAL_MAXLEN7);
        Formatter dateFormatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        private SimpleDateFormat navDateFormat = new SimpleDateFormat("dd/MM");
        private SimpleDateFormat srcNavDateFormat = new SimpleDateFormat("MM/dd/yyyy");

        private String navDateStr = "";
        boolean isGetETFIOPV = false;
        private String navValueStr ="";
        
        IQLabel_Extend value  = new IQLabel_Extend();
        IQLabel_Extend info   = new IQLabel_Extend();
        
        
        // IQLabel tempPanel = new IQLabel();
        //JPanel tempPanel = new JPanel();
        JLabel tempPanel = new JLabel();
       // JLabel TempInfoPanel =  new JLabel(" ");
        
        IQLabel NAVname   = null;
        boolean isSingleQuote  = true;

        HandCursorMouseListener listerner = new HandCursorMouseListener() {
            public void mouseEntered(MouseEvent e) {
                Object source = e.getSource();
                if (source instanceof JComponent) {
                    ((JComponent) source).setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    if(!isGetETFIOPV){
                    	PopTimingTip.getInstance().hideTip();
                    }else {
                        PopTimingTip.getInstance().setConfigure(0, 300);
                        PopTimingTip.getInstance().hideTip();
                        String tipText = ResManager.getText("SingleQuoteScreen.NAVname_RT_Tooltip");
                        NAVname.setToolTipText("");
                        PopTimingTip.getInstance().showTipText(NAVname, tipText, e);
                        NAVname.setToolTipText(null);
                    }
                }
            }

            public void mouseExited(MouseEvent e) {
                Object source = e.getSource();
                if (source instanceof JComponent) {
                    ((JComponent) source).setCursor(Cursor.getDefaultCursor());
                    // PopTimingTip.getInstance().hideTip();
                }
            }
        };
        
        public NAV_Label(IQLabel  NAVname) {
        	this(NAVname, true);
        }
        public NAV_Label(IQLabel  NAVname, boolean isSingleQuote){
        	this.isSingleQuote = isSingleQuote;
        	this.isGetETFIOPV = false;
            this.NAVname = NAVname;
            
           // NAVname.addMouseListener(listerner);
            
            NAVname.setHorizontalTextPosition(SwingConstants.LEFT);
            this.removeAll();
            // this.setLayout(new TableLayout(new double[][] { {TableLayout.PREFERRED, TableLayout.PREFERRED }, { TableLayout.FILL } }));
            this.setLayout(new TableLayout(new double[][] { {TableLayout.PREFERRED, TableLayout.FILL }, { TableLayout.FILL } }));
            this.add(value, "0, 0");
            //this.add(info, "1, 0");
            this.add(tempPanel, "1, 0");
            tempPanel.setLayout(new TableLayout(new double[][] { {TableLayout.FILL, TableLayout.PREFERRED, TableLayout.FILL }, { TableLayout.FILL } }));
            //info.setHorizontalAlignment(LEFT);
            tempPanel.add(info, "1, 0");
            info.setHorizontalAlignment(SwingConstants.CENTER);
        }
        
        public void clearData(){
         this.isGetETFIOPV = false;

         this.setColor();
         
         this.info.setText("");
         this.info.setVisible(false);
         
         this.value.setText("");
         
         this.NAVname.setToolTipText(null);
         this.NAVname.setIcon(null);
         this.NAVname.setText(ResManager.getText("SingleQuoteScreen.NAVname"));
         
         this.NAVname.removeMouseListener(listerner);
         PopTimingTip.getInstance().hideTip();
         
        }
        
        public void setColor() {
//            Color bgColor = ResManager.getColor("BigTabbedPanelBgColor");
//            Color valueBGColor = ResManager.getColor("ValueBGColor");
            Color textColor = ResManager.getColor("TextColor");
//            Color textLinkColor = ResManager.getColor("TextLinkColor");
//            Color askTextColor = ResManager.getColor("AskTextColor");
            
            Color  inforBGColor =  ResManager.getColor("SingleQuoteScreen.NAV_LastBGColor");
            Color  inforTextColor =  ResManager.getColor("SingleQuoteScreen.NAV_LastTextColor");
            this.NAVname.setForeground(textColor);
            
            this.info.setOpaque(true);
            
          //  this.tempPanel.setOpaque(false);
            
            this.info.setBackground(inforBGColor);
            this.info.setForeground(inforTextColor);
            this.value.setForeground(textColor);
            
        }
        
        public void setFont(Font nameFont, Font valueFont) {
//            Font nameFont = ResManager.getFont("FieldNameFont");
//            Font valueFont = ResManager.getFont("FieldValueMQFont");
            
            Font inforFont =ResManager.getFont("FieldInforFont");
            NAVname.setBaseFont(nameFont);
            
            value.setBaseFont(valueFont);
            info.setBaseFont(inforFont);
        }
        
        public void setText() {

            if(!isGetETFIOPV){
                NAVname.setIcon(null);
                NAVname.setToolTipText(null);
//                PopTimingTip.getInstance().hideTip();
                NAVname.setText(ResManager.getText("SingleQuoteScreen.NAVname"));
                this.info.setText(null);
            }else{
	            if(this.isSingleQuote) {	
	            	NAVname.setIcon(ResManager.getIcon(StaticConst.ICON_INFO));
	            }
                // NAVname.setToolTipText(ResManager.getText("SingleQuoteScreen.NAVname_RT_Tooltip")); 
                NAVname.setText(ResManager.getText("SingleQuoteScreen.NAVname_RT"));
                
                
//                PopTimingTip.getInstance().setConfigure(0, 300);
//                PopTimingTip.getInstance().hideTip();
//                String tipText = ResManager.getText("SingleQuoteScreen.NAVname_RT_Tooltip");
//                PopTimingTip.getInstance().showTipText(NAVname, tipText);
                
                this.info.setText(ResManager.getText("SingleQuoteScreen.NAV_Last"));
                if(ResManager.getLanguage() ==ResManager.ENG ){
                    this.info.setText(" "  + ResManager.getText("SingleQuoteScreen.NAV_Last") );
                }
                
                if(TableLayout.isMIQ()){
                    NAVname.setIcon(null);
                    NAVname.setToolTipText(null);
                    // PopTimingTip.getInstance().hideTip();
                    this.info.setText(null);
                }
            }
        }
        
            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("Etf_Nav"))) {
                    if(!isGetETFIOPV){
                        navValueStr = valueFormatter.format(value);
                        
                    }
                } else if (fieldID.equals(ResManager.getFieldID("Etf_Nav_Date"))) {
                    try {
                        navDateStr = navDateFormat.format(srcNavDateFormat.parse(dateFormatter.format(value)));
                    } catch (ParseException e) {
                        navDateStr = "";
                    }
                } else if (fieldID.equals(ResManager.getFieldID("D_ETF_IOPV"))) {
                    if(this.NAVname != null){
                    	if(this.isSingleQuote) {
                    		this.NAVname.setIcon(ResManager.getIcon(StaticConst.ICON_INFO));
                    	}
                        // this.NAVname.setToolTipText(ResManager.getText("SingleQuoteScreen.NAVname_RT_Tooltip"));
                        // this.NAVname.setToolTipText(null);

//                        PopTimingTip.getInstance().setConfigure(0, 300);
//                        PopTimingTip.getInstance().hideTip();
//                        String tipText = ResManager.getText("SingleQuoteScreen.NAVname_RT_Tooltip");
//                        PopTimingTip.getInstance().showTipText(NAVname, tipText);

						this.NAVname.setText(ResManager.getText("SingleQuoteScreen.NAVname_RT"));
						
                        if(!isGetETFIOPV){
                        	NAVname.addMouseListener(listerner);
                        	NAVname.setToolTipText("");
                        }
                    }
                    navValueStr = valueFormatter.format(value);
                    isGetETFIOPV = true;
                }
                
                if(!isGetETFIOPV){
                	if(TableLayout.isMIQ()){
                		this.value.setText(navValueStr);
                	}else{
                		this.value.setText(navValueStr + "(" + navDateStr + ")");
                	}
                    this.info.setText("");
                    this.info.setVisible(false);
                }else{
                    this.value.setText(navValueStr);
                    this.info.setVisible(true);
                    this.info.setText(ResManager.getText("SingleQuoteScreen.NAV_Last"));
                    if(ResManager.getLanguage() ==ResManager.ENG ){
                        this.info.setText(" "  + ResManager.getText("SingleQuoteScreen.NAV_Last") );
                    }
                }
                
                if(TableLayout.isMIQ()){
                	NAVname.setIcon(null);
                    this.info.setText("");
                    this.info.setVisible(false);
                    
                }
            }
            
            
        }

    
    private String appendHourFlagStr(Object value) {
        String retStr = "";
        try {
            String valueStr = value.toString();
            if (valueStr.length() > 11) {
                SimpleDateFormat shortSellDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date shortSellDate = shortSellDateFormat.parse(valueStr);

                Calendar shortSellCal = Calendar.getInstance(IQClient.timeZone_GMT8);
                shortSellCal.setTime(shortSellDate);

                if (shortSellCal.get(GregorianCalendar.HOUR_OF_DAY) < 15) {
                    retStr = "AM";
                } else {
                    retStr = "PM";
                }
            }
        } catch (ParseException e) {
            return retStr;
        }
        return retStr;
    }

    private Long getFiveSmaValue(Object value) {
        try {
            FieldInfoList obj = (FieldInfoList) value;
            return Long.valueOf(obj.getStruct(0).getValue());
        } catch (Exception e) {
            return 0l;
        }
    }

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
            } else if (e.getSource() == shortSellName) {
                IQController.openWebLink(StaticConst.URL_CI_SHORTSELL, new String[] { screen.getCode() });
            }
        }
    };

    public void regFieldsToScreen(boolean bSubmit) {
        this.sendRequest4MiniScreen();
        miniASharePanel.regFieldsToScreen(bSubmit);
        super.regFieldsToScreen(bSubmit);

    }

    void initMinitScreen() {
        if (miniScreen4ShortSell == null) {
            miniScreen4ShortSell = new DataShareScreen();
        }
    }

    void clearRequest4MinitScreen() {
        miniScreen4ShortSell.clearRequest(); //Added by Rocky for shortSellDate        
    }

    void sendRequest4MiniScreen() {
        if (miniScreen4ShortSell.getCommandController() == null) {
            miniScreen4ShortSell.setCommandController(screen.getCommandController());
        }
        String code = DataLoadScreen.RESOURCE_SHORTSELLDATE;

        String field = DataLoadScreen.DATA_FIELD;
        Refreshable refreshableObj = this.shortSellValue;
        miniScreen4ShortSell.active(code, field, refreshableObj);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        miniASharePanel.unRegFieldsToScreen(bSubmit);
        super.unRegFieldsToScreen(bSubmit);
        clearRequest4MinitScreen();
    }

    public AssistantDataPanel_Stock_M(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
        this.initMinitScreen();
    }

    private void createGUI() {
        this.createNameLabels();
        this.createValueLabels();

        leftPanel = new JPanel();
        rightPanel = new JPanel();

        double[] rowSize = new double[11];
        for (int i = 0; i < rowSize.length; i++) {
            rowSize[i] = TableLayout.FILL;
        }
        
        leftPanel.setLayout(new TableLayout(new double[][] { { 5, 0.6, TableLayout.FILL, 5 }, rowSize }));
        //rightPanel.setLayout(new TableLayout(new double[][] { { 5, 0.45, TableLayout.FILL, 5 }, rowSize }));
        rightPanel.setLayout(new TableLayout(new double[][] { { 5, 0.47, TableLayout.FILL, 1 }, rowSize }));

        this.setLayout(new TableLayout(new double[][] { { 0.43, 1, TableLayout.FILL }, { TableLayout.FILL } }));
        
        this.add(leftPanel, "0, 0");
        
        this.add(rightPanel, "2, 0");
        
        changeDisplayLabel(screen.getCode());
    }

    private void createNameLabels() {
        PE_Name = new IQLabel();
        percentYieldName = new IQLabel();

        EPE_Name = new IQLabel(moreIcon);
        EPE_Name.setHorizontalAlignment(SwingConstants.LEFT);
        EPE_Name.setHorizontalTextPosition(SwingConstants.LEFT);
        EPE_Name.addMouseListener(linkListener);
        estPercentYieldName = new IQLabel(moreIcon);
        estPercentYieldName.setHorizontalAlignment(SwingConstants.LEFT);
        estPercentYieldName.setHorizontalTextPosition(SwingConstants.LEFT);
        estPercentYieldName.addMouseListener(linkListener);

        hvExJLabelName = new IQLabel();
        flucName = new IQLabel();
        wtAvgName = new IQLabel();
        volRatioName = new IQLabel();
        volRatioName.setHorizontalTextPosition(SwingConstants.LEFT);

        orderRatioName = new IQLabel();
        orderRatioName.setHorizontalTextPosition(SwingConstants.LEFT);

        sharePerTranName = new IQLabel();
        turnoverPerTranName = new IQLabel();

        betaCoefficient_name = new IQLabel();
        RSI14_name = new IQLabel();

        high_low_1M_name = new IQLabel();
        high_low_52W_name = new IQLabel();

        NBVname = new IQLabel();
        NAVname = new IQLabel();//
        
        EPS_Name = new IQLabel();
        
        DPS_Name = new IQLabel() {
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
        
        shortSellName = new IQLabel(moreIcon);
        shortSellName.setHorizontalAlignment(SwingConstants.LEFT);
        shortSellName.setHorizontalTextPosition(SwingConstants.LEFT);
        AShareName = new IQLabel();
        ADRName = new IQLabel();
        marketCapName = new IQLabel();

        this.premName = new IQLabel();
        this.premValue = new IQLabel();

        shortSellName.addMouseListener(linkListener);
    }


    
    private void createValueLabels() {
        PE_Value = new IQLabel();
        EPE_Value = new IQLabel();
        percentYieldValue = new IQLabel();
        estPercentYieldValue = new IQLabel();
        hvValue = new IQLabel();

        premValue = new IQLabel();

        flucValue = new IQLabel() {
            @Override
            public void refresh(String fieldID, Object value) {
                if (value != null) {
                    super.refresh(fieldID, ((FluctuationStruct) value).getFluctuation());
                }
            }
        };
        wtAvgValue = new IQLabel();
        volRatioValue = new IQLabel();
        orderRatioValue = new IQLabel() {
            @Override
            public void refresh(String fieldID, Object value) {
                if (value != null) {
                    super.refresh(fieldID, ((OrderRatioStruct) value).getOrderRatio());
                }
            }
        };
        sharePerTranValue = new IQLabel();
        turnoverPerTranValue = new IQLabel();

        NBVvalue = new IQLabel();
        
        NAVvalue = new AssistantDataPanel_Stock_M.NAV_Label(this.NAVname, false);

    
        EPS_Value = new IQLabel();
        DPS_Value = new IQLabel();
        
        DPS_ETF_Value = new IQLabel();
        
        betaCoefficient_value = new IQLabel();
        RSI14_value = new IQLabel();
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

        ASharePanel = new JPanel();
        ASharePerChangeValue = new IQLabel();
        AShareValue = new AShareLabel("9999") {

            Formatter nominalFormatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
            Formatter perChgFormatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);

            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("nominal"))) {
                    AShareNominal = nominalFormatter.format(value);
                } else if (fieldID.equals(ResManager.getFieldID("perChange"))) {
                    ASharePerChg = perChgFormatter.format(value);
                    this.setChange((Double) value);
                }
                this.setText(AShareNominal);
                ASharePerChangeValue.setText("(" + ASharePerChg + ")");
                double[][] ashareLayoutSize = new double[][] { { TableLayout.PREFERRED, TableLayout.FILL }, { TableLayout.FILL } };
                ASharePanel.setLayout(new TableLayout(ashareLayoutSize));
                ASharePanel.add(AShareValue, "0, 0");
                ASharePanel.add(ASharePerChangeValue, "1, 0");
            }
        };

        shortSellValue = new IQLabel("999.999 (28/09)") {
            Formatter shortSellFormatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
            Formatter dateFormatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("shortSell"))) {
                    shortSell = shortSellFormatter.format(value);
                } else if (fieldID.equals(DataLoadScreen.DATA_FIELD)) {
                    try {
                        shortSellDate = desShortSellDateFormat.format(srcShortSellDateFormat.parse(dateFormatter
                                .format(value)));
                    } catch (ParseException e) {
                        shortSellDate = "";
                    }
                }

                if ((shortSell != null) && (!shortSell.trim().equals(""))) {
                    this.setText(shortSell + " (" + shortSellDate + ")");
                }
            }
        };

        /*
         * private String appendStr = ""; private Long shortValue = 0l; private Long fiveSmaValue = 0l; private Long
         * shortValue_20M = 20 * 1000 * 1000l; private boolean isHighSell = false;
         */

        shortSellValue = new IQLabel("999.999 (28/09)") {
            Formatter shortSellFormatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
            Formatter dateFormatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("shortSell"))) {
                    shortSell = shortSellFormatter.format(value);
                    try {
                        shortValue = (Long) value;
                    } catch (Exception e) {
                        shortValue = 0l;
                    }
                } else if (fieldID.equals(DataLoadScreen.DATA_FIELD)) {
                    try {
                        shortSellDate = desShortSellDateFormat.format(srcShortSellDateFormat.parse(dateFormatter
                                .format(value)));

                        appendStr = appendHourFlagStr(value);
                    } catch (ParseException e) {
                        shortSellDate = "";
                    }
                } else if (fieldID.equals(ResManager.getFieldID("ShortSell5SMA"))) { // Modify by Rocky with else
                    // addition
                    fiveSmaValue = getFiveSmaValue(value);
                    //fiveSmaValue =1l;
                }

                if (fiveSmaValue > 0 && shortValue > 0) { // Added by Rocky when code Review
                    if (fiveSmaValue < shortValue && shortValue_20M < shortValue) {
                        shortSellName.setText(ResManager.getText("SingleQuoteScreen.highEmptyName"));
                        shortSellName.setToolTipText(ResManager.getText("SingleQuoteScreen.highEmptyTip"));
                        shortSellName.setForeground(ResManager.getColor(StaticConst.COLOR_DOWN)); //Bad news, 
                        shortSellName.setIcon(infoIcon);
                        isHighSell = true;
                    } else {
                        shortSellName.setText(ResManager.getText("SingleQuoteScreen.putEmptyName"));
                        shortSellName.setToolTipText(null);
                        shortSellName.setForeground(ResManager.getColor("TextLinkColor"));
                        shortSellName.setIcon(moreIcon);
                        isHighSell = false;
                    }
                } else {
                    shortSellName.setText(ResManager.getText("SingleQuoteScreen.putEmptyName"));
                    shortSellName.setToolTipText(null);
                    shortSellName.setForeground(ResManager.getColor("TextLinkColor"));
                    shortSellName.setIcon(moreIcon);
                    isHighSell = false;
                }

                if ((shortSell != null) && (!shortSell.trim().equals(""))) {
                    this.setText(shortSell + " (" + shortSellDate + appendStr + ")");
                }
            }
        };

        ADRPanel = new JPanel();
        ADRPerChangeValue = new IQLabel();
        ADRValue = new ADRLabel("9999") {
            Formatter closeFormatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
            Formatter perChgFormatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);

            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("ADRCloseHKD"))) {
                    ADRCloseHKD = closeFormatter.format(value);
                } else if (fieldID.equals(ResManager.getFieldID("ADRPerChg"))) {
                    ADRPerChg = perChgFormatter.format(value);
                    this.setChange((Double) value);
                }
                this.setText(ADRCloseHKD);
                ADRPerChangeValue.setText("(" + ADRPerChg + ")");
                double defaultSize = 0.38;
                defaultSize = getLayoutSize(ADRCloseHKD);
                double[][] ashareLayoutSize = new double[][] { { defaultSize, TableLayout.FILL }, { TableLayout.FILL } };
                ADRPanel.setLayout(new TableLayout(ashareLayoutSize));
                ADRPanel.add(ADRValue, "0, 0");
                ADRPanel.add(ADRPerChangeValue, "1, 0");
            }
        };

        marketCapValue = new IQLabel();

        miniASharePanel = new MiniASharePanel(this.screen);

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        PE_Value.setFormatter(formatter);
        EPE_Value.setFormatter(formatter);
        wtAvgValue.setFormatter(formatter);
        volRatioValue.setFormatter(formatter);
        NBVvalue.setFormatter(formatter);

        RSI14_value.setFormatter(formatter);
        high_low_1M_value.setFormatter(formatter);
        high_low_52W_value.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_4_DECIMAL);
        EPS_Value.setFormatter(formatter);
        DPS_Value.setFormatter(formatter);
        DPS_ETF_Value.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        orderRatioValue.setFormatter(formatter);

        premValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
        sharePerTranValue.setFormatter(formatter);
        turnoverPerTranValue.setFormatter(formatter);
        marketCapValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_P_SIGN);
        percentYieldValue.setFormatter(formatter);
        estPercentYieldValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITHOUT_SIGN);
        hvValue.setFormatter(formatter);
        flucValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        AShareValue.setFormatter(formatter);
        
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        betaCoefficient_value.setFormatter(formatter);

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
        sharePerTranValue.setText("");
        turnoverPerTranValue.setText("");
        NBVvalue.setText("");

        EPS_Value.setText("");
        DPS_Value.setText("");
        DPS_ETF_Value.setText("");

        currency = "()";
        EPS_Name.setText(EPSText + currency);
        DPS_Name.setText(DPSText + currency);
        
        DSP_ETF_currency = "()";
        DPS_ETF_Name.setText(DPS_ETF_Text + DSP_ETF_currency);

        betaCoefficient_value.setText("");
        RSI14_value.setText("");
        high_low_1M_value.setText("");
        high_low_52W_value.setText("");
        AShareValue.setText("");
        ADRValue.setText("");
        shortSellValue.setText("");
        marketCapValue.setText("");

        modalPoint = "";
        modalCount = "";
        activeRangeHigh = "";
        activeRangeLow = "";
        high_1M = "";
        low_1M = "";
        high_52W = "";
        low_52W = "";

        shortSell = "";
        shortSellDate = "";

        ADRCloseHKD = "";
        ADRPerChg = "";
        ADRPerChangeValue.setText("");
        ASharePerChangeValue.setText("");
        premValue.setText("");
        
        NAVvalue.clearData();

        this.setText();
                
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
        fieldToComponentMap.put(ResManager.getFieldID("volT"), sharePerTranValue);
        fieldToComponentMap.put(ResManager.getFieldID("amtT"), turnoverPerTranValue);

        fieldToComponentMap.put(ResManager.getFieldID("S_Beta"), betaCoefficient_value);
        fieldToComponentMap.put(ResManager.getFieldID("S_RSI14"), RSI14_value);
        fieldToComponentMap.put(ResManager.getFieldID("1mthHigh"), high_low_1M_value);
        fieldToComponentMap.put(ResManager.getFieldID("1mthLow"), high_low_1M_value);
        fieldToComponentMap.put(ResManager.getFieldID("52WkHigh"), high_low_52W_value);
        fieldToComponentMap.put(ResManager.getFieldID("52WkLow"), high_low_52W_value);
        fieldToComponentMap.put(ResManager.getFieldID("NBV"), NBVvalue);
        
        fieldToComponentMap.put(ResManager.getFieldID("Etf_Nav"), NAVvalue);
        fieldToComponentMap.put(ResManager.getFieldID("Etf_Nav_Date"), NAVvalue);
        fieldToComponentMap.put(ResManager.getFieldID("D_ETF_IOPV"), NAVvalue);
        
        fieldToComponentMap.put(ResManager.getFieldID("EPS"), EPS_Value);
        fieldToComponentMap.put(ResManager.getFieldID("DPS"), DPS_Value);
        
        fieldToComponentMap.put(ResManager.getFieldID("currency"), DPS_ETF_Name);
        fieldToComponentMap.put(ResManager.getFieldID("D_DPS_ETF"), DPS_ETF_Value);
        
        fieldToComponentMap.put(ResManager.getFieldID("CurrencyFinStmt"), DPS_Name);
        fieldToComponentMap.put(ResManager.getFieldID("shortSell"), shortSellValue);
        fieldToComponentMap.put(ResManager.getFieldID("ShortSell5SMA"), shortSellValue);
        //fieldToComponentMap.put(ResManager.getFieldID("ShortSellDate"), shortSellValue);

        fieldToComponentMap.put(ResManager.getFieldID("ADRCloseHKD"), ADRValue);
        fieldToComponentMap.put(ResManager.getFieldID("ADRPerChg"), ADRValue);
        fieldToComponentMap.put(ResManager.getFieldID("marketCap"), marketCapValue);

        fieldToComponentMap.put(ResManager.getFieldID("marketCap"), marketCapValue);
        fieldToComponentMap.put(ResManager.getFieldID("S_Etf_Prem"), premValue);
        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("BigTabbedPanelBgColor");
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("TextColor");
        Color textLinkColor = ResManager.getColor("TextLinkColor");
        Color askTextColor = ResManager.getColor("AskTextColor");

        this.setBackground(bgColor);
        leftPanel.setBackground(valueBGColor);
        rightPanel.setBackground(valueBGColor);
        ADRPanel.setBackground(valueBGColor);
        ASharePanel.setBackground(valueBGColor);

        PE_Name.setForeground(textColor);
        percentYieldName.setForeground(textColor);
        EPE_Name.setForeground(textLinkColor);
        estPercentYieldName.setForeground(textLinkColor);
        hvExJLabelName.setForeground(textColor);
        flucName.setForeground(textColor);
        wtAvgName.setForeground(textColor);
        volRatioName.setForeground(textColor);
        orderRatioName.setForeground(textColor);
        sharePerTranName.setForeground(textColor);
        turnoverPerTranName.setForeground(textColor);

        betaCoefficient_name.setForeground(textColor);
        RSI14_name.setForeground(textColor);
        high_low_1M_name.setForeground(textColor);
        high_low_52W_name.setForeground(textColor);
        NBVname.setForeground(textColor);
        NAVname.setForeground(textColor);
        EPS_Name.setForeground(textColor);
        DPS_Name.setForeground(textColor);
        DPS_ETF_Name.setForeground(textColor);
        shortSellName.setForeground(textLinkColor);
        AShareName.setForeground(textColor);
        ADRName.setForeground(textColor);
        marketCapName.setForeground(textColor);
        premName.setForeground(textColor);

        PE_Value.setForeground(textColor);
        EPE_Value.setForeground(textColor);
        percentYieldValue.setForeground(textColor);
        estPercentYieldValue.setForeground(textColor);
        hvValue.setForeground(textColor);
        flucValue.setForeground(textColor);
        wtAvgValue.setForeground(textColor);
        volRatioValue.setForeground(textColor);
        orderRatioValue.setForeground(textColor);
        sharePerTranValue.setForeground(textColor);
        turnoverPerTranValue.setForeground(textColor);

        betaCoefficient_value.setForeground(textColor);
        RSI14_value.setForeground(textColor);
        high_low_1M_value.setForeground(textColor);
        high_low_52W_value.setForeground(textColor);
        NBVvalue.setForeground(textColor);
        

        
        EPS_Value.setForeground(textColor);
        DPS_Value.setForeground(textColor);
        DPS_ETF_Value.setForeground(textColor);
        shortSellValue.setForeground(textColor);
        AShareValue.setForeground(textColor);
        ADRValue.setForeground(textColor);
        ADRValue.setColor();
        AShareValue.setColor();
        ADRPerChangeValue.setForeground(textColor);
        ASharePerChangeValue.setForeground(textColor);
        marketCapValue.setForeground(textColor);

        premValue.setForeground(textColor);

        this.setIcon();
        
        NAVvalue.setColor();
    }

    private void setIcon() {
        moreIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_01);
        infoIcon = ResManager.getIcon(StaticConst.ICON_INFO);

        EPE_Name.setIcon(moreIcon);
        estPercentYieldName.setIcon(moreIcon);
        shortSellName.setIcon(moreIcon);
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("FieldNameFont");
        Font valueFont = ResManager.getFont("FieldValueMQFont");

        PE_Name.setBaseFont(nameFont);
        PE_Name.setBaseFont(nameFont);
        percentYieldName.setBaseFont(nameFont);
        EPE_Name.setBaseFont(nameFont);
        estPercentYieldName.setBaseFont(nameFont);
        hvExJLabelName.setBaseFont(nameFont);
        flucName.setBaseFont(nameFont);
        wtAvgName.setBaseFont(nameFont);
        volRatioName.setBaseFont(nameFont);
        orderRatioName.setBaseFont(nameFont);
        sharePerTranName.setBaseFont(nameFont);
        turnoverPerTranName.setBaseFont(nameFont);

        betaCoefficient_name.setBaseFont(nameFont);
        RSI14_name.setBaseFont(nameFont);
        high_low_1M_name.setBaseFont(nameFont);
        high_low_52W_name.setBaseFont(nameFont);
        NBVname.setBaseFont(nameFont);
        NAVname.setBaseFont(nameFont);
        EPS_Name.setBaseFont(nameFont);
        DPS_Name.setBaseFont(nameFont);
        DPS_ETF_Name.setBaseFont(nameFont);
        shortSellName.setBaseFont(nameFont);
        AShareName.setBaseFont(nameFont);
        ADRName.setBaseFont(nameFont);
        marketCapName.setBaseFont(nameFont);
        premName.setBaseFont(nameFont);

        PE_Value.setBaseFont(valueFont);
        EPE_Value.setBaseFont(valueFont);
        percentYieldValue.setBaseFont(valueFont);
        estPercentYieldValue.setBaseFont(valueFont);
        hvValue.setBaseFont(valueFont);
        flucValue.setBaseFont(valueFont);
        wtAvgValue.setBaseFont(valueFont);
        volRatioValue.setBaseFont(valueFont);
        orderRatioValue.setBaseFont(valueFont);
        sharePerTranValue.setBaseFont(valueFont);
        turnoverPerTranValue.setBaseFont(valueFont);

        betaCoefficient_value.setBaseFont(valueFont);
        RSI14_value.setBaseFont(valueFont);
        high_low_1M_value.setBaseFont(valueFont);
        high_low_52W_value.setBaseFont(valueFont);
        NBVvalue.setBaseFont(valueFont);
        //NAVvalue.setBaseFont(valueFont);
        EPS_Value.setBaseFont(valueFont);
        DPS_Value.setBaseFont(valueFont);
        DPS_ETF_Value.setBaseFont(valueFont);
        shortSellValue.setBaseFont(valueFont);
        AShareValue.setBaseFont(valueFont);
        ADRValue.setBaseFont(valueFont);
        ADRPerChangeValue.setBaseFont(valueFont);
        ASharePerChangeValue.setBaseFont(valueFont);
        marketCapValue.setBaseFont(valueFont);

        premValue.setBaseFont(valueFont);
        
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

        sharePerTranName.setText(ResManager.getText("SingleQuoteScreen.sharePerTranName"));
        turnoverPerTranName.setText(ResManager.getText("SingleQuoteScreen.turnoverPerTranName"));

        betaCoefficient_name.setText(ResManager.getText("SingleQuoteScreen.BetaCoefficient"));
        RSI14_name.setText(ResManager.getText("SingleQuoteScreen.RSI_name14"));
        high_low_1M_name.setText(ResManager.getText("SingleQuoteScreen.high_low_1M_name"));
        high_low_52W_name.setText(ResManager.getText("SingleQuoteScreen.high_low_52W_name"));
        NBVname.setText(ResManager.getText("SingleQuoteScreen.NBVname"));
        //NAVname.setText(ResManager.getText("SingleQuoteScreen.NAVname"));
        shortSellName.setText(ResManager.getText("SingleQuoteScreen.putEmptyName"));
        AShareName.setText(ResManager.getText("SingleQuoteScreen.AShareName"));
        ADRName.setText(ResManager.getText("SingleQuoteScreen.ADRName"));
        marketCapName.setText(ResManager.getText("SingleQuoteScreen.marketCapName"));

        EPSText = ResManager.getText("SingleQuoteScreen.EPS_Name");
        EPS_Name.setText(EPSText + currency);
        DPSText = ResManager.getText("SingleQuoteScreen.DPS_Name");
        DPS_Name.setText(DPSText + currency);

        DPS_ETF_Text = ResManager.getText("SingleQuoteScreen.DPS_Name");
        DPS_ETF_Name.setText(DPS_ETF_Text + DSP_ETF_currency);
        
        premName.setText(ResManager.getText("SectorScreen.Prem"));
        NAVvalue.setText();
    }

    public class MiniASharePanel extends IQPanel {
        public void regFieldsToScreen(boolean bSubmit) {
            this.screen.regFields(this.screen.getRelatedACode(), this.getFieldIDs(), this, bSubmit);
        }

        public void unRegFieldsToScreen(boolean bSubmit) {
            this.screen.unRegFields(this.screen.getRelatedACode(), this.getFieldIDs(), this, bSubmit);
        }

        MiniASharePanel(Screen screen) {
            this.screen = screen;
            this.mappingFieldToComponent();
        }

        @Override
        public void clearData() {
            AShareValue.setText("");
        }

        public void refresh(String fieldID, Object value) {
            try {
                Refreshable comp = fieldToComponentMap.get(fieldID);
                if ((comp != null) && (value != null)) {
                    comp.refresh(fieldID, value);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        public void mappingFieldToComponent() {
            if (fieldToComponentMap == null) {
                fieldToComponentMap = new HashMap<String, Refreshable>();
            }
            fieldToComponentMap.clear();
            fieldToComponentMap.put(ResManager.getFieldID("nominal"), AShareValue);
            fieldToComponentMap.put(ResManager.getFieldID("perChange"), AShareValue);
            this.fieldVector.addAll(fieldToComponentMap.keySet());
        }
    }

    public static double getLayoutSize(String value) {
        double defaultValue = 0.38;
        double returnValue = 0.0;
        int length = value.length();
        if (value != null && !value.equals("")) {
            if (length == 5) {
                returnValue = 0.26;
            } else if (length == 6) {
                returnValue = 0.32;
            } else if (length == 7) {
                returnValue = 0.38;
            }
        } else {
            returnValue = defaultValue;
        }
        return returnValue;
    }

    public void changeDisplayLabel(String code) {
    	
    	leftPanel.removeAll();
    	rightPanel.removeAll();
    	
        int col = 1;
        int row = 0;
        String dot = ", ";
        leftPanel.add(PE_Name, col + dot + (row++));
        leftPanel.add(percentYieldName, col + dot + (row++));
        leftPanel.add(EPE_Name, col + dot + (row++));
        leftPanel.add(estPercentYieldName, col + dot + (row++));
        leftPanel.add(hvExJLabelName, col + dot + (row++));
        leftPanel.add(flucName, col + dot + (row++));
        leftPanel.add(wtAvgName, col + dot + (row++));
        leftPanel.add(volRatioName, col + dot + (row++));
        leftPanel.add(orderRatioName, col + dot + (row++));
        leftPanel.add(sharePerTranName, col + dot + (row++));
        leftPanel.add(turnoverPerTranName, col + dot + (row++));

        col = 2;
        row = 0;
        dot = ", ";
        leftPanel.add(PE_Value, col + dot + (row++));
        leftPanel.add(percentYieldValue, col + dot + (row++));
        leftPanel.add(EPE_Value, col + dot + (row++));
        leftPanel.add(estPercentYieldValue, col + dot + (row++));
        leftPanel.add(hvValue, col + dot + (row++));
        leftPanel.add(flucValue, col + dot + (row++));
        leftPanel.add(wtAvgValue, col + dot + (row++));
        leftPanel.add(volRatioValue, col + dot + (row++));
        leftPanel.add(orderRatioValue, col + dot + (row++));
        leftPanel.add(sharePerTranValue, col + dot + (row++));
        leftPanel.add(turnoverPerTranValue, col + dot + (row++));

        col = 1;
        row = 0;
        dot = ", ";
        rightPanel.add(high_low_1M_name, col + dot + (row++));
        rightPanel.add(high_low_52W_name, col + dot + (row++));
        if (Util.isETF(screen.getCode())) {
            rightPanel.add(NAVname, col + dot + (row++));
            rightPanel.add(premName, col + dot + (row++));
            rightPanel.add(DPS_ETF_Name, col + dot + (row++));
        } else {
            rightPanel.add(NBVname, col + dot + (row++));
            // rightPanel.add(premName, col + dot + (row++));
            rightPanel.add(EPS_Name, col + dot + (row++));
            rightPanel.add(DPS_Name, col + dot + (row++));
        }

        //rightPanel.add(DPS_Name, col + dot + (row++));
        rightPanel.add(shortSellName, col + dot + (row++));
        rightPanel.add(AShareName, col + dot + (row++));
        rightPanel.add(ADRName, col + dot + (row++));
        rightPanel.add(marketCapName, col + dot + (row++));

        rightPanel.add(betaCoefficient_name, col + dot + (row++));
        rightPanel.add(RSI14_name, col + dot + (row++));
        
        col = 2; 
        row = 0;
        dot = ", ";
        rightPanel.add(high_low_1M_value, col + dot + (row++));
        rightPanel.add(high_low_52W_value, col + dot + (row++));
        if (Util.isETF(screen.getCode())) {
            rightPanel.add(NAVvalue, col + dot + (row++));
            rightPanel.add(premValue, col + dot + (row++));
            rightPanel.add(DPS_ETF_Value, col + dot + (row++));
        } else {
            rightPanel.add(NBVvalue, col + dot + (row++));
            rightPanel.add(EPS_Value, col + dot + (row++));
            rightPanel.add(DPS_Value, col + dot + (row++));
        }
        // rightPanel.add(DPS_Value, col + dot + (row++));
        rightPanel.add(shortSellValue, col + dot + (row++));
        rightPanel.add(ASharePanel, col + dot + (row++));
        rightPanel.add(ADRPanel, col + dot + (row++));
        rightPanel.add(marketCapValue, col + dot + (row++));
        
        rightPanel.add(betaCoefficient_value, col + dot + (row++));
        rightPanel.add(RSI14_value, col + dot + (row++));
    }
    

}
