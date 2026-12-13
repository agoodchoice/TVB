package com.etnet.ui.chart;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.JPanel;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.AxisLocation;
import org.jfree.chart.axis.AxisSpace;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.DateTickMarkPosition;
import org.jfree.chart.axis.DateTickUnit;
import org.jfree.chart.axis.DateTickUnitType;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.NumberTickUnit;
import org.jfree.chart.axis.SegmentedTimeline;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.labels.ItemLabelAnchor;
import org.jfree.chart.labels.ItemLabelPosition;
import org.jfree.chart.plot.ETXYPlot;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.ETXYBarRenderer;
import org.jfree.chart.renderer.xy.StandardXYItemRenderer;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.data.time.Day;
import org.jfree.data.time.RegularTimePeriod;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.data.xy.OHLCDataset;
import org.jfree.date.DateUtilities;
import org.jfree.ui.TextAnchor;

import com.etnet.client.IQClient;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartComparison;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartDataStruct4Warrant;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainMap4Warrant;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainStruct;
import com.etnet.storage.structformatter.chartformatter.M_ChartFormatter.FurtureChart5Min;
import com.etnet.ui.ResManager;

public class SingleChartPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private List<String> currenCodeSet = new ArrayList<String>();
    private String title;
    private ChartPanel chartPanel;
    private DateAxis domainAxisDate;

    SimpleDateFormat timeFormat = ETChartUtil.getDateFormat_GMT8("dd/MM/yyyy HH:mm");
    SimpleDateFormat dateFormat = ETChartUtil.getDateFormat_GMT8("dd/MM/yyyy");
    DecimalFormat nf = new DecimalFormat("##.###");

    private int visibleItemCount = 250;
    private int firstVisibleItemIndex = 0;
    private OHLCDataset dataset;

    private String chartType;

    public static String LINE_RENDERER = "line renderer";
    private XYItemRenderer xyItemRenderer = null;
    private AxisLocation axisLocation = null;

    public OHLCDataset ohlcDateSet = null;
    private XYPlot fivePlot = null;
    List<ChartComparison> ComparisonList = new ArrayList<ChartComparison>(5);

    private int nType = 0;
    private int FutureType = 0;// 0--index and future chart,1--prem chart
    List<Date> dateList = null;

    private boolean isSQScreen = false;

    // init a default view
    public SingleChartPanel(String title, OHLCDataset dataset) {
        this.title = title;
        this.dataset = dataset;

        // InitFiveGui();

        this.setDataset(dataset);
    }

    public SingleChartPanel(String title, OHLCDataset dataset, XYItemRenderer xyItemRenderer, AxisLocation axisLocation) {
        this.title = title;
        this.dataset = dataset;
        this.xyItemRenderer = xyItemRenderer;
        this.axisLocation = axisLocation;

        // InitFiveGui();

        this.setDataset(dataset);
    }

    public OHLCDataset getDataset() {
        return dataset;
    }

    public void setDataset(OHLCDataset dataset) {
        this.dataset = dataset;
        if (this.fivePlot == null)
            return;
        this.fivePlot.setDataset(dataset);
        // this.combinedPlot.getMainPlot().setDataset(dataset);
        int totalItemCount = 0;
        if (dataset != null) {
            totalItemCount = dataset.getItemCount(0);
            DefaultHighLowDataset hlDataset = (DefaultHighLowDataset) this.dataset;
            List<Date> existedTimeList = new ArrayList<Date>(totalItemCount);
            for (int i = 0; i < totalItemCount; i++) {
                existedTimeList.add(hlDataset.getXDate(0, i));
            }
            IncludedTimeLine timeline = new IncludedTimeLine(SegmentedTimeline.HOUR_SEGMENT_SIZE, SegmentedTimeline
                    .firstMondayAfter1900(), existedTimeList);
            this.domainAxisDate.setTimeline(timeline);
            DateTickUnit dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.DAY, 10);
            this.domainAxisDate.setTickUnit(dateTickUnit);
        }
        this.setRangeProperties(totalItemCount - this.visibleItemCount, -1, true);
    }

    public void setChartType(String chartType) {
        if (chartType == null) {
            throw new IllegalArgumentException("chart type can not be null");
        }
        if (chartType.equals(this.chartType)) {
            return;
        }
        this.chartType = chartType;
        // TODO refresh the domain axis

        this.domainAxisDate.setDateFormatOverride(ETChartUtil.getDateFormat_GMT8("dd HH:mm"));
    }

    public boolean isChartType(String chartType) {
        return this.chartType.equals(chartType);
    }

    /**
     * set chart data set visible items properties
     * 
     * @param visibleStart
     *            : value < 0 means keep old value
     * @param visibleCount
     *            : value < 0 means keep old value
     * @param syn2ScrollBar
     *            : true to syn scrollbar status
     */
    private void setRangeProperties(int visibleStart, int visibleCount, boolean syn2ScrollBar) {
        int max = 10;
        int endEmptyMinorUnit = 3;
        if (this.dataset != null) {
            max = this.dataset.getItemCount(0);
        }

        if (visibleStart < 0) {
            visibleStart = this.firstVisibleItemIndex;
        }

        if (visibleCount < 0) {
            visibleCount = this.visibleItemCount;
        }

        if (visibleCount > max) {
            visibleCount = max;
        }

        if (((long) visibleStart + (long) visibleCount) > max + endEmptyMinorUnit) {
            visibleStart = max + endEmptyMinorUnit - visibleCount;
        }

        // boolean isChange =
        // (visibleStart != this.firstVisibleItemIndex) ||
        // (visibleCount != this.visibleItemCount);

        // if (isChange) {
        this.firstVisibleItemIndex = visibleStart;
        this.visibleItemCount = visibleCount;
        fireVisibleRangeChanged();

        // }
    }

    private void fireVisibleRangeChanged() {
        if (this.dataset == null || this.dataset.getItemCount(0) < 1) {
            return;
        }
        Date newChartVisibleStart = ((DefaultHighLowDataset) this.dataset).getXDate(0, this.firstVisibleItemIndex);
        int itemCount = this.dataset.getItemCount(0);
        Date newChartVisibleEnd = null;
        if (this.firstVisibleItemIndex + this.visibleItemCount > itemCount) {
            Date dateEnd = ((DefaultHighLowDataset) this.dataset).getXDate(0, itemCount - 1);
            newChartVisibleEnd = ETChartUtil.getDateAfterWithoutWeekend(dateEnd, this.firstVisibleItemIndex
                    + this.visibleItemCount - itemCount);
        } else {
            newChartVisibleEnd = ((DefaultHighLowDataset) this.dataset).getXDate(0, this.firstVisibleItemIndex
                    + this.visibleItemCount - 1);
        }
        long unitMilliscond = 0;
        if (this.domainAxisDate.getTimeline() instanceof SegmentedTimeline) {
            unitMilliscond = ((SegmentedTimeline) this.domainAxisDate.getTimeline()).getSegmentSize();
        }
        if (newChartVisibleEnd.getTime() - newChartVisibleStart.getTime() < 10 * unitMilliscond) {
            newChartVisibleEnd = new Date(newChartVisibleStart.getTime() + 10 * unitMilliscond);
        }
        RegularTimePeriod start = ETChartUtil.convertDateToTimePeriod(newChartVisibleStart);
        RegularTimePeriod end = ETChartUtil.convertDateToTimePeriod(newChartVisibleEnd);
        if (start.getFirstMillisecond() >= end.getFirstMillisecond())
            return;
        this.domainAxisDate.setRange(start.getStart(), end.getStart());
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
        this.domainAxisDate.setRange(start.getStart(), end.getStart());
    }

    public synchronized void refresh(DataStruct obj) {
        if (obj == null || !(obj instanceof QuoteQueue)) {
            return;
        }
        QuoteQueue value = (QuoteQueue) obj;

        for (int t = 0; t < value.size(); t++) {
            Map<String, Object> map = value.getStruct(t).getFieldValueMap();
            Set<String> keys = map.keySet();
            for (Iterator<String> it = keys.iterator(); it.hasNext();) {
                String fid = it.next();
                String chartField = CommandController.convertToOldChartField(fid);

                if (chartField.equalsIgnoreCase("I5S1")) {
                    Object fieldStruct = value.getStruct(t).getFieldValueMap().get(fid);
                    if (fieldStruct instanceof ChartData) {
                        ChartData chartData = (ChartData) fieldStruct;
                        String stockCode = chartData.getStockStock();

                        if (currenCodeSet.contains(stockCode.toUpperCase())) {
                            SimpleDateFormat sdf = ETChartUtil.getDateFormat_GMT8("yyyyMMddHHmm");
                            Map<String, ChartMainStruct> dateStr2ValueMap = chartData.getMainMap().getMap();
                            OHLCDataset ohlcDateSet1 = parseValueMap2Dataset(dateStr2ValueMap, sdf);
                            if (ohlcDateSet1 != null) {
                                updateDatalist(stockCode, ohlcDateSet1);
                            }
                        }

                    }
                    refreshView(false);
                }
            }
            // this.setDataset(ohlcDateSet1);
            // setRangeProperties(0,chartMainMap.size(), true);
        }

    }

    public static DefaultHighLowDataset parseValueMap2Dataset(Map<String, ChartMainStruct> dateStr2ValueMap,
            SimpleDateFormat sdf) {
        int itemCount = dateStr2ValueMap.size();

        Date dateValues[] = new Date[itemCount];
        double highValues[] = new double[itemCount];
        double lowValues[] = new double[itemCount];
        double openValues[] = new double[itemCount];
        double closeValues[] = new double[itemCount];
        double volumeValues[] = new double[itemCount];

        Iterator<String> dateStrings = dateStr2ValueMap.keySet().iterator();
        if (!dateStrings.hasNext()) {
            return null;
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        String dateStr = "";
        for (int i = 0; dateStrings.hasNext(); i++) {
            try {
                dateStr = dateStrings.next();
                calendar.setTime(sdf.parse(dateStr));
            } catch (Exception e) {
                return null;
            }
            dateValues[i] = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1,
                                                     calendar.get(Calendar.DAY_OF_MONTH), calendar
                                                             .get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));

            ChartMainStruct struct = dateStr2ValueMap.get(dateStr);
            if (struct.isNewLine() == false) {
                return null;
            }
            highValues[i] = struct.getHigh();
            lowValues[i] = struct.getLow();
            openValues[i] = struct.getOpen();
            closeValues[i] = struct.getClose();
            volumeValues[i] = struct.getVolume();
            // System.out.println("i: "+i+"Date: "+adate[i]+"close: "+ad3[i]);
        }
        return new DefaultHighLowDataset("Series 1", dateValues, highValues, lowValues, openValues, closeValues,
                volumeValues);
    }

    public void updateDatalist(String code, OHLCDataset dataset) {
        boolean bHave = false;
        for (int i = 0; i < ComparisonList.size(); i++) {
            ChartComparison t1 = ComparisonList.get(i);
            if (t1.getCode().equals(code)) {
                bHave = true;
                t1.setName(code);
                if (dataset != null) {
                    t1.setDataset(dataset);
                }
                // System.out.println("set comparison code:" + code);
                break;
            }
        }

        if (!bHave) {
            ChartComparison temp = new ChartComparison();
            temp.setName(code);
            if (dataset != null) {
                temp.setDataset(dataset);
            }
            temp.setCode(code);
            // System.out.println("add comparison code:" + code);
            ComparisonList.add(temp);
        }
    }

    public void refreshView(boolean bAh) {
        if (isSQScreen()) {
            Color colorConfig = ResManager.getColor("SingleChartPanel.fivPlot.chartColor");
            Color fivePlotColor = new Color(colorConfig.getRed(), colorConfig.getGreen(), colorConfig.getBlue(), 192);
            fivePlot.getRenderer().setSeriesPaint(0, fivePlotColor);
        }
        List<ChartComparison> temList = new ArrayList<ChartComparison>();
        temList.addAll(this.ComparisonList);
        int seriesCount = temList.size();
        if (seriesCount <= 0)
            return;
        // the data can be group to 2 group by condition,
        // if have two group, it will have tow axis.
        TimeSeriesCollection aSeriesGroup = new TimeSeriesCollection();
        TimeSeriesCollection bSeriesGroup = new TimeSeriesCollection();

        for (int i = 0; i < seriesCount; i++) {
            if (temList.get(i).getDataset() == null) {
                continue;
            }
            if (temList.get(i).getAh()) {
                if (!bAh) {
                    aSeriesGroup.addSeries(ETChartUtil.createSingleTimeSeries(temList.get(i).getName(),
                                                                              (DefaultHighLowDataset) temList.get(i)
                                                                                      .getDataset()));
                } else {
                    aSeriesGroup.addSeries(ETChartUtil.createTimeSeries(temList.get(i).getName(),
                                                                        (DefaultHighLowDataset) temList.get(i)
                                                                                .getDataset()));
                }
            } else {
                if (!bAh) {

                    aSeriesGroup.addSeries(ETChartUtil.createSingleTimeSeries(temList.get(i).getName(),
                                                                              (DefaultHighLowDataset) temList.get(i)
                                                                                      .getDataset()));
                    if (temList.get(i).getCode().equals("HSIS.HSI")) {
                        fivePlot.getRenderer().setSeriesPaint(aSeriesGroup.getSeriesCount() - 1, hsiColor);
                        fivePlot.getRenderer().setSeriesVisible(aSeriesGroup.getSeriesCount() - 1, true);
                    } else if (temList.get(i).getCode().startsWith("HSI.")) {
                        if (!getFutureRight()) {
                            fivePlot.getRenderer().setSeriesVisible(aSeriesGroup.getSeriesCount() - 1, false);
                        }
                        fivePlot.getRenderer().setSeriesPaint(aSeriesGroup.getSeriesCount() - 1, fhsiColor);
                    }
                    // if (aSeriesGroup.getSeriesCount() > 0) {
                    // if (temList.get(i).getCode().equals("HSIS.HSI")) {
                    // fivePlot.getRenderer().setSeriesPaint(aSeriesGroup.getSeriesCount() - 1,
                    // new Color(255, 82, 82));
                    // fivePlot.getRenderer().setSeriesPaint(aSeriesGroup.getSeriesCount() - 2,
                    // new Color(10, 190, 50));
                    // } else {
                    // fivePlot.getRenderer().setSeriesPaint(aSeriesGroup.getSeriesCount() - 1,
                    // new Color(10, 190, 50));
                    // fivePlot.getRenderer().setSeriesPaint(aSeriesGroup.getSeriesCount() - 2,
                    // new Color(255, 82, 82));
                    // }
                    // }
                } else {
                    bSeriesGroup.addSeries(ETChartUtil.createTimeSeries(temList.get(i).getName(),
                                                                        (DefaultHighLowDataset) temList.get(i)
                                                                                .getDataset()));
                }
            }
        }
        // display comparison chart

        if (aSeriesGroup.getSeriesCount() > 0 && bAh && bSeriesGroup.getSeriesCount() > 0) {
            NumberAxis rangeAxis0 = (NumberAxis) fivePlot.getRangeAxis(0);
            rangeAxis0.setNumberFormatOverride(new DecimalFormat("0.00"));
            rangeAxis0.setTickLabelFont(new Font("Arial", Font.PLAIN, 10));

            NumberAxis rangeAxis1 = new NumberAxis();
            rangeAxis1.setAutoRangeIncludesZero(false);
            this.fivePlot.setRenderer(1, new StandardXYItemRenderer());
            this.fivePlot.setRangeAxis(1, rangeAxis1);
            rangeAxis1.setNumberFormatOverride(new DecimalFormat("0.00"));
            rangeAxis1.setTickLabelFont(new Font("Arial", Font.PLAIN, 10));

            this.fivePlot.setRenderer(0, new StandardXYItemRenderer());
            this.fivePlot.setDataset(0, bSeriesGroup);

            this.fivePlot.setRangeAxisLocation(1, AxisLocation.BOTTOM_OR_RIGHT);
            this.fivePlot.mapDatasetToRangeAxis(1, 1);
            this.fivePlot.setDataset(1, aSeriesGroup);

            this.fivePlot.getRenderer(0).setSeriesPaint(0, hShareColor);
            this.fivePlot.getRangeAxis(0).setTickLabelPaint(hShareColor);
            this.fivePlot.getRenderer(1).setSeriesPaint(0, aShareColor);
            this.fivePlot.getRangeAxis(1).setTickLabelPaint(aShareColor);

            int count1 = temList.get(0).getDataset().getItemCount(0);
            int count2 = 0;
            if (seriesCount > 1) {
                count2 = temList.get(1).getDataset().getItemCount(0);
            }

            int totalItemCount = Math.max(count1, count2);

            int maxCountSeriesIndex = 0;
            if (count1 <= count2) {
                maxCountSeriesIndex = 1;
            }

            List<Date> existedTimeList = new ArrayList<Date>(totalItemCount);
            for (int i = 0; i < totalItemCount; i++) {
                existedTimeList
                        .add(((DefaultHighLowDataset) temList.get(maxCountSeriesIndex).getDataset()).getXDate(0, i));
            }
            IncludedTimeLine timeline = null;
            timeline = new IncludedTimeLine(SegmentedTimeline.DAY_SEGMENT_SIZE, SegmentedTimeline
                    .firstMondayAfter1900(), existedTimeList);
            this.domainAxisDate.setTimeline(timeline);
            int count = totalItemCount / 4;
            if (count <= 0) {
                count = 1;
            }
            DateTickUnit dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.DAY, count);
            this.domainAxisDate.setTickUnit(dateTickUnit);

            rangeAxis0.configure();
            double tickcount = rangeAxis0.getRange().getLength() / 4;
            rangeAxis0.setTickUnit(new NumberTickUnit(tickcount));

            rangeAxis1.configure();
            double tickcount1 = rangeAxis1.getRange().getLength() / 4;
            rangeAxis1.setTickUnit(new NumberTickUnit(tickcount1));
        } else if (aSeriesGroup.getSeriesCount() > 0) {
            int count1 = temList.get(0).getDataset().getItemCount(0);
            int count2 = 0;
            if (seriesCount > 1) {
                count2 = temList.get(1).getDataset().getItemCount(0);
            }

            int totalItemCount = Math.max(count1, count2);
            int nIndex = 0;
            if (count1 <= count2) {
                nIndex = 1;
            }

            // System.err.println("totalItemCount = "+totalItemCount+"count1= "+count1+"count2= "+count2);
            List<Date> existedTimeList = new ArrayList<Date>(totalItemCount);
            if (!bAh && dateList != null && dateList.size() > 1) {
                existedTimeList.addAll(dateList);
            } else {
                for (int i = 0; i < totalItemCount; i++) {
                    existedTimeList.add(((DefaultHighLowDataset) temList.get(nIndex).getDataset()).getXDate(0, i));
                }
            }
            IncludedTimeLine timeline = null;
            if (!bAh) {
                timeline = new IncludedTimeLine(SegmentedTimeline.MINUTE_SEGMENT_SIZE, SegmentedTimeline
                        .firstMondayAfter1900(), existedTimeList);
                this.domainAxisDate.setTimeline(timeline);
                DateTickUnit dateTickUnit = new DateTickUnit(DateTickUnitType.HOUR, 1);
                if (screen != null && !screen.isBelongToFIQ()) {
                    dateTickUnit = new DateTickUnit(DateTickUnitType.HOUR, 2);
                }
                this.domainAxisDate.setTickUnit(dateTickUnit);
            } else {
                timeline = new IncludedTimeLine(SegmentedTimeline.DAY_SEGMENT_SIZE, SegmentedTimeline
                        .firstMondayAfter1900(), existedTimeList);
                this.domainAxisDate.setTimeline(timeline);
                int count = totalItemCount / 4;
                if (count <= 0)
                    count = 1;
                DateTickUnit dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.DAY, count);
                this.domainAxisDate.setTickUnit(dateTickUnit);
            }
            this.fivePlot.setDataset(0, aSeriesGroup);
            NumberAxis rangeAxis = (NumberAxis) this.fivePlot.getRangeAxis();
            rangeAxis.configure();
            double tickcount = rangeAxis.getRange().getLength() / 4;
            // if (rangeAxis.getRange().getLength() > 0.02) {
            // tickcount = ETChartUtil.calculateNumberUnit(rangeAxis.getRange(), 4, 2);
            // }
            // double tickcount = ETChartUtil.calculateNumberUnit(Math.round(rangeAxis.getRange().getLength() * 100), 4)
            // / 100d;
            // double tickcount = rangeAxis.getRange().getLength() / 4;
            rangeAxis.setTickUnit(new NumberTickUnit(tickcount));
            if (!bAh) {
                if (rangeAxis.getRange().getLength() < 0.1) {
                    rangeAxis.setNumberFormatOverride(new DecimalFormat("0.000"));
                } else {
                    rangeAxis.setNumberFormatOverride(new DecimalFormat("0.00"));
                }
                if (temList.get(0).getCode().startsWith("HSI")) {
                    if (tickcount > 5) {
                        rangeAxis.setNumberFormatOverride(new DecimalFormat("##"));
                    }
                }
            }
            if (!bAh) {
                Date endDate = existedTimeList.get(existedTimeList.size() - 1);
                if (endDate.getTime() % SegmentedTimeline.HOUR_SEGMENT_SIZE < 60000) {
                    endDate = new Date(endDate.getTime() + 120000);
                }
                this.fireRangeChanged(existedTimeList.get(0), endDate);
            }
        }
        // this.displayLineChart();
    }

    private boolean getFutureRight() {
        return IQClient.getInstance().getAccessRightController().hasFutureDisRight();
    }

    public void SetColor(int i, Color c) {
        fivePlot.getRenderer().setSeriesPaint(i, c);
        if (isSQScreen()) {
            Color colorConfig = ResManager.getColor("SingleChartPanel.fivPlot.chartColor");
            Color fivePlotColor = new Color(colorConfig.getRed(), colorConfig.getGreen(), colorConfig.getBlue(), 192);
            fivePlot.getRenderer().setSeriesPaint(0, fivePlotColor);
        }
    }

    public void setSeriesVisible(int renderIndex, int seriesIndex, boolean visible) {
        this.fivePlot.getRenderer(renderIndex).setSeriesVisible(seriesIndex, visible);
    }

    public void InitFiveGui() {
        if (fivePlot == null) {
            SegmentedTimeline timeline = new SegmentedTimeline(SegmentedTimeline.MINUTE_SEGMENT_SIZE, 1, 0);

            this.domainAxisDate = ETChartUtil.createDomainAxis();
            this.domainAxisDate.setTimeline(timeline);
            this.domainAxisDate.setTickUnit(new DateTickUnit(DateTickUnitType.MINUTE, 20), true, false);
            this.domainAxisDate.setDateFormatOverride(ETChartUtil.getDateFormat_GMT8("HH"));

            NumberAxis rangeAxis = new NumberAxis() {
                protected double calculateLowestVisibleTickValue() {
                    return getRange().getLowerBound();

                }
            };
            rangeAxis.setAutoRangeIncludesZero(false);
            Font xfont = new Font("Arial", Font.PLAIN, 11);
            rangeAxis.setLabelFont(xfont);
            rangeAxis.setTickLabelFont(xfont);
            this.domainAxisDate.setTickLabelFont(xfont);
            if (this.xyItemRenderer == null) {
                // For FIQ - MulitQuote and MIQ
                fivePlot = new ETXYPlot(null, this.domainAxisDate, rangeAxis, new StandardXYItemRenderer());
                fivePlot.setRangeAxisLocation(AxisLocation.BOTTOM_OR_LEFT);
            } else {
                // For FIQ SingleQuote
                fivePlot = new ETXYPlot(null, this.domainAxisDate, rangeAxis, this.xyItemRenderer);
                fivePlot.setRangeAxisLocation(this.axisLocation);
            }

        }

        JFreeChart chart = new JFreeChart(this.title, JFreeChart.DEFAULT_TITLE_FONT, fivePlot, false);
        this.chartPanel = new ChartPanel(chart);
        this.chartPanel.setMinimumDrawWidth(2);
        this.chartPanel.setMinimumDrawHeight(1);
        this.chartPanel.setDomainZoomable(false);
        this.chartPanel.setRangeZoomable(false);

        this.setLayout(new TableLayout(new double[][] { { 2, TableLayout.FILL, 2 },
        // {2, 30d / 630, 1, 27d / 630, 1, 569d / 630, 2}
                { 2, 30d / 630, 1, TableLayout.PREFERRED, 1, TableLayout.FILL, 2 } }));
        // this.add(HeadLabel, "1,3");
        this.add(chartPanel, "1, 5");

        fivePlot.setBackgroundPaint(null);
        chart.setBackgroundPaint(null);
        chartPanel.setBackground(null);
        this.setBackground(Color.WHITE);
        if (dateList != null && dateList.size() > 1) {
            Date dateStart = dateList.get(0);
            Date dateEnd = dateList.get(dateList.size() - 1);
            fireRangeChanged(dateStart, dateEnd);
        }
    }

    public void SetDisMode(DecimalFormat df) {
        NumberAxis rangeAxis1 = (NumberAxis) fivePlot.getRangeAxis();
        if (rangeAxis1 != null)
            rangeAxis1.setNumberFormatOverride(df);
    }

    public void InitAHGui() {
        if (fivePlot == null) {
            SegmentedTimeline timeline = new SegmentedTimeline(SegmentedTimeline.DAY_SEGMENT_SIZE, 1, 0);

            this.domainAxisDate = ETChartUtil.createDomainAxis();
            this.domainAxisDate.setTimeline(timeline);
            this.domainAxisDate.setTickUnit(new DateTickUnit(DateTickUnitType.DAY, 10), true, false);
            this.domainAxisDate.setDateFormatOverride(ETChartUtil.getDateFormat_GMT8("dd/MM"));
            Font xfont = new Font("Arial", Font.PLAIN, 9);
            this.domainAxisDate.setTickLabelFont(xfont);
            this.domainAxisDate.setLabelFont(xfont);
            // init mainPlot

            NumberAxis rangeAxis = new NumberAxis();
            // NumberAxis rangeAxis = new NumberAxis() {
            // protected double calculateLowestVisibleTickValue() {
            // return ((long)Math.ceil((getRange().getLowerBound() * 1000)) / 5) * 5 / 1000d;
            // }
            // };
            rangeAxis.setAutoRangeIncludesZero(false);
            rangeAxis.setLabelFont(xfont);
            rangeAxis.setTickLabelFont(xfont);
            fivePlot = new ETXYPlot(null, this.domainAxisDate, rangeAxis, new StandardXYItemRenderer());
            fivePlot.setRangeAxisLocation(AxisLocation.BOTTOM_OR_LEFT);
            AxisSpace domainSpace = new AxisSpace();
            domainSpace.setLeft(30);
            domainSpace.setRight(33);
            fivePlot.setFixedRangeAxisSpace(domainSpace);

        }

        JFreeChart chart = new JFreeChart(this.title, JFreeChart.DEFAULT_TITLE_FONT, fivePlot, false);
        this.chartPanel = new ChartPanel(chart);
        this.chartPanel.setMinimumDrawWidth(2);
        this.chartPanel.setMinimumDrawHeight(1);
        this.chartPanel.setDomainZoomable(false);
        this.chartPanel.setRangeZoomable(false);
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL },
        // {2, 30d / 630, 1, 27d / 630, 1, 569d / 630, 2}
                { TableLayout.FILL } }));
        this.add(chartPanel, "0, 0");

        fivePlot.setBackgroundPaint(null);
        chart.setBackgroundPaint(null);
        chartPanel.setBackground(null);
        this.setBackground(Color.WHITE);
    }

    public void addCode(String code) {
        currenCodeSet.add(code.toUpperCase());
    }

    public void removeCode(String code) {
        currenCodeSet.remove(code.toUpperCase());
        ComparisonList.clear();
    }

    public synchronized void updateChart(ChartData chartData) {
        if (chartData == null
                || (!chartData.getFieldID().equalsIgnoreCase(ResManager.getFieldID("Premium4AH"))
                        && !chartData.getFieldID().equalsIgnoreCase(ResManager.getFieldID("Data4H"))
                        && !chartData.getFieldID().equalsIgnoreCase(ResManager.getFieldID("Data4A")) && !chartData
                        .getFieldID().equalsIgnoreCase(ResManager.getFieldID("AShare_SMA")))) {
            // System.err.println("FieldID:"+chartData.getFieldID());
            return;
        }
        OHLCDataset ohlcDateSet1 = null;
        // System.out.println("A share chart stockcode:"
        // + chartData.getStockStock());
        List<String> tempCode = new Vector<String>(currenCodeSet);
        boolean bFind = false;
        for (int i = 0; i < tempCode.size(); i++) {
            String chartcode = tempCode.get(i);
            if (chartcode == "" || chartcode == null)
                return;
            if (chartcode.equalsIgnoreCase(chartData.getStockStock())) {
                bFind = true;
                break;
            }
        }
        if (!bFind)
            return;
        ChartMainMap chartMainMap = chartData.getMainMap();
        // System.out.println("A share chartQueue size : " + chartMainMap.size()
        // + " code:" + chartData.getStockStock());

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        java.util.Date adate[] = new java.util.Date[chartMainMap.size()];

        double ad[] = new double[chartMainMap.size()];
        double ad1[] = new double[chartMainMap.size()];
        double ad2[] = new double[chartMainMap.size()];
        double ad3[] = new double[chartMainMap.size()];
        double ad4[] = new double[chartMainMap.size()];
        Map<String, ChartMainStruct> map = chartMainMap.getMap();
        Iterator<String> dates = map.keySet().iterator();
        if (!dates.hasNext())
            return;

        int i = 0;

        for (i = 0; dates.hasNext(); i++) {
            if (!dates.hasNext())
                return;
            ChartMainStruct struct = null;
            String date = "";
            try {
                date = dates.next();
                struct = map.get(date);
                SimpleDateFormat sdf = ETChartUtil.getDateFormat_GMT8("yyyyMMdd");
                calendar.setTime(sdf.parse(date));
            } catch (Exception e) {
                return;
            }
            adate[i] = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar
                    .get(Calendar.DAY_OF_MONTH));
            ad[i] = struct.getHigh();
            ad1[i] = struct.getLow();
            ad2[i] = struct.getOpen();
            ad3[i] = struct.getClose();
            ad4[i] = struct.getClose();
            if (struct.isNewLine() == false)
                return;
            // System.out.println("A share i: "+i+"Date: "+date+"close: "+ad3[i]);
        }

        ohlcDateSet1 = new DefaultHighLowDataset("Series 1", adate, ad, ad1, ad2, ad3, ad4);

        updateDatalist(chartData.getStockStock(), ohlcDateSet1);
        refreshView(true);
    }

    public void AddComparison(String code, boolean bAh) {
        boolean bHave = false;
        ChartComparison temp = new ChartComparison();
        for (int i = 0; i < ComparisonList.size(); i++) {
            ChartComparison t1 = ComparisonList.get(i);
            if (t1.getCode().equals(code)) {
                t1.setName(code);
                t1.setAh(bAh);
                bHave = true;
                // System.out.println("set comparison code:" + code);
                break;
            }
        }
        if (!bHave) {
            temp.setName(code);
            temp.setCode(code);
            temp.setAh(bAh);
            // System.out.println("add comparison code:" + code);
            ComparisonList.add(temp);
        }
    }

    public void setTextForAH() {
        NumberAxis rangeAxis = (NumberAxis) this.fivePlot.getRangeAxis(1);
        if (rangeAxis != null) {
            String axisTitle = ResManager.getText("SingleChartPanel.axisTitle");
            rangeAxis.setLabel(axisTitle);
        }
    }

    public void changeToPer() {
        NumberAxis rangeAxis = (NumberAxis) this.fivePlot.getRangeAxis();
        rangeAxis.setNumberFormatOverride(new DecimalFormat("0.00%"));
        fivePlot.setRangeAxisLocation(AxisLocation.BOTTOM_OR_RIGHT);

        fivePlot.setDataset(1, null);
        fivePlot.mapDatasetToRangeAxis(1, 1);
        NumberAxis rangeAxis1 = new NumberAxis();
        rangeAxis1.setAutoRangeIncludesZero(false);
        rangeAxis1.setRange(0, 0);
        rangeAxis1.setAutoRange(false);
        rangeAxis1.setTickLabelsVisible(false);
        Font xfont = ResManager.getFont("SingleChartPanel.xfont");
        rangeAxis1.setLabel(ResManager.getText("SingleChartPanel.rangeAxis1"));
        rangeAxis1.setLabelFont(xfont);
        Font xfont1 = new Font("Arial", Font.PLAIN, 13);
        rangeAxis1.setTickLabelFont(xfont1);
        this.fivePlot.setRangeAxis(1, rangeAxis1);
        this.fivePlot.setRangeAxisLocation(1, AxisLocation.BOTTOM_OR_LEFT);
    }

    public void HideX()// hide x axis
    {
        fivePlot.getDomainAxis().setVisible(false);
    }

    public void InitWarrantGui() {
        if (fivePlot == null) {
            SegmentedTimeline timeline = new SegmentedTimeline(SegmentedTimeline.DAY_SEGMENT_SIZE, 1, 0);

            this.domainAxisDate = ETChartUtil.createDomainAxis();
            this.domainAxisDate.setTimeline(timeline);
            this.domainAxisDate.setTickUnit(new DateTickUnit(DateTickUnitType.DAY, 4), true, false);
            this.domainAxisDate.setDateFormatOverride(ETChartUtil.getDateFormat_GMT8("dd/MM"));
            Font xfont = getRangeAxisFont();
            this.domainAxisDate.setTickLabelFont(enFont);
            this.domainAxisDate.setLabelFont(xfont);
            // init mainPlot

            NumberAxis rangeAxis = new NumberAxis() {
                protected double calculateLowestVisibleTickValue() {
                    return getRange().getLowerBound();

                }
            };
            rangeAxis.setAutoRangeIncludesZero(false);
            rangeAxis.setLabelFont(xfont);
            rangeAxis.setTickLabelFont(xfont);
            fivePlot = new ETXYPlot(null, this.domainAxisDate, rangeAxis, new StandardXYItemRenderer());
            fivePlot.setRangeAxisLocation(AxisLocation.BOTTOM_OR_LEFT);
            AxisSpace rangeSpace = new AxisSpace();
            rangeSpace.setLeft(60);
            rangeSpace.setRight(60);
            fivePlot.setFixedRangeAxisSpace(rangeSpace);
        }

        JFreeChart chart = new JFreeChart(this.title, JFreeChart.DEFAULT_TITLE_FONT, fivePlot, false);
        this.chartPanel = new ChartPanel(chart);
        this.chartPanel.setMinimumDrawWidth(2);
        this.chartPanel.setMinimumDrawHeight(1);
        this.chartPanel.setDomainZoomable(false);
        this.chartPanel.setRangeZoomable(false);
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL },
        // {2, 30d / 630, 1, 27d / 630, 1, 569d / 630, 2}
                { TableLayout.FILL } }));
        this.add(chartPanel, "0, 0");

        fivePlot.setBackgroundPaint(null);
        chart.setBackgroundPaint(null);
        chartPanel.setBackground(null);
        this.setBackground(Color.WHITE);
    }

    public void setPlotBottomSpace(int i) {
        AxisSpace domainSpace = new AxisSpace();
        domainSpace.setBottom(i);
        fivePlot.setFixedDomainAxisSpace(domainSpace);
    }

    public void SetType(int type) {
        nType = type;
    }

    public int GetType() {
        return nType;
    }

    public synchronized void updateWarrantChart(ChartData chartData) {
        if (chartData == null)
            return;
        ChartMainMap4Warrant wchartData = (ChartMainMap4Warrant) chartData;
        // System.out.println("warrant chart stockcode:"
        // + wchartData.getStockStock());
        if (wchartData.getStockStock() == null)
            return;
        boolean bFind = currenCodeSet.contains(wchartData.getStockStock().toUpperCase());
        if (!bFind)
            return;

        Map<String, ChartDataStruct4Warrant> map = wchartData.getChartMap();
        int totalItemCount = map.size();
        if (totalItemCount <= 0) {
            return;
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        SimpleDateFormat sdf = ETChartUtil.getDateFormat_GMT8("yyyyMMdd");

        Map<Day, Double> resultMap1 = new HashMap<Day, Double>();
        Map<Day, Double> resultMap2 = new HashMap<Day, Double>();
        Map<Day, Double> resultMap3 = new HashMap<Day, Double>();
        Map<Day, Double> resultMap4 = new HashMap<Day, Double>();
        Map<Day, Double> resultMap5 = new HashMap<Day, Double>();
        Map<Day, Double> resultMap6 = new HashMap<Day, Double>();
        Map<Day, Double> resultMap7 = new HashMap<Day, Double>();

        List<Date> existedTimeList = new ArrayList<Date>(totalItemCount);
        Iterator<String> dates = map.keySet().iterator();

        double maxValue = 0.0;
        for (int i = 0; dates.hasNext(); i++) {
            String dateStr = dates.next();
            try {
                calendar.setTime(sdf.parse(dateStr));
            } catch (Exception e) {
                return;
            }
            ChartDataStruct4Warrant itemValue = map.get(dateStr);
            if (itemValue == null) {
                return;
            }

            // System.err.println(GetType()+" Date:"+date);
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH) + 1;
            int day = calendar.get(Calendar.DAY_OF_MONTH);
            Date ss = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar
                    .get(Calendar.DAY_OF_MONTH));

            existedTimeList.add(ss);

            Day curDay = new Day(day, month, year);
            if (GetType() == 0)// first warrant chart
            {
                resultMap1.put(curDay, itemValue.getIv() / 100);
                resultMap2.put(curDay, itemValue.getUnderlyhv() / 100);
                resultMap3.put(curDay, itemValue.getClose());
            } else if (GetType() == 1)// second warrant chart
            {
                resultMap1.put(curDay, itemValue.getOutstandingpercent() / 100);
                if (itemValue.getOutstanding() != null) {
                    resultMap2.put(curDay, Double.parseDouble(itemValue.getOutstanding().toString()) / 1000000);
                } else {
                    resultMap2.put(curDay, 0.0);
                }
            } else
            // third warrant chart
            {
                if (itemValue.getSharestraded() != null) {
                    resultMap1.put(curDay, Double.parseDouble(itemValue.getSharestraded().toString()));
                    if (itemValue.getSharestraded() / 1.0 > maxValue) {
                        maxValue = itemValue.getSharestraded() / 1.0;
                    }
                } else {
                    resultMap1.put(curDay, 0.0);
                }

                double total = 0;
                if (itemValue.getLpbuy() != null)
                    total += itemValue.getLpbuy();
                if (itemValue.getLpsell() != null)
                    total += itemValue.getLpsell();
                if (itemValue.getOthers4Common() != null)
                    total += itemValue.getOthers4Common();
                if (itemValue.getOthers4Further() != null)
                    total += itemValue.getOthers4Further();
                if (itemValue.getFurtherBuy() != null)
                    total += itemValue.getFurtherBuy();
                if (itemValue.getFurtherSell() != null)
                    total += itemValue.getFurtherSell();
                if (total <= 0)
                    return;
                double per = 0.0;
                if (itemValue.getFurtherSell() != null) {
                    per = itemValue.getFurtherSell() / total;
                    per = Math.round(per * 1000);
                    per = per / 1000;
                    resultMap7.put(curDay, per);
                } else
                    resultMap7.put(curDay, 0.0);
                if (itemValue.getFurtherBuy() != null) {
                    per = per + itemValue.getFurtherBuy() / total;
                    per = Math.round(per * 1000);
                    per = per / 1000;
                    resultMap6.put(curDay, per);
                } else
                    resultMap6.put(curDay, 0.0);
                if (itemValue.getOthers4Further() != null) {
                    per = per + itemValue.getOthers4Further() / total;
                    per = Math.round(per * 1000);
                    per = per / 1000;
                    resultMap5.put(curDay, per);
                } else
                    resultMap5.put(curDay, 0.0);
                if (itemValue.getOthers4Common() != null) {
                    per = per + itemValue.getOthers4Common() / total;
                    per = Math.round(per * 1000);
                    per = per / 1000;
                    resultMap4.put(curDay, per);
                } else
                    resultMap4.put(curDay, 0.0);
                if (itemValue.getLpbuy() != null) {
                    per = per + itemValue.getLpbuy() / total;
                    per = Math.round(per * 1000);
                    per = per / 1000;
                    resultMap2.put(curDay, per);
                } else
                    resultMap2.put(curDay, 0.0);
                if (itemValue.getLpsell() != null) {
                    per = per + itemValue.getLpsell() / total;
                    per = Math.round(per * 1000);
                    per = per / 1000;
                    resultMap3.put(curDay, per);
                } else
                    resultMap3.put(curDay, 0.0);

            }
        }

        if (GetType() == 0)// first warrant chart
        {

            TimeSeriesCollection dataset = new TimeSeriesCollection();
            TimeSeriesCollection dataset1 = new TimeSeriesCollection();

            TimeSeries t1 = ETChartUtil.createTimeSeries("1", resultMap1);
            dataset.addSeries(t1);
            TimeSeries t2 = ETChartUtil.createTimeSeries("2", resultMap2);
            dataset.addSeries(t2);
            TimeSeries t3 = ETChartUtil.createTimeSeries("1", resultMap3);
            dataset1.addSeries(t3);

            // System.err.println("map1 size:" + resultMap1.entrySet().size());

            // this.fivePlot.setRenderer(0, new StandardXYItemRenderer());
            this.fivePlot.setDataset(0, dataset);
            NumberAxis rangeAxis0 = (NumberAxis) fivePlot.getRangeAxis(0);
            if (rangeAxis0 != null)
                rangeAxis0.setNumberFormatOverride(new DecimalFormat("0.0%"));
            this.fivePlot.getRenderer(0).setSeriesPaint(0, IVColor);
            this.fivePlot.getRenderer(0).setSeriesPaint(1, HVColor);

            // this.fivePlot.setRenderer(1, new StandardXYItemRenderer());
            // this.fivePlot.mapDatasetToRangeAxis(1, 1);
            NumberAxis rangeAxis1 = ETChartUtil.createNumberAxis(getRangeAxisTextForWarrant(1), true, false);
            configAxisColor(rangeAxis1);
            rangeAxis1.setNumberFormatOverride(new DecimalFormat("0.000"));
            Font xfont = getRangeAxisFont();
            rangeAxis1.setLabelFont(xfont);
            rangeAxis1.setTickLabelFont(xfont);

            this.fivePlot.setDataset(1, dataset1);
            this.fivePlot.setRangeAxis(1, rangeAxis1);
            this.fivePlot.mapDatasetToRangeAxis(1, 1);
            this.fivePlot.setRangeAxisLocation(1, AxisLocation.BOTTOM_OR_RIGHT);
            this.fivePlot.setRenderer(1, new StandardXYItemRenderer());
            this.fivePlot.getRenderer(1).setSeriesPaint(0, wCloseColor);

            IncludedTimeLine timeline = new IncludedTimeLine(SegmentedTimeline.DAY_SEGMENT_SIZE, SegmentedTimeline
                    .firstMondayAfter1900(), existedTimeList);
            this.domainAxisDate.setTimeline(timeline);
            int count = totalItemCount / 4;
            if (maxUnitCount > 0) {
                count = totalItemCount / maxUnitCount;
            }
            if (count <= 0)
                count = 1;
            DateTickUnit dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.DAY, count);
            this.domainAxisDate.setTickUnit(dateTickUnit);
            this.domainAxisDate.setTickMarkPosition(DateTickMarkPosition.START);
            // System.err.println("domainAxisDate Length1:"
            // + this.domainAxisDate.getRange().getLength());

            rangeAxis1.setLabelFont(xfont);
            rangeAxis1.configure();
            double tickcount = rangeAxis1.getRange().getLength() / 4;
            rangeAxis1.setTickUnit(new NumberTickUnit(tickcount));

            if (rangeAxis0 != null) {
                rangeAxis0.setLabel(getRangeAxisTextForWarrant(0));
                rangeAxis0.setLabelFont(ResManager.getFont("SingleChartPanel.rangeAxis0"));
                rangeAxis0.configure();
                double tickcount1 = rangeAxis0.getRange().getLength() / 4;
                rangeAxis0.setTickUnit(new NumberTickUnit(tickcount1));
            }
        } else if (GetType() == 1)// second warrant chart
        {
            TimeSeriesCollection dataset1 = new TimeSeriesCollection();
            TimeSeriesCollection dataset0 = new TimeSeriesCollection();

            TimeSeries t1 = ETChartUtil.createTimeSeries("0", resultMap1);
            dataset1.addSeries(t1);
            TimeSeries t2 = ETChartUtil.createTimeSeries("0", resultMap2);
            dataset0.addSeries(t2);

            this.fivePlot.setDataset(0, dataset1);

            NumberAxis rangeAxis0 = (NumberAxis) fivePlot.getRangeAxis(0);
            if (rangeAxis0 != null)
                rangeAxis0.setNumberFormatOverride(new DecimalFormat("#0%"));

            this.fivePlot.setRenderer(0, new StandardXYItemRenderer());
            this.fivePlot.getRenderer(0).setSeriesPaint(0, percentQtyColor);

            this.fivePlot.setDataset(1, dataset0);

            NumberAxis rangeAxis1 = new NumberAxis();
            configAxisColor(rangeAxis1);
            rangeAxis1.setAutoRangeIncludesZero(false);
            rangeAxis1.setNumberFormatOverride(new DecimalFormat("0.0M"));
            Font xfont = getRangeAxisFont();
            rangeAxis1.setLabelFont(xfont);
            rangeAxis1.setTickLabelFont(xfont);
            rangeAxis1.setUpperMargin(0.15);
            this.fivePlot.setRangeAxis(1, rangeAxis1);
            this.fivePlot.mapDatasetToRangeAxis(1, 1);
            this.fivePlot.setRangeAxisLocation(0, AxisLocation.BOTTOM_OR_RIGHT);
            this.fivePlot.setRangeAxisLocation(1, AxisLocation.BOTTOM_OR_LEFT);

            // XYBarRenderer barRender = new XYBarRenderer(0.20);
            ETXYBarRenderer barRender = new ETXYBarRenderer();
            barRender.setBarPainter(ETXYBarRenderer.getDefaultBarPainter());
            barRender.setMaxBarWidth(8);
            barRender.setShadowVisible(false);
            barRender.setDrawBarOutline(false);

            barRender.setSeriesPaint(0, qtyColor);

            ItemLabelPosition position1 = new ItemLabelPosition(ItemLabelAnchor.OUTSIDE3, TextAnchor.BASELINE_LEFT);
            barRender.setBasePositiveItemLabelPosition(position1);
            ItemLabelPosition position2 = new ItemLabelPosition(ItemLabelAnchor.OUTSIDE9, TextAnchor.BASELINE_RIGHT);
            barRender.setBaseNegativeItemLabelPosition(position2);

            this.fivePlot.setRenderer(1, barRender);

            // System.err.println("domainAxisDate Length2:"
            // + this.domainAxisDate.getRange().getLength());

            IncludedTimeLine timeline = null;
            timeline = new IncludedTimeLine(SegmentedTimeline.DAY_SEGMENT_SIZE, SegmentedTimeline
                    .firstMondayAfter1900(), existedTimeList);
            this.domainAxisDate.setTimeline(timeline);
            int count = totalItemCount / 4;
            if (maxUnitCount > 0) {
                count = totalItemCount / maxUnitCount;
            }
            if (count <= 0)
                count = 1;
            DateTickUnit dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.DAY, count);
            this.domainAxisDate.setTickUnit(dateTickUnit);
            this.domainAxisDate.setTickMarkPosition(DateTickMarkPosition.START);

            xfont = getRangeAxisFont();

            rangeAxis1.setLabel(getRangeAxisTextForWarrant(1));
            rangeAxis1.setLabelFont(xfont);
            rangeAxis1.configure();
            double tickcount = rangeAxis1.getRange().getLength() / 4;
            rangeAxis1.setTickUnit(new NumberTickUnit(tickcount));

            if (rangeAxis0 != null) {
                rangeAxis0.setLabel(getRangeAxisTextForWarrant(0));
                rangeAxis0.setLabelFont(xfont);
                rangeAxis0.setRange(0, 1);
                double tickcount1 = rangeAxis0.getRange().getLength() / 4;
                rangeAxis0.setTickUnit(new NumberTickUnit(tickcount1));
            }
        } else
        // third warrant chart
        {
            TimeSeriesCollection dataset = new TimeSeriesCollection();
            TimeSeriesCollection dataset1 = new TimeSeriesCollection();

            TimeSeries t1 = ETChartUtil.createTimeSeries("0", resultMap1);
            dataset.addSeries(t1);
            TimeSeries t2 = ETChartUtil.createTimeSeries("5", resultMap7);
            dataset1.addSeries(t2);
            TimeSeries t3 = ETChartUtil.createTimeSeries("4", resultMap6);
            dataset1.addSeries(t3);
            TimeSeries t4 = ETChartUtil.createTimeSeries("3", resultMap5);
            dataset1.addSeries(t4);
            TimeSeries t5 = ETChartUtil.createTimeSeries("2", resultMap4);
            dataset1.addSeries(t5);
            TimeSeries t6 = ETChartUtil.createTimeSeries("0", resultMap2);
            dataset1.addSeries(t6);
            TimeSeries t7 = ETChartUtil.createTimeSeries("1", resultMap3);
            dataset1.addSeries(t7);

            this.fivePlot.setDataset(0, dataset);
            this.fivePlot.getRenderer(0).setSeriesPaint(0, wVolumeColor);

            this.fivePlot.setDataset(1, dataset1);
            this.fivePlot.mapDatasetToRangeAxis(1, 1);
            NumberAxis rangeAxis1 = new NumberAxis();
            configAxisColor(rangeAxis1);
            rangeAxis1.setAutoRangeIncludesZero(false);
            rangeAxis1.setNumberFormatOverride(new DecimalFormat("0%"));
            rangeAxis1.setUpperBound(1.0);
            rangeAxis1.setUpperMargin(1.0);
            Font xfont = getRangeAxisFont();
            rangeAxis1.setLabelFont(xfont);
            rangeAxis1.setTickLabelFont(xfont);
            this.fivePlot.setRangeAxis(1, rangeAxis1);
            this.fivePlot.mapDatasetToRangeAxis(1, 1);
            this.fivePlot.setRangeAxisLocation(1, AxisLocation.BOTTOM_OR_RIGHT);

            ETXYBarRenderer barRender = new ETXYBarRenderer();
            barRender.setBarPainter(ETXYBarRenderer.getDefaultBarPainter());
            barRender.setMaxBarWidth(8);
            barRender.setShadowVisible(false);
            barRender.setDrawBarOutline(false);

            barRender.setSeriesPaint(4, boughtColor);
            barRender.setSeriesPaint(5, soldColor);
            barRender.setSeriesPaint(3, othersColor);
            barRender.setSeriesPaint(2, fOthersColor);
            barRender.setSeriesPaint(1, fSoldColor);
            barRender.setSeriesPaint(0, fBoughtColor);
            this.fivePlot.setRenderer(1, barRender);

            IncludedTimeLine timeline = null;
            timeline = new IncludedTimeLine(SegmentedTimeline.DAY_SEGMENT_SIZE, SegmentedTimeline
                    .firstMondayAfter1900(), existedTimeList);
            this.domainAxisDate.setTimeline(timeline);
            int count = totalItemCount / 4;
            if (maxUnitCount > 0) {
                count = totalItemCount / maxUnitCount;
            }
            if (count <= 0)
                count = 1;
            DateTickUnit dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.DAY, count);
            this.domainAxisDate.setTickUnit(dateTickUnit);
            this.domainAxisDate.setTickMarkPosition(DateTickMarkPosition.START);
            // System.err.println("domainAxisDate Length3:"
            // + this.domainAxisDate.getRange().getLength());

            xfont = getRangeAxisFont();

            rangeAxis1.setLabel(getRangeAxisTextForWarrant(1));
            rangeAxis1.setLabelFont(xfont);
            rangeAxis1.configure();
            double tickcount = rangeAxis1.getRange().getLength() / 4;
            rangeAxis1.setTickUnit(new NumberTickUnit(tickcount));
            NumberAxis rangeAxis0 = (NumberAxis) fivePlot.getRangeAxis(0);
            if (rangeAxis0 != null) {
                rangeAxis0.setLabel(getRangeAxisTextForWarrant(0));
                rangeAxis0.setLabelFont(xfont);
                rangeAxis0.configure();
                setNumberAxisFormat(rangeAxis0, maxValue);
                double tickcount1 = rangeAxis0.getRange().getLength() / 4;
                rangeAxis0.setTickUnit(new NumberTickUnit(tickcount1));
            }
        }
    }

    public void setTextForWarrant() {
        Font xFont = getRangeAxisFont();
        if (GetType() == 0) {
            ValueAxis numberAxis0 = this.fivePlot.getRangeAxis(0);
            if (numberAxis0 != null) {
                chageLabelAndFontForAxis(numberAxis0, getRangeAxisTextForWarrant(0), xFont);
            }
            ValueAxis numberAxis1 = this.fivePlot.getRangeAxis(1);
            if (numberAxis1 != null) {
                chageLabelAndFontForAxis(numberAxis1, getRangeAxisTextForWarrant(1), xFont);
            }
        } else if (GetType() == 1) {
            ValueAxis numberAxis0 = this.fivePlot.getRangeAxis(0);
            if (numberAxis0 != null) {
                chageLabelAndFontForAxis(numberAxis0, getRangeAxisTextForWarrant(0), xFont);
            }
            ValueAxis numberAxis1 = this.fivePlot.getRangeAxis(1);
            if (numberAxis1 != null) {
                chageLabelAndFontForAxis(numberAxis1, getRangeAxisTextForWarrant(1), xFont);
            }
        } else {
            ValueAxis numberAxis0 = this.fivePlot.getRangeAxis(0);
            if (numberAxis0 != null) {
                chageLabelAndFontForAxis(numberAxis0, getRangeAxisTextForWarrant(0), xFont);
            }
            ValueAxis numberAxis1 = this.fivePlot.getRangeAxis(1);
            if (numberAxis1 != null) {
                chageLabelAndFontForAxis(numberAxis1, getRangeAxisTextForWarrant(1), xFont);
            }
        }
    }

    private void chageLabelAndFontForAxis(ValueAxis axis, String label, Font font) {
        axis.setLabel(label);
        axis.setLabelFont(font);
    }

    Font enFont = new Font("Arial", Font.PLAIN, 11);
    Font cnFont = ResManager.getFont("SingleChartPanel.cnFont");

    private Font getRangeAxisFont() {
        if (ResManager.getLanguage() == ResManager.ENG) {
            return enFont;
        } else {
            return cnFont;
        }
    }

    private String trimAixName(String text) {
        if(currenCodeSet.size() > 0){
            int type = DataLoadScreen.getWarrantType(currenCodeSet.get(0));
            if (type == DataLoadScreen.SEC_TYPE_WAR_INL) {
            	String[] split = text.split("/");
            	if(split!= null && split.length >1  ){
            		text = split[1];
            	}
            	split = text.split("-");
            	if(split!= null && split.length >1  ){
            		text = split[1];
            	}

            	
            }
        }
        return text;
    }
    
    private String getRangeAxisTextForWarrant(int i) {
        if (GetType() == 0) {
            if (i == 0) {
                if (currenCodeSet.size() > 0
                        && DataLoadScreen.getSecType(currenCodeSet.get(0)) == DataLoadScreen.SEC_TYPE_CBBC) {
                    if (screen != null && !this.screen.isBelongToFIQ()) {
                        return ResManager.getText("MedSingleQuoteScreen.SmallChart.Warrant_HV_AxisName");
                    }
                    return ResManager.getText("SingleQuoteScreen.SmallChart.Warrant_HV_AxisName");
                } else {
                    if (screen != null && !this.screen.isBelongToFIQ()) {
                        return trimAixName(ResManager.getText("MedSingleQuoteScreen.SmallChart.Warrant_IV/HV_AxisName"));
                    }
                    return trimAixName(ResManager.getText("SingleQuoteScreen.SmallChart.Warrant_IV/HV_AxisName"));
                }
            } else if (i == 1) {
                return ResManager.getText("SingleQuoteScreen.SmallChart.Warrant_Close_AxisName");
            }
        } else if (GetType() == 1) {
            if (i == 0) {
                if (screen != null && !this.screen.isBelongToFIQ()) {
                    return ResManager.getText("MedSingleQuoteScreen.SmallChart.Warrant_%Qty_AxisName");
                }
                return ResManager.getText("SingleQuoteScreen.SmallChart.Warrant_%Qty_AxisName");
            } else if (i == 1) {
                if (screen != null && !this.screen.isBelongToFIQ()) {
                    return ResManager.getText("MedSingleQuoteScreen.SmallChart.Warrant_Qty_AxisName");
                }
                return ResManager.getText("SingleQuoteScreen.SmallChart.Warrant_Qty_AxisName");
            }
        } else {
            if (i == 0) {
                return ResManager.getText("SingleQuoteScreen.SmallChart.Warrant_Volume_AxisName");
            } else if (i == 1) {
                return ResManager.getText("SingleQuoteScreen.SmallChart.Warrant_LP_AxisName");
            }
        }
        return "";
    }

    public void ClearData() {
        for (int i = 0; i < this.fivePlot.getDatasetCount(); i++) {
            this.fivePlot.setDataset(i, null);
        }
        NumberAxis rangeAxis = (NumberAxis) this.fivePlot.getRangeAxis(0);
        if (rangeAxis != null)
            rangeAxis.setTickUnit(NumberAxis.DEFAULT_TICK_UNIT);
        NumberAxis rangeAxis1 = (NumberAxis) this.fivePlot.getRangeAxis(1);
        if (rangeAxis1 != null)
            rangeAxis1.setTickUnit(NumberAxis.DEFAULT_TICK_UNIT);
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

        int i = 0;
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        Map<Date, Double> resultMap1 = new HashMap<Date, Double>();// for index
        Map<Date, Double> resultMap2 = new HashMap<Date, Double>();// for future
        Map<Date, Double> resultMap3 = new HashMap<Date, Double>();// for prem
        List<Date> existedTimeList = new ArrayList<Date>(totalItemCount);

        for (i = 0; dates.hasNext(); i++) {
            if (i >= totalItemCount)
                break;
            String date = "";
            FurtureChart5Min Datastruct = null;
            try {
                date = dates.next();
                SimpleDateFormat sdf = ETChartUtil.getDateFormat_GMT8("yyyyMMddHHmm");
                calendar.setTime(sdf.parse(date));
            } catch (Exception e) {
                return;
            }
            Datastruct = dataMap.get(date);
            // System.err.println("date="+date);
            Date date1 = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1,
                                                  calendar.get(Calendar.DAY_OF_MONTH), calendar
                                                          .get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));

            existedTimeList.add(date1);
            if (Datastruct != null) {
                if (Datastruct.getPrice4Index() != null)
                    resultMap1.put(date1, Datastruct.getPrice4Index());
                if (Datastruct.getPrice4Future() != null)
                    resultMap2.put(date1, Datastruct.getPrice4Future());
                if (Datastruct.getPremium() != null)
                    resultMap3.put(date1, Datastruct.getPremium());
            }
        }
        TimeSeriesCollection dataset = new TimeSeriesCollection();
        TimeSeriesCollection dataset1 = new TimeSeriesCollection();
        TimeSeriesCollection dataset2 = new TimeSeriesCollection();

        TimeSeries t1 = ETChartUtil.createSingleTimeSeries("index", resultMap1);
        dataset.addSeries(t1);
        TimeSeries t2 = ETChartUtil.createSingleTimeSeries("future", resultMap2);
        dataset2.addSeries(t2);
        TimeSeries t3 = ETChartUtil.createSingleTimeSeries("prem", resultMap3);
        dataset1.addSeries(t3);
        if (this.GetFutureType() == 0) {
            this.fivePlot.setDataset(0, dataset);
            this.fivePlot.setDataset(1, dataset2);
            this.fivePlot.getRenderer(0).setSeriesPaint(0, HSIColor);
            this.fivePlot.setRenderer(1, new StandardXYItemRenderer());
            this.fivePlot.getRenderer(1).setSeriesPaint(0, FHSIColor);
            if (!getFutureRight()) {
                this.fivePlot.getRenderer(1).setSeriesVisible(0, false);
            }
        } else {
            this.fivePlot.setDataset(dataset1);
        }
        IncludedTimeLine timeline = null;
        timeline = new IncludedTimeLine(SegmentedTimeline.MINUTE_SEGMENT_SIZE,
                SegmentedTimeline.firstMondayAfter1900(), existedTimeList);
        this.domainAxisDate.setTimeline(timeline);
        int count = totalItemCount / 4;
        if (count <= 0)
            count = 1;
        DateTickUnit dateTickUnit = new DateTickUnit(DateTickUnitType.HOUR, 1);// timeline.createDateTickUnit(DateTickUnitType.MINUTE,
        // count);
        this.domainAxisDate.setTickUnit(dateTickUnit);
        this.domainAxisDate.setTickMarkPosition(DateTickMarkPosition.START);
        domainAxisDate.setTickLabelFont(getRangeAxisFont());

        NumberAxis rangeAxis = (NumberAxis) this.fivePlot.getRangeAxis();
        rangeAxis.setTickLabelFont(getRangeAxisFont());
        double tickcount = rangeAxis.getRange().getLength() / 4;
        rangeAxis.setTickUnit(new NumberTickUnit(tickcount));

        fireRangeChanged(existedTimeList.get(0), existedTimeList.get(existedTimeList.size() - 1));
        rangeAxis.configure();
    }

    public void InitFutureGui() {
        if (fivePlot == null) {
            SegmentedTimeline timeline = new SegmentedTimeline(SegmentedTimeline.MINUTE_SEGMENT_SIZE, 1, 0);

            this.domainAxisDate = ETChartUtil.createDomainAxis();
            this.domainAxisDate.setTimeline(timeline);
            this.domainAxisDate.setTickUnit(new DateTickUnit(DateTickUnitType.MINUTE, 20), true, false);
            this.domainAxisDate.setDateFormatOverride(ETChartUtil.getDateFormat_GMT8("HH:mm"));

            NumberAxis rangeAxis = new NumberAxis() {
                protected double calculateLowestVisibleTickValue() {
                    return getRange().getLowerBound();

                }
            };
            rangeAxis.setAutoRangeIncludesZero(false);
            Font xfont = new Font("Arial", Font.PLAIN, 13);
            rangeAxis.setLabelFont(xfont);
            rangeAxis.setTickLabelFont(xfont);
            this.domainAxisDate.setTickLabelFont(xfont);
            fivePlot = new ETXYPlot(null, this.domainAxisDate, rangeAxis, new StandardXYItemRenderer());
            fivePlot.setRangeAxisLocation(AxisLocation.BOTTOM_OR_RIGHT);
            AxisSpace domainSpace = new AxisSpace();
            // domainSpace.setLeft(40);
            domainSpace.setRight(40);
            fivePlot.setFixedRangeAxisSpace(domainSpace);

        }

        JFreeChart chart = new JFreeChart(this.title, JFreeChart.DEFAULT_TITLE_FONT, fivePlot, false);
        this.chartPanel = new ChartPanel(chart);
        this.chartPanel.setDomainZoomable(false);
        this.chartPanel.setRangeZoomable(false);
        this.chartPanel.setMinimumDrawWidth(2);
        this.chartPanel.setMinimumDrawHeight(1);
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL },
        // {2, 30d / 630, 1, 27d / 630, 1, 569d / 630, 2}
                { TableLayout.FILL } }));
        this.add(chartPanel, "0, 0");

        fivePlot.setBackgroundPaint(null);
        chart.setBackgroundPaint(null);
        chartPanel.setBackground(null);
        this.setBackground(Color.WHITE);
    }

    public void SetFutureType(int type) {
        this.FutureType = type;
    }

    public int GetFutureType() {
        return this.FutureType;
    }

    public void setDateList(List<Date> DateList) {
        this.dateList = DateList;
    }

    private void setNumberAxisFormat(NumberAxis axis, double maxValue) {
        NumberFormat format = null;
        double length = axis.getRange().getLength();
        if (maxValue < 1000.0) {
            format = new NumberValueFormat("#0.000");
        } else if (maxValue < 1000000.0) {
            if (length < 100) {
                format = new NumberValueFormat("#0.00K");
            } else {
                format = new NumberValueFormat("#0.0K");
            }
        } else if (maxValue < 1000000000.0) {
            if (length < 100000) {
                format = new NumberValueFormat("#0.00M");
            } else {
                format = new NumberValueFormat("#0.0M");
            }
        } else {
            if (length < 100000000) {
                format = new NumberValueFormat("#0.00B");
            } else {
                format = new NumberValueFormat("#0.0B");
            }
        }
        if (format != null) {
            axis.setNumberFormatOverride(format);
        }
    }

    Color backgroundColor;
    Color gridBorderColor;
    Color gridLineColor;
    Color commonTextColor;

    public void setColor() {
        backgroundColor = ResManager.getColor("SmallChart.Common.background");
        commonTextColor = ResManager.getColor("SmallChart.Common.textColor");
        gridBorderColor = ResManager.getColor("SmallChart.Common.gridborderColor");
        gridLineColor = ResManager.getColor("SmallChart.Common.gridlineColor");
        this.setBackground(backgroundColor);
        setChartConmmonColor();
        if (isSQScreen()) {
            fivePlot.setBackgroundPaint(ResManager.getColor("SmallChart.backgroundColor4SQ"));

        }
    }

    private void setChartConmmonColor() {
        fivePlot.setNotify(false);

        fivePlot.setOutlinePaint(gridBorderColor);
        fivePlot.setDomainGridlinePaint(gridLineColor);
        fivePlot.setRangeGridlinePaint(gridLineColor);

        configAxisColor(fivePlot.getDomainAxis());

        configAxisColor(fivePlot.getRangeAxis());

        if (fivePlot.getRangeAxis(1) != null) {
            configAxisColor(fivePlot.getRangeAxis(1));
        }

        fivePlot.setNotify(true);
    }

    private void configAxisColor(ValueAxis valueAxis) {
        valueAxis.setAxisLinePaint(gridBorderColor);
        valueAxis.setLabelPaint(commonTextColor);
        valueAxis.setTickLabelPaint(commonTextColor);
        valueAxis.setTickMarkPaint(gridBorderColor);
    }

    Color hsiColor;
    Color fhsiColor;

    public void setSeriesColor4HSIAndFHSI(Color hsiColor, Color fhsiColor) {
        this.hsiColor = hsiColor;
        this.fhsiColor = fhsiColor;
        if (this.fivePlot.getDataset() != null) {
            int hsiIndex = this.fivePlot.getDataset().indexOf("HSIS.HSI");
            if (hsiIndex == 0) {
                this.fivePlot.getRenderer(0).setSeriesPaint(hsiIndex, hsiColor);
                this.fivePlot.getRenderer(0).setSeriesPaint(hsiIndex + 1, fhsiColor);
            } else if (hsiIndex == 1) {
                this.fivePlot.getRenderer(0).setSeriesPaint(hsiIndex, hsiColor);
                this.fivePlot.getRenderer(0).setSeriesPaint(hsiIndex - 1, fhsiColor);
            }
        }
    }

    Color aShareColor;
    Color hShareColor;

    public void setSeriesColor4AH(Color aColor, Color hColor) {
        this.aShareColor = aColor;
        this.hShareColor = hColor;
        this.fivePlot.getRenderer(0).setSeriesPaint(0, hColor);
        this.fivePlot.getRangeAxis(0).setTickLabelPaint(hColor);
        if (this.fivePlot.getRangeAxis(1) != null) {
            this.fivePlot.getRenderer(1).setSeriesPaint(0, aColor);
            this.fivePlot.getRangeAxis(1).setTickLabelPaint(aColor);
        }
    }

    Color IVColor, HVColor, wCloseColor;

    public void setSeriesColor4WarrantIVHV(Color IVColor, Color HVColor, Color closeColor) {
        this.IVColor = IVColor;
        this.HVColor = HVColor;
        this.wCloseColor = closeColor;
        this.fivePlot.getRenderer(0).setSeriesPaint(0, IVColor);
        this.fivePlot.getRenderer(0).setSeriesPaint(1, HVColor);
        if (this.fivePlot.getRenderer(1) != null) {
            this.fivePlot.getRenderer(1).setSeriesPaint(0, wCloseColor);
        }
    }

    Color qtyColor, percentQtyColor;

    public void setSeriesColor4WarrantQty(Color qtyColor, Color percentQtyColor) {
        this.qtyColor = qtyColor;
        this.percentQtyColor = percentQtyColor;
        this.fivePlot.getRenderer(0).setSeriesPaint(0, percentQtyColor);
        if (this.fivePlot.getRenderer(1) != null) {
            this.fivePlot.getRenderer(1).setSeriesPaint(0, qtyColor);
        }
    }

    Color wVolumeColor;

    public void setSeriesColor4Volume(Color volumeColor) {
        this.wVolumeColor = volumeColor;
        this.fivePlot.getRenderer(0).setSeriesPaint(0, wVolumeColor);
    }

    Color soldColor, boughtColor, othersColor;

    public void setSeriesColor4WarrantLP(Color soldColor, Color boughtColor, Color othersColor) {
        this.soldColor = soldColor;
        this.boughtColor = boughtColor;
        this.othersColor = othersColor;
        if (this.fivePlot.getRenderer(1) != null) {
            this.fivePlot.getRenderer(1).setSeriesPaint(4, boughtColor);
            this.fivePlot.getRenderer(1).setSeriesPaint(5, soldColor);
            this.fivePlot.getRenderer(1).setSeriesPaint(3, othersColor);
        }
    }

    Color fSoldColor, fBoughtColor, fOthersColor;

    public void setSeriesColor4WarrantLPFurther(Color soldColor, Color boughtColor, Color othersColor) {
        this.fSoldColor = soldColor;
        this.fBoughtColor = boughtColor;
        this.fOthersColor = othersColor;
        if (this.fivePlot.getRenderer(1) != null) {
            this.fivePlot.getRenderer(1).setSeriesPaint(2, fOthersColor);
            this.fivePlot.getRenderer(1).setSeriesPaint(1, fSoldColor);
            this.fivePlot.getRenderer(1).setSeriesPaint(0, fBoughtColor);
        }
    }

    Color HSIColor, FHSIColor;

    public void setSeriesColor4Future(Color hsiColor, Color fhsiColor) {
        this.HSIColor = hsiColor;
        this.FHSIColor = fhsiColor;
        this.fivePlot.getRenderer(0).setSeriesPaint(0, HSIColor);
        if (this.fivePlot.getRenderer(1) != null) {
            this.fivePlot.getRenderer(1).setSeriesPaint(0, FHSIColor);
        }
    }

    public void setChartBackground(Color color) {
        fivePlot.setBackgroundPaint(color);
    }

    com.etnet.ui.comm.Screen screen;

    /**
     * This method is only used for distinct chart in miq
     * 
     * @deprecated
     */
    public void setScreen(com.etnet.ui.comm.Screen screen) {
        this.screen = screen;
    }

    private int maxUnitCount = -1;

    public void setMaxUnitCount(int maxUnitCount) {
        this.maxUnitCount = maxUnitCount;
    }

    public boolean isSQScreen() {
        return isSQScreen;
    }

    public void setSQScreen(boolean isSQScreen) {
        this.isSQScreen = isSQScreen;
    }
}
