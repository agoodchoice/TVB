package com.etnet.ui.chart;

import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.jfree.chart.axis.AxisState;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.NumberTick;
import org.jfree.chart.axis.NumberTickUnit;
import org.jfree.chart.axis.Tick;
import org.jfree.chart.axis.TickType;
import org.jfree.chart.axis.TickUnit;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.axis.ValueTick;
import org.jfree.text.TextUtilities;
import org.jfree.ui.RectangleEdge;
import org.jfree.ui.TextAnchor;

public class FixableUnitNumberAxis extends NumberAxis {

    private static final long serialVersionUID = 1L;

    private Integer fixedUnitCount = null;

    protected AxisState drawTickMarksAndLabels(Graphics2D g2, double cursor, Rectangle2D plotArea,
            Rectangle2D dataArea, RectangleEdge edge) {
        AxisState state = new AxisState(cursor);

        if (isAxisLineVisible()) {
            drawAxisLine(g2, cursor, dataArea, edge);
        }

        List ticks = refreshTicks(g2, state, dataArea, edge);
        List<ValueTick> needRemoveTicks = new ArrayList<ValueTick>();
        state.setTicks(ticks);
        g2.setFont(getTickLabelFont());
        double lastYLocation = 0;
        Iterator iterator = ticks.iterator();
        while (iterator.hasNext()) {
            ValueTick tick = (ValueTick) iterator.next();
            if (isTickLabelsVisible()) {
                g2.setPaint(getTickLabelPaint());
                float[] anchorPoint = calculateAnchorPoint(tick, cursor, dataArea, edge);
                double textHeight = TextUtilities.getTextBounds(tick.getText(), g2, g2.getFontMetrics()).getHeight();
                if (lastYLocation != 0) {
                    if (Math.abs(lastYLocation - anchorPoint[1]) < textHeight + 15) {
                        needRemoveTicks.add(tick);
                        continue;
                    }
                }
                lastYLocation = anchorPoint[1];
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
        ticks.removeAll(needRemoveTicks);

        return state;
    }

    public void setFixedUnitCount(int i) {
        fixedUnitCount = i;
    }

    protected void selectAutoTickUnit(Graphics2D g2, Rectangle2D dataArea, RectangleEdge edge) {
        double decFactor = 1;
        double length = getRange().getLength();
        if (length == 0) {
            super.selectAutoTickUnit(g2, dataArea, edge);
            return;
        }
        while (length * decFactor > 10) {
            decFactor /= 10;
        }
        while (length * decFactor < 1) {
            decFactor *= 10;
        }
        double unitSize = 1 / decFactor;
        double tmpRoundLength = Math.round(length * decFactor);
        if (tmpRoundLength >= 6) {
            unitSize = 1 / decFactor;
        } else if (tmpRoundLength >= 3) {
            unitSize = 0.5 / decFactor;
        } else if (tmpRoundLength >= 2) {
            unitSize = 0.25 / decFactor;
        } else {
            unitSize = 0.125 / decFactor;
        }
        if (fixedUnitCount != null && fixedUnitCount.intValue() == 2) {
            unitSize = length / 2;
            unitSize = ((long) Math.floor(unitSize * 1000) / 125) * 0.125;
            if (unitSize == 0) {
                super.selectAutoTickUnit(g2, dataArea, edge);
                return;
            }
        }
        setTickUnit(new NumberTickUnit(unitSize), false, false);
    }

    public List<Tick> refreshTicks(Graphics2D g2, AxisState state, Rectangle2D dataArea, RectangleEdge edge) {
        List<Tick> result = new ArrayList<Tick>();

        if (isAutoTickUnitSelection()) {
            selectAutoTickUnit(g2, dataArea, edge);
        }

        int count = calculateVisibleTickCount();

        if (count <= ValueAxis.MAXIMUM_TICK_COUNT) {
            TickUnit tu = getTickUnit();
            double size = tu.getSize();
            double lowestTickValue = calculateLowestVisibleTickValue();
            int minorTickSpaces = getMinorTickCount();
            if (minorTickSpaces <= 0) {
                minorTickSpaces = tu.getMinorTickCount();
            }
            for (int minorTick = 1; minorTick < minorTickSpaces; minorTick++) {
                double minorTickValue = lowestTickValue - size * minorTick / minorTickSpaces;
                if (getRange().contains(minorTickValue)) {
                    result.add(new NumberTick(TickType.MINOR, minorTickValue, "", TextAnchor.TOP_CENTER,
                            TextAnchor.CENTER, 0.0));
                }
            }

            TextAnchor anchor = getAnchor(edge);
            TextAnchor rotationAnchor = getRotationAnchor(edge);
            double angle = getAngle(edge);
            NumberFormat formatter = getNumberFormatOverride();
            for (int i = 0; i < count; i++) {
                double currentTickValue = lowestTickValue + (i * size);
                if (getRange().contains(currentTickValue)) {
                    String tickLabel;
                    if (formatter != null) {
                        tickLabel = formatter.format(currentTickValue);
                    } else {
                        tickLabel = getTickUnit().valueToString(currentTickValue);
                    }

                    Tick tick = new NumberTick(new Double(currentTickValue), tickLabel, anchor, rotationAnchor, angle);
                    result.add(tick);
                }

                double nextTickValue = lowestTickValue + ((i + 1) * size);
                for (int minorTick = 1; minorTick < minorTickSpaces; minorTick++) {
                    double minorTickValue = currentTickValue + (nextTickValue - currentTickValue) * minorTick
                            / minorTickSpaces;
                    if (getRange().contains(minorTickValue)) {
                        result.add(new NumberTick(TickType.MINOR, minorTickValue, "", TextAnchor.TOP_CENTER,
                                TextAnchor.CENTER, 0.0));
                    }
                }
            }
        }
        return result;
    }

    private TextAnchor getAnchor(RectangleEdge edge) {
        if (RectangleEdge.isTopOrBottom(edge)) {
            if (isVerticalTickLabels()) {
                return TextAnchor.CENTER_RIGHT;
            } else {
                if (edge == RectangleEdge.TOP) {
                    return TextAnchor.BOTTOM_CENTER;
                } else {
                    return TextAnchor.TOP_CENTER;
                }
            }
        } else if (RectangleEdge.isLeftOrRight(edge)) {
            if (isVerticalTickLabels()) {
                if (edge == RectangleEdge.LEFT) {
                    return TextAnchor.BOTTOM_CENTER;
                } else {
                    return TextAnchor.BOTTOM_CENTER;
                }
            } else {
                if (edge == RectangleEdge.LEFT) {
                    return TextAnchor.CENTER_RIGHT;
                } else {
                    return TextAnchor.CENTER_LEFT;
                }
            }
        }
        return null;
    }

    private TextAnchor getRotationAnchor(RectangleEdge edge) {
        if (RectangleEdge.isTopOrBottom(edge)) {
            if (isVerticalTickLabels()) {
                return TextAnchor.CENTER_RIGHT;
            } else {
                if (edge == RectangleEdge.TOP) {
                    return TextAnchor.BOTTOM_CENTER;
                } else {
                    return TextAnchor.TOP_CENTER;
                }
            }
        } else if (RectangleEdge.isLeftOrRight(edge)) {
            if (isVerticalTickLabels()) {
                if (edge == RectangleEdge.LEFT) {
                    return TextAnchor.BOTTOM_CENTER;
                } else {
                    return TextAnchor.BOTTOM_CENTER;
                }
            } else {
                if (edge == RectangleEdge.LEFT) {
                    return TextAnchor.CENTER_RIGHT;
                } else {
                    return TextAnchor.CENTER_LEFT;
                }
            }
        }
        return null;
    }

    private double getAngle(RectangleEdge edge) {
        if (RectangleEdge.isTopOrBottom(edge)) {
            if (isVerticalTickLabels()) {
                if (edge == RectangleEdge.TOP) {
                    return Math.PI / 2.0;
                } else {
                    return -Math.PI / 2.0;
                }
            }
        } else if (RectangleEdge.isLeftOrRight(edge)) {
            if (isVerticalTickLabels()) {
                if (edge == RectangleEdge.LEFT) {
                    return -Math.PI / 2.0;
                } else {
                    return Math.PI / 2.0;
                }
            }
        }
        return 0.0;
    }

}
