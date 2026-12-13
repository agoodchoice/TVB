package com.etnet.ui.componets;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;

import javax.swing.Icon;

public class UnderLineLabel extends IQLabel {
    private boolean isPaintUnderLine = true;

    protected void paintComponent(Graphics g) {
        int x = 0;
        int y = 0;

        String str = this.getText();
        Font f = this.getFont();
        FontMetrics fm = g.getFontMetrics(f);
        int ascent = fm.getAscent();
        int h = fm.getHeight();

        y = (this.getHeight() - h) / 2 + ascent;

        g.setFont(f);
        g.drawString(str, x, y);

        if (isPaintUnderLine) {
            int w = g.getFontMetrics().stringWidth(str);
            y = y + 3;

            if (w > 0) {
                g.drawLine(x, y, x + w, y);
            }
        }
    }

    public boolean isPaintUnderLine() {
        return isPaintUnderLine;
    }

    public void setPaintUnderLine(boolean isPaintUnderLine) {
        this.isPaintUnderLine = isPaintUnderLine;
    }

    public UnderLineLabel() {
        super();
        // TODO Auto-generated constructor stub
    }

    public UnderLineLabel(Icon image, int horizontalAlignment) {
        super(image, horizontalAlignment);
        // TODO Auto-generated constructor stub
    }

    public UnderLineLabel(Icon image) {
        super(image);
        // TODO Auto-generated constructor stub
    }

    public UnderLineLabel(String text, Icon icon, int horizontalAlignment) {
        super(text, icon, horizontalAlignment);
        // TODO Auto-generated constructor stub
    }

    public UnderLineLabel(String text, int horizontalAlignment) {
        super(text, horizontalAlignment);
        // TODO Auto-generated constructor stub
    }

    public UnderLineLabel(String text) {
        super(text);
        // TODO Auto-generated constructor stub
    }
}
