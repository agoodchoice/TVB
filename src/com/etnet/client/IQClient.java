package com.etnet.client;

import info.clearthought.layout.TableLayout;

import java.applet.Applet;
import java.awt.AWTException;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.KeyboardFocusManager;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.io.StringReader;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JApplet;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

import org.xml.sax.InputSource;

import com.etnet.actions.PerformanceController;
import com.etnet.commandcontroller.CommandController;
import com.etnet.commandcontroller.QuoteCommand;
import com.etnet.listener.ListenerController;
import com.etnet.network.http.HTTPConnectController;
import com.etnet.network.http.xmlparser.AccessRightXMLDecoder;
import com.etnet.network.tcp.TCPConnectController;
import com.etnet.newsscreen.NewsScreen;
import com.etnet.processor.ProcessorController;
import com.etnet.storage.StructFormatter;
import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.ui.MainWindow;
import com.etnet.ui.MediumWindow;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.companyInfo.ShHkCompanyInfoScreen;
import com.etnet.ui.ashare.sector.screen.ShHkSectorScreen;
import com.etnet.ui.ashare.singlequote.screen.ShHkQuoteScreen;
import com.etnet.ui.ashare.translog.screen.ShHkTranslogScreen;
import com.etnet.ui.broker.BrokerTransAnalysisScreen;
import com.etnet.ui.broker.brokerlist.BrokerListScreen;
import com.etnet.ui.broker.brokermonitor.BrokerMonitorScreen;
import com.etnet.ui.chart.IQChartScreen;
import com.etnet.ui.chart.tvchart.TVChartScreen;
import com.etnet.ui.comm.FunctionView;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.compinfo.CompinfoScreen;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.disclaimer.DisclaimerScreen;
import com.etnet.ui.formatter.Util;
import com.etnet.ui.futures.futurespricedepth.FuturesPriceDepthScreen;
import com.etnet.ui.futures.futuresquotation.DualFuturesQuotationScreen;
import com.etnet.ui.futures.futuresquotation.FuturesQuotationScreen;
import com.etnet.ui.futures.options.OptionsScreen;
import com.etnet.ui.jsUtil.JSHandler;
import com.etnet.ui.limitalarm.report.LimitAlarmReportScreen;
import com.etnet.ui.marketoverview.MktOverviewScreen;
import com.etnet.ui.memo.MemoScreen;
import com.etnet.ui.miq.dualquote.MiqDQScreen;
import com.etnet.ui.miq.medfutures.futuresquotation.MiqFuturesScreen;
import com.etnet.ui.miq.medmarketoverview.MiqMktOverviewScreen;
import com.etnet.ui.miq.medmemo.MiqMemoScreen;
import com.etnet.ui.miq.medmultiquote.MiqMQScreen;
import com.etnet.ui.miq.medportfolio.defaultscreen.MiqPortfolioScreen;
import com.etnet.ui.miq.medsinglequote.MedSingleQuoteScreen;
import com.etnet.ui.miq.medwarrcbbc.monitorlist.MedMonitorListScreen;
import com.etnet.ui.miq.options.MedOptionsScreen;
import com.etnet.ui.miq.topranking.MiqTopRankingScreen;
import com.etnet.ui.miq.transummary.MiqTranSummaryScreen;
import com.etnet.ui.miq.turnover.MedTurnoverScreen;
import com.etnet.ui.monitorlist.MonitorListScreen;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.mutiquote.PluginScreenFactory;
import com.etnet.ui.mutiquote.temp.ChartScreen;
import com.etnet.ui.popup.UserLoginDialog;
import com.etnet.ui.portfolio.defaultscreen.PortfolioScreen;
import com.etnet.ui.sector.SectorScreen;
import com.etnet.ui.securitylist.SecurityListScreen;
import com.etnet.ui.setup.SetupScreen;
import com.etnet.ui.singlequote.SingleQuoteScreen;
import com.etnet.ui.translog.TranslogScreen;
import com.etnet.ui.turnover.TurnoverScreen;
import com.etnet.utilities.Disclaimers;
import com.etnet.utilities.LoadConfig;
import com.etnet.utilities.LogWriter;

/**
 * Start the IQClient, init controllers
 * 
 * @classname : TCPConnectController.java
 * @author : Chris
 * @version :
 * @date : 2009-11-15
 */

public class IQClient extends JApplet {

    public static int H_INSET_WIDTH = 8;
    public static int V_INSET_HEIGHT = 34;

    //    public static int IQCLIENT_WIDTH = -1;
    //    public static int IQCLIENT_HEIGHT = -1;

    public static int IQCLIENT_STANDARD_WIDTH = 990;
    public static int IQCLIENT_STANDARD_HEIGHT = 690;

    /* function view ID */
    public static final Integer MKT_OVERVIEW_ID = new Integer(537);
    public static final Integer SINGLE_QUOTE_ID = new Integer(500);
    public static final Integer MUTI_QUOTE_ID = new Integer(502);
    public static final Integer WAR_CBBC_MONITORING_ID = new Integer(507);
    public static final Integer WAR_CBBC_TURNOVER_ID = new Integer(545);
    public static final Integer WAR_CBBC_MEMO_ID = new Integer(546);
    public static final Integer FUTURE_ID = new Integer(503);
    public static final Integer DUAL_FUTURE_ID = new Integer(504);
    public static final Integer FUTURE_PRICE_DEPTH_ID = new Integer(505);
    public static final Integer OPTION_INDEX_ID = new Integer(506);
    public static final Integer OPTION_STOCK_ID = new Integer(540);
    public static final Integer TRANSACTION_ID = new Integer(509);
    public static final Integer SECTOR_ID = new Integer(510);
    public static final Integer SECTOR_ID2 = new Integer(5102);
    public static final Integer ETF_ID = new Integer(544);
    public static final Integer BROKER_LIST_ID = new Integer(547);
    public static final Integer BROKER_MONITORING_ID = new Integer(512);
    public static final Integer BROKER_TRANSACTION_ID = new Integer(548);
    public static final Integer PORTFOLIO_ID = new Integer(511);
    public static final Integer NEWS_ID = new Integer(516);
    public static final Integer CHART_ID = new Integer(513);
    
    public static final Integer PROSTICKS_CHART_BASE_ID = new Integer(514);
    public static final Integer PROSTICKS_CHART_ADVANCE_ID = new Integer(515);
    
    public static final Integer COMPANY_INFO_ID = new Integer(521);
    public static final Integer SECURITY_LIST_ID = new Integer(525);
    public static final Integer LIMIT_ALARM_REPORT_ID = new Integer(536);
    public static final Integer CS_Notice_Board_ID = new Integer(549);
    public static final Integer STOCK_SCREENER_ID = new Integer(527);
    
    public static final Integer WARRANT_SCREENER_ID = new Integer(539);
    
    public static final Integer PATTER_SEEKER_ID = new Integer(528);
    public static final Integer TREND_BREAKER_ID = new Integer(529);
    public static final Integer TRADE_DISTRIBUTION_ID = new Integer(530);
    public static final Integer BACK_TESTING_ID = new Integer(531);
    public static final Integer DATA_DOWNLOAD_ID = new Integer(532);
    public static final Integer CBBC_SCREENER_ID = new Integer(541);
    public static final Integer BESTPICK_SCREENER_ID = new Integer(561);
    public static final Integer RANGE_FINDER_ID = new Integer(562);
    
    public static final Integer PROSTICKS_ICHIMOKU_ID = new Integer(538);
    
    public static final Integer IPO_ID = new Integer(524);
    public static final Integer COMPINFO_ID = new Integer(560);
    public static final String POPUP_PERMISSION = "550";

    // no access right control
    public static final Integer MAIN_WINDOW_ID = new Integer(1000);
    public static final Integer SETUP_ID = new Integer(1001);
    public static final Integer URL_ID = new Integer(1002);
    public static final Integer ASHARES_CONNECT_EDUCATE_ID = new Integer(1003);
    public static final Integer POPUP_ID = new Integer(1004);
    public static final Integer DISCLAIMER_ID = new Integer(1005);
    public static final Integer CHINA_INDEX_ONLINE = new Integer(1006);

    public static final Integer SYSTEM_ID = new Integer(2013);

    // Mod_ID ="519" --> request to Http server , and then below screen id will be retrieved.
    public static final Integer SH_ASHARES_COMM_ID = new Integer(563); // SQ of SH
    public static final Integer SH_ASHARES_QUOTE_ID = new Integer(564);
    public static final Integer SH_ASHARES_TRANS_ID = new Integer(565);
    public static final Integer SH_ASHARES_SECTORE_ID = new Integer(566);
    public static final Integer SH_ASHARES_COMP_INFO_ID = new Integer(567);
    public static final Integer SH_ASHARES_SECURITY_LIST_ID = new Integer(568);

    // public static final Integer SH_ASHARES_SECTORE_COMMON_ID = new Integer(1566);
    // public static final Integer SZ_ASHARES_SECTORE_COMMON_ID = new Integer(1666);
    // Mod_ID ="521" --> request to Http server , and then below screen id will be retrieved.
    // add new SZ AShare screen's function view ID which only for check SZ Access right usage:
    // (need all below item ID when MOD_ID=521)

    public static final Integer SZ_ASHARES_COMM_ID = new Integer(663);
    public static final Integer SZ_ASHARES_QUOTE_ID = new Integer(664);
    public static final Integer SZ_ASHARES_TRANS_ID = new Integer(665);
    public static final Integer SZ_ASHARES_SECTORE_ID = new Integer(666);
    public static final Integer SZ_ASHARES_COMP_INFO_ID = new Integer(667);
    public static final Integer SZ_ASHARES_SECURITY_LIST_ID = new Integer(668);

    public static final Integer TVB_CHART_ID = new Integer(571);
    public static final Integer TV_MODE_1_ID = new Integer(572);
    public static final Integer TV_MODE_2_ID = new Integer(573);
    
    // so final is   576 for TV3 chart,   confirmed in front of Andrew/Joe face.
    public static final Integer TV_MODE_3_ID = new Integer(576);
    
    public static final Integer CHART_GENIE_RT_ID = new Integer(574);            //IQ7.8 add Chart Genie Real-time
    public static final Integer CHART_GENIE_DL_ID = new Integer(575);            //IQ7.8 add Chart Genie Delay

    public static String ip = ResManager.getInstance().getSystemCfg("SS_IP");
    public static String port = ResManager.getInstance().getSystemCfg("SS_Port");
    public static String TOKEN = "testconnect";
    // public static String TOKENEN;
    public static String httpIP;

    public static String hIP = ResManager.getInstance().getSystemCfg("HS_IP");
    public static String hPort = ResManager.getInstance().getSystemCfg("HS_Port");

    private static SimpleDateFormat sfd4Date = new SimpleDateFormat("[HH:mm:ss.SSS]");

    public static String USER;
    public static String PASS;
    public static String NEEDLOG;
    public static String NEEDPROXY;
    /** The map is for special fields which mapping to more than one struct */
    public static Map<String, String[]> specialFieldMap;
    /** The map is for inverse special fields */
    public static Map<String, String[]> inverseSpecialFieldMap;

    /** C1 - 34S2, 38S2 */
    public static Map<String, List<String>> tiMap;
    /** The map records the formatters for which fieldID */
    public static Map<String, String[]> formatterMap;
    /** The map records the info for writing log */
    public static Map<String, String> logMap;
    /**
     * The map records the info for each industry 0001
     */
    public static Map<String, String[]> industryMap;
    /** The map records the codes for each industry */
    public static Map<String, List<String>> industryCodeMap;
    /** The map records the industry for the code */
    public static Map<String, String> codeIndustryMap;
    /**
     * The map records the ahshare relationship key : HCode value : {ARealCode, ADisplayCode}
     */
    public static Map<String, String[]> aHShareMap;

    public static boolean startFromApplet = true;
    public static String[] modIDs;
    public static String swap;
    public static String defStockCode;
    public static String defColorSchema;
    public static String url;
    public static int defLanguage = ResManager.TC;
    public static int defUpdateInd = ResManager.UPD_IND_ON;
    public static int defAlarmWay = ResManager.ALARM_INSIDE;
    public static String enableBringBrokerPrice = "false";// true, false, allowPanel
    public static String userid;
    public static String region;
    public static String connect;

    public static int miqMenuBarAlign = SwingConstants.LEFT;
    public static boolean allowGeneralSetup;

    public static boolean FID_LOG = true;
    /** Control the screens in the MainWindow */
    IQController iqController;
    /** Control the commander to send command */
    public static CommandController commandController = null;
    /** Control different processors to process data */
    ProcessorController processorController;
    /** Control the tcp connection and TCPSender & TCPReiceiver */
    TCPConnectController tcpConnectController;
    /** Control the http connection */
    HTTPConnectController httpConnectController;
    /** Receiver data from processors, and update screen */
    ListenerController listenerController;
    /** Maintain the storage of the cache */
    IQStorageController iqStorageController;

    private static String HTTPSERVICE_PATH = "iqservice/jsp/IQ_App";
    private static String HTTPSERVICE_FILE = "ReqManager.jsp";

    private static final String APP_TITLE = "ETNet IQ Streaming";
    public static String APP_VERSION = ResManager.getInstance().getSystemCfg("AppName")
            + ResManager.getInstance().getSystemCfg("AppVersion");
    // public static String SUB_VERSION = ResManager.getInstance().getSystemCfg("SubVersion");
    public static String VERDATE = ResManager.getInstance().getSystemCfg("VerDate");
    public static String VERSION_INFO = APP_VERSION + " " + VERDATE;

    public static final int WIDTH = 990;
    public static final int HEIGHT = 690;

    public static final java.util.TimeZone timeZone_GMT8;
    static {
        java.util.TimeZone tmpZone = null;
        try {
            tmpZone = java.util.TimeZone.getTimeZone("GMT+08:00");
        } catch (Exception e) {
        }
        timeZone_GMT8 = tmpZone;
        java.util.TimeZone.setDefault(timeZone_GMT8);
    }

    public static final java.util.TimeZone timeZone_GMT0;
    static {
        java.util.TimeZone tmpZone0 = null;
        try {
            tmpZone0 = java.util.TimeZone.getTimeZone("GMT+00:00");
        } catch (Exception e) {
        }
        timeZone_GMT0 = tmpZone0;

    }
	    
    private AccessRightController accessRightController;
    private Map<Integer, FunctionView> functionViewMap = new HashMap<Integer, FunctionView>();
    private MainWindow mainWindow;

    /** ************************************************************************ */
    public static final Dimension FIQ_DEFAULT_SIZE = new Dimension(990, 690);
    public static final Dimension MIQ_DEFAULT_SIZE = new Dimension(600, 350);
    // public static boolean startFromMIQ = false;
    public static boolean startFromMIQ = true;
    public final static int MIQ_MODE = 0;
    public final static int FIQ_MODE = 1;

    public static boolean needPopFIQ = true;

    public static boolean needLotsize = false;
    public static boolean isHsbcNewsFilter = false;
    public static boolean isHsbcBgImage = false;
    public static boolean disclaimerMenu = false;

    public static boolean isSocksProxy = false;

    public static final Integer MED_MKT_OVERVIEW_ID = new Integer(2537);// {MKT_OVERVIEW_ID;}
    public static final Integer MED_SINGLE_QUOTE_ID = new Integer(2500);// {SINGLE_QUOTE_ID}
    public static final Integer MED_DUAL_QUOTE_ID = new Integer(25021);// {MUTI_QUOTE_ID}
    public static final Integer MED_MUTI_QUOTE_ID = new Integer(25022);
    public static final Integer MED_TRANSACTION_ID = new Integer(2509);// {TRANSACTION_ID}
    public static final Integer MED_TOP_RANKING_ID = new Integer(2006);// {SECTOR_ID}
    public static final Integer MED_PORTFOLIO_ID = new Integer(2511);// {PORTFOLIO_ID}
    public static final Integer MED_FUTURE_ID = new Integer(2503);// {FUTURE_ID}
    public static final Integer MED_WARRANT_MONITOR_LIST = new Integer(2507);// {WAR_CBBC_MONITORING_ID}
    public static final Integer MED_WARRANT_MEMO_ID = new Integer(2546);// {WAR_CBBC_MEMO_ID}
    public static final Integer MED_OPTION_ID = new Integer(2506);// {OPTION_INDEX_ID}
    public static final Integer MED_WAR_CBBC_ID = new Integer(2545);// {WAR_CBBC_TURNOVER_ID}

    private Map<Integer, Integer> MiqFuncID2FiqFucIDMap;

    private MediumWindow mediumWindow;

    // public static final JFrame mainFrame = new JFrame();

    public MediumWindow getMediumWindow() {
        return mediumWindow;
    }

    public void setMediumWindow(MediumWindow mediumWindow) {
        this.mediumWindow = mediumWindow;
    }

    /** ************************************************************************ */

    public MainWindow getMainWindow() {
        return mainWindow;
    }

    public void setMainWindow(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
    }

    private static IQClient iqClient;
    public static Frame PARENT_FRAME = null;
    public static JApplet PARENT_APPLET = null;
    private boolean hasInited = false;

    public AccessRightController getAccessRightController() {
        return accessRightController;
    }

    public void setAccessRightController(AccessRightController accessRightController) {
        this.accessRightController = accessRightController;
    }

    public IQController getIqController() {
        return iqController;
    }

    public void setIqController(IQController iqController) {
        this.iqController = iqController;
    }

    public int getMiqMenuBarAlign() {
        return this.miqMenuBarAlign;
    }

    public static void setMiqMenuBarAlign(int align) {
        miqMenuBarAlign = align;
    }

    public static IQClient getInstance() {
        if (iqClient == null) {
            iqClient = new IQClient();
        }
        return iqClient;
    }

    public static boolean isFirstLog = true;
    // static TestPanel testPanel = new TestPanel();
    private static Container container = null;

    public IQClient() {
        super();
        iqClient = this;
        container = this.getParent();
        initMiqFucID2FiqFucIDMap();
        ToolTipManager.sharedInstance().setDismissDelay(1000);
    }

    public static Component getComponent() {
        return (Component) container;
    }

    public static void logoutByMenu() {

        TCPConnectController tConnectController = TCPConnectController.getInstance();
        tConnectController.notifyLogout(TCPConnectController.LOGOUT_BY_MENU);
    }

    private Frame findParentFrame() {
        Frame frame = (Frame) SwingUtilities.getAncestorOfClass(Frame.class, this);
        return frame;
    }

    /** For init connection test */
    public static boolean IS_CONN_TEST = false;
    static boolean isUndecoratedFullScreen = true;
    private ConnectionTestPanel connTestPanel;

    public void initConnectionTestConfig() {
        String isConnTest = null;
        if (startFromApplet) {
            isConnTest = getParameter("testConnect");
        } else {
            isConnTest = ResManager.getInstance().getSystemCfg("testConnect");
        }
        IS_CONN_TEST = Boolean.valueOf(isConnTest);
    }

    public void testConnect() {
        connTestPanel.startTest();
        new Thread() {
            public void run() {
                AccessController.doPrivileged(new PrivilegedAction() {

                    public Object run() {
                        // TODO Auto-generated method stub
                        httpConnectController.initProxyInfo();
                        tcpConnectController.connect();
                        tcpConnectController.clearOldConnection();
                        ConnectionTestPanel.getInstance().setDate();
                        ConnectionTestPanel.getInstance().setJreVersion();
                        ConnectionTestPanel.getInstance().setInfoValue();
                        ConnectionTestPanel.getInstance().enableTestButton(true);
                        JSHandler.callJS(IQClient.getInstance(), "enableTest", new String[] {});
                        return null;
                    }
                });
            }
        }.start();
    }

    /** end */
    public void init() {

    	
        initConnectionTestConfig();
        
        if (IS_CONN_TEST) {
            IQClient.PARENT_APPLET = this;
            commandController = CommandController.getInstance();
            httpConnectController = new HTTPConnectController();
            processorController = new ProcessorController();
            tcpConnectController = TCPConnectController.getInstance();
            processorController.setTCPConnectController(tcpConnectController);
            processorController.initMap();
            listenerController = new ListenerController();
            tcpConnectController.setCommandController(commandController);
            tcpConnectController.setProcessController(processorController);
            tcpConnectController.setHTTPConnectController(httpConnectController);
            tcpConnectController.setIQClient(this);
            tcpConnectController.setListenerController(listenerController);
            if (startFromApplet) {
                IQClient.PARENT_FRAME = findParentFrame();
                IQClient.printFocus("System started from Applet.  \t startFromApp=" + startFromApplet
                        + "\t IQClient.PARENT_FRAME= " + IQClient.PARENT_FRAME);
                Parameters.setApplet(this);
            }
            initConfig();
            this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
            connTestPanel = ConnectionTestPanel.getInstance();
            connTestPanel.initConnTest(iqClient);
            this.getContentPane().add(connTestPanel, "0, 0");
            // NEEDPROXY = ResManager.getInstance().getSystemCfg("NeedProxy");
            hasInited = true;
            JSHandler.callJS(IQClient.getInstance(), "enableTest", new String[] {});
            return;
        }
        Parameters.setCrossPlatformUI();

        // String look = "javax.swing.plaf.metal.MetalLookAndFeel"; // java default
        // try {
        // UIManager.setLookAndFeel(look);
        // } catch (Exception e) {
        // System.out.println("Exception:" + e);
        // }

        IQClient.PARENT_APPLET = this;
        // IQClient.startFromApplet = true;

        if (startFromApplet) {
            IQClient.PARENT_FRAME = findParentFrame();
            IQClient.printFocus("System started from Applet.  \t startFromApp=" + startFromApplet
                    + "\t IQClient.PARENT_FRAME= " + IQClient.PARENT_FRAME);
            Parameters.setApplet(this);
        }

        initConfig();
        IQController.detectRatio();

        // Move/Hide Mouse curcor
        if (Parameters.isHTA_Mode) {
            moveMousePoint();
        }

        iqController = IQController.getInstance();
        iqController.setActiveStock(defStockCode);
        commandController = CommandController.getInstance();
        processorController = new ProcessorController();
        listenerController = new ListenerController();
        tcpConnectController = TCPConnectController.getInstance();
        iqStorageController = IQStorageController.getInstance();
        httpConnectController = new HTTPConnectController();

        tcpConnectController.setProcessController(processorController);
        tcpConnectController.setIQClient(this);
        tcpConnectController.setHTTPConnectController(httpConnectController);

        commandController.setListenerController(listenerController);
        commandController.setTCPConnectController(tcpConnectController);
        commandController.setHTTPConnectController(httpConnectController);
        commandController.setIQStorageController(iqStorageController);

        listenerController.setIQStorageController(iqStorageController);

        processorController.setListenerController(listenerController);
        processorController.setTCPConnectController(tcpConnectController);
        processorController.setIQController(iqController);
        processorController.initMap();
        processorController.setIQStorageController(iqStorageController);
        StructFormatter structFormatter = StructFormatter.getInstance();
        structFormatter.setIQStorageController(iqStorageController);

        accessRightController = AccessRightController.getInstance();
        String[] accessList = getAccessList();
        accessRightController.setAccessRight(accessList);

        DataLoadScreen dataScreen = DataLoadScreen.getInstance();
        dataScreen.setCommandController(commandController);
        dataScreen.setIQStorageController(iqStorageController);
        dataScreen.setTCPConnectController(tcpConnectController);

        CookieManager.readCookies();

        // resetH_Token();
        // resetIP();
        httpConnectController.initProxyInfo();

    	if(!Parameters.isInitLocationDone) {
    		Parameters.initLocation();
    	}
    	
    	Parameters.getDisclaimers();
    	
        tcpConnectController.setListenerController(listenerController);
        tcpConnectController.setCommandController(commandController);
        tcpConnectController.connect();

        if (Parameters.allowSaveSQCode) {
            String codeFromCookie = CookieManager.getValue(StaticConst.COOKIE_SQ_DEFSTOCKCODE);
            if (DataLoadScreen.isValidSecCode(codeFromCookie)) {
                iqController.setActiveStock(codeFromCookie);
            }
        }
        boolean isEDT = SwingUtilities.isEventDispatchThread();
        // System.out.println("isEDT = " + isEDT);
        if (isEDT) {
            createGUI();
        } else {
            try {
                SwingUtilities.invokeAndWait(new Runnable() {
                    public void run() {
                        createGUI();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        hasInited = true;
        
       // Parameters.isprint_focus = true;
        
        if (Parameters.isprint_focus) {
            KeyboardFocusManager kfm = KeyboardFocusManager.getCurrentKeyboardFocusManager();
            kfm.addKeyEventDispatcher(new IQ_KeyEventDispatcher());
            kfm.addPropertyChangeListener(new FocusChangeListener());
        }

        Container topParent = null;
        Container parent = this;
        topParent = parent;
        parent = parent.getParent();
        while (parent != null) {
            topParent = parent;
            parent = parent.getParent();
        }
        topParent.setFocusable(false);
    }

    private void createGUI() {
        TableLayout.setBaseSize(990, 690);
        TableLayout.setMiqBaseSize(600, 350);
        com.etnet.ui.chart.TableLayout.setBaseDimension(800, 600);
        ToolTipManager.sharedInstance().setInitialDelay(0);

        mainWindow = new MainWindow();
        mainWindow.setCommandController(commandController);
        mainWindow.setCodeFieldScreenMap(commandController.getCodeFieldScreenMap());
        iqController.setIqClient(this);
        iqController.setMainWindow(mainWindow);
        iqController.setFunctionViewMap(functionViewMap);
        initKeyBoardFun();
        this.createFunctionView(IQClient.NEWS_ID);
        this.createFunctionView(IQClient.LIMIT_ALARM_REPORT_ID);
        this.createFunctionView(IQClient.SETUP_ID);
        // iqController.setStartFunctionView(IQClient.SINGLE_QUOTE_ID);

        if (IQClient.startFromMIQ) {
            mediumWindow = new MediumWindow();
            mediumWindow.setMenuBarAlign(getMiqMenuBarAlign());
            mediumWindow.setCommandController(commandController);

            iqController.setMediumWindow(mediumWindow);
        }

        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));

        // this.getContentPane().add(mainWindow, "0, 0");
        if (IQClient.startFromMIQ) {
            iqController.setStartFunctionView(IQClient.MED_SINGLE_QUOTE_ID);
            iqController.setIQMode(MIQ_MODE);
            this.getContentPane().add(mediumWindow, "0, 0");
            TableLayout.setMIQ(true);
        } else {
            iqController.setStartFunctionView(IQClient.SINGLE_QUOTE_ID);
            iqController.setIQMode(FIQ_MODE);
            this.getContentPane().add(mainWindow, "0, 0");
            TableLayout.setMIQ(false);
        }
        
        mainWindow.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
            	IQController.calculateEmbedIQRatio();
            }
        });

        // initKeyBoardFun();
        processorController.getHeartBeatProcessor().setHeartBeatTimeListener(mainWindow.getTimeListener());
        // processorController.getHeartBeatProcessor().addHeartBeatTimeListener(
        // LimitAlarmReportScreen.getInstance()
        // .getTimeListener());
    }

    /** --------------- for keyboard test ------------------- */
    private void initKeyBoardFun() {
        // if (PARENT_FRAME != null) {
        //
        // PerformanceController.addScreenPerformance(IQClient.MAIN_WINDOW_ID, mainWindow, PARENT_FRAME);
        // } else if (PARENT_APPLET != null) {
        // PerformanceController.addScreenPerformance(IQClient.MAIN_WINDOW_ID, mainWindow, PARENT_APPLET);
        // }
    }

    /** ---------------- keyboard test end */

    public FunctionView createFunctionView(Integer functionViewID) {
        long beginTime = System.currentTimeMillis();
        Container frame = null;
        if (!accessRightController.isPermitted(functionViewID) && !IQController.isWebFuncView(functionViewID)) {
            return null;
        }

        FunctionView funcView = null;
        if (functionViewMap != null) {
            funcView = functionViewMap.get(functionViewID);
            
            
            if(funcView instanceof TVChartScreen ) {
            	// System.err.println("---funcView.TV=" + funcView.hashCode());	
            }
            
            if(funcView instanceof IQChartScreen ) {
            	// System.err.println("---funcView.chart=" + funcView.hashCode());	
            }
            // funcView = null; // disable this line when release. 
//            if(functionViewID.equals(IQClient.TV_MODE_3_ID) && funcView != null ) {
//            	((Screen) funcView).setActive(false);
//            	funcView.inactive();
//		        JFrame frame_TV = IQController.getFrameToFront(funcView);
//		        if (frame_TV != null && frame_TV.isVisible()) {
//		        	frame_TV.setVisible(false);
//		        }
//		        ((Screen) funcView).destroy();
//            	funcView = null;
//            }
            
            if (funcView != null) {
                return funcView;
            }
        }

        if (functionViewID.equals(IQClient.SH_ASHARES_QUOTE_ID)) {
            ShHkQuoteScreen quoteScreen = new ShHkQuoteScreen(functionViewID);
            quoteScreen.setCommandController(commandController);
            funcView = quoteScreen;
        } else if (functionViewID.equals(IQClient.MKT_OVERVIEW_ID)) {
            MktOverviewScreen mktOverviewScreen = new MktOverviewScreen(functionViewID);
            mktOverviewScreen.setCommandController(commandController);
            funcView = mktOverviewScreen;
        } else if (functionViewID.equals(IQClient.SINGLE_QUOTE_ID)) {
            SingleQuoteScreen singleQuoteScreen = new SingleQuoteScreen(functionViewID);
            singleQuoteScreen.setCommandController(commandController);
            funcView = singleQuoteScreen;
        } else if (functionViewID.equals(IQClient.MUTI_QUOTE_ID)) {
            MutiQuoteScreen mutiQuoteScreen = MutiQuoteScreen.getMutiQuoteScreen();
            PluginScreenFactory.setCommandController(commandController);
            PluginScreenFactory.setMutiQuoteScreen(mutiQuoteScreen);
            funcView = mutiQuoteScreen;
        } else if (functionViewID.equals(IQClient.WAR_CBBC_MONITORING_ID)) {
            MonitorListScreen monitoringLstScreen = new MonitorListScreen(functionViewID);
            monitoringLstScreen.setCommandController(commandController);
            funcView = monitoringLstScreen;
        } else if (functionViewID.equals(IQClient.WAR_CBBC_TURNOVER_ID)) {
            TurnoverScreen turnoverScreen = new TurnoverScreen(functionViewID);
            turnoverScreen.setCommandController(commandController);
            funcView = turnoverScreen;
        } else if (functionViewID.equals(IQClient.WAR_CBBC_MEMO_ID)) {
            MemoScreen memoScreen = new MemoScreen(functionViewID);
            memoScreen.setCommandController(commandController);
            funcView = memoScreen;
        } else if (functionViewID.equals(IQClient.SETUP_ID)) {
            // SetupScreen setupScreen = new SetupScreen(functionViewID);
            SetupScreen setupScreen = SetupScreen.getInstance();
            funcView = setupScreen;
        } else if (functionViewID.equals(IQClient.FUTURE_ID)) {
            FuturesQuotationScreen futuresQuotationScreen = new FuturesQuotationScreen(functionViewID);
            futuresQuotationScreen.setCommandController(commandController);
            funcView = futuresQuotationScreen;
        } else if (functionViewID.equals(IQClient.DUAL_FUTURE_ID)) {
            DualFuturesQuotationScreen dualFuturesQuotationScreen = new DualFuturesQuotationScreen(functionViewID);
            dualFuturesQuotationScreen.setCommandController(commandController);
            funcView = dualFuturesQuotationScreen;
        } else if (functionViewID.equals(IQClient.FUTURE_PRICE_DEPTH_ID)) {
            FuturesPriceDepthScreen futuresPriceDepthScreen = new FuturesPriceDepthScreen(functionViewID);
            futuresPriceDepthScreen.setCommandController(commandController);
            funcView = futuresPriceDepthScreen;
        } else if (functionViewID.equals(IQClient.OPTION_INDEX_ID)) {
            OptionsScreen optionsScreen = new OptionsScreen(functionViewID);
            optionsScreen.setCommandController(commandController);
            funcView = optionsScreen;
        } else if (functionViewID.equals(IQClient.TRANSACTION_ID)) {
            TranslogScreen translogScreen = new TranslogScreen(functionViewID);
            translogScreen.setCommandController(commandController);
            funcView = translogScreen;
        } else if (functionViewID.equals(IQClient.SECTOR_ID)) {
            SectorScreen sectorScreen = new SectorScreen(functionViewID);
            sectorScreen.setCommandController(commandController);
            // PerformanceController.addMainWindowPerformance(sectorScreen);
            // PerformanceController.addScreenPerformance(SECTOR_ID, sectorScreen, sectorScreen.frame);
            frame = sectorScreen.frame;
            funcView = sectorScreen;
        } else if (functionViewID.equals(IQClient.BROKER_LIST_ID)) {
            BrokerListScreen brokerListScreen = new BrokerListScreen(functionViewID);
            brokerListScreen.setCommandController(commandController);
            funcView = brokerListScreen;
        } else if (functionViewID.equals(IQClient.BROKER_MONITORING_ID)) {
            BrokerMonitorScreen brokerMonitorScreen = new BrokerMonitorScreen(functionViewID);
            brokerMonitorScreen.setCommandController(commandController);
            funcView = brokerMonitorScreen;
        } else if (functionViewID.equals(IQClient.BROKER_TRANSACTION_ID)) {
            // IQController.putCode(BROKER_TRANSACTION_ID, null);
            BrokerTransAnalysisScreen brokerTransAnalysisScreen = new BrokerTransAnalysisScreen(functionViewID);
            brokerTransAnalysisScreen.setCommandController(commandController);
            funcView = brokerTransAnalysisScreen;
        } else if (functionViewID.equals(IQClient.PORTFOLIO_ID)) {
            PortfolioScreen portfolioScreen = new PortfolioScreen(functionViewID);
            portfolioScreen.setCommandController(commandController);
            funcView = portfolioScreen;

        } else if (functionViewID.equals(IQClient.NEWS_ID)) {
            NewsScreen newsScreen = new NewsScreen(functionViewID);
            newsScreen.setCommandController(commandController);
            newsScreen.setIQStorageController(iqStorageController);
            // newsScreen.subscribeNews();
            // PerformanceController.addScreenPerformance(NEWS_ID, newsScreen, newsScreen.frame);
            frame = newsScreen.frame;
            funcView = newsScreen;
        } else if (functionViewID.equals(IQClient.CHART_ID)) {
            IQChartScreen chartScreen = new IQChartScreen(functionViewID);
            chartScreen.setCommandController(commandController);
            chartScreen.setIQStorageController(iqStorageController);
            // PerformanceController.addScreenPerformance(CHART_ID, chartScreen, chartScreen.getFrame());
            funcView = chartScreen;
        } else if (functionViewID.equals(IQClient.SECURITY_LIST_ID)) {
            SecurityListScreen secListScreen = new SecurityListScreen(functionViewID);
            secListScreen.setCommandController(commandController);
            funcView = secListScreen;
        } else if (functionViewID.equals(IQClient.LIMIT_ALARM_REPORT_ID)) {
            LimitAlarmReportScreen limitAlarmReportScreen = LimitAlarmReportScreen.getInstance();
            limitAlarmReportScreen.setCommandController(commandController);
            funcView = limitAlarmReportScreen;
        } else if (functionViewID.equals(IQClient.DISCLAIMER_ID)) {
            // SetupScreen setupScreen = SetupScreen.getInstance();
            DisclaimerScreen disclaimerScreen = DisclaimerScreen.createInstance(IQClient.DISCLAIMER_ID);
            funcView = disclaimerScreen;
        } else if (functionViewID.equals(IQClient.COMPINFO_ID)) {
            CompinfoScreen compinfoScreen = new CompinfoScreen(functionViewID);
            compinfoScreen.setCommandController(commandController);
            frame = compinfoScreen.frame;
            funcView = compinfoScreen;
        } else if (functionViewID.equals(IQClient.SH_ASHARES_COMP_INFO_ID)) {
            ShHkCompanyInfoScreen shHkCompanyInfoScreen = new ShHkCompanyInfoScreen(functionViewID);
            shHkCompanyInfoScreen.setCommandController(commandController);
            frame = shHkCompanyInfoScreen.frame;
            funcView = shHkCompanyInfoScreen;
        } else if (functionViewID.equals(IQClient.SH_ASHARES_SECTORE_ID)) {
            ShHkSectorScreen ashareSectorScreen = new ShHkSectorScreen(functionViewID);
            ashareSectorScreen.setCommandController(commandController);
            frame = ashareSectorScreen.frame;
            funcView = ashareSectorScreen;
        } else if (functionViewID.equals(IQClient.SH_ASHARES_TRANS_ID)) {
            ShHkTranslogScreen ashareTranslogScreen = new ShHkTranslogScreen(functionViewID);
            ashareTranslogScreen.setCommandController(commandController);
            funcView = ashareTranslogScreen;
        } else if (functionViewID.equals(IQClient.SH_ASHARES_SECURITY_LIST_ID)) {
            SecurityListScreen secListScreen = new SecurityListScreen(functionViewID);
            secListScreen.setCommandController(commandController);
            funcView = secListScreen;
        }

        else if (functionViewID.equals(IQClient.TV_MODE_2_ID)) {
            TVChartScreen chartScreen2 = new TVChartScreen(functionViewID, Screen.Mode_TV2);
            chartScreen2.setCommandController(commandController);
            funcView = chartScreen2;
        } else if (functionViewID.equals(IQClient.TV_MODE_3_ID)) {
            TVChartScreen chartScreen3 = new TVChartScreen(functionViewID, Screen.Mode_TV3);
            chartScreen3.setCommandController(commandController);
            funcView = chartScreen3;
        }

        /** *************************** MIQ ******************************** */
        else if (functionViewID.equals(IQClient.MED_MKT_OVERVIEW_ID)) {
            MiqMktOverviewScreen miqMktOverviewScreen = new MiqMktOverviewScreen(functionViewID);
            miqMktOverviewScreen.setCommandController(commandController);
            funcView = miqMktOverviewScreen;
        } else if (functionViewID.equals(IQClient.MED_SINGLE_QUOTE_ID)) {
            MedSingleQuoteScreen medSingleQuoteScreen = new MedSingleQuoteScreen(functionViewID);
            medSingleQuoteScreen.setCommandController(commandController);
            funcView = medSingleQuoteScreen;
        } else if (functionViewID.equals(IQClient.MED_DUAL_QUOTE_ID)) {
            // MiqDQScreen miqDQScreen = new MiqDQScreen(functionViewID);
            MiqDQScreen miqDQScreen = MiqDQScreen.getInstance();
            miqDQScreen.setCommandController(commandController);
            funcView = miqDQScreen;
        } else if (functionViewID.equals(IQClient.MED_MUTI_QUOTE_ID)) {
            MiqMQScreen medMultiQuoteScreen = new MiqMQScreen(functionViewID);
            medMultiQuoteScreen.setCommandController(commandController);
            funcView = medMultiQuoteScreen;
        } else if (functionViewID.equals(IQClient.MED_TRANSACTION_ID)) {
            MiqTranSummaryScreen miqTranSummaryScreen = new MiqTranSummaryScreen(functionViewID);
            miqTranSummaryScreen.setCommandController(commandController);
            funcView = miqTranSummaryScreen;
        } else if (functionViewID.equals(IQClient.MED_TOP_RANKING_ID)) {
            MiqTopRankingScreen miqTopRankingScreen = new MiqTopRankingScreen(functionViewID);
            miqTopRankingScreen.setCommandController(commandController);
            funcView = miqTopRankingScreen;
        } else if (functionViewID.equals(IQClient.MED_PORTFOLIO_ID)) {
            MiqPortfolioScreen miqPortfolioScreen = new MiqPortfolioScreen(functionViewID);
            miqPortfolioScreen.setCommandController(commandController);
            funcView = miqPortfolioScreen;
        } else if (functionViewID.equals(IQClient.MED_FUTURE_ID)) {
            MiqFuturesScreen miqFuturesQuotationScreen = new MiqFuturesScreen(functionViewID);
            miqFuturesQuotationScreen.setCommandController(commandController);
            funcView = miqFuturesQuotationScreen;
        } else if (functionViewID.equals(IQClient.MED_WARRANT_MONITOR_LIST)) {
            MedMonitorListScreen medMonitorListScreen = new MedMonitorListScreen(functionViewID);
            medMonitorListScreen.setCommandController(commandController);
            funcView = medMonitorListScreen;
        } else if (functionViewID.equals(IQClient.MED_WARRANT_MEMO_ID)) {
            MiqMemoScreen miqMemoScreen = new MiqMemoScreen(functionViewID);
            miqMemoScreen.setCommandController(commandController);
            funcView = miqMemoScreen;
        } else if (functionViewID.equals(IQClient.MED_OPTION_ID)) {
            MedOptionsScreen miqOptionScreen = new MedOptionsScreen(functionViewID);
            miqOptionScreen.setCommandController(commandController);
            funcView = miqOptionScreen;
        } else if (functionViewID.equals(IQClient.MED_WAR_CBBC_ID)) {
            MedTurnoverScreen miqTurnoverScreen = new MedTurnoverScreen(functionViewID);
            miqTurnoverScreen.setCommandController(commandController);
            funcView = miqTurnoverScreen;
        }

        /** *********************************************************** */

        else if (IQController.isWebFuncView(functionViewID)) {
            funcView = IQController.createWebFuntionView(functionViewID);
        }

        if (funcView != null) {
			// Key place 2. 	
            functionViewMap.put(functionViewID, funcView);
            funcView.setFunctionViewID(functionViewID);
            if (funcView.getFunctionViewType() == FunctionView.POPUP_SCREEN_FUNCTIONVIEW) {
                iqController.addFunctionViewIntoFrame(funcView);
            } else if (funcView.isBelongToFIQ()) {
                mainWindow.addFunctionView(funcView);
            } else {
                if (funcView instanceof Screen) {
                    mediumWindow.addFunctionView(funcView);
                }
            }
        } else {
            System.err.println("Sorry, create function view failure, id = " + functionViewID);
        }

        long endTime = System.currentTimeMillis();
        if (funcView != null) {
            // System.out.println("[Create FunctionView] ID = " + funcView.getFunctionViewID() + ", class = " +
            // funcView.getClass().getSimpleName() + ", time = " + (endTime - beginTime));
        }
        /** Create the performance which will use the frame */
        if (functionViewID.equals(IQClient.SECTOR_ID)) {
            frame = ((SectorScreen) funcView).frame;
            PerformanceController.addScreenPerformance(functionViewID, (SectorScreen) funcView, frame);
        } else if (functionViewID.equals(IQClient.NEWS_ID)) {
            frame = ((NewsScreen) funcView).frame;
            PerformanceController.addScreenPerformance(functionViewID, (NewsScreen) funcView, frame);
        } else if (functionViewID.equals(IQClient.CHART_ID)) {
            frame = ((IQChartScreen) funcView).getFrame();
            PerformanceController.addScreenPerformance(functionViewID, (IQChartScreen) funcView, frame);
        } else if (functionViewID.equals(IQClient.LIMIT_ALARM_REPORT_ID)) {
            frame = ((LimitAlarmReportScreen) funcView).frame;
            PerformanceController.addScreenPerformance(functionViewID, (LimitAlarmReportScreen) funcView, frame);
        } else if (functionViewID.equals(IQClient.COMPINFO_ID)) {
            frame = ((CompinfoScreen) funcView).frame;
            PerformanceController.addScreenPerformance(functionViewID, (CompinfoScreen) funcView, frame);
        } else if (functionViewID.equals(IQClient.SH_ASHARES_COMP_INFO_ID)) {
            frame = ((ShHkCompanyInfoScreen) funcView).frame;
            PerformanceController.addScreenPerformance(functionViewID, (ShHkCompanyInfoScreen) funcView, frame);
        } else if (functionViewID.equals(SH_ASHARES_SECTORE_ID)) {
            frame = ((ShHkSectorScreen) funcView).frame;
            PerformanceController.addScreenPerformance(functionViewID, (ShHkSectorScreen) funcView, frame);
        } else if (funcView instanceof Screen) {
            frame = IQPanel.findParentFrame((Screen) funcView);
            PerformanceController.addScreenPerformance(functionViewID, (Screen) funcView, frame);
        }

        return funcView;
    }

    /** For sector testing */
    public void initTest() {
        initConfig();
        commandController = CommandController.getInstance();
        processorController = new ProcessorController();
        listenerController = new ListenerController();
        tcpConnectController = TCPConnectController.getInstance();
        iqStorageController = IQStorageController.getInstance();
        httpConnectController = new HTTPConnectController();
        tcpConnectController.setIQClient(this);
        tcpConnectController.setProcessController(processorController);
        commandController.setListenerController(listenerController);
        commandController.setTCPConnectController(tcpConnectController);
        commandController.setHTTPConnectController(httpConnectController);
        commandController.setIQStorageController(iqStorageController);
        listenerController.setIQStorageController(iqStorageController);

        processorController.setListenerController(listenerController);
        processorController.setTCPConnectController(tcpConnectController);
        processorController.setIQController(iqController);
        processorController.initMap();

        StructFormatter structFormatter = StructFormatter.getInstance();
        structFormatter.setIQStorageController(iqStorageController);

        DataLoadScreen dataScreen = DataLoadScreen.getInstance();
        dataScreen.setCommandController(commandController);
        dataScreen.setIQStorageController(iqStorageController);
        dataScreen.setTCPConnectController(tcpConnectController);
        resetH_Token();
        resetIP();
        getAccessList();
        tcpConnectController.setListenerController(listenerController);
        tcpConnectController.setCommandController(commandController);
        tcpConnectController.connect();
        // testPanel = new TestPanel();
        // testPanel.setTCPConnectController(tcpConnectController);
        // testPanel.setCommandController(commandController);
    }

    private String[] getAccessList() {
        String[] access = null;
        String urlString = HTTPConnectController.ACCESS_URL;
        if (!startFromApplet) {

            if (modIDs == null || modIDs.length == 0) {
                modIDs = new String[] { "510", "509", "507", "504", "503", "502", "501", "519", "520", "521", "515",
                        "5011",  "524"}; // 524 has added hardcode for TV3 Chart
            }
        }

        //for set 7.8 Chart genie access right as http don't have data when developing
      //  AccessRightController.getInstance().setChartGenie(true);  // equal to set 522, return 573
        
        
        // java.util.List list = java.util.Arrays.asList(modIDs);
        //
        // System.err.println("Access right of modIDs:" + list);

        if (modIDs == null || modIDs.length == 0) {
            return null;
        }

        String postString = "";
        String post = "";
        for (int i = 0; i < modIDs.length; i++) {
            post = modIDs[i];

            postString = postString + HTTPConnectController.MODID + modIDs[i];

        }
        if (postString.length() != 0) {
            postString = postString.substring(1);
        }
        List<String> accessList = httpConnectController.getData(urlString, postString, true);
        String accessString = "";
        java.util.List list = java.util.Arrays.asList(modIDs);
        // System.err.println("Access right of modIDs:" + list);
        // System.err.println("accessList=" + accessList);

        for (int i = 0; i < accessList.size(); i++) {
            accessString = accessString + accessList.get(i);
        }
        AccessRightXMLDecoder accessDecoder = new AccessRightXMLDecoder();
        try {
            accessDecoder.parse(new InputSource(new StringReader(accessString)));
            access = accessDecoder.getItemList();

        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        if (access != null && Arrays.asList(access).contains(POPUP_PERMISSION)) {
            AccessRightController.setPopupPermission(true);
        }
        return access;

    }

    // private String getHTTPServerCompletePath() {
    // httpServerUrl = this.getParameter("url");
    //
    // if (httpServerUrl == null || httpServerUrl.length() <= 0) {
    // httpServerUrl = getCodeBase().toString();
    // return getCodeBase().toString();
    // } else {
    // return httpServerUrl;
    // }
    // }

    public static void setNeedProxy(String needProxy) {
        NEEDPROXY = needProxy;
    }

    public void initConfig() {

        httpIP = "http://" + hIP;
        if (hPort != null && !hPort.trim().equals("")) {
            httpIP = httpIP + ":" + hPort;
        }

        // init app config default
        needPopFIQ = true;
        allowGeneralSetup = true;

        // read config from property file
        String startStyle = ResManager.getInstance().getSystemCfg("UIstyle");
        if (startStyle == null || startStyle.equals("full")) {
            startFromMIQ = false;
        } else if (startStyle.equals("medium")) {
            startFromMIQ = true;
        }
        Parameters.readAppConfigs();

        // read running parameters
        if (!startFromApplet) {
            // USER = LoadConfig.readValue("system.properties", "User");
            USER = ResManager.getInstance().getSystemCfg("User");
            // String dynamicString = "_";
            // try {
            // InetAddress thisIp = InetAddress.getLocalHost();
            // dynamicString += thisIp.getHostAddress();
            // } catch (UnknownHostException e) {
            // // TODO Auto-generated catch block
            // dynamicString += System.currentTimeMillis();
            // e.printStackTrace();
            // }

            // long time = System.currentTimeMillis();

            // USER = USER + dynamicString;

            // PASS = LoadConfig.readValue("system.properties", "Pass");
            PASS = ResManager.getInstance().getSystemCfg("Pass");
            // PASS = USER;

            // Popup default login dialog OR apply settings from file
            UserLoginDialog dg = UserLoginDialog.getInstance();
            // check if saved file "userpass.setting" exist and read its stored values
            ArrayList<String> userpassiplist = dg.loadUserPassIP(); // set ip UserLoginDialog
            if ((userpassiplist != null) && userpassiplist.size() > 0) {
                dg.setLoadCfg(userpassiplist);
            } else {
                dg.setDefaultCfg();
            }
            dg.popupLoginDialog();

            System.err.println("USER=" + USER);
            Parameters.getSysCfg();
        } else {
            // this.setSize(600, 600);
            Parameters.getParameter();
        }
        // NEEDLOG = LoadConfig.readValue("system.properties", "NeedLog");
        NEEDLOG = ResManager.getInstance().getSystemCfg("NeedLog");
        NEEDPROXY = ResManager.getInstance().getSystemCfg("NeedProxy");

        // if (ResManager.getInstance().getSystemCfg("LoadingTest") != null)
        // Parameters.loadingTest = ResManager.getInstance().getSystemCfg("LoadingTest");
        //        

        Map<String, String> map0 = LoadConfig.readValues("specialfield.properties");
        specialFieldMap = LoadConfig.construct(map0);
        inverseSpecialFieldMap = LoadConfig.constructInverse(map0);

        Map<String, String> map1 = LoadConfig.readValues("formatter.properties");
        formatterMap = LoadConfig.construct(map1);
        // logMap = LoadConfig.readValues("log.properties");

        if (disclaimerMenu) {
            boolean bSucc = Disclaimers.readConfigFile(ResManager.DISCLAIMERS_FILE, this.getClass().getClassLoader());
            if (!bSucc) {
                System.err.println("Fail to read Disclaimers config!");
            }
        }

        if (NEEDLOG.equals("true")) {
            LogWriter.initLogger();
        }

        HTTPConnectController.initHttpIP();
        System.out.println("Version : " + VERSION_INFO);
    }

    public boolean resetH_Token() {
        boolean hToken_Succ = false;
        if (IS_CONN_TEST) {
            return true;
        }
        if (startFromApplet) {
            TOKEN = getParameter("h_token");
            if (TOKEN == null) {
                String urlString = HTTPConnectController.LOGINURL;
                String postString = HTTPConnectController.UID + USER + HTTPConnectController.PWD + PASS;
                postString = postString.substring(1);
                List<String> list = httpConnectController.sendGetData(urlString, postString, null, true);
                if (list.size() == 2) {
                    TOKEN = list.get(1);
                    hToken_Succ = true;
                }
            } else {
                hToken_Succ = true;
            }
        } else {
            String urlString = HTTPConnectController.LOGINURL;
            String postString = HTTPConnectController.UID + USER + HTTPConnectController.PWD + PASS;
            postString = postString.substring(1);
            List<String> list = httpConnectController.sendGetData(urlString, postString, null, true);
            if (list.size() == 2) {
                TOKEN = list.get(1);
                hToken_Succ = true;
            }
        }
        return hToken_Succ;
    }

    public void resetIP() {
        if (IS_CONN_TEST) {
            ip = "202.62.215.161";
            port = "443";
            // ip = "192.168.1.206";
            // port = "9876";
            return;
        }
        if (startFromApplet) {
            String urlString = HTTPConnectController.SSIPURL;
            String postString = HTTPConnectController.UID + USER + HTTPConnectController.REGION + region;
            postString = postString.substring(1);
            List<String> list = httpConnectController.getData(urlString, postString, null, true);

            if (list == null || list.size() == 0) {
                return;
            }
            ip = list.get(0).split(":")[0];
            if (list.get(0).split(":").length == 2) {
                port = list.get(0).split(":")[1];
            }
        }
    }

    public void start() {
        super.start();
        if (hasInited == false) {
            System.gc();
            init();
        }

        if (iqController != null) {
            iqController.windowDeIconified();
        }
    }

    public void destroy() {
        CookieManager.saveCookies();
        super.destroy();
    }

    /** Open test panel, remove the formatter10 in LoadingDataScreen, add print info */

    public static void main(String[] args) {
        startFromApplet = false;
		
		// IQController.detectRatio();

        Parameters.setCrossPlatformUI();

        if (args != null && args.length > 0) {
            for (int i = 0; i < args.length; i++) {
                if (args[i].equalsIgnoreCase("-test")) {
                    Parameters.isTest = true;
                }
                if (args[i].equalsIgnoreCase("-FID_LOG")) {
                    IQClient.FID_LOG = true;
                }
                // if (args[i].equals("-loadingtest")) {
                // loadingTest = true;
                // }
                String tempIP = null;
                String tempPort = null;

                String para = args[i];

                int index1 = para.indexOf("SS=");

                if (index1 >= 0) {
                    tempIP = para.substring(index1 + 3);
                    int index2 = tempIP.indexOf(":");
                    if (index2 > 0) {
                        tempPort = para.substring(index2 + 3 + 1);
                        tempIP = para.substring(index1 + 3, index2 + 3);
                    }

                    if (tempIP != null && tempPort != null) {
                        IQClient.ip = tempIP;
                        IQClient.port = tempPort;
                    }
                }

                index1 = para.indexOf("HS=");
                if (index1 >= 0) {
                    tempIP = para.substring(index1 + 3);
                    int index2 = tempIP.indexOf(":");
                    if (index2 > 0) {
                        tempPort = para.substring(index2 + 3 + 1);
                        tempIP = para.substring(index1 + 3, index2 + 3);
                    }

                    if (tempIP != null && tempPort != null) {
                        IQClient.hIP = tempIP;
                        IQClient.hPort = tempPort;
                    }

                }

                index1 = para.indexOf("TL=");
                if (index1 >= 0) {
                    IQClient.VERSION_INFO = para.substring(index1 + 3);
                }

                if (args[i].startsWith("-m")) {
                    IQClient.startFromMIQ = true;
                }
            }
        }

        if (Parameters.isTest) {
            IQClient iqClient = new IQClient();
            iqClient.initTest();
            JFrame mainFrame = new JFrame();
            mainFrame.setSize(600, 600);

            // mainFrame.add(testPanel);
            mainFrame.setVisible(true);
        } else {
            JFrame mainFrame = new JFrame();
            mainFrame.setIconImage(IQController.icon.getImage());
            IQClient.PARENT_FRAME = mainFrame;
            final IQClient iqClient = IQClient.getInstance();
            iqClient.init();
            iqClient.start();
            mainFrame.setSize(0, 0);
            if (isUndecoratedFullScreen) {
                mainFrame.setUndecorated(true);
            }
            mainFrame.setVisible(true);

            int w = mainFrame.getInsets().left + mainFrame.getInsets().right;
            int h = mainFrame.getInsets().top + mainFrame.getInsets().bottom;

            IQClient.H_INSET_WIDTH = w;
            IQClient.V_INSET_HEIGHT = h;
            int width = ((IQClient.startFromMIQ) ? IQClient.MIQ_DEFAULT_SIZE.width : IQClient.WIDTH) + w;
            int height = ((IQClient.startFromMIQ) ? IQClient.MIQ_DEFAULT_SIZE.height : IQClient.HEIGHT) + h;

            mainFrame.setVisible(false);

            mainFrame.setTitle(IQClient.VERSION_INFO + "                            User:" + IQClient.USER + ",SS="
                    + IQClient.ip + ":" + IQClient.port + ",HS=" + IQClient.httpIP);

            System.err.println("SS=" + IQClient.ip + ":" + IQClient.port + ",HS=" + IQClient.httpIP + ",TL="
                    + IQClient.VERSION_INFO);

            mainFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            mainFrame.setSize((int)(width*IQController.monitorRatio),(int)(height*IQController.monitorRatio));
						
            mainFrame.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
            mainFrame.add(iqClient, "0, 0");
            mainFrame.setState(JFrame.ICONIFIED);
            if (isUndecoratedFullScreen) {
                mainFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            }
            mainFrame.setVisible(true);
            
            mainFrame.addComponentListener(new java.awt.event.ComponentAdapter() {
                public void componentResized(java.awt.event.ComponentEvent evt) {
                    double xRatio = 1.0;
                    double yRatio = 1.0;

                    xRatio = ((JFrame)(evt.getSource())).getWidth() / (double)IQCLIENT_STANDARD_WIDTH;
                    yRatio = ((JFrame)(evt.getSource())).getHeight() / (double)IQCLIENT_STANDARD_HEIGHT;
                    IQController.embedIQRatio = xRatio < yRatio ? xRatio : yRatio;
                                    
	                if(IQClient.startFromMIQ){
    	            	IQController.embedIQRatio = 1.0;
        	        }
                    

                    IQClient.print_resize("IQClient calc ratio="+IQController.embedIQRatio);
                }
            });
            
            
            
            mainFrame.addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) {
                    IQClient.logoutByMenu();

                    iqClient.destroy();
                }

                public void windowDeiconified(WindowEvent e) {
                    iqClient.start();
                }

                public void windowIconified(WindowEvent e) {
                    iqClient.stop();
                }
            });
            mainFrame.setState(JFrame.NORMAL);
        }
    }

    private void startTesting() {
        Thread thread = new Thread() {
            public void run() {
                Scanner scanner = new Scanner(System.in);
                while (scanner.hasNext()) {
                    String input = scanner.next();
                    if (input.equals("code")) {
                        input = scanner.next();
                        iqClient.chgStockCode(input);
                    } else if (input.equals("lang")) {
                        input = scanner.next();
                        iqClient.chgLanguage(input);
                    }
                }
            }
        };
        thread.start();
    }

    public static void printFID_Log() {
        if (!Parameters.isprint_keyStruct)
            return;

        // if(!isprint) return;
        // try {
        // java.io.FileWriter log= new java.io.FileWriter ("D:\\fid_log.cvs");
        if (IQClient.commandController != null) {// commandController
            // iqStorageController.getIQStorage(code).getFieldValueMap().get(field);
            // IQStorageController getIQStorageController()
            // IQStorageController iqStorageController=M_ChartFormatter.getIQStorageController();
            Map<String, Map> codeFieldScreenMap = IQClient.commandController.getCodeFieldScreenMap();

            Set codeSet = codeFieldScreenMap.keySet();

            Iterator codeIt = codeSet.iterator();

            // System.err.println("codes=" + codeSet);

            String screenName_before = null;
            String screenName = null;

            while (codeIt.hasNext()) {
                String code = (String) codeIt.next();
                Map<String, Vector<Screen>> fieldScreenMap = codeFieldScreenMap.get(code);

                Set fidSet = fieldScreenMap.keySet();
                Iterator fidIt = fidSet.iterator();
                while (fidIt.hasNext()) {
                    String fid = (String) fidIt.next();
                    Vector<Screen> secreens = fieldScreenMap.get(fid);

                    int size = secreens.size();
                    ArrayList<String> screenNames = new ArrayList<String>();
                    for (int i = 0; i < size; i++) {

                        screenName = secreens.get(i).getClass().getSimpleName();
                        // int index = screenName.lastIndexOf(".");
                        // screenName = screenName.substring(index + 1, screenName.length());

                        if (screenName.trim().equals("")) {
                            screenName = secreens.get(i).getClass().getName();
                        }
                        if (screenName != null && screenName.indexOf("DataLoadScreen") < 0
                                && screenName.indexOf("IndexBar") < 0 && screenName.indexOf("LimitScreen") < 0
                                && screenName.equalsIgnoreCase("CurrencyExchange") == false
                                // && screenName.equalsIgnoreCase(screenName_before) == false
                                && screenName.equalsIgnoreCase("DataLoadScreen") == false) {

                            screenName_before = screenName;
                            // if( screenName.equalsIgnoreCase(screenName_before) == false)
                            // System.err.print(code + "," + fid + ", " + screenName);
                            screenNames.add(screenName);

                        }
                    }// end for
                    // if (code.equalsIgnoreCase("HSI.201010")) {
                    if (screenNames != null && screenNames.size() != 0) {

                        System.err.println(code + "," + fid + ", " + screenNames);
                    }
                    // }

                    if (screenNames.size() > 0) {
                        if (code.equalsIgnoreCase("HSI.201010"))
                            ;
                        // System.err.println(code + "," + fid + ", " + screenNames);
                        screenNames.clear();
                    }
                }
                // System.out.println(code);
            }

            System.out.println("Sort command:");
            System.out.println(IQClient.commandController.getSortCommandString());
        }

        // } catch (Exception e) {
        // // XXX Auto-generated catch block
        // e.printStackTrace();
        // }
        commandController.getQuoteCommand().Print_Real_Mock_FID_mapping("HSI.201010");
    }

    public static void print(String str) {
        if (!Parameters.isprint_all)
            return;

        Date date = new Date();
        // SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmm");
        String realDate = sfd4Date.format(date);

        String printout = realDate + "\tTimes=" + QuoteCommand.invokedTimes + "\t" + str;
        
        //System.err.println(printout);
    }

    public static void printFocus(String str) {
        if (!Parameters.isprint_focus)
            return;

        Date date = new Date();
        // SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmm");
        String realDate = sfd4Date.format(date);

        String printout = realDate + "\t" + str;
        System.err.println(printout);

        // isprint = !isprint;
    }

    public static void printHttpReq(String str) {
        if (!Parameters.isprint_httpReq)
            return;

        Date date = new Date();
        // SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmm");
        String realDate = sfd4Date.format(date);

        String printout = realDate + "\t" + str;
        System.err.println(printout);
    }

    public static void printDataLoading(String str) {
        if (!Parameters.isprint_dataLoading)
            return;

        Date date = new Date();
        // SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmm");
        String realDate = sfd4Date.format(date);

        String printout = realDate + "\t" + str;
        System.err.println(printout);
    }

    public static void printProxyLogin(String str) {
        if (!Parameters.isprint_proxyLogin)
            return;

        Date date = new Date();
        // SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmm");
        String realDate = sfd4Date.format(date);

        String printout = realDate + "\t" + str;
        System.err.println(printout);
    }

    public static void print_update(String str) {
        if (Parameters.isprint_update) {
            print(str);
        }
    }

    public static void print_reconn(String str) {
        if (!Parameters.isprint_reconn_TCP)
            return;

        Date date = new Date();
        // SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmm");
        String realDate = sfd4Date.format(date);

        String printout = realDate + "\t" + str;
        System.err.println(printout);
    }

    public static void print_reconn_HTTPChart(String str) {
        if (!Parameters.isprint_reconn_HttpChart)
            return;

        Date date = new Date();
        // SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmm");
        String realDate = sfd4Date.format(date);

        String printout = realDate + "\t" + str;
        System.err.println(printout);
    }
    
    public static void print_resize(String str) {
        if (!Parameters.isprint_resize)
            return;

        Date date = new Date();
        // SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmm");
        String realDate = sfd4Date.format(date);

        String printout = realDate + "\t" + str;
        System.err.println(printout);
    }
    
    public static void print_FrameToFront(String str) {
        if (!Parameters.isprint_FrameToFront)
            return;

        Date date = new Date();
        // SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmm");
        String realDate = sfd4Date.format(date);

        String printout = realDate + "\t" + str;
        System.err.println(printout);
    }
    
    protected void initMiqFucID2FiqFucIDMap() {
        MiqFuncID2FiqFucIDMap = new HashMap<Integer, Integer>();
        MiqFuncID2FiqFucIDMap.put(MED_MKT_OVERVIEW_ID, MKT_OVERVIEW_ID);
        MiqFuncID2FiqFucIDMap.put(MED_SINGLE_QUOTE_ID, SINGLE_QUOTE_ID);
        MiqFuncID2FiqFucIDMap.put(MED_DUAL_QUOTE_ID, MUTI_QUOTE_ID);
        MiqFuncID2FiqFucIDMap.put(MED_MUTI_QUOTE_ID, MUTI_QUOTE_ID);
        MiqFuncID2FiqFucIDMap.put(MED_TRANSACTION_ID, TRANSACTION_ID);
        MiqFuncID2FiqFucIDMap.put(MED_TOP_RANKING_ID, SECTOR_ID);
        MiqFuncID2FiqFucIDMap.put(MED_PORTFOLIO_ID, PORTFOLIO_ID);
        MiqFuncID2FiqFucIDMap.put(MED_FUTURE_ID, FUTURE_ID);
        MiqFuncID2FiqFucIDMap.put(MED_WARRANT_MONITOR_LIST, WAR_CBBC_MONITORING_ID);
        MiqFuncID2FiqFucIDMap.put(MED_WARRANT_MEMO_ID, WAR_CBBC_MEMO_ID);
        MiqFuncID2FiqFucIDMap.put(MED_OPTION_ID, OPTION_INDEX_ID);
        MiqFuncID2FiqFucIDMap.put(MED_WAR_CBBC_ID, WAR_CBBC_TURNOVER_ID);
    }

    public Integer getFiqFunIDByMiqFuncID(int miqFuncViewID) {
        return MiqFuncID2FiqFucIDMap.get(miqFuncViewID);
    }

    public boolean needPopFIQ() {
        return needPopFIQ;
    }

    public boolean needLotsize() {
        return this.needLotsize;
    }

    public boolean isSocksProxy() {
        return this.isSocksProxy;
    }

    public void chgStockCode(final String code) {
        if (!Util.isNumeric(code)) {
            return;
        }
        // System.err.println("chgStockCode: " + code);
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                iqController.setActiveStock(code);
                if (iqController.getIQMode() == MIQ_MODE) {
                    iqController.userPressedMenuitem(MED_SINGLE_QUOTE_ID, true);
                } else {
                    iqController.userPressedMenuitem(SINGLE_QUOTE_ID, true);
                }
            }
        });
    }

    public void reconnect() {

        this.iqController.reconnect();
        // handle the embedded screen
        // System.err.println("Begin reconnect in IQClient.java......");
        // Screen scr = (Screen) iqController.getCurFuncViewAtContentArea();
        // scr.reconnect();
        //        
        // //handle the pop-up screen
        //        
        //        
        // Integer funcViewID[]={};
        // // POPUP_SCREEN_FUNCTIONVIEW
        // // Map functionViewMap =
        //        
        // Map<Integer, FunctionView> functionViewMap =this.iqController.getFunctionViewMap();
        //        
        // //FunctionView nextFuncView = functionViewMap.get(nextFuncViewID);
    }

    /**
     * this method is called by JavaScript on the web page to get IQ's language which is in using
     * 
     * @param: null
     * @return: 0 = English; 1 = Simple Chinese; 2 = Traditional Chinese;
     */
    public int getLanguage() {
        return ResManager.getLanguage();
    }

    int nlang = ResManager.TC;

    /**
     * this method is called by JavaScript on the web page to change IQ's language.
     * 
     * @param lang
     *            The parameter sLang has three different values: <br>
     *            CHI --- Traditional Chinese <br>
     *            SIMP_CHI --- Simplified Chinese <br>
     *            ENG --- English
     */

    public void chgLanguage(String lang) {
        nlang = ResManager.TC;

        if (lang == null || lang.length() <= 0) {
            return;
        } else if (lang.equalsIgnoreCase("TC") || lang.equalsIgnoreCase("CHI")) {
            nlang = ResManager.TC;
        } else if (lang.equalsIgnoreCase("SC") || lang.equalsIgnoreCase("SIMP_CHI")) {
            nlang = ResManager.SC;
        } else if (lang.equalsIgnoreCase("EN") || lang.equalsIgnoreCase("ENG")) {
            nlang = ResManager.ENG;
        } else {
            return;
        }

        SetupScreen setupScreen = SetupScreen.getInstance();
        setupScreen.changeLanguage(nlang);
        refreshBgImage(nlang);

        FunctionView functionView = iqController.getCurFuncViewAtContentArea();
        functionView.inactive();
        Map<Object, Object> getOldParamMap = iqController.getOldParamMap(functionView.getFunctionViewID());
        String code = ((Screen) functionView).getCode();
        if (getOldParamMap != null && code != null && !code.trim().equals("")) {
            getOldParamMap.put(StaticConst.SCREENPARAM_CODE, code);
        }
        functionView.active(getOldParamMap);
        ((Screen) functionView).repaint();
        if (iqController.getIQMode() == MIQ_MODE) {
            mediumWindow.changeLanguage(nlang);
        }
    }

    public boolean refreshBgImage(int language) {
        if (!isHsbcBgImage)
            return false;

        boolean result = false;

        String sLanguage = "eng";
        if (language == ResManager.TC) {
            sLanguage = "chi";
        } else if (language == ResManager.SC) {
            sLanguage = "simp_chi";
        } else if (language == ResManager.ENG) {
            sLanguage = "eng";
        }

        result = JSHandler.callJS(IQClient.getInstance(), "changeBackground", new String[] { sLanguage });

        return result;
    }

    public String enableBringBrokerPrice() {
        return enableBringBrokerPrice;
    }

    public boolean allowGeneralSetup() {
        return allowGeneralSetup;
    }

    // public void setDefaultFocus() {
    //
    // if (!AccessRightController.getPopupPermission()) {
    // return;
    // }
    //
    // // IQClient.getInstance().getIqController().getCurFuncViewAtContentAr
    // Screen scr = (Screen) IQClient.getInstance().getIqController().getCurFuncViewAtContentArea();
    //
    // scr.requestFocusInWindow();
    // scr.setFocus();
    //
    // IQClient.printFocus("----------------------------------------");
    // IQClient.printFocus("CurFuncViewAtContentArea has asked to setFocus ! CurFuncViewAtContentArea = "
    // + scr.getClass().getSimpleName());
    //
    // // scr.requestFocusInWindow();
    //
    // }

    public static Component findRoot(Component c) {

        Component currComp = c.getParent();
        Component preComp = currComp;
        while (currComp != null) {
            if (currComp instanceof Screen || currComp instanceof JDialog || currComp instanceof JPopupMenu
                    || currComp instanceof Applet || currComp instanceof Window) {
                break;// JDialog
            } else {
                preComp = currComp;
                currComp = currComp.getParent();

            }
        }

        if (currComp == null) {
            currComp = preComp;
        }

        return currComp;
    }

    public void moveMousePoint() {
        Dimension scrSize = Toolkit.getDefaultToolkit().getScreenSize();
        try {
            Robot r = new Robot();
            r.mouseMove(scrSize.width, scrSize.height / 2);
        } catch (AWTException e1) {
            e1.printStackTrace();
        }
    }

    public void changeMainWindowSize(int width, int height) {
        Frame mainFrame = IQClient.PARENT_FRAME;
        int w = mainFrame.getInsets().left + mainFrame.getInsets().right;
        int h = mainFrame.getInsets().top + mainFrame.getInsets().bottom;
        mainFrame.setSize(width + w, height + h);
    }
}

class FocusChangeListener implements PropertyChangeListener {
    public void propertyChange(PropertyChangeEvent evt) {
        Component oldComp = (Component) evt.getOldValue();
        Component newComp = (Component) evt.getNewValue();
        String propertyName = evt.getPropertyName();

        // Container oldRoot = oldComp.getFocusCycleRootAncestor();
        // Container newRoot = newComp.getFocusCycleRootAncestor();

        // IQClient.printFocus("Begin...............................................");
        if ("focusOwner".equals(propertyName)) {
            if (oldComp == null) {
                // the newComp component gained the focus

                IQClient.printFocus("component gained the focus =" + newComp.getClass().getName() + ",hash=" + newComp.hashCode());
                Component root = IQClient.findRoot(newComp);
                if (root != null)
                    IQClient.printFocus("Root component gained the focus =" + root.getClass().getName() + ",hash=" + newComp.hashCode());
            } else {
                // the oldComp component lost the focus
                // System.err.println("oldComp=" + oldComp.getClass().getSimpleName());
            	if(newComp != null) {
            		IQClient.printFocus("component lost the focus =" + oldComp.getClass().getName() + ",hash=" + newComp.hashCode());
            	} else {
            		IQClient.printFocus("component lost the focus =" + oldComp.getClass().getName());
            	}
                Component root = IQClient.findRoot(oldComp);
                if (root != null) {
                    IQClient.printFocus("Root component lost the focus =" + root.getClass().getName() + ",hash=" + root.hashCode());
                }
            }
        } else if ("focusedWindow".equals(propertyName)) {
            if (oldComp == null) {
                // the newComp window gained the focus
                IQClient.printFocus("windows gained the focus =" + newComp.getClass().getSimpleName() + ",hash=" + newComp.hashCode());
            } else {
                // the oldComp window lost the focus
            	if(newComp != null) {
            		IQClient.printFocus("windows lost the focus =" + oldComp.getClass().getSimpleName() + ",hash=" + newComp.hashCode());
            	}else {
            		IQClient.printFocus("windows lost the focus =" + oldComp.getClass().getSimpleName());
            	}
            }
        }

        // IQClient.printFocus("End...............................................");
    }
}