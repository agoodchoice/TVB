package com.etnet.ui.chart.commchart.panel.composite.components.renderer;

import java.awt.Paint;
import java.util.ArrayList;
import java.util.List;

import org.jfree.chart.renderer.xy.ETXYBarRenderer;
import org.jfree.data.Range;
import org.jfree.data.general.DatasetUtilities;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.xy.XYDataset;

import com.etnet.ui.chart.commchart.panel.composite.bean.ColorConfig;

public class MACDBarRenderer extends ETXYBarRenderer {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private TimeSeriesCollection series;
    private ColorConfig colorConfig;

    public void setSeries(TimeSeriesCollection series) {
        this.series = series;
    }

    protected Range findRangeBounds(XYDataset dataset, boolean includeInterval) {
        if (dataset == null) {
            return null;
        }
        if (getDataBoundsIncludesVisibleSeriesOnly()) {
            List<Comparable<?>> visibleSeriesKeys = new ArrayList<Comparable<?>>();
            int seriesCount = dataset.getSeriesCount();
            for (int s = 0; s < seriesCount; s++) {
                if (isSeriesVisible(s)) {
                    visibleSeriesKeys.add(dataset.getSeriesKey(s));
                }
            }
            Range xRange = new Range(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
            return DatasetUtilities.findRangeBounds(dataset, visibleSeriesKeys, xRange, includeInterval);
        } else {
            return DatasetUtilities.findRangeBounds(dataset, includeInterval);
        }
    }

    public Paint getItemPaint(int row, int column) {
        if (series.getSeries(row).getValue(column).doubleValue() > 0) {
            return colorConfig.getColor("MACD", "MABOVE");
        }
        return colorConfig.getColor("MACD", "MBELOW");
    }

    public Paint getItemOutlinePaint(int row, int column) {
        if (series.getSeries(row).getValue(column).doubleValue() > 0) {
            return colorConfig.getColor("MACD", "MABOVE");
        }
        return colorConfig.getColor("MACD", "MBELOW");
    }

    public void setColorConfig(ColorConfig colorConfig) {
        this.colorConfig = colorConfig;
    }
}
