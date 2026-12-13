package com.etnet.ui.componets;

import javax.swing.JPanel;

abstract public class ChartPanel extends JPanel {

    double ratio = 1.0;
    double xratio = 1.0;
    double yratio = 1.0;

    public double getXratio() {
        return xratio;
    }

    public void setXratio(double xratio) {
        this.xratio = xratio;
    }

    public double getYratio() {
        return yratio;
    }

    public void setYratio(double yratio) {
        this.yratio = yratio;
    }

    public double getRatio() {
        return ratio;
    }

    public void setRatio(double ratio) {
        this.ratio = ratio;
    }

    public ChartPanel() {
        super();
    }
}
