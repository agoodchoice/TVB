package com.etnet.ui.miq.dualquote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.IQClient;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQTabbedPane;
import com.etnet.ui.cookie.MiqDQScreenCookieObj;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.miq.medfutures.dualquote.MiqFutureScreen4DQ;
import com.etnet.ui.miq.medportfolio.dualquote.MiqPortfolioScreen4DQ;
import com.etnet.ui.miq.news.MiqQuarterNewsScreen;
import com.etnet.ui.miq.topranking.MiqTopRankingScreen;

public class MiqDQScreen extends Screen {
    public static final int TAB_QUOTE = 0;
    public static final int TAB_NEWS = 1;
    public static final int TAB_PORTFOLIO = 2;
    public static final int TAB_RANKING = 3;
    public static final int TAB_FUTURE = 4;

    String code = "";

    JPanel controllBar = new JPanel(
            new TableLayout(new double[][] { { 0.15, TableLayout.FILL }, { TableLayout.FILL } }));;
    List<Screen> screenList = new ArrayList<Screen>();
    Screen fixScreen;

    IQTabbedPane tabbedPane;
    String[] quoteTabTitle = new String[3];
    String[] newsTabTitle = new String[3];
    String[] portfolioTabTitle = new String[3];
    String[] rankingTabTitle = new String[3];
    String[] futureTabTitle = new String[3];
    List<TabPanel> enableTabList = new ArrayList<TabPanel>();
    QuoteScreenTabPanel quoteTab;
    NewsScreenTabPanel newsTab;
    PortfolioScreenTabPanel portfolioTab;
    RankingScreenTabPanel rankingTab;
    FutureScreenTabPanel futureTab;

    Map<TabPanel, Screen> tabScreenMap = new HashMap<TabPanel, Screen>();
    Map<Integer, TabPanel> idxToTabMap = new HashMap<Integer, TabPanel>();
    Screen currFocusedScreen = null;
    MiqDQScreenCookieObj cookieObj = new MiqDQScreenCookieObj();
    int TOPLEFTPOSION = 0;
    int BOTTOMLEFTPOSTION = 2;

    private static MiqDQScreen miqDQScreen;

    public static MiqDQScreen getInstance() {
        if (miqDQScreen == null) {
            miqDQScreen = new MiqDQScreen(IQClient.MED_DUAL_QUOTE_ID);
        }
        return miqDQScreen;
    }

    private MiqDQScreen(Integer ID) {
        super(ID);
        this.setScreenViewType(ScreenViewType.MIQ_DQ);
        cookieObj.readCookie();
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    MiqQuarterNewsScreen newsScreen;

    private void createGUI() {
        fixScreen = new DQHorizontalQuoteScreen(this, TOPLEFTPOSION);
        screenList.add(fixScreen);
        Screen scr = null;
        scr = new DQHorizontalQuoteScreen(this, BOTTOMLEFTPOSTION);
        screenList.add(scr);
        quoteTab = new QuoteScreenTabPanel(this, scr);
        tabScreenMap.put(quoteTab, scr);
        idxToTabMap.put(MiqDQScreen.TAB_QUOTE, quoteTab);

        newsScreen = new MiqQuarterNewsScreen(this, 0, 1);
        screenList.add(newsScreen);
        newsTab = new NewsScreenTabPanel(this, newsScreen);
        tabScreenMap.put(newsTab, newsScreen);
        idxToTabMap.put(MiqDQScreen.TAB_NEWS, newsTab);

        scr = new MiqPortfolioScreen4DQ(this);
        screenList.add(scr);
        portfolioTab = new PortfolioScreenTabPanel(this, scr);
        tabScreenMap.put(portfolioTab, scr);
        idxToTabMap.put(MiqDQScreen.TAB_PORTFOLIO, portfolioTab);

        scr = new MiqTopRankingScreen(this);
        screenList.add(scr);
        rankingTab = new RankingScreenTabPanel(this, scr);
        tabScreenMap.put(rankingTab, scr);
        idxToTabMap.put(MiqDQScreen.TAB_RANKING, rankingTab);

        if (getFutureRight()) {
            scr = new MiqFutureScreen4DQ(this);
            screenList.add(scr);
            futureTab = new FutureScreenTabPanel(this, scr);
            tabScreenMap.put(futureTab, scr);
            idxToTabMap.put(MiqDQScreen.TAB_FUTURE, futureTab);
        }

        for (int i = 0; i < 3; i++) {
            quoteTabTitle[i] = ResManager.getText("MiqDQ.QuoteTabTitle", i);
            newsTabTitle[i] = ResManager.getText("MiqDQ.NewsTabTitle", i);
            portfolioTabTitle[i] = ResManager.getText("MiqDQ.PortfolioTabTitle", i);
            rankingTabTitle[i] = ResManager.getText("MiqDQ.RankingTabTitle", i);
            futureTabTitle[i] = ResManager.getText("MiqDQ.FutureTabTitle", i);
        }
        tabbedPane = new IQTabbedPane(IQTabbedPane.RIGHT_RECTANGLE_STYLE, true, false);
        tabbedPane.addTab(quoteTab, quoteTabTitle);
        tabbedPane.addTab(newsTab, newsTabTitle);
        tabbedPane.addTab(portfolioTab, portfolioTabTitle);
        tabbedPane.addTab(rankingTab, rankingTabTitle);
        if (getFutureRight()) {
            tabbedPane.addTab(futureTab, futureTabTitle);
        }
        tabbedPane.setDivideRatio(0.063);
        enableTabList.add(quoteTab);
        enableTabList.add(newsTab);
        enableTabList.add(portfolioTab);
        enableTabList.add(rankingTab);
        if (getFutureRight()) {
            enableTabList.add(futureTab);
        }
        tabbedPane.setEnableTabList(enableTabList);
        controllBar.add(tabbedPane.getTabHeader(), "1, 0");

        final double BW = 580;
        TableLayout layout = new TableLayout(new double[][] { { TableLayout.FILL, 20 / BW },
                { 0.5, 1, TableLayout.FILL } });
        this.setLayout(layout);
        this.add(controllBar, "1, 0, 1, 2");
        this.add(fixScreen, "0, 0");
        this.add(tabbedPane, "0, 2");

        /* only for key press test */
        // JButton btn = new JButton("Key Test Button");
        // btn.addActionListener(new ActionListener()
        // {
        // List<Integer> keyList;
        // {
        // keyList = new ArrayList<Integer>();
        // keyList.add(ScreenAction.KEY_DIVIDE);
        // keyList.add(ScreenAction.KEY_DIVIDE);
        // keyList.add(ScreenAction.KEY_DIVIDE);
        // keyList.add(ScreenAction.KEY_DIVIDE);
        // keyList.add(ScreenAction.KEY_DIVIDE);
        // keyList.add(ScreenAction.KEY_DIVIDE);
        // keyList.add(ScreenAction.KEY_DIVIDE);
        // keyList.add(ScreenAction.KEY_DIVIDE);
        // keyList.add(ScreenAction.KEY_DIVIDE);
        // keyList.add(ScreenAction.KEY_DIVIDE);
        //
        // keyList.add(ScreenAction.KEY_DECIMAL);
        // keyList.add(ScreenAction.KEY_DECIMAL);
        // keyList.add(ScreenAction.KEY_DECIMAL);
        // keyList.add(ScreenAction.KEY_DECIMAL);
        // keyList.add(ScreenAction.KEY_DECIMAL);
        //
        // keyList.add(ScreenAction.KEY_DIVIDE);
        // keyList.add(ScreenAction.KEY_DIVIDE);
        // keyList.add(ScreenAction.KEY_DIVIDE);
        // keyList.add(ScreenAction.KEY_DIVIDE);
        // keyList.add(ScreenAction.KEY_DIVIDE);
        // }
        // int count = 0;
        // public void actionPerformed(ActionEvent e)
        // {
        // if(count>=keyList.size())
        // count=0;
        // keyPressed(keyList.get(count++));
        // }
        // });
        // final double BW = 580;
        // TableLayout layout = new TableLayout(new double[][] { { TableLayout.FILL, 20 / BW }, { 0.5, 20,
        // TableLayout.FILL } });
        // this.setLayout(layout);
        // this.add(controllBar, "1, 0, 1, 2");
        // this.add(fixScreen, "0, 0");
        // this.add(btn, "0, 1");
        // this.add(tabbedPane, "0, 2");
    }

    private boolean getFutureRight() {
        return IQClient.getInstance().getAccessRightController().hasFutureDisRight();
    }

    @Override
    public void update(DataStruct dataStruct) {
        // do nothing here
    }

    @Override
    public void setCommandController(CommandController commandController) {
        this.commandController = commandController;
        if ((screenList != null) && (screenList.size() > 0)) {
            for (Screen screen : screenList) {
                screen.setCommandController(commandController);
            }
        }
    }

    @Override
    public void active(Map<Object, Object> linkInfoMap) {
        if (!isActive()) {
            code = cookieObj.getTopCode();
            fixScreen.active(code);
            if (tabbedPane.getActiveTabPanel() == null) {
                tabbedPane.switchTab(idxToTabMap.get(cookieObj.getTab()));
            } else {
                tabbedPane.getActiveTabPanel().active();
            }
            this.setActive(true);
        }

        this.setFocus();
    }

    @Override
    public void inactive() {
        if (isActive()) {
            fixScreen.inactive();
            if (tabbedPane.getActiveTabPanel() != null) {
                tabbedPane.getActiveTabPanel().inactive();
            }
            this.setActive(false);
        }
    }

    @Override
    public boolean isBelongToFIQ() {
        return false;
    }

    public void setFocus() {
        fixScreen.setFocus();
        currFocusedScreen = fixScreen;
    }

    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DIVIDE: {
            tabbedPane.switchTab(this.getNextTabPanel(tabbedPane.getEnableTabList(), tabbedPane.getActiveTabPanel()));
            break;
        }
        case ScreenAction.KEY_DECIMAL: // TODO
        {
            transferFocusToNextScreen();
            break;
        }
        default: {
            currFocusedScreen.keyPressed(key);
            break;
        }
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

    private void transferFocusToNextScreen() {
        Screen nextFocusedScreen = null;
        nextFocusedScreen = (currFocusedScreen == fixScreen) ? (tabScreenMap.get(tabbedPane.getActiveTabPanel()))
                : fixScreen;
        nextFocusedScreen.setFocus();
        currFocusedScreen = nextFocusedScreen;
    }

    public MiqDQScreenCookieObj getCookieObj() {
        return cookieObj;
    }

    public void setCookieObj(MiqDQScreenCookieObj cookieObj) {
        this.cookieObj = cookieObj;
    }

    public Screen getFixScreen() {
        return fixScreen;
    }

    public void setFixScreen(Screen fixScreen) {
        this.fixScreen = fixScreen;
    }

    @Override
    public void setColor() {
        this.setBackground(ResManager.getColor("MutiQuoteScreen.GridLineColor"));
        fixScreen.setColor();

        Color tabBgColor = ResManager.getColor("MiqDQScreen.TabBgColor");
        Color selectedTabBgColor = ResManager.getColor("MiqDQScreen.SelectedTabBgColor");
        Color selectedTabFgColor = ResManager.getColor("MiqDQScreen.SelectedTabFgColor");
        Color unselectedTabBgColor = ResManager.getColor("MiqDQScreen.UnselectedTabBgColor");
        Color unselectedTabFgColor = ResManager.getColor("MiqDQScreen.UnselectedTabFgColor");
        Color tabSplitLineColor = ResManager.getColor("MiqDQScreen.TabSplitLineColor");
        controllBar.setBackground(selectedTabBgColor);
        tabbedPane.setTabBgColor(tabBgColor);
        tabbedPane.setSelectedTabBgColor(selectedTabBgColor);
        tabbedPane.setSelectedTabFgColor(selectedTabFgColor);
        tabbedPane.setUnselectedTabBgColor(unselectedTabBgColor);
        tabbedPane.setUnselectedTabFgColor(unselectedTabFgColor);
        tabbedPane.setTabSplitLineColor(tabSplitLineColor);
        tabbedPane.setColor();
    }

    @Override
    public void setFont() {
        fixScreen.setFont();
        tabbedPane.setBaseFont(ResManager.getFont("MiqDQScreen.TabTitleFont"));
        tabbedPane.setFont();
    }

    @Override
    public void setText() {
        fixScreen.setText();
        tabbedPane.setLanguage(ResManager.getLanguage());
        tabbedPane.setText();
    }

    public void changeCode(String code) {
        this.code = code;
        if (newsScreen != null) {
            newsScreen.changeCodeByRel(code);
        }
    }

    public String getCode() {
        return this.code;
    }

    public String getTopCode() {
        return fixScreen.getCode();
    }

    /**
     * when system reconnect to Steam Server, we need to send the Only HTTP request to HTTP Server. SS request has been
     * done in Data process layer. you can refer to createGUI() function to identity which sub-screen should be override
     * reconnect function
     */
    public void reconnect() {

        for (int i = 0; i < screenList.size(); i++) {
            Screen screen = screenList.get(i);
            screen.reconnect();
        }
    }
}
