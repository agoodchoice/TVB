package com.etnet.ui.singlequote;

import java.awt.Component;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


import com.etnet.ui.componets.IQLabel;

public class InlineWarrantListener extends MouseAdapter {
	IQLabel lowerStrikeName = null;
	double ratio =1.0;
	
	String underlyingCode = null; 
	String inlineCode = null;
	
	public InlineWarrantListener(IQLabel lowerStrikeName) {
		this.lowerStrikeName = lowerStrikeName;
	}
	
	public void setCode(String underlyingCode, String inlineCode) {

		
		this.underlyingCode = underlyingCode;
		this.inlineCode = inlineCode;
	}
	
	public InlineWarrantListener(IQLabel lowerStrikeName, double ratio) {
		this.lowerStrikeName = lowerStrikeName;
		this.ratio = ratio;
	}
	
    @Override
    public void mouseEntered(MouseEvent e) {
        InlineWarrantPopup popup = InlineWarrantPopup.getInstance();
        Point point = this.lowerStrikeName.getLocationOnScreen();
        int popupX = (int)point.getX();
        int pointY = (int)point.getY();
        Rectangle rect = this.lowerStrikeName.getBounds();
        int popupY = (int)(pointY+rect.getHeight());
//        popup.setParameters(underlyingCodeNominal, upperStrike, lowerStrike, strikeDistanceToRangeRate,
//                            isInTheRange);
        // popup.setVisible(true);
//        System.err.println("... mouseEntered() Event...  underlyingCode=" + underlyingCode
//        		+"\t inlineCode=" + inlineCode);
        
        popup.active(underlyingCode, inlineCode);
        popup.show(null, popupX, popupY);
    }

    @Override
    public void mouseExited(MouseEvent e) {

    	
    	//PlatformUI.getWorkbench().getDisplay().getCursorLocation();
    	Point mousePoint = java.awt.MouseInfo.getPointerInfo().getLocation();
        if (!isInPopupArea(mousePoint.x, mousePoint.y)) {
            InlineWarrantPopup.getInstance().setVisible(false);
            
            // InlineWarrantPopup.getInstance().setVisible(false);
            InlineWarrantPopup.getInstance().inactive();
        	String underlyingCode = null; 
        	String inlineCode = null;
        	
        	if(this.lowerStrikeName != null && this.lowerStrikeName.getParent() != null ) {
        		this.lowerStrikeName.getParent().invalidate();
        		this.lowerStrikeName.getParent().repaint();
        	}
        }
        
    }

    private boolean isInPopupArea(int x, int y) {
    	
    	if(this.lowerStrikeName != null && this.lowerStrikeName.getParent() != null 
    			&& this.lowerStrikeName.isShowing()) {
    		Component p =this.lowerStrikeName.getParent();
    		
    		int leftTopPointX = (int) p.getLocationOnScreen().getX();
    		int rightBottomPointX = (int) (p.getLocationOnScreen().getX() + p.getWidth());
    		int topY = (int) p.getLocationOnScreen().getY();
    		int bottomY = (int) (p.getLocationOnScreen().getY() + p.getHeight());
            if (x > leftTopPointX && x < rightBottomPointX && y > topY && y < bottomY) {
                return true;
            }
    	}
    	
    	return false;
    }
//        if(upperStrikeNameLabel.isShowing()&&lowerStrikeValue.isShowing()){
//            int leftTopPointX = (int) upperStrikeNameLabel.getLocationOnScreen().getX();
//            int rightBottomPointX = (int) (lowerStrikeValue.getLocationOnScreen().getX() + lowerStrikeValue.getWidth());
//            int topY = (int) upperStrikeNameLabel.getLocationOnScreen().getY();
//            int bottomY = (int) (lowerStrikeValue.getLocationOnScreen().getY() + lowerStrikeValue.getHeight());
//            
//            if (x > leftTopPointX && x < rightBottomPointX && y > topY && y < bottomY) {
//                return true;
//            }
//        }
//        return false;
    
    
    
}