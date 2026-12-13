package com.etnet.ui.componets;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Insets;

import javax.swing.Icon;
import javax.swing.ImageIcon;

import info.clearthought.layout.TableLayout;



public class IQLabel_Extend  extends IQLabel {
    
   // ImageIcon image = new ImageIcon();
    ImageIcon baseImage;
    double previousRatio = 0; 
    public IQLabel_Extend(String text) {
        super(text);
    }
    
    public IQLabel_Extend() {
        super();
    }
    
    public IQLabel_Extend(Icon image) {
        super(image);
    }

    public void paint(Graphics g){
    	double ratio = TableLayout.isMIQ()? TableLayout.miqRatio:TableLayout.ratio;
    	
        if (baseImage != null && previousRatio != ratio) {
        	previousRatio = ratio;
        	Image image =baseImage.getImage().getScaledInstance(Math.max((int) (baseImage.getIconWidth() * ratio), 1),
                    Math.max((int) (baseImage.getIconHeight() * ratio), 1), Image.SCALE_DEFAULT);
                    
        	this.setIcon(new ImageIcon(image));
        }
        
    	super.paint(g);
   	}
    
    public Dimension getPreferredSize_bak() {
        if (this.getGraphics() != null) {
            Font baseFont = this.getBaseFont();
            if(baseFont != null){
                int fontSize = (int) Math.rint(baseFont.getSize() * TableLayout.ratio);
                Font font = new Font(baseFont.getName(), baseFont.getStyle(), fontSize);
                int x = this.getGraphics().getFontMetrics(font).stringWidth(this.getText());
                int y = super.getPreferredSize().height;
                return new Dimension(x, y);
            }
        }
    	//System.err.println("Setp 01: font=" +  this.getFont().getSize());
    	int fontSize = (int) Math.rint(baseFont.getSize() * TableLayout.ratio);
    	Font font = new Font(baseFont.getName(), baseFont.getStyle(), fontSize);
    	this.setFont(font);
    //	System.err.println("Setp 02: font=" +  this.getFont().getSize() + "\t TableLayout.ratio=" + TableLayout.ratio);
    	
        return super.getPreferredSize();
    }
    
    public void setImage(ImageIcon imageIcon) {
        baseImage = imageIcon;
        this.setIcon(imageIcon);
        this.repaint();
    }
    
    public Dimension getPreferredSize() {
        if (this.getGraphics() != null) {
            Font baseFont = this.getBaseFont();
            
            
            int iconWidth  = 0;
            int iconHeight = 0;
            
            double ratio = TableLayout.isMIQ()? TableLayout.miqRatio:TableLayout.ratio;

            Icon icon = (this.isEnabled()) ? this.getIcon() : this.getDisabledIcon();
            if (baseImage != null) {
            	icon= baseImage;
            }

            if(icon != null){
            	int gap = this.getIconTextGap();
	        	iconWidth  = (int)((icon.getIconWidth() + gap) *  ratio);
	        	iconHeight =  (int)(icon.getIconHeight() *  ratio);
	            
	            Insets insets = this.getInsets();
	            int dx = (int)((insets.left + insets.right) * ratio + 0.5);
	            int dy = (int)((insets.top + insets.bottom) * ratio + 0.5);
	            
	            iconWidth += dx;
	            iconHeight += dy;
            }
            
            int fontwidth = 0;
            int fontHeight = 0;
            
            if(baseFont != null){
                int fontSize = (int) Math.rint(baseFont.getSize() * ratio);
                Font font = new Font(baseFont.getName(), baseFont.getStyle(), fontSize);
                if(this.getText() != null){
	                fontwidth = this.getGraphics().getFontMetrics(font).stringWidth(this.getText());
	                fontHeight = (int)(super.getPreferredSize().height * ratio);
                }
            }
            
           
            return new Dimension(fontwidth + iconWidth, fontHeight > iconHeight ?  fontHeight :iconHeight);
        }
    	
        
        return super.getPreferredSize();
    }
    
}
