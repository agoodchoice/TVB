package com.etnet.ui.chart.commchart.panel.mini.action;

import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;

import com.etnet.ui.chart.commchart.panel.mini.CommonWithTIChartPanel;

public class MiniChartMouseListener extends MiniChartActionProcess implements MouseMotionListener {

    public MiniChartMouseListener(CommonWithTIChartPanel commonWithTIChartPanel) {
        super(commonWithTIChartPanel);
    }

    public void mouseEntered(MouseEvent e) {
        super.iniData();
    }

    public void mouseMoved(MouseEvent e) {
        super.iniData();
        super.handleRecordSelector(e);
    }

    @Override
    public void mouseExited(MouseEvent e) {
        super.clearRecordSelector();
    }

    public void mouseDragged(MouseEvent e) {
        // TODO Auto-generated method stub

    }
}
