package com.etnet.ui.chart;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Rectangle;
import java.awt.Shape;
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

import com.etnet.ui.ResManager;
import com.etnet.ui.chart.drawtools.StyleBean;
import com.etnet.ui.formatter.Util;
import com.etnet.utilities.SwingUtil;

/**
 * A simple line annotation that can be placed on an {@link XYPlot}.
 */
public class LevelLineAnnotation extends BaseXYAnnotation implements Cloneable, PublicCloneable, Serializable {

    /** For serialization. */
    private static final long serialVersionUID = -80535465244091334L;

    /** The line color. */
    private transient Paint paint = Color.YELLOW;

    /** The text color. */
    private transient Paint textPaint = Color.YELLOW;
    private double leftsideOffset = 0.5d;
    Stroke 	hightStroke = null;
    
    int dp = -1;
    // private boolean isTV_Mode3 = false;
    /**
     * Creates a new annotation that draws a line from (x1, y1) to (x2, y2) where the coordinates are measured in data
     * space (that is, against the plot's axes).
     * 
     * @param x1
     *            the x-coordinate for the start of the line.
     * @param y1
     *            the y-coordinate for the start of the line.
     * @param stroke
     *            the line stroke (<code>null</code> not permitted).
     * @param paint
     *            the line color (<code>null</code> not permitted).
     */
    
    public static String getClassID() {
    	return "LevelLineAnnotation";
    }
    
    public void setDp(int dp) {
    	this.dp = dp;
    }
    
    public int getDp() {
    	return this.dp;
    }
    
    public StyleBean getStyle() {
    	StyleBean style = new StyleBean();
    	style.stroke = (BasicStroke)this.getStroke();
    	style.paint = this.paint;
    	style.bgOrFill = this.textPaint;
    	style.calssID = LevelLineAnnotation.getClassID();
    	return style;
    }
    public void setLeftsideOffset(double leftsideOffset) {
    	this.leftsideOffset = leftsideOffset;
    }
    public double getLeftsideOffset() {
    	return this.leftsideOffset;
    }
    
    public LevelLineAnnotation(double x1, double y1, Stroke stroke, Paint paint, Paint textPaint) {
    	
    	this(x1, y1, stroke, paint,textPaint, -1, false);
    }
    
    public LevelLineAnnotation(double x1, double y1, Stroke stroke, Paint paint, Paint textPaint, int dp, boolean isTV_Mode3) {
    	//this.isTV_Mode3 = isTV_Mode3; 
    	this.dp = dp;
    	if(isTV_Mode3 ){
    		textPaint = paint;
    	}
    	if (stroke == null) {
            throw new IllegalArgumentException("Null 'stroke' argument.");
        }
        if (paint == null) {
            throw new IllegalArgumentException("Null 'paint' argument.");
        }
        this.x1 = x1;
        this.y1 = y1;
        
        this.stroke = stroke;
        this.paint = paint;
        this.textPaint = textPaint;
        
        
    }

    public Paint getTextPaint() {
        return textPaint;
    }

    public void setTextPaint(Paint textPaint) {
        this.textPaint = textPaint;
    }

    public void setPaint(Paint paint) {
        this.paint = paint;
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
        if (orientation == PlotOrientation.VERTICAL) {
            j2DY1 = (float) rangeAxis.valueToJava2D(this.y1, dataArea, rangeEdge);
        } else if (orientation == PlotOrientation.HORIZONTAL) {
            j2DY1 = (float) domainAxis.valueToJava2D(this.x1, dataArea, domainEdge);
        }
        j2DX1 = (float) dataArea.getMinX();
        j2DX2 = (float) dataArea.getMaxX();
        if (j2DX1 == j2DX2) {
            return;
        }
        if(this.hightStroke == null) {
        	g2.setStroke(this.stroke);
        } else {
        	g2.setStroke(this.hightStroke);
        }
        
        g2.setFont(ResManager.getFont("Chart.LevelLineFont"));
        // this.leftsideOffset = 0.2f;
        String text = getFormatValueStr(this.y1);
        int x = (int) Math.rint(j2DX1 + (j2DX2 - j2DX1) * this.leftsideOffset);
        int textLength = g2.getFontMetrics().stringWidth(text) + 5;
        if(x + textLength > j2DX2) {
        	x = (int)(j2DX2 - textLength);
        }
        Float lineLeft = new Line2D.Float(j2DX1, j2DY1, x - 3, j2DY1);
        Float lineRight = new Line2D.Float(x + g2.getFontMetrics().stringWidth(text) + 5, j2DY1, j2DX2, j2DY1);
        MultShape newShape = new MultShape();
        newShape.add(ShapeUtilities.createLineRegion(lineLeft, 3.0f));
        newShape.add(ShapeUtilities.createLineRegion(lineRight, 3.0f));
        boolean visible = LineUtilities.clipLine(lineLeft, dataArea);
        Shape textArea = new Rectangle(x, (int) j2DY1 - g2.getFontMetrics().getHeight() / 2, g2.getFontMetrics()
                .stringWidth(text), g2.getFontMetrics().getHeight());
        newShape.add(textArea);
        if (visible) {
            g2.setPaint(this.paint);
            

            
            if(this.paint == null) {
            	g2.setPaint(Color.YELLOW);
            }

            
            g2.draw(lineLeft);
            g2.setPaint(this.textPaint);
            
            if(this.textPaint == null) {
            	g2.setPaint(Color.YELLOW);
            }

            
            int y = g2.getFontMetrics().getAscent()
                    - (g2.getFontMetrics().getAscent() + g2.getFontMetrics().getDescent()) / 2;
            SwingUtil.drawString2D(g2, text, x, j2DY1 + y);
            g2.setPaint(this.paint);
            
           if(this.paint == null) {
            	g2.setPaint(Color.YELLOW);
            }
            
            g2.draw(lineRight);
        }
        String toolTip = getToolTipText();
        String url = getURL();
        if (toolTip != null || url != null) {
            addEntity(info, newShape, rendererIndex, toolTip, url);
        }
    }

    private String getFormatValueStr(double y1Value) {
        int noOfDecimal = 0;
        if (y1Value >= 1000) {
            noOfDecimal = 0;
        } else if (y1Value >= 10) {
            noOfDecimal = 2;
        } else {
            noOfDecimal = 3;
        }
        
        if(this.dp > 0) {
        	noOfDecimal =  this.dp;
        }
        
        return Util.formatDecimal(y1Value, noOfDecimal);
    }

    public double getX1() {
        return x1;
    }

    public double getY1() {
        return y1;
    }

    public void setX1(double x1) {
        this.x1 = x1;
    }

    public void setY1(double y1) {
    	
        this.y1 = y1;
    }

    public void setHightStroke(Stroke hightStroke) {
        this.hightStroke = hightStroke;
        
    }
    
    public Stroke getStroke() {
        return stroke;
    }


    public void setStroke(Stroke stroke) {
    	
        this.stroke = stroke;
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
        if (!(obj instanceof LevelLineAnnotation)) {
            return false;
        }
        LevelLineAnnotation that = (LevelLineAnnotation) obj;
        if (this.x1 != that.x1) {
            return false;
        }
        if (this.y1 != that.y1) {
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
        temp = Double.doubleToLongBits(this.y1);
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
