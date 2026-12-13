package com.etnet.ui.chart.commchart.panel.mini.action;

import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.Date;

import javax.swing.SwingUtilities;

import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.ui.RectangleEdge;

import com.etnet.ui.chart.commchart.bean.ChartDataUtil;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.composite.components.ETChartPanel;
import com.etnet.ui.chart.commchart.panel.mini.CommonWithTIChartPanel;

public class MiniChartActionProcess extends MouseAdapter {

    protected ETChartPanel chartPanel;
    private ETCombinedDomainXYPlot combinedPlot;
    private Object[] mainPlotAndArea;
    private XYPlot mainPlot;
    private Rectangle2D mainPlotArea;
    private ValueAxis domainAxis;
    private RectangleEdge domainAxisEdge;
    protected DefaultHighLowDataset dataset;
    private String timeType;
    protected CommonWithTIChartPanel commonWithTIChartPanel;
    private boolean isRefreshChartByXAixValue = false;

    public MiniChartActionProcess(CommonWithTIChartPanel commonWithTIChartPanel) {
        this.commonWithTIChartPanel = commonWithTIChartPanel;
    }

    public void iniData() {
        this.chartPanel = commonWithTIChartPanel.getChartPanel();
        combinedPlot = commonWithTIChartPanel.getCombinedPlot();
        dataset = commonWithTIChartPanel.getDataset();
        timeType = commonWithTIChartPanel.getTimeType();
        mainPlotAndArea = getMainPlotAndArea();
        mainPlot = (XYPlot) mainPlotAndArea[0];
        domainAxis = mainPlot.getDomainAxis();
        domainAxisEdge = mainPlot.getDomainAxisEdge();
        mainPlotArea = (Rectangle2D) mainPlotAndArea[1];
    }

    protected void handleRecordSelector(MouseEvent e) {
        Rectangle2D chartPlotArea = this.chartPanel.getChartRenderingInfo().getPlotInfo().getDataArea();
        if (!chartPlotArea.contains(e.getPoint())) {
            clearRecordSelector();
            return;
        }
        int dummyY = (int) (mainPlotArea.getMinY() + mainPlotArea.getHeight() / 2);
        // get domain value
        Point2D point2D = chartPanel.translateScreenToJava2D(new Point(e.getX(), dummyY));
        double curX = domainAxis.java2DToValue(point2D.getX(), mainPlotArea, domainAxisEdge);
        long l = (long) curX;
        if (isRefreshChartByXAixValue) {
            chartPanel.setMouseOperationType(IChart.RECORD_SELECTOR);
            commonWithTIChartPanel.refreshChartByXAxisValue(l);
        } else {
            // find record
            int i = 0;
            i = closeTimeIndexInDataset(l);
            if (i != -1) {
                chartPanel.setMouseOperationType(IChart.RECORD_SELECTOR);
                commonWithTIChartPanel.refreshChartInfo(i);
            } else {
                clearRecordSelector();
            }
        }
        clearDirtyDraw();
    }

    public void setRefreshChartByXAixValue(boolean isRefreshChartByXAixValue) {
        this.isRefreshChartByXAixValue = isRefreshChartByXAixValue;
    }

    protected void clearRecordSelector() {
        chartPanel.setMouseOperationType(-1);
        commonWithTIChartPanel.refreshChartInfo(-1);
        commonWithTIChartPanel.refreshChartByXAxisValue(-1);
        chartPanel.repaint();
    }

    protected int closeTimeIndexInDataset(long time) {
        Date date = new Date(time);
        if (dataset == null) {
            return 0;
        }
        int result = ChartDataUtil.indexOfPreviouseDayInDataset(timeType, date, (DefaultHighLowDataset) this.dataset);
        if (result == -1) {
            return -1;
        }
        return result;
    }

    protected Object[] getMainPlotAndArea() {
        PlotRenderingInfo plotRenderingInfo = this.chartPanel.getChartRenderingInfo().getPlotInfo();
        Object[] result = new Object[2];
        if (this.combinedPlot.getSubplots().size() <= 0)
            return null;
        result[0] = this.combinedPlot.getSubplots().get(0);
        result[1] = plotRenderingInfo.getSubplotInfo(0).getDataArea();
        return result;
    }

    protected void clearDirtyDraw() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                chartPanel.paintImmediately(0, 0, chartPanel.getWidth(), chartPanel.getHeight());
            }
        });
    }
}
