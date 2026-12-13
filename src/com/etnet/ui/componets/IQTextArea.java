package com.etnet.ui.componets;

import java.awt.Font;

import javax.swing.JTextArea;
import javax.swing.text.Document;

import com.etnet.ui.formatter.Formatter;

public class IQTextArea extends JTextArea implements Resizable, Refreshable {
    Font baseFont = null;
    protected Formatter formatter = null;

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

    public IQTextArea() {
        super();
    }

    public IQTextArea(Document doc, String text, int columns, int rows) {
        super(doc, text, columns, rows);
    }

    public IQTextArea(int columns, int rows) {
        super(columns, rows);
    }

    public IQTextArea(String text, int columns, int rows) {
        super(text, columns, rows);
    }

    public IQTextArea(String text) {
        super(text);
    }

    public void setFormatter(Formatter formatter) {
        this.formatter = formatter;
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
}
