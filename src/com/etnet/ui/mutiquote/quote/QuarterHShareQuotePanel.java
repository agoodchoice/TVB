package com.etnet.ui.mutiquote.quote;

import info.clearthought.layout.TableLayout;

import javax.swing.SwingUtilities;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.singlequote.BidAskSummaryPanel;
import com.etnet.ui.singlequote.CommonDataPanel;
import com.etnet.ui.singlequote.TransactionPanel;

public class QuarterHShareQuotePanel extends IQPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private CommonDataPanel commonDataPanel;
    private ControlPanel controlPanel;

    private BidAskSummaryPanel bidAskSummaryPanel;
    private TransactionPanel transactionPanel;

    private int screenID;

    public QuarterHShareQuotePanel(Screen screen) {
        this.screen = screen;
        createGUI();
    }

    /**
     * Create GUI for this screen.
     */
    private void createGUI() {
        commonDataPanel = new CommonDataPanel(this.screen);

        controlPanel = new ControlPanel(this.screen);
        bidAskSummaryPanel = controlPanel.getBidAskSummaryPanel();
        transactionPanel = controlPanel.getTransactionPanel();
        /* layout */
        final double BW = MutiQuoteScreen.getViewPortSize(IQViewPort.QUARTER_VIEW_PORT).getWidth();
        double[][] size = { { (210 + 15) / BW, 1, TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));

        this.add(commonDataPanel, "0, 0");
        this.add(controlPanel, "2,0");
    }

    public void changeSecCode(String newCode) {
        commonDataPanel.regFieldsToScreen(false);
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
        commonDataPanel.clearData();
        bidAskSummaryPanel.clearData();
        transactionPanel.clearData();
    }

    @Override
    public void setColor() {
        commonDataPanel.setColor();
        bidAskSummaryPanel.setColor();
        transactionPanel.setColor();
        controlPanel.setColor();
        this.setBackground(ResManager.getColor("BigTabbedPanelBgColor"));
    }

    @Override
    public void setFont() {
        commonDataPanel.setFont();
        bidAskSummaryPanel.setFont();
        transactionPanel.setFont();
    }

    @Override
    public void setText() {
        commonDataPanel.setText();
        bidAskSummaryPanel.setText();
        transactionPanel.setText();
    }

    public CommonDataPanel getCommonDataPanel() {
        return commonDataPanel;
    }

    public int getScreenID() {
        return screenID;
    }

    public void destroy() {
        this.bidAskSummaryPanel.destory();
    }
}
