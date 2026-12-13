package com.etnet.newsscreen;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import java.util.regex.Pattern;

import javax.swing.AbstractButton;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.network.http.HTTPConnectController;
import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.newsstruct.CodeStruct;
import com.etnet.storage.struct.newsstruct.IndustryCode;
import com.etnet.storage.struct.newsstruct.NewsFilterInfo;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.storage.structformatter.newsformatter.NewsFormatter;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.FunctionView;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.translog.Util;
import com.etnet.utilities.NumberFormatter;
import com.etnet.utilities.Stack;

/**
 * It's the main NewsScreen, including 3 panels: TopPanel, CenterPanel, BottomPanel
 * 
 * @classname : NewsScreen.java
 * @author : chris
 * @version :
 * @data : 2010-5-18
 */
public class NewsScreen extends Screen implements MouseListener, TreeSelectionListener, ActionListener, ItemListener {
    public void setFrame(JFrame frame) {
        this.frame = frame;
        // if (frame != null) {
        // frame.setSize(NewsScreen.NEWS_WIDTH + IQClient.H_INSET_WIDTH, NewsScreen.NEWS_HEIGHT
        // + IQClient.V_INSET_HEIGHT);
        // }
    }

    public int getFunctionViewType() {
        return FunctionView.POPUP_SCREEN_FUNCTIONVIEW;
    }

    CommandController commandController;
    IQStorageController iqStorageController;
    HTTPConnectController httpConnectController;

    /** It's the state for the top menus */
    // public final static String MENU_ETNEWS = "ET News";
    // public final static String MENU_TIPS = "Tips";
    // public final static String MENU_RUMOUR = "Rumour";
    // public final static String MENU_HKEX = "HKex";
    public final static String MENU_NEWS_SEARCH = "News Search";
    public final static String MENU_MY_NEWS = "My News";
    public final static String MENU_EVENT_NEWS = "Event News";
    public final static String MENU_ALERT_SETUP = "Alert Setup";

    /** It's the state for each Component, including the Eng and Chi states */
    public final static int STATE_ETNEWS_CHI = 0;
    public final static int STATE_ETNEWS_ENG = 1;
    public final static int STATE_TIPS = 2;
    public final static int STATE_COMMENTARY = 3;
    public final static int STATE_RUMOUR = 4;
    public final static int STATE_HKEX_CHI = 5;
    public final static int STATE_HKEX_ENG = 6;
    public final static int STATE_NEWS_SEARCH = 7;
    public final static int STATE_MY_NEWS = 8;
    public final static int STATE_EVENT_NEWS = 9;

    /** It's for pressing "/" to change the tab for news */
    public final static int TAB_ETNET_NEWS = 0;
    public final static int TAB_COMMENTARY = 1;
    public final static int TAB_RUMOUR = 2;
    public final static int TAB_HKEX = 3;
    public final static int TAB_NEWS_SARCH = 4;
    public final static int TAB_MY_NEWS_FOLDER = 5;

    /** Names for MouseListener */
    public final static String COMMAND_TOPIC_OPEN = "Topic Open";// label in filter for topic
    public final static String COMMAND_TOPIC_CHANGED = "Topic Changed";// CategoryJPanel
    public final static String COMMAND_TOPIC_CLOSE = "Topic Close";// Close CategoryJPanel
    // public final static String COMMAND_SETUP_CLOSE = "Setup Close";
    public final static String COMMAND_VIEW = "View";// view in filter
    public final static String COMMAND_KEYWORD = "Key word";// keyword in filter
    public final static String COMMAND_INDUSTRY_CHANGED = "Industry Changed";// industry in filter
    public final static String COMMAND_BOTTOM_TOPIC = "Bottom Topic";
    public final static String COMMAND_BOTTOM_STOCK = "Bottom Stock";
    public final static String COMMAND_BOTTOM_INDUSTRY = "Bottom Industry";
    public final static String COMMAND_CHI_SEARCH = "Chi Search";
    public final static String COMMAND_ENG_SEARCH = "Eng Search";
    public final static String COMMAND_SEARCH = "Search";// searchbutton in searchbar
    public final static String COMMAND_RESET = "Reset";
    public final static String COMMAND_ALERT_CLOSE = "Alert Close";
    public final static String COMMAND_START_CALENDER = "Strat Calender";
    public final static String COMMAND_END_CALENDER = "End Calender";
    public final static String COMMAND_PRINT = "Print";

    /** Functype is used for judging filtered by */
    public final static int FUNC_CHANGE_TYPE = 0;
    public final static int FUNC_CHANGE_RELCODE = 1;
    public final static int FUNC_CHANGE_KEYWORD = 2;

    /** Width */
    public final static int NEWS_WIDTH = 950;
    public final static int NEWS_HEIGHT = 550;

    /**
     * For NewsSearch It keeps the relationship between the name of checkBox and the categoryCode
     */
    private Map<String, SearchCatInfo> categoryMap = new HashMap<String, SearchCatInfo>();

    /** Eng content or Chi content */
    public int newsLang = ResManager.TC;
    private boolean isChiNews = true;
    private boolean searchChi = true;
    private boolean isFirstOpen = true;
    private int lang = ResManager.TC;

    public static int state_I;
    public static String state_S;
    /**
     * The last state for the newsScreen It can be type, category, topic
     */
    private NewsFilterInfo oldKey = null;

    // JFrame newsFrame = new JFrame();
    /** Top of the news screen,includes the buttons for the screen */
    TopPanel topPanel;

    /** Center of the news screen, includes leftTitlePanel, newsHeadLinePanel, newsContentPanel */
    CenterPanel centerPanel;
    BottomPanel bottomPanel;
    // CenterNewsPane centerNewsPane;
    HLTableModel tableModel;
    HLTableModel eventModel;

    AlertSetupPanel alertSetupPanel;

    IndustryComboxModel indComboxModel;

    /** The stack is for storing the filter infos */
    Stack filterStack = new Stack(10);
    ViewComboxModel viewComboxModel;

    CategoryJPanel jpCategory;
    CategoryEnJPanel jpCategoryEN;
    // Calender startCalender;
    // Calender endCalender;

    /** For the headline info for the table */
    List<NewsInfo> listForScreen = new Vector<NewsInfo>();

    /** The info for the searchBarPanel */
    SearchInfoStruct searchInfoStruct = new SearchInfoStruct();
    SearchInfoStruct enSearchInfoStruct = new SearchInfoStruct();

    /***/
    private ContentInfo currContentInfo;

    /** The list to store my news */
    List<String> myNewsList = new Vector<String>();
    public static int myNewsListSize = 0;

    /** The list for eventNews */
    public static List<NewsFilterInfo> alertList = new ArrayList<NewsFilterInfo>();

    public static List<Screen> alertScreens = new ArrayList<Screen>();
    /**
     * key : String title name value : integer menu type
     */
    public static Map<String, Integer> STATE_MAP = new HashMap<String, Integer>();
    public static Map<String, Integer> TAB_MAP = new HashMap<String, Integer>();
    double autoResizeRatio = IQController.monitorRatio;

    public NewsScreen(Integer ID) {
        super(ID);
        init();
    }

    public void init() {
        initData();
        initLogoImage();
    }

    public void initUI() {
        topPanel = new TopPanel(this);
        centerPanel = new CenterPanel(this);
        bottomPanel = new BottomPanel(this);
        tableModel = new HLTableModel(this);
        eventModel = new HLTableModel(this);
        alertSetupPanel = new AlertSetupPanel(this);

        myNewsList = commandController.getMyNewsList();
        iqStorageController.changeMyNewsState(myNewsList, true);
        myNewsListSize = myNewsList.size();
        for (int i = 0; i < myNewsList.size(); i++) {

            String newsID = myNewsList.get(i);
            List<String> newsIDs = new ArrayList<String>();
            newsIDs.add(newsID);
            if (iqStorageController.getNewsInfos(newsIDs) == null
                    || iqStorageController.getNewsInfos(newsIDs).size() == 0) {
                removeMyNews(newsID);
            }
        }
        if (myNewsListSize == 0) {
            topPanel.setMyNewsEnable(false);
        }

        this.setSize(new Dimension((int)(NEWS_WIDTH*autoResizeRatio), (int)(NEWS_HEIGHT*autoResizeRatio)));
        this.setLayout(new BorderLayout());

        topPanel.setPreferredSize(new Dimension((int)(NEWS_WIDTH*autoResizeRatio), (int)(55*autoResizeRatio)));
        topPanel.changeState(STATE_ETNEWS_CHI);
        topPanel.setBackground(Color.white);
        centerPanel.setPreferredSize(new Dimension((int)(NEWS_WIDTH*autoResizeRatio), (int)(515*autoResizeRatio)));
        centerPanel.setBackground(Color.gray);
        indComboxModel = new IndustryComboxModel();
        indComboxModel.setIndustry((Vector<IndustryCode>) StaticDataController.getIndustryCodeList(), ResManager.TC);

        viewComboxModel = new ViewComboxModel();
        String cookie = CookieManager.getValue(StaticConst.COOKIE_NEWS_VIEW);
        List<NewsFilterInfo> cookieInfoList = getCookieList(cookie);
        if (cookieInfoList != null)
            filterStack.addAll(cookieInfoList);

        viewComboxModel.setFilters(filterStack.getVector(), ResManager.TC);
        centerPanel.centerPane.newsPanel.filterPanel.industryJcb.setModel(indComboxModel);
        centerPanel.centerPane.newsPanel.filterPanel.viewJcb.setModel(viewComboxModel);

        this.add(topPanel, BorderLayout.NORTH);
        this.add(centerPanel, BorderLayout.CENTER);
        this.add(bottomPanel, BorderLayout.SOUTH);
        centerPanel.setTableModel(tableModel, STATE_ETNEWS_CHI);
        centerPanel.searchPanel.centerNewsPane.setTableModel(tableModel, STATE_NEWS_SEARCH);
        centerPanel.myNewsPane.setTableModel(tableModel, STATE_MY_NEWS);
        centerPanel.eventScreen.setTableModel(eventModel, STATE_EVENT_NEWS);
        this.setColor();
        this.setFont();
        this.setText();
        viewComboxModel.setSelectedItem(ViewComboxModel.INFOALL);
    }

    private List<NewsFilterInfo> getCookieList(String string) {
        List<NewsFilterInfo> list = null;
        if (string == null || string.trim().equals("")) {
            return null;
        } else {
            String[] values = string.split("\\$");
            if (values == null || values.length == 0) {
                return null;
            } else {
                list = new ArrayList<NewsFilterInfo>();
                for (int i = 0; i < values.length; i++) {
                    NewsFilterInfo info = new NewsFilterInfo();
                    String[] infoValues = values[i].split("\\|");
                    String code = infoValues[0];// relateCode
                    String keyword = infoValues[1];// keyword
                    String target = infoValues[2];// The info is keyword or filter
                    String type = infoValues[3];// type
                    String lang = infoValues[4];// language
                    if (!code.equals("null")) {
                        CodeStruct codeStruct = new CodeStruct();
                        codeStruct.setCode(code);
                        info.setCodeStruct(codeStruct);
                    }
                    if (!keyword.equals("null"))
                        info.setKeyword(keyword.trim());
                    if (!target.equals("null"))
                        info.setTarget(target);
                    if (!target.equals("null"))
                        info.setType(type);
                    if (!lang.equals("null"))
                        info.setLang(lang);
                    list.add(info);
                }
                return list;
            }
        }
    }

    public void initData() {
        STATE_MAP.put(NewsStorage.ETNET_NEWS, STATE_ETNEWS_CHI);
        STATE_MAP.put(NewsStorage.EN_ETNET_NEWS, STATE_ETNEWS_ENG);
        STATE_MAP.put(NewsStorage.TIPS, STATE_TIPS);
        STATE_MAP.put(NewsStorage.COMMENTARY, STATE_COMMENTARY);
        STATE_MAP.put(NewsStorage.RUMOUR, STATE_RUMOUR);
        STATE_MAP.put(NewsStorage.HKEX_NEWS, STATE_HKEX_CHI);
        STATE_MAP.put(NewsStorage.EN_HKEX_NEWS, STATE_HKEX_ENG);
        STATE_MAP.put(NewsStorage.ETNET_NEWS, STATE_ETNEWS_CHI);
        STATE_MAP.put(MENU_NEWS_SEARCH, STATE_NEWS_SEARCH);
        STATE_MAP.put(MENU_MY_NEWS, STATE_MY_NEWS);
        STATE_MAP.put(MENU_EVENT_NEWS, STATE_EVENT_NEWS);

        TAB_MAP.put(NewsStorage.ETNET_NEWS, TAB_ETNET_NEWS);
        TAB_MAP.put(NewsStorage.COMMENTARY, TAB_COMMENTARY);
        TAB_MAP.put(NewsStorage.RUMOUR, TAB_RUMOUR);
        TAB_MAP.put(NewsStorage.HKEX_NEWS, TAB_HKEX);
        TAB_MAP.put(MENU_NEWS_SEARCH, TAB_NEWS_SARCH);
        TAB_MAP.put(MENU_MY_NEWS, TAB_MY_NEWS_FOLDER);

        List<String> chinaList = new ArrayList<String>();
        SearchCatInfo chinaInfo = new SearchCatInfo();
        chinaInfo.setInfoList(chinaList);
        chinaInfo.setType(HTTPConnectController.CATEGORY);
        chinaList.add("C1");
        chinaList.add("L6");

        List<String> resultList = new ArrayList<String>();
        SearchCatInfo resultInfo = new SearchCatInfo();
        resultInfo.setInfoList(resultList);
        resultInfo.setType(HTTPConnectController.CATEGORY);
        resultList.add("L1");

        List<String> researchList = new ArrayList<String>();
        SearchCatInfo researchInfo = new SearchCatInfo();
        researchInfo.setInfoList(researchList);
        researchInfo.setType(HTTPConnectController.CATEGORY);
        researchList.add("L17");
        researchList.add("L5");

        List<String> macList = new ArrayList<String>();
        SearchCatInfo macInfo = new SearchCatInfo();
        macInfo.setInfoList(macList);
        macInfo.setType(HTTPConnectController.CATEGORY);
        macList.add("F1");

        List<String> newNewsList = new ArrayList<String>();

        List<String> compNewsList = new ArrayList<String>();
        SearchCatInfo compInfo = new SearchCatInfo();
        compInfo.setInfoList(compNewsList);
        compInfo.setType(HTTPConnectController.CATEGORY);
        compNewsList.add("L2");
        compNewsList.add("L7");
        compNewsList.add("L9");
        compNewsList.add("L10");
        compNewsList.add("L11");
        compNewsList.add("L13");
        compNewsList.add("L15");
        compNewsList.add("L16");

        List<String> warrList = new ArrayList<String>();
        SearchCatInfo warrInfo = new SearchCatInfo();
        warrInfo.setInfoList(warrList);
        warrInfo.setType(HTTPConnectController.CATEGORY);
        warrList.add("L14");

        List<String> ETFList = new ArrayList<String>();
        SearchCatInfo ETFInfo = new SearchCatInfo();
        ETFInfo.setInfoList(ETFList);
        ETFInfo.setType(HTTPConnectController.TOPIC);
        ETFList.add(NewsStorage.ETF_SEARCH);

        /** For eng search */
        List<String> blockList = new ArrayList<String>();
        SearchCatInfo blockInfo = new SearchCatInfo();
        blockInfo.setInfoList(blockList);
        blockInfo.setType(HTTPConnectController.TOPIC);
        blockList.add(NewsStorage.EN_BLOCK_TRADE_1);
        /***/

        List<String> forexList = new ArrayList<String>();
        SearchCatInfo forexInfo = new SearchCatInfo();
        forexInfo.setInfoList(forexList);
        forexInfo.setType(HTTPConnectController.CATEGORY);
        forexList.add("M1");
        forexList.add("M6");
        forexList.add("M8");

        List<String> ipoList = new ArrayList<String>();
        SearchCatInfo ipoInfo = new SearchCatInfo();
        ipoInfo.setInfoList(ipoList);
        ipoInfo.setType(HTTPConnectController.CATEGORY);
        ipoList.add("L12");

        List<String> comEventList = new ArrayList<String>();

        List<String> rumList = new ArrayList<String>();
        SearchCatInfo rumInfo = new SearchCatInfo();
        rumInfo.setInfoList(rumList);
        rumInfo.setType(HTTPConnectController.NEWSTYPE);
        rumList.add("ETR");

        chinaInfo.setKey(NewsStorage.CHINA_NEWS);
        resultInfo.setKey(NewsStorage.RESULT_AN);
        researchInfo.setKey(NewsStorage.RESEARCH_RE);
        macInfo.setKey(NewsStorage.MACRO_ECON);
        compInfo.setKey(NewsStorage.COMPANY_NEWS);
        warrInfo.setKey(NewsStorage.WARRANT_NEWS);
        ETFInfo.setKey(NewsStorage.ETF_SEARCH);
        forexInfo.setKey(NewsStorage.FOREX_METALS);
        ipoInfo.setKey(NewsStorage.IPO);
        rumInfo.setKey(NewsStorage.RUMOUR);
        blockInfo.setKey(NewsStorage.BLOCK_TRADE);

        categoryMap.put(NewsStorage.CHINA_NEWS, chinaInfo);
        categoryMap.put(NewsStorage.RESULT_AN, resultInfo);
        categoryMap.put(NewsStorage.RESEARCH_RE, researchInfo);
        categoryMap.put(NewsStorage.MACRO_ECON, macInfo);
        // categoryMap.put(NewsStorage., newNewsList);
        categoryMap.put(NewsStorage.COMPANY_NEWS, compInfo);
        categoryMap.put(NewsStorage.WARRANT_NEWS, warrInfo);
        categoryMap.put(NewsStorage.ETF_SEARCH, ETFInfo);
        categoryMap.put(NewsStorage.FOREX_METALS, forexInfo);
        categoryMap.put(NewsStorage.IPO, ipoInfo);
        // categoryMap.put(NewsStorage.com, chinaList);
        categoryMap.put(NewsStorage.RUMOUR, rumInfo);
        categoryMap.put(NewsStorage.BLOCK_TRADE, blockInfo);

    }

    public void active(String code) {
        if (isFirstOpen) {
            initUI();
            isFirstOpen = false;
        }
        {
            this.changeState(NewsStorage.ETNET_NEWS);
            tree.setSelectionRow(1);
            // isEditorChoice = true;
            // listForScreen.clear();
            // tableModel.setList(listForScreen);
            // commandController.sendGetEditorChoice(this);
        }
        // this.changeState(NewsStorage.ETNET_NEWS);
        // NewsFilterInfo info = new NewsFilterInfo();
        // info.setKeyword(NewsStorage.ETNET_NEWS);
        // info.setTarget(ResManager.getText("NewsScreen.Target_Type", this.lang));
        // info.setType(this.state_S);
        // // this.changeGetNews(info);
        // changeFunc(info, newsLang, FUNC_CHANGE_TYPE);
    }

    public void active(Map<Object, Object> linkInfoMap) {
        Object option = linkInfoMap.get(StaticConst.SCREENPARAM_OPTION);
        Object codeInstance = linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        CodeStruct codeStruct = null;
        if (codeInstance != null) {
            if (codeInstance instanceof CodeStruct) {
                codeStruct = ((CodeStruct) codeInstance).clone();
            } else if (codeInstance instanceof String) {
                codeStruct = new CodeStruct();
                codeStruct.setCode((String) codeInstance);
            }
        }
        // String code = codeStruct.toString();
        String newsType = (String) linkInfoMap.get(StaticConst.SCREENPARAM_NEWSTYPE);
        String newsID = (String) linkInfoMap.get(StaticConst.SCREENPARAM_NEWSID);
        // System.out.println("option : " + option + ", code : " + code + ", newsType : " + newsType + ", newsID : "
        // + newsID);
        NewsFilterInfo info = new NewsFilterInfo();
        String name = "";
        if (isFirstOpen) {
            initUI();
            isFirstOpen = false;
        }
        resetNewsUI();
        if (newsID != null && !newsID.trim().equals("")) {
            if (codeStruct != null) {// From SingleQScreen relatedCode
                if (newsType.equals(NewsStorage.ETE)) {
                    name = NewsStorage.EN_ETNET_NEWS;
                } else if (newsType.equals(NewsStorage.ETN) || newsType.equals(NewsStorage.ETR)) {
                    name = NewsStorage.ETNET_NEWS;
                }
                changeState(name);
                // From multiQScreen relatedCode
                if (codeStruct != null && StaticDataController.isAShareCode(codeStruct.getCode())) {
                    info.setKeyword(NewsStorage.ASHARE_NEWS);
                    info.setTarget(NewsStorage.TARGET_TOPIC);
                    TreeNode root = (TreeNode) (tree.getModel().getRoot());
                    Enumeration chlides = root.children();
                    while (chlides.hasMoreElements()) {
                        DefaultMutableTreeNode object = (DefaultMutableTreeNode) chlides.nextElement();
                        if (object.getUserObject().toString().equals(NewsStorage.ASHARE_NEWS)) {
                            tree.getSelectionModel().setSelectionPath(new TreePath(object.getPath()));
                            break;
                        }
                    }
                    info.setType(this.state_S);
                    info.setNewsID(newsID);
                    this.changeFunc(info, lang, FUNC_CHANGE_TYPE);
                } else {
                    info.setKeyword(codeStruct.toAllCode());
                    info.setCodeStruct(codeStruct);
                    info.setTarget(NewsStorage.TARGET_CODE);
                    info.setType(this.state_S);
                    info.setNewsID(newsID);
                    this.changeFunc(info, lang, FUNC_CHANGE_RELCODE);
                    centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.setText(codeStruct.toCode());
                    centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.selectAll();
                    centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.requestFocusInWindow();
                }

            } else if (newsType != null && !newsType.trim().equals("")) {// From the newsBar
                name = NewsFormatter.typeStringMap.get(newsType);
                changeState(name);
                long l3 = System.currentTimeMillis();
                long l4 = System.currentTimeMillis();
                info.setTarget(NewsStorage.TARGET_TYPE);
                info.setType(this.state_S);
                info.setNewsID(newsID);
                info.setKeyword(name);
                this.changeFunc(info, lang, FUNC_CHANGE_TYPE);

            }
            // setSelectedNews(newsID);
        } else if (codeStruct != null) {// come from TransScreen
            name = NewsStorage.ETNET_NEWS;
            changeState(name);
            if (StaticDataController.isAShareCode(codeStruct.getCode())) {
                TreeNode root = (TreeNode) (tree.getModel().getRoot());
                Enumeration chlides = root.children();
                while (chlides.hasMoreElements()) {
                    DefaultMutableTreeNode object = (DefaultMutableTreeNode) chlides.nextElement();
                    if (object.getUserObject().toString().equals(NewsStorage.ASHARE_NEWS)) {
                        tree.getSelectionModel().setSelectionPath(new TreePath(object.getPath()));
                        break;
                    }
                }
            } else {
                info.setCodeStruct(codeStruct);
                info.setKeyword(codeStruct.toAllCode());
                info.setTarget(NewsStorage.TARGET_CODE);
                info.setType(this.state_S);
                info.setNewsID(newsID);
                this.changeFunc(info, lang, FUNC_CHANGE_RELCODE);
                int index = 0;
                if (newsID == null) {
                    index = 0;
                } else {
                    index = findNewsTableRowIndex(newsID);
                }
                // System.out.println(centerPanel.centerPane.newsPanel.centerNewsPane.hlJsp.getVerticalScrollBar().getMinimum());
                // System.out.println(centerPanel.centerPane.newsPanel.centerNewsPane.hlJsp.getVerticalScrollBar().getMaximum());
                // centerPanel.centerPane.newsPanel.centerNewsPane.hlJsp.getVerticalScrollBar().setValue(index);
                centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.setText(codeStruct.toCode());
                centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.selectAll();
                centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.requestFocusInWindow();
            }
        }

        else {
            if ((option == StaticConst.SCREENOPTION_NEWS_ETNETNEWS_ALL)
                    || (option == StaticConst.SCREENOPTION_NEWS_ETNETNEWS)) {
                name = NewsStorage.ETNET_NEWS;
            } else if (option == StaticConst.SCREENOPTION_NEWS_COMMENTARYANDTIPS) {
                name = NewsStorage.COMMENTARY;

            } else if (option == StaticConst.SCREENOPTION_NEWS_HKEXNEWS) {
                name = NewsStorage.HKEX;
            } else if (option == StaticConst.SCREENOPTION_NEWS_MYNEWSALERT) {
                name = MENU_EVENT_NEWS;
            } else if (option == StaticConst.SCREENOPTION_NEWS_MYNEWSFOLDER) {
                name = MENU_MY_NEWS;
            } else if (option == StaticConst.SCREENOPTION_NEWS_NEWSSEARCH) {
                name = MENU_NEWS_SEARCH;
            } else if (option == StaticConst.SCREENOPTION_NEWS_RUMOURS) {
                name = NewsStorage.RUMOUR;

            }

            if (name.equals(MENU_MY_NEWS) && topPanel.isMyNewsAble() == false) {
                // JOptionPane.showMessageDialog(null, ResManager.getText("NewsScreen.MyFolderEnable"), ResManager
                // .getText("NewsScreen.Alert"), JOptionPane.INFORMATION_MESSAGE);
                Util.showMessageDialog(this, ResManager.getText("NewsScreen.MyFolderEnable"));
                name = NewsStorage.ETNET_NEWS;
            }
            if (name.equals("NewsScreen.ETNetNews") || name.equals("NewsScreen.HKEx")) {
                name = ResManager.getText(name, newsLang);
            }
            changeState(name);
            // long l3 = System.currentTimeMillis();
            // info.setKeyword(this.state_S);
            // info.setTarget(NewsStorage.TARGET_TYPE);
            // info.setType(this.state_S);
            // this.changeFunc(info, lang, FUNC_CHANGE_TYPE);
            long l4 = System.currentTimeMillis();
            // System.out.println("changeFunc " + ", time : " + (l4 - l3));
            if (jpCategory != null) {
                jpCategory.inActive();
                count = true;
            }
            if (jpCategoryEN != null) {
                jpCategoryEN.inActive();
                count = true;
            }
            tree.setSelectionRow(0);
        }
        setHeadLineFocus();
    }

    public void update(DataStruct dataStruct) {
        if (dataStruct == null)
            return;
        NewsInfoList list = (NewsInfoList) dataStruct;
        List<NewsInfo> infoList = list.getList();
        updateList(infoList);
    }

    public void updateList(List<NewsInfo> updateList) {
        if (updateList.size() == 1 && isEditorChoice)
            return;
        // System.out.println("list size : " + updateList.size());
        for (int i = 0; i < updateList.size(); i++) {
            NewsInfo update = updateList.get(i);

            if (update.getNewsState() == NewsStorage.NEWS_STATE_ADD) {
                int index = findInsertedNewsTableRowIndex(update);
                int indexExist = findNewsTableRowIndex(update);
                if (indexExist == -1) {
                    listForScreen.add(index, update);
                    tableModel.fireTableRowsInserted(index, index);
                    // setSelectedHeadline(m_currentNewsInfo);
                }
                // if (listForScreen.size() == 1) {
                // setSelectedNews(null);
                // }
            } else if (update.getNewsState() == NewsStorage.NEWS_STATE_UPDATE) {
                if (updateList.size() == 1) {

                    int index = findNewsTableRowIndex(update);
                    if (index >= 0) {
                        listForScreen.get(index).clone(update);
                        tableModel.fireTableRowsUpdated(index, index);
                        // setSelectedHeadline(m_currentNewsInfo);
                    } else {
                        int index1 = findInsertedNewsTableRowIndex(update);
                        int indexExist = findNewsTableRowIndex(update);
                        if (indexExist == -1) {
                            listForScreen.add(index1, update);
                            tableModel.fireTableRowsInserted(index1, index1);
                            // setSelectedHeadline(m_currentNewsInfo);
                        }
                        // if (listForScreen.size() == 1) {
                        // setSelectedNews(null);
                        // }
                    }
                } else {
                    int index = findInsertedNewsTableRowIndex(update);
                    int indexExist = findNewsTableRowIndex(update);
                    if (indexExist == -1) {
                        listForScreen.add(index, update);
                        tableModel.fireTableRowsInserted(index, index);
                        // setSelectedHeadline(m_currentNewsInfo);
                    }
                    // if (listForScreen.size() == 1) {
                    // setSelectedNews(null);
                    // }
                }
            } else if (update.getNewsState() == NewsStorage.NEWS_STATE_REMOVE) {
            	
            	// System.err.println(" in NewsScreen..... Deleting update =" + update);
            	
                int index = findNewsTableRowIndex(update);
                
                
                if (index >= 0) {
    				IQClient.printHttpReq(" in NewsScreen..... Deleting news =" + update
                    		+"\t index=" + index);

                    listForScreen.remove(index);
                    tableModel.fireTableRowsDeleted(index, index);
                    // setSelectedHeadline(m_currentNewsInfo);
                }
            }

        }
        // tableModel.fireTableDataChanged();
    }

    public void subscribeNews() {
        List<String> codes = new ArrayList<String>();
        codes.add("130");
        commandController.subscribeNews(codes, this);
    }

    public synchronized void changeFunc(final NewsFilterInfo info, final int lang, final int funcType) {
        // Thread thread = new Thread(new Runnable(){
        // try {
        // SwingUtilities.invokeLater(new Runnable(){
        // public void run() {
        long t1 = System.currentTimeMillis();
        long t2 = 0;
        switch (funcType) {
        case FUNC_CHANGE_TYPE:
            changeGetNews(info);
            t2 = System.currentTimeMillis();
            // System.err.println("change1 : " + (t2 - t1));
            break;
        case FUNC_CHANGE_RELCODE:
            filterRelatedCode(info, lang);
            t2 = System.currentTimeMillis();
            // System.err.println("change2 : " + (t2 - t1));
            break;
        case FUNC_CHANGE_KEYWORD:
            filterNews(info);
            t2 = System.currentTimeMillis();
            // System.err.println("change3 : " + (t2 - t1));
            break;
        default:
            break;
        }
        String newsID = info.getNewsID();
        if (listForScreen != null && listForScreen.size() != 0) {
            if (newsID == null) {
                setSelectedNews(null);
            } else {
                setSelectedNews(newsID);
            }
        }
        long t3 = System.currentTimeMillis();
        // System.err.println("setselect : " + (t3 - t2));
        // }

        // });
        // } catch (InterruptedException e) {
        // // TODO Auto-generated catch block
        // e.printStackTrace();
        // } catch (InvocationTargetException e) {
        // // TODO Auto-generated catch block
        // e.printStackTrace();
        // }
        // thread.start();
    }

    public void setSelectedNews(final String newsID) {
        final int state = this.state_I;
        Runnable runnable = new Runnable() {

            public void run() {
                int index = -1;
                if (listForScreen != null && listForScreen.size() != 0) {
                    if (newsID == null) {
                        index = 0;
                    } else {
                        index = findNewsTableRowIndex(newsID);
                    }
                    switch (state) {
                    case STATE_NEWS_SEARCH:
                        centerPanel.searchPanel.centerNewsPane.hlPanel.setRowSelectionInterval(index);
                        break;
                    case STATE_EVENT_NEWS:
                        centerPanel.eventScreen.eventPane.hlPanel.setRowSelectionInterval(index);
                        break;
                    case STATE_MY_NEWS:
                        centerPanel.myNewsPane.hlPanel.setRowSelectionInterval(index);
                        break;
                    default:
                        centerPanel.centerPane.newsPanel.centerNewsPane.hlPanel.setRowSelectionInterval(index);
                        break;
                    }
                    tableModel.userChangedHeadlineSelection(index, 0, false);
                }

            }

        };
        SwingUtilities.invokeLater(runnable);
    }

    /** Filter with categorys, types */
    public synchronized void changeGetNews(NewsFilterInfo info) {
        if (oldKey != null) {
            commandController.removeNewsData(oldKey, this);
        }
        clearHeadlinesTable();
        // listForScreen.clear();
        tableModel.setList(listForScreen);
        if (state_I == STATE_COMMENTARY) {
            commandController.addCommData(info, this);
        } else {
            commandController.addNewsData(info, this);
        }
        oldKey = info;
    }

    /** Filter with the relatedCode,filterPanel and bottompanel will use it */
    public void filterRelatedCode(NewsFilterInfo info, int lang) {
        if (oldKey != null) {
            commandController.removeNewsData(oldKey, this);
        }
        String langType = "";// TC,SC = "T", EN = "E";
        switch (lang) {
        case ResManager.ENG:
            langType = NewsStorage.LANG_EN;
            break;
        case ResManager.TC:
        case ResManager.SC:
            langType = NewsStorage.LANG_CH;
            break;
        default:
            break;
        }
        clearHeadlinesTable();
        // listForScreen.clear();
        tableModel.setList(listForScreen);
        if (info.getKeyword() != null) {
            if (info.getCodeStruct() == null) {

                CodeStruct codeStruct = new CodeStruct();
                codeStruct.setCode(info.getKeyword());
                info.setCodeStruct(codeStruct);
            }
        }
        commandController.addRelatedCode(info, langType, this);
        oldKey = info;
    }

    /** Filter with keywords */
    public void filterNews(NewsFilterInfo info) {
        if (oldKey != null) {
            commandController.removeNewsData(oldKey, this);
        }
        clearHeadlinesTable();
        // listForScreen.clear();
        tableModel.setList(listForScreen);
        // filterStack.add(info);
        // viewComboxModel.setFilters(filterStack.getVector(), ResManager.TC);
        commandController.filterNewsStorage(info, this);
        oldKey = info;
    }

    private void clearHeadlinesTable() {
        currContentInfo = null;
        synchronized (this) {
            final int lastSize = listForScreen != null ? listForScreen.size() : 0;
            listForScreen.clear();
            tableModel.fireTableRowsDeleted(0, lastSize);
        }
    }

    public void headLineClicked(NewsInfo info) {
        // System.out.println(info.toString());
        sendGetContent(info);
        setBottomData(info);
    }

    /** Reset the news UI */
    public void resetNewsUI() {
        isEditorChoice = false;
        clearHeadlinesTable();
        clearContent();
        resetJsp();
        resetFilter();
        resetTree();
        resetBottom();

    }

    // Reset the JscrollPane position
    public void resetJsp() {
        // centerPanel.searchPanel.centerNewsPane.contentPanel.contentJsp.getVerticalScrollBar().setValue(0);
        // centerPanel.myNewsPane.contentPanel.contentJsp.getVerticalScrollBar().setValue(0);
        // centerPanel.eventScreen.eventPane.contentPanel.contentJsp.getVerticalScrollBar().setValue(0);
        // centerPanel.centerPane.newsPanel.centerNewsPane.contentPanel.contentJsp.getVerticalScrollBar().setValue(0);
        centerPanel.searchPanel.centerNewsPane.hlJsp.getVerticalScrollBar().setValue(0);
        centerPanel.myNewsPane.hlJsp.getVerticalScrollBar().setValue(0);
        centerPanel.eventScreen.eventPane.hlJsp.getVerticalScrollBar().setValue(0);
        centerPanel.centerPane.newsPanel.centerNewsPane.hlJsp.getVerticalScrollBar().setValue(0);
    }

    boolean changedByView = false;

    public void resetFilter() {
        // System.err.println("reset fasle ");
        // System.out.println("reset false");
        needIndustryAction = false;
        needViewAction = false;
        centerPanel.centerPane.newsPanel.filterPanel.viewJcb.setSelectedItem(ViewComboxModel.INFOALL);
        centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.setText("");
        centerPanel.centerPane.newsPanel.filterPanel.industryJcb.setSelectedItem(IndustryComboxModel.NA);
        centerPanel.centerPane.newsPanel.filterPanel.jcbTopicText.setText("");
        needIndustryAction = true;
        needViewAction = true;
        // System.out.println("reset true");
        // System.err.println("reset true ");
    }

    public void resetTree() {
        if (tree != null) {
            // ((TreeCellRender) tree.getCellRenderer()).setSelected(false);
            // DefaultTreeModel model = (DefaultTreeModel) tree.getModel();
            // TreeNode root = (TreeNode) model.getRoot();
            // model.setRoot(root);
        }
    }

    public void resetBottom() {
        bottomPanel.resetBottom();
    }

    public void clearContent() {
        switch (this.state_I) {
        case STATE_NEWS_SEARCH:
            centerPanel.searchPanel.centerNewsPane.contentPanel.clearContent();
            break;
        case STATE_MY_NEWS:
            centerPanel.myNewsPane.contentPanel.clearContent();
            break;
        case STATE_EVENT_NEWS:
            centerPanel.eventScreen.eventPane.contentPanel.clearContent();
        default:
            centerPanel.centerPane.newsPanel.centerNewsPane.contentPanel.clearContent();
            break;
        }
    }

    public void sendGetContent(NewsInfo info) {
        long t4 = System.currentTimeMillis();
        String newsID;
        String headLine;
        String newsTime;
        String content;
        if (info == null) {
            newsID = "";
            headLine = "";
            newsTime = "";
            content = "";
        } else {
            newsID = info.getNewsID();
            headLine = info.getNewsHeadLine();
            newsTime = info.getNewsDateTime();

            content = commandController.sendGetNewsContent(newsID, this);
        }
        if (content == null) {
            return;
        }
        ContentInfo infoC = new ContentInfo();
        List<String> list = new ArrayList<String>();
        int row;
        if (this.state_I == NewsScreen.STATE_TIPS || newsID.indexOf("TIP") != -1) {

            content = formatTipsContent(content, list);
            row = list.size();
        } else {
            row = content.split("\r").length;
        }

        infoC.setContent(content);
        infoC.setHeadLine(headLine);
        infoC.setTime(newsTime);
        infoC.setRow(row);
        switch (this.state_I) {
        case STATE_NEWS_SEARCH:
            centerPanel.searchPanel.centerNewsPane.contentPanel.setContent(infoC);
            break;
        case STATE_MY_NEWS:
            centerPanel.myNewsPane.contentPanel.setContent(infoC);
            break;
        case STATE_EVENT_NEWS:
            centerPanel.eventScreen.eventPane.contentPanel.setContent(infoC);
        default:
            centerPanel.centerPane.newsPanel.centerNewsPane.contentPanel.setContent(infoC);
            break;
        }
        currContentInfo = infoC;
    }

    public String formatTipsContent(String content, List<String> list) {
        String result = null;
        StringBuilder sb = new StringBuilder();
        if (content.trim().equals("")) {
            return "";
        }
        String[] values = content.split("\n");
        for (int i = 0; i < values.length; i++) {
            String value = values[i];
            int lines = value.length() / ContentInfo.LINELENGTH + 1;
            for (int j = 0; j < lines; j++) {
                String line = value.substring(j * ContentInfo.LINELENGTH, Math.min((j + 1) * ContentInfo.LINELENGTH,
                                                                                   value.length()));
                sb.append(line);
                list.add(line);
                sb.append("\n");
            }
        }
        result = sb.toString();
        return result;
    }

    //
    public static void main(String[] args) {
        // NewsScreen newsScreen = new NewsScreen();
    }

    public boolean changeNewsAlert(List<AlertStruct> list) {
        return commandController.changeNewsAlert(list);
    }

    public List<AlertStruct> queryNewsAlert() {
        return commandController.queryNewsAlert();
    }

    public void setContentFont(Font font, int index) {
        centerPanel.searchPanel.centerNewsPane.contentPanel.setZoomFont(font, index);
        centerPanel.myNewsPane.contentPanel.setZoomFont(font, index);
        centerPanel.centerPane.newsPanel.centerNewsPane.contentPanel.setZoomFont(font, index);
        centerPanel.eventScreen.eventPane.contentPanel.setZoomFont(font, index);
    }

    public void setHeadLineFont(Font font, int index) {
        hlFont = font;
        this.fontIndex = index;
        //centerPanel.searchPanel.centerNewsPane.hlPanel.setZoomFont(font);
        centerPanel.searchPanel.centerNewsPane.hlPanel.setZoomFont(font, index);
        //centerPanel.myNewsPane.hlPanel.setZoomFont(font);
        centerPanel.myNewsPane.hlPanel.setZoomFont(font, index);
        //centerPanel.centerPane.newsPanel.centerNewsPane.hlPanel.setZoomFont(font);
        centerPanel.centerPane.newsPanel.centerNewsPane.hlPanel.setZoomFont(font, index);
        centerPanel.eventScreen.eventPane.hlPanel.setZoomFont(font, index);
    }

    static Font hlFont;
    static int fontIndex = 2;

    public Font getHLFont() {
        return hlFont;
    }

    public void setBottomData(NewsInfo info) {
        bottomPanel.setBottomData(info);
    }

    public void setTotalNum(int total) {
        bottomPanel.setTotalNum(total);
    }

    /** Add | remove the newsID to mynews */
    public void addMyNews(String newsID) {
        List<String> list = new ArrayList<String>();
        list.add(newsID);
        iqStorageController.changeMyNewsState(list, true);
        if (commandController.addMyNews(newsID)) {

            myNewsListSize++;
            if (topPanel.isMyNewsAble() == false)
                topPanel.setMyNewsEnable(true);
        }
    }

    public void removeMyNews(String newsID) {
        List<String> list = new ArrayList<String>();
        list.add(newsID);
        iqStorageController.changeMyNewsState(list, false);

        if (commandController.removeMyNews(newsID)) {
            myNewsListSize--;
            if (topPanel.isMyNewsAble() == true && myNewsListSize == 0) {
                topPanel.setMyNewsEnable(false);
            }
        }
    }

    public void alertEvent(NewsInfo update) {

    }

    /***/
    private int findInsertedNewsTableRowIndex(NewsInfo info) {
        return findInsertedNewsTableRowIndex(listForScreen, info);
    }

    public static int findInsertedNewsTableRowIndex(List<NewsInfo> list, NewsInfo info) {
        int len = list.size();
        NewsInfo cur = null;

        for (int i = 0; i < len; i++) {
            cur = (NewsInfo) list.get(i);
            if (info.getNewsTimeL() == cur.getNewsTimeL() && info.getId() > cur.getId()
                    || info.getNewsTimeL() > cur.getNewsTimeL()) {
                return i;
            }
        }
        return len;
    }

    public int findNewsTableRowIndex(NewsInfo info) {
        return findNewsTableRowIndex(listForScreen, info);
    }

    public static int findNewsTableRowIndex(List list, NewsInfo info) {
        if (list == null)
            return 0;
        int len = list.size();
        NewsInfo cur = null;

        for (int i = 0; i < len; i++) {
            cur = (NewsInfo) list.get(i);
            if (cur.getNewsID().equals(info.getNewsID())) {
                return i;
            }
        }
        return -1;
    }

    public int findNewsTableRowIndex(String newsID) {
        return findNewsTableRowIndex(listForScreen, newsID);
    }

    public static int findNewsTableRowIndex(List<NewsInfo> list, String newsID) {
        if (list == null)
            return 0;
        int len = list.size();
        NewsInfo cur = null;

        for (int i = 0; i < len; i++) {
            cur = (NewsInfo) list.get(i);
            if (cur.getNewsID().equals(newsID)) {
                return i;
            }
        }
        return -1;
    }

    // /***/
    // public static void main(String[] args) {
    // JFrame f = new JFrame();
    // String lookAndFeel = "javax.swing.plaf.metal.MetalLookAndFeel";
    // try {
    // UIManager.setLookAndFeel(lookAndFeel);
    // } catch (ClassNotFoundException e) {
    // // TODO Auto-generated catch block
    // e.printStackTrace();
    // } catch (InstantiationException e) {
    // // TODO Auto-generated catch block
    // e.printStackTrace();
    // } catch (IllegalAccessException e) {
    // // TODO Auto-generated catch block
    // e.printStackTrace();
    // } catch (UnsupportedLookAndFeelException e) {
    // // TODO Auto-generated catch block
    // e.printStackTrace();
    // }
    // SwingUtilities.updateComponentTreeUI(f);
    //
    // // newsScreen = new NewsScreen();
    // // newsScreen.init();
    // // f.add(newsScreen);
    // // f.setSize(new Dimension(830 + 8, 585 + 30));
    // // f.setVisible(true);
    // // f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    // }

    public void setIsChiNews(boolean chiNews) {
        this.isChiNews = chiNews;
        if (this.isChiNews) {
            newsLang = ResManager.TC;
        } else {
            newsLang = ResManager.ENG;
        }

        NewsStorage.setTarget(newsLang);
        indComboxModel.setLang(newsLang);
        // centerPanel.centerPane.newsPanel.filterPanel.industryJcb.updateUI();

        NewsFilterInfo m_vFilterInfo = (NewsFilterInfo) viewComboxModel.getElementAt(0);
        // m_vFilterInfo.setKeyword(NewsStorage.ALL);
        m_vFilterInfo.setKeyword(ResManager.getText("NewsScreen.All"));
        setFont();
    }

    public int getNewsLang() {
        return this.newsLang;
    }

    /***/
    private boolean count = true;

    public void mouseClicked(MouseEvent e) {
        JLabel jl = null;
        JPanel jp = null;
        if (e.getSource() instanceof JLabel)
            jl = (JLabel) e.getSource();
        else if (e.getSource() instanceof JPanel) {
            jp = (JPanel) e.getSource();
        }

        if (jp != null && jp.getName().trim().equals(NewsScreen.COMMAND_TOPIC_OPEN)) {

            if (count)
                openTopic(e);
            else
                closeTopic(e);
            count = !count;

        } else if (jl != null && jl.getName().equals(NewsScreen.COMMAND_TOPIC_CLOSE)) {
            // jpMain.setViewStyle(this.curStyle);
            // if (m_curTopic != null && !m_curTopic.equals("")) {
            // jcbTopic = jpMain.getJcbTopic();
            // jcbIndex = jpMain.getJcbIndex();
            // jtfStockCode = jpMain.getJtfStockCode();
            // jcbIndex.setSelectedItem(null);
            // jtfStockCode.setText("");
            // m_curIndustry = null;
            // m_curStockCode = null;
            //
            // }
            if (jpCategory != null) {
                jpCategory.inActive();
                count = true;
            }
            if (jpCategoryEN != null) {
                jpCategoryEN.inActive();
                count = true;
            }
        } else if (jl != null && jl.getName().equals(NewsScreen.COMMAND_TOPIC_CHANGED)) {
            String topic = jl.getText();
            if (topic == null || topic.equals(""))
                return;

            if (jpCategory != null) {
                jpCategory.inActive();
                count = true;
            }
            if (jpCategoryEN != null) {
                jpCategoryEN.inActive();
                count = true;
            }
            // resetNewsUI();
            NewsFilterInfo info = new NewsFilterInfo();
            info.setKeyword(topic);
            info.setTarget(NewsStorage.TARGET_TOPIC);
            info.setType(this.state_S);
            changeState(this.state_S);
            this.changeFunc(info, lang, FUNC_CHANGE_TYPE);
            needViewAction = false;
            // System.out.println("topic false");
            filterStack.add(info);
            viewComboxModel.setFilters(filterStack.getVector(), ResManager.TC);
            centerPanel.centerPane.newsPanel.filterPanel.jcbTopicText.setText(" " + topic);
        } else if (jl != null && jl.getName().equals(COMMAND_BOTTOM_TOPIC)) {
            String topic = jl.getText();
            if (topic == null || topic.equals(""))
                return;
            if (jpCategory != null) {
                jpCategory.inActive();
                count = true;
            }
            if (jpCategoryEN != null) {
                jpCategoryEN.inActive();
                count = true;
            }
            // resetNewsUI();
            NewsFilterInfo info = new NewsFilterInfo();
            info.setKeyword(topic);
            info.setTarget(NewsStorage.TARGET_TOPIC);
            info.setType(this.state_S);
            changeState(this.state_S);
            this.changeFunc(info, lang, FUNC_CHANGE_TYPE);
            centerPanel.centerPane.newsPanel.filterPanel.jcbTopicText.setText(topic);
            needViewAction = false;
            // System.out.println("bottom topic false");
            filterStack.add(info);
            viewComboxModel.setFilters(filterStack.getVector(), ResManager.TC);
        } else if (jl != null && jl.getName().equals(COMMAND_BOTTOM_STOCK)) {
            String stock = jl.getText();
            if (stock == null || stock.equals(""))
                return;
            if (jpCategory != null) {
                jpCategory.inActive();
                count = true;
            }
            if (jpCategoryEN != null) {
                jpCategoryEN.inActive();
                count = true;
            }
            // resetNewsUI();
            NewsFilterInfo info = new NewsFilterInfo();
            info.setKeyword(stock);
            info.setTarget(NewsStorage.TARGET_CODE);
            info.setType(this.state_S);
            changeState(this.state_S);
            this.changeFunc(info, lang, FUNC_CHANGE_RELCODE);
            centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.setText(stock);
            centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.selectAll();
            centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.requestFocusInWindow();
            // System.out.println("bottomstock false");
            needViewAction = false;
            filterStack.add(info);
            viewComboxModel.setFilters(filterStack.getVector(), ResManager.TC);
        } else if (jl != null && jl.getName().equals(COMMAND_BOTTOM_INDUSTRY)) {

            String industryCode = jl.getToolTipText();
            String industry = StaticDataController.getIndustryName(industryCode, lang);
            if (industry == null || industry.equals(""))
                return;
            if (jpCategory != null) {
                jpCategory.inActive();
                count = true;
            }
            if (jpCategoryEN != null) {
                jpCategoryEN.inActive();
                count = true;
            }
            // resetNewsUI();
            NewsFilterInfo info = new NewsFilterInfo();
            info.setKeyword(industry);
            info.setTarget(NewsStorage.TARGET_INDUSTRY);
            info.setType(this.state_S);
            changeState(this.state_S);
            this.changeFunc(info, lang, FUNC_CHANGE_TYPE);
            int index = getIndustryCode(industryCode);

            if (index != -1) {
                centerPanel.centerPane.newsPanel.filterPanel.industryJcb.setSelectedIndex(index);
                needIndustryAction = false;
                // System.err.println(" false  COMMAND_BOTTOM_INDUSTRY");

            }
        } else if (jl != null && jl.getName().equals(COMMAND_ALERT_CLOSE)) {
            alertSetupPanel.inActive();
            if (jpCategory != null) {
                jpCategory.inActive();
                count = true;
            }
            if (jpCategoryEN != null) {
                jpCategoryEN.inActive();
                count = true;
            }
        } else if (jl != null && jl.getName().equals(COMMAND_START_CALENDER)) {
            // if (firstStartCal) {
            //
            // centerPanel.searchPanel.searchBarPanel.startCalender = new Calender(new Date());
            // JLayeredPane layeredPane = newsFrame.getLayeredPane();
            // if (layeredPane != null) {
            // // startCalender.setLocation(240 - startCalender.getWidth(), 95);
            // centerPanel.searchPanel.searchBarPanel.startCalender.setBounds(240 - 200, 95, 200, 200);
            // layeredPane.add(centerPanel.searchPanel.searchBarPanel.startCalender, JLayeredPane.DRAG_LAYER, 0);
            // // endCalender.setLocation(390 - endCalender.getWidth(), 95);
            // // endCalender.setBounds(390 - 200, 95, 200, 200);
            // // layeredPane.add(endCalender, JLayeredPane.DRAG_LAYER, 0);
            // firstStartCal = false;
            // }
            // }
        	
//            int x = (int) (226 + frame.getLocation().getX()
//                    - centerPanel.searchPanel.searchBarPanel.startCalender.getWidth() + 5);
//            int y = (int) (141 + 35 + frame.getLocation().getY() + 10);
        	
            int x = (int) SearchBarPanel.startJl.getLocationOnScreen().getX();
        	int y = (int) SearchBarPanel.startJl.getLocationOnScreen().getY() + SearchBarPanel.startJl.getHeight()+(int)(5*autoResizeRatio);
            
            
            centerPanel.searchPanel.searchBarPanel.startCalender.setLocation(x, y);

            String date = ((JTextField) (centerPanel.searchPanel.searchBarPanel.startJcb.getEditor()
                    .getEditorComponent())).getText();
            centerPanel.searchPanel.searchBarPanel.startCalender.active(date);
            centerPanel.searchPanel.searchBarPanel.endCalender.inactive();
            return;
        } else if (jl != null && jl.getName().equals(COMMAND_END_CALENDER)) {
//            int x = (int) (376 + frame.getLocation().getX()
//                    - centerPanel.searchPanel.searchBarPanel.endCalender.getWidth() + 5);
//            int y = (int) (141 + 35 + frame.getLocation().getY() + 10);
        	 int x = (int) SearchBarPanel.endJl.getLocationOnScreen().getX();
         	 int y = (int) SearchBarPanel.endJl.getLocationOnScreen().getY() + SearchBarPanel.endJl.getHeight()+(int)(5*autoResizeRatio);
         	 
            centerPanel.searchPanel.searchBarPanel.endCalender.setLocation(x, y);
            String date = ((JTextField) (centerPanel.searchPanel.searchBarPanel.endJcb.getEditor().getEditorComponent()))
                    .getText();
            centerPanel.searchPanel.searchBarPanel.endCalender.active(date);
            centerPanel.searchPanel.searchBarPanel.startCalender.inactive();
            return;
        }

        /** use the label name to get filter news */
        else if (jl != null && !jl.getName().trim().equals("")) {
            long l1 = System.currentTimeMillis();
            String name = jl.getName();
            if (name.equals(MENU_MY_NEWS) && topPanel.isMyNewsAble() == false) {
                // JOptionPane.showMessageDialog(null, ResManager.getText("NewsScreen.MyFolderEnable"), ResManager
                // .getText("NewsScreen.Alert"), JOptionPane.INFORMATION_MESSAGE);
                Util.showMessageDialog(this, ResManager.getText("NewsScreen.MyFolderEnable"));
                return;
            }

            if (name.equals("NewsScreen.ETNetNews") || name.equals("NewsScreen.HKEx")) {
                name = ResManager.getText(name, newsLang);
            }
            if (name.equals(MENU_MY_NEWS) || name.equals(MENU_NEWS_SEARCH)) {
                long l2 = System.currentTimeMillis();
                // System.out.println("ResetUI " + ", time : " + (l2 - l1));
                // if (name.equals("NewsScreen.ETNetNews") || name.equals("NewsScreen.HKEx")) {
                // name = ResManager.getText(name, newsLang);
                // }
                changeState(name);
                // resetNewsUI();
                long l3 = System.currentTimeMillis();
                // System.out.println("Change state " + ", time : " + (l3 - l2));
                NewsFilterInfo info = new NewsFilterInfo();
                info.setKeyword(this.state_S);
                info.setTarget(NewsStorage.TARGET_TYPE);
                info.setType(this.state_S);
                this.changeFunc(info, lang, FUNC_CHANGE_TYPE);
                long l4 = System.currentTimeMillis();
                // System.out.println("changeFunc " + ", time : " + (l4 - l3));
                if (jpCategory != null) {
                    jpCategory.inActive();
                    count = true;
                }
                if (jpCategoryEN != null) {
                    jpCategoryEN.inActive();
                    count = true;
                }
                long l5 = System.currentTimeMillis();
                // System.out.println("jpCategory inactive" + ", time : " + (l5 - l4));
            } else {

                changeState(name);
                tree.setSelectionRow(0);
            }
        }
        setHeadLineFocus();
    }

    public void setHeadLineFocus() {
        switch (state_I) {
        case STATE_NEWS_SEARCH:
            centerPanel.searchPanel.centerNewsPane.hlPanel.requestFocusInWindow();
            break;
        case STATE_EVENT_NEWS:
            centerPanel.eventScreen.eventPane.hlPanel.requestFocusInWindow();
            break;
        case STATE_MY_NEWS:
            centerPanel.myNewsPane.hlPanel.requestFocusInWindow();
            break;
        default:
            // centerPanel.centerPane.newsPanel.centerNewsPane.hlPanel.requestFocusInWindow();
            centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.requestFocusInWindow();
            centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.addKeyListener(filterPanelKeyListener);
            break;
        }
    }

    public KeyListener filterPanelKeyListener = new KeyListener() {
        long lastPressProcessed = 0;

        public void keyPressed(KeyEvent arg0) {
            if (arg0.getWhen() - lastPressProcessed > 100) {
                try {
                    filterPanelKeyAction(arg0);
                    lastPressProcessed = arg0.getWhen();
                } catch (Exception e) {

                }

            }
        }

        public void keyReleased(KeyEvent arg0) {
        }

        public void keyTyped(KeyEvent arg0) {
        }
    };

    private void filterPanelKeyAction(KeyEvent arg0) {
        ListSelectionModel selectionModel = centerPanel.centerPane.newsPanel.centerNewsPane.hlPanel.getSelectionModel();
        HLTableModel hlModel = (HLTableModel) centerPanel.centerPane.newsPanel.centerNewsPane.hlPanel.getModel();
        int k = this.state_I;
        int currentRow = selectionModel.getLeadSelectionIndex();
        int maxRowCount = hlModel.getRowCount();
        switch (arg0.getKeyCode()) {
        case KeyEvent.VK_ADD:
        case KeyEvent.VK_DOWN:
            if (currentRow == (maxRowCount - 1)) {
                currentRow = -1;
            }
            centerPanel.centerPane.newsPanel.centerNewsPane.hlPanel.setRowSelectionInterval(++currentRow);
            break;
        case KeyEvent.VK_SUBTRACT:
        case KeyEvent.VK_UP:
            if (currentRow == 0) {
                currentRow = maxRowCount;
            }
            centerPanel.centerPane.newsPanel.centerNewsPane.hlPanel.setRowSelectionInterval(--currentRow);
            break;
        case KeyEvent.VK_DECIMAL:
            centerPanel.centerPane.newsPanel.filterPanel.viewJcb.setSelectedIndex(0);
            break;
        case KeyEvent.VK_ENTER:
            switch (this.state_I) {
            case STATE_NEWS_SEARCH:
                System.out.println("STATE_NEWS_SEARCH");
                break;
            case STATE_EVENT_NEWS:
                System.out.println("STATE_EVENT_NEWS");
                break;
            case STATE_MY_NEWS:
                System.out.println("STATE_MY_NEWS");
                break;
            default:
                String currentNewsID = tableModel.getMCurrentInfo().getNewsID();
                int row = centerPanel.centerPane.newsPanel.centerNewsPane.hlPanel.getSelectedRow();
                String newsID = hlModel.getSelectedInfo(row).getNewsID();
                if (newsID.equals(currentNewsID)) {
                    scrollContent(SwingConstants.VERTICAL, 1);
                } else {
                    setSelectedNews(newsID);
                    clearContent();
                }
                break;
            }
            break;
        default:
            break;
        }
    }

    private int getIndustryCode(String industryCode) {
        for (int i = 1; i < indComboxModel.getM_vIndustry().size(); i++) {
            if (indComboxModel.getM_vIndustry().get(i).getCode().equals(industryCode)) {
                return i;
            }
        }
        return -1;
    }

    private int getIndustryName(String industryName) {
        for (int i = 1; i < indComboxModel.getM_vIndustry().size(); i++) {
            if (indComboxModel.getM_vIndustry().get(i).getName(newsLang).equals(industryName)) {
                return i;
            }
        }
        return -1;
    }

    private boolean firstStartCal = true;
    private boolean firstEndCal = true;

    public void changeState(String state_S) {
        resetNewsUI();
        this.state_S = state_S;
        this.state_I = STATE_MAP.get(state_S);
        if (TAB_MAP.get(state_S) != null)
            this.tabIndex = TAB_MAP.get(state_S);

        switch (this.state_I) {
        case STATE_ETNEWS_CHI:
            lang = ResManager.TC;
            screenType = StaticConst.SCREEN_TYPE_ET_NET_NEWS;
            break;
        case STATE_ETNEWS_ENG:
            lang = ResManager.ENG;
            screenType = StaticConst.SCREEN_TYPE_ET_NET_NEWS;
            break;
        case STATE_TIPS:
            lang = ResManager.TC;
            screenType = StaticConst.SCREEN_TYPE_COMM_TIPS;
            break;
        case STATE_COMMENTARY:
            lang = ResManager.TC;
            screenType = StaticConst.SCREEN_TYPE_COMM_TIPS;
            break;
        case STATE_RUMOUR:
            lang = ResManager.TC;
            screenType = StaticConst.SCREEN_TYPE_RUMOURS;
            break;
        case STATE_HKEX_CHI:
            lang = ResManager.TC;
            screenType = StaticConst.SCREEN_TYPE_HKEX_NEWS;
            break;
        case STATE_HKEX_ENG:
            lang = ResManager.ENG;
            screenType = StaticConst.SCREEN_TYPE_HKEX_NEWS;
            break;
        case STATE_NEWS_SEARCH:
            lang = ResManager.TC;
            screenType = StaticConst.SCREEN_TYPE_DEFAULT;
            break;
        case STATE_MY_NEWS:
            lang = ResManager.TC;
            screenType = StaticConst.SCREEN_TYPE_DEFAULT;
            break;
        case STATE_EVENT_NEWS:
            lang = ResManager.TC;
            screenType = StaticConst.SCREEN_TYPE_DEFAULT;
            break;

        default:
            break;
        }

        // switch (this.state_I) {
        // case STATE_ETNEWS_ENG:
        // case STATE_HKEX_ENG:
        // lang = ResManager.ENG;
        // break;
        //
        // default:
        // lang = ResManager.TC;
        // break;
        // }
        topPanel.changeState(this.state_I);
        centerPanel.changeState(this.state_I);
        bottomPanel.changeState(this.state_I);
        repaint();
    }

    public void displayMyNews() {
        NewsFilterInfo info = new NewsFilterInfo();
        info.setKeyword(NewsStorage.MY_NEWS);
        info.setTarget(NewsStorage.TARGET_TYPE);
        info.setType(this.state_S);
        this.changeFunc(info, lang, FUNC_CHANGE_TYPE);
    }

    public void displayEventNews(List<AlertStruct> list) {
        alertList.clear();
        if (list != null && list.size() != 0) {
            for (int i = 0; i < list.size(); i++) {
                AlertStruct alertInfo = list.get(i);
                String target = alertInfo.getTarget();
                List<String> criters = alertInfo.getCriterias();

                if (target.equals(AlertStruct.TARGET_COMM)) {
                    NewsFilterInfo newsFilterInfo = new NewsFilterInfo();
                    String keyword = criters.get(0);
                    newsFilterInfo.setTarget(NewsStorage.TARGET_TOPIC);
                    newsFilterInfo.setKeyword(keyword);
                    alertList.add(newsFilterInfo);
                } else if (target.equals(AlertStruct.TARGET_CODE)) {
                    String code = alertInfo.getCode();
                    for (int j = 0; j < criters.size(); j++) {
                        NewsFilterInfo newsFilterInfo = new NewsFilterInfo();
                        String keyword = criters.get(j);
                        newsFilterInfo.setTarget(NewsStorage.TARGET_MUTI);
                        newsFilterInfo.setKeyword(keyword);
                        CodeStruct codeStruct = new CodeStruct();
                        codeStruct.setCode(code);
                        newsFilterInfo.setCodeStruct(codeStruct);
                        newsFilterInfo.setKeyword(codeStruct.toAllCode());
                        alertList.add(newsFilterInfo);
                    }
                }
            }
        }
    }

    public void setState_S(String state_S) {
        this.state_S = state_S;
    }

    public String getState_S() {
        return state_S;
    }

    public int getState() {
        return this.state_I;
    }

    public void setState(int state) {
        this.state_I = state;
    }

    private boolean firstOpen = true;
    private boolean firstOpenEN = true;
    /** If true, it will do the filter, else it will just change the item in view Jcombobox */
    private boolean needViewAction = true;
    // /** If true, it will not reset the view Jcombobox in the resetFilter method*/
    // boolean changedByView = false;
    /** If true, it will do the filer, else it will just change the item in industry Jcombobox */
    private boolean needIndustryAction = true;

    private void openTopic(MouseEvent e) {
        Map<String, Set<String>> categoryMap = iqStorageController.getCategoryMap(NewsStorage.ETNET_NEWS);
        if (newsLang == ResManager.TC) {
            if (firstOpen) {
                jpCategory = new CategoryJPanel(this);
                // if(jpCategory != null)
                // jpCategory.changeEncoding(enc);
                // if(jpCategory != null)
                // jpCategory.changeEncoding(enc);
                JLayeredPane layeredPane = this.frame.getLayeredPane();
                if (layeredPane != null) {
                    Object obj = e.getSource();
                    if ((obj != null)) {
                        JPanel comboBox = null;
                        comboBox = (JPanel) obj;
                        
                        if(autoResizeRatio==1){
                        	int x = comboBox.getX();
                            int w = comboBox.getWidth();
                            x = x + w;
                            jpCategory.setBounds(x - 510 + centerPanel.centerPane.subMenuPanel.getWidth() + 10, 60 + 35,
                                               (int)(510*autoResizeRatio), (int)(280*autoResizeRatio));
                       
                        }else{
//                        	 int x= comboBox.getX();
//                           int y= (int)CenterFilterPanel.topicJl.getLocationOnScreen().getY();
                             jpCategory.setBounds(540 , 165, (int)(510*autoResizeRatio), (int)(280*autoResizeRatio));
                        }
//                        
//                       
//                      int x = (int) SearchBarPanel.startJl.getLocationOnScreen().getX();
//                    	int y = (int) SearchBarPanel.startJl.getLocationOnScreen().getY() + SearchBarPanel.startJl.getHeight()+(int)(5*autoResizeRatio);
//                     
                       
                    }
                    layeredPane.add(jpCategory, JLayeredPane.DRAG_LAYER, 0);
                }
                firstOpen = false;
            }
            jpCategory.active();
        } else {
            if (firstOpenEN) {
                jpCategoryEN = new CategoryEnJPanel(this);
                // if(jpCategory != null)
                // jpCategory.changeEncoding(enc);
                // if(jpCategory != null)
                // jpCategory.changeEncoding(enc);
                JLayeredPane layeredPane = this.frame.getLayeredPane();
                if (layeredPane != null) {
                    Object obj = e.getSource();
                    if ((obj != null)) {
                        JPanel comboBox = null;
                        comboBox = (JPanel) obj;
                        int x = comboBox.getX();
                        int w = comboBox.getWidth();
                        x = x + w;
                        jpCategoryEN.setBounds(x - 510 + centerPanel.centerPane.subMenuPanel.getWidth() + 10, 60 + 35,
                        		 (int)(510*autoResizeRatio), (int)(280*autoResizeRatio));
                    }
                    layeredPane.add(jpCategoryEN, JLayeredPane.DRAG_LAYER, 0);
                }
                firstOpenEN = false;
            }
            jpCategoryEN.active();
        }
    }

    private void closeTopic(MouseEvent e) {
        if (jpCategory != null) {
            jpCategory.inActive();
        }
        if (jpCategoryEN != null) {
            jpCategoryEN.inActive();
        }
    }

    public void mouseEntered(MouseEvent e) {

    }

    public void mouseExited(MouseEvent e) {

    }

    public void mousePressed(MouseEvent e) {

    }

    public void mouseReleased(MouseEvent e) {

    }

    /** JTree */
    private DefaultMutableTreeNode selectedNode;
    private JTree tree;
    private boolean isEditorChoice = false;

    public boolean isEditorChoice() {
        return isEditorChoice;
    }

    public void valueChanged(TreeSelectionEvent e) {
        if (jpCategory != null) {
            jpCategory.inActive();
            count = true;
        }
        if (jpCategoryEN != null) {
            jpCategoryEN.inActive();
            count = true;
        }
        JTree t = (JTree) e.getSource();
        DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) t.getLastSelectedPathComponent();
        this.selectedNode = selectedNode;

        this.tree = t;
        if (selectedNode != null) {
            // selectedNode.ge
            String s = selectedNode.toString();
            NewsFilterInfo info = new NewsFilterInfo();
            if (this.state_S.equals(NewsStorage.ETNET_NEWS) && s.equals(NewsStorage.ALL_ETN)) {
                info.setKeyword(NewsStorage.ETNET_NEWS);
                info.setTarget(NewsStorage.TARGET_TYPE);
                info.setType(this.state_S);
            } else if (this.state_S.equals(NewsStorage.EN_ETNET_NEWS) && s.equals(NewsStorage.ALL_ETE)) {
                info.setKeyword(NewsStorage.EN_ETNET_NEWS);
                info.setTarget(NewsStorage.TARGET_TYPE);
                info.setType(this.state_S);
            } else if (this.state_S.equals(NewsStorage.HKEX_NEWS) && s.equals(NewsStorage.ALL_HK_CHI)) {
                info.setKeyword(NewsStorage.HKEX_NEWS);
                info.setTarget(NewsStorage.TARGET_TYPE);
                info.setType(this.state_S);
            } else if (this.state_S.equals(NewsStorage.EN_HKEX_NEWS) && s.equals(NewsStorage.ALL_HK_ENG)) {
                info.setKeyword(NewsStorage.EN_HKEX_NEWS);
                info.setTarget(NewsStorage.TARGET_TYPE);
                info.setType(this.state_S);
            } else if (s.equals(NewsStorage.EDITOR_CHOICE)) {
                // clearHeadlinesTable();
                resetNewsUI();
                isEditorChoice = true;
                // listForScreen.clear();
                tableModel.setList(listForScreen);
                commandController.sendGetEditorChoice(this);
                setSelectedNews(null);
                tree.requestFocusInWindow();
                return;
            } else if (s.equals(NewsStorage.ALL_RUMOUR)) {
                info.setKeyword(NewsStorage.RUMOUR);
                info.setTarget(NewsStorage.TARGET_TYPE);
                info.setType(this.state_S);
            } else if (s.equals(NewsStorage.ALL_TIPS)) {
                info.setKeyword(NewsStorage.TIPS);
                info.setTarget(NewsStorage.TARGET_TYPE);
                info.setType(this.state_S);
            } else if (s.equals(NewsStorage.ALL_EXPERT)) {
                info.setKeyword(NewsStorage.COMMENTARY);
                info.setTarget(NewsStorage.TARGET_TYPE);
                info.setType(this.state_S);
            } else {
                info.setKeyword(s);
                info.setTarget(NewsStorage.TARGET_TOPIC);
                info.setType(this.state_S);
            }
            resetNewsUI();
            // needViewAction = false;
            // System.out.println("tree false");
            this.changeFunc(info, lang, FUNC_CHANGE_TYPE);
            viewComboxModel.setSelectedIndex(0);
        }
        tree.requestFocusInWindow();
    }

    /** ActionListener */
    public void actionPerformed(ActionEvent e) {
        if (jpCategory != null) {
            jpCategory.inActive();
            count = true;
        }
        if (jpCategoryEN != null) {
            jpCategoryEN.inActive();
            count = true;
        }
        final String actionCommand = e.getActionCommand();
        if (actionCommand.equals(COMMAND_INDUSTRY_CHANGED)) {
            JComboBox jcb = (JComboBox) e.getSource();
            IndustryCode industryCode = (IndustryCode) (jcb.getSelectedItem());
            if (industryCode == null) {
                return;
            }
            String industry = industryCode.getName(lang);
            if (industry != null && industryCode.getCode() != null) {
                NewsFilterInfo info = null;
                if (needIndustryAction) {
                    resetNewsUI();
                    changeState(this.state_S);
                    jcb.setSelectedItem(industryCode);
                    info = new NewsFilterInfo();
                    info.setKeyword(industry);
                    info.setTarget(NewsStorage.TARGET_INDUSTRY);
                    info.setType(this.state_S);
                    this.changeFunc(info, lang, FUNC_CHANGE_TYPE);

                }
                if (info != null) {
                    needViewAction = false;
                    // System.out.println("industry false");

                    filterStack.add(info);
                    viewComboxModel.setFilters(filterStack.getVector(), ResManager.TC);
                }
                needIndustryAction = true;
                // System.err.println("true  COMMAND_INDUSTRY_CHANGED ");

            }
        } else if (actionCommand.equals(COMMAND_VIEW)) {
            JComboBox jcb = (JComboBox) e.getSource();
            NewsFilterInfo filterInfo = (NewsFilterInfo) (jcb.getSelectedItem());
            if (filterInfo != null) {
                String keyword = filterInfo.getKeyword();
                String target = filterInfo.getTarget();
                String type = filterInfo.getType();
                if (type != null) {
                    if (needViewAction) {
                        resetNewsUI();
                        // if (keyword.equals(NewsStorage.ALL)) {
                        if (keyword.equals(ResManager.getText("NewsScreen.All"))) {
                            changeState(state_S);
                        } else {
                            changeState(type);
                        }
                        int func = 0;
                        if (target == null) {
                            // if (keyword.equals(NewsStorage.ALL)) {
                            if (keyword.equals(ResManager.getText("NewsScreen.All"))) {
                                filterInfo = new NewsFilterInfo();
                                filterInfo.setKeyword(state_S);
                                filterInfo.setTarget(NewsStorage.TARGET_TYPE);
                                filterInfo.setType(state_S);
                                func = FUNC_CHANGE_TYPE;
                            }

                        } else if (target.equals(NewsStorage.TARGET_CODE)) {
                            func = FUNC_CHANGE_RELCODE;
                            centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.setText(keyword);
                            centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.selectAll();
                            centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.requestFocusInWindow();
                        } else if (target.equals(NewsStorage.TARGET_KEYWORD)) {
                            func = FUNC_CHANGE_KEYWORD;

                        } else if (target.equals(NewsStorage.TARGET_TOPIC)) {
                            func = FUNC_CHANGE_TYPE;
                            centerPanel.centerPane.newsPanel.filterPanel.jcbTopicText.setText(keyword);
                        } else if (target.equals(NewsStorage.TARGET_INDUSTRY)) {
                            func = FUNC_CHANGE_TYPE;

                            int index = getIndustryName(keyword);

                            if (index != -1) {
                                needIndustryAction = false;
                                System.err.println("false  COMMAND_VIEW");
                                centerPanel.centerPane.newsPanel.filterPanel.industryJcb.setSelectedIndex(index);
                            }

                        }
                        changeFunc(filterInfo, lang, func);
                        jcb.setSelectedItem(filterInfo);

                    } else {// selected by other filter
                        // ((ViewComboxModel) (jcb.getModel())).setSelectedIndex(2);
                        // if (keyword.equals(NewsStorage.ALL)) {
                        if (keyword.equals(ResManager.getText("NewsScreen.All"))) {
                            ((ViewComboxModel) (jcb.getModel())).setSelectedIndex(0);
                        } else {
                            ((ViewComboxModel) (jcb.getModel())).setSelectedIndex(2);
                        }
                        needViewAction = true;
                        // System.out.println("view true");
                    }

                }
            }
            // String keyword = filterInfo.getKeyword();
            // System.out.println("keyword : " + keyword);
        } else if (actionCommand.equals(COMMAND_KEYWORD)) {
            JTextField jtf = (JTextField) e.getSource();
            String keyword = jtf.getText();
            if (keyword.trim().equals("")) {
                return;
            }
            Pattern p = Pattern.compile("[0-9]+");
            boolean isCode = false;
            if (this.state_I == STATE_ETNEWS_CHI || state_I == STATE_ETNEWS_ENG) {
                if (p.matcher(keyword).matches() && !keyword.startsWith("0")) {
                    isCode = true;
                }
            }
            NewsFilterInfo info = null;
            // resetNewsUI();
            // needViewAction = false;
            changeState(this.state_S);
            if (isCode) {
                info = new NewsFilterInfo();
                info.setKeyword(keyword);
                info.setTarget(NewsStorage.TARGET_CODE);
                info.setType(this.state_S);
                this.changeFunc(info, lang, FUNC_CHANGE_RELCODE);

            } else {
                if (p.matcher(keyword).matches()) {

                    switch (state_I) {
                    case STATE_COMMENTARY:
                    case STATE_RUMOUR:
                        keyword = ToSBC(keyword);
                        break;
                    case STATE_TIPS:
                    default:
                        break;
                    }
                }
                info = new NewsFilterInfo();
                info.setKeyword(keyword);
                info.setTarget(NewsStorage.TARGET_KEYWORD);
                info.setType(this.state_S);
                this.changeFunc(info, lang, FUNC_CHANGE_KEYWORD);
            }
            // System.out.println("keyword false");
            needViewAction = false;
            filterStack.add(info);
            viewComboxModel.setFilters(filterStack.getVector(), ResManager.TC);
            centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.setText("");
            // centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.selectAll();
            centerPanel.centerPane.newsPanel.filterPanel.keywordJtf.requestFocusInWindow();
        } else if (actionCommand.equals(COMMAND_SEARCH)) {

            String keyword = centerPanel.searchPanel.searchBarPanel.keyWordJf.getText();
            Pattern p = Pattern.compile("[0-9]+");
            boolean isCode = p.matcher(keyword).matches();
            if (isCode) {
                // keyword = ToSBC(keyword);
                // searchInfoStruct.setRelatedCode(keyword);
                // searchInfoStruct.setKeyWord("");
                if (searchChi) {
                    searchInfoStruct.setKeyWord(keyword);
                    searchInfoStruct.setRelatedCode("");
                } else {
                    enSearchInfoStruct.setKeyWord(keyword);
                    enSearchInfoStruct.setRelatedCode("");
                }
            } else {
                if (searchChi) {
                    searchInfoStruct.setKeyWord(keyword);
                    searchInfoStruct.setRelatedCode("");
                } else {
                    enSearchInfoStruct.setKeyWord(keyword);
                    enSearchInfoStruct.setRelatedCode("");
                }
            }

            // Pattern pattern = Pattern.compile("[2]\\d{3}[0|1][1-9][0-3]\\d");
            String startTime = (String) (((JTextField) centerPanel.searchPanel.searchBarPanel.startJcb.getEditor()
                    .getEditorComponent()).getText());
            String endTime = (String) (((JTextField) centerPanel.searchPanel.searchBarPanel.endJcb.getEditor()
                    .getEditorComponent()).getText());
            String startTimeForm = "";
            String endTimeForm = "";

            if (!NumberFormatter.checkSearchDate(startTime, endTime, frame)) {
                return;
            } else {
                if (!startTime.trim().equals("")) {
                    if (!startTimeList.contains(startTime)) {
                        centerPanel.searchPanel.searchBarPanel.startJcb.addItem(startTime);
                        startTimeList.add(startTime);
                    }
                    startTimeForm = NumberFormatter.formatToYYYYMMDD(startTime.trim());
                }
                if (searchChi) {
                    searchInfoStruct.setStartTime(startTimeForm.trim());
                } else {
                    enSearchInfoStruct.setStartTime(startTimeForm.trim());
                }

                if (!endTime.trim().equals("")) {
                    if (!endTimeList.contains(endTime)) {
                        centerPanel.searchPanel.searchBarPanel.endJcb.addItem(endTime);
                        endTimeList.add(endTime);
                    }
                    endTimeForm = NumberFormatter.formatToYYYYMMDD(endTime.trim());
                }
                if (searchChi) {
                    searchInfoStruct.setEndTime(endTimeForm.trim());
                } else {
                    enSearchInfoStruct.setEndTime(endTimeForm.trim());
                }

            }

            // if starttime or endtime doesnt match the date formatter
            // if ((!pattern.matcher(startTime).matches())
            // || (!pattern.matcher(endTime).matches())) {
            // // JOptionPane.showMessageDialog(null, ResManager.getText("NewsScreen.TimeFormatter"), ResManager
            // // .getText("NewsScreen.Alert"), JOptionPane.INFORMATION_MESSAGE);
            // Util.showMessageDialog(this, ResManager.getText("NewsScreen.TimeFormatter"));
            // return;
            // }
            // if (startTime.trim().equals("") || pattern.matcher(startTime).matches()) {
            //
            // if (!startTime.trim().equals("")) {
            // if (!startTimeList.contains(startTime)) {
            // centerPanel.searchPanel.searchBarPanel.startJcb.addItem(startTime);
            // startTimeList.add(startTime);
            // }
            // startTimeForm = NumberFormatter.formatToYYYYMMDD(startTime.trim());
            // }
            // searchInfoStruct.setStartTime(startTimeForm.trim());
            // }
            // if (endTime.trim().equals("") || pattern.matcher(endTime).matches()) {
            //
            // if (!endTime.trim().equals("")) {
            // if (!endTimeList.contains(endTime)) {
            // centerPanel.searchPanel.searchBarPanel.endJcb.addItem(endTime);
            // endTimeList.add(endTime);
            // }
            // endTimeForm = NumberFormatter.formatToYYYYMMDD(endTime.trim());
            // }
            // searchInfoStruct.setEndTime(endTimeForm.trim());
            // }

            clearHeadlinesTable();
            // listForScreen.clear();
            tableModel.setList(listForScreen);
            boolean needToSend = true;
            SearchInfoStruct searchInfoStructC = null;
            if (searchChi) {
                searchInfoStructC = searchInfoStruct.clone();
            } else {
                searchInfoStructC = enSearchInfoStruct.clone();
            }
            List<SearchCatInfo> cloneList = searchInfoStructC.getCategoryList();
            Set<String> cloneSet = searchInfoStructC.getCategorySet();
            if (!this.searchChi && (cloneSet.contains(NewsStorage.ETF_SEARCH) || cloneSet.contains(NewsStorage.RUMOUR))) {
                SearchCatInfo etfStruct = categoryMap.get(NewsStorage.ETF_SEARCH);
                SearchCatInfo rumStruct = categoryMap.get(NewsStorage.RUMOUR);
                if (cloneList.contains(etfStruct)) {
                    cloneList.remove(etfStruct);
                    cloneSet.remove(NewsStorage.ETF_SEARCH);
                }
                if (cloneList.contains(rumStruct)) {
                    cloneList.remove(rumStruct);
                    cloneSet.remove(NewsStorage.RUMOUR);
                }
                if (cloneList.size() == 0) {
                    needToSend = false;
                }

            }
            int total = commandController.getSearchNews(searchInfoStructC, searchChi, needToSend, this);
            if (total == 0)
                clearContent();
            setTotalNum(total);
            // setSelectedNews(null);
            centerPanel.searchPanel.searchBarPanel.keyWordJf.selectAll();
            ((JTextField) centerPanel.searchPanel.searchBarPanel.startJcb.getEditor().getEditorComponent())
                    .setText(startTime);
            ((JTextField) centerPanel.searchPanel.searchBarPanel.endJcb.getEditor().getEditorComponent())
                    .setText(endTime);
            centerPanel.searchPanel.centerNewsPane.hlJsp.getVerticalScrollBar().setValue(0);
            setSelectedNews(null);
            // centerPanel.searchPanel.searchBarPanel.keyWordJf.requestFocusInWindow();
        } else if (actionCommand.equals(COMMAND_RESET)) {
            centerPanel.searchPanel.searchBarPanel.removeAllSelect();
            centerPanel.searchPanel.searchBarPanel.keyWordJf.setText("");
            centerPanel.searchPanel.searchBarPanel.startJcb
                    .setSelectedItem(centerPanel.searchPanel.searchBarPanel.startCalender.getDefaultDate());
            centerPanel.searchPanel.searchBarPanel.endJcb
                    .setSelectedItem(centerPanel.searchPanel.searchBarPanel.endCalender.getDefaultDate());
        } else if (actionCommand.equals(MENU_ALERT_SETUP)) {
            openAlert(e);
        } else if (actionCommand.equals(COMMAND_PRINT)) {
            printNews();
        }
        setHeadLineFocus();
    }

    int nHdrHeight = 0;
    final int nFtrHeight = 15;
    Image imageLogo = null;
    int nImageWidth = 100;

    private void initLogoImage() {
        ImageIcon imageIcon = ResManager.getIcon(StaticConst.ICON_NEWS_LOGO);
        imageLogo = imageIcon.getImage();

        nImageWidth = imageIcon.getIconWidth();
        // int nImageHeight = imageIcon.getIconHeight();

        nHdrHeight = imageIcon.getIconHeight();
    }

    private void printNews() {
        // To print new contents only
        String strHeadline = "";
        String strContent = "";
        String time = "";
        Font font = new Font("Arial", Font.PLAIN, 16);
        ;
        if (currContentInfo != null) {
            strHeadline = currContentInfo.getHeadLine();
            strContent = currContentInfo.getContent();
            time = NumberFormatter.formatFromYYYYMMDDHHMM(currContentInfo.getTime());
            font = currContentInfo.getFont();
        }
        final String[] lstText = getNewsContextList(time + " " + strHeadline, strContent);
        // final Font fontText = jtaContent.getFont();

        if (lstText == null || lstText.length <= 0) {
            return;
        }
        // System.out.println("Line Count of Text is " + lstText.length);

        final PrinterJob printerJob = PrinterJob.getPrinterJob();

        PageFormat pf = printerJob.defaultPage();
        // Change margin of imagable area
        // *
        Paper paper = pf.getPaper();

        int nExtWidth = (int) paper.getImageableX() * 2 / 5;
        int nExtHeight = (int) paper.getImageableY() * 1 / 3;
        paper.setImageableArea(paper.getImageableX() - nExtWidth, paper.getImageableY() - nExtHeight - nHdrHeight,
                               paper.getImageableWidth() + nExtWidth * 2, paper.getImageableHeight() + nExtHeight * 2
                                       + nHdrHeight + nFtrHeight);
        pf.setPaper(paper);
        // */

        // change page setting with dialog for user.
        // pf = printerJob.pageDialog(pf);

        printerJob.setPrintable(new PaginationPrint(lstText, font), pf);
        if (printerJob.printDialog()) {
            try {
                printerJob.print();
            } catch (PrinterException ex) {
                ex.printStackTrace(System.err);
            }
            System.out.println("News Contents be printted.");
        }

        repaint();
    }

    final String strSolidLine = "<--->";

    private String[] getNewsContextList(String strHeadline, String strText) {
        // if(strText.equals(""))
        // return null;

        Vector vecText = new Vector();

        String strTime = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
        strTime = "Print Time: " + strTime;
        vecText.add(strTime);
        vecText.add(strSolidLine);

        vecText.add(strHeadline);
        vecText.add(strSolidLine);

        int nOff0 = 0;
        int nOff1 = 0;
        for (;;) {
            nOff1 = strText.indexOf('\n', nOff0);
            if (nOff1 > nOff0) {
                vecText.add(strText.substring(nOff0, nOff1));
                nOff0 = nOff1 + 1;
            } else if (nOff1 == nOff0) {
                vecText.add("");
                nOff0 = nOff1 + 1;
            } else {
                vecText.add(strText.substring(nOff0));
                break;
            }
        }

        return (String[]) vecText.toArray(new String[0]);
    }

    List<String> startTimeList = new ArrayList<String>();
    List<String> endTimeList = new ArrayList<String>();

    public List<String> getStartTimeList() {
        return startTimeList;
    }

    public List<String> getEndTimeList() {
        return endTimeList;
    }

    /** Format the english number to chinese number */

    public String formatNum(String QJstr) {
        String outStr = "";
        String Tstr = "";
        byte[] b = null;
        for (int i = 0; i < QJstr.length(); i++) {
            try {
                Tstr = QJstr.substring(i, i + 1);
                b = Tstr.getBytes("unicode");
            } catch (java.io.UnsupportedEncodingException e) {
                e.printStackTrace();
            }
            if (b[3] != -1) {
                b[2] = (byte) (b[2] - 32);
                b[3] = -1;
                try {
                    outStr = outStr + new String(b, "unicode");
                } catch (java.io.UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
            } else
                outStr = outStr + Tstr;
        }
        return outStr;
    }

    public static String ToSBC(String input) {
        char[] c = input.toCharArray();
        for (int i = 0; i < c.length; i++) {
            if (c[i] == 32) {
                c[i] = (char) 12288;
                continue;
            }
            if (c[i] < 127)
                c[i] = (char) (c[i] + 65248);
        }
        return new String(c);
    }

    private void openAlert(ActionEvent e) {
        // if(jpCategory != null)
        // jpCategory.changeEncoding(enc);
        // if(jpCategory != null)
        // jpCategory.changeEncoding(enc);
        JLayeredPane layeredPane = this.frame.getLayeredPane();
        int width = alertSetupPanel.getWidth();
        int height = alertSetupPanel.getHeight();
        int inset = 50;
        if (layeredPane != null) {
            Object obj = e.getSource();
            if ((obj != null)) {
                JButton comboBox = null;
                comboBox = (JButton) obj;
                int x = comboBox.getX();
                int w = comboBox.getWidth();
                x = x + w;
                alertSetupPanel.setBounds(inset, inset, 820, 380);
            }
            // layeredPane.add(alertSetupPanel, JLayeredPane.DRAG_LAYER, 0);
        }

        alertSetupPanel.active();
    }

    int fullSearchIdx = 11;

    /** For checkBox */
    public void itemStateChanged(ItemEvent e) {
        AbstractButton button = (AbstractButton) e.getSource();
        String strCommand = button.getActionCommand();

        if (jpCategory != null) {
            jpCategory.inActive();
            count = true;
        }
        if (jpCategoryEN != null) {
            jpCategoryEN.inActive();
            count = true;
        }
        Set<String> checkSet = null;
        List<SearchCatInfo> infos = null;
        if (searchChi) {
            checkSet = searchInfoStruct.getCategorySet();
            infos = searchInfoStruct.getCategoryList();
        } else {
            checkSet = enSearchInfoStruct.getCategorySet();
            infos = enSearchInfoStruct.getCategoryList();
        }

        if (e.getSource() instanceof JCheckBox) {
            {

                JCheckBox check = (JCheckBox) e.getSource();
                String name = check.getName();
                if (check.isSelected()) {
                    checkSet.add(name);
                    SearchCatInfo info = categoryMap.get(name);
                    if (info != null) {
                        // if(this.newsLang == ResManager.ENG && (info.getKey().equals(NewsStorage.ETF_SEARCH) ||
                        // info.getKey().equals(NewsStorage.RUMOUR))){
                        //
                        // }else
                        infos.add(info);
                    }
                    // if (name.equals(NewsStorage.ALL)) {
                    if (name.equals(NewsStorage.ALL_ETN)) {
                        centerPanel.searchPanel.searchBarPanel.addAllChiSelect();
                        searchInfoStruct.setAll(true);
                    } else if (name.equals(NewsStorage.ALL_ETE)) {
                        centerPanel.searchPanel.searchBarPanel.addAllEngSelect();
                        enSearchInfoStruct.setAll(true);
                    }
                } else {
                    checkSet.remove(name);
                    SearchCatInfo info = categoryMap.get(name);
                    if (info != null) {
                        // if(this.newsLang == ResManager.ENG && (info.getKey().equals(NewsStorage.ETF) ||
                        // info.getKey().equals(NewsStorage.RUMOUR))){
                        //
                        // }else
                        infos.remove(info);
                    }
                    // if (name.equals(NewsStorage.ALL)) {
                    if (searchChi) {
                        if (name.equals(NewsStorage.ALL_ETN)) {
                            if (searchInfoStruct.isAll())
                                centerPanel.searchPanel.searchBarPanel.removeAllChiSelect();
                        } else {
                            searchInfoStruct.setAll(false);
                            centerPanel.searchPanel.searchBarPanel.removeAllChiFun();
                        }
                        searchInfoStruct.setAll(false);
                    } else {
                        if (name.equals(NewsStorage.ALL_ETE)) {
                            if (enSearchInfoStruct.isAll())
                                centerPanel.searchPanel.searchBarPanel.removeAllEngSelect();
                        } else {
                            enSearchInfoStruct.setAll(false);
                            centerPanel.searchPanel.searchBarPanel.removeAllEngFun();
                        }
                        enSearchInfoStruct.setAll(false);
                    }
                    // if(name.equals(NewsStorage.ALL)){
                    // centerPanel.searchPanel.searchBarPanel.removeAllSelect();
                    // }
                }
                check.isSelected();
            }
        } else if (strCommand.equals(COMMAND_CHI_SEARCH)) {
            searchChi = true;
            centerPanel.searchPanel.searchBarPanel.setCategoryVisable(searchChi);
            return;
        } else if (strCommand.equals(COMMAND_ENG_SEARCH)) {
            searchChi = false;
            centerPanel.searchPanel.searchBarPanel.setCategoryVisable(searchChi);
            return;
        }
    }

    public void setCommandController(CommandController commandController) {
        this.commandController = commandController;
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public void setHttpConnectController(HTTPConnectController httpConnectController) {
        this.httpConnectController = httpConnectController;
    }

    public void setTree(JTree tree) {
        this.tree = tree;
    }

    public Map<String, Set<String>> getCategoryMap(String title) {
        return iqStorageController.getCategoryMap(title);
    }

    public List<String> getCommList() {
        return iqStorageController.getCommList();
    }

    public List<String> getMyNewsList() {
        return myNewsList;
    }

    public int getLang() {
        return lang;
    }

    public void setLang(int lang) {
        this.lang = lang;
    }

    public void clearData() {

    }

    public void inactive() {

    }

    public void regFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {

    }

    public void setColor() {
        if (topPanel != null) {
            topPanel.setColor();
            centerPanel.setColor();
            bottomPanel.setColor();
            alertSetupPanel.setColor();
        }
        if (jpCategoryEN != null) {
            jpCategoryEN.setColor();
        }
        if (jpCategory != null) {
            jpCategory.setColor();
        }
        repaint();
    }

    public void setFont() {
        if (topPanel != null) {
            topPanel.setFont();
            centerPanel.setFont();
            bottomPanel.setFont();
            alertSetupPanel.setFont();
        }
        if (jpCategoryEN != null) {
            jpCategoryEN.setFont();
        }
        if (jpCategory != null) {
            jpCategory.setFont();
        }
        repaint();
    }

    public void setText() {
        frame.setTitle(ResManager.getText("NewsScreen.Frame"));
        if (topPanel != null) {
            topPanel.setText();
            centerPanel.setText();
            bottomPanel.setText();
            alertSetupPanel.setText();
            // centerPanel.centerPane.newsPanel.filterPanel.viewJcb.updateUI();
            viewComboxModel.setLang(lang);

        }
        if (jpCategoryEN != null) {
            jpCategoryEN.setText();
        }
        if (jpCategory != null) {
            jpCategory.setText();
        }
        if (centerPanel != null) {
            centerPanel.searchPanel.searchBarPanel.startCalender.setText();
            centerPanel.searchPanel.searchBarPanel.endCalender.setText();
        }
        repaint();
    }

    public void setFocus() {
        super.setFocus();
        this.requestFocus();
        setHeadLineFocus();
    }

    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DIVIDE:
            changeState();
            break;
        case ScreenAction.KEY_DECIMAL:
            scrollContent(SwingConstants.VERTICAL, 1);
            break;
        case ScreenAction.KEY_LEFT:
            scrollContent(SwingConstants.HORIZONTAL, -1);
            break;
        case ScreenAction.KEY_RIGHT:
            scrollContent(SwingConstants.HORIZONTAL, 1);
            break;
        default:
            break;
        }
    }

    /**
     * newsTab 0 : ETNetNews 1 : Commentary & Tips 2 : Rumours 3 : HKEx News 4 : News Search 5 : My News Folder
     */
    int tabIndex = 0;

    private void changeState() {
        String name = "";
        // NewsFilterInfo info = new NewsFilterInfo();
        if (tabIndex == 3) {
            tabIndex = 0;
        } else if (tabIndex < 3) {
            tabIndex++;
        } else
            return;
        if (tabIndex == TAB_COMMENTARY) {
            name = NewsStorage.COMMENTARY;

        } else if (tabIndex == TAB_RUMOUR) {
            name = NewsStorage.RUMOUR;
        } else if (tabIndex == TAB_HKEX) {
            if (newsLang == ResManager.ENG) {
                name = NewsStorage.EN_HKEX_NEWS;
            } else {
                name = NewsStorage.HKEX;
            }
        } else if (tabIndex == TAB_ETNET_NEWS) {
            if (newsLang == ResManager.ENG) {
                name = NewsStorage.EN_ETNET_NEWS;
            } else {
                name = NewsStorage.ETNET_NEWS;
            }
        }

        if (name.equals(MENU_MY_NEWS) && topPanel.isMyNewsAble() == false) {
            // JOptionPane.showMessageDialog(null, ResManager.getText("NewsScreen.MyFolderEnable"), ResManager
            // .getText("NewsScreen.Alert"), JOptionPane.INFORMATION_MESSAGE);
            Util.showMessageDialog(this, ResManager.getText("NewsScreen.MyFolderEnable"));
            return;
        }
        if (name.equals("NewsScreen.ETNetNews") || name.equals("NewsScreen.HKEx")) {
            name = ResManager.getText(name, newsLang);
        }
        changeState(name);
        long l3 = System.currentTimeMillis();
        // info.setKeyword(this.state_S);
        // info.setTarget(NewsStorage.TARGET_TYPE);
        // info.setType(this.state_S);
        // this.changeFunc(info, lang, FUNC_CHANGE_TYPE);
        long l4 = System.currentTimeMillis();
        // System.out.println("changeFunc " + ", time : " + (l4 - l3));
        if (jpCategory != null) {
            jpCategory.inActive();
            count = true;
        }
        if (jpCategoryEN != null) {
            jpCategoryEN.inActive();
            count = true;
        }

        tree.setSelectionRow(0);
        setHeadLineFocus();
    }

    public void scrollContent(int orientation, int direction) {
        switch (this.state_I) {
        case STATE_NEWS_SEARCH:
            centerPanel.searchPanel.centerNewsPane.contentPanel.scrollPane(orientation, direction);
            break;
        case STATE_MY_NEWS:
            centerPanel.myNewsPane.contentPanel.scrollPane(orientation, direction);
            break;
        case STATE_EVENT_NEWS:
            centerPanel.eventScreen.eventPane.contentPanel.scrollPane(orientation, direction);
        default:
            centerPanel.centerPane.newsPanel.centerNewsPane.contentPanel.scrollPane(orientation, direction);
            break;
        }
    }

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {

    }

    class PaginationPrint implements Printable {
        /* Synthesise some sample lines of text */
        String[] textLines = null;

        Font textFont = null;
        int nTextSize = 12;
        int nMaxLineWidth = 0;

        public PaginationPrint(String[] list, Font font) {
            textLines = list;
            textFont = font;
        }

        public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
            if (textLines == null || textLines.length <= 2 || pageIndex < 0)
                return NO_SUCH_PAGE;

            int nPaperWidth = (int) pf.getImageableWidth();
            int nPaperHeight = (int) pf.getImageableHeight();

            if (g.getClass().getName().endsWith("PeekGraphics") && pageIndex == 0) {
                for (int nSize = 14; nSize >= 8; nSize--) {
                    FontMetrics fm = g.getFontMetrics(new Font(textFont.getFontName(), textFont.getStyle(), nSize));

                    boolean bOver = false;
                    int nLineWidth = 0;
                    for (int i = 0; i < textLines.length; i++) {
                        nLineWidth = fm.stringWidth(textLines[i]);
                        if (nLineWidth > nPaperWidth) {
                            bOver = true;
                            nMaxLineWidth = 0;
                            break;
                        }
                        if (nLineWidth > nMaxLineWidth) {
                            nMaxLineWidth = nLineWidth;
                        }
                    }
                    if (!bOver) {
                        nTextSize = nSize;
                        break;
                    }
                }
                // System.out.println("To print the text with font size = " + nTextSize + ", Which width is "
                // + nMaxLineWidth + "/" + nPaperWidth);
            }

            g.setFont(new Font(textFont.getFontName(), textFont.getStyle(), nTextSize));

            int lineHeight = g.getFontMetrics().getHeight() + 1;
            int linesPerPage = (int) ((nPaperHeight - nHdrHeight - nFtrHeight) / lineHeight) - 1;
            int nPages = (textLines.length + linesPerPage - 1) / linesPerPage;

            if (pageIndex >= nPages) {
                return NO_SUCH_PAGE;
            }

            if (g.getClass().getName().endsWith("PeekGraphics")) {
                return PAGE_EXISTS;
            }

            /*
             * User (0,0) is typically outside the imageable area, so we must translate by the X and Y values in the
             * PageFormat to avoid clipping Since we are drawing text we
             */
            int x0 = (int) pf.getImageableX();
            int y0 = (int) pf.getImageableY();

            // Draw page header
            if (imageLogo != null) {
                g.drawImage(imageLogo, x0 + nPaperWidth - nImageWidth, y0, nImageWidth, nHdrHeight, null);
                g.drawLine(x0 + 1, y0 + nHdrHeight + 1, x0 + nPaperWidth - 1, y0 + nHdrHeight + 1);
            }

            /*
             * Draw each line that is on this page. Increment 'y' position by lineHeight for each line.
             */
            int start = pageIndex * linesPerPage;
            int end = start + linesPerPage;
            if (end > textLines.length)
                end = textLines.length;

            int x = x0 + (nPaperWidth - nMaxLineWidth) / 2;
            int y = y0 + nHdrHeight;
            for (int line = start; line < end; line++) {
                y += lineHeight;
                if (strSolidLine.equals(textLines[line])) {
                    g.drawLine(x0 + 1, y - lineHeight / 2, x0 + nPaperWidth - 1, y - lineHeight / 2);
                } else {
                    g.drawString(textLines[line], x, y);
                }
            }
            // Draw a solid line
            g.drawLine(x0 + 1, y0 + nPaperHeight - nFtrHeight + 1, x0 + nPaperWidth - 1, y0 + nPaperHeight - nFtrHeight
                    + 1);

            // Draw page footer
            String strPage = "- " + (pageIndex + 1) + " / " + nPages + " -";
            g.setFont(new Font("Arial", 0, 11));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(strPage, x + (nPaperWidth - fm.stringWidth(strPage)) / 2, y0 + nPaperHeight);

            /* tell the caller that this page is part of the printed document */
            return PAGE_EXISTS;
        }
    };
}
