package com.etnet.ui.chart.commchart.panel.composite.components.renderer;

import java.awt.Color;
import java.awt.Paint;

import org.jfree.chart.renderer.xy.ETXYBarRenderer;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import com.etnet.ui.chart.commchart.panel.composite.bean.ColorConfig;

public class HighLowWaterRender extends ETXYBarRenderer {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private TimeSeries dataset;
    private ColorConfig colorConfig;

    public void setDataset(TimeSeriesCollection timeCollection) {
        this.dataset = timeCollection.getSeries(0);
    }

    public void setColorConfig(ColorConfig colorConfig) {
        this.colorConfig = colorConfig;
    }

    public Paint getItemPaint(int row, int column) {// 255/107/234

        if (dataset != null && dataset.getItemCount() > column) {

            if (dataset.getValue(column).doubleValue() > 0) {
                return new Color(255, 104, 234);
            } else if (dataset.getValue(column).doubleValue() < 0) {
                return new Color(116, 224, 234);
            }
        }
        return colorConfig.getColor("Vol", "VDOWN");
    }

    public Paint getItemOutlinePaint(int row, int column) {
        if (dataset != null && dataset.getItemCount() > column) {

            if (dataset.getValue(column).doubleValue() > 0) {
                return new Color(255, 104, 234);
            } else if (dataset.getValue(column).doubleValue() < 0) {
                return new Color(116, 224, 234);
            }
        }
        return colorConfig.getColor("Vol", "VDOWN");
    }
}
