package com.etnet.newsscreen;

import java.awt.FontMetrics;
import java.awt.Graphics;

import javax.swing.JLabel;

import com.etnet.ui.ResManager;

/**
 * The Label with special border
 * 
 * @classname : MyLabel.java
 * @author : chris
 * @version :
 * @data : 2010-7-5
 */
class MyLabel extends JLabel {
    int inset = 3;
    boolean isPressed = false;

    public MyLabel() {
        super();
    }

    public void setPressed(boolean isPressed) {
        this.isPressed = isPressed;
        if (isPressed) {
            this.setBackground(ResManager.getColor("TreeBGColor"));
        } else {
            this.setBackground(ResManager.getColor("NewsBarBGColor"));
        }
    }

    public void paintComponent(Graphics g) {
        int h = this.getHeight() - 1;
        int w = this.getWidth() - 1;
        if (isPressed) {
            g.drawLine(0, inset, inset, 0);
            g.drawLine(0, inset, 0, h - inset);
            g.drawLine(0, h - inset, inset, h);
            g.drawLine(inset, h, w - inset, h);
            g.drawLine(w - inset, h, w, h - inset);
            g.drawLine(w, inset, w, h - inset);
            g.drawLine(w, inset, w - inset, 0);
            g.drawLine(w - inset, 0, inset, 0);
        }

        FontMetrics fm = this.getFontMetrics(getFont());
        int height = fm.getAscent();
        g.setFont(getFont());

        g.drawString(this.getText(), 8, h - inset);
    }
}
