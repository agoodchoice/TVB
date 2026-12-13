package com.etnet.ui.ashare.multiquote.panel;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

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
import com.etnet.ui.chartquote.ChartQuoteScreen;
import com.etnet.ui.chartquote.MainDataPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQShadowLabel;
import com.etnet.ui.componets.IQTabbedPane;
import com.etnet.ui.singlequote.BidAskSummaryPanel;
import com.etnet.ui.translog.Util;

public class ChartQuoteShStockPanel extends IQPanel {
    JPanel quotePanel;
    IQChartScreen chartPanel;
    MainDataPanel mainDataPanel;
    BidAskSummaryPanel bidAskSummaryPanel;
    AShareMajorDataTabPanel ashareMajorDataTabPanel;
    AShareTranTabPanel ashareTranTabPanel;
    IQTabbedPane tabbedPane;
    String[] majorDataTxt = new String[3];
    String[] lastTranTxt = new String[3];

    private List<TabPanel> enableTabList_Stock = new ArrayList<TabPanel>();

    private String currHCode = "";
    private String currACode = "";
    private String currUnderlyingCode = "";
    private String currIndustryCode = "";

    private ChartQuoteScreen screen;

    public ChartQuoteShStockPanel(ChartQuoteScreen screen) {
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
        newCode = Util.getDisCode(newCode); // Added by Rocky for SH-HK code
        int newSecType = Util.getSecType(newCode);
        newSecType = (newSecType == DataLoadScreen.SEC_TYPE_NONE) ? DataLoadScreen.SEC_TYPE_STOCK : newSecType;

        boolean newHasAShare = false;
        currACode = null;
        currIndustryCode = null;

        if (newSecType == DataLoadScreen.SEC_TYPE_STOCK) {
            currIndustryCode = StaticDataController.getAShareIndustryCode(newCode);
            currACode = StaticDataController.getAShareCode(newCode);
            if ((currACode != null) && (!currACode.trim().equals(""))) {
                newHasAShare = true;
            }
        } else if ((newSecType == DataLoadScreen.SEC_TYPE_WARR) || (newSecType == DataLoadScreen.SEC_TYPE_CBBC)) {
            currUnderlyingCode = StaticDataController.getUnderlyingCode(newCode);
        }

        this.clearData();
        chartPanel.changeCode(newCode, 0, 0);

        currHCode = newCode;

        mainDataPanel.regFieldsToScreen(false);
        bidAskSummaryPanel.regFieldsToScreen(false);
        tabbedPane.regFieldsToScreen(false);
        ashareMajorDataTabPanel.regFieldsToScreen(false);
        ashareTranTabPanel.regFieldsToScreen(false);

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                bidAskSummaryPanel.setLimitAlarmSetupValue();
            }
        });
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

        ashareMajorDataTabPanel = new AShareMajorDataTabPanel(screen);
        ashareTranTabPanel = new AShareTranTabPanel(screen);
        mainDataPanel = new AShareMainDataPanel(screen);
        bidAskSummaryPanel = new BidAskSummaryPanel(screen, 230 + 10, 320) {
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

        bidAskSummaryPanel.removeBidAskSummaryBracket();
        bidAskSummaryPanel.setUseSHHongKong(true);
        enableTabList_Stock.add(ashareMajorDataTabPanel);
        enableTabList_Stock.add(ashareTranTabPanel);

        tabbedPane = new IQTabbedPane();

        tabbedPane.addTab(ashareMajorDataTabPanel, majorDataTxt);
        tabbedPane.addTab(ashareTranTabPanel, lastTranTxt);
        tabbedPane.setDivideRatio(0.09);

        // default
        tabbedPane.setEnableTabList(enableTabList_Stock);
        tabbedPane.setCurrSelectedTab(ashareMajorDataTabPanel);
        tabbedPane.setActiveTab(ashareMajorDataTabPanel);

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

    public void update(String key, Object value) {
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
        ashareMajorDataTabPanel.clearData();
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
        ashareMajorDataTabPanel.setColor();
        ashareTranTabPanel.setColor();
        chartPanel.setColor();
    }

    public void setFont() {
        tabbedPane.setBaseFont(ResManager.getFont("TabFont"));
        tabbedPane.setFont();

        mainDataPanel.setFont();
        bidAskSummaryPanel.setFont();

        chartPanel.setFont();
        ashareMajorDataTabPanel.setFont();
        ashareTranTabPanel.setFont();
    }

    public void setText() {
        tabbedPane.setLanguage(ResManager.getLanguage());
        tabbedPane.setText();

        mainDataPanel.setText();
        bidAskSummaryPanel.setText();
        ashareMajorDataTabPanel.setText();
        ashareTranTabPanel.setText();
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
