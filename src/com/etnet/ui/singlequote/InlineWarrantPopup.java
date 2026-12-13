package com.etnet.ui.singlequote;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JPopupMenu;

import com.etnet.commandcontroller.CommandController;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.formatter.FormatterFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;

public class InlineWarrantPopup extends JPopupMenu {

    private static InlineWarrantPopup instance;

    private Double underlyingCodeNominal;
    private Double upperStrike;
    private Double lowerStrike;
    private Double strikeDistanceToRangeRate;
    private String isInTheRange;
    
    private String strikeDistanceToRangeRateStr = "";
    private String inTheRangeStr = "";

    
    private String nominalStr;
    private String upperStrikeStr;
    private String lowerStrikeStr;

    private Color blueColor;
    private Color orangeColor;
    private Color lightOrangeColor;
    private Color backGroundColor;
    private Color textColorInBox;
    private Color brokenLineColor;
    private Color xYAxisColor;

    private Font numberLegendFont;
    private Font inRangeChiTextFont;
    private Font inRangeNumberFont;


   InlineWarrantScreen screen = null;

    
    public void setVisible(boolean b) {
    	super.setVisible(b);
    	if(!b) {
    		this.inactive();
    		// System.err.println("------this.inactive() is called.....");
    	}
	}
	
    private InlineWarrantPopup() {
    	
        this.setPreferredSize(new Dimension(316, 130) );  // 4K screen later 
        setColor();
        setFont();
        setText();
        
        screen = new InlineWarrantScreen();
        
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                InlineWarrantPopup.this.setVisible(false);
                InlineWarrantPopup.this.inactive();
            }
        });
        
    }
    
    
    
    public static InlineWarrantPopup getInstance() {
    	//double ratio = 1.0;
        if (instance == null) {
            instance = new InlineWarrantPopup();
        }
        return instance;
    }
    

    
    public void active(String underlyingCode, String inlineCode) {
    	this.clearData();

    	screen.inactive();

    	screen.setCode(underlyingCode, inlineCode);
    	screen.active(this);
    }
    
//    public void setCode(String underlyingCode, String inlineCode) {
//    	this.inactive();
//    	screen.setCode(underlyingCode, inlineCode);
//    }
    
    public void inactive() {
    	this.clearData();
    	this.repaint();
    	screen.inactive();
    	//screen.setCode(null, null);
    }
    
    public void setParameters(Double underlyingCodeNominal, Double upperStrike, Double lowerStrike,
            Double strikeDistanceToRangeRate, String isInTheRange) {
        this.underlyingCodeNominal = underlyingCodeNominal;
        this.upperStrike = upperStrike;
        this.lowerStrike = lowerStrike;
        this.strikeDistanceToRangeRate = strikeDistanceToRangeRate;
        this.isInTheRange = isInTheRange;
        com.etnet.ui.formatter.Formatter format = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        this.nominalStr = format.format(underlyingCodeNominal);
        this.upperStrikeStr = format.format(upperStrike);
        this.lowerStrikeStr = format.format(lowerStrike);
        
        setColor();
        setFont();
        setText();
        
        this.repaint();
    }

    public void setColor() {
    	//com.etnet.ui.ResManager.getColor("CaptionBGColor");
        blueColor = com.etnet.ui.ResManager.getColor("Quote.InlineWarrant.Popup.BlueColor");
        orangeColor = com.etnet.ui.ResManager.getColor("Quote.InlineWarrant.Popup.OrangeColor");
        lightOrangeColor = com.etnet.ui.ResManager.getColor("Quote.InlineWarrant.Popup.LightOrangeColor");
        backGroundColor = com.etnet.ui.ResManager.getColor("Quote.InlineWarrant.Popup.BackGroundColor");
        textColorInBox  = com.etnet.ui.ResManager.getColor("Quote.InlineWarrant.Popup.TextColorInBox");
       
        brokenLineColor = com.etnet.ui.ResManager.getColor("Quote.InlineWarrant.Popup.BrokenLineColor");
        xYAxisColor = com.etnet.ui.ResManager.getColor("Quote.InlineWarrant.Popup.XYAxisColor");
        //Color a = Color.BLACK;
        this.setBackground(backGroundColor);
    }

    public void setText() {
        strikeDistanceToRangeRateStr = com.etnet.ui.ResManager.getText("SingleQuoteScreen.StrikeDistanceToRangeRateinInShort");
        inTheRangeStr = com.etnet.ui.ResManager.getText("SingleQuoteScreen.IsInTheRange");
    }

    public void setFont() {
        numberLegendFont = com.etnet.ui.ResManager.getFont("Quote.InlineWarrant.Popup.NumberLegendFont");
        inRangeChiTextFont = com.etnet.ui.ResManager.getFont("Quote.InlineWarrant.Popup.InRangeChiTextFont");
        inRangeNumberFont = com.etnet.ui.ResManager.getFont("Quote.InlineWarrant.Popup.InRangeNumberFont");
    }

    public void setImage() {
    }

    public void update() {
    }

    public void clearData() {
    	
	   upperStrike = null;
	   lowerStrike = null;
	   strikeDistanceToRangeRate= null;
       underlyingCodeNominal = null;
	   	   
	   underlyingCodeNominal =null;

       upperStrike = null;
       lowerStrike = null;
       strikeDistanceToRangeRate = null;
       isInTheRange = null;
        strikeDistanceToRangeRateStr = "";
        inTheRangeStr = "";

        nominalStr = "";
        upperStrikeStr = "";
        lowerStrikeStr = "";
        distancePerStr = "";
    	this.repaint();
        this.validate();
    	this.revalidate();
    	this.invalidate();
    	
    }

    @Override
    protected void firePopupMenuWillBecomeInvisible() {
        clearData();
    }

    int lineStartPointX = 28;
    int lineStartPointY = 95;
    int minus5PerPointX = 34;
    int positive5PerPointX = 294;
    int lowerStrikePointX = 99;
    int upperStrikePointX = 229;
    int oneValueBrokenLineY = 50 + 12;
    int xAxisEndPointX = 308;
    int lineEndPointX = 300;
    int quarterLineLength = 65;
    int one_third_of_singleSide_25value_brokenLineLength = 22;
    int rectY = 10;
    int rectWidth = 82;
    int rectHeight = 30;
    int originPointY = 105;
    int arrayWithRectMargin = 4;
    int rectWithYAxisMargin = 2;

    Color rectangeAndArrowColor;

    String distancePerStr;

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setPaint(backGroundColor);
        g2.fillRect(0, 0, this.getWidth(), this.getHeight());

        /* paint x,y coordinate */
        g2.setPaint(xYAxisColor);
        drawAL(lineStartPointX, originPointY, lineStartPointX, 5, g2);
        drawAL(lineStartPointX, originPointY, xAxisEndPointX, originPointY, g2);

        
        /* paint broken line */
        g2.setPaint(brokenLineColor);
        g2.drawLine(lineStartPointX, lineStartPointY, lowerStrikePointX, lineStartPointY);
        g2.drawLine(lowerStrikePointX, lineStartPointY, lowerStrikePointX, oneValueBrokenLineY);
        g2.drawLine(lowerStrikePointX, oneValueBrokenLineY, upperStrikePointX, oneValueBrokenLineY);
        g2.drawLine(upperStrikePointX, oneValueBrokenLineY, upperStrikePointX, lineStartPointY);
        g2.drawLine(upperStrikePointX, lineStartPointY, lineEndPointX, lineStartPointY);

        /* fix bug 27166 */
        if (upperStrike == null || lowerStrike == null || underlyingCodeNominal == null
                || strikeDistanceToRangeRate == null) {
            return;
        }

        /* paint mark and arrow */
        drawRectangleMarkAndArrowInRightLocation(g2);

        /* paint 1/0.25 */
        g2.setPaint(xYAxisColor);
        g2.setFont(numberLegendFont);
        g2.drawString("0.25", 4, 97);
        //g2.drawString("1", 19, 52); //    int oneValueBrokenLineY = 50 + 12;
        g2.drawString("1", 19, oneValueBrokenLineY + 2); 

        /* paint upper strike and lower strike */
        int lowerStrikeStrLength = g2.getFontMetrics().stringWidth(lowerStrikeStr);
        int lowerStrikeStrStart = this.lowerStrikePointX - lowerStrikeStrLength / 2;
        g2.drawString(lowerStrikeStr, lowerStrikeStrStart, 120);
        int upperStrikeStrLength = g2.getFontMetrics().stringWidth(upperStrikeStr);
        int upperStrikeStrStart = this.upperStrikePointX - upperStrikeStrLength / 2;
        g2.drawString(upperStrikeStr, upperStrikeStrStart, 120);
    }

    public void show(Component invoker, int x, int y) {
    	//this.screen.requestData();
    	this.updateScreen();
    	super.show(invoker, x, y);
    }
    
    public void updateScreen() {
    	
    	this.setParameters(screen.underlyingCodeNominal, screen.upperStrike, 
    			screen.lowerStrike, screen.strikeDistanceToRangeRate, screen.isInTheRange);
    }
    
    private void drawRectangleMarkAndArrowInRightLocation(Graphics2D g2) {
    
    
    	
        int location = 0;
        double ratio = 0;
        int ratioLength = 0;
        int rectStart=0;
        int rectLeftLimit=0;
        int rectRightLimit=0;
        BasicStroke dottedStroke = new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 1.0f,
                new float[] { 1, 1 }, 0);
        BasicStroke defaultStroke = new BasicStroke();
        if (isStrikeInRange(isInTheRange)) {
            ratio = (underlyingCodeNominal - lowerStrike) / (upperStrike - lowerStrike);
            ratioLength = (int) ((upperStrikePointX - lowerStrikePointX) * ratio);
            location = lowerStrikePointX + ratioLength;
            rectangeAndArrowColor = blueColor;
            rectStart=location - rectWidth/2;
            /* paint rectangle legend */
            drawRectangle(rectStart, rectY, rectWidth, rectHeight, g2);
        } else {
            /* out of range smaller than 5% */
        	com.etnet.ui.formatter.Formatter format = FormatterFactory.getFormatter(FormatterFactory.PRICE_2_DECIMAL);
            distancePerStr = format.format(strikeDistanceToRangeRate) + "%";
            if (Math.abs(strikeDistanceToRangeRate) <= 5) {
                /* in the left */
                if (underlyingCodeNominal < lowerStrike) {
                    ratio = (lowerStrike - underlyingCodeNominal) / (lowerStrike * 0.05);
                    location = (int) (lowerStrikePointX - (lowerStrikePointX - minus5PerPointX) * ratio);
                    /* fix rect overlap Y axis bug */
                    rectStart = location - rectWidth / 2;
                    rectLeftLimit = lineStartPointX + this.rectWithYAxisMargin;
                    if (rectStart < rectLeftLimit) {
                        rectStart = rectLeftLimit;
                    }
                } else if (underlyingCodeNominal > upperStrike) {
                    /* in the right */
                    ratio = (underlyingCodeNominal - upperStrike) / (upperStrike * 0.05);
                    location = (int) (upperStrikePointX + (positive5PerPointX - upperStrikePointX) * ratio);
                    /* fix rect overlap Y axis bug */
                    rectStart = location - rectWidth / 2;
                    rectRightLimit = lineEndPointX - rectWithYAxisMargin;
                    if ((rectStart + rectWidth) > rectRightLimit - 20) {
                        rectStart = rectRightLimit - rectWidth -20;
                    }
                    //rectStart = rectStart - 20;
                }
                rectangeAndArrowColor = orangeColor;
                /* paint rectangle legend */
                //rectStart = rectStart - 20;
                drawRectangle(rectStart, rectY, rectWidth, rectHeight, g2);
            } else {
                /* out of range bigger than 5% */
                /* in the left */
                rectangeAndArrowColor = lightOrangeColor;
                if (underlyingCodeNominal < lowerStrike) {
                    location = minus5PerPointX;
                    rectStart = location - arrayWithRectMargin;
                    /* paint rectangle legend */
                    drawRectangle(rectStart, rectY, rectWidth, rectHeight, g2);
                    g2.setPaint(backGroundColor);
                    g2.drawLine(minus5PerPointX + one_third_of_singleSide_25value_brokenLineLength, lineStartPointY,
                                lowerStrikePointX - one_third_of_singleSide_25value_brokenLineLength, lineStartPointY);
                    g2.setPaint(brokenLineColor);
                    g2.setStroke(dottedStroke);
                    g2.drawLine(minus5PerPointX + one_third_of_singleSide_25value_brokenLineLength, lineStartPointY,
                                lowerStrikePointX - one_third_of_singleSide_25value_brokenLineLength, lineStartPointY);
                } else if (underlyingCodeNominal > upperStrike) {
                    /* in the right */
                    location = positive5PerPointX;
                    rectStart = location + arrayWithRectMargin - rectWidth;
                    /* paint rectangle legend */
                    rectStart = rectStart - 25;
                    drawRectangle(rectStart, rectY, rectWidth, rectHeight, g2);
                    g2.setPaint(backGroundColor);
                    g2.drawLine(upperStrikePointX + one_third_of_singleSide_25value_brokenLineLength, lineStartPointY,
                                positive5PerPointX - one_third_of_singleSide_25value_brokenLineLength, lineStartPointY);
                    g2.setPaint(brokenLineColor);
                    g2.setStroke(dottedStroke);
                    g2.drawLine(upperStrikePointX + one_third_of_singleSide_25value_brokenLineLength, lineStartPointY,
                                positive5PerPointX - one_third_of_singleSide_25value_brokenLineLength, lineStartPointY);
                }
            }
        }
        
        
        /* paint dotted line arrow */
        g2.setStroke(dottedStroke);
        g2.setPaint(rectangeAndArrowColor);
        drawAL(location, 40, location, originPointY, g2);
      
        g2.setStroke(defaultStroke);
    }

    private boolean isStrikeInRange(String isIntheRange) {
        boolean isInTheRangeBo = false;
        if ("Y".equals(isIntheRange)) {
            isInTheRangeBo = true;
        }
        return isInTheRangeBo;
    }

    private void drawRectangle(int x, int y, int width, int height, Graphics2D g2) {
        // Adjusted by Rocky
    	
    	x= x + 1; 
        height = height + 4; 
        width = width + 10 +15;
        y = y + 4;
		
        g2.setPaint(rectangeAndArrowColor);
        g2.fillRect(x, y, width, height);
        
        //g2.setPaint(backGroundColor);
        
        if (isStrikeInRange(isInTheRange)) {
        	g2.setPaint(backGroundColor);
        } else {
        	g2.setPaint(textColorInBox);
        }
        
        g2.setFont(numberLegendFont);
        int nominalStrLength = g2.getFontMetrics().stringWidth(nominalStr);
        int nominalStrStart = (width - nominalStrLength) / 2;
        g2.drawString(nominalStr, x + nominalStrStart, y + 12);
        // Adjusted by Rocky        
        y = y + 2;
        
        if (isStrikeInRange(isInTheRange)) {
            g2.setFont(inRangeChiTextFont);
            int inTheRangeStrLength = g2.getFontMetrics().stringWidth(inTheRangeStr);
            int inTheRangeStrStart = (width - inTheRangeStrLength) / 2;
            g2.drawString(inTheRangeStr, x + inTheRangeStrStart, y + 24);
        } else {
        	
            if (com.etnet.ui.ResManager.getLanguage() == com.etnet.ui.ResManager.ENG) {
                g2.setFont(inRangeNumberFont);
                String secondRowStr = distancePerStr + " " + strikeDistanceToRangeRateStr;
                int secondRowStrLength = g2.getFontMetrics().stringWidth(secondRowStr);
                int secondRowStrStart = (width - secondRowStrLength) / 2;
                g2.drawString(secondRowStr, x + secondRowStrStart, y + 24);
            } else {
                g2.setFont(inRangeChiTextFont);
                int strikeDistanceToRangeRateStrLength = g2.getFontMetrics().stringWidth(strikeDistanceToRangeRateStr);
                g2.setFont(inRangeNumberFont);
                int distancePerStrLength = g2.getFontMetrics().stringWidth(distancePerStr);
                int totalLength = strikeDistanceToRangeRateStrLength + distancePerStrLength;
                int strStart = (width - totalLength) / 2;
                g2.setFont(inRangeChiTextFont);
                g2.drawString(strikeDistanceToRangeRateStr, x + strStart, y + 24);
                g2.setFont(inRangeNumberFont);
                g2.drawString(distancePerStr, x + strStart + strikeDistanceToRangeRateStrLength, y + 24);
            }
        }
    }

    private void drawAL(int sx, int sy, int ex, int ey, Graphics2D g2) {
        double H = 8;
        double L = 3;
        int x3 = 0;
        int y3 = 0;
        int x4 = 0;
        int y4 = 0;
        double awrad = Math.atan(L / H);
        double arraow_len = Math.sqrt(L * L + H * H);
        double[] arrXY_1 = rotateVec(ex - sx, ey - sy, awrad, true, arraow_len);
        double[] arrXY_2 = rotateVec(ex - sx, ey - sy, -awrad, true, arraow_len);
        double x_3 = ex - arrXY_1[0];
        double y_3 = ey - arrXY_1[1];
        double x_4 = ex - arrXY_2[0];
        double y_4 = ey - arrXY_2[1];

        Double X3 = new Double(x_3);
        x3 = X3.intValue();
        Double Y3 = new Double(y_3);
        y3 = Y3.intValue();
        Double X4 = new Double(x_4);
        x4 = X4.intValue();
        Double Y4 = new Double(y_4);
        y4 = Y4.intValue();
        g2.drawLine(sx, sy, ex, ey);
        GeneralPath triangle = new GeneralPath();
        triangle.moveTo(ex, ey);
        triangle.lineTo(x3, y3);
        triangle.lineTo(x4, y4);
        triangle.closePath();
        g2.fill(triangle);
    }

    public static double[] rotateVec(int px, int py, double ang, boolean isChLen, double newLen) {

        double mathstr[] = new double[2];
        double vx = px * Math.cos(ang) - py * Math.sin(ang);
        double vy = px * Math.sin(ang) + py * Math.cos(ang);
        if (isChLen) {
            double d = Math.sqrt(vx * vx + vy * vy);
            vx = vx / d * newLen;
            vy = vy / d * newLen;
            mathstr[0] = vx;
            mathstr[1] = vy;
        }
        return mathstr;
    }

}
