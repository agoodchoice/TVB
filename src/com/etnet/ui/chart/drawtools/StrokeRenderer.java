/**
 * 
 */
package com.etnet.ui.chart.drawtools;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Stroke;
import java.awt.geom.Line2D;

import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.ListCellRenderer;

/**
 * @author Shine
 */
public class StrokeRenderer extends JComponent implements ListCellRenderer {
    private static final long serialVersionUID = -453559587721689801L;

    private Stroke stroke;

    public StrokeRenderer() {
        setPreferredSize(new Dimension(35, 18));
    }

    public Stroke getStroke() {
        return this.stroke;
    }

    public void setStroke(final Stroke stroke) {
        this.stroke = stroke;
        repaint();
    }

    public void paintComponent(final Graphics g) {
        if (this.stroke != null) {
            final Graphics2D g2 = (Graphics2D) g;

            final Dimension size = getSize();
            g2.setPaint(this.getBackground());
            g2.fillRect(0, 0, size.width, size.height);
            final Insets insets = getInsets();
            final double xx = insets.left;
            final double yy = insets.top;
            final double ww = size.getWidth() - insets.left - insets.right;
            final double hh = size.getHeight() - insets.top - insets.bottom;
            final Line2D line = new Line2D.Double(xx + 3, yy + hh / 2, xx + ww - 6, yy + hh / 2);
            g2.setPaint(this.getForeground());
            g2.setStroke(this.stroke);
            g2.draw(line);
        }

    }

    public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected,
            boolean cellHasFocus) {
        if (isSelected) {
            setBackground(list.getSelectionBackground());
            setForeground(list.getSelectionForeground());
        } else {
            setBackground(list.getBackground());
            setForeground(list.getForeground());
        }
        if (value instanceof Stroke) {
            setStroke((Stroke) value);
        } else {
            setStroke(null);
        }
        return this;
    }

}
