package com.etnet.ui.ashare.singlequote.panel;

import info.clearthought.layout.TableLayout;

import java.awt.Color;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.AbstractControlPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.singlequote.BidAskSummaryPanel;
import com.etnet.ui.singlequote.TransactionPanel;

public class MiddlePanel extends AbstractControlPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    String currHCode = "";
    BidAskSummaryPanel bidAskSummaryPanel;
    TransactionPanel transactionPanel;
    JPanel blankPanel = new JPanel();

    public MiddlePanel(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    private void createGUI() {
        /* BidAskSummaryPanel */
        bidAskSummaryPanel = new BidAskSummaryPanel(this.screen) {
            private static final long serialVersionUID = 1L;

            @Override
            public void mappingFieldToComponent() {
                super.mappingFieldToComponent();
                fieldToComponentMap.remove(ResManager.getFieldID("summaryQueue"));
                fieldVector.remove(ResManager.getFieldID("summaryQueue"));

                fieldToComponentMap.put(ResManager.getFieldID("D_SSummaryQueue"), bidAskSummaryQueue);
                fieldVector.add(ResManager.getFieldID("D_SSummaryQueue"));
            }
        };
        bidAskSummaryPanel.setOutsideControlPanel(this);
        bidAskSummaryPanel.removeBidAskSummaryBracket();
        bidAskSummaryPanel.setUseSHHongKong(true);

        /* TransactionPanel */
        transactionPanel = new TransactionPanel(this.screen, 14, 14, true, true);
        transactionPanel.setOutsideControlPanel(this);
        transactionPanel.setExpandButtonVisible(false);

        changeLayout();
    }

    public void changeSecCode(String newCode) {
        if ((newCode == null) || (newCode.trim().equals(""))) {
            System.err.println("[" + this.getClass().getSimpleName() + "] invalid security code !");
            return;
        }
        bidAskSummaryPanel.regFieldsToScreen(false);
        transactionPanel.regFieldsToScreen(false);

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                bidAskSummaryPanel.setLimitAlarmSetupValue();
            }
        });
    }

    public void regFieldsToScreen(boolean bSubmit) {
        this.bidAskSummaryPanel.regFieldsToScreen(false);
        this.transactionPanel.regFieldsToScreen(false);
        super.regFieldsToScreen(bSubmit);
    }

    public void changeLayout() {
        final double BH = 590D - 40D;
        double h0 = 54D / BH;
        double h1 = 126 / BH;
        double h2 = 85 / BH;
        double h3 = 18 * 12 / BH;
        double h4 = TableLayout.FILL;

        double[][] size = { { TableLayout.FILL, 15 }, { h0, h1, h2, h3, h4 } };
        this.setLayout(new TableLayout(size));

        boolean currOpenModel4PriceDepth = bidAskSummaryPanel.getOpenModel();
        JPanel bidAskSummaryQueue_ext = bidAskSummaryPanel.getBidAskSummaryQueue_ext();
        if (currOpenModel4PriceDepth) {
            this.removeAll();
            this.add(bidAskSummaryPanel, "0, 0, 1, 1");
            this.add(bidAskSummaryQueue_ext, "0, 2, 0, 2");
            this.add(blankPanel, "1, 2, 1, 2");
            this.add(transactionPanel, "0, 3, 1, 4");
            transactionPanel.setOpenModel(false);
        } else {
            this.add(bidAskSummaryPanel, "0, 0, 1, 1");
            this.add(transactionPanel, "0, 2, 1, 4");
            transactionPanel.setOpenModel(true);
        }
        this.revalidate();
        this.repaint();
    }

    @Override
    public void clearData() {
        bidAskSummaryPanel.clearData();
        transactionPanel.clearData();
    }

    public void setColor() {
        Color backgroundColour_ext = ResManager.getColor("BackgroundColour_ext");
        this.blankPanel.setForeground(backgroundColour_ext);
        this.blankPanel.setBackground(backgroundColour_ext);
        bidAskSummaryPanel.setColor();
        transactionPanel.setColor();
        Color backgroundColour = ResManager.getColor("BackgroundColour");
        this.setOpaque(true);
        this.setBackground(backgroundColour);

    }

    public void setFont() {
        bidAskSummaryPanel.setFont();
        transactionPanel.setFont();
    }

    public void setText() {
        bidAskSummaryPanel.setText();
        transactionPanel.setText();
    }

    public void inactive() {
        this.bidAskSummaryPanel.inactive();
    }
}
