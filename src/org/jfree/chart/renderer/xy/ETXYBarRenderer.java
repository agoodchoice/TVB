package org.jfree.chart.renderer.xy;

import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Stroke;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RectangularShape;

import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.entity.EntityCollection;
import org.jfree.chart.labels.XYItemLabelGenerator;
import org.jfree.chart.plot.CrosshairState;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.xy.IntervalXYDataset;
import org.jfree.data.xy.XYDataset;
import org.jfree.ui.RectangleEdge;

/**
 * This BarRenderer can use barAlignmentFactor right for IncludedTimeLine Sampel code:
 * -------------------------------------------------- ETXYBarRenderer renderer = new ETXYBarRenderer() { public Paint
 * getItemPaint(int row, int column) { if (ETChartPanel.this.dataset != null &&
 * ETChartPanel.this.dataset.getItemCount(0) > column) { if (ETChartPanel.this.dataset.getCloseValue(0, column) >
 * ETChartPanel.this.dataset.getOpenValue(0, column)) { return Color.red; } } return Color.blue; } };
 * renderer.setMaxBarWidth(4); ----------------------------------------------------
 * 
 * @author shine
 */
public class ETXYBarRenderer extends XYBarRenderer {

    private static final long serialVersionUID = 1L;

    public static XYBarPainter SimpleBarPainter = new GradientXYBarPainter(0, 0, 0) {
        private static final long serialVersionUID = 1L;

        public void paintBar(Graphics2D g2, XYBarRenderer renderer, int row, int column, RectangularShape bar,
                RectangleEdge base) {
            Paint itemPaint = renderer.getItemPaint(row, column);
            if (itemPaint instanceof GradientPaint) {
                super.paintBar(g2, renderer, row, column, bar, base);
                return;
            }
            if (itemPaint != null) {
                g2.setPaint(itemPaint);
                g2.fill(bar);
            }
            if (renderer.isDrawBarOutline()) {
                Stroke stroke = renderer.getItemOutlineStroke(row, column);
                Paint paint = renderer.getItemOutlinePaint(row, column);
                if (stroke != null && paint != null) {
                    g2.setStroke(stroke);
                    g2.setPaint(paint);
                    g2.draw(bar);
                }
            }
        }
    };

    public ETXYBarRenderer() {
        setBarPainter(SimpleBarPainter);
        setShadowVisible(false);
        setDrawBarOutline(false);
        setUseYInterval(false);
        setBarAlignmentFactor(0.5);
    }

    private int maxBarWidth = -1;

    public int getMaxBarWidth() {
        return maxBarWidth;
    }

    public void setMaxBarWidth(int maxBarWidth) {
        this.maxBarWidth = maxBarWidth;
        fireChangeEvent();
    }

    /**
     * Initialises the renderer and returns a state object that should be passed to all subsequent calls to the
     * drawItem() method. Here we calculate the Java2D y-coordinate for zero, since all the bars have their bases fixed
     * at zero.
     * 
     * @param g2
     *            the graphics device.
     * @param dataArea
     *            the area inside the axes.
     * @param plot
     *            the plot.
     * @param dataset
     *            the data.
     * @param info
     *            an optional info collection object to return data back to the caller.
     * @return A state object.
     */
    public XYItemRendererState initialise(Graphics2D g2, Rectangle2D dataArea, XYPlot plot, XYDataset dataset,
            PlotRenderingInfo info) {

        XYBarRendererState state = new XYBarRendererState(info);
        ValueAxis rangeAxis = plot.getRangeAxisForDataset(plot.indexOf(dataset));
        state.setG2Base(rangeAxis.valueToJava2D(this.getBase(), dataArea, plot.getRangeAxisEdge()));
        return state;

    }

    /**
     * Draws the visual representation of a single data item.
     * 
     * @param g2
     *            the graphics device.
     * @param state
     *            the renderer state.
     * @param dataArea
     *            the area within which the plot is being drawn.
     * @param info
     *            collects information about the drawing.
     * @param plot
     *            the plot (can be used to obtain standard color information etc).
     * @param domainAxis
     *            the domain axis.
     * @param rangeAxis
     *            the range axis.
     * @param dataset
     *            the dataset.
     * @param series
     *            the series index (zero-based).
     * @param item
     *            the item index (zero-based).
     * @param crosshairState
     *            crosshair information for the plot (<code>null</code> permitted).
     * @param pass
     *            the pass index.
     */
    public void drawItem(Graphics2D g2, XYItemRendererState state, Rectangle2D dataArea, PlotRenderingInfo info,
            XYPlot plot, ValueAxis domainAxis, ValueAxis rangeAxis, XYDataset dataset, int series, int item,
            CrosshairState crosshairState, int pass) {

        if (!getItemVisible(series, item)) {
            return;
        }
        IntervalXYDataset intervalDataset = (IntervalXYDataset) dataset;

        double value0;
        double value1;
        if (this.getUseYInterval()) {
            value0 = intervalDataset.getStartYValue(series, item);
            value1 = intervalDataset.getEndYValue(series, item);
        } else {
            value0 = this.getBase();
            value1 = intervalDataset.getYValue(series, item);
        }
        if (Double.isNaN(value0) || Double.isNaN(value1)) {
            return;
        }
        if (value0 <= value1) {
            if (!rangeAxis.getRange().intersects(value0, value1)) {
                return;
            }
        } else {
            if (!rangeAxis.getRange().intersects(value1, value0)) {
                return;
            }
        }

        double translatedValue0 = rangeAxis.valueToJava2D(value0, dataArea, plot.getRangeAxisEdge());
        double translatedValue1 = rangeAxis.valueToJava2D(value1, dataArea, plot.getRangeAxisEdge());
        double bottom = Math.min(translatedValue0, translatedValue1);
        double top = Math.max(translatedValue0, translatedValue1);

        double startX = intervalDataset.getStartXValue(series, item);
        if (Double.isNaN(startX)) {
            return;
        }
        double endX = intervalDataset.getEndXValue(series, item);
        if (Double.isNaN(endX)) {
            return;
        }
        if (startX <= endX) {
            if (!domainAxis.getRange().intersects(startX, endX)) {
                return;
            }
        } else {
            if (!domainAxis.getRange().intersects(endX, startX)) {
                return;
            }
        }

        RectangleEdge location = plot.getDomainAxisEdge();
        double translatedStartX = domainAxis.valueToJava2D(startX, dataArea, location);
        double translatedEndX = domainAxis.valueToJava2D(endX, dataArea, location);

        // ============================
        double translatedWidth = Math.max(0, Math.abs(translatedEndX - translatedStartX));
        if (getMargin() > 0.0) {
            double cut = translatedWidth * getMargin();
            translatedWidth = translatedWidth - cut;
        }
        if (maxBarWidth > 0) {
            translatedWidth = Math.min(translatedWidth, maxBarWidth);
        }
        if (translatedWidth < 2) {
            translatedWidth = 0;
        } else if (translatedWidth < 4) {
            translatedWidth = 2;
        } else if (translatedWidth < 6) {
            translatedWidth = 4;
        } else {
            translatedWidth = (int) (translatedWidth / 2) * 2;
        }
        if (this.getBarAlignmentFactor() >= 0.0 && this.getBarAlignmentFactor() <= 1.0) {
            double x = intervalDataset.getXValue(series, item);
            double translatedX = domainAxis.valueToJava2D(x, dataArea, location);
            translatedStartX = translatedX - translatedWidth * this.getBarAlignmentFactor();
        }
        translatedEndX = translatedStartX + translatedWidth;
        // ============================

        // if (maxBarWidth > 0) {
        // double interval = translatedEndX - translatedStartX;
        // if (interval > maxBarWidth) {
        // translatedEndX = translatedStartX + maxBarWidth;
        // }
        // }

        // // is there an alignment adjustment to be made?
        // if (this.getBarAlignmentFactor() >= 0.0 && this.getBarAlignmentFactor() <= 1.0) {
        // double x = intervalDataset.getXValue(series, item);
        // double translatedX = domainAxis.valueToJava2D(x, dataArea, location);
        // double interval = translatedEndX - translatedStartX;
        // translatedStartX = translatedX - interval * this.getBarAlignmentFactor();
        // translatedEndX = translatedStartX + interval;
        // }

        // double translatedWidth = Math.max(0, Math.abs(translatedEndX - translatedStartX));

        double left = Math.min(translatedStartX, translatedEndX);
        // if (getMargin() > 0.0) {
        // double cut = translatedWidth * getMargin();
        // translatedWidth = translatedWidth - cut;
        // left = left + cut / 2;
        // }
        left = Math.rint(left);
        bottom = Math.rint(bottom);
        top = Math.rint(top);

        Rectangle2D bar = null;
        PlotOrientation orientation = plot.getOrientation();
        if (orientation == PlotOrientation.HORIZONTAL) {
            // clip left and right bounds to data area
            bottom = Math.max(bottom, dataArea.getMinX());
            top = Math.min(top, dataArea.getMaxX());
            bar = new Rectangle2D.Double(bottom, left, top - bottom, translatedWidth);
        } else if (orientation == PlotOrientation.VERTICAL) {
            // clip top and bottom bounds to data area
            bottom = Math.max(bottom, dataArea.getMinY());
            top = Math.min(top, dataArea.getMaxY());
            bar = new Rectangle2D.Double(left, bottom, translatedWidth, top - bottom);
        }

        boolean positive = (value1 > 0.0);
        boolean inverted = rangeAxis.isInverted();
        RectangleEdge barBase;
        if (orientation == PlotOrientation.HORIZONTAL) {
            if (positive && inverted || !positive && !inverted) {
                barBase = RectangleEdge.RIGHT;
            } else {
                barBase = RectangleEdge.LEFT;
            }
        } else {
            if (positive && !inverted || !positive && inverted) {
                barBase = RectangleEdge.BOTTOM;
            } else {
                barBase = RectangleEdge.TOP;
            }
        }
        if (getShadowsVisible()) {
            this.getBarPainter().paintBarShadow(g2, this, series, item, bar, barBase, !this.getUseYInterval());
        }
        this.getBarPainter().paintBar(g2, this, series, item, bar, barBase);

        if (isItemLabelVisible(series, item)) {
            XYItemLabelGenerator generator = getItemLabelGenerator(series, item);
            drawItemLabel(g2, dataset, series, item, plot, generator, bar, value1 < 0.0);
        }

        // update the crosshair point
        double x1 = (startX + endX) / 2.0;
        double y1 = dataset.getYValue(series, item);
        double transX1 = domainAxis.valueToJava2D(x1, dataArea, location);
        double transY1 = rangeAxis.valueToJava2D(y1, dataArea, plot.getRangeAxisEdge());
        int domainAxisIndex = plot.getDomainAxisIndex(domainAxis);
        int rangeAxisIndex = plot.getRangeAxisIndex(rangeAxis);
        updateCrosshairValues(crosshairState, x1, y1, domainAxisIndex, rangeAxisIndex, transX1, transY1, plot
                .getOrientation());

        EntityCollection entities = state.getEntityCollection();
        if (entities != null) {
            addEntity(entities, bar, dataset, series, item, 0.0, 0.0);
        }

    }

}
