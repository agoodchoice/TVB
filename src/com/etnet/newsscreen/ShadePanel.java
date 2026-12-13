package com.etnet.newsscreen;

/**
 * 
 * @classname : ShadePanel.java
 * @author : chris
 * @version :
 * @data : 2010-8-12
 */
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

import javax.swing.JFrame;
import javax.swing.JPanel;

import com.etnet.client.IQController;
import com.sun.media.sound.AutoConnectSequencer;

public class ShadePanel extends JPanel {

    private Color topColor;
    private Color bottomColor;
    static double autoResizeRatio = IQController.monitorRatio;

    public ShadePanel() {
        this.topColor = Color.white;
        this.bottomColor = Color.black;
    }

    public ShadePanel(Color topColor, Color bottomColor) {
        this.topColor = topColor;
        this.bottomColor = bottomColor;
    }

    public void paintComponent(Graphics g) {
        Graphics2D g2D = (Graphics2D) g;
        float width = this.getWidth();
        float height = this.getHeight();
        GradientPaint g1 = new GradientPaint(0, 0, topColor, 0, height, bottomColor, false);
        Rectangle2D.Float rect1 = new Rectangle2D.Float(0, 0, width, height);
        g2D.setPaint(g1);
        g2D.fill(rect1);
    }

    public void setTopColor(Color topColor) {
        this.topColor = topColor;
    }

    public void setBottomColor(Color bottomColor) {
        this.bottomColor = bottomColor;
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame();
        ShadePanel sp = new ShadePanel(new Color(255, 255, 255), new Color(200, 220, 250));
        sp.setPreferredSize(new Dimension(200,200));
        frame.getContentPane().add(sp);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 300);
        frame.setVisible(true);
    }
}
