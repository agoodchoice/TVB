package com.etnet.ui.componets;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Insets;

import javax.swing.border.Border;

public class IQLegend extends ChartPanel {
    private static final int OFFSET = 1;
    private int baseBoxSize = 10;
    private Color rectColor;
    private Color shadowColor;
    private boolean resize = true;

    @Override
    protected void paintComponent(Graphics g) {
        Border border = this.getBorder();
        Insets insets = new Insets(0, 0, 0, 0);
        insets = (border != null) ? border.getBorderInsets(this) : insets;

        int w = this.getWidth() - (insets.left + insets.right);
        int h = this.getHeight() - (insets.top + insets.bottom);

        int tempBoxSize = baseBoxSize;
        if (resize) {
            tempBoxSize = (int) Math.rint(baseBoxSize * this.getRatio());
        }
        int min = Math.min(w, h);
        tempBoxSize = (min > (tempBoxSize + OFFSET)) ? tempBoxSize : (min - OFFSET);

        int dx = (w - tempBoxSize - OFFSET) / 2;
        int dy = (h - tempBoxSize - OFFSET) / 2;
        int x = insets.left + dx + OFFSET;
        int y = insets.top + dy + OFFSET;
        g.setColor(shadowColor);
        g.fillRect(x, y, tempBoxSize, tempBoxSize);
        x = x - OFFSET;
        y = y - OFFSET;
        g.setColor(rectColor);
        g.fillRect(x, y, tempBoxSize, tempBoxSize);
    }

    public void setColors(Color rectColor, Color shadowColor) {
        this.rectColor = rectColor;
        this.shadowColor = shadowColor;
    }

    public void setResize(boolean resize) {
        this.resize = resize;
    }

    public void setBaseBoxSize(int baseBoxSize) {
        this.baseBoxSize = baseBoxSize;
    }
}
