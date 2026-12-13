package org.jfree.chart.plot;

import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Stroke;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.jfree.chart.LegendItemCollection;
import org.jfree.chart.axis.AxisSpace;
import org.jfree.chart.axis.AxisState;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.event.PlotChangeEvent;
import org.jfree.chart.event.PlotChangeListener;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.data.Range;
import org.jfree.ui.RectangleEdge;
import org.jfree.ui.RectangleInsets;
import org.jfree.util.ObjectUtilities;

import com.etnet.client.StaticConst;
import com.etnet.ui.chart.LevelLineAnnotation;
import com.etnet.ui.chart.commchart.panel.ResizeInterface;
import com.etnet.ui.chart.commchart.panel.composite.components.ETNumberAxis;

/**
 * An extension of {@link XYPlot} that contains multiple subplots that share a common domain axis.
 */
public class ETCombinedDomainXYPlot extends XYPlot implements PlotChangeListener, ResizeInterface {

    /** For serialization. */
    private static final long serialVersionUID = -7765545541261907383L;

    /** Storage for the subplot references. */
    private List subplots;

    /** The gap between subplots. */
    private double gap = 5.0;

    /** draw the domain axis in middle of the chart */
    private boolean middledDomainAxis = true;

    /** Temporary storage for the subplot areas. */
    private transient Rectangle2D[] subplotAreas;

    private boolean showChartButton = true;

    private boolean isShowXAxisTip = false;

    private boolean isResizePlotOpIcon;
    private boolean isLargeFontOnRangeAxis = false;
    
    private boolean isFixedRange  = false;
    // TODO: the subplot areas needs to be moved out of the plot into the plot
    // state

    /**
     * Default constructor.
     */
    public ETCombinedDomainXYPlot() {
        this(new NumberAxis());
    }
    
    private boolean isOn(final int zoomStyle, int checkBit) {
    	return (zoomStyle & checkBit) == checkBit;
    }
    
    public void zoomRangAix(final int zoomStyle) {
    	XYPlot plot = ((XYPlot) subplots.get(0));
    	ValueAxis axis = plot.getRangeAxis();

    	final double zoomUnit = 0.05d;
    	final double zoomMax = 0.50d;
    	final double zoomMin = -0.40d;
    	final double zoomDefault = 0.05d;

    	if(zoomStyle == StaticConst.RANGE_AXIS_ZOOM_RECOVER) {
    		double margin = zoomDefault;
   			axis.setLowerMargin(margin);
   			axis.setUpperMargin(margin);
    	} else {
	    	if(isOn(zoomStyle , StaticConst.RANGE_AXIS_BOTTOM_ZOOM_OUT)) {
	    		double margin = axis.getLowerMargin() + zoomUnit;

	    		if(margin <  zoomMax) {
	    			axis.setLowerMargin(margin);

	    		}
	    	}
	    	if(isOn(zoomStyle , StaticConst.RANGE_AXIS_TOP_ZOOM_OUT)) {
	    		double margin =  axis.getUpperMargin() + zoomUnit;

	    		if(margin <  zoomMax) {
	    			axis.setUpperMargin(margin);

	    		}
	    	} 
	    	if(isOn(zoomStyle ,StaticConst.RANGE_AXIS_BOTTOM_ZOOM_IN)) {
	    		double margin = axis.getLowerMargin() - zoomUnit;
	    		if(margin > zoomMin ) {
	    			axis.setLowerMargin(margin);
	    		}
	    	} 
	    	if(isOn(zoomStyle , StaticConst.RANGE_AXIS_TOP_ZOOM_IN)) {
	    		double margin =  axis.getUpperMargin() - zoomUnit;
	    		if(margin > zoomMin) {
	    			axis.setUpperMargin(margin);
	    		}
	    	}
    	}
    }
    
    public void setLargeFontOnRangeAxis(boolean isLargeFontOnRangeAxis) {
    	this.isLargeFontOnRangeAxis = isLargeFontOnRangeAxis;
    	// setFixedRangeVlue();
    }
    
    public void setFixedRange(boolean isFixedRange) {
    	this.isFixedRange = isFixedRange;
    	if(!this.isFixedRange) {
	    	XYPlot plot = ((XYPlot) subplots.get(0));
	    	ValueAxis axis = plot.getRangeAxis();
	    	if(axis instanceof ETNumberAxis) {
	    		ETNumberAxis axis_etn =  (ETNumberAxis)axis;
	    		axis_etn.setfixedRange(this.isFixedRange, 0.00d, 0.00d);
	    		axis_etn.configure();
	    	}
    	}
    	// setFixedRangeVlue();
    }
    
    public void setFixedRangeVlue() {
    	XYPlot plot = ((XYPlot) subplots.get(0));
    	ValueAxis axis = plot.getRangeAxis();
    	List annoList2 = this.getAnnotations();
    	List annoList =  plot.getAnnotations();
    	
    	boolean isFixedRange  = false;
    	double max = Double.NaN; 
    	double min = Double.NaN;
    	

    	
    	for(Object obj : annoList) {
    		if(obj instanceof LevelLineAnnotation) {
    			isFixedRange = true;
    			LevelLineAnnotation anno = (LevelLineAnnotation)obj;
    			double price = anno.getY1();
    			//price = 30;
    			if(Double.isNaN(max)) {
    				max = price;
    			} else {
    				//max = Math.max(max, price);
    				if(price > max ) {
    					max = price;
    				}
    			}
    			
    			if(Double.isNaN(min)) {
    				min = price;
    			} else {
    				//min = Math.min(max, price);
    				if(price < min ) {
    					min = price;
    				}
    			}
    		}
    	}
    	
    	this.isFixedRange = isFixedRange;
    	if(axis instanceof ETNumberAxis) {
    		ETNumberAxis axis_etn =  (ETNumberAxis)axis;
    		if(this.isFixedRange) {
	    		if(!Double.isNaN(max) || !Double.isNaN(min)) {
	    			// return;
	    		}
	    		
	    		axis_etn.setfixedRange(this.isFixedRange, min, max);
	    		axis_etn.configure();
    		
//            public void configure() {
//                super.configure();
//                setRange(new Range(0, getUpperBound()), false, false);
//            }
    		} else {
	    		axis_etn.setfixedRange(this.isFixedRange, 0.00d, 0.00d);
	    		axis_etn.configure();
    		}
    	}
    	
    	//this.annotations.clear();
    	
    }
    
    public boolean isLargeFontOnRangeAxis() {
    	return this.isLargeFontOnRangeAxis;
    }    
    /**
     * Creates a new combined plot that shares a domain axis among multiple subplots.
     * 
     * @param domainAxis
     *            the shared axis.
     */
    public ETCombinedDomainXYPlot(ValueAxis domainAxis) {

        super(null, // no data in the parent plot
                domainAxis, null, // no range axis
                null // no rendereer
        );

        this.subplots = new java.util.ArrayList();

    }

    public ETCombinedDomainXYPlot(ValueAxis domainAxis, boolean showChartButton) {

        super(null, // no data in the parent plot
                domainAxis, null, // no range axis
                null // no rendereer
        );

        this.subplots = new java.util.ArrayList();
        this.showChartButton = showChartButton;

    }

    /**
     * Returns a string describing the type of plot.
     * 
     * @return The type of plot.
     */
    public String getPlotType() {
        return "Combined_Domain_XYPlot";
    }

    /**
     * Sets the orientation for the plot (also changes the orientation for all the subplots to match).
     * 
     * @param orientation
     *            the orientation (<code>null</code> not allowed).
     */
    public void setOrientation(PlotOrientation orientation) {

        super.setOrientation(orientation);
        Iterator iterator = this.subplots.iterator();
        while (iterator.hasNext()) {
            XYPlot plot = (XYPlot) iterator.next();
            plot.setOrientation(orientation);
        }

    }

    /**
     * Returns a range representing the extent of the data values in this plot (obtained from the subplots) that will be
     * rendered against the specified axis. NOTE: This method is intended for internal JFreeChart use, and is public
     * only so that code in the axis classes can call it. Since only the domain axis is shared between subplots, the
     * JFreeChart code will only call this method for the domain values (although this is not checked/enforced).
     * 
     * @param axis
     *            the axis.
     * @return The range (possibly <code>null</code>).
     */
    public Range getDataRange(ValueAxis axis) {
        Range result = null;
        if (this.subplots != null) {
            Iterator iterator = this.subplots.iterator();
            while (iterator.hasNext()) {
                XYPlot subplot = (XYPlot) iterator.next();
                result = Range.combine(result, subplot.getDataRange(axis));
            }
        }
        return result;
    }

    /**
     * Returns the gap between subplots, measured in Java2D units.
     * 
     * @return The gap (in Java2D units).
     */
    public double getGap() {
        return this.gap;
    }

    /**
     * Sets the amount of space between subplots and sends a {@link PlotChangeEvent} to all registered listeners.
     * 
     * @param gap
     *            the gap between subplots (in Java2D units).
     */
    public void setGap(double gap) {
        this.gap = gap;
        fireChangeEvent();
    }

    /**
     * Adds a subplot (with a default 'weight' of 1) and sends a {@link PlotChangeEvent} to all registered listeners.
     * <P>
     * The domain axis for the subplot will be set to <code>null</code>. You must ensure that the subplot has a non-null
     * range axis.
     * 
     * @param subplot
     *            the subplot (<code>null</code> not permitted).
     */
    public void add(XYPlot subplot) {
        // defer argument checking
        if (this.subplots.size() > 5) {
            return;
        }
        // if (this.subplots.size() > 0) {// to make true the plot layout
        // add(subplot, 1);
        // ((XYPlot) this.subplots.get(0)).setWeight(8 + 1 - this.subplots.size());
        // return;
        // }
        add(subplot, 1, true);
    }

    public void addPlot(XYPlot subplot) {
        add(subplot, 1, false);
    }

    public void configPlotWeight() {
        if (this.subplots.size() <= 4) {
            ((XYPlot) this.subplots.get(0)).setWeight(3);
            return;
        } else {
            ((XYPlot) this.subplots.get(0)).setWeight(4);
        }
    }

    /**
     * Adds a subplot with the specified weight and sends a {@link PlotChangeEvent} to all registered listeners. The
     * weight determines how much space is allocated to the subplot relative to all the other subplots.
     * <P>
     * The domain axis for the subplot will be set to <code>null</code>. You must ensure that the subplot has a non-null
     * range axis.
     * 
     * @param subplot
     *            the subplot (<code>null</code> not permitted).
     * @param weight
     *            the weight (must be >= 1).
     */
    private void add(XYPlot subplot, int weight, boolean isAutoJust) {

        if (subplot == null) {
            throw new IllegalArgumentException("Null 'subplot' argument.");
        }
        if (weight <= 0) {
            throw new IllegalArgumentException("Require weight >= 1.");
        }

        // store the plot and its weight
        subplot.setParent(this);
        subplot.setWeight(weight);
        subplot.setInsets(new RectangleInsets(0.0, 0.0, 0.0, 0.0), false);
        subplot.setDomainAxis(null);
        subplot.addChangeListener(this);
        this.subplots.add(subplot);

        ValueAxis axis = getDomainAxis();
        if (axis != null) {
            axis.configure();
        }
        if (isAutoJust) {
            configPlotWeight();
        }
        fireChangeEvent();
    }

    /**
     * Removes a subplot from the combined chart and sends a {@link PlotChangeEvent} to all registered listeners.
     * 
     * @param subplot
     *            the subplot (<code>null</code> not permitted).
     */
    public void remove(XYPlot subplot) {
        if (subplot == null) {
            throw new IllegalArgumentException(" Null 'subplot' argument.");
        }
        int position = -1;
        int size = this.subplots.size();
        int i = 0;
        while (position == -1 && i < size) {
            if (this.subplots.get(i) == subplot) {
                position = i;
            }
            i++;
        }
        if (position != -1) {
            this.subplots.remove(position);
            subplot.setParent(null);
            subplot.removeChangeListener(this);
            ((XYPlot) this.subplots.get(0)).setWeight(8 + 1 - this.subplots.size()); // make true the plot layout
            ValueAxis domain = getDomainAxis();
            if (domain != null) {
                domain.configure();
            }
            configPlotWeight();
            fireChangeEvent();
        }
    }

    /**
     * Returns the list of subplots. The returned list may be empty, but is never <code>null</code>.
     * 
     * @return An unmodifiable list of subplots.
     */
    public List getSubplots() {
        if (this.subplots != null) {
            return Collections.unmodifiableList(this.subplots);
        } else {
            return Collections.EMPTY_LIST;
        }
    }

    /**
     * Calculates the axis space required.
     * 
     * @param g2
     *            the graphics device.
     * @param plotArea
     *            the plot area.
     * @return The space.
     */
    protected AxisSpace calculateAxisSpace(Graphics2D g2, Rectangle2D plotArea) {

        AxisSpace space = new AxisSpace();
        PlotOrientation orientation = getOrientation();

        // work out the space required by the domain axis...
        AxisSpace fixed = getFixedDomainAxisSpace();
        if (fixed != null) {
            if (orientation == PlotOrientation.HORIZONTAL) {
                space.setLeft(fixed.getLeft());
                space.setRight(fixed.getRight());
            } else if (orientation == PlotOrientation.VERTICAL) {
                space.setTop(fixed.getTop());
                space.setBottom(fixed.getBottom());
            }
        } else {
            ValueAxis xAxis = getDomainAxis();
            RectangleEdge xEdge = Plot.resolveDomainAxisLocation(getDomainAxisLocation(), orientation);
            if (xAxis != null) {
                space = xAxis.reserveSpace(g2, this, plotArea, xEdge, space);
            }
        }

        Rectangle2D adjustedPlotArea = space.shrink(plotArea, null);

        // work out the maximum height or width of the non-shared axes...
        int n = this.subplots.size();
        int totalWeight = 0;
        for (int i = 0; i < n; i++) {
            XYPlot sub = (XYPlot) this.subplots.get(i);
            totalWeight += sub.getWeight();
        }
        this.subplotAreas = new Rectangle2D[n];
        double x = adjustedPlotArea.getX();
        double y = adjustedPlotArea.getY();
        double usableSize = 0.0;
        if (orientation == PlotOrientation.HORIZONTAL) {
            usableSize = adjustedPlotArea.getWidth() - this.gap * (n - 1);
        } else if (orientation == PlotOrientation.VERTICAL) {
            usableSize = adjustedPlotArea.getHeight() - this.gap * (n - 1);
        }

        for (int i = 0; i < n; i++) {
            XYPlot plot = (XYPlot) this.subplots.get(i);

            // calculate sub-plot area
            if (orientation == PlotOrientation.HORIZONTAL) {
                double w = usableSize * plot.getWeight() / totalWeight;
                this.subplotAreas[i] = new Rectangle2D.Double(x, y, w, adjustedPlotArea.getHeight());
                x = x + w + this.gap;
            } else if (orientation == PlotOrientation.VERTICAL) {
                double h = usableSize * plot.getWeight() / totalWeight;
                this.subplotAreas[i] = new Rectangle2D.Double(x, y, adjustedPlotArea.getWidth(), h);
                y = y + h + this.gap;
            }

            AxisSpace subSpace = plot.calculateRangeAxisSpace(g2, this.subplotAreas[i], null);
            space.ensureAtLeast(subSpace);

        }
        fixed = getFixedRangeAxisSpace();
        if (fixed != null) {
            space.ensureAtLeast(fixed);
        }

        return space;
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

        // set up info collection...
        if (info != null) {
            info.setPlotArea(area);
        }
        ValueAxis axis = getDomainAxis();
        boolean origDomaminVisble = axis.isVisible();
        if (middledDomainAxis) {
            axis.removeChangeListener(this);
            axis.setVisible(false);
        }
        // adjust the drawing area for plot insets (if any)...
        RectangleInsets insets = getInsets();
        insets.trim(area);

        setFixedRangeAxisSpaceForSubplots(null);
        AxisSpace space = calculateAxisSpace(g2, area);  // pt2...
        Rectangle2D dataArea = space.shrink(area, null);

        // set the width and height of non-shared axis of all sub-plots
        setFixedRangeAxisSpaceForSubplots(space);

        // draw the shared axis
        RectangleEdge edge = getDomainAxisEdge();
        double cursor = RectangleEdge.coordinate(dataArea, edge);
        AxisState axisState = axis.draw(g2, cursor, area, dataArea, edge, info);
        if (parentState == null) {
            parentState = new PlotState();
        }
        parentState.getSharedAxisStates().put(axis, axisState);

        XYPlot firstPlot = ((XYPlot) this.subplots.get(0));
        if (middledDomainAxis) {
            axis.setVisible(true);
            firstPlot.setDomainAxis(0, axis, false);
        }
        // draw all the subplots
        for (int i = 0; i < this.subplots.size(); i++) {
            XYPlot plot = (XYPlot) this.subplots.get(i);
            PlotRenderingInfo subplotInfo = null;
            if (info != null) {
                subplotInfo = new PlotRenderingInfo(info.getOwner());
                info.addSubplotInfo(subplotInfo);
            }
            int rangeAxisCount = plot.getRangeAxisCount();
            for (int j = 0; j < rangeAxisCount; j++) {
                ValueAxis eachRangeAxis = plot.getRangeAxis(j);
                if (eachRangeAxis != null) {

                    eachRangeAxis.configure();
                }
            }
            ValueAxis rangeAxis = plot.getRangeAxis();
            if (rangeAxis != null) {
                plot.removeChangeListener(this);
                plot.getRangeAxis().configure();
                plot.addChangeListener(this);
            }
            if (showChartButton && i > 0 && plot instanceof ETXYPlot) {// i > 0 mean is main plot don't this funciton
                if (plot instanceof ETXYPlot) {
                    ((ETXYPlot) plot).setCMRDButtonVisible(true, this.isResizePlotOpIcon, ratio);
                }
            }
            plot.draw(g2, this.subplotAreas[i], anchor, parentState, subplotInfo);  //pt1
            if (i == 0) {
                if (middledDomainAxis) {
                    firstPlot.setDomainAxis(0, null, false);
                    axis.setVisible(origDomaminVisble);
                    axis.addChangeListener(this);
                }
                if (isShowXAixTip()) {
                    if (middledDomainAxis) {
                        if (firstPlot instanceof ETXYPlot) {
                            ((ETXYPlot) firstPlot).setXAxisTipsVisible(true);
                        }
                    } else {
                        Object lastPlot = this.subplots.get(this.subplots.size() - 1);
                        if (lastPlot instanceof ETXYPlot) {
                            ((ETXYPlot) lastPlot).setXAxisTipsVisible(true);
                        }
                    }
                }
            } else {
                if (firstPlot.isDomainCrosshairVisible() && isShareDomainCrosshair()) {
                    double x = firstPlot.getDomainCrosshairValue();
                    Paint paint = firstPlot.getDomainCrosshairPaint();
                    Stroke stroke = firstPlot.getDomainCrosshairStroke();
                    Rectangle2D crossArea = firstPlot.calculateAxisSpace(g2, this.subplotAreas[i])
                            .shrink(this.subplotAreas[i], null);

                    // paint = Color.RED;
                    RectangleInsets axisOffset = firstPlot.getAxisOffset();
                    // System.err.println("---axisOffset=" + axisOffset);
                    // System.err.println("---firstPlot.getDomainCrosshairPaint=" + paint);
                    axisOffset.trim(crossArea);
                    
                    drawDomainCrosshair(g2, crossArea, firstPlot.getOrientation(), x, axis, stroke, paint);
                }
            }
        }
        if (info != null) {
            info.setDataArea(dataArea);
        }
    }

    private boolean isShowXAixTip() {
        return isShowXAxisTip;
    }

    public void setShowXAxisTip(boolean isShowXAxisTip) {
        this.isShowXAxisTip = isShowXAxisTip;
    }

    private Rectangle2D getPlotDataArea(Graphics2D g2, XYPlot plot, Rectangle2D plotArea) {
        AxisSpace plotAxisSpace = plot.calculateAxisSpace(g2, plotArea);
        return plotAxisSpace.shrink(plotArea, null);
    }

    public void setResizePlotOpIcon(boolean isResizePlotOpIcon) {
        this.isResizePlotOpIcon = isResizePlotOpIcon;
    }

    public XYPlot getMainPlot() {
        return (XYPlot) this.subplots.get(0);
    }

    private boolean shareDomainCrosshair = false;

    public void setShareDomainCrosshair(boolean isShare) {
        this.shareDomainCrosshair = isShare;
        fireChangeEvent();
    }

    public boolean isShareDomainCrosshair() {
        return shareDomainCrosshair;
    }

    private int minPlotHeight = 30;

    public int getMinPlotHeight() {
        return minPlotHeight;
    }

    public void setMinPlotHeight(int minPlotHeight) {
        this.minPlotHeight = minPlotHeight;
    }

    public void setDomainCrosshairVisible(boolean visible) {
        Iterator<XYPlot> subPlots = this.subplots.iterator();
        while (subPlots.hasNext()) {
            XYPlot subPlot = subPlots.next();
            subPlot.removeChangeListener(this);
            subPlot.setDomainCrosshairVisible(visible);
            subPlot.addChangeListener(this);
        }
        super.setDomainCrosshairVisible(visible);
    }

    public boolean isMiddledDomainAxis() {
        return middledDomainAxis;
    }

    public void setMiddledDomainAxis(boolean middledDomainAxis) {
        if (this.middledDomainAxis != middledDomainAxis) {
            this.middledDomainAxis = middledDomainAxis;
            fireChangeEvent();
        }
    }

    public void setDomainGridlinesVisible(boolean visible) {
        boolean notify = this.isNotify();
        this.setNotify(false);
        super.setDomainGridlinesVisible(visible);
        Iterator<XYPlot> subPlots = this.subplots.iterator();
        while (subPlots.hasNext()) {
            XYPlot subPlot = subPlots.next();
            subPlot.setDomainGridlinesVisible(visible);
        }
        this.setNotify(notify);
    }

    public void setRangeGridlinesVisible(boolean visible) {
        boolean notify = this.isNotify();
        this.setNotify(false);
        super.setRangeGridlinesVisible(visible);
        Iterator<XYPlot> subPlots = this.subplots.iterator();
        while (subPlots.hasNext()) {
            XYPlot subPlot = subPlots.next();
            subPlot.setRangeGridlinesVisible(visible);
        }
        this.setNotify(notify);
    }

    public void moveUpPlot(XYPlot plot) {
        int oldIndex = this.subplots.indexOf(plot);
        if (oldIndex < 2) {
            return;
        }
        int newIndex = oldIndex - 1;
        XYPlot swapPlot = (XYPlot) this.subplots.get(newIndex);
        this.subplots.set(newIndex, plot);
        this.subplots.set(oldIndex, swapPlot);
        fireChangeEvent();
    }

    public void moveDownPlot(XYPlot plot) {
        int oldIndex = this.subplots.indexOf(plot);
        if (oldIndex > this.subplots.size() - 2) {
            return;
        }
        int newIndex = oldIndex + 1;
        XYPlot swapPlot = (XYPlot) this.subplots.get(newIndex);
        this.subplots.set(newIndex, plot);
        this.subplots.set(oldIndex, swapPlot);
        fireChangeEvent();
    }

    public void replacePlot(List<XYPlot> plotList, int indexStart, int indexEnd) {
        if (plotList == null) {
            throw new IllegalArgumentException(" Null 'plotList' argument.");
        }
        if (indexStart < 0) {
            throw new IllegalArgumentException(" Negative index value");
        }
        boolean notify = this.isNotify();
        this.setNotify(false);
        int j = 0;
        for (int i = indexStart; i <= indexEnd; i++) {
            if (j < plotList.size()) {
                if (i < this.subplots.size()) {
                    replacePlot(plotList.get(j), i);
                } else {
                    add(plotList.get(j));
                }
                j++;
            } else if (i < this.subplots.size()) {
                remove((XYPlot) this.subplots.get(i));
                i--;
                indexEnd--;
            }
        }
        if (notify) {
            this.setNotify(notify);
        }
    }

    private void replacePlot(XYPlot plot, int index) {
        if (index < 0 || index >= this.subplots.size()) {
            throw new IllegalArgumentException(" subplots no index " + index);
        }
        XYPlot oldPlot = (XYPlot) this.subplots.get(index);
        oldPlot.setParent(null);
        oldPlot.removeChangeListener(this);

        plot.setParent(this);
        plot.setWeight(oldPlot.getWeight());
        plot.setInsets(new RectangleInsets(0.0, 0.0, 0.0, 0.0), false);
        plot.setDomainAxis(null);
        plot.addChangeListener(this);
        this.subplots.set(index, plot);

        ValueAxis axis = getDomainAxis();
        if (axis != null) {
            axis.configure();
        }
    }

    /**
     * Returns a collection of legend items for the plot.
     * 
     * @return The legend items.
     */
    public LegendItemCollection getLegendItems() {
        LegendItemCollection result = getFixedLegendItems();
        if (result == null) {
            result = new LegendItemCollection();
            if (this.subplots != null) {
                Iterator iterator = this.subplots.iterator();
                while (iterator.hasNext()) {
                    XYPlot plot = (XYPlot) iterator.next();
                    LegendItemCollection more = plot.getLegendItems();
                    result.addAll(more);
                }
            }
        }
        return result;
    }

    /**
     * Multiplies the range on the range axis/axes by the specified factor.
     * 
     * @param factor
     *            the zoom factor.
     * @param info
     *            the plot rendering info (<code>null</code> not permitted).
     * @param source
     *            the source point (<code>null</code> not permitted).
     */
    public void zoomRangeAxes(double factor, PlotRenderingInfo info, Point2D source) {
        zoomRangeAxes(factor, info, source, false);
    }

    /**
     * Multiplies the range on the range axis/axes by the specified factor.
     * 
     * @param factor
     *            the zoom factor.
     * @param state
     *            the plot state.
     * @param source
     *            the source point (in Java2D coordinates).
     * @param useAnchor
     *            use source point as zoom anchor?
     */
    public void zoomRangeAxes(double factor, PlotRenderingInfo state, Point2D source, boolean useAnchor) {
        // delegate 'state' and 'source' argument checks...
        XYPlot subplot = findSubplot(state, source);
        if (subplot != null) {
            subplot.zoomRangeAxes(factor, state, source, useAnchor);
        } else {
            // if the source point doesn't fall within a subplot, we do the
            // zoom on all subplots...
            Iterator iterator = getSubplots().iterator();
            while (iterator.hasNext()) {
                subplot = (XYPlot) iterator.next();
                subplot.zoomRangeAxes(factor, state, source, useAnchor);
            }
        }
    }

    /**
     * Zooms in on the range axes.
     * 
     * @param lowerPercent
     *            the lower bound.
     * @param upperPercent
     *            the upper bound.
     * @param info
     *            the plot rendering info (<code>null</code> not permitted).
     * @param source
     *            the source point (<code>null</code> not permitted).
     */
    public void zoomRangeAxes(double lowerPercent, double upperPercent, PlotRenderingInfo info, Point2D source) {
        // delegate 'info' and 'source' argument checks...
        XYPlot subplot = findSubplot(info, source);
        if (subplot != null) {
            subplot.zoomRangeAxes(lowerPercent, upperPercent, info, source);
        } else {
            // if the source point doesn't fall within a subplot, we do the
            // zoom on all subplots...
            Iterator iterator = getSubplots().iterator();
            while (iterator.hasNext()) {
                subplot = (XYPlot) iterator.next();
                subplot.zoomRangeAxes(lowerPercent, upperPercent, info, source);
            }
        }
    }

    /**
     * Returns the subplot (if any) that contains the (x, y) point (specified in Java2D space).
     * 
     * @param info
     *            the chart rendering info (<code>null</code> not permitted).
     * @param source
     *            the source point (<code>null</code> not permitted).
     * @return A subplot (possibly <code>null</code>).
     */
    public XYPlot findSubplot(PlotRenderingInfo info, Point2D source) {
        if (info == null) {
            throw new IllegalArgumentException("Null 'info' argument.");
        }
        if (source == null) {
            throw new IllegalArgumentException("Null 'source' argument.");
        }
        XYPlot result = null;
        int subplotIndex = info.getSubplotIndex(source);
        if (subplotIndex >= 0) {
            result = (XYPlot) this.subplots.get(subplotIndex);
        }
        return result;
    }

    /**
     * Sets the item renderer FOR ALL SUBPLOTS. Registered listeners are notified that the plot has been modified.
     * <P>
     * Note: usually you will want to set the renderer independently for each subplot, which is NOT what this method
     * does.
     * 
     * @param renderer
     *            the new renderer.
     */
    public void setRenderer(XYItemRenderer renderer) {

        super.setRenderer(renderer); // not strictly necessary, since the
        // renderer set for the
        // parent plot is not used

        Iterator iterator = this.subplots.iterator();
        while (iterator.hasNext()) {
            XYPlot plot = (XYPlot) iterator.next();
            plot.setRenderer(renderer);
        }

    }

    /**
     * Sets the fixed range axis space and sends a {@link PlotChangeEvent} to all registered listeners.
     * 
     * @param space
     *            the space (<code>null</code> permitted).
     */
    public void setFixedRangeAxisSpace(AxisSpace space) {
        super.setFixedRangeAxisSpace(space);
        setFixedRangeAxisSpaceForSubplots(space);
        fireChangeEvent();
    }

    /**
     * Sets the size (width or height, depending on the orientation of the plot) for the domain axis of each subplot.
     * 
     * @param space
     *            the space.
     */
    protected void setFixedRangeAxisSpaceForSubplots(AxisSpace space) {
        Iterator iterator = this.subplots.iterator();
        while (iterator.hasNext()) {
            XYPlot plot = (XYPlot) iterator.next();
            plot.setFixedRangeAxisSpace(space, false);
        }
    }

    /**
     * Handles a 'click' on the plot by updating the anchor values.
     * 
     * @param x
     *            x-coordinate, where the click occured.
     * @param y
     *            y-coordinate, where the click occured.
     * @param info
     *            object containing information about the plot dimensions.
     */
    public void handleClick(int x, int y, PlotRenderingInfo info) {
        Rectangle2D dataArea = info.getDataArea();
        if (dataArea.contains(x, y)) {
            for (int i = 0; i < this.subplots.size(); i++) {
                XYPlot subplot = (XYPlot) this.subplots.get(i);
                PlotRenderingInfo subplotInfo = info.getSubplotInfo(i);
                subplot.handleClick(x, y, subplotInfo);
            }
        }
    }

    /**
     * Receives a {@link PlotChangeEvent} and responds by notifying all listeners.
     * 
     * @param event
     *            the event.
     */
    public void plotChanged(PlotChangeEvent event) {
        notifyListeners(event);
    }

    /**
     * Tests this plot for equality with another object.
     * 
     * @param obj
     *            the other object.
     * @return <code>true</code> or <code>false</code>.
     */
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (!(obj instanceof ETCombinedDomainXYPlot)) {
            return false;
        }
        ETCombinedDomainXYPlot that = (ETCombinedDomainXYPlot) obj;
        if (this.gap != that.gap) {
            return false;
        }
        if (!ObjectUtilities.equal(this.subplots, that.subplots)) {
            return false;
        }
        return super.equals(obj);
    }

    /**
     * Returns a clone of the annotation.
     * 
     * @return A clone.
     * @throws CloneNotSupportedException
     *             this class will not throw this exception, but subclasses (if any) might.
     */
    public Object clone() throws CloneNotSupportedException {

        ETCombinedDomainXYPlot result = (ETCombinedDomainXYPlot) super.clone();
        result.subplots = (List) ObjectUtilities.deepClone(this.subplots);
        for (Iterator it = result.subplots.iterator(); it.hasNext();) {
            Plot child = (Plot) it.next();
            child.setParent(result);
        }

        // after setting up all the subplots, the shared domain axis may need
        // reconfiguring
        ValueAxis domainAxis = result.getDomainAxis();
        if (domainAxis != null) {
            domainAxis.configure();
        }

        return result;

    }

    public void clearAnnotations() {
        setNotify(false);
        for (int i = 0; i < subplots.size(); i++) {
            ((XYPlot) subplots.get(i)).clearAnnotations();
        }
        setNotify(true);
    }

    private boolean isDrag;

    private double ratio = 1.0;

    public void setDrag(boolean isDrag) {
        this.isDrag = isDrag;
    }

    public boolean isDrag() {
        return isDrag;
    }

    public void setRatio(double ratio, double ratio2, double ratio3) {
        this.ratio = ratio;
    }
}
