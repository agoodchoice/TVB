package com.etnet.ui.chart.color.my;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JColorChooser;

import com.etnet.client.IQController;

public class ColorButton extends JButton {
    private Color color;
    /**
	 * 
	 */
    private static final long serialVersionUID = 1L;
    private int WIDTH = 88;
    private int HEIGHT = 12;
    private boolean line = false;
    double autoResizeRatio = IQController.monitorRatio;

    public ColorButton(boolean isLine, int width, int height) {
        super();
        line = isLine;
        this.setPreferredSize(new Dimension(width, height));
        this.setSize(new Dimension(width, height));
        this.setMaximumSize(new Dimension(width, height));
        this.setMinimumSize(new Dimension(width, height));
        WIDTH = width - 12;
        HEIGHT = height - 8;
        this.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Color selectedColor = JColorChooser.showDialog(null, "Colors", null);
                if (selectedColor != null) {
                    setSelectedColor(selectedColor);
                }
            }
        });
        // this.setContentAreaFilled(false);
        this.setIcon(paintIcon(Color.GRAY));
        this.repaint();
    }

    public ColorButton() {
        super();
        this.setPreferredSize(new Dimension(100, 20));
        this.setSize(new Dimension(100, 20));
        this.setMaximumSize(new Dimension(100, 20));
        this.setMinimumSize(new Dimension(100, 20));
        this.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            	Color initialColor = ColorButton.this.color;
            	Color selectedColor = JColorChooser.showDialog(null, "Colors", initialColor);
                if (selectedColor != null) {
                    setSelectedColor(selectedColor);
                }
            }
        });
        // this.setContentAreaFilled(false);
        this.setIcon(paintIcon(Color.GRAY));
        this.repaint();
    }

    public Color getSelectedColor() {
        return color;
    }

    public void setSelectedColor(Color colors) {
        this.setIcon(paintIcon(colors));
        this.repaint();
        this.color = colors;
    }

    public ImageIcon paintIcon(Color color) {

        //BufferedImage bi = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
        BufferedImage bi = new BufferedImage((int)(WIDTH*autoResizeRatio), (int)(HEIGHT*autoResizeRatio), BufferedImage.TYPE_INT_ARGB);

        Graphics2D g2 = (Graphics2D) bi.getGraphics();
        g2.setBackground(new Color(0, 0, 0, 0));
        g2.clearRect(0, 0, (int)(WIDTH*autoResizeRatio), (int)(HEIGHT*autoResizeRatio));
       
        g2.setColor(color);

        if (line) {
//          g2.draw(new Line2D.Double(0, (HEIGHT / 2), (WIDTH - 17), (HEIGHT / 2)));
            g2.draw(new Line2D.Double(0, (HEIGHT / 2)*autoResizeRatio, (WIDTH - 17)*autoResizeRatio, (HEIGHT / 2)*autoResizeRatio));
        } else {
//            g2.fillRect(0, 0, (int)((WIDTH - 17)), (int)(HEIGHT));
            g2.fillRect(0, 0, (int)((WIDTH - 17)*autoResizeRatio), (int)(HEIGHT*autoResizeRatio));
            g2.setColor(Color.BLACK);
//            g2.draw3DRect(0, 0, (int)((WIDTH - 17)), (int)((HEIGHT - 1)), true);
            g2.draw3DRect(0, 0, (int)((WIDTH - 17)*autoResizeRatio), (int)((HEIGHT - 1)*autoResizeRatio), true);
        }

        g2.setColor(Color.BLACK);
        //g2.draw(new Line2D.Double((WIDTH - 12), 0, (WIDTH - 12), HEIGHT));
        g2.draw(new Line2D.Double((WIDTH - 12)*autoResizeRatio, 0, (WIDTH - 12)*autoResizeRatio, HEIGHT*autoResizeRatio));

        Polygon filledPolygon = new Polygon();
//        filledPolygon.addPoint((int)((WIDTH - 8)), (int)(1));
//        filledPolygon.addPoint((int)((WIDTH - 2)), (int)(1));
//        filledPolygon.addPoint((int)((WIDTH - 5)), (int)((HEIGHT - 2)));
        filledPolygon.addPoint((int)((WIDTH - 8)*autoResizeRatio), (int)(1));
        filledPolygon.addPoint((int)((WIDTH - 2)*autoResizeRatio), (int)(1));
        filledPolygon.addPoint((int)((WIDTH - 5)*autoResizeRatio), (int)((HEIGHT - 2)*autoResizeRatio));
        
        g2.fill(filledPolygon);
        g2.drawPolygon(filledPolygon);
        g2.dispose();
        bi.flush();
        return new ImageIcon(bi);
    }
}
