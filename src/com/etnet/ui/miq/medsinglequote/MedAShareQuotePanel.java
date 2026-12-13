package com.etnet.ui.miq.medsinglequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

import com.etnet.client.StaticConst;
import com.etnet.storage.struct.fieldstruct.LimitUDStruct;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.Sma4SinglQuotation;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTranQueue;
import com.etnet.ui.componets.ImagePanel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.singlequote.ExNominalLabel;
import com.etnet.ui.translog.Util;

public class MedAShareQuotePanel extends IQPanel {
    private JPanel quotePanel;
    private JSeparator vSplitLine;

    private JPanel leftQuotePanel;
    private JPanel bidAskHeadPanel;
    private IQLabel bidTitle;
    private IQLabel askTitle;
    private IQLabel bidPrice;
    private IQLabel askPrice;
    private IQTranQueue tranQueue;
    private JPanel leftBottomQuotePanel;

    private JSeparator hSplitLine_01;
    private JSeparator hSplitLine_02;
    private JSeparator hSplitLine_03;

    /* name-labels */
    private IQLabel lastPriceName;
    private IQLabel chgName;
    private IQLabel percentChgName;
    private IQLabel openName;
    private IQLabel highName;
    private IQLabel lowName;
    private IQLabel closeName;
    private IQLabel sharesName;
    private IQLabel turnoverName;
    private IQLabel PE_Name;
    private IQLabel percentYieldName;
    private IQLabel percentPremiumName;
    private IQLabel perPrem5DayName;
    private IQLabel upLimitName;
    private IQLabel downLimitName;
    private IQLabel avg_5_name;
    private IQLabel avg_10_name;
    private IQLabel avg_20_name;

    /* value-labels */
    private ExNominalLabel lastPriceValue;
    private IQLabel chgValue;
    private IQLabel percentChgValue;
    private IQLabel openValue;
    private IQLabel highValue;
    private IQLabel lowValue;
    private IQLabel closeValue;
    private IQLabel sharesValue;
    private IQLabel turnoverValue;
    private IQLabel PE_Value;
    private IQLabel percentYieldValue;
    private IQLabel percentPremiumValue;
    private IQLabel perPrem5DayValue;
    private IQLabel upLimitValue;
    private IQLabel downLimitValue;
    private IQLabel avg_5_Value;
    private IQLabel avg_10_Value;
    private IQLabel avg_20_Value;

    private JPanel rightQuotePanel;
    private IQLabel titleLabel;

    private Color valueBGColor = null;
    private Color priceUpColor = null;
    private Color priceDnColor = null;
    private Color unchangeColor = null;

    private String AShareCode = "";
    private Double last = null;
    private Double upLimit = null;
    private Double downLimit = null;

    private String currenAcode = "";
    private String currenHcode = "";

    private ImageIcon bidIcon = ResManager.getIcon(StaticConst.ICON_BID);
    private ImageIcon askIcon = ResManager.getIcon(StaticConst.ICON_ASK);

    public void regFieldsToScreen(boolean bSubmit) {
        screen.regFields(screen.getRelatedACode(), this.getFieldIDs(), this, bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        screen.unRegFields(screen.getRelatedACode(), this.getFieldIDs(), this, bSubmit);
    }

    public void active() {
        this.sendHttpRequest();
    }

    public void reconnect() {
        // this.setTop5TranTimerStatus(true);
        // this.sendHttpRequest();

        this.inactive();
        this.active();
    }

    public void changeSecCode(String newCode, String ACode) {
        currenAcode = ACode.substring(2, ACode.length());
        currenHcode = newCode;
        this.sendHttpRequest();
    }

    private void sendHttpRequest() {
        new Thread(new Runnable() {
            public void run() {
                screen.getCommandController().getPremiumData4Chart(screen.getCode(), screen);
            }
        }).start();
    }

    public void update(ChartData chartData) {
        this.updateSMA(chartData);
    }

    public void updateSMA(ChartData chartData) {
        if (ResManager.getFieldID("AShare_SMA").equalsIgnoreCase(chartData.getFieldID())) {
            Sma4SinglQuotation sma = (Sma4SinglQuotation) chartData;
            // System.out.println("sma = " + sma);
            perPrem5DayValue.refresh(null, sma.getSma5Forpreminum());
            avg_5_Value.refresh(null, sma.getSma5ForAstock());
            avg_10_Value.refresh(null, sma.getSma10ForAstock());
            avg_20_Value.refresh(null, sma.getSma20ForAstock());
        }
    }

    public MedAShareQuotePanel(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    private void createGUI() {
        vSplitLine = new JSeparator(SwingConstants.VERTICAL);
        hSplitLine_01 = new JSeparator();
        hSplitLine_02 = new JSeparator();
        hSplitLine_03 = new JSeparator();
        leftQuotePanel = createLeftPanel();
        rightQuotePanel = createRightPanel();

        quotePanel = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL, 1, TableLayout.FILL },
                { TableLayout.FILL } }));
        quotePanel.add(leftQuotePanel, "0, 0");
        quotePanel.add(vSplitLine, "1, 0");
        quotePanel.add(rightQuotePanel, "2, 0");

        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(quotePanel, "0, 0");
    }

    private ImagePanel bidHeadPanel;
    private ImagePanel askHeadPanel;

    private JPanel createBidAskHeadPanel() {
        JPanel panel = new JPanel();
        bidTitle = new IQLabel();
        askTitle = new IQLabel();
        bidPrice = new IQLabel();
        askPrice = new IQLabel();

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        bidPrice.setFormatter(formatter);
        askPrice.setFormatter(formatter);

        bidTitle.setHorizontalAlignment(SwingConstants.LEFT);
        bidTitle.setVerticalAlignment(SwingConstants.CENTER);
        askTitle.setHorizontalAlignment(SwingConstants.RIGHT);
        askTitle.setVerticalAlignment(SwingConstants.CENTER);
        bidPrice.setHorizontalAlignment(SwingConstants.CENTER);
        askPrice.setHorizontalAlignment(SwingConstants.CENTER);

        bidHeadPanel = new ImagePanel(bidIcon);
        bidHeadPanel.setBaseSize(119, 55);
        bidHeadPanel.setLayout(new TableLayout(new double[][] { { 5, TableLayoutConstants.FILL },
                { 0.4, TableLayoutConstants.FILL } }));
        bidHeadPanel.add(bidTitle, "1, 0");
        bidHeadPanel.add(bidPrice, "0, 1, 1, 1");
        askHeadPanel = new ImagePanel(askIcon);
        askHeadPanel.setBaseSize(119, 55);
        askHeadPanel.setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL, 5 },
                { 0.4, TableLayoutConstants.FILL } }));
        askHeadPanel.add(askTitle, "0, 0");
        askHeadPanel.add(askPrice, "0, 1, 1, 1");
        panel
                .setLayout(new TableLayout(new double[][] { { TableLayout.FILL, TableLayout.FILL },
                        { TableLayout.FILL } }));
        panel.add(bidHeadPanel, "0, 0");
        panel.add(askHeadPanel, "1, 0");
        panel.setOpaque(false);
        return panel;
    }

    private JPanel createLeftBottomPanel() {
        PE_Name = new IQLabel();
        percentYieldName = new IQLabel();
        percentPremiumName = new IQLabel();
        perPrem5DayName = new IQLabel();
        upLimitName = new IQLabel();
        downLimitName = new IQLabel();

        PE_Value = new IQLabel("9999");
        percentYieldValue = new IQLabel("9999");
        percentPremiumValue = new IQLabel("9999");
        perPrem5DayValue = new IQLabel("9999");
        upLimitValue = new IQLabel("9999/9999") {
            @Override
            public void refresh(String fieldID, Object value) {
                if (value != null) {
                    LimitUDStruct struct = (LimitUDStruct) value;
                    String str = formatter.format(struct.getLimPrice());
                    this.setText(str);
                    try {
                        upLimit = Double.valueOf(str);
                    } catch (NumberFormatException e) {
                        upLimit = null;
                    }

                    if ((upLimit != null) && (last != null) && ((last + 0.0001) >= upLimit)) {
                        upLimitValue.setBackground(priceUpColor);
                        upLimitValue.setForeground(Color.WHITE);
                        lastPriceValue.setUpLimit(true);
                        lastPriceValue.setChange(lastPriceValue.getChange());
                        return;
                    }
                }
            }
        };
        downLimitValue = new IQLabel("9999/9999") {
            @Override
            public void refresh(String fieldID, Object value) {
                if (value != null) {
                    LimitUDStruct struct = (LimitUDStruct) value;
                    String str = formatter.format(struct.getLimPrice());
                    this.setText(str);
                    try {
                        downLimit = Double.valueOf(str);
                    } catch (NumberFormatException e) {
                        downLimit = null;
                    }

                    if ((downLimit != null) && (last != null) && (last <= (downLimit + 0.0001))) {
                        downLimitValue.setBackground(priceDnColor);
                        downLimitValue.setForeground(Color.WHITE);
                        lastPriceValue.setDownLimit(true);
                        lastPriceValue.setChange(lastPriceValue.getChange());
                        return;
                    }
                }
            }
        };

        upLimitValue.setOpaque(true);
        downLimitValue.setOpaque(true);

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        PE_Value.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_P_SIGN);
        percentYieldValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_2_DECIMAL_NONCOMMA);
        upLimitValue.setFormatter(formatter);
        downLimitValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PN_SIGN);
        percentPremiumValue.setFormatter(formatter);
        perPrem5DayValue.setFormatter(formatter);

        double[] rowSize = new double[6];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == (rowSize.length - 1)) {
                rowSize[i] = TableLayout.FILL;
            } else {
                rowSize[i] = 1.0 / rowSize.length;
            }
        }
        double[][] size = { { 2, 0.57, 0, TableLayout.FILL }, rowSize };
        TableLayout tableLayout = new TableLayout(size);
        JPanel panel = new JPanel(tableLayout);

        int col = 1;
        int row = 0;
        String dot = ",";
        panel.add(PE_Name, col + dot + (row++));
        panel.add(percentYieldName, col + dot + (row++));
        panel.add(percentPremiumName, col + dot + (row++));
        panel.add(perPrem5DayName, col + dot + (row++));
        panel.add(upLimitName, col + dot + (row++));
        panel.add(downLimitName, col + dot + (row++));

        col = 3;
        row = 0;
        panel.add(PE_Value, col + dot + (row++));
        panel.add(percentYieldValue, col + dot + (row++));
        panel.add(percentPremiumValue, col + dot + (row++));
        panel.add(perPrem5DayValue, col + dot + (row++));
        panel.add(upLimitValue, col + dot + (row++));
        panel.add(downLimitValue, col + dot + (row++));

        return panel;
    }

    private JPanel createLeftPanel() {
        bidAskHeadPanel = createBidAskHeadPanel();
        boolean ahPanelFlag = true;
        tranQueue = new IQTranQueue(screen.getScreenViewType(), 6, 6, screen, ahPanelFlag);
        leftBottomQuotePanel = createLeftBottomPanel();

        final double BH = 230d;
        TableLayout layout = new TableLayout(new double[][] { { TableLayout.FILL },
                { TableLayout.FILL, 94 / BH, 1, 100 / BH } });
        JPanel panel = new JPanel(layout);
        panel.add(bidAskHeadPanel, "0, 0");
        panel.add(tranQueue, "0, 1");
        panel.add(hSplitLine_01, "0, 2");
        panel.add(leftBottomQuotePanel, "0, 3");
        return panel;
    }

    private JPanel createRightPanel() {
        this.createNameLabels();
        this.createValueLabels();

        double[] rowSize = new double[15];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == 0) {
                rowSize[i] = TableLayout.FILL;
            } else if ((i == 4) || (i == 11)) {
                rowSize[i] = 1;
            } else {
                rowSize[i] = 1.0 / (rowSize.length - 2);
            }
        }

        double[][] size = { { 2, 0.52, 2, TableLayout.FILL }, rowSize };
        JPanel panel = new JPanel(new TableLayout(size));
        panel.add(titleLabel, "0, 0, 3, 0");

        int col = 1;
        int row = 1;
        String dot = ",";
        panel.add(lastPriceName, col + dot + (row++));
        panel.add(chgName, col + dot + (row++));
        panel.add(percentChgName, col + dot + (row++));
        panel.add(hSplitLine_02, "0" + dot + row + dot + "3" + dot + (row++));
        panel.add(openName, col + dot + (row++));
        panel.add(highName, col + dot + (row++));
        panel.add(lowName, col + dot + (row++));
        panel.add(closeName, col + dot + (row++));
        panel.add(sharesName, col + dot + (row++));
        panel.add(turnoverName, col + dot + (row++));
        panel.add(hSplitLine_03, "0" + dot + row + dot + "3" + dot + (row++));
        panel.add(avg_5_name, col + dot + (row++));
        panel.add(avg_10_name, col + dot + (row++));
        panel.add(avg_20_name, col + dot + (row++));

        col = 3;
        row = 1;
        panel.add(lastPriceValue, col + dot + (row++));
        panel.add(chgValue, col + dot + (row++));
        panel.add(percentChgValue, col + dot + (row++));
        row = row + 1;
        panel.add(openValue, col + dot + (row++));
        panel.add(highValue, col + dot + (row++));
        panel.add(lowValue, col + dot + (row++));
        panel.add(closeValue, col + dot + (row++));
        panel.add(sharesValue, col + dot + (row++));
        panel.add(turnoverValue, col + dot + (row++));
        row = row + 1;
        panel.add(avg_5_Value, col + dot + (row++));
        panel.add(avg_10_Value, col + dot + (row++));
        panel.add(avg_20_Value, col + dot + (row++));

        return panel;
    }

    private void createNameLabels() {
        lastPriceName = new IQLabel();
        chgName = new IQLabel();
        percentChgName = new IQLabel();
        openName = new IQLabel();
        highName = new IQLabel();
        lowName = new IQLabel();
        closeName = new IQLabel();
        sharesName = new IQLabel();
        turnoverName = new IQLabel();

        avg_5_name = new IQLabel();
        avg_10_name = new IQLabel();
        avg_20_name = new IQLabel();
    }

    private void createValueLabels() {
        titleLabel = new IQLabel() {
            @Override
            public void refresh(String fieldID, Object value) {
                AShareCode = formatter.format(value);
                if ((AShareCode != null) && (!AShareCode.trim().equalsIgnoreCase(""))) {
                    int pos = AShareCode.indexOf(".");
                    if (pos >= 0) {
                        AShareCode = AShareCode.substring(pos + 1);
                    }
                }
                this.setText(Util.getAShareTypeStr("A." + AShareCode) + " " + AShareCode);
            }
        };
        titleLabel.setOpaque(true);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        lastPriceValue = new ExNominalLabel(false) {
            @Override
            public void refresh(String fieldID, Object value, boolean isSnapshot) {
                super.refresh(fieldID, value, isSnapshot);
                if (value != null) {
                    last = (Double) value;
                    if (last != null) {
                        if ((upLimit != null) && ((last + 0.0001) >= upLimit)) {
                            upLimitValue.setBackground(priceUpColor);
                            upLimitValue.setForeground(Color.WHITE);
                            downLimitValue.setBackground(valueBGColor);
                            downLimitValue.setForeground(unchangeColor);
                            this.setUpDownLimit(true, false);
                            return;
                        } else if ((downLimit != null) && (last <= (downLimit + 0.0001))) {
                            upLimitValue.setBackground(valueBGColor);
                            upLimitValue.setForeground(unchangeColor);
                            downLimitValue.setBackground(priceDnColor);
                            downLimitValue.setForeground(Color.WHITE);
                            this.setUpDownLimit(false, true);
                            return;
                        } else {
                            this.setUpDownLimit(false, false);
                        }
                    }
                }
            }
        };
        chgValue = new IQLabel("9999");
        chgValue = new IQLabel("9999") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                lastPriceValue.setChange((Double) value);
            }
        };
        percentChgValue = new IQLabel("9999");
        openValue = new IQLabel("9999");
        highValue = new IQLabel("9999");
        lowValue = new IQLabel("9999");
        closeValue = new IQLabel("9999");
        sharesValue = new IQLabel("9999");
        turnoverValue = new IQLabel("9999");

        avg_5_Value = new IQLabel("9999/9999");
        avg_10_Value = new IQLabel("9999/9999");
        avg_20_Value = new IQLabel("9999/9999");

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        titleLabel.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        lastPriceValue.setFormatter(formatter);
        openValue.setFormatter(formatter);
        highValue.setFormatter(formatter);
        lowValue.setFormatter(formatter);
        closeValue.setFormatter(formatter);
        PE_Value.setFormatter(formatter);
        avg_5_Value.setFormatter(formatter);
        avg_10_Value.setFormatter(formatter);
        avg_20_Value.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_2_DECIMAL);
        upLimitValue.setFormatter(formatter);
        downLimitValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        chgValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);
        percentChgValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_P_SIGN);
        percentYieldValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PN_SIGN);
        percentPremiumValue.setFormatter(formatter);
        perPrem5DayValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
        sharesValue.setFormatter(formatter);
        turnoverValue.setFormatter(formatter);
    }

    @Override
    public void clearData() {
        bidPrice.setText("");
        askPrice.setText("");
        tranQueue.clearData();

        titleLabel.setText("");

        // lastPriceValue.setText("");
        lastPriceValue.clearData();
        chgValue.setText("");
        percentChgValue.setText("");
        openValue.setText("");
        highValue.setText("");
        lowValue.setText("");
        closeValue.setText("");
        sharesValue.setText("");
        turnoverValue.setText("");
        PE_Value.setText("");
        percentYieldValue.setText("");
        percentPremiumValue.setText("");
        perPrem5DayValue.setText("");
        upLimitValue.setText("");
        downLimitValue.setText("");
        avg_5_Value.setText("");
        avg_10_Value.setText("");
        avg_20_Value.setText("");

        last = null;
        upLimit = null;
        downLimit = null;
        upLimitValue.setBackground(valueBGColor);
        upLimitValue.setForeground(unchangeColor);
        downLimitValue.setBackground(valueBGColor);
        downLimitValue.setForeground(unchangeColor);

    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("bid"), bidPrice);
        fieldToComponentMap.put(ResManager.getFieldID("ask"), askPrice);
        fieldToComponentMap.put(ResManager.getFieldID("transQueue"), tranQueue);
        fieldToComponentMap.put(ResManager.getFieldID("code"), titleLabel);
        fieldToComponentMap.put(ResManager.getFieldID("nominal"), lastPriceValue);
        fieldToComponentMap.put(ResManager.getFieldID("change"), chgValue);
        fieldToComponentMap.put(ResManager.getFieldID("perChange"), percentChgValue);
        fieldToComponentMap.put(ResManager.getFieldID("open"), openValue);
        fieldToComponentMap.put(ResManager.getFieldID("high"), highValue);
        fieldToComponentMap.put(ResManager.getFieldID("low"), lowValue);
        fieldToComponentMap.put(ResManager.getFieldID("close"), closeValue);
        fieldToComponentMap.put(ResManager.getFieldID("volume"), sharesValue);
        fieldToComponentMap.put(ResManager.getFieldID("turnover"), turnoverValue);
        fieldToComponentMap.put(ResManager.getFieldID("PERatio"), PE_Value);
        fieldToComponentMap.put(ResManager.getFieldID("perYield"), percentYieldValue);
        fieldToComponentMap.put(ResManager.getFieldID("Premium"), percentPremiumValue);
        fieldToComponentMap.put(ResManager.getFieldID("UpLimit"), upLimitValue);
        fieldToComponentMap.put(ResManager.getFieldID("DownLimit"), downLimitValue);
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("BackgroundColour");
        valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("ColNameColor");
        Color gridLineColor = ResManager.getColor("GridLineColor");
        Color bidTextColor = ResManager.getColor("BidTextColor");
        Color askTextColor = ResManager.getColor("AskTextColor");
        Color blockTradeFgColor = ResManager.getColor("BlockTradeFgColor");
        Color tranQueueHighlightFgColor = ResManager.getColor("TranQueueHighlightFgColor");
        Color titleTextColor = ResManager.getColor("TitleTextColor");
        Color borderColor = ResManager.getColor("Border");
        Color bidPriceFgColor = ResManager.getColor("SingleQuoteScreen.BidPriceFgColor");
        Color askPriceFgColor = ResManager.getColor("SingleQuoteScreen.AskPriceFgColor");

        priceUpColor = ResManager.getColor(StaticConst.COLOR_UP);
        priceDnColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        unchangeColor = ResManager.getColor("TextColor");

        vSplitLine.setForeground(gridLineColor);
        hSplitLine_01.setForeground(gridLineColor);
        hSplitLine_02.setForeground(gridLineColor);
        hSplitLine_03.setForeground(gridLineColor);

        vSplitLine.setBackground(gridLineColor);
        hSplitLine_01.setBackground(gridLineColor);
        hSplitLine_02.setBackground(gridLineColor);
        hSplitLine_03.setBackground(gridLineColor);

        this.setBackground(bgColor);
        quotePanel.setBackground(bgColor);
        leftQuotePanel.setBackground(bgColor);
        leftBottomQuotePanel.setBackground(bgColor);
        rightQuotePanel.setBackground(bgColor);
        quotePanel.setBorder(BorderFactory.createLineBorder(borderColor, 2));

        bidTitle.setForeground(unchangeColor);
        askTitle.setForeground(unchangeColor);
        bidPrice.setForeground(bidPriceFgColor);
        askPrice.setForeground(askPriceFgColor);
        tranQueue.setColors(bidTextColor, askTextColor, textColor, blockTradeFgColor, tranQueueHighlightFgColor);
        titleLabel.setBackground(borderColor);
        titleLabel.setForeground(titleTextColor);

        lastPriceName.setForeground(textColor);
        chgName.setForeground(textColor);
        percentChgName.setForeground(textColor);
        openName.setForeground(textColor);
        highName.setForeground(textColor);
        lowName.setForeground(textColor);
        closeName.setForeground(textColor);
        sharesName.setForeground(textColor);
        turnoverName.setForeground(textColor);
        PE_Name.setForeground(textColor);
        percentYieldName.setForeground(textColor);
        percentPremiumName.setForeground(textColor);
        perPrem5DayName.setForeground(textColor);
        upLimitName.setForeground(textColor);
        downLimitName.setForeground(textColor);
        avg_5_name.setForeground(textColor);
        avg_10_name.setForeground(textColor);
        avg_20_name.setForeground(textColor);

        lastPriceValue.setColor();
        chgValue.setForeground(textColor);
        percentChgValue.setForeground(textColor);
        openValue.setForeground(textColor);
        highValue.setForeground(textColor);
        lowValue.setForeground(textColor);
        closeValue.setForeground(textColor);
        sharesValue.setForeground(textColor);
        turnoverValue.setForeground(textColor);
        PE_Value.setForeground(textColor);
        percentYieldValue.setForeground(textColor);
        percentPremiumValue.setForeground(textColor);
        perPrem5DayValue.setForeground(textColor);
        upLimitValue.setForeground(textColor);
        downLimitValue.setForeground(textColor);
        avg_5_Value.setForeground(textColor);
        avg_10_Value.setForeground(textColor);
        avg_20_Value.setForeground(textColor);

        upLimitValue.setBackground(valueBGColor);
        downLimitValue.setBackground(valueBGColor);

        bidHeadPanel.setBackground(bgColor);
        askHeadPanel.setBackground(bgColor);

        this.setIcon();
    }

    private void setIcon() {
        bidIcon = ResManager.getIcon(StaticConst.ICON_BID);
        askIcon = ResManager.getIcon(StaticConst.ICON_ASK);
        bidHeadPanel.setIcon(bidIcon);
        askHeadPanel.setIcon(askIcon);
    }

    public void setFont() {
        Font bidAskNameFont = ResManager.getFont("MedSingleQuoteScreen.BidAskNameFont");
        Font bidAskValueBigFont = ResManager.getFont("MedSingleQuoteScreen.BidAskValueBigFont");
        bidTitle.setBaseFont(bidAskNameFont);
        askTitle.setBaseFont(bidAskNameFont);
        bidPrice.setBaseFont(bidAskValueBigFont);
        askPrice.setBaseFont(bidAskValueBigFont);

        Font tranQueueFont = ResManager.getFont("MedSingleQuoteScreen.TranQueueFont");
        Font blockTradeSignFont = ResManager.getFont("MedSingleQuoteScreen.BlockTradeSignFont");
        tranQueue.setFonts(tranQueueFont, blockTradeSignFont);

        titleLabel.setBaseFont(ResManager.getFont("MedSingleQuoteScreen.AShareCodeFont"));

        Font nameFont = ResManager.getFont("MedSingleQuoteScreen.FieldNameFont");
        // Font valueFont = ResManager.getFont("MedSingleQuoteScreen.FieldValueFont");
        Font valueFont = ResManager.getFont("MedSingleQuoteScreen.FieldValueAShareFont");

        /* set font for name-label */
        lastPriceName.setBaseFont(nameFont);
        chgName.setBaseFont(nameFont);
        percentChgName.setBaseFont(nameFont);
        openName.setBaseFont(nameFont);
        highName.setBaseFont(nameFont);
        lowName.setBaseFont(nameFont);
        closeName.setBaseFont(nameFont);
        sharesName.setBaseFont(nameFont);
        turnoverName.setBaseFont(nameFont);
        PE_Name.setBaseFont(nameFont);
        percentYieldName.setBaseFont(nameFont);
        percentPremiumName.setBaseFont(nameFont);
        perPrem5DayName.setBaseFont(nameFont);
        upLimitName.setBaseFont(nameFont);
        downLimitName.setBaseFont(nameFont);
        avg_5_name.setBaseFont(nameFont);
        avg_10_name.setBaseFont(nameFont);
        avg_20_name.setBaseFont(nameFont);

        /* set font for value-label */
        lastPriceValue.setBaseFont(valueFont);
        chgValue.setBaseFont(valueFont);
        percentChgValue.setBaseFont(valueFont);
        openValue.setBaseFont(valueFont);
        highValue.setBaseFont(valueFont);
        lowValue.setBaseFont(valueFont);
        closeValue.setBaseFont(valueFont);
        sharesValue.setBaseFont(valueFont);
        turnoverValue.setBaseFont(valueFont);
        PE_Value.setBaseFont(valueFont);
        percentYieldValue.setBaseFont(valueFont);
        percentPremiumValue.setBaseFont(valueFont);
        perPrem5DayValue.setBaseFont(valueFont);
        upLimitValue.setBaseFont(valueFont);
        downLimitValue.setBaseFont(valueFont);
        avg_5_Value.setBaseFont(valueFont);
        avg_10_Value.setBaseFont(valueFont);
        avg_20_Value.setBaseFont(valueFont);
    }

    public void setText() {
        bidTitle.setText(ResManager.getText("SingleQuoteScreen.bidTitle"));
        askTitle.setText(ResManager.getText("SingleQuoteScreen.askTitle"));

        tranQueue.setText();
        titleLabel.setText(Util.getAShareTypeStr("A." + AShareCode) + " " + AShareCode);

        lastPriceName.setText(ResManager.getText("SingleQuoteScreen.lastPriceName"));
        chgName.setText(ResManager.getText("SingleQuoteScreen.chgName"));
        percentChgName.setText(ResManager.getText("SingleQuoteScreen.percentChgName"));
        openName.setText(ResManager.getText("SingleQuoteScreen.openName"));
        highName.setText(ResManager.getText("SingleQuoteScreen.highName"));
        lowName.setText(ResManager.getText("SingleQuoteScreen.lowName"));
        closeName.setText(ResManager.getText("SingleQuoteScreen.closeName"));
        sharesName.setText(ResManager.getText("SingleQuoteScreen.sharesName"));
        turnoverName.setText(ResManager.getText("SingleQuoteScreen.turnoverName"));
        PE_Name.setText(ResManager.getText("SingleQuoteScreen.PE_Name"));
        percentYieldName.setText(ResManager.getText("SingleQuoteScreen.percentYieldName"));
        // percentPremiumName.setText(ResManager.getText("SingleQuoteScreen.percentPremiumName_AH"));
        percentPremiumName.setText(ResManager.getText("MedSingleQuoteScreen.percentPremiumName_AH"));
        // perPrem5DayName.setText(ResManager.getText("SingleQuoteScreen.perPrem5DayName"));
        perPrem5DayName.setText(ResManager.getText("MedSingleQuoteScreen.perPrem5DayName"));
        upLimitName.setText(ResManager.getText("SingleQuoteScreen.upLimitName"));
        downLimitName.setText(ResManager.getText("SingleQuoteScreen.downLimitName"));
        avg_5_name.setText(ResManager.getText("SingleQuoteScreen.avg_5_name"));
        avg_10_name.setText(ResManager.getText("SingleQuoteScreen.avg_10_name"));
        avg_20_name.setText(ResManager.getText("SingleQuoteScreen.avg_20_name"));
    }
}
