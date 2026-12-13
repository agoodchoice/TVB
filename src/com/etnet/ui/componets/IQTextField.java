package com.etnet.ui.componets;

import java.awt.Font;

import javax.swing.JTextField;
import javax.swing.text.Document;

public class IQTextField extends JTextField implements Resizable {
    Font baseFont = null;

    public void setFont(Font font) {
        super.setFont(font);
        if (baseFont == null)
            baseFont = font;
    }

    public Font getBaseFont() {
        return baseFont;
    }

    public void setBaseFont(Font baseFont) {
        this.baseFont = baseFont;
    }

    public IQTextField() {
        super();
    }

    public IQTextField(Document doc, String text, int columns) {
        super(doc, text, columns);
    }

    public IQTextField(int columns) {
        super(columns);
    }

    public IQTextField(String text, int columns) {
        super(text, columns);
    }

    public IQTextField(String text) {
        super(text);
    }
}
