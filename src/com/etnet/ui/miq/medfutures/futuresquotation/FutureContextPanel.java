package com.etnet.ui.miq.medfutures.futuresquotation;

import info.clearthought.layout.TableLayout;

import java.awt.Dimension;

import javax.swing.JPanel;

public class FutureContextPanel extends JPanel {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    public double w = 620;
    public double h = 288;// 325;

    @Override
    public Dimension getPreferredSize() {
        int[] totalSize = MedFutureTablePanel.getColumnBSize();
        int totalWidth = 0;
        for (int i = 0; i < totalSize.length; i++) {
            totalWidth += totalSize[i];
        }
        w = totalWidth;
        return new Dimension((int) (w * TableLayout.miqXRatio), (int) (h * TableLayout.miqYRatio));
    }

    public void setPreferredSize(double w, double h) {
        this.w = w;
        this.h = h;
    }
}
