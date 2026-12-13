package com.etnet.ui.miq.medsinglequote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;

import javax.swing.JPanel;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.AbstractControlPanel;
import com.etnet.ui.comm.IQLayer;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.singlequote.BidAskSummaryPanel;
import com.etnet.ui.singlequote.TransactionPanel;

public class MiddlePanel extends AbstractControlPanel {
    BidAskSummaryPanel bidAskSummaryPanel = null;
    TransactionPanel transactionPanel = null;
    IQLayer analyticalDataLayer = null;
    private boolean OpenModel4PriceDepth = true;

    JPanel blankPanel = new JPanel();

    public BidAskSummaryPanel getBidAskSummaryPanel() {
        return bidAskSummaryPanel;
    }

    public TransactionPanel getTransactionPanel() {
        return transactionPanel;
    }

    public IQLayer getAnalyticalDataLayer() {
        return analyticalDataLayer;
    }

    public void setBidAskSummaryPanel(BidAskSummaryPanel bidAskSummaryPanel) {
        this.bidAskSummaryPanel = bidAskSummaryPanel;
    }

    public void setTransactionPanel(TransactionPanel transactionPanel) {
        this.transactionPanel = transactionPanel;
    }

    public void setAnalyticalDataLayer(IQLayer analyticalDataLayer) {
        this.analyticalDataLayer = analyticalDataLayer;
    }

    public MiddlePanel(Screen screen) {
        this.screen = screen;
        this.createGUI();
    }

    private void createGUI() {

        bidAskSummaryPanel = new BidAskSummaryPanel(this.screen, 230, 300);
        bidAskSummaryPanel.setOpenModel(false);
        // bidAskSummaryPanel.setBidAskSummaryQueue_ext(4,5);//Row count =4 and dataFromIndex =5
        bidAskSummaryPanel.setOutsideControlPanel(this);

        transactionPanel = new TransactionPanel(this.screen, 5, 5, true, false);
        // transactionPanel.set
        // transactionPanel = new TransactionPanel(this.screen, 1, 5, false, false); //--->10T
        transactionPanel.setOutsideControlPanel(this);
        transactionPanel.setTranQueue_ext(5, 5);

        // analyticalDataLayer
        analyticalDataLayer = new IQLayer();

        this.changeLayout();
    }

    public void clearData() {
         bidAskSummaryPanel.clearData();
        // transactionPanel.clearData();
        // analyticalDataLayer.clearData();
    }

    public void setColor() {
        Color backgroundColour = ResManager.getColor("BackgroundColour");
        this.setOpaque(true);
        this.setBackground(backgroundColour);

        Color backgroundColour_ext = ResManager.getColor("BackgroundColour_ext");
        this.blankPanel.setForeground(backgroundColour_ext);
        this.blankPanel.setBackground(backgroundColour_ext);
    }

    public void changeLayout() {

        boolean currOpenModel4PriceDepth = bidAskSummaryPanel.getOpenModel();// default is OpenMode
        boolean OpenModel4Tran = transactionPanel.getOpenModel();

        JPanel bidAskSummaryQueue_ext = bidAskSummaryPanel.getBidAskSummaryQueue_ext();
        JPanel tranQueue_ext = transactionPanel.getTranQueue_ext();

        if (currOpenModel4PriceDepth) {
            if (OpenModel4Tran) {
                if (this.OpenModel4PriceDepth == currOpenModel4PriceDepth) {
                    bidAskSummaryPanel.setOpenModel(!OpenModel4Tran);
                    this.OpenModel4PriceDepth = bidAskSummaryPanel.getOpenModel();
                    changeLayout();
                    return;
                }
            }

            int hSplitLineHeight = 1;
            final double BH = 310D - 20D - 1D; // 1 -->hSplitLineHeight

            double h0 = (38D + 15 * 6 - 3) / BH; // ----> bidAskSummaryPanel
            double h1 = (15 * 5 - 3) / BH; // -->bidAskSummaryPanel_ext
            double h2 = 15 / BH;

            double h4 = TableLayout.FILL; // 15 *5 + 3= 78
            double[][] size = { { TableLayout.FILL, 15 }, { h0, h1, h2, hSplitLineHeight, h4 } };

            this.setLayout(new TableLayout(size));
            this.add(bidAskSummaryPanel, "0, 0,1,0");
            this.add(bidAskSummaryQueue_ext, "0, 1");
            // this.add(bidAskSummaryQueue_ext, "0, 2, 0, 2"); // h2
            this.add(blankPanel, "1, 1");

            this.add(transactionPanel, "0, 2,1,4");
            this.transactionPanel.setArrowIcon(!currOpenModel4PriceDepth);

        } else {
            int hSplitLineHeight = 1;
            final double BH = 310D - 20D - 1D; // 1 -->hSplitLineHeight

            double h0 = (38D + 15 * 6 - 3) / BH; // ----> bidAskSummaryPanel
            double h1 = (15 * 6 - 3) / BH; // -->transactionPanel

            double h3 = TableLayout.FILL; // 15 *5 + 3= 78
            double[][] size = { { TableLayout.FILL, 15 }, { h0, h1, hSplitLineHeight, h3 } };
            this.setLayout(new TableLayout(size));
            this.removeAll();

            if (OpenModel4Tran) {
                this.add(bidAskSummaryPanel, "0, 0,1,0");
                this.add(transactionPanel, "0, 1,1,1");
                this.add(tranQueue_ext, "0, 2,0,3");//
                // this.bidAskSummaryPanel.setOpenModel(!OpenModel4Tran);

            } else {
                this.add(bidAskSummaryPanel, "0, 0,1,0");
                this.add(transactionPanel, "0, 1,1,1");
                this.add(analyticalDataLayer, "0, 3, 1, 3");//

            }
        }

        // if(this.OpenModel4PriceDepth != currOpenModel4PriceDepth)
        // {
        // this.OpenModel4PriceDepth = currOpenModel4PriceDepth;
        // transactionPanel.setOpenModel(!currOpenModel4PriceDepth);
        // this.revalidate();
        // }

        this.OpenModel4PriceDepth = bidAskSummaryPanel.getOpenModel();

        this.revalidate();
        this.repaint();

    }
}
