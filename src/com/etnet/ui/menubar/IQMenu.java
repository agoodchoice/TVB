package com.etnet.ui.menubar;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.SwingConstants;

import com.etnet.ui.componets.IQLabel;

public class IQMenu extends IQLabel {
    private Icon bgImageIcon;
    private int baseWidth = -1;
    private int baseHeight = -1;
    private double xRatio = 1.0;
    private double yRatio = 1.0;
    private boolean isSelected = false;

    protected IQLabel menuTxtLabel = new IQLabel();
    private IQPopupMenu popupMenu = null;
    private boolean isPopup = false;
    private String name;
    private Integer funcViewID;
    private Object screenOption;

    private ImageIcon normalArrowIcon = null;
    private ImageIcon highlightArrowIcon = null;

    public IQMenu() {
        super();
        menuTxtLabel.setHorizontalTextPosition(SwingConstants.LEFT);
        this.setLayout(new TableLayout(new double[][] { { 5, TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(menuTxtLabel, "1, 0");
        this.setBaseSize(100, 24);
    }

    public IQMenu(String text) {
        this();
        this.setText(text);
    }

    @Override
    public void setForeground(Color fg) {
        if (menuTxtLabel != null)
            menuTxtLabel.setForeground(fg);
    }

    @Override
    public void setText(String text) {
        if (text != null) {
            if (menuTxtLabel != null)
                menuTxtLabel.setText(text);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        if ((isSelected == true) && (bgImageIcon != null)) {
            // Graphics2D g2d = (Graphics2D) g;
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            xRatio = this.getWidth() / (double) baseWidth;
            yRatio = this.getHeight() / (double) baseHeight;

            g2d.scale(xRatio, yRatio);
            bgImageIcon.paintIcon(this, g2d, 0, 0);
            g2d.scale(1.0 / xRatio, 1.0 / yRatio);
            g2d.setPaintMode();
        }
        super.paintComponent(g);
    }

    public void setBaseSize(int baseWidth, int baseHeight) {
        if ((baseWidth > 0) && (baseHeight > 0)) {
            this.baseWidth = baseWidth;
            this.baseHeight = baseHeight;
        } else {
            System.err.println("the base size is invalidate !");
        }
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean isSelected) {
        this.isSelected = isSelected;
        if (isSelected) {
            if (highlightArrowIcon != null) {
                this.setIcon(highlightArrowIcon);
            }
        } else {
            if (normalArrowIcon != null) {
                this.setIcon(normalArrowIcon);
            }
        }
        this.repaint();
    }

    public Icon getBgImageIcon() {
        return bgImageIcon;
    }

    public void setBgImageIcon(Icon bgImageIcon) {
        this.bgImageIcon = bgImageIcon;
    }

    public IQPopupMenu getPopupMenu() {
        return popupMenu;
    }

    public void setPopupMenu(IQPopupMenu popupMenu) {
        this.popupMenu = popupMenu;
    }

    public boolean isPopup() {
        return isPopup;
    }

    public void setPopup(boolean isPopup) {
        this.isPopup = isPopup;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getFuncViewID() {
        return funcViewID;
    }

    public void setFuncViewID(Integer funcViewID) {
        this.funcViewID = funcViewID;
    }

    public IQMenu(String text, Icon icon, int horizontalAlignment) {
        super(text, icon, horizontalAlignment);
    }

    public IQMenu(String text, int horizontalAlignment) {
        super(text, horizontalAlignment);
    }

    public IQMenu(Icon image, int horizontalAlignment) {
        super(image, horizontalAlignment);
    }

    public IQMenu(Icon image) {
        super(image);
    }

    public void setIcon(Icon icon) {
        if (menuTxtLabel != null)
            menuTxtLabel.setIcon(icon);
    }

    public void setBaseIcon(Icon icon)
    {
        if(menuTxtLabel != null)
            menuTxtLabel.setIcon(new ScaleIcon(icon, menuTxtLabel.getIconTextGap()));
    }
    
    public void setIconTextGap(int iconTextGap) {
        if (menuTxtLabel != null)
            menuTxtLabel.setIconTextGap(iconTextGap);
    }

    public Object getScreenOption() {
        return screenOption;
    }

    public void setScreenOption(Object screenOption) {
        this.screenOption = screenOption;
    }

    public ImageIcon getNormalArrowIcon() {
        return normalArrowIcon;
    }

    public void setNormalArrowIcon(ImageIcon normalArrowIcon) {
        this.normalArrowIcon = normalArrowIcon;
    }

    public ImageIcon getHighlightArrowIcon() {
        return highlightArrowIcon;
    }

    public void setHighlightArrowIcon(ImageIcon highlightArrowIcon) {
        this.highlightArrowIcon = highlightArrowIcon;
    }
    
	private static class ScaleIcon implements Icon {
		private Icon icon;
		private int gap;

		public int getIconHeight() {
			return icon.getIconHeight();
		}

		public int getIconWidth() {
			return icon.getIconWidth();
		}

		public void paintIcon(Component c, Graphics g, int x, int y) {
			float wid = c.getWidth() - gap;

			float hei = c.getHeight();
			int iconWid = icon.getIconWidth();
			int iconHei = icon.getIconHeight();
			Graphics2D g2d = (Graphics2D) g;
			g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			
			double xRatio = wid / (float) iconWid;
			double yRatio = hei / (float) iconHei;
			
			double ratio = xRatio < yRatio ? xRatio:yRatio;
			
			g2d.scale(ratio, ratio);
			
			icon.paintIcon(c, g2d, 0, 0);
			
			g2d.scale(1.0/ratio, 1.0/ratio);
			
			g2d.setPaintMode();
		}

		public ScaleIcon(Icon icon, int gap) {
			this.icon = icon;
			this.gap = gap;
		}
	}

}
