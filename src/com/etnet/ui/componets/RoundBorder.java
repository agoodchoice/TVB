package com.etnet.ui.componets;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.border.Border;

public class RoundBorder implements Border {

    public Insets getBorderInsets(Component c) {
        return new Insets(1, 1, 1, 1);
    }

    public boolean isBorderOpaque() {
        return true;
    }

    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setColor(color);
        Object oldHint = g2d.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        RoundRectangle2D r2d = new RoundRectangle2D.Double(x, y, width, height, arcw, arch);
        Rectangle2D r = new Rectangle2D.Double(x, y, width, height);
        Area rectArea = new Area(r);
        Area roundRectArea = new Area(r2d);
        rectArea.subtract(roundRectArea);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.fill(rectArea);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldHint);
    }

    double arcw = 10;
    double arch = 10;
    Color color;

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }
}
