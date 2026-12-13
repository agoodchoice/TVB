package com.etnet.ui.chart.commchart.panel.composite.components.renderer;

import java.awt.Paint;

import org.jfree.chart.renderer.xy.ETXYBarRenderer;
import org.jfree.data.xy.DefaultHighLowDataset;

import com.etnet.ui.chart.commchart.panel.composite.bean.ColorConfig;

public class SecondTiVolBarRenderer extends ETXYBarRenderer {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private DefaultHighLowDataset dataset;
    private ColorConfig colorConfig;

    public void setDataset(DefaultHighLowDataset dataset) {
        this.dataset = dataset;
    }

    public Paint getItemPaint(int row, int column) {
        if (dataset != null && dataset.getItemCount(0) > column) {
            if (dataset.getCloseValue(0, column) >= dataset.getOpenValue(0, column)) {
                return colorConfig.getColor("Vol", "VUP");
            }
        }
        return colorConfig.getColor("Vol", "VDOWN");
    }

    public Paint getItemOutlinePaint(int row, int column) {
        if (dataset != null && dataset.getItemCount(0) > column) {
            if (dataset.getCloseValue(0, column) >= dataset.getOpenValue(0, column)) {
                return colorConfig.getColor("Vol", "VUP");
            }
        }
        return colorConfig.getColor("Vol", "VDOWN");
    }

    public void setColorConfig(ColorConfig colorConfig) {
        this.colorConfig = colorConfig;
    }
}
