package com.etnet.ui.chart;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.Line2D.Float;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

import org.jfree.chart.annotations.BaseXYAnnotation;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.plot.Plot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.util.LineUtilities;
import org.jfree.io.SerialUtilities;
import org.jfree.ui.RectangleEdge;
import org.jfree.util.ObjectUtilities;
import org.jfree.util.PaintUtilities;
import org.jfree.util.PublicCloneable;
import org.jfree.util.ShapeUtilities;

/**
 * A simple line annotation that can be placed on an {@link XYPlot}.
 */
public class ParallelLineAnnotation extends BaseXYAnnotation implements Cloneable, PublicCloneable, Serializable {

    /** For serialization. */
    private static final long serialVersionUID = -80535465244091334L;

    private double xOffset;

    private double yOffset;

    /** The line color. */
    private transient Paint paint;

    private Float line2;

    private Float line;

    private boolean isParallelSegment;

    private boolean isTvbParallel;

    /**
     * Creates a new annotation that draws a line from (x1, y1) to (x2, y2) where the coordinates are measured in data
     * space (that is, against the plot's axes).
     * 
     * @param x1
     *            the x-coordinate for the start of the line.
     * @param y1
     *            the y-coordinate for the start of the line.
     * @param x2
     *            the x-coordinate for the end of the line.
     * @param y2
     *            the y-coordinate for the end of the line.
     */
    public ParallelLineAnnotation(double x1, double y1, double x2, double y2, double xOffset, double yOffset) {
        this(x1, y1, x2, y2, xOffset, yOffset, new BasicStroke(1.0f), Color.black, false);
    }

    /**
     * Creates a new annotation that draws a line from (x1, y1) to (x2, y2) where the coordinates are measured in data
     * space (that is, against the plot's axes).
     * 
     * @param x1
     *            the x-coordinate for the start of the line.
     * @param y1
     *            the y-coordinate for the start of the line.
     * @param x2
     *            the x-coordinate for the end of the line.
     * @param y2
     *            the y-coordinate for the end of the line.
     * @param stroke
     *            the line stroke (<code>null</code> not permitted).
     * @param paint
     *            the line color (<code>null</code> not permitted).
     */
    public ParallelLineAnnotation(double x1, double y1, double x2, double y2, double xOffset, double yOffset,
            Stroke stroke, Paint paint, boolean isParallelSegment) {
        this(x1, y1, x2, y2, xOffset, yOffset, stroke, paint, isParallelSegment, false);
    }

    public ParallelLineAnnotation(double x1, double y1, double x2, double y2, double xOffset, double yOffset,
            Stroke stroke, Paint paint, boolean isParallelSegment, boolean isTvbParallel) {

        if (stroke == null) {
            throw new IllegalArgumentException("Null 'stroke' argument.");
        }
        if (paint == null) {
            throw new IllegalArgumentException("Null 'paint' argument.");
        }
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.xOffset = xOffset;
        this.yOffset = yOffset;
        this.stroke = stroke;
        this.paint = paint;
        this.isParallelSegment = isParallelSegment;
        this.isTvbParallel = isTvbParallel;

    }

    /**
     * Draws the annotation. This method is called by the {@link XYPlot} class, you won't normally need to call it
     * yourself.
     * 
     * @param g2
     *            the graphics device.
     * @param plot
     *            the plot.
     * @param dataArea
     *            the data area.
     * @param domainAxis
     *            the domain axis.
     * @param rangeAxis
     *            the range axis.
     * @param rendererIndex
     *            the renderer index.
     * @param info
     *            if supplied, this info object will be populated with entity information.
     */
    public void draw(Graphics2D g2, XYPlot plot, Rectangle2D dataArea, ValueAxis domainAxis, ValueAxis rangeAxis,
            int rendererIndex, PlotRenderingInfo info) {

        PlotOrientation orientation = plot.getOrientation();
        RectangleEdge domainEdge = Plot.resolveDomainAxisLocation(plot.getDomainAxisLocation(), orientation);
        RectangleEdge rangeEdge = Plot.resolveRangeAxisLocation(plot.getRangeAxisLocation(), orientation);
        float j2DX1 = 0.0f;
        float j2DX2 = 0.0f;
        float j2DY1 = 0.0f;
        float j2DY2 = 0.0f;
        float j2DX3 = 0.0f;
        float j2DX4 = 0.0f;
        float j2DY3 = 0.0f;
        float j2DY4 = 0.0f;
        if (orientation == PlotOrientation.VERTICAL) {
            j2DX1 = (float) domainAxis.valueToJava2D(this.x1, dataArea, domainEdge);
            j2DY1 = (float) rangeAxis.valueToJava2D(this.y1, dataArea, rangeEdge);
            j2DX2 = (float) domainAxis.valueToJava2D(this.x2, dataArea, domainEdge);
            j2DY2 = (float) rangeAxis.valueToJava2D(this.y2, dataArea, rangeEdge);
            j2DX3 = (float) domainAxis.valueToJava2D(this.x1 + xOffset, dataArea, domainEdge);
            j2DY3 = (float) rangeAxis.valueToJava2D(this.y1 + yOffset, dataArea, rangeEdge);
        } else if (orientation == PlotOrientation.HORIZONTAL) {
            j2DY1 = (float) domainAxis.valueToJava2D(this.x1, dataArea, domainEdge);
            j2DX1 = (float) rangeAxis.valueToJava2D(this.y1, dataArea, rangeEdge);
            j2DY2 = (float) domainAxis.valueToJava2D(this.x2, dataArea, domainEdge);
            j2DX2 = (float) rangeAxis.valueToJava2D(this.y2, dataArea, rangeEdge);
            j2DY3 = (float) domainAxis.valueToJava2D(this.x1 + xOffset, dataArea, domainEdge);
            j2DX3 = (float) rangeAxis.valueToJava2D(this.y1 + yOffset, dataArea, rangeEdge);
        }
        // j2DX3 = (float) (j2DX1 + this.xOffset);
        // j2DY3 = (float) (j2DY1 + this.yOffset);
        j2DX4 = j2DX2 + (j2DX3 - j2DX1);
        j2DY4 = j2DY2 + (j2DY3 - j2DY1);
        // j2DX4 = (float) (j2DX2 + this.xOffset);
        // j2DY4 = (float) (j2DY2 + this.yOffset);
        if (isTvbParallel) {
            j2DX3 = (float) (j2DX1 + this.xOffset);
            j2DY3 = (float) (j2DY1 + this.yOffset);
            j2DX4 = (float) (j2DX2 + this.xOffset);
            j2DY4 = (float) (j2DY2 + this.yOffset);
        }
        if (!isParallelSegment) {
            float xAddFactor = j2DX2 - j2DX1;
            float yAddFactor = j2DY2 - j2DY1;
            if (xAddFactor != 0) {
                if (j2DX1 < j2DX2) {
                    while (j2DX1 > dataArea.getMinX() || j2DX3 > dataArea.getMinX()) {
                        j2DX1 -= xAddFactor;
                        j2DY1 -= yAddFactor;
                        j2DX3 -= xAddFactor;
                        j2DY3 -= yAddFactor;
                    }
                    while (j2DX2 < dataArea.getMaxX() || j2DX4 < dataArea.getMaxX()) {
                        j2DX2 += xAddFactor;
                        j2DY2 += yAddFactor;
                        j2DX4 += xAddFactor;
                        j2DY4 += yAddFactor;
                    }
                } else {
                    while (j2DX1 < dataArea.getMaxX() || j2DX3 < dataArea.getMaxX()) {
                        j2DX1 -= xAddFactor;
                        j2DY1 -= yAddFactor;
                        j2DX3 -= xAddFactor;
                        j2DY3 -= yAddFactor;
                    }
                    while (j2DX2 > dataArea.getMinX() || j2DX4 > dataArea.getMinX()) {
                        j2DX2 += xAddFactor;
                        j2DY2 += yAddFactor;
                        j2DX4 += xAddFactor;
                        j2DY4 += yAddFactor;
                    }
                }
            } else {
                if (j2DY1 < j2DY2) {
                    j2DY1 = (float) dataArea.getMinY();
                    j2DY3 = (float) dataArea.getMinY();
                    j2DY2 = (float) dataArea.getMaxY();
                    j2DY4 = (float) dataArea.getMaxY();
                } else {
                    j2DY1 = (float) dataArea.getMinY();
                    j2DY3 = (float) dataArea.getMinY();
                    j2DY2 = (float) dataArea.getMaxY();
                    j2DY4 = (float) dataArea.getMaxY();
                }
            }
        }

        g2.setPaint(this.paint);
        g2.setStroke(this.stroke);
        line = new Line2D.Float(j2DX1, j2DY1, j2DX2, j2DY2);
        line2 = new Line2D.Float(j2DX3, j2DY3, j2DX4, j2DY4);
        // line is clipped to avoid JRE bug 6574155, for more info
        // see JFreeChart bug 2221495
        boolean visible = LineUtilities.clipLine(line, dataArea);
        if (visible) {
            if (((BasicStroke) stroke).getLineWidth() >= antialiasingStrokeWidth) {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            }
            g2.draw(line);
            g2.draw(line2);
            if (((BasicStroke) stroke).getLineWidth() >= antialiasingStrokeWidth) {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            }
        }

        MultShape newShape = new MultShape();
        newShape.add(ShapeUtilities.createLineRegion(line, 3.0f));
        newShape.add(ShapeUtilities.createLineRegion(line2, 3.0f));
        String toolTip = getToolTipText();
        String url = getURL();
        if (toolTip != null || url != null) {
            addEntity(info, newShape, rendererIndex, toolTip, url);
        }
    }

    public boolean isPointInFirstParalle(Point point) {
        if (line != null && ShapeUtilities.createLineRegion(line, 3.0f).contains(point)) {
            return true;
        }
        return false;
    }

    public double getX1() {
        return x1;
    }

    public double getY1() {
        return y1;
    }

    public double getX2() {
        return x2;
    }

    public double getY2() {
        return y2;
    }

    public double getXOffset() {
        return xOffset;
    }

    public double getYOffset() {
        return yOffset;
    }

    public void setXOffset(double offset) {
        xOffset = offset;
    }

    public void setYOffset(double offset) {
        yOffset = offset;
    }

    public Stroke getStroke() {
        return stroke;
    }

    public Paint getPaint() {
        return paint;
    }

    /**
     * Tests this object for equality with an arbitrary object.
     * 
     * @param obj
     *            the object to test against (<code>null</code> permitted).
     * @return <code>true</code> or <code>false</code>.
     */
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (!super.equals(obj)) {
            return false;
        }
        if (!(obj instanceof ParallelLineAnnotation)) {
            return false;
        }
        ParallelLineAnnotation that = (ParallelLineAnnotation) obj;
        if (this.x1 != that.x1) {
            return false;
        }
        if (this.y1 != that.y1) {
            return false;
        }
        if (this.x2 != that.x2) {
            return false;
        }
        if (this.y2 != that.y2) {
            return false;
        }
        if (this.xOffset != that.xOffset) {
            return false;
        }
        if (this.yOffset != that.yOffset) {
            return false;
        }
        if (!PaintUtilities.equal(this.paint, that.paint)) {
            return false;
        }
        if (!ObjectUtilities.equal(this.stroke, that.stroke)) {
            return false;
        }
        // seems to be the same...
        return true;
    }

    /**
     * Returns a hash code.
     * 
     * @return A hash code.
     */
    public int hashCode() {
        int result;
        long temp;
        temp = Double.doubleToLongBits(this.x1);
        result = (int) (temp ^ (temp >>> 32));
        temp = Double.doubleToLongBits(this.x2);
        result = 29 * result + (int) (temp ^ (temp >>> 32));
        temp = Double.doubleToLongBits(this.y1);
        result = 29 * result + (int) (temp ^ (temp >>> 32));
        temp = Double.doubleToLongBits(this.y2);
        result = 29 * result + (int) (temp ^ (temp >>> 32));
        temp = Double.doubleToLongBits(this.xOffset);
        result = 29 * result + (int) (temp ^ (temp >>> 32));
        temp = Double.doubleToLongBits(this.yOffset);
        result = 29 * result + (int) (temp ^ (temp >>> 32));
        return result;
    }

    /**
     * Returns a clone of the annotation.
     * 
     * @return A clone.
     * @throws CloneNotSupportedException
     *             if the annotation can't be cloned.
     */
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    /**
     * Provides serialization support.
     * 
     * @param stream
     *            the output stream.
     * @throws IOException
     *             if there is an I/O error.
     */
    private void writeObject(ObjectOutputStream stream) throws IOException {
        stream.defaultWriteObject();
        SerialUtilities.writePaint(this.paint, stream);
        SerialUtilities.writeStroke(this.stroke, stream);
    }

    /**
     * Provides serialization support.
     * 
     * @param stream
     *            the input stream.
     * @throws IOException
     *             if there is an I/O error.
     * @throws ClassNotFoundException
     *             if there is a classpath problem.
     */
    private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
        this.paint = SerialUtilities.readPaint(stream);
        this.stroke = SerialUtilities.readStroke(stream);
    }

    public boolean isParallelSegment() {
        return isParallelSegment;
    }

}
