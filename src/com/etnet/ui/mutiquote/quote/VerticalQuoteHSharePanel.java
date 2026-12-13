package com.etnet.ui.mutiquote.quote;

import info.clearthought.layout.TableLayout;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQTabbedPane;
import com.etnet.ui.mutiquote.MutiQuoteScreen;

public class VerticalQuoteHSharePanel extends HorizontalHShareQuotePanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    public VerticalQuoteHSharePanel(Screen screen) {
        super(screen);
    }

    protected void layoutGUI() {
        this.removeAll();
        bigTabbedPane.setCurrStyle(IQTabbedPane.TOP_STYLE);
        bigTabbedPane.setDivideRatio(0.08);
        final double BW = (890D - MutiQuoteScreen.getDividerSize()) / 2;
        final double BH = 550D;
        double[][] size = { { (210 + 15) / BW, 1, TableLayout.FILL }, { 150 / BH, 1, 100 / BH, 1, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(commonDataPanel, "0, 0, 0, 2");
        this.add(controlPanel, "2,0,2, 2");
        this.add(bigTabbedPane, "0, 4, 2, 4");
    }
}
