package com.etnet.ui.componets;

import java.awt.Font;

import javax.swing.Action;
import javax.swing.Icon;
import javax.swing.JButton;

public class IQButton extends JButton implements Resizable {
    Font baseFont = null;

    public IQButton() {
        super();
    }

    public IQButton(Action a) {
        super(a);
    }

    public IQButton(Icon icon) {
        super(icon);
    }

    public IQButton(String text, Icon icon) {
        super(text, icon);
    }

    public IQButton(String text) {
        super(text);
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
}
