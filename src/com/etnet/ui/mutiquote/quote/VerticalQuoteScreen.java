package com.etnet.ui.mutiquote.quote;

import info.clearthought.layout.TableLayout;

import javax.swing.JTextField;

import com.etnet.ui.ashare.multiquote.panel.VerticalQuoteASharePanel;
import com.etnet.ui.comm.IQLayer;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.quote.special.QuarterQuoteHeaderPanel;
import com.etnet.ui.singlequote.HeaderPanel;

public class VerticalQuoteScreen extends HorizontalQuoteScreen {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    public VerticalQuoteScreen(IQViewPortControlBar controlBar) {
        super(controlBar);
    }

    public VerticalQuoteScreen(IQViewPortControlBar controlBar, IQViewPort viewPort) {
        super(controlBar, viewPort);
    }

    protected void createGUI() {
        headerPanel = new QuarterQuoteHeaderPanel(this, controlBar);
        this.setHeaderPanel(headerPanel);
        hShareQuotePanel = new VerticalQuoteHSharePanel(this);
        aShareQuotePanel = new VerticalQuoteASharePanel(this);
        layer = new IQLayer();
        layer.addLayer("0", hShareQuotePanel);
        layer.addLayer("1", aShareQuotePanel);

        final double BH = 590D;
        double[][] size = { { TableLayout.FILL }, { 40 / BH, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(headerPanel, "0, 0");
        this.add(layer, "0, 1");
    }

    public HeaderPanel getQuarterQuoteHeaderPanel() {
        return headerPanel;
    }

    public JTextField getTextField() {
        return getQuarterQuoteHeaderPanel().getTextField();
    };

    public void destroy() {
        hShareQuotePanel.destroy();
        aShareQuotePanel.destory();
    }
}
