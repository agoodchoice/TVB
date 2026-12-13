package com.etnet.ui.mutiquote.quote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;

import javax.swing.JPanel;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.AbstractControlPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.singlequote.BidAskSummaryPanel;
import com.etnet.ui.singlequote.TransactionPanel;

public class ControlPanel extends AbstractControlPanel {

    protected BidAskSummaryPanel bidAskSummaryPanel;
    protected TransactionPanel transactionPanel;
    private boolean OpenModel4PriceDepth;
    JPanel blankPanel = new JPanel();

    public BidAskSummaryPanel getBidAskSummaryPanel() {
        return this.bidAskSummaryPanel;
    }

    public TransactionPanel getTransactionPanel() {
        return this.transactionPanel;
    }

    public ControlPanel(Screen screen) {
        this.screen = screen;
        createGUI();
    }

    protected void createGUI() {

        bidAskSummaryPanel = new BidAskSummaryPanel(this.screen, 230, 320); // we need to give paramete to this class.

        // bidAskSummaryPanel.setBidAskSummaryQueue_ext(4,5);//Row count =4 and dataFromIndex =5
        bidAskSummaryPanel.setOutsideControlPanel(this);

        transactionPanel = new TransactionPanel(this.screen, 1, 5, false, false); // --->10T

        transactionPanel.setOutsideControlPanel(this);

        bidAskSummaryPanel.setOpenModel(false);
        transactionPanel.setOpenModel(true);

        changeLayout();
    }

    public void changeLayout() {
        // System.err.println("changeLayout is called!");
        boolean currOpenModel4PriceDepth = bidAskSummaryPanel.getOpenModel();// default is OpenMode
        JPanel bidAskSummaryQueue_ext = bidAskSummaryPanel.getBidAskSummaryQueue_ext();
        if (currOpenModel4PriceDepth) {
            int h0 = 54; // -->bidAskHeadPanel
            // int h1 = 16 * 6 + 7;
            // int h2 = 16 * 4;
            // int h3 = 16 * 2;

            int h1 = 15 * 6 + 4;
            int h2 = 15 * 5;
            int h3 = 15 * 2;

            double BH = h0 + h1 + h2 + h3; // 199 + 54

            double[][] size = { { TableLayout.FILL, 15 }, { TableLayout.FILL, h1 / BH, h2 / BH, h3 / BH } };

            this.setLayout(new TableLayout(size));
            this.add(bidAskSummaryPanel, "0, 0,1,1"); // we should change this later
            this.add(bidAskSummaryQueue_ext, "0, 2, 0, 2"); // h2

            this.add(blankPanel, "1, 2, 1, 2");

            this.add(transactionPanel, "0,3, 1,3");

        } else {
            int h0 = 54; // -->bidAskHeadPanel
            int h1 = 15 * 6 + 4;
            int h2 = 15 * 5;
            int h3 = 15 * 2;

            double BH = h0 + h1 + h2 + h3; // 199 + 54

            double[][] size = { { TableLayout.FILL, 15 }, { TableLayout.FILL, h1 / BH, h2 / BH, h3 / BH } };

            this.setLayout(new TableLayout(size));
            this.add(bidAskSummaryPanel, "0, 0,1,1"); // we should change this later
            this.add(transactionPanel, "0,2, 1,3");

        }

        if (this.OpenModel4PriceDepth != currOpenModel4PriceDepth) {
            this.OpenModel4PriceDepth = currOpenModel4PriceDepth;
            transactionPanel.setOpenModel(!currOpenModel4PriceDepth);
            this.revalidate();
        }
    }

    public void clearData() {

    }

    public void setColor() {
        Color backgroundColour = ResManager.getColor("BackgroundColour");
        this.setOpaque(true);
        this.setBackground(backgroundColour);

        Color backgroundColour_ext = ResManager.getColor("BackgroundColour_ext");
        this.blankPanel.setForeground(backgroundColour_ext);
        this.blankPanel.setBackground(backgroundColour_ext);

    }
}
