package com.etnet.ui.chart.compare.bean;

import java.awt.Color;

public class CompareSetupInfo {

    private Color color;
    private boolean isLeftAxis = false;

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public boolean isLeftAxis() {
        return isLeftAxis;
    }

    public void setLeftAxis(boolean isLeftAxis) {
        this.isLeftAxis = isLeftAxis;
    }

}
