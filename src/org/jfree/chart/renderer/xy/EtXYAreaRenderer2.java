package org.jfree.chart.renderer.xy;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Polygon;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.Area;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import org.jfree.chart.LegendItem;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.entity.EntityCollection;
import org.jfree.chart.event.RendererChangeEvent;
import org.jfree.chart.labels.XYSeriesLabelGenerator;
import org.jfree.chart.labels.XYToolTipGenerator;
import org.jfree.chart.plot.CrosshairState;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.AbstractXYItemRenderer;
import org.jfree.chart.renderer.xy.XYAreaRenderer;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.chart.renderer.xy.XYItemRendererState;
import org.jfree.chart.urls.XYURLGenerator;
import org.jfree.data.xy.XYDataset;
import org.jfree.io.SerialUtilities;
import org.jfree.util.PublicCloneable;
import org.jfree.util.ShapeUtilities;

public class EtXYAreaRenderer2 extends AbstractXYItemRenderer implements XYItemRenderer, PublicCloneable {

	/** For serialization. */
	private static final long serialVersionUID = -4481971353973876747L;

	/**
	 * A state object used by this renderer.
	 */
	static class EtXYAreaRendererState extends XYItemRendererState {

		private double[] wallOrig;
		/** Working storage for the area under one series. */
		public Polygon area;

		public GeneralPath wall;

		/** Working line that can be recycled. */
		public Line2D line;

		public double[] preP2d;
		Composite cc;

		/**
		 * Creates a new state.
		 *
		 * @param info
		 *            the plot rendering info.
		 */
		public EtXYAreaRendererState(PlotRenderingInfo info) {
			super(info);
			wallOrig = new double[] { -1, -1 };
			this.area = new Polygon();
			this.wall = new GeneralPath();
			this.line = new Line2D.Double();
			cc = AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
	                0.8f);
		}

	}

	/** Useful constant for specifying the type of rendering (shapes only). */
	public static final int SHAPES = 1;

	/** Useful constant for specifying the type of rendering (lines only). */
	public static final int LINES = 2;

	/**
	 * Useful constant for specifying the type of rendering (shapes and lines).
	 */
	public static final int SHAPES_AND_LINES = 3;

	/** Useful constant for specifying the type of rendering (area only). */
	public static final int AREA = 4;

	/**
	 * Useful constant for specifying the type of rendering (area and shapes).
	 */
	public static final int AREA_AND_SHAPES = 5;

	/** A flag indicating whether or not shapes are drawn at each XY point. */
	private boolean plotShapes;

	/** A flag indicating whether or not lines are drawn between XY points. */
	private boolean plotLines;

	/** A flag indicating whether or not Area are drawn at each XY point. */
	private boolean plotArea;

	/** A flag that controls whether or not the outline is shown. */
	private boolean showOutline;

	/**
	 * The shape used to represent an area in each legend item (this should
	 * never be <code>null</code>).
	 */
	private transient Shape legendArea;

	/**
	 * Constructs a new renderer.
	 */
	public EtXYAreaRenderer2() {
		this(AREA);
	}

	/**
	 * Constructs a new renderer.
	 *
	 * @param type
	 *            the type of the renderer.
	 */
	public EtXYAreaRenderer2(int type) {
		this(type, null, null);
	}

	/**
	 * Constructs a new renderer. To specify the type of renderer, use one of
	 * the constants: <code>SHAPES</code>, <code>LINES</code>,
	 * <code>SHAPES_AND_LINES</code>, <code>AREA</code> or
	 * <code>AREA_AND_SHAPES</code>.
	 *
	 * @param type
	 *            the type of renderer.
	 * @param toolTipGenerator
	 *            the tool tip generator to use (<code>null</code> permitted).
	 * @param urlGenerator
	 *            the URL generator (<code>null</code> permitted).
	 */
	public EtXYAreaRenderer2(int type, XYToolTipGenerator toolTipGenerator, XYURLGenerator urlGenerator) {

		super();
		setBaseToolTipGenerator(toolTipGenerator);
		setURLGenerator(urlGenerator);

		if ((type & SHAPES) > 0) {
			this.plotShapes = true;
		}
		if ((type & LINES) > 0) {
			this.plotLines = true;
		}
		if ((type & AREA) > 0) {
			this.plotArea = true;
		}
		this.showOutline = false;
		GeneralPath area = new GeneralPath();
		area.moveTo(0.0f, -4.0f);
		area.lineTo(3.0f, -2.0f);
		area.lineTo(4.0f, 4.0f);
		area.lineTo(-4.0f, 4.0f);
		area.lineTo(-3.0f, -2.0f);
		area.closePath();
		this.legendArea = area;

	}

	/**
	 * Returns true if shapes are being plotted by the renderer.
	 *
	 * @return <code>true</code> if shapes are being plotted by the renderer.
	 */
	public boolean getPlotShapes() {
		return this.plotShapes;
	}

	/**
	 * Returns true if lines are being plotted by the renderer.
	 *
	 * @return <code>true</code> if lines are being plotted by the renderer.
	 */
	public boolean getPlotLines() {
		return this.plotLines;
	}

	/**
	 * Returns true if Area is being plotted by the renderer.
	 *
	 * @return <code>true</code> if Area is being plotted by the renderer.
	 */
	public boolean getPlotArea() {
		return this.plotArea;
	}

	/**
	 * Returns a flag that controls whether or not outlines of the areas are
	 * drawn.
	 *
	 * @return The flag.
	 *
	 * @see #setOutline(boolean)
	 */
	public boolean isOutline() {
		return this.showOutline;
	}

	/**
	 * Sets a flag that controls whether or not outlines of the areas are drawn
	 * and sends a {@link RendererChangeEvent} to all registered listeners.
	 *
	 * @param show
	 *            the flag.
	 *
	 * @see #isOutline()
	 */
	public void setOutline(boolean show) {
		this.showOutline = show;
		fireChangeEvent();
	}

	/**
	 * Returns the shape used to represent an area in the legend.
	 *
	 * @return The legend area (never <code>null</code>).
	 */
	public Shape getLegendArea() {
		return this.legendArea;
	}

	/**
	 * Sets the shape used as an area in each legend item and sends a
	 * {@link RendererChangeEvent} to all registered listeners.
	 *
	 * @param area
	 *            the area (<code>null</code> not permitted).
	 */
	public void setLegendArea(Shape area) {
		if (area == null) {
			throw new IllegalArgumentException("Null 'area' argument.");
		}
		this.legendArea = area;
		fireChangeEvent();
	}

	/**
	 * Initialises the renderer and returns a state object that should be passed
	 * to all subsequent calls to the drawItem() method.
	 *
	 * @param g2
	 *            the graphics device.
	 * @param dataArea
	 *            the area inside the axes.
	 * @param plot
	 *            the plot.
	 * @param data
	 *            the data.
	 * @param info
	 *            an optional info collection object to return data back to the
	 *            caller.
	 *
	 * @return A state object for use by the renderer.
	 */
	public XYItemRendererState initialise(Graphics2D g2, Rectangle2D dataArea, XYPlot plot, XYDataset data,
			PlotRenderingInfo info) {
		EtXYAreaRendererState state = new EtXYAreaRendererState(info);

		// in the rendering process, there is special handling for item
		// zero, so we can't support processing of visible data items only
		state.setProcessVisibleItemsOnly(false);
		if (wallOrig[0] < 0 || wallOrig[1] < 0) {
			state.wallOrig[0] = state.wallOrig[1] = -1;
		} else {
			if (wallOrig[0] < 1) {
				state.wallOrig[0] = dataArea.getMinX() + wallOrig[0] * (dataArea.getWidth());
			} else {
				state.wallOrig[0] = wallOrig[0];
			}
			if (wallOrig[1] < 1) {
				state.wallOrig[1] = dataArea.getMinY() + wallOrig[1] * (dataArea.getHeight());
			} else {
				state.wallOrig[1] = wallOrig[1];
			}
		}
		return state;
	}

	/**
	 * Returns a default legend item for the specified series. Subclasses should
	 * override this method to generate customised items.
	 *
	 * @param datasetIndex
	 *            the dataset index (zero-based).
	 * @param series
	 *            the series index (zero-based).
	 *
	 * @return A legend item for the series.
	 */
	public LegendItem getLegendItem(int datasetIndex, int series) {
		LegendItem result = null;
		XYPlot xyplot = getPlot();
		if (xyplot != null) {
			XYDataset dataset = xyplot.getDataset(datasetIndex);
			if (dataset != null) {
				XYSeriesLabelGenerator lg = getLegendItemLabelGenerator();
				String label = lg.generateLabel(dataset, series);
				String description = label;
				String toolTipText = null;
				if (getLegendItemToolTipGenerator() != null) {
					toolTipText = getLegendItemToolTipGenerator().generateLabel(dataset, series);
				}
				String urlText = null;
				if (getLegendItemURLGenerator() != null) {
					urlText = getLegendItemURLGenerator().generateLabel(dataset, series);
				}
				Paint paint = lookupSeriesPaint(series);
				result = new LegendItem(label, description, toolTipText, urlText, this.legendArea, paint);
				result.setLabelFont(lookupLegendTextFont(series));
				Paint labelPaint = lookupLegendTextPaint(series);
				if (labelPaint != null) {
					result.setLabelPaint(labelPaint);
				}
				result.setDataset(dataset);
				result.setDatasetIndex(datasetIndex);
				result.setSeriesKey(dataset.getSeriesKey(series));
				result.setSeriesIndex(series);
			}
		}
		return result;
	}

	/**
	 * Draws the visual representation of a single data item.
	 *
	 * @param g2
	 *            the graphics device.
	 * @param state
	 *            the renderer state.
	 * @param dataArea
	 *            the area within which the data is being drawn.
	 * @param info
	 *            collects information about the drawing.
	 * @param plot
	 *            the plot (can be used to obtain standard color information
	 *            etc).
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
	 *            crosshair information for the plot (<code>null</code>
	 *            permitted).
	 * @param pass
	 *            the pass index.
	 */
	public void drawItem(Graphics2D g2, XYItemRendererState state, Rectangle2D dataArea, PlotRenderingInfo info,
			XYPlot plot, ValueAxis domainAxis, ValueAxis rangeAxis, XYDataset dataset, int series, int item,
			CrosshairState crosshairState, int pass) {

		if (!getItemVisible(series, item)) {
			return;
		}
		EtXYAreaRendererState areaState = (EtXYAreaRendererState) state;
		if (isWallPass(pass) && areaState.wallOrig[0] < 0) {
			return;
		}

		// get the data point...
		double x1 = dataset.getXValue(series, item);
		double y1 = dataset.getYValue(series, item);
		if (Double.isNaN(y1)) {
			y1 = 0.0;
		}
		if (renderRange != null && renderRange[1] > 0) {
			double clipStart = Math.max(0, renderRange[0]), clipEnd = renderRange[1];
			if (clipStart > 0 && clipStart < 1) {
				clipStart = dataArea.getWidth() * clipStart;
			}
			if (clipEnd < 1) {
				clipEnd = dataArea.getWidth() * clipEnd;
			}
			g2.setClip(new Rectangle2D.Double(dataArea.getMinX() + clipStart, dataArea.getMinY(), clipEnd - clipStart, dataArea.getHeight()));
		}
		double transX1 = domainAxis.valueToJava2D(x1, dataArea, plot.getDomainAxisEdge());
		double transY1 = rangeAxis.valueToJava2D(y1, dataArea, plot.getRangeAxisEdge());
		

		
		if (isWallPass(pass)) {
			if (areaState.preP2d == null) {
				areaState.preP2d = new double[2];
			} else {
				areaState.wall.reset();
				areaState.wall.moveTo((float)areaState.preP2d[0], (float)areaState.preP2d[1]);
				areaState.wall.lineTo((float)transX1, (float)transY1);
				
				double[] e = calZEnd(new double[]{transX1, transY1}, dataArea, areaState.wallOrig);
				areaState.wall.lineTo((float)e[0], (float)e[1]);
				
				e = calZEnd(new double[]{areaState.preP2d[0], areaState.preP2d[1]}, dataArea, areaState.wallOrig);
				areaState.wall.lineTo((float)e[0], (float)e[1]);
				
				areaState.wall.closePath();
				
//				Composite originalComposite = g2.getComposite();
//		        g2.setComposite(areaState.cc);
				// g2.setColor(new Color(120,4,5));
				// g2.setColor(new Color(255,240,107));
				g2.setColor(new Color(103,97,41));
				
				g2.fill(areaState.wall);
//				g2.setComposite(originalComposite);
			}
			areaState.preP2d[0] = transX1;
			areaState.preP2d[1] = transY1;
			return;
		}

		// get the previous point and the next point so we can calculate a
		// "hot spot" for the area (used by the chart entity)...
		int itemCount = dataset.getItemCount(series);
		double x0 = dataset.getXValue(series, Math.max(item - 1, 0));
		double y0 = dataset.getYValue(series, Math.max(item - 1, 0));
		if (Double.isNaN(y0)) {
			y0 = 0.0;
		}
		double transX0 = domainAxis.valueToJava2D(x0, dataArea, plot.getDomainAxisEdge());
		double transY0 = rangeAxis.valueToJava2D(y0, dataArea, plot.getRangeAxisEdge());

		double x2 = dataset.getXValue(series, Math.min(item + 1, itemCount - 1));
		double y2 = dataset.getYValue(series, Math.min(item + 1, itemCount - 1));
		if (Double.isNaN(y2)) {
			y2 = 0.0;
		}
		double transX2 = domainAxis.valueToJava2D(x2, dataArea, plot.getDomainAxisEdge());
		double transY2 = rangeAxis.valueToJava2D(y2, dataArea, plot.getRangeAxisEdge());

		double transZero = rangeAxis.valueToJava2D(0.0, dataArea, plot.getRangeAxisEdge());
		Polygon hotspot = null;
		if (plot.getOrientation() == PlotOrientation.HORIZONTAL) {
			hotspot = new Polygon();
			hotspot.addPoint((int) transZero, (int) ((transX0 + transX1) / 2.0));
			hotspot.addPoint((int) ((transY0 + transY1) / 2.0), (int) ((transX0 + transX1) / 2.0));
			hotspot.addPoint((int) transY1, (int) transX1);
			hotspot.addPoint((int) ((transY1 + transY2) / 2.0), (int) ((transX1 + transX2) / 2.0));
			hotspot.addPoint((int) transZero, (int) ((transX1 + transX2) / 2.0));
		} else { // vertical orientation
			hotspot = new Polygon();
			hotspot.addPoint((int) ((transX0 + transX1) / 2.0), (int) transZero);
			hotspot.addPoint((int) ((transX0 + transX1) / 2.0), (int) ((transY0 + transY1) / 2.0));
			hotspot.addPoint((int) transX1, (int) transY1);
			hotspot.addPoint((int) ((transX1 + transX2) / 2.0), (int) ((transY1 + transY2) / 2.0));
			hotspot.addPoint((int) ((transX1 + transX2) / 2.0), (int) transZero);
		}

		if (item == 0) { // create a new area polygon for the series
			areaState.area = new Polygon();
			// the first point is (x, 0)
			double zero = rangeAxis.valueToJava2D(0.0, dataArea, plot.getRangeAxisEdge());
			if (plot.getOrientation() == PlotOrientation.VERTICAL) {
				areaState.area.addPoint((int) transX1, (int) zero);
			} else if (plot.getOrientation() == PlotOrientation.HORIZONTAL) {
				areaState.area.addPoint((int) zero, (int) transX1);
			}
		}

		// Add each point to Area (x, y)
		if (plot.getOrientation() == PlotOrientation.VERTICAL) {
			areaState.area.addPoint((int) transX1, (int) transY1);
		} else if (plot.getOrientation() == PlotOrientation.HORIZONTAL) {
			areaState.area.addPoint((int) transY1, (int) transX1);
		}

		PlotOrientation orientation = plot.getOrientation();
		Paint paint = getItemPaint(series, item);
		// Stroke stroke = new BasicStroke(3.0f);//getItemStroke(series, item);
		Stroke stroke = new BasicStroke(4.0f);//getItemStroke(series, item);
		g2.setPaint(paint);
		g2.setStroke(stroke);

		Shape shape = null;
		if (isLinePass(pass) && getPlotShapes()) {
			shape = getItemShape(series, item);
			if (orientation == PlotOrientation.VERTICAL) {
				shape = ShapeUtilities.createTranslatedShape(shape, transX1, transY1);
			} else if (orientation == PlotOrientation.HORIZONTAL) {
				shape = ShapeUtilities.createTranslatedShape(shape, transY1, transX1);
			}
			g2.draw(shape);
		}

		if (isLinePass(pass) && getPlotLines()) {
			// g2.setPaint(new Color(187,69,70));
			g2.setPaint(new Color(255,240,107));
			//g2.setPaint(new Color(103,97,41));
			if (item > 0) {
				if (plot.getOrientation() == PlotOrientation.VERTICAL) {
					areaState.line.setLine(transX0, transY0, transX1, transY1);
				} else if (plot.getOrientation() == PlotOrientation.HORIZONTAL) {
					areaState.line.setLine(transY0, transX0, transY1, transX1);
				}
				g2.draw(areaState.line);
			}
		}

		// Check if the item is the last item for the series.
		// and number of items > 0. We can't draw an area for a single point.
		if (isAreaPass(pass) && getPlotArea() && item > 0 && item == (itemCount - 1)) {

			if (orientation == PlotOrientation.VERTICAL) {
				// Add the last point (x,0)
				areaState.area.addPoint((int) transX1, (int) transZero);
			} else if (orientation == PlotOrientation.HORIZONTAL) {
				// Add the last point (x,0)
				areaState.area.addPoint((int) transZero, (int) transX1);
			}
			
			Paint gradientPaint = new GradientPaint(0.0F, (float)(dataArea.getMinY() + dataArea.getHeight() * 0.5), 
								//new Color(45,22,47, 255),
								new Color(78,80,20),
								0.0F, (float)(dataArea.getMaxY() - dataArea.getHeight() * 0.08),
								// new Color(33,26,58, 64));
								new Color(17,39,64));
			
			g2.setPaint(gradientPaint);

			// g2.setPaint(Color.green);
			g2.fill(areaState.area);

			// draw an outline around the Area.
			if (isOutline()) {
				Shape area = areaState.area;

				// Java2D has some issues drawing dashed lines around "large"
				// geometrical shapes - for example, see bug 6620013 in the
				// Java bug database. So, we'll check if the outline is
				// dashed and, if it is, do our own clipping before drawing
				// the outline...
				Stroke outlineStroke = lookupSeriesOutlineStroke(series);
				if (outlineStroke instanceof BasicStroke) {
					BasicStroke bs = (BasicStroke) outlineStroke;
					if (bs.getDashArray() != null) {
						Area poly = new Area(areaState.area);
						// we make the clip region slightly larger than the
						// dataArea so that the clipped edges don't show lines
						// on the chart
						Area clip = new Area(new Rectangle2D.Double(dataArea.getX() - 5.0, dataArea.getY() - 5.0,
								dataArea.getWidth() + 10.0, dataArea.getHeight() + 10.0));
						poly.intersect(clip);
						area = poly;
					}
				} // end of workaround

				g2.setStroke(outlineStroke);
				
				g2.setPaint(lookupSeriesOutlinePaint(series));
				
				g2.draw(area);
			}
		}

		int domainAxisIndex = plot.getDomainAxisIndex(domainAxis);
		int rangeAxisIndex = plot.getRangeAxisIndex(rangeAxis);
		updateCrosshairValues(crosshairState, x1, y1, domainAxisIndex, rangeAxisIndex, transX1, transY1, orientation);

		// collect entity and tool tip information...
		EntityCollection entities = state.getEntityCollection();
		if (entities != null && hotspot != null) {
			addEntity(entities, hotspot, dataset, series, item, 0.0, 0.0);
		}

	}
	
    public int getPassCount() {
        return 3;
    }
    
    public boolean isWallPass (int pass) {
        return pass == 1;
    }
    
    public boolean isLinePass(int pass) {
    	return pass == 2;
    }
    public boolean isAreaPass(int pass) {
    	return pass == 0;
    }

	private double[] wallOrig = { 0.5, 0.9 };
	
	public double[] distance = {1024, 45};

	private double[] renderRange;

	public double[] calZEnd(double[] p, Rectangle2D dataArea, double[] originP3d) {
		double r = distance[0] / (distance[0] + distance[1]);

//		return new double[] { p[0] + (originP3d[0] - p[0]) * zx, p[1] - (p[1] - originP3d[1]) * zx };
		return new double[] { originP3d[0] + (p[0] - originP3d[0]) * r, originP3d[1] + (p[1] - originP3d[1]) * r };
	}
	
	public void setRenderRange(double[] r) {
		this.renderRange = r;
	}
	
	public double[] getRenderRange() {
		return renderRange;
	}

	/**
	 * Returns a clone of the renderer.
	 *
	 * @return A clone.
	 *
	 * @throws CloneNotSupportedException
	 *             if the renderer cannot be cloned.
	 */
	public Object clone() throws CloneNotSupportedException {
		EtXYAreaRenderer2 clone = (EtXYAreaRenderer2) super.clone();
		clone.legendArea = ShapeUtilities.clone(this.legendArea);
		return clone;
	}

	/**
	 * Tests this renderer for equality with an arbitrary object.
	 *
	 * @param obj
	 *            the object (<code>null</code> permitted).
	 *
	 * @return A boolean.
	 */
	public boolean equals(Object obj) {
		if (obj == this) {
			return true;
		}
		if (!(obj instanceof XYAreaRenderer)) {
			return false;
		}
		EtXYAreaRenderer2 that = (EtXYAreaRenderer2) obj;
		if (this.plotArea != that.plotArea) {
			return false;
		}
		if (this.plotLines != that.plotLines) {
			return false;
		}
		if (this.plotShapes != that.plotShapes) {
			return false;
		}
		if (this.showOutline != that.showOutline) {
			return false;
		}
		if (!ShapeUtilities.equal(this.legendArea, that.legendArea)) {
			return false;
		}
		return true;
	}

	/**
	 * Provides serialization support.
	 *
	 * @param stream
	 *            the input stream.
	 *
	 * @throws IOException
	 *             if there is an I/O error.
	 * @throws ClassNotFoundException
	 *             if there is a classpath problem.
	 */
	private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
		stream.defaultReadObject();
		this.legendArea = SerialUtilities.readShape(stream);
	}

	/**
	 * Provides serialization support.
	 *
	 * @param stream
	 *            the output stream.
	 *
	 * @throws IOException
	 *             if there is an I/O error.
	 */
	private void writeObject(ObjectOutputStream stream) throws IOException {
		stream.defaultWriteObject();
		SerialUtilities.writeShape(this.legendArea, stream);
	}
}