package com.etnet.ui.miq.medsinglequote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.StaticConst;
import com.etnet.network.Sender;
import com.etnet.network.http.HTTPConnectController.ReqTypeOfChart;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQLayer;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQTabbedPane;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.miq.medsinglequote.MedDTDCShare.MedDTDCTabPanel;
import com.etnet.ui.singlequote.BidAskSummaryPanel;
import com.etnet.ui.singlequote.SendFiveMinChartReq;
import com.etnet.ui.singlequote.TransactionPanel;
import com.etnet.ui.singlequote.casvcm.CASVCMTabPanel.CASVCMType;
import com.etnet.ui.singlequote.casvcm.miq.MiqCASVCMTabPanel;
import com.etnet.ui.translog.Util;

public class MedSingleQuoteScreen extends Screen implements SendFiveMinChartReq {
    MedHeaderPanel headerPanel;

    IQLayer commonDataLayer;
    CommonDataPanel_Stk commonDataPanel_Stock;
    CommonDataPanel_War commonDataPanel_War;
    CommonDataPanel_CBBC commonDataPanel_CBBC;

    BidAskSummaryPanel bidAskSummaryPanel;
    TransactionPanel transactionPanel;
    JPanel spacePanel;

    IQLayer analyticalDataLayer;
    AnalyticalDataPanel_Stk analyticalDataPanel_Stk;
    AnalyticalDataPanel_War analyticalDataPanel_War;
    AnalyticalDataPanel_CBBC analyticalDataPanel_CBBC;

    IQTabbedPane tabbedPane;
    MedBrokerNameTabPanel brokerNameTab;
    MedAShareQuoteTabPanel aShareQuoteTab;
    MedOutQtyLPChartTabPanel outQtyLPChartTab;

    MedRelatedNewsDataTabPanel_Stock relatedNewsDataTab_Stk;
    MedRelatedNewsDataTabPanel_War relatedNewsDataTab_War;
    MedRelatedNewsDataTabPanel_CBBC relatedNewsDataTab_CBBC;

    MedChartTabPanel_Stock chartTab_Stk;
    MedChartTabPanel_War chartTab_War;
    MedChartTabPanel_CBBC chartTab_CBBC;

    MedDTDCTabPanel dtdcTab;

    MiddlePanel middlePanel; // Control layout panel; added by Rocky

    String[] brokerNameTxt = new String[3];
    String[] newsTxt = new String[3];
    String[] chartTxt = new String[3];
    String[] AShareQuoteTxt = new String[3];
    String[] outQtyLPChartTxt = new String[3];
    String[] DTDCTabTxt = new String[3];
    String[] CASVCMTTxt = new String[3];

    // enable tab list
    private List<TabPanel> bigEnableTabList_Stock = new ArrayList<TabPanel>();
    private List<TabPanel> bigEnableTabList_AShare = new ArrayList<TabPanel>();
    private List<TabPanel> bigEnableTabList_War = new ArrayList<TabPanel>();
    private List<TabPanel> bigEnableTabList_CBBC = new ArrayList<TabPanel>();
    private List<TabPanel> bigEnableTabList_SDTDC = new ArrayList<TabPanel>();
    private List<TabPanel> bigEnableTabList_ADTDC = new ArrayList<TabPanel>();

    private Map<Integer, TabPanel> brokerNameMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> chartMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> newsDataMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> aShareQuoteMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> outQtyLPChartMap = new HashMap<Integer, TabPanel>();
    private Map<TabPanel, Map<Integer, TabPanel>> bigTabbedPanelMap = new HashMap<TabPanel, Map<Integer, TabPanel>>();
    private Map<Integer, TabPanel> DTDCMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> CASVCMMap = new HashMap<Integer, TabPanel>();
    private TabPanel bigTabbedPanelSession_Stock;
    private TabPanel bigTabbedPanelSession_War;
    private TabPanel bigTabbedPanelSession_AShare;

    private TabPanel bigTabbedPanelSession_CBBC;
    
    private TabPanel bigTabbedPanelSession_SDTDC;
    private TabPanel bigTabbedPanelSession_ADTDC;

    private String currHCode = "";
    private String currACode = "";
    private String currUnderlyingCode = "";
    private String currIndustryCode = "";

    private String currDTDCCode = "";
    private String mainCurrency = "";
    private double mainNominal = -1;
    private long mainTurnover = 0;
    private long mainVolume = 0;

//    boolean alreadySubFiveChart4Future = false;
     
    public String getMainCurrency() {
        return this.mainCurrency;
    }

    public double getMainNominal() {
        return this.mainNominal;
    }

    public long getMainTurnover() {
        return this.mainTurnover;
    }

    public long getMainVolume() {
        return this.mainVolume;
    }

    private int currSecType = DataLoadScreen.SEC_TYPE_STOCK;
    private boolean currHasAShare = false;

    private boolean currHasDTDC = false;

    private Set<String> fieldSet = new HashSet<String>();
   // private Set<String> codeSet = new HashSet<String>();

    private MiqCASVCMTabPanel CASVCMTabPanel;

    public MedSingleQuoteScreen(Integer ID) {
        super(ID);
        this.setScreenViewType(ScreenViewType.MIQ);
        this.createGUI();
        setCdSearchJPanel(headerPanel.cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
        fieldSet.add("I5S1");
    }

    
    public void subFiveChart4Future(String newCode, boolean isSendHttpReqset) {
    	 int newSecType = Util.getSecType(newCode);
    	 
    	//isSendHttpReqset =  isSendHttpReqset || !this.alreadySubFiveChart4Future;
    	 
   	    final Set<String> codeSet1 = new HashSet<String>();  //for HSI
   	    final Set<String> codeSet2 = new HashSet<String>();  //for Future
    	codeSet1.clear();
        codeSet1.add("HSIS.HSI");
        
        if (newSecType == DataLoadScreen.SEC_TYPE_STOCK)
            chartTab_Stk.addCode1("HSIS.HSI");
        else if (newSecType == DataLoadScreen.SEC_TYPE_WARR)
            chartTab_War.addCode1("HSIS.HSI");
        else if (newSecType == DataLoadScreen.SEC_TYPE_CBBC)
            chartTab_CBBC.addCode1("HSIS.HSI");
        else
            chartTab_Stk.addCode1("HSIS.HSI");
        
        if (isSendHttpReqset) {
	        Thread t1 = new Thread(new Runnable() {
	            public void run() {
	                commandController.subscribeChart(new Vector<String>(codeSet1), new Vector<String>(fieldSet),
	                                                 MedSingleQuoteScreen.this, ReqTypeOfChart.Index,
	                                                 Sender.COMMAND_ADD_BOTH);
	            }
	        });
	        t1.start();
        }
        // codeSet.remove("HSI");
        List<String> monthList = StaticDataController.getFutureMonth("HSI");
        if (monthList != null) {
            Collections.sort(monthList);
            codeSet2.clear();
            codeSet2.add("HSI." + monthList.get(0));

            chartTab_Stk.removeCode1("HSI." + monthList.get(0));
            chartTab_CBBC.removeCode1("HSI." + monthList.get(0));
            chartTab_War.removeCode1("HSI." + monthList.get(0));
            
            if (newSecType == DataLoadScreen.SEC_TYPE_STOCK)
                chartTab_Stk.addCode1("HSI." + monthList.get(0));
            else if (newSecType == DataLoadScreen.SEC_TYPE_WARR)
                chartTab_War.addCode1("HSI." + monthList.get(0));
            else if (newSecType == DataLoadScreen.SEC_TYPE_CBBC)
                chartTab_CBBC.addCode1("HSI." + monthList.get(0));
            else
                chartTab_Stk.addCode1("HSI." + monthList.get(0));
			
            if(isSendHttpReqset){
	            Thread t2 = new Thread(new Runnable() {
	                public void run() {
	                    commandController.subscribeChart(new Vector<String>(codeSet2), new Vector<String>(fieldSet),
	                                                     MedSingleQuoteScreen.this, ReqTypeOfChart.Future,
	                                                     Sender.COMMAND_ADD_BOTH);
	                }
	            });
	            t2.start();
            }
        }
        
        // this.alreadySubFiveChart4Future = true;
    }
    
    public void subFiveChart(String newCode) {
//        codeSet.clear();
    	final Set<String> codeSet = new HashSet<String>();
        codeSet.add(newCode);
        int newSecType = Util.getSecType(newCode);
        if (newSecType == DataLoadScreen.SEC_TYPE_STOCK)
            chartTab_Stk.addCode(newCode);
        else if (newSecType == DataLoadScreen.SEC_TYPE_WARR)
            chartTab_War.addCode(newCode);
        else if (newSecType == DataLoadScreen.SEC_TYPE_CBBC)
            chartTab_CBBC.addCode(newCode);
        else
            chartTab_Stk.addCode(newCode);
        
        Thread t = new Thread(new Runnable() {
            public void run() {
                commandController.subscribeChart(new Vector<String>(codeSet), new Vector<String>(fieldSet),
                                                 MedSingleQuoteScreen.this, ReqTypeOfChart.Stock,
                                                 Sender.COMMAND_ADD_BROADCAST);
            }
        });
        
        t.start();
        
    }

    public void unsubFiveChart4Future(String newCode) {
    	
    	// this.alreadySubFiveChart4Future = false;
    	
    	final Set<String> codeSet = new HashSet<String>();
        codeSet.clear();
        
        int newSecType = Util.getSecType(newCode);
        String codefuture = "";
        
        List<String> monthList = StaticDataController.getFutureMonth("HSI");
        if (monthList != null) {
            Collections.sort(monthList);
            codefuture = "HSI." + monthList.get(0);
            if (newSecType == DataLoadScreen.SEC_TYPE_STOCK)
                chartTab_Stk.removeCode1(codefuture);
            else if (newSecType == DataLoadScreen.SEC_TYPE_WARR)
                chartTab_War.removeCode1(codefuture);
            else if (newSecType == DataLoadScreen.SEC_TYPE_CBBC)
                chartTab_CBBC.removeCode1(codefuture);
            else
                chartTab_Stk.removeCode1(codefuture);
            codeSet.clear();
            codeSet.add(codefuture);
            commandController.unsubscribeChart(new Vector<String>(codeSet), new Vector<String>(fieldSet), this);
        }
        codeSet.clear();
        codeSet.add("HSIS.HSI");
        if (newSecType == DataLoadScreen.SEC_TYPE_STOCK)
            chartTab_Stk.removeCode1("HSIS.HSI");
        else if (newSecType == DataLoadScreen.SEC_TYPE_WARR)
            chartTab_War.removeCode1("HSIS.HSI");
        else if (newSecType == DataLoadScreen.SEC_TYPE_CBBC)
            chartTab_CBBC.removeCode1("HSIS.HSI");
        else
            chartTab_Stk.removeCode1("HSIS.HSI");
        commandController.unsubscribeChart(new Vector<String>(codeSet), new Vector<String>(fieldSet), this);
        codeSet.clear();
    }
    
    public void unsubFiveChart(String newCode) {
    	final Set<String> codeSet = new HashSet<String>();
        codeSet.clear();
        codeSet.add(newCode);
        int newSecType = Util.getSecType(newCode);
        commandController.unsubscribeChart(new Vector<String>(codeSet), new Vector<String>(fieldSet), this);
        
        
        if (newSecType == DataLoadScreen.SEC_TYPE_STOCK)
            chartTab_Stk.removeCode(newCode);
        else if (newSecType == DataLoadScreen.SEC_TYPE_WARR)
            chartTab_War.removeCode(newCode);
        else if (newSecType == DataLoadScreen.SEC_TYPE_CBBC)
            chartTab_CBBC.removeCode(newCode);
        else
            chartTab_Stk.removeCode(newCode);
        codeSet.clear();
        
    }

    /**
     * Change security code.
     * 
     * @param newCode
     *  In MIQ We always Try to send HTTP Request to HTTP Chart Server at this place. So we set isSendHttpReqset = true.
     */
    public void changeSecCode(String newCode) {
    	
       //  System.err.println("[" + this.getClass().getSimpleName() +"] same security code !" + "\t  newCode=" + newCode);
    	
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

       // int prvSecType = Util.getSecType(currHCode);
       // prvSecType = (prvSecType == DataLoadScreen.SEC_TYPE_NONE) ? DataLoadScreen.SEC_TYPE_STOCK : prvSecType;
        
        /* remove request */
        this.doRequest(false);
        codeToFieldPanelMap.clear();

        // Five minute chart remove request
        this.unsubFiveChart(currHCode);

        int newSecType = Util.getSecType(newCode);
        newSecType = (newSecType == DataLoadScreen.SEC_TYPE_NONE) ? DataLoadScreen.SEC_TYPE_STOCK : newSecType;

        boolean newHasAShare = false;
        currACode = null;
        currIndustryCode = null;

        boolean newHasDTDC = false;
        currDTDCCode = null;

        if (newSecType == DataLoadScreen.SEC_TYPE_STOCK) {
            currIndustryCode = StaticDataController.getIndustryCode(newCode);
            currACode = StaticDataController.getAShareCode(newCode);
            currDTDCCode = StaticDataController.getDTDCCode(newCode);
            boolean NOT_FREE_AH = true;  // it is always equal true after 2019
            if ((currACode != null) && (!currACode.trim().equals("")) && !NOT_FREE_AH) {
                newHasAShare = true;
            }
        } else if ((newSecType == DataLoadScreen.SEC_TYPE_WARR) || (newSecType == DataLoadScreen.SEC_TYPE_CBBC)) {
            currUnderlyingCode = StaticDataController.getUnderlyingCode(newCode);
            commonDataPanel_War.changeSecCode(newCode);
        }

        if ((currDTDCCode != null) && (!currDTDCCode.trim().equals(""))) {
            newHasDTDC = true;
        }

        commonDataLayer.switchLayer(newSecType);
        analyticalDataLayer.switchLayer(newSecType);
        CASVCMType newCASVCMType = Util.getCASVCMType(newCode);
        this.createDynamicTabs(newSecType, newHasAShare, newHasDTDC, newCASVCMType);
        this.clearData();
        headerPanel.changeSecCode(newCode);

        currHCode = newCode;
        this.currSecType = newSecType;
        this.currHasAShare = newHasAShare;
        this.currHasDTDC = newHasDTDC;

        TabPanel activeTabPanel = tabbedPane.getActiveTabPanel();
        if ((activeTabPanel == relatedNewsDataTab_Stk) || (activeTabPanel == relatedNewsDataTab_War)
                || (activeTabPanel == relatedNewsDataTab_CBBC)) {
            activeTabPanel.changeSecCode();
        }

        /* Chart */
        switch (currSecType) {
        case DataLoadScreen.SEC_TYPE_WARR: {
            chartTab_War.changeSecCode();
            outQtyLPChartTab.changeSecCode();
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
            chartTab_CBBC.changeSecCode();
            outQtyLPChartTab.changeSecCode();
            break;
        }
        default: {
            if (currHasAShare) {
                chartTab_Stk.changeSecCode();
                aShareQuoteTab.changeSecCode();
            } else {
                chartTab_Stk.changeSecCode();
            }
            if (currHasDTDC) {
                dtdcTab.changeSecCode();
            }
            break;
        }
        }

        commonDataPanel_Stock.changeDisplayLabel(newCode);
        headerPanel.regFieldsToScreen(false);
        commonDataLayer.regFieldsToScreen(false);
        bidAskSummaryPanel.regFieldsToScreen(false);
        transactionPanel.regFieldsToScreen(false);
        analyticalDataLayer.regFieldsToScreen(false);
        tabbedPane.regFieldsToScreen(false);
        headerPanel.addHistory(newCode);
        /* add request */
        this.doRequest(true);

        // In MIQ We always Try to send HTTP Request to HTTP Chart Server at this place. So we set isSendHttpReqset = true.
        // The reason is below. 
        // In Data Layer, the function of subsribeChart() will check Whether the retrieved data of FID = I5S1 in Cache or not.  
        // If the FID = I5S1 in Cache, then we do not send out the HTTP Chart Request. 
        // Of course the TCP request will send out.  
    	boolean isSendHttpReqset = true;
    	subFiveChart4Future(newCode,isSendHttpReqset);

//        if(prvSecType != newSecType){
//        }else {
//        	boolean isSendHttpReqset = false;
//        	subFiveChart4Future(newCode, isSendHttpReqset);
//        }
    }

    /**
     * Add in version 7.8 by David
     * 
     * @param newCode
     * @param newSecType
     */
    private void dynamicCreateCASVCMTab(CASVCMType type) {
        if (type != CASVCMType.NONE) {
            if (!tabbedPane.getEnableTabList().contains(this.CASVCMTabPanel)) {
                tabbedPane.getEnableTabList().add(bigEnableTabList_Stock.size(), this.CASVCMTabPanel);
                this.CASVCMTabPanel.layoutByType(type);
            }
        }
    }

    @Override
    public String getCodeForController() {
        return currHCode;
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

    public void setBigTabbedPanelSession_Stock(TabPanel bigTabbedPanelSession_Stock) {
        if (bigTabbedPanelSession_Stock != this.CASVCMTabPanel) {
            this.bigTabbedPanelSession_Stock = bigTabbedPanelSession_Stock;
        }
    }

    public void setBigTabbedPanelSession_CBBC(TabPanel bigTabbedPanelSession_CBBC) {
        if (bigTabbedPanelSession_CBBC != this.CASVCMTabPanel) {
            this.bigTabbedPanelSession_CBBC = bigTabbedPanelSession_CBBC;
        }
    }

    public void setBigTabbedPanelSession_War(TabPanel bigTabbedPanelSession_war) {
        if (bigTabbedPanelSession_war != this.CASVCMTabPanel) {
            this.bigTabbedPanelSession_War = bigTabbedPanelSession_war;
        }
    }

    
    public void setBigTabbedPanelSession_AShare(TabPanel bigTabbedPanelSession_AShare) {
        if (bigTabbedPanelSession_AShare != this.CASVCMTabPanel) {
            this.bigTabbedPanelSession_AShare = bigTabbedPanelSession_AShare;
        }
    }

    public void setBigTabbedPanelSession_SDTDC(TabPanel bigTabbedPanelSession_SDTDC) {
        if (bigTabbedPanelSession_SDTDC != this.CASVCMTabPanel) {
            this.bigTabbedPanelSession_SDTDC = bigTabbedPanelSession_SDTDC;
        }
    }

    public void setBigTabbedPanelSession_ADTDC(TabPanel bigTabbedPanelSession_ADTDC) {
        if (bigTabbedPanelSession_ADTDC != this.CASVCMTabPanel) {
            this.bigTabbedPanelSession_ADTDC = bigTabbedPanelSession_ADTDC;
        }
    }

    /**
     * According to security type creating dynamic tab for IQTabbedPanel.
     * 
     * @param newSecType
     * @param newHasAShare
     */
    private void createDynamicTabs(int newSecType, boolean newHasAShare, boolean newHasDTDC, CASVCMType newCASVCMType) {
        TabPanel oldTabPane = tabbedPane.getActiveTabPanel();
        switch (currSecType) {
        case DataLoadScreen.SEC_TYPE_WARR: {
            setBigTabbedPanelSession_War(oldTabPane);
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
            setBigTabbedPanelSession_CBBC(oldTabPane);
            break;
        }
        default: // treat other type as stock type
        {
            if ((currHasAShare) && (currHasDTDC)) {
                setBigTabbedPanelSession_ADTDC(oldTabPane);
            } else if ((currHasAShare) && (!currHasDTDC)) {
                setBigTabbedPanelSession_AShare(oldTabPane);
            } else if ((!currHasAShare) && (currHasDTDC)) {
                setBigTabbedPanelSession_SDTDC(oldTabPane);
            } else {
                setBigTabbedPanelSession_Stock(oldTabPane);
            }
            break;
        }
        }
        tabbedPane.getEnableTabList().remove(this.CASVCMTabPanel);
        TabPanel currBigTab = null;
        switch (newSecType) {
        case DataLoadScreen.SEC_TYPE_WARR: {
            tabbedPane.setEnableTabList(bigEnableTabList_War);

            currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_War, bigTabbedPanelMap);
            setBigTabbedPanelSession_War(currBigTab);
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
            tabbedPane.setEnableTabList(bigEnableTabList_CBBC);

            currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_CBBC, bigTabbedPanelMap);
            setBigTabbedPanelSession_CBBC(currBigTab);
            break;
        }
        default: // treat other type as stock type
        {
            if ((newHasDTDC) && (newHasAShare)) {
                tabbedPane.setEnableTabList(bigEnableTabList_ADTDC);
                currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_ADTDC, bigTabbedPanelMap);
                setBigTabbedPanelSession_ADTDC(currBigTab);
            } else if ((newHasDTDC) && (!newHasAShare)) {
                tabbedPane.setEnableTabList(bigEnableTabList_SDTDC);
                currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_SDTDC, bigTabbedPanelMap);
                setBigTabbedPanelSession_SDTDC(currBigTab);
            } else if ((!newHasDTDC) && (newHasAShare)) {
                tabbedPane.setEnableTabList(bigEnableTabList_AShare);
                currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_AShare, bigTabbedPanelMap);
                setBigTabbedPanelSession_AShare(currBigTab);
            } else {
                tabbedPane.setEnableTabList(bigEnableTabList_Stock);
                currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_Stock, bigTabbedPanelMap);
                setBigTabbedPanelSession_Stock(currBigTab);
            }
            break;
        }
        }
        this.dynamicCreateCASVCMTab(newCASVCMType);
        if (oldTabPane == this.CASVCMTabPanel && newCASVCMType != CASVCMType.NONE) {
            tabbedPane.setActiveTab(this.CASVCMTabPanel);
        } else {
            tabbedPane.setActiveTab(currBigTab);
        }
        tabbedPane.revalidate();
        tabbedPane.repaint();

        // add for seprated mode
        if (tabbedPane.isSeparated()) {
            JComponent tabHeader = tabbedPane.getTabHeader();
            tabHeader.revalidate();
            tabHeader.repaint();
        }
/*
        // Added by Rocky to active the currentTab. 
         if(oldTabPane != currBigTab)
        {
        	// oldTabPane.inactive();
        	// chartTab_War and chartTab_CBBC share the same session.  
        	oldTabPane.clearData();
        	oldTabPane.setActive(false);
        	oldTabPane.setActive(false);
        		
        	if(currBigTab == this.chartTab_War || currBigTab == this.chartTab_CBBC
        			|| currBigTab == this.chartTab_Stk){
        		currBigTab.setActive(false);
        		currBigTab.active();
        	}
        }
*/		
    }

    private void configTabbedPanelMap() {
        // Broker Name
        brokerNameMap.put(DataLoadScreen.SEC_TYPE_STOCK, brokerNameTab);
        brokerNameMap.put(DataLoadScreen.SEC_TYPE_WARR, brokerNameTab);
        brokerNameMap.put(DataLoadScreen.SEC_TYPE_CBBC, brokerNameTab);
        bigTabbedPanelMap.put(brokerNameTab, brokerNameMap);

        // News Data
        newsDataMap.put(DataLoadScreen.SEC_TYPE_STOCK, relatedNewsDataTab_Stk);
        newsDataMap.put(DataLoadScreen.SEC_TYPE_WARR, relatedNewsDataTab_War);
        newsDataMap.put(DataLoadScreen.SEC_TYPE_CBBC, relatedNewsDataTab_CBBC);
        bigTabbedPanelMap.put(relatedNewsDataTab_Stk, newsDataMap);
        bigTabbedPanelMap.put(relatedNewsDataTab_War, newsDataMap);
        bigTabbedPanelMap.put(relatedNewsDataTab_CBBC, newsDataMap);

        // Chart
        chartMap.put(DataLoadScreen.SEC_TYPE_STOCK, chartTab_Stk);
        chartMap.put(DataLoadScreen.SEC_TYPE_WARR, chartTab_War);
        chartMap.put(DataLoadScreen.SEC_TYPE_CBBC, chartTab_CBBC);
        bigTabbedPanelMap.put(chartTab_Stk, chartMap);
        bigTabbedPanelMap.put(chartTab_War, chartMap);
        bigTabbedPanelMap.put(chartTab_CBBC, chartMap);

        // A-Share Quote
        aShareQuoteMap.put(DataLoadScreen.SEC_TYPE_STOCK, aShareQuoteTab);
        aShareQuoteMap.put(DataLoadScreen.SEC_TYPE_WARR, aShareQuoteTab);
        aShareQuoteMap.put(DataLoadScreen.SEC_TYPE_CBBC, aShareQuoteTab);
        bigTabbedPanelMap.put(aShareQuoteTab, aShareQuoteMap);

        // OutQty LP Chart
        outQtyLPChartMap.put(DataLoadScreen.SEC_TYPE_STOCK, outQtyLPChartTab);
        outQtyLPChartMap.put(DataLoadScreen.SEC_TYPE_WARR, outQtyLPChartTab);
        outQtyLPChartMap.put(DataLoadScreen.SEC_TYPE_CBBC, outQtyLPChartTab);
        bigTabbedPanelMap.put(outQtyLPChartTab, outQtyLPChartMap);

        // DTDC Map
        DTDCMap.put(DataLoadScreen.SEC_TYPE_STOCK, dtdcTab);
        DTDCMap.put(DataLoadScreen.SEC_TYPE_WARR, dtdcTab);
        DTDCMap.put(DataLoadScreen.SEC_TYPE_CBBC, dtdcTab);
        bigTabbedPanelMap.put(dtdcTab, DTDCMap);

        //CAS VCM
        CASVCMMap.put(DataLoadScreen.SEC_TYPE_STOCK, this.CASVCMTabPanel);
        CASVCMMap.put(DataLoadScreen.SEC_TYPE_WARR, CASVCMTabPanel);
        CASVCMMap.put(DataLoadScreen.SEC_TYPE_CBBC, CASVCMTabPanel);
        bigTabbedPanelMap.put(CASVCMTabPanel, CASVCMMap);

        bigTabbedPanelSession_Stock = brokerNameTab;
        bigTabbedPanelSession_War = brokerNameTab;
        bigTabbedPanelSession_CBBC = brokerNameTab;
        bigTabbedPanelSession_AShare = aShareQuoteTab;
        bigTabbedPanelSession_SDTDC = dtdcTab;
        bigTabbedPanelSession_ADTDC = dtdcTab;

    }

    private TabPanel getNextActiveTabPanel(int nextSecType, TabPanel preTabPanel,
            Map<TabPanel, Map<Integer, TabPanel>> map) {
        TabPanel nextTabPanel = null;
        nextTabPanel = map.get(preTabPanel).get(nextSecType);
        // System.out.println("[getNextActiveTabPanel] nextSecType = " + nextSecType + ", preTabPanel = " +
        // preTabPanel.getClass().getSimpleName() + ", nextTabPanel = " + preTabPanel.getClass().getSimpleName() +
        // ", map = " + map);
        return nextTabPanel;
    }

    /**
     * Create GUI for this screen.
     */
    private void createGUI() {
        /* get multi language text for tabs */
        for (int i = 0; i < 3; i++) {
            brokerNameTxt[i] = ResManager.getText("MedSingleQuoteScreen.BrokerNameTabTitle", i);
            newsTxt[i] = ResManager.getText("MedSingleQuoteScreen.NewsTabTitle", i);
            chartTxt[i] = ResManager.getText("MedSingleQuoteScreen.ChartTabTitle", i);
            AShareQuoteTxt[i] = ResManager.getText("MedSingleQuoteScreen.AShareTabTitle", i);
            outQtyLPChartTxt[i] = ResManager.getText("MedSingleQuoteScreen.OutQtyTabTitle", i);
            DTDCTabTxt[i] = ResManager.getText("SingleQuoteScreen.DTDCTabTxt", i);
            CASVCMTTxt[i] = ResManager.getText("SingleQuoteScreen.CASVCMTTxt", i);
        }

        middlePanel = new MiddlePanel(this);
        headerPanel = new MedHeaderPanel(this);
        // bidAskSummaryPanel = new BidAskSummaryPanel(this);
        bidAskSummaryPanel = this.middlePanel.getBidAskSummaryPanel(); // Modified by Rocky

        // transactionPanel = new TransactionPanel(this, 5, 10, true, false);
        transactionPanel = this.middlePanel.getTransactionPanel();

        spacePanel = new JPanel();
        /* commonDataLayer */
        commonDataPanel_Stock = new CommonDataPanel_Stk(this);
        commonDataPanel_War = new CommonDataPanel_War(this);
        commonDataPanel_CBBC = new CommonDataPanel_CBBC(this);
        commonDataLayer = new IQLayer();
        commonDataLayer.addLayer(DataLoadScreen.SEC_TYPE_STOCK + "", commonDataPanel_Stock);
        commonDataLayer.addLayer(DataLoadScreen.SEC_TYPE_WARR + "", commonDataPanel_War);
        commonDataLayer.addLayer(DataLoadScreen.SEC_TYPE_CBBC + "", commonDataPanel_CBBC);

        /* analyticalDataLayer */
        analyticalDataPanel_Stk = new AnalyticalDataPanel_Stk(this);
        analyticalDataPanel_War = new AnalyticalDataPanel_War(this);
        analyticalDataPanel_CBBC = new AnalyticalDataPanel_CBBC(this);

        // analyticalDataLayer = new IQLayer();
        analyticalDataLayer = middlePanel.getAnalyticalDataLayer(); // Modified by Rocky

        analyticalDataLayer.addLayer(DataLoadScreen.SEC_TYPE_STOCK + "", analyticalDataPanel_Stk);
        analyticalDataLayer.addLayer(DataLoadScreen.SEC_TYPE_WARR + "", analyticalDataPanel_War);
        analyticalDataLayer.addLayer(DataLoadScreen.SEC_TYPE_CBBC + "", analyticalDataPanel_CBBC);

        /* bigTabbedPane */
        brokerNameTab = new MedBrokerNameTabPanel(this);
        aShareQuoteTab = new MedAShareQuoteTabPanel(this);
        outQtyLPChartTab = new MedOutQtyLPChartTabPanel(this);
        dtdcTab = new MedDTDCTabPanel(this);
        CASVCMTabPanel = new MiqCASVCMTabPanel(this);

        relatedNewsDataTab_Stk = new MedRelatedNewsDataTabPanel_Stock(this);
        relatedNewsDataTab_War = new MedRelatedNewsDataTabPanel_War(this);
        relatedNewsDataTab_CBBC = new MedRelatedNewsDataTabPanel_CBBC(this);

        chartTab_Stk = new MedChartTabPanel_Stock(this);
        chartTab_War = new MedChartTabPanel_War(this);
        chartTab_CBBC = new MedChartTabPanel_CBBC(this);

        tabbedPane = new IQTabbedPane(IQTabbedPane.TOP_STYLE, true, true);

        tabbedPane.addTab(brokerNameTab, brokerNameTxt);
        tabbedPane.addTab(chartTab_Stk, chartTxt);
        tabbedPane.addTab(chartTab_War, chartTxt);
        tabbedPane.addTab(chartTab_CBBC, chartTxt);
        tabbedPane.addTab(relatedNewsDataTab_Stk, newsTxt);
        tabbedPane.addTab(relatedNewsDataTab_War, newsTxt);
        tabbedPane.addTab(relatedNewsDataTab_CBBC, newsTxt);
        tabbedPane.addTab(aShareQuoteTab, AShareQuoteTxt);
        tabbedPane.addTab(outQtyLPChartTab, outQtyLPChartTxt);
        tabbedPane.addTab(dtdcTab, DTDCTabTxt);
        tabbedPane.addTab(CASVCMTabPanel, CASVCMTTxt);
        tabbedPane.setDivideRatio(0.063);

        headerPanel.setTabHeader(tabbedPane.getTabHeader());

        /* big tab */
        bigEnableTabList_Stock.add(brokerNameTab);
        bigEnableTabList_Stock.add(relatedNewsDataTab_Stk);
        bigEnableTabList_Stock.add(chartTab_Stk);

        bigEnableTabList_AShare.add(brokerNameTab);
        bigEnableTabList_AShare.add(relatedNewsDataTab_Stk);
        bigEnableTabList_AShare.add(chartTab_Stk);
        bigEnableTabList_AShare.add(aShareQuoteTab);

        bigEnableTabList_War.add(brokerNameTab);
        bigEnableTabList_War.add(relatedNewsDataTab_War);
        bigEnableTabList_War.add(chartTab_War);
        bigEnableTabList_War.add(outQtyLPChartTab);

        bigEnableTabList_CBBC.add(brokerNameTab);
        bigEnableTabList_CBBC.add(relatedNewsDataTab_CBBC);
        bigEnableTabList_CBBC.add(chartTab_CBBC);
        bigEnableTabList_CBBC.add(outQtyLPChartTab);

        bigEnableTabList_SDTDC.add(brokerNameTab);
        bigEnableTabList_SDTDC.add(relatedNewsDataTab_Stk);
        bigEnableTabList_SDTDC.add(chartTab_Stk);
        bigEnableTabList_SDTDC.add(dtdcTab);

        bigEnableTabList_ADTDC.add(brokerNameTab);
        bigEnableTabList_ADTDC.add(relatedNewsDataTab_Stk);
        bigEnableTabList_ADTDC.add(chartTab_Stk);
        bigEnableTabList_ADTDC.add(aShareQuoteTab);
        bigEnableTabList_ADTDC.add(dtdcTab);

        // default
        tabbedPane.setEnableTabList(bigEnableTabList_Stock);
        tabbedPane.setCurrSelectedTab(brokerNameTab);

        // set panel for middlePanel to control the layout

        middlePanel.setBidAskSummaryPanel(bidAskSummaryPanel);
        middlePanel.setTransactionPanel(transactionPanel);
        middlePanel.setAnalyticalDataLayer(analyticalDataLayer);

        this.configTabbedPanelMap();

        final double BW = 580D;
        final double BH = 310D;

        double w1 = 155 / BW;
        int vSplitLineWidth = 1;
        double w2 = 160 / BW;
        double w3 = TableLayout.FILL;

        double h1 = 20D / BH;
        double h2 = 115 / BH;
        double h3 = 90 / BH;
        int hSplitLineHeight = 1;
        double hE = 80 / BH;
        double h4 = TableLayout.FILL;

        double[][] size = { { w1, vSplitLineWidth, w2, vSplitLineWidth, w3 }, { h1, h2, h3, hSplitLineHeight, hE, h4 } };
        this.setLayout(new TableLayout(size));

        this.add(headerPanel, "0, 0, 4, 0"); // h1 =20
        this.add(commonDataLayer, "0, 1, 0, 5");

        // this.add(bidAskSummaryPanel, "2, 1"); //h2=115
        // this.add(transactionPanel, "2, 2");//90
        // this.add(analyticalDataLayer, "2, 4, 2, 5");//

        this.add(middlePanel, "2,1,2,5");
        // middlePanel.setBackground(Color.red);

        this.add(tabbedPane, "4, 1, 4, 5");

        middlePanel.changeLayout();
        // middlePanel.revalidate();
        // middlePanel.repaint();

    }

    /**
     * Hide the summaryDataLayer if isHide flag is true.
     * 
     * @param isHide
     */
    public void hideSummaryDataLayer(boolean isHide) {
        if (isHide) {
            analyticalDataLayer.setVisible(false);
            spacePanel.setVisible(true);
            this.add(transactionPanel, "2, 2, 2, 4");
            this.add(spacePanel, "2, 5");
        } else {
            analyticalDataLayer.setVisible(true);
            spacePanel.setVisible(false);
            this.add(transactionPanel, "2, 2, 2, 2");
            this.add(analyticalDataLayer, "2, 4, 2, 5");
        }
    }

    public void active(Map<Object, Object> linkInfoMap) {
        String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        if (code == null) {
            code = currHCode;
        }
        if (code == null || code.trim().equals("")) {
            code = StaticConst.DEFAULTCODE_HK;
        }
        Object flag = linkInfoMap.get(StaticConst.CHANGE_TO_VCM_TAB);
        code = Util.codeTrim(code);
        headerPanel.addHistory(code);
        if (isActive()) {
            if (!code.equals(currHCode)) {
                this.changeSecCode(code);
            }
            if (Boolean.TRUE.equals(flag)) {
                changeToVCMTab();
            }
            return;
        } else {
            TabPanel activeTabPanel = tabbedPane.getActiveTabPanel();
            if (code.equals(currHCode)) {
                /* add request */
                this.doRequest(true);
                headerPanel.refreshEventWhenAShare_DTDC_ETF_CAS_POS(currHCode);
                if (activeTabPanel == chartTab_Stk) {
//                    chartTab_Stk.getTransactionChartPanel().active();
//                    chartTab_Stk.getRelatedSecPanel().active();
                    chartTab_Stk.active();
                    
                } else if (activeTabPanel == chartTab_War) {
//                    chartTab_War.getTransactionChartPanel().active();
//                    chartTab_War.getRelatedSecPanel().active();
                	chartTab_War.active();
                } else if (activeTabPanel == chartTab_CBBC) {
//                    chartTab_CBBC.getTransactionChartPanel().active();
//                    chartTab_CBBC.getRelatedSecPanel().active();
                	chartTab_CBBC.active();
                } else if (activeTabPanel == relatedNewsDataTab_Stk) {
                    relatedNewsDataTab_Stk.active();
                } else if (activeTabPanel == relatedNewsDataTab_War) {
                    relatedNewsDataTab_War.active();
                } else if (activeTabPanel == relatedNewsDataTab_CBBC) {
                    relatedNewsDataTab_CBBC.active();
                } else if (activeTabPanel == aShareQuoteTab) {
                    aShareQuoteTab.getAShareQuotePanel().active();
                    aShareQuoteTab.getRelatedNewsPanel().active();
                } else if (activeTabPanel == CASVCMTabPanel) {
                	CASVCMTabPanel.active();
                    CASVCMTabPanel.regFieldsToScreen(true);
                }
            } else {
                codeToFieldPanelMap.clear();
                if (activeTabPanel == chartTab_Stk) {
                    // chartTab_Stk.getTransactionChartPanel().setActive(true);
                	chartTab_Stk.active();
                } else if (activeTabPanel == chartTab_War) {
                    // chartTab_War.getTransactionChartPanel().setActive(true);
                	chartTab_War.active();
                } else if (activeTabPanel == chartTab_CBBC) {
                    // chartTab_CBBC.getTransactionChartPanel().setActive(true);
                	chartTab_CBBC.active();
                } else if (activeTabPanel == CASVCMTabPanel) {
                    // chartTab_CBBC.getTransactionChartPanel().setActive(true);
                	CASVCMTabPanel.inactive();
                	CASVCMTabPanel.active();
                }
                // relatedNewsPanel.active();
                this.changeSecCode(code);
            }
            if (Boolean.TRUE.equals(flag)) {
                changeToVCMTab();
            }
            this.setFocus();
            this.setActive(true,code);
        }
    }

    public void setActive(boolean isActive, String code) {
      super.setActive(isActive);
        
        if(isActive){
        	boolean isSendHttpReqset = true;
        	subFiveChart4Future(code,isSendHttpReqset);
        }
    }
    
    public void changeToVCMTab() {
        if (this.tabbedPane.getActivePanel() != this.CASVCMTabPanel
                && this.tabbedPane.getEnableTabList().contains(this.CASVCMTabPanel)) {
            this.tabbedPane.switchTab(this.CASVCMTabPanel);
        }
    }

    public void inactive() {
        if (isActive()) {
            /* remove request */
            this.doRequest(false);

            this.unsubFiveChart(currHCode);
            unsubFiveChart4Future(currHCode);
            TabPanel activeTabPanel = tabbedPane.getActiveTabPanel();
            if (activeTabPanel == chartTab_Stk) {
//                chartTab_Stk.getTransactionChartPanel().inactive();
//                chartTab_Stk.getRelatedSecPanel().inactive();
            	chartTab_Stk.removeCode(currHCode);
                chartTab_Stk.inactive();
            } else if (activeTabPanel == chartTab_War) {
//                chartTab_War.getTransactionChartPanel().inactive();
//                chartTab_War.getRelatedSecPanel().inactive();
            	chartTab_War.removeCode(currHCode);
            	chartTab_War.inactive();
            } else if (activeTabPanel == chartTab_CBBC) {
//                chartTab_CBBC.getTransactionChartPanel().inactive();
//                chartTab_CBBC.getRelatedSecPanel().inactive();
            	chartTab_CBBC.removeCode(currHCode);
                chartTab_CBBC.inactive();
            }

            else if (activeTabPanel == relatedNewsDataTab_Stk) {
                relatedNewsDataTab_Stk.inactive();
            } else if (activeTabPanel == relatedNewsDataTab_War) {
                relatedNewsDataTab_War.inactive();
            } else if (activeTabPanel == relatedNewsDataTab_CBBC) {
                relatedNewsDataTab_CBBC.inactive();
            }

            else if (activeTabPanel == aShareQuoteTab) {
                // aShareQuoteTab.getRelatedNewsPanel().inactive();
            }

            this.middlePanel.inactive();

            this.clearData();
            this.setActive(false);
        }
    }

    @Override
    /*
     * * when system reconnect to Steam Server, we need to send the Only HTTP request to HTTP Server. SS request has
     * been done in Data process layer.
     */
    public void reconnect() {

        TabPanel activeTabPanel = tabbedPane.getActiveTabPanel();
        if (activeTabPanel == chartTab_Stk) {
            chartTab_Stk.reconnect();
        } else if (activeTabPanel == chartTab_War) {
            chartTab_War.reconnect();
        } else if (activeTabPanel == chartTab_CBBC) {
            chartTab_CBBC.reconnect();
        }

        // }

        else if (activeTabPanel == aShareQuoteTab) { // --->OK
            // aShareQuoteTab.getRelatedNewsPanel().inactive();
            aShareQuoteTab.getAShareQuotePanel().reconnect();
        } else if (activeTabPanel == outQtyLPChartTab) { // --->OK
            // aShareQuoteTab.getRelatedNewsPanel().inactive();
            outQtyLPChartTab.reconnect();
        } else if (activeTabPanel == dtdcTab) {
            dtdcTab.reconnect();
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
                    if (activeTabPanel == aShareQuoteTab) {
                        aShareQuoteTab.update(dataStruct);
                    } else if (activeTabPanel == relatedNewsDataTab_Stk) {
                        relatedNewsDataTab_Stk.update(dataStruct);
                    } else if (activeTabPanel == relatedNewsDataTab_War) {
                        relatedNewsDataTab_War.update(dataStruct);
                    } else if (activeTabPanel == relatedNewsDataTab_CBBC) {
                        relatedNewsDataTab_CBBC.update(dataStruct);
                    }
                } else {
                    System.err.println("err data struct ! ");
                    return;
                }

                if (quoteQueue == null) {
                    return;
                }

                chartTab_Stk.refresh(dataStruct);
                chartTab_War.refresh(dataStruct);
                chartTab_CBBC.refresh(dataStruct);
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
                            if (activeTabPanel == chartTab_Stk) {
                                chartTab_Stk.getTransactionChartPanel().refresh(key, value);
                            } else if (activeTabPanel == chartTab_War) {
                                chartTab_War.getTransactionChartPanel().refresh(key, value);
                            } else if (activeTabPanel == chartTab_CBBC) {
                                chartTab_CBBC.getTransactionChartPanel().refresh(key, value);
                            }
                            continue;
                        }

                        panelList = fieldToPanelMap.get(key);
                        if ((panelList == null) || (panelList.size() <= 0)) {
                            // System.out.println("[update] fieldID = " + key + ", value = " + value);
                            if (value instanceof ChartData) {
                                aShareQuoteTab.update((ChartData) value);
                                outQtyLPChartTab.update((ChartData) value);
                            } else {
                                // System.out.println("× Ignore field, panelList.size <= 0, code = " + code + ", key = "
                                // + key +
                                // ", value = " + value);
                                continue;
                            }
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
        commonDataLayer.clearData();
        bidAskSummaryPanel.clearData();
        transactionPanel.clearData();
        analyticalDataLayer.clearData();
        tabbedPane.clearData();
        this.middlePanel.clearData();
        mainCurrency = "";
        mainNominal = -1;
        mainTurnover = 0;
        mainVolume = 0;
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
        commonDataLayer.setColor();
        bidAskSummaryPanel.setColor();
        transactionPanel.setColor();
        analyticalDataLayer.setColor();
        tabbedPane.setColors(tabBG, highlightLine, unselectedTabsBG, unselectedTabsText, unselectedTabsBorder,
                             selectedTabsBG, selectedTabsText, selectedTabsBorder, unselectedShadowTo);
        tabbedPane.setColor();

        spacePanel.setBackground(ResManager.getColor("BackgroundColour"));
        this.middlePanel.setColor();
        // brokerNameTab.setColor();
        // relatedNewsDataTab_Stk.setColor();
        // relatedNewsDataTab_War.setColor();
        // relatedNewsDataTab_CBBC.setColor();
        // chartTab_Stk.setColor();
        // chartTab_War.setColor();
        // chartTab_CBBC.setColor();
        // aShareQuoteTab.setColor();
        // outQtyLPChartTab.setColor();
    }

    public void setFont() {
        headerPanel.setFont();
        commonDataLayer.setFont();
        bidAskSummaryPanel.setFont();
        transactionPanel.setFont();
        analyticalDataLayer.setFont();

        tabbedPane.setBaseFont(ResManager.getFont("MedSingleQuoteScreen.TabTitleFont"));
        tabbedPane.setFont();

        // brokerNameTab.setFont();
        // relatedNewsDataTab_Stk.setFont();
        // relatedNewsDataTab_War.setFont();
        // relatedNewsDataTab_CBBC.setFont();
        // chartTab_Stk.setFont();
        // chartTab_War.setFont();
        // chartTab_CBBC.setFont();
        // aShareQuoteTab.setFont();
        // outQtyLPChartTab.setFont();
    }

    public void setText() {
        headerPanel.setText();
        commonDataLayer.setText();
        bidAskSummaryPanel.setText();
        transactionPanel.setText();
        analyticalDataLayer.setText();

        tabbedPane.setLanguage(ResManager.getLanguage());
        tabbedPane.setText();

        // brokerNameTab.setText();
        // relatedNewsDataTab_Stk.setText();
        // relatedNewsDataTab_War.setText();
        // relatedNewsDataTab_CBBC.setText();
        // chartTab_Stk.setText();
        // chartTab_War.setText();
        // chartTab_CBBC.setText();
        // aShareQuoteTab.setText();
        // outQtyLPChartTab.setText();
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

    @Override
    public boolean needTransCode() {
        return true;
    }

    public void setDTDCMainCurrency(String mainCurrency) {
        if (dtdcTab != null) {
            this.mainCurrency = mainCurrency;
            dtdcTab.setMainCurrency();
        }
    }

    public void setDTDCMainNominal(double mainNominal) {
        if (dtdcTab != null) {
            this.mainNominal = mainNominal;
            dtdcTab.setMainNominal();
        }
    }

    public void setDTDCMainTurnover(long mainTurnover) {
        if (dtdcTab != null) {
            this.mainTurnover = mainTurnover;
            dtdcTab.setMainTurnover();
        }
    }

    public void setDTDCMainVolume(long mainVolume) {
        if (dtdcTab != null) {
            this.mainVolume = mainVolume;
            dtdcTab.setMainVolume();
        }
    }

    public JTextField getTextField() {
        return getTopPanel().getTextField();
    };
}
