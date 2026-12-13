package com.etnet.ui.componets;

import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.Action;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;

public class MiqMenuButton extends JButton implements Resizable {
    Font baseFont = null;

    private ImageIcon icon;

    double ratio = 1.0;
    double xRatio = 1.0;
    double yRatio = 1.0;

    public double getXratio() {
        return xRatio;
    }

    public void setXratio(double xratio) {
        this.xRatio = xratio;
    }

    public double getYratio() {
        return yRatio;
    }

    public void setYratio(double yratio) {
        this.yRatio = yratio;
    }

    public double getRatio() {
        return ratio;
    }

    public void setRatio(double ratio) {
        this.ratio = ratio;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (icon != null) {
            // Graphics2D g2d = (Graphics2D) g;
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            g2d.scale(xRatio, yRatio);
            icon.paintIcon(this, g2d, 0, 0);
            g2d.scale(1.0 / xRatio, 1.0 / yRatio);
            g2d.setPaintMode();
        } else {
            super.paintComponent(g);
        }
    }

    public void setIcon(ImageIcon icon) {
        super.setIcon(icon);
        this.icon = icon;
    }

    public MiqMenuButton() {
        super();
    }

    public MiqMenuButton(Action a) {
        super(a);
    }

    public MiqMenuButton(Icon icon) {
        super(icon);
    }

    public MiqMenuButton(String text, Icon icon) {
        super(text, icon);
    }

    public MiqMenuButton(String text) {
        super(text);
    }

    public void setFont(Font font) {
        if (baseFont == null)
            this.setBaseFont(font);
        super.setFont(font);
    }

    public Font getBaseFont() {
        return baseFont;
    }

    public void setBaseFont(Font baseFont) {
        this.baseFont = baseFont;
    }
}
