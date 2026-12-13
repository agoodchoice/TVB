package com.etnet.ui.chart;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.AbstractButton;
import javax.swing.ButtonModel;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.LookAndFeel;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;

public class ScaleIconButtonUI extends BasicButtonUI {
    private final static ScaleIconButtonUI buttonUI = new ScaleIconButtonUI();

    public static ComponentUI createUI(JComponent c) {
        return buttonUI;
    }

    protected void installDefaults(AbstractButton b) {
        LookAndFeel.installProperty(b, "rolloverEnabled", Boolean.TRUE);
    }

    protected void installListeners(AbstractButton b) {
        super.installListeners(b);
    }

    protected void uninstallListeners(AbstractButton b) {
        super.uninstallListeners(b);
    }

    public void paint(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;

        g.setColor(b.getForeground());
        g.setFont(b.getFont());

        final Icon icon = getIcon(b);
        if (icon != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            double xRatio = b.getWidth() / (double) icon.getIconWidth();
            double yRatio = b.getHeight() / (double) icon.getIconHeight();

            g2.scale(xRatio, yRatio);
            icon.paintIcon(b, g2, 0, 0);
            g2.scale(1.0 / xRatio, 1.0 / yRatio);
            g2.setPaintMode();
        } else {
            super.paint(g, c);
        }
    }

    public static ScaleIconButtonUI getDefaultUI() {
        return buttonUI;
    }

    protected Icon getIcon(AbstractButton b) {
        Icon icon = getEnabledIcon(b);

        ButtonModel model = b.getModel();
        Icon tmpIcon = null;

        if (!model.isEnabled()) {
            tmpIcon = getDisabledIcon(b);
        } else if (model.isPressed() && model.isArmed()) {
            tmpIcon = getPressedIcon(b);
        } else if (b.isRolloverEnabled() && model.isRollover()) {
            tmpIcon = getRolloverIcon(b);
        } else if (model.isSelected()) {
            tmpIcon = getSelectedIcon(b);
        }
        if (tmpIcon != null) {
            icon = tmpIcon;
        }
        return icon;
    }

    private Icon getRolloverIcon(AbstractButton b) {
        ButtonModel model = b.getModel();
        Icon tmpIcon;
        if (model.isSelected()) {
            tmpIcon = b.getRolloverSelectedIcon();
            if (tmpIcon == null) {
                tmpIcon = getSelectedIcon(b);
            }
        } else {
            tmpIcon = b.getRolloverIcon();
        }
        return tmpIcon;
    }

    private Icon getSelectedIcon(AbstractButton b) {
        Icon tmpIcon = b.getSelectedIcon();
        return tmpIcon;
    }

    private Icon getPressedIcon(AbstractButton b) {
        Icon tmpIcon;
        tmpIcon = b.getPressedIcon();
        if (tmpIcon == null) {
            tmpIcon = getSelectedIcon(b);
        }
        return tmpIcon;
    }

    private Icon getDisabledIcon(AbstractButton b) {
        ButtonModel model = b.getModel();
        Icon tmpIcon;
        if (model.isSelected()) {
            tmpIcon = b.getDisabledSelectedIcon();
        } else {
            tmpIcon = b.getDisabledIcon();
        }
        return tmpIcon;
    }

    private Icon getEnabledIcon(AbstractButton b) {
        return b.getIcon();
    }
}
