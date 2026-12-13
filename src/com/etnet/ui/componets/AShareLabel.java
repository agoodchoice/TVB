package com.etnet.ui.componets;

import java.awt.Color;
import java.awt.Font;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;

/**
 * @classname : AShareLabel
 * @description: display the A-Share Price up and down
 * @author : jason
 * @data : 2011-03-02
 */
public class AShareLabel extends IQLabel_Extend implements Refreshable {
    // private Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
    private Double change;
    private Color unchangeFgColor;
    private Color upFgColor;
    private Color downFgColor;
    private Color normalBgColor;
    Font baseFont = null;

    public AShareLabel(String text) {
        super(text);
    }

    public void clearData() {
        this.setText("");
        this.setForeground(unchangeFgColor);
    }

    public void refresh(String fieldID, Object value) {

    }

    public void setChange(Double change) {
        this.change = change;
        if (change != null) {
            Color fgColor = null;
            if (change > 0) {
                fgColor = upFgColor;
            } else if (change < 0) {
                fgColor = downFgColor;
            } else if (change == 0.0D) {
                Color textColor = ResManager.getColor("ColNameColor");
                fgColor = textColor;
            } else {
                fgColor = unchangeFgColor;
            }
            if (fgColor != null) {
                this.setForeground(fgColor);
            }
        }
    }

    public Double getChange() {
        return change;
    }

    public void setColor() {
        upFgColor = ResManager.getColor(StaticConst.COLOR_UP);
        downFgColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        unchangeFgColor = ResManager.getColor("TextColor");
        normalBgColor = ResManager.getColor("ValueBGColor");
        if (change == null || change == 0) {
            this.setForeground(unchangeFgColor);
        } else if (change < 0) {
            this.setForeground(downFgColor);
        } else {
            this.setForeground(upFgColor);
        }
        this.setBackground(normalBgColor);
        this.repaint();
    }

}