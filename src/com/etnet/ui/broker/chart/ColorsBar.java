package com.etnet.ui.broker.chart;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;

import com.etnet.ui.componets.ChartLabel;
import com.etnet.ui.translog.Util;

public class ColorsBar extends ChartLabel {
    public ColorsBar() {
        createGUI();
    }

    public void createGUI() {
        this.setOpaque(true);
    }

    double[] numList;
    double[] percents;

    Color[] colors;

    public Color[] getColors() {
        return colors;
    }

    public void setColors(Color[] colors) {
        this.colors = colors;
    }

    Color percentColor;

    public Color getPercentColor() {
        return percentColor;
    }

    public void setPercentColor(Color percentColor) {
        this.percentColor = percentColor;
    }

    Font font;
    Font baseFont;

    public Font getBaseFont() {
        return baseFont;
    }

    public void setBaseFont(Font baseFont) {
        this.baseFont = baseFont;
    }

    // method for test
    private void setColors() {
        colors = new Color[6];
        colors[0] = new Color(255, 0, 0);
        colors[1] = new Color(51, 153, 204);
        colors[2] = new Color(51, 102, 0);
        colors[3] = new Color(255, 204, 51);
        colors[4] = new Color(153, 0, 51);
        colors[5] = new Color(134, 134, 134);
        percentColor = Color.WHITE;
    }

    // method for test
    private void setFonts() {
        baseFont = new Font("Arial", Font.BOLD, 13);
    }

    public void setRegionList(List<Double> regionList) {
        if (regionList != null && regionList.size() > 0) {
            numList = new double[regionList.size()];
            for (int i = 0; i < regionList.size(); i++) {
                Double value = regionList.get(i);
                if (value != null) {
                    numList[i] = value;
                } else {
                    numList[i] = 0;
                }
            }
        } else {
            numList = new double[0];
        }
        caculate();
    }

    private void caculate() {
        double total = 0;
        for (int i = 0; i < numList.length; i++) {
            total = total + numList[i];
        }
        percents = new double[numList.length];
        if (total != 0) {
            for (int i = 0; i < numList.length; i++) {
                percents[i] = numList[i] / total;
            }
        } else {
            for (int i = 0; i < numList.length; i++) {
                percents[i] = 0;
            }
        }
    }

    double widthRatio = 9 / 10d;
    double heighRatio = 2 / 3d;
    int width;
    int height;
    int foreBlank;
    int topBlank;

    public void paint(Graphics g) {
        super.paint(g);
        width = (int) Math.rint(this.getWidth() * widthRatio);
        height = (int) Math.rint(this.getHeight() * heighRatio);
        foreBlank = (int) Math.rint(this.getWidth() * (1 - widthRatio) / 2);
        topBlank = (int) Math.rint(this.getHeight() * (1 - heighRatio) / 2);

        int startX = foreBlank;
        int startY = topBlank;
        int colorWidth;
        int fontSize = (int) Math.rint(baseFont.getSize() * this.getRatio());
        Font font = new Font(baseFont.getName(), baseFont.getStyle(), fontSize);
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        int totalWidth = 0;
        int totalPercent = 0;
        for (int i = 0; i < numList.length; i++) {
            colorWidth = (int) Math.rint(width * percents[i]);
            if ((totalWidth + colorWidth) > width) {
                colorWidth = width - totalWidth;
            }
            totalWidth = totalWidth + colorWidth;
            g.setColor(colors[i]);
            g.fillRect(startX, startY, colorWidth, height);
            if (showPercent && percents[i] > 0) {
                int showPercent = (int) Math.rint(percents[i] * 100);
                if (i == numList.length - 1)
                    showPercent = 100 - totalPercent;
                totalPercent = totalPercent + showPercent;
                String numStr = Integer.toString(showPercent);
                int stringLength = fm.stringWidth(numStr);
                if (numList[i] != 0) {
                    g.setColor(percentColor);
                    g.drawString(numStr, startX + colorWidth / 2 - stringLength / 2, startY + height / 2 - 1
                            + fm.getAscent() / 2);
                }
            }
            startX = startX + colorWidth;
        }
    }

    private boolean showPercent = false;

    public boolean isShowPercent() {
        return showPercent;
    }

    public void setShowPercent(boolean showPercent) {
        this.showPercent = showPercent;
    }

    public static void main(String[] args) {
        ColorsBar bar = new ColorsBar();
        List<Double> t1 = new ArrayList<Double>();
        t1.add(1d);
        t1.add(2d);
        t1.add(3d);
        bar.setRegionList(t1);
        bar.setColors();
        bar.setFonts();
        bar.setShowPercent(true);
        Util.testPanel(bar, 420, 50);
    }
}
