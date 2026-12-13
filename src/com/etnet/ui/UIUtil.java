package com.etnet.ui;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class UIUtil {

    private static final MouseListener handCursorListener = new MouseAdapter() {
        public void mouseEntered(MouseEvent e) {
            Object source = e.getSource();
            if (source instanceof Component) {
                ((Component) source).setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        };

        public void mouseExited(MouseEvent e) {
            Object source = e.getSource();
            if (source instanceof Component) {
                ((Component) source).setCursor(Cursor.getDefaultCursor());
            }
        };
    };

    public static void enableMouseMoveHandStyle(Component comp) {
        // avoid add duplicate
        MouseListener[] listeners = comp.getMouseListeners();
        for (int i = 0; i < listeners.length; i++) {
            if (listeners[i] == handCursorListener) {
                return;
            }
        }
        comp.addMouseListener(handCursorListener);
    }

    public static void disableMouseMoveHandStyle(Component comp) {
        comp.removeMouseListener(handCursorListener);
    }
}
