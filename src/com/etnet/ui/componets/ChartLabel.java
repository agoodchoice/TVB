package com.etnet.ui.componets;

import javax.swing.Icon;
import javax.swing.JLabel;

public class ChartLabel extends JLabel {

    public ChartLabel() {
        super();
    }

    public ChartLabel(Icon image, int horizontalAlignment) {
        super(image, horizontalAlignment);
    }

    public ChartLabel(Icon image) {
        super(image);
    }

    public ChartLabel(String text, Icon icon, int horizontalAlignment) {
        super(text, icon, horizontalAlignment);
    }

    public ChartLabel(String text, int horizontalAlignment) {
        super(text, horizontalAlignment);
    }

    public ChartLabel(String text) {
        super(text);
    }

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
}
