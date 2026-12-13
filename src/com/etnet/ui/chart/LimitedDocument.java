package com.etnet.ui.chart;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;

public class LimitedDocument extends PlainDocument {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    int nLineLimit = 10;

    public LimitedDocument(int nLineLimit) {
        this.nLineLimit = nLineLimit;
    }

    @Override
    public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
        if (str == null) {
            return;
        }
        if ((getLength() + str.length()) <= nLineLimit) {
            str = str.toUpperCase();
            super.insertString(offs, str, a);
        }
    }

}
