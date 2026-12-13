package com.etnet.ui.componets;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.Icon;
import javax.swing.JLabel;

import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.formatter.Formatter;

import info.clearthought.layout.TableLayout;

public class IQLabel extends JLabel implements Resizable, Refreshable {
    Font baseFont = null;


    public Dimension getPreferredSize() {
//        if (this.getGraphics() != null && this.getBaseFont() != null) {
//            // int fontSize = (int) Math.rint(this.getBaseFont().getSize() * TableLayout.ratio);
//            int fontSize  = getCurrFontSzie();
//            Font font = new Font(this.getBaseFont().getName(), this.getBaseFont().getStyle(), fontSize);
//            int tabTotalWidth = this.getGraphics().getFontMetrics(font).stringWidth(this.getText());
//            return new Dimension(tabTotalWidth, this.getHeight());
//        }
    	
        return super.getPreferredSize();
    }
    
    public int getCurrFontSzie() {
    	int fontSize = 0;
    	if(this.getBaseFont() != null) {
    		fontSize = (int) Math.rint(this.getBaseFont().getSize() * TableLayout.ratio);
    	}
    	return fontSize;
    }
    
    public void setFont(Font font) {
        if (baseFont == null)
            this.setBaseFont(font);
        super.setFont(font);
    }

    public Font getBaseFont() {
        return baseFont;
    }

    public void setBaseFont(Font baseFont) {
        this.baseFont = baseFont;
    }

    public IQLabel(String text, Icon icon, int horizontalAlignment) {
        super(text, icon, horizontalAlignment);
    }

    public IQLabel(String text, int horizontalAlignment) {
        super(text, horizontalAlignment);
    }

    public IQLabel(String text) {
        super(text);
    }

    public IQLabel(Icon image, int horizontalAlignment) {
        super(image, horizontalAlignment);
    }

    public IQLabel(Icon image) {
        super(image);
    }

    public IQLabel() {
        super();
    }

    public void refresh(String fieldID, Object value) {
        if (formatter != null) {
            this.setText(formatter.format(value));
        } else {
            this.setText("Non-Format Warning");
        }
    }

    public void refresh(String fieldID, Object value, boolean isSnapshot) {
        refresh(fieldID, value);
    }

    protected Formatter formatter = null;

    public void setFormatter(Formatter formatter) {
        this.formatter = formatter;
    }

    String preString;

    public String getPreString() {
        return preString;
    }

    public void setPreString(String preString) {
        this.preString = preString;
    }

    String endString;

    public String getEndString() {
        return endString;
    }

    public void setEndString(String endString) {
        this.endString = endString;
    }

    public void setText(String text) {
        if (preString == null && endString == null) {
            super.setText(text);
            return;
        }

        if (text != null) {
            if (preString != null)
                text = preString + text;
            if (endString != null)
                text = text + endString;
        }
        super.setText(text);
    }

    private Color upFgColor = ResManager.getColor(StaticConst.COLOR_UP);
    private Color downFgColor = ResManager.getColor(StaticConst.COLOR_DOWN);
    private Color unchangeFgColor = ResManager.getColor("TextColor");

    private Double change = 0.0;

    public void setChange(Double change, int nominalChgColor) {
        if (nominalChgColor == 1) {
            if (change != null) {
                this.change = change;
                Color fgColor = null;
                if (change > 0) {
                    fgColor = upFgColor;
                } else if (change < 0) {
                    fgColor = downFgColor;
                } else {
                    fgColor = unchangeFgColor;
                }
                if (fgColor != null) {
                    this.setForeground(fgColor);
                }
            }
        } else {
            if (change != null) {
                Color fgColor = null;
                fgColor = ResManager.getColor("TextColor");
                if (fgColor != null) {
                    this.setForeground(fgColor);
                }
            }
        }
    }

    public void setFgColor(Color upFgColor, Color downFgColor, Color unchangeFgColor) {
        if (!Parameters.isNewColorStyle) {
            return;
        }
        this.upFgColor = upFgColor;
        this.downFgColor = downFgColor;
        this.unchangeFgColor = unchangeFgColor;
        if (change == null || change == 0) {
            this.setForeground(this.unchangeFgColor);
        } else if (change < 0) {
            this.setForeground(this.downFgColor);
        } else {
            this.setForeground(this.upFgColor);
        }
        this.repaint();
    }

    public void setColor() {
        // XXX Auto-generated method stub
        if (!Parameters.isNewColorStyle) {
            return;
        }
        this.upFgColor = ResManager.getColor(StaticConst.COLOR_UP);
        this.downFgColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        this.unchangeFgColor = ResManager.getColor("TextColor");
        if (change == null || change == 0) {
            this.setForeground(this.unchangeFgColor);
        } else if (change < 0) {
            this.setForeground(this.downFgColor);
        } else {
            this.setForeground(this.upFgColor);
        }
        this.repaint();

    }
}
