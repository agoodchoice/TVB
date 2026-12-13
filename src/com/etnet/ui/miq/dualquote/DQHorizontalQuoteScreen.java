package com.etnet.ui.miq.dualquote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;

import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQLayer;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQTabbedPane;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.miq.medsinglequote.MedBrokerNameTabPanel;
import com.etnet.ui.miq.medsinglequote.MedHeaderPanel;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.singlequote.BidAskSummaryPanel;
import com.etnet.ui.singlequote.InlineWarrantPopup;
import com.etnet.ui.singlequote.TransactionPanel;
import com.etnet.ui.translog.Util;

public class DQHorizontalQuoteScreen extends Screen {
    MedHeaderPanel headerPanel;
    CommonDataPanel_DQH commonDataPanel_stk;
    CommonDataPanel_War_DQH commonDataPanel_War;
    CommonDataPanel_CBBC_DQH commonDataPanel_CBBC;
    IQLayer commonDataLayer;
    BidAskSummaryPanel bidAskSummaryPanel;
    TransactionPanel transactionPanel;

    IQTabbedPane tabbedPane;
    MedBrokerNameTabPanel brokerNameTab;
    BrokerCodeTabPanel_DQH brokerCodeTab;
    TranChartTabPanel_DQH tranChartTab;
    RelatedNewsDataTabPanel_DQH relatedNewsTab;
    String[] brokerNameTxt = new String[3];
    String[] brokerCodeTxt = new String[3];
    String[] transactionTxt = new String[3];
    String[] newsTxt = new String[3];
    private List<TabPanel> enableTabList = new ArrayList<TabPanel>();

    private String currHCode = "";
    private String currACode = "";
    private String currUnderlyingCode = "";
    private String currIndustryCode = "";

    private int currSecType = DataLoadScreen.SEC_TYPE_STOCK;
    private boolean currHasAShare = false;
    private MiqDQScreen miqDQScreen;
    private int postion;

    public DQHorizontalQuoteScreen(MiqDQScreen miqDQScreen) {
        this.miqDQScreen = miqDQScreen;
        this.setScreenViewType(ScreenViewType.MIQ_DQ);
        this.createGUI();
        setCdSearchJPanel(headerPanel.cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
    }

    public DQHorizontalQuoteScreen(MiqDQScreen miqDQScreen, int postion) {
        this.postion = postion;
        this.miqDQScreen = miqDQScreen;
        this.setScreenViewType(ScreenViewType.MIQ_DQ);
        this.createGUI();
        setCdSearchJPanel(headerPanel.cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
    }

    public int getPostion() {
        return postion;
    }

    /**
     * Change security code.
     * 
     * @param newCode
     */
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

        // System.out.println("\n[" + this.getClass().getSimpleName() + "]" + " change to new sec code = [" + newCode +
        // "]");

        /* remove request */
        this.doRequest(false);
        codeToFieldPanelMap.clear();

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
        } else if ((newSecType == DataLoadScreen.SEC_TYPE_WARR) || (newSecType == DataLoadScreen.SEC_TYPE_CBBC)) {
            currUnderlyingCode = StaticDataController.getUnderlyingCode(newCode);
            commonDataPanel_War.changeSecCode(newCode);
        }

        commonDataLayer.switchLayer(newSecType);
        this.clearData();
        headerPanel.changeSecCode(newCode);
        if (this == miqDQScreen.getFixScreen()) {
            miqDQScreen.changeCode(newCode);
        }
        currHCode = newCode;

        this.currSecType = newSecType;
        this.currHasAShare = newHasAShare;

        TabPanel activeTabPanel = tabbedPane.getActiveTabPanel();
        if ((activeTabPanel == tranChartTab) || (activeTabPanel == relatedNewsTab)) {
            activeTabPanel.changeSecCode();
        }

        headerPanel.regFieldsToScreen(false);
        // commonDataPanel_stk.regFieldsToScreen(false);
        commonDataLayer.regFieldsToScreen(false);
        bidAskSummaryPanel.regFieldsToScreen(false);
        transactionPanel.regFieldsToScreen(false);
        tabbedPane.regFieldsToScreen(false);
        headerPanel.addHistory(newCode);
        /* add request */
        this.doRequest(true);
        this.saveSecCode(currHCode);
        
        InlineWarrantPopup.getInstance().setVisible(false);
        
    }

    private void saveSecCode(String code) {
        if (miqDQScreen.getFixScreen() == this) {
            miqDQScreen.getCookieObj().setTopCode(code);
        } else {
            miqDQScreen.getCookieObj().setBottomCode(code);
        }
    }

    private void doRequest(boolean isAddRequest) {
        if ((codeToFieldPanelMap != null) && (codeToFieldPanelMap.size() > 0)) {
            Set<String> keySet = codeToFieldPanelMap.keySet();
            Iterator<String> iter = keySet.iterator();
            while (iter.hasNext()) {
                String code = iter.next();
                if ((code == null) || (code.trim().equals(""))) {
                    continue;
                }

                Map<String, List<IQPanel>> fieldToPanelMap = codeToFieldPanelMap.get(code);
                if ((fieldToPanelMap == null) || (fieldToPanelMap.size() <= 0)) {
                    continue;
                }

                Vector<String> fieldVector = new Vector<String>(fieldToPanelMap.keySet());
                if ((fieldVector == null) || (fieldVector.size() <= 0)) {
                    continue;
                }

                if (isAddRequest) {
                    commandController.subscribeCode(code, fieldVector, this);
                } else {
                    commandController.unSubscribeCode(code, fieldVector, this);
                }
            }
        }
    }

    /**
     * Create GUI for this screen.
     */
    private void createGUI() {
        /* get multi language text for tabs */
        for (int i = 0; i < 3; i++) {
            brokerNameTxt[i] = ResManager.getText("MedSingleQuoteScreen.BrokerNameTabTitle", i);
            brokerCodeTxt[i] = ResManager.getText("MedSingleQuoteScreen.BrokerCodeTabTitle", i);
            transactionTxt[i] = ResManager.getText("MiqDQ.TransactionTabTitle", i);
            newsTxt[i] = ResManager.getText("MedSingleQuoteScreen.NewsTabTitle", i);
        }

        headerPanel = new MedHeaderPanel(this, false, CodeSearchJPanel.SCREEN_TYPE_MED_HORI);
        commonDataPanel_stk = new CommonDataPanel_DQH(this);
        commonDataPanel_War = new CommonDataPanel_War_DQH(this);
        commonDataPanel_CBBC = new CommonDataPanel_CBBC_DQH(this);
        commonDataLayer = new IQLayer();
        commonDataLayer.addLayer(DataLoadScreen.SEC_TYPE_STOCK + "", commonDataPanel_stk);
        commonDataLayer.addLayer(DataLoadScreen.SEC_TYPE_WARR + "", commonDataPanel_War);
        commonDataLayer.addLayer(DataLoadScreen.SEC_TYPE_CBBC + "", commonDataPanel_CBBC);
        bidAskSummaryPanel = new BidAskSummaryPanel(this);
        transactionPanel = new TransactionPanel(this, 3, 3, false, false);

        brokerNameTab = new MedBrokerNameTabPanel(this);
        brokerCodeTab = new BrokerCodeTabPanel_DQH(this);
        tranChartTab = new TranChartTabPanel_DQH(this);
        relatedNewsTab = new RelatedNewsDataTabPanel_DQH(this);

        tabbedPane = new IQTabbedPane(true);
        tabbedPane.addTab(brokerNameTab, brokerNameTxt);
        tabbedPane.addTab(brokerCodeTab, brokerCodeTxt);
        tabbedPane.addTab(tranChartTab, transactionTxt);
        tabbedPane.addTab(relatedNewsTab, newsTxt);
        tabbedPane.setDivideRatio(0.063);

        headerPanel.setTabHeader(tabbedPane.getTabHeader());

        enableTabList.add(brokerNameTab);
        enableTabList.add(brokerCodeTab);
        enableTabList.add(tranChartTab);
        enableTabList.add(relatedNewsTab);

        tabbedPane.setEnableTabList(enableTabList);
        tabbedPane.setCurrSelectedTab(brokerNameTab);

        final double BW = 580 - 20;
        final double BH = 310 / 2;

        double w1 = 170 / BW;
        int vSplitLineWidth = 1;
        double w2 = 155 / BW;
        double w3 = TableLayout.FILL;

        double h1 = 20D / BH;
        double h2 = 90 / BH;
        double h3 = TableLayout.FILL;

        double[][] size = { { w1, vSplitLineWidth, w2, vSplitLineWidth, w3 }, { h1, h2, h3 } };
        this.setLayout(new TableLayout(size));

        this.add(headerPanel, "0, 0, 4, 0");
        // this.add(commonDataPanel_stk, "0, 1, 0, 2");
        this.add(commonDataLayer, "0, 1, 0, 2");
        this.add(bidAskSummaryPanel, "2, 1");
        this.add(transactionPanel, "2, 2");
        this.add(tabbedPane, "4, 1, 4, 2");
    }

    public void active(String cd) {
        String code = cd;
        if (code == null) {
            code = currHCode;
        }
        if (code == null || code.trim().equals("")) {
            code = StaticConst.DEFAULTCODE_HK;
        }

        code = Util.codeTrim(code);
        headerPanel.addHistory(code);
        if (isActive()) {
            if (!code.equals(currHCode)) {
                this.changeSecCode(code);
            }
            headerPanel.refreshEventWhenAShare_DTDC_ETF_CAS_POS(code);
            return;
        } else {
            TabPanel activeTabPanel = tabbedPane.getActiveTabPanel();
            if (code.equals(currHCode)) {
                /* add request */
                this.doRequest(true);
                headerPanel.refreshEventWhenAShare_DTDC_ETF_CAS_POS(code);
                if (activeTabPanel == tranChartTab) {
                    tranChartTab.getTransactionChartPanel().active();
                } else if (activeTabPanel == relatedNewsTab) {
                    relatedNewsTab.active();
                }
            } else {
                codeToFieldPanelMap.clear();
                this.changeSecCode(code);
            }

            this.setFocus();
            this.setActive(true);
        }
    }

    public void inactive() {
        if (isActive()) {
            /* remove request */
            this.doRequest(false);

            TabPanel activeTabPanel = tabbedPane.getActiveTabPanel();
            if (activeTabPanel == tranChartTab) {
                tranChartTab.getTransactionChartPanel().inactive();
            } else if (activeTabPanel == relatedNewsTab) {
                relatedNewsTab.inactive();
            }

            this.clearData();
            this.setActive(false);
        }
    }

    public void reconnect() {
        if (isActive()) {

            TabPanel activeTabPanel = tabbedPane.getActiveTabPanel();
            if (activeTabPanel == tranChartTab) {
                tranChartTab.getTransactionChartPanel().reconnect();
            }
        }
    }

    @Override
    public void update(DataStruct obj) {
        final DataStruct dataStruct = obj;
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                QuoteQueue quoteQueue = null;
                boolean isSnapshort = false;
                if (dataStruct instanceof QuoteQueue) {
                    quoteQueue = (QuoteQueue) dataStruct;
                    isSnapshort = quoteQueue.isSnapShot();
                } else if (dataStruct instanceof NewsInfoList) {
                    TabPanel activeTabPanel = tabbedPane.getActiveTabPanel();
                    if (activeTabPanel == relatedNewsTab) {
                        relatedNewsTab.update(dataStruct);
                    }
                } else {
                    System.err.println("err data struct ! ");
                    return;
                }

                if (quoteQueue == null) {
                    return;
                }

                QuoteStruct struct = null;
                for (int i = 0; i < quoteQueue.size(); i++) {
                    struct = quoteQueue.getStruct(i);
                    if (struct == null) {
                        continue;
                    }

                    String code = struct.getCode();
                    Map<String, List<IQPanel>> fieldToPanelMap = null;
                    fieldToPanelMap = codeToFieldPanelMap.get(code);
                    if ((fieldToPanelMap == null) || (fieldToPanelMap.size() <= 0)) {
                        // System.out.println("××× Ignore data, code = " + code);
                        return;
                    }

                    Map<String, Object> fieldToValueMap = struct.getFieldValueMap();
                    Set set = fieldToValueMap.entrySet();
                    Iterator iter = set.iterator();

                    Map.Entry<String, Object> entry = null;
                    String key = null;
                    Object value = null;
                    List<IQPanel> panelList = null;
                    IQPanel panel = null;

                    while (iter.hasNext()) {
                        entry = (Map.Entry) iter.next();
                        key = entry.getKey();
                        value = entry.getValue();

                        if (key.equals(ResManager.getFieldID("Top5TranPrice"))) {
                            TabPanel activeTabPanel = tabbedPane.getActiveTabPanel();
                            if (activeTabPanel == tranChartTab) {
                                tranChartTab.getTransactionChartPanel().refresh(key, value);
                            }
                            continue;
                        }

                        panelList = fieldToPanelMap.get(key);
                        if ((panelList == null) || (panelList.size() <= 0)) {
                            // System.out.println("[update] fieldID = " + key + ", value = " + value);
                        } else {
                            for (int j = 0; j < panelList.size(); j++) {
                                panel = (IQPanel) panelList.get(j);
                                if (panel != null) {
                                    panel.refresh(key, value, isSnapshort);
                                }
                            }
                        }
                    }
                }
            }
        });
    }

    @Override
    public void clearData() {
        headerPanel.clearData();
        // commonDataPanel_stk.clearData();
        commonDataLayer.clearData();
        bidAskSummaryPanel.clearData();
        transactionPanel.clearData();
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

    public void regFields(String code, Vector<String> fieldVector, IQPanel panel, boolean needProcess) {

        if ((code == null) || (code.trim().equals(""))) {
            // System.err.println("Sec Code  err !");
            return;
        }
        if ((fieldVector == null) || (fieldVector.size() <= 0) || (panel == null)) {
            return;
        }

        Map<String, List<IQPanel>> fieldToPanelMap = codeToFieldPanelMap.get(code);
        if (fieldToPanelMap == null) {
            fieldToPanelMap = new TreeMap<String, List<IQPanel>>();
            codeToFieldPanelMap.put(code, fieldToPanelMap);
        }

        String fieldID = null;
        List<IQPanel> panelList = null;
        Vector<String> needAddFieldVector = new Vector<String>();
        for (int i = 0; i < fieldVector.size(); i++) {
            fieldID = fieldVector.get(i);
            panelList = fieldToPanelMap.get(fieldID);
            if (panelList == null) {
                panelList = new ArrayList<IQPanel>();
                fieldToPanelMap.put(fieldID, panelList);
            }
            panelList.add(panel);
            needAddFieldVector.add(fieldID);
        }

        if ((needProcess) && (needAddFieldVector.size() > 0)) {
            commandController.subscribeCode(code, needAddFieldVector, this);
        }
    }

    public void unRegFields(String code, Vector<String> fieldVector, IQPanel panel, boolean needProcess) {

        if ((code == null) || (code.equals(""))) {
            // System.out.println("[font-end] [unRegfields] code = null/empty !");
            return;
        }

        if ((fieldVector == null) || (fieldVector.size() <= 0) || (panel == null)) {
            return;
        }

        Map<String, List<IQPanel>> fieldToPanelMap = codeToFieldPanelMap.get(code);
        if (fieldToPanelMap == null) {
            fieldToPanelMap = new TreeMap<String, List<IQPanel>>();
            codeToFieldPanelMap.put(code, fieldToPanelMap);
        }

        String fieldID = null;
        List<IQPanel> panelList = null;
        Vector<String> needRemoveFieldVector = new Vector<String>();
        for (int i = 0; i < fieldVector.size(); i++) {
            fieldID = fieldVector.get(i);
            panelList = fieldToPanelMap.get(fieldID);

            if (panelList == null) {
                continue;
            }

            if (panelList.contains(panel)) {
                panelList.remove(panel);
                if (panelList.size() <= 0) {
                    fieldToPanelMap.remove(fieldID);
                    needRemoveFieldVector.add(fieldID);
                }
            }
        }
        if (fieldToPanelMap.size() <= 0)
            codeToFieldPanelMap.remove(code);

        if ((needProcess) && (needRemoveFieldVector.size() > 0)) {
            // remove request
            commandController.unSubscribeCode(code, needRemoveFieldVector, this);
        }
    }

    /**
     * Set color for screen
     */
    public void setColor() {
        Color backgroundColour = ResManager.getColor("SingleQuoteScreen.GridLineColor");
        Color tabBG = ResManager.getColor("TitleBarBGColor");
        Color highlightLine = ResManager.getColor("HighlightLine");
        Color selectedTabsText = ResManager.getColor("SelectedTabsText");
        Color selectedTabsBG = ResManager.getColor("SelectedTabsBG");
        Color selectedTabsBorder = ResManager.getColor("SelectedTabsBorder");
        Color unselectedTabsText = ResManager.getColor("UnselectedTabsText");
        Color unselectedTabsBG = ResManager.getColor("UnselectedTabsBG");
        Color unselectedShadowTo = ResManager.getColor("TitleBarBGColor");
        Color unselectedTabsBorder = ResManager.getColor("UnselectedTabsBorder");

        this.setBackground(backgroundColour);
        headerPanel.setColor();
        // commonDataPanel_stk.setColor();
        commonDataLayer.setColor();
        bidAskSummaryPanel.setColor();
        transactionPanel.setColor();
        tabbedPane.setColors(tabBG, highlightLine, unselectedTabsBG, unselectedTabsText, unselectedTabsBorder,
                             selectedTabsBG, selectedTabsText, selectedTabsBorder, unselectedShadowTo);
        tabbedPane.setColor();
    }

    public void setFont() {
        headerPanel.setFont();
        // commonDataPanel_stk.setFont();
        commonDataLayer.setFont();
        bidAskSummaryPanel.setFont();
        transactionPanel.setFont();

        tabbedPane.setBaseFont(ResManager.getFont("MedSingleQuoteScreen.TabTitleFont"));
        tabbedPane.setFont();
    }

    public void setText() {
        headerPanel.setText();
        // commonDataPanel_stk.setText();
        commonDataLayer.setText();
        bidAskSummaryPanel.setText();
        transactionPanel.setText();

        tabbedPane.setLanguage(ResManager.getLanguage());
        tabbedPane.setText();
    }

    public void windowDeIconified() {
        this.setFocus();
    }

    public void setFocus() {
        headerPanel.setFocus();
    }

    public String getScreenType() {
        screenType = StaticConst.SCREEN_TYPE_SECURITIES;
        return screenType;
    }

    public MedHeaderPanel getTopPanel() {
        return headerPanel;
    }

    @Override
    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DIVIDE: {
            tabbedPane.switchTab(this.getNextTabPanel(tabbedPane.getEnableTabList(), tabbedPane.getActiveTabPanel()));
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

    @Override
    public boolean isBelongToFIQ() {
        return false;
    }

    public JTextField getTextField() {
        return getTopPanel().getTextField();
    }
}
