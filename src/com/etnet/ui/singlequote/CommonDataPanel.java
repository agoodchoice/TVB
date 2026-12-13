package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;

import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.RefreshableObj;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel4FontFactor;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.util.GeneralUtilities;

/**
 * This panel display common info for Stock,Warrant,CBBC.
 * 
 * @author IQ team
 */
public class CommonDataPanel extends IQPanel {
    /* name-labels */
    private IQLabel4FontFactor nominalName;
    private IQLabel4FontFactor chgName;
    private IQLabel4FontFactor percentChgName;
    private IQLabel4FontFactor openName;
    private IQLabel4FontFactor highName;
    private IQLabel4FontFactor lowName;
    private IQLabel4FontFactor closeName;
    private IQLabel4FontFactor sharesName;
    private IQLabel4FontFactor turnoverName;
    private IQLabel4FontFactor transName;
    private IQLabel4FontFactor currencyName;
    private IQLabel4FontFactor spreadName;
    private IQLabel4FontFactor IEP_IEV_Name;

    /* value-labels */
    protected ExNominalLabel nominalValue;
    private IQLabel4FontFactor chgValue;
    private IQLabel4FontFactor percentChgValue;
    private IQLabel4FontFactor openValue;
    private IQLabel4FontFactor highValue;
    private IQLabel4FontFactor lowValue;
    private IQLabel4FontFactor closeValue;
    private IQLabel4FontFactor sharesValue;
    private IQLabel4FontFactor turnoverValue;
    private IQLabel4FontFactor transValue;
    private IQLabel4FontFactor currencyValue;
    private IQLabel4FontFactor spreadValue;
    private IQLabel4FontFactor IEP_IEV_Value;

    private RefreshableObj high52WeekObj;
    private RefreshableObj low52WeekObj;
    private RefreshableObj highMonthlyObj;
    private RefreshableObj lowMonthlyObj;
    private Double high52Week;
    private Double low52Week;
    private Double highMonthly;
    private Double lowMonthly;
    private Double high;
    private Double low;

    private String lotSize = "";
    private String currency = "";
    private String IEP = "";
    private String IEV = "";

    protected JPanel nameLabelPanel;
    protected JPanel valueLabelPanel;

    private Color colNameColor = null;
    private Color normalBgColor = null;
    private Color unHighlightFgColor = null;

    private JSeparator nameSplitLine = new JSeparator(SwingConstants.HORIZONTAL);
    private JSeparator valueSplitLine = new JSeparator(SwingConstants.HORIZONTAL);

    protected boolean isShHk = false;
    private RefreshableObj CDayCloseRefreshObj;
    protected boolean isDayCloseFieldReturn;

    public CommonDataPanel(Screen screen) {
        this(screen, false);
    }

    public CommonDataPanel(Screen screen, boolean isShhk) {
        this.screen = screen;
        this.isShHk = isShhk;
        this.createGUI();
        this.mappingFieldToComponent();
        // this.test();
    }

    // private void test()
    // {
    // new Thread(new Runnable()
    // {
    // public void run()
    // {
    // Random rand = new Random();
    // Double value = null;
    // while (true)
    // {
    // nominalValue.refresh("34", rand.nextDouble());
    // try
    // {
    // Thread.sleep(2000);
    // }
    // catch (InterruptedException e)
    // {
    // e.printStackTrace();
    // }
    // }
    // }
    // }).start();
    // }

    @Override
    public void clearData() {
        // nominalValue.setText("");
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
        currencyValue.setText("");
        spreadValue.setText("");
        IEP_IEV_Value.setText("/0");

        lotSize = "";
        currency = "";
        IEP = "";
        IEV = "";

        high52Week = null;
        low52Week = null;
        high = null;
        low = null;
        this.highMonthly = null;
        this.lowMonthly = null;

        // highValue.setForeground(colNameColor);
        // lowValue.setForeground(colNameColor);
        this.setHighLowTextAndColor();
        isDayCloseFieldReturn = false;
        //this.nominalName.setText(ResManager.getText("SingleQuoteScreen.nominalName"));
    }

    protected void createGUI() {
        createNameLabels();
        createValueLabels();
        setFormatForValueLabel();
        setAlignForValueLabel();

        nameLabelPanel = new JPanel();
        valueLabelPanel = new JPanel();

        if (!this.isSingleQuote()) {
            double[] rowSize;
            rowSize = new double[13];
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
            nameLabelPanel.add(nominalName, col + "," + (row++));
            nameLabelPanel.add(chgName, col + "," + (row++));
            nameLabelPanel.add(percentChgName, col + "," + (row++));
            nameLabelPanel.add(openName, col + "," + (row++));
            nameLabelPanel.add(highName, col + "," + (row++));
            nameLabelPanel.add(lowName, col + "," + (row++));
            nameLabelPanel.add(closeName, col + "," + (row++));
            nameLabelPanel.add(sharesName, col + "," + (row++));
            nameLabelPanel.add(turnoverName, col + "," + (row++));
            nameLabelPanel.add(transName, col + "," + (row++));
            nameLabelPanel.add(currencyName, col + "," + (row++));
            nameLabelPanel.add(spreadName, col + "," + (row++));
            nameLabelPanel.add(IEP_IEV_Name, col + "," + (row++));

            col = 1;
            row = 0;
            valueLabelPanel.add(nominalValue, col + "," + (row++));
            valueLabelPanel.add(chgValue, col + "," + (row++));
            valueLabelPanel.add(percentChgValue, col + "," + (row++));
            valueLabelPanel.add(openValue, col + "," + (row++));
            valueLabelPanel.add(highValue, col + "," + (row++));
            valueLabelPanel.add(lowValue, col + "," + (row++));
            valueLabelPanel.add(closeValue, col + "," + (row++));
            valueLabelPanel.add(sharesValue, col + "," + (row++));
            valueLabelPanel.add(turnoverValue, col + "," + (row++));
            valueLabelPanel.add(transValue, col + "," + (row++));
            valueLabelPanel.add(currencyValue, col + "," + (row++));
            valueLabelPanel.add(spreadValue, col + "," + (row++));
            valueLabelPanel.add(IEP_IEV_Value, col + "," + (row++));

        } else {
            double[] rowSize;
            double wholePanelHeight = 285D;
            rowSize = new double[16];
            for (int i = 0; i < rowSize.length; i++) {
                if (i == 0) {
                    rowSize[i] = 1;
                } else if (i == 1) {
                    rowSize[i] = TableLayout.FILL;
                    continue;
                } else if ((i == 2) || (i == 3)) {
                    rowSize[i] = 21.82D / wholePanelHeight;
                } else if (i == 4) {
                    rowSize[i] = 2D / wholePanelHeight;
                } else if (i == 5) {
                    rowSize[i] = 1;
                } else {
                    rowSize[i] = 21.62D / wholePanelHeight;
                }
            }
            double[][] size = { { 5, TableLayout.FILL }, rowSize };
            TableLayout tableLayout = new TableLayout(size);
            nameLabelPanel.setLayout(tableLayout);
            valueLabelPanel.setLayout(tableLayout);

            int col = 1;
            int row = 0;
            if (this.isSingleQuote()) {
                row++;
            }
            nameLabelPanel.add(nominalName, col + "," + (row++));
            nameLabelPanel.add(chgName, col + "," + (row++));
            nameLabelPanel.add(percentChgName, col + "," + (row++));
            row++;
            nameLabelPanel.add(nameSplitLine, "0,5,1,5");
            row++;
            nameLabelPanel.add(openName, col + "," + (row++));
            nameLabelPanel.add(highName, col + "," + (row++));
            nameLabelPanel.add(lowName, col + "," + (row++));
            nameLabelPanel.add(closeName, col + "," + (row++));
            nameLabelPanel.add(sharesName, col + "," + (row++));
            nameLabelPanel.add(turnoverName, col + "," + (row++));
            nameLabelPanel.add(transName, col + "," + (row++));
            nameLabelPanel.add(currencyName, col + "," + (row++));
            nameLabelPanel.add(spreadName, col + "," + (row++));
            nameLabelPanel.add(IEP_IEV_Name, col + "," + (row++));

            col = 1;
            row = 0;
            row++;
            valueLabelPanel.add(nominalValue, col + "," + (row++));
            valueLabelPanel.add(chgValue, col + "," + (row++));
            valueLabelPanel.add(percentChgValue, col + "," + (row++));
            row++;
            valueLabelPanel.add(valueSplitLine, "0,5,1,5");
            row++;
            valueLabelPanel.add(openValue, col + "," + (row++));
            valueLabelPanel.add(highValue, col + "," + (row++));
            valueLabelPanel.add(lowValue, col + "," + (row++));
            valueLabelPanel.add(closeValue, col + "," + (row++));
            valueLabelPanel.add(sharesValue, col + "," + (row++));
            valueLabelPanel.add(turnoverValue, col + "," + (row++));
            valueLabelPanel.add(transValue, col + "," + (row++));

            valueLabelPanel.add(currencyValue, col + "," + (row++));
            valueLabelPanel.add(spreadValue, col + "," + (row++));
            valueLabelPanel.add(IEP_IEV_Value, col + "," + (row++));
        }
        this.setLayout(new TableLayout(new double[][] { { 0.5, TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(nameLabelPanel, "0, 0");
        this.add(valueLabelPanel, "1, 0");

        CDayCloseRefreshObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                String[] flag;
                if (!isShHk && value != null && (flag = value.toString().split("\\|")).length == 2) {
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

    protected void changeLeftRightLayoutWidth(double leftRatio) {
        this.removeAll();
        this.setLayout(new TableLayout(new double[][] { { leftRatio, TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(nameLabelPanel, "0, 0");
        this.add(valueLabelPanel, "1, 0");
        this.revalidate();
        this.repaint();
    }

    private void createNameLabels() {
        nominalName = new IQLabel4FontFactor();
        chgName = new IQLabel4FontFactor();
        percentChgName = new IQLabel4FontFactor();
        openName = new IQLabel4FontFactor();
        highName = new IQLabel4FontFactor();
        lowName = new IQLabel4FontFactor();
        closeName = new IQLabel4FontFactor();
        sharesName = new IQLabel4FontFactor();
        turnoverName = new IQLabel4FontFactor();
        transName = new IQLabel4FontFactor();
        currencyName = new IQLabel4FontFactor();
        spreadName = new IQLabel4FontFactor();
        IEP_IEV_Name = new IQLabel4FontFactor();
    }

    protected void createValueLabels() {
        // nominalValue = new IQLabel("");
        nominalValue = new ExNominalLabel(false) {
            @Override
            public void refresh(String fieldID, Object value, boolean isSnapshot) {
                super.refresh(fieldID, value, isSnapshot);
                if (CommonDataPanel.this.screen != null) {
                    Screen tempScreen = CommonDataPanel.this.screen;
                    if (tempScreen instanceof SingleQuoteScreen) {
                        ((SingleQuoteScreen) (CommonDataPanel.this.screen)).setDTDCMainNominal(Double.parseDouble(value
                                .toString()));
                    }

                }
            }
        };
        if (Parameters.isNewColorStyle) {
            nominalValue.setImageLabelStyle(Parameters.nominalChgColor);
            nominalValue.setAppliedNewColorStyle(true);
        }
        chgValue = new IQLabel4FontFactor("") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                nominalValue.setChange((Double) value);
                if (Parameters.isNewColorStyle) {
                    this.setChange((Double) value, Parameters.nominalChgColor);
                    percentChgValue.setChange((Double) value, Parameters.nominalChgColor);
                }
            }
        };
        openValue = new IQLabel4FontFactor("");
        highValue = new IQLabel4FontFactor("") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                high = (value != null) ? ((Double) value) : null;
                // judge52WeekHighLow();
                CommonDataPanel.this.setHighLowTextAndColor();
            }
        };
        lowValue = new IQLabel4FontFactor("") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                low = (value != null) ? ((Double) value) : null;
                // judge52WeekHighLow();
                CommonDataPanel.this.setHighLowTextAndColor();
            }
        };
        high52WeekObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                high52Week = (value != null) ? ((Double) value) : null;
                // judge52WeekHighLow();
                CommonDataPanel.this.setHighLowTextAndColor();
            }
        };
        low52WeekObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                low52Week = (value != null) ? ((Double) value) : null;
                // judge52WeekHighLow();
                CommonDataPanel.this.setHighLowTextAndColor();
            }
        };

        lowMonthlyObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                lowMonthly = (value != null) ? ((Double) value) : null;
                // judge52WeekHighLow();
                CommonDataPanel.this.setHighLowTextAndColor();
            }
        };

        highMonthlyObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                highMonthly = (value != null) ? ((Double) value) : null;
                // judge52WeekHighLow();
                CommonDataPanel.this.setHighLowTextAndColor();
            }
        };

        closeValue = new IQLabel4FontFactor("");
        sharesValue = new IQLabel4FontFactor("") {
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                if (fieldID.equals(ResManager.getFieldID("volume"))) {
                    if (value != null) {
                        if (CommonDataPanel.this.screen != null) {
                            Screen tempScreen = CommonDataPanel.this.screen;
                            if (tempScreen instanceof SingleQuoteScreen) {
                                ((SingleQuoteScreen) (CommonDataPanel.this.screen)).setDTDCMainVolume(Long
                                        .parseLong(value.toString()));
                            }
                        }

                    } else {
                        System.out.println("volume value is null");
                    }
                }
            }
        };
        turnoverValue = new IQLabel4FontFactor("") {
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                if (fieldID.equals(ResManager.getFieldID("turnover"))) {
                    if (value != null) {
                        if (CommonDataPanel.this.screen != null) {
                            Screen tempScreen = CommonDataPanel.this.screen;
                            if (tempScreen instanceof SingleQuoteScreen) {
                                ((SingleQuoteScreen) (CommonDataPanel.this.screen)).setDTDCMainTurnover(Long
                                        .parseLong(value.toString()));
                            }

                        }

                    } else {
                        System.out.println("turnovervalue is null");
                    }
                }
            }
        };
        transValue = new IQLabel4FontFactor("");
        percentChgValue = new IQLabel4FontFactor("");
        currencyValue = new IQLabel4FontFactor("") {
            @Override
            public void refresh(String fieldID, Object value) {
                if (!isDayCloseFieldReturn && !isShHk) {
                    // this add in 7.8 version, discuss with stephen and andrew, they agree do this.
                    // this logic maybe not good , but if can make business good, because of it can fix flash , when nominal text be change.
                    // if this code is valid code, because of only currency field value can be get always in client(if not currency , it also come back "()").
                    nominalName.setText(ResManager.getText("SingleQuoteScreen.nominalName"));
                }
                if (fieldID.equals(ResManager.getFieldID("boardLot"))) {
                    lotSize = this.formatter.format(value);
                } else if (fieldID.equals(ResManager.getFieldID("currency"))) {
                    if (value != null) {
                        try {
                            // currency = this.formatter.format(value).substring(0, 3);
                            currency = GeneralUtilities.formmaterCurrency(this.formatter.format(value));

                            if (CommonDataPanel.this.screen != null
                                    && CommonDataPanel.this.screen instanceof SingleQuoteScreen) {
                                ((SingleQuoteScreen) (CommonDataPanel.this.screen)).setDTDCMainCurrency(currency);
                            }
                        } catch (Exception e) {
                            currency = value.toString();
                        }
                    }
                }
                this.setText(lotSize + "/" + currency);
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

        IEP_IEV_Value = new IQLabel4FontFactor("") {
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
    }

    private void setAlignForValueLabel() {
        nominalValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        chgValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        percentChgValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        openValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        highValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        lowValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        closeValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        sharesValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        turnoverValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        transValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        currencyValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        spreadValue.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
        IEP_IEV_Value.setHorizontalAlignment(IQLabel4FontFactor.LEFT);
    }

    private void setFormatForValueLabel() {
        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        chgValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);
        percentChgValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL_NONCOMMA);
        nominalValue.setFormatter(formatter);
        if (this.isSingleQuote()) {
            nominalValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.NOMINAL4SQ));
        }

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
        currencyValue.setFormatter(formatter);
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
        fieldToComponentMap.put(ResManager.getFieldID("boardLot"), currencyValue);
        fieldToComponentMap.put(ResManager.getFieldID("currency"), currencyValue);
        fieldToComponentMap.put(ResManager.getFieldID("spread"), spreadValue);
        fieldToComponentMap.put(ResManager.getFieldID("IEP"), IEP_IEV_Value);
        fieldToComponentMap.put(ResManager.getFieldID("IEV"), IEP_IEV_Value);

        fieldToComponentMap.put(ResManager.getFieldID("52WkHigh"), high52WeekObj);
        fieldToComponentMap.put(ResManager.getFieldID("52WkLow"), low52WeekObj);

        // add monthly high /low FID here in V7.7.
        fieldToComponentMap.put(ResManager.getFieldID("S_1mthHigh"), this.highMonthlyObj);
        fieldToComponentMap.put(ResManager.getFieldID("S_1mthLow"), this.lowMonthlyObj);
        fieldToComponentMap.put(ResManager.getFieldID("D_DayClose"), this.CDayCloseRefreshObj);
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color captionBGColor = ResManager.getColor("CaptionBGColor");
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        colNameColor = ResManager.getColor("ColNameColor");
        Color gridLineColor = ResManager.getColor("GridLineColor");

        normalBgColor = valueBGColor;
        nominalValue.setBackground(valueBGColor);

        nameLabelPanel.setBackground(captionBGColor);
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
        currencyName.setForeground(colNameColor);
        spreadName.setForeground(colNameColor);
        IEP_IEV_Name.setForeground(colNameColor);

        // nominalValue.setForeground(colNameColor);
        nominalValue.setColor();
        chgValue.setForeground(colNameColor);
        percentChgValue.setForeground(colNameColor);
        if (Parameters.isNewColorStyle) {
            chgValue.setColor();
            percentChgValue.setColor();
        }
        openValue.setForeground(colNameColor);
        highValue.setForeground(colNameColor);
        lowValue.setForeground(colNameColor);
        closeValue.setForeground(colNameColor);
        sharesValue.setForeground(colNameColor);
        turnoverValue.setForeground(colNameColor);
        transValue.setForeground(colNameColor);
        currencyValue.setForeground(colNameColor);
        spreadValue.setForeground(colNameColor);
        IEP_IEV_Value.setForeground(colNameColor);
        nameSplitLine.setForeground(gridLineColor);
        valueSplitLine.setForeground(gridLineColor);
        // Set high low name and color according to retrieved Data
        setHighLowTextAndColor();
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("FieldNameFont");
        Font nominalNameBigFont = ResManager.getFont("CommonDataPanel.NominalNameBigFont");
        Font valueFont = ResManager.getFont("FieldValueFont");
        Font nominalValueBigFont = ResManager.getFont("NominalValueBigFont");
        Font nameUpperFont = ResManager.getFont("FieldNameFont");
        Font valueUpperFont = ResManager.getFont("FieldValueFont");
        if (this.isSingleQuote()) {
            valueFont = ResManager.getFont("LargeValueFontForSQ");
            nameUpperFont = ResManager.getFont("LargeNameFontUpperForSQ");
            valueUpperFont = ResManager.getFont("LargeValueFontUpperForSQ");
            nominalValueBigFont = ResManager.getFont("LargeNominalValueBigFontForSQ");
        }

        /* set font for name-label */
        nominalName.setBaseFont(nameFont);
        if (this.isSingleQuote()) {
            nominalName.setBaseFont(nominalNameBigFont);
        }
        chgName.setBaseFont(nameUpperFont);
        percentChgName.setBaseFont(nameUpperFont);
        openName.setBaseFont(nameFont);
        highName.setBaseFont(nameFont);
        lowName.setBaseFont(nameFont);
        closeName.setBaseFont(nameFont);
        sharesName.setBaseFont(nameFont);
        turnoverName.setBaseFont(nameFont);
        transName.setBaseFont(nameFont);
        currencyName.setBaseFont(nameFont);
        spreadName.setBaseFont(nameFont);
        IEP_IEV_Name.setBaseFont(nameFont);

        /* set font for value-label */
        nominalValue.setBaseFont(nominalValueBigFont);
        chgValue.setBaseFont(valueUpperFont);
        percentChgValue.setBaseFont(valueUpperFont);
        openValue.setBaseFont(valueFont);
        highValue.setBaseFont(valueFont);
        lowValue.setBaseFont(valueFont);
        closeValue.setBaseFont(valueFont);
        sharesValue.setBaseFont(valueFont);
        turnoverValue.setBaseFont(valueFont);
        transValue.setBaseFont(valueFont);
        currencyValue.setBaseFont(valueFont);
        spreadValue.setBaseFont(valueFont);
        IEP_IEV_Value.setBaseFont(valueFont);
    }

    public void setText() {
        if (isShHk) {
            nominalName.setText(ResManager.getText("SHHongKongQuote.LastName"));
        } else {
            nominalName.setText(ResManager.getText("SingleQuoteScreen.nominalName"));
        }
        chgName.setText(ResManager.getText("SingleQuoteScreen.chgName"));
        percentChgName.setText(ResManager.getText("SingleQuoteScreen.percentChgName"));
        openName.setText(ResManager.getText("SingleQuoteScreen.openName"));
        closeName.setText(ResManager.getText("SingleQuoteScreen.closeName"));
        sharesName.setText(ResManager.getText("SingleQuoteScreen.sharesName"));
        turnoverName.setText(ResManager.getText("SingleQuoteScreen.turnoverName"));
        transName.setText(ResManager.getText("SingleQuoteScreen.transName"));
        currencyName.setText(ResManager.getText("SingleQuoteScreen.lotsizeCurrencyName"));
        spreadName.setText(ResManager.getText("SingleQuoteScreen.spreadName"));
        IEP_IEV_Name.setText(ResManager.getText("SingleQuoteScreen.IEP_IEV_Name"));

        // Set high low name and color according to retrieved Data
        // Added by Rocky in V7.7
        setHighLowTextAndColor();
    }

    // Set high low name and color according to retrieved Data. Added by Rocky in V7.7
    private void setHighLowTextAndColor() {
        highName.setText(ResManager.getText("SingleQuoteScreen.highName"));
        lowName.setText(ResManager.getText("SingleQuoteScreen.lowName"));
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

    //So do all who live to see such times.  
    //I wish none of them had happened.
    //But that is not for them to decide. 
    //All you can decide is what to do with the time that is given to you. 

    public boolean isSingleQuote() {
        if (this.screen != null) {
            if (this.screen instanceof SingleQuoteScreen) {
                return true;
            }
        }
        return false;
    }
}
