package com.etnet.ui.componets;

import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;

import javax.swing.Icon;
import javax.swing.ImageIcon;

import com.etnet.ui.chart.commchart.panel.ResizeInterface;

import info.clearthought.layout.TableLayout;

//implements Icon,ImageIcon
public class ResizableIcon extends ImageIcon implements ResizeInterface {
     private double ratio = 1.0;
     private int gap = 0;
     
	 public void setRatio(double ratio, double xRatio, double yRatio) {
		 this.ratio = ratio;

	 }
	 
	 public void setRatio(double ratio){
		 this.ratio = ratio;
	 }
	 
	 public ResizableIcon (Image image){
		 super(image);
	 }

    
     public int getIconHeight() {
    	 

         return (int)(super.getIconHeight() * ratio);
         
         
     }

     public int getIconWidth() {
         return (int)(super.getIconWidth() * ratio);
     }
     
	public void paintIcon(Component c, Graphics g, int x, int y) {
		
		int resizeWidth = (int) (this.getIconWidth() );
        int resizeHeight = (int) (this.getIconHeight());
		//        System.err.println("--------------ResizableIcon..this.ratio=" + this.ratio
		//        		+"\t  resizeHeight=" + resizeHeight
		//        		+"\t this.getIconHeight()=" + this.getIconHeight()
		//        		+"\t --TableLayout.ratio=" + TableLayout.ratio);
        
        ImageIcon imageIcon = new ImageIcon();
        imageIcon.setImage(this.getImage().getScaledInstance(resizeWidth, resizeHeight, Image.SCALE_SMOOTH));
        
        Graphics2D g2d = (Graphics2D) g;
        g2d.drawImage(imageIcon.getImage(), x, y, null);
        
	}
}
