package com.etnet.ui.chartquote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.HashMap;

import javax.swing.ImageIcon;
import javax.swing.JPanel;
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
import com.etnet.ui.util.GeneralUtilities;

public class MajorDataPanel_Stock extends IQPanel {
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
    private IQLabel PE_Name;
    private IQLabel percentYieldName;
    private IQLabel EPE_Name;
    private IQLabel estPercentYieldName;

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

    private RefreshableObj lowMonthlyObj;
    private RefreshableObj highMonthlyObj;
    private Double highMonthly;
    private Double lowMonthly;

    private JPanel nameLabelPanel;
    private JPanel valueLabelPanel;
    private Color textColor;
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

    public MajorDataPanel_Stock(Screen screen) {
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

        PE_Value.setText("");
        percentYieldValue.setText("");
        EPE_Value.setText("");
        estPercentYieldValue.setText("");

        high52Week = null;
        low52Week = null;
        high = null;
        low = null;
        this.highMonthly = null;
        this.lowMonthly = null;

        this.setHighLowTextAndColor();
    }

    private void createGUI() {
        createNameLabels();
        createValueLabels();

        nameLabelPanel = new JPanel();
        valueLabelPanel = new JPanel();

        double[] rowSize = new double[14];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == 0) {
                rowSize[i] = TableLayout.FILL;
                continue;
            } else {
                rowSize[i] = 1.0 / rowSize.length;
            }
        }
        double[][] size = { { 5, TableLayout.FILL }, rowSize };
        TableLayout tableLayout = new TableLayout(size);
        nameLabelPanel.setLayout(tableLayout);
        valueLabelPanel.setLayout(tableLayout);

        int col = 1;
        int row = 0;
        String dot = ", ";
        nameLabelPanel.add(openName, col + dot + (row++));
        nameLabelPanel.add(highName, col + dot + (row++));
        nameLabelPanel.add(lowName, col + dot + (row++));
        nameLabelPanel.add(closeName, col + dot + (row++));
        nameLabelPanel.add(sharesName, col + dot + (row++));
        nameLabelPanel.add(turnoverName, col + dot + (row++));
        nameLabelPanel.add(transName, col + dot + (row++));
        nameLabelPanel.add(lotsizeName, col + dot + (row++));
        nameLabelPanel.add(currencyName, col + dot + (row++));
        nameLabelPanel.add(spreadName, col + dot + (row++));

        nameLabelPanel.add(PE_Name, col + dot + (row++));
        nameLabelPanel.add(percentYieldName, col + dot + (row++));
        nameLabelPanel.add(EPE_Name, col + dot + (row++));
        nameLabelPanel.add(estPercentYieldName, col + dot + (row++));

        col = 1;
        row = 0;
        valueLabelPanel.add(openValue, col + dot + (row++));
        valueLabelPanel.add(highValue, col + dot + (row++));
        valueLabelPanel.add(lowValue, col + dot + (row++));
        valueLabelPanel.add(closeValue, col + dot + (row++));
        valueLabelPanel.add(sharesValue, col + dot + (row++));
        valueLabelPanel.add(turnoverValue, col + dot + (row++));
        valueLabelPanel.add(transValue, col + dot + (row++));
        valueLabelPanel.add(lotsizeValue, col + dot + (row++));
        valueLabelPanel.add(currencyValue, col + dot + (row++));
        valueLabelPanel.add(spreadValue, col + dot + (row++));

        valueLabelPanel.add(PE_Value, col + dot + (row++));
        valueLabelPanel.add(percentYieldValue, col + dot + (row++));
        valueLabelPanel.add(EPE_Value, col + dot + (row++));
        valueLabelPanel.add(estPercentYieldValue, col + dot + (row++));

        this.setLayout(new TableLayout(new double[][] { { 0.52, TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(nameLabelPanel, "0, 0");
        this.add(valueLabelPanel, "1, 0");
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

        PE_Name = new IQLabel();
        percentYieldName = new IQLabel();

        EPE_Name = new IQLabel(moreIcon);
        EPE_Name.setHorizontalAlignment(SwingConstants.LEFT);
        EPE_Name.setHorizontalTextPosition(SwingConstants.LEFT);
        estPercentYieldName = new IQLabel(moreIcon);
        estPercentYieldName.setHorizontalAlignment(SwingConstants.LEFT);
        estPercentYieldName.setHorizontalTextPosition(SwingConstants.LEFT);

        EPE_Name.addMouseListener(linkListener);
        estPercentYieldName.addMouseListener(linkListener);
    }

    private void createValueLabels() {
        openValue = new IQLabel("");
        highValue = new IQLabel("") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                high = (value != null) ? ((Double) value) : null;
                MajorDataPanel_Stock.this.setHighLowTextAndColor();
            }
        };
        lowValue = new IQLabel("") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                low = (value != null) ? ((Double) value) : null;
                MajorDataPanel_Stock.this.setHighLowTextAndColor();
            }
        };
        high52WeekObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                high52Week = (value != null) ? ((Double) value) : null;
                MajorDataPanel_Stock.this.setHighLowTextAndColor();
            }
        };
        low52WeekObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                low52Week = (value != null) ? ((Double) value) : null;
                MajorDataPanel_Stock.this.setHighLowTextAndColor();
            }
        };

        lowMonthlyObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                lowMonthly = (value != null) ? ((Double) value) : null;
                // judge52WeekHighLow();
                MajorDataPanel_Stock.this.setHighLowTextAndColor();
            }
        };

        highMonthlyObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                highMonthly = (value != null) ? ((Double) value) : null;
                // judge52WeekHighLow();
                MajorDataPanel_Stock.this.setHighLowTextAndColor();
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

        PE_Value = new IQLabel();
        EPE_Value = new IQLabel();
        percentYieldValue = new IQLabel();
        estPercentYieldValue = new IQLabel();

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        openValue.setFormatter(formatter);
        highValue.setFormatter(formatter);
        lowValue.setFormatter(formatter);
        closeValue.setFormatter(formatter);

        PE_Value.setFormatter(formatter);
        EPE_Value.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_P_SIGN);
        percentYieldValue.setFormatter(formatter);
        estPercentYieldValue.setFormatter(formatter);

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

        fieldToComponentMap.put(ResManager.getFieldID("PERatio"), PE_Value);
        fieldToComponentMap.put(ResManager.getFieldID("perYield"), percentYieldValue);
        fieldToComponentMap.put(ResManager.getFieldID("EPE"), EPE_Value);
        fieldToComponentMap.put(ResManager.getFieldID("perEYield"), estPercentYieldValue);

        // add monthly high /low FID here in V7.7.
        fieldToComponentMap.put(ResManager.getFieldID("S_1mthHigh"), this.highMonthlyObj);
        fieldToComponentMap.put(ResManager.getFieldID("S_1mthLow"), this.lowMonthlyObj);

        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color captionBGColor = ResManager.getColor("ChartQuoteScreen.CaptionBGColor");
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        textColor = ResManager.getColor("TextColor");
        Color textLinkColor = ResManager.getColor("TextLinkColor");

        nameLabelPanel.setBackground(captionBGColor);
        valueLabelPanel.setBackground(valueBGColor);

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

        PE_Name.setForeground(textColor);
        percentYieldName.setForeground(textColor);
        EPE_Name.setForeground(textLinkColor);
        estPercentYieldName.setForeground(textLinkColor);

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

        PE_Value.setForeground(textColor);
        EPE_Value.setForeground(textColor);
        percentYieldValue.setForeground(textColor);
        estPercentYieldValue.setForeground(textColor);
        this.setHighLowTextAndColor();
        this.setIcon();
    }

    private void setIcon() {
        moreIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_01);
        EPE_Name.setIcon(moreIcon);
        estPercentYieldName.setIcon(moreIcon);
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

        PE_Name.setBaseFont(nameFont);
        percentYieldName.setBaseFont(nameFont);
        EPE_Name.setBaseFont(nameFont);
        estPercentYieldName.setBaseFont(nameFont);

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

        PE_Value.setBaseFont(valueFont);
        EPE_Value.setBaseFont(valueFont);
        percentYieldValue.setBaseFont(valueFont);
        estPercentYieldValue.setBaseFont(valueFont);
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

        PE_Name.setText(ResManager.getText("SingleQuoteScreen.PE_Name"));
        percentYieldName.setText(ResManager.getText("SingleQuoteScreen.percentYieldName"));
        EPE_Name.setText(ResManager.getText("SingleQuoteScreen.EPE_Name"));
        estPercentYieldName.setText(ResManager.getText("SingleQuoteScreen.estPercentYieldName"));

        this.setHighLowTextAndColor();
    }
}
