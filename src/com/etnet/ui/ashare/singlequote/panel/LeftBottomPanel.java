package com.etnet.ui.ashare.singlequote.panel;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.HashMap;

import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.StaticConst;
import com.etnet.storage.struct.fieldstruct.OrderRatioStruct;
import com.etnet.storage.struct.fieldstruct.TurnOverRateStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.LimitUpLimitDownEntity;
import com.etnet.ui.ashare.singlequote.screen.ShHkQuoteScreen;
import com.etnet.ui.chartquote.ChartQuoteScreen;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLabel4FontFactor;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.singlequote.ExNominalLabel;

public class LeftBottomPanel extends IQPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private IQLabel4FontFactor peRatioName;
    private IQLabel4FontFactor admissionFeeName;
    private IQLabel4FontFactor limitUpDownName;
    private IQLabel4FontFactor volumeRatioName;
    private IQLabel4FontFactor orderRatioName;
    private IQLabel4FontFactor turnoverRateName;
    private IQLabel4FontFactor mth1ChgName;
    private IQLabel4FontFactor mth3ChgName;
    private IQLabel4FontFactor freeFloatMktCapName;
    private IQLabel4FontFactor year1ChgName;
    private IQLabel4FontFactor mouth1HLName;
    private IQLabel4FontFactor week52HLName;

    private IQLabel4FontFactor peRatioValue;
    private IQLabel4FontFactor admissionValue;
    private IQLabel4FontFactor volumeRatioValue;
    private IQLabel4FontFactor orderRatioValue;
    private IQLabel4FontFactor turnoverRateValue;
    private IQLabel4FontFactor mth1ChgValue;
    private IQLabel4FontFactor mth3ChgValue;
    private IQLabel4FontFactor freeFloatMktCapValue;
    private IQLabel4FontFactor year1ChgValue;
    private IQLabel4FontFactor mouth1HLValue;
    private IQLabel4FontFactor week52HLValue;
    private JComponent nameLabelPanel;
    private JComponent valueLabelPanel;
    protected String high_52W;
    protected String low_52W;
    private JPanel splitLine;
    protected Double nominal;
    private ExNominalLabel lotSizeValue;
    protected Long lotSize;
    private Color unchangeColor;
    private ImageIcon infoIcon = ResManager.getIcon(StaticConst.ICON_INFO);
    private IQLabel4FontFactor limitUpDownValue;
    private IQLabel labelLine;
    private boolean isMultQuote;
    private LimitUpLimitDownEntity limitUpLimitDownEntity;
    private IQLabel4FontFactor limitUpValue;
    private IQLabel4FontFactor limitDownValue;

    public LeftBottomPanel(Screen screen) {
        super.screen = screen;
        createGUI();
        this.mappingFieldToComponent();
    }

    private void createGUI() {
        createNamesLabel();
        createValuesLabel();
        combineLimitUpDownLabel();

        int totalRows = 12;
        if ((screen instanceof ChartQuoteScreen)) {
            totalRows = 7;
        }
        double[] rowSize = new double[totalRows];
        for (int i = 0; i < rowSize.length; i++) {
            rowSize[i] = TableLayout.FILL;
            continue;
        }
        double[][] size = { { 5, TableLayout.FILL }, rowSize };
        TableLayout tableLayout = new TableLayout(size);
        nameLabelPanel = new JPanel();
        valueLabelPanel = new JPanel();
        nameLabelPanel.setLayout(tableLayout);
        valueLabelPanel.setLayout(tableLayout);

        int col = 1;
        int row = 0;
        if (!(screen instanceof ChartQuoteScreen)) {
            nameLabelPanel.add(peRatioName, col + "," + (row++));
            nameLabelPanel.add(admissionFeeName, col + "," + (row++));
            nameLabelPanel.add(limitUpDownName, col + "," + (row++));
            nameLabelPanel.add(volumeRatioName, col + "," + (row++));
            nameLabelPanel.add(orderRatioName, col + "," + (row++));
        }
        nameLabelPanel.add(turnoverRateName, col + "," + (row++));
        nameLabelPanel.add(freeFloatMktCapName, col + "," + (row++));
        nameLabelPanel.add(mth1ChgName, col + "," + (row++));
        nameLabelPanel.add(mth3ChgName, col + "," + (row++));
        nameLabelPanel.add(year1ChgName, col + "," + (row++));
        nameLabelPanel.add(mouth1HLName, col + "," + (row++));
        nameLabelPanel.add(week52HLName, col + "," + (row++));

        col = 1;
        row = 0;
        if (!(screen instanceof ChartQuoteScreen)) {
            valueLabelPanel.add(peRatioValue, col + "," + (row++));
            valueLabelPanel.add(admissionValue, col + "," + (row++));
            valueLabelPanel.add(limitUpDownValue, col + "," + (row++));
            valueLabelPanel.add(volumeRatioValue, col + "," + (row++));
            valueLabelPanel.add(orderRatioValue, col + "," + (row++));
        }
        valueLabelPanel.add(turnoverRateValue, col + "," + (row++));
        valueLabelPanel.add(freeFloatMktCapValue, col + "," + (row++));
        valueLabelPanel.add(mth1ChgValue, col + "," + (row++));
        valueLabelPanel.add(mth3ChgValue, col + "," + (row++));
        valueLabelPanel.add(year1ChgValue, col + "," + (row++));
        valueLabelPanel.add(mouth1HLValue, col + "," + (row++));
        valueLabelPanel.add(week52HLValue, col + "," + (row++));

        this.setLayout(new TableLayout(new double[][] { { 0.45, TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(nameLabelPanel, "0, 0");
        this.add(valueLabelPanel, "1, 0");
    }

    private void combineLimitUpDownLabel() {
        limitUpDownValue = new IQLabel4FontFactor();
        labelLine = new IQLabel() {
            @Override
            public Dimension getPreferredSize() {
                if (this.getGraphics() != null) {
                    Font baseFont = ResManager.getFont("LargeValueFontForSQ");
                    int fontSize = (int) Math.rint(baseFont.getSize() * TableLayout.ratio);
                    Font font = new Font(baseFont.getName(), baseFont.getStyle(), fontSize);
                    int x = this.getGraphics().getFontMetrics(font).stringWidth(this.getText());
                    int y = super.getPreferredSize().height;
                    return new Dimension(x, y);
                }
                return super.getPreferredSize();
            }
        };
        limitUpValue.setOpaque(true);
        limitDownValue.setOpaque(true);
        limitUpDownValue.setLayout(new TableLayout(new double[][] {
                { TableLayout.PREFERRED, TableLayout.PREFERRED, TableLayout.FILL }, { TableLayout.FILL } }));
        limitUpDownValue.add(this.limitUpValue, "0,0");
        limitUpDownValue.add(this.labelLine, "1,0");
        limitUpDownValue.add(this.limitDownValue, "2,0");
    }

    public void changeToMultiQuoteGUI() {
        this.removeAll();
        splitLine = new JPanel();
        double[] rowSize = new double[6];
        for (int i = 0; i < rowSize.length; i++) {
            rowSize[i] = TableLayout.FILL;
            continue;
        }
        double[][] size = { { 5, 0.26, 0.24, 1, 8, 0.26, TableLayout.FILL }, rowSize };
        TableLayout tableLayout = new TableLayout(size);
        this.setLayout(tableLayout);

        int col = 1;
        int row = 0;
        this.add(peRatioName, col + "," + (row++));
        this.add(admissionFeeName, col + "," + (row++));
        this.add(limitUpDownName, col + "," + (row++));
        this.add(volumeRatioName, col + "," + (row++));
        this.add(orderRatioName, col + "," + (row++));
        this.add(turnoverRateName, col + "," + (row++));

        col = 5;
        row = 0;
        this.add(freeFloatMktCapName, col + "," + (row++));
        this.add(mth1ChgName, col + "," + (row++));
        this.add(mth3ChgName, col + "," + (row++));
        this.add(year1ChgName, col + "," + (row++));
        this.add(mouth1HLName, col + "," + (row++));
        this.add(week52HLName, col + "," + (row++));

        col = 2;
        row = 0;
        this.add(peRatioValue, col + "," + (row++));
        this.add(admissionValue, col + "," + (row++));
        this.add(limitUpDownValue, col + "," + (row++));
        this.add(volumeRatioValue, col + "," + (row++));
        this.add(orderRatioValue, col + "," + (row++));
        this.add(turnoverRateValue, col + "," + (row++));
        this.add(mth1ChgValue, col + "," + (row++));

        col = 6;
        row = 0;
        this.add(freeFloatMktCapValue, col + "," + (row++));
        this.add(mth1ChgValue, col + "," + (row++));
        this.add(mth3ChgValue, col + "," + (row++));
        this.add(year1ChgValue, col + "," + (row++));
        this.add(mouth1HLValue, col + "," + (row++));
        this.add(week52HLValue, col + "," + (row++));

        this.add(splitLine, "3,0,3,5");
        this.revalidate();
        isMultQuote = true;
    }

    private void createValuesLabel() {
        this.limitUpLimitDownEntity = new LimitUpLimitDownEntity(this.screen) {
            private static final long serialVersionUID = 1L;

            protected void preprocessNominal(String fieldID, Object value, boolean isSnapshot) {
                if (value != null) {
                    nominal = (Double) value;
                    if (lotSize != null) {
                        Double rs = lotSize * nominal;
                        admissionValue.refresh(fieldID, rs);
                    }
                }
            }

            @Override
            protected void preprocesslimitDown(String fieldID, Object value, boolean isSnapshot) {
                labelLine.setText("/");
            }

            @Override
            protected void preprocesslimitUp(String fieldID, Object value, boolean isSnapshot) {
                labelLine.setText("/");
            }

        };
        this.limitUpLimitDownEntity.setlimitUpOrDownCombineShow(true, ResManager.getFont("LargeValueFontForSQ"));
        peRatioValue = new IQLabel4FontFactor();
        admissionValue = new IQLabel4FontFactor();
        limitUpValue = this.limitUpLimitDownEntity.getLimitUpValue();
        limitUpValue.setHorizontalAlignment(JLabel.LEFT);
        limitDownValue = this.limitUpLimitDownEntity.getLimitDownValue();
        limitDownValue.setHorizontalAlignment(JLabel.LEFT);
        volumeRatioValue = new IQLabel4FontFactor();
        orderRatioValue = new IQLabel4FontFactor() {
            private static final long serialVersionUID = 1L;

            @Override
            public void refresh(String fieldID, Object value) {
                if (value != null) {
                    super.refresh(fieldID, ((OrderRatioStruct) value).getOrderRatio());
                }
            }
        };
        turnoverRateValue = new IQLabel4FontFactor() {
            private static final long serialVersionUID = 1L;

            public void refresh(String fieldID, Object value) {
                if (value != null) {
                    super.refresh(fieldID, ((TurnOverRateStruct) value).getTurnOverRate() * 100);
                }
            }
        };
        mth1ChgValue = new IQLabel4FontFactor();
        mth3ChgValue = new IQLabel4FontFactor();
        freeFloatMktCapValue = new IQLabel4FontFactor();
        year1ChgValue = new IQLabel4FontFactor();
        lotSizeValue = new ExNominalLabel(false) {
            private static final long serialVersionUID = 1L;

            @Override
            public void refresh(String fieldID, Object value, boolean isSnapshot) {
                if (value != null) {
                    lotSize = (Long) value;
                    if (nominal != null) {
                        Double rs = lotSize * nominal;
                        admissionValue.refresh(fieldID, rs);
                    }
                }
            }
        };
        mouth1HLValue = new IQLabel4FontFactor() {
            private static final long serialVersionUID = 1L;
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
            Formatter formatter2 = FormatterFactory.getFormatter(FormatterFactory.PRICE_2_DECIMAL);
            String high_1M = "";
            String low_1M = "";

            public void refresh(String fieldID, Object value) {
                if (value == null) {
                    return;
                }
                Double result = (Double) value;
                if (fieldID.equals(ResManager.getFieldID("1mthHigh"))) {
                    if (result > 99.999) {
                        high_1M = this.formatter2.format(value);
                    } else {
                        high_1M = this.formatter.format(value);
                    }
                } else if (fieldID.equals(ResManager.getFieldID("1mthLow"))) {
                    if (result > 99.999) {
                        low_1M = this.formatter2.format(value);
                    } else {
                        low_1M = this.formatter.format(value);
                    }
                }
                this.setText(low_1M + "-" + high_1M);
            }
        };
        week52HLValue = new IQLabel4FontFactor() {
            private static final long serialVersionUID = 1L;
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
            Formatter formatter2 = FormatterFactory.getFormatter(FormatterFactory.PRICE_2_DECIMAL);

            public void refresh(String fieldID, Object value) {
                if (value == null) {
                    return;
                }
                Double result = (Double) value;
                if (fieldID.equals(ResManager.getFieldID("52WkHigh"))) {
                    if (result > 99.999) {
                        high_52W = this.formatter2.format(value);
                    } else {
                        high_52W = this.formatter.format(value);
                    }
                } else if (fieldID.equals(ResManager.getFieldID("52WkLow"))) {
                    if (result > 99.999) {
                        low_52W = this.formatter2.format(value);
                    } else {
                        low_52W = this.formatter.format(value);
                    }
                }
                this.setText(low_52W + "-" + high_52W);
            }
        };

        Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        peRatioValue.setFormatter(formatter);
        admissionValue.setFormatter(formatter);
        volumeRatioValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
        freeFloatMktCapValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        orderRatioValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);
        mth1ChgValue.setFormatter(formatter);
        mth3ChgValue.setFormatter(formatter);
        year1ChgValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_P_SIGN);
        turnoverRateValue.setFormatter(formatter);
    }

    private void createNamesLabel() {
        peRatioName = new IQLabel4FontFactor();
        admissionFeeName = new IQLabel4FontFactor();
        limitUpDownName = new IQLabel4FontFactor();

        volumeRatioName = new IQLabel4FontFactor();
        volumeRatioName.setIcon(infoIcon);
        volumeRatioName.setIconTextGap(3);
        volumeRatioName.setHorizontalTextPosition(SwingConstants.LEFT);
        volumeRatioName.addMouseListener(new HandCursorMouseListener());

        orderRatioName = new IQLabel4FontFactor();
        orderRatioName.setIcon(infoIcon);
        orderRatioName.setIconTextGap(3);
        orderRatioName.setHorizontalTextPosition(SwingConstants.LEFT);
        orderRatioName.addMouseListener(new HandCursorMouseListener());

        turnoverRateName = new IQLabel4FontFactor();
        mth1ChgName = new IQLabel4FontFactor();
        mth3ChgName = new IQLabel4FontFactor();
        freeFloatMktCapName = new IQLabel4FontFactor();
        year1ChgName = new IQLabel4FontFactor();
        mouth1HLName = new IQLabel4FontFactor();
        week52HLName = new IQLabel4FontFactor();
    }

    public void setNameLabelPanelColor(Color color) {
        this.nameLabelPanel.setBackground(color);
    }

    @Override
    public void clearData() {
        peRatioValue.setText("");
        admissionValue.setText("");
        this.limitUpLimitDownEntity.clearData();
        volumeRatioValue.setText("");
        orderRatioValue.setText("");
        turnoverRateValue.setText("");
        mth1ChgValue.setText("");
        mth3ChgValue.setText("");
        freeFloatMktCapValue.setText("");
        year1ChgValue.setText("");
        mouth1HLValue.setText("");
        week52HLValue.setText("");
        labelLine.setText("");
        this.nominal = null;
    }

    public void regFieldsToScreen(boolean bSubmit) {
        super.regFieldsToScreen(bSubmit);
        this.limitUpLimitDownEntity.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        super.unRegFieldsToScreen(bSubmit);
        this.limitUpLimitDownEntity.unRegFieldsToScreen(bSubmit);
    }

    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }
        fieldToComponentMap.clear();
        if (!(screen instanceof ChartQuoteScreen)) {
            fieldToComponentMap.put(ResManager.getFieldID("boardLot"), this.lotSizeValue);
            fieldToComponentMap.put(ResManager.getFieldID("PERatio"), peRatioValue);
            fieldToComponentMap.put(ResManager.getFieldID("volumeRatio"), this.volumeRatioValue);
        }
        fieldToComponentMap.put("OrderRatioAH", orderRatioValue);
        fieldToComponentMap.put("324S1", turnoverRateValue);
        fieldToComponentMap.put(ResManager.getFieldID("QOS_MarketCap"), freeFloatMktCapValue);
        fieldToComponentMap.put(ResManager.getFieldID("S_cCloseAt1MthsAgo"), mth1ChgValue);
        fieldToComponentMap.put(ResManager.getFieldID("S_cCloseAt3MthsAgo"), mth3ChgValue);
        fieldToComponentMap.put(ResManager.getFieldID("S_cCloseAt12MthsAgo"), year1ChgValue);
        fieldToComponentMap.put(ResManager.getFieldID("1mthHigh"), mouth1HLValue);
        fieldToComponentMap.put(ResManager.getFieldID("1mthLow"), mouth1HLValue);
        fieldToComponentMap.put(ResManager.getFieldID("52WkHigh"), week52HLValue);
        fieldToComponentMap.put(ResManager.getFieldID("52WkLow"), week52HLValue);
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("FieldNameFont");
        Font valueFont = ResManager.getFont("FieldValueFont");
        this.limitUpLimitDownEntity.setlimitUpOrDownCombineShow(true, ResManager.getFont("LargeValueFontForSQ"));

        if (screen instanceof ShHkQuoteScreen) {
            nameFont = ResManager.getFont("FieldNameFont");
            valueFont = ResManager.getFont("LargeValueFontForSQ");
        }

        peRatioName.setBaseFont(nameFont);
        admissionFeeName.setBaseFont(nameFont);
        limitUpDownName.setBaseFont(nameFont);
        volumeRatioName.setBaseFont(nameFont);
        orderRatioName.setBaseFont(nameFont);
        turnoverRateName.setBaseFont(nameFont);
        mth1ChgName.setBaseFont(nameFont);
        mth3ChgName.setBaseFont(nameFont);
        freeFloatMktCapName.setBaseFont(nameFont);
        year1ChgName.setBaseFont(nameFont);
        mouth1HLName.setBaseFont(nameFont);
        week52HLName.setBaseFont(nameFont);

        peRatioValue.setBaseFont(valueFont);
        admissionValue.setBaseFont(valueFont);
        limitUpValue.setBaseFont(valueFont);
        limitDownValue.setBaseFont(valueFont);
        volumeRatioValue.setBaseFont(valueFont);
        orderRatioValue.setBaseFont(valueFont);
        turnoverRateValue.setBaseFont(valueFont);
        mth1ChgValue.setBaseFont(valueFont);
        mth3ChgValue.setBaseFont(valueFont);
        freeFloatMktCapValue.setBaseFont(valueFont);
        year1ChgValue.setBaseFont(valueFont);
        mouth1HLValue.setBaseFont(valueFont);
        week52HLValue.setBaseFont(valueFont);
        labelLine.setBaseFont(valueFont);
    }

    public void setText() {
        peRatioName.setText(ResManager.getText("SHHongKongQuote.PE_Name"));
        admissionFeeName.setText(ResManager.getText("SHHongKongQuote.AdmissionFee_Name"));
        limitUpDownName.setText(ResManager.getText("SHHongKongQuote.LimitUpDown_Name"));
        volumeRatioName.setText(ResManager.getText("SingleQuoteScreen.volRatioName"));
        volumeRatioName.setToolTipText(ResManager.getText("SingleQuoteScreen.volRatioTooltip"));

        orderRatioName.setText(ResManager.getText("SingleQuoteScreen.orderRatioName"));
        orderRatioName.setToolTipText(ResManager.getText("SHHongKongQuote.orderRatioTooltip"));

        turnoverRateName.setText(ResManager.getText("SHHongKongQuote.turnoverRate_Name"));
        mth1ChgName.setText(ResManager.getText("SHHongKongQuote.1MthChg_Name"));
        mth3ChgName.setText(ResManager.getText("SHHongKongQuote.3MthChg_Name"));
        freeFloatMktCapName.setText(ResManager.getText("SHHongKongQuote.freeFloatMktCap_Name"));
        if (isMultQuote && ResManager.getLanguage() == ResManager.ENG) {
            freeFloatMktCapName.setText(ResManager.getText("SHHongKongQuote.MultifreeFloatMktCap_Name"));
        }
        year1ChgName.setText(ResManager.getText("SHHongKongQuote.1YrChg_Name"));
        mouth1HLName.setText(ResManager.getText("SHHongKongQuote.1MonthHL"));
        week52HLName.setText(ResManager.getText("SHHongKongQuote.52WeekHL_Name"));
    }

    public void setColor() {
        unchangeColor = ResManager.getColor("TextColor");
        Color captionBGColor = ResManager.getColor("CaptionBGColor");
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        nameLabelPanel.setBackground(captionBGColor);
        valueLabelPanel.setBackground(valueBGColor);
        labelLine.setForeground(unchangeColor);
        if (splitLine != null) {
            Color gridLineColor = ResManager.getColor("GridLineColor");
            splitLine.setBackground(gridLineColor);
        }

        Color nameValueFgColor = ResManager.getColor("ColNameColor");
        peRatioName.setForeground(nameValueFgColor);
        admissionFeeName.setForeground(nameValueFgColor);
        limitUpDownName.setForeground(nameValueFgColor);
        volumeRatioName.setForeground(nameValueFgColor);
        orderRatioName.setForeground(nameValueFgColor);
        turnoverRateName.setForeground(nameValueFgColor);
        mth1ChgName.setForeground(nameValueFgColor);
        mth3ChgName.setForeground(nameValueFgColor);
        freeFloatMktCapName.setForeground(nameValueFgColor);
        year1ChgName.setForeground(nameValueFgColor);
        mouth1HLName.setForeground(nameValueFgColor);
        week52HLName.setForeground(nameValueFgColor);

        peRatioValue.setForeground(nameValueFgColor);
        admissionValue.setForeground(nameValueFgColor);
        this.limitUpLimitDownEntity.setColor();
        volumeRatioValue.setForeground(nameValueFgColor);
        orderRatioValue.setForeground(nameValueFgColor);
        turnoverRateValue.setForeground(nameValueFgColor);
        mth1ChgValue.setForeground(nameValueFgColor);
        mth3ChgValue.setForeground(nameValueFgColor);
        freeFloatMktCapValue.setForeground(nameValueFgColor);
        year1ChgValue.setForeground(nameValueFgColor);
        mouth1HLValue.setForeground(nameValueFgColor);
        week52HLValue.setForeground(nameValueFgColor);

        setIcon();
    }

    private void setIcon() {
        infoIcon = ResManager.getIcon(StaticConst.ICON_INFO);
        this.volumeRatioName.setIcon(infoIcon);
        orderRatioName.setIcon(infoIcon);
    }
}
