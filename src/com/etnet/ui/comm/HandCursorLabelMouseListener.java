package com.etnet.ui.comm;

import java.awt.Cursor;
import java.awt.event.MouseEvent;

import javax.swing.JLabel;

public class HandCursorLabelMouseListener extends HandCursorMouseListener {
    private boolean isCheckEmpty = false;

    public HandCursorLabelMouseListener() {
        this(false);
    }

    public HandCursorLabelMouseListener(boolean isCheckEmpty) {
        this.isCheckEmpty = isCheckEmpty;
    }

    public void mouseEntered(MouseEvent e) {
        Object source = e.getSource();
        if (source instanceof JLabel) {
            JLabel lb = (JLabel) source;
            if (isCheckEmpty) {
                if (!isEmpty(e)) {
                    lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            } else {
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        }
    }

    // public void mouseExited(MouseEvent e)
    // {
    // Object source = e.getSource();
    // if (source instanceof JLabel)
    // {
    // ((JLabel) source).setCursor(Cursor.getDefaultCursor());
    // }
    // }

    protected boolean isEmpty(MouseEvent e) {
        Object source = e.getSource();
        if (source instanceof JLabel) {
            JLabel lb = (JLabel) source;
            String text = lb.getText();
            if ((text != null) && (!text.trim().equals(""))) {
                return false;
            }
        }
        return true;
    }

    protected String getText(MouseEvent e) {
        Object source = e.getSource();
        if (source instanceof JLabel) {
            JLabel lb = (JLabel) source;
            return lb.getText();
        }
        return "";
    }
}
