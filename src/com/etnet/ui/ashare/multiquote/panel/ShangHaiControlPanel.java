package com.etnet.ui.ashare.multiquote.panel;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.mutiquote.quote.ControlPanel;
import com.etnet.ui.singlequote.BidAskSummaryPanel;
import com.etnet.ui.singlequote.TransactionPanel;

public class ShangHaiControlPanel extends ControlPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    public ShangHaiControlPanel(Screen screen) {
        super(screen);
        init();
    }

    protected void createGUI() {
        bidAskSummaryPanel = new BidAskSummaryPanel(this.screen, 230, 320) {
            private static final long serialVersionUID = 1L;

            public void mappingFieldToComponent() {
                super.mappingFieldToComponent();
                fieldToComponentMap.remove(ResManager.getFieldID("summaryQueue"));
                fieldVector.remove(ResManager.getFieldID("summaryQueue"));

                fieldToComponentMap.put(ResManager.getFieldID("D_SSummaryQueue"), bidAskSummaryQueue);
                fieldVector.add(ResManager.getFieldID("D_SSummaryQueue"));
            }

        }; // we need to give paramete to this class.
        bidAskSummaryPanel.setOutsideControlPanel(this);
        transactionPanel = new TransactionPanel(this.screen, 1, 5, false, true); // --->5T
        transactionPanel.setOutsideControlPanel(this);
        bidAskSummaryPanel.setOpenModel(false);
        transactionPanel.setOpenModel(true);
        changeLayout();
    }

    private void init() {
        bidAskSummaryPanel.removeBidAskSummaryBracket();
        bidAskSummaryPanel.setUseSHHongKong(true);
    }

}
