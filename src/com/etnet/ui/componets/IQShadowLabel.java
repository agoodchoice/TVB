package com.etnet.ui.componets;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;

import javax.swing.JLabel;
import javax.swing.SwingConstants;

public class IQShadowLabel extends JLabel {
    private GradientPaint gp;
    private Point startPoint = new Point(0, 0);
    private Point endPoint = new Point(0, 0);
    private Color fromColor = Color.DARK_GRAY;
    private Color toColor = new Color(255, 255, 255);
    private int type = SwingConstants.VERTICAL;

    public IQShadowLabel(int type) {
        super();
        this.type = type;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (type == SwingConstants.VERTICAL) {
            startPoint.setLocation(0, 0);
            endPoint.setLocation(this.getWidth() - 1, 0);
        } else if (type == SwingConstants.HORIZONTAL) {
            startPoint.setLocation(0, 0);
            endPoint.setLocation(0, this.getHeight() - 1);
        } else {
            return;
        }

        Graphics2D g2d = (Graphics2D) g;
        gp = new GradientPaint(startPoint, fromColor, endPoint, toColor, false);
        g2d.setPaint(gp);
        // AlphaComposite ac = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f);
        AlphaComposite ac = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f);
        g2d.setComposite(ac);
        g2d.fillRect(0, 0, this.getWidth(), this.getHeight());
    }

    public void setFromToColor(Color fromColor, Color toColor) {
        this.setFromColor(fromColor);
        this.setToColor(toColor);
    }

    public Color getFromColor() {
        return fromColor;
    }

    public void setFromColor(Color fromColor) {
        this.fromColor = fromColor;
    }

    public Color getToColor() {
        return toColor;
    }

    public void setToColor(Color toColor) {
        this.toColor = toColor;
    }
}
