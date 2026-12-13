package com.etnet.ui.chart.commchart.panel.composite.components;

import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.jfree.chart.axis.AxisState;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.TickType;
import org.jfree.chart.axis.ValueTick;
import org.jfree.data.Range;
import org.jfree.text.TextUtilities;
import org.jfree.ui.RectangleEdge;

public class ETNumberAxis extends NumberAxis {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private int topGap = -1;
    private int tickGap = 5;
    private boolean isLargeFont = false;
    
    private static int sequence_ID = 1;
    private int hashcode = 1;
    
    private boolean isfixedLowerUpperValue =false;
    private double fixedLower = 0.00;
    private double fixedUpper = 0.00;
    
    public void setfixedRange(boolean isfixedLowerUpperValue, double fixedLower, double fixedUpper) {
    	this.isfixedLowerUpperValue = isfixedLowerUpperValue;
    	this.fixedLower = fixedLower;
    	this.fixedUpper = fixedUpper;
    }
    
    public void configure() {
        super.configure();
        

       // isfixedLowerUpperValue = true;
        
        boolean isLowerChange = false;
        boolean isUpperChange = false;
        
		if(isfixedLowerUpperValue){
	        double lower = getLowerBound();
	        double upper = getUpperBound();
	        
	        if(Double.isNaN(upper) || Double.isNaN(lower)) {
	        	return;
	        }
	        
	        if(!Double.isNaN(fixedLower)) {
	        
	        		// lower = Math.min(lower, this.fixedLower);
	        		if(fixedLower < lower) {
	        			lower = fixedLower; 
	        			isLowerChange = true;
	        		}
	        }
	        
	        if(!Double.isNaN(fixedUpper)) {
	        		if(fixedUpper > upper) {
	        			upper =  fixedUpper;
	        			isUpperChange = true;
	        		}
	        }
        	
	        
	        // double newUpper = Math.max(this.range.get, Math.abs(upper));
	        
	        if(!Double.isNaN(lower) && !Double.isNaN(upper)) {
	        	double range = upper - lower;
	        	range = range * 0.1;
	        	if(upper < fixedUpper + range) {
	        		upper =  fixedUpper + range;
	        	}

	        	if(lower >  fixedLower - range) {
	        		lower =  fixedLower - range;
	        	}
	        	setRange(new Range(lower, upper), false, false);
	        }
		}
    }
    
    
    
    public int hashCode() {
    	return this.hashcode;
    }
    
    public ETNumberAxis() {
        super();
        hashcode = sequence_ID++; 
    }
    
    public ETNumberAxis(String label) {
        super(label);
        hashcode = sequence_ID++;
    }

    public boolean isLargeFont() {
    	return this.isLargeFont;
    }
    
    public void setLargeFont(boolean isLargeFont) {
    	
     	
    	this.isLargeFont = isLargeFont;
    	//try{
    	//	throw new java.nio.channels.AlreadyConnectedException();
    	//}catch(Exception e ){
    	//	e.printStackTrace();
    	//}
        
    }

    public void setTopGap(int topGap) {
        this.topGap = topGap;
    }

    public void setTickGap(int tickGap) {
        this.tickGap = tickGap;
        
//        try{
//        	throw new java.nio.channels.AlreadyConnectedException();
//        }catch(Exception e){
//        	e.printStackTrace();
//        }
        
    }

    @Override
    protected AxisState drawTickMarksAndLabels(Graphics2D g2, double cursor, Rectangle2D plotArea,
            Rectangle2D dataArea, RectangleEdge edge) {
        AxisState state = new AxisState(cursor);

        if (isAxisLineVisible()) {
            drawAxisLine(g2, cursor, dataArea, edge);
        }

        List ticks = refreshTicks(g2, state, dataArea, edge);
        
        //System.err.println("---list_ticks=" + ticks);
        
        state.setTicks(ticks);
        g2.setFont(getTickLabelFont());
        Iterator iterator = ticks.iterator();
        double maxY = (float) valueToJava2D(super.getRange().getUpperBound(), dataArea, edge);
        double minY = (float) valueToJava2D(super.getRange().getLowerBound(), dataArea, edge);
        double lastXX = -1;
        List removeList = new ArrayList();
        while (iterator.hasNext()) {
            ValueTick tick = (ValueTick) iterator.next();
            if (!this.getRange().contains(tick.getValue())) {
                continue;
            }
            if (isTickLabelsVisible()) {
                g2.setPaint(getTickLabelPaint());
                double currXX = valueToJava2D(tick.getValue(), dataArea, edge);
                float[] anchorPoint = calculateAnchorPoint(tick, cursor, dataArea, edge);
                
                // System.err.println("------ minY=" + minY +"\t anchorPoint[1]=" + anchorPoint[1]);
                // System.err.println("------ this.isLargeFont=" + this.isLargeFont +"\t this=" + this.hashCode());
                int fontSize = g2.getFont().getSize();
                if( this.isLargeFont && (anchorPoint[1] -  minY < fontSize/4) ) {
                	anchorPoint[1] -= fontSize/4;
                }
                	
//                if("0".equalsIgnoreCase(tick.getText()) || "0K".equalsIgnoreCase(tick.getText()) || "0M".equalsIgnoreCase(tick.getText())){
//                	int fontSize = g2.getFont().getSize();  
//                	if(fontSize > 20) {  
//                		anchorPoint[1] -= fontSize/8;
//                	}
//                }
                
                if (topGap > 0 && anchorPoint[1] - topGap <= maxY) {
                    removeList.add(tick);
                    continue;
                } else if(ticks.size() > 3){
                    if (tick.getTickType().equals(TickType.MAJOR)) {
                        if (lastXX == -1) {
                            lastXX = currXX;
                        } else if (lastXX > 0
                                && Math.abs(currXX - lastXX) < (tickGap + g2.getFontMetrics().getHeight())) {
                            removeList.add(tick);
                            continue;
                        }
                        lastXX = currXX;
                    }
                }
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
}
