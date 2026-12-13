package com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.DateTick;
import org.jfree.ui.RectangleEdge;
import org.jfree.ui.TextAnchor;

import com.etnet.ui.chart.commchart.common.ETChartVisibleRangeModel;

public abstract class AbstractDateAxisHandler {
	TimeZone zone = null;
    public void setTimeZone(TimeZone zone) {
    	this.zone = zone;
    	format_day.setTimeZone(zone);
    	format_Month.setTimeZone(zone);
    	format_Year.setTimeZone(zone);
    	format_Hour.setTimeZone(zone);
    	format_Day.setTimeZone(zone);
    }
    
    private AbstractDateAxisHandler nextDateAxisHandler;
    private SimpleDateFormat format_day = new SimpleDateFormat("dd");
    private SimpleDateFormat format_Month = new SimpleDateFormat("M");
    private SimpleDateFormat format_Year = new SimpleDateFormat("yyyy");
    private SimpleDateFormat format_Hour = new SimpleDateFormat("HH:mm");
    private SimpleDateFormat format_Day = new SimpleDateFormat("dd/MM");
    private String[] enMonth = { "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sept", "Oct", "Nov", "Dec" };
    private String[] chMonth = { "\u4e00\u6708", "\u4e8c\u6708", "\u4e09\u6708", "\u56db\u6708", "\u4e94\u6708",
            "\u516d\u6708", "\u4e03\u6708", "\u516b\u6708", "\u4e5d\u6708", "\u5341\u6708", "\u5341\u4e00\u6708",
            "\u5341\u4e8c\u6708" };
    private String[] currMonthText = chMonth;
    private DateAxis dateAxis;
    protected TickInfo tickInfo = new TickInfo();
    protected ETChartVisibleRangeModel visibleRangeModel;

    public enum TimeType {
        YEAR, MONTH, DAY, HOUR
    }

    public enum Language {
        EN, CH
    }

    public static enum TickRule {
        ONE, TWO, THREE
    }

    public AbstractDateAxisHandler(DateAxis dateAxis, ETChartVisibleRangeModel visibleRangeModel) {
        this.dateAxis = dateAxis;
        this.visibleRangeModel = visibleRangeModel;
    }

    public TickInfo submit(List<Date> timeList, String timeType, RectangleEdge edge) {
        if (timeType == null) {
            throw new NullPointerException();
        }
        if (timeType.equals(this.getTimeType())) {
            this.tickInfo.clear();
            return this.handleData(timeList, edge);
        } else if (this.nextDateAxisHandler != null) {
            return this.nextDateAxisHandler.submit(timeList, timeType, edge);
        } else {
            throw new IllegalArgumentException("can't find related handler! type=" + timeType);
        }
    }

    protected abstract TickInfo handleData(List<Date> timeList, RectangleEdge edge);

    public abstract String getTimeType();

    public AbstractDateAxisHandler getNextDateAxisHandler() {
        return nextDateAxisHandler;
    }

    public void setNextDateAxisHandler(AbstractDateAxisHandler nextDateAxisHandler) {
        this.nextDateAxisHandler = nextDateAxisHandler;
    }

    public void setMonthShowLanguage(Language language) {
        if (language == Language.EN) {
            this.currMonthText = this.enMonth;
        } else if (language == Language.CH) {
            this.currMonthText = this.chMonth;
        }
        if (this.nextDateAxisHandler != null) {
            this.nextDateAxisHandler.setMonthShowLanguage(language);
        }
    }

    protected boolean isSameTimePeriod(TimeType timeType, Date date1, Date date2) {
    	return isSameTimePeriod( timeType, date1, date2, null);
    }
    
    protected boolean isSameTimePeriod(TimeType timeType, Date date1, Date date2, TimeZone zone) {
        if (date2 == null || date1 == null) {
            return false;
        }
        
        Calendar firstDate = Calendar.getInstance();
        firstDate.setTime(date1);
        Calendar secondDate = Calendar.getInstance();
        secondDate.setTime(date2);
        if(zone != null) {
        	firstDate.setTimeZone(zone);
        	secondDate.setTimeZone(zone);
        }
        
        switch (timeType) {
        case HOUR:
            return firstDate.get(Calendar.HOUR_OF_DAY) == secondDate.get(Calendar.HOUR_OF_DAY)
                    && firstDate.get(Calendar.DAY_OF_MONTH) == secondDate.get(Calendar.DAY_OF_MONTH)
                    && firstDate.get(Calendar.MONTH) == secondDate.get(Calendar.MONTH)
                    && firstDate.get(Calendar.YEAR) == secondDate.get(Calendar.YEAR);
        case DAY:
            return firstDate.get(Calendar.DAY_OF_MONTH) == secondDate.get(Calendar.DAY_OF_MONTH)
                    && firstDate.get(Calendar.MONTH) == secondDate.get(Calendar.MONTH)
                    && firstDate.get(Calendar.YEAR) == secondDate.get(Calendar.YEAR);
        case MONTH:
            return firstDate.get(Calendar.MONTH) == secondDate.get(Calendar.MONTH)
                    && firstDate.get(Calendar.YEAR) == secondDate.get(Calendar.YEAR);
        case YEAR:
            return firstDate.get(Calendar.YEAR) == secondDate.get(Calendar.YEAR);
        }
        return false;
    }

    protected DateTick createHorizontalDateTick(RectangleEdge edge, Date tickDate, String tickLabel) {
        TextAnchor anchor = null;
        TextAnchor rotationAnchor = null;
        double angle = 0.0;
        if (dateAxis.isVerticalTickLabels()) {
            anchor = TextAnchor.CENTER_RIGHT;
            rotationAnchor = TextAnchor.CENTER_RIGHT;
            if (edge == RectangleEdge.TOP) {
                angle = Math.PI / 2.0;
            } else {
                angle = -Math.PI / 2.0;
            }
        } else {
            if (edge == RectangleEdge.TOP) {
                anchor = TextAnchor.BOTTOM_CENTER;
                rotationAnchor = TextAnchor.BOTTOM_CENTER;
            } else {
                anchor = TextAnchor.TOP_CENTER;
                rotationAnchor = TextAnchor.TOP_CENTER;
            }
        }
        DateTick tick = new DateTick(tickDate, tickLabel, anchor, rotationAnchor, angle);
        return tick;
    }

    // rule1
    protected void rule1FirstRow(Date currDate, RectangleEdge edge) {
        String tickLabel = this.format_day.format(currDate);
        tickInfo.getFirstRowTickList().add(createHorizontalDateTick(edge, currDate, tickLabel));
    }

    protected void rule1FirstRow_Munite(Date currDate, Date prevDate, RectangleEdge edge) {
        if (!isSameTimePeriod(TimeType.DAY, currDate, prevDate, zone)) {
            String tickLabel = this.format_day.format(currDate);
            tickInfo.getFirstRowTickList().add(createHorizontalDateTick(edge, currDate, tickLabel));
        }
    }

    protected void rule1SecondRow(Date currDate, Date prevDate, RectangleEdge edge) {
        if (!isSameTimePeriod(TimeType.MONTH, currDate, prevDate, zone)) {
            String year = format_Year.format(currDate);
            String tickLabel = year + " " + this.currMonthText[Integer.parseInt(format_Month.format(currDate)) - 1];
            tickInfo.getSecondRowTickList().add(createHorizontalDateTick(edge, currDate, tickLabel));
            tickInfo.setRule(TickRule.ONE);
        }
    }

    // rule2
    protected void rule2FirstRow(Date currDate, Date prevDate, RectangleEdge edge, boolean isEvenMonth) {
        if (!isSameTimePeriod(TimeType.MONTH, currDate, prevDate, zone)) {
            int month = Integer.parseInt(this.format_Month.format(currDate));
            String tickLabel = this.currMonthText[month - 1];
            if (isEvenMonth) {
                if (month % 2 == 0) {
                    tickInfo.getFirstRowTickList().add(createHorizontalDateTick(edge, currDate, tickLabel));
                }
            } else {
                tickInfo.getFirstRowTickList().add(createHorizontalDateTick(edge, currDate, tickLabel));
            }
        }
    }

    protected void rule2SecondRow(Date currDate, Date prevDate, RectangleEdge edge) {
        if (!isSameTimePeriod(TimeType.YEAR, currDate, prevDate, zone)) {
            String year = format_Year.format(currDate);
			this.format_Year.setTimeZone(zone);
            tickInfo.getSecondRowTickList().add(createHorizontalDateTick(edge, currDate, year));
            tickInfo.setRule(TickRule.TWO);
        }
    }

    // rule3
    protected void rule3FirstRow(Date currDate, Date prevDate, RectangleEdge edge) {
        if (!isSameTimePeriod(TimeType.HOUR, currDate, prevDate, zone)) {
        	
        	 // System.err.println("this.format_Hour.getTimeZone()=" + this.format_Hour.getTimeZone());
        	
        	this.format_Hour.setTimeZone(zone);
            String tickLabel = this.format_Hour.format(currDate);
            
            tickInfo.getFirstRowTickList().add(createHorizontalDateTick(edge, currDate, tickLabel));
        }
    }

    protected void rule3SecondRow(Date currDate, Date prevDate, RectangleEdge edge) {
        if (!isSameTimePeriod(TimeType.DAY, currDate, prevDate, zone)) {
            String day = format_Day.format(currDate);
            format_Day.setTimeZone(zone);
            tickInfo.getSecondRowTickList().add(createHorizontalDateTick(edge, currDate, day));
            tickInfo.setRule(TickRule.THREE);
        }
    }

}
