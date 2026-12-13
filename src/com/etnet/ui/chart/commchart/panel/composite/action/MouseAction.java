package com.etnet.ui.chart.commchart.panel.composite.action;

import java.awt.BasicStroke;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Stroke;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.DecimalFormat;
import java.util.Date;

import javax.swing.SwingUtilities;

import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.entity.ChartEntity;
import org.jfree.chart.entity.EntityCollection;
import org.jfree.chart.entity.StandardEntityCollection;
import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.ETXYPlot;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.ui.RectangleEdge;

import com.etnet.ui.chart.commchart.bean.ChartDataUtil;
import com.etnet.ui.chart.commchart.panel.composite.CombinedChartDataPanel;
import com.etnet.ui.chart.commchart.panel.composite.components.ETChartPanel;
import com.etnet.ui.chart.drawtools.StrokeManager;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.util.OHLCLockDataFinder;

public class MouseAction {

    protected CombinedChartDataPanel chartDataPanel;
    protected ETChartPanel chartPanel;
    protected ETCombinedDomainXYPlot combinedPlot;
    protected DefaultHighLowDataset dataset;
    protected String timeType;
    protected int currentOperation = -1;
    protected Object[] mainPlotAndArea;
    protected XYPlot mainPlot;
    protected ValueAxis domainAxis;
    protected RectangleEdge domainAxisEdge;
    protected Rectangle2D mainPlotArea;
    protected static Point pressPoint;
    protected static Point pressStartPoint;
    protected static Point pressEndPoint;
    protected static Point pressOffsetPoint;
    protected DataModel model;
//    public static final float[] dashArray = new float[] { 10.0f, 10.0f };
//    public static final Stroke dashStroke = new BasicStroke(4f, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER, 10.0f,
//            dashArray, 0.0f);
    public static final Stroke dashStroke = StrokeManager.getUtilLineWidthStroke(1,4);
    public static final Stroke annotationStroke = new BasicStroke(3f);
    protected DecimalFormat intFormat = new DecimalFormat("###");
    protected boolean isTV_Mode3 = false;
    private Stroke backupStroke = null;
    
    public Stroke getBackupStroke() {
		return backupStroke;
	}

	public void setBackupStroke(Stroke backupStroke) {
		this.backupStroke = backupStroke;
	}

	public MouseAction(CombinedChartDataPanel chartDataPanel, boolean isTV_Mode3) {
    	this.isTV_Mode3 =  isTV_Mode3;
        this.chartDataPanel = chartDataPanel;
        

    }

    public MouseAction(CombinedChartDataPanel chartDataPanel ) {
    	this(chartDataPanel, false);
    }
    
    protected void initData() {
        chartPanel = chartDataPanel.getChartPanel();
        combinedPlot = chartDataPanel.getCombinedPlot();
        dataset = chartDataPanel.getDataset();
        timeType = chartDataPanel.getTimeType();
        currentOperation = chartDataPanel.getMouseOperationType();

        mainPlotAndArea = getMainPlotAndArea();
        mainPlot = (XYPlot) mainPlotAndArea[0];
        domainAxis = mainPlot.getDomainAxis();
        domainAxisEdge = mainPlot.getDomainAxisEdge();
        mainPlotArea = (Rectangle2D) mainPlotAndArea[1];
        this.model = this.chartPanel.getDataModel();
    }

    protected Object[] getPlotAndAreaUnderPoint(Point point) {
        PlotRenderingInfo plotRenderingInfo = this.chartPanel.getChartRenderingInfo().getPlotInfo();
        if (!plotRenderingInfo.getDataArea().contains(point)) {
            return null;
        }
        Object[] result = new Object[2];
        int subPlotIndex = plotRenderingInfo.getSubplotIndex(point);
        if (subPlotIndex == -1) {
            result[0] = this.combinedPlot;
            result[1] = plotRenderingInfo.getDataArea();
            return result;
        }
        if (subPlotIndex >= this.combinedPlot.getSubplots().size()) {
            return null;
        }
        result[0] = this.combinedPlot.getSubplots().get(subPlotIndex);
        result[1] = plotRenderingInfo.getSubplotInfo(subPlotIndex).getDataArea();
        return result;
    }

    protected Object[] getMainPlotAndArea() {
        PlotRenderingInfo plotRenderingInfo = this.chartPanel.getChartRenderingInfo().getPlotInfo();
        Object[] result = new Object[2];

        if (this.combinedPlot.getSubplots().size() <= 0)
            return null;
        result[0] = this.combinedPlot.getSubplots().get(0);
        if (plotRenderingInfo.getSubplotCount() > 0) {
            result[1] = plotRenderingInfo.getSubplotInfo(0).getDataArea();
        }
        return result;
    }

    protected int closeTimeIndexInDataset(long time) {
        Date date = new Date(time);
        if (dataset == null) {
            return 0;
        }
        int result = ChartDataUtil.indexOfDayInDataset(timeType, date, (DefaultHighLowDataset) this.dataset);
        if (result == -1) {
            if (this.dataset.getXValue(0, 0) > date.getTime()) {
                return 0;
            }
            return this.dataset.getItemCount(0) - 1;
        }
        return result;
    }

    protected void clearDirtyDraw() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                chartPanel.paintImmediately(0, 0, chartPanel.getWidth(), chartPanel.getHeight());
            }
        });
    }

    protected void handleRecordSelector(MouseEvent e) {
        Rectangle2D chartPlotArea = this.chartPanel.getChartRenderingInfo().getPlotInfo().getDataArea();
        if (!chartPlotArea.contains(e.getPoint())) {
            return;
        }

        int dummyY = (int) (mainPlotArea.getMinY() + mainPlotArea.getHeight() / 2);
        // get domain value
        Point2D point2D = chartPanel.translateScreenToJava2D(new Point(e.getX(), dummyY));
        double curX = domainAxis.java2DToValue(point2D.getX(), mainPlotArea, domainAxisEdge);
        long l = (long) curX;
        // find record
        int i = 0;
        i = closeTimeIndexInDataset(l);
        chartDataPanel.refreshChartInfo(i);
        clearDirtyDraw();
    }

    protected void handleValueCursor(MouseEvent e) {
        Object[] plotAndArea = getPlotAndAreaUnderPoint(e.getPoint());
        if (plotAndArea == null || this.dataset == null) {
            return;
        }
        if (!(plotAndArea[0] instanceof ETXYPlot)) {
            return;
        }
        ETXYPlot plot = (ETXYPlot) plotAndArea[0];
        Rectangle2D plotArea = (Rectangle2D) plotAndArea[1];
        Point2D point2D = chartPanel.translateScreenToJava2D(new Point(e.getX(), e.getY()));
        double curX = domainAxis.java2DToValue(point2D.getX(), plotArea, domainAxisEdge);
        long l = (long) curX;
        int i = 0;
        i = closeTimeIndexInDataset(l);
        if (i != -1) {
            chartDataPanel.refreshChartInfo(i);
        }
        this.combinedPlot.setShareDomainCrosshair(true);
        for (int m = 0; m < this.combinedPlot.getSubplots().size(); m++) {
            ETXYPlot anPlot = (ETXYPlot) this.combinedPlot.getSubplots().get(m);
            if (anPlot != plot) {
                anPlot.setRangeCrosshairVisible(false);
                anPlot.setRangeCrosshairLabelVisible(false);
            } else {
                anPlot.setRangeCrosshairVisible(true);
                anPlot.setRangeCrosshairLabelVisible(true);
                anPlot.setDomainCrosshairVisible(false);
            }
            if (m == 0) {
                anPlot.setDomainCrosshairVisible(true);
            } else {
                // only offer to draw domain value tip
                anPlot.setDomainCrosshairValue(this.dataset.getXValue(0, i));
            }
        }
        this.combinedPlot.getMainPlot().setDomainCrosshairValue(this.dataset.getXValue(0, i));
        this.chartPanel.mouseClicked(e);
    }

    protected ChartEntity getChartEntityUnderPoint(Point point) {
        Insets insets = chartPanel.getInsets();
        double x = (point.getX() - insets.left) / chartPanel.getScaleX();
        double y = (point.getY() - insets.top) / chartPanel.getScaleY();
        EntityCollection entities = this.chartPanel.getChartRenderingInfo().getEntityCollection();
        if (entities != null) {
            return entities.getEntity(x, y);
        }
        return null;
    }
    protected ChartEntity getChartEntityUnderPoint(Point point, String tooltip) {
        Insets insets = chartPanel.getInsets();
        double x = (point.getX() - insets.left) / chartPanel.getScaleX();
        double y = (point.getY() - insets.top) / chartPanel.getScaleY();
        EntityCollection entities = this.chartPanel.getChartRenderingInfo().getEntityCollection();
        if (entities != null) {
        	if(entities instanceof StandardEntityCollection) {
        		StandardEntityCollection entities_Standard = (StandardEntityCollection)entities;
                return entities_Standard.getEntity(x, y, tooltip);
        	}
        }
        return null;
    }

    protected double[] getKlineAdsorbPoint4Config(Point point, XYPlot plot, Rectangle2D plotArea, ValueAxis domainAxis,
            RectangleEdge domainAxisEdge) {
        XYPlot mainplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
        boolean[] approximationConfig = getApproximationConfig();
        if (plot != mainplot || approximationConfig == null || !approximationConfig[0] || dataset == null) {
            return new double[] { point.x, point.y };
        }
        return OHLCLockDataFinder.getInstance().find(point, plotArea, dataset, domainAxis, domainAxisEdge,
                                                     plot.getRangeAxis(), plot.getRangeAxisEdge(),
                                                     approximationConfig[1], approximationConfig[2],
                                                     approximationConfig[3], approximationConfig[4]);
    }

    private boolean[] getApproximationConfig() {
        boolean isOn = false;
        boolean open = false;
        boolean close = false;
        boolean high = false;
        boolean low = false;
        if (model.getApproxStr() == null) {
            return null;
        }
        String approxStr = model.getApproxStr();
        String binaryString = Integer.toBinaryString(Integer.valueOf(approxStr));
        char[] charArray = binaryString.toCharArray();
        if (charArray == null || charArray.length != 5) {
            return null;
        }

        if (charArray[0] == '1') {
            isOn = true;
        }

        if (charArray[1] == '1') {
            open = true;
        }

        if (charArray[2] == '1') {
            high = true;
        }

        if (charArray[3] == '1') {
            low = true;
        }

        if (charArray[4] == '1') {
            close = true;
        }
        return new boolean[] { isOn, open, high, low, close };
    }
}
