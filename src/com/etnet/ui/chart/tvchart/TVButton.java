package com.etnet.ui.chart.tvchart;

import java.awt.Font;
import java.awt.Image;

import javax.swing.Action;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.UIManager;

import com.etnet.ui.chart.commchart.panel.ResizeInterface;
import com.etnet.ui.componets.Resizable;

public class TVButton extends JButton implements Resizable, ResizeInterface {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    Font baseFont = null;
    private double ratio = 1;
    private ImageIcon resizeIcon = new ImageIcon();
    private ImageIcon baseIncon = new ImageIcon();

    public TVButton() {
        super();
    }

    public TVButton(Action a) {
        super(a);
    }

    public TVButton(Icon icon) {
        super(icon);
    }

    public TVButton(String text, Icon icon) {
        super(text, icon);
    }

    public TVButton(String text) {
        super(text);
    }

    public void setFont(Font font) {
        if (baseFont == null)
            this.setBaseFont(font);
        super.setFont(font);
    }

    public Font getBaseFont() {
        return baseFont;
    }

    public void setBaseFont(Font baseFont) {
        this.baseFont = baseFont;
    }

    public void setBaseIncon(ImageIcon baseIncon) {
        this.baseIncon = baseIncon;
        super.setIcon(baseIncon);
    }

    public void setRatio(double ratio, double ratio2, double ratio3) {
        if (this.ratio != ratio) {
            if (baseIncon != null) {
                int resizeWidth = (int) (baseIncon.getIconWidth() * ratio * 0.8);
                int resizeHeight = (int) (baseIncon.getIconHeight() * ratio * 0.8);
                if (resizeWidth > 0 && resizeHeight > 0) {
                    resizeIcon.setImage(baseIncon.getImage().getScaledInstance(resizeWidth, resizeHeight,
                                                                               Image.SCALE_SMOOTH));
                }
                super.setIcon(resizeIcon);
                super.setDisabledIcon(UIManager.getLookAndFeel().getDisabledIcon(this, resizeIcon));
            }
        }
        this.ratio = ratio;
    }
}
