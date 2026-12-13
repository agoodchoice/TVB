package com.etnet.newsscreen;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;

import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

/**
 * @classname : NewsScrollPane.java
 * @author : chris
 * @version :
 * @data : 2010-12-7
 */
public class NewsScrollPane extends JScrollPane {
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
                int preVisRectY = visRect.y;
                visRect.y += (amount * direction);
                if ((visRect.y + visRect.height) > vSize.height) {
                    visRect.y = Math.max(0, vSize.height - visRect.height);
                    if (preVisRectY == visRect.y) {
                        visRect.y = 0;
                    }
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
