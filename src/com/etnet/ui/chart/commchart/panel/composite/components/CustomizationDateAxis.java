package com.etnet.ui.chart.commchart.panel.composite.components;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import org.jfree.chart.axis.AxisSpace;
import org.jfree.chart.axis.AxisState;
import org.jfree.chart.axis.DateTick;
import org.jfree.chart.axis.TickType;
import org.jfree.chart.axis.ValueTick;
import org.jfree.chart.plot.Plot;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.data.Range;
import org.jfree.text.TextUtilities;
import org.jfree.ui.RectangleEdge;

import com.etnet.ui.chart.commchart.common.ETChartVisibleRangeModel;
import com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler.AbstractDateAxisHandler;
import com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler.DailyXAxisHandler;
import com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler.FifteenXDateHandler;
import com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler.FiveXDateHandler;
import com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler.HourXDateHandler;
import com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler.MonthlyXAxisHandler;
import com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler.OneXDateHandler;
import com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler.ThirtyXDateHandler;
import com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler.TickInfo;
import com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler.WeeklyXAxisHandler;
import com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler.AbstractDateAxisHandler.Language;
import com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler.AbstractDateAxisHandler.TickRule;
import com.etnet.utilities.SwingUtil;

public class CustomizationDateAxis extends ETDateAxis {

    /**
	 * 
	 */
    private static final long serialVersionUID = 1L;

    private List<Date> timeList;
    private List<DateTick> yearTickList = new ArrayList<DateTick>();
    private Font yearFont = new Font("PMingLiu", Font.PLAIN, 12);
    private AbstractDateAxisHandler dailyHandler;
    AbstractDateAxisHandler weeklyHandler;
    AbstractDateAxisHandler monthlyHandler;
    AbstractDateAxisHandler hourHandler;
    AbstractDateAxisHandler thirtyHandler;
    AbstractDateAxisHandler fiftenHandler;
    AbstractDateAxisHandler fiveHander;
    OneXDateHandler oneHandler;// = new OneXDateHandler
    
    private String chartTime;
    private ETChartVisibleRangeModel visibleRangeModel;
    private boolean isOpen;
    private TickRule currRule;
    private double leftAdjust;
    private double rightAdjust;
    private boolean isAjustXAxis;
    
    // protected boolean isTV_Mode3 = false;
    protected int yAdjust_up = 0;
    protected int yAdjust_down = 0;
    protected int heightAdjust = 0;
    protected int TextAdjust = 0;
    public void setTimeZone(TimeZone zone) {
    	 super.setTimeZone(zone);
         dailyHandler.setTimeZone(zone);
         weeklyHandler.setTimeZone(zone);
         monthlyHandler.setTimeZone(zone);
         hourHandler.setTimeZone(zone);
         thirtyHandler.setTimeZone(zone);
         fiftenHandler.setTimeZone(zone);
         fiveHander.setTimeZone(zone);
         oneHandler.setTimeZone(zone);
    }
    
    public CustomizationDateAxis(String label, TimeZone zone, Locale locale) {
        super(label, zone, locale);
    }

    public CustomizationDateAxis(String label) {
        super(label);
    }

    public CustomizationDateAxis(ETChartVisibleRangeModel visibleRangeModel, String label, TimeZone zone, Locale locale) {
    	
        this(label, zone, locale);
        this.visibleRangeModel = visibleRangeModel;
    }
        
    public CustomizationDateAxis(ETChartVisibleRangeModel visibleRangeModel, String label, TimeZone zone, Locale locale, boolean isTV_Mode3) {
        this(label, zone, locale);
        this.visibleRangeModel = visibleRangeModel;
        // this.isTV_Mode3 = isTV_Mode3;
        if(isTV_Mode3) {
        	this.yAdjust_up = 4;
        	this.yAdjust_down = 8;
        	this.heightAdjust = 20;
			this.TextAdjust = 10 + 4;
        }
    }
    public void openCustomization(boolean isOpen) {
        this.isOpen = isOpen;
        timeList = new ArrayList<Date>();
        initHandler(visibleRangeModel);
    }

    private void initHandler(ETChartVisibleRangeModel visibleRangeModel) {
        // init handler
        dailyHandler = new DailyXAxisHandler(this, visibleRangeModel);
        weeklyHandler = new WeeklyXAxisHandler(this, visibleRangeModel);
        monthlyHandler = new MonthlyXAxisHandler(this, visibleRangeModel);
        hourHandler = new HourXDateHandler(this, visibleRangeModel);
        thirtyHandler = new ThirtyXDateHandler(this, visibleRangeModel);
        fiftenHandler = new FifteenXDateHandler(this, visibleRangeModel);
        fiveHander = new FiveXDateHandler(this, visibleRangeModel);
        
        oneHandler = new OneXDateHandler(this, visibleRangeModel);
        //build link
        dailyHandler.setNextDateAxisHandler(weeklyHandler);
        weeklyHandler.setNextDateAxisHandler(monthlyHandler);
        monthlyHandler.setNextDateAxisHandler(hourHandler);
        hourHandler.setNextDateAxisHandler(thirtyHandler);
        thirtyHandler.setNextDateAxisHandler(fiftenHandler);
        fiftenHandler.setNextDateAxisHandler(fiveHander);
        fiveHander.setNextDateAxisHandler(oneHandler);
    }

    public void setMonthShowLanguage(Language language) {
        dailyHandler.setMonthShowLanguage(language);
    }

    public List<Date> getTimeList() {
        return timeList;
    }

    public void setTimeList(List<Date> timeList) {
        if (timeList == null) {
            throw new NullPointerException();
        }
        this.timeList.clear();
        this.timeList.addAll(timeList);
    }

    public Font getYearFont() {
        return yearFont;
    }

    public void setYearFont(Font yearFont) {
    	//this.yearFont = new Font (this.yearFont.getFamily(), yearFont.getStyle(), yearFont.getSize());   
        this.yearFont = yearFont;


    }

    public void setChartTime(String chartTime) {
        this.chartTime = chartTime;
    }

    public void setLeftAdjust(double leftAdjust) {
        this.leftAdjust = leftAdjust;
        if (this.leftAdjust > 0) {
            this.isAjustXAxis = true;
        } else {
            this.isAjustXAxis = false;
        }
    }

    public void setRightAdjust(double rightAdjust) {
        this.rightAdjust = rightAdjust;
        if (this.leftAdjust > 0) {
            this.isAjustXAxis = true;
        } else {
            this.isAjustXAxis = false;
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    protected List refreshTicksHorizontal(Graphics2D g2, Rectangle2D dataArea, RectangleEdge edge) {
        if (isOpen) {
            try {
                TickInfo tickInfo = dailyHandler.submit(timeList, chartTime, edge);
                yearTickList = tickInfo.getSecondRowTickList();
                currRule = tickInfo.getRule();
                return tickInfo.getFirstRowTickList();
            } catch (Exception e) {
                System.err.println(e.toString() + this.getClass());
                return super.refreshTicksHorizontal(g2, dataArea, edge);
            }
        } else {
            return super.refreshTicksHorizontal(g2, dataArea, edge);
        }
    }

    @Override
    public AxisSpace reserveSpace(Graphics2D g2, Plot plot, Rectangle2D plotArea, RectangleEdge edge, AxisSpace space) {
        space = super.reserveSpace(g2, plot, plotArea, edge, space);
        if (isOpen) {
			// minus 10 , to upside 10 px. 
            space.setBottom(space.getBottom() + g2.getFontMetrics(this.yearFont).getHeight() + 5 - heightAdjust);
        }
        return space;
    }

    @Override
    public AxisState draw(Graphics2D g2, double cursor, Rectangle2D plotArea, Rectangle2D dataArea, RectangleEdge edge,
            PlotRenderingInfo plotState) {
        AxisState space = super.draw(g2, cursor, plotArea, dataArea, edge, plotState);
        if (isOpen && super.isVisible()) {
            drawYearTickAndLabel(g2, cursor, dataArea, edge);
        }
        return space;
    }

    private void drawYearTickAndLabel(Graphics2D g2, double cursor, Rectangle2D dataArea, RectangleEdge edge) {
        Font oldFont = g2.getFont();
        g2.setColor((Color) getTickLabelPaint());
        int y = (int) (cursor + g2.getFontMetrics().getHeight()) + 3;
        g2.setFont(this.yearFont);
        int lineHeight = g2.getFontMetrics().getHeight();
        double lastX = 0;
        String text = "";
        Range range = super.getRange();
        double visibaleBeginX = valueToJava2D(range.getLowerBound(), dataArea, edge);
        double visibaleEndX = valueToJava2D(range.getUpperBound(), dataArea, edge);
        boolean isRealDraw = false;
        List<XPointInfo> drawXList = new ArrayList<XPointInfo>();
		// y = g2.getFontMetrics().getHeight() / 6 + y - 10;
        y = g2.getFontMetrics().getHeight() / 6 + y - TextAdjust;
        
        
        for (int i = 0; i < yearTickList.size(); i++) {
            DateTick dateTick = yearTickList.get(i);
            double beginX = valueToJava2D(dateTick.getDate().getTime(), dataArea, edge);
            Rectangle2D labelBounds = TextUtilities.getTextBounds(dateTick.getText(), g2, g2.getFontMetrics());
            if (i == 0) {
                g2.draw(new Line2D.Double(beginX, y + yAdjust_up , beginX, y + lineHeight - yAdjust_down));
                lastX = beginX;
                text = dateTick.getText();
            } else {
                Rectangle2D textArea = TextUtilities.getTextBounds(text, g2, g2.getFontMetrics());
                if (this.currRule != null && this.currRule == TickRule.ONE) {
                    if (beginX > visibaleBeginX && beginX < visibaleEndX) {
                        g2.draw(new Line2D.Double(beginX, y + yAdjust_up, beginX, y + lineHeight - yAdjust_down));
                    }
                    if (beginX - lastX > textArea.getWidth() + 10) {
                        if (drawYearLabel(g2, y, lineHeight, text, lastX, textArea, beginX, visibaleBeginX,
                                          visibaleEndX, drawXList)) {
                            isRealDraw = true;
                        }
                    }
                    lastX = beginX;
                } else {
                    if (beginX - lastX > textArea.getWidth() + 20) {
                        if (beginX > visibaleBeginX && beginX < visibaleEndX) {
                            g2.draw(new Line2D.Double(beginX, y + yAdjust_up, beginX, y + lineHeight  - yAdjust_down));
                        }
                        if (drawYearLabel(g2, y, lineHeight, text, lastX, textArea, beginX, visibaleBeginX,
                                          visibaleEndX, drawXList)) {
                            isRealDraw = true;
                        }
                        lastX = beginX;
                    }
                }
                text = dateTick.getText();
            }
            if (timeList.size() > 0 && i == yearTickList.size() - 1) {
                double endX = valueToJava2D(this.timeList.get(timeList.size() - 1).getTime(), dataArea, edge);
                if (endX < visibaleEndX) {
                    endX = visibaleEndX;
                }
                if (Math.abs(endX - lastX) > labelBounds.getWidth() + 5) {
                    if (beginX > visibaleBeginX && beginX < visibaleEndX) {
                        g2.draw(new Line2D.Double(lastX, y + yAdjust_up, lastX, y + lineHeight - yAdjust_down));
                    }
                    if (drawYearLabel(g2, y, lineHeight, dateTick.getText(), lastX, labelBounds, endX, visibaleBeginX,
                                      visibaleEndX, drawXList)) {
                        isRealDraw = true;
                    }
                }
            }
        }

        if (!isRealDraw) {
            String leftText = "";
            String rightText = "";
            double leftMin = 0;
            double rightMin = 0;
            double tickLeftMin = -1;
            double tickRightMin = -1;
            for (int i = 0; i < drawXList.size(); i++) {
                XPointInfo info = drawXList.get(i);
                double x = valueToJava2D(yearTickList.get(i).getDate().getTime(), dataArea, edge);
                if (x >= visibaleBeginX && x <= visibaleEndX) {
                    double leftGap = Math.abs(x - visibaleBeginX);
                    double rightGap = Math.abs(x - visibaleEndX);
                    if (tickLeftMin == -1) {
                        tickLeftMin = leftGap;
                    } else if (leftGap < tickLeftMin) {
                        tickLeftMin = leftGap;
                    }
                    if (tickRightMin == -1) {
                        tickRightMin = rightGap;
                    } else if (rightGap < tickRightMin) {
                        tickRightMin = rightGap;
                    }
                }
                if (i == 0) {
                    leftMin = Math.abs(info.getX() - visibaleBeginX);
                    rightMin = Math.abs(info.getX() - visibaleEndX);
                    rightText = leftText = info.getText();
                }
                double leftGap = Math.abs(info.getX() - visibaleBeginX);
                double rightGap = Math.abs(info.getX() - visibaleEndX);
                if (leftGap < leftMin) {
                    leftMin = leftGap;
                    leftText = info.getText();
                }
                if (rightGap < rightMin) {
                    rightMin = rightGap;
                    rightText = info.getText();
                }
            }
            for (int i = drawXList.size(); i < yearTickList.size(); i++) {
                double x = valueToJava2D(yearTickList.get(i).getDate().getTime(), dataArea, edge);
                if (x >= visibaleBeginX && x <= visibaleEndX) {
                    double leftGap = Math.abs(x - visibaleBeginX);
                    double rightGap = Math.abs(x - visibaleEndX);
                    if (tickLeftMin == -1) {
                        tickLeftMin = leftGap;
                    } else if (leftGap < tickLeftMin) {
                        tickLeftMin = leftGap;
                    }
                    if (tickRightMin == -1) {
                        tickRightMin = rightGap;
                    } else if (rightGap < tickRightMin) {
                        tickRightMin = rightGap;
                    }
                }
            }
            Rectangle2D leftFontMetrics = TextUtilities.getTextBounds(leftText, g2, g2.getFontMetrics());
            Rectangle2D rightFontMetrics = TextUtilities.getTextBounds(rightText, g2, g2.getFontMetrics());
            if (leftMin <= rightMin && (tickLeftMin == -1 || tickLeftMin > leftFontMetrics.getWidth() + 5)) {
                SwingUtil.drawString(g2, leftText, (int) visibaleBeginX, (int) (y + leftFontMetrics.getHeight()) - 5);
            } else if (leftMin > rightMin && (tickRightMin == -1 || tickRightMin > rightFontMetrics.getWidth() + 5)) {
                SwingUtil.drawString(g2, rightText, (int) (visibaleEndX - rightFontMetrics.getWidth()),
                                     (int) (y + rightFontMetrics.getHeight()) - 5);
            }
        }
        g2.setFont(oldFont);
    }

    private boolean drawYearLabel(Graphics2D g2, int y, int lineHeight, String text, double beginX,
            Rectangle2D labelBounds, double endX, double visibaleBeginX, double visibaleEndX, List<XPointInfo> drawXList) {
        double middleX = beginX + Math.abs(endX - beginX) / 2.0;
        int textBeginX = (int) Math.rint(middleX - labelBounds.getWidth() / 2);
        drawXList.add(new XPointInfo(middleX, text));
        int newY = y + lineHeight / 2 + g2.getFontMetrics().getAscent()
                - (g2.getFontMetrics().getAscent() + g2.getFontMetrics().getDescent()) / 2;
        if (textBeginX > visibaleBeginX && textBeginX + labelBounds.getWidth() < visibaleEndX) {
            SwingUtil.drawString(g2, text, textBeginX, newY);
            return true;
        }
        return false;
    }

    @Override
    protected AxisState drawTickMarksAndLabels(Graphics2D g2, double cursor, Rectangle2D plotArea,
            Rectangle2D dataArea, RectangleEdge edge) {
        if (!this.isOpen && !isAjustXAxis) {
            return super.drawTickMarksAndLabels(g2, cursor, plotArea, dataArea, edge);
        }
        AxisState state = new AxisState(cursor);
        if (isAxisLineVisible()) {
            drawAxisLine(g2, cursor, dataArea, edge);
        }
        List ticks = refreshTicks(g2, state, dataArea, edge);
        List removeList = new ArrayList();
        state.setTicks(ticks);
        g2.setFont(getTickLabelFont());
        Double lastX = null;
        Range range = super.getRange();
        double visibaleBeginX = valueToJava2D(range.getLowerBound(), dataArea, edge) + leftAdjust;
        double visibaleEndX = valueToJava2D(range.getUpperBound(), dataArea, edge) + rightAdjust;
        for (int i = ticks.size() - 1; i >= 0; i--) {
            ValueTick tick = (ValueTick) ticks.get(i);
            Rectangle2D currLabelBounds = TextUtilities.getTextBounds(tick.getText(), g2, g2.getFontMetrics());
            float currX = (float) valueToJava2D(tick.getValue(), dataArea, edge);
            if (currX + currLabelBounds.getWidth() / 2 <= visibaleEndX
                    && currX - currLabelBounds.getWidth() / 2 >= visibaleBeginX) {

            } else {
                continue;
            }
            if (lastX == null || (currX < lastX - currLabelBounds.getWidth() / 2 - 5)) {
                lastX = currX - currLabelBounds.getWidth() / 2;
            } else {
                removeList.add(tick);
                continue;
            }
            if (isTickLabelsVisible()) {
                g2.setPaint(getTickLabelPaint());
                float[] anchorPoint = calculateAnchorPoint(tick, cursor, dataArea, edge);
                TextUtilities.drawRotatedString(tick.getText(), g2, anchorPoint[0], anchorPoint[1], tick
                        .getTextAnchor(), tick.getAngle(), tick.getRotationAnchor());
            }

            if ((isTickMarksVisible() && tick.getTickType().equals(TickType.MAJOR))
                    || (isMinorTickMarksVisible() && tick.getTickType().equals(TickType.MINOR))) {

                double ol = (tick.getTickType().equals(TickType.MINOR)) ? getMinorTickMarkOutsideLength()
                        : getTickMarkOutsideLength();

                double il = (tick.getTickType().equals(TickType.MINOR)) ? getMinorTickMarkInsideLength()
                        : getTickMarkInsideLength();

                float xx = (float) valueToJava2D(tick.getValue(), dataArea, edge);
                Line2D mark = null;
                g2.setStroke(getTickMarkStroke());
                g2.setPaint(getTickMarkPaint());
                if (edge == RectangleEdge.LEFT) {
                    mark = new Line2D.Double(cursor - ol, xx, cursor + il, xx);
                } else if (edge == RectangleEdge.RIGHT) {
                    mark = new Line2D.Double(cursor + ol, xx, cursor - il, xx);
                } else if (edge == RectangleEdge.TOP) {
                    mark = new Line2D.Double(xx, cursor - ol, xx, cursor + il);
                } else if (edge == RectangleEdge.BOTTOM) {
                    mark = new Line2D.Double(xx, cursor + ol, xx, cursor - il);
                }
                g2.draw(mark);
            }
        }
        ticks.removeAll(removeList);
        // need to work out the space used by the tick labels...
        // so we can update the cursor...
        double used = 0.0;
        if (isTickLabelsVisible()) {
            if (edge == RectangleEdge.LEFT) {
                used += findMaximumTickLabelWidth(ticks, g2, plotArea, isVerticalTickLabels());
                state.cursorLeft(used);
            } else if (edge == RectangleEdge.RIGHT) {
                used = findMaximumTickLabelWidth(ticks, g2, plotArea, isVerticalTickLabels());
                state.cursorRight(used);
            } else if (edge == RectangleEdge.TOP) {
                used = findMaximumTickLabelHeight(ticks, g2, plotArea, isVerticalTickLabels());
                state.cursorUp(used);
            } else if (edge == RectangleEdge.BOTTOM) {
                used = findMaximumTickLabelHeight(ticks, g2, plotArea, isVerticalTickLabels());
                state.cursorDown(used);
            }
        }

        return state;
    }

    public void clear() {
        if (this.timeList != null) {
            this.timeList.clear();
        }
        this.yearTickList.clear();
    }
}

class XPointInfo {
    private double x;
    private String text;

    public XPointInfo(double x, String text) {
        super();
        this.x = x;
        this.text = text;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

}
