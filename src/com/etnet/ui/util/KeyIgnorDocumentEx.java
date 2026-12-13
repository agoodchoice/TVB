package com.etnet.ui.util;

import java.util.Arrays;
import java.util.List;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;

public class KeyIgnorDocumentEx extends PlainDocument {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    String[] ignorWords = null;
    private List<String> igorWordsList;
    private List<String> notFilterOrigionList;

    public KeyIgnorDocumentEx(String[] ignorWords) {
        this.ignorWords = ignorWords;
        igorWordsList = Arrays.asList(ignorWords);
    }

    public void setIgnorArray(String[] ignorWords) {
        this.ignorWords = ignorWords;
        igorWordsList = Arrays.asList(ignorWords);
    }

    public void setNotFilterOrigionList(List<String> notFilterOrigionList) {
        this.notFilterOrigionList = notFilterOrigionList;
    }

    @Override
    public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
        if (str == null) {
            return;
        }
        if (str.length() > 1) {
            // filter the special words from paste board
            StringBuffer newText = new StringBuffer();
            for (int i = 0; i < str.length(); i++) {
                String c = String.valueOf(str.charAt(i));
                if (!igorWordsList.contains(c) || (notFilterOrigionList != null && notFilterOrigionList.contains(c))) {
                    newText.append(c);
                }
            }
            super.insertString(offs, newText.toString(), a);
        } else if (!igorWordsList.contains(str)) {
            super.insertString(offs, str, a);
        }
    }
}
