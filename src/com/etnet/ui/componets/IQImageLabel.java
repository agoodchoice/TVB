package com.etnet.ui.componets;

import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;

import javax.swing.ImageIcon;

public class IQImageLabel extends IQLabel {
    public IQImageLabel() {
    }

    ImageIcon image = new ImageIcon();
    ImageIcon baseImage;

    double ratio = 1.0;
    double xRatio = 1.0;
    double yRatio = 1.0;
    double imageRatio = 1.0;
    private boolean displayIconAndText = false;
    private boolean imageDigitalResize = false;

    public double getXratio() {
        return xRatio;
    }

    public void setXratio(double xratio) {
        this.xRatio = xratio;
    }

    public double getYratio() {
        return yRatio;
    }

    public void setYratio(double yratio) {
        this.yRatio = yratio;
    }

    public double getRatio() {
        return ratio;
    }

    public void setRatio(double ratio) {
        this.ratio = ratio;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (baseImage != null && !displayIconAndText && !imageDigitalResize) {
            
            // Graphics2D g2d = (Graphics2D) g;
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            g2d.scale(xRatio, yRatio);
            baseImage.paintIcon(this, g2d, 0, 0);
            g2d.scale(1.0 / xRatio, 1.0 / yRatio);
            g2d.setPaintMode();
            g2d.dispose();
            
        } else if (baseImage != null  && (displayIconAndText || imageDigitalResize)) {
            
//        	Font font = new Font(this.baseFont.getFamily(), this.baseFont.getStyle(), (int) Math.rint(this.baseFont.getSize() * ratio));
//            this.setFont(font);
        	// We only handle ratio =1.0. 1.5. 2.0
        	double tempRatio = this.ratio;
        	if(tempRatio < 1.5){
        		tempRatio = 1.0;
        	}else if(tempRatio <2.0){
        		tempRatio = 1.5;
        	}else{
        		tempRatio = 2.0;
        	}
        	
        	if(tempRatio != this.imageRatio ){
	        	Image image = this.baseImage.getImage()
	                    .getScaledInstance(Math.max((int) (baseImage.getIconWidth() * tempRatio), 1),
	                            Math.max((int) (baseImage.getIconHeight() * tempRatio), 1),
	                            Image.SCALE_DEFAULT);
	        	
	        	ImageIcon newImage = new ImageIcon(image);
	            super.setIcon(newImage); 
                this.imageRatio = tempRatio;
        	}
            super.paintComponent(g);
        } else {
        	super.paintComponent(g);
        }
    }

    public void setImageFile(String fileName) {
        baseImage = new ImageIcon(this.getClass().getClassLoader().getResource(fileName));
    }

    public void setImage(ImageIcon imageIcon) {
        this.imageRatio = 1.0;
        
        baseImage = imageIcon;
        super.setIcon(baseImage);
        this.repaint();
    }

    public void setIcon(ImageIcon imageIcon) {
        this.setImage(imageIcon);
    }

    public ImageIcon getBaseImage() {
        return baseImage;
    }

    public boolean isDisplayIconAndText() {
        return displayIconAndText;
    }

    public void setDisplayIconAndText(boolean displayIconAndText) {
        this.displayIconAndText = displayIconAndText;
    }
    
    public void setImageDigitalResize(boolean imageDigitalResize) {
        this.imageDigitalResize = imageDigitalResize;
    }
    
    public boolean isImageDigitalResize() {
        return imageDigitalResize;
    }
    
    
}
