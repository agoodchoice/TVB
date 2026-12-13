package com.etnet.ui.mutiquote.quote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.commandcontroller.CommandController;
import com.etnet.network.Sender;
import com.etnet.network.http.HTTPConnectController.ReqTypeOfChart;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.SortStruct;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQTabbedPane;
import com.etnet.ui.mutiquote.quote.special.AssistantDataTabPanel_CBBC_M;
import com.etnet.ui.mutiquote.quote.special.AssistantDataTabPanel_Stock_M;
import com.etnet.ui.mutiquote.quote.special.AssistantDataTabPanel_Warrant_M;
import com.etnet.ui.mutiquote.quote.special.BrokerCodeTabPanel_M;
import com.etnet.ui.mutiquote.quote.special.BrokerNameTabPanel_M;
import com.etnet.ui.mutiquote.quote.special.FiveMinChartTabPanel_M_CBBC;
import com.etnet.ui.mutiquote.quote.special.FiveMinChartTabPanel_M_Stock;
import com.etnet.ui.mutiquote.quote.special.FiveMinChartTabPanel_M_Warrant;
import com.etnet.ui.singlequote.BidAskSummaryPanel;
import com.etnet.ui.singlequote.CommonDataPanel;
import com.etnet.ui.singlequote.SendFiveMinChartReq;
import com.etnet.ui.singlequote.TransactionPanel;
import com.etnet.ui.translog.Util;

public class HorizontalHShareQuotePanel extends IQPanel implements SendFiveMinChartReq {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    protected CommonDataPanel commonDataPanel;
    protected BidAskSummaryPanel bidAskSummaryPanel;
    protected TransactionPanel transactionPanel;
    protected ControlPanel controlPanel;// Added by Rocky

    IQTabbedPane bigTabbedPane;
    BrokerNameTabPanel_M brokerNameTab;
    BrokerCodeTabPanel_M brokerCodeTab;
    FiveMinChartTabPanel_M_Stock fiveMinChartTab_Stock;
    FiveMinChartTabPanel_M_Warrant fiveMinChartTab_Warrant;
    FiveMinChartTabPanel_M_CBBC fiveMinChartTab_CBBC;
    AssistantDataTabPanel_Stock_M assistantDataTab_Stock;
    AssistantDataTabPanel_Warrant_M assistantDataTab_Warrant;
    AssistantDataTabPanel_CBBC_M assistantDataTab_CBBC;
    String[] brokerNameTxt = new String[3];
    String[] brokerCodeTxt = new String[3];
    String[] fiveMinChartTxt = new String[3];
    String[] assistantDataTxt = new String[3];

    // tab panel enable tab list
    private List<TabPanel> bigEnableTabList_Stock = new ArrayList<TabPanel>();
    private List<TabPanel> bigEnableTabList_War = new ArrayList<TabPanel>();
    private List<TabPanel> bigEnableTabList_CBBC = new ArrayList<TabPanel>();

    private Map<Integer, TabPanel> brokerNameMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> brokerCodeMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> fiveMinChartMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> assistantDataMap = new HashMap<Integer, TabPanel>();
    private Map<TabPanel, Map<Integer, TabPanel>> bigTabbedPanelMap = new HashMap<TabPanel, Map<Integer, TabPanel>>();
    private TabPanel bigTabbedPanelSession_Stock;

    //production code, why combine, try test seperate by stephen
    //private TabPanel bigTabbedPanelSession_WarCBBC;
    
    private TabPanel bigTabbedPanelSession_War;
    private TabPanel bigTabbedPanelSession_CBBC;

    private Set<String> fieldSet = new HashSet<String>();
    private Set<String> codeSet = new HashSet<String>();
    private Set<String> codeSet1 = new HashSet<String>();
    private Set<String> codeSet2 = new HashSet<String>();

    private int currSecType = DataLoadScreen.SEC_TYPE_STOCK;
    private boolean currHasAShare = false;
    private String currCode;

    public HorizontalHShareQuotePanel(Screen screen) {
        this.screen = screen;
        this.createGUI();
        fieldSet.add("I5S1");
    }

    private void createGUI() {

        /* get multi language text for tabs */
        for (int i = 0; i < 3; i++) {
            brokerNameTxt[i] = ResManager.getText("SingleQuoteScreen.brokerNameTxt", i);
            brokerCodeTxt[i] = ResManager.getText("SingleQuoteScreen.brokerCodeTxt", i);
            fiveMinChartTxt[i] = ResManager.getText("SingleQuoteScreen.fiveMinChartTxt", i);
            assistantDataTxt[i] = ResManager.getText("SingleQuoteScreen.assistantDataTxt", i);
        }

        commonDataPanel = new CommonDataPanel(this.screen);

        controlPanel = new ControlPanel(this.screen);
        bidAskSummaryPanel = controlPanel.getBidAskSummaryPanel();
        transactionPanel = controlPanel.getTransactionPanel();

        /* bigTabbedPane */
        brokerNameTab = new BrokerNameTabPanel_M(this.screen);
        brokerCodeTab = new BrokerCodeTabPanel_M(this.screen);

        fiveMinChartTab_Stock = new FiveMinChartTabPanel_M_Stock(this.screen, this);
        fiveMinChartTab_Warrant = new FiveMinChartTabPanel_M_Warrant(this.screen, this);
        fiveMinChartTab_CBBC = new FiveMinChartTabPanel_M_CBBC(this.screen, this);

        assistantDataTab_Stock = new AssistantDataTabPanel_Stock_M(this.screen);
        assistantDataTab_Warrant = new AssistantDataTabPanel_Warrant_M(this.screen);
        assistantDataTab_CBBC = new AssistantDataTabPanel_CBBC_M(this.screen);

        bigTabbedPane = new IQTabbedPane(IQTabbedPane.RIGHT_STYLE);
        bigTabbedPane.addTab(brokerNameTab, brokerNameTxt);
        bigTabbedPane.addTab(brokerCodeTab, brokerCodeTxt);
        bigTabbedPane.addTab(fiveMinChartTab_Stock, fiveMinChartTxt);
        bigTabbedPane.addTab(fiveMinChartTab_Warrant, fiveMinChartTxt);
        bigTabbedPane.addTab(fiveMinChartTab_CBBC, fiveMinChartTxt);
        bigTabbedPane.addTab(assistantDataTab_Stock, assistantDataTxt);
        bigTabbedPane.addTab(assistantDataTab_Warrant, assistantDataTxt);
        bigTabbedPane.addTab(assistantDataTab_CBBC, assistantDataTxt);
        bigTabbedPane.setDivideRatio(0.06);

        // stock enable tab list
        bigEnableTabList_Stock.add(brokerNameTab);
        bigEnableTabList_Stock.add(brokerCodeTab);
        bigEnableTabList_Stock.add(fiveMinChartTab_Stock);
        bigEnableTabList_Stock.add(assistantDataTab_Stock);
        // warrant enable tab list
        bigEnableTabList_War.add(brokerNameTab);
        bigEnableTabList_War.add(brokerCodeTab);
        bigEnableTabList_War.add(fiveMinChartTab_Warrant);
        bigEnableTabList_War.add(assistantDataTab_Warrant);
        // cbbc enable tab list
        bigEnableTabList_CBBC.add(brokerNameTab);
        bigEnableTabList_CBBC.add(brokerCodeTab);
        bigEnableTabList_CBBC.add(fiveMinChartTab_CBBC);
        bigEnableTabList_CBBC.add(assistantDataTab_CBBC);
        // default
        bigTabbedPane.setEnableTabList(bigEnableTabList_Stock);
        bigTabbedPane.setCurrSelectedTab(brokerNameTab);

        this.configTabbedPanelMap();
        this.layoutGUI();
    }

    protected void layoutGUI() {
        final double BW = 890D;
        double[][] size = { { (210 + 15) / BW, 1, (210 + 15 - 4) / BW, 1, TableLayout.FILL }, { 1, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(commonDataPanel, "0, 0, 0, 1");
        this.add(controlPanel, "2,0,2,1");
        this.add(bigTabbedPane, "4, 0, 2, 1");
    }
    
    public void setActive(boolean isActive) {
    	super.setActive(isActive);
    	subFiveChart4Future(this.currCode);
    }

    
    public void unsubFiveChart4Future(String newCode) {
    	int newSecType = Util.getSecType(newCode);
        String codefuture = "";
        List<String> monthList = StaticDataController.getFutureMonth("HSI");
        if (monthList != null) {
            Collections.sort(monthList);
            codefuture = "HSI." + monthList.get(0);
            if (newSecType == DataLoadScreen.SEC_TYPE_STOCK)
                fiveMinChartTab_Stock.removeCode1(codefuture);
            else if (newSecType == DataLoadScreen.SEC_TYPE_WARR)
                fiveMinChartTab_Warrant.removeCode1(codefuture);
            else if (newSecType == DataLoadScreen.SEC_TYPE_CBBC)
                fiveMinChartTab_CBBC.removeCode1(codefuture);
            else
                fiveMinChartTab_Stock.removeCode1(codefuture);
            codeSet.clear();
            codeSet.add(codefuture);
            CommandController.getInstance().unsubscribeChart(new Vector<String>(codeSet), new Vector<String>(fieldSet),
                                                             screen);
        }
        codeSet.clear();
        codeSet.add("HSIS.HSI");
        if (newSecType == DataLoadScreen.SEC_TYPE_STOCK)
            fiveMinChartTab_Stock.removeCode1("HSIS.HSI");
        else if (newSecType == DataLoadScreen.SEC_TYPE_WARR)
            fiveMinChartTab_Warrant.removeCode1("HSIS.HSI");
        else if (newSecType == DataLoadScreen.SEC_TYPE_CBBC)
            fiveMinChartTab_CBBC.removeCode1("HSIS.HSI");
        else
            fiveMinChartTab_Stock.removeCode1("HSIS.HSI");
        CommandController.getInstance().unsubscribeChart(new Vector<String>(codeSet), new Vector<String>(fieldSet),
                                                         screen);
        codeSet.clear();

    }
    
    public void subFiveChart4Future(String newCode) {
    	int newSecType = Util.getSecType(newCode);
    	codeSet1.clear();
        codeSet1.add("HSIS.HSI");
        if (newSecType == DataLoadScreen.SEC_TYPE_STOCK)
            fiveMinChartTab_Stock.addCode1("HSIS.HSI");
        else if (newSecType == DataLoadScreen.SEC_TYPE_WARR)
            fiveMinChartTab_Warrant.addCode1("HSIS.HSI");
        else if (newSecType == DataLoadScreen.SEC_TYPE_CBBC)
            fiveMinChartTab_CBBC.addCode1("HSIS.HSI");
        else
            fiveMinChartTab_Stock.addCode1("HSIS.HSI");
        Thread t1 = new Thread(new Runnable() {
            public void run() {
                CommandController.getInstance().subscribeChart(new Vector<String>(codeSet1),
                                                               new Vector<String>(fieldSet), screen,
                                                               ReqTypeOfChart.Index, Sender.COMMAND_ADD_BOTH);
            }
        });
        t1.start();
        List<String> monthList = StaticDataController.getFutureMonth("HSI");
        if (monthList != null) {
            Collections.sort(monthList);
            codeSet2.clear();
            codeSet2.add("HSI." + monthList.get(0));
            if (newSecType == DataLoadScreen.SEC_TYPE_STOCK)
                fiveMinChartTab_Stock.addCode1("HSI." + monthList.get(0));
            else if (newSecType == DataLoadScreen.SEC_TYPE_WARR)
                fiveMinChartTab_Warrant.addCode1("HSI." + monthList.get(0));
            else if (newSecType == DataLoadScreen.SEC_TYPE_CBBC)
                fiveMinChartTab_CBBC.addCode1("HSI." + monthList.get(0));
            else
                fiveMinChartTab_Stock.addCode1("HSI." + monthList.get(0));
            Thread t2 = new Thread(new Runnable() {
                public void run() {
                    CommandController.getInstance().subscribeChart(new Vector<String>(codeSet2),
                                                                   new Vector<String>(fieldSet), screen,
                                                                   ReqTypeOfChart.Future, Sender.COMMAND_ADD_BOTH);
                }
            });
            t2.start();
        }
    	
    }
    
    public void subFiveChart(String newCode) {
        codeSet.clear();
        codeSet.add(newCode);
        int newSecType = Util.getSecType(newCode);
        if (newSecType == DataLoadScreen.SEC_TYPE_STOCK)
            fiveMinChartTab_Stock.addCode(newCode);
        else if (newSecType == DataLoadScreen.SEC_TYPE_WARR)
            fiveMinChartTab_Warrant.addCode(newCode);
        else if (newSecType == DataLoadScreen.SEC_TYPE_CBBC)
            fiveMinChartTab_CBBC.addCode(newCode);
        else
            fiveMinChartTab_Stock.addCode(newCode);
        Thread t = new Thread(new Runnable() {
            public void run() {
                CommandController.getInstance().subscribeChart(new Vector<String>(codeSet),
                                                               new Vector<String>(fieldSet), screen,
                                                               ReqTypeOfChart.Stock, Sender.COMMAND_ADD_BOTH);
            }
        });
        t.start();
        
    }

    public void update(DataStruct dataStruct) {
        QuoteQueue quoteQueue = null;
        if (dataStruct instanceof QuoteQueue) {
            quoteQueue = (QuoteQueue) dataStruct;
        } else if (dataStruct instanceof NewsInfoList) {
            brokerCodeTab.update(dataStruct);
        } else if (dataStruct instanceof SortStruct) {
            switch (currSecType) {
            case DataLoadScreen.SEC_TYPE_WARR: {
                assistantDataTab_Warrant.update(dataStruct);
                break;
            }
            case DataLoadScreen.SEC_TYPE_CBBC: {
                assistantDataTab_CBBC.update(dataStruct);
                break;
            }
            default: {
                assistantDataTab_Stock.update(dataStruct);
                break;
            }
            }
        } else {
            System.err.println("err data struct ! ");
            return;
        }

        if (quoteQueue == null) {
            return;
        }

        fiveMinChartTab_Stock.refresh(dataStruct);
        fiveMinChartTab_Warrant.refresh(dataStruct);
        fiveMinChartTab_CBBC.refresh(dataStruct);
    }

    public void inactive() {
        if (this.currCode != null) {
            this.unsubFiveChart(this.currCode);
            unsubFiveChart4Future(this.currCode);
        }
        
        TabPanel activeTabPanel = bigTabbedPane.getActiveTabPanel();
        if ((activeTabPanel == brokerCodeTab) || (activeTabPanel == assistantDataTab_Stock)
                || (activeTabPanel == assistantDataTab_Warrant) || (activeTabPanel == assistantDataTab_CBBC)) {
            activeTabPanel.inactive();
        }
    }

    public void reconnect() {
        this.unsubFiveChart(this.currCode);
        TabPanel activeTabPanel = bigTabbedPane.getActiveTabPanel();
        activeTabPanel.reconnect();
    }

    public void unsubFiveChart(String newCode) {
        codeSet.clear();
        codeSet.add(newCode);
        int newSecType = Util.getSecType(newCode);
        CommandController.getInstance().unsubscribeChart(new Vector<String>(codeSet), new Vector<String>(fieldSet),
                                                         screen);
        if (newSecType == DataLoadScreen.SEC_TYPE_STOCK)
            fiveMinChartTab_Stock.removeCode(newCode);
        else if (newSecType == DataLoadScreen.SEC_TYPE_WARR)
            fiveMinChartTab_Warrant.removeCode(newCode);
        else if (newSecType == DataLoadScreen.SEC_TYPE_CBBC)
            fiveMinChartTab_CBBC.removeCode(newCode);
        else
            fiveMinChartTab_Stock.removeCode(newCode);
        
    }

    public void changeSecCode(String newCode) {
    	
        if (this.currCode != null) {
            this.unsubFiveChart(currCode);
        }
        
        int newSecType = Util.getSecType(newCode);
        newSecType = (newSecType == DataLoadScreen.SEC_TYPE_NONE) ? DataLoadScreen.SEC_TYPE_STOCK : newSecType;

        boolean newHasAShare = false;
        if (newSecType == DataLoadScreen.SEC_TYPE_STOCK) {
            String currACode = StaticDataController.getAShareCode(newCode);
            if ((currACode != null) && (!currACode.trim().equals(""))) {
                newHasAShare = true;
            }
        }
        this.createDynamicTabs(newSecType, newHasAShare);
        this.currSecType = newSecType;
        this.currHasAShare = newHasAShare;
        this.currCode = newCode;

        /* chart */

        TabPanel activeTabPanel = bigTabbedPane.getActiveTabPanel();
        if ((activeTabPanel == brokerCodeTab) || (activeTabPanel == assistantDataTab_Stock)
                || (activeTabPanel == assistantDataTab_Warrant) || (activeTabPanel == assistantDataTab_CBBC)
                || (activeTabPanel == fiveMinChartTab_Stock) || (activeTabPanel == fiveMinChartTab_Warrant)
                || (activeTabPanel == fiveMinChartTab_CBBC)) {
            activeTabPanel.changeSecCode();
        }
        assistantDataTab_Stock.getStockAssistantDataPanel().changeDisplayLabel(screen.getCode());
        commonDataPanel.regFieldsToScreen(false);
        bidAskSummaryPanel.regFieldsToScreen(false);
        transactionPanel.regFieldsToScreen(false);
        bigTabbedPane.regFieldsToScreen(false);

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                bidAskSummaryPanel.setLimitAlarmSetupValue();
            }
        });
    }

    /**
     * According to security type creating dynamic tab for IQTabbedPanel.
     * 
     * @param newSecType
     * @param newHasAShare
     */
    private void createDynamicTabs(int newSecType, boolean newHasAShare) {
        if (newSecType == currSecType) {
            if ((newSecType != DataLoadScreen.SEC_TYPE_STOCK)
                    || ((newSecType == DataLoadScreen.SEC_TYPE_STOCK) && (newHasAShare == currHasAShare))) {
                return;
            }
        } else if (((newSecType == DataLoadScreen.SEC_TYPE_WARR) || (newSecType == DataLoadScreen.SEC_TYPE_CBBC))
                && ((currSecType == DataLoadScreen.SEC_TYPE_WARR) || (currSecType == DataLoadScreen.SEC_TYPE_CBBC))) {
        }

        switch (currSecType) {
        case DataLoadScreen.SEC_TYPE_WARR: {
            //bigTabbedPanelSession_WarCBBC = bigTabbedPane.getActiveTabPanel();
            bigTabbedPanelSession_War = bigTabbedPane.getActiveTabPanel();
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
            //bigTabbedPanelSession_WarCBBC = bigTabbedPane.getActiveTabPanel();
            bigTabbedPanelSession_CBBC = bigTabbedPane.getActiveTabPanel();
            break;
        }
        default: // treat other type as stock type
        {
            bigTabbedPanelSession_Stock = bigTabbedPane.getActiveTabPanel();
            break;
        }
        }

        TabPanel currBigTab = null;
        switch (newSecType) {
        case DataLoadScreen.SEC_TYPE_WARR: {
            bigTabbedPane.setEnableTabList(bigEnableTabList_War);
            //currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_WarCBBC, bigTabbedPanelMap);
            currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_War, bigTabbedPanelMap);
            //bigTabbedPanelSession_WarCBBC = currBigTab;
            bigTabbedPanelSession_War = currBigTab;
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
            bigTabbedPane.setEnableTabList(bigEnableTabList_CBBC);
            //currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_WarCBBC, bigTabbedPanelMap);
            currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_CBBC, bigTabbedPanelMap);
            //bigTabbedPanelSession_WarCBBC = currBigTab;
            bigTabbedPanelSession_CBBC = currBigTab;
            break;
        }
        default: // treat other type as stock type
        {
            bigTabbedPane.setEnableTabList(bigEnableTabList_Stock);
            currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_Stock, bigTabbedPanelMap);
            bigTabbedPanelSession_Stock = currBigTab;
            break;
        }
        }
        bigTabbedPane.setActiveTab(currBigTab);
        bigTabbedPane.revalidate();
        bigTabbedPane.repaint();
    }

    private void configTabbedPanelMap() {
        // Broker Name
        brokerNameMap.put(DataLoadScreen.SEC_TYPE_STOCK, brokerNameTab);
        brokerNameMap.put(DataLoadScreen.SEC_TYPE_WARR, brokerNameTab);
        brokerNameMap.put(DataLoadScreen.SEC_TYPE_CBBC, brokerNameTab);
        bigTabbedPanelMap.put(brokerNameTab, brokerNameMap);

        // Broker Code
        brokerCodeMap.put(DataLoadScreen.SEC_TYPE_STOCK, brokerCodeTab);
        brokerCodeMap.put(DataLoadScreen.SEC_TYPE_WARR, brokerCodeTab);
        brokerCodeMap.put(DataLoadScreen.SEC_TYPE_CBBC, brokerCodeTab);
        bigTabbedPanelMap.put(brokerCodeTab, brokerCodeMap);

        // Five Minute Chart
        fiveMinChartMap.put(DataLoadScreen.SEC_TYPE_STOCK, fiveMinChartTab_Stock);
        fiveMinChartMap.put(DataLoadScreen.SEC_TYPE_WARR, fiveMinChartTab_Warrant);
        fiveMinChartMap.put(DataLoadScreen.SEC_TYPE_CBBC, fiveMinChartTab_CBBC);
        bigTabbedPanelMap.put(fiveMinChartTab_Stock, fiveMinChartMap);
        bigTabbedPanelMap.put(fiveMinChartTab_Warrant, fiveMinChartMap);
        bigTabbedPanelMap.put(fiveMinChartTab_CBBC, fiveMinChartMap);

        // Assistant Data
        assistantDataMap.put(DataLoadScreen.SEC_TYPE_STOCK, assistantDataTab_Stock);
        assistantDataMap.put(DataLoadScreen.SEC_TYPE_WARR, assistantDataTab_Warrant);
        assistantDataMap.put(DataLoadScreen.SEC_TYPE_CBBC, assistantDataTab_CBBC);
        bigTabbedPanelMap.put(assistantDataTab_Stock, assistantDataMap);
        bigTabbedPanelMap.put(assistantDataTab_Warrant, assistantDataMap);
        bigTabbedPanelMap.put(assistantDataTab_CBBC, assistantDataMap);

        bigTabbedPanelSession_Stock = brokerNameTab;
        //bigTabbedPanelSession_WarCBBC = brokerNameTab;
        bigTabbedPanelSession_War = brokerNameTab;
        bigTabbedPanelSession_CBBC = brokerNameTab;

    }

    private TabPanel getNextActiveTabPanel(int nextSecType, TabPanel preTabPanel,
            Map<TabPanel, Map<Integer, TabPanel>> map) {
        TabPanel nextTabPanel = null;
        nextTabPanel = map.get(preTabPanel).get(nextSecType);
        return nextTabPanel;
    }

    @Override
    public void clearData() {
        commonDataPanel.clearData();
        bidAskSummaryPanel.clearData();
        transactionPanel.clearData();
        bigTabbedPane.clearData();
    }

    @Override
    public void setColor() {
        Color bgColor = ResManager.getColor("BigTabbedPanelBgColor");
        this.setBackground(bgColor);
        Color tabBG = ResManager.getColor("TabBG");
        Color highlightLine = ResManager.getColor("HighlightLine");
        Color selectedTabsText = ResManager.getColor("SelectedTabsText");
        Color selectedTabsBG = ResManager.getColor("SelectedTabsBG");
        Color selectedTabsBorder = ResManager.getColor("SelectedTabsBorder");
        Color unselectedTabsText = ResManager.getColor("UnselectedTabsText");
        Color unselectedTabsBG = ResManager.getColor("UnselectedTabsBG");
        Color unselectedShadowTo = ResManager.getColor("UnselectedShadowTo");
        Color unselectedTabsBorder = ResManager.getColor("UnselectedTabsBorder");
        bigTabbedPane.setColors(tabBG, highlightLine, unselectedTabsBG, unselectedTabsText, unselectedTabsBorder,
                                selectedTabsBG, selectedTabsText, selectedTabsBorder, unselectedShadowTo);
        commonDataPanel.setColor();
        bidAskSummaryPanel.setColor();
        transactionPanel.setColor();
        bigTabbedPane.setColor();
        controlPanel.setColor();
    }

    @Override
    public void setFont() {
        commonDataPanel.setFont();
        bidAskSummaryPanel.setFont();
        transactionPanel.setFont();
        bigTabbedPane.setBaseFont(ResManager.getFont("TabFont_MultiQuote"));
        bigTabbedPane.setFont();
    }

    @Override
    public void setText() {
        commonDataPanel.setText();
        bidAskSummaryPanel.setText();
        transactionPanel.setText();

        bigTabbedPane.setLanguage(ResManager.getLanguage());
        bigTabbedPane.setText();
    }

    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DECIMAL: {
            bigTabbedPane.switchTab(this.getNextTabPanel(bigTabbedPane.getEnableTabList(), bigTabbedPane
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

    public boolean isNeedSetDefaultFocus() {
        return true;
    }

    public void setLocked(boolean isLocked) {
    }

    public void destroy() {
        bidAskSummaryPanel.destory();
        commonDataPanel.removeAll();
        commonDataPanel = null;
        bidAskSummaryPanel.removeAll();
        bidAskSummaryPanel = null;
        transactionPanel.removeAll();
        transactionPanel = null;

        bigTabbedPane.removeAll();
        bigTabbedPane = null;
        brokerNameTab.removeAll();
        brokerNameTab = null;
        brokerCodeTab.removeAll();
        brokerCodeTab = null;
        fiveMinChartTab_Stock.removeAll();
        fiveMinChartTab_Stock = null;
        assistantDataTab_Stock.removeAll();
        assistantDataTab_Stock = null;
        assistantDataTab_Warrant.removeAll();
        assistantDataTab_Warrant = null;
        assistantDataTab_CBBC.removeAll();
        assistantDataTab_CBBC = null;
        brokerNameTxt = null;
        brokerCodeTxt = null;
        fiveMinChartTxt = null;
        assistantDataTxt = null;
        this.screen = null;
    }
}
