package com.etnet.ui.chart;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import org.jfree.chart.ChartMouseEvent;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.ChartRenderingInfo;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.DateTickMarkPosition;
import org.jfree.chart.axis.DateTickUnit;
import org.jfree.chart.axis.DateTickUnitType;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.NumberTickUnit;
import org.jfree.chart.axis.SegmentedTimeline;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.entity.ChartEntity;
import org.jfree.chart.entity.EntityCollection;
import org.jfree.chart.labels.HighLowItemLabelGenerator;
import org.jfree.chart.labels.StandardXYToolTipGenerator;
import org.jfree.chart.labels.XYToolTipGenerator;
import org.jfree.chart.plot.ETXYPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.CandlestickRenderer;
import org.jfree.chart.renderer.xy.ETCandlestickRenderer;
import org.jfree.chart.renderer.xy.ETHighLowRenderer;
import org.jfree.chart.renderer.xy.EtXYAreaRenderer2;
import org.jfree.chart.renderer.xy.StandardXYItemRenderer;
import org.jfree.chart.renderer.xy.XYAreaRenderer;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.chart.urls.StandardXYURLGenerator;
import org.jfree.chart.urls.XYURLGenerator;
import org.jfree.data.Range;
import org.jfree.data.time.Day;
import org.jfree.data.time.Hour;
import org.jfree.data.time.Millisecond;
import org.jfree.data.time.Minute;
import org.jfree.data.time.RegularTimePeriod;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.data.xy.OHLCDataset;
import org.jfree.data.xy.XYDataset;
import org.jfree.ui.RectangleEdge;

import com.etnet.client.IQClient;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.commchart.panel.composite.CombinedChartDataPanel;

public class ETChartUtil {

    public static XYAreaRenderer createXYAreaRenderer(boolean tooltips, boolean urls) {
        XYToolTipGenerator tipGenerator = null;
        if (tooltips) {
            tipGenerator = new StandardXYToolTipGenerator();
        }

        XYURLGenerator urlGenerator = null;
        if (urls) {
            urlGenerator = new StandardXYURLGenerator();
        }
        XYAreaRenderer result = new XYAreaRenderer(XYAreaRenderer.AREA, tipGenerator, urlGenerator);
        result.setOutline(true);
        return result;
    }

    public static EtXYAreaRenderer2 createXYAreaRenderer2(boolean tooltips, boolean urls) {
        XYToolTipGenerator tipGenerator = null;
        if (tooltips) {
            tipGenerator = new StandardXYToolTipGenerator();
        }

        XYURLGenerator urlGenerator = null;
        if (urls) {
            urlGenerator = new StandardXYURLGenerator();
        }
        
        // EtXYAreaRenderer2 result = new EtXYAreaRenderer2(EtXYAreaRenderer2.LINES  + EtXYAreaRenderer2.AREA);
        EtXYAreaRenderer2 result = new EtXYAreaRenderer2(EtXYAreaRenderer2.LINES  + EtXYAreaRenderer2.AREA);
        result.setSeriesPaint(0, new GradientPaint(0.0F, 30.0F, new Color(45,22,47), 0.0F, 300F, Color.red));
        // EtXYAreaRenderer2 result = new EtXYAreaRenderer2(XYAreaRenderer.AREA, tipGenerator, urlGenerator);
        
        //result.setOutline(true);
        result.setOutline(false);
        return result;
    }
    
    public static TimeSeries createTimeSeries(String seriesName, DefaultHighLowDataset dataset) {
        TimeSeries t1 = new TimeSeries(seriesName);
        int itmeCount = dataset.getItemCount(0);
        for (int i = 0; i < itmeCount; i++) {
            t1.addOrUpdate(convertDateToDay(dataset.getXDate(0, i)), dataset.getClose(0, i));
        }
        return t1;
    }

    public static Day convertDateToDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        calendar.setTime(date);
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        return new Day(day, month, year);
    }

    public static TimeSeries createTimeSeries(String seriesName, Map<Day, Double> dataMap) {
        TimeSeries t1 = new TimeSeries(seriesName);
        Iterator<Day> days = dataMap.keySet().iterator();
        while (days.hasNext()) {
            Day day = days.next();
            double value = dataMap.get(day);
            t1.addOrUpdate(day, value);
        }
        return t1;
    }

    public static XYPlot createHighLowPlot(OHLCDataset dataset, ValueAxis domainAxis, ValueAxis rangeAxis) {
        XYItemRenderer renderer = createHighLowRenderer();
        XYPlot subplot = new XYPlot(dataset, domainAxis, rangeAxis, renderer);
        subplot.setDomainCrosshairVisible(true);
        subplot.setRangeCrosshairVisible(true);
        subplot.setDomainCrosshairLockedOnData(true);
        subplot.setRangeCrosshairLockedOnData(false);
        return subplot;
    }

    public static XYPlot createCandlestickPlot(OHLCDataset dataset, ValueAxis domainAxis, ValueAxis rangeAxis) {
        XYItemRenderer renderer = createCandlestickRenderer();
        XYPlot subplot = new ETXYPlot(dataset, domainAxis, rangeAxis, renderer);
        // subplot.setDomainCrosshairVisible(true);
        // subplot.setRangeCrosshairVisible(true);
        subplot.setDomainCrosshairLockedOnData(true);
        subplot.setRangeCrosshairLockedOnData(false);
        return subplot;
    }

    public static XYPlot createDailyMiniCandlestickPlot(DefaultHighLowDataset dataset, DateAxis domainAxis,
            NumberAxis rangeAxis) {
        // XXX Auto-generated method stub
        XYItemRenderer renderer = createCandlestickRenderer();
        XYPlot subplot = new ETXYPlot(dataset, domainAxis, rangeAxis, renderer);
        subplot.setDomainCrosshairVisible(true);
        subplot.setRangeCrosshairVisible(true);
        subplot.setDomainCrosshairLockedOnData(true);
        subplot.setRangeCrosshairLockedOnData(false);
        return subplot;
    }

    public static XYPlot createAreaPlot(OHLCDataset dataset, ValueAxis domainAxis, ValueAxis rangeAxis) {
        XYItemRenderer renderer = createXYAreaRenderer(false, false);
        XYPlot subplot = new XYPlot(dataset, domainAxis, rangeAxis, renderer);
        subplot.setDomainCrosshairVisible(true);
        subplot.setRangeCrosshairVisible(true);
        subplot.setDomainCrosshairLockedOnData(true);
        subplot.setRangeCrosshairLockedOnData(false);
        return subplot;
    }

    public static void setDashLine_TV3(StandardXYItemRenderer renderer, double ratio) {
        final float unit =2.0f;
        // 8,10,20,8 = short, space, long, space
        float dash[]= {4.0f * unit, 5.0f * unit, 10.0f * unit, 4.0f * unit,};
        
        float strokeWidth  =  (float)(CombinedChartDataPanel.default_stroker_size * 1.5 * ratio);
        
        // System.err.println("---strokeWidth=" + strokeWidth +", ratio=" + ratio);
        
        BasicStroke stroke = new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, 
                                                          BasicStroke.JOIN_MITER, 
                                                          10.0f, dash, 0.0f);
        renderer.setStroke(stroke);
        renderer.setDrawSeriesLineAsPath(true);
    }
    
    public static XYPlot createETLinePlot(XYDataset dataSet, ValueAxis domainAxis, NumberAxis rangeAxis) {
    	return createETLinePlot(dataSet, domainAxis, rangeAxis, false);
    }
    
    public static XYPlot createETLinePlot(XYDataset dataSet, ValueAxis domainAxis, NumberAxis rangeAxis, boolean isTV3_Mode) {
    	StandardXYItemRenderer renderer = new StandardXYItemRenderer();
        rangeAxis.setAutoRangeIncludesZero(false);
        XYPlot subplot = new ETXYPlot(dataSet, domainAxis, rangeAxis, renderer);
        subplot.mapDatasetToRangeAxis(1, 1);
        subplot.setOrientation(PlotOrientation.VERTICAL);
        subplot.setDomainCrosshairVisible(false);
        subplot.setRangeCrosshairVisible(false);
        subplot.setDomainCrosshairLockedOnData(true);
        subplot.setRangeCrosshairLockedOnData(false);
        return subplot;
    }

    public static XYPlot createLinePlot(XYDataset dataSet, ValueAxis domainAxis, NumberAxis rangeAxis) {
        XYItemRenderer renderer = new StandardXYItemRenderer();
        rangeAxis.setAutoRangeIncludesZero(false);
        XYPlot subplot = new XYPlot(dataSet, domainAxis, rangeAxis, renderer);
        subplot.mapDatasetToRangeAxis(1, 1);
        subplot.setOrientation(PlotOrientation.VERTICAL);
        subplot.setDomainCrosshairVisible(true);
        subplot.setRangeCrosshairVisible(true);
        subplot.setDomainCrosshairLockedOnData(true);
        subplot.setRangeCrosshairLockedOnData(false);
        return subplot;
    }

    public static ETCandlestickRenderer createCandlestickRenderer() {
        ETCandlestickRenderer candlestickRenderer = new ETCandlestickRenderer();
        candlestickRenderer.setDrawVolume(false); // Very important. I suggest
        // that we disable this
        // feature.
        candlestickRenderer.setUpPaint(Color.RED);
        candlestickRenderer.setDownPaint(ResManager.getColor("ChartHighLowChart_FilledColor"));
        candlestickRenderer.setAutoWidthGap(1);// 设置各个K线图之间的间隔
        candlestickRenderer.setAutoWidthFactor(0.8);
        candlestickRenderer.setUseOutlinePaint(true);
        candlestickRenderer.setCandleWidth(-1);
        candlestickRenderer.setAutoWidthMethod(CandlestickRenderer.WIDTHMETHOD_AVERAGE);// 设置如何对K线图的宽度进行设定
        return candlestickRenderer;
    }

    public static ETHighLowRenderer createHighLowRenderer() {
        ETHighLowRenderer renderer = new ETHighLowRenderer();
        renderer.setBaseToolTipGenerator(new HighLowItemLabelGenerator());
        renderer.setSeriesPaint(0, Color.BLUE);
        return renderer;
    }

    public static DateAxis createDomainAxis() {

        DateAxis rangeAxisDate = new DateAxis(null, IQClient.timeZone_GMT8, Locale.getDefault());
        rangeAxisDate.setAutoRange(true);// 设置不采用自动设置时间范围
        rangeAxisDate.setAutoTickUnitSelection(false);// 设置不采用自动选择刻度值
        rangeAxisDate.setTickMarkPosition(DateTickMarkPosition.START);// 设置标记的位置
        rangeAxisDate.setStandardTickUnits(DateAxis.createStandardDateTickUnits());// 设置标准的时间刻度单位
        rangeAxisDate.setTickUnit(new DateTickUnit(DateTickUnitType.DAY, 10), true, false);// 设置时间刻度的间隔，一般以周为单位
        rangeAxisDate.setDateFormatOverride(getDateFormat_GMT8("MM-dd"));// 设置显示时间的格式
        rangeAxisDate.setTimeline(SegmentedTimeline.newMondayThroughFridayTimeline());// 设置时间线显示的规则，用这个方法就摒除掉了周六和周日
        return rangeAxisDate;
    }

    public static NumberAxis createNumberAxis(String label, boolean autoRange, boolean includesZero) {
        NumberAxis axis = new NumberAxis(label);
        axis.setAutoRange(autoRange);
        axis.setAutoRangeIncludesZero(includesZero);
        return axis;
    }

    public static Date getDateAfterWithoutWeekend(Date date, int afterCount) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeZone(IQClient.timeZone_GMT8);
        cal.setTime(date);
        int realAfterDayCount = afterCount / 5 * 7 + afterCount % 5;
        cal.add(Calendar.DAY_OF_YEAR, realAfterDayCount);
        return cal.getTime();
    }

    public static Point2D transformAxisPointTo2DPoint(Point2D axisPoint, Rectangle2D dataArea, ValueAxis domainAxis,
            RectangleEdge domainAxisEdge, ValueAxis rangeAxis, RectangleEdge rangeAxisEdge) {
        double x2D = domainAxis.valueToJava2D(axisPoint.getX(), dataArea, domainAxisEdge);
        double y2D = rangeAxis.valueToJava2D(axisPoint.getY(), dataArea, rangeAxisEdge);
        return new Point.Double(x2D, y2D);
    }

    public static int getSubPlotIndexByPoint(ChartPanel chartPanel, Point screenPoint) {
        ChartRenderingInfo chartRenderingInfo = chartPanel.getChartRenderingInfo();
        return chartRenderingInfo.getPlotInfo().getSubplotIndex(screenPoint);
    }

    public static RegularTimePeriod convertDateToTimePeriod(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        calendar.setTime(date);
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        return new Day(day, month, year);
    }

    public static boolean isSameDay(Date date1, Date date2) {
        if (date1 == date2) {
            return true;
        }
        if (date1 == null || date2 == null) {
            return false;
        }
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        calendar.setTime(date1);
        int d1 = calendar.get(Calendar.DAY_OF_MONTH);
        int m1 = calendar.get(Calendar.MONTH);
        int y1 = calendar.get(Calendar.YEAR);
        calendar.setTime(date2);
        int d2 = calendar.get(Calendar.DAY_OF_MONTH);
        int m2 = calendar.get(Calendar.MONTH);
        int y2 = calendar.get(Calendar.YEAR);
        return (d1 == d2 && m1 == m2 && y1 == y2);
    }

    public static ChartEntity getChartEntity(ChartPanel chartPanel, int px, int py) {
        Insets insets = chartPanel.getInsets();
        int x = (int) ((px - insets.left) / chartPanel.getScaleX());
        int y = (int) ((py - insets.top) / chartPanel.getScaleY());
        ChartEntity entity = null;
        if (chartPanel.getChartRenderingInfo() != null) {
            EntityCollection entities = chartPanel.getChartRenderingInfo().getEntityCollection();
            if (entities != null) {
                entity = entities.getEntity(x, y);
            }
        }
        return entity;
    }

    public static ChartMouseEvent convertEventToChartEvent(MouseEvent event, ChartPanel chartPanel) {
        Insets insets = chartPanel.getInsets();
        int x = (int) ((event.getX() - insets.left) / chartPanel.getScaleX());
        int y = (int) ((event.getY() - insets.top) / chartPanel.getScaleY());
        ChartEntity entity = null;
        if (chartPanel.getChartRenderingInfo() != null) {
            EntityCollection entities = chartPanel.getChartRenderingInfo().getEntityCollection();
            if (entities != null) {
                entity = entities.getEntity(x, y);
            }
        }
        return new ChartMouseEvent(chartPanel.getChart(), event, entity);
    }

    public static TimeSeries createSingleTimeSeries(String seriesName, DefaultHighLowDataset dataset) {
        TimeSeries t1 = new TimeSeries(seriesName, Minute.class);
        int itmeCount = dataset.getItemCount(0);
        for (int i = 0; i < itmeCount; i++) {
            RegularTimePeriod Covert = convertDateToDayTime(dataset.getXDate(0, i));
            if (Covert == null)
                continue;
            t1.add(Covert, dataset.getClose(0, i));
        }
        return t1;
    }

    public static TimeSeries createSingleTimeSeries(String seriesName, Map<Date, Double> dataMap) {
        TimeSeries t1 = new TimeSeries(seriesName, Minute.class);
        Iterator<Date> days = dataMap.keySet().iterator();
        while (days.hasNext()) {
            Date day = days.next();
            double value = dataMap.get(day);
            RegularTimePeriod Covert = convertDateToDayTime(day);
            if (Covert == null)
                continue;
            t1.addOrUpdate(Covert, value);
        }
        return t1;
    }

    public static TimeSeries createTickTimeSeries(String seriesName, Map<Date, Double> dataMap) {
        TimeSeries t1 = new TimeSeries(seriesName, Millisecond.class);
        Iterator<Date> days = dataMap.keySet().iterator();
        while (days.hasNext()) {
            Date day = days.next();
            double value = dataMap.get(day);
            t1.addOrUpdate(new Millisecond(day), value);
        }
        return t1;
    }

    public static Minute convertDateToDayTime(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        calendar.setTime(date);
        int year = calendar.get(Calendar.YEAR);
        if (year > 9999 || year < 1900)
            return null;
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);
        Hour hour1 = new Hour(hour, new Day(day, month, year));
        return new Minute(minute, hour1);
    }

    public static boolean isSameDate(Date date1, Date date2, int type) {
        if (date1 == date2) {
            return true;
        }
        if (date1 == null || date2 == null) {
            return false;
        }
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        calendar.setTime(date1);
        long value1 = calendar.getTimeInMillis();
        int d1 = calendar.get(Calendar.DAY_OF_MONTH);
        int m1 = calendar.get(Calendar.MONTH);
        int y1 = calendar.get(Calendar.YEAR);
        int h1 = calendar.get(Calendar.HOUR_OF_DAY);
        int M1 = calendar.get(Calendar.MINUTE);
        calendar.setTime(date2);
        long value2 = calendar.getTimeInMillis();
        int d2 = calendar.get(Calendar.DAY_OF_MONTH);
        int m2 = calendar.get(Calendar.MONTH);
        int y2 = calendar.get(Calendar.YEAR);
        int h2 = calendar.get(Calendar.HOUR_OF_DAY);
        int M2 = calendar.get(Calendar.MINUTE);
        if (type == 0)
            return (d1 == d2 && m1 == m2 && y1 == y2 && h1 == h2 && M1 == M2);
        else
            return (value1 == value2);
        // return (d1 == d2 && m1 == m2 && y1 == y2 && h1 == h2 && M1 == M2);
    }

    public static long calculateNumberUnit(long length, int count) {
        return calculateNumberUnit(length, count, 5);
    }

    public static long calculateNumberUnit(long length, int count, int minFactor) {
        long tickLength = Math.round(length * 1.0d / count);
        int i = 0;
        i++;
        long standardTickLength = (tickLength / (minFactor * i)) * (minFactor * i);
        while (standardTickLength > 0 && length / standardTickLength == count) {
            tickLength = standardTickLength;
            i++;
            standardTickLength = (standardTickLength / (minFactor * i)) * (minFactor * i);
        }
        return tickLength;
    }

    public static double calculateNumberUnit(Range range, int count, int decCount) {
        double pointFactor = 1 / Math.pow(10, count);
        long upper = Math.round(range.getUpperBound() / pointFactor);
        long lower = Math.round(range.getLowerBound() / pointFactor);
        long initUnit = Math.round(range.getLength() / pointFactor / count);
        if (initUnit == 0) {
            return 0;
        }
        while (!(upper / initUnit - lower / initUnit == count && upper / (initUnit + 1) - lower / (initUnit + 1) != count)) {
            initUnit++;
            if (initUnit == 0) {
                return 0;
            }
        }
        return initUnit * pointFactor;
    }

    public static void configNumberAxisUnit(NumberAxis mainRangeAxis, int tickCount, double factor) {
        double axisLength = mainRangeAxis.getRange().getLength();
        double axisTickSize = calculateNumberUnit(Math.round(axisLength * factor), tickCount) / factor;
        if (axisTickSize >= 0.001) {
            mainRangeAxis.setTickUnit(new NumberTickUnit(axisTickSize));
        } else {
            mainRangeAxis.setAutoTickUnitSelection(true);
        }
    }

    public static double roundNumber(double value, int decCount) {
        double factor = 1;
        if (decCount >= 0) {
            for (int i = 0; i < decCount; i++) {
                factor *= 10;
            }
        } else {
            for (int i = decCount; i < 0; i++) {
                factor /= 10;
            }
        }
        return Math.round(value * factor) / factor;
    }

    private static Map<String, SimpleDateFormat> dateFormatMap;

    public static SimpleDateFormat getDateFormat_GMT8(String pattern) {
        // if (dateFormatMap == null) {
        // dateFormatMap = new HashMap<String, SimpleDateFormat>();
        // }
        // SimpleDateFormat result = dateFormatMap.get(pattern);
        // if (result == null) {
        // result = new SimpleDateFormat(pattern);
        // result.setTimeZone(IQClient.timeZone);
        // dateFormatMap.put(pattern, result);
        // }
        SimpleDateFormat result = new SimpleDateFormat(pattern);
        result.setTimeZone(IQClient.timeZone_GMT8);
        return result;
    }
    
    public static SimpleDateFormat getDateFormat(String pattern, TimeZone zone) {
        // if (dateFormatMap == null) {
        // dateFormatMap = new HashMap<String, SimpleDateFormat>();
        // }
        // SimpleDateFormat result = dateFormatMap.get(pattern);
        // if (result == null) {
        // result = new SimpleDateFormat(pattern);
        // result.setTimeZone(IQClient.timeZone);
        // dateFormatMap.put(pattern, result);
        // }
        SimpleDateFormat result = new SimpleDateFormat(pattern);
        result.setTimeZone(zone);
        return result;
    }
    
    public static SimpleDateFormat getDateFormat_GMT0(String pattern) {
        // if (dateFormatMap == null) {
        // dateFormatMap = new HashMap<String, SimpleDateFormat>();
        // }
        // SimpleDateFormat result = dateFormatMap.get(pattern);
        // if (result == null) {
        // result = new SimpleDateFormat(pattern);
        // result.setTimeZone(IQClient.timeZone);
        // dateFormatMap.put(pattern, result);
        // }
        SimpleDateFormat result = new SimpleDateFormat(pattern);
        result.setTimeZone(IQClient.timeZone_GMT0);
        return result;
    }

    public static TimeZone getTimeZone(String currentCode) {
    	return getTimeZone(currentCode, false);
    }
    
    public static TimeZone getTimeZone(String currentCode, boolean isDailychart) {
    	
    	TimeZone zone =IQClient.timeZone_GMT8;
    	//System.err.println("--this.currentCode=" + this.currentCode);
    	HashMap<String, String> map = new HashMap<String, String>();
    	map.put(".FTSE", "Europe/London");
    	map.put("UKX", "Europe/London");
    	map.put(".DJI", "America/New_York");
    	map.put("!DJI", "America/New_York");
    	map.put(".INX", "America/New_York");
    	map.put("!SPX", "America/New_York");
    	map.put(".FCHI", "Europe/Paris");
    	map.put("PX1", "Europe/Paris");
    	map.put(".GDAX", "Europe/Berlin");
    	map.put("DAX", "Europe/Berlin");
    	
    	// map.put("USxx", "America/New_York");
    	map.put("FOREX_xx", "Asia/Hong_Kong");
    	// map.put("FOREX", "Europe/London");
    	map.put("DailyChart_xx", "GMT+00:00");
    	map.put("DTRSYYC_xx", "America/New_York");
    	
    	//DTRSYYC_
        	//FOREX.AUD/USD or FOREX.USD/HKD
 
   		if(currentCode.startsWith("DTRSYYC_")) {	 
        	if(isDailychart) {
        		zone= IQClient.timeZone_GMT0; 
        	} else {
        		String timezoneString = map.get("DTRSYYC_xx");
        		zone= java.util.TimeZone.getTimeZone(timezoneString);
        	}
    	} else if(currentCode.startsWith("FOREX.")) {	 
        	if(isDailychart) {
        		zone= IQClient.timeZone_GMT0; 
        	} else {
        		String timezoneString = map.get("FOREX_xx");
        		zone= java.util.TimeZone.getTimeZone(timezoneString);
        	}
    	} else if(map.containsKey(currentCode)){
        	if(isDailychart) {
        		zone= IQClient.timeZone_GMT0; 
        	} else {
        		String timezoneString = map.get(currentCode);
        		zone= java.util.TimeZone.getTimeZone(timezoneString);
        	}
    	} else {
    		zone =IQClient.timeZone_GMT8;
    	}
    	
        return zone;
    }

    public static BufferedImage getImage(Component comp) {
        if (comp == null) {
            throw new IllegalArgumentException("Null 'comp' argument.");
        }
        BufferedImage image = new BufferedImage(comp.getWidth(), comp.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        comp.print(g2);
        g2.dispose();
        return image;
    }

    public static void saveAsImageFile(File file, String formatName, BufferedImage image) {
        if (file == null) {
            throw new IllegalArgumentException("Null 'file' argument.");
        }
        OutputStream out = null;
        try {
            out = new BufferedOutputStream(new FileOutputStream(file));
        } catch (FileNotFoundException e1) {
            e1.printStackTrace();
        }
        if (out != null) {
            try {
                ImageIO.write(image, formatName, out);
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                try {
                    out.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static void exportChartFile(Component comp) {

        String defaultFilePath = System.getProperty("user.home");
        JFileChooser chooser = new JFileChooser(new File(defaultFilePath)) {
            @Override
            public void approveSelection() {
                String pathName = getSelectedFile().getAbsoluteFile().getPath();
                File f = new File(pathName);
                this.setSelectedFile(f);
                super.approveSelection();
            }

            public boolean accept(java.io.File f) {
                if (f.isDirectory())
                    return true;
                return f.getName().endsWith(".jpg");
            }

        };

        try {
            LookAndFeel tempLookAndFeel = UIManager.getLookAndFeel();
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            chooser.updateUI();
            UIManager.setLookAndFeel(tempLookAndFeel);

            chooser.setAcceptAllFileFilterUsed(true);
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

            String path = "chart.jpg";
            chooser.setSelectedFile(new File(path));

            int option = chooser.showSaveDialog(comp.getParent());
            if (option != JFileChooser.APPROVE_OPTION) {
                return;
            }
            path = chooser.getSelectedFile().getAbsolutePath();

            String fileName = path;
            String formatName = "JPEG";
            File file = new File(fileName);
            saveAsImageFile(file, formatName, getImage(comp));

        } catch (ClassNotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (InstantiationException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (UnsupportedLookAndFeelException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        // LookAndFeel tempLookAndFeel = UIManager.getLookAndFeel();

    }

}
