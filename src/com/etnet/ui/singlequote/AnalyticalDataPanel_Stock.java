package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Map;

import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.DataShareScreen;
import com.etnet.storage.struct.fieldstruct.FieldInfoList;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.ADRLabel;
import com.etnet.ui.componets.AShareLabel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;

/**
 * This class display analytical data.
 * 
 * @author IQ team
 */
public class AnalyticalDataPanel_Stock extends IQPanel {
    /* name labels */
    private IQLabel betaCoefficient_name;
    private IQLabel RSI14_name;
    private IQLabel high_low_1M_name;
    private IQLabel high_low_52W_name;
    private IQLabel high_low_history_name;
    private IQLabel AShareName;
    private IQLabel ADRName;
    private IQLabel shortSellName;
    private IQLabel marketCapName;

    /* value labels */
    private IQLabel betaCoefficient_value;
    private IQLabel RSI14_value;
    private IQLabel high_low_1M_value;
    private IQLabel high_low_52W_value;
    private IQLabel high_low_history_value;
    private IQLabel ASharePerChangeValue;
    private IQLabel ADRPerChangeValue;
    private AShareLabel AShareValue;
    private ADRLabel ADRValue;
    private IQLabel shortSellValue;
    private IQLabel marketCapValue;

    private String modalPoint = "";
    private String modalCount = "";
    private String activeRangeHigh = "";
    private String activeRangeLow = "";
    private String high_1M = "";
    private String low_1M = "";
    private String high_52W = "";
    private String low_52W = "";
    private String high_history = "";
    private String low_history = "";

    private String ADRCloseHKD = "";
    private String ADRPerChg = "";

    private String AShareNominal = "";

    private String ASharePerChg = "";

    private String shortSellDate = "";
    private String shortSell = "";
    private DataShareScreen miniScreen4ShortSell = null;

    private SimpleDateFormat srcShortSellDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    private SimpleDateFormat desShortSellDateFormat = new SimpleDateFormat("dd/MM");

    private JPanel nameLabelPanel;
    private JPanel valueLabelPanel;
    private JPanel ASharePanel;
    private JPanel ADRPanel;
    private MiniASharePanel miniASharePanel;
    private boolean isActive = false;

    private ImageIcon moreIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_01);
    private ImageIcon infoIcon = ResManager.getIcon(StaticConst.ICON_INFO);
    private MouseListener linkListener = new HandCursorLabelMouseListener() {
        @Override
        public void mouseClicked(MouseEvent e) {
        	if (e.getSource() == shortSellName) {
                IQController.openWebLink(StaticConst.URL_CI_SHORTSELL, new String[] { screen.getCode() });
            } else if (e.getSource() == AShareName) {
                Map map = IQController.putCode(IQClient.SECTOR_ID, screen.getCode());
                map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_SECTOR_ASHARE);
                IQController.getInstance().userPressedMenuitem(IQClient.SECTOR_ID, map);
            } else if (e.getSource() == ADRName) {
                Map map = IQController.putCode(IQClient.SECTOR_ID, screen.getCode());
                map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_SECTOR_ADR);
                IQController.getInstance().userPressedMenuitem(IQClient.SECTOR_ID, map);
            }
        }
    };

    public AnalyticalDataPanel_Stock(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
        initMinitScreen();
    }

    void initMinitScreen() {
        if (miniScreen4ShortSell == null) {
            miniScreen4ShortSell = new DataShareScreen();
        }
    }

    void clearRequest4MinitScreen() {
        miniScreen4ShortSell.clearRequest(); //Added by Rocky for shortSellDate        
    }

    public void sendRequest4MinitScreen() {
        if (miniScreen4ShortSell.getCommandController() == null) {
            miniScreen4ShortSell.setCommandController(screen.getCommandController());
        }
        String code = DataLoadScreen.RESOURCE_SHORTSELLDATE;
        String field = DataLoadScreen.DATA_FIELD;
        Refreshable refreshableObj = this.shortSellValue;
        miniScreen4ShortSell.active(code, field, refreshableObj);

    }

    public void regFieldsToScreen(boolean bSubmit) {
        this.sendRequest4MinitScreen();
        miniASharePanel.regFieldsToScreen(bSubmit);
        super.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        miniASharePanel.unRegFieldsToScreen(bSubmit);
        super.unRegFieldsToScreen(bSubmit);
        clearRequest4MinitScreen();
    }

    @Override
    public void active() {
        if (isActive) {
            return;
        } else {
            isActive = true;
        }
    }

    @Override
    public void inactive() {
        if (isActive) {
            clearData();
            isActive = false;
        } else {
            return;
        }
    }

    @Override
    public void clearData() {
        betaCoefficient_value.setText("");
        RSI14_value.setText("");
        high_low_1M_value.setText("");
        high_low_52W_value.setText("");
        high_low_history_value.setText("");
        ASharePerChangeValue.setText("");
        ADRPerChangeValue.setText("");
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
        high_history = "";
        low_history = "";

        shortSell = "";
        shortSellDate = "";

        ADRCloseHKD = "";
        ADRPerChg = "";

        appendStr = "";
        shortValue = 0l;
        fiveSmaValue = 0l;
        isHighSell = false;

        this.setText();
    }

    private void createGUI() {
        betaCoefficient_name = new IQLabel();
        RSI14_name = new IQLabel();

        high_low_history_name = new IQLabel(infoIcon);
        high_low_history_name.setHorizontalAlignment(SwingConstants.LEFT);
        high_low_history_name.setHorizontalTextPosition(SwingConstants.LEFT);

        high_low_1M_name = new IQLabel();
        high_low_52W_name = new IQLabel();
        AShareName = new IQLabel();
        ADRName = new IQLabel();
        shortSellName = new IQLabel(moreIcon);
        shortSellName.setHorizontalAlignment(SwingConstants.LEFT);
        shortSellName.setHorizontalTextPosition(SwingConstants.LEFT);
        marketCapName = new IQLabel();


        shortSellName.addMouseListener(linkListener);
        AShareName.addMouseListener(linkListener);
        ADRName.addMouseListener(linkListener);
        
        RSI14_value = new IQLabel();
        betaCoefficient_value = new IQLabel();
        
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
        high_low_history_value = new IQLabel("999.999 - 999.999") {
            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("HistoryHigh"))) {
                    high_history = this.formatter.format(value);
                } else if (fieldID.equals(ResManager.getFieldID("HistoryLow"))) {
                    low_history = this.formatter.format(value);
                }
                this.setText(low_history + "-" + high_history);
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
                double defaultSize = 0.38;
                defaultSize = AnalyticalDataPanel_Stock.getLayoutSize(AShareNominal);
                double[][] ashareLayoutSize = new double[][] { { defaultSize, TableLayout.FILL }, { TableLayout.FILL } };
                ASharePanel.setLayout(new TableLayout(ashareLayoutSize));
                ASharePanel.add(AShareValue, "0, 0");
                ASharePanel.add(ASharePerChangeValue, "1, 0");
            }
        };
        AShareValue.setFont(ResManager.getFont("FieldValueFont"));
        ASharePerChangeValue.setFont(ResManager.getFont("FieldValueFont"));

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
                	if(IQController.monitorRatio >= 2.0 && IQController.embedIQRatio > 1.6){
                		// delete the middle space for 4K monitor
                		this.setText(shortSell + "(" + shortSellDate + appendStr + ")");
                	} else {
                		this.setText(shortSell + " (" + shortSellDate + appendStr + ")");
                	}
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
                this.setFont(ResManager.getFont("FieldValueFont"));
                this.setText(ADRCloseHKD);
                ADRPerChangeValue.setText("(" + ADRPerChg + ")");
                double defaultSize = 0.38;
                defaultSize = AnalyticalDataPanel_Stock.getLayoutSize(ADRCloseHKD);
                double[][] ashareLayoutSize = new double[][] { { defaultSize, TableLayout.FILL }, { TableLayout.FILL } };
                ADRPanel.setLayout(new TableLayout(ashareLayoutSize));
                ADRPanel.add(ADRValue, "0, 0");
                ADRPanel.add(ADRPerChangeValue, "1, 0");
            }
        };
        ADRPerChangeValue.setFont(ResManager.getFont("FieldValueFont"));

        marketCapValue = new IQLabel();

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        RSI14_value.setFormatter(formatter);
        high_low_1M_value.setFormatter(formatter);
        high_low_52W_value.setFormatter(formatter);
        high_low_history_value.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        betaCoefficient_value.setFormatter(formatter);
        
        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
        marketCapValue.setFormatter(formatter);

        miniASharePanel = new MiniASharePanel(this.screen);

        double[] rowSize = new double[8];
        for (int i = 0; i < rowSize.length; i++) {
            rowSize[i] = TableLayoutConstants.FILL;
        }
        nameLabelPanel = new JPanel();
        valueLabelPanel = new JPanel();

        nameLabelPanel.setLayout(new TableLayout(new double[][] { { 5, TableLayoutConstants.FILL }, rowSize }));
        valueLabelPanel.setLayout(new TableLayout(new double[][] { { 0, TableLayoutConstants.FILL }, rowSize }));

        int col = 1;
        int row = 0;
        String dot = ", ";

        /* add name label */
        nameLabelPanel.add(high_low_1M_name, col + dot + (row++));
        nameLabelPanel.add(high_low_52W_name, col + dot + (row++));
        nameLabelPanel.add(shortSellName, col + dot + (row++));
        nameLabelPanel.add(AShareName, col + dot + (row++));
        nameLabelPanel.add(ADRName, col + dot + (row++));
        nameLabelPanel.add(marketCapName, col + dot + (row++));
        
        nameLabelPanel.add(betaCoefficient_name, col + dot + (row++));
        nameLabelPanel.add(RSI14_name, col + dot + (row++));
        /* add value label */
        row = 0;
        valueLabelPanel.add(high_low_1M_value, col + dot + (row++));
        valueLabelPanel.add(high_low_52W_value, col + dot + (row++));
        valueLabelPanel.add(shortSellValue, col + dot + (row++));

        valueLabelPanel.add(ASharePanel, col + dot + (row++));
        valueLabelPanel.add(ADRPanel, col + dot + (row++));

        valueLabelPanel.add(marketCapValue, col + dot + (row++));
        
        valueLabelPanel.add(betaCoefficient_value, col + dot + (row++));
        valueLabelPanel.add(RSI14_value, col + dot + (row++));
        
        // double[][] layoutSize = new double[][] { { 0.44, TableLayout.FILL }, { TableLayout.FILL } };
        double[][] layoutSize = new double[][] { { 0.42, TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(layoutSize));
        this.add(nameLabelPanel, "0, 0");
        this.add(valueLabelPanel, "1, 0");
    }

    private String appendStr = "";
    private Long shortValue = 0l;
    private Long fiveSmaValue = 0l;
    private Long shortValue_20M = 20 * 1000 * 1000l;
    private boolean isHighSell = false;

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

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("S_Beta"), betaCoefficient_value);
        fieldToComponentMap.put(ResManager.getFieldID("S_RSI14"), RSI14_value);
        
        fieldToComponentMap.put(ResManager.getFieldID("1mthHigh"), high_low_1M_value);
        fieldToComponentMap.put(ResManager.getFieldID("1mthLow"), high_low_1M_value);
        fieldToComponentMap.put(ResManager.getFieldID("52WkHigh"), high_low_52W_value);
        fieldToComponentMap.put(ResManager.getFieldID("52WkLow"), high_low_52W_value);
        fieldToComponentMap.put(ResManager.getFieldID("ADRCloseHKD"), ADRValue);
        fieldToComponentMap.put(ResManager.getFieldID("ADRPerChg"), ADRValue);
        fieldToComponentMap.put(ResManager.getFieldID("shortSell"), shortSellValue);
        //        fieldToComponentMap.put(ResManager.getFieldID("ShortSellDate"), shortSellValue);
        fieldToComponentMap.put(ResManager.getFieldID("ShortSell5SMA"), shortSellValue);
        fieldToComponentMap.put(ResManager.getFieldID("marketCap"), marketCapValue);
        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("ColNameColor");
        Color textLinkColor = ResManager.getColor("TextLinkColor");
        Color ProsticksColor = ResManager.getColor("Prosticks_Text");

        nameLabelPanel.setBackground(valueBGColor);
        valueLabelPanel.setBackground(valueBGColor);
        ASharePanel.setBackground(valueBGColor);
        ADRPanel.setBackground(valueBGColor);
        betaCoefficient_name.setForeground(textColor);
        RSI14_name.setForeground(textColor);
        high_low_1M_name.setForeground(textColor);
        high_low_52W_name.setForeground(textColor);
        high_low_history_name.setForeground(textColor);
        AShareName.setForeground(textLinkColor);
        ADRName.setForeground(textLinkColor);
        if (isHighSell) {
            shortSellName.setForeground(ResManager.getColor(StaticConst.COLOR_UP));
        } else {
            shortSellName.setForeground(textLinkColor);
        }

        marketCapName.setForeground(textColor);

        betaCoefficient_value.setForeground(textColor);
        RSI14_value.setForeground(textColor);
        high_low_1M_value.setForeground(textColor);
        high_low_52W_value.setForeground(textColor);
        high_low_history_value.setForeground(textColor);
        AShareValue.setColor();

        ADRValue.setColor();
        ASharePerChangeValue.setForeground(textColor);
        ADRPerChangeValue.setForeground(textColor);
        shortSellValue.setForeground(textColor);
        marketCapValue.setForeground(textColor);

        this.setIcon();
    }

    private void setIcon() {
        moreIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_01);
        infoIcon = ResManager.getIcon(StaticConst.ICON_INFO);

        
        if (isHighSell) {
            shortSellName.setIcon(infoIcon);
        } else {
            shortSellName.setIcon(moreIcon);
        }
        high_low_history_name.setIcon(infoIcon);
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("AnalyticalDataFieldNameFont");
        Font valueFont = ResManager.getFont("FieldValueFont");

        betaCoefficient_name.setBaseFont(nameFont);
        RSI14_name.setBaseFont(nameFont);
        high_low_1M_name.setBaseFont(nameFont);
        high_low_52W_name.setBaseFont(nameFont);
        high_low_history_name.setBaseFont(nameFont);
        AShareName.setBaseFont(nameFont);
        ADRName.setBaseFont(nameFont);
        shortSellName.setBaseFont(nameFont);
        marketCapName.setBaseFont(nameFont);

        betaCoefficient_value.setBaseFont(valueFont);
        RSI14_value.setBaseFont(valueFont);
        high_low_1M_value.setBaseFont(valueFont);
        high_low_52W_value.setBaseFont(valueFont);
        high_low_history_value.setBaseFont(valueFont);
        shortSellValue.setBaseFont(valueFont);
        marketCapValue.setBaseFont(valueFont);
    }

    public void setText() {
        betaCoefficient_name.setText(ResManager.getText("SingleQuoteScreen.BetaCoefficient"));
        RSI14_name.setText(ResManager.getText("SingleQuoteScreen.RSI_name14"));
        high_low_1M_name.setText(ResManager.getText("SingleQuoteScreen.high_low_1M_name"));
        high_low_52W_name.setText(ResManager.getText("SingleQuoteScreen.high_low_52W_name"));
        high_low_history_name.setText(ResManager.getText("SingleQuoteScreen.high_low_history_name"));
        AShareName.setText(ResManager.getText("SingleQuoteScreen.AShareName"));
        ADRName.setText(ResManager.getText("SingleQuoteScreen.ADRName"));
        marketCapName.setText(ResManager.getText("SingleQuoteScreen.marketCapName"));
        high_low_history_name.setToolTipText(ResManager.getText("SingleQuoteScreen.ToolTip_HistoricalHL"));

        // if (isHighSell) {
        // shortSellName.setText(ResManager.getText("SingleQuoteScreen.highEmptyName"));
        // shortSellName.setToolTipText(ResManager.getText("SingleQuoteScreen.highEmptyTip"));
        // } else {
        // shortSellName.setText(ResManager.getText("SingleQuoteScreen.putEmptyName"));
        // shortSellName.setToolTipText(null);
        // }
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
            AShareValue.clearData();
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
                returnValue = 0.34;
            } else if (length == 6) {
                returnValue = 0.40;
            } else if (length == 7) {
                returnValue = 0.44;
            }
        } else {
            returnValue = defaultValue;
        }
        return returnValue;
    }

}
