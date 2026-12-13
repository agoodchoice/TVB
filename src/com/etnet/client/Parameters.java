package com.etnet.client;

import java.awt.KeyEventDispatcher;
import java.awt.event.KeyEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import javax.swing.JApplet;
import javax.swing.LookAndFeel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

import com.etnet.network.http.HTTPConnectController;
import com.etnet.storage.structformatter.chartformatter.grouping.GroupingController;
import com.etnet.ui.ResManager;

public class Parameters {

    private static JApplet applet = null;
    public static boolean isClearDataload = true;
    public static boolean isRepeatDataload = false;

    public static boolean isTest_3dp = false;
    public static boolean isTestIndex = false;
    public static boolean isTest = false; // Test whole IQ, such as send FID
    public static boolean loadingTest = false; //
    public static boolean isHTA_Mode = false; // HTA IQ mode parameter

    public static boolean isTest_HK_ChartSever = false; // connect to HK chart Sever
    public static boolean isFixedScreenList = false; // hard code for Screen List.
    
    public static boolean isTestForxPrevLastPrice = false;  

    private static String httpServerUrl;
    public static String completePath;
    private static int READ_APPLE = 1;
    private static int READ_CFG = 2;
    private static int READ_BOTH = 3;

    public static boolean isprint_key = false;
    public static boolean isPrint_exception = false;
    private static SimpleDateFormat sfd4Date = new SimpleDateFormat("[HH:mm:ss.SSS]");

    public static String compInfoOverviewUrlTc;
    public static String compInfoOverviewUrlSc;
    public static String compInfoOverviewUrlEng;

    public static String compInfodividendUrl0Tc;
    public static String compInfodividendUrl0Sc;
    public static String compInfodividendUrl0Eng;

    public static String compInfodividendUrl1Tc;
    public static String compInfodividendUrl1Sc;
    public static String compInfodividendUrl1Eng;

    public static String compInfoReviewUrl0Tc;
    public static String compInfoReviewUrl0Sc;
    public static String compInfoReviewUrl0Eng;

    public static String compInfoReviewUrl1Tc;
    public static String compInfoReviewUrl1Sc;
    public static String compInfoReviewUrl1Eng;

    public static String compInfoShortSellUrl0Tc;
    public static String compInfoShortSellUrl0Sc;
    public static String compInfoShortSellUrl0Eng;

    public static String compInfoShortSellUrl1Tc;
    public static String compInfoShortSellUrl1Sc;
    public static String compInfoShortSellUrl1Eng;

    public static String compInfoIPOUrlTc;
    public static String compInfoIPOUrlSc;
    public static String compInfoIPOUrlEng;

    public static String compInfoEconDataUrl0Tc;
    public static String compInfoEconDataUrl0Sc;
    public static String compInfoEconDataUrl0Eng;

    public static String compInfoEconDataUrl1Tc;
    public static String compInfoEconDataUrl1Sc;
    public static String compInfoEconDataUrl1Eng;

    public static String ProstickBestPickUrlTc;
    public static String ProstickBestPickUrlSc;
    public static String ProstickBestPickUrlEng;

    public static String ProstickRangeFinderUrlTc;
    public static String ProstickRangeFinderUrlSc;
    public static String ProstickRangeFinderUrlEng;

    public static String shHkConnectEducateUrlTc;
    public static String shHkConnectEducateUrlSc;
    public static String shHkConnectEducateUrlEng;

    public static String shHkCompInfoOverviewUrlTc;
    public static String shHkCompInfoOverviewUrlSc;
    public static String shHkCompInfoOverviewUrlEng;

    public static String shHkCompInfoIncomeStatementUrlTc;
    public static String shHkCompInfoIncomeStatementUrlSc;
    public static String shHkCompInfoIncomeStatementUrlEng;

    public static String shHkCompInfoFinancialPositionUrlTc;
    public static String shHkCompInfoFinancialPositionUrlSc;
    public static String shHkCompInfoFinancialPositionUrlEng;

    public static String shHkCompInfoCashFlowUrlTc;
    public static String shHkCompInfoCashFlowUrlSc;
    public static String shHkCompInfoCashFlowUrlEng;

    public static String shHkCompInfoFinancialRatioUrlTc;
    public static String shHkCompInfoFinancialRatioUrlSc;
    public static String shHkCompInfoFinancialRatioUrlEng;

    public static String shHkCompInfoDividendUrlTc;
    public static String shHkCompInfoDividendUrlSc;
    public static String shHkCompInfoDividendUrlEng;

    public static boolean isTestModel = false;
    public static boolean isTestFutureMonth = false;

    public static boolean isprint_update = false;
    public static boolean isprint_all = false;
    public static boolean isprint_focus = false;
    public static boolean isprint_SVR_ADDRESS = false;
    public static boolean isprint_httpReq = false;
    public static boolean isprint_keyStruct = false;
    public static boolean isprint_dataLoading = false;
    public static boolean isprint_proxyLogin = false;
    public static boolean isprint_reconn_TCP = false;
    public static boolean isprint_reconn_HttpChart = false;
    public static boolean isprint_resize=false;
    public static boolean isprint_FrameToFront=false;
    public static int disableCookieCategory = 0;

    public static boolean isAD = false;
    public static String adLogoUrl;
    public static String adTableUrl;

    public static boolean isNewColorStyle = false;
    public static int nominalChgColor = 0;
    public static boolean isBOC = false;
    public static int limitAlarmRecords = 50;
    public static int portfolioFiles = 5;
    public static boolean allowSaveSQCode = false;
    public static boolean disableLogout = false; // newly add for IQ7.6 BOC Version
    public static boolean isCN = false;
    public static final String LOCATION_ID_HK	 = "HK";
    public static final String LOCATION_ID_CN = "CN";
    public static boolean isInitLocationDone = false;

    // A-share accessRight(Send the request to get A-share code list,PY search etc)
    // public static boolean haveAShareAccessRight = false;
    // // A-share Common accessRight(Chart, Limit Alarm, Portfolio etc)
    // public static boolean haveAshareRight_Common = false;
    // // TV mode accessRight
    // public static boolean isTVB_Mode = false;
    public static final String WARRCBBC_SAVE_VERSION = "2";

    public static String warrantCbbc_save_version = "2";
    public static double ratio_4k = 1d;
    public static String NotFreeAHDate = "20190101";
    public static boolean  hasSZAccessRight= false;
    public static boolean  hasSHAccessRight= false;
    public static boolean  hasProstickRight= false;
    
    //public static String  ClientLocation = "https://iq6.etnet.com.hk/HttpServer/webIQ/jsp/ip-service.jsp?ip=me";
    public static String  NewsCategory4Filter = "ZZ";
    public static String  NAV_disclaimers[] = null;  
    public static int  axisOffset = 23; //15; // 115;
    public static int  axisOffset_dualchart = 23;  //old is 21;  //15; // 85;    //23 is fix.
    public static int  axisOffset_none = 23; //15;
    
    public static void setApplet(JApplet applet) {
        Parameters.applet = applet;
    }

    public static String getHTTPServerCompletePath() {
        Parameters.httpServerUrl = applet.getParameter("url");
        if (Parameters.httpServerUrl == null || Parameters.httpServerUrl.length() <= 0) {
            Parameters.httpServerUrl = applet.getCodeBase().toString();
        }
        return Parameters.httpServerUrl;
    }

    public static String[] getModIDs()// 1
    {
        java.util.List l = new ArrayList(8);
        for (int i = 1;; i++) {
            String cur = applet.getParameter("MOD_ID_" + i);
            if (cur != null && cur.length() > 0) {
                l.add(cur);
            } else {
                break;
            }
        }
        return (String[]) l.toArray(new String[0]);
    }

    public static void getParameter() {
        Parameters.completePath = Parameters.getHTTPServerCompletePath();
        IQClient.modIDs = Parameters.getModIDs();
        IQClient.swap = applet.getParameter("swapUpDownColor");// 11
        IQClient.defStockCode = applet.getParameter("defStock");
        IQClient.defColorSchema = applet.getParameter("color");

        parseTestMask();

        // if (!Parameters.isTest_HK_ChartSever) {
        // IQClient.url = applet.getParameter("url");
        // }

        IQClient.url = applet.getParameter("url");
        
        // IQClient.url = "http://202.62.215.31";
        
        if (IQClient.url != null && !IQClient.url.trim().equals("")) {
            IQClient.httpIP = IQClient.url;
            if (IQClient.httpIP.endsWith("/")) {
                IQClient.httpIP = IQClient.httpIP.substring(0, IQClient.url.length() - 1);
            }
        }

        String lang = null;
        try {
            lang = applet.getParameter("lang").toLowerCase();// 1
        } catch (Exception e) {
            lang = "tc";
        }

        if (lang.equals("tc")) {
            IQClient.defLanguage = ResManager.TC;
        } else if (lang.equals("sc")) {
            IQClient.defLanguage = ResManager.SC;
        } else if (lang.equals("eng")) {
            IQClient.defLanguage = ResManager.ENG;
        }

        IQClient.USER = applet.getParameter("userid");
        if (IQClient.IS_CONN_TEST) {
            IQClient.PASS = applet.getParameter("pwd");
            ResManager.setLanguage(IQClient.defLanguage);
        } else {
            IQClient.TOKEN = applet.getParameter("h_token");
        }
        
        IQClient.region = applet.getParameter("region");
        IQClient.connect = applet.getParameter("connect");
        
        String miqMenuBarAlignValue = applet.getParameter("MiqMenuBarAlign");
        if (miqMenuBarAlignValue != null && miqMenuBarAlignValue.length() > 0) {
            if (miqMenuBarAlignValue.equalsIgnoreCase("r")) {
                IQClient.setMiqMenuBarAlign(SwingConstants.RIGHT);
            } else if (miqMenuBarAlignValue.equalsIgnoreCase("l")) {
                IQClient.setMiqMenuBarAlign(SwingConstants.LEFT);
            }
        } else {
            IQClient.setMiqMenuBarAlign(SwingConstants.LEFT);
        }

        String startStyle = applet.getParameter("UIstyle");
        if (startStyle == null || startStyle.equalsIgnoreCase("full")) {
            IQClient.startFromMIQ = false;
        } else if (startStyle.equalsIgnoreCase("medium")) {
            IQClient.startFromMIQ = true;
        }

        String needPopupFiqPara = applet.getParameter("NeedPopFIQ");
        if (needPopupFiqPara != null) {
            if (needPopupFiqPara.equalsIgnoreCase("false")) {
                IQClient.needPopFIQ = false;
            }
        }

        String needLotsizePara = applet.getParameter("lotsize");
        if (needLotsizePara != null) {
            if (needLotsizePara.equalsIgnoreCase("true")) {
                IQClient.needLotsize = true;
            } else {
                IQClient.needLotsize = false;
            }
        }

        String isSocksProxyPara = applet.getParameter("socksproxy");

        if (isSocksProxyPara != null) {
            if (isSocksProxyPara.equalsIgnoreCase("true")) {
                IQClient.isSocksProxy = true;
            } else {
                IQClient.isSocksProxy = false;
            }
        }

        String isHsbcPara = applet.getParameter("getAllNews");
        if (isHsbcPara != null) {
            if (isHsbcPara.equalsIgnoreCase("true")) {
                IQClient.isHsbcNewsFilter = true;
            } else {
                IQClient.isHsbcNewsFilter = false;
            }
        }

        String isHsbcBgImagePara = applet.getParameter("refreshBgImage");
        if (isHsbcBgImagePara != null) {
            if (isHsbcPara.equalsIgnoreCase("true")) {
                IQClient.isHsbcBgImage = true;
            } else {
                IQClient.isHsbcBgImage = false;
            }
        }

        String disclaimer = applet.getParameter("disclaimer");
        if (disclaimer != null && disclaimer.equalsIgnoreCase("true")) {
            IQClient.disclaimerMenu = true;
        } else {
            IQClient.disclaimerMenu = false;
        }

        String updateIndStr = applet.getParameter("UpdateIndSwitch");
        if (updateIndStr != null && updateIndStr.equals("1")) {
            IQClient.defUpdateInd = ResManager.UPD_IND_OFF;
            IQController.getInstance().swapUpdateInd(IQClient.defUpdateInd);
        } else {
            IQClient.defUpdateInd = ResManager.UPD_IND_ON;
        }

        // IQ Advertisement
        String AD = applet.getParameter("isAd");
        if (AD != null && AD.length() > 0) {
            if (AD.equalsIgnoreCase("Y")) {
                Parameters.isAD = true;
            } else if (AD.equalsIgnoreCase("N")) {
                Parameters.isAD = false;
            }
        }

        // IQ URL parameter for HTA file run IQ
        String startupMode = applet.getParameter("startupMode");

        if (startupMode != null && startupMode.length() > 0) {
            Parameters.isHTA_Mode = false;
            if (startupMode.equalsIgnoreCase("hta")) {
                Parameters.isHTA_Mode = true;
            } else {
                // Parameters.isHTAMode = false;
                int pmc = 0;
                try {
                    pmc = Integer.parseInt(startupMode);
                } catch (NumberFormatException nfe) {
                    pmc = 0;
                }

                int mode = pmc & 0x01;

                if (mode != 0) {
                    Parameters.isHTA_Mode = true;

                } else {
                    Parameters.isHTA_Mode = false;
                }

                int tvbMode = pmc & 0x02;
                if (tvbMode != 0) {
                    AccessRightController.getInstance().setTVB_Mode(true);
                } else {
                    AccessRightController.getInstance().setTVB_Mode(false);
                }
            }
        }

        // #0: off. no affect
        // #1:test dataloading
        // #2:test Index layout
        // #4:test 3 d.p. of trrike price of Option. default is 2;
        // #8:test chart data source. it will connect to HK trans sever.
        // TestMask=4;
        // isTestIndex=N
        // Test_3dp=true

        // public static boolean isTest_3dp = false;
        // public static boolean isTestIndex = false;
        // public static boolean isTest = false; //Test whole IQ, such as send FID
        // public static boolean loadingTest = false; //

        parsePrintMessageCategory();
        parseDisableCookie();
        parseRatio_4K();

        String colorStyleParameter = applet.getParameter("nominalChgColor");
        if (colorStyleParameter != null && colorStyleParameter.length() > 0) {
            Parameters.nominalChgColor = 0;
            try {
                Parameters.nominalChgColor = Integer.parseInt(colorStyleParameter);
            } catch (NumberFormatException nfe) {
                Parameters.nominalChgColor = 0;
            }
            if (Parameters.nominalChgColor == 1) {
                Parameters.isNewColorStyle = true;
            } else {
                Parameters.isNewColorStyle = false;
            }
        }

        String enable_broker_prc = applet.getParameter("enable_broker_prc");
        if (enable_broker_prc != null) {
            if (enable_broker_prc.equalsIgnoreCase("true")) {
                IQClient.enableBringBrokerPrice = "true";
            } else if (enable_broker_prc.equalsIgnoreCase("false")) {
                IQClient.enableBringBrokerPrice = "false";
            } else if (enable_broker_prc.equalsIgnoreCase("allowPanel")) {
                IQClient.enableBringBrokerPrice = "allowPanel";
            }
        }

        String allowGeneralSetupPara = applet.getParameter("allowGeneralSetup");
        if (allowGeneralSetupPara != null) {
            if (allowGeneralSetupPara.equalsIgnoreCase("true")) {
                IQClient.allowGeneralSetup = true;
            } else if (allowGeneralSetupPara.equalsIgnoreCase("false")) {
                IQClient.allowGeneralSetup = false;
            }
        }
        String allowPortfolioDupStock = applet.getParameter("allowPortfolioDupStock");
        String portfolioFiles = applet.getParameter("portfolioFiles");
        if (allowPortfolioDupStock != null && "y".equalsIgnoreCase(allowPortfolioDupStock.trim())) {
            // allowPortfolioDupStock just control if can input dupstock, no mater with portfolioFiles
            if ((portfolioFiles != null)) {
                try {
                    int files = Integer.parseInt(portfolioFiles);
                    if (files > 0) {
                        Parameters.portfolioFiles = files;
                    }
                } catch (Exception e) {
                    // TODO: handle exception
                }
            }
            Parameters.isBOC = true;
        } else {
            Parameters.isBOC = false;
        }

        // newly add for IQ7.6 BOC version
        String disableLogout = applet.getParameter("disableLogout");
        if (disableLogout != null && "y".equalsIgnoreCase(disableLogout.trim())) {
            Parameters.disableLogout = true;
        } else {
            if (Parameters.isBOC) {
                Parameters.disableLogout = true;
            } else {
                Parameters.disableLogout = false;
            }
        }

        String limitAlarmRecords = applet.getParameter("limitAlarmRecords");
        if (limitAlarmRecords != null && !limitAlarmRecords.trim().equals("")) {
            try {
                Parameters.limitAlarmRecords = Integer.parseInt(limitAlarmRecords);
            } catch (NumberFormatException e) {
                // TODO: handle exception
                System.out.println("wrong param by applet limitAlarmRecords : " + limitAlarmRecords);
            }
        }

        String allowSaveSQCode = applet.getParameter("allowSaveSQCode");
        if (allowSaveSQCode != null && "y".equalsIgnoreCase(allowSaveSQCode.trim())) {
            Parameters.allowSaveSQCode = true;
        } else {
            Parameters.allowSaveSQCode = false;
        }
    }

    public static void getSysCfg() {
    	
        String isBOC = ResManager.getInstance().getSystemCfg("isBOC");
        if (isBOC != null && isBOC.length() > 0) {
            if (isBOC.equalsIgnoreCase("true")) {
                Parameters.isBOC = true;
                Parameters.limitAlarmRecords = 100;
                Parameters.portfolioFiles = 20;
                Parameters.allowSaveSQCode = true;
            }
        }

        // newly add for IQ7.6 BOC version for Application part
        String disableLogout = ResManager.getInstance().getSystemCfg("disableLogout");
        if (disableLogout != null && "y".equalsIgnoreCase(disableLogout.trim())) {
            Parameters.disableLogout = true;
        } else {
            if (Parameters.isBOC) {
                Parameters.disableLogout = true;
            } else {
                Parameters.disableLogout = false;
            }
        }
        

        
    }

    public static void getDisclaimers() {
		String disclaimers = ResManager.getInstance().getSystemCfg("disclaimers");
		if (disclaimers != null && disclaimers.length() > 0) {
			HTTPConnectController.disclaimersLinkage = disclaimers;
		}
    	Parameters.NAV_disclaimers = IQClient.commandController.getDisclaimers(HTTPConnectController.disclaimersLinkage);
    }
    
    public static void initLocation() {
        String ClientLocation = ResManager.getInstance().getSystemCfg("ClientLocation");
        if(ClientLocation != null &&  ClientLocation.length() > 0){
        	HTTPConnectController.ClientLocation = ClientLocation;
        	HTTPConnectController.ClientLocation += "&time=" + System.currentTimeMillis();  
        }
        
        if(!Parameters.isInitLocationDone) {
        	try{
        		IQClient.commandController.initLocation();
        		//Parameters.isInitLocationDone = true;
        	}catch(Exception e){
        		//Parameters.isInitLocationDone = false;
        		e.printStackTrace();
        	}
        }
    	
    	if(!Parameters.isInitLocationDone) {
    		Parameters.isCN = !(Parameters.LOCATION_ID_HK.equalsIgnoreCase(IQClient.region));
    	}

    }
    
    public static void readCompanyInfoConfig() {
        // Company Info
        String compInfoOverviewUrlTcFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoOverviewUrlTC");
        if (compInfoOverviewUrlTcFromConfig != null && compInfoOverviewUrlTcFromConfig.length() > 0) {
            Parameters.compInfoOverviewUrlTc = compInfoOverviewUrlTcFromConfig;
        }
        String compInfoOverviewUrlScFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoOverviewUrlSC");
        if (compInfoOverviewUrlScFromConfig != null && compInfoOverviewUrlScFromConfig.length() > 0) {
            Parameters.compInfoOverviewUrlSc = compInfoOverviewUrlScFromConfig;
        }
        String compInfoOverviewUrlEngFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoOverviewUrlENG");
        if (compInfoOverviewUrlEngFromConfig != null && compInfoOverviewUrlEngFromConfig.length() > 0) {
            Parameters.compInfoOverviewUrlEng = compInfoOverviewUrlEngFromConfig;
        }
        String compInfodividendUrl0TcFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoDividendUrl0TC");
        if (compInfodividendUrl0TcFromConfig != null && compInfodividendUrl0TcFromConfig.length() > 0) {
            Parameters.compInfodividendUrl0Tc = compInfodividendUrl0TcFromConfig;
        }
        String compInfodividendUrl0ScFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoDividendUrl0SC");
        if (compInfodividendUrl0ScFromConfig != null && compInfodividendUrl0ScFromConfig.length() > 0) {
            Parameters.compInfodividendUrl0Sc = compInfodividendUrl0ScFromConfig;
        }
        String compInfodividendUrl0EngFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("CompInfoDividendUrl0ENG");
        if (compInfodividendUrl0EngFromConfig != null && compInfodividendUrl0EngFromConfig.length() > 0) {
            Parameters.compInfodividendUrl0Eng = compInfodividendUrl0EngFromConfig;
        }
        String compInfodividendUrl1TcFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoDividendUrl1TC");
        if (compInfodividendUrl1TcFromConfig != null && compInfodividendUrl1TcFromConfig.length() > 0) {
            Parameters.compInfodividendUrl1Tc = compInfodividendUrl1TcFromConfig;
        }
        String compInfodividendUrl1ScFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoDividendUrl1SC");
        if (compInfodividendUrl1ScFromConfig != null && compInfodividendUrl1ScFromConfig.length() > 0) {
            Parameters.compInfodividendUrl1Sc = compInfodividendUrl1ScFromConfig;
        }
        String compInfodividendUrl1EngFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("CompInfoDividendUrl1ENG");
        if (compInfodividendUrl1EngFromConfig != null && compInfodividendUrl1EngFromConfig.length() > 0) {
            Parameters.compInfodividendUrl1Eng = compInfodividendUrl1EngFromConfig;
        }

        // --------Review
        String compInfoReviewUrl0TcFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoReviewUrl0TC");
        if (compInfoReviewUrl0TcFromConfig != null && compInfoReviewUrl0TcFromConfig.length() > 0) {
            Parameters.compInfoReviewUrl0Tc = compInfoReviewUrl0TcFromConfig;
        }
        String compInfoReviewUrl0ScFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoReviewUrl0SC");
        if (compInfoReviewUrl0ScFromConfig != null && compInfoReviewUrl0ScFromConfig.length() > 0) {
            Parameters.compInfoReviewUrl0Sc = compInfoReviewUrl0ScFromConfig;
        }
        String compInfoReviewUrl0EngFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoReviewUrl0ENG");
        if (compInfoReviewUrl0EngFromConfig != null && compInfoReviewUrl0EngFromConfig.length() > 0) {
            Parameters.compInfoReviewUrl0Eng = compInfoReviewUrl0EngFromConfig;
        }

        String compInfoReviewUrl1TcFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoReviewUrl1TC");
        if (compInfoReviewUrl1TcFromConfig != null && compInfoReviewUrl1TcFromConfig.length() > 0) {
            Parameters.compInfoReviewUrl1Tc = compInfoReviewUrl1TcFromConfig;
        }
        String compInfoReviewUrl1ScFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoReviewUrl1SC");
        if (compInfoReviewUrl1ScFromConfig != null && compInfoReviewUrl1ScFromConfig.length() > 0) {
            Parameters.compInfoReviewUrl1Sc = compInfoReviewUrl1ScFromConfig;
        }
        String compInfoReviewUrl1EngFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoReviewUrl1ENG");
        if (compInfoReviewUrl1EngFromConfig != null && compInfoReviewUrl1EngFromConfig.length() > 0) {
            Parameters.compInfoReviewUrl1Eng = compInfoReviewUrl1EngFromConfig;
        }
        // --------Short Sell
        String compInfoShortSellUrl0TcFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("CompInfoShortSellUrl0TC");
        if (compInfoShortSellUrl0TcFromConfig != null && compInfoShortSellUrl0TcFromConfig.length() > 0) {
            Parameters.compInfoShortSellUrl0Tc = compInfoShortSellUrl0TcFromConfig;
        }
        String compInfoShortSellUrl0ScFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("CompInfoShortSellUrl0SC");
        if (compInfoShortSellUrl0ScFromConfig != null && compInfoShortSellUrl0ScFromConfig.length() > 0) {
            Parameters.compInfoShortSellUrl0Sc = compInfoShortSellUrl0ScFromConfig;
        }
        String compInfoShortSellUrl0EngFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("CompInfoShortSellUrl0ENG");
        if (compInfoShortSellUrl0EngFromConfig != null && compInfoShortSellUrl0EngFromConfig.length() > 0) {
            Parameters.compInfoShortSellUrl0Eng = compInfoShortSellUrl0EngFromConfig;
        }
        String compInfoShortSellUrl1TcFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("CompInfoShortSellUrl1TC");
        if (compInfoShortSellUrl1TcFromConfig != null && compInfoShortSellUrl1TcFromConfig.length() > 0) {
            Parameters.compInfoShortSellUrl1Tc = compInfoShortSellUrl1TcFromConfig;
        }
        String compInfoShortSellUrl1ScFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("CompInfoShortSellUrl1SC");
        if (compInfoShortSellUrl1ScFromConfig != null && compInfoShortSellUrl1ScFromConfig.length() > 0) {
            Parameters.compInfoShortSellUrl1Sc = compInfoShortSellUrl1ScFromConfig;
        }
        String compInfoShortSellUrl1EngFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("CompInfoShortSellUrl1ENG");
        if (compInfoShortSellUrl1EngFromConfig != null && compInfoShortSellUrl1EngFromConfig.length() > 0) {
            Parameters.compInfoShortSellUrl1Eng = compInfoShortSellUrl1EngFromConfig;
        }
        String compInfoIPOUrlTcFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoIPOUrlTC");
        if (compInfoIPOUrlTcFromConfig != null && compInfoIPOUrlTcFromConfig.length() > 0) {
            Parameters.compInfoIPOUrlTc = compInfoIPOUrlTcFromConfig;
        }
        String compInfoIPOUrlScFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoIPOUrlSC");
        if (compInfoIPOUrlScFromConfig != null && compInfoIPOUrlScFromConfig.length() > 0) {
            Parameters.compInfoIPOUrlSc = compInfoIPOUrlScFromConfig;
        }
        String compInfoIPOUrlEngFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoIPOUrlENG");
        if (compInfoIPOUrlEngFromConfig != null && compInfoIPOUrlEngFromConfig.length() > 0) {
            Parameters.compInfoIPOUrlEng = compInfoIPOUrlEngFromConfig;
        }
        String compInfoEconDataUrl0TcFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoEconDataUrl0TC");
        if (compInfoEconDataUrl0TcFromConfig != null && compInfoEconDataUrl0TcFromConfig.length() > 0) {
            Parameters.compInfoEconDataUrl0Tc = compInfoEconDataUrl0TcFromConfig;
        }
        String compInfoEconDataUrl0ScFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoEconDataUrl0SC");
        if (compInfoEconDataUrl0ScFromConfig != null && compInfoEconDataUrl0ScFromConfig.length() > 0) {
            Parameters.compInfoEconDataUrl0Sc = compInfoEconDataUrl0ScFromConfig;
        }
        String compInfoEconDataUrl0EngFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("CompInfoEconDataUrl0ENG");
        if (compInfoEconDataUrl0EngFromConfig != null && compInfoEconDataUrl0EngFromConfig.length() > 0) {
            Parameters.compInfoEconDataUrl0Eng = compInfoEconDataUrl0EngFromConfig;
        }
        String compInfoEconDataUrl1TcFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoEconDataUrl1TC");
        if (compInfoEconDataUrl1TcFromConfig != null && compInfoEconDataUrl1TcFromConfig.length() > 0) {
            Parameters.compInfoEconDataUrl1Tc = compInfoEconDataUrl1TcFromConfig;
        }
        String compInfoEconDataUrl1ScFromConfig = ResManager.getInstance().getCompInfoUrlCfg("CompInfoEconDataUrl1SC");
        if (compInfoEconDataUrl1ScFromConfig != null && compInfoEconDataUrl1ScFromConfig.length() > 0) {
            Parameters.compInfoEconDataUrl1Sc = compInfoEconDataUrl1ScFromConfig;
        }
        String compInfoEconDataUrl1EngFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("CompInfoEconDataUrl1ENG");
        if (compInfoEconDataUrl1EngFromConfig != null && compInfoEconDataUrl1EngFromConfig.length() > 0) {
            Parameters.compInfoEconDataUrl1Eng = compInfoEconDataUrl1EngFromConfig;
        }

        // Prostick's Warrant Best Pick URL
        String ProstickBestPickUrlTcFromConfig = ResManager.getInstance().getCompInfoUrlCfg("ProstickBestPickUrlTC");
        if (ProstickBestPickUrlTcFromConfig != null && ProstickBestPickUrlTcFromConfig.length() > 0) {
            Parameters.ProstickBestPickUrlTc = ProstickBestPickUrlTcFromConfig;
        }
        String ProstickBestPickUrlScFromConfig = ResManager.getInstance().getCompInfoUrlCfg("ProstickBestPickUrlSC");
        if (ProstickBestPickUrlScFromConfig != null && ProstickBestPickUrlScFromConfig.length() > 0) {
            Parameters.ProstickBestPickUrlSc = ProstickBestPickUrlScFromConfig;
        }
        String ProstickBestPickUrlEngFromConfig = ResManager.getInstance().getCompInfoUrlCfg("ProstickBestPickUrlENG");
        if (ProstickBestPickUrlEngFromConfig != null && ProstickBestPickUrlEngFromConfig.length() > 0) {
            Parameters.ProstickBestPickUrlEng = ProstickBestPickUrlEngFromConfig;
        }

        // Prostick's Warrant Target Range Finder URL
        String ProstickRangeFinderUrlTcFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ProstickRangeFinderUrlTC");
        if (ProstickRangeFinderUrlTcFromConfig != null && ProstickRangeFinderUrlTcFromConfig.length() > 0) {
            Parameters.ProstickRangeFinderUrlTc = ProstickRangeFinderUrlTcFromConfig;
        }
        String ProstickRangeFinderUrlScFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ProstickRangeFinderUrlSC");
        if (ProstickRangeFinderUrlScFromConfig != null && ProstickRangeFinderUrlScFromConfig.length() > 0) {
            Parameters.ProstickRangeFinderUrlSc = ProstickRangeFinderUrlScFromConfig;
        }
        String ProstickRangeFinderUrlEngFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ProstickRangeFinderUrlENG");
        if (ProstickRangeFinderUrlEngFromConfig != null && ProstickRangeFinderUrlEngFromConfig.length() > 0) {
            Parameters.ProstickRangeFinderUrlEng = ProstickRangeFinderUrlEngFromConfig;
        }

        // ShHk Connect Education
        String shHkConnectEducateUrlTcFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkConnectEducateUrlTC");
        if (shHkConnectEducateUrlTcFromConfig != null && shHkConnectEducateUrlTcFromConfig.length() > 0) {
            Parameters.shHkConnectEducateUrlTc = shHkConnectEducateUrlTcFromConfig;
        }
        String shHkConnectEducateUrlScFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkConnectEducateUrlSC");
        if (shHkConnectEducateUrlScFromConfig != null && shHkConnectEducateUrlScFromConfig.length() > 0) {
            Parameters.shHkConnectEducateUrlSc = shHkConnectEducateUrlScFromConfig;
        }
        String shHkConnectEducateUrlEngFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkConnectEducateUrlENG");
        if (shHkConnectEducateUrlEngFromConfig != null && shHkConnectEducateUrlEngFromConfig.length() > 0) {
            Parameters.shHkConnectEducateUrlEng = shHkConnectEducateUrlEngFromConfig;
        }

        // ShHkCompInfo Overview
        String shHkCompInfoOverviewUrlTcFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoOverviewUrlTC");
        if (shHkCompInfoOverviewUrlTcFromConfig != null && shHkCompInfoOverviewUrlTcFromConfig.length() > 0) {
            Parameters.shHkCompInfoOverviewUrlTc = shHkCompInfoOverviewUrlTcFromConfig;
        }
        String shHkCompInfoOverviewUrlScFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoOverviewUrlSC");
        if (shHkCompInfoOverviewUrlScFromConfig != null && shHkCompInfoOverviewUrlScFromConfig.length() > 0) {
            Parameters.shHkCompInfoOverviewUrlSc = shHkCompInfoOverviewUrlScFromConfig;
        }
        String shHkCompInfoOverviewUrlEngFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoOverviewUrlENG");
        if (shHkCompInfoOverviewUrlEngFromConfig != null && shHkCompInfoOverviewUrlEngFromConfig.length() > 0) {
            Parameters.shHkCompInfoOverviewUrlEng = shHkCompInfoOverviewUrlEngFromConfig;
        }

        // ShHkCompInfo Income Statement
        String shHkCompInfoIncomeStatementUrlTcFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoIncomeStatementUrlTC");
        if (shHkCompInfoIncomeStatementUrlTcFromConfig != null
                && shHkCompInfoIncomeStatementUrlTcFromConfig.length() > 0) {
            Parameters.shHkCompInfoIncomeStatementUrlTc = shHkCompInfoIncomeStatementUrlTcFromConfig;
        }
        String shHkCompInfoIncomeStatementUrlScFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoIncomeStatementUrlSC");
        if (shHkCompInfoIncomeStatementUrlScFromConfig != null
                && shHkCompInfoIncomeStatementUrlScFromConfig.length() > 0) {
            Parameters.shHkCompInfoIncomeStatementUrlSc = shHkCompInfoIncomeStatementUrlScFromConfig;
        }
        String shHkCompInfoIncomeStatementUrlEngFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoIncomeStatementUrlENG");
        if (shHkCompInfoIncomeStatementUrlEngFromConfig != null
                && shHkCompInfoIncomeStatementUrlEngFromConfig.length() > 0) {
            Parameters.shHkCompInfoIncomeStatementUrlEng = shHkCompInfoIncomeStatementUrlEngFromConfig;
        }

        // ShHkCompInfo Financial Position
        String shHkCompInfoFinancialPositionUrlTcFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoFinancialPositionUrlTC");
        if (shHkCompInfoFinancialPositionUrlTcFromConfig != null
                && shHkCompInfoFinancialPositionUrlTcFromConfig.length() > 0) {
            Parameters.shHkCompInfoFinancialPositionUrlTc = shHkCompInfoFinancialPositionUrlTcFromConfig;
        }
        String shHkCompInfoFinancialPositionUrlScFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoFinancialPositionUrlSC");
        if (shHkCompInfoFinancialPositionUrlScFromConfig != null
                && shHkCompInfoFinancialPositionUrlScFromConfig.length() > 0) {
            Parameters.shHkCompInfoFinancialPositionUrlSc = shHkCompInfoFinancialPositionUrlScFromConfig;
        }
        String shHkCompInfoFinancialPositionUrlEngFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoFinancialPositionUrlENG");
        if (shHkCompInfoFinancialPositionUrlEngFromConfig != null
                && shHkCompInfoFinancialPositionUrlEngFromConfig.length() > 0) {
            Parameters.shHkCompInfoFinancialPositionUrlEng = shHkCompInfoFinancialPositionUrlEngFromConfig;
        }

        // ShHkCompInfo Cash Flow
        String shHkCompInfoCashFlowUrlTcFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoCashFlowUrlTC");
        if (shHkCompInfoCashFlowUrlTcFromConfig != null && shHkCompInfoCashFlowUrlTcFromConfig.length() > 0) {
            Parameters.shHkCompInfoCashFlowUrlTc = shHkCompInfoCashFlowUrlTcFromConfig;
        }
        String shHkCompInfoCashFlowUrlScFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoCashFlowUrlSC");
        if (shHkCompInfoCashFlowUrlScFromConfig != null && shHkCompInfoCashFlowUrlScFromConfig.length() > 0) {
            Parameters.shHkCompInfoCashFlowUrlSc = shHkCompInfoCashFlowUrlScFromConfig;
        }
        String shHkCompInfoCashFlowUrlEngFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoCashFlowUrlENG");
        if (shHkCompInfoCashFlowUrlEngFromConfig != null && shHkCompInfoCashFlowUrlEngFromConfig.length() > 0) {
            Parameters.shHkCompInfoCashFlowUrlEng = shHkCompInfoCashFlowUrlEngFromConfig;
        }

        // ShHkCompInfo Financial Ratio
        String shHkCompInfoFinancialRatioUrlTcFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoFinancialRatioUrlTC");
        if (shHkCompInfoFinancialRatioUrlTcFromConfig != null && shHkCompInfoFinancialRatioUrlTcFromConfig.length() > 0) {
            Parameters.shHkCompInfoFinancialRatioUrlTc = shHkCompInfoFinancialRatioUrlTcFromConfig;
        }
        String shHkCompInfoFinancialRatioUrlScFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoFinancialRatioUrlSC");
        if (shHkCompInfoFinancialRatioUrlScFromConfig != null && shHkCompInfoFinancialRatioUrlScFromConfig.length() > 0) {
            Parameters.shHkCompInfoFinancialRatioUrlSc = shHkCompInfoFinancialRatioUrlScFromConfig;
        }
        String shHkCompInfoFinancialRatioUrlEngFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoFinancialRatioUrlENG");
        if (shHkCompInfoFinancialRatioUrlEngFromConfig != null
                && shHkCompInfoFinancialRatioUrlEngFromConfig.length() > 0) {
            Parameters.shHkCompInfoFinancialRatioUrlEng = shHkCompInfoFinancialRatioUrlEngFromConfig;
        }

        // shHkCompInfo Dividend
        String shHkCompInfoDividendUrlTcFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoDividendRecordsUrlTC");
        if (shHkCompInfoDividendUrlTcFromConfig != null && shHkCompInfoDividendUrlTcFromConfig.length() > 0) {
            Parameters.shHkCompInfoDividendUrlTc = shHkCompInfoDividendUrlTcFromConfig;
        }
        String shHkCompInfoDividendUrlScFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoDividendRecordsUrlSC");
        if (shHkCompInfoDividendUrlScFromConfig != null && shHkCompInfoDividendUrlScFromConfig.length() > 0) {
            Parameters.shHkCompInfoDividendUrlSc = shHkCompInfoDividendUrlScFromConfig;
        }
        String shHkCompInfoDividendUrlEngFromConfig = ResManager.getInstance()
                .getCompInfoUrlCfg("ShHkCompInfoDividendRecordsUrlENG");
        if (shHkCompInfoDividendUrlEngFromConfig != null && shHkCompInfoDividendUrlEngFromConfig.length() > 0) {
            Parameters.shHkCompInfoDividendUrlEng = shHkCompInfoDividendUrlEngFromConfig;
        }

    }

    public static void readAppConfigs() {

        readCompanyInfoConfig(); // Added it in V7.1. we will read it from SS.

        // String haveAShareAccessRight = ResManager.getInstance().getSystemCfg("haveAShareAccessRight");
        // if (haveAShareAccessRight != null && haveAShareAccessRight.equalsIgnoreCase("true")) {
        // Parameters.haveAShareAccessRight = true;
        // }

        String miqMenuBarAlignValue = ResManager.getInstance().getSystemCfg("MiqMenuBarAlign");
        if (miqMenuBarAlignValue != null && miqMenuBarAlignValue.length() > 0) {
            if (miqMenuBarAlignValue.equalsIgnoreCase("r")) {
                IQClient.setMiqMenuBarAlign(SwingConstants.RIGHT);
            } else if (miqMenuBarAlignValue.equalsIgnoreCase("l")) {
                IQClient.setMiqMenuBarAlign(SwingConstants.LEFT);
            }
        }
        String needPopFIQConfig = ResManager.getInstance().getSystemCfg("NeedPopFIQ");
        if (needPopFIQConfig != null && needPopFIQConfig.equalsIgnoreCase("false")) {
            IQClient.needPopFIQ = false;
        }

        String disclaimerMenuConfig = ResManager.getInstance().getSystemCfg("NeedDisclaimerMenu");
        if (disclaimerMenuConfig != null && disclaimerMenuConfig.equalsIgnoreCase("true")) {
            IQClient.disclaimerMenu = true;
        }

        String isHsbcNewsFilterConfig = ResManager.getInstance().getSystemCfg("NeedHsbcNewsFilter");
        if (isHsbcNewsFilterConfig != null && isHsbcNewsFilterConfig.equalsIgnoreCase("true")) {
            IQClient.isHsbcNewsFilter = true;
        }

        String isAdFromConfig = ResManager.getInstance().getSystemCfg("isAd");
        if (isAdFromConfig != null && isAdFromConfig.length() > 0) {
            if (isAdFromConfig.equalsIgnoreCase("Y")) {
                Parameters.isAD = true;
            } else if (isAdFromConfig.equalsIgnoreCase("N")) {
                Parameters.isAD = false;
            }
        }

        String isUndecoratedFullScreen = ResManager.getInstance().getSystemCfg("isUndecoratedFullScreen");
        if ("y".equalsIgnoreCase(isUndecoratedFullScreen)) {
            IQClient.isUndecoratedFullScreen = true;
        } else if ("n".equalsIgnoreCase(isUndecoratedFullScreen)) {
            IQClient.isUndecoratedFullScreen = false;
        }

        String isTestModelFromConfig = ResManager.getInstance().getSystemCfg("isTestModel");
        if (isTestModelFromConfig != null && isTestModelFromConfig.length() > 0) {
            if (isTestModelFromConfig.equalsIgnoreCase("Y")) {
                Parameters.isTestModel = true;
            } else if (isTestModelFromConfig.equalsIgnoreCase("N")) {
                Parameters.isTestModel = false;
            }
        }

        String isTestFid = ResManager.getInstance().getSystemCfg("isTestFid");
        if (isTestFid != null && isTestFid.length() > 0) {
            if (isTestFid.equalsIgnoreCase("Y")) {
                Parameters.isTest = true;
            } else if (isTestFid.equalsIgnoreCase("N")) {
                Parameters.isTest = false;
            }
        }

        if(Parameters.isTestModel) {
        	String newsCategory4Filter_cfg=ResManager.getInstance().getSystemCfg("NewsCategory4Filter");
        	if (newsCategory4Filter_cfg != null && newsCategory4Filter_cfg.length() > 0) {
        		Parameters.NewsCategory4Filter = newsCategory4Filter_cfg;
        	}
        }
        
        String NotFreeAHDate = ResManager.getInstance().getSystemCfg("NotFreeAHDate");
        if (NotFreeAHDate != null && NotFreeAHDate.length() > 0) {
                Parameters.NotFreeAHDate = NotFreeAHDate;
        }

        
        String isTestFutureMonthFromConfig = ResManager.getInstance().getSystemCfg("isTestFutureMonth");
        if (isTestFutureMonthFromConfig != null && isTestFutureMonthFromConfig.length() > 0) {
            if (isTestFutureMonthFromConfig.equalsIgnoreCase("Y")) {
                Parameters.isTestFutureMonth = true;
            } else if (isTestFutureMonthFromConfig.equalsIgnoreCase("N")) {
                Parameters.isTestFutureMonth = false;
            }
        }

        String adTableUrlFromConfig = ResManager.getInstance().getSystemCfg("ADTableUrl");
        if (adTableUrlFromConfig != null && adTableUrlFromConfig.length() > 0) {
            Parameters.adTableUrl = adTableUrlFromConfig;
        }

        String adLogoUrlFromConfig = ResManager.getInstance().getSystemCfg("ADLogoUrl");
        if (adLogoUrlFromConfig != null && adLogoUrlFromConfig.length() > 0) {
            Parameters.adLogoUrl = adLogoUrlFromConfig;
        }

        parseDisableCookie();
        parseTestMask();
        parsePrintMessageCategory();

        String colorStyleFromCfg = ResManager.getInstance().getSystemCfg("nominalChgColor");
        if (colorStyleFromCfg != null && colorStyleFromCfg.length() > 0) {
            Parameters.nominalChgColor = 0;
            try {
                Parameters.nominalChgColor = Integer.parseInt(colorStyleFromCfg);
            } catch (NumberFormatException nfe) {
                Parameters.nominalChgColor = 0;
            }
            if (Parameters.nominalChgColor == 1) {
                Parameters.isNewColorStyle = true;
            } else {
                Parameters.isNewColorStyle = false;
            }
        }

        String startupModeFromConfig = ResManager.getInstance().getSystemCfg("startupMode");

        if (startupModeFromConfig != null && startupModeFromConfig.length() > 0) {
            Parameters.isHTA_Mode = false;
            if (startupModeFromConfig.equalsIgnoreCase("hta")) {
                Parameters.isHTA_Mode = true;
            } else {
                // Parameters.isHTAMode = false;
                int pmc = 0;
                try {
                    pmc = Integer.parseInt(startupModeFromConfig);
                } catch (NumberFormatException nfe) {
                    pmc = 0;
                }

                int mode = pmc & 0x01;

                if (mode != 0) {
                    Parameters.isHTA_Mode = true;

                } else {
                    Parameters.isHTA_Mode = false;
                }

                // int tvbMode = pmc & 0x02;
                // if (tvbMode != 0) {
                // Parameters.isTVB_Mode = true;
                // } else {
                // Parameters.isTVB_Mode = false;
                // }
            }
        }
        
        String TestAcessRight  = ResManager.getInstance().getSystemCfg("TestAcessRight");
        if (Parameters.isTestModel && (TestAcessRight != null && TestAcessRight.length() > 0)) {
            int ac = 0;
            try {
            	ac = Integer.parseInt(TestAcessRight);
            } catch (NumberFormatException nfe) {
                ac = 0;
            }
            
            if((ac & 0x01) != 0) {
            	Parameters.hasSZAccessRight =  true;
            }

            if((ac & 0x02) != 0) {
            	Parameters.hasSHAccessRight =  true;
            }
            
            if((ac & 0x04) != 0) {
            	Parameters.hasProstickRight =  true;
            }
        }
        

    }

    private static String parseParameter4String(String para, int readFrom) {
        String ret_str = null;

        if ((readFrom & Parameters.READ_CFG) != 0) {
            ret_str = ResManager.getInstance().getSystemCfg(para);
        }

        if (applet != null && ((readFrom & Parameters.READ_APPLE) != 0)) {
            String applet_str = applet.getParameter(para);
            if (applet_str != null && applet_str.length() > 0) {
                ret_str = applet_str;
            }
        }

        return ret_str;
    }

    private static int parseParameter4Int(String para, int readFrom) {
        int mask = 0;

        String testMask = parseParameter4String(para, readFrom);

        if (testMask != null && testMask.length() > 0) {
            try {
                mask = Integer.parseInt(testMask);
            } catch (NumberFormatException nfe) {
                mask = 0;
            }
        }

        return mask;
    }

    private static void parsePrintMessageCategory() {
        int pmc = parseParameter4Int("PrintCategory", Parameters.READ_BOTH);
        int focus = pmc & 0x01;

        if (focus != 0) {
            Parameters.isprint_focus = true;
        } else {
            Parameters.isprint_focus = false;
        }

        int httpReq = pmc & 0x02;
        if (httpReq != 0) {
            Parameters.isprint_httpReq = true;
        } else {
            Parameters.isprint_httpReq = false;
        }

        int dataLoading = pmc & 0x04;
        if (dataLoading != 0) {
            Parameters.isprint_dataLoading = true;
        } else {
            Parameters.isprint_dataLoading = false;
        }

        int proxyLogin = pmc & 0x08;

        if (proxyLogin != 0) {
            Parameters.isprint_proxyLogin = true;
        } else {
            Parameters.isprint_proxyLogin = false;
        }

        int print_key = pmc & 0x10;
        // int a = 0x16;
        if (print_key != 0) {
            Parameters.isprint_key = true;
        } else {
            Parameters.isprint_key = false;
        }

        int print_exception = pmc & 0x20;
        if (print_exception != 0) {
            Parameters.isPrint_exception = true;
        } else {
            Parameters.isPrint_exception = false;
        }

        int isprint_reconn = pmc & 0x40;
        if (isprint_reconn != 0) {
            Parameters.isprint_reconn_TCP = true;
        } else {
            Parameters.isprint_reconn_TCP = false;
        }
        
        int isprint_reconn_HttpChart = pmc & 0x80;
        if (isprint_reconn_HttpChart != 0) {
            Parameters.isprint_reconn_HttpChart = true;
        } else {
            Parameters.isprint_reconn_HttpChart = false;
        }
        
        int isprint_resize = pmc & 0x100;
        if (isprint_resize != 0) {
            Parameters.isprint_resize = true;
        } else {
            Parameters.isprint_resize = false;
        }
        
        int isprint_FrameToFront = pmc & 0x200;
        if (isprint_FrameToFront != 0) {
            Parameters.isprint_FrameToFront = true;
        } else {
            Parameters.isprint_FrameToFront = false;
        }
        
    }

    private static void parseDisableCookie() {
        Parameters.disableCookieCategory = parseParameter4Int("disableCookie", Parameters.READ_BOTH);
    }

    public static void parseRatio_4K() {
        Parameters.ratio_4k = parseParameter4Int("Ratio_4K", Parameters.READ_CFG);
    }
    
    private static void parseTestMask() {

        int mask = parseParameter4Int("testMask", Parameters.READ_CFG);

        Parameters.loadingTest = ((mask & 0x01) != 0);
        Parameters.isTestIndex = ((mask & 0x02) != 0);
        Parameters.isTest_3dp = ((mask & 0x04) != 0);
        Parameters.isTest_HK_ChartSever = ((mask & 0x08) != 0);
        Parameters.isTestForxPrevLastPrice = ((mask & 0x16) != 0);
        // Parameters.isFixedScreenList = ((mask & 0x16) != 0);
    }

    public static void printKey(String str) {
        if (!Parameters.isprint_key)
            return;

        Date date = new Date();
        // SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmm");
        String realDate = sfd4Date.format(date);

        String printout = realDate + "\t" + str;
        System.err.println(printout);

        // isprint = !isprint;
    }

    public static void printException(String str) {
        if (!Parameters.isPrint_exception)
            return;

        Date date = new Date();
        // SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmm");
        String realDate = sfd4Date.format(date);

        String printout = realDate + "\t Exception: " + str;
        System.err.println(printout);
    }

    public static void main(String[] args) {
        int N_MORNING_OPEN_T = 915;
        int N_MORNING_OPEN_T1 = 1700;
        int charType[] = { 5, 15, 30, 60 };
        int expected_T[] = { 920, 930, 930, 1000 };

        int expected_T1[] = { 1705, 1715, 1730, 1800 };

        for (int i = 0; i < 4; i++) {
            int groupingTime = GroupingController.group4BeforeMorningOpen_F(N_MORNING_OPEN_T, charType[i]);
            System.err.println("OPEN_T =" + N_MORNING_OPEN_T + "\t CharType=" + charType[i] + "\t groupingTime="
                    + groupingTime + "\t exptected =" + expected_T[i]);
        }

        for (int i = 0; i < 4; i++) {
            int groupingTime = GroupingController.group4BeforeMorningOpen_F(N_MORNING_OPEN_T1, charType[i]);
            System.err.println("OPEN_T =" + N_MORNING_OPEN_T1 + "\t CharType=" + charType[i] + "\t groupingTime="
                    + groupingTime + "\t exptected =" + expected_T1[i]);
        }
    }

    private static LookAndFeel defUI = UIManager.getLookAndFeel();

    public static void setDefaultUI() {

        try {
            UIManager.setLookAndFeel(defUI);
        } catch (Exception e) {
            System.out.println("Exception:" + e);
        }

    }

    public static void setCrossPlatformUI() {

        String look = UIManager.getCrossPlatformLookAndFeelClassName();

        // System.err.println("look in Xp or Mac =" + look);

        try {
            UIManager.setLookAndFeel(look);
        } catch (Exception e) {
            System.out.println("Exception:" + e);
        }

    }
}

class IQ_KeyEventDispatcher implements KeyEventDispatcher {
    boolean handleKeyEvent(KeyEvent e) {

        String keyString = "";

        int id = e.getID();
        if (id == KeyEvent.KEY_TYPED) {
            char c = e.getKeyChar();
            keyString = "key character = '" + c + "'";
        } else {
            int keyCode = e.getKeyCode();
            // String hexString =Integer.toHexString(keyCode);
            // System.err.println("keyCode=" + keyCode +" \t hexString=" + hexString);

            keyString = "key code = " + keyCode + " (" + KeyEvent.getKeyText(keyCode) + ")";
        }

        Parameters.printKey(keyString);

        return ConvertKeyEvent(e);
    }

    public boolean ConvertKeyEvent(KeyEvent e) {
        int keyCode = e.getKeyCode();
        char keyChar = e.getKeyChar();

        if (keyCode == KeyEvent.VK_DELETE) {
            keyCode = KeyEvent.VK_BACK_SPACE;
            e.setKeyCode(keyCode);
        }

        if (keyChar == KeyEvent.VK_DELETE) {
            keyChar = KeyEvent.VK_BACK_SPACE;
            e.setKeyChar(keyChar);
        }

        return false;
    }

    public boolean dispatchKeyEvent(KeyEvent e) {
        return handleKeyEvent(e);
    }
}