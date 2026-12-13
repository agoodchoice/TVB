package com.etnet.ui.componets;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.Icon;
import javax.swing.JPanel;

public class IconPanel extends JPanel {
    Icon icon;
    int baseWidth = -1;
    int baseHeight = -1;
    double xRatio;
    double yRatio;

    public IconPanel(Icon icon) {
        this.icon = icon;
    }

    @Override
    protected void paintComponent(Graphics g) {
        // System.out.println("[IconPanel] [paintComponent]" + icon);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        g2d.scale(xRatio, yRatio);
        icon.paintIcon(this, g2d, 0, 0);
        g2d.scale(1.0 / xRatio, 1.0 / yRatio);
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        // System.out.println("[IconPanel] [setBounds] width = " + width +
        // ", height = " + height);
        super.setBounds(x, y, width, height);

        if ((baseWidth == -1) && (baseHeight == -1) && (width > 0 && height > 0)) {
            baseWidth = width;
            baseHeight = height;
            xRatio = 1.0;
            yRatio = 1.0;
            return;
        }

        // System.out.println("[IconPanel] [setBounds ###] baseWidth = " +
        // baseWidth + ", baseHeight = " + baseHeight);
        if (width > 0 && height > 0) {
            xRatio = (double) width / baseWidth;
            yRatio = (double) height / baseHeight;
            return;
        }

    }
}
