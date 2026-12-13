package com.etnet.ui.miq.medfutures.dualfuture;

import info.clearthought.layout.TableLayout;

import java.awt.Dimension;

import com.etnet.ui.miq.medfutures.futuresquotation.FutureContextPanel;
import com.etnet.ui.miq.medfutures.futuresquotation.MedFutureTablePanel;

public class DualFutureContextPanel extends FutureContextPanel {

    private static final long serialVersionUID = 1L;

    @Override
    public Dimension getPreferredSize() {
        int[] totalSize = MedFutureTablePanel.getColumnASize();
        int totalWidth = 0;
        for (int i = 0; i < totalSize.length; i++) {
            totalWidth += totalSize[i];
        }
        w = totalWidth;
        return new Dimension((int) (w * TableLayout.xRatio), (int) (h * TableLayout.yRatio));
    }
}
