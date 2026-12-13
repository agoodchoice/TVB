package com.etnet.ui.chart.color.my;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.Line2D;

import javax.swing.JButton;

public class ColorButton2 extends JButton {

    public ColorButton2() {
        setPreferredSize(new Dimension(120, 18));
    }

    /**
	 * 
	 */
    private static final long serialVersionUID = 1L;

    @Override
    public void paintComponent(Graphics g) {
        int width = this.getWidth();
        int height = this.getHeight();
        Graphics2D g2 = (Graphics2D) g;
        g2.setBackground(new Color(0, 0, 0, 0));
        g2.clearRect(0, 0, width, height);
        g2.setColor(Color.RED);
        g2.fillRect(0, 0, width * 4 / 5, height);
        g2.setColor(Color.BLACK);
        g2.draw3DRect(0, 0, width * 4 / 5, height - 1, true);
        g2.setColor(Color.BLACK);
        g2.draw(new Line2D.Double(width * 4 / 5 + 5, 0, width * 4 / 5 + 5, height));

        Polygon filledPolygon = new Polygon();
        filledPolygon.addPoint(width * 4 / 5 + 10, 1);
        filledPolygon.addPoint(width * 4 / 5 + 16, 1);
        filledPolygon.addPoint(width * 4 / 5 + 13, height - 1);
        // g.setColor(color);
        g2.fill(filledPolygon);
        g2.drawPolygon(filledPolygon);
        g2.dispose();
    }
}
