package com.etnet.ui.componets;

import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class IQLineLabel extends IQLabel {
    @Override
    protected void paintComponent(Graphics g) {
    	super.paintComponent(g);
    	
    	Graphics2D g2d = (Graphics2D)g;
    	
        BasicStroke bs=new BasicStroke(getHeight());
        g2d.setStroke(bs);
        
        g2d.setColor(this.getBackground());
        
        g2d.drawLine(0, getHeight() / 2, getWidth() * 10, getHeight() / 2);
        
        g2d.dispose();
    }	
}