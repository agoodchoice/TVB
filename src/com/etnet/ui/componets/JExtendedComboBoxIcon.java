/*
 * Created on 2006-12-12
 * 
 * TODO To change the template for this generated file go to Window - Preferences - Java - Code Style - Code Templates
 */
package com.etnet.ui.componets;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;

import javax.swing.JComponent;
import javax.swing.plaf.metal.MetalComboBoxIcon;
import javax.swing.plaf.metal.MetalLookAndFeel;

/**
 * @author Administrator TODO To change the template for this generated type comment go to Window - Preferences - Java -
 *         Code Style - Code Templates
 */
public class JExtendedComboBoxIcon extends MetalComboBoxIcon {
    private Color ableColor = MetalLookAndFeel.getControlInfo();

    private Color disableColor = MetalLookAndFeel.getControlShadow();

    int width = 0;

    int height = 0;

    boolean iconVisible = true;

    public JExtendedComboBoxIcon() {
        this(true, 0, 0);
    }

    public JExtendedComboBoxIcon(boolean iconVisible, int width, int height) {
        this.iconVisible = iconVisible;
        this.width = width;
        this.height = height;
    }

    public void setColor(Color ableColor, Color disableColor) {
        this.ableColor = ableColor;
        this.disableColor = disableColor;
    }

    public void paintIcon(Component c, Graphics g, int x, int y) {
        if (!iconVisible)
            return;
        JComponent component = (JComponent) c;
        int iconWidth = getIconWidth();

        g.translate(x, y);

        g.setColor(component.isEnabled() ? ableColor : disableColor);
        g.drawLine(0, 0, iconWidth - 1, 0);
        g.drawLine(1, 1, 1 + (iconWidth - 3), 1);
        g.drawLine(2, 2, 2 + (iconWidth - 5), 2);
        g.drawLine(3, 3, 3 + (iconWidth - 7), 3);
        g.drawLine(4, 4, 4 + (iconWidth - 9), 4);
        g.translate(-x, -y);
    }

    public int getIconHeight() {
        return iconVisible ? super.getIconHeight() : height;
    }

    public int getIconWidth() {
        return iconVisible ? super.getIconWidth() : width;
    }
};
