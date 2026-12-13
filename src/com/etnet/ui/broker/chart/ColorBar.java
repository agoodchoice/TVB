package com.etnet.ui.broker.chart;

import java.awt.Color;
import java.awt.Graphics;

import com.etnet.ui.ResManager;
import com.etnet.ui.componets.ChartLabel;
import com.etnet.ui.translog.Util;

public class ColorBar extends ChartLabel {
    public ColorBar() {
        createGUI();
    }

    public void createGUI() {
        this.setOpaque(true);
    }

    Color barColor = Color.YELLOW;

    public void setBarColor(Color color) {
        barColor = color;
    }

    Color borderColor = Color.BLACK;

    public void setBorderColor(Color color) {
        borderColor = color;
    }

    public void setColor() {
        this.borderColor = ResManager.getColor("TextColor");
    }

    double percent;

    public double getPercent() {
        return percent;
    }

    public void setPercent(double percent) {
        this.percent = percent;
    }

    double widthRatio = 9 / 10d;
    double heighRatio = 2 / 3d;

    int width;
    int height;
    int foreBlank;
    int topBlank;

    public double getWidthRatio() {
        return widthRatio;
    }

    public void setWidthRatio(double widthRatio) {
        this.widthRatio = widthRatio;
    }

    public double getHeighRatio() {
        return heighRatio;
    }

    public void setHeighRatio(double heighRatio) {
        this.heighRatio = heighRatio;
    }

    public void paint(Graphics g) {
        super.paint(g);
        if (percent != 0) {
            width = (int) Math.rint(this.getWidth() * widthRatio * percent);
            height = (int) Math.rint(this.getHeight() * heighRatio);
            foreBlank = (int) Math.rint(this.getWidth() * (1 - widthRatio) / 2);
            topBlank = (int) Math.rint(this.getHeight() * (1 - heighRatio) / 2);
            g.setColor(barColor);
            g.fillRect(foreBlank, topBlank, width, height);
            g.setColor(borderColor);
            g.drawRect(foreBlank, topBlank, width, height);
        }
    }

    public static void main(String[] args) {
        ColorBar bar = new ColorBar();
        bar.setPercent(1.0);
        bar.setBarColor(Color.YELLOW);
        bar.setBorderColor(Color.BLACK);
        Util.testPanel(bar, 420, 50);
    }
}
