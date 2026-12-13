package com.etnet.ui.futures.multQuoteFutures;

import info.clearthought.layout.TableLayout;

import java.awt.Dimension;

import javax.swing.JPanel;

public class MultiFutContextPanel extends JPanel {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    // double w = 870;
    double w = 868;
    double h = 320;

    @Override
    public Dimension getPreferredSize() {
        return new Dimension((int) (w * TableLayout.xRatio), (int) (h * TableLayout.yRatio));
    }

    public void setPreferredSize(double w, double h) {
        this.w = w;
        this.h = h;
    }
}
