package com.etnet.ui.chart.util;

import java.awt.geom.Rectangle2D;

import org.jfree.chart.ChartRenderingInfo;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.ui.RectangleInsets;

public class JFChartInfoHelper {
    public static final JFChartInfoHelper instance = new JFChartInfoHelper();

    private JFChartInfoHelper() {
    }

    public boolean isCombinedPlotChart(JFreeChart chart) {
        if (chart != null && chart.getPlot() instanceof ETCombinedDomainXYPlot) {
            return true;
        }
        return false;
    }

    public PlotRenderingInfo getBasePlotInfo(ChartRenderingInfo chartRenderInfo) {
        PlotRenderingInfo result = null;
        if (chartRenderInfo != null) {
            result = chartRenderInfo.getPlotInfo();
        }
        return result;
    }

    public PlotRenderingInfo getSubPlotInfo(ChartRenderingInfo chartRenderInfo, int index) {
        PlotRenderingInfo result = null;
        if (chartRenderInfo != null && index >= 0) {
            if (chartRenderInfo.getPlotInfo().getSubplotCount() > index) {
                result = chartRenderInfo.getPlotInfo().getSubplotInfo(index);
            }
        }
        return result;
    }

    public Rectangle2D getAreaMergeInserts(Rectangle2D area, RectangleInsets ins) {
        Rectangle2D result = area;
        if (ins != null) {
            result = new Rectangle2D.Double();
            result.setRect(area.getX() - ins.getLeft(), area.getY() - ins.getTop(), area.getWidth() + ins.getLeft()
                    + ins.getRight(), area.getHeight() + ins.getTop() + ins.getBottom());
        }
        return result;
    }
}
