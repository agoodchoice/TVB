package com.etnet.ui.componets;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.border.AbstractBorder;

public class RectBorder extends AbstractBorder {
    boolean left;
    boolean right;
    boolean top;
    boolean bottom;
    boolean isdot;
    Color lineColor = Color.black;
    int sumLine;

    public RectBorder(Color lineColor, int sumLine, boolean left, boolean right, boolean top, boolean bottom) {
        this.left = left;
        this.right = right;
        this.top = top;
        this.bottom = bottom;
        this.lineColor = lineColor;
        this.sumLine = sumLine;
    }

    public RectBorder(Color lineColor, int sumLine, boolean left, boolean right, boolean top, boolean bottom,
            boolean dot) {
        this.left = left;
        this.right = right;
        this.top = top;
        this.bottom = bottom;
        this.lineColor = lineColor;
        this.sumLine = sumLine;
        this.isdot = dot;
    }

    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        if (left) {
            g.setColor(lineColor);
            for (int i = 0; i < sumLine; i++) {
                // g.drawLine(0, 0, 0, height-1);
                // g.drawLine(1, 0, 1, height - 1);
                // g.drawLine(2, 0, 2, height - 1);
                if (isdot) {
                    float[] dash1 = { 3.0f };

                    Graphics2D gw = (Graphics2D) g;
                    gw
                            .setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 3.0f, dash1,
                                    0.0f));
                    gw.drawLine(i, 0, i, height - 1);
                } else
                    g.drawLine(i, 0, i, height - 1);
            }
            // g.fillRect(0,0,2,height-1);

        }
        if (right) {

            g.setColor(lineColor);
            for (int i = -1; i < sumLine - 1; i++) {
                // g.drawLine(width - 1, 0, width - 1, height-1);
                // g.drawLine(width , 0, width , height-1);
                // g.drawLine(width + 1, 0, width + 1 , height-1);
                if (isdot) {
                    float[] dash1 = { 3.0f };

                    Graphics2D gw = (Graphics2D) g;
                    gw
                            .setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 3.0f, dash1,
                                    0.0f));
                    gw.drawLine(width + i, 0, width + i, height - 1);
                } else
                    g.drawLine(width + i, 0, width + i, height - 1);
            }

            // g.fillRect(width-1 ,0,2,height);
            // g.setColor(iqc.getColor("TitleBarColor"));

        }
        if (top) {
            g.setColor(lineColor);
            for (int i = 0; i < sumLine; i++) {
                // g.drawLine(0, 0, width - 1, 0);
                // g.drawLine(0, 1, width -1, 1);
                // g.drawLine(0, 2, width -1, 2);
                if (isdot) {
                    float[] dash1 = { 3.0f };
                    Graphics2D gw = (Graphics2D) g;
                    gw
                            .setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 3.0f, dash1,
                                    0.0f));
                    gw.drawLine(0, i, width - 1, i);
                } else
                    g.drawLine(0, i, width - 1, i);
            }

            // g.fillRect(0,0,width-1,2);
            // g.setColor(iqc.getColor("TitleBarColor"));
        }
        if (bottom) {

            g.setColor(lineColor);
            for (int i = -1; i < sumLine - 1; i++) {
                // g.drawLine(0, height-1, width - 1, height - 1);
                // g.drawLine(0, height, width - 1, height);
                // g.drawLine(0, height+1, width - 1, height+1);
                if (isdot) {
                    float[] dash1 = { 3.0f };
                    Graphics2D gw = (Graphics2D) g;
                    gw
                            .setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 3.0f, dash1,
                                    0.0f));
                    gw.drawLine(0, height + i, width - 1, height + i);
                } else
                    g.drawLine(0, height + i, width - 1, height + i);
            }
            // g.fillRect(0,height-1,width-1,2);
            // g.setColor(iqc.getColor("TitleBarColor"));
        }
    }

}
