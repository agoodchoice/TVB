package com.etnet.ui.chart.color.my;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.ListCellRenderer;

public class ColorComboBox2 extends JComboBox {
    /**
	 * 
	 */
    private static final long serialVersionUID = 1L;
    private static final int WIDTH = 100;
    private static final int HEIGHT = 25;
    String[] s = { "red", "black", "blue", "cyan", "green" };
    Color[] colors = new Color[] { Color.red, Color.BLACK, Color.BLUE, Color.cyan, Color.green };
    ImageIcon[] icons = new ImageIcon[5];

    public ColorComboBox2(boolean isLine) {
        super();
        int gap = 2;
        double h = 16;
        if (h >= HEIGHT) {
            h = HEIGHT - 4;
        }
        for (int i = 0; i < colors.length; i++) {
            // icons[i] = new ImageIcon( "c:\\img\\Image" + (i + 1) + ".jpg");
            BufferedImage bi = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = (Graphics2D) bi.getGraphics();
            g2.setBackground(Color.WHITE);
            g2.clearRect(0, 0, WIDTH, HEIGHT);
            g2.setColor(colors[i]);

            Rectangle2D rect = null;
            if (isLine) {
                rect = new Rectangle2D.Double(gap, HEIGHT / 2.0, WIDTH, 3);
            } else {
                rect = new Rectangle2D.Double(gap, HEIGHT / 2.0 - h / 2, WIDTH, h);
            }
            g2.fill(rect);
            g2.dispose();
            bi.flush();
            icons[i] = new ImageIcon(bi);
        }
        ComboBoxModel mode = new AModel();
        this.setModel(mode);

        this.setRenderer(new ACellRenderer());
        this.setMaximumRowCount(3);
    }

    class AModel extends DefaultComboBoxModel {
        /**
		 * 
		 */
        private static final long serialVersionUID = 1L;

        AModel() {
            for (int i = 0; i < s.length; i++) {
                ColorItemObj obj = new ColorItemObj(s[i], icons[i], colors[i]);
                addElement(obj);
            }
        }
    }
}

class ACellRenderer extends JLabel implements ListCellRenderer {
    /**
	 * 
	 */
    private static final long serialVersionUID = 1L;

    ACellRenderer() {
        setOpaque(true);
    }

    public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected,
            boolean cellHasFocus) {
        if (value != null) {
            // setText(((ItemObj) value).name);
            setIcon(((ColorItemObj) value).getIcon());
        }

        if (isSelected) {
            setBackground(list.getSelectionBackground());
            setForeground(list.getSelectionForeground());
        } else {
            setBackground(list.getBackground());
            setForeground(list.getForeground());
        }

        return this;
    }
}
