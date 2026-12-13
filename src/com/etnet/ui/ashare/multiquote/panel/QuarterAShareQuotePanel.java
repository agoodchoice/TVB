package com.etnet.ui.ashare.multiquote.panel;

import info.clearthought.layout.TableLayout;

import javax.swing.SwingUtilities;

import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.singlequote.panel.LeftTopPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.singlequote.BidAskSummaryPanel;
import com.etnet.ui.singlequote.CommonDataPanel;
import com.etnet.ui.singlequote.TransactionPanel;

public class QuarterAShareQuotePanel extends IQPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    protected LeftTopPanel leftPanel;
    protected ShangHaiControlPanel shangHaiControlPanel;
    private BidAskSummaryPanel bidAskSummaryPanel;
    private TransactionPanel transactionPanel;

    public QuarterAShareQuotePanel(Screen screen) {
        this.screen = screen;
        createGUI();
    }

    private void createGUI() {

        leftPanel = new LeftTopPanel(this.screen, true) {
            private static final long serialVersionUID = 1L;

            public boolean isSingleQuote() {
                return false;
            }
        };
        shangHaiControlPanel = new ShangHaiControlPanel(this.screen);
        bidAskSummaryPanel = shangHaiControlPanel.getBidAskSummaryPanel();
        transactionPanel = shangHaiControlPanel.getTransactionPanel();

        final double BW = MutiQuoteScreen.getViewPortSize(IQViewPort.QUARTER_VIEW_PORT).getWidth();
        double[][] size = { { (210 + 15) / BW, 1, TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(leftPanel, "0, 0");
        this.add(shangHaiControlPanel, "2,0");
    }

    public void changeSecCode(String newCode) {
        leftPanel.regFieldsToScreen(false);
        bidAskSummaryPanel.regFieldsToScreen(false);
        transactionPanel.regFieldsToScreen(false);

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                bidAskSummaryPanel.setLimitAlarmSetupValue();
            }
        });
    }

    @Override
    public void clearData() {
        leftPanel.clearData();
        bidAskSummaryPanel.clearData();
        transactionPanel.clearData();
    }

    @Override
    public void setColor() {
        leftPanel.setColor();
        bidAskSummaryPanel.setColor();
        transactionPanel.setColor();
        shangHaiControlPanel.setColor();
        this.setBackground(ResManager.getColor("BigTabbedPanelBgColor"));
    }

    public void destory() {
        this.bidAskSummaryPanel.destory();
        this.screen = null;
        this.removeAll();
        shangHaiControlPanel.setScreen(null);
        shangHaiControlPanel.removeAll();
        shangHaiControlPanel = null;
    }

    @Override
    public void setFont() {
        shangHaiControlPanel.setFont();
        bidAskSummaryPanel.setFont();
        transactionPanel.setFont();
        leftPanel.setFont();
    }

    @Override
    public void setText() {
        shangHaiControlPanel.setText();
        bidAskSummaryPanel.setText();
        transactionPanel.setText();
        leftPanel.setText();
    }

    public CommonDataPanel getCommonDataPanel() {
        return leftPanel;
    }
}
