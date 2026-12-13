package com.etnet.ui.chart.commchart.common;

import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.jfree.chart.axis.AxisState;
import org.jfree.chart.axis.NumberTick;
import org.jfree.chart.axis.Tick;
import org.jfree.ui.RectangleEdge;
import org.jfree.ui.TextAnchor;

import com.etnet.ui.chart.commchart.panel.composite.components.ETNumberAxis;

public class FixedLabelNumberAxis extends ETNumberAxis {

    private static final long serialVersionUID = 1L;

    private List<Double> labelValueList;

    public FixedLabelNumberAxis() {
        this(null);
    }

    public FixedLabelNumberAxis(String label) {
        super(label);
    }

    public List<Double> getLabelValueList() {
        return labelValueList;
    }

    public void setLabelValueList(List<Double> labelValueList) {
        Collections.sort(labelValueList);
        this.labelValueList = Collections.unmodifiableList(labelValueList);
    }

    @SuppressWarnings("unchecked")
    public List<Tick> refreshTicks(Graphics2D g2, AxisState state, Rectangle2D dataArea, RectangleEdge edge) {
        if (labelValueList == null) {
            return (List<Tick>) super.refreshTicksVertical(g2, dataArea, edge);
        }
        TextAnchor anchor = getAnchor(edge);
        TextAnchor rotationAnchor = getRotationAnchor(edge);
        double angle = getAngle(edge);
        NumberFormat formatter = getNumberFormatOverride();
        List<Tick> result = new ArrayList<Tick>(labelValueList.size());
        for (int i = 0; i < labelValueList.size(); i++) {
            if (labelValueList.get(i) == null) {
                continue;
            }
            double tickValue = labelValueList.get(i);
            if (!getRange().contains(tickValue)) {
                continue;
            }
            String tickLabel;
            if (formatter != null) {
                tickLabel = formatter.format(tickValue);
            } else {
                tickLabel = getTickUnit().valueToString(tickValue);
            }

            Tick tick = new NumberTick(new Double(tickValue), tickLabel, anchor, rotationAnchor, angle);
            result.add(tick);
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
