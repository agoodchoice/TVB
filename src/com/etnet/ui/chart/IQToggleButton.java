package com.etnet.ui.chart;

import java.awt.Font;

import javax.swing.JToggleButton;

import com.etnet.ui.componets.Resizable;

public class IQToggleButton extends JToggleButton implements Resizable {

    private Font baseFont;

    public Font getBaseFont() {
        return baseFont;
    }

    public void setBaseFont(Font baseFont) {
        this.baseFont = baseFont;
    }

}
