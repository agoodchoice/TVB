package com.etnet.ui.componets;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class IQLegendPanel extends ChartPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private String[] name;
    private Color[] color;
    private int toTextGap;
    private int gap;
    private int width;
    private int height;
    private int x;
    private int chartY;
    private int strY;
    private Color bColor;
    private Color textColor;
    private Font textFont;
    private float align = IQLegendPanel.RIGHT_ALIGNMENT;
    private int needWidth;

    public IQLegendPanel() {
        this.setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        initParameter();
        drawLegend(g);
    }

    private void initParameter() {
        toTextGap = 6;
        gap = (int) Math.rint(12 * this.getRatio());
        width = (int) Math.rint(11 * this.getRatio());
        height = (int) Math.rint(11 * this.getRatio());
        x = 1;
        chartY = 0;
        strY = 0;
    }

    public void setAlign(float align) {
        this.align = align;
    }

    private void drawLegend(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        if (name == null || color == null || textFont == null) {
            super.paintComponent(g);
            return;
        }
        Font font = new Font(textFont.getFamily(), textFont.getStyle(), (int) Math.rint(textFont.getSize()
                * this.getRatio()));
        g.setFont(font);
        chartY = (int) Math.rint((this.getHeight() - this.height) / 2.0);
        strY = (int) (Math.rint((this.getHeight() - g.getFontMetrics().getHeight()) / 2) + g.getFontMetrics()
                .getAscent());
        if (align == IQLegendPanel.RIGHT_ALIGNMENT) {
            int strWidth = 0;
            for (int i = 0; i < name.length; i++) {
                strWidth = strWidth + g.getFontMetrics().stringWidth(this.name[i]);
            }
            needWidth = name.length * (width + toTextGap) + strWidth + (name.length - 1) * gap + name.length * 2;
            x = this.getWidth() - needWidth;
        }
        for (int i = 0; i < name.length; i++) {
            g.setColor(this.bColor);
            g.fillRect(x + 1, chartY + 1, width, height);
            g.setColor(this.color[i]);
            g.fillRect(x, chartY, width, height);

            x = x + 1 + this.width + toTextGap;
            g.setColor(this.textColor);
            // g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.drawString(this.name[i], x, this.strY);
            // g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            x = x + g.getFontMetrics().stringWidth(this.name[i]) + gap;
        }
    }

    public void setName(String[] name) {
        this.name = name;
    }

    public void setColor(Color[] color) {
        this.color = color;
    }

    public void setBColor(Color color) {
        bColor = color;
    }

    public void setTextColor(Color textColor) {
        this.textColor = textColor;
    }

    public void setTextFont(Font textFont) {
        this.textFont = textFont;
    }

}
