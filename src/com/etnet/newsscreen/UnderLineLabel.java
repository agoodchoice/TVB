package com.etnet.newsscreen;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;

import javax.swing.JLabel;

import com.etnet.client.IQController;

public class UnderLineLabel extends JLabel {
    boolean needUnderLine = true;
    double autoResizeRatio = IQController.monitorRatio;

    public UnderLineLabel() {
        super();
    }

    public UnderLineLabel(String string) {
        super(string);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int x = 0;
        int y = 0;

        String str = this.getText();
        Font f = this.getFont();
        FontMetrics fm = g.getFontMetrics(f);
        int ascent = fm.getAscent();
        int h = fm.getHeight();

        y = (this.getHeight() - h) / 2 + ascent;

        g.setFont(f);

        int w = g.getFontMetrics().stringWidth(str);
        y = y + 3;
        Color color = this.getForeground();
        g.setColor(color);
        if (w > 0 && needUnderLine) {
        	if(autoResizeRatio==1){
        		g.drawLine(x, y - 1, x + w, y - 1);
        	}else{
        		g.drawLine(x, y - 0, x + w, y - 0);
        		
        	}
        }
    }

    public void setNeedUnder(boolean needUnderLine) {
        this.needUnderLine = needUnderLine;
        repaint();
    }
}
