package com.etnet.ui.chartquote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ETChartPanel;
import com.etnet.ui.chart.IQChartScreen;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQShadowLabel;
import com.etnet.ui.componets.IQTabbedPane;
import com.etnet.ui.singlequote.BidAskSummaryPanel;
import com.etnet.ui.translog.Util;

public class ChartQuoteHkStockPanel extends IQPanel {
    JPanel quotePanel;
    IQChartScreen chartPanel;
    MainDataPanel mainDataPanel;
    BidAskSummaryPanel bidAskSummaryPanel;

    IQTabbedPane tabbedPane;
    MajorDataTabPanel_Stock majorDataTab_Stock;
    MajorDataTabPanel_Warrant majorDataTab_Warrant;
    MajorDataTabPanel_CBBC majorDataTab_CBBC;
    TranTabPanel_Stock tranTab_Stock;
    TranTabPanel_Warrant tranTab_Warrant;
    TranTabPanel_CBBC tranTab_CBBC;
    String[] majorDataTxt = new String[3];
    String[] lastTranTxt = new String[3];

    // tabbedPanel enable tab list, there are 3 security types(Stock, Warrant, CBBC)
    private List<TabPanel> enableTabList_Stock = new ArrayList<TabPanel>();
    private List<TabPanel> enableTabList_War = new ArrayList<TabPanel>();
    private List<TabPanel> enableTabList_CBBC = new ArrayList<TabPanel>();

    private Map<Integer, TabPanel> majorDataMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> lastTranMap = new HashMap<Integer, TabPanel>();
    private Map<TabPanel, Map<Integer, TabPanel>> tabbedPanelMap = new HashMap<TabPanel, Map<Integer, TabPanel>>();

    private String currHCode = "";
    private String currACode = "";
    private String currUnderlyingCode = "";
    private String currIndustryCode = "";

    private int currSecType = DataLoadScreen.SEC_TYPE_STOCK;
    private boolean currHasAShare = false;
    private ChartQuoteScreen screen;

    public ChartQuoteHkStockPanel(ChartQuoteScreen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    /**
     * Change security code.
     * 
     * @param newCode
     */
    public void changeSecCode(String newCode) {
        newCode = Util.getDisCode(newCode);
        int newSecType = Util.getSecType(newCode);
        newSecType = (newSecType == DataLoadScreen.SEC_TYPE_NONE) ? DataLoadScreen.SEC_TYPE_STOCK : newSecType;

        boolean newHasAShare = false;
        currACode = null;
        currIndustryCode = null;

        if (newSecType == DataLoadScreen.SEC_TYPE_STOCK) {
            currIndustryCode = StaticDataController.getIndustryCode(newCode);
            currACode = StaticDataController.getAShareCode(newCode);
            if ((currACode != null) && (!currACode.trim().equals(""))) {
                newHasAShare = true;
            }
            majorDataTab_Warrant.inactive();
        } else if ((newSecType == DataLoadScreen.SEC_TYPE_WARR) || (newSecType == DataLoadScreen.SEC_TYPE_CBBC)) {
            currUnderlyingCode = StaticDataController.getUnderlyingCode(newCode);
            majorDataTab_Warrant.changeSecCode();
            tranTab_Warrant.changeSecCode();
        }

        this.createDynamicTabs(newSecType, newHasAShare);
        this.clearData();
        chartPanel.changeCode(newCode, 0, 0);

        currHCode = newCode;
        this.currSecType = newSecType;
        this.currHasAShare = newHasAShare;

        mainDataPanel.regFieldsToScreen(false);
        bidAskSummaryPanel.regFieldsToScreen(false);
        tabbedPane.regFieldsToScreen(false);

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

        TabPanel preSmallTab = tabbedPane.getActiveTabPanel();
        TabPanel currSmallTab = null;
        switch (newSecType) {
        case DataLoadScreen.SEC_TYPE_WARR: {
            tabbedPane.setEnableTabList(enableTabList_War);
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
            tabbedPane.setEnableTabList(enableTabList_CBBC);
            break;
        }
        default: // treat other type as stock type
        {
            tabbedPane.setEnableTabList(enableTabList_Stock);
            break;
        }
        }

        currSmallTab = this.getNextActiveTabPanel(newSecType, preSmallTab, tabbedPanelMap);
        tabbedPane.setActiveTab(currSmallTab);
        tabbedPane.revalidate();
        tabbedPane.repaint();
    }

    private void configTabbedPanelMap() {
        // major data tab
        majorDataMap.put(DataLoadScreen.SEC_TYPE_STOCK, majorDataTab_Stock);
        majorDataMap.put(DataLoadScreen.SEC_TYPE_WARR, majorDataTab_Warrant);
        majorDataMap.put(DataLoadScreen.SEC_TYPE_CBBC, majorDataTab_CBBC);
        tabbedPanelMap.put(majorDataTab_Stock, majorDataMap);
        tabbedPanelMap.put(majorDataTab_Warrant, majorDataMap);
        tabbedPanelMap.put(majorDataTab_CBBC, majorDataMap);

        // last transaction tab
        lastTranMap.put(DataLoadScreen.SEC_TYPE_STOCK, tranTab_Stock);
        lastTranMap.put(DataLoadScreen.SEC_TYPE_WARR, tranTab_Warrant);
        lastTranMap.put(DataLoadScreen.SEC_TYPE_CBBC, tranTab_CBBC);
        tabbedPanelMap.put(tranTab_Stock, lastTranMap);
        tabbedPanelMap.put(tranTab_Warrant, lastTranMap);
        tabbedPanelMap.put(tranTab_CBBC, lastTranMap);

    }

    private TabPanel getNextActiveTabPanel(int nextSecType, TabPanel preTabPanel,
            Map<TabPanel, Map<Integer, TabPanel>> map) {
        TabPanel nextTabPanel = null;
        nextTabPanel = map.get(preTabPanel).get(nextSecType);
        return nextTabPanel;
    }

    /**
     * Create GUI for this screen.
     */
    private void createGUI() {
        quotePanel = this.createQuotePanel();

        // Chart
        chartPanel = IQChartScreen.createView(IQChartScreen.VIEW_TYPE_CHART_QUOTE);// new JPanel();

        chartPanel.setDefaultFid("I100", ETChartPanel.TYPE_DAILY);
        final double BW = 890D;
        final double quotePanelWidth = (4 + 220 + 20) / BW;

        double[][] size = { { TableLayout.FILL, quotePanelWidth }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));

        this.add(chartPanel, "0, 0");
        this.add(quotePanel, "1, 0");
    }

    private JPanel createQuotePanel() {
        /* get multi language text for tabs */
        for (int i = 0; i < 3; i++) {
            majorDataTxt[i] = ResManager.getText("ChartQuoteScreen.majorDataTxt", i);
            lastTranTxt[i] = ResManager.getText("ChartQuoteScreen.lastTranTxt", i);
        }

        mainDataPanel = new MainDataPanel(screen);
        bidAskSummaryPanel = new BidAskSummaryPanel(screen, 230 + 10, 320);

        /* tabbedPane */
        majorDataTab_Stock = new MajorDataTabPanel_Stock(screen);
        majorDataTab_Warrant = new MajorDataTabPanel_Warrant(screen);
        majorDataTab_CBBC = new MajorDataTabPanel_CBBC(screen);
        tranTab_Stock = new TranTabPanel_Stock(screen);
        tranTab_Warrant = new TranTabPanel_Warrant(screen);
        tranTab_CBBC = new TranTabPanel_CBBC(screen);

        tabbedPane = new IQTabbedPane();
        tabbedPane.addTab(majorDataTab_Stock, majorDataTxt);
        tabbedPane.addTab(majorDataTab_Warrant, majorDataTxt);
        tabbedPane.addTab(majorDataTab_CBBC, majorDataTxt);
        tabbedPane.addTab(tranTab_Stock, lastTranTxt);
        tabbedPane.addTab(tranTab_Warrant, lastTranTxt);
        tabbedPane.addTab(tranTab_CBBC, lastTranTxt);
        tabbedPane.setDivideRatio(0.09);

        /* tab */
        enableTabList_Stock.add(majorDataTab_Stock);
        enableTabList_Stock.add(tranTab_Stock);

        enableTabList_War.add(majorDataTab_Warrant);
        enableTabList_War.add(tranTab_Warrant);

        enableTabList_CBBC.add(majorDataTab_CBBC);
        enableTabList_CBBC.add(tranTab_CBBC);

        // default
        tabbedPane.setEnableTabList(enableTabList_Stock);
        tabbedPane.setCurrSelectedTab(majorDataTab_Stock);
        this.configTabbedPanelMap();

        Color fromColor = new Color(255, 255, 255);
        Color toColor = Color.DARK_GRAY;
        IQShadowLabel shadowLabel = new IQShadowLabel(SwingConstants.VERTICAL);
        shadowLabel.setFromToColor(fromColor, toColor);

        JPanel panel = new JPanel();
        double h = 550D;
        panel.setLayout(new TableLayout(new double[][] { { 4, TableLayout.FILL },
                { 60 / h, 1, 165 / h, 1, TableLayout.FILL } }));

        panel.add(shadowLabel, "0, 0, 0, 4");
        panel.add(mainDataPanel, "1, 0");
        panel.add(bidAskSummaryPanel, "1, 2");
        panel.add(tabbedPane, "1, 4");

        return panel;
    }

    public void inactive() {
        if (isActive()) {
            chartPanel.inactive();
            this.clearData();
            this.setActive(false);
        }
    }

    public void update(DataStruct obj) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
            }
        });
    }

    @Override
    public void clearData() {
        mainDataPanel.clearData();
        bidAskSummaryPanel.clearData();
        tabbedPane.clearData();
    }

    public String getIndustryCode() {
        return currIndustryCode;
    }

    public String getUnderlyingCode() {
        return currUnderlyingCode;
    }

    public String getRelatedACode() {
        return currACode;
    }

    public String getCode() {
        return currHCode;
    }

    /**
     * Set color for screen
     */
    public void setColor() {
        Color backgroundColour = ResManager.getColor("BigTabbedPanelBgColor");
        this.setBackground(backgroundColour);
        quotePanel.setBackground(backgroundColour);

        Color tabBG = ResManager.getColor("TabBG");
        Color highlightLine = ResManager.getColor("HighlightLine");
        Color selectedTabsText = ResManager.getColor("SelectedTabsText");
        Color selectedTabsBG = ResManager.getColor("SelectedTabsBG");
        Color selectedTabsBorder = ResManager.getColor("SelectedTabsBorder");
        Color unselectedTabsText = ResManager.getColor("UnselectedTabsText");
        Color unselectedTabsBG = ResManager.getColor("UnselectedTabsBG");
        Color unselectedShadowTo = ResManager.getColor("UnselectedShadowTo");
        Color unselectedTabsBorder = ResManager.getColor("UnselectedTabsBorder");
        tabbedPane.setColors(tabBG, highlightLine, unselectedTabsBG, unselectedTabsText, unselectedTabsBorder,
                             selectedTabsBG, selectedTabsText, selectedTabsBorder, unselectedShadowTo);

        tabbedPane.setColor();

        mainDataPanel.setColor();
        bidAskSummaryPanel.setColor();

        majorDataTab_Stock.setColor();
        majorDataTab_Warrant.setColor();
        majorDataTab_CBBC.setColor();
        tranTab_Stock.setColor();
        tranTab_Warrant.setColor();
        tranTab_CBBC.setColor();

        chartPanel.setColor();
    }

    public void setFont() {
        tabbedPane.setBaseFont(ResManager.getFont("TabFont"));
        tabbedPane.setFont();

        mainDataPanel.setFont();
        bidAskSummaryPanel.setFont();

        majorDataTab_Stock.setFont();
        majorDataTab_Warrant.setFont();
        majorDataTab_CBBC.setFont();
        tranTab_Stock.setFont();
        tranTab_Warrant.setFont();
        tranTab_CBBC.setFont();

        chartPanel.setFont();
    }

    public void setText() {
        tabbedPane.setLanguage(ResManager.getLanguage());
        tabbedPane.setText();

        mainDataPanel.setText();
        bidAskSummaryPanel.setText();

        majorDataTab_Stock.setText();
        majorDataTab_Warrant.setText();
        majorDataTab_CBBC.setText();
        tranTab_Stock.setText();
        tranTab_Warrant.setText();
        tranTab_CBBC.setText();

        chartPanel.setText();
    }

    public void keyAction(int key) {
        switch (key) {
        case KeyEvent.VK_DELETE: {
            tabbedPane.switchTab(this.getNextTabPanel(tabbedPane.getEnableTabList(), tabbedPane.getActiveTabPanel()));
            break;
        }
        case KeyEvent.VK_ADD:
        case KeyEvent.VK_SUBTRACT:
        case KeyEvent.VK_UP:
        case KeyEvent.VK_DOWN:
        case KeyEvent.VK_LEFT:
        case KeyEvent.VK_RIGHT: {
            chartPanel.keyPressed(key);
            break;
        }
        default:
            break;
        }
    }

    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DECIMAL: {
            tabbedPane.switchTab(this.getNextTabPanel(tabbedPane.getEnableTabList(), tabbedPane.getActiveTabPanel()));
            break;
        }
        case KeyEvent.VK_ADD:
        case KeyEvent.VK_SUBTRACT:
        case ScreenAction.KEY_UP:
        case ScreenAction.KEY_DOWN:
        case ScreenAction.KEY_LEFT:
        case ScreenAction.KEY_RIGHT: {
            chartPanel.keyPressed(key);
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

    public IQChartScreen getChartPanel() {
        return chartPanel;
    }

}
