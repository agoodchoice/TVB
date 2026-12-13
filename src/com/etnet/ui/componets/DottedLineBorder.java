package com.etnet.ui.componets;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Stroke;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.LineBorder;

public class DottedLineBorder extends LineBorder {
    public DottedLineBorder(Color color) {
        super(color);
    }

    public DottedLineBorder(Color color, int thickness, boolean roundedCorners) {
        super(color, thickness, roundedCorners);
    }

    public DottedLineBorder(Color color, int thickness) {
        super(color, thickness);
    }

    static Stroke dash = new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 3.5f,
            new float[] { 5, 2, }, 0f);

    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        // Color oldColor = g.getColor();
        // int i;

        Graphics2D g2d = (Graphics2D) g;
        Stroke oldStoke = g2d.getStroke();
        g2d.setStroke(dash);
        super.paintBorder(c, g2d, x, y, width, height);
        g2d.setStroke(oldStoke);

        // / PENDING(klobad) How/should do we support Roundtangles?
        // g.setColor(lineColor);
        // g.
        // for (i = 0; i < thickness; i++) {
        // Stroke dash = new BasicStroke(2.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 3.5f, new float[] {
        // 15, 10, }, 0f);
        // g2d.setStroke(dash);
        // g2d.drawRect(x + i, y + i, width - i - i - 1, height - i - i - 1);
        // g2d.setStroke(s);
        // }
        // g.setColor(oldColor);
    }

    public static void main(String[] args) {
        JPanel p = new JPanel() {
            public void paint(Graphics gr) {
                Graphics2D g = (Graphics2D) gr;
                g.setBackground(Color.black);
                g.clearRect(0, 0, getWidth(), getHeight());
                Stroke dash = new BasicStroke(1f, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_ROUND, 3.5f, new float[] {
                        10, 9, }, 0f);
                g.setStroke(dash);
                g.setColor(Color.yellow);
                g.drawRect(20, 20, getWidth() - 40, getHeight() - 40);
                g.dispose();
            }
        };
        JFrame f = new JFrame("Dash Test");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setContentPane(p);
        p.setPreferredSize(new Dimension(400, 300));
        f.pack();
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }
}
