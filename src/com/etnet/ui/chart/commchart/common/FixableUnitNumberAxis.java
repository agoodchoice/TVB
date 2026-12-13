package com.etnet.ui.chart.commchart.common;

import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;

import org.jfree.chart.axis.AxisState;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.NumberTick;
import org.jfree.chart.axis.NumberTickUnit;
import org.jfree.chart.axis.Tick;
import org.jfree.chart.axis.TickType;
import org.jfree.chart.axis.TickUnit;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.ui.RectangleEdge;
import org.jfree.ui.TextAnchor;

public class FixableUnitNumberAxis extends NumberAxis {

    private static final long serialVersionUID = 1L;
    private Integer fixedUnitCount = null;
    private boolean isRemoveSomePoint;

    public void setNumberAxisRemoveSomePoint(boolean isRemoveSomePoint) {
        this.isRemoveSomePoint = isRemoveSomePoint;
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
        // remove some point
        if (isRemoveSomePoint && result.size() > 5) {
            List<Tick> results = new ArrayList<Tick>();
            for (int i = 0; i < result.size(); i++) {
                if (i % 2 == 0) {
                    results.add(result.get(i));
                }
            }
            result = results;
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
