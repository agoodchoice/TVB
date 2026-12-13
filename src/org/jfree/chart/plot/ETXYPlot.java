package org.jfree.chart.plot;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Paint;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import javax.swing.ImageIcon;

import org.jfree.chart.axis.AxisSpace;
import org.jfree.chart.axis.AxisState;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.axis.ValueTick;
import org.jfree.chart.event.RendererChangeListener;
import org.jfree.chart.plot.component.ChartButton;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.data.Range;
import org.jfree.data.general.DatasetUtilities;
import org.jfree.data.xy.XYDataset;
import org.jfree.text.TextUtilities;
import org.jfree.ui.Align;
import org.jfree.ui.Layer;
import org.jfree.ui.RectangleEdge;
import org.jfree.ui.RectangleInsets;
import org.jfree.ui.TextAnchor;
import org.jfree.util.PublicCloneable;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.ui.translog.Util;
import com.etnet.utilities.SwingUtil;

/**
 * A general class for plotting data in the form of (x, y) pairs. This plot can use data from any class that implements
 * the {@link XYDataset} interface.
 * <P>
 * <code>XYPlot</code> makes use of an {@link XYItemRenderer} to draw each point on the plot. By using different
 * renderers, various chart types can be produced.
 * <p>
 * The {@link org.jfree.chart.ChartFactory} class contains static methods for creating pre-configured charts.
 */
public class ETXYPlot extends XYPlot implements ValueAxisPlot, Pannable, Zoomable, RendererChangeListener, Cloneable,
        PublicCloneable, Serializable {
    private static final long serialVersionUID = 7044148245716569264L;
    private TimeZone timeZone = IQClient.timeZone_GMT8;
    private Color valueAxisLastFgColor = Color.black;
    private Color valueAxisLastBgColor;
    private Color valueAxisLowBgColor;
    private Color valueAxisLowFgColor = Color.black;
    private Color valueAxisHighFgColor = Color.black;
    private Color valueAxisHighBgColor;
    
    //private Font valueAxisFont = null;
    
	private boolean drawValueAxisTip;
    private boolean isVisiableXAisTip;
    private ChartButton upButton;
    private ChartButton downButton;
    private ChartButton closeButton;
    private boolean isVisibleCMRDButtom;
    public static String EDIT_PLOT_ACTION = "EDIT_PLOT";
    public static String UP_PLOT_ACTION = "MOVE_UP_PLOT";
    public static String DOWN_PLOT_ACTION = "MOVE_DOWN_PLOT";
    public static String CLOSE_PLOT_ACTION = "CLOSE_PLOT";
    protected boolean isActive = false;
    
    protected boolean isTV_Mode3 = false;
    
    protected boolean isTV_drawHigh = true;
    protected boolean isTV_drawLow = true;
    protected boolean isTV_drawClose = true;
    
    public boolean isTV_Mode3(){
    	return this.isTV_Mode3;
    }
    
    public void setTV_Mode3(boolean isTV_Mode3){
    	this.isTV_Mode3 = isTV_Mode3;
    }
    
    public void setTV_showStyle(boolean isTV_drawHigh, boolean isTV_drawLow, boolean isTV_drawClose) {
    	this.isTV_drawHigh = isTV_drawHigh;
    	this.isTV_drawLow = isTV_drawLow;
    	this.isTV_drawClose = isTV_drawClose;
    }
    

    /**
     * Creates a new <code>XYPlot</code> instance with no dataset, no axes and no renderer. You should specify these
     * items before using the plot.
     */
    
    public ETXYPlot() {
        this(null, null, null, null);
        // this.setInsets(null);
        //closePriceFont = this.getRangeAxis().getLabelFont();
    }

    public void setTimeZone(TimeZone zone) {
    	this.timeZone = zone; 
    	
    	if(zone == null) {
    		this.timeZone = IQClient.timeZone_GMT8;	
    	}
    	
        dailyFormat.setTimeZone(this.timeZone);
        minuteFormat.setTimeZone(this.timeZone);
    }

	/**
     * Creates a new plot with the specified dataset, axes and renderer. Any of the arguments can be <code>null</code>,
     * but in that case you should take care to specify the value before using the plot (otherwise a
     * <code>NullPointerException</code> may be thrown).
     * 
     * @param dataset
     *            the dataset (<code>null</code> permitted).
     * @param domainAxis
     *            the domain axis (<code>null</code> permitted).
     * @param rangeAxis
     *            the range axis (<code>null</code> permitted).
     * @param renderer
     *            the renderer (<code>null</code> permitted).
     */
    public ETXYPlot(XYDataset dataset, ValueAxis domainAxis, ValueAxis rangeAxis, XYItemRenderer renderer) {

        super(dataset, domainAxis, rangeAxis, renderer);

    }

    /**
     * Draws the plot within the specified area on a graphics device.
     * 
     * @param g2
     *            the graphics device.
     * @param area
     *            the plot area (in Java2D space).
     * @param anchor
     *            an anchor point in Java2D space (<code>null</code> permitted).
     * @param parentState
     *            the state from the parent plot, if there is one (<code>null</code> permitted).
     * @param info
     *            collects chart drawing information (<code>null</code> permitted).
     */
    public void draw(Graphics2D g2, Rectangle2D area, Point2D anchor, PlotState parentState, PlotRenderingInfo info) {
        synchronized (this) {
            // if the plot area is too small, just return...
            boolean b1 = (area.getWidth() <= MINIMUM_WIDTH_TO_DRAW);
            boolean b2 = (area.getHeight() <= MINIMUM_HEIGHT_TO_DRAW);
            if (b1 || b2) {
                return;
            }

            // record the plot area...
            if (info != null) {
                info.setPlotArea(area);
            }

            // adjust the drawing area for the plot insets (if any)...
            RectangleInsets insets = getInsets();
            insets.trim(area);

            RectangleInsets axisOffset = super.getAxisOffset();
            AxisSpace space = calculateAxisSpace(g2, area);
            Rectangle2D dataArea = space.shrink(area, null);
            // float x, float y, float w, float h
            Rectangle2D dataArea_orig = new Rectangle2D.Double(dataArea.getX(),
            		dataArea.getY(), dataArea.getWidth(), dataArea.getHeight());
            
            //java.awt.geom.Rectangle2D$Double[x=15.0,y=25.332552083333333,w=1342.0266666666666,h=303.95224609375]
            // if(java.awt.geom.Rectangle2D$Double[x=15.0,y=25.332552083333333,w=1342.0266666666666,h=303.95224609375])
            //draw the dataArea there.  
            //drawOutline(g2, dataArea);
            axisOffset.trim(dataArea);
            createAndAddEntity((Rectangle2D) dataArea.clone(), info, null, null);
            if (info != null) {
                info.setDataArea(dataArea);
            }

            // draw the plot background and axes...
            // drawBackground(g2, dataArea);
            drawBackground(g2, dataArea_orig);
            
            Map axisStateMap = drawAxes(g2, area, dataArea, info);

            PlotOrientation orient = getOrientation();

            // the anchor point is typically the point where the mouse last
            // clicked - the crosshairs will be driven off this point...
            if (anchor != null && !dataArea.contains(anchor)) {
                anchor = null;
            }
            CrosshairState crosshairState = new CrosshairState();
            crosshairState.setCrosshairDistance(Double.POSITIVE_INFINITY);
            crosshairState.setAnchor(anchor);

            crosshairState.setAnchorX(Double.NaN);
            crosshairState.setAnchorY(Double.NaN);
            if (anchor != null) {
                ValueAxis domainAxis = getDomainAxis();
                if (domainAxis != null) {
                    double x;
                    if (orient == PlotOrientation.VERTICAL) {
                        x = domainAxis.java2DToValue(anchor.getX(), dataArea, getDomainAxisEdge());
                    } else {
                        x = domainAxis.java2DToValue(anchor.getY(), dataArea, getDomainAxisEdge());
                    }
                    crosshairState.setAnchorX(x);
                }
                ValueAxis rangeAxis = getRangeAxis();
                if (rangeAxis != null) {
                    double y;
                    if (orient == PlotOrientation.VERTICAL) {
                        y = rangeAxis.java2DToValue(anchor.getY(), dataArea, getRangeAxisEdge());
                    } else {
                        y = rangeAxis.java2DToValue(anchor.getX(), dataArea, getRangeAxisEdge());
                    }
                    crosshairState.setAnchorY(y);
                }
            }
            crosshairState.setCrosshairX(getDomainCrosshairValue());
            crosshairState.setCrosshairY(getRangeCrosshairValue());
            Shape originalClip = g2.getClip();
            Composite originalComposite = g2.getComposite();

            g2.clip(dataArea);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, getForegroundAlpha()));

            AxisState domainAxisState = (AxisState) axisStateMap.get(getDomainAxis());
            if (domainAxisState == null) {
                if (parentState != null) {
                    domainAxisState = (AxisState) parentState.getSharedAxisStates().get(getDomainAxis());
                }
            }

            AxisState rangeAxisState = (AxisState) axisStateMap.get(getRangeAxis());
            if (rangeAxisState == null) {
                if (parentState != null) {
                    rangeAxisState = (AxisState) parentState.getSharedAxisStates().get(getRangeAxis());
                }
            }
            if (domainAxisState != null) {
                drawDomainTickBands(g2, dataArea, domainAxisState.getTicks());
            }
            if (rangeAxisState != null) {
                drawRangeTickBands(g2, dataArea, rangeAxisState.getTicks());
            }
            if (domainAxisState != null) {
                drawDomainGridlines(g2, dataArea, domainAxisState.getTicks());
                drawZeroDomainBaseline(g2, dataArea);
            }
            if (rangeAxisState != null) {
                drawRangeGridlines(g2, dataArea, rangeAxisState.getTicks());
                drawZeroRangeBaseline(g2, dataArea);
            }

            int rendererCount = super.getRendererCount();
            // draw the markers that are associated with a specific renderer...
            for (int i = 0; i < rendererCount; i++) {
                drawDomainMarkers(g2, dataArea, i, Layer.BACKGROUND);
            }
            for (int i = 0; i < rendererCount; i++) {
                drawRangeMarkers(g2, dataArea, i, Layer.BACKGROUND);
            }

            // now draw annotations and render data items...
            boolean foundData = false;
            DatasetRenderingOrder order = getDatasetRenderingOrder();
            if (order == DatasetRenderingOrder.FORWARD) {

                // draw background annotations
                for (int i = 0; i < rendererCount; i++) {
                    XYItemRenderer r = getRenderer(i);
                    if (r != null) {
                        ValueAxis domainAxis = getDomainAxisForDataset(i);
                        ValueAxis rangeAxis = getRangeAxisForDataset(i);
                        r.drawAnnotations(g2, dataArea, domainAxis, rangeAxis, Layer.BACKGROUND, info);
                    }
                }

                // render data items...
                // Object oldAntialiasingValue = g2.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
                // g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                for (int i = 0; i < getDatasetCount(); i++) {
                    foundData = render(g2, dataArea, i, info, crosshairState) || foundData;
                }
                // g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAntialiasingValue);

                // draw foreground annotations
                for (int i = 0; i < rendererCount; i++) {
                    XYItemRenderer r = getRenderer(i);
                    if (r != null) {
                        ValueAxis domainAxis = getDomainAxisForDataset(i);
                        ValueAxis rangeAxis = getRangeAxisForDataset(i);
                        r.drawAnnotations(g2, dataArea, domainAxis, rangeAxis, Layer.FOREGROUND, info);
                    }
                }

            } else if (order == DatasetRenderingOrder.REVERSE) {

                // draw background annotations
                for (int i = rendererCount - 1; i >= 0; i--) {
                    XYItemRenderer r = getRenderer(i);
                    if (i >= getDatasetCount()) { // we need the dataset to make
                        continue; // a link to the axes
                    }
                    if (r != null) {
                        ValueAxis domainAxis = getDomainAxisForDataset(i);
                        ValueAxis rangeAxis = getRangeAxisForDataset(i);
                        r.drawAnnotations(g2, dataArea, domainAxis, rangeAxis, Layer.BACKGROUND, info);
                    }
                }

                // Object oldAntialiasingValue = g2.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
                // g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // a boolean varial to control it.
                
                for (int i = getDatasetCount() - 1; i >= 0; i--) {
                    foundData = render(g2, dataArea, i, info, crosshairState) || foundData;
                }
                // g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAntialiasingValue);

                // draw foreground annotations
                for (int i = rendererCount - 1; i >= 0; i--) {
                    XYItemRenderer r = getRenderer(i);
                    if (i >= getDatasetCount()) { // we need the dataset to make
                        continue; // a link to the axes
                    }
                    if (r != null) {
                        ValueAxis domainAxis = getDomainAxisForDataset(i);
                        ValueAxis rangeAxis = getRangeAxisForDataset(i);
                        r.drawAnnotations(g2, dataArea, domainAxis, rangeAxis, Layer.FOREGROUND, info);
                    }
                }

            }

            // draw domain crosshair if required...
            int xAxisIndex = crosshairState.getDomainAxisIndex();
            ValueAxis xAxis = getDomainAxis(xAxisIndex);
            RectangleEdge xAxisEdge = getDomainAxisEdge(xAxisIndex);
            if (!super.isDomainCrosshairLockedOnData() && anchor != null) {
                double xx;
                if (orient == PlotOrientation.VERTICAL) {
                    xx = xAxis.java2DToValue(anchor.getX(), dataArea, xAxisEdge);
                } else {
                    xx = xAxis.java2DToValue(anchor.getY(), dataArea, xAxisEdge);
                }
                crosshairState.setCrosshairX(xx);
            }
            setDomainCrosshairValue(crosshairState.getCrosshairX(), false);
            if (isDomainCrosshairVisible()) {
                double x = getDomainCrosshairValue();
                Paint paint = getDomainCrosshairPaint();
                Stroke stroke = getDomainCrosshairStroke();
                drawDomainCrosshair(g2, dataArea, orient, x, xAxis, stroke, paint);
            }

            // draw range crosshair if required...
            int yAxisIndex = crosshairState.getRangeAxisIndex();
            ValueAxis yAxis = getRangeAxis(yAxisIndex);
            RectangleEdge yAxisEdge = getRangeAxisEdge(yAxisIndex);
            if (!super.isRangeCrosshairLockedOnData() && anchor != null) {
                double yy;
                if (orient == PlotOrientation.VERTICAL) {
                    yy = yAxis.java2DToValue(anchor.getY(), dataArea, yAxisEdge);
                } else {
                    yy = yAxis.java2DToValue(anchor.getX(), dataArea, yAxisEdge);
                }
                crosshairState.setCrosshairY(yy);
            }
            setRangeCrosshairValue(crosshairState.getCrosshairY(), false);
            
            Range rangeY = null;
        	ValueAxis rangeAxis = getRangeAxis();
        	if(rangeAxis != null) {
        		rangeY = rangeAxis.getRange();
        	}
            if (isDrawValueAxisTip() && super.getDataset() != null && rangeY != null) {
            	Range dataRange = getValueAxisVisibleRangeByDataset(super.getDataset(), false);
            	

                // if(!isTV_Mode3) 
                
                if(this.isTV_drawHigh) {
	                if (dataRange != null) {
	                	Double uppperBound = dataRange.getUpperBound();
	                	if(rangeY.contains(uppperBound)) {
		                    drawValueAxisTips(g2, dataArea, originalClip, rangeAxisState, yAxis, uppperBound,
		                                      getValueAxisHighBgColor(), getValueAxisHighFgColor());
	                	}
	                }
                }
                
                if(this.isTV_drawLow) {
	                if (dataRange != null) {
	                	Double lowBound = dataRange.getLowerBound();
	                	if(rangeY.contains(lowBound)) {
		                    drawValueAxisTips(g2, dataArea, originalClip, rangeAxisState, yAxis, lowBound,
		                                      getValueAxisLowBgColor(), getValueAxisLowFgColor());
	                	}
	                }
                }
                // draw last
                this.isTV_drawClose = true;
                if(this.isTV_drawClose) {
	                Double lastValue = super.getDataset().getYValue(0, super.getDataset().getItemCount(0) - 1);
	                

	                
	                if (isCanShowInArea(dataRange, lastValue) && rangeY.contains(lastValue)) {
	                    drawValueAxisTips(g2, dataArea, originalClip, rangeAxisState, yAxis, lastValue,
	                                      getValueAxisLastBgColor(), getValueAxisLastFgColor());
	                }
                }
                
                g2.setClip(dataArea);
            }
            if (isRangeCrosshairVisible()) {
                double y = getRangeCrosshairValue();
                Paint paint = getRangeCrosshairPaint();
                Stroke stroke = getRangeCrosshairStroke();
                drawRangeCrosshair(g2, dataArea, orient, y, yAxis, stroke, paint);
                // TODO: draw crosshair label
                if (isRangeCrosshairLabelVisible()) {
                    //
                    drawValueAxisTips(g2, dataArea, originalClip, rangeAxisState, yAxis, y, Color.green, Color.blue);
                    g2.setClip(dataArea);
                }
            }

            if (!foundData) {
                drawNoDataMessage(g2, dataArea);
            }

            for (int i = 0; i < rendererCount; i++) {
                drawDomainMarkers(g2, dataArea, i, Layer.FOREGROUND);
            }
            for (int i = 0; i < rendererCount; i++) {
                drawRangeMarkers(g2, dataArea, i, Layer.FOREGROUND);
            }

            drawAnnotations(g2, dataArea, info);
            g2.setClip(originalClip);
            g2.setComposite(originalComposite);

            // drawOutline(g2, dataArea);
            drawOutline(g2, dataArea_orig);
            
            if (isShowXAisTips() && getDomainCrosshairValue() != -1) {
                double x = getDomainCrosshairValue();
                drawDomainCrosshairTips(g2, dataArea, orient, x, xAxis, Color.green, Color.blue);
            }
            if (isVisibleCMRDButtom) {
                double emptyGap = 2 * closeButton.getRatio();
                double x = dataArea.getX() + dataArea.getWidth() - emptyGap - closeButton.getWidth();
                double y = dataArea.getY() + 7 * closeButton.getRatio();
                closeButton.draw(g2, (float) x, (float) y, 0, info);
                x = x - downButton.getWidth() - emptyGap;
                downButton.draw(g2, (float) x, (float) y, 0, info);
                x = x - upButton.getHeight() - emptyGap;
                upButton.draw(g2, (float) x, (float) y, 0, info);
            }
        }
    }

    public void setCMRDButtonVisible(boolean isVisible, boolean isResizeIcon, double ratio) {
        this.isVisibleCMRDButtom = isVisible;
        if (isVisible) {
            if (upButton == null) {
                upButton = new ChartButton("resource/images/chart/plot_up.gif", UP_PLOT_ACTION, this);
                downButton = new ChartButton("resource/images/chart/plot_down.gif", DOWN_PLOT_ACTION, this);
                closeButton = new ChartButton("resource/images/chart/plot_remove.gif", CLOSE_PLOT_ACTION, this);
                
                if(IQController.monitorRatio > 1.0){
                	//Added by Rocky for Resize of Big chart. reduce 50% up-resize
                	double tempRation = 1.0 + (IQController.monitorRatio - 1.0) / 2;  
                    upButton.setRatio(tempRation,tempRation,tempRation);
                    downButton.setRatio(tempRation,tempRation,tempRation);
                    closeButton.setRatio(tempRation,tempRation,tempRation);
                }
            }
            
            if (isResizeIcon) {
                upButton.setRatio(ratio, ratio, ratio);
                downButton.setRatio(ratio, ratio, ratio);
                closeButton.setRatio(ratio, ratio, ratio);
            }
        }
    }

    public Range getValueAxisVisibleRangeByDataset(XYDataset d, boolean isDomainAxis) {
        Range result = null;
        XYItemRenderer r = getRendererForDataset(d);
        if (isDomainAxis) {
            if (r != null) {
                result = Range.combine(result, r.findDomainBounds(d));
            } else {
                result = Range.combine(result, DatasetUtilities.findDomainBounds(d));
            }
        } else {
            if (r != null) {
                result = Range.combine(result, r.findRangeBounds(d));
            } else {
                result = Range.combine(result, DatasetUtilities.findRangeBounds(d));
            }
        }
        return result;
    }

    public void setXAxisTipsVisible(boolean isVisiable) {
        this.isVisiableXAisTip = isVisiable;
    }

    public boolean isShowXAisTips() {
        return this.isVisiableXAisTip;
    }

    private SimpleDateFormat dailyFormat = new SimpleDateFormat("dd/MM/yyyy");
    private SimpleDateFormat minuteFormat = new SimpleDateFormat("dd/MM HH:mm");

    private void drawDomainCrosshairTips(Graphics2D g2, Rectangle2D dataArea, PlotOrientation orient, double value,
            ValueAxis axis, Color bg, Color fg) {
        if (axis.getRange().contains(value)) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis((long) value);
            String dateString;
            if (!isXAxisTipWithWeekDay()) {
                dateString = minuteFormat.format(calendar.getTime());
            } else {
                dateString = dailyFormat.format(calendar.getTime());
                String week = Util.getWeekStr(calendar.get(Calendar.DAY_OF_WEEK) - 1);
                dateString = dateString + "/" + week;
            }
            double xx = axis.valueToJava2D(value, dataArea, RectangleEdge.BOTTOM);
            int stringWidth = g2.getFontMetrics().stringWidth(dateString);
            int rectWith = stringWidth + 10;
            int x = (int) Math.rint(xx - rectWith / 2.0);
            g2.setColor(bg);
            int y = (int) dataArea.getMaxY() + 2;
            g2.fillRect(x, y, rectWith, g2.getFontMetrics().getHeight());
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawRect(x, y, rectWith, g2.getFontMetrics().getHeight());
            g2.setColor(fg);
            y = y + g2.getFontMetrics().getAscent() + 1;
            x = x + (int) Math.rint((rectWith - stringWidth) / 2.0);
            SwingUtil.drawString(g2, dateString, x, y);
        }
    }

    public void setValueAxisLastFgColor(Color valueAxisLastFgColor) {
        this.valueAxisLastFgColor = valueAxisLastFgColor;
        if (isDrawValueAxisTip()) {
            fireChangeEvent();
        }
    }

    public void setValueAxisLastBgColor(Color valueAxisLastBgColor) {
        this.valueAxisLastBgColor = valueAxisLastBgColor;
        if (isDrawValueAxisTip()) {
            fireChangeEvent();
        }
    }

    public void setValueAxisLowBgColor(Color valueAxisLowBgColor) {
        this.valueAxisLowBgColor = valueAxisLowBgColor;
        if (isDrawValueAxisTip()) {
            fireChangeEvent();
        }
    }

    public void setValueAxisHighLowColor(Color valueAxisLowFgColor) {
        this.valueAxisLowFgColor = valueAxisLowFgColor;
        if (isDrawValueAxisTip()) {
            fireChangeEvent();
        }
    }

    public void setValueAxisHighFgColor(Color valueAxisHighFgColor) {
        this.valueAxisHighFgColor = valueAxisHighFgColor;
        if (isDrawValueAxisTip()) {
            fireChangeEvent();
        }
    }

//    public Font getValueAxisFont() {
//		return valueAxisFont;
//	}
//
//	public void setValueAxisFont(Font valueAxisFont) {
//		this.valueAxisFont = valueAxisFont;
//	}
	
    public void setValueAxisHighBgColor(Color valueAxisHighBgColor) {
        this.valueAxisHighBgColor = valueAxisHighBgColor;
        if (isDrawValueAxisTip()) {
            fireChangeEvent();
        }
    }

    private Color getValueAxisLastFgColor() {
        return this.valueAxisLastFgColor;
    }

    private Color getValueAxisLastBgColor() {
        return this.valueAxisLastBgColor;
    }

    public Color getValueAxisLowBgColor() {
        return valueAxisLowBgColor;
    }

    public Color getValueAxisLowFgColor() {
        return valueAxisLowFgColor;
    }

    public void setValueAxisLowFgColor(Color valueAxisLowFgColor) {
        this.valueAxisLowFgColor = valueAxisLowFgColor;
    }

    private Color getValueAxisHighFgColor() {
        return this.valueAxisHighFgColor;
    }

    private Color getValueAxisHighBgColor() {
        return this.valueAxisHighBgColor;
    }

    private boolean isCanShowInArea(Range dataRange, double value) {
        if (dataRange != null && dataRange.getUpperBound() >= value && dataRange.getLowerBound() <= value && value > 0) {
            return true;
        }
        return false;
    }

    public void setDrawValueAxisTip(boolean drawValueAxisTip) {
        this.drawValueAxisTip = drawValueAxisTip;
    }

    private boolean isDrawValueAxisTip() {
        return this.drawValueAxisTip;
    }

    private void drawValueAxisTips(Graphics2D g2, Rectangle2D dataArea, Shape originalClip, AxisState rangeAxisState,
            ValueAxis yAxis, double y, Color bgcolor, Color fgColor) {
    	
        float[] cursor = calculateAnchorPoint(y, dataArea, yAxis, this.getRangeAxisEdge());
        double angle = 0;
        TextAnchor tickTextAnchor = TextAnchor.CENTER_LEFT;
        if (rangeAxisState.getTicks().size() > 0) {
            ValueTick tick = (ValueTick) rangeAxisState.getTicks().get(0);
            angle = tick.getAngle();
            tickTextAnchor = tick.getRotationAnchor();
        }
        NumberFormat format = null;
        if (yAxis instanceof NumberAxis) {
            format = ((NumberAxis) yAxis).getNumberFormatOverride();
            if (format == null) {
                format = new DecimalFormat("#.##");
            }
        } else {
            format = new DecimalFormat("#.##");
        }
        
        Font tickFont = yAxis.getTickLabelFont();
        float ratio = 1.08f;
        Font newFont = new Font(tickFont.getFamily(), tickFont.getStyle(), (int) Math.rint(tickFont.getSize()
                * ratio));

        Font closePriceFont =  yAxis.getClosePriceFont();
        

        
        if(closePriceFont != null) {
        	newFont = closePriceFont;
        }
        
        g2.setFont(newFont);
        

        
        Shape bg = TextUtilities.calculateRotatedStringBounds(format.format(y) + " ", g2, cursor[0] + 3  , cursor[1],
                                                              TextAnchor.CENTER_LEFT, angle, tickTextAnchor);
        g2.setClip(originalClip);
        g2.setPaint(bgcolor);

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // g2.fill(bg);
        
        g2.setPaint(bgcolor);
        Rectangle rectangle = bg.getBounds();

        int y1 = (int) Math.rint(rectangle.y + rectangle.height / 2.0 + 1);
        int y2 = rectangle.y;
        int y3 = rectangle.y + rectangle.height ;
        int y4 = y2;
        int y5 = y3;

        
        y1 = (int )((y2 + y3) / 2.0 + 0.5);	
        y1 = (y2 + y3) / 2;// + 1;	
        
        int x1 = rectangle.x - 6;
        int x2 = rectangle.x + 1;
        int x3 = rectangle.x + 1;
        
        int x4 = rectangle.x + rectangle.width;
        
        int x5 = x4;
        
        // g2.fillPolygon(new int[] { rectangle.x - 6, rectangle.x + 1, rectangle.x + 1 },
        //               new int[] { (int) Math.rint(rectangle.y + rectangle.height / 2.0 + 1), rectangle.y,
        //                       rectangle.y + rectangle.height }, 3);

        g2.fillPolygon(new int[] { x1, x2 , x4, x5,x3, },
                new int[] { y1, y2, y4, y5, y3, }, 5);
        

        
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        
        g2.setPaint(fgColor);// paint);

        TextUtilities.drawRotatedString(format.format(y), g2, cursor[0] + 3, cursor[1], TextAnchor.CENTER_LEFT, angle,
                                        tickTextAnchor);
    }

    private float[] calculateAnchorPoint(double axisValue, Rectangle2D dataArea, ValueAxis axis, RectangleEdge axisEdge) {
        RectangleInsets insets = axis.getTickLabelInsets();
        double tickMarkLength = axis.getTickMarkOutsideLength();
        float[] result = new float[2];
        if (axisEdge == RectangleEdge.TOP) {
            double cursor = dataArea.getMinY() - super.getAxisOffset().calculateLeftOutset(dataArea.getHeight());
            result[0] = (float) axis.valueToJava2D(axisValue, dataArea, axisEdge);
            result[1] = (float) (cursor - insets.getBottom() - tickMarkLength);
        } else if (axisEdge == RectangleEdge.BOTTOM) {
            double cursor = dataArea.getMaxY() + super.getAxisOffset().calculateBottomOutset(dataArea.getHeight());
            result[0] = (float) axis.valueToJava2D(axisValue, dataArea, axisEdge);
            result[1] = (float) (cursor + insets.getTop() + tickMarkLength);
        } else if (axisEdge == RectangleEdge.LEFT) {
            double cursor = dataArea.getMinX() - super.getAxisOffset().calculateLeftOutset(dataArea.getWidth());
            result[0] = (float) (cursor - insets.getLeft() - tickMarkLength);
            result[1] = (float) axis.valueToJava2D(axisValue, dataArea, axisEdge);
        } else if (axisEdge == RectangleEdge.RIGHT) {
            double cursor = dataArea.getMaxX() + super.getAxisOffset().calculateRightOutset(dataArea.getWidth());
            result[0] = (float) (cursor + insets.getRight() + tickMarkLength);
            result[1] = (float) axis.valueToJava2D(axisValue, dataArea, axisEdge);
        }
        return result;
    }

    private boolean rangeCrosshairLabelVisible = false;

    private double yPostion;
    private boolean isGradientPaint;
    private Color fromColor;
    private Color toColor;

    public void setYPostion(double postion) {
        yPostion = postion;
    }

    public void setRangeCrosshairLabelVisible(boolean visible) {
        if (this.rangeCrosshairLabelVisible == visible) {
            return;
        }
        this.rangeCrosshairLabelVisible = visible;
        fireChangeEvent();
    }

    public boolean isRangeCrosshairLabelVisible() {
        return this.rangeCrosshairLabelVisible;
    }

    /**
     * Tests this plot for equality with another object.
     * 
     * @param obj
     *            the object (<code>null</code> permitted).
     * @return <code>true</code> or <code>false</code>.
     */
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (!(obj instanceof ETXYPlot)) {
            return false;
        }
        ETXYPlot that = (ETXYPlot) obj;
        if (this.rangeCrosshairLabelVisible != that.rangeCrosshairLabelVisible) {
            return false;
        }
        return super.equals(obj);
    }

    /**
     * Returns a clone of the plot.
     * 
     * @return A clone.
     * @throws CloneNotSupportedException
     *             this can occur if some component of the plot cannot be cloned.
     */
    public Object clone() throws CloneNotSupportedException {
        ETXYPlot clone = (ETXYPlot) super.clone();
        clone.rangeCrosshairLabelVisible = this.rangeCrosshairLabelVisible;
        return clone;
    }

    public boolean removeDomainMarker(Marker marker) {
        synchronized (this) {
            return super.removeDomainMarker(marker, Layer.BACKGROUND);
        }
    }

    public void removeDomainMarkers(List<Marker> markers) {
        synchronized (this) {
            boolean notify = this.isNotify();
            this.setNotify(false);
            for (int i = 0; i < markers.size(); i++) {
                this.removeDomainMarker(markers.get(i));
            }
            this.setNotify(notify);
        }
    }

    public void addDomainMarker(Marker marker) {
        synchronized (this) {
            super.addDomainMarker(marker);
        }
    }

    public void addDomainMarkers(List<Marker> markers) {
        synchronized (this) {
            boolean notify = this.isNotify();
            this.setNotify(false);
            for (int i = 0; i < markers.size(); i++) {
                this.addDomainMarker(markers.get(i));
            }
            this.setNotify(notify);
        }
    }

    public void setGradientPaintBackground(boolean isGradientPaint, Color fromColor, Color toColor) {
        this.isGradientPaint = isGradientPaint;
        this.fromColor = fromColor;
        this.toColor = toColor;
    }

    public void drawBackground(Graphics2D g2, Rectangle2D area) {
        super.drawBackground(g2, area);
        if (this.isGradientPaint) {
            GradientPaint grad = new GradientPaint(new Point(0, 0), fromColor, new Point(0, (int) area.getHeight()),
                    toColor);
            Paint old = g2.getPaint();
            g2.setPaint(grad);
            g2.fill(area);
            g2.setPaint(old);
        }
        drawBackgroundLogoImage(g2, area);
    }

    private ImageIcon ETNETLogoIcon = new ImageIcon();
    private double logoFixScaleRatio = 1.0;
    private double logoDynmicScaleRatio = 1.0;

	private DecimalFormat ratioFormat = new DecimalFormat("##.00");
	
    public void setLogoDynmicScaleRatio(double logoDynmicScaleRatio) {
    	if(logoDynmicScaleRatio > 2.0) {
    		logoDynmicScaleRatio = 2.0;
    	}

    	if(logoDynmicScaleRatio < 0.4) {
    		logoDynmicScaleRatio = 0.4;
    	}

		this.logoDynmicScaleRatio = logoDynmicScaleRatio;
	}

    public void drawBackgroundLogoImage(Graphics2D g2, Rectangle2D area) {
        if (backgroundLogoImage != null) {
            Composite originalComposite = g2.getComposite();
            double xScale = 1;
            double yScale = 1;
            if (origPlotWidth > 0) {
                xScale = area.getWidth() / origPlotWidth;
            }
            if (origPlotHeight > 0) {
                yScale = area.getHeight() / origPlotHeight;
            }
            int x = Math.max(origImageX, 0);
            int y = Math.max(origImageY, 0);
            xScale = yScale = Double.parseDouble(ratioFormat.format(Math.min(xScale, yScale)));
            
            if (xScale < 1.0 && logoFixScaleRatio != 1.0) {
                xScale = yScale = xScale * logoFixScaleRatio;
                if (xScale > 1.0) {
                    xScale = yScale = 1.0;
                }
            }
            
            if(AccessRightController.getInstance().isTVB_Mode()) {
            	
                if(logoDynmicScaleRatio != 0 && logoDynmicScaleRatio != 1) {
                	xScale =  yScale =  xScale * logoDynmicScaleRatio;
                }
                
            }
            
//            IQClient.printHttpReq("In drawBackgroundLogoImage(), ---xScale=" + xScale +"\t TVB_Mode=" + AccessRightController.getInstance().isTVB_Mode()
//            		+"\t logoDynmicScaleRatio=" + logoDynmicScaleRatio
//            		+"\t logoFixScaleRatio=" + logoFixScaleRatio);
            
            Rectangle2D bgArea = new Rectangle2D.Double();
            bgArea.setRect(area.getMinX() + x * xScale, area.getMinY() + y * yScale + yPostion, backgroundLogoImage
                    .getWidth(null)
                    * xScale, backgroundLogoImage.getHeight(null) * yScale);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, this.getBackgroundImageAlpha()));
            Rectangle2D dest = new Rectangle2D.Double(0.0, 0.0, backgroundLogoImage.getWidth(null), backgroundLogoImage
                    .getHeight(null));
            Align.align(dest, bgArea, getBackgroundImageAlignment());
            int resizeWidth = (int) dest.getWidth() + 1;
            int resizeHeight = (int) dest.getHeight() + 1;
            if (resizeWidth > 0 && resizeHeight > 0) {
                ETNETLogoIcon.setImage(backgroundLogoImage.getScaledInstance(resizeWidth, resizeHeight,
                                                                             Image.SCALE_SMOOTH));
                g2.drawImage(ETNETLogoIcon.getImage(), (int) dest.getX(), (int) dest.getY(), (int) dest.getWidth() + 1,
                             (int) dest.getHeight() + 1, null);
            }

            g2.setComposite(originalComposite);
        }
    }

    public void setLogoFixScaleRatio(double logoFixScaleRatio) {
        this.logoFixScaleRatio = logoFixScaleRatio;
        // IQClient.printHttpReq("In setLogoFixScaleRatio(), logoDynmicScaleRatio=" + logoDynmicScaleRatio);
    }

    private transient Image backgroundLogoImage;

    private int origPlotWidth = -1;
    private int origPlotHeight = -1;

    public void setOrigPreferedSize(int width, int height, boolean notify) {
        this.origPlotWidth = width;
        this.origPlotHeight = height;
        if (notify) {
            fireChangeEvent();
        }
    }

    private int origImageX = 0;
    private int origImageY = 0;
    private boolean xAxisTipWithWeekDay;

    public void setOrigPreferedImageLocation(int x, int y, boolean notify) {
        this.origImageX = x;
        this.origImageY = y;
        if (notify) {
            fireChangeEvent();
        }
    }

    public void setBackgroundLogoImage(Image backgroundLogoImage) {
        this.backgroundLogoImage = backgroundLogoImage;
        fireChangeEvent();
    }

    public Image getBackgroundLogoImage() {
        return backgroundLogoImage;
    }

    public void setXAxisTipWithWeekDay(boolean b) {
        xAxisTipWithWeekDay = b;
    }

    public boolean isXAxisTipWithWeekDay() {
        return xAxisTipWithWeekDay;
    }
}
