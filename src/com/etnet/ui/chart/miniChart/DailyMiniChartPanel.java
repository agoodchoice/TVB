package com.etnet.ui.chart.miniChart;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseMotionListener;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import java.util.Map.Entry;

import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.AxisLocation;
import org.jfree.chart.axis.AxisSpace;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.DateTick;
import org.jfree.chart.axis.DateTickMarkPosition;
import org.jfree.chart.axis.DateTickUnit;
import org.jfree.chart.axis.DateTickUnitType;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.NumberTickUnit;
import org.jfree.chart.axis.SegmentedTimeline;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.event.PlotChangeEvent;
import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.CandlestickRenderer;
import org.jfree.chart.renderer.xy.ETCandlestickRenderer;
import org.jfree.chart.renderer.xy.ETXYBarRenderer;
import org.jfree.chart.renderer.xy.StandardXYItemRenderer;
import org.jfree.data.time.Day;
import org.jfree.data.time.RegularTimePeriod;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.time.TimeSeriesDataItem;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.date.DateUtilities;
import org.jfree.ui.RectangleEdge;
import org.jfree.ui.TextAnchor;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.network.Sender;
import com.etnet.network.http.HTTPConnectController.ReqTypeOfChart;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainStruct;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartTIMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.TILineMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.tilinestruct.TiPointStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.ETChartVisibleRangeModel;
import com.etnet.ui.chart.FixableUnitNumberAxis;
import com.etnet.ui.chart.IncludedTimeLine;
import com.etnet.ui.chart.NumberValueFormat;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;

public class DailyMiniChartPanel extends Screen {
    private JPanel topPanel = new JPanel();
    private IQLabel topPanel_title = new IQLabel();

    private JPanel headerPanel = new JPanel();
    private IQLabel headerPanel_date = new IQLabel();
    private IQLabel headerPanel_open = new IQLabel();
    private IQLabel headerPanel_openValue = new IQLabel();
    private IQLabel headerPanel_high = new IQLabel();
    private IQLabel headerPanel_highValue = new IQLabel();
    private IQLabel headerPanel_low = new IQLabel();
    private IQLabel headerPanel_lowValue = new IQLabel();
    private IQLabel headerPanel_close = new IQLabel();
    private IQLabel headerPanel_closeValue = new IQLabel();

    private DateAxis domainAxisDate = null;
    private ETCombinedDomainXYPlot combinePlot = null;
    private JFreeChart chart = null;
    private ChartPanel chartPanel = null;
    private DefaultHighLowDataset dataset = null;

    static DecimalFormat mainPlotNumberFormat = new DecimalFormat("#0.00");
    static DecimalFormat subPlotNumberFormat = new DecimalFormat("#,##0");

    private Color volUpColor = new Color(204, 0, 0);
    private Color volDownColor = new Color(0, 0, 153);
    private Color mainPlotUpColor = new Color(204, 0, 0);
    private Color mainPlotDownColor = new Color(0, 0, 153);
    private Color volColor = new Color(255, 0, 0);
    private Color SMAColor = new Color(0, 128, 0);

    private XYPlot mainPlot;
    private XYPlot subPlot;

    private int syn_start = 0;
    private Calendar calendar = Calendar.getInstance();

    private List<Date> axisAllTimeList;
    private String currentCode = "";
    private Double currentValue2D = null;

    private Map<String, ChartTIMap> chartTIMap = null;
    private Screen screen;

    private double maxVolume = 0.0;
    ETChartVisibleRangeModel rModel;

    private boolean bReceiveHttp = false;
    private ChartData chartData = null;
    private boolean bReceiveSS = false;
    private int currentSelectedIndex = -1;

    private TimeSeriesCollection volSeriesCollection = new TimeSeriesCollection();
    private TimeSeriesCollection volSmaSeriesCollection = new TimeSeriesCollection();

    public DailyMiniChartPanel(Screen screen) {
        super();
        this.screen = screen;
        createGUI();
        setColor();
        setFont();
        setText();
        /** add by shine to notify the visible range change and need to config the dAxis's range */
        rModel = new ETChartVisibleRangeModel(10, 61, 0);
        rModel.getScrollBarModel().addChangeListener(new ChangeListener() {

            public void stateChanged(ChangeEvent e) {
                configDAxisRange();
            }
        });
    }

    private void createGUI() {
        double wholePanelHeight = 194d;
        double wholeWidth = 405d;

        // Create topPanel
        topPanel.setLayout(new TableLayout(new double[][] { { 5, TableLayout.FILL, 5 }, { TableLayout.FILL } }));

        topPanel_title.setVerticalAlignment(SwingConstants.CENTER);
        topPanel.add(topPanel_title, "1, 0");
        topPanel.setOpaque(true);
        // /////////////////////////////////////

        // Create headerPanel
        headerPanel.setLayout(new TableLayout(new double[][] {
                { 5, 80d / wholeWidth, 5, 25d / wholeWidth, 5, 60d / wholeWidth, 5, 23d / wholeWidth, 5,
                        60d / wholeWidth, 5, 23d / wholeWidth, 5, 60d / wholeWidth, 5, 23d / wholeWidth, 5,
                        60d / wholeWidth, 5, TableLayout.FILL, 5 }, { TableLayout.FILL } }));
        headerPanel_date.setVerticalAlignment(SwingConstants.CENTER);
        headerPanel_open.setVerticalAlignment(SwingConstants.CENTER);
        headerPanel_openValue.setVerticalAlignment(SwingConstants.CENTER);
        headerPanel_high.setVerticalAlignment(SwingConstants.CENTER);
        headerPanel_highValue.setVerticalAlignment(SwingConstants.CENTER);
        headerPanel_low.setVerticalAlignment(SwingConstants.CENTER);
        headerPanel_lowValue.setVerticalAlignment(SwingConstants.CENTER);
        headerPanel_close.setVerticalAlignment(SwingConstants.CENTER);
        headerPanel_closeValue.setVerticalAlignment(SwingConstants.CENTER);

        headerPanel_open.setText("Op:");
        headerPanel_high.setText("Hi:");
        headerPanel_low.setText("Lo:");
        headerPanel_close.setText("Cl:");

        headerPanel.add(headerPanel_date, "1,0");
        headerPanel.add(headerPanel_open, "3,0");
        headerPanel.add(headerPanel_openValue, "5,0");
        headerPanel.add(headerPanel_high, "7,0");
        headerPanel.add(headerPanel_highValue, "9,0");
        headerPanel.add(headerPanel_low, "11,0");
        headerPanel.add(headerPanel_lowValue, "13,0");
        headerPanel.add(headerPanel_close, "15,0");
        headerPanel.add(headerPanel_closeValue, "17,0");
        // //////////////////

        createChart();
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL },
                { 22d / wholePanelHeight, 20d / wholePanelHeight, TableLayout.FILL } }));
        this.add(topPanel, "0,0");
        this.add(headerPanel, "0,1");
        this.add(chartPanel, "0,2");

    }

    public void setColor() {
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");
        Color titleTextColor = ResManager.getColor("TitleTextColor");
        Color backgroundColor = ResManager.getColor("BackgroundColour");
        Color chartPanelBgColor = ResManager.getColor("DailyMiniChartPanel.BgColor");
        Color gridLineColor = ResManager.getColor("SmallChart.Common.gridlineColor");
        Color gridBorderColor = ResManager.getColor("SmallChart.Common.gridborderColor");
        Color commonTextColor = ResManager.getColor("SmallChart.Common.textColor");
        Color valueTextColor = ResManager.getColor("BidTextColor");
        volColor = ResManager.getColor("DailyMiniChartPanel.volColor");
        SMAColor = ResManager.getColor("DailyMiniChartPanel.SMAColor");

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
        topPanel.setBackground(titleBarBGColor);
        topPanel_title.setForeground(titleTextColor);
        chartPanel.setBackground(chartPanelBgColor);
        if (ResManager.getColor() != ResManager.DARK_COLOR_STYLE) {
            volUpColor = new Color(204, 0, 0);
            volDownColor = new Color(0, 0, 153);
            mainPlotUpColor = new Color(204, 0, 0);
            mainPlotDownColor = new Color(0, 0, 153);
        } else {
            volUpColor = new Color(255, 100, 150);
            volDownColor = new Color(40, 255, 255);
            mainPlotUpColor = new Color(255, 82, 82);
            mainPlotDownColor = new Color(0, 230, 255);
        }
        ((CandlestickRenderer) mainPlot.getRenderer()).setUpPaint(mainPlotUpColor);
        ((CandlestickRenderer) mainPlot.getRenderer()).setDownPaint(mainPlotDownColor);
        headerPanel.setBackground(chartPanelBgColor);
        headerPanel_date.setForeground(commonTextColor);
        headerPanel_open.setForeground(commonTextColor);
        headerPanel_openValue.setForeground(valueTextColor);
        headerPanel_high.setForeground(commonTextColor);
        headerPanel_highValue.setForeground(valueTextColor);
        headerPanel_low.setForeground(commonTextColor);
        headerPanel_lowValue.setForeground(valueTextColor);
        headerPanel_close.setForeground(commonTextColor);
        headerPanel_closeValue.setForeground(valueTextColor);

        redrawChart();

    }

    public void setFont() {
        Font wordFont = new Font("", Font.BOLD, 13);
        Font titleBarSmallFont = ResManager.getFont("TitleBarSmallFont");
        Font xfont = new Font("Arial", Font.PLAIN, 11);
        topPanel_title.setBaseFont(titleBarSmallFont);
        headerPanel_date.setBaseFont(wordFont);
        headerPanel_open.setBaseFont(wordFont);
        headerPanel_openValue.setBaseFont(wordFont);
        headerPanel_high.setBaseFont(wordFont);
        headerPanel_highValue.setBaseFont(wordFont);
        headerPanel_low.setBaseFont(wordFont);
        headerPanel_lowValue.setBaseFont(wordFont);
        headerPanel_close.setBaseFont(wordFont);
        headerPanel_closeValue.setBaseFont(wordFont);
        domainAxisDate.setLabelFont(xfont);
        domainAxisDate.setTickLabelFont(xfont);
        mainPlot.getRangeAxis().setLabelFont(xfont);
        mainPlot.getRangeAxis().setTickLabelFont(xfont);
        subPlot.getRangeAxis().setLabelFont(xfont);
        subPlot.getRangeAxis().setTickLabelFont(xfont);
    }

    public void setText() {
        topPanel_title.setText(ResManager.getText("DailyMiniChartPanel.topPanel_title"));
    }

    public void createChart() {
        domainAxisDate = createDomainAxis();
        NumberAxis rangeAxis = createRangeAxis();
        mainPlot = ETChartUtil.createDailyMiniCandlestickPlot(dataset, domainAxisDate, rangeAxis);
        mainPlot.getRenderer().setBaseToolTipGenerator(null);
        mainPlot.setRangeAxisLocation(AxisLocation.TOP_OR_RIGHT);
        mainPlot.setBackgroundPaint(null);

        subPlot = addNewSubPlot(domainAxisDate);
        this.combinePlot = new ETCombinedDomainXYPlot(domainAxisDate, false);

        this.combinePlot.setMiddledDomainAxis(false);
        this.combinePlot.setGap(15d);
        this.combinePlot.setDomainGridlinesVisible(true);
        this.combinePlot.setRangeGridlinesVisible(true);
        this.combinePlot.add(mainPlot);
        this.combinePlot.add(subPlot);
        this.combinePlot.setOrientation(PlotOrientation.VERTICAL);

        AxisSpace domainSpace = new AxisSpace();
        domainSpace.setLeft(6);
        domainSpace.setRight(26);
        this.combinePlot.setFixedRangeAxisSpace(domainSpace);

        chart = new JFreeChart("", JFreeChart.DEFAULT_TITLE_FONT, this.combinePlot, false);
        chart.setNotify(false);

        chartPanel = new ChartPanel(chart) {
            public void paintComponent(Graphics g) {
                super.paintComponent(g);

                Rectangle2D area = this.getChartRenderingInfo().getPlotInfo().getSubplotInfo(1).getDataArea();
                int xLocation = (int) (area.getX());
                String value = "";
                Long volValued = null;
                Long volSmaValued = null;
                String volText = "";
                String volSmaText = "";

                DefaultHighLowDataset tempDataset = DailyMiniChartPanel.this.dataset;

                if ((chartData != null) && (tempDataset != null)) {
                    TimeSeries volSeries = volSeriesCollection.getSeries("Vol");
                    TimeSeries volSmaSeries = volSmaSeriesCollection.getSeries("VAvg");
                    RegularTimePeriod selectedPeriod = null;

                    if (volSeries != null) {
                        if ((currentSelectedIndex != -1)) {
                            volValued = ((TimeSeries) volSeries).getDataItem(currentSelectedIndex).getValue()
                                    .longValue();
                            selectedPeriod = volSeries.getTimePeriod(currentSelectedIndex);
                        } else {
                        	TimeSeries s =((TimeSeries) volSeries);
                        	int index = tempDataset.getItemCount(0) - 1;
                        	if(s.getItemCount() > index){
                        		volValued =s.getDataItem(index).getValue().longValue();
                        		selectedPeriod = volSeries.getTimePeriod(index);
                        	}
//                            volValued = ((TimeSeries) volSeries).getDataItem(tempDataset.getItemCount(0) - 1)
//                                    .getValue().longValue();
                            
                        }

                    }

                    if (volSmaSeries != null) {
                        if (selectedPeriod != null) {
                            TimeSeriesDataItem tempItem = volSmaSeries.getDataItem(selectedPeriod);
                            if (tempItem != null)
                                volSmaValued = tempItem.getValue().longValue();
                        }
                    }
                }
                if (volValued != null) {
                    DecimalFormat nf4 = new DecimalFormat("##,###");
                    value = nf4.format(volValued);
                    volText = "Vol: " + " " + value;
                } else {
                    volText = "Vol: " + "   ";
                }

                if (volSmaValued != null) {
                    DecimalFormat nf4 = new DecimalFormat("##,###");
                    value = nf4.format(volSmaValued);
                    volSmaText += "5-SMA " + " " + value;
                } else {
                    volSmaText += "5-SMA " + "   ";
                }
                g.setFont(new Font("Arial", Font.PLAIN, 11));
                g.setColor(volColor);
                g.create().drawString(volText, xLocation, (int) area.getY());

                FontMetrics metrics = g.getFontMetrics(g.getFont());
                int strWidth = metrics.stringWidth(volText + "    ");
                g.setColor(SMAColor);
                g.drawString(volSmaText, xLocation + strWidth, (int) area.getY());

                g.setColor(new Color(51, 51, 51));
                g.setXORMode(Color.orange);
                if (currentValue2D != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    PlotRenderingInfo plotRenderingInfo = this.getChartRenderingInfo().getPlotInfo();
                    Line2D line = new Line2D.Double();
                    for (int i = 0; i < plotRenderingInfo.getSubplotCount(); i++) {
                        Rectangle2D tempArea = plotRenderingInfo.getSubplotInfo(i).getDataArea();
                        line.setLine(currentValue2D, tempArea.getMinY(), currentValue2D, tempArea.getMaxY());
                        g2.setClip(tempArea);
                        g2.draw(line);
                    }
                }

            }
        };
        this.chartPanel.setMinimumDrawWidth(10);
        this.chartPanel.setMinimumDrawHeight(10);
        this.chartPanel.setHorizontalAxisTrace(false);

        this.combinePlot.setBackgroundPaint(null);
        chart.setBackgroundPaint(null);
        this.chartPanel.setBackground(null);

        chartPanel.addMouseListener(new HandCursorMouseListener() {
            public void mouseExited(MouseEvent e) {
                currentSelectedIndex = -1;
                updateHeaderPanel();
                currentValue2D = null;
                mainPlot.notifyListeners(new PlotChangeEvent(mainPlot));
                subPlot.notifyListeners(new PlotChangeEvent(subPlot));
            }

            public void mouseClicked(MouseEvent e) {
                String code = screen.getCode();
                Map<Object, Object> paramMap = IQController.getInstance().getParamMap(IQClient.CHART_ID);
                paramMap.put("TIME_INTERVAL", "I100");
                paramMap.put(StaticConst.SCREENPARAM_CODE, code);
                IQController.getInstance().userPressedMenuitem(IQClient.CHART_ID, paramMap);
            }
        });
        MouseMotionListener mouseMotionListener = new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
            }

            public void mouseMoved(MouseEvent e) {
                chartMouseMoved(e);
            }
        };
        chartPanel.addMouseMotionListener(mouseMotionListener);

    }

    private void chartMouseMoved(MouseEvent e) {
        if (this.dataset == null || this.dataset.getItemCount(0) == 0) {
            return;
        }
        Object[] plotAndArea = getPlotAndAreaUnderPoint(e.getPoint());
        if (plotAndArea == null) {
            return;
        }
        if (!(plotAndArea[0] instanceof XYPlot)) {
            return;
        }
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

        currentSelectedIndex = closeTimeIndexInDataset(l);
        if (currentSelectedIndex < dataset.getItemCount(0) - 1) {
            double nextX = domainAxis.valueToJava2D(dataset.getXValue(0, currentSelectedIndex + 1), plotArea,
                                                    domainAxisEdge);
            double preX = domainAxis
                    .valueToJava2D(dataset.getXValue(0, currentSelectedIndex), plotArea, domainAxisEdge);
            if (nextX - e.getX() < e.getX() - preX) {
                currentSelectedIndex = currentSelectedIndex + 1;
            }
        }
        this.updateHeaderPanel();
        TimeSeries volSeries = volSeriesCollection.getSeries("Vol");
        if (volSeries != null)
            currentValue2D = domainAxis.valueToJava2D(volSeries.getTimePeriod(currentSelectedIndex)
                    .getFirstMillisecond(), plotArea, domainAxisEdge);
        currentValue2D = Math.rint(currentValue2D);
        mainPlot.notifyListeners(new PlotChangeEvent(mainPlot));
        subPlot.notifyListeners(new PlotChangeEvent(subPlot));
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

    private int closeTimeIndexInDataset(long time) {
        Date date = new Date(time);
        int result = indexOfDayInDataset(date, (DefaultHighLowDataset) this.dataset);
        if (result == -1) {
            if (this.dataset.getXValue(0, 0) > date.getTime()) {
                return 0;
            }
            return this.dataset.getItemCount(0) - 1;
        }
        return result;
    }

    private int indexOfDayInDataset(Date date, DefaultHighLowDataset hlDataset) {
        int i = 0;
        while (i < hlDataset.getItemCount(0)) {
            if (ETChartUtil.isSameDay(hlDataset.getXDate(0, i), date))
                return i;
            i++;

        }

        return -1;
    }

    public XYPlot addNewSubPlot(ValueAxis domainAxisDate) {
        FixableUnitNumberAxis rangeAxis = new FixableUnitNumberAxis();
        rangeAxis.setFixedUnitCount(2);
        rangeAxis.setNumberFormatOverride(new NumberValueFormat("#0M"));
        rangeAxis.setAutoRangeIncludesZero(false);

        XYPlot subplot = ETChartUtil.createLinePlot(null, domainAxisDate, rangeAxis);
        subplot.setBackgroundPaint(null);
        subplot.setRangeAxisLocation(AxisLocation.TOP_OR_RIGHT);
        return subplot;
    }

    @Override
    // Update policy: Only HTTP data has been received, chart will be drawn. Otherwise, skip this SD3 data.
    // When HttpData comes, bReceiveHttp will set to true; Moreover,in subsribe(), bReceiveHttp will be set to false;
    // Modified the policy by Rocky
    public void update(DataStruct dataStruct) {
        if (dataStruct == null || !(dataStruct instanceof QuoteQueue)) {
            return;
        }
        QuoteQueue value = (QuoteQueue) dataStruct;

        String stkCode = screen.getCode();
        ReqTypeOfChart chartType = CommandController.getChartType(stkCode);
        String chartField = CommandController.convertToNewChartField("I10030", chartType);

        Object fieldStruct = value.getStruct(0).getFieldValueMap().get(chartField);

        if (!(fieldStruct instanceof ChartData)) {
            return;
        }
        ChartData tempChartData = (ChartData) fieldStruct;
        tempChartData = ChartData.filterChartDatabyCalendarDay(60, tempChartData);
        String stockCode = tempChartData.getStockStock();

        // If the stock is not same as the current stock code, it will end the function
        if (!stockCode.equals(screen.getCode())) {
            return;
        }
        this.chartData = tempChartData;

        if (this.chartData.isHttpDataReady()) {
            refresh(this.chartData);
        }
    }

    public void refresh(ChartData chartData) {
        DefaultHighLowDataset dataset = buildOHLCDataset(null, chartData.getMainMap(), 0);
        if (dataset == null) {
            return;
        }
        setRange(dataset);
        this.dataset = dataset;
        rModel.setRealTotal(dataset != null ? dataset.getItemCount(0) : 0);
        // when total count < miniVisibleCount, may not notify event to config dAxis's range
        if (dataset != null && dataset.getItemCount(0) <= rModel.getMinimumVisibleCount()) {
            configDAxisRange();
        }

        TimeSeriesCollection mainChartDate = new TimeSeriesCollection();
        mainChartDate.addSeries(ETChartUtil.createTimeSeries("", dataset));

        if (mainChartDate != null) {
            mainPlot.setRenderer(0, ETChartUtil.createCandlestickRenderer());
            mainPlot.setDataset(0, dataset);
            mainPlot.getRenderer().setBaseToolTipGenerator(null);
            mainPlot.getRenderer().setURLGenerator(null);
            setValueAxis(); // Added by Kenneth in a4
            ((ETCandlestickRenderer) mainPlot.getRenderer()).setFixedMaxStickWidth(25);

            ((CandlestickRenderer) mainPlot.getRenderer()).setUpPaint(mainPlotUpColor);
            ((CandlestickRenderer) mainPlot.getRenderer()).setDownPaint(mainPlotDownColor);
            ((CandlestickRenderer) mainPlot.getRenderer()).setAutoWidthMethod(CandlestickRenderer.WIDTHMETHOD_SMALLEST);

            final DefaultHighLowDataset dataset2 = dataset;
            ETXYBarRenderer barRenderer = new ETXYBarRenderer() {
                private static final long serialVersionUID = 1L;

                public Paint getItemPaint(int row, int column) {
                    if (dataset2 != null && dataset2.getItemCount(0) > column) {
                        if (dataset2.getCloseValue(0, column) >= dataset2.getOpenValue(0, column)) {
                            return volUpColor;
                        }
                    }
                    return volDownColor;
                }

                public Paint getItemOutlinePaint(int row, int column) {
                    return getItemPaint(row, column);
                }
            };

            barRenderer.setMaxBarWidth(25);
            barRenderer.setDrawBarOutline(true);
            barRenderer.setMargin(0.4);

            getTimeSeriesCollection4Vol(chartData);
            subPlot.setDataset(0, volSeriesCollection);
            setNumberAxisFormat(((NumberAxis) subPlot.getRangeAxis()), maxVolume);
            subPlot.setRenderer(0, barRenderer);
            subPlot.mapDatasetToRangeAxis(0, 0);

            subPlot.setDataset(1, volSmaSeriesCollection);
            subPlot.setRenderer(1, new StandardXYItemRenderer() {
                public Paint getItemPaint(int row, int column) {
                    return new Color(0, 128, 0);
                }
            });
            subPlot.mapDatasetToRangeAxis(1, 0);

        }
        updateHeaderPanel();

        redrawChart();

    }

    public DefaultHighLowDataset buildOHLCDataset(DefaultHighLowDataset dataset, ChartMainMap chartMainMap, int viewType) {
        if (chartMainMap != null) {
            try {
                Map<String, ChartMainStruct> itemsTimeValueMap = chartMainMap.getMap();
                if (itemsTimeValueMap != null && itemsTimeValueMap.size() > 0) {
                    calendar.setTimeZone(IQClient.timeZone_GMT8);
                    SimpleDateFormat sdf;
                    sdf = new SimpleDateFormat("yyyyMMdd");
                    return initDataset(dataset, itemsTimeValueMap, sdf, viewType);
                }
            } catch (Exception e) {
                e.printStackTrace();

            }
        }
        return null;
    }

    private DefaultHighLowDataset initDataset(DefaultHighLowDataset dataset,
            Map<String, ChartMainStruct> itemsTimeValueMap, SimpleDateFormat sdf, int viewType) {
        try {
            Set<String> keyItems = itemsTimeValueMap.keySet();
            int size = keyItems.size();
            syn_start = size;
            double[] adList = new double[size];
            double[] ad1List = new double[size];
            double[] ad2List = new double[size];
            double[] ad3List = new double[size];
            double[] ad4List = new double[size];
            Date[] adateList = new Date[size];
            int position = 0;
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
                            calendar.clear();
                            calendar.setTime(sdf.parse(entry.getKey()));
                            adateList[position] = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar
                                    .get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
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
                    dataset = new DefaultHighLowDataset("EtChartSeries", adateList, adList, ad1List, ad2List, ad3List,
                            ad4List);
                }
            }
        } catch (Exception e) {

        }
        return dataset;
    }

    private void setRange(DefaultHighLowDataset dataset) {
        this.combinePlot.getMainPlot().setDataset(dataset);
        if (dataset != null) {
            int totalItemCount = dataset.getItemCount(0);
            int startIndex = 0;
            List<Date> existedTimeList = new ArrayList<Date>(totalItemCount - startIndex + 1);
            for (int i = startIndex; i < totalItemCount; i++) {
                existedTimeList.add(dataset.getXDate(0, i));
            }
            this.axisAllTimeList = existedTimeList;

            IncludedTimeLine timeline = new IncludedTimeLine(SegmentedTimeline.DAY_SEGMENT_SIZE, SegmentedTimeline
                    .firstMondayAfter1900(), existedTimeList);
            this.domainAxisDate.setTimeline(timeline);
            setRange(dataset, startIndex);
        }

    }

    public void setRange(DefaultHighLowDataset dataset, int visibleStart) {
        int totalCount = dataset.getItemCount(0) - 1;

        Date visibleStartValue = dataset.getXDate(0, visibleStart);
        Date visibleEndValue = dataset.getXDate(0, totalCount);

        RegularTimePeriod startCovert = ETChartUtil.convertDateToDayTime(visibleStartValue);
        RegularTimePeriod endCovert = ETChartUtil.convertDateToDayTime(visibleEndValue);

        if (startCovert == null || endCovert == null) {
            this.chartPanel.getChart().setNotify(true);
            return;
        }
        SegmentedTimeline timeline = (SegmentedTimeline) this.domainAxisDate.getTimeline();
        long unitValueLength = timeline.getSegmentSize();
        long start = startCovert.getStart().getTime();
        long end = endCovert.getEnd().getTime();
        long startValue = timeline.toMillisecond(timeline.toTimelineValue(start) - (long) (0.8 * unitValueLength));
        long endValue = timeline.toMillisecond(timeline.toTimelineValue(end) + (long) (0.8 * unitValueLength));
        this.domainAxisDate.setRange(startValue, endValue);

        if (this.combinePlot.getMainPlot().getRangeAxis(0) != null) {
            this.combinePlot.getMainPlot().getRangeAxis(0).configure();
        }
    }

    public String getCurrentCode() {
        return currentCode;
    }

    public void setCurrentCode(String currentCode) {
        this.currentCode = currentCode;
    }

    public void clearData() {
        // Clear Data For Header Panel
        headerPanel_openValue.setText("");
        headerPanel_highValue.setText("");
        headerPanel_lowValue.setText("");
        headerPanel_closeValue.setText("");
        headerPanel_date.setText("");
        // chartData.getMainMap().
        // chartData.getMainMap().getMap().clear();

        this.dataset = null;
        this.chartData = null;

        this.bReceiveHttp = false;
        this.bReceiveSS = false;

        // Clear Data For Chart Panel
        mainPlot.setDataset(null);
        // mainPlot.setRenderer(null);
        subPlot.setDataset(null);
        subPlot.setDataset(1, null);
        // subPlot.setRenderer(null);
        maxVolume = 0.0;
        currentValue2D = null;
        // rangeAxis.setTickUnit(NumberAxis.DEFAULT_TICK_UNIT);
        ((NumberAxis) mainPlot.getRangeAxis()).setTickUnit(NumberAxis.DEFAULT_TICK_UNIT);
        redrawChart();
    }

    private DateAxis createDomainAxis() {
        // Copy From ETChartUtil.createDomainAxis()
        DateAxis rangeAxisDate = new DateAxis(null, IQClient.timeZone_GMT8, Locale.getDefault()) {
            protected List refreshTicksHorizontal(Graphics2D g2, Rectangle2D dataArea, RectangleEdge edge) {
                if (axisAllTimeList == null || axisAllTimeList.isEmpty()) {
                    return super.refreshTicksHorizontal(g2, dataArea, edge);
                } else {
                    ArrayList result = new ArrayList();
                    SimpleDateFormat timeFormat = new SimpleDateFormat("dd/MM");
                    for (int i = axisAllTimeList.size() - 1; i >= 0; i -= 5) {
                        result.add(new DateTick(axisAllTimeList.get(i), timeFormat.format(axisAllTimeList.get(i)),
                                TextAnchor.TOP_CENTER, TextAnchor.CENTER, 0.0));
                    }
                    if (axisAllTimeList.size() == 30) {
                        result.add(new DateTick(axisAllTimeList.get(0), timeFormat.format(axisAllTimeList.get(0)),
                                TextAnchor.TOP_CENTER, TextAnchor.CENTER, 0.0));
                    }

                    return result;
                }
            }
        };
        rangeAxisDate.setAutoRange(true);

        rangeAxisDate.setAutoTickUnitSelection(false);

        rangeAxisDate.setTickMarkPosition(DateTickMarkPosition.START);

        rangeAxisDate.setStandardTickUnits(DateAxis.createStandardDateTickUnits());

        rangeAxisDate.setTickUnit(new DateTickUnit(DateTickUnitType.DAY, 10), true, false);
        rangeAxisDate.setDateFormatOverride(getDateFormat("MM-dd"));
        rangeAxisDate.setAxisLineVisible(false);
        rangeAxisDate.setTimeline(SegmentedTimeline.newMondayThroughFridayTimeline());
        return rangeAxisDate;
    }

    private NumberAxis createRangeAxis() {
        NumberAxis rangeAxis = new NumberAxis() {
            /**
             * 
             */
            private static final long serialVersionUID = 1L;

            protected double calculateLowestVisibleTickValue() {
                return getRange().getLowerBound();
            }
        };

        rangeAxis.setAutoRangeIncludesZero(false);
        rangeAxis.setNumberFormatOverride(mainPlotNumberFormat);
        return rangeAxis;

    }

    private void redrawChart() {
        chart.setNotify(false);
        chart.setNotify(true);
    }

    private void getTimeSeriesCollection4Vol(ChartData chartData) {
        maxVolume = 0.0;
        volSeriesCollection = new TimeSeriesCollection();
        volSmaSeriesCollection = new TimeSeriesCollection();
        Set<String> tiSet = new HashSet<String>();
        tiSet.add("Vol");
        com.etnet.ti.TiChandler.TiHnaler(false, chartData, tiSet);
        chartTIMap = chartData.getWholeTiMap();
        Map<Day, Double> volMap = new HashMap<Day, Double>();
        Map<Day, Double> volSmaMap = new HashMap<Day, Double>();
        SimpleDateFormat sdf2 = getDateFormat("yyyyMMdd");
        Calendar calendartemp = Calendar.getInstance();

        ChartTIMap tiLineData = chartTIMap.get("Vol");
        if (tiLineData == null)
            return;
        Map<String, TILineMap> tiLineMap = tiLineData.getChartTiMap();
        Map<String, TiPointStruct> tiLinePointMap = tiLineMap.get("Vol").getTiLineMap();
        Map<String, TiPointStruct> volSmaTIMap = tiLineMap.get("VAvg").getTiLineMap();

        Iterator<String> tiLinePoint = tiLinePointMap.keySet().iterator();
        while (tiLinePoint.hasNext()) {
            try {
                String tiLinePointDate = tiLinePoint.next();
                calendartemp.setTime(sdf2.parse(tiLinePointDate));
                int year = calendartemp.get(Calendar.YEAR);
                int month = calendartemp.get(Calendar.MONTH) + 1;
                int day = calendartemp.get(Calendar.DAY_OF_MONTH);
                if (tiLinePointMap.get(tiLinePointDate).getValue() != null) {
                    volMap.put(new Day(day, month, year), tiLinePointMap.get(tiLinePointDate).getValue());
                }
                if (volSmaTIMap.get(tiLinePointDate).getValue() != null) {
                    volSmaMap.put(new Day(day, month, year), volSmaTIMap.get(tiLinePointDate).getValue());
                }
            } catch (Exception e) {
                // return null;
            }
        }
        Iterator resultIt = volMap.keySet().iterator();
        while (resultIt.hasNext()) {
            Double tempValue = volMap.get(resultIt.next());
            if (tempValue > maxVolume) {
                maxVolume = tempValue;
            }
        }

        volSeriesCollection.addSeries(ETChartUtil.createTimeSeries("Vol", volMap));
        volSmaSeriesCollection.addSeries(ETChartUtil.createTimeSeries("VAvg", volSmaMap));
    }

    private void setNumberAxisFormat(NumberAxis axis, double maxValue) {
        NumberFormat format = null;
        if (maxValue < 1) {
            format = new NumberValueFormat("#0.000");
        } else if (maxValue < 10) {
            format = new NumberValueFormat("#0.00");
        } else if (maxValue < 10000) {
            format = new NumberValueFormat("#0");
        } else if (maxValue < 10000000) {
            format = new NumberValueFormat("#0K");
        } else if (maxValue < 10000000000.0) {
            format = new NumberValueFormat("#0M");
        } else {
            format = new NumberValueFormat("#0B");
        }
        if (format != null) {
            axis.setNumberFormatOverride(format);
        }
    }

    public void setActive(boolean isActive) {
        super.setActive(isActive);
        if (isActive) {
            changeSecCode();
        } else {
            unSubChart(this.currentCode);
        }
    }

    public void changeSecCode() {
        unSubChart(this.currentCode);
        clearData();
        currentSelectedIndex = -1;
        setCurrentCode(screen.getCode());
        subChart(screen.getCode());
    }

    public synchronized void subChart(String newCode) {
        final Set<String> codeSet = new HashSet<String>();
        final Set<String> fieldSet = new HashSet<String>();
        codeSet.clear();
        fieldSet.clear();
        codeSet.add(newCode);
        fieldSet.add("I10030");
        this.bReceiveHttp = false;
        this.bReceiveSS = false;

        Thread thread = new Thread(new Runnable() {
            public void run() {
                commandController.getInstance().subscribeChart(new Vector<String>(codeSet),
                                                               new Vector<String>(fieldSet), DailyMiniChartPanel.this,
                                                               ReqTypeOfChart.Stock, Sender.COMMAND_ADD_BOTH);
            }
        });
        thread.start();

    }

    public void unSubChart(String newCode) {
        Set<String> codeSet = new HashSet<String>();
        Set<String> fieldSet = new HashSet<String>();
        codeSet.clear();
        fieldSet.clear();
        codeSet.add(newCode);
        fieldSet.add("I10030");
        commandController.getInstance().unsubscribeChart(new Vector<String>(codeSet), new Vector<String>(fieldSet),
                                                         this);

    }

    public void updateHeaderPanel() {
        if (this.dataset == null) {
            return;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.NOMINAL4SQ);
        if (currentSelectedIndex != -1) {
            Date dateValue = this.dataset.getXDate(0, currentSelectedIndex);
            double openValue = this.dataset.getOpenValue(0, currentSelectedIndex);
            double highValue = this.dataset.getHighValue(0, currentSelectedIndex);
            double lowValue = this.dataset.getLowValue(0, currentSelectedIndex);
            double closeValue = this.dataset.getCloseValue(0, currentSelectedIndex);
            headerPanel_date.setText(dateFormat.format(dateValue));
            headerPanel_openValue.setText(formatter.format(openValue));
            headerPanel_highValue.setText(formatter.format(highValue));
            headerPanel_lowValue.setText(formatter.format(lowValue));
            headerPanel_closeValue.setText(formatter.format(closeValue));
        } else {
            Date dateValue = this.dataset.getXDate(0, this.dataset.getItemCount(0) - 1);
            double openValue = this.dataset.getOpenValue(0, this.dataset.getItemCount(0) - 1);
            double highValue = this.dataset.getHighValue(0, this.dataset.getItemCount(0) - 1);
            double lowValue = this.dataset.getLowValue(0, this.dataset.getItemCount(0) - 1);
            double closeValue = this.dataset.getCloseValue(0, this.dataset.getItemCount(0) - 1);
            headerPanel_date.setText(dateFormat.format(dateValue));
            headerPanel_openValue.setText(formatter.format(openValue));
            headerPanel_highValue.setText(formatter.format(highValue));
            headerPanel_lowValue.setText(formatter.format(lowValue));
            headerPanel_closeValue.setText(formatter.format(closeValue));
        }
    }

    /** add by Shine to config the dAxis range */
    private void configDAxisRange() {
        if (this.dataset == null || this.dataset.getItemCount(0) == 0) {
            domainAxisDate.setRange(0, 1);
        } else {
            int visibleStart = this.rModel.getVisibleStart();
            int visibleEnd = this.rModel.getVisibleEnd();
            int realtotalEnd = this.dataset.getItemCount(0) - 1;

            SegmentedTimeline timeline = (SegmentedTimeline) this.domainAxisDate.getTimeline();
            long unitValueLength = timeline.getSegmentSize();

            int endDummyCount = 0;
            Date visibleStartValue = this.dataset.getXDate(0, visibleStart);
            Date visibleEndValue = null;
            if (visibleEnd <= realtotalEnd) {
                visibleEndValue = this.dataset.getXDate(0, visibleEnd);
            } else {
                visibleEndValue = this.dataset.getXDate(0, realtotalEnd);
                endDummyCount = visibleEnd - realtotalEnd;
            }
            long startValue = (long) this.domainAxisDate.getRange().getLowerBound();
            long endValue = (long) this.domainAxisDate.getRange().getUpperBound();

            long start = ETChartUtil.convertDateToTimePeriod(visibleStartValue).getStart().getTime();
            long end = ETChartUtil.convertDateToTimePeriod(visibleEndValue).getEnd().getTime();
            startValue = timeline.toMillisecond(timeline.toTimelineValue(start) - (long) (0.8 * unitValueLength));
            endValue = timeline.toMillisecond(timeline.toTimelineValue(end)
                    + (long) ((endDummyCount - 0.2) * unitValueLength));
            domainAxisDate.setRange(startValue, endValue);
        }
    }

    public void setValueAxis() {
        double highest = (((NumberAxis) mainPlot.getRangeAxis()).getRange().getUpperBound());
        double lowest = (((NumberAxis) mainPlot.getRangeAxis()).getRange().getLowerBound());
        double average = (highest - lowest) / 4;
        double num = 0.0;
        NumberValueFormat formatter = null;
        if (lowest <= 0.25) {
            num = 0.001;

        } else if (lowest <= 0.5) {
            num = 0.005;
        } else if (lowest <= 10) {
            num = 0.01;
        } else if (lowest <= 20) {
            num = 0.02;
        } else if (lowest <= 100) {
            num = 0.05;
        } else if (lowest <= 200) {
            num = 0.1;
        } else if (lowest <= 500) {
            num = 0.2;
        } else if (lowest <= 1000) {
            num = 0.5;
        } else if (lowest <= 2000) {
            num = 1;
        } else if (lowest <= 5000) {
            num = 2;
        } else {
            num = 5;
        }
        if ((average < num) && (num == 0.001)) {
            average = 0.001;
        } else {
            average = ((int) (average / num)) * num;
        }
        // if (lowest < 1 ) {
        // formatter = new NumberValueFormat("#0.000");
        // } else {
        // formatter = new NumberValueFormat("#0.00");
        // }
        NumberAxis rangeAxis = (NumberAxis) mainPlot.getRangeAxis();
        double len = rangeAxis.getRange().getLength();
        if (lowest < 1) {
            formatter = new NumberValueFormat("#0.000");
        } else if (lowest < 100) {
            if (len < 5) {
                formatter = new NumberValueFormat("#0.000");
            } else {
                formatter = new NumberValueFormat("#0.00");
            }
        } else if (lowest < 1000) {
            if (len < 50) {
                formatter = new NumberValueFormat("#0.00");
            } else {
                formatter = new NumberValueFormat("#0.0");
            }
        } else {
            formatter = new NumberValueFormat("#0.0");
        }
        // NumberAxis rangeAxis = (NumberAxis) mainPlot.getRangeAxis();
        // if (rangeAxis.getRange().getLength() > 5) {
        // rangeAxis.setNumberFormatOverride(new DecimalFormat("0.0"));
        // } else if (rangeAxis.getRange().getLength() > 0.5) {
        // rangeAxis.setNumberFormatOverride(new DecimalFormat("0.00"));
        // } else {
        // rangeAxis.setNumberFormatOverride(new DecimalFormat("0.000"));
        // }

        ((NumberAxis) mainPlot.getRangeAxis()).setTickUnit(new NumberTickUnit(average));
        ((NumberAxis) mainPlot.getRangeAxis()).setNumberFormatOverride(formatter);

        // System.out.println("lowest:" + lowest + "highest:" + highest);
        // System.out.println("averageL" + average);
        // System.out.println("high:"+highest );

    }

    public static SimpleDateFormat getEngDateFormat(String pattern) {
        SimpleDateFormat result = new SimpleDateFormat(pattern, Locale.ENGLISH);
        result.setTimeZone(IQClient.timeZone_GMT8);
        return result;
    }

    public static SimpleDateFormat getDateFormat(String pattern) {
        SimpleDateFormat result = new SimpleDateFormat(pattern);
        result.setTimeZone(IQClient.timeZone_GMT8);
        return result;
    }

}
