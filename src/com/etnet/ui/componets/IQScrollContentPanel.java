package com.etnet.ui.componets;

import java.awt.Container;
import java.awt.Dimension;

import com.etnet.ui.comm.IQPanel;

public class IQScrollContentPanel extends IQPanel {
    double xRatio = 1.0;
    double yRatio = 1.0;
    double ratio = 1.0;

    int baseWidth = -1;
    int baseHeight = -1;
    int baseFontSize = -1;

    public IQScrollContentPanel() {
        super();
    }

    public int getBaseHeight() {
        return baseHeight;
    }

    @Override
    public Dimension getPreferredSize() {
        // return super.getPreferredSize();

        Dimension dim = super.getPreferredSize();
        // System.out.println("[IQScrollContentPanel] dim-0 = " + dim);
        Container c = this.getParent();
        // System.out.println("[IQScrollContentPanel] dim-1 = " + c.getWidth());
        dim.setSize(c.getWidth() + (c.getWidth() * 0.1), dim.getHeight() * this.ratio);
        // System.out.println("[IQScrollContentPanel] dim-2 = " + dim);
        // dim.setSize(c.getWidth() + (c.getWidth() * 0.1), dim.getHeight() + (dim.getHeight() * 0.1));
        // System.out.println("[IQScrollContentPanel] dim-3 = " + dim);
        return dim;
    }

    public int getBaseWidth() {
        return baseWidth;
    }

    public void setBaseHeight(int baseHeight) {
        this.baseHeight = baseHeight;
    }

    public void setBaseWidth(int baseWidth) {
        this.baseWidth = baseWidth;
    }

    @Override
    public void clearData() {
        // TODO Auto-generated method stub

    }

    public double getXratio() {
        return xRatio;
    }

    public void setXratio(double xRatio) {
        this.xRatio = xRatio;
    }

    public double getYRatio() {
        return yRatio;
    }

    public void setYratio(double yRatio) {
        this.yRatio = yRatio;
    }

    public double getRatio() {
        return ratio;
    }

    public void setRatio(double ratio) {
        this.ratio = ratio;
    }

    // @Override
    // public void setBounds(int x, int y, int width, int height)
    // {
    // if (((baseWidth == -1) || (baseHeight == -1)) && ((width > 0) && (height > 0)))
    // {
    // baseWidth = width;
    // baseHeight = height;
    // // System.err.println(region + "setBase: baseWidth = " + baseWidth +
    // // ", baseHeight = " + baseHeight);
    // }
    // super.setBounds(x, y, width, height);
    // }
}