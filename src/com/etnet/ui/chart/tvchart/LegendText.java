package com.etnet.ui.chart.tvchart;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;
import java.io.Serializable;

import com.etnet.utilities.SwingUtil;

public class LegendText extends LegendTextBase implements Comparable {

    private static final long serialVersionUID = 1L;
    transient private Font textFont;
    transient private Paint background;

    transient private String[] text;
    transient private Paint[] textFgColor;
    transient private int rowGap = 6;
    transient private int width;
    transient private int height;
    transient private Rectangle hotspot;
    transient private boolean isCanDragged;
    transient private int offsetX;
    transient private int offsetY;
    transient private Rectangle deleteArea;
    transient private boolean isHighlighIcon = false;
    transient private int realRow;
    transient private boolean isDrawDelete = true;

    
    public String toString() {
    	return "x=" + x + ",y=" + y +", isAutoLocation=" + isAutoLocation;
    }
    
    
    public boolean isVisible() {
	   	 boolean retVal = (this.getText() != null && this.getText()[0] != null);
	   	 return retVal;
    }
    
    public LegendText(int x, int y, String tiName, final double price, int index) {
    	super(x, y, tiName, price, index);
    	if(x * y == 0) {
    		isAutoLocation = true;
    	} else {
    		isAutoLocation = false;
    	}
    }
    
    public void setDrawDelete(boolean isDrawDelete) {
    	this.isDrawDelete = isDrawDelete;
    }
    public Font getTextFont() {
        return textFont;
    }

    public void setTextFont(Font textFont) {
        this.textFont = textFont;
    }

    public Paint getBackground() {
        return background;
    }

    public void setBackground(Paint background) {
        this.background = background;
    }

    public String[] getText() {
        return text;
    }

    public void setText(String[] text) {
        this.text = text;
    }
    public void setText(String text) {
    	this.text  = new String[1];
        this.text[0] = text;
    }
    public Paint[] getTextFgColor() {
        return textFgColor;
    }

    public void setTextFgColor(Paint[] textFgColor) {
        this.textFgColor = textFgColor;
    }

    public void setTextFgColor(Paint textFgColor) {
    	this.textFgColor  = new Paint[1];
        this.textFgColor[0] = textFgColor;
    }
    public int getRowGap() {
        return rowGap;
    }

    public void setRowGap(int rowGap) {
        this.rowGap = rowGap;
    }

    public int getX() {
        return x;
    }

    public void setXY(int x, int y, boolean isAutoLocation) {
        this.x = x;
        this.y = y;
        this.isAutoLocation = isAutoLocation;
    }

    public void setXY(int x, int y, boolean isAutoLocation, Rectangle2D area) {

    	
    	if( x < area.getX()) {
    		// System.err.println("~~Step 01");
    		this.x = (int)area.getX() + 1;
    	} else {
    		// System.err.println("~~Step 02");
    		this.x = x;
    	}

    	if( y < area.getY()) {
    		this.y = (int)area.getY() + 1;
    	} else {
    		this.y = y;
    	}
    	
        this.isAutoLocation = isAutoLocation;
    }

    
    public void setXY(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setX(int x) {
        this.x = x;
    }
	
    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    private int adjustX(int x, Rectangle2D area) {
        if (x < area.getX()) {
            x = (int) area.getX();
        } else if (x + this.getWidth() > area.getX() + area.getWidth()) {
            x = (int) (area.getX() + area.getWidth()) - this.getWidth();
        }
        return x;
    }

    private int adjustY(int y, Rectangle2D area) {
        if (y < area.getY()) {
            y = (int) area.getY();
        } else if (y + this.getHeight() > area.getY() + area.getHeight()) {
            y = (int) (area.getY() + area.getHeight()) - this.getHeight();
        }
        return y;
    }

    public void draw(Graphics2D g2, Rectangle2D area) {
    	if(x == 0 && y == 0) {
    		return;
    	}
        g2.setFont(textFont);
        width = getMaxWidth(g2);
        height = getMaxHeight(g2);
        boolean isJustHeight = false;
        if (height > area.getHeight()) {
            height = (int) area.getHeight();
            isJustHeight = true;
        }
        x = adjustX(x, area);
        
        y = adjustY(y, area);
        hotspot = new Rectangle(x, y, width, height);
        // g2.setPaint(Color.YELLOW);
        // g2.fill(area);
        if (background != null) {
            Composite old = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
            g2.setPaint(background);
            g2.fill(hotspot);
            g2.setComposite(old);
        }
        if (isHighlighIcon && isDrawDelete) {
            g2.setColor(Color.red);
        } else {
            g2.setColor(Color.GRAY);
        }
        if(isDrawDelete) {
        deleteArea = new Rectangle(x + width - 12, y + 2, 10, 10);
        g2.draw(deleteArea);
        g2.drawLine(x + width - 12, y + 2, x + width - 2, y + 12);
        g2.drawLine(x + width - 12, y + 12, x + width - 2, y + 2);
        }
        if (this.text != null && this.textFgColor != null && this.text.length <= this.textFgColor.length) {
            int tempY = y + g2.getFontMetrics().getAscent() + 5;
            for (int i = 0; i < text.length; i++) {
                if (text[i] != null) {
                    int w = g2.getFontMetrics().stringWidth(text[i]);
                    int textBeginX = x + width - 10 - w;
                    g2.setPaint(textFgColor[i]);
                    SwingUtil.drawString(g2, text[i], textBeginX, tempY);
                    if (isJustHeight) {
                        tempY = tempY + height / this.realRow;
                    } else {
                        tempY = tempY + g2.getFontMetrics().getHeight() + rowGap;
                    }
                }
            }
        }
        if (isCanDragged) {
            Color old = g2.getColor();
            g2.setColor(Color.red);
            g2.draw(hotspot);
            g2.setColor(old);
        }
    }

    public boolean isCanDragged() {
        return isCanDragged;
    }

    public boolean isInDeleteArea(Point point) {
        if (this.deleteArea != null && this.deleteArea.contains(point) && isDrawDelete) {
            isHighlighIcon = true;
        } else {
            isHighlighIcon = false;
        }
        return this.isHighlighIcon;
    }

    public boolean isInLegendInsdie(Point point) {
        if (hotspot != null && hotspot.contains(point)) {
            return true;
        }
        return false;
    }
    
    public boolean isInLegendArea(Point point) {
        if (hotspot != null && hotspot.contains(point)) {
            isCanDragged = true;
            offsetX = point.x - hotspot.x;
            offsetY = point.y - hotspot.y;
            return true;
        }
        offsetX = 0;
        offsetY = 0;
        isCanDragged = false;
        return false;
    }

    public int getOffsetX() {
        return offsetX;
    }

    public int getOffsetY() {
        return offsetY;
    }

    private int getMaxHeight(Graphics2D g2) {
        int max = 0;
        if (text != null) {
            realRow = 0;
            for (int i = 0; i < text.length; i++) {
                if (text[i] == null) {
                    continue;
                }
                realRow++;
            }
            max = (g2.getFontMetrics().getHeight() + rowGap) * realRow + 10;
        }
        if (max < 20) {
            max = 20;
        }
        return max;
    }

    public int getMaxWidth(Graphics2D g2) {
        int max = 0;
        if (text != null) {
            for (int i = 0; i < text.length; i++) {
                if (text[i] == null) {
                    continue;
                }
                int w = g2.getFontMetrics().stringWidth(text[i]);
                if (w > max) {
                    max = w;
                }
            }
        }
        max = max + 30;
        if (max < 70) {
            max = 70;
        }
        
        // System.err.println("-- max=" + max);
        
        return max;
    }
    public boolean isAutoLocation() {
		return isAutoLocation;
	}
    
	public void setAutoLocation(boolean isAutoLocation) {
		this.isAutoLocation = isAutoLocation;
	}
	
	
}

class LegendTextBase implements Serializable {
	long serialVersionUID = 1; 
    protected int x = 0;
    protected int y = 0;
    protected Double price= 0.00d;
    final public String tiName;
	protected boolean isAutoLocation = true;
	final public int index;
	
    public double getPrice() {
		return price;
	}

	public void setPrice(Double price) {
		this.price = price;
	}
    
	public LegendTextBase(int x, int y, String tiName, final double price, final int index) {
		this.index = index;
        this.x = x;
        this.y = y;
        this.tiName = tiName;
        this.price = null;	
	}

    public int compareTo(Object obj) {
    	if(obj instanceof LegendTextBase) {
    		LegendTextBase o = (LegendTextBase)obj;
    		if(!this.isAutoLocation || !o.isAutoLocation) {
    			return 0;
    		} else if(this.price == null || o.price == null) {
    			int retVal = 0;
    			if(this.price != null) {
    				retVal = -1;
    			} else if(o.price != null) {
    				retVal = 1;
    			} else {
    				retVal = o.index > this.index ? -1 : 1;
    			}
    			
    			// System.err.println(o.price +", " + this.price +"," + o.index +"," + this.index +", retVal=" + retVal );
	    		return retVal;
	    	} else if (o.price == this.price) {

	            return 0;
	        } else {
	        	
	        	
	            int retVal = o.price < this.price ? -1 : 1;
	            
	            return retVal;
	            
	        }
    	} else {
    		return 0;
    	}
    }
}



