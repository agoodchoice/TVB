package com.etnet.ui.componets;

import java.awt.Font;

import javax.swing.Action;
import javax.swing.Icon;
import javax.swing.JRadioButton;

public class IQRadioButton extends JRadioButton implements Resizable {
    Font baseFont = null;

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

    public IQRadioButton() {
        super();
    }

    public IQRadioButton(Action a) {
        super(a);
    }

    public IQRadioButton(Icon icon, boolean selected) {
        super(icon, selected);
    }

    public IQRadioButton(Icon icon) {
        super(icon);
    }

    public IQRadioButton(String text, boolean selected) {
        super(text, selected);
    }

    public IQRadioButton(String text, Icon icon, boolean selected) {
        super(text, icon, selected);
    }

    public IQRadioButton(String text, Icon icon) {
        super(text, icon);
    }

    public IQRadioButton(String text) {
        super(text);
    }
}
