package org.jfree.chart.annotations;

import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.geom.Rectangle2D;

import org.jfree.chart.annotations.AbstractXYAnnotation;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.XYPlot;

public class BaseXYAnnotation extends AbstractXYAnnotation {

    /** The x-coordinate. */
    protected double x1;

    /** The y-coordinate. */
    protected double y1;

    /** The x-coordinate. */
    protected double x2;

    /** The y-coordinate. */
    protected double y2;

    /** The line stroke. */
    protected transient Stroke stroke;
    
    protected int antialiasingStrokeWidth = 2;

    public static String getClassID() {
    	return BaseXYAnnotation.class.getSimpleName();
    }

    public double getX1() {
        return x1;
    }

    public void setX1(double x1) {

        this.x1 = x1;
    }

    public double getY1() {
        return y1;
    }

    public void setY1(double y1) {
        this.y1 = y1;
    }

    public double getX2() {
        return x2;
    }

    public void setX2(double x2) {
        this.x2 = x2;
    }

    public double getY2() {
        return y2;
    }

    public void setY2(double y2) {
        this.y2 = y2;
    }

    public Stroke getStroke() {
        return stroke;
    }

    public void setStroke(Stroke stroke) {
        this.stroke = stroke;
    }

    @Override
    public void draw(Graphics2D g2, XYPlot plot, Rectangle2D dataArea, ValueAxis domainAxis, ValueAxis rangeAxis,
            int rendererIndex, PlotRenderingInfo info) {
        // TODO Auto-generated method stub

    }

}
