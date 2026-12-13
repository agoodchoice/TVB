package com.etnet.ui.chart.commchart.bean;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Rectangle2D;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.jfree.chart.annotations.BaseXYAnnotation;
import org.jfree.chart.axis.AxisState;
import org.jfree.chart.axis.DateTickUnit;
import org.jfree.chart.axis.DateTickUnitType;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.NumberTick;
import org.jfree.chart.axis.NumberTickUnit;
import org.jfree.chart.axis.SegmentedTimeline;
import org.jfree.chart.axis.Tick;
import org.jfree.chart.entity.XYAnnotationEntity;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.Range;
import org.jfree.data.time.Day;
import org.jfree.data.time.RegularTimePeriod;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.date.DateUtilities;
import org.jfree.ui.RectangleAnchor;
import org.jfree.ui.RectangleEdge;
import org.jfree.ui.TextAnchor;
import org.jfree.util.ObjectUtilities;

import com.etnet.client.IQClient;
import com.etnet.storage.struct.fieldstruct.chartstruct.tilinestruct.TiPointStruct;
import com.etnet.ti.SmaCalculator;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.PopupTiSelectionPane;
import com.etnet.ui.chart.TiParameterPanel;
import com.etnet.ui.chart.commchart.common.FixableUnitNumberAxis;
import com.etnet.ui.chart.commchart.common.FixedLabelNumberAxis;
import com.etnet.ui.chart.commchart.common.IncludedTimeLine;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.composite.components.ETNumberAxis;
import com.etnet.ui.chart.resource.DataModel;

public class ChartDataUtil {

    private static DecimalFormat dateNumberFormat = new DecimalFormat("#00");
    private static SimpleDateFormat dayFormat = new SimpleDateFormat("dd/MM");
    private static SimpleDateFormat monthFormat = new SimpleDateFormat("MM/yyyy");
    private static SimpleDateFormat yearFormat = new SimpleDateFormat("yyyy");

    public static SimpleDateFormat getDateFormat(String timeType) {
        SimpleDateFormat format;
        if (isEqualDayTimeType(timeType)) {
            format = ETChartUtil.getDateFormat_GMT8("yyyyMMdd");
        } else if (isEqualMinuteTimeType(timeType)) {
            format = ETChartUtil.getDateFormat_GMT8("yyyyMMddHHmm");
        } else {
            format = ETChartUtil.getDateFormat_GMT8("yyyyMMdd");
        }
        return format;
    }

    public static SimpleDateFormat getOPHLDateFormat(String timeType) {
        SimpleDateFormat format;
        if (isEqualDayTimeType(timeType)) {
            format = ETChartUtil.getDateFormat_GMT8("dd/MM/yyyy");
        } else if (isEqualMinuteTimeType(timeType)) {
            format = ETChartUtil.getDateFormat_GMT8("dd/MM/yyyy HH:mm");
        } else {
            format = ETChartUtil.getDateFormat_GMT8("yyyyMMdd");
        }
        return format;
    }

    public static Date createDate(Calendar calendar, String timeType) {
        Date date;
        if (isEqualDayTimeType(timeType)) {
            date = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar
                    .get(Calendar.DAY_OF_MONTH));
        } else if (isEqualMinuteTimeType(timeType)) {
            date = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar
                    .get(Calendar.DAY_OF_MONTH), calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));
        } else {
            date = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar
                    .get(Calendar.DAY_OF_MONTH));
        }
        return date;
    }

    public static IncludedTimeLine createIncludedTimeLine(String timeType, List<Date> existedTimeList) {
        IncludedTimeLine includedTimeLine;
        if (isEqualDayTimeType(timeType)) {
            includedTimeLine = new IncludedTimeLine(SegmentedTimeline.DAY_SEGMENT_SIZE, SegmentedTimeline
                    .firstMondayAfter1900(), existedTimeList);
        } else if (isEqualMinuteTimeType(timeType)) {
            includedTimeLine = new IncludedTimeLine(SegmentedTimeline.MINUTE_SEGMENT_SIZE, SegmentedTimeline
                    .firstMondayAfter1900(), existedTimeList);
        } else {
            includedTimeLine = new IncludedTimeLine(SegmentedTimeline.DAY_SEGMENT_SIZE, SegmentedTimeline
                    .firstMondayAfter1900(), existedTimeList);
        }
        return includedTimeLine;
    }

    public static DateTickUnit createDateTickUnit(String timeType, IncludedTimeLine timeline, int size) {
        DateTickUnit dateTickUnit;
        if (isEqualDayTimeType(timeType)) {
            dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.DAY, size);
        } else if (isEqualMinuteTimeType(timeType)) {
            dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.MINUTE, size);
        } else {
            dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.DAY, size);
        }
        return dateTickUnit;
    }

    public static long createStartValue(String timeType, UtilParameter para) {
        Long startValue;
        long unitValueLength = para.getTimeline().getSegmentSize();
        if (isEqualDayTimeType(timeType)) {
            long start = ETChartUtil.convertDateToTimePeriod(para.getVisibleStartValue()).getStart().getTime();
            startValue = para.getTimeline().toMillisecond(
                                                          para.getTimeline().toTimelineValue(start)
                                                                  - (long) (0.8 * unitValueLength));
        } else if (isEqualMinuteTimeType(timeType)) {
            RegularTimePeriod startCovert = ETChartUtil.convertDateToDayTime(para.getVisibleStartValue());
            if (startCovert == null) {
                para.getChartPanel().getChart().setNotify(true);
                return 0;
            }
            long start = startCovert.getStart().getTime();
            startValue = para.getTimeline().toMillisecond(
                                                          para.getTimeline().toTimelineValue(start)
                                                                  - (long) (0.8 * unitValueLength));
        } else {
            long start = ETChartUtil.convertDateToTimePeriod(para.getVisibleStartValue()).getStart().getTime();
            startValue = para.getTimeline().toMillisecond(
                                                          para.getTimeline().toTimelineValue(start)
                                                                  - (long) (0.8 * unitValueLength));
        }
        return startValue;
    }

    public static long createEndValue(String timeType, UtilParameter para) {
        Long endValue;
        SegmentedTimeline timeline = para.getTimeline();
        long unitValueLength = timeline.getSegmentSize();
        Date visibleEndValue = para.getVisibleEndValue();
        int endDummyCount = para.getEndDummyCount();
        if (isEqualDayTimeType(timeType)) {
            long end = ETChartUtil.convertDateToTimePeriod(visibleEndValue).getEnd().getTime();
            endValue = timeline.toMillisecond(timeline.toTimelineValue(end)
                    + (long) ((endDummyCount - 0.2) * unitValueLength));
        } else if (isEqualMinuteTimeType(timeType)) {
            RegularTimePeriod endCovert = ETChartUtil.convertDateToDayTime(visibleEndValue);
            if (endCovert == null) {
                para.getChartPanel().getChart().setNotify(true);
                return 0;
            }
            long end = endCovert.getEnd().getTime();
            endValue = timeline.toMillisecond(timeline.toTimelineValue(end)
                    + (long) ((endDummyCount - 0.2) * unitValueLength));
        } else {
            long end = ETChartUtil.convertDateToTimePeriod(visibleEndValue).getEnd().getTime();
            endValue = timeline.toMillisecond(timeline.toTimelineValue(end)
                    + (long) ((endDummyCount - 0.2) * unitValueLength));
        }
        return endValue;
    }

    public static boolean isSameTimeQuantumByTimeType(String timeType, long date1, long date2) {
        Calendar firstDate = getIQCalendar();
        firstDate.setTimeInMillis(date1);
        Calendar secondDate = getIQCalendar();
        secondDate.setTimeInMillis(date2);
        if (isEqualMinuteTimeType(timeType)) {// check if same day by "dd/MM/yyyy"
            return firstDate.get(Calendar.DAY_OF_MONTH) == secondDate.get(Calendar.DAY_OF_MONTH)
                    && firstDate.get(Calendar.MONTH) == secondDate.get(Calendar.MONTH)
                    && firstDate.get(Calendar.YEAR) == secondDate.get(Calendar.YEAR);
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_WEEKLY)
                || timeType.equalsIgnoreCase(IChart.TIME_TYPE_DAILY)) { // check if same day by "MM/yyyy"
            return firstDate.get(Calendar.MONTH) == secondDate.get(Calendar.MONTH)
                    && firstDate.get(Calendar.YEAR) == secondDate.get(Calendar.YEAR);
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_MONTHLY)) {// check if same year by "yyyy"
            return firstDate.get(Calendar.YEAR) == secondDate.get(Calendar.YEAR);
        }
        return false;
    }

    public static ValueMarker createValueMarker(String timeType, long curDate, Font newFont, double millis) {
        Calendar calendar = getIQCalendar();
        calendar.setTimeInMillis(curDate);
        ValueMarker originalEnd = new ValueMarker(millis);
        originalEnd.setPaint(Color.gray);
        originalEnd.setLabelPaint(Color.BLUE);
        originalEnd.setLabelFont(newFont);
        originalEnd.setLabelAnchor(RectangleAnchor.TOP);
        originalEnd.setLabelTextAnchor(TextAnchor.TOP_CENTER);
        String label = "";
        if (isEqualMinuteTimeType(timeType)) {
            label = dayFormat.format(calendar.getTime());
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_WEEKLY)
                || timeType.equalsIgnoreCase(IChart.TIME_TYPE_DAILY)) {
            label = monthFormat.format(calendar.getTime());
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_MONTHLY)) {
            label = yearFormat.format(calendar.getTime());
        }
        originalEnd.setLabel(label);
        return originalEnd;
    }

    private static Calendar getIQCalendar() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        return calendar;
    }

    public static double getMillis(String timeType, DefaultHighLowDataset dataset, int i) {
        double millis = 0;
        if (isEqualDayTimeType(timeType)) {
            RegularTimePeriod start = ETChartUtil.convertDateToTimePeriod(new Date((long) dataset.getXValue(0, i)));
            millis = start.getFirstMillisecond();
        } else if (isEqualMinuteTimeType(timeType)) {
            millis = dataset.getXValue(0, i);
        } else {
            RegularTimePeriod start = ETChartUtil.convertDateToTimePeriod(new Date((long) dataset.getXValue(0, i)));
            millis = start.getFirstMillisecond();
        }
        return millis;
    }

    public static RegularTimePeriod stringToDay(String timeType, String date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        try {
            calendar.setTimeInMillis(ChartDataUtil.getDateFormat(timeType).parse(date).getTime());
        } catch (Exception e) {
            return null;
        }
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        if (isEqualDayTimeType(timeType)) {
            return new Day(day, month, year);
        } else if (isEqualMinuteTimeType(timeType)) {
            Date tempDate = DateUtilities.createDate(year, month, day, calendar.get(Calendar.HOUR_OF_DAY), calendar
                    .get(Calendar.MINUTE));
            return ETChartUtil.convertDateToDayTime(tempDate);
        }
        return new Day(day, month, year);
    }

    public static void addLine(String timeType, TimeSeries line, TiPointStruct struct, String date) {
        RegularTimePeriod day = stringToDay(timeType, date);
        if (day == null) {
            return;
        }
        line.addOrUpdate(day, struct.getValue());
    }

    public static void putDataForDayMap(String timeType, Map<Day, Double> resultMap, TiPointStruct struct, String date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        try {
            calendar.setTimeInMillis(ChartDataUtil.getDateFormat(timeType).parse(date).getTime());
        } catch (Exception e) {
            return;
        }
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        if (isEqualDayTimeType(timeType)) {
            resultMap.put(new Day(day, month, year), struct.getValue());
        }
    }

    public static void putDataForDataMap(String timeType, Map<Date, Double> resultMap1, TiPointStruct struct,
            String date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        try {
            calendar.setTimeInMillis(ChartDataUtil.getDateFormat(timeType).parse(date).getTime());
        } catch (Exception e) {
            return;
        }
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        if (isEqualMinuteTimeType(timeType)) {
            Date tempDate = DateUtilities.createDate(year, month, day, calendar.get(Calendar.HOUR_OF_DAY), calendar
                    .get(Calendar.MINUTE));
            resultMap1.put(tempDate, struct.getValue());
        }
    }

    public static TimeSeries createTimeSeries(String timeType, String tiLineName, Map<Day, Double> resultMap,
            Map<Date, Double> resultMap1) {
        TimeSeries t1;
        if (isEqualDayTimeType(timeType)) {
            t1 = ETChartUtil.createTimeSeries(tiLineName, resultMap);
        } else if (isEqualMinuteTimeType(timeType)) {
            t1 = ETChartUtil.createSingleTimeSeries(tiLineName, resultMap1);
        } else {
            t1 = ETChartUtil.createTimeSeries(tiLineName, resultMap);
        }
        return t1;
    }

    public static NumberAxis createTIRangeAxis(Integer tiID) {
        if (tiID == null) {
            tiID = 9999;
        }
        switch (tiID) {
        case TiParameterPanel.AddedTI_TUR:
        case TiParameterPanel.AddedTI_VOL: {
            ETNumberAxis axis = new ETNumberAxis() {
                private static final long serialVersionUID = 1L;

                public void configure() {
                    super.configure();
                    setRange(new Range(0, getUpperBound()), false, false);
                }
            };
            axis.setTickGap(0);
            // axis.setUpperMargin(0.8);
            return axis;
        }
        case TiParameterPanel.AddedTI_RSI:
        case TiParameterPanel.AddedTI_STC2:
        case TiParameterPanel.AddedTI_STC: {
            FixedLabelNumberAxis axis = new FixedLabelNumberAxis() {
                private static final long serialVersionUID = 1L;

                protected void autoAdjustRange() {
                    super.autoAdjustRange();
                    Range range = getRange();
                    double lower = range.getLowerBound();
                    double upper = range.getUpperBound();
                    setRange(new Range(Math.min(0, lower), Math.max(upper, 100)), false, false);
                }
            };
            axis.setLabelValueList(new ArrayList<Double>() {
                {
                    add(0d);
                    add(20d);
                    add(50d);
                    add(80d);
                    add(100d);
                }
            });
            return axis;
        }

        case TiParameterPanel.AddedTI_MTM: {
            NumberAxis axis = new NumberAxis() {
                public List refreshTicks(Graphics2D g2, AxisState state, Rectangle2D dataArea, RectangleEdge edge) {
                    List result = super.refreshTicks(g2, state, dataArea, edge);
                    Tick tick = new NumberTick(100, "100", TextAnchor.CENTER_LEFT, TextAnchor.CENTER_LEFT, 0);
                    result.add(tick);
                    return result;
                }
            };
            return axis;
        }
        case TiParameterPanel.AddedTI_William: {
            NumberAxis axis = new NumberAxis();
            axis.setAutoRange(false);
            axis.setRange(-110, 30);
            axis.setTickUnit(new NumberTickUnit(50));
            return axis;
        }
        case TiParameterPanel.AddedTI_PB: {
            NumberAxis axis = new NumberAxis();
            axis.setTickUnit(new NumberTickUnit(50));
            return axis;
        }

        case TiParameterPanel.AddedTI_MACD: {
            NumberAxis rangeAxis = new ETNumberAxis() {
                private static final long serialVersionUID = 1L;

                public void configure() {
                    super.configure();
                    double lower = getLowerBound();
                    double upper = getUpperBound();
                    double newUpper = Math.max(Math.abs(lower), Math.abs(upper));
                    setRange(new Range(-newUpper, newUpper), false, false);
                }
            };
            rangeAxis.setUpperMargin(0.35);
            return rangeAxis;
        }
        case PopupTiSelectionPane.AddedTI_ROC: {
            FixableUnitNumberAxis rangeAxis = new FixableUnitNumberAxis() {
                public void configure() {
                    super.configure();
                    double upper = getUpperBound();
                    if (upper > 0) {
                        setRange(new Range(Math.min(0, getLowerBound()), getUpperBound()), false, false);
                    } else {
                        setRange(new Range(getLowerBound(), 0), false, false);
                    }
                }
            };
            rangeAxis.setFixedUnitCount(2);
            return rangeAxis;
        }
        }
        FixableUnitNumberAxis rangeAxis = new FixableUnitNumberAxis();
        rangeAxis.setFixedUnitCount(2);
        return rangeAxis;
    }

    public static DateFormat getDomainAxisDateDateFormat(String timeType) {
        SimpleDateFormat format;
        if (isEqualDayTimeType(timeType)) {
            format = ETChartUtil.getDateFormat_GMT8("dd/MM");
        } else if (isEqualMinuteTimeType(timeType)) {
            format = ETChartUtil.getDateFormat_GMT8("HH:mm");
        } else {
            format = ETChartUtil.getDateFormat_GMT8("dd/MM");
        }
        return format;
    }

    public static int indexOfDayInDataset(String timeType, Date date, DefaultHighLowDataset hlDataset) {
        int i = 0;
        if (isEqualDayTimeType(timeType)) {
            while (i < hlDataset.getItemCount(0)) {
                if (ETChartUtil.isSameDay(hlDataset.getXDate(0, i), date))
                    return i;
                i++;
            }
        } else {
            while (i < hlDataset.getItemCount(0)) {
                if (ETChartUtil.isSameDate(hlDataset.getXDate(0, i), date, 0))
                    return i;
                i++;
            }
        }
        return -1;
    }

    public static int indexOfPreviouseDayInDataset(String timeType, Date date, DefaultHighLowDataset hlDataset) {
        int i = 0;
        if (isEqualDayTimeType(timeType)) {
            while (i < hlDataset.getItemCount(0)) {
                if ((ETChartUtil.isSameDay(hlDataset.getXDate(0, i), date))) {
                    return i;
                } else if (date.getTime() < hlDataset.getXDate(0, i).getTime()) {
                    return i - 1;
                } else if (date.getTime() > hlDataset.getXDate(0, i).getTime() && i == hlDataset.getItemCount(0) - 1) {
                    return i;
                }
                i++;
            }
        } else {
            while (i < hlDataset.getItemCount(0)) {
                if (ETChartUtil.isSameDate(hlDataset.getXDate(0, i), date, 0)) {
                    return i;
                } else if (date.getTime() < hlDataset.getXDate(0, i).getTime()) {
                    return i - 1;
                } else if (date.getTime() > hlDataset.getXDate(0, i).getTime() && i == hlDataset.getItemCount(0) - 1) {
                    return i;
                }
                i++;
            }
        }
        return -1;
    }

    public static boolean isEqualDayTimeType(String timeType) {
        if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_DAILY) || timeType.equalsIgnoreCase(IChart.TIME_TYPE_WEEKLY)
                || timeType.equalsIgnoreCase(IChart.TIME_TYPE_MONTHLY)) {
            return true;
        } else {
            return false;
        }
    }

    public static boolean isEqualMinuteTimeType(String timeType) {
        if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_1_MIN) || timeType.equalsIgnoreCase(IChart.TIME_TYPE_5_MIN)
                || timeType.equalsIgnoreCase(IChart.TIME_TYPE_15_MIN)
                || timeType.equalsIgnoreCase(IChart.TIME_TYPE_30_MIN)
                || timeType.equalsIgnoreCase(IChart.TIME_TYPE_HOUR)) {
            return true;
        } else {
            return false;
        }
    }

    public static void addOrUpdate(String timeType, DefaultHighLowDataset dataset, TimeSeries t1) {
        int itmeCount = dataset.getItemCount(0);
        for (int i = 0; i < itmeCount; i++) {
            if (isEqualDayTimeType(timeType)) {
                t1.addOrUpdate(ETChartUtil.convertDateToDay(dataset.getXDate(0, i)), dataset.getClose(0, i));
            } else if (isEqualMinuteTimeType(timeType)) {
                t1.addOrUpdate(ETChartUtil.convertDateToDayTime(dataset.getXDate(0, i)), dataset.getClose(0, i));
            }
        }
    }

    public static List<Date> changeMinuteDateStrToDate(List<String> dateStrList) {
        List<Date> existedTimeList = new ArrayList<Date>();
        for (int i = 0; i < dateStrList.size(); i++) {
            String startDate = dateStrList.get(i);
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeZone(IQClient.timeZone_GMT8);
            try {
                SimpleDateFormat sdf = ETChartUtil.getDateFormat_GMT8("yyyyMMddHHmm");
                calendar.setTime(sdf.parse(startDate));
            } catch (Exception e) {
                return null;
            }
            Date dateStart = DateUtilities
                    .createDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar
                            .get(Calendar.DAY_OF_MONTH), calendar.get(Calendar.HOUR_OF_DAY), calendar
                            .get(Calendar.MINUTE));
            existedTimeList.add(dateStart);
        }
        return existedTimeList;
    }

    public static GeneralPath createArrow(double x1, double y1, double x2, double y2) {
        double L = 4;
        double H = 10;
        double awrad = Math.atan(L / H);
        double arraow_len = Math.sqrt(L * L + H * H);
        double[] arrXY_1 = rotateVec((float) (x2 - x1), (float) (y2 - y1), awrad, true, arraow_len);
        double[] arrXY_2 = rotateVec((float) (x2 - x1), (float) (y2 - y1), -awrad, true, arraow_len);

        float arrowLeftX = (float) (x2 - arrXY_1[0]);
        float arrowLeftY = (float) (y2 - arrXY_1[1]);
        float arrowRightX = (float) (x2 - arrXY_2[0]);
        float arrowRightY = (float) (y2 - arrXY_2[1]);

        GeneralPath arrow = new GeneralPath();
        arrow.moveTo((float) x2, (float) y2);
        arrow.lineTo((float) arrowLeftX, (float) arrowLeftY);
        arrow.lineTo((float) arrowRightX, (float) arrowRightY);
        arrow.moveTo((float) x2, (float) y2);
        arrow.closePath();
        return arrow;
    }

    public static BaseXYAnnotation findAnnotationByEntity(XYPlot plot, XYAnnotationEntity entity) {
        BaseXYAnnotation annotation = null;
        Iterator annotations = plot.getAnnotations().iterator();
        while (annotations.hasNext()) {
            annotation = (BaseXYAnnotation) annotations.next();
            if (ObjectUtilities.equal(entity.getToolTipText(), annotation.getToolTipText())
                    && ObjectUtilities.equal(entity.getURLText(), annotation.getURL())) {
                return annotation;
            }
        }
        return null;
    }

    /**
     * used to calculate the arrow point
     * 
     * @param f
     * @param g
     * @param ang
     * @param isChgLen
     * @param newLen
     * @return
     */
    private static double[] rotateVec(float f, float g, double ang, boolean isChgLen, double newLen) {
        // 矢量旋转函数，参数含义分别是x分量、y分量、旋转角、是否改变长度、新长度
        double mathstr[] = new double[2];
        double vx = f * Math.cos(ang) - g * Math.sin(ang);
        double vy = f * Math.sin(ang) + g * Math.cos(ang);
        if (isChgLen) {
            double d = Math.sqrt(vx * vx + vy * vy);
            vx = vx / d * newLen;
            vy = vy / d * newLen;
            mathstr[0] = vx;
            mathstr[1] = vy;
        }
        return mathstr;
    }

    public static double[] calDefaultParallelOffset(double x1, double y1, double x2, double y2, double paralleGap) {
        double[] result = new double[2];
        double xlength = x2 - x1;
        double ylength = y2 - y1;
        double lineLength = Math.sqrt(xlength * xlength + ylength * ylength);
        double sinValue = ylength / lineLength;
        double cosValue = xlength / lineLength;
        result[0] = -paralleGap * sinValue;
        result[1] = paralleGap * cosValue;
        return result;
    }

    public static boolean isVisibleTiLine(String lineName, DataModel dataModel) {
        if (lineName == null || lineName.equals("")) {
            return false;
        }
        if (dataModel != null) {
            if (lineName.equals(SmaCalculator.subTiName[0]) && !dataModel.isSma1()) {
                return false;
            } else if (lineName.equals(SmaCalculator.subTiName[1]) && !dataModel.isSma2()) {
                return false;
            } else if (lineName.equals(SmaCalculator.subTiName[2]) && !dataModel.isSma3()) {
                return false;
            } else if (lineName.equals(SmaCalculator.subTiName[3]) && !dataModel.isSma4()) {
                return false;
            } else if (lineName.equals(SmaCalculator.subTiName[4]) && !dataModel.isSma5()) {
                return false;
            }
        }
        return true;
    }
}
