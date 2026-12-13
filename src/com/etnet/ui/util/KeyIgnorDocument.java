package com.etnet.ui.util;

import java.util.Arrays;
import java.util.List;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;

/**
 * @classname : KeyIgnorDocument.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class KeyIgnorDocument extends PlainDocument {
    String[] ignorWords = null;
    private List<String> igorWordsList;

    public KeyIgnorDocument(String[] ignorWords) {
        this.ignorWords = ignorWords;
        igorWordsList = Arrays.asList(ignorWords);
    }

    public void setIgnorArray(String[] ignorWords) {
        this.ignorWords = ignorWords;
        igorWordsList = Arrays.asList(ignorWords);
    }

    @Override
    public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
        if (str == null) {
            return;
        }
        if (!igorWordsList.contains(str)) {
            super.insertString(offs, str, a);
        }
    }
}
