package com.etnet.ui.chart.commchart.panel.composite.components;

import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.text.DateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import org.jfree.chart.axis.AxisState;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.DateTick;
import org.jfree.chart.axis.DateTickUnit;
import org.jfree.chart.axis.Tick;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.ui.RectangleEdge;
import org.jfree.ui.TextAnchor;

import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.commchart.panel.IChart;

public class ETDateAxis extends DateAxis {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private DefaultHighLowDataset dataset;
    private String timeType;

    public ETDateAxis(String label) {
        super(label);
    }

    public ETDateAxis(String label, TimeZone zone, Locale locale) {
        super(label, zone, locale);
    }

    public List refreshTicks(Graphics2D g2, AxisState state, Rectangle2D dataArea, RectangleEdge edge) {
        List result = super.refreshTicks(g2, state, dataArea, edge);
        if (timeType != null && timeType.equals(IChart.TIME_TYPE_5_MIN)) {
            return result;
        }
        if (result != null && dataset != null && dataset.getItemCount(0) > 0) {
            Date firstTickDate = ((DefaultHighLowDataset) dataset).getXDate(0, 0);
            if (!getRange().contains(firstTickDate.getTime())) {
                return result;
            }
            String firstTickLabel;
            DateFormat formatter = getDateFormatOverride();

            if (formatter != null) {
                firstTickLabel = formatter.format(firstTickDate);
            } else {
                firstTickLabel = super.getTickUnit().dateToString(firstTickDate);
            }
            if (RectangleEdge.isTopOrBottom(edge)) {
                TextAnchor anchor = null;
                TextAnchor rotationAnchor = null;
                double angle = 0.0;
                if (isVerticalTickLabels()) {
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

                Tick firstTick = new DateTick(firstTickDate, firstTickLabel, anchor, rotationAnchor, angle);
                result.add(0, firstTick);
            } else if (RectangleEdge.isLeftOrRight(edge)) {
                TextAnchor anchor = null;
                TextAnchor rotationAnchor = null;
                double angle = 0.0;
                if (isVerticalTickLabels()) {
                    anchor = TextAnchor.BOTTOM_CENTER;
                    rotationAnchor = TextAnchor.BOTTOM_CENTER;
                    if (edge == RectangleEdge.LEFT) {
                        angle = -Math.PI / 2.0;
                    } else {
                        angle = Math.PI / 2.0;
                    }
                } else {
                    if (edge == RectangleEdge.LEFT) {
                        anchor = TextAnchor.CENTER_RIGHT;
                        rotationAnchor = TextAnchor.CENTER_RIGHT;
                    } else {
                        anchor = TextAnchor.CENTER_LEFT;
                        rotationAnchor = TextAnchor.CENTER_LEFT;
                    }
                }

                Tick firstTick = new DateTick(firstTickDate, firstTickLabel, anchor, rotationAnchor, angle);
                result.add(0, firstTick);
            }
        }
        return result;
    }

    protected Date nextStandardDate(Date date, DateTickUnit unit) {
        if (dataset == null || dataset.getItemCount(0) == 0
                || (timeType != null && timeType.equals(IChart.TIME_TYPE_5_MIN))) {
            return super.nextStandardDate(date, unit);
        } else {
            return ((DefaultHighLowDataset) dataset).getXDate(0, 0);
        }
    }

    protected List refreshTicksHorizontal(Graphics2D g2, Rectangle2D dataArea, RectangleEdge edge) {
        if (timeType != null && !timeType.equals(IChart.TIME_TYPE_5_MIN) && this.dataset != null) {
            List result = super.refreshTicksHorizontal(g2, dataArea, edge);
            Date datasetLastDate = this.dataset.getXDate(0, this.dataset.getItemCount(0) - 1);
            DateFormat formatter = getDateFormatOverride();
            // System.err.println("this.getTimeZone()=" + this.getTimeZone());
            formatter.setTimeZone(this.getTimeZone());
            
            String tickLabel;
            if (formatter != null) {
                tickLabel = formatter.format(datasetLastDate);
            } else {
                tickLabel = super.getTickUnit().dateToString(datasetLastDate);
            }
            if ((this.dataset.getItemCount(0) - 1) % getTickUnit().getMultiple() > getTickUnit().getMultiple() - 2) {
                Tick tick = new DateTick(datasetLastDate, tickLabel, TextAnchor.TOP_CENTER, TextAnchor.CENTER, 0.0);
                result.add(tick);
            }
            return result;
        } else {
            return super.refreshTicksHorizontal(g2, dataArea, edge);
        }
    }

    public void setDataset(DefaultHighLowDataset dataset) {
        this.dataset = dataset;
    }

    // for mini chart 5 minute chart
    public void setTimeType(String timeType) {
        this.timeType = timeType;
    }
}
