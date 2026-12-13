package com.etnet.ui.menubar;

import static com.etnet.client.StaticConst.SCREENOPTION_ASHARE_SECTOR_AHSHARE;
import static com.etnet.client.StaticConst.SCREENOPTION_ASHARE_SECTOR_INDEXCONSTITUENT;
import static com.etnet.client.StaticConst.SCREENOPTION_ASHARE_SECURITY_LIST;
import static com.etnet.client.StaticConst.SCREENOPTION_CHART_SUBCHART;
import static com.etnet.client.StaticConst.SCREENOPTION_CHART_TVMODE1;
import static com.etnet.client.StaticConst.SCREENOPTION_CHART_TVMODE2;
import static com.etnet.client.StaticConst.SCREENOPTION_MKTOVERVIEW_FOREX;
import static com.etnet.client.StaticConst.SCREENOPTION_MKTOVERVIEW_GLOBALINDEX;
import static com.etnet.client.StaticConst.SCREENOPTION_MKTOVERVIEW_LOCALINDEX;
import static com.etnet.client.StaticConst.SCREENOPTION_MUTIQUOTE_LAYOUT01;
import static com.etnet.client.StaticConst.SCREENOPTION_MUTIQUOTE_LAYOUT02;
import static com.etnet.client.StaticConst.SCREENOPTION_MUTIQUOTE_LAYOUT03;
import static com.etnet.client.StaticConst.SCREENOPTION_MUTIQUOTE_LAYOUT04;
import static com.etnet.client.StaticConst.SCREENOPTION_MUTIQUOTE_LAYOUT05;
import static com.etnet.client.StaticConst.SCREENOPTION_NEWS_COMMENTARYANDTIPS;
import static com.etnet.client.StaticConst.SCREENOPTION_NEWS_ETNETNEWS;
import static com.etnet.client.StaticConst.SCREENOPTION_NEWS_HKEXNEWS;
import static com.etnet.client.StaticConst.SCREENOPTION_NEWS_MYNEWSFOLDER;
import static com.etnet.client.StaticConst.SCREENOPTION_NEWS_NEWSSEARCH;
import static com.etnet.client.StaticConst.SCREENOPTION_NEWS_RUMOURS;
import static com.etnet.client.StaticConst.SCREENOPTION_PORTFOLIO_DEFAULTSCREEN;
import static com.etnet.client.StaticConst.SCREENOPTION_PORTFOLIO_SUMMARY;
import static com.etnet.client.StaticConst.SCREENOPTION_SECTOR_ASHARE;
import static com.etnet.client.StaticConst.SCREENOPTION_SECTOR_HKSH;
import static com.etnet.client.StaticConst.SCREENOPTION_SECTOR_INDEXCONSTITUENT;
import static com.etnet.client.StaticConst.SCREENOPTION_SECTOR_INDUSTRY;
import static com.etnet.client.StaticConst.SCREENOPTION_SECTOR_TOP50;
import static com.etnet.client.StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_SZHK;
import static com.etnet.client.StaticConst.SCREENOPTION_TOOLS_BESTPICKSCREENER;
import static com.etnet.client.StaticConst.SCREENOPTION_TOOLS_CBBCSCREENER;
import static com.etnet.client.StaticConst.SCREENOPTION_TOOLS_CSNOTICEBOARD;
import static com.etnet.client.StaticConst.SCREENOPTION_TOOLS_DATADOWNLOAD;
import static com.etnet.client.StaticConst.SCREENOPTION_TOOLS_LIMITALARMREPORT;
import static com.etnet.client.StaticConst.SCREENOPTION_TOOLS_PATTERSEEKR;
import static com.etnet.client.StaticConst.SCREENOPTION_TOOLS_PROSTICKSICHIMOKU;
import static com.etnet.client.StaticConst.SCREENOPTION_TOOLS_RANGEFINDER;
import static com.etnet.client.StaticConst.SCREENOPTION_TOOLS_SECURITYLIST;
import static com.etnet.client.StaticConst.SCREENOPTION_TOOLS_STOCKSCREENR;
import static com.etnet.client.StaticConst.SCREENOPTION_TOOLS_TRADEDISTRIBUTION;
import static com.etnet.client.StaticConst.SCREENOPTION_TOOLS_TRENDBREAKER;
import static com.etnet.client.StaticConst.SCREENOPTION_TOOLS_WARRANTSCREENER;
import static com.etnet.client.StaticConst.SCREENOPTION_WARCBBC_CBBCMONITORING;
import static com.etnet.client.StaticConst.SCREENOPTION_WARCBBC_TOP10UNDERLYINGTURNOVER;
import static com.etnet.client.StaticConst.SCREENOPTION_WARCBBC_WARCBBCMEMO;
import static com.etnet.client.StaticConst.SCREENOPTION_WARCBBC_WARMONITORING;
import static com.etnet.client.StaticConst.SCREENPARAM_OPTION;
import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.FunctionView;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.sector.SectorScreen;
import com.etnet.ui.util.SectorUtil;

public class CommonMenuPanel extends JPanel {
    private MenuListener menuListener = new MenuListener();
    private MenuItemListener menuItemListener = new MenuItemListener();
    private Vector<Component> menuVector = new Vector<Component>();

    public Vector<Component> getMenuVector() {
        return menuVector;
    }

    private Vector<Component> menuItemVector = new Vector<Component>();
    private Vector<IQPopupMenu> popupMenuVector = new Vector<IQPopupMenu>();
    private Vector<IQSeparator> separatorVector = new Vector<IQSeparator>();
    private Color popupMenuBgColor;
    private Color mouseOverFgColor;
    private Color selectedFgColor;
    private Color normalFgColor;
    private Color normalAShareFgColor;

    private Color diableFgColor;
    private ImageIcon separatorIcon = ResManager.getIcon(StaticConst.ICON_MENU_SEPARATOR);
    private static ImageIcon subMenuIcon = ResManager.getIcon(StaticConst.ICON_SUB_MENU_ARROW);
    private static ImageIcon subMenuTransparentIcon = ResManager.getIcon(StaticConst.ICON_SUB_MENU_ARROW_TRANSPARENT);
    private ImageIcon subMenuHighlightIcon = ResManager.getIcon(StaticConst.ICON_SUB_MENU_ARROW_HIGHLIGHT);
    private Icon bgImageIcon = ResManager.getIcon(StaticConst.ICON_HIGHLIGHT_MENU);
    private Map<Integer, IQMenu> highlightMenuMap = new HashMap<Integer, IQMenu>();
    private IQMenu currSelectedMenu = null;
    private String noAccessRightMessage = ResManager.getText("IQMenuBar.noAccessRightMessage");

    private static IQMenuItem currSelectedMenuItem = null;

    private static final String ASHARE_MENU_NAME = "IQMenuBar.ASharesInfoMenu";
    private IQTextMenu SH_Menu = null;
    private IQTextMenu SZ_Menu = null;
    private IQTextMenu otherMenu = null;

    public static ImageIcon cerateTriangleImageIcon(Color bg, Color lineColor, Color filledColor, int width, int height) {
        BufferedImage iconImage = new BufferedImage(width, height, BufferedImage.TRANSLUCENT);
        Graphics2D g2 = iconImage.createGraphics();
        Point p1 = new Point(0, height);
        Point p2 = new Point(0, 0);
        Point p3 = new Point(6, height / 2);

        g2.setColor(lineColor);

        Polygon filledPolygon = new Polygon();
        filledPolygon.addPoint(p1.x, p1.y);
        filledPolygon.addPoint(p2.x, p2.y);
        filledPolygon.addPoint(p3.x, p3.y);

        g2.drawPolygon(filledPolygon);

        g2.setColor(filledColor);
        g2.fill(filledPolygon);
        g2.translate(5, 0);
        g2.fill(filledPolygon);
        g2.dispose();

        return new ImageIcon(iconImage);
    }

    public static IQMenuItem getCurrSelectedMenuItem() {
        if (currSelectedMenuItem == null) {
            String text = "IQMenuBar.MutiQuote_MenuItem_CustomLayout01";
            Integer funcViewID = IQClient.MUTI_QUOTE_ID;
            Object screenOption = SCREENOPTION_MUTIQUOTE_LAYOUT01;
            IQMenuItem defaultMenuItem = new IQMenuItem(text);
            defaultMenuItem.setName(text);
            defaultMenuItem.setVerticalAlignment(SwingConstants.CENTER);
            defaultMenuItem.setFuncViewID(funcViewID);
            defaultMenuItem.setScreenOption(screenOption);
            if (!IQClient.getInstance().getAccessRightController().isPermitted(funcViewID)) {
                defaultMenuItem.setEnabled(false);
                defaultMenuItem.setForeground(Color.LIGHT_GRAY);
                defaultMenuItem.setToolTipText(ResManager.getText("IQMenuBar.noAccessRightMessage"));
            }
            currSelectedMenuItem = defaultMenuItem;
        }
        return currSelectedMenuItem;
    }

    public static void setCurrSelectedMenuItem(IQMenuItem menuItem) {
        currSelectedMenuItem = menuItem;
    }

    private MutiQuotePopupMenu mutiQuotePopupMenu = null;

    public CommonMenuPanel() {
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    IQTextMenu createOneSubMenu(String text, Integer funcViewID, Object screenOption, boolean clickable,
            boolean hasSubMenu) {
        IQTextMenu textMenu = new IQTextMenu(text, funcViewID, screenOption, subMenuTransparentIcon,
                noAccessRightMessage, clickable, hasSubMenu);

        menuItemVector.add(textMenu.getMenuitem());// Set color and text automatically in SetText and SetColor
        textMenu.getMenuitem().addMouseListener(menuItemListener);
        return textMenu;
    }

    IQTextMenu createOneSubMenu(String text, Integer funcViewID, Object screenOption, boolean clickable) {

        return createOneSubMenu(text, funcViewID, screenOption, clickable, false);
    }

    IQTextMenu createOneSubMenu(String text, Integer funcViewID, Object screenOption) {
        return createOneSubMenu(text, funcViewID, screenOption, true);
    }

    private void createGUI_SZ_SH_SubMenu(IQPopupMenu aSharesInfoPopupMenu) {
        // Step 1: create SH menu
        SH_Menu = createOneSubMenu("IQMenuBar.ASharesInfo_MenuItem_SHSharesInfo", IQClient.SH_ASHARES_COMM_ID, null,
                                   false, true);

        menuItemVector.add(SH_Menu.getMenuitem());// Set color and text automatically in SetText and SetColor
        SH_Menu.getMenuitem().addMouseListener(menuItemListener);

        boolean pareentMenuhasAccessRight = SH_Menu.getMenuitem().isEnabled();

        SH_Menu.add(new IQTextMenuItem((this.createMenuItem("IQMenuBar.ASharesInfo_MenuItem_ShanghaiHKConnectOverview",
                                                            IQClient.SH_ASHARES_SECTORE_ID,
                                                            StaticConst.SCREENOPTION_SH_SHARE_SECTOR_SHHK,
                                                            pareentMenuhasAccessRight))));

        SH_Menu.add(new IQTextMenuItem(this.createMenuItem("IQMenuBar.ASharesInfo_MenuItem_SH_SharesTop50",
                                                           IQClient.SH_ASHARES_SECTORE_ID,
                                                           StaticConst.SCREENOPTION_SH_SHARE_SECTOR_TOP50,
                                                           pareentMenuhasAccessRight)));

        SH_Menu.add(new IQTextMenuItem((this.createMenuItem("IQMenuBar.ASharesInfo_MenuItem_ASharesIndustry",
                                                            IQClient.SH_ASHARES_SECTORE_ID,
                                                            StaticConst.SCREENOPTION_SH_SHARE_SECTOR_INDUSTRY,
                                                            pareentMenuhasAccessRight))));

        SH_Menu.add(new IQTextMenuItem((this.createMenuItem("IQMenuBar.ASharesInfo_MenuItem_STList",
                                                            IQClient.SH_ASHARES_SECTORE_ID,
                                                            StaticConst.SCREENOPTION_SH_SHARE_SECTOR_ST,
                                                            pareentMenuhasAccessRight))));

        // Step 2: create SZ menu
        SZ_Menu = createOneSubMenu("IQMenuBar.ASharesInfo_MenuItem_SZSharesInfo", IQClient.SZ_ASHARES_COMM_ID, null,
                                   false, true);
        pareentMenuhasAccessRight = SZ_Menu.getMenuitem().isEnabled();
        SZ_Menu.add(new IQTextMenuItem((this.createMenuItem("IQMenuBar.ASharesInfo_MenuItem_ShenzhenHKConnectOverview",
                                                            IQClient.SH_ASHARES_SECTORE_ID,
                                                            SCREENOPTION_SZ_SHARE_SECTOR_SZHK,
                                                            pareentMenuhasAccessRight))));

        SZ_Menu.add(new IQTextMenuItem(this.createMenuItem("IQMenuBar.ASharesInfo_MenuItem_SZ_SharesTop50",
                                                           IQClient.SH_ASHARES_SECTORE_ID,
                                                           StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_TOP50,
                                                           pareentMenuhasAccessRight)));

        SZ_Menu.add(new IQTextMenuItem((this.createMenuItem("IQMenuBar.ASharesInfo_MenuItem_ASharesIndustry",
                                                            IQClient.SH_ASHARES_SECTORE_ID,
                                                            StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_INDUSTRY,
                                                            pareentMenuhasAccessRight))));

        SZ_Menu.add(new IQTextMenuItem((this.createMenuItem("IQMenuBar.ASharesInfo_MenuItem_STList",
                                                            IQClient.SH_ASHARES_SECTORE_ID,
                                                            StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_ST,
                                                            pareentMenuhasAccessRight))));

        // Step 3: Add SZ & HK menu to A-share menu
        aSharesInfoPopupMenu.addMenu(SH_Menu);
        aSharesInfoPopupMenu.addMenu(SZ_Menu);
    }

    private void careateGuiOtherSubMenu(IQPopupMenu sectorPopupMenu) {
        // Step 1: create Other menu
        otherMenu = createOneSubMenu("IQMenuBar.Sector_MenuItem_Others", IQClient.SECTOR_ID, null, false, true);

        menuItemVector.add(otherMenu.getMenuitem());// Set color and text automatically in SetText and SetColor
        otherMenu.getMenuitem().addMouseListener(menuItemListener);

        boolean pareentMenuhasAccessRight = otherMenu.getMenuitem().isEnabled();

        otherMenu.add(new IQTextMenuItem((this.createMenuItem("IQMenuBar.Sector_MenuItem_DTDC", IQClient.SECTOR_ID,
                                                              StaticConst.SCREENOPTION_SECTOR_DTDC,
                                                              pareentMenuhasAccessRight))));

        otherMenu.add(new IQTextMenuItem(this.createMenuItem("IQMenuBar.Sector_MenuItem_ADR", IQClient.SECTOR_ID,
                                                             StaticConst.SCREENOPTION_SECTOR_ADR,
                                                             pareentMenuhasAccessRight)));

        otherMenu.add(new IQTextMenuItem((this.createMenuItem("IQMenuBar.Sector_MenuItem_REITS", IQClient.SECTOR_ID,
                                                              StaticConst.SCREENOPTION_SECTOR_REITS,
                                                              pareentMenuhasAccessRight))));

        otherMenu.add(new IQTextMenuItem((this.createMenuItem("IQMenuBar.Sector_MenuItem_ETF", IQClient.SECTOR_ID,
                                                              StaticConst.SCREENOPTION_SECTOR_ETF,
                                                              pareentMenuhasAccessRight))));

        otherMenu.add(new IQTextMenuItem((this.createMenuItem("IQMenuBar.Sector_MenuItem_HOT", IQClient.SECTOR_ID,
                                                              StaticConst.SCREENOPTION_SECTOR_HOT,
                                                              pareentMenuhasAccessRight))));
        
        otherMenu.add(new IQTextMenuItem((this.createMenuItem("IQMenuBar.Sector_MenuItem_VCM", IQClient.SECTOR_ID,
                                                              StaticConst.SCREENOPTION_SECTOR_VCM,
                                                              pareentMenuhasAccessRight))));
        // Step 2: Add otherMenu to sectorPopup Menu
        sectorPopupMenu.addMenu(otherMenu);
    }

    private void createGUI() {
        IQPopupMenu mktOverviewPopupMenu = new IQPopupMenu(5);
        mktOverviewPopupMenu
                .addMenu(this.createMenuItem("IQMenuBar.MktOverview_MenuItem_LocalIndex", IQClient.MKT_OVERVIEW_ID,
                                             SCREENOPTION_MKTOVERVIEW_LOCALINDEX));

        mktOverviewPopupMenu.addMenu(this.createMenuItem("MktOverviewScreen.ChinaIndexTabTitle",
                                                         IQClient.MKT_OVERVIEW_ID,
                                                         StaticConst.SCREENOPTION_MKTOVERVIEW_CHINA_INDEX));

        mktOverviewPopupMenu.addMenu(this
                .createMenuItem("IQMenuBar.MktOverview_MenuItem_GlobalIndex", IQClient.MKT_OVERVIEW_ID,
                                SCREENOPTION_MKTOVERVIEW_GLOBALINDEX));

        mktOverviewPopupMenu.addMenu(this.createMenuItem("IQMenuBar.MktOverview_MenuItem_Forex",
                                                         IQClient.MKT_OVERVIEW_ID, SCREENOPTION_MKTOVERVIEW_FOREX));

        mktOverviewPopupMenu.addMenu(this.createMenuItem("MktOverviewScreen.HzIndex", IQClient.CHINA_INDEX_ONLINE));

        List<Component> mqPopupMenuItemList = new ArrayList<Component>();
        mqPopupMenuItemList.add(this.createMenuItem("IQMenuBar.MutiQuote_MenuItem_CustomLayout01",
                                                    IQClient.MUTI_QUOTE_ID, SCREENOPTION_MUTIQUOTE_LAYOUT01));
        mqPopupMenuItemList.add(this.createMenuItem("IQMenuBar.MutiQuote_MenuItem_CustomLayout02",
                                                    IQClient.MUTI_QUOTE_ID, SCREENOPTION_MUTIQUOTE_LAYOUT02));
        mqPopupMenuItemList.add(this.createMenuItem("IQMenuBar.MutiQuote_MenuItem_CustomLayout03",
                                                    IQClient.MUTI_QUOTE_ID, SCREENOPTION_MUTIQUOTE_LAYOUT03));
        mqPopupMenuItemList.add(this.createMenuItem("IQMenuBar.MutiQuote_MenuItem_CustomLayout04",
                                                    IQClient.MUTI_QUOTE_ID, SCREENOPTION_MUTIQUOTE_LAYOUT04));
        mqPopupMenuItemList.add(this.createMenuItem("IQMenuBar.MutiQuote_MenuItem_CustomLayout05",
                                                    IQClient.MUTI_QUOTE_ID, SCREENOPTION_MUTIQUOTE_LAYOUT05));
        mutiQuotePopupMenu = new MutiQuotePopupMenu(this, mqPopupMenuItemList);
        MutiQuoteScreen.setMutiQuotePopupMenu(mutiQuotePopupMenu);

        IQPopupMenu warCbbcPopupMenu = new IQPopupMenu(4);
        warCbbcPopupMenu.addMenu(this.createMenuItem("IQMenuBar.WarCBBC_MenuItem_WarMonitoring",
                                                     IQClient.WAR_CBBC_MONITORING_ID,
                                                     SCREENOPTION_WARCBBC_WARMONITORING));
        warCbbcPopupMenu.addMenu(this.createMenuItem("IQMenuBar.WarCBBC_MenuItem_CBBCMonitoring",
                                                     IQClient.WAR_CBBC_MONITORING_ID,
                                                     SCREENOPTION_WARCBBC_CBBCMONITORING));
        warCbbcPopupMenu.addMenu(this.createMenuItem("IQMenuBar.WarCBBC_MenuItem_Top10UnderlyingTurnover",
                                                     IQClient.WAR_CBBC_TURNOVER_ID,
                                                     SCREENOPTION_WARCBBC_TOP10UNDERLYINGTURNOVER));
        warCbbcPopupMenu.addMenu(this.createMenuItem("IQMenuBar.WarCBBC_MenuItem_WarCBBCMemo",
                                                     IQClient.WAR_CBBC_MEMO_ID, SCREENOPTION_WARCBBC_WARCBBCMEMO));

        IQPopupMenu futureOptionPopupMenu = new IQPopupMenu(4);
        futureOptionPopupMenu.addMenu(this.createMenuItem("IQMenuBar.FutureOption_MenuItem_FuturesQuotation",
                                                          IQClient.FUTURE_ID));
        futureOptionPopupMenu.addMenu(this.createMenuItem("IQMenuBar.FutureOption_MenuItem_DualFutures",
                                                          IQClient.DUAL_FUTURE_ID));
        futureOptionPopupMenu.addMenu(this.createMenuItem("IQMenuBar.FutureOption_MenuItem_FuturesPriceDepth",
                                                          IQClient.FUTURE_PRICE_DEPTH_ID));
        futureOptionPopupMenu.addMenu(this.createMenuItem("IQMenuBar.FutureOption_MenuItem_IndexStockOptions",
                                                          IQClient.OPTION_INDEX_ID));

        IQPopupMenu aSharesInfoPopupMenu = new IQPopupMenu(9); // Modified by Rocky
        aSharesInfoPopupMenu.addMenu(this.createOneSubMenu("IQMenuBar.ASharesInfo_MenuItem_ASharesQuote",
                                                           IQClient.SH_ASHARES_QUOTE_ID, null));
        aSharesInfoPopupMenu.addMenu(this.createOneSubMenu("IQMenuBar.ASharesInfo_MenuItem_TransactionSummary",
                                                           IQClient.SH_ASHARES_TRANS_ID, null));

        aSharesInfoPopupMenu.addMenu(this.createOneSubMenu("IQMenuBar.ASharesInfo_MenuItem_ChinaIndexConstituents",
                                                           IQClient.SH_ASHARES_SECTORE_ID,
                                                           SCREENOPTION_ASHARE_SECTOR_INDEXCONSTITUENT));

        aSharesInfoPopupMenu.addMenu(this.createOneSubMenu("IQMenuBar.ASharesInfo_MenuItem_AHShares",
                                                           IQClient.SH_ASHARES_SECTORE_ID,
                                                           SCREENOPTION_ASHARE_SECTOR_AHSHARE));

        createGUI_SZ_SH_SubMenu(aSharesInfoPopupMenu);// Added by Rocky for SZ-HK connection stocks

        aSharesInfoPopupMenu.addMenu(this.createOneSubMenu("IQMenuBar.ASharesInfo_MenuItem_AShareSecurityList",
                                                           IQClient.SH_ASHARES_SECURITY_LIST_ID,
                                                           SCREENOPTION_ASHARE_SECURITY_LIST));

        aSharesInfoPopupMenu.addMenu(this.createOneSubMenu("IQMenuBar.ASharesInfo_MenuItem_ASharesCompInfo",
                                                           IQClient.SH_ASHARES_COMP_INFO_ID, null));
        aSharesInfoPopupMenu.addMenu(this.createOneSubMenu("IQMenuBar.ASharesInfo_MenuItem_ASharesConnectEducate",
                                                           IQClient.ASHARES_CONNECT_EDUCATE_ID, null));

        IQPopupMenu sectorPopupMenu = new IQPopupMenu(5);
        sectorPopupMenu.addMenu(this.createOneSubMenu("IQMenuBar.Sector_MenuItem_IndexConstituent", IQClient.SECTOR_ID,
                                                      SCREENOPTION_SECTOR_INDEXCONSTITUENT));
        sectorPopupMenu.addMenu(this.createOneSubMenu("IQMenuBar.Sector_MenuItem_Industry", IQClient.SECTOR_ID,
                                                      SCREENOPTION_SECTOR_INDUSTRY));
        sectorPopupMenu.addMenu(this.createOneSubMenu("IQMenuBar.Sector_MenuItem_A-Shares", IQClient.SECTOR_ID,
                                                      SCREENOPTION_SECTOR_ASHARE));
        sectorPopupMenu.addMenu(this.createOneSubMenu("IQMenuBar.Sector_MenuItem_SHHKOverview", IQClient.SECTOR_ID,
                                                      SCREENOPTION_SECTOR_HKSH));
        careateGuiOtherSubMenu(sectorPopupMenu);

        IQPopupMenu brokerPopupMenu = new IQPopupMenu(3);
        brokerPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Broker_MenuItem_BrokerList", IQClient.BROKER_LIST_ID));
        brokerPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Broker_MenuItem_BrokerMonitoring",
                                                    IQClient.BROKER_MONITORING_ID));
        brokerPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Broker_MenuItem_BrokerTransaction",
                                                    IQClient.BROKER_TRANSACTION_ID));

        IQPopupMenu portfolioPopupMenu = new IQPopupMenu(2);
        portfolioPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Portfolio_MenuItem_Portfolio", IQClient.PORTFOLIO_ID,
                                                       SCREENOPTION_PORTFOLIO_DEFAULTSCREEN));
        portfolioPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Portfolio_MenuItem_PerformanceSummary",
                                                       IQClient.PORTFOLIO_ID, SCREENOPTION_PORTFOLIO_SUMMARY));

        // IQPopupMenu newsPopupMenu = new IQPopupMenu(7);
        IQPopupMenu newsPopupMenu = new IQPopupMenu(6);
        newsPopupMenu.addMenu(this.createMenuItem("IQMenuBar.News_MenuItem_ETNetNews", IQClient.NEWS_ID,
                                                  SCREENOPTION_NEWS_ETNETNEWS));
        newsPopupMenu.addMenu(this.createMenuItem("IQMenuBar.News_MenuItem_CommentaryAndTips", IQClient.NEWS_ID,
                                                  SCREENOPTION_NEWS_COMMENTARYANDTIPS));
        newsPopupMenu.addMenu(this.createMenuItem("IQMenuBar.News_MenuItem_Rumours", IQClient.NEWS_ID,
                                                  SCREENOPTION_NEWS_RUMOURS));
        newsPopupMenu.addMenu(this.createMenuItem("IQMenuBar.News_MenuItem_HKExNews", IQClient.NEWS_ID,
                                                  SCREENOPTION_NEWS_HKEXNEWS));
        newsPopupMenu.addMenu(this.createMenuItem("IQMenuBar.News_MenuItem_NewsSearch", IQClient.NEWS_ID,
                                                  SCREENOPTION_NEWS_NEWSSEARCH));
        newsPopupMenu.addMenu(this.createMenuItem("IQMenuBar.News_MenuItem_MyNewsFolder", IQClient.NEWS_ID,
                                                  SCREENOPTION_NEWS_MYNEWSFOLDER));

        IQPopupMenu prosticksPopupMenu = new IQPopupMenu(11);
        prosticksPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Tools_MenuItem_ProsticksChart",
                                                       IQClient.PROSTICKS_CHART_BASE_ID));

        prosticksPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Tools_MenuItem_StockScreenr",
                                                       IQClient.STOCK_SCREENER_ID, SCREENOPTION_TOOLS_STOCKSCREENR));
        prosticksPopupMenu.addMenu(this
                .createMenuItem("IQMenuBar.Tools_MenuItem_WarrantScreener", IQClient.WARRANT_SCREENER_ID,
                                SCREENOPTION_TOOLS_WARRANTSCREENER));
        prosticksPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Tools_MenuItem_CBBCScreener",
                                                       IQClient.CBBC_SCREENER_ID, SCREENOPTION_TOOLS_CBBCSCREENER));
        prosticksPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Tools_MenuItem_WarrantBestPick",
                                                       IQClient.BESTPICK_SCREENER_ID,
                                                       SCREENOPTION_TOOLS_BESTPICKSCREENER));
        prosticksPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Tools_MenuItem_WarrantTargetRangeFinder",
                                                       IQClient.RANGE_FINDER_ID, SCREENOPTION_TOOLS_RANGEFINDER));
        prosticksPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Tools_MenuItem_PatterSeekr",
                                                       IQClient.PATTER_SEEKER_ID, SCREENOPTION_TOOLS_PATTERSEEKR));
        prosticksPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Tools_MenuItem_ProSticksIchimoku",
                                                       IQClient.PROSTICKS_ICHIMOKU_ID,
                                                       SCREENOPTION_TOOLS_PROSTICKSICHIMOKU));
        prosticksPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Tools_MenuItem_TrendBreaker",
                                                       IQClient.TREND_BREAKER_ID, SCREENOPTION_TOOLS_TRENDBREAKER));
        prosticksPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Tools_MenuItem_TradeDistribution",
                                                       IQClient.TRADE_DISTRIBUTION_ID,
                                                       SCREENOPTION_TOOLS_TRADEDISTRIBUTION));
        prosticksPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Tools_MenuItem_DataDownload",
                                                       IQClient.DATA_DOWNLOAD_ID, SCREENOPTION_TOOLS_DATADOWNLOAD));

        IQPopupMenu toolsPopupMenu = new IQPopupMenu(3);
        toolsPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Tools_MenuItem_SecurityList", IQClient.SECURITY_LIST_ID,
                                                   SCREENOPTION_TOOLS_SECURITYLIST));
        toolsPopupMenu
                .addMenu(this.createMenuItem("IQMenuBar.Tools_MenuItem_LimitAlarmReport",
                                             IQClient.LIMIT_ALARM_REPORT_ID, SCREENOPTION_TOOLS_LIMITALARMREPORT));
        toolsPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Tools_MenuItem_CSNoticeBoard",
                                                   IQClient.CS_Notice_Board_ID, SCREENOPTION_TOOLS_CSNOTICEBOARD));

        menuVector.add(this.createMenu("IQMenuBar.SingleQuoteMenu", null, false, IQClient.SINGLE_QUOTE_ID));

        menuVector.add(this.createMenu("IQMenuBar.MutiQuoteMenu", mutiQuotePopupMenu, false, null));

        menuVector.add(this.createMenu("IQMenuBar.WarCBBCMenu", warCbbcPopupMenu, false, null));
        menuVector.add(this.createMenu("IQMenuBar.FutureOptionMenu", futureOptionPopupMenu, false, null));
        menuVector.add(this.createMenu("IQMenuBar.ASharesInfoMenu", aSharesInfoPopupMenu, false, null));
        menuVector.add(this.createSeparator());
        menuVector.add(this.createMenu("IQMenuBar.TransactionMenu", null, false, IQClient.TRANSACTION_ID));
        menuVector.add(this.createMenu("IQMenuBar.Top50Menu", null, false, IQClient.SECTOR_ID,
                                       SCREENOPTION_SECTOR_TOP50));
        menuVector.add(this.createMenu("IQMenuBar.SectorMenu", sectorPopupMenu, false, IQClient.SECTOR_ID));
        menuVector.add(this.createMenu("IQMenuBar.MktOverviewMenu", mktOverviewPopupMenu, false,
                                       IQClient.MKT_OVERVIEW_ID));
        menuVector.add(this.createMenu("IQMenuBar.BrokerMenu", brokerPopupMenu, false, null));
        menuVector.add(this.createMenu("IQMenuBar.PortfolioMenu", portfolioPopupMenu, false, null));
        menuVector.add(this.createSeparator());
        menuVector.add(this.createMenu("IQMenuBar.NewsMenu", newsPopupMenu, false, null));
        // modify -- start
        if (AccessRightController.getInstance().isTVB3_Mode()) {
            IQPopupMenu chartPopupMenu = new IQPopupMenu(4);
            chartPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Chart_MenuItem_SubChart", IQClient.CHART_ID,
                                                       SCREENOPTION_CHART_SUBCHART));
            chartPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Chart_MenuItem_TVMode1", IQClient.CHART_ID,
                                                       SCREENOPTION_CHART_TVMODE1));
            chartPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Chart_MenuItem_TVMode2", IQClient.TV_MODE_2_ID,
                                                       SCREENOPTION_CHART_TVMODE2));
            
            chartPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Chart_MenuItem_TVMode3", IQClient.TV_MODE_3_ID,
            		StaticConst.SCREENOPTION_CHART_TVMODE3));
            
            menuVector.add(this.createMenu("IQMenuBar.ChartMenu", chartPopupMenu, false, IQClient.CHART_ID));
        } else if (AccessRightController.getInstance().isTVB_Mode()) {
            IQPopupMenu chartPopupMenu = new IQPopupMenu(3);
            chartPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Chart_MenuItem_SubChart", IQClient.CHART_ID,
                                                       SCREENOPTION_CHART_SUBCHART));
            chartPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Chart_MenuItem_TVMode1", IQClient.CHART_ID,
                                                       SCREENOPTION_CHART_TVMODE1));
            chartPopupMenu.addMenu(this.createMenuItem("IQMenuBar.Chart_MenuItem_TVMode2", IQClient.TV_MODE_2_ID,
                                                       SCREENOPTION_CHART_TVMODE2));
            
            menuVector.add(this.createMenu("IQMenuBar.ChartMenu", chartPopupMenu, false, IQClient.CHART_ID));
        } else {
            menuVector.add(this.createMenu("IQMenuBar.ChartMenu", null, true, IQClient.CHART_ID));
        }
        
        // menuVector.add(this.createMenu("IQMenuBar.ProsticksMenu", prosticksPopupMenu, false, null));

        //Add for 7.8 Chart Genie
        if (AccessRightController.getInstance().isChartGenieRT()) {
            menuVector.add(this.createMenu("IQMenuBar.ChartGenieMenu", null, true, IQClient.CHART_GENIE_RT_ID));
        } else if (AccessRightController.getInstance().isChartGenieDL()) {
            menuVector.add(this.createMenu("IQMenuBar.ChartGenieMenu", null, true, IQClient.CHART_GENIE_DL_ID));
        }
        
        menuVector.add(this.createSeparator());
        menuVector.add(this.createMenu("IQMenuBar.CompanyInfoMenu", null, true, IQClient.COMPANY_INFO_ID));
        menuVector.add(this.createMenu("IQMenuBar.IPOMenu", null, true, IQClient.IPO_ID));
        menuVector.add(this.createMenu("IQMenuBar.ToolsMenu", toolsPopupMenu, false, null));

        if (IQClient.disclaimerMenu) {

            menuVector.add(this.createMenu("IQMenuBar.DisclaimerMenu", null, false, IQClient.DISCLAIMER_ID));

        } else {
            menuVector.add(this.createMenu("IQMenuBar.SetupMenu", null, false, IQClient.SETUP_ID));
        }
        
        double[] rowSize = null;
        // Add for 7.8 Chart Genie
		// Remove PS menu
        if (AccessRightController.getInstance().isChartGenie()) {
            rowSize = new double[21]; // for Add Chart Genie
            for (int i = 0; i < rowSize.length; i++) {
                if ((i == 5) || (i == 12) || (i == 17 - 1)) { // for Add Chart Genie
                    rowSize[i] = TableLayout.FILL;
                } else {
                    rowSize[i] = 26 / 505D; // for Add Chart Genie
                }
            }
        } else {
            rowSize = new double[20];
            for (int i = 0; i < rowSize.length; i++) {
                if ((i == 5) || (i == 12) || (i == 16 - 1)) {
                    rowSize[i] = TableLayout.FILL;
                } else {
                    rowSize[i] = 26 / 480D;
                }
            }
        }
        
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, rowSize }));
        this.setOpaque(false);
        for (int i = 0; i < menuVector.size(); i++) {
            this.add(menuVector.get(i), "0 " + i);
        }

        this.setText();
    }

    private IQMenuItem createMenuItem(String text, Integer funcViewID) {
        return createMenuItem(text, funcViewID, null);
    }

    private IQMenuItem createMenuItem(String text, Integer funcViewID, Object screenOption,
            boolean pareentMenuhasAccessRight) {
        IQMenuItem menuItem = new IQMenuItem(text);
        menuItemVector.add(menuItem);
        menuItem.setName(text);
        menuItem.addMouseListener(menuItemListener);
        menuItem.setIcon(subMenuTransparentIcon);
        menuItem.setVerticalAlignment(SwingConstants.CENTER);

        menuItem.setFuncViewID(funcViewID);
        menuItem.setScreenOption(screenOption);

        if (!IQClient.getInstance().getAccessRightController().isPermitted(funcViewID) || !pareentMenuhasAccessRight) {
            menuItem.setEnabled(false);
            menuItem.setForeground(Color.LIGHT_GRAY);
            menuItem.setToolTipText(noAccessRightMessage);
        }

        return menuItem;
    }

    private IQMenuItem createMenuItem(String text, Integer funcViewID, Object screenOption) {
        return createMenuItem(text, funcViewID, screenOption, true);
    }

    private IQMenu createMenu(String text, IQPopupMenu popupMenu, boolean isPopup, Integer funcViewID) {
        return createMenu(text, popupMenu, isPopup, funcViewID, null);
    }

    private IQMenu createMenu(String text, IQPopupMenu popupMenu, boolean isPopup, Integer funcViewID,
            Object screenOption) {
        IQMenu menu = new IQMenu(text);
        menu.setName(text);
        menu.addMouseListener(menuListener);

        if (popupMenu != null) {
            popupMenuVector.add(popupMenu);
            menu.setNormalArrowIcon(subMenuIcon);
            menu.setHighlightArrowIcon(subMenuHighlightIcon);
            menu.setSelected(false);
            menu.setIconTextGap(2);
            menu.setPopupMenu(popupMenu);
            popupMenu.setParentMenu(menu);
            popupMenu.configHighlightMenu(highlightMenuMap);
        } else {
            highlightMenuMap.put(funcViewID, menu);
        }

        //System.err.println("text="+text);
        if (text.equalsIgnoreCase("IQMenuBar.ChartGenieMenu")) {
            //System.err.println("enter chart genie create menu");
            menu.setText("");
            menu.setName("");
            menu.setIconTextGap(3);
            menu.setToolTipText("NEW");
            menu.setBaseIcon(ResManager.getIcon(StaticConst.ICON_FULL_CHARTGENIE));
        }

        
        menu.setPopup(isPopup);
        menu.setFuncViewID(funcViewID);
        menu.setScreenOption(screenOption);

        if ((popupMenu == null) && (!IQClient.getInstance().getAccessRightController().isPermitted(funcViewID))) {
            menu.setEnabled(false);
            menu.setForeground(Color.LIGHT_GRAY);
            menu.setToolTipText(noAccessRightMessage);
        }
        return menu;
    }

    private IQSeparator createSeparator() {
        IQSeparator separator = new IQSeparator(separatorIcon);
        separator.setBaseSize(100, 18);
        separatorVector.add(separator);
        return separator;
    }

    public void setColor() {
        normalFgColor = ResManager.getColor("IQMenuBar.UnselectedMenuFgColor");
        if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
            normalAShareFgColor = ResManager.getColor("IQMenuBar.UnselectedAShareMenuFgColor");
        } else {
            normalAShareFgColor = Color.GRAY;
        }
        mouseOverFgColor = ResManager.getColor("IQMenuBar.MouseOverMenuFgColor");
        selectedFgColor = ResManager.getColor("IQMenuBar.SelectedMenuFgColor");
        diableFgColor = ResManager.getColor("IQMenuBar.DisableMenuFgColor");
        popupMenuBgColor = ResManager.getColor("IQMenuBar.PopupMenBgColor");
        bgImageIcon = ResManager.getIcon(StaticConst.ICON_HIGHLIGHT_MENU);
        separatorIcon = ResManager.getIcon(StaticConst.ICON_MENU_SEPARATOR);

        if ((menuVector != null) && (menuVector.size() > 0)) {
            Object obj = null;
            IQMenu menu = null;
            Color fgColor = normalFgColor;
            for (int i = 0; i < menuVector.size(); i++) {
                obj = menuVector.get(i);
                if (obj instanceof IQMenu) {
                    menu = (IQMenu) obj;
                    fgColor = (obj == menuListener.getCurrSelectedMenu()) ? selectedFgColor : normalFgColor;
                    fgColor = (!menu.isEnabled()) ? diableFgColor : fgColor;
                    if (menu.getName().equals(ASHARE_MENU_NAME)) {
                        fgColor = (!menu.isEnabled()) ? diableFgColor : normalAShareFgColor;
                    }
                    menu.setForeground(fgColor);
                    menu.setBgImageIcon(bgImageIcon);

                }
            }
        }

        if (SZ_Menu != null) {
            IQTextMenu textMenu = SZ_Menu;
            Color fgColor = normalFgColor;
            fgColor = (!textMenu.isEnabled()) ? diableFgColor : fgColor;
            textMenu.setForeground(fgColor);
            textMenu.setBgColor(popupMenuBgColor);
        }

        if (SH_Menu != null) {
            IQTextMenu textMenu = SH_Menu;
            Color fgColor = normalFgColor;
            fgColor = (!textMenu.isEnabled()) ? diableFgColor : fgColor;
            textMenu.setForeground(fgColor);
            textMenu.setBgColor(popupMenuBgColor);
        }

        if (otherMenu != null) {
            IQTextMenu textMenu = otherMenu;
            Color fgColor = normalFgColor;
            fgColor = (!textMenu.isEnabled()) ? diableFgColor : fgColor;
            textMenu.setForeground(fgColor);
            textMenu.setBgColor(popupMenuBgColor);
        }

        if ((menuItemVector != null) && (menuItemVector.size() > 0)) {
            Object obj = null;
            IQMenuItem menuItem = null;
            Color fgColor = normalFgColor;
            for (int i = 0; i < menuItemVector.size(); i++) {
                obj = menuItemVector.get(i);
                if (obj instanceof IQMenuItem) {
                    menuItem = (IQMenuItem) obj;
                    fgColor = (obj == menuListener.getCurrSelectedMenu()) ? selectedFgColor : normalFgColor;
                    fgColor = (!menuItem.isEnabled()) ? diableFgColor : fgColor;
                    menuItem.setForeground(fgColor);
                }
            }
        }

        if ((popupMenuVector != null) && (popupMenuVector.size() > 0)) {
            IQPopupMenu popMenu = null;
            for (int i = 0; i < popupMenuVector.size(); i++) {
                popMenu = popupMenuVector.get(i);
                popMenu.setBackground(popupMenuBgColor);
                popMenu.setColor();
            }
        }

        if (mutiQuotePopupMenu != null) {
            mutiQuotePopupMenu.setColor();
        }

        if ((separatorVector != null) && (separatorVector.size() > 0)) {
            IQSeparator separator = null;
            for (int i = 0; i < separatorVector.size(); i++) {
                separator = separatorVector.get(i);
                separator.setBgImageIcon(separatorIcon);
            }
        }
    }

    public void setFont() {
        Font menuFont = ResManager.getFont("MenuFont");
        if ((menuVector != null) && (menuVector.size() > 0)) {
            Object obj = null;
            IQMenu menu = null;
            for (int i = 0; i < menuVector.size(); i++) {
                obj = menuVector.get(i);
                if (obj instanceof IQMenu) {
                    menu = (IQMenu) obj;
                    menu.setBaseFont(menuFont);
                }
            }
        }

        if ((menuItemVector != null) && (menuItemVector.size() > 0)) {
            Object obj = null;
            IQMenuItem menuItem = null;
            for (int i = 0; i < menuItemVector.size(); i++) {
                obj = menuItemVector.get(i);
                if (obj instanceof IQMenuItem) {
                    menuItem = (IQMenuItem) obj;
                    menuItem.setBaseFont(menuFont);
                }
            }
        }

        if (mutiQuotePopupMenu != null) {
            mutiQuotePopupMenu.setFont();
        }
    }

    public void setText() {
        noAccessRightMessage = ResManager.getText("IQMenuBar.noAccessRightMessage");
        if ((menuVector != null) && (menuVector.size() > 0)) {
            Object obj = null;
            IQMenu menu = null;
            for (int i = 0; i < menuVector.size(); i++) {
                obj = menuVector.get(i);
                if (obj instanceof IQMenu) {
                    menu = (IQMenu) obj;
                    menu.setText(ResManager.getText(menu.getName()));
                    if (!menu.isEnabled()) {
                        menu.setToolTipText(noAccessRightMessage);
                    }

                    menu.invalidate();
                }
            }
        }

        if ((menuItemVector != null) && (menuItemVector.size() > 0)) {
            Object obj = null;
            IQMenuItem menuItem = null;
            for (int i = 0; i < menuItemVector.size(); i++) {
                obj = menuItemVector.get(i);
                if (obj instanceof IQMenuItem) {
                    menuItem = (IQMenuItem) obj;
                    menuItem.setText(ResManager.getText(menuItem.getName()));
                    if (!menuItem.isEnabled()) {
                        menuItem.setToolTipText(noAccessRightMessage);

                        // Added by Rocky for 3-layer sub menu.
                        if ((menuItem.getParent() instanceof IQTextMenu)) {
                            IQTextMenu textmenu = (IQTextMenu) menuItem.getParent();
                            if (textmenu.isHasSubMenu()) {
                                menuItem.setToolTipText(null);
                            }
                        }
                    }

                    menuItem.invalidate();
                }
            }
        }

        if (mutiQuotePopupMenu != null) {
            mutiQuotePopupMenu.setText();
        }
    }

    public void setHighlightMenu(Integer functionViewID) {
        IQMenu menu = highlightMenuMap.get(functionViewID);
        if (menu != null) {
            if (currSelectedMenu != null) {
                currSelectedMenu.setSelected(false);
                Color menuFgColor = normalFgColor;
                if (currSelectedMenu.getName().equals(ASHARE_MENU_NAME)) {
                    menuFgColor = normalAShareFgColor;
                }
                currSelectedMenu.setForeground(menuFgColor);
            }
            menu.setSelected(true);
            menu.setForeground(selectedFgColor);
            currSelectedMenu = menu;

            return;
        }

    }

    public boolean isHighlightMenu(Integer functionViewID) {
        IQMenu menu = highlightMenuMap.get(functionViewID);
        if (currSelectedMenu == menu && menu.isSelected()) {
            return true;
        } else {
            return false;
        }
    }

    class MenuListener extends MouseAdapter {
        public IQMenu getCurrSelectedMenu() {
            return currSelectedMenu;
        }

        public void setCurrSelectedMenu(IQMenu menu) {
            currSelectedMenu = menu;
        }

        @Override
        public void mousePressed(MouseEvent e) {
            Object obj = e.getSource();
            if (obj instanceof IQMenu) {
                IQMenu menu = (IQMenu) obj;
                if (menu.isEnabled()) {
                    if (!menu.isPopup()) {
                        if (menu.getPopupMenu() != null) {
                            menu.getPopupMenu().show(menu, menu.getWidth(), 0);
                            CommonMenuPanel.this.setText();
                        } else {
                            Integer funcViewID = menu.getFuncViewID();
                            if (isHighlightMenu(funcViewID)) {
                                return;
                            }
                            if (funcViewID != null) {
                                Object screenOption = menu.getScreenOption();
                                Map map = IQController.putOption(funcViewID, screenOption);
                                map.put(StaticConst.SCREENPARAM_FROMTYPE, StaticConst.FROMTYPE_SHARE_MKT);

                                FunctionView functionView = IQController.getInstance().getFunctionViewMap()
                                        .get(funcViewID);

                                if (functionView != null && functionView instanceof SectorScreen) {
                                    SectorScreen sectorScreen = (SectorScreen) functionView;
                                    if (sectorScreen.getActivePanel().isActive()) {
                                        if (screenOption == SCREENOPTION_SECTOR_TOP50
                                                && sectorScreen.getActivePanel() == sectorScreen.getTopFiftySecPanel()) {
                                            map.put(StaticConst.SCREENPARAM_NO_CHANGE, StaticConst.NO_REFRESH);
                                        }
                                    }
                                }
                                IQController.getInstance().userPressedMenuitem(funcViewID, map);
                            }
                        }
                    } else {
                        Integer funcViewID = menu.getFuncViewID();
                        if (funcViewID != null) {
                            Object screenOption = menu.getScreenOption();
                            Map<Object, Object> map = IQController.getInstance().getParamMap(funcViewID);
                            map.clear();
                            map.put(SCREENPARAM_OPTION, screenOption);
                            IQClient.getInstance().getIqController().userPressedMenuitem(funcViewID, map);
                        }
                    }
                }
            }
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            Object obj = e.getSource();
            IQMenu menu = null;
            if ((obj instanceof IQMenu) && (obj != currSelectedMenu)) {
                menu = (IQMenu) obj;
                if (menu.isEnabled()) {
                    menu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    menu.setForeground(mouseOverFgColor);

                } else {
                    menu.setToolTipText(ResManager.getText("IQMenuBar.noAccessRightMessage"));
                }
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {
            Object obj = e.getSource();
            IQMenu menu = null;
            if ((obj instanceof IQMenu) && (obj != currSelectedMenu)) {
                menu = (IQMenu) obj;
                if (menu.isEnabled()) {
                    menu.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                    Color fgColor = normalFgColor;
                    if (menu.getName().equals(ASHARE_MENU_NAME)) {
                        fgColor = normalAShareFgColor;
                    }
                    menu.setForeground(fgColor);
                }
            }
        }
    }

    private class MenuItemListener extends MouseAdapter {
        public IQMenuItem getCurrSelectedMenuItem() {
            return currSelectedMenuItem;
        }

        @Override
        public void mousePressed(MouseEvent e) {
            Object obj = e.getSource();
            if (obj instanceof IQMenuItem) {
                IQMenuItem menuItem = (IQMenuItem) obj;
                if (menuItem.isEnabled()) {
                    Integer funcViewID = menuItem.getFuncViewID();
                    if (funcViewID != null) {
                        if (currSelectedMenuItem != null) {
                            currSelectedMenuItem.setForeground(normalFgColor);
                        }
                        currSelectedMenuItem = menuItem;
                        menuItem.setForeground(mouseOverFgColor);
                        Object screenOption = menuItem.getScreenOption();

                        Map map = IQController.putOption(funcViewID, screenOption);
                        map.put(StaticConst.SCREENPARAM_FROMTYPE, StaticConst.FROMTYPE_SHARE_MKT);

                        // add by silva 2015-08-03
                        SectorUtil.getInstance().addChangeFlagToMap(map, funcViewID, screenOption);

                        IQController.getInstance().userPressedMenuitem(funcViewID, map);

                        if (menuItem.getPopupMenu() != null) {
                            menuItem.getPopupMenu().setVisible(false);
                        }
                        menuItem.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                    }
                }
            }
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            Object obj = e.getSource();
            IQMenuItem menuItem = null;
            if ((obj instanceof IQMenuItem) && (obj != currSelectedMenuItem)) {
                menuItem = (IQMenuItem) obj;
                if (menuItem.isEnabled()) {
                    menuItem.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    menuItem.setForeground(mouseOverFgColor);
                }
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {
            Object obj = e.getSource();
            IQMenuItem menuItem = null;
            if ((obj instanceof IQMenuItem) && (obj != currSelectedMenuItem)) {
                menuItem = (IQMenuItem) obj;
                if (menuItem.isEnabled()) {
                    menuItem.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                    menuItem.setForeground(normalFgColor);
                }
            }
        }
    }
}
