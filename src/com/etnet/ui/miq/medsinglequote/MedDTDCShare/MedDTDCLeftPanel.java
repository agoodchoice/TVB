package com.etnet.ui.miq.medsinglequote.MedDTDCShare;

import info.clearthought.layout.TableLayout;

import java.awt.Color;

import javax.swing.JPanel;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.AbstractControlPanel;
import com.etnet.ui.comm.Screen;

public class MedDTDCLeftPanel extends AbstractControlPanel {

    MedDTDCBidAskSummaryPanel bidAskSummaryPanel; // should be removed
    MedDTDCTransactionPanel transactionPanel; // should be removed
    JPanel blankPanel = new JPanel();
    JPanel buttomPanel = new JPanel();

    MedDTDCTabPanel tabPanel;

    JPanel bidAskSummaryQueue_ext = null;
    JPanel tranQueue_ext = null;

    private boolean OpenModel4PriceDepth = true;

    public MedDTDCLeftPanel(Screen screen, MedDTDCTabPanel tabPanel) {
        this.screen = screen;
        this.tabPanel = tabPanel;
        this.createGUI();
        this.setFont();
        this.setText();
        this.setColor();
        this.mappingFieldToComponent();
    }

    public void changeSecCode() {
        bidAskSummaryPanel.regFieldForDTDC(tabPanel.getDTDCCode());
        transactionPanel.regFieldForDTDC(tabPanel.getDTDCCode());
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        if ((screen != null) && (tabPanel.getDTDCCode() != null)) {
            bidAskSummaryPanel.unRegFieldForDTDC(tabPanel.getDTDCCode());
            transactionPanel.unRegFieldForDTDC(tabPanel.getDTDCCode());
            super.unRegFieldsToScreen(bSubmit);
        }
    }

    public void regFieldsToScreen(boolean bSubmit) {
        if ((screen != null) && (tabPanel.getDTDCCode() != null)) {
            this.bidAskSummaryPanel.regFieldForDTDC(tabPanel.getDTDCCode());
            this.transactionPanel.regFieldForDTDC(tabPanel.getDTDCCode());
            super.regFieldsToScreen(bSubmit);
        }
    }

    /**
     * Hide the summaryDataLayer if isHide flag is true.
     * 
     * @param isHide
     */

    public void changeLayout() {
        boolean currOpenModel4PriceDepth = bidAskSummaryPanel.getOpenModel();
        final double BH = 284D;
        double upperHeight = 124D / BH;
        double[][] wholeSize = { { TableLayout.FILL }, { upperHeight, TableLayout.FILL } };
        this.setLayout(new TableLayout(wholeSize));
        this.removeAll();
        this.add(bidAskSummaryPanel, "0,0");
        // unRegFieldsToScreen(true);

        if (currOpenModel4PriceDepth) {
            double buttomHeight = 160D;
            double b0 = 72D / buttomHeight;
            double b1 = 86D / buttomHeight;

            bidAskSummaryQueue_ext = bidAskSummaryPanel.getBidAskSummaryQueue_ext();
            double[][] buttomSize = { { TableLayout.FILL, 15 }, { b0, b1, TableLayout.FILL } };
            buttomPanel.setLayout(new TableLayout(buttomSize));

            buttomPanel.removeAll();
            buttomPanel.add(bidAskSummaryQueue_ext, "0,0");
            buttomPanel.add(blankPanel, "1,0");
            buttomPanel.add(transactionPanel, "0,1,1,1");
            buttomPanel.revalidate();
            buttomPanel.repaint();
            this.add(buttomPanel, "0,1");

            if (this.OpenModel4PriceDepth != currOpenModel4PriceDepth) {
                this.OpenModel4PriceDepth = currOpenModel4PriceDepth;
                transactionPanel.setOpenModel(!currOpenModel4PriceDepth);
                this.revalidate();
                this.repaint();
            }
            this.revalidate();
            this.repaint();

        } else {
            double buttomHeight = 160D;
            double b0 = 86 / buttomHeight;
            double b1 = 74 / buttomHeight;
            tranQueue_ext = transactionPanel.getTranQueue_ext();

            double[][] buttomSize = { { TableLayout.FILL, 3 }, { b0, b1, TableLayout.FILL } };
            buttomPanel.setLayout(new TableLayout(buttomSize));
            buttomPanel.removeAll();

            buttomPanel.add(transactionPanel, "0,0,1,0");
            buttomPanel.add(tranQueue_ext, "0,1");
            tranQueue_ext.revalidate();
            buttomPanel.revalidate();
            buttomPanel.repaint();

            this.add(buttomPanel, "0,1");

            if (this.OpenModel4PriceDepth != currOpenModel4PriceDepth) {
                this.OpenModel4PriceDepth = currOpenModel4PriceDepth;
                transactionPanel.setOpenModel(!currOpenModel4PriceDepth);
                this.revalidate();
                this.repaint();
            }
            this.setBackground(Color.RED);
            this.revalidate();
            this.repaint();
        }
        setColor();
    }

    private void createGUI() {
        this.setOpaque(true);
        /* BidAskSummaryPanel */
        bidAskSummaryPanel = new MedDTDCBidAskSummaryPanel(this.screen);
        bidAskSummaryPanel.setOutsideControlPanel(this);

        /* TransactionPanel */
        transactionPanel = new MedDTDCTransactionPanel(this.screen, 5, 5, true, false);
        transactionPanel.setOutsideControlPanel(this);
        transactionPanel.setTranQueue_ext(5, 5);

        changeLayout();
    }

    @Override
    public void clearData() {
        bidAskSummaryPanel.clearData();
        transactionPanel.clearData();
    }

    public void reconnect() {
        this.inactive();
        this.active();
    }

    public void setColor() {
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color backgroundColour_ext = ResManager.getColor("BackgroundColour_ext");
        Color backgroundColour = ResManager.getColor("BackgroundColour");

        this.setBackground(backgroundColour);
        blankPanel.setForeground(backgroundColour_ext);
        blankPanel.setBackground(backgroundColour_ext);
        bidAskSummaryPanel.setColor();
        transactionPanel.setColor();
        buttomPanel.setBackground(valueBGColor);
        this.revalidate();
        this.repaint();
    }

    public void setFont() {
        bidAskSummaryPanel.setFont();
        transactionPanel.setFont();
    }

    public void setText() {
        bidAskSummaryPanel.setText();
        transactionPanel.setText();

    }

    /**
     * InActive this panel, it will unregister field ID and send unSubscribe request.
     */
    public void inactive() {
        transactionPanel.inactive();
        bidAskSummaryPanel.inactive();
    }

    public void active() {
        bidAskSummaryPanel.revalidate();
        bidAskSummaryPanel.repaint();
        transactionPanel.active();
        bidAskSummaryPanel.active();

    }

}
