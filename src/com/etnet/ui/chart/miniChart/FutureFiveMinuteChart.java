package com.etnet.ui.chart.miniChart;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseMotionListener;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import java.util.Map.Entry;

import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.AxisLocation;
import org.jfree.chart.axis.AxisSpace;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.DateTickMarkPosition;
import org.jfree.chart.axis.DateTickUnit;
import org.jfree.chart.axis.DateTickUnitType;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.SegmentedTimeline;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.event.PlotChangeEvent;
import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.ETXYPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.ETXYBarRenderer;
import org.jfree.chart.renderer.xy.StandardXYItemRenderer;
import org.jfree.data.Range;
import org.jfree.data.time.RegularTimePeriod;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.time.TimeSeriesDataItem;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.date.DateUtilities;
import org.jfree.ui.RectangleEdge;

import com.etnet.client.IQClient;
import com.etnet.commandcontroller.CommandController;
import com.etnet.network.Sender;
import com.etnet.network.http.HTTPConnectController.ReqTypeOfChart;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.staticdata.TradingTimeInfo;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainStruct;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartTIMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.TILineMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.tilinestruct.TiPointStruct;
import com.etnet.storage.structformatter.chartformatter.M_ChartFormatter.FurtureChart5Min;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.FixedLabelNumberAxis;
import com.etnet.ui.chart.IncludedTimeLine;
import com.etnet.ui.chart.NumberValueFormat;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.futures.futuresquotation.FuturesQuotationScreen;
import com.etnet.ui.translog.Util;

public class FutureFiveMinuteChart extends Screen {

    private Screen screen;

    private JPanel headerPanel = new JPanel();
    private IQLabel headerPanel_date = new IQLabel();
    private IQLabel headerPanel_latestName = new IQLabel();
    private IQLabel headerPanel_underlyingValue = new IQLabel();
    private IQLabel headerPanel_underlyingName = new IQLabel();
    private IQLabel headerPanel_futureValue = new IQLabel();
    private IQLabel headerPanel_volume = new IQLabel();
    private IQLabel headerPanel_volValue = new IQLabel();
    private IQLabel headerPanel_month = new IQLabel();

    private String currentUnderlyingRealCode = "";
    private String currentUnderlyingCode = "";
    private String currentSpotMonthCode = "";
    private String currentNextMonthCode = "";
    private String currentSpotMonthName = "";
    private String currentNextMonthName = "";
    private String currentFutureCode = "";
    private String currentFutureName = "";
    // private String currentDeci = "0";
    private int currentDeciPlace = 0;

    private String premStringHigh = "";
    private String premStringLow = "";
    private String premStringMid = "";

    private Date currentUnderlying_MORNING_OPEN = null;
    private Date currentUnderlying_MORNING_CLOSE = null;
    private Date currentUnderlying_CUTOFF = null;
    private Date currentUnderlying_AFTERNOON_OPEN = null;
    private Date currentUnderlying_AFTERNOON_CLOSE = null;
    private Date currentFuture_MORNING_OPEN = null;
    private Date currentFuture_MORNING_CLOSE = null;
    private Date currentFuture_CUTOFF = null;
    private Date currentFuture_AFTERNOON_OPEN = null;
    private Date currentFuture_AFTERNOON_CLOSE = null;

    List<String> timeKeyList = new ArrayList<String>();
    private static ChartData currentUnderlyingChartData = new ChartData();
    private ChartData currentFutureChartData = new ChartData();
    private static DefaultHighLowDataset currentUnderlyingDataset = null;
    private DefaultHighLowDataset currentFutureDataset = null;
    private TimeSeriesCollection dataset = new TimeSeriesCollection();// index Dataset
    private TimeSeriesCollection dataset1 = new TimeSeriesCollection();// Future Dataset
    private TimeSeriesCollection dataset2 = new TimeSeriesCollection();// Premium Dataset
    private TimeSeriesCollection dataset3 = new TimeSeriesCollection();// Future Volume Dataset

    private boolean isSpotMonthChart = true;
    private boolean isStockUnderlying = false;
    private boolean isAHFTFuture = false;

    private ChartPanel chartPanel = null;
    private JFreeChart chart = null;
    private ETCombinedDomainXYPlot combinePlot = null;
    // Main Plot Parameter
    private XYPlot mainPlot = null;
    private DateAxis domainAxisDate = null;
    private FixedLabelNumberAxis mainPlotRangeAxis = null;

    private NumberAxis rangeAxis = null;
    private XYPlot subPlot = null;
    private FixedLabelNumberAxis subPlotRangeAxis = null;
    private NumberValueFormat currentNumberFormatter = new NumberValueFormat("#0");
    private NumberValueFormat premTextFormatter = new NumberValueFormat("#0.00");
    private Font premTextFont = new Font("Arial", Font.PLAIN, 11);

    private Color underlyingColor = ResManager.getColor("FutureFiveMinuteChart.underlyingColor");
    private Color futureColor = ResManager.getColor("FutureFiveMinuteChart.futureColor");
    private Color positivePremiumColor = ResManager.getColor("FutureFiveMinuteChart.PositivePremiumColor");
    private Color negativePremiumColor = ResManager.getColor("FutureFiveMinuteChart.NegativePremiumColor");
    private Color volumeColor = ResManager.getColor("FutureFiveMinuteChart.volumeColor");

    private TradingTimeInfo currentUnderlyingTradingTimeInfo = new TradingTimeInfo();
    private TradingTimeInfo currentFutureTradingTimeInfo = new TradingTimeInfo();

    private double premMaxValueAbs = 100;

    private double mainPlotUpper = 1.0;
    private double mainPlotMark1 = 0.0;
    private double mainPlotMark2 = 0.0;
    private double mainPlotMark3 = 0.0;
    private double mainPlotMark4 = 0.0;
    private double mainPlotMark5 = 0.0;
    private double mainPlotLower = 0.0;
    private Range mainPlotRange = new Range(0, 1);
    private Range subPlotRange = new Range(0, 1);

    private Map<String, FurtureChart5Min> currentDataMap = null;
    private boolean isMouseInChart = false;
    private FurtureChart5Min currentSelectedData = null;
    private Date currentSelectedDate = null;
    private FurtureChart5Min lastChartData = null;
    private Date lastChartDate = null;
    private Double underlyingClosePrice = null;
    private Double underlyingNominalValue = null;

    private Date currentTradingDay = new Date();
    private Date markedCurrentDay = new Date();

    private List<Date> wholeDayTimeList = new ArrayList<Date>();
    private Double currentValue2D = null;
    final private List<String> fields;
    protected boolean isNeedUpdate = false;

    private boolean isFirstUpdate = true;
    {
        fields = new ArrayList<String>(1);
        fields.clear();
        fields.add(ResManager.getFieldID("nominal"));
    }

    public FutureFiveMinuteChart(Screen screen, boolean isSpotMonthChart) {
        super();
        this.screen = screen;
        this.isSpotMonthChart = isSpotMonthChart;
        createGUI();
        setColor();
        setFont();
        setText();
    }

    private void createGUI() {
        double wholePanelHeight = 260d;
        double wholeWidth = 445d;

        headerPanel.setLayout(new TableLayout(new double[][] {
                { 5, 113d / wholeWidth, 5, 35d / wholeWidth, 5, 55d / wholeWidth, 5, 40d / wholeWidth, 5,
                        55d / wholeWidth, 5, 35d / wholeWidth, 5, 35d / wholeWidth, 5, TableLayout.FILL, 5 },
                { TableLayout.FILL } }));
        headerPanel_date.setVerticalAlignment(SwingConstants.CENTER);
        headerPanel_latestName.setVerticalAlignment(SwingConstants.CENTER);
        headerPanel_underlyingValue.setVerticalAlignment(SwingConstants.CENTER);
        headerPanel_underlyingName.setVerticalAlignment(SwingConstants.CENTER);
        headerPanel_futureValue.setVerticalAlignment(SwingConstants.CENTER);
        headerPanel_volume.setVerticalAlignment(SwingConstants.CENTER);
        headerPanel_volValue.setVerticalAlignment(SwingConstants.CENTER);
        headerPanel_month.setVerticalAlignment(SwingConstants.CENTER);

        headerPanel.add(headerPanel_date, "1,0");
        headerPanel.add(headerPanel_latestName, "3,0");
        headerPanel.add(headerPanel_futureValue, "5,0");
        headerPanel.add(headerPanel_underlyingName, "7,0");
        headerPanel.add(headerPanel_underlyingValue, "9,0");
        headerPanel.add(headerPanel_volume, "11,0");
        headerPanel.add(headerPanel_volValue, "13,0");
        headerPanel.add(headerPanel_month, "15,0");

        createChart();

        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL },
                { 20d / wholePanelHeight, TableLayout.FILL } }));
        this.add(headerPanel, "0,0");
        this.add(chartPanel, "0,1");

    }

    private void createChart() {

        // Get Current Trading Day
        Vector<String> tradeDay = StaticDataController.getTradingDay();
        SimpleDateFormat sdf = ETChartUtil.getDateFormat_GMT8("yyyyMMdd");
        try {
            if (tradeDay != null && tradeDay.size() >= 6) {
                currentTradingDay = sdf.parse(tradeDay.get(5));
            }
            // 999
        } catch (ParseException e1) {
            e1.printStackTrace();
        }
        refreshMarkedCurrentDay();

        // DomainAxisDate
        this.domainAxisDate = ETChartUtil.createDomainAxis();
        SegmentedTimeline timeline = new SegmentedTimeline(SegmentedTimeline.MINUTE_SEGMENT_SIZE, 1, 0);
        this.domainAxisDate.setTimeline(timeline);
        this.domainAxisDate.setTickUnit(new DateTickUnit(DateTickUnitType.MINUTE, 20), true, false);
        this.domainAxisDate.setDateFormatOverride(ETChartUtil.getDateFormat_GMT8("HH:mm"));

        // MainPlot RangeAxis
        this.mainPlotRangeAxis = new FixedLabelNumberAxis() {
            protected void autoAdjustRange() {
                super.autoAdjustRange();
                Range range = mainPlotRange;
                if (range != null) {
                    FutureFiveMinuteChart.this.mainPlotUpper = range.getUpperBound();
                    FutureFiveMinuteChart.this.mainPlotLower = range.getLowerBound();
                } else {
                    range = new Range(0, 1);
                }
                double diff = (FutureFiveMinuteChart.this.mainPlotUpper - FutureFiveMinuteChart.this.mainPlotLower) / 4;
                if ((mainPlotMark1 == 1) && (currentDeciPlace == 0)) {
                    diff = 0.0;
                }
                mainPlotMark1 = FutureFiveMinuteChart.this.mainPlotUpper;
                mainPlotMark2 = FutureFiveMinuteChart.this.mainPlotLower + (3 * diff);
                mainPlotMark3 = FutureFiveMinuteChart.this.mainPlotLower + (2 * diff);
                mainPlotMark4 = FutureFiveMinuteChart.this.mainPlotLower + diff;
                mainPlotMark5 = FutureFiveMinuteChart.this.mainPlotLower;
                setRange(range, false, false);
                setAutoRangeIncludesZero(false);
                setLabelValueList(new ArrayList<Double>() {
                    {
                        add(mainPlotMark1);
                        add(mainPlotMark2);
                        add(mainPlotMark3);
                        add(mainPlotMark4);
                        add(mainPlotMark5);
                    }
                });
            }
        };

        // MainPlot
        mainPlot = new ETXYPlot(null, this.domainAxisDate, this.mainPlotRangeAxis, new StandardXYItemRenderer());
        mainPlot.setRangeAxisLocation(AxisLocation.BOTTOM_OR_RIGHT);
        mainPlot.getRenderer().setBaseToolTipGenerator(null);
        mainPlot.setBackgroundPaint(null);

        // SubPlot RangeAxis
        this.subPlotRangeAxis = new FixedLabelNumberAxis() {
            protected void autoAdjustRange() {
                super.autoAdjustRange();
                if (FutureFiveMinuteChart.this.premMaxValueAbs == 0) {
                    FutureFiveMinuteChart.this.premMaxValueAbs = 1;
                }
                setRange(new Range(-FutureFiveMinuteChart.this.premMaxValueAbs,
                        FutureFiveMinuteChart.this.premMaxValueAbs), false, false);
                setAutoRangeIncludesZero(false);
                setLabelValueList(new ArrayList<Double>() {
                    {
                        add(0d);
                        add(FutureFiveMinuteChart.this.premMaxValueAbs);
                        add(-FutureFiveMinuteChart.this.premMaxValueAbs);
                    }
                });
            }
        };
        // SubPlot
        subPlot = ETChartUtil.createLinePlot(null, domainAxisDate, this.subPlotRangeAxis);
        subPlot.setBackgroundPaint(null);
        subPlot.setRangeAxisLocation(AxisLocation.TOP_OR_RIGHT);

        // CombinPort
        combinePlot = new ETCombinedDomainXYPlot(domainAxisDate, false);
        this.combinePlot.setMiddledDomainAxis(false);
        this.combinePlot.setGap(15d);
        this.combinePlot.setDomainGridlinesVisible(true);
        this.combinePlot.setRangeGridlinesVisible(true);
        this.combinePlot.add(mainPlot);
        this.combinePlot.add(subPlot);
        this.combinePlot.setOrientation(PlotOrientation.VERTICAL);
        combinePlot.setBackgroundPaint(null);

        AxisSpace domainSpace = new AxisSpace();
        domainSpace.setLeft(6);
        domainSpace.setRight(26);
        combinePlot.setFixedRangeAxisSpace(domainSpace);

        // Chart
        chart = new JFreeChart("", JFreeChart.DEFAULT_TITLE_FONT, this.combinePlot, false);
        chart.setBackgroundPaint(null);
        chart.setNotify(false);

        // ChartPanel
        chartPanel = new ChartPanel(chart) {
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                Rectangle2D area = this.getChartRenderingInfo().getPlotInfo().getSubplotInfo(1).getDataArea();
                int xLocation = (int) (area.getX());
                String value = "";
                Double valued = null;
                String text = "";
                String premText = premStringMid;
                Color stringColor = Color.BLACK;
                if (ResManager.getColor() == ResManager.DARK_COLOR_STYLE) {
                    stringColor = Color.WHITE;
                }

                if (isMouseInChart) {
                    if (currentSelectedData != null) {
                        valued = currentSelectedData.getPremium();
                    }
                } else {
                    if (lastChartData != null) {
                        valued = lastChartData.getPremium();
                    }
                }
                if ((valued == null) && (underlyingClosePrice != null)) {
                    if (isMouseInChart) {
                        if (currentSelectedDate.getTime() > currentUnderlying_AFTERNOON_CLOSE.getTime()) {
                            valued = currentSelectedData.getPrice4Future() - underlyingClosePrice;
                        }
                    } else {
                        if ((lastChartDate != null)
                                && (lastChartDate.getTime() > currentUnderlying_AFTERNOON_CLOSE.getTime())) {
                            if ((lastChartData != null) && (underlyingClosePrice != null)) {
                                valued = lastChartData.getPrice4Future() - underlyingClosePrice;
                            }
                        }
                    }
                }

                if (valued != null) {
                    Double tempDouble = Double.parseDouble(premTextFormatter.format(valued));
                    if (tempDouble == 0) {
                        valued = 0d;
                    }
                    if (valued > 0) {
                        premText = premStringHigh;
                    } else if (valued < 0) {
                        premText = premStringLow;
                    }

                    if (ResManager.getLanguage() == ResManager.ENG) {
                        value = premTextFormatter.format(valued);
                        if (valued > 0) {
                            text = premText + ": " + " +" + value;
                        } else if (valued <= 0) {
                            text = premText + ": " + " " + value;
                        }
                    } else {
                        value = premTextFormatter.format(Math.abs(valued));
                        text = premText + ": " + " " + value;
                    }
                } else {
                    text = premText + ": " + " ";
                }
                g.setFont(premTextFont);
                g.setColor(stringColor);
                g.drawString(text, xLocation, (int) area.getY());

                if (currentValue2D != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    PlotRenderingInfo plotRenderingInfo = this.getChartRenderingInfo().getPlotInfo();
                    Line2D line = new Line2D.Double();
                    for (int i = 0; i < plotRenderingInfo.getSubplotCount(); i++) {
                        Rectangle2D tempArea = plotRenderingInfo.getSubplotInfo(i).getDataArea();
                        line.setLine(currentValue2D, tempArea.getMinY(), currentValue2D, tempArea.getMaxY());
                        g2.setColor(new Color(51, 51, 51));
                        g2.setXORMode(Color.orange);
                        g2.setClip(tempArea);
                        g2.draw(line);
                    }
                }
            }
        };

        chartPanel.setMinimumDrawWidth(10);
        chartPanel.setMinimumDrawHeight(10);
        chartPanel.setHorizontalAxisTrace(false);
        chartPanel.setBackground(null);
        chartPanel.setDomainZoomable(false);
        chartPanel.setRangeZoomable(false);

        chartPanel.addMouseListener(new MouseAdapter() {
            public void mouseExited(MouseEvent e) {
                isMouseInChart = false;
                currentSelectedData = lastChartData;
                currentSelectedDate = lastChartDate;
                updateHeaderPanel();
                currentValue2D = null;
                mainPlot.notifyListeners(new PlotChangeEvent(mainPlot));
                subPlot.notifyListeners(new PlotChangeEvent(subPlot));
                redrawChart();
            }
        });

        MouseMotionListener mouseMotionListener = new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
            }

            public void mouseMoved(MouseEvent e) {
                chartMouseMoved(e);
                redrawChart();
            }
        };
        chartPanel.addMouseMotionListener(mouseMotionListener);
        resumeDefaultAxis();
    }

    public void setColor() {
        Color backgroundColor = ResManager.getColor("BackgroundColour");
        Color chartPanelBgColor = ResManager.getColor("DailyMiniChartPanel.BgColor");
        Color gridLineColor = ResManager.getColor("SmallChart.Common.gridlineColor");
        Color gridBorderColor = ResManager.getColor("SmallChart.Common.gridborderColor");
        Color commonTextColor = ResManager.getColor("SmallChart.Common.textColor");
        Color valueTextColor = ResManager.getColor("BidTextColor");
        underlyingColor = ResManager.getColor("FutureFiveMinuteChart.underlyingColor");
        futureColor = ResManager.getColor("FutureFiveMinuteChart.futureColor");
        positivePremiumColor = ResManager.getColor("FutureFiveMinuteChart.PositivePremiumColor");
        negativePremiumColor = ResManager.getColor("FutureFiveMinuteChart.NegativePremiumColor");
        volumeColor = ResManager.getColor("FutureFiveMinuteChart.volumeColor");

        // mainPlot SetColor
        mainPlot.setOutlinePaint(gridBorderColor);
        mainPlot.setDomainGridlinePaint(gridLineColor);
        mainPlot.setRangeGridlinePaint(gridLineColor);
        mainPlot.getDomainAxis().setAxisLinePaint(gridBorderColor);
        mainPlot.getDomainAxis().setLabelPaint(commonTextColor);
        mainPlot.getDomainAxis().setTickLabelPaint(commonTextColor);
        mainPlot.getDomainAxis().setTickMarkPaint(gridBorderColor);
        mainPlot.getRangeAxis().setAxisLinePaint(gridBorderColor);
        mainPlot.getRangeAxis().setLabelPaint(commonTextColor);
        mainPlot.getRangeAxis().setTickLabelPaint(commonTextColor);
        mainPlot.getRangeAxis().setTickMarkPaint(gridBorderColor);

        // SubPlot SetColor
        subPlot.setOutlinePaint(gridBorderColor);
        subPlot.setDomainGridlinePaint(gridLineColor);
        subPlot.setRangeGridlinePaint(gridLineColor);
        subPlot.getDomainAxis().setAxisLinePaint(gridBorderColor);
        subPlot.getDomainAxis().setLabelPaint(commonTextColor);
        subPlot.getDomainAxis().setTickLabelPaint(commonTextColor);
        subPlot.getDomainAxis().setTickMarkPaint(gridBorderColor);
        subPlot.getRangeAxis().setAxisLinePaint(gridBorderColor);
        subPlot.getRangeAxis().setLabelPaint(commonTextColor);
        subPlot.getRangeAxis().setTickLabelPaint(commonTextColor);
        subPlot.getRangeAxis().setTickMarkPaint(gridBorderColor);

        if (ResManager.getColor() != ResManager.STANDARD_COLOR_STYLE) {
            mainPlot.setBackgroundPaint(chartPanelBgColor);
            subPlot.setBackgroundPaint(chartPanelBgColor);
        } else {
            mainPlot.setBackgroundPaint(Color.white);
            subPlot.setBackgroundPaint(Color.white);
        }

        this.setBackground(backgroundColor);
        chartPanel.setBackground(chartPanelBgColor);

        headerPanel.setBackground(chartPanelBgColor);
        headerPanel_date.setForeground(commonTextColor);
        headerPanel_latestName.setForeground(commonTextColor);
        headerPanel_underlyingValue.setForeground(underlyingColor);
        headerPanel_underlyingName.setForeground(commonTextColor);
        headerPanel_futureValue.setForeground(futureColor);
        headerPanel_volume.setForeground(commonTextColor);
        headerPanel_volValue.setForeground(valueTextColor);
        headerPanel_month.setForeground(commonTextColor);

        redrawChart();

    }

    public void setFont() {
        Font wordFont = new Font("", Font.BOLD, 12);
        Font xfont = new Font("Arial", Font.PLAIN, 11);
        Font dateFont = new Font("", Font.PLAIN, 12);
        headerPanel_date.setBaseFont(dateFont);
        headerPanel_latestName.setBaseFont(wordFont);
        headerPanel_underlyingValue.setBaseFont(wordFont);
        headerPanel_underlyingName.setBaseFont(wordFont);
        headerPanel_futureValue.setBaseFont(wordFont);
        headerPanel_volume.setBaseFont(wordFont);
        headerPanel_volValue.setBaseFont(wordFont);
        headerPanel_month.setBaseFont(wordFont);
        domainAxisDate.setLabelFont(xfont);
        domainAxisDate.setTickLabelFont(xfont);
        mainPlot.getRangeAxis().setLabelFont(xfont);
        mainPlot.getRangeAxis().setTickLabelFont(xfont);
        subPlot.getRangeAxis().setLabelFont(xfont);
        subPlot.getRangeAxis().setTickLabelFont(xfont);
        premTextFont = ResManager.getFont("FutureFiveMinuteChart.PremTextFont");

    }

    public void setText() {
        headerPanel_latestName.setText(ResManager.getText("FutureFiveMinuteChart.headerPanel_latest"));
        headerPanel_volume.setText(ResManager.getText("FutureFiveMinuteChart.headerPanel_volume"));
        premStringHigh = ResManager.getText("IndexBarScreen.PremiumHigh");
        premStringLow = ResManager.getText("IndexBarScreen.PremiumLow");
        premStringMid = ResManager.getText("IndexBarScreen.PremiumMid");

    }

    private void redrawChart() {
        chart.setNotify(true);
        chart.setNotify(false);
    }

    public void setActive(boolean isActive) {
        if (this.isActive() == isActive)
            return;
        super.setActive(isActive);
        if (isActive) {
            changeFutureCode();
        } else {
            unSubChart();
            timer.stop();
        }
    }

    public void changeFutureCode() {
        unSubChart();
        clearData();
        setcurrentUnderlyingCode(screen.getCode());
        timer.start();
        subChart();
    }

    public void setcurrentUnderlyingCode(String currentUnderlyingCode) {
        this.currentUnderlyingCode = currentUnderlyingCode;
        this.currentUnderlyingRealCode = Util.getFutureUnderlying(currentUnderlyingCode);
        if (currentUnderlyingRealCode != null) {
            if (com.etnet.ui.formatter.Util.isNumeric(currentUnderlyingRealCode)) {
                isStockUnderlying = true;
            } else {
                isStockUnderlying = false;
            }
        }

        if (Util.isAHFTIndex(currentUnderlyingCode)) {
            isAHFTFuture = true;
        } else {
            isAHFTFuture = false;
        }

        String underlyingText = null;
        if (isStockUnderlying) {
            underlyingText = com.etnet.ui.formatter.Util.formatDecimal((Double.parseDouble(currentUnderlyingRealCode)),
                                                                       "00000");
        } else if (isAHFTFuture) {
            underlyingText = Util.getFutureUnderlying(Util.getAHFTKeyByValue(currentUnderlyingCode));
        } else {
            underlyingText = Util.getFutureUnderlying(currentUnderlyingCode);
        }
        if (underlyingText == null) {
            underlyingText = "--";
        }

        headerPanel_underlyingName.setText(underlyingText);
        List<String> monthList = Util.getFutureMonth(currentUnderlyingCode);
        if ((monthList != null) && (monthList.size() >= 2)) {
            Collections.sort(monthList);
            currentSpotMonthCode = currentUnderlyingCode + "." + monthList.get(0);
            currentNextMonthCode = currentUnderlyingCode + "." + monthList.get(1);
            currentSpotMonthName = Util.getMonthAbb(monthList.get(0));
            currentNextMonthName = Util.getMonthAbb(monthList.get(1));
            if (isSpotMonthChart) {
                currentFutureCode = currentSpotMonthCode;
                currentFutureName = currentSpotMonthName;
            } else {
                currentFutureCode = currentNextMonthCode;
                currentFutureName = currentNextMonthName;
            }
            headerPanel_month.setText("(" + currentFutureName + "/5-Min)");
        }

        this.refreshTradingHour();
        this.refreshDeci();
        // resumeDefaultAxis();
        redrawChart();
    }

    public synchronized void subChart() {
        final Set<String> codeSet = new HashSet<String>();
        final Set<String> codeSet2 = new HashSet<String>();
        final Set<String> fieldSet = new HashSet<String>();

        codeSet.clear();// "HSIS."
        codeSet2.clear();
        fieldSet.clear();
        fieldSet.add("I5S1");

        Thread thread = new Thread(new Runnable() {
            public void run() {
                if (FutureFiveMinuteChart.this.currentUnderlyingRealCode != null) {
                    if (FutureFiveMinuteChart.this.isStockUnderlying) {
                        codeSet.add(currentUnderlyingRealCode);
                        commandController.getInstance().subscribeChart(new Vector<String>(codeSet),
                                                                       new Vector<String>(fieldSet),
                                                                       FutureFiveMinuteChart.this,
                                                                       ReqTypeOfChart.Stock, Sender.COMMAND_ADD_BOTH);
                        commandController.getInstance().subscribeCode(currentUnderlyingRealCode, fields,
                                                                      FutureFiveMinuteChart.this,
                                                                      Sender.COMMAND_ADD_BOTH);
                    } else {
                        codeSet.add("HSIS." + currentUnderlyingRealCode);
                        commandController.getInstance().subscribeChart(new Vector<String>(codeSet),
                                                                       new Vector<String>(fieldSet),
                                                                       FutureFiveMinuteChart.this,
                                                                       ReqTypeOfChart.Index, Sender.COMMAND_ADD_BOTH);
                        if (FutureFiveMinuteChart.this.isAHFTFuture) {
                            commandController.getInstance().subscribeCode("HSIS." + currentUnderlyingRealCode, fields,
                                                                          FutureFiveMinuteChart.this,
                                                                          Sender.COMMAND_ADD_BOTH);
                        }

                    }

                }
                if (FutureFiveMinuteChart.this.currentFutureCode != null) {
                    codeSet2.add(currentFutureCode);
                    commandController.getInstance().subscribeChart(new Vector<String>(codeSet2),
                                                                   new Vector<String>(fieldSet),
                                                                   FutureFiveMinuteChart.this, ReqTypeOfChart.Future,
                                                                   Sender.COMMAND_ADD_BOTH);
                }
            }
        });
        thread.start();
    }

    public void unSubChart() {
        Set<String> codeSet = new HashSet<String>();
        Set<String> fieldSet = new HashSet<String>();
        codeSet.clear();
        fieldSet.clear();
        if (currentUnderlyingRealCode != null) {
            if (FutureFiveMinuteChart.this.isStockUnderlying) {
                codeSet.add(currentUnderlyingRealCode);
                commandController.getInstance().unSubscribeCode(currentUnderlyingRealCode, fields,
                                                                FutureFiveMinuteChart.this);
            } else {
                codeSet.add("HSIS." + currentUnderlyingRealCode);
                commandController.getInstance().unSubscribeCode("HSIS." + currentUnderlyingRealCode, fields,
                                                                FutureFiveMinuteChart.this);
            }
        }
        if (currentFutureCode != null)
            codeSet.add(currentFutureCode);
        fieldSet.add("I5S1");
        commandController.getInstance().unsubscribeChart(new Vector<String>(codeSet), new Vector<String>(fieldSet),
                                                         this);

    }

    public void update(DataStruct dataStruct) {
        if (dataStruct == null || !(dataStruct instanceof QuoteQueue)) {
            return;
        }
        QuoteQueue value = (QuoteQueue) dataStruct;

        for (int i = 0; i < value.size(); i++) {
            Map<String, Object> tempObject = value.getStruct(i).getFieldValueMap();
            Iterator tempIt = tempObject.keySet().iterator();
            while (tempIt.hasNext()) {
                String fieldKey = "" + tempIt.next();
                String dataField = fieldKey;
                fieldKey = CommandController.convertToOldChartField(fieldKey);

                if (fieldKey.equals("I5S1")) {
                    Object fieldStruct = value.getStruct(i).getFieldValueMap().get(dataField);
                    if (!(fieldStruct instanceof ChartData)) {
                        return;
                    }

                    if (fieldStruct instanceof ChartData) {
                        ChartData tempChartData = (ChartData) fieldStruct;
                        String dataCode = tempChartData.getStockStock();
                        if (((dataCode.equals(("HSIS." + currentUnderlyingRealCode))))
                                || (dataCode.equals(currentUnderlyingRealCode))) {
                            currentUnderlyingChartData = tempChartData;
                            currentUnderlyingDataset = initDataset(currentUnderlyingChartData.getMainMap());

                        } else if (dataCode.equals(currentFutureCode)) {
                            currentFutureChartData = tempChartData;
                            currentFutureDataset = initDataset(currentFutureChartData.getMainMap());

                        }
                        // M_ChartFormatter.getFurtureChart5Min(("HSIS."+currentUnderlyingCode), currentFutureCode);
                        if (isFirstUpdate) {
                            this.updateChart();
                            isFirstUpdate = false;
                        } else {
                            isNeedUpdate = true;
                        }
                    }
                } else if (fieldKey.equals(ResManager.getFieldID("nominal"))) {
                    if (isAHFTFuture) {
                        Object fieldStruct = value.getStruct(i).getFieldValueMap()
                                .get(ResManager.getFieldID("nominal"));
                        underlyingNominalValue = (Double) fieldStruct;

                        if (((FuturesQuotationScreen) screen).isAHFTStatus()) {
                            this.updateChart();
                            isFirstUpdate = false;
                            // } else {
                            // isNeedUpdate = true;
                        }

                    }

                }

            }

        }

    }

    Timer timer = new Timer(1000, new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            if (isNeedUpdate) {
                updateChart();
                isNeedUpdate = false;
            }
        }
    });

    public void updateChart() {
        currentDataMap = getFutureChart5Min();
        updateFuture(currentDataMap);
        redrawChart();
    }

    public Map<String, FurtureChart5Min> getFutureChart5Min() {

        refreshTimeList();
        Map<String, FurtureChart5Min> resultMap = new HashMap<String, FurtureChart5Min>();

        ChartData chartData4Index = currentUnderlyingChartData;
        ChartData chartData4Furture = currentFutureChartData;

        Double price4Index = null;
        Double price4Future = null;
        Double premium = null;

        Double previousPrice4Index = null;
        Double previousPrice4Future = null;

        SimpleDateFormat sdf = ETChartUtil.getDateFormat_GMT8("yyyyMMddHHmm");

        for (int i = 0; i < timeKeyList.size(); i++) {
            String timeKey = timeKeyList.get(i);
            if (timeKey == null) {
                continue;
            }
            price4Index = null;
            price4Future = null;
            premium = null;
            FurtureChart5Min value4Struct = new FurtureChart5Min();

            if (chartData4Index != null) {
                price4Index = chartData4Index.getClosePrice(timeKey);
                if (price4Index != null) {
                    previousPrice4Index = price4Index;
                } else {
                    price4Index = previousPrice4Index;
                }
            }

            try {
                if (!isAHFTFuture) {
                    if (currentUnderlying_MORNING_OPEN == null) {
                        price4Index = null;
                    } else if ((sdf.parse(timeKey).getTime() <= currentUnderlying_MORNING_OPEN.getTime())
                            || (sdf.parse(timeKey).getTime() > currentUnderlying_AFTERNOON_CLOSE.getTime())) {
                        underlyingClosePrice = price4Index;
                        price4Index = null;
                    }
                } else {
                    if (currentFuture_MORNING_OPEN != null
                            && sdf.parse(timeKey).getTime() >= currentFuture_MORNING_OPEN.getTime()) {
                        price4Index = underlyingNominalValue;
                    }
                }
            } catch (Exception e) {
                System.out.println("timeKey:" + timeKey);
                System.out.println("currentUnderlying_MORNING_OPEN:" + currentUnderlying_MORNING_OPEN);
                System.out.println("currentUnderlying_AFTERNOON_CLOSE:" + currentUnderlying_AFTERNOON_CLOSE);
                e.printStackTrace();
            }

            if (chartData4Furture != null) {
                price4Future = chartData4Furture.getClosePrice(timeKey);
                if (price4Future != null) {
                    previousPrice4Future = price4Future;
                } else {
                    price4Future = previousPrice4Future;
                }
            }

            if (price4Index != null && price4Future != null) {
                premium = price4Future.doubleValue() - price4Index.doubleValue();
            }

            if (value4Struct != null) {
                value4Struct.setPrice4Index(price4Index);
                value4Struct.setPrice4Future(price4Future);
                value4Struct.setPremium(premium);
                if ((price4Index == null) && (price4Future == null) && (premium == null)) {
                    resultMap.put(timeKey, null);
                } else {
                    resultMap.put(timeKey, value4Struct);
                    try {
                        lastChartDate = sdf.parse(timeKey);
                        lastChartData = value4Struct;
                    } catch (ParseException e1) {
                        // XXX Auto-generated catch block
                        e1.printStackTrace();
                    }
                    try {
                        lastChartDate = sdf.parse(timeKey);
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        for (int i = 0; i < wholeDayTimeList.size(); i++) {
            String temp = sdf.format(wholeDayTimeList.get(i));
            if (resultMap.get(temp) == null) {
                if (!isAHFTFuture) {
                    resultMap.put(temp, null);
                } else {

                    if ((underlyingNominalValue != null) && (((FuturesQuotationScreen) screen).isAHFTStatus())) {
                        FurtureChart5Min value4Struct = new FurtureChart5Min();
                        value4Struct.setPrice4Index(underlyingNominalValue);
                        value4Struct.setPrice4Future(null);
                        value4Struct.setPremium(null);

                        resultMap.put(temp, value4Struct);
                    } else {
                        resultMap.put(temp, null);
                    }

                }

            }
        }
        return resultMap;
    }

    public synchronized void updateFuture(Map<String, FurtureChart5Min> dataMap) {
        if (dataMap == null)
            return;
        Iterator<String> dates = dataMap.keySet().iterator();
        if (!dates.hasNext())
            return;
        int totalItemCount = dataMap.keySet().size();
        if (totalItemCount <= 0)
            return;

        premMaxValueAbs = 0;
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        Map<Date, Double> resultMap1 = new HashMap<Date, Double>();// for index
        Map<Date, Double> resultMap2 = new HashMap<Date, Double>();// for future
        Map<Date, Double> resultMap3 = new HashMap<Date, Double>();// for prem
        List<Date> existedTimeList = new ArrayList<Date>(totalItemCount);
        SimpleDateFormat sdf = ETChartUtil.getDateFormat_GMT8("yyyyMMddHHmm");

        dataset = new TimeSeriesCollection();
        dataset1 = new TimeSeriesCollection();
        dataset2 = new TimeSeriesCollection();
        dataset3 = getTimeSeriesCollection4Vol(currentFutureChartData);

        ArrayList<String> hadVolTimeList = new ArrayList<String>();
        hadVolTimeList.clear();
        if (dataset3 != null && dataset3.getSeriesCount() == 1) {
            TimeSeries tempSeries = dataset3.getSeries(0);
            for (int i = 0; i < tempSeries.getItemCount(); i++) {
                hadVolTimeList.add(sdf.format(new Date(tempSeries.getTimePeriod(i).getLastMillisecond())));
            }
        }

        for (int i = 0; dates.hasNext(); i++) {
            if (i >= totalItemCount)
                break;
            String date = "";
            boolean hadVolTime = false;
            FurtureChart5Min datastruct = null;
            try {
                date = dates.next();
                calendar.setTime(sdf.parse(date));
            } catch (Exception e) {
                return;
            }
            datastruct = dataMap.get(date);

            if (hadVolTimeList.contains(date)) {
                hadVolTime = true;
            }
            Date date1 = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1,
                                                  calendar.get(Calendar.DAY_OF_MONTH), calendar
                                                          .get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));

            existedTimeList.add(date1);
            if (datastruct != null) {
                if (!hadVolTime) {
                    datastruct.setPremium(null);
                }
                if (datastruct.getPrice4Index() != null)
                    resultMap1.put(date1, datastruct.getPrice4Index());
                if (datastruct.getPrice4Future() != null)
                    resultMap2.put(date1, datastruct.getPrice4Future());
                if (datastruct.getPremium() != null) {
                    if (Math.abs(datastruct.getPremium()) > premMaxValueAbs) {
                        premMaxValueAbs = Math.abs(datastruct.getPremium());
                    }
                    resultMap3.put(date1, datastruct.getPremium());
                }
            }
        }

        TimeSeries t1 = ETChartUtil.createSingleTimeSeries("index", resultMap1);
        dataset.addSeries(t1);
        TimeSeries t2 = ETChartUtil.createSingleTimeSeries("future", resultMap2);
        dataset2.addSeries(t2);
        TimeSeries t3 = ETChartUtil.createSingleTimeSeries("prem", resultMap3);
        dataset1.addSeries(t3);

        mainPlot.setDataset(2, null);
        mainPlot.setDataset(0, dataset);
        mainPlot.setDataset(1, dataset2);
        mainPlotRange = mainPlot.getDataRange(rangeAxis);

        if (mainPlotRange != null) {
            double temp = mainPlotRange.getLowerBound() / mainPlotRange.getUpperBound();

            double maxTemp = mainPlotRange.getUpperBound();// * 1.002;
            double minTemp = mainPlotRange.getLowerBound();// * 0.998;
            if (temp < 0.99) {
                maxTemp *= 1.002;
                minTemp *= 0.998;
            } else {
                maxTemp *= 1.0002;
                minTemp *= 0.9998;
            }
            mainPlotRange = new Range(minTemp, maxTemp);
        }

        mainPlot.getRenderer(0).setSeriesPaint(0, underlyingColor);
        mainPlot.setRenderer(1, new StandardXYItemRenderer());
        mainPlot.getRenderer(1).setSeriesPaint(0, futureColor);

        ETXYBarRenderer barRenderer = new ETXYBarRenderer() {
            private static final long serialVersionUID = 1L;

            public Paint getItemPaint(int row, int column) {
                return volumeColor;
            }

            public Paint getItemOutlinePaint(int row, int column) {
                return getItemPaint(row, column);
            }
        };

        barRenderer.setMaxBarWidth(25);
        barRenderer.setDrawBarOutline(true);
        barRenderer.setMargin(0.4);

        mainPlot.setDataset(2, null);
        NumberAxis rangeAxis1 = new NumberAxis();
        rangeAxis1.setUpperMargin(4);
        rangeAxis1.setVisible(false);
        mainPlot.setRangeAxis(2, rangeAxis1);
        if ((dataset3 != null) && (dataset3.getSeries().size() > 0)) {
            mainPlot.setDataset(2, dataset3);
            mainPlot.setRenderer(2, barRenderer);
            mainPlot.mapDatasetToRangeAxis(2, 2);
        }

        ETXYBarRenderer subPlotbarRenderer = new ETXYBarRenderer() {
            private static final long serialVersionUID = 1L;

            public Paint getItemPaint(int row, int column) {
                try {
                    if ((dataset1 != null) && (dataset1.getSeriesCount() == 1)) {
                        TimeSeries tempSeries = (TimeSeries) dataset1.getSeries(0).clone();
                        if (tempSeries.getItemCount() > column) {
                            Number tempNum = tempSeries.getValue(column);
                            if (tempNum.doubleValue() >= 0) {
                                return positivePremiumColor;
                            } else {
                                return negativePremiumColor;
                            }
                        }
                    }
                    return null;
                } catch (CloneNotSupportedException e) {
                    // XXX Auto-generated catch block
                    e.printStackTrace();
                    return null;
                }
            }

            public Paint getItemOutlinePaint(int row, int column) {
                return getItemPaint(row, column);
            }
        };

        if ((dataset1 != null) && (dataset1.getSeries().size() > 0)) {
            subPlot.setDataset(dataset1);
            subPlot.setRenderer(subPlotbarRenderer);
        }

        IncludedTimeLine timeline = null;
        timeline = new IncludedTimeLine(SegmentedTimeline.MINUTE_SEGMENT_SIZE,
                SegmentedTimeline.firstMondayAfter1900(), existedTimeList);
        this.domainAxisDate.setTimeline(timeline);
        int count = totalItemCount / 4;
        if (count <= 0)
            count = 1;
        DateTickUnit dateTickUnit = new DateTickUnit(DateTickUnitType.HOUR, 1);
        this.domainAxisDate.setTickUnit(dateTickUnit);
        this.domainAxisDate.setTickMarkPosition(DateTickMarkPosition.START);
        domainAxisDate.setTickLabelFont(getRangeAxisFont());
        fireRangeChanged(existedTimeList.get(0), existedTimeList.get(existedTimeList.size() - 1));
        mainPlot.getRangeAxis().configure();
        subPlot.getRangeAxis().configure();
        updateHeaderPanel();

    }

    public void clearData() {
        refreshMarkedCurrentDay();
        // Clear Data For Header Panel
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        headerPanel_date.setText(dateFormat.format(markedCurrentDay));

        // Clear Data For Chart Panel
        isStockUnderlying = false;
        isAHFTFuture = false;
        currentUnderlyingChartData = null;
        currentDataMap = null;
        isMouseInChart = false;
        currentSelectedData = null;
        currentSelectedDate = null;
        lastChartData = null;
        underlyingClosePrice = null;
        currentValue2D = null;
        underlyingNominalValue = null;

        mainPlotRange = new Range(0, 1);
        subPlotRange = new Range(0, 1);
        currentUnderlyingCode = "";
        headerPanel_underlyingName.setText("--");
        headerPanel_month.setText("(   /5-Min)");
        currentSpotMonthCode = "";
        currentNextMonthCode = "";
        currentSpotMonthName = "";
        currentNextMonthName = "";
        currentFutureCode = "";
        currentFutureName = "";
        currentUnderlyingRealCode = "";
        currentUnderlyingTradingTimeInfo = null;
        currentFutureTradingTimeInfo = null;

        currentUnderlying_MORNING_OPEN = null;
        currentUnderlying_MORNING_CLOSE = null;
        currentUnderlying_CUTOFF = null;
        currentUnderlying_AFTERNOON_OPEN = null;
        currentUnderlying_AFTERNOON_CLOSE = null;

        currentFuture_MORNING_OPEN = null;
        currentFuture_MORNING_CLOSE = null;
        currentFuture_CUTOFF = null;
        currentFuture_AFTERNOON_OPEN = null;
        currentFuture_AFTERNOON_CLOSE = null;
        currentDeciPlace = 0;
        currentUnderlyingChartData = null;
        headerPanel_underlyingValue.setText("");
        headerPanel_futureValue.setText("");
        headerPanel_volValue.setText("");

        currentUnderlyingDataset = null;
        currentFutureChartData = null;
        currentFutureDataset = null;
        currentDataMap = null;
        wholeDayTimeList.clear();
        mainPlot.setDataset(0, null);
        mainPlot.setDataset(1, null);
        mainPlot.setDataset(2, null);
        subPlot.setDataset(null);

        premMaxValueAbs = 100;

        mainPlotUpper = 1.0;
        mainPlotMark1 = 0.0;
        mainPlotMark2 = 0.0;
        mainPlotMark3 = 0.0;
        mainPlotMark4 = 0.0;
        mainPlotMark5 = 0.0;
        mainPlotLower = 0.0;

        dataset = new TimeSeriesCollection();
        dataset1 = new TimeSeriesCollection();
        dataset2 = new TimeSeriesCollection();
        dataset3 = new TimeSeriesCollection();
        currentNumberFormatter = new NumberValueFormat("#0");

        resumeDefaultAxis();
        redrawChart();
    }

    private void updateHeaderPanel() {

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        Date dateValue = markedCurrentDay;
        if (isMouseInChart) {
            if (currentSelectedDate == null) {
                currentSelectedDate = lastChartDate;
            }
            if (currentSelectedData == null) {
                currentSelectedData = lastChartData;
            }
        } else {
            currentSelectedDate = lastChartDate;
            currentSelectedData = lastChartData;
        }

        if ((currentSelectedDate != null) && (currentSelectedData != null)) {
            dateValue = currentSelectedDate;
        }

        Date currentDate = new Date();
        long currentTime = (currentDate).getTime();
        if (dateValue.getTime() > currentTime) {
            dateValue = currentDate;
        }

        headerPanel_date.setText(sdf.format(dateValue));

        Double underlyingCloseValue = null;
        Double futureCloseValue = null;

        if (currentSelectedData != null) {
            underlyingCloseValue = currentSelectedData.getPrice4Index();
            futureCloseValue = currentSelectedData.getPrice4Future();
        }

        Integer volValue = null;
        if ((dataset3 != null) && (dataset3.getSeriesCount() == 1)) {
            TimeSeries tempSeries = dataset3.getSeries(0);
            List<TimeSeriesDataItem> tempList = tempSeries.getItems();
            for (int i = 0; i < tempList.size(); i++) {
                TimeSeriesDataItem tempItem = tempList.get(i);
                if (tempItem.getPeriod().getStart().equals(currentSelectedDate)) {
                    volValue = (int) Double.parseDouble("" + tempItem.getValue());
                    break;
                }
            }
        }

        if (underlyingCloseValue != null) {
            headerPanel_underlyingValue.setText(currentNumberFormatter.format(underlyingCloseValue));
        } else {
            String text = "";
            if ((currentSelectedDate != null) && (this.currentUnderlying_AFTERNOON_CLOSE != null)
                    && (currentSelectedDate.getTime() >= this.currentUnderlying_AFTERNOON_CLOSE.getTime())) {
                if (lastChartData != null) {
                    if (underlyingClosePrice != null) {
                        text = currentNumberFormatter.format(underlyingClosePrice.doubleValue());
                    }
                }
            }
            headerPanel_underlyingValue.setText(text);
        }

        if (futureCloseValue != null) {
            headerPanel_futureValue.setText(currentNumberFormatter.format(futureCloseValue));
        } else {
            headerPanel_futureValue.setText("");
        }
        if (volValue == null) {
            volValue = 0;
        }
        headerPanel_volValue.setText(volValue + "");

    }

    private Font getRangeAxisFont() {
        Font enFont = new Font("Arial", Font.PLAIN, 11);
        Font cnFont = ResManager.getFont("SingleChartPanel.cnFont");
        if (ResManager.getLanguage() == ResManager.ENG) {
            return enFont;
        } else {
            return cnFont;
        }
    }

    private void fireRangeChanged(Date newChartVisibleStart, Date newChartVisibleEnd) {
        if (newChartVisibleStart == null || newChartVisibleEnd == null)
            return;
        RegularTimePeriod start = ETChartUtil.convertDateToDayTime(newChartVisibleStart);
        RegularTimePeriod end = ETChartUtil.convertDateToDayTime(newChartVisibleEnd);
        if (start == null || end == null)
            return;
        if (start.getFirstMillisecond() >= end.getFirstMillisecond())
            return;
        this.domainAxisDate.setRange(start.getStart(), end.getEnd());

    }

    private void refreshTradingHour() {

        String key = null;
        currentUnderlyingTradingTimeInfo = null;
        currentFutureTradingTimeInfo = null;
        wholeDayTimeList.clear();
        if (currentUnderlyingRealCode != null) {
            if (isStockUnderlying) {
                key = StaticDataController.TRADING_TIME_TYPE_FOR_STOCK + "." + currentUnderlyingCode;
            } else {
                key = StaticDataController.TRADING_TIME_TYPE_FOR_INDEX + "." + currentUnderlyingCode;
            }
            currentUnderlyingTradingTimeInfo = StaticDataController.getTradingTime(key);
        }

        if ((currentFutureCode != null) && (!currentFutureCode.equals(""))) {
            key = StaticDataController.TRADING_TIME_TYPE_FOR_FUTURE + "." + currentFutureCode;
            currentFutureTradingTimeInfo = StaticDataController.getTradingTime(key);
        }

        if (currentUnderlyingTradingTimeInfo != null) {
            currentUnderlying_MORNING_OPEN = stringToDate(currentUnderlyingTradingTimeInfo.getAmOpen());
            currentUnderlying_MORNING_CLOSE = stringToDate(currentUnderlyingTradingTimeInfo.getAmClose());
            currentUnderlying_CUTOFF = stringToDate(currentUnderlyingTradingTimeInfo.getCutOff());
            currentUnderlying_AFTERNOON_OPEN = stringToDate(currentUnderlyingTradingTimeInfo.getPmOpen());
            currentUnderlying_AFTERNOON_CLOSE = stringToDate(currentUnderlyingTradingTimeInfo.getPmClose());
        }

        if (currentFutureTradingTimeInfo != null) {
            currentFuture_MORNING_OPEN = stringToDate(currentFutureTradingTimeInfo.getAmOpen());
            currentFuture_MORNING_CLOSE = stringToDate(currentFutureTradingTimeInfo.getAmClose());
            currentFuture_CUTOFF = stringToDate(currentFutureTradingTimeInfo.getCutOff());
            currentFuture_AFTERNOON_OPEN = stringToDate(currentFutureTradingTimeInfo.getPmOpen());
            currentFuture_AFTERNOON_CLOSE = stringToDate(currentFutureTradingTimeInfo.getPmClose());
            // Update Whole Day Time List
            long dateToLong = currentFuture_MORNING_OPEN.getTime() + 300000;
            while (dateToLong <= currentFuture_AFTERNOON_CLOSE.getTime()) {
                if ((currentFuture_MORNING_CLOSE != null) && (currentFuture_AFTERNOON_OPEN != null)) {
                    if ((dateToLong <= currentFuture_MORNING_CLOSE.getTime())
                            || (dateToLong > currentFuture_AFTERNOON_OPEN.getTime()))
                        wholeDayTimeList.add(new Date(dateToLong));
                } else {
                    wholeDayTimeList.add(new Date(dateToLong));
                }
                dateToLong += 300000;
            }
        }
    }

    private void refreshTimeList() {
        refreshMarkedCurrentDay();
        List<Date> timeList = new ArrayList<Date>();
        timeList.clear();
        timeKeyList.clear();
        SimpleDateFormat sdf = ETChartUtil.getDateFormat_GMT8("yyyyMMddHHmm");// 201405071615
        Calendar currentCalendar = Calendar.getInstance();
        currentCalendar.setTime(markedCurrentDay);

        Calendar morningOpenCalendar = Calendar.getInstance();
        Calendar morningCloseCalendar = Calendar.getInstance();
        Calendar afternoonOpenCalendar = Calendar.getInstance();
        Calendar afternoonCloseCalendar = Calendar.getInstance();

        if ((currentFuture_MORNING_OPEN == null) || (currentFuture_AFTERNOON_CLOSE == null)) {
            return;
        }
        morningOpenCalendar.setTime(currentFuture_MORNING_OPEN);
        afternoonCloseCalendar.setTime(currentFuture_AFTERNOON_CLOSE);

        if ((currentFuture_MORNING_CLOSE != null) && (currentFuture_AFTERNOON_OPEN != null)) {
            morningCloseCalendar.setTime(currentFuture_MORNING_CLOSE);
            afternoonOpenCalendar.setTime(currentFuture_AFTERNOON_OPEN);
            Date startDate = currentFuture_MORNING_OPEN;
            Date endDate = currentFuture_MORNING_CLOSE;
            if ((currentCalendar.before(morningOpenCalendar)) || (currentCalendar.equals(morningOpenCalendar))) {
            } else if (currentCalendar.after(morningOpenCalendar)
                    && (currentCalendar.before(morningCloseCalendar) || currentCalendar.equals(morningCloseCalendar))) {
                endDate = currentCalendar.getTime();
                timeList.add(startDate);
                for (long dateToLong = startDate.getTime(); dateToLong < endDate.getTime();) {
                    dateToLong += 300000;
                    timeList.add(new Date(dateToLong));

                }
            } else if (currentCalendar.after(morningCloseCalendar) && ((currentCalendar.before(afternoonOpenCalendar)))) {
                timeList.add(startDate);
                for (long dateToLong = startDate.getTime(); dateToLong < endDate.getTime();) {
                    dateToLong += 300000;
                    timeList.add(new Date(dateToLong));
                }
            } else if (currentCalendar.equals(afternoonOpenCalendar)) {
                timeList.add(startDate);
                for (long dateToLong = startDate.getTime(); dateToLong <= endDate.getTime();) {
                    dateToLong += 300000;
                    timeList.add(new Date(dateToLong));
                }
                timeList.add(currentFuture_AFTERNOON_OPEN);
            }

            else if ((currentCalendar.before(afternoonCloseCalendar) || (currentCalendar.equals(afternoonCloseCalendar)))
                    && currentCalendar.after(afternoonOpenCalendar)) {
                timeList.add(startDate);
                for (long dateToLong = startDate.getTime(); dateToLong < endDate.getTime();) {
                    dateToLong += 300000;
                    timeList.add(new Date(dateToLong));
                }
                startDate = currentFuture_AFTERNOON_OPEN;
                endDate = currentCalendar.getTime();
                for (long dateToLong = startDate.getTime(); dateToLong < endDate.getTime();) {
                    dateToLong += 300000;
                    timeList.add(new Date(dateToLong));
                }
            } else if (currentCalendar.after(afternoonCloseCalendar)) {
                timeList.add(startDate);
                for (long dateToLong = startDate.getTime(); dateToLong < endDate.getTime();) {
                    dateToLong += 300000;
                    timeList.add(new Date(dateToLong));
                }
                startDate = currentFuture_AFTERNOON_OPEN;
                endDate = currentFuture_AFTERNOON_CLOSE;
                for (long dateToLong = startDate.getTime(); dateToLong < endDate.getTime();) {
                    dateToLong += 300000;
                    timeList.add(new Date(dateToLong));
                }
            }
        } else {
            Date startDate = currentFuture_MORNING_OPEN;
            Date endDate = currentFuture_AFTERNOON_CLOSE;
            if (currentCalendar.before(afternoonCloseCalendar)) {
                endDate = currentCalendar.getTime();
            }
            timeList.add(new Date(startDate.getTime() - 300000));
            timeList.add(startDate);
            for (long dateToLong = startDate.getTime(); dateToLong < endDate.getTime();) {
                dateToLong += 300000;
                timeList.add(new Date(dateToLong));
            }
        }

        for (int i = 0; i < timeList.size(); i++) {
            timeKeyList.add(sdf.format(timeList.get(i)));
        }
    }

    private Date stringToDate(String str) {
        if (str == null) {
            return null;
        } else {
            if ((str.length() != 3) && (str.length() != 4)) {
                return null;
            }
            if (str.length() == 3) {
                str = "0" + str;
            }
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("HHmm");
                Date hour_Min = sdf.parse(str);
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(currentTradingDay);
                calendar.setTimeZone(IQClient.timeZone_GMT8);
                Date result = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1,
                                                       calendar.get(Calendar.DAY_OF_MONTH), hour_Min.getHours(),
                                                       hour_Min.getMinutes());
                return result;
            } catch (ParseException e) {
                e.printStackTrace();
                return null;
            }
        }
    }

    private void refreshDeci() {
        String currentDeci = StaticDataController.getDeci(currentUnderlyingCode);
        currentDeciPlace = 0;
        if (currentUnderlyingCode == null || currentUnderlyingCode.equals("HSI") || currentUnderlyingCode.equals("HHI")) {
            currentDeciPlace = 2;
        }
        String numFormat = "#0";
        if ((currentDeci != null) && (!currentDeci.equals(""))) {
            currentDeciPlace = Integer.parseInt(currentDeci);
            if (currentDeciPlace > 0) {
                numFormat += ".";
            }
            for (int g = 0; g < currentDeciPlace; g++) {
                numFormat += "0";
            }
        }
        currentNumberFormatter = new NumberValueFormat(numFormat);
        ((NumberAxis) mainPlot.getRangeAxis()).setNumberFormatOverride(currentNumberFormatter);
        ((NumberAxis) subPlot.getRangeAxis()).setNumberFormatOverride(currentNumberFormatter);
    }

    private DefaultHighLowDataset initDataset(ChartMainMap chartMainMap) {
        DefaultHighLowDataset dataset = null;
        if (chartMainMap == null) {
            return null;
        }
        Map<String, ChartMainStruct> itemsTimeValueMap = chartMainMap.getMap();
        if (itemsTimeValueMap != null && itemsTimeValueMap.size() > 0) {
            try {
                Set<String> keyItems = itemsTimeValueMap.keySet();
                int size = keyItems.size();
                double[] adList = new double[size];
                double[] ad1List = new double[size];
                double[] ad2List = new double[size];
                double[] ad3List = new double[size];
                double[] ad4List = new double[size];
                Date[] adateList = new Date[size];
                int position = 0;
                int viewType = 0;
                int c = 0;
                for (Entry<String, ChartMainStruct> entry : itemsTimeValueMap.entrySet()) {
                    try {
                        if (position > size)
                            break;
                        if (viewType == 0) {// normal
                            ChartMainStruct itemValue = null;
                            itemValue = entry.getValue();// itemsTimeValueMap.get(s);
                            if (itemValue != null) {
                                if (itemValue.getOpen().equals(0d) || itemValue.getHigh().equals(0d)
                                        || itemValue.getLow().equals(0d) || itemValue.getClose().equals(0d)) {
                                    c++;
                                    continue;
                                }

                                Calendar calendar = Calendar.getInstance();
                                calendar.clear();
                                calendar.setTimeZone(IQClient.timeZone_GMT8);
                                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmm");
                                calendar.setTime(sdf.parse(entry.getKey()));
                                adateList[position] = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar
                                        .get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH), calendar
                                        .get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));
                                adList[position] = itemValue.getHigh();
                                ad1List[position] = itemValue.getLow();
                                ad2List[position] = itemValue.getOpen();
                                ad3List[position] = itemValue.getClose();
                                if (itemValue.getVolume() != null) {
                                    ad4List[position] = itemValue.getVolume().doubleValue();
                                }
                            }
                        }
                        if (viewType == 4) {// quarter

                        }
                        position++;
                    } catch (Exception e) {
                        // e.printStackTrace();
                    }
                }
                if (adateList.length > 0) {
                    if (c > 0 && size >= c) {
                        Date[] numLst5 = new Date[size - c];
                        if (numLst5.length <= 0) {
                            dataset = null;
                        } else {
                            double[] numLst0 = new double[size - c];
                            double[] numLst1 = new double[size - c];
                            double[] numLst2 = new double[size - c];
                            double[] numLst3 = new double[size - c];
                            double[] numLst4 = new double[size - c];
                            System.arraycopy(adList, 0, numLst0, 0, size - c);
                            System.arraycopy(ad1List, 0, numLst1, 0, size - c);
                            System.arraycopy(ad2List, 0, numLst2, 0, size - c);
                            System.arraycopy(ad3List, 0, numLst3, 0, size - c);
                            System.arraycopy(ad4List, 0, numLst4, 0, size - c);
                            System.arraycopy(adateList, 0, numLst5, 0, size - c);
                            dataset = new DefaultHighLowDataset("EtChartSeries", numLst5, numLst0, numLst1, numLst2,
                                    numLst3, numLst4);
                        }
                    } else {
                        dataset = new DefaultHighLowDataset("EtChartSeries", adateList, adList, ad1List, ad2List,
                                ad3List, ad4List);
                    }
                }
            } catch (Exception e) {

            }
        }

        return dataset;
    }

    private TimeSeriesCollection getTimeSeriesCollection4Vol(ChartData chartData) {
        if (chartData == null) {
            return null;
        }
        List<Date> tempList = new ArrayList<Date>();
        tempList.clear();
        Map<String, ChartTIMap> chartTIMap = null;
        TimeSeriesCollection result = new TimeSeriesCollection();
        Set<String> tiSet = new HashSet<String>();
        tiSet.add("Vol");
        com.etnet.ti.TiChandler.TiHnaler(false, chartData, tiSet);
        chartTIMap = chartData.getWholeTiMap();
        Map<Date, Double> resultMap1 = new HashMap<Date, Double>();
        SimpleDateFormat sdf2 = new SimpleDateFormat("yyyyMMddHHmm");
        Calendar calendartemp = Calendar.getInstance();

        ChartTIMap tiLineData = chartTIMap.get("Vol");
        if (tiLineData == null)
            return null;
        Map<String, TILineMap> tiLineMap = tiLineData.getChartTiMap();
        if ((tiLineMap == null) || (tiLineMap.get("Vol") == null)) {
            return null;
        }
        Map<String, TiPointStruct> tiLinePointMap = tiLineMap.get("Vol").getTiLineMap();

        Iterator<String> tiLinePoint = tiLinePointMap.keySet().iterator();
        while (tiLinePoint.hasNext()) {
            try {
                String tiLinePointDate = tiLinePoint.next();
                calendartemp.setTime(sdf2.parse(tiLinePointDate));
                if (tiLinePointMap.get(tiLinePointDate).getValue() != null) {
                    resultMap1.put(sdf2.parse(tiLinePointDate), tiLinePointMap.get(tiLinePointDate).getValue());
                }
            } catch (Exception e) {
                // return null;
            }
        }
        result.addSeries(ETChartUtil.createSingleTimeSeries("", resultMap1));
        return result;
    }

    private void resumeDefaultAxis() {
        refreshMarkedCurrentDay();

        // Create Default DomainAxisDate
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(markedCurrentDay);
        Date startDate = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1,
                                                  calendar.get(Calendar.DAY_OF_MONTH), 9, 15);
        Date endDate = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar
                .get(Calendar.DAY_OF_MONTH), 16, 15);
        if (this.isAHFTFuture) {
            startDate = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1,
                                                 calendar.get(Calendar.DAY_OF_MONTH), 17, 00);
            endDate = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar
                    .get(Calendar.DAY_OF_MONTH), 23, 00);
        }
        List<Date> timeList = new ArrayList<Date>();
        long dateToLong = startDate.getTime();
        while (dateToLong <= endDate.getTime()) {
            timeList.add(new Date(dateToLong));
            dateToLong += 300000;
        }
        DateTickUnit dateTickUnit = new DateTickUnit(DateTickUnitType.HOUR, 1);
        this.domainAxisDate.setTickUnit(dateTickUnit);
        this.domainAxisDate.setTickMarkPosition(DateTickMarkPosition.START);
        domainAxisDate.setTickLabelFont(getRangeAxisFont());
        this.domainAxisDate.setRange(startDate, endDate);

        ((NumberAxis) mainPlot.getRangeAxis()).setNumberFormatOverride(new NumberValueFormat("#0.00"));
        ((NumberAxis) subPlot.getRangeAxis()).setNumberFormatOverride(new NumberValueFormat("#0.00"));
        redrawChart();
    }

    private void refreshMarkedCurrentDay() {
        long currTime = (new Date()).getTime();
        if (currTime > currentTradingDay.getTime() + 86400000) {
            currTime = currentTradingDay.getTime() + 86400000 - 1;
        }
        markedCurrentDay = new Date(currTime);
    }

    private void chartMouseMoved(MouseEvent e) {
        if ((currentDataMap == null) || (currentDataMap.size() == 0)) {
            return;
        }
        Object[] plotAndArea = getPlotAndAreaUnderPoint(e.getPoint());
        if (plotAndArea == null) {
            return;
        }
        if (!(plotAndArea[0] instanceof XYPlot)) {
            return;
        }
        isMouseInChart = true;
        XYPlot plot = (XYPlot) plotAndArea[0];
        Rectangle2D plotArea = (Rectangle2D) plotAndArea[1];
        ValueAxis domainAxis = plot.getDomainAxis();
        RectangleEdge domainAxisEdge = plot.getDomainAxisEdge();
        if (!plotArea.contains(e.getPoint())) {
            return;
        }
        Point2D point2D = chartPanel.translateScreenToJava2D(new Point(e.getX(), e.getY()));
        double curX = domainAxis.java2DToValue(point2D.getX(), plotArea, domainAxisEdge);

        long l = (long) curX;
        Iterator tempIt = currentDataMap.keySet().iterator();
        ArrayList<Long> tempList = new ArrayList<Long>();
        SimpleDateFormat sdf = ETChartUtil.getDateFormat_GMT8("yyyyMMddHHmm");
        tempList.clear();
        while (tempIt.hasNext()) {
            try {
                Date tempDate = sdf.parse("" + tempIt.next());
                tempList.add(tempDate.getTime());
            } catch (ParseException e1) {
                e1.printStackTrace();
            }
        }
        Collections.sort(tempList);
        long dateTime = tempList.get(0);
        int selectedIndex = 0;
        Date maximumDate = null;
        for (int i = 0; i < tempList.size(); i++) {
            Date tempDate = new Date(tempList.get(i));
            String temp = sdf.format(tempDate);
            FurtureChart5Min tempData = currentDataMap.get(temp);
            if (tempData != null) {
                if (l > tempDate.getTime()) {
                    dateTime = tempList.get(i);
                    selectedIndex = i;
                }
                maximumDate = tempDate;
            }
        }

        if (selectedIndex <= 0) {
            return;
        }

        if (selectedIndex < tempList.size() - 1) {
            Date nextDate = new Date(tempList.get(selectedIndex + 1));
            Date selectedDate = new Date(tempList.get(selectedIndex + 1));
            String temp = sdf.format(nextDate);
            FurtureChart5Min tempData = currentDataMap.get(temp);
            if (tempData != null) {
                double nextX = nextDate.getTime();
                double preX = selectedDate.getTime();
                if (nextX - curX < curX - preX) {
                    selectedIndex += 1;
                }
            }
        }

        Date tempDate = new Date(tempList.get(selectedIndex));
        String temp = sdf.format(tempDate);
        FurtureChart5Min tempData = currentDataMap.get(temp);
        currentSelectedData = tempData;
        currentSelectedDate = tempDate;

        this.updateHeaderPanel();
        if (maximumDate != null) {
            if ((long) curX > maximumDate.getTime()) {
                curX = maximumDate.getTime();
            }

            currentValue2D = domainAxis.valueToJava2D(Double.parseDouble("" + tempDate.getTime()), plotArea,
                                                      domainAxisEdge);
            currentValue2D = Math.rint(currentValue2D);
            mainPlot.notifyListeners(new PlotChangeEvent(mainPlot));
            subPlot.notifyListeners(new PlotChangeEvent(subPlot));

        }

        return;
    }

    private Object[] getPlotAndAreaUnderPoint(Point point) {
        PlotRenderingInfo plotRenderingInfo = this.chartPanel.getChartRenderingInfo().getPlotInfo();
        if (!plotRenderingInfo.getDataArea().contains(point)) {
            return null;
        }
        Object[] result = new Object[2];

        int subPlotIndex = plotRenderingInfo.getSubplotIndex(point);
        if (subPlotIndex == -1) {
            result[0] = this.combinePlot;
            result[1] = plotRenderingInfo.getDataArea();
            return result;
        }
        result[0] = this.combinePlot.getSubplots().get(subPlotIndex);
        result[1] = plotRenderingInfo.getSubplotInfo(subPlotIndex).getDataArea();
        return result;
    }

}