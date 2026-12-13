package com.etnet.ui.componets;

import java.awt.Font;

import javax.swing.JEditorPane;
import javax.swing.text.Document;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;

import com.etnet.ui.formatter.Formatter;

public class IQTextPane extends JEditorPane implements Refreshable, Resizable {

    private static final long serialVersionUID = 1L;
    Font baseFont = null;
    public Font CurFont = null;
    String bodyRule = "";
    int size;
    boolean isFlag = true;

    HTMLDocument preHtmlDoc = null;

    public IQTextPane() {
        super();
        this.setEditorKit(new HTMLEditorKit());
    }

    class MyEditorKit extends HTMLEditorKit {
        public Document createDefaultDocument() {
            Document doc = super.createDefaultDocument();
            ((HTMLDocument) doc).setAsynchronousLoadPriority(-1);
            return doc;
        }
    }

    public void refresh(String fieldID, Object value) {
        if (formatter != null) {
            super.setText(formatter.format(value));
        } else {
            super.setText("Non-Format Warning");
        }
    }

    public void refresh(String fieldID, Object value, boolean isSnapshot) {
        refresh(fieldID, value);
    }

    protected Formatter formatter = null;

    public void setFormatter(Formatter formatter) {
        this.formatter = formatter;
    }

    public void setFont(Font font) {
        HTMLDocument htmlDoc = (HTMLDocument) this.getDocument();
        if (preHtmlDoc == htmlDoc && (CurFont != null && CurFont.getSize() == font.getSize())) {
            return;
        }

        preHtmlDoc = htmlDoc;
        CurFont = font;
        if (baseFont == null) {
            this.setBaseFont(font);
            return;
        }

        CurFont = font;
        setCssFont();
    }

    public Font getBaseFont() {
        return baseFont;
    }

    public void setBaseFont(Font baseFont) {
        this.baseFont = baseFont;
        this.CurFont = baseFont;
    }

    public synchronized void setCssFont() {
        String bodyRule = "body { font-family: " + CurFont.getName() + "; " + "font-size: " + CurFont.getSize()
                + "px; }";
        ((HTMLDocument) this.getDocument()).getStyleSheet().addRule(bodyRule);
    }

    public synchronized void setCssFont(Font font) {
        String bodyRule = "body { font-family: " + CurFont.getName() + "; " + "font-size: " + font.getSize() + "px; }";
        ((HTMLDocument) this.getDocument()).getStyleSheet().addRule(bodyRule);
    }
}
