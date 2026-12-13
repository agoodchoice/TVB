package com.etnet.ui.chart.commchart.panel.composite.bean;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Stroke;

import org.jfree.chart.annotations.BaseXYAnnotation;

public class EditorToolInfo {

    private Color fgColor;
    private Color bgColor;
    private Font font;
    private boolean isOpaque = true;
    
	// Stroke..
    private int lineStyle = 1;
    private int linewidth = 1;
    
	private double value = 0.0d;
	private String showText = null;

	private Stroke stroke = new BasicStroke(1.5f);
    
    // restore the anno properties to config.
    BaseXYAnnotation anno = null;
    int dp = -1;
    
    public void setDp(int dp) {
    	this.dp = dp;
    }
    
    public int getDp() {
    	return this.dp;
    }
    
    public EditorToolInfo copy(){
    	EditorToolInfo newCopy = new EditorToolInfo();
    	newCopy.fgColor = this.fgColor;
    	newCopy.bgColor = this.bgColor;
    	newCopy.font = this.font;

    	newCopy.isOpaque = this.isOpaque;
    	newCopy.lineStyle = this.lineStyle;
    	newCopy.linewidth = this.linewidth;

    	
    	newCopy.value = this.value;
    	newCopy.showText = this.showText;
    	newCopy.stroke = this.stroke;
    	
    	newCopy.anno = this.anno;
    	newCopy.dp = this.dp;
    	
    	return newCopy;
    }
    public String getShowText() {
		return showText;
	}

	public void setShowText(String showText) {
		this.showText = showText;
	}
	
    public BaseXYAnnotation getAnno() {
		return anno;
	}

	public void setAnno(BaseXYAnnotation anno) {
		this.anno = anno;
	}

	public int getLineStyle() {
		return lineStyle;
	}

	public void setLineStyle(int lineStyle) {
		this.lineStyle = lineStyle;
	}

	public int getLinewidth() {
		return linewidth;
	}

	public void setLinewidth(int linewidth) {
		this.linewidth = linewidth;
	}

	public double getValue() {
		return value;
	}

	public void setValue(double value) {
		this.value = value;
	}

	public Stroke getStoke() {
		return stroke;
	}

	public void setStoke(Stroke stoke) {
		this.stroke = stoke;
	}


    
    public Color getFgColor() {
        return fgColor;
    }

    public void setFgColor(Color fgColor) {
        this.fgColor = fgColor;
    }

    public Color getBgColor() {
        return bgColor;
    }

    public void setBgColor(Color bgColor) {
        this.bgColor = bgColor;
    }

    public Font getFont() {
        return font;
    }

    public void setFont(Font font) {
        this.font = font;
    }

    public boolean isOpaque() {
        return isOpaque;
    }

    public void setOpaque(boolean isOpaque) {
        this.isOpaque = isOpaque;
    }
}
