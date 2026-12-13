package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.Parameters;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.AbstractControlPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQTabbedPane;

public class MiddlePanel extends AbstractControlPanel {

    String currHCode = "";

    BidAskSummaryPanel bidAskSummaryPanel; // should be removed
    TransactionPanel transactionPanel; // should be removed
    JPanel blankPanel = new JPanel();
    // private IQBidAskSummaryQueue bidAskSummaryQueue_ext;

    IQTabbedPane smallTabbedPane; // should be removed
    RelatedSecTabPanel relatedSecTab;// should be removed
    StockSelectionTabPanel stockSelectionTab;
    AnalyticalDataTabPanel_Stock analyticalDataTab_Stock; // should be removed
    AnalyticalDataTabPanel_Warrant analyticalDataTab_Warrant; // should be removed
    AnalyticalDataTabPanel_CBBC analyticalDataTab_CBBC;// should be removed
    String[] analyticalDataTxt = new String[3]; // should be removed
    String[] relatedSecTxt = new String[3];// should be removed
    static String[] stockSelecTxt = new String[] { "", "", "" };

    TurnoverAnalysisTabPanel turnoverAnalysisTab;

    // small IQTabbedPanel enable tab list
    private List<TabPanel> smallEnableTabList_Stock = new ArrayList<TabPanel>();
    private List<TabPanel> smallEnableTabList_War = new ArrayList<TabPanel>();
    private List<TabPanel> smallEnableTabList_CBBC = new ArrayList<TabPanel>();

    private Map<Integer, TabPanel> analyticalDataMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> relatedSecMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> stockSelecMap = new HashMap<Integer, TabPanel>();
    private Map<TabPanel, Map<Integer, TabPanel>> smallTabbedPanelMap = new HashMap<TabPanel, Map<Integer, TabPanel>>();
    private boolean OpenModel4PriceDepth = true;

    // static boolean defaultOpenModel4PriceDepth = true;
    // static boolean defaultOpenModel4Transaction = false;

    public MiddlePanel(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
        // for head panel
        // this.screen = screen;
        // this.isTransaction = isTransaction;
        // this.createGUI();
        // this.setColor();
        // this.setFont();
        // this.setText();
        // this.mappingFieldToComponent();

    }

    public void changeSecCode(String newCode) {

        if ((newCode == null) || (newCode.trim().equals(""))) {
            System.err.println("[" + this.getClass().getSimpleName() + "] invalid security code !");
            return;
        }

        if (newCode.equalsIgnoreCase(currHCode)) {
            // System.out.println("[" + this.getClass().getSimpleName() +
            // "] same security code !");
            // return;
        }

        /* remove request */
        // this.doRequest(false);
        // codeToFieldPanelMap.clear();
        relatedSecTab.getRelatedSecPanel().changeSecCode(newCode);
        if (Parameters.isAD) {
            stockSelectionTab.getRelatedSecPanel().changeSecCode(newCode);
        }
        bidAskSummaryPanel.regFieldsToScreen(false);
        transactionPanel.regFieldsToScreen(false);
        smallTabbedPane.regFieldsToScreen(false);

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                bidAskSummaryPanel.setLimitAlarmSetupValue();
            }
        });
    }

    // secondary function
    public void createDynamicTabs(int newSecType, boolean newHasAShare) {
        TabPanel preSmallTab = smallTabbedPane.getActiveTabPanel();
        TabPanel currSmallTab = null;

        switch (newSecType) {
        case DataLoadScreen.SEC_TYPE_WARR: {
            smallTabbedPane.setEnableTabList(smallEnableTabList_War);
            // bigTabbedPane.setEnableTabList(bigEnableTabList_War);

            // currBigTab = this.getNextActiveTabPanel(newSecType,
            // bigTabbedPanelSession_WarCBBC, bigTabbedPanelMap);
            // bigTabbedPanelSession_WarCBBC = currBigTab;
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
            smallTabbedPane.setEnableTabList(smallEnableTabList_CBBC);
            // bigTabbedPane.setEnableTabList(bigEnableTabList_CBBC);
            //
            // currBigTab = this.getNextActiveTabPanel(newSecType,
            // bigTabbedPanelSession_WarCBBC, bigTabbedPanelMap);
            // bigTabbedPanelSession_WarCBBC = currBigTab;
            break;
        }
        default: // treat other type as stock type
        {
            smallTabbedPane.setEnableTabList(smallEnableTabList_Stock);
            // if (newHasAShare) {
            // bigTabbedPane.setEnableTabList(bigEnableTabList_AShare);
            // currBigTab = this.getNextActiveTabPanel(newSecType,
            // bigTabbedPanelSession_AShare, bigTabbedPanelMap);
            // bigTabbedPanelSession_AShare = currBigTab;
            // } else {
            // bigTabbedPane.setEnableTabList(bigEnableTabList_Stock);
            // currBigTab = this.getNextActiveTabPanel(newSecType,
            // bigTabbedPanelSession_Stock, bigTabbedPanelMap);
            // bigTabbedPanelSession_Stock = currBigTab;
            // }
            break;
        }
        }

        // secondary function
        currSmallTab = this.getNextActiveTabPanel(newSecType, preSmallTab, smallTabbedPanelMap); // Rocky, attention

        // System.out.println("currSmallTab = " +
        // currSmallTab.getClass().getSimpleName());
        // System.out.println("currBigTab = " +
        // currBigTab.getClass().getSimpleName());

        // smallTabbedPane.switchTab(currSmallTab);
        // bigTabbedPane.switchTab(currBigTab);
        smallTabbedPane.setActiveTab(currSmallTab);
        // bigTabbedPane.setActiveTab(currBigTab);

        smallTabbedPane.revalidate();
        smallTabbedPane.repaint();
        // bigTabbedPane.revalidate();
        // bigTabbedPane.repaint();

    }

    public void regFieldsToScreen(boolean bSubmit) {
        // this.getIndustryPriceUDPanel().regFieldsToScreen(bSubmit); //in headpanel of SQ
        this.bidAskSummaryPanel.regFieldsToScreen(false);
        this.transactionPanel.regFieldsToScreen(false);
        this.smallTabbedPane.regFieldsToScreen(false);

        super.regFieldsToScreen(bSubmit);// same as in headpanel of SQ
    }

    // secondary function
    private TabPanel getNextActiveTabPanel(int nextSecType, TabPanel preTabPanel,
            Map<TabPanel, Map<Integer, TabPanel>> map) {
        TabPanel nextTabPanel = null;
        nextTabPanel = map.get(preTabPanel).get(nextSecType);
        // System.out.println("[getNextActiveTabPanel] nextSecType = " +
        // nextSecType + ", preTabPanel = " +
        // preTabPanel.getClass().getSimpleName() + ", nextTabPanel = " +
        // preTabPanel.getClass().getSimpleName() +
        // ", map = " + map);
        return nextTabPanel;
    }

    // I do not understand it clearly. do no care for it first.
    public void configTabbedPanelMap() {
        // Analytical Data
        analyticalDataMap.put(DataLoadScreen.SEC_TYPE_STOCK, analyticalDataTab_Stock);
        analyticalDataMap.put(DataLoadScreen.SEC_TYPE_WARR, analyticalDataTab_Warrant);
        analyticalDataMap.put(DataLoadScreen.SEC_TYPE_CBBC, analyticalDataTab_CBBC);

        smallTabbedPanelMap.put(analyticalDataTab_Stock, analyticalDataMap);
        smallTabbedPanelMap.put(analyticalDataTab_Warrant, analyticalDataMap);
        smallTabbedPanelMap.put(analyticalDataTab_CBBC, analyticalDataMap);

        // Related Sec
        relatedSecMap.put(DataLoadScreen.SEC_TYPE_STOCK, relatedSecTab);
        relatedSecMap.put(DataLoadScreen.SEC_TYPE_WARR, relatedSecTab);
        relatedSecMap.put(DataLoadScreen.SEC_TYPE_CBBC, relatedSecTab);
        smallTabbedPanelMap.put(relatedSecTab, relatedSecMap);

        if (Parameters.isAD) {
            stockSelecMap.put(DataLoadScreen.SEC_TYPE_STOCK, stockSelectionTab);
            stockSelecMap.put(DataLoadScreen.SEC_TYPE_WARR, stockSelectionTab);
            stockSelecMap.put(DataLoadScreen.SEC_TYPE_CBBC, stockSelectionTab);
            smallTabbedPanelMap.put(stockSelectionTab, stockSelecMap);
        }

    }

    /**
     * Hide the summaryDataLayer if isHide flag is true.
     * 
     * @param isHide
     */
    // public void hideSummaryDataLayer(boolean isOpenModel) {
    // // if(1==1) return;
    // if (isOpenModel) {
    // // smallTabbedPane.setVisible(true);
    // this.smallTabbedPane.setVisible(false);
    // this.add(transactionPanel, "0, 2, 0, 9"); // we should change it.
    //
    // // this.add(transactionPanel, "0, 3, 0, 5");
    // // this.add(smallTabbedPane, "0, 7, 0, 9");
    //
    // } else {
    // // smallTabbedPane.setVisible(false);
    // // this.add(transactionPanel, "0, 3, 0, 9"); //we should change it.
    //
    // smallTabbedPane.setVisible(true);
    // this.add(transactionPanel, "0, 2, 0, 5");
    // this.add(smallTabbedPane, "0, 7, 0, 9");
    // }
    // }
    public void changeLayout() {
        final double BW = 890D;
        // final double BH = 590D;
        final double BH = 590D - 40D;// we have to cut the height of head panel

        // double w1 = 240D / BW;
        // int vSplitLineWidth = 4;
        // double w2 = 240D / BW;
        // double w3 = TableLayout.FILL;

        // double h1 = 40D / BH;
        double h0 = 54D / BH; // --> bidAskSummaryPanel..head
        // Totally, 15 lines
        double h1 = 17 * 6 / BH; // --> bidAskSummaryPanel..list for 6 lines

        double h2 = 18 * 5 / BH; // -->bidAskSummaryPanel..list extended for 5 lines
        double h3 = 18 * 6 / BH; // -->transactionPanel.. for 6 lines

        double h5 = TableLayout.FILL; // Small Tab
        int hSplitLineWidth = 1;

        double[][] size = { { TableLayout.FILL, 15 }, { h0, h1, h2, h3, hSplitLineWidth, h5, } };
        this.setLayout(new TableLayout(size));

        // this.add(bidAskSummaryPanel, "2, 1, 2, 2");
        // this.add(transactionPanel, "2, 3, 2, 5");
        // this.add(smallTabbedPane, "2, 7, 2, 9");

        boolean currOpenModel4PriceDepth = bidAskSummaryPanel.getOpenModel();
        boolean OpenModel4Tran = transactionPanel.getOpenModel();

        JPanel bidAskSummaryQueue_ext = bidAskSummaryPanel.getBidAskSummaryQueue_ext();
        JPanel tranQueue_ext = transactionPanel.getTranQueue_ext();

        // blankPanel.setBackground(Color.red);
        // blankPanel.setForeground(Color.red);

        // System.err.println("defaultOpenModel4PriceDepth=" + this.defaultOpenModel4PriceDepth);
        // System.err.println("defaultOpenModel4Transaction=" + this.defaultOpenModel4Transaction);

        if (currOpenModel4PriceDepth) { // 10TD

            // transactionPanel.setOpenModel(false);
            if (OpenModel4Tran) {
                this.removeAll();
                this.smallTabbedPane.setVisible(false);
                this.add(bidAskSummaryPanel, "0, 0, 1, 1"); // h0 + h1
                this.add(bidAskSummaryQueue_ext, "0, 2, 0, 2"); // h2
                this.add(blankPanel, "1, 2, 1, 2");
                this.add(transactionPanel, "0, 3, 1, 3"); // h3

                this.add(tranQueue_ext, "0, 4, 0, 5");
                // tranQueue_ext.setBackground(Color.gray);

                // this.add(blankPanel, "1, 5");

                tranQueue_ext.revalidate();

                this.revalidate();
                this.repaint();

            } else {// 3 Transaction iterm
                long start = System.currentTimeMillis();
                this.removeAll();
                this.smallTabbedPane.setVisible(true);
                this.add(bidAskSummaryPanel, "0, 0, 1, 1"); // h0 + h1
                this.add(bidAskSummaryQueue_ext, "0, 2, 0, 2"); // h2
                this.add(blankPanel, "1, 2, 1, 2"); // 
                this.add(transactionPanel, "0, 3, 1, 3"); // h3
                this.add(smallTabbedPane, "0, 4, 1, 5");

                this.revalidate();
                this.repaint();

                long elapsedTimeMillis = System.currentTimeMillis() - start;
                // System.err.println("elapsedTimeMillis=" + elapsedTimeMillis);

                // add some logic control
                // transactionPanel.setBackground(Color.red);
                // transactionPanel.setRowCnt(3);
                // transactionPanel.SetRows(3, 15);
            }
        } else { // 5TD
            // transactionPanel.setOpenModel(true);
            if (OpenModel4Tran) {// 20 Transaction items
                this.smallTabbedPane.setVisible(false);
                this.add(bidAskSummaryPanel, "0, 0, 1, 1"); // h0 + h1
                this.add(transactionPanel, "0, 2, 1, 3"); // h2 + h3
                this.add(tranQueue_ext, "0, 4, 0, 5");

                tranQueue_ext.revalidate();
                this.revalidate();
                this.repaint();

            } else {// 8 Transaction items
                this.smallTabbedPane.setVisible(true);
                this.add(bidAskSummaryPanel, "0, 0, 1, 1"); // h0 + h1
                this.add(transactionPanel, "0, 2, 1, 3"); // h2 + h3
                this.add(smallTabbedPane, "0, 4, 1, 5");

                this.revalidate();
                this.repaint();
                // transactionPanel.SetRows(8, 20);
            }
        }

        if (this.OpenModel4PriceDepth != currOpenModel4PriceDepth) {
            this.OpenModel4PriceDepth = currOpenModel4PriceDepth;
            transactionPanel.setOpenModel(!currOpenModel4PriceDepth);
            this.revalidate();
            this.repaint();
        }

        this.revalidate();
        this.repaint();

        // for save cookie
        // MiddlePanel.defaultOpenModel4PriceDepth = bidAskSummaryPanel.getOpenModel();
        // MiddlePanel.defaultOpenModel4Transaction = transactionPanel.getOpenModel();

        // SingleQuoteScreen.saveCookie();

    }

    private void createGUI() {
        /* get multi language text for tabs */
        for (int i = 0; i < 3; i++) {
            analyticalDataTxt[i] = ResManager.getText("SingleQuoteScreen.analyticalDataTxt", i);
            relatedSecTxt[i] = ResManager.getText("SingleQuoteScreen.relatedSecTxt", i);
        }

        /* BidAskSummaryPanel */
        bidAskSummaryPanel = new BidAskSummaryPanel(this.screen);
        bidAskSummaryPanel.setOutsideControlPanel(this);

        /* TransactionPanel */
        transactionPanel = new TransactionPanel(this.screen, 5, 10, true, false);
        // this.OpenModel4PriceDepth = bidAskSummaryPanel.getOpenModel();
        transactionPanel.setOutsideControlPanel(this);

        // bidAskSummaryPanel.setOpenModel(defaultOpenModel4PriceDepth);
        // transactionPanel.setDefaultOpenModel(defaultOpenModel4Transaction);

        /* smallTabbedPane */
        analyticalDataTab_Stock = new AnalyticalDataTabPanel_Stock(this.screen);
        analyticalDataTab_Warrant = new AnalyticalDataTabPanel_Warrant(this.screen);
        analyticalDataTab_CBBC = new AnalyticalDataTabPanel_CBBC(this.screen);
        relatedSecTab = new RelatedSecTabPanel(this.screen);

        smallTabbedPane = new IQTabbedPane();
        smallTabbedPane.addTab(analyticalDataTab_Stock, analyticalDataTxt);
        smallTabbedPane.addTab(analyticalDataTab_Warrant, analyticalDataTxt);
        smallTabbedPane.addTab(analyticalDataTab_CBBC, analyticalDataTxt);
        smallTabbedPane.addTab(relatedSecTab, relatedSecTxt);
        smallTabbedPane.setDivideRatio(0.13);

        /* small tab */
        smallEnableTabList_Stock.add(analyticalDataTab_Stock);
        smallEnableTabList_Stock.add(relatedSecTab);

        smallEnableTabList_War.add(analyticalDataTab_Warrant);
        smallEnableTabList_War.add(relatedSecTab);

        smallEnableTabList_CBBC.add(analyticalDataTab_CBBC);
        smallEnableTabList_CBBC.add(relatedSecTab);

        if (Parameters.isAD) {
            stockSelectionTab = new StockSelectionTabPanel(this.screen);
            smallTabbedPane.addTab(stockSelectionTab, stockSelecTxt);
            smallTabbedPane.setStockSelectionTab(stockSelectionTab);
            smallEnableTabList_Stock.add(stockSelectionTab);
            smallEnableTabList_War.add(stockSelectionTab);
            smallEnableTabList_CBBC.add(stockSelectionTab);
            smallTabbedPane.switchTab(stockSelectionTab);
            smallTabbedPane.setCurrSelectedTab(stockSelectionTab);
        } else {
            smallTabbedPane.setCurrSelectedTab(analyticalDataTab_Stock);
        }
        // default
        smallTabbedPane.setEnableTabList(smallEnableTabList_Stock);
        // bigTabbedPane.setEnableTabList(bigEnableTabList_Stock);
        // smallTabbedPane.setCurrSelectedTab(analyticalDataTab_Stock);

        changeLayout();
    }

    @Override
    public void clearData() {
        bidAskSummaryPanel.clearData();
        transactionPanel.clearData();
        smallTabbedPane.clearData();
    }

    public void setColor() {
        Color tabBG = ResManager.getColor("TabBG");
        Color highlightLine = ResManager.getColor("HighlightLine");
        Color selectedTabsText = ResManager.getColor("SelectedTabsText");
        Color selectedTabsBG = ResManager.getColor("SelectedTabsBG");
        // Color selectedShadowTo = ResManager.getColor("SelectedShadowTo");
        Color selectedTabsBorder = ResManager.getColor("SelectedTabsBorder");
        Color unselectedTabsText = ResManager.getColor("UnselectedTabsText");
        Color unselectedTabsBG = ResManager.getColor("UnselectedTabsBG");
        Color unselectedShadowTo = ResManager.getColor("UnselectedShadowTo");
        Color unselectedTabsBorder = ResManager.getColor("UnselectedTabsBorder");

        Color backgroundColour_ext = ResManager.getColor("BackgroundColour_ext");
        this.blankPanel.setForeground(backgroundColour_ext);
        this.blankPanel.setBackground(backgroundColour_ext);

        smallTabbedPane.setColors(tabBG, highlightLine, unselectedTabsBG, unselectedTabsText, unselectedTabsBorder,
                                  selectedTabsBG, selectedTabsText, selectedTabsBorder, unselectedShadowTo);
        smallTabbedPane.setColor();
        bidAskSummaryPanel.setColor();
        transactionPanel.setColor();

        analyticalDataTab_Stock.setColor();
        analyticalDataTab_Warrant.setColor();
        analyticalDataTab_CBBC.setColor();
        relatedSecTab.setColor();

        Color backgroundColour = ResManager.getColor("BackgroundColour");
        this.setOpaque(true);
        this.setBackground(backgroundColour);

    }

    public void setFont() {
        smallTabbedPane.setBaseFont(ResManager.getFont("TabFont"));
        smallTabbedPane.setFont();

        bidAskSummaryPanel.setFont();
        transactionPanel.setFont();

        analyticalDataTab_Stock.setFont();
        analyticalDataTab_Warrant.setFont();
        analyticalDataTab_CBBC.setFont();
        relatedSecTab.setFont();
    }

    public void setText() {
        smallTabbedPane.setLanguage(ResManager.getLanguage());
        smallTabbedPane.setText();

        bidAskSummaryPanel.setText();
        transactionPanel.setText();

        analyticalDataTab_Stock.setText();
        analyticalDataTab_Warrant.setText();
        analyticalDataTab_CBBC.setText();
        relatedSecTab.setText();
    }

    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DECIMAL: {
            smallTabbedPane.switchTab(this.getNextTabPanel(smallTabbedPane.getEnableTabList(), smallTabbedPane
                    .getActiveTabPanel()));
            break;
        }
        default:
            break;
        }
    }

    public TabPanel getNextTabPanel(List<TabPanel> enableList, TabPanel currTabPanel) {
        TabPanel nextTabPanel = null;
        if ((enableList != null) && (enableList.size() > 0) && (currTabPanel != null)) {
            int i = enableList.indexOf(currTabPanel);
            int max = enableList.size();
            nextTabPanel = enableList.get((++i) % max);
        }
        return nextTabPanel;
    }

    /**
     * InActive this panel, it will unregister field ID and send unSubscribe request.
     */
    public void inactive() {
        this.bidAskSummaryPanel.inactive();
        relatedSecTab.getRelatedSecPanel().inactive();
    }

    public void active(String currHCode, String switchCode) {
        if (switchCode != null) {
            relatedSecTab.getRelatedSecPanel().active();
            analyticalDataTab_Stock.sendRequest4MinitScreen();
        }
    }
}
