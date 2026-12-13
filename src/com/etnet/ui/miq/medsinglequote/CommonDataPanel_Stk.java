package com.etnet.ui.miq.medsinglequote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.HashMap;

import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.RefreshableObj;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.singlequote.ExNominalLabel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.GeneralUtilities;
import com.etnet.ui.mutiquote.quote.special.AssistantDataPanel_Stock_M;

public class CommonDataPanel_Stk extends IQPanel {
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

    private IQLabel PE_Name;
    private IQLabel EPE_Name;
    private IQLabel percentYieldName;
    private IQLabel estPercentYieldName;
    private IQLabel NAV_Name; // Added in V7.7 for ETF
    private IQLabel premName; // Added in V7.7 for ETF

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
    // private IQLabel NAV_Value; // Added in V7.7 for ETF
    private AssistantDataPanel_Stock_M.NAV_Label NAVvalue;
    private IQLabel premValue; // Added in V7.7 for ETF

    private IQLabel PE_Value;
    private IQLabel EPE_Value;
    private IQLabel percentYieldValue;
    private IQLabel estPercentYieldValue;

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

    protected boolean isGetETFIOPV = false;

    private ImageIcon moreIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_01);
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
    private RefreshableObj CASTriggerRefreshObj;
    protected boolean isDayCloseFieldReturn;

    public CommonDataPanel_Stk(Screen screen) {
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

        PE_Value.setText("");
        percentYieldValue.setText("");
        EPE_Value.setText("");
        estPercentYieldValue.setText("");

        // NAV_Value.setText("");
        isGetETFIOPV = false;
        NAVvalue.clearData();
        premValue.setText("");

        IEP = "";
        IEV = "";

        high52Week = null;
        low52Week = null;
        high = null;
        low = null;

        highValue.setForeground(colNameColor);
        lowValue.setForeground(colNameColor);
        isDayCloseFieldReturn = false;
    }

    private void createGUI() {
        createNameLabels();
        createValueLabels();

        nameLabelPanel = new JPanel();
        valueLabelPanel = new JPanel();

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
        double[][] size = { { 0, TableLayout.FILL }, rowSize };
        TableLayout tableLayout = new TableLayout(size);
        nameLabelPanel.setLayout(tableLayout);
        valueLabelPanel.setLayout(tableLayout);

        int col = 1;
        int row = 0;
        String dot = ",";
        nameLabelPanel.add(nominalName, col + dot + (row++));
        nameLabelPanel.add(chgName, col + dot + (row++));
        nameLabelPanel.add(percentChgName, col + dot + (row++));
        nameLabelPanel.add(nameSplitLine_01, "0, " + row + dot + col + dot + (row++));
        nameLabelPanel.add(openName, col + dot + (row++));
        nameLabelPanel.add(highName, col + dot + (row++));
        nameLabelPanel.add(lowName, col + dot + (row++));
        nameLabelPanel.add(closeName, col + dot + (row++));
        nameLabelPanel.add(sharesName, col + dot + (row++));
        nameLabelPanel.add(turnoverName, col + dot + (row++));
        nameLabelPanel.add(transName, col + dot + (row++));
        nameLabelPanel.add(lotsizeName, col + dot + (row++));
        nameLabelPanel.add(currencyName, col + dot + (row++));
        nameLabelPanel.add(IEP_IEV_Name, col + dot + (row++));
        nameLabelPanel.add(spreadName, col + dot + (row++));

        nameLabelPanel.add(PE_Name, col + dot + (row++));
        nameLabelPanel.add(percentYieldName, col + dot + (row++));

        if (Util.isETF(screen.getCode())) {
            valueLabelPanel.add(this.NAV_Name, col + dot + (row++));
            valueLabelPanel.add(this.premName, col + dot + (row++));
        } else {
            nameLabelPanel.add(EPE_Name, col + dot + (row++));
            nameLabelPanel.add(estPercentYieldName, col + dot + (row++));
        }

        col = 1;
        row = 0;
        valueLabelPanel.add(nominalValue, col + dot + (row++));
        valueLabelPanel.add(chgValue, col + dot + (row++));
        valueLabelPanel.add(percentChgValue, col + dot + (row++));
        valueLabelPanel.add(valueSplitLine_01, "0, " + row + dot + col + dot + (row++));
        valueLabelPanel.add(openValue, col + dot + (row++));
        valueLabelPanel.add(highValue, col + dot + (row++));
        valueLabelPanel.add(lowValue, col + dot + (row++));
        valueLabelPanel.add(closeValue, col + dot + (row++));
        valueLabelPanel.add(sharesValue, col + dot + (row++));
        valueLabelPanel.add(turnoverValue, col + dot + (row++));
        valueLabelPanel.add(transValue, col + dot + (row++));
        valueLabelPanel.add(lotsizeValue, col + dot + (row++));
        valueLabelPanel.add(currencyValue, col + dot + (row++));
        valueLabelPanel.add(IEP_IEV_Value, col + dot + (row++));
        valueLabelPanel.add(spreadValue, col + dot + (row++));

        valueLabelPanel.add(PE_Value, col + dot + (row++));
        valueLabelPanel.add(percentYieldValue, col + dot + (row++));

        if (Util.isETF(screen.getCode())) {
            valueLabelPanel.add(this.NAVvalue, col + dot + (row++));
            valueLabelPanel.add(this.premValue, col + dot + (row++));
        } else {
            valueLabelPanel.add(EPE_Value, col + dot + (row++));
            valueLabelPanel.add(estPercentYieldValue, col + dot + (row++));
        }

        this.setLayout(new TableLayout(new double[][] { { 0.505, TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(nameLabelPanel, "0, 0");
        this.add(valueLabelPanel, "1, 0");
    }

    public void changeDisplayLabel(String code) {

        this.NAV_Name.setVisible(false);
        this.NAVvalue.setVisible(false);
        this.premName.setVisible(false);
        this.premValue.setVisible(false);

        EPE_Value.setVisible(false);
        EPE_Name.setVisible(false);
        estPercentYieldValue.setVisible(false);
        estPercentYieldName.setVisible(false);

        if (Util.isETF(code)) {
            this.NAV_Name.setVisible(true);
            this.NAVvalue.setVisible(true);
            this.premName.setVisible(true);
            this.premValue.setVisible(true);

            nameLabelPanel.add(NAV_Name, "1,17");
            valueLabelPanel.add(NAVvalue, "1,17");

            nameLabelPanel.add(premName, "1,18");
            valueLabelPanel.add(premValue, "1,18");

        } else {
            this.EPE_Name.setVisible(true);
            this.EPE_Value.setVisible(true);
            this.estPercentYieldName.setVisible(true);
            this.estPercentYieldValue.setVisible(true);

            nameLabelPanel.add(EPE_Name, "1,17");
            valueLabelPanel.add(EPE_Value, "1,17");

            nameLabelPanel.add(estPercentYieldName, "1,18");
            valueLabelPanel.add(estPercentYieldValue, "1,18");
        }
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

        PE_Name = new IQLabel();
        percentYieldName = new IQLabel();

        this.NAV_Name = new IQLabel();
        this.premName = new IQLabel();

        EPE_Name = new IQLabel(moreIcon);
        EPE_Name.setHorizontalAlignment(SwingConstants.LEFT);
        EPE_Name.setHorizontalTextPosition(SwingConstants.LEFT);
        estPercentYieldName = new IQLabel(moreIcon);
        estPercentYieldName.setHorizontalAlignment(SwingConstants.LEFT);
        estPercentYieldName.setHorizontalTextPosition(SwingConstants.LEFT);

        EPE_Name.addMouseListener(linkListener);
        estPercentYieldName.addMouseListener(linkListener);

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
        nominalValue = new ExNominalLabel(false) {
            @Override
            public void refresh(String fieldID, Object value, boolean isSnapshot) {
                super.refresh(fieldID, value, isSnapshot);
                if (CommonDataPanel_Stk.this.screen != null) {
                    ((MedSingleQuoteScreen) (CommonDataPanel_Stk.this.screen)).setDTDCMainNominal(Double
                            .parseDouble(value.toString()));
                }
            }
        };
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
        sharesValue = new IQLabel("") {
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                if (fieldID.equals(ResManager.getFieldID("volume"))) {
                    if (value != null) {
                        if (CommonDataPanel_Stk.this.screen != null) {
                            ((MedSingleQuoteScreen) (CommonDataPanel_Stk.this.screen)).setDTDCMainVolume(Long
                                    .parseLong(value.toString()));
                        }
                    }
                }
            }
        };
        turnoverValue = new IQLabel("") {
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                if (fieldID.equals(ResManager.getFieldID("turnover"))) {
                    if (value != null) {
                        if (CommonDataPanel_Stk.this.screen != null) {
                            ((MedSingleQuoteScreen) (CommonDataPanel_Stk.this.screen)).setDTDCMainTurnover(Long
                                    .parseLong(value.toString()));
                        }
                    }
                }
            }
        };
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
                        if (CommonDataPanel_Stk.this.screen != null) {
                            ((MedSingleQuoteScreen) (CommonDataPanel_Stk.this.screen)).setDTDCMainCurrency(currency);
                        }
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

        PE_Value = new IQLabel();
        EPE_Value = new IQLabel();
        percentYieldValue = new IQLabel();
        estPercentYieldValue = new IQLabel();

        //  this.NAV_Value = new IQLabel();

        this.NAVvalue = new AssistantDataPanel_Stock_M.NAV_Label(this.NAV_Name);

        this.premValue = new IQLabel();

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        chgValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);
        percentChgValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL_NONCOMMA);
        nominalValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        openValue.setFormatter(formatter);
        highValue.setFormatter(formatter);
        lowValue.setFormatter(formatter);
        closeValue.setFormatter(formatter);
        PE_Value.setFormatter(formatter);
        EPE_Value.setFormatter(formatter);
        // this.NAV_Value.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_P_SIGN);
        percentYieldValue.setFormatter(formatter);
        estPercentYieldValue.setFormatter(formatter);
        premValue.setFormatter(formatter);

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

        //this.NAV_Value.setHorizontalAlignment(IQLabel.LEFT);

        this.premValue.setHorizontalAlignment(IQLabel.LEFT);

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
        fieldToComponentMap.put(ResManager.getFieldID("PERatio"), PE_Value);
        fieldToComponentMap.put(ResManager.getFieldID("perYield"), percentYieldValue);
        fieldToComponentMap.put(ResManager.getFieldID("EPE"), EPE_Value);
        fieldToComponentMap.put(ResManager.getFieldID("perEYield"), estPercentYieldValue);

        fieldToComponentMap.put(ResManager.getFieldID("Etf_Nav"), NAVvalue);
        fieldToComponentMap.put(ResManager.getFieldID("D_ETF_IOPV"), NAVvalue);
        fieldToComponentMap.put(ResManager.getFieldID("Etf_Nav_Date"), NAVvalue);
        fieldToComponentMap.put(ResManager.getFieldID("S_Etf_Prem"), premValue);

        fieldToComponentMap.put(ResManager.getFieldID("D_DayClose"), this.CASTriggerRefreshObj);
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color gridLineColor = ResManager.getColor("GridLineColor");
        // Color textLinkColor = ResManager.getColor("TextLinkColor");
        Color textLinkColor = ResManager.getColor("MedSingleQuoteScreen.TextLinkColor");
        colNameColor = ResManager.getColor("ColNameColor");

        nameLabelPanel.setBackground(valueBGColor);
        valueLabelPanel.setBackground(valueBGColor);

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

        PE_Name.setForeground(colNameColor);
        percentYieldName.setForeground(colNameColor);
        EPE_Name.setForeground(textLinkColor);
        estPercentYieldName.setForeground(textLinkColor);
        NAV_Name.setForeground(colNameColor);
        premName.setForeground(colNameColor);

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

        PE_Value.setForeground(colNameColor);
        EPE_Value.setForeground(colNameColor);
        percentYieldValue.setForeground(colNameColor);
        estPercentYieldValue.setForeground(colNameColor);
        // NAV_Value.setForeground(colNameColor);
        NAVvalue.setColor();
        premValue.setForeground(colNameColor);

        nameSplitLine_01.setForeground(gridLineColor);
        nameSplitLine_01.setBackground(valueBGColor);
        valueSplitLine_01.setForeground(gridLineColor);
        valueSplitLine_01.setBackground(valueBGColor);

        this.setIcon();
    }

    private void setIcon() {
        if (screen.getScreenViewType() == ScreenViewType.MIQ || screen.getScreenViewType() == ScreenViewType.MIQ_MQ
                || screen.getScreenViewType() == ScreenViewType.MIQ_DQ) {
            EPE_Name.setIcon(null);
            estPercentYieldName.setIcon(null);
        } else {
            moreIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_01);
            EPE_Name.setIcon(moreIcon);
            estPercentYieldName.setIcon(moreIcon);
        }
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("MedSingleQuoteScreen.FieldNameFont");
        Font valueFont = ResManager.getFont("MedSingleQuoteScreen.FieldValueFont");
        Font nominalValueBigFont = ResManager.getFont("MedSingleQuoteScreen.NominalValueBigFont");
        // Font spreadValueFont = ResManager.getFont("MedSingleQuoteScreen.FieldSpreadValueFont");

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

        PE_Name.setBaseFont(nameFont);
        percentYieldName.setBaseFont(nameFont);
        EPE_Name.setBaseFont(nameFont);
        estPercentYieldName.setBaseFont(nameFont);
        NAV_Name.setBaseFont(nameFont);
        premName.setBaseFont(nameFont);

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

        PE_Value.setBaseFont(valueFont);
        EPE_Value.setBaseFont(valueFont);
        percentYieldValue.setBaseFont(valueFont);
        estPercentYieldValue.setBaseFont(valueFont);

        // NAV_Value.setBaseFont(valueFont);
        NAVvalue.setFont(nameFont, valueFont);
        premValue.setBaseFont(valueFont);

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

        PE_Name.setText(ResManager.getText("SingleQuoteScreen.PE_Name"));
        percentYieldName.setText(ResManager.getText("SingleQuoteScreen.percentYieldName"));
        EPE_Name.setText(ResManager.getText("SingleQuoteScreen.EPE_Name"));
        estPercentYieldName.setText(ResManager.getText("SingleQuoteScreen.estPercentYieldName"));

        premName.setText(ResManager.getText("SectorScreen.Prem"));
        NAVvalue.setText();
        // NAV_Name.setText(ResManager.getText("SingleQuoteScreen.NAVname"));
    }
}
