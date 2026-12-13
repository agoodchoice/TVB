package com.etnet.ui.ashare.multiquote.panel;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;

import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.LimitUpLimitDownEntity;
import com.etnet.ui.comm.RefreshableObj;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQLabel4FontFactor;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;

/**
 * This panel contains analytical data panel.
 * 
 * @author IQ team
 */
public class AShareMajorDataTabPanel extends TabPanel {

    private IQLabel4FontFactor openName;
    private IQLabel4FontFactor highName;
    private IQLabel4FontFactor lowName;
    private IQLabel4FontFactor closeName;
    private IQLabel4FontFactor sharesName;
    private IQLabel4FontFactor turnoverName;
    private IQLabel4FontFactor transName;
    private IQLabel4FontFactor lotsizeName;
    private IQLabel4FontFactor boardLotName;
    private IQLabel4FontFactor currencyName;
    private IQLabel4FontFactor spreadName;
    private IQLabel4FontFactor peRatioName;
    private IQLabel4FontFactor admissionFeeName;
    private IQLabel4FontFactor limitUpName;
    private IQLabel4FontFactor limitDownName;

    private IQLabel4FontFactor openValue;
    private IQLabel4FontFactor highValue;
    private IQLabel4FontFactor lowValue;
    private IQLabel4FontFactor closeValue;
    private IQLabel4FontFactor sharesValue;
    private IQLabel4FontFactor turnoverValue;
    private IQLabel4FontFactor transValue;
    private IQLabel4FontFactor lotsizeValue;
    private IQLabel4FontFactor boardLotValue;
    private IQLabel4FontFactor currencyValue;
    private IQLabel4FontFactor spreadValue;
    private IQLabel4FontFactor peRatioValue;
    private IQLabel4FontFactor admissionValue;
    private IQLabel4FontFactor limitUpValue;
    private IQLabel4FontFactor limitDownValue;

    private Double high;
    private Double low;
    protected Long lotSize;
    private String currency = "";

    protected JPanel nameLabelPanel;
    protected JPanel valueLabelPanel;

    private Color colNameColor = null;

    private JSeparator nameSplitLine = new JSeparator(SwingConstants.HORIZONTAL);
    private JSeparator valueSplitLine = new JSeparator(SwingConstants.HORIZONTAL);
    private LimitUpLimitDownEntity limitUpLimitDownEntity;
    protected Double nominal;

    private RefreshableObj high52WeekObj;
    private RefreshableObj low52WeekObj;
    private RefreshableObj lowMonthlyObj;
    private RefreshableObj highMonthlyObj;
    private Double highMonthly;
    private Double lowMonthly;

    private Double high52Week;
    private Double low52Week;

    public AShareMajorDataTabPanel(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        createNameLabels();
        createValueLabels();

        nameLabelPanel = new JPanel();
        valueLabelPanel = new JPanel();

        double[] rowSize;
        rowSize = new double[14];
        for (int i = 0; i < rowSize.length; i++) {
            rowSize[i] = 1.0 / rowSize.length;
        }
        double[][] size = { { 5, TableLayout.FILL }, rowSize };
        TableLayout tableLayout = new TableLayout(size);
        nameLabelPanel.setLayout(tableLayout);
        valueLabelPanel.setLayout(tableLayout);

        int col = 1;
        int row = 0;
        nameLabelPanel.add(openName, col + "," + (row++));
        nameLabelPanel.add(highName, col + "," + (row++));
        nameLabelPanel.add(lowName, col + "," + (row++));
        nameLabelPanel.add(closeName, col + "," + (row++));
        nameLabelPanel.add(sharesName, col + "," + (row++));
        nameLabelPanel.add(turnoverName, col + "," + (row++));
        nameLabelPanel.add(transName, col + "," + (row++));
        nameLabelPanel.add(boardLotName, col + "," + (row++));
        nameLabelPanel.add(currencyName, col + "," + (row++));
        nameLabelPanel.add(spreadName, col + "," + (row++));
        nameLabelPanel.add(peRatioName, col + "," + (row++));
        nameLabelPanel.add(admissionFeeName, col + "," + (row++));
        nameLabelPanel.add(limitUpName, col + "," + (row++));
        nameLabelPanel.add(limitDownName, col + "," + (row++));

        col = 1;
        row = 0;
        valueLabelPanel.add(openValue, col + "," + (row++));
        valueLabelPanel.add(highValue, col + "," + (row++));
        valueLabelPanel.add(lowValue, col + "," + (row++));
        valueLabelPanel.add(closeValue, col + "," + (row++));
        valueLabelPanel.add(sharesValue, col + "," + (row++));
        valueLabelPanel.add(turnoverValue, col + "," + (row++));
        valueLabelPanel.add(transValue, col + "," + (row++));
        valueLabelPanel.add(boardLotValue, col + "," + (row++));
        valueLabelPanel.add(currencyValue, col + "," + (row++));
        valueLabelPanel.add(spreadValue, col + "," + (row++));
        valueLabelPanel.add(peRatioValue, col + "," + (row++));
        valueLabelPanel.add(admissionValue, col + "," + (row++));
        valueLabelPanel.add(limitUpValue, col + "," + (row++));
        valueLabelPanel.add(limitDownValue, col + "," + (row++));

        this.setLayout(new TableLayout(new double[][] { { 0.5, TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(nameLabelPanel, "0, 0");
        this.add(valueLabelPanel, "1, 0");

    }

    private void setHighLowTextAndColor() {
        highName.setText(ResManager.getText("SingleQuoteScreen.highName"));
        lowName.setText(ResManager.getText("SingleQuoteScreen.lowName"));
        // colNameColor = ResManager.getColor("ColNameColor");
        highName.setForeground(colNameColor);
        lowName.setForeground(colNameColor);

        highValue.setForeground(colNameColor);
        lowValue.setForeground(colNameColor);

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
        peRatioValue.setText("");
        admissionValue.setText("");
        this.limitUpLimitDownEntity.clearData();

        lotSize = 0L;
        currency = "";
        high = null;
        low = null;

        highValue.setForeground(colNameColor);
        lowValue.setForeground(colNameColor);
    }

    private void createNameLabels() {
        openName = new IQLabel4FontFactor();
        highName = new IQLabel4FontFactor();
        lowName = new IQLabel4FontFactor();
        closeName = new IQLabel4FontFactor();
        sharesName = new IQLabel4FontFactor();
        turnoverName = new IQLabel4FontFactor();
        transName = new IQLabel4FontFactor();
        lotsizeName = new IQLabel4FontFactor();
        boardLotName = new IQLabel4FontFactor();
        currencyName = new IQLabel4FontFactor();
        spreadName = new IQLabel4FontFactor();
        peRatioName = new IQLabel4FontFactor();
        admissionFeeName = new IQLabel4FontFactor();
        limitUpName = new IQLabel4FontFactor();
        limitDownName = new IQLabel4FontFactor();
    }

    private void createValueLabels() {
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
        };
        openValue = new IQLabel4FontFactor("");
        highValue = new IQLabel4FontFactor("") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                high = (value != null) ? ((Double) value) : null;
                AShareMajorDataTabPanel.this.setHighLowTextAndColor();
            }
        };
        lowValue = new IQLabel4FontFactor("") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                low = (value != null) ? ((Double) value) : null;
                AShareMajorDataTabPanel.this.setHighLowTextAndColor();
            }
        };

        high52WeekObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                high52Week = (value != null) ? ((Double) value) : null;
                AShareMajorDataTabPanel.this.setHighLowTextAndColor();
            }
        };
        low52WeekObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                low52Week = (value != null) ? ((Double) value) : null;
                AShareMajorDataTabPanel.this.setHighLowTextAndColor();
            }
        };

        lowMonthlyObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                lowMonthly = (value != null) ? ((Double) value) : null;
                // judge52WeekHighLow();
                AShareMajorDataTabPanel.this.setHighLowTextAndColor();
            }
        };

        highMonthlyObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                highMonthly = (value != null) ? ((Double) value) : null;
                // judge52WeekHighLow();
                AShareMajorDataTabPanel.this.setHighLowTextAndColor();
            }
        };

        closeValue = new IQLabel4FontFactor("");
        sharesValue = new IQLabel4FontFactor("");
        turnoverValue = new IQLabel4FontFactor("");
        transValue = new IQLabel4FontFactor("");
        lotsizeValue = new IQLabel4FontFactor("");
        boardLotValue = new IQLabel4FontFactor() {
            public void refresh(String fieldID, Object value) {
                lotSize = Long.valueOf(this.formatter.format(value));
                if (nominal != null) {
                    Double rs = lotSize * nominal;
                    admissionValue.refresh(fieldID, rs);
                }
                super.refresh(fieldID, value);
            }
        };

        currencyValue = new IQLabel4FontFactor("") {
            @Override
            public void refresh(String fieldID, Object value) {
                if (value != null) {
                    try {
                        // currency = this.formatter.format(value).substring(0, 3);
                        String valueStr = this.formatter.format(value);
                        if (valueStr.length() > 5) {
                            currency = valueStr;
                        } else if (valueStr.length() >= 3) {
                            currency = valueStr.substring(0, 3);
                        }
                    } catch (Exception e) {
                        currency = value.toString();
                    }
                }
                this.setText(currency);
            }
        };

        spreadValue = new IQLabel4FontFactor("") {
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

        peRatioValue = new IQLabel4FontFactor();
        admissionValue = new IQLabel4FontFactor();
        limitUpValue = this.limitUpLimitDownEntity.getLimitUpValue();
        limitUpValue.setOpaque(true);
        limitDownValue = this.limitUpLimitDownEntity.getLimitDownValue();
        limitDownValue.setOpaque(true);

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL_NONCOMMA);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        openValue.setFormatter(formatter);
        highValue.setFormatter(formatter);
        lowValue.setFormatter(formatter);
        closeValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
        sharesValue.setFormatter(formatter);
        turnoverValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        transValue.setFormatter(formatter);
        lotsizeValue.setFormatter(formatter);
        currencyValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        peRatioValue.setFormatter(formatter);
        admissionValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        boardLotValue.setFormatter(formatter);

        openValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        highValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        lowValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        closeValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        sharesValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        turnoverValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        transValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        lotsizeValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        currencyValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        spreadValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        peRatioValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        admissionValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        limitUpValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        limitDownValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldVector.clear();
        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("open"), openValue);
        fieldToComponentMap.put(ResManager.getFieldID("high"), highValue);
        fieldToComponentMap.put(ResManager.getFieldID("low"), lowValue);
        fieldToComponentMap.put(ResManager.getFieldID("close"), closeValue);
        fieldToComponentMap.put(ResManager.getFieldID("volume"), sharesValue);
        fieldToComponentMap.put(ResManager.getFieldID("turnover"), turnoverValue);
        fieldToComponentMap.put(ResManager.getFieldID("noOfTransaction"), transValue);
        fieldToComponentMap.put(ResManager.getFieldID("boardLot"), boardLotValue);
        fieldToComponentMap.put(ResManager.getFieldID("currency"), currencyValue);
        fieldToComponentMap.put(ResManager.getFieldID("spread"), spreadValue);
        fieldToComponentMap.put(ResManager.getFieldID("PERatio"), peRatioValue);

        // add monthly high /low FID here in V7.7.
        fieldToComponentMap.put(ResManager.getFieldID("S_1mthHigh"), this.highMonthlyObj);
        fieldToComponentMap.put(ResManager.getFieldID("S_1mthLow"), this.lowMonthlyObj);
        fieldToComponentMap.put(ResManager.getFieldID("52WkHigh"), high52WeekObj);
        fieldToComponentMap.put(ResManager.getFieldID("52WkLow"), low52WeekObj);

        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        this.limitUpLimitDownEntity.setColor();
        colNameColor = ResManager.getColor("ColNameColor");
        Color gridLineColor = ResManager.getColor("GridLineColor");

        Color nameBGColor = ResManager.getColor("ChartQuoteScreen.CaptionBGColor");
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        nameLabelPanel.setBackground(nameBGColor);
        valueLabelPanel.setBackground(valueBGColor);

        openName.setForeground(colNameColor);
        highName.setForeground(colNameColor);
        lowName.setForeground(colNameColor);
        closeName.setForeground(colNameColor);
        sharesName.setForeground(colNameColor);
        turnoverName.setForeground(colNameColor);
        transName.setForeground(colNameColor);
        lotsizeName.setForeground(colNameColor);
        boardLotName.setForeground(colNameColor);
        currencyName.setForeground(colNameColor);
        spreadName.setForeground(colNameColor);
        peRatioName.setForeground(colNameColor);
        admissionFeeName.setForeground(colNameColor);
        limitUpName.setForeground(colNameColor);
        limitDownName.setForeground(colNameColor);

        // nominalValue.setForeground(colNameColor);
        openValue.setForeground(colNameColor);
        highValue.setForeground(colNameColor);
        lowValue.setForeground(colNameColor);
        closeValue.setForeground(colNameColor);
        sharesValue.setForeground(colNameColor);
        turnoverValue.setForeground(colNameColor);
        transValue.setForeground(colNameColor);
        lotsizeValue.setForeground(colNameColor);
        boardLotValue.setForeground(colNameColor);
        currencyValue.setForeground(colNameColor);
        spreadValue.setForeground(colNameColor);
        nameSplitLine.setForeground(gridLineColor);
        valueSplitLine.setForeground(gridLineColor);
        peRatioValue.setForeground(colNameColor);
        admissionValue.setForeground(colNameColor);
        limitUpValue.setForeground(colNameColor);
        limitDownValue.setForeground(colNameColor);
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("FieldNameFont");
        Font valueFont = ResManager.getFont("FieldValueFont");

        /* set font for name-label */
        openName.setBaseFont(nameFont);
        highName.setBaseFont(nameFont);
        lowName.setBaseFont(nameFont);
        closeName.setBaseFont(nameFont);
        sharesName.setBaseFont(nameFont);
        turnoverName.setBaseFont(nameFont);
        transName.setBaseFont(nameFont);
        lotsizeName.setBaseFont(nameFont);
        boardLotName.setBaseFont(nameFont);
        currencyName.setBaseFont(nameFont);
        spreadName.setBaseFont(nameFont);
        peRatioName.setBaseFont(nameFont);
        admissionFeeName.setBaseFont(nameFont);
        limitUpName.setBaseFont(nameFont);
        limitDownName.setBaseFont(nameFont);

        /* set font for value-label */
        openValue.setBaseFont(valueFont);
        highValue.setBaseFont(valueFont);
        lowValue.setBaseFont(valueFont);
        closeValue.setBaseFont(valueFont);
        sharesValue.setBaseFont(valueFont);
        turnoverValue.setBaseFont(valueFont);
        transValue.setBaseFont(valueFont);
        lotsizeValue.setBaseFont(valueFont);
        boardLotValue.setBaseFont(valueFont);
        currencyValue.setBaseFont(valueFont);
        spreadValue.setBaseFont(valueFont);
        peRatioValue.setBaseFont(valueFont);
        admissionValue.setBaseFont(valueFont);
        limitUpValue.setBaseFont(valueFont);
        limitDownValue.setBaseFont(valueFont);
    }

    public void setText() {
        openName.setText(ResManager.getText("SingleQuoteScreen.openName"));
        highName.setText(ResManager.getText("SingleQuoteScreen.highName"));
        lowName.setText(ResManager.getText("SingleQuoteScreen.lowName"));
        closeName.setText(ResManager.getText("SingleQuoteScreen.closeName"));
        sharesName.setText(ResManager.getText("SingleQuoteScreen.sharesName"));
        turnoverName.setText(ResManager.getText("SingleQuoteScreen.turnoverName"));
        transName.setText(ResManager.getText("SingleQuoteScreen.transName"));
        lotsizeName.setText(ResManager.getText("SingleQuoteScreen.lotsizeName"));
        boardLotName.setText(ResManager.getText("SHHongKongQuote.BoardLot"));
        currencyName.setText(ResManager.getText("SHHongKongQuote.Currency"));
        spreadName.setText(ResManager.getText("SingleQuoteScreen.spreadName"));
        peRatioName.setText(ResManager.getText("SHHongKongQuote.PE_Name"));
        admissionFeeName.setText(ResManager.getText("SHHongKongQuote.AdmissionFee_Name"));
        limitUpName.setText(ResManager.getText("SHHongKongQuote.LimitUp_Name"));
        limitDownName.setText(ResManager.getText("SHHongKongQuote.LimitDown_Name"));
    }

    public void regFieldsToScreen(boolean bSubmit) {
        screen.regFields(screen.getCode(), fieldVector, this, bSubmit);
        this.limitUpLimitDownEntity.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        screen.unRegFields(screen.getCode(), fieldVector, this, bSubmit);
        this.limitUpLimitDownEntity.unRegFieldsToScreen(bSubmit);
    }

}
