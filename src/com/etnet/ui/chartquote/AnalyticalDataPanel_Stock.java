package com.etnet.ui.chartquote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.HashMap;
import java.util.Map;

import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;

public class AnalyticalDataPanel_Stock extends IQPanel {
    /* name labels */
    private IQLabel betaCoefficient_name;
    private IQLabel RSI14_name;
    private IQLabel high_low_1M_name;
    private IQLabel high_low_52W_name;
    private IQLabel wtAvgName;
    private IQLabel AShareName;
    private IQLabel ADRName;
    private IQLabel marketCapName;

    /* value labels */
    private IQLabel betaCoefficient_value;
    private IQLabel RSI14_value;
    private IQLabel high_low_1M_value;
    private IQLabel high_low_52W_value;
    private IQLabel wtAvgValue;
    private IQLabel AShareValue;
    private IQLabel ADRValue;
    private IQLabel marketCapValue;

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

    private JPanel nameLabelPanel;
    private JPanel valueLabelPanel;
    private boolean isActive = false;

    private MiniASharePanel miniASharePanel;

    private ImageIcon moreIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_01);
    private MouseListener linkListener = new HandCursorLabelMouseListener() {
        @Override
        public void mouseClicked(MouseEvent e) {
        	if (e.getSource() == AShareName) {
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

    public void regFieldsToScreen(boolean bSubmit) {
        miniASharePanel.regFieldsToScreen(bSubmit);
        super.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        miniASharePanel.unRegFieldsToScreen(bSubmit);
        super.unRegFieldsToScreen(bSubmit);
    }

    public AnalyticalDataPanel_Stock(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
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
        betaCoefficient_value.setText("");
        RSI14_value.setText("");
        high_low_1M_value.setText("");
        high_low_52W_value.setText("");
        wtAvgValue.setText("");
        AShareValue.setText("");
        ADRValue.setText("");
        marketCapValue.setText("");

        modalPoint = "";
        modalCount = "";
        activeRangeHigh = "";
        activeRangeLow = "";
        high_1M = "";
        low_1M = "";
        high_52W = "";
        low_52W = "";

        ADRCloseHKD = "";
        ADRPerChg = "";
    }

    private void createGUI() {
        betaCoefficient_name = new IQLabel();
        RSI14_name = new IQLabel();

        high_low_1M_name = new IQLabel();
        high_low_52W_name = new IQLabel();
        wtAvgName = new IQLabel();
        AShareName = new IQLabel();
        ADRName = new IQLabel();
        marketCapName = new IQLabel();


        AShareName.addMouseListener(linkListener);
        ADRName.addMouseListener(linkListener);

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

        betaCoefficient_value = new IQLabel();
        RSI14_value = new IQLabel();
        
        wtAvgValue = new IQLabel();

        AShareValue = new IQLabel("9999") {
            Formatter nominalFormatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
            Formatter perChgFormatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);

            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("nominal"))) {
                    AShareNominal = nominalFormatter.format(value);
                } else if (fieldID.equals(ResManager.getFieldID("perChange"))) {
                    ASharePerChg = perChgFormatter.format(value);
                }
                this.setText(AShareNominal + "(" + ASharePerChg + ")");
            }
        };

        ADRValue = new IQLabel("9999") {
            Formatter closeFormatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
            Formatter perChgFormatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);

            @Override
            public void refresh(String fieldID, Object value) {
                if (fieldID.equals(ResManager.getFieldID("ADRCloseHKD"))) {
                    ADRCloseHKD = closeFormatter.format(value);
                } else if (fieldID.equals(ResManager.getFieldID("ADRPerChg"))) {
                    ADRPerChg = perChgFormatter.format(value);
                }
                this.setText(ADRCloseHKD + "(" + ADRPerChg + ")");
            }
        };
        marketCapValue = new IQLabel();
        
        miniASharePanel = new MiniASharePanel(this.screen);

        Formatter formatter = null;
        
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        betaCoefficient_value.setFormatter(formatter);
        
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        RSI14_value.setFormatter(formatter);
        high_low_1M_value.setFormatter(formatter);
        high_low_52W_value.setFormatter(formatter);
        wtAvgValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        
        AShareValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
        marketCapValue.setFormatter(formatter);

        double[] rowSize = new double[8];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == (rowSize.length - 1)) {
                rowSize[i] = TableLayoutConstants.FILL;
                continue;
            } else {
                rowSize[i] = 1.0 / rowSize.length;
            }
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
        nameLabelPanel.add(wtAvgName, col + dot + (row++));
        nameLabelPanel.add(AShareName, col + dot + (row++));
        nameLabelPanel.add(ADRName, col + dot + (row++));
        nameLabelPanel.add(marketCapName, col + dot + (row++));
        nameLabelPanel.add(betaCoefficient_name, col + dot + (row++));
        nameLabelPanel.add(RSI14_name, col + dot + (row++));

        /* add value label */
        row = 0;
        valueLabelPanel.add(high_low_1M_value, col + dot + (row++));
        valueLabelPanel.add(high_low_52W_value, col + dot + (row++));
        valueLabelPanel.add(wtAvgValue, col + dot + (row++));
        valueLabelPanel.add(AShareValue, col + dot + (row++));
        valueLabelPanel.add(ADRValue, col + dot + (row++));
        valueLabelPanel.add(marketCapValue, col + dot + (row++));
        valueLabelPanel.add(betaCoefficient_value, col + dot + (row++));
        valueLabelPanel.add(RSI14_value, col + dot + (row++));

        double[][] layoutSize = new double[][] { { 0.48, TableLayout.FILL }, { TableLayout.FILL } };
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
        fieldToComponentMap.put(ResManager.getFieldID("S_Beta"), betaCoefficient_value);
        fieldToComponentMap.put(ResManager.getFieldID("S_RSI14"), RSI14_value);
        
        fieldToComponentMap.put(ResManager.getFieldID("1mthHigh"), high_low_1M_value);
        fieldToComponentMap.put(ResManager.getFieldID("1mthLow"), high_low_1M_value);
        fieldToComponentMap.put(ResManager.getFieldID("52WkHigh"), high_low_52W_value);
        fieldToComponentMap.put(ResManager.getFieldID("52WkLow"), high_low_52W_value);
        fieldToComponentMap.put(ResManager.getFieldID("weightedAverage"), wtAvgValue);
        fieldToComponentMap.put(ResManager.getFieldID("ADRCloseHKD"), ADRValue);
        fieldToComponentMap.put(ResManager.getFieldID("ADRPerChg"), ADRValue);
        fieldToComponentMap.put(ResManager.getFieldID("marketCap"), marketCapValue);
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

        betaCoefficient_name.setForeground(textColor);
        RSI14_name.setForeground(textColor);
        high_low_1M_name.setForeground(textColor);
        high_low_52W_name.setForeground(textColor);
        wtAvgName.setForeground(textColor);
        AShareName.setForeground(textLinkColor);
        ADRName.setForeground(textLinkColor);
        marketCapName.setForeground(textColor);

        betaCoefficient_value.setForeground(textColor);
        RSI14_value.setForeground(textColor);
        high_low_1M_value.setForeground(textColor);
        high_low_52W_value.setForeground(textColor);
        wtAvgValue.setForeground(textColor);
        AShareValue.setForeground(textColor);
        ADRValue.setForeground(textColor);
        marketCapValue.setForeground(textColor);

        this.setIcon();
    }

    private void setIcon() {

    }

    public void setFont() {
        Font nameFont = ResManager.getFont("AnalyticalDataFieldNameFont");
        // Font valueFont = ResManager.getFont("FieldValueFont");
        Font valueFont = ResManager.getFont("FieldValueMQFont");

        betaCoefficient_name.setBaseFont(nameFont);
        RSI14_name.setBaseFont(nameFont);
        high_low_1M_name.setBaseFont(nameFont);
        high_low_52W_name.setBaseFont(nameFont);
        wtAvgName.setBaseFont(nameFont);
        AShareName.setBaseFont(nameFont);
        ADRName.setBaseFont(nameFont);
        marketCapName.setBaseFont(nameFont);

        betaCoefficient_value.setBaseFont(valueFont);
        RSI14_value.setBaseFont(valueFont);
        high_low_1M_value.setBaseFont(valueFont);
        high_low_52W_value.setBaseFont(valueFont);
        wtAvgValue.setBaseFont(valueFont);
        ADRValue.setBaseFont(valueFont);
        AShareValue.setBaseFont(valueFont);
        marketCapValue.setBaseFont(valueFont);
    }

    public void setText() {
        betaCoefficient_name.setText(ResManager.getText("SingleQuoteScreen.BetaCoefficient"));
        RSI14_name.setText(ResManager.getText("SingleQuoteScreen.RSI_name14"));
        high_low_1M_name.setText(ResManager.getText("SingleQuoteScreen.high_low_1M_name"));
        high_low_52W_name.setText(ResManager.getText("SingleQuoteScreen.high_low_52W_name"));
        wtAvgName.setText(ResManager.getText("SingleQuoteScreen.wtAvgName"));
        AShareName.setText(ResManager.getText("SingleQuoteScreen.AShareName"));
        ADRName.setText(ResManager.getText("SingleQuoteScreen.ADRName"));
        marketCapName.setText(ResManager.getText("SingleQuoteScreen.marketCapName"));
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
}
