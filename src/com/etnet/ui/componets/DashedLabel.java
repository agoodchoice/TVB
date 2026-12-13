package com.etnet.ui.componets;

import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;

import javax.swing.JLabel;

public class DashedLabel extends JLabel {
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;

        int w = this.getSize().width;
        int h = this.getSize().height;
        int block = 1;
        int y = (h - block) / 2;

        float dash1[] = { 2.0f };
        BasicStroke bs = new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash1, 0.0f);
        g2d.setStroke(bs);
        Line2D line = new Line2D.Float(0, y, w, y);
        g2d.setColor(this.getForeground());
        g2d.draw(line);
    }
}
