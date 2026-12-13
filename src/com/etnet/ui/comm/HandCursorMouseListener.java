package com.etnet.ui.comm;

import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JComponent;

public class HandCursorMouseListener extends MouseAdapter {

    public void mouseEntered(MouseEvent e) {
        Object source = e.getSource();
        if (source instanceof JComponent) {
            ((JComponent) source).setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }

    public void mouseExited(MouseEvent e) {
        Object source = e.getSource();
        if (source instanceof JComponent) {
            ((JComponent) source).setCursor(Cursor.getDefaultCursor());
        }
    }
}
