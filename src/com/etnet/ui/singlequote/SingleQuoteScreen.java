package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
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

import javax.swing.JFrame;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.network.Sender;
import com.etnet.network.http.HTTPConnectController.ReqTypeOfChart;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.SortStruct;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQLayer;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQShadowLabel;
import com.etnet.ui.componets.IQTabbedPane;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.singlequote.DTDCShare.DTDCTabPanel;
import com.etnet.ui.singlequote.casvcm.CASVCMTabPanel;
import com.etnet.ui.singlequote.casvcm.CASVCMTabPanel.CASVCMType;
import com.etnet.ui.translog.Util;

/**
 * Quotation screen of IQ. <br>
 * This screen display much detail info about Stock,Warrant,CBBC, and so on.
 * 
 * @author IQ team
 */
public class SingleQuoteScreen extends Screen implements SendFiveMinChartReq {
    HeaderPanel headerPanel;
    CommonDataPanel commonDataPanel;

    IQLayer calculateDataLayer;
    CalculateDataPanel_Stock stockCalculateDataPanel;
    CalculateDataPanel_Warrant warrantCalculateDataPanel;
    CalculateDataPanel_CBBC cbbcCalculateDataPanel;

    MiddlePanel middlePanel;

    RelatedNewsPanel relatedNewsPanel;

    IQShadowLabel leftShadow = new IQShadowLabel(SwingConstants.VERTICAL);
    IQShadowLabel rightShadow = new IQShadowLabel(SwingConstants.VERTICAL);

    // BidAskSummaryPanel bidAskSummaryPanel; //should be removed
    // TransactionPanel transactionPanel; //should be removed

    // IQTabbedPane smallTabbedPane; //should be removed
    // RelatedSecTabPanel relatedSecTab;//should be removed
    // AnalyticalDataTabPanel_Stock analyticalDataTab_Stock; //should be removed
    // AnalyticalDataTabPanel_Warrant analyticalDataTab_Warrant; //should be removed
    // AnalyticalDataTabPanel_CBBC analyticalDataTab_CBBC;//should be removed
    // String[] analyticalDataTxt = new String[3]; //should be removed
    // String[] relatedSecTxt = new String[3];//should be removed

    IQTabbedPane bigTabbedPane;
    BrokerNameTabPanel brokerNameTab;
    FiveMinChartTabPanel_Stock fiveMinChartTab_Stock;
    FiveMinChartTabPanel_Warrant fiveMinChartTab_Warrant;
    FiveMinChartTabPanel_CBBC fiveMinChartTab_CBBC;
    AssistantDataTabPanel_Stock assistantDataTab_Stock;
    TurnoverAnalysisTabPanel turnoverAnalysisTab;
    AShareQuoteTabPanel aShareQuoteTab;
    OutQtyLPChartTabPanel outQtyLPChartTab;
    DTDCTabPanel dtdcTab;

    String[] CASVCMTTxt = new String[3];
    String[] DTDCTabTxt = new String[3];
    String[] brokerNameTxt = new String[3];
    String[] RealTimeChartTxt = new String[3];
    String[] assistantDataTxt = new String[3];
    String[] trunoverAnalysisTxt = new String[3];
    String[] AShareQuoteTxt = new String[3];
    String[] outQtyLPChartTxt = new String[3];

    // big IQTabbedPanel enable tab list
    private List<TabPanel> bigEnableTabList_Stock = new ArrayList<TabPanel>();
    private List<TabPanel> bigEnableTabList_AShare = new ArrayList<TabPanel>();
    private List<TabPanel> bigEnableTabList_War = new ArrayList<TabPanel>();
    private List<TabPanel> bigEnableTabList_CBBC = new ArrayList<TabPanel>();

    private List<TabPanel> bigEnableTabList_SDTDC = new ArrayList<TabPanel>();
    private List<TabPanel> bigEnableTabList_ADTDC = new ArrayList<TabPanel>();

    // // small IQTabbedPanel enable tab list
    // private List<TabPanel> smallEnableTabList_Stock = new ArrayList<TabPanel>();
    // private List<TabPanel> smallEnableTabList_War = new ArrayList<TabPanel>();
    // private List<TabPanel> smallEnableTabList_CBBC = new ArrayList<TabPanel>();

    private Map<Integer, TabPanel> analyticalDataMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> relatedSecMap = new HashMap<Integer, TabPanel>();
    private Map<TabPanel, Map<Integer, TabPanel>> smallTabbedPanelMap = new HashMap<TabPanel, Map<Integer, TabPanel>>();

    private Map<Integer, TabPanel> brokerNameMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> fiveMinChartMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> assistantDataMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> transactionMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> aShareQuoteMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> outQtyLPChartMap = new HashMap<Integer, TabPanel>();
    private Map<Integer, TabPanel> CASVCMMap = new HashMap<Integer, TabPanel>();

    private Map<Integer, TabPanel> DTDCMap = new HashMap<Integer, TabPanel>();
    private Map<TabPanel, Map<Integer, TabPanel>> bigTabbedPanelMap = new HashMap<TabPanel, Map<Integer, TabPanel>>();
    private TabPanel bigTabbedPanelSession_Stock;
    private TabPanel bigTabbedPanelSession_WarCBBC;
    private TabPanel bigTabbedPanelSession_AShare;

    private TabPanel bigTabbedPanelSession_SDTDC;
    private TabPanel bigTabbedPanelSession_ADTDC;

    private String currHCode = "";
    private String currACode = "";

    private String currDTDCCode = "";
    private String mainCurrency = "";
    private double mainNominal = -1;
    private long mainTurnover = 0;
    private long mainVolume = 0;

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

    private String currUnderlyingCode = "";
    private String currIndustryCode = "";

    private int currSecType = DataLoadScreen.SEC_TYPE_STOCK;
    private boolean currHasAShare = false;

    private boolean currHasDTDC = false;

    private Set<String> fieldSet = new HashSet<String>();
    private Set<String> codeSet = new HashSet<String>();
    private Set<String> codeSet1 = new HashSet<String>();
    private Set<String> codeSet2 = new HashSet<String>();
    private CASVCMTabPanel CASVCMTabPanel;

    public SingleQuoteScreen(Integer ID) {
        super(ID);
        this.createGUI();
        setCdSearchJPanel(headerPanel.cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
        fieldSet.add("I5S1");

        this.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                // cdSearchJPanel.codeSearchListTablePanel.setTableInfocus(false);
                IQClient.printFocus("focusGained in " + this.getClass().getSimpleName());
            }

            public void focusLost(FocusEvent e) {
                IQClient.printFocus("focusLost in " + this.getClass().getSimpleName());
            }
        });
    }

    public void subFiveChart(String newCode) {
 
        

    }

    public void unsubFiveChart(String newCode) {
 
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
        // IQController.setScreenCode(newCode);
        // System.out.println("\n[" + this.getClass().getSimpleName() + "]" + " change to new sec code = [" + newCode +
        // "]");
        /* remove request */
        this.doRequest(false);
        codeToFieldPanelMap.clear();

        // Five minute chart remove request
        // this.unsubFiveChart(currHCode);
       // int prvSecType = Util.getSecType(currHCode);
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

            if ((currACode != null) && (!currACode.trim().equals(""))) {
                newHasAShare = true;
            }

            if ((currDTDCCode != null) && (!currDTDCCode.trim().equals(""))) {
                newHasDTDC = true;
            } else {
                // System.out.println("currDTDCCode: "+ currDTDCCode);
            }

        } else if ((newSecType == DataLoadScreen.SEC_TYPE_WARR) || (newSecType == DataLoadScreen.SEC_TYPE_CBBC)
        		|| (newSecType == DataLoadScreen.SEC_TYPE_WAR_INL) ) {
            currUnderlyingCode = StaticDataController.getUnderlyingCode(newCode);
        }

        if (Parameters.allowSaveSQCode && StaticDataController.isValidSecCode(newCode)) {
            // System.out.println("set cookieMap for key=SQ_DEFCODE, value=" + newCode);
            CookieManager.setValue(StaticConst.COOKIE_SQ_DEFSTOCKCODE, newCode);
        }
        
        CASVCMType newCASVCMType = Util.getCASVCMType(newCode);
        this.createDynamicTabs(newSecType, newHasAShare, newHasDTDC, newCASVCMType);
        this.clearData();
        calculateDataLayer.switchLayer(newSecType);
        
        headerPanel.changeSecCode(newCode);
        currHCode = newCode;
        this.currSecType = newSecType;
        this.currHasAShare = newHasAShare;
        this.currHasDTDC = newHasDTDC;
        
        middlePanel.changeSecCode(currHCode);
        if(warrantCalculateDataPanel == calculateDataLayer.getActivePanel()) {
        	warrantCalculateDataPanel.changeSecCode(currHCode);
        }
        
        // middlePanel.relatedSecTab.getRelatedSecPanel().changeSecCode(currHCode);
        turnoverAnalysisTab.getTransactionChartPanel().changeSecCode(currHCode);
        relatedNewsPanel.changeSecCode(currHCode);
        assistantDataTab_Stock.changeSecCode(currHCode);

        /* Chart */
        switch (currSecType) {
// 		case DataLoadScreen.SEC_TYPE_WAR_INL:
        case DataLoadScreen.SEC_TYPE_WARR: {
        	
//        	System.err.println("fiveMinChartTab_Warrant.active()=" 
//        			+ fiveMinChartTab_Warrant.isActive());
        	
//        	if(prvSecType == newSecType && fiveMinChartTab_Warrant.isActive()){
           	if(bigTabbedPane.getActiveTabPanel() == fiveMinChartTab_Warrant)
           	{
           		if(fiveMinChartTab_Warrant.isActive()){
           			fiveMinChartTab_Warrant.changeSecCode();
           		} else {
           			fiveMinChartTab_Warrant.setActive(false);
           			fiveMinChartTab_Warrant.active();
           		}
        	}
        	
            outQtyLPChartTab.changeSecCode();
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
//        	if(prvSecType == newSecType && fiveMinChartTab_CBBC.isActive()){
           	if(bigTabbedPane.getActiveTabPanel() == fiveMinChartTab_CBBC)
           	{
           		if(fiveMinChartTab_CBBC.isActive()){
           			fiveMinChartTab_CBBC.changeSecCode();
           		} else {
           			fiveMinChartTab_CBBC.setActive(false);
           			fiveMinChartTab_CBBC.active();
           		}
        	}
        	
            outQtyLPChartTab.changeSecCode();
            break;
        }
        default: {
            if (currHasAShare) {
                fiveMinChartTab_Stock.changeSecCode();
                aShareQuoteTab.changeSecCode();
            } else {
            	
           	if(bigTabbedPane.getActiveTabPanel() == fiveMinChartTab_Stock)
           	{
           		if(fiveMinChartTab_Stock.isActive()){
           			fiveMinChartTab_Stock.changeSecCode();
           		} else {
            		fiveMinChartTab_Stock.setActive(false);
            		fiveMinChartTab_Stock.active();
           		}
        	}
            	
            }
            if (currHasDTDC) {
                dtdcTab.changeSecCode();
            }
            break;
        }
        }

        headerPanel.regFieldsToScreen(false);
        commonDataPanel.regFieldsToScreen(false);
        
        calculateDataLayer.regFieldsToScreen(false);
        // bidAskSummaryPanel.regFieldsToScreen(false);
        // transactionPanel.regFieldsToScreen(false);
        // smallTabbedPane.regFieldsToScreen(false);

        // middlePanel.regFieldsToScreen(false);

        bigTabbedPane.regFieldsToScreen(false);
        relatedNewsPanel.regFieldsToScreen(false);

        headerPanel.setCodeSearchVisible(false);
        /* add request */
        this.doRequest(true);
        headerPanel.addHistory(newCode);
        stockCalculateDataPanel.changeDisplayLabel(newCode);
    }

    /**
     * Add in version 7.8 by David
     * 
     * @param newCode
     * @param newSecType
     */
    private void dynamicCreateCASVCMTab(CASVCMType type) {
        if (type != CASVCMType.NONE) {
            if (!bigTabbedPane.getEnableTabList().contains(this.CASVCMTabPanel)) {
                bigTabbedPane.getEnableTabList().add(bigEnableTabList_Stock.size(), this.CASVCMTabPanel);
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

    public void setBigTabbedPanelSession_WarCBBC(TabPanel bigTabbedPanelSession_WarCBBC) {
        if (bigTabbedPanelSession_WarCBBC != this.CASVCMTabPanel) {
            this.bigTabbedPanelSession_WarCBBC = bigTabbedPanelSession_WarCBBC;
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
     * @param newCASVCMType
     * @param newCASVCMType
     * @param oldCASVCMType
     */
    // when change code, this function will be called. 
    private void createDynamicTabs(int newSecType, boolean newHasAShare, boolean newHasDTDC, CASVCMType newCASVCMType) {
        TabPanel oldTabPane = bigTabbedPane.getActiveTabPanel();
        switch (currSecType) {
//      case DataLoadScreen.SEC_TYPE_WAR_INL:
        case DataLoadScreen.SEC_TYPE_WARR: {
            setBigTabbedPanelSession_WarCBBC(oldTabPane);
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
            setBigTabbedPanelSession_WarCBBC(oldTabPane);
            break;
        }
        default: // treat other type as stock type
        {
            // System.out.println("bigTabbedPane is null? "+(bigTabbedPane==null));
            // System.out.println("bigTabbedPane.getActiveTabPanel() is null?"+
            // (bigTabbedPane.getActiveTabPanel()==null));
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
        bigTabbedPane.getEnableTabList().remove(this.CASVCMTabPanel);
        TabPanel currBigTab = null;
        switch (newSecType) {
//      case DataLoadScreen.SEC_TYPE_WAR_INL:
        case DataLoadScreen.SEC_TYPE_WARR: {
            bigTabbedPane.setEnableTabList(bigEnableTabList_War);

            currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_WarCBBC, bigTabbedPanelMap);
            setBigTabbedPanelSession_WarCBBC(currBigTab);
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {

            bigTabbedPane.setEnableTabList(bigEnableTabList_CBBC);

            currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_WarCBBC, bigTabbedPanelMap);
            setBigTabbedPanelSession_WarCBBC(currBigTab);
            break;
        }
        default: { // treat other type as stock type
            if ((newHasDTDC) && (newHasAShare)) {
                bigTabbedPane.setEnableTabList(bigEnableTabList_ADTDC);
                currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_ADTDC, bigTabbedPanelMap);
                setBigTabbedPanelSession_ADTDC(currBigTab);
            } else if ((newHasDTDC) && (!newHasAShare)) {
                bigTabbedPane.setEnableTabList(bigEnableTabList_SDTDC);
                currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_SDTDC, bigTabbedPanelMap);
                setBigTabbedPanelSession_SDTDC(currBigTab);
            } else if ((!newHasDTDC) && (newHasAShare)) {
                bigTabbedPane.setEnableTabList(bigEnableTabList_AShare);
                currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_AShare, bigTabbedPanelMap);
                setBigTabbedPanelSession_AShare(currBigTab);
            } else {
                bigTabbedPane.setEnableTabList(bigEnableTabList_Stock);
                currBigTab = this.getNextActiveTabPanel(newSecType, bigTabbedPanelSession_Stock, bigTabbedPanelMap);
                setBigTabbedPanelSession_Stock(currBigTab);
            }
            break;
        }
        }
        
        this.dynamicCreateCASVCMTab(newCASVCMType);
        if (oldTabPane == this.CASVCMTabPanel && newCASVCMType != CASVCMType.NONE) {
            bigTabbedPane.setActiveTab(this.CASVCMTabPanel);
        } else {
            bigTabbedPane.setActiveTab(currBigTab);
        }
        
        bigTabbedPane.revalidate();
        bigTabbedPane.repaint();
        this.middlePanel.createDynamicTabs(newSecType, newHasAShare);// addressed.
        
        //Added by Rocky to inactive the preTab
        if(oldTabPane != currBigTab){
        	oldTabPane.inactive();
        }
    }

    private void configTabbedPanelMap() {
        // // Analytical Data
        // analyticalDataMap.put(DataLoadScreen.SEC_TYPE_STOCK,
        // analyticalDataTab_Stock);
        // analyticalDataMap.put(DataLoadScreen.SEC_TYPE_WARR,
        // analyticalDataTab_Warrant);
        // analyticalDataMap.put(DataLoadScreen.SEC_TYPE_CBBC,
        // analyticalDataTab_CBBC);
        // smallTabbedPanelMap.put(analyticalDataTab_Stock, analyticalDataMap);
        // smallTabbedPanelMap.put(analyticalDataTab_Warrant, analyticalDataMap);
        // smallTabbedPanelMap.put(analyticalDataTab_CBBC, analyticalDataMap);
        //
        // // Related Sec
        // relatedSecMap.put(DataLoadScreen.SEC_TYPE_STOCK, relatedSecTab);
        // relatedSecMap.put(DataLoadScreen.SEC_TYPE_WARR, relatedSecTab);
        // relatedSecMap.put(DataLoadScreen.SEC_TYPE_CBBC, relatedSecTab);

        // smallTabbedPanelMap.put(relatedSecTab, relatedSecMap);

        middlePanel.configTabbedPanelMap(); // Aadded by Rocky
        // Broker Name
        brokerNameMap.put(DataLoadScreen.SEC_TYPE_STOCK, brokerNameTab);
        brokerNameMap.put(DataLoadScreen.SEC_TYPE_WARR, brokerNameTab);
        brokerNameMap.put(DataLoadScreen.SEC_TYPE_CBBC, brokerNameTab);
        bigTabbedPanelMap.put(brokerNameTab, brokerNameMap);

        // Five Minute Chart
        fiveMinChartMap.put(DataLoadScreen.SEC_TYPE_STOCK, fiveMinChartTab_Stock);
        fiveMinChartMap.put(DataLoadScreen.SEC_TYPE_WARR, fiveMinChartTab_Warrant);
        fiveMinChartMap.put(DataLoadScreen.SEC_TYPE_CBBC, fiveMinChartTab_CBBC);
        bigTabbedPanelMap.put(fiveMinChartTab_Stock, fiveMinChartMap);
        bigTabbedPanelMap.put(fiveMinChartTab_Warrant, fiveMinChartMap);
        bigTabbedPanelMap.put(fiveMinChartTab_CBBC, fiveMinChartMap);

        // Asssitant Data
        assistantDataMap.put(DataLoadScreen.SEC_TYPE_STOCK, assistantDataTab_Stock);
        assistantDataMap.put(DataLoadScreen.SEC_TYPE_WARR, assistantDataTab_Stock);
        assistantDataMap.put(DataLoadScreen.SEC_TYPE_CBBC, assistantDataTab_Stock);
        bigTabbedPanelMap.put(assistantDataTab_Stock, assistantDataMap);

        // Transaction
        transactionMap.put(DataLoadScreen.SEC_TYPE_STOCK, turnoverAnalysisTab);
        transactionMap.put(DataLoadScreen.SEC_TYPE_WARR, turnoverAnalysisTab);
        transactionMap.put(DataLoadScreen.SEC_TYPE_CBBC, turnoverAnalysisTab);
        bigTabbedPanelMap.put(turnoverAnalysisTab, transactionMap);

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
        bigTabbedPanelSession_WarCBBC = brokerNameTab;
        bigTabbedPanelSession_AShare = aShareQuoteTab;
        bigTabbedPanelSession_SDTDC = dtdcTab;
        bigTabbedPanelSession_ADTDC = dtdcTab;

    }

    private TabPanel getNextActiveTabPanel(int nextSecType, TabPanel preTabPanel,
            Map<TabPanel, Map<Integer, TabPanel>> map) {
        TabPanel nextTabPanel = null;
        nextTabPanel = map.get(preTabPanel).get(nextSecType);
        // System.out.println("[getNextActiveTabPanel] nextSecType = " +
        // nextSecType + ", preTabPanel = " +
        // preTabPanel.getClass().getSimpleName() + ", nextTabPanel = " +
        // preTabPanel.getClass().getSimpleName() +
        // ", map = " + map);
        return nextTabPanel;
    }

    /**
     * Create GUI for this screen.
     */
    private void createGUI() {
        /* get multi language text for tabs */
        for (int i = 0; i < 3; i++) {
            // analyticalDataTxt[i] = ResManager.getText(
            // "SingleQuoteScreen.analyticalDataTxt", i);
            // relatedSecTxt[i] = ResManager.getText(
            // "SingleQuoteScreen.relatedSecTxt", i);

            brokerNameTxt[i] = ResManager.getText("SingleQuoteScreen.brokerNameTxt_Short", i);
            RealTimeChartTxt[i] = ResManager.getText("SingleQuoteScreen.RealTimeChartTxt", i);
            assistantDataTxt[i] = ResManager.getText("SingleQuoteScreen.assistantDataTxt", i);
            trunoverAnalysisTxt[i] = ResManager.getText("SingleQuoteScreen.trunoverAnalysisTxt", i);
            AShareQuoteTxt[i] = ResManager.getText("SingleQuoteScreen.AShareQuoteTxt", i);
            outQtyLPChartTxt[i] = ResManager.getText("SingleQuoteScreen.OutQtyLPChartTxt", i);
            DTDCTabTxt[i] = ResManager.getText("SingleQuoteScreen.DTDCTabTxt", i);
            CASVCMTTxt[i] = ResManager.getText("SingleQuoteScreen.CASVCMTTxt", i);
        }

        /* HeaderPanel */
        headerPanel = new HeaderPanel(this, false);

        /* CommonDataPanel */
        commonDataPanel = new CommonDataPanel(this);

        /* calculateDataLayer */
        stockCalculateDataPanel = new CalculateDataPanel_Stock(this);
        warrantCalculateDataPanel = new CalculateDataPanel_Warrant(this);
        cbbcCalculateDataPanel = new CalculateDataPanel_CBBC(this);
        calculateDataLayer = new IQLayer();
        calculateDataLayer.addLayer(DataLoadScreen.SEC_TYPE_STOCK + "", stockCalculateDataPanel);
        calculateDataLayer.addLayer(DataLoadScreen.SEC_TYPE_WARR + "", warrantCalculateDataPanel);
        calculateDataLayer.addLayer(DataLoadScreen.SEC_TYPE_CBBC + "", cbbcCalculateDataPanel);

        middlePanel = new MiddlePanel(this);

        // /* BidAskSummaryPanel */
        // bidAskSummaryPanel = new BidAskSummaryPanel(this);
        //
        // /* TransactionPanel */
        // transactionPanel = new TransactionPanel(this, 6, 20, true, false);
        //
        // /* smallTabbedPane */
        // analyticalDataTab_Stock = new AnalyticalDataTabPanel_Stock(this);
        // analyticalDataTab_Warrant = new AnalyticalDataTabPanel_Warrant(this);
        // analyticalDataTab_CBBC = new AnalyticalDataTabPanel_CBBC(this);
        // relatedSecTab = new RelatedSecTabPanel(this);

        /* bigTabbedPane */
        brokerNameTab = new BrokerNameTabPanel(this);
        turnoverAnalysisTab = new TurnoverAnalysisTabPanel(this);
        aShareQuoteTab = new AShareQuoteTabPanel(this);
        outQtyLPChartTab = new OutQtyLPChartTabPanel(this);
        assistantDataTab_Stock = new AssistantDataTabPanel_Stock(this);

        dtdcTab = new DTDCTabPanel(this);
        CASVCMTabPanel = new CASVCMTabPanel(this);

        fiveMinChartTab_Stock = new FiveMinChartTabPanel_Stock(this);
        fiveMinChartTab_Warrant = new FiveMinChartTabPanel_Warrant(this);
        fiveMinChartTab_CBBC = new FiveMinChartTabPanel_CBBC(this);

        // smallTabbedPane = new IQTabbedPane();
        // smallTabbedPane.addTab(analyticalDataTab_Stock, analyticalDataTxt);
        // smallTabbedPane.addTab(analyticalDataTab_Warrant, analyticalDataTxt);
        // smallTabbedPane.addTab(analyticalDataTab_CBBC, analyticalDataTxt);
        // smallTabbedPane.addTab(relatedSecTab, relatedSecTxt);
        // smallTabbedPane.setDivideRatio(0.1);

        bigTabbedPane = new IQTabbedPane(IQTabbedPane.TOP_STYLE, false, true);
        bigTabbedPane.addTab(brokerNameTab, brokerNameTxt);
        bigTabbedPane.addTab(fiveMinChartTab_Stock, RealTimeChartTxt);
        bigTabbedPane.addTab(fiveMinChartTab_Warrant, RealTimeChartTxt);
        bigTabbedPane.addTab(fiveMinChartTab_CBBC, RealTimeChartTxt);
        bigTabbedPane.addTab(assistantDataTab_Stock, assistantDataTxt);
        bigTabbedPane.addTab(turnoverAnalysisTab, trunoverAnalysisTxt);
        bigTabbedPane.addTab(aShareQuoteTab, AShareQuoteTxt);
        bigTabbedPane.addTab(outQtyLPChartTab, outQtyLPChartTxt);
        bigTabbedPane.addTab(dtdcTab, DTDCTabTxt);
        bigTabbedPane.addTab(CASVCMTabPanel, CASVCMTTxt);
        bigTabbedPane.setDivideRatio(0.063);

        // /* small tab */
        // smallEnableTabList_Stock.add(analyticalDataTab_Stock);
        // smallEnableTabList_Stock.add(relatedSecTab);
        //
        // smallEnableTabList_War.add(analyticalDataTab_Warrant);
        // smallEnableTabList_War.add(relatedSecTab);
        //
        // smallEnableTabList_CBBC.add(analyticalDataTab_CBBC);
        // smallEnableTabList_CBBC.add(relatedSecTab);

        /* big tab */
        bigEnableTabList_Stock.add(brokerNameTab);
        bigEnableTabList_Stock.add(fiveMinChartTab_Stock);
        bigEnableTabList_Stock.add(assistantDataTab_Stock);
        bigEnableTabList_Stock.add(turnoverAnalysisTab);

        bigEnableTabList_AShare.add(brokerNameTab);
        bigEnableTabList_AShare.add(fiveMinChartTab_Stock);
        bigEnableTabList_AShare.add(assistantDataTab_Stock);
        bigEnableTabList_AShare.add(turnoverAnalysisTab);
        bigEnableTabList_AShare.add(aShareQuoteTab);

        bigEnableTabList_War.add(brokerNameTab);
        bigEnableTabList_War.add(fiveMinChartTab_Warrant);
        bigEnableTabList_War.add(turnoverAnalysisTab);
        bigEnableTabList_War.add(outQtyLPChartTab);

        bigEnableTabList_CBBC.add(brokerNameTab);
        bigEnableTabList_CBBC.add(fiveMinChartTab_CBBC);
        bigEnableTabList_CBBC.add(turnoverAnalysisTab);
        bigEnableTabList_CBBC.add(outQtyLPChartTab);

        bigEnableTabList_SDTDC.add(brokerNameTab);
        bigEnableTabList_SDTDC.add(fiveMinChartTab_Stock);
        bigEnableTabList_SDTDC.add(assistantDataTab_Stock);
        bigEnableTabList_SDTDC.add(turnoverAnalysisTab);
        bigEnableTabList_SDTDC.add(dtdcTab);

        bigEnableTabList_ADTDC.add(brokerNameTab);
        bigEnableTabList_ADTDC.add(fiveMinChartTab_Stock);
        bigEnableTabList_ADTDC.add(assistantDataTab_Stock);
        bigEnableTabList_ADTDC.add(turnoverAnalysisTab);
        bigEnableTabList_ADTDC.add(aShareQuoteTab);
        bigEnableTabList_ADTDC.add(dtdcTab);

        // default
        // smallTabbedPane.setEnableTabList(smallEnableTabList_Stock);
        bigTabbedPane.setEnableTabList(bigEnableTabList_Stock);
        // smallTabbedPane.setCurrSelectedTab(analyticalDataTab_Stock);
        bigTabbedPane.setCurrSelectedTab(brokerNameTab);

        this.configTabbedPanelMap();

        /* RelatedNewsPanel */
        relatedNewsPanel = new RelatedNewsPanel(this);

        final double BW = 890D;
        final double BH = 590D;

        double w1 = 240D / BW;
        int vSplitLineWidth = 4;
        double w2 = 240D / BW;
        double w3 = TableLayout.FILL;

        double h1 = 40D / BH;
        double h2 = 165D / BH;
        double h3 = 121D / BH;
        double h4 = 25D / BH;
        double h5 = 104D / BH;
        double h6 = TableLayout.FILL;
        int hSplitLineWidth = 1;

        double[][] size = { { w1, vSplitLineWidth, w2, vSplitLineWidth, w3 },
                { h1, h2, hSplitLineWidth, h3, hSplitLineWidth, h4, hSplitLineWidth, h5, hSplitLineWidth, h6 } };
        this.setLayout(new TableLayout(size));

        this.add(headerPanel, "0, 0, 4, 0");
        this.add(commonDataPanel, "0, 1, 0, 3");
        this.add(calculateDataLayer, "0, 5, 0, 9");

        // this.add(middlePanel.bidAskSummaryPanel, "2, 1, 2, 2");
        // this.add(middlePanel.transactionPanel, "2, 3, 2, 5");
        // this.add(middlePanel.smallTabbedPane, "2, 7, 2, 9");
        // this.add(middlePanel, "2, 1, 2, 9");
        this.add(this.middlePanel, "2, 1, 2, 9"); // Changed by Rocky

        this.add(bigTabbedPane, "4, 1, 4, 7");
        this.add(relatedNewsPanel, "4, 9, 4, 9");

        // // Issue 1: the effect
        // Color color1 = Color.DARK_GRAY;
        // Color color2 = new Color(255, 0, 0);
        // Color x = Color.RED.darker();
        // Color y = Color.ORANGE.darker();
        // IQShadowLabel leftShadow = new IQShadowLabel(SwingConstants.VERTICAL);
        // IQShadowLabel rightShadow = new IQShadowLabel(SwingConstants.VERTICAL);
        // // IQShadowLabel leftShadow = new IQShadowLabel(SwingConstants.HORIZONTAL);
        // // IQShadowLabel rightShadow = new IQShadowLabel(SwingConstants.HORIZONTAL);
        // leftShadow.setFromToColor(color2, color1);
        // rightShadow.setFromToColor(color1, color2);
        // leftShadow.setFromToColor(x, y);
        // rightShadow.setFromToColor(y, x);
        this.add(leftShadow, "1, 1, 1, 9");
        this.add(rightShadow, "3, 1, 3, 9");
    }

    /**
     * Hide the summaryDataLayer if isHide flag is true.
     * 
     * @param isHide
     */
    public void hideSummaryDataLayer(boolean isOpenModel) {// disable this funciton
        // if (isHide) {
        // middlePanel.smallTabbedPane.setVisible(false);
        // this.add(middlePanel.transactionPanel, "2, 3, 2, 9");
        // } else {
        // middlePanel.smallTabbedPane.setVisible(true);
        // this.add(middlePanel.transactionPanel, "2, 3, 2, 5");
        // this.add(middlePanel.smallTabbedPane, "2, 7, 2, 9");
        //			
        // // this.add(middlePanel.bidAskSummaryPanel, "2, 1, 2, 2");
        // // this.add(middlePanel.transactionPanel, "2, 3, 2, 5");
        // // this.add(middlePanel.smallTabbedPane, "2, 7, 2, 9");
        //
        // }
        // this.middlePanel.hideSummaryDataLayer(isOpenModel);
    }

    public void ChangeLayout() { // Enable this function
        this.middlePanel.changeLayout();
    }

    public void active(Map<Object, Object> linkInfoMap) {
    	
    	// System.err.println(" active(Map) is called in SQ");
    	
        String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        if (code == null || StaticDataController.isAShareCode(code)) {
            code = currHCode;
        }
        if (code == null || code.trim().equals("")) {
            code = StaticConst.DEFAULTCODE_HK;
        }

        code = Util.codeTrim(code);
        Object flag = linkInfoMap.get(StaticConst.CHANGE_TO_VCM_TAB);
        if (isActive()) {
            if (!code.equals(currHCode)) {
                this.changeSecCode(code);
            }
            if (Boolean.TRUE.equals(flag)) {
                changeToVCMTab();
            }
            return;
        } else {
            if (code.equals(currHCode)) {
                this.headerPanel.setSecCode(currHCode);
                /* add request */
                this.doRequest(true);

                // if (middlePanel.smallTabbedPane.getActiveTabPanel() == middlePanel.relatedSecTab) {
                // middlePanel.relatedSecTab.getRelatedSecPanel().active();
                // }
                middlePanel.active(currHCode, code);
                if (bigTabbedPane.getActiveTabPanel() == turnoverAnalysisTab) {
                    turnoverAnalysisTab.getTransactionChartPanel().active();
                } else if (bigTabbedPane.getActiveTabPanel() == aShareQuoteTab) {
                    aShareQuoteTab.getAShareQuotePanel().active();
                } else if (this.bigTabbedPane.getActivePanel() == this.fiveMinChartTab_Stock) {
                	if(this.fiveMinChartTab_Stock.isActive()){
                		this.fiveMinChartTab_Stock.onlySendChartRequest();
                	}else {
                		this.fiveMinChartTab_Stock.active();
                	}
                } else if (this.bigTabbedPane.getActivePanel() == this.fiveMinChartTab_CBBC) {
                	if(this.fiveMinChartTab_CBBC.isActive()){
                		this.fiveMinChartTab_CBBC.onlySendChartRequest();
                	}else {
                		this.fiveMinChartTab_CBBC.active();
                	}
                } else if (this.bigTabbedPane.getActivePanel() == this.fiveMinChartTab_Warrant) {
                	if(this.fiveMinChartTab_Warrant.isActive()){
                		this.fiveMinChartTab_Warrant.onlySendChartRequest();
                	}else{
                		this.fiveMinChartTab_Warrant.active();
                	}
                } else if (this.bigTabbedPane.getActivePanel() == this.CASVCMTabPanel) {
                	if(this.CASVCMTabPanel.isActive()) {
                		// this.CASVCMTabPanel.active();
                		this.CASVCMTabPanel.regFieldsToScreen(true);
                		// this.CASVCMTabPanel.changeSecCode();                		
                	} else {
                		this.CASVCMTabPanel.active();
                		this.CASVCMTabPanel.regFieldsToScreen(true);
                		// this.CASVCMTabPanel.changeSecCode();
                	} 
                }
                
                relatedNewsPanel.active();
            } else {
                codeToFieldPanelMap.clear();
                middlePanel.active(currHCode, code);
                // if (middlePanel.smallTabbedPane.getActiveTabPanel() == middlePanel.relatedSecTab) {
                // middlePanel.relatedSecTab.getRelatedSecPanel().setActive(true);
                // }
                if (bigTabbedPane.getActiveTabPanel() == turnoverAnalysisTab) {
                    turnoverAnalysisTab.getTransactionChartPanel().setActive(true);
                }
                // relatedNewsPanel.active();
                this.changeSecCode(code);
                
                
                // To fix the bug: if the code =1398, then active the Chart Tab.  
                if (this.bigTabbedPane.getActivePanel() == this.fiveMinChartTab_Stock) {
                	if(this.fiveMinChartTab_Stock.isActive()){
                		this.fiveMinChartTab_Stock.onlySendChartRequest();
                	}else {
                		this.fiveMinChartTab_Stock.active();
                	}
                } else if (this.bigTabbedPane.getActivePanel() == this.CASVCMTabPanel) {
            		this.CASVCMTabPanel.inactive();
            		this.CASVCMTabPanel.active();
                }
                
//                if (this.bigTabbedPane.getActivePanel() == this.fiveMinChartTab_Stock) {
//                    this.fiveMinChartTab_Stock.onlySendChartRequest();
//                } else if (this.bigTabbedPane.getActivePanel() == this.fiveMinChartTab_CBBC) {
//                    this.fiveMinChartTab_CBBC.onlySendChartRequest();
//                } else if (this.bigTabbedPane.getActivePanel() == this.fiveMinChartTab_Warrant) {
//                    this.fiveMinChartTab_Warrant.onlySendChartRequest();
//                }
                
            }
            if (Boolean.TRUE.equals(flag)) {
                changeToVCMTab();
            }
            headerPanel.addHistory(code);
            this.setFocus();
            this.setActive(true);
        }
    }

    public void changeToVCMTab() {
        if (this.bigTabbedPane.getActivePanel() != this.CASVCMTabPanel
                && this.bigTabbedPane.getEnableTabList().contains(this.CASVCMTabPanel)) {
            this.bigTabbedPane.switchTab(this.CASVCMTabPanel);
        }
    }

    public void inactive() {
    	
    	// System.err.println(" ---inactive() is called in SQ.  isActive()=" + isActive());
    	
        if (isActive()) {
            /* remove request */
            this.doRequest(false);

            this.unsubFiveChart(currHCode);
            this.unsubDailyChart();
            
            middlePanel.inactive();

            bigTabbedPane.inactive();
            
            this.CASVCMTabPanel.inactive();
            
            fiveMinChartTab_Stock.inactive();
            fiveMinChartTab_Warrant.inactive();
            fiveMinChartTab_CBBC.inactive();
            
            // CASVCMTabPanel.inactive();  // we can not inactive this panel. 
            
            if(turnoverAnalysisTab.getTransactionChartPanel() != null){
            	turnoverAnalysisTab.getTransactionChartPanel().inactive();
            }
            
            relatedNewsPanel.inactive();
            headerPanel.inactive();
            this.middlePanel.inactive();
            this.clearData();
            this.setActive(false);
            
            
        }
    }

    private void unsubDailyChart() {
        if (this.bigTabbedPane.getActivePanel() == this.fiveMinChartTab_Stock) {
            this.fiveMinChartTab_Stock.stopDailyChartRequest();
        } else if (this.bigTabbedPane.getActivePanel() == this.fiveMinChartTab_CBBC) {
            this.fiveMinChartTab_CBBC.stopDailyChartRequest();
        } else if (this.bigTabbedPane.getActivePanel() == this.fiveMinChartTab_Warrant) {
            this.fiveMinChartTab_Warrant.stopDailyChartRequest();
        }
    }

    @Override
    public void update(DataStruct obj) {
        final DataStruct dataStruct = obj;
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                QuoteQueue quoteQueue = null;
                boolean isSnapshot = false;
                if (dataStruct instanceof QuoteQueue) {
                    quoteQueue = (QuoteQueue) dataStruct;
                    isSnapshot = quoteQueue.isSnapShot();
                } else if (dataStruct instanceof SortStruct) {
                    middlePanel.relatedSecTab.getRelatedSecPanel().update(dataStruct);
                } else if (dataStruct instanceof NewsInfoList) {
                    relatedNewsPanel.update(dataStruct);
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

                        // if(value == null) // TODO
                        // {
                        // return;
                        // }

                        if (key.equals(ResManager.getFieldID("Top5TranPrice"))) {
                            turnoverAnalysisTab.getTransactionChartPanel().refresh(key, value);
                            continue;
                        }

                        panelList = fieldToPanelMap.get(key);
                        if ((panelList == null) || (panelList.size() <= 0)) {
                            // System.out.println("[update] fieldID = " + key + ", value = " + value);
                            if (value instanceof ChartData) {
                                aShareQuoteTab.update((ChartData) value);
                                dtdcTab.update((ChartData) value);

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
                                    // panel.refresh(key, value);
                                    // Modified by Rocky, due to Snapshot/BC handle, for quotation
                                	panel.refresh(key, value, isSnapshot);
                                    panel.refresh(code, key, value, isSnapshot);
                                    // if (value != null) {
                                    // System.err.println("panel=" + panel.getClass().getSimpleName() + "\t key="
                                    // + key + "\t value=" + value.getClass().getSimpleName()
                                    // + "\t isSnapshot=" + isSnapshot);
                                    // } else {
                                    // System.err.println("panel=" + panel.getClass().getSimpleName() + "\t key="
                                    // + key + "\t isSnapshot=" + isSnapshot);
                                    //
                                    // }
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
        commonDataPanel.clearData();
        calculateDataLayer.clearData();
        // bidAskSummaryPanel.clearData();
        // transactionPanel.clearData();
        // smallTabbedPane.clearData();
        middlePanel.clearData();
        bigTabbedPane.clearData();
        relatedNewsPanel.clearData();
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

    public String getDTDCCode() {
        return currDTDCCode;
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
            // panelList.add(panel);

            if (!panelList.contains(panel)) {
                panelList.add(panel);
            }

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
        // Color backgroundColour = ResManager.getColor("BigTabbedPanelBgColor");
        Color backgroundColour = ResManager.getColor("SingleQuoteScreen.GridLineColor");
        this.setBackground(backgroundColour);

        // Color tabBgColor = ResManager.getColor("GridLineColor");
        // Color colTitleColor = ResManager.getColor("ColTitleColor");
        // Color highlightTextColor = ResManager.getColor("TextLinkColor");
        // smallTabbedPane.setColors(tabBgColor, colTitleColor, highlightTextColor);
        // bigTabbedPane.setColors(tabBgColor, colTitleColor, highlightTextColor);

        Color tabBG = ResManager.getColor("TabBG");
        Color highlightLine = ResManager.getColor("HighlightLine");
        Color selectedTabsText = ResManager.getColor("SelectedTabsText");
        Color selectedTabsBG = ResManager.getColor("SelectedTabsBG");
        Color selectedShadowTo = ResManager.getColor("SelectedShadowTo");
        Color selectedTabsBorder = ResManager.getColor("SelectedTabsBorder");
        Color unselectedTabsText = ResManager.getColor("UnselectedTabsText");
        Color unselectedTabsBG = ResManager.getColor("UnselectedTabsBG");
        Color unselectedShadowTo = ResManager.getColor("UnselectedShadowTo");
        Color unselectedTabsBorder = ResManager.getColor("UnselectedTabsBorder");
        // smallTabbedPane.setColors(tabBG, highlightLine, unselectedTabsBG,
        // unselectedTabsText, unselectedTabsBorder, selectedTabsBG,
        // selectedTabsText, selectedTabsBorder, unselectedShadowTo);
        bigTabbedPane.setColors(tabBG, highlightLine, unselectedTabsBG, unselectedTabsText, unselectedTabsBorder,
                                selectedTabsBG, selectedTabsText, selectedTabsBorder, unselectedShadowTo);

        // smallTabbedPane.setColor();
        bigTabbedPane.setColor();

        headerPanel.setColor();
        commonDataPanel.setColor();
        calculateDataLayer.setColor();
        // bidAskSummaryPanel.setColor();
        // transactionPanel.setColor();
        relatedNewsPanel.setColor();

        brokerNameTab.setColor();
        fiveMinChartTab_Stock.setColor();
        fiveMinChartTab_Warrant.setColor();
        fiveMinChartTab_CBBC.setColor();
        assistantDataTab_Stock.setColor();
        turnoverAnalysisTab.setColor();
        aShareQuoteTab.setColor();
        outQtyLPChartTab.setColor();
        // analyticalDataTab_Stock.setColor();
        // analyticalDataTab_Warrant.setColor();
        // analyticalDataTab_CBBC.setColor();
        // relatedSecTab.setColor();

        Color shadowLeftColor = ResManager.getColor("SingleQuoteScreen.ShadowColor_1");
        Color shadowRightColor = ResManager.getColor("SingleQuoteScreen.ShadowColor_2");
        leftShadow.setFromToColor(shadowRightColor, shadowLeftColor);
        rightShadow.setFromToColor(shadowLeftColor, shadowRightColor);

        this.middlePanel.setColor();
    }

    public void setFont() {
        bigTabbedPane.setBaseFont(ResManager.getFont("TabFont"));
        // smallTabbedPane.setBaseFont(ResManager.getFont("TabFont"));
        // smallTabbedPane.setFont();
        bigTabbedPane.setFont();

        headerPanel.setFont();
        commonDataPanel.setFont();
        calculateDataLayer.setFont();
        // bidAskSummaryPanel.setFont();
        // transactionPanel.setFont();
        relatedNewsPanel.setFont();

        brokerNameTab.setFont();
        fiveMinChartTab_Stock.setFont();
        fiveMinChartTab_Warrant.setFont();
        fiveMinChartTab_CBBC.setFont();
        assistantDataTab_Stock.setFont();
        turnoverAnalysisTab.setFont();
        aShareQuoteTab.setFont();
        outQtyLPChartTab.setFont();
        // analyticalDataTab_Stock.setFont();
        // analyticalDataTab_Warrant.setFont();
        // analyticalDataTab_CBBC.setFont();
        // relatedSecTab.setFont();
        middlePanel.setFont();
    }

    public void setText() {
        // smallTabbedPane.setLanguage(ResManager.getLanguage());
        bigTabbedPane.setLanguage(ResManager.getLanguage());
        // smallTabbedPane.setText();
        bigTabbedPane.setText();

        headerPanel.setText();
        commonDataPanel.setText();
        calculateDataLayer.setText();
        // bidAskSummaryPanel.setText();
        // transactionPanel.setText();
        relatedNewsPanel.setText();

        brokerNameTab.setText();
        fiveMinChartTab_Stock.setText();
        fiveMinChartTab_Warrant.setText();
        fiveMinChartTab_CBBC.setText();
        assistantDataTab_Stock.setText();
        turnoverAnalysisTab.setText();
        aShareQuoteTab.setText();
        outQtyLPChartTab.setText();
        // analyticalDataTab_Stock.setText();
        // analyticalDataTab_Warrant.setText();
        // analyticalDataTab_CBBC.setText();
        // relatedSecTab.setText();
        middlePanel.setText();
    }

    public void windowDeIconified() {
        this.setFocus();
    }

    public void setFocus() {

        // boolean result =this.requestFocusInWindow();
        //        
        // System.err.println("requestFocusInWindow in SQ. result=" + result);
        // this.requestFocus();
        // this.requestFocusInWindow();

        super.setFocus();
        IQClient.printFocus("requestFocusInWindow in SQ. ");
        headerPanel.setFocus();
    }

    public String getScreenType() {
        screenType = StaticConst.SCREEN_TYPE_SECURITIES;
        return screenType;
    }

    @Override
    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DIVIDE: {
            bigTabbedPane.switchTab(this.getNextTabPanel(bigTabbedPane.getEnableTabList(), bigTabbedPane
                    .getActiveTabPanel()));
            break;
        }
        case ScreenAction.KEY_DECIMAL: {
            // smallTabbedPane.switchTab(this.getNextTabPanel(smallTabbedPane
            // .getEnableTabList(), smallTabbedPane.getActiveTabPanel()));
            middlePanel.keyPressed(key);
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

    // public void cdSrhJPanelAcitive() {
    // cdSearchJPanel.active();
    // }
    //
    // public CodeSearchJPanel getCdSrchJPanel() {
    // return cdSearchJPanel;
    // }

    public HeaderPanel getHeaderPanel() {
        return headerPanel;
    }

    public void setFrame(JFrame frame) {
        this.frame = frame;
        // if (frame != null) {
        // frame.setSize(NewsScreen.NEWS_WIDTH + IQClient.H_INSET_WIDTH, NewsScreen.NEWS_HEIGHT
        // + IQClient.V_INSET_HEIGHT);
        // }
    }

    @Override
    public boolean needTransCode() {
        return true;
    }

    @Override
    /*
     * * when system reconnect to Steam Server, we need to send the Only HTTP request to HTTP Server. SS request has
     * been done in Data process layer.
     */
    public void reconnect() {

        if (bigTabbedPane.getActiveTabPanel() == turnoverAnalysisTab) {
            turnoverAnalysisTab.getTransactionChartPanel().reconnect(); // Auto subscribe every 60 seconds.
        } else if (bigTabbedPane.getActiveTabPanel() == aShareQuoteTab) { //AH Prem Chart
            aShareQuoteTab.getAShareQuotePanel().reconnect();
        } else if (bigTabbedPane.getActiveTabPanel() == fiveMinChartTab_Stock) {
            // fiveMinChartTab_Stock.reconnect();
        } else if (bigTabbedPane.getActiveTabPanel() == fiveMinChartTab_Warrant) {
            // fiveMinChartTab_Warrant.reconnect();
        } else if (bigTabbedPane.getActiveTabPanel() == fiveMinChartTab_CBBC) {
            // fiveMinChartTab_CBBC.reconnect();
        } else if (bigTabbedPane.getActiveTabPanel() == outQtyLPChartTab) {
            outQtyLPChartTab.reconnect();
        } else if (bigTabbedPane.getActiveTabPanel() == bigTabbedPanelSession_SDTDC) {
            bigTabbedPanelSession_SDTDC.reconnect();
        } else if (bigTabbedPane.getActiveTabPanel() == bigTabbedPanelSession_ADTDC) {
            bigTabbedPanelSession_ADTDC.reconnect();
        }
        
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

    // private void keyinit() {
    // AWTEventListener l = new AWTEventListener() {
    // public void eventDispatched(AWTEvent event) {
    // if (event instanceof MouseEvent) {
    // if (event.getID() != MouseEvent.MOUSE_PRESSED) {
    // return;
    // }
    //
    // // System.out.println("x :  " + ((MouseEvent) event).getX() + ", y : " + ((MouseEvent)
    // // event).getY());
    // // System.out.println("show" + headerPanel.cdSearchJPanel.isShowing() + ", visable : " +
    // // headerPanel.cdSearchJPanel.isVisible());
    // // handle mouse click code search table
    // if (headerPanel.cdSearchJPanel.isShowing()) {
    // Component source = ((Component) ((MouseEvent) event).getSource());
    // boolean isSearchPanel = false;
    // while (source != null) {
    // source = source.getParent();
    // if (source instanceof CodeSearchJPanel) {
    // isSearchPanel = true;
    // break;
    // }
    // }
    // double x = ((MouseEvent) event).getX();
    // double y = ((MouseEvent) event).getY();
    // if (isSearchPanel && headerPanel.cdSearchJPanel.contains((int) x, (int) y)) {
    // return;
    // }
    // headerPanel.setCodeSearchVisible(false);
    // }
    // }
    // }
    // };
    // Toolkit tk = Toolkit.getDefaultToolkit();
    // tk.addAWTEventListener(l, AWTEvent.MOUSE_EVENT_MASK);
    // }
    public JTextField getTextField() {
        return getHeaderPanel().getTextField();
    }

}
