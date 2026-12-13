package org.jfree.util;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.util.Map;

@SuppressWarnings("unchecked")
public final class TextDrawUtil {

    private static Map<Object, Object> desktopHintsMap;

    private TextDrawUtil() {

    }

    static {
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        Object obj = toolkit.getDesktopProperty("awt.font.desktophints");
        if (obj instanceof Map) {
            desktopHintsMap = (Map<Object, Object>) obj;
        }
    }

    public static void drawString2D(Graphics2D g, String str, float x, float y) {
        drawString(g, str, x, y);
    }

    public static void drawString(Graphics g, String str, float x, float y) {
        Graphics2D graphics2d1 = (Graphics2D) g;
        if (desktopHintsMap != null) {
            Object aaHint = desktopHintsMap.get(RenderingHints.KEY_TEXT_ANTIALIASING);
            Object obj1 = graphics2d1.getRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING);
            if (aaHint != obj1)
                graphics2d1.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, aaHint);
            else
                obj1 = null;
            graphics2d1.drawString(str, x, y);
            if (obj1 != null)
                graphics2d1.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, obj1);
        } else {
            graphics2d1.drawString(str, x, y);
        }
    }
}
