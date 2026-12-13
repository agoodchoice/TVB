package com.etnet.ui.componets;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.Icon;
import javax.swing.JPanel;

public class ImagePanel extends JPanel {
    private Icon icon;
    private int baseWidth = -1;
    private int baseHeight = -1;
    private double xRatio = 1.0;
    private double yRatio = 1.0;

    public ImagePanel() {
    }

    public ImagePanel(Icon icon) {
        this.icon = icon;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (icon != null) {
            // Graphics2D g2d = (Graphics2D) g;
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            xRatio = this.getWidth() / (double) baseWidth;
            yRatio = this.getHeight() / (double) baseHeight;

            g2d.scale(xRatio, yRatio);
            icon.paintIcon(this, g2d, 0, 0);
            g2d.scale(1.0 / xRatio, 1.0 / yRatio);
            g2d.setPaintMode();
        } else {
            super.paintComponent(g);
        }
    }

    public void setBaseSize(int baseWidth, int baseHeight) {
        if ((baseWidth > 0) && (baseHeight > 0)) {
            this.baseWidth = baseWidth;
            this.baseHeight = baseHeight;
        }
    }

    public Icon getIcon() {
        return icon;
    }

    public void setIcon(Icon icon) {
        this.icon = icon;
        this.repaint();
    }
}
