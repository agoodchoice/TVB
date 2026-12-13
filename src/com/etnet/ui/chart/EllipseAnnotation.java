package com.etnet.ui.chart;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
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

import com.etnet.ui.chart.drawtools.StyleBean;

import java.awt.geom.Ellipse2D;

public class EllipseAnnotation extends BaseXYAnnotation implements Cloneable, PublicCloneable, Serializable {

    private static final long serialVersionUID = -8271481618187923831L;

    /** The line color. */
    private transient Paint paint;
    private transient Paint bgPaint;

    public static final transient Color paint_default = new Color(254, 66, 66);
    public static final transient Color bgPaint_default =  new Color(254, 66, 66, 127);
    
    
    public Paint getBgPaint() {
		return bgPaint;
	}

	public void setBgPaint(Paint bgPaint) {
		this.bgPaint = bgPaint;
	}

	public void setPaint(Paint paint) {
		this.paint = paint;
	}
	
    public static String getClassID() {
    	return "EllipseAnnotation";
    }    
    
    public StyleBean getStyle() {
    	StyleBean style = new StyleBean();
    	style.stroke = (BasicStroke)this.getStroke();
    	style.paint = this.paint;
    	style.bgOrFill = this.bgPaint;
    	style.calssID = EllipseAnnotation.getClassID();
    	return style;
    }
    
    
    public EllipseAnnotation(double x1, double y1, double x2, double y2) {
        this(x1, y1, x2, y2, new BasicStroke(1.0f), paint_default, bgPaint_default);
    }

    public EllipseAnnotation(double x1, double y1, double x2, double y2, Stroke stroke, Paint paint, Paint bgPaint) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.stroke = stroke;
        this.paint = paint;
        this.bgPaint = bgPaint;
        this.stroke = new BasicStroke(3f);
    }

    public static double[][] toTLBRPoints(double[] p1, double[] p2) {
        if (p2[0] >= p1[0]) {
            if (p2[1] >= p1[1]) {
                return new double[][] { { p1[0], p1[1] }, { p2[0], p2[1] } };
            } else {
                return new double[][] { { p1[0], p2[1] }, { p2[0], p1[1] } };
            }
        } else {
            if (p2[1] >= p1[1]) {
                return new double[][] { { p2[0], p1[1] }, { p1[0], p2[1] } };
            } else {
                return new double[][] { { p2[0], p2[1] }, { p1[0], p1[1] } };
            }
        }
    }
    
    public void draw(Graphics2D g2, XYPlot plot, Rectangle2D dataArea, ValueAxis domainAxis, ValueAxis rangeAxis,
            int rendererIndex, PlotRenderingInfo info) {
        PlotOrientation orientation = plot.getOrientation();
        RectangleEdge domainEdge = Plot.resolveDomainAxisLocation(plot.getDomainAxisLocation(), orientation);
        RectangleEdge rangeEdge = Plot.resolveRangeAxisLocation(plot.getRangeAxisLocation(), orientation);
        float j2DX1 = 0.0f;
        float j2DX2 = 0.0f;
        float j2DY1 = 0.0f;
        float j2DY2 = 0.0f;

        if (orientation == PlotOrientation.VERTICAL) {
            j2DX1 = (float) domainAxis.valueToJava2D(this.x1, dataArea, domainEdge);
            j2DY1 = (float) rangeAxis.valueToJava2D(this.y1, dataArea, rangeEdge);
            j2DX2 = (float) domainAxis.valueToJava2D(this.x2, dataArea, domainEdge);
            j2DY2 = (float) rangeAxis.valueToJava2D(this.y2, dataArea, rangeEdge);
        } else if (orientation == PlotOrientation.HORIZONTAL) {
            j2DY1 = (float) domainAxis.valueToJava2D(this.x1, dataArea, domainEdge);
            j2DX1 = (float) rangeAxis.valueToJava2D(this.y1, dataArea, rangeEdge);
            j2DY2 = (float) domainAxis.valueToJava2D(this.x2, dataArea, domainEdge);
            j2DX2 = (float) rangeAxis.valueToJava2D(this.y2, dataArea, rangeEdge);
        }
        
        g2.setPaint(this.paint);
        g2.setStroke(this.stroke);
        
        double[][] ps2D = new double[2][2];
        ps2D[0][0] = j2DX1;
        ps2D[0][1] = j2DY1;

        ps2D[1][0] = j2DX2;
       
        ps2D[1][1] = j2DY2;
        
        double[][] rect = toTLBRPoints(ps2D[0], ps2D[1]);
        
        Ellipse2D shape = new Ellipse2D.Double(j2DX1, j2DY1, j2DX2-j2DX1, j2DY2-j2DY1);
        
        shape.setFrame(rect[0][0], rect[0][1], rect[1][0] - rect[0][0], rect[1][1] - rect[0][1]);
        
        
        g2.draw(shape);
        
        int more = 8;
        Rectangle2D newShape = new Rectangle2D.Double(j2DX1, j2DY1, j2DX2-j2DX1, j2DY2-j2DY1);;
        double new_x = rect[0][0] -more > 0 ? rect[0][0] -more : 0;
        double new_y = rect[0][1]-more > 0 ? rect[0][1]-more : 0;
        newShape.setFrame(new_x, new_y, rect[1][0] - rect[0][0] + more, rect[1][1] - rect[0][1] + more);
        
        if(this.bgPaint != null) {
	       	g2.setPaint(this.bgPaint);
	       	g2.fill(shape);
        }

        String toolTip = getToolTipText();
        String url = getURL();
        
        if (toolTip != null || url != null) {
        	
            addEntity(info, newShape, rendererIndex, toolTip, url);
        }
    }

    private static GeneralPath getArrow(double x1, double y1, double x2, double y2, double L, double H) {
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
        arrow.lineTo((float) x2, (float) y2);
        arrow.closePath();
        return arrow;
    }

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
        if (!(obj instanceof ETLineAnnotation)) {
            return false;
        }
        EllipseAnnotation that = (EllipseAnnotation) obj;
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

}
