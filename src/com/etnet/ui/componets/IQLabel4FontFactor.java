package com.etnet.ui.componets;

import javax.swing.Icon;

import info.clearthought.layout.TableLayout;

public class IQLabel4FontFactor extends IQLabel implements AutoFontFactor {

    public int getCurrFontSzie() {
    	int currFontSzie = 0;
    	if(this.getBaseFont() != null) {
    		currFontSzie = (int) Math.rint(this.getBaseFont().getSize() * TableLayout.ratio);
    	
	        if ((maxRation != null &&  TableLayout.ratio < maxRation)
	                && (minRation != null &&  TableLayout.ratio > minRation)
	                && (autoFactor != null && autoFactor < 1.0D && autoFactor > -1.0D)) {
	            currFontSzie = (int) (baseFont.getSize() + autoFactor);
	        }
    	}
    	

    	return currFontSzie;
    }
    
    public IQLabel4FontFactor(String text, Icon icon, int horizontalAlignment) {
        super(text, icon, horizontalAlignment);
    }

    public IQLabel4FontFactor(String text, int horizontalAlignment) {
        super(text, horizontalAlignment);
    }

    public IQLabel4FontFactor(String text) {
        super(text);
    }

    public IQLabel4FontFactor(Icon image, int horizontalAlignment) {
        super(image, horizontalAlignment);
    }

    public IQLabel4FontFactor(Icon image) {
        super(image);
    }

    public IQLabel4FontFactor() {
        super();
    }

    public Double getAutoFactor() {
        // TODO Auto-generated method stub
        return autoFactor;
    }

    public Double getMaxRation() {
        // TODO Auto-generated method stub
        return maxRation;
    }

    public Double getMinRation() {
        // TODO Auto-generated method stub
        return minRation;
    }

}
