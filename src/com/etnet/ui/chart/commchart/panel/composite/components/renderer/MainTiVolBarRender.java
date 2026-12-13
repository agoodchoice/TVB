package com.etnet.ui.chart.commchart.panel.composite.components.renderer;

import java.awt.Paint;

import org.jfree.chart.renderer.xy.ETXYBarRenderer;

import com.etnet.ui.chart.commchart.panel.composite.bean.ColorConfig;

public class MainTiVolBarRender extends ETXYBarRenderer {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private ColorConfig colorConfig;

    public Paint getItemPaint(int row, int column) {
        return colorConfig.getMainVolColor();
    }

    public Paint getItemOutlinePaint(int row, int column) {
        return colorConfig.getMainVolColor();
    }

    public void setColorConfig(ColorConfig colorConfig) {
        this.colorConfig = colorConfig;
    }

}
