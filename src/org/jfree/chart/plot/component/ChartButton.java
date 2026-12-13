package org.jfree.chart.plot.component;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Paint;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.Rectangle2D;

import javax.swing.ImageIcon;

import org.jfree.chart.entity.EntityCollection;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.ui.RectangleAnchor;
import org.jfree.ui.Size2D;

public class ChartButton {

    private String action;
    private Object parent;
    private String tooltip;
    private double width = 8;
    private ImageIcon icon;
    private transient Stroke stroke;
    private transient Paint paint = new Color(90, 156, 206);
    private ImageIcon buttonImagee = new ImageIcon();
    private double resizeWidth;
    private double resizeHeight;
    private double ratio = 1;

    public ChartButton(String iconPath, String action, Object parent) {
        icon = new ImageIcon(getClass().getClassLoader().getResource(iconPath));
        this.action = action;
        this.parent = parent;
        configImageSize(ratio);
    }

    public String getAction() {
        return action;
    }

    public Object getParent() {
        return parent;
    }

    public String getTooltip() {
        return tooltip;
    }

    public void setTooltip(String tooltip) {
        this.tooltip = tooltip;
    }

    public Stroke getStroke() {
        return stroke;
    }

    public void setStroke(Stroke stroke) {
        this.stroke = stroke;
    }

    public Paint getPaint() {
        return paint;
    }

    public void setPaint(Paint paint) {
        this.paint = paint;
    }

    public double getWidth() {
        return resizeWidth;
    }

    public double getHeight() {
        return resizeHeight;
    }

    public void setRatio(double ratio, double ratioX, double ratioY) {
        if (ratio == this.ratio) {
            return;
        }
        this.ratio = ratio;
        configImageSize(ratio);
    }

    private void configImageSize(double ratio) {
        resizeWidth = icon.getIconWidth() * ratio;
        resizeHeight = icon.getIconHeight() * ratio;
        if (resizeWidth > 1 && resizeHeight > 1) {
            Image resizeImage = icon.getImage().getScaledInstance((int) resizeWidth, (int) resizeHeight,
                                                                  Image.SCALE_SMOOTH);
            buttonImagee.setImage(resizeImage);
        }
    }

    public void draw(final Graphics2D g2, final float x, final float y, int rendererIndex, PlotRenderingInfo info) {
        final Size2D d2 = new Size2D(resizeWidth, resizeHeight);
        final Rectangle2D bounds = RectangleAnchor.createRectangle(d2, x, y, RectangleAnchor.BOTTOM_RIGHT);
        g2.setPaint(this.paint);
//        g2.fill(bounds);
        g2.drawImage(buttonImagee.getImage(), (int) bounds.getX() + 1, (int) bounds.getY() + 1, null);
        addEntity(info, bounds, rendererIndex, this);
    }

    protected void addEntity(PlotRenderingInfo info, Shape hotspot, int rendererIndex, ChartButton button) {
        if (info == null) {
            return;
        }
        EntityCollection entities = info.getOwner().getEntityCollection();
        if (entities == null) {
            return;
        }
        ButtonEntity entity = new ButtonEntity(hotspot, rendererIndex, button);
        entities.add(entity);
    }

    public double getRatio() {
        return this.ratio;
    }
}
