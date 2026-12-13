package com.etnet.ui.componets;

import java.awt.Font;

import javax.swing.Action;
import javax.swing.Icon;
import javax.swing.JCheckBox;

public class IQCheckBox extends JCheckBox implements Resizable {
    Font baseFont = null;

    public IQCheckBox() {
        // TODO Auto-generated constructor stub
    }

    public IQCheckBox(Icon arg0) {
        super(arg0);
    }

    public IQCheckBox(String arg0) {
        super(arg0);
    }

    public IQCheckBox(Action arg0) {
        super(arg0);
    }

    public IQCheckBox(Icon arg0, boolean arg1) {
        super(arg0, arg1);
    }

    public IQCheckBox(String arg0, boolean arg1) {
        super(arg0, arg1);
    }

    public IQCheckBox(String arg0, Icon arg1) {
        super(arg0, arg1);
    }

    public IQCheckBox(String arg0, Icon arg1, boolean arg2) {
        super(arg0, arg1, arg2);
    }

    public void setFont(Font font) {
        if (baseFont == null)
            this.setBaseFont(font);
        super.setFont(font);
        this.setFocusable(false);
    }

    public Font getBaseFont() {
        return baseFont;
    }

    public void setBaseFont(Font baseFont) {
        this.baseFont = baseFont;
    }
}
