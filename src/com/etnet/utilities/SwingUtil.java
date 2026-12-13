package com.etnet.utilities;

import java.awt.Container;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.Window;
import java.util.Map;

import javax.swing.JComponent;

public final class SwingUtil {

    private static Map desktopHintsMap;

    private SwingUtil() {

    }

    static {
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        desktopHintsMap = (Map) toolkit.getDesktopProperty("awt.font.desktophints");
    }

    public static void drawString2D(Graphics2D g, String str, float x, float y) {
        drawString(g, str, x, y);
    }

    public static void drawString(Graphics g, String str, float x, float y) {
        Graphics2D graphics2d1 = (Graphics2D) g;
        if (desktopHintsMap != null) {
            Object obj = null;
            Object aaHint = desktopHintsMap.get(RenderingHints.KEY_TEXT_ANTIALIASING);
            // Object lcdContrastHint = desktopHintsMap.get(RenderingHints.KEY_TEXT_LCD_CONTRAST);
            Object obj1 = graphics2d1.getRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING);
            if (aaHint != obj1)
                graphics2d1.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, aaHint);
            else
                obj1 = null;
            // if (lcdContrastHint != null) {
            // obj = graphics2d1.getRenderingHint(RenderingHints.KEY_TEXT_LCD_CONTRAST);
            // if (lcdContrastHint.equals(obj))
            // obj = null;
            // else
            // graphics2d1.setRenderingHint(RenderingHints.keyKEY_TEXT_LCD_CONTRAST, lcdContrastHint);
            // }
            graphics2d1.drawString(str, x, y);
            if (obj1 != null)
                graphics2d1.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, obj1);
            // if (obj != null)
            // graphics2d1.setRenderingHint(RenderingHints.KEY_TEXT_LCD_CONTRAST, obj);
        } else {
            graphics2d1.drawString(str, x, y);
        }
    }

    public static Window getWindow(JComponent component) {
        Container parent = component.getParent();
        while (parent != null) {
            if (parent instanceof Window) {
                return (Window) parent;
            }
            parent = parent.getParent();
        }
        return null;
    }
}
