package com.etnet.ui.componets;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;

import javax.swing.Action;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

public class IQScrollPane extends JScrollPane {
    private ActionMap actionMap;

    public IQScrollPane() {
        super();
        /** Banding the key "-" and "+" with the key "page up" ""page down */
        InputMap map = this.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        map.put(KeyStroke.getKeyStroke(KeyEvent.VK_ADD, 0), "scrollDown");
        map.put(KeyStroke.getKeyStroke(KeyEvent.VK_SUBTRACT, 0), "scrollUp");
        ActionMap actionMap = this.getActionMap();
        this.actionMap = actionMap;
        actionMap.get("scrollDown");

    }

    public IQScrollPane(Component view, int vsbPolicy, int hsbPolicy) {
        super(view, vsbPolicy, hsbPolicy);
    }

    public IQScrollPane(Component view) {
        super(view);
    }

    public IQScrollPane(int vsbPolicy, int hsbPolicy) {
        super(vsbPolicy, hsbPolicy);
    }

    public Action getUpAction() {
        return this.actionMap.get("scrollUp");
    }

    public Action getDownAction() {
        return this.actionMap.get("scrollDown");
    }

    public void scroll(int orientation, int direction) {
        JViewport vp = this.getViewport();
        Component view;
        if (vp != null && (view = vp.getView()) != null) {
            Rectangle visRect = vp.getViewRect();
            Dimension vSize = view.getSize();
            int amount;

            if (view instanceof Scrollable) {
                amount = ((Scrollable) view).getScrollableBlockIncrement(visRect, orientation, direction);
            } else {
                if (orientation == SwingConstants.VERTICAL) {
                    amount = visRect.height;
                } else {
                    amount = visRect.width;
                }
            }
            if (orientation == SwingConstants.VERTICAL) {
                visRect.y += (amount * direction);
                if ((visRect.y + visRect.height) > vSize.height) {
                    visRect.y = Math.max(0, vSize.height - visRect.height);
                } else if (visRect.y < 0) {
                    visRect.y = 0;
                }
            } else {
                if (this.getComponentOrientation().isLeftToRight()) {
                    visRect.x += (amount * direction);
                    if ((visRect.x + visRect.width) > vSize.width) {
                        visRect.x = Math.max(0, vSize.width - visRect.width);
                    } else if (visRect.x < 0) {
                        visRect.x = 0;
                    }
                } else {
                    visRect.x -= (amount * direction);
                    if (visRect.width > vSize.width) {
                        visRect.x = vSize.width - visRect.width;
                    } else {
                        visRect.x = Math.max(0, Math.min(vSize.width - visRect.width, visRect.x));
                    }
                }
            }
            vp.setViewPosition(visRect.getLocation());
        }
    }

}
