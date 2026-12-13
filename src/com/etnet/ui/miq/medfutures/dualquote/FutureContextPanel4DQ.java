package com.etnet.ui.miq.medfutures.dualquote;

import info.clearthought.layout.TableLayout;

import java.awt.Dimension;

import com.etnet.ui.miq.medfutures.futuresquotation.FutureContextPanel;
import com.etnet.ui.miq.medfutures.futuresquotation.MedFutureTablePanel;

public class FutureContextPanel4DQ extends FutureContextPanel {

    private static final long serialVersionUID = 1L;
    public double w = 610;
    // double h = 330;
    public double h = 124;

    @Override
    public Dimension getPreferredSize() {
        int[] totalSize = MedFutureTablePanel.getColumnBSize();
        int totalWidth = 0;
        for (int i = 0; i < totalSize.length; i++) {
            totalWidth += totalSize[i];
        }
        w = totalWidth;
        return new Dimension((int) (w * TableLayout.xRatio), (int) (h * TableLayout.yRatio));
    }

    @Override
    public void setPreferredSize(double w, double h) {
        this.w = w;
        this.h = h;
    }
}
