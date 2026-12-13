package com.etnet.ui.chart.commchart.panel.composite.action;

import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;

import com.etnet.ui.chart.commchart.panel.composite.CombinedChartDataPanel;

public class ChartMouseWheelListener extends MouseAction implements MouseWheelListener {

    public ChartMouseWheelListener(CombinedChartDataPanel chartDataPanel) {
        super(chartDataPanel);
    }

    public void mouseWheelMoved(MouseWheelEvent e) {
        this.initData();
        this.chartDataPanel.moveVisibleRange(e.getWheelRotation());
    }

}
