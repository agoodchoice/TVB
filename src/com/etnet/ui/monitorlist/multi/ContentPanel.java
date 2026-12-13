package com.etnet.ui.monitorlist.multi;

import info.clearthought.layout.TableLayout;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.Timer;

import com.etnet.client.IQClient;
import com.etnet.network.Sender;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.sortedstruct.SortFieldInfo;
import com.etnet.storage.struct.sortedstruct.SortOrder;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.monitorlist.HeaderPanel;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.MutiQuoteScreen;

public class ContentPanel extends IQPanel {
    private MonitorListMultiScreen screen;
    private TitlePanel titlePanel;
    private UnderlyingInfoPanel underlyingInfoPanel;
    private FilterPanel filterPanel;
    private TablePanel tablePanel;

    private boolean isWarrant = true;
    private boolean isStarMode = false;

    /* sort command parameter */
    private static final String WAR_REQ_ID = "4";
    private static final String CBBC_REQ_ID = "5";
    private final String reqID;
    private int seqNo = -1;
    private String code = "HSIS.HSI";
    private SortOrder sortOrder = new SortOrder();
    private SortOrder filteredSortOrder = new SortOrder();
    private List<String> filterStrList = new ArrayList<String>();
    private int start = 0;
    private int recordNum = 60;
    private static final int CACHE_RECORD_NO = 60;
    private int cache = ContentPanel.CACHE_RECORD_NO;

    /* quote command parameter */
    private String underlyingCode = null;
    private Vector<String> underlyingFieldIds = null;

    private List<String> fieldIdList = new ArrayList<String>();
    public static final String ISSUER_SHORT_NAME = "IssuerName";
    public static final String SEC_NAME = "SecName";
    private Map<String, Map<Integer, String>> mutiLangFieldIdMap = new HashMap<String, Map<Integer, String>>();
    private SortFieldInfo typeSortFieldInfo_war;
    private SortFieldInfo typeSortFieldInfo_cbbc;
    private Map<String, SortFieldInfo> allSortFieldInfoMap = new LinkedHashMap<String, SortFieldInfo>();
    private Vector<String> defSortFieldLst = new Vector<String>();
    private int viewType = IQViewPort.QUARTER_VIEW_PORT;
    
    int zoomIndex = 2;
    public final static int MAX_INDEX = 4;

    public ContentPanel(Screen screen, boolean isWarrant, int viewType) {
        this.screen = (MonitorListMultiScreen) screen;
        this.isWarrant = isWarrant;
        this.viewType = viewType;
        if (isWarrant) {
            reqID = ContentPanel.WAR_REQ_ID;
        } else {
            reqID = ContentPanel.CBBC_REQ_ID;
        }

        if (viewType == IQViewPort.VERTICAL_VIEW_PORT) {
            cache = ContentPanel.CACHE_RECORD_NO;
        } else {
            cache = ContentPanel.CACHE_RECORD_NO / 2;
        }

        this.dataInit();
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.setActive(true);
    }

    public void destory() {
        this.screen = null;
        tablePanel.screen(null);
        this.titlePanel.destory();
        this.removeAll();
        this.tablePanel = null;
        this.titlePanel = null;
        zoomIndex = 2;
    }

    public void dataInit() {
        this.configFieldId();
    }

    private void configFieldId() {
        String fieldID = null;
        SortFieldInfo sfi = null;

        fieldIdList.clear();
        allSortFieldInfoMap.clear();

        fieldID = ResManager.getFieldID("code");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = HeaderPanel.SEC_NAME;
        fieldIdList.add(fieldID);

        fieldID = ResManager.getFieldID("nominal");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("change");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("perChange");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("turnover");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("noOfTransaction");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("bid");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("ask");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("exercsePrice");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
        allSortFieldInfoMap.put(fieldID, sfi);

        if (isWarrant) {
            fieldID = ResManager.getFieldID("perIV");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
            allSortFieldInfoMap.put(fieldID, sfi);

            fieldID = ResManager.getFieldID("PerMoneyness");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
            allSortFieldInfoMap.put(fieldID, sfi);

            fieldID = ResManager.getFieldID("perPremium");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
            allSortFieldInfoMap.put(fieldID, sfi);

            fieldID = ResManager.getFieldID("effectiveGearingRatio");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
            allSortFieldInfoMap.put(fieldID, sfi);

            fieldID = ResManager.getFieldID("delta");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
            allSortFieldInfoMap.put(fieldID, sfi);

            fieldID = ResManager.getFieldID("entitlementRatio");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
            allSortFieldInfoMap.put(fieldID, sfi);
        } else {
            fieldID = ResManager.getFieldID("callPrice");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
            allSortFieldInfoMap.put(fieldID, sfi);

            fieldID = ResManager.getFieldID("PerChgToCallPrice");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
            allSortFieldInfoMap.put(fieldID, sfi);

            fieldID = ResManager.getFieldID("perPremium");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
            allSortFieldInfoMap.put(fieldID, sfi);

            fieldID = ResManager.getFieldID("gearingRatio");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
            allSortFieldInfoMap.put(fieldID, sfi);
        }

        // fieldID = ResManager.getFieldID("perPremium");
        // fieldIdList.add(fieldID);
        // sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        // allSortFieldInfoMap.put(fieldID, sfi);
        //
        // if (contentPanel.isWarrant()) {
        // fieldID = ResManager.getFieldID("effectiveGearingRatio");
        // fieldIdList.add(fieldID);
        // sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
        // allSortFieldInfoMap.put(fieldID, sfi);
        // } else {
        // fieldID = ResManager.getFieldID("gearingRatio");
        // fieldIdList.add(fieldID);
        // sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
        // allSortFieldInfoMap.put(fieldID, sfi);
        // }

	        fieldID = ResManager.getFieldID("availableTradingDay");
	        fieldIdList.add(fieldID);
	        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
	        allSortFieldInfoMap.put(fieldID, sfi);
	
	        fieldID = ResManager.getFieldID("perOutstandingQuantity");
	        fieldIdList.add(fieldID);
	        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
	        allSortFieldInfoMap.put(fieldID, sfi);
	
	        fieldID = ResManager.getFieldID("outstandingQuantity");
	        fieldIdList.add(fieldID);
	        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
	        allSortFieldInfoMap.put(fieldID, sfi);
	
	        fieldID = ResManager.getFieldID("expiryDate");
	        fieldIdList.add(fieldID);
	        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
	        allSortFieldInfoMap.put(fieldID, sfi);

        
        if (isWarrant) {
	        this.configFieldId4One("D_isInTheRange", SortFieldInfo.SORT_DES);
	        this.configFieldId4One("D_PotentialReturn", SortFieldInfo.SORT_DES);
	        this.configFieldId4One("D_StrikeDistanceRate", SortFieldInfo.SORT_DES);
	        
	        this.configFieldId4One("D_UpperStrikePrice", SortFieldInfo.SORT_DES);
	        this.configFieldId4One("D_LowerStrikePrice", SortFieldInfo.SORT_DES);
	        
	        this.configFieldId4One("D_UpperStrikeDistanceRate", SortFieldInfo.SORT_DES);
	        this.configFieldId4One("D_LowerStrikeDistanceRate", SortFieldInfo.SORT_DES);
	        this.configFieldId4One("D_StrikeWidth", SortFieldInfo.SORT_ASC);
        }
        
        fieldID = HeaderPanel.ISSUER_SHORT_NAME;
        fieldIdList.add(fieldID);

        fieldID = ResManager.getFieldID("secType");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);
        typeSortFieldInfo_war = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        typeSortFieldInfo_cbbc = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);

        /* Security Name */
        Map<Integer, String> langToFieldIdMap_SecName = new HashMap<Integer, String>();
        // EN
        fieldID = ResManager.getFieldID("nameEng");
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);
        langToFieldIdMap_SecName.put(ResManager.ENG, fieldID);
        // SC
        fieldID = ResManager.getFieldID("nameSChi");
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);
        langToFieldIdMap_SecName.put(ResManager.SC, fieldID);
        // TC
        fieldID = ResManager.getFieldID("nameTChi");
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);
        langToFieldIdMap_SecName.put(ResManager.TC, fieldID);
        mutiLangFieldIdMap.put(HeaderPanel.SEC_NAME, langToFieldIdMap_SecName);

        
        /* Issuer Name */
        Map<Integer, String> langToFieldIdMap_IssuerName = new HashMap<Integer, String>();
        // EN
        fieldID = ResManager.getFieldID("IssuerShortEnName");
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);
        langToFieldIdMap_IssuerName.put(ResManager.ENG, fieldID);
        // SC
        fieldID = ResManager.getFieldID("IssuerShortScName");
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);
        langToFieldIdMap_IssuerName.put(ResManager.SC, fieldID);
        // TC
        fieldID = ResManager.getFieldID("IssuerShortTcName");
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);
        langToFieldIdMap_IssuerName.put(ResManager.TC, fieldID);
        mutiLangFieldIdMap.put(HeaderPanel.ISSUER_SHORT_NAME, langToFieldIdMap_IssuerName);

        // set default sort field
        defSortFieldLst.add(ResManager.getFieldID("secType"));
        defSortFieldLst.add(ResManager.getFieldID("code"));

        for (int p = 0; p < defSortFieldLst.size(); p++) {
            String fid = defSortFieldLst.get(p);
            sortOrder.setOrder(p, allSortFieldInfoMap.get(fid));

            if (fid.equalsIgnoreCase(ResManager.getFieldID("secType"))) {
                sortOrder.setOrder(p, (this.isWarrant() ? typeSortFieldInfo_war : typeSortFieldInfo_cbbc));
            }
        }
    }

    private void configFieldId4One(String fidString, String sortOrder) {
    	String fieldID = ResManager.getFieldID(fidString);
        fieldIdList.add(fieldID);
        SortFieldInfo sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);
    }
    
    public void changeSecCode(String newCode) {

        this.setDisplayAll();

        if ((code != null) && (!code.trim().equals(""))) {
            if ((underlyingCode != null) && (!underlyingCode.trim().equals(""))) {
                screen.getCommandController().unSubscribeCode(underlyingCode, underlyingFieldIds, screen);
            }

            underlyingInfoPanel.clearData();
            this.underlyingCode = newCode;
            underlyingInfoPanel.setUnderlyingCode(underlyingCode);
            screen.getCommandController().subscribeCode(underlyingCode, underlyingFieldIds, screen);

            this.setCode(underlyingCode);
            this.sendSortRequest();
        }
    }

    public int getSortFieldIdIdx() {
        SortFieldInfo sfi = sortOrder.get(0);
        String fid = sfi.getFieldID();
        int pos = fieldIdList.indexOf(fid);
        return pos;
    }

    public int getSortFieldID(int n) {
        SortFieldInfo sfi = sortOrder.get(n);
        String fid = sfi.getFieldID();

        if (mutiLangFieldIdMap.containsValue(fid)) {
            fid = HeaderPanel.ISSUER_SHORT_NAME;
        } else if (mutiLangFieldIdMap.containsValue(fid)) {

        }
        int pos = fieldIdList.indexOf(fid);
        return pos;
    }

    public String getCode() {
        return code;
    }

    public UnderlyingInfoPanel getUnderlyingInfoPanel() {
        return underlyingInfoPanel;
    }

    public void setUnderlyingInfoPanel(UnderlyingInfoPanel underlyingInfoPanel) {
        this.underlyingInfoPanel = underlyingInfoPanel;
    }

    public TablePanel getTablePanel() {
        return tablePanel;
    }

    public void setTablePanel(TablePanel tablePanel) {
        this.tablePanel = tablePanel;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getUnderlyingCode() {
        return underlyingCode;
    }

    public void setUnderlyingCode(String underlyingCode) {
        this.underlyingCode = underlyingCode;
    }

    private void createGUI() {
        titlePanel = new TitlePanel(this, screen.getControllBar(), isWarrant, viewType);
        tablePanel = new TablePanel(screen, isWarrant);
        tablePanel.setContentPanel(this);


        tablePanel.setFieldIdList(fieldIdList);
        tablePanel.setCacheRecordNumber(cache);

        titlePanel.setDataAccess(tablePanel.getDataAccess());
        titlePanel.setScreen(screen);

        underlyingInfoPanel = new UnderlyingInfoPanel();
        underlyingFieldIds = underlyingInfoPanel.getFieldIdsVector();
        underlyingInfoPanel.setUnderlyingCode(underlyingCode);
        filterPanel = new FilterPanel(this, underlyingInfoPanel, isWarrant, viewType);

        final double BH = MutiQuoteScreen.getViewPortSize(viewType).getHeight();
        double[][] size = { { TableLayout.FILL },
                { MutiQuoteScreen.getTitleBarHeight() / BH, 25 / BH, TableLayout.FILL } };
        
        this.setLayout(new TableLayout(size));
        this.add(titlePanel, "0, 0");
        this.add(filterPanel, "0, 1");
        this.add(tablePanel, "0, 2");
		
        tablePanel.setTitlePanel(titlePanel);	
        // tablePanel.initCol();
        // tablePanel.initCol();
    }

    public void update(DataStruct dataStruct) {
        if (dataStruct instanceof QuoteQueue) {
            underlyingInfoPanel.update((QuoteQueue) dataStruct);
        }
        tablePanel.update(dataStruct);
    }

    // @Override
    // public void active()
    // {
    // if (!this.isActive())
    // {
    // this.setActive(true);
    //
    // if ((underlyingCode == null) || (underlyingCode.trim().equalsIgnoreCase("")))
    // {
    // underlyingCode = "HSIS.HSI";
    // underlyingInfoPanel.setUnderlyingCode(underlyingCode);
    // }
    // screen.getCommandController().subscribeCode(underlyingCode, underlyingFieldIds, screen);
    //
    // this.seqNo = -1;
    // this.setCodeListTimerStatus(true);
    // }
    // }

    @Override
    public void inactive() {
        if (this.isActive) {
            
            tablePanel.setZoomIndex(zoomIndex);
            // tablePanel.saveColList();
            this.setActive(false);
            
            tablePanel.clearCodeList();
            this.setCodeListTimerStatus(false);
            underlyingInfoPanel.clearData();

            if (!isStarMode) {
                if ((underlyingCode != null) && (!underlyingCode.trim().equalsIgnoreCase(""))) {
                    screen.getCommandController().unSubscribeCode(underlyingCode, underlyingFieldIds, screen);
                }

                if (seqNo != -1) {
                    screen.getCommandController().unSubscribeCodeSorting(reqID, seqNo,
                                                                         sortOrder.getOrder(0).getFieldID(), screen);
                    seqNo = -1;
                    tablePanel.clearCodeList();
                }
            }
        }
    }

    public void setDisplayAll() {
        filterPanel.setDisplayAll();
    }

    public void switchDisplayType() {
        filterPanel.switchDisplayType();
    }

    public void clearData() {
    }

    public void setColor() {
        titlePanel.setColor();
        filterPanel.setColor();
        tablePanel.setColor();
    }

    public void setFont() {
        titlePanel.setFont();
        filterPanel.setFont();
        tablePanel.setFont();
    }

    public void setText() {
        titlePanel.setText();
        filterPanel.setText();
        tablePanel.setText();
    }

    ActionListener codeListAction = new ActionListener() {
    	public void actionPerformed(ActionEvent e) {
        	timerCount ++;
        	
        	// IQClient.print("-timerCount=" + timerCount);
        	
        	if(timerCount % 60 == 0) {
        		sendCodeListRequest();
        		IQClient.print("--sendCodeListRequest() is called...." +"\t timerCount=" + timerCount);
        	}
        	
        	tablePanel.frefreshTable();
        }
    };

    //Timer codeListTimer = new Timer(60 * 1000, codeListAction);
    Timer codeListTimer = new Timer(1 * 1000, codeListAction);
    long timerCount = 0;

    public void setCodeListTimerStatus(boolean start) {
        boolean hasStart = codeListTimer.isRunning();
        if (start) {
            sendCodeListRequest();
            if (!hasStart) {
                codeListTimer.restart();
                timerCount = 0;
            }
        } else if ((!start) && (hasStart)) {
            codeListTimer.stop();
            timerCount = 0;
        }
    }

    private void sendCodeListRequest() {
        // comment on 2010-12-16
        // seqNo = screen.getCommandController().subscribeCodeSorting(reqID, seqNo, Sender.COMMAND_ADD_SNAPSHOT, code,
        // sortOrder, filterStrList, start, recordNum, screen);
        seqNo = screen.getCommandController().subscribeCodeSorting(reqID, seqNo, Sender.COMMAND_ADD_SNAPSHOT, code,
                                                                   getFilterSortOrder(), filterStrList, start,
                                                                   recordNum, screen);
        
        // System.err.println("--- getFilterSortOrder()=" + getFilterSortOrder());
        // System.err.println("--- code=" + code +"\t start=" + start + "\t-filterStrList=" + filterStrList +"\t recordNum=" + recordNum);
    }

    private SortOrder getFilterSortOrder() {
        filteredSortOrder.clear();
        if ((sortOrder != null) && (sortOrder.size() > 0)) {
            SortFieldInfo sfi = null;
            for (int i = 0; i < sortOrder.size(); i++) {
                sfi = sortOrder.get(i);
                if ((sfi != null) && (!filteredSortOrder.getAllSortFieldIds().contains(sfi.getFieldID()))) {
                    filteredSortOrder.addOrder(sfi);
                }
            }
        }
        return filteredSortOrder;
    }

    public void sendScrollRequest() {
        if (seqNo != -1) {
            // comment on 2010-12-16
            // seqNo = screen.getCommandController().subscribeCodeSorting(reqID, seqNo, Sender.COMMAND_ADD_SNAPSHOT,
            // code, sortOrder, filterStrList, start, recordNum, screen);
            this.sendCodeListRequest();
        }
    }

    public void sendSortRequest() {
        if (seqNo != -1) {
            screen.getCommandController().unSubscribeCodeSorting(reqID, seqNo, sortOrder.getOrder(0).getFieldID(),
                                                                 screen);
            tablePanel.clearCodeList();

            seqNo = -1;
        }

        start = 0;
        tablePanel.getDataAccess().setStartIndex(start);
        tablePanel.repaint();
        this.setCodeListTimerStatus(true);
    }

    public String setSort(int idx) {
        String fieldID = fieldIdList.get(idx);
        if (fieldID.equalsIgnoreCase(HeaderPanel.ISSUER_SHORT_NAME)) {
            fieldID = mutiLangFieldIdMap.get(fieldID).get(ResManager.getLanguage());
        } else if (fieldID.equalsIgnoreCase(HeaderPanel.SEC_NAME)) {
            fieldID = mutiLangFieldIdMap.get(fieldID).get(ResManager.getLanguage());
        }

        String sortType = SortFieldInfo.SORT_ASC;
        sortType = allSortFieldInfoMap.get(fieldID).getOrder();

        if (fieldID.equalsIgnoreCase(ResManager.getFieldID("secType"))) {
            sortType = (this.isWarrant() ? typeSortFieldInfo_war.getOrder() : typeSortFieldInfo_cbbc.getOrder());
        }

        defSortFieldLst.set(0, fieldIdList.get(idx));
        for (int p = 0; p < defSortFieldLst.size(); p++) {
            fieldID = defSortFieldLst.get(p);
            if (fieldID.equalsIgnoreCase(HeaderPanel.SEC_NAME)) {
                fieldID = mutiLangFieldIdMap.get(fieldID).get(ResManager.getLanguage());
            } else if (fieldID.equalsIgnoreCase(HeaderPanel.ISSUER_SHORT_NAME)) {
                fieldID = mutiLangFieldIdMap.get(fieldID).get(ResManager.getLanguage());
            }
            sortOrder.setOrder(p, allSortFieldInfoMap.get(fieldID));

            if (fieldID.equalsIgnoreCase(ResManager.getFieldID("secType"))) {
                sortOrder.setOrder(p, (this.isWarrant() ? typeSortFieldInfo_war : typeSortFieldInfo_cbbc));
            }
        }

        if (tablePanel.isStarMode()) {
            tablePanel.getDataAccess().sortData();
        } else {
            this.sendSortRequest();
        }

        return sortType;
    }

    public boolean isWarrant() {
        return isWarrant;
    }

    public void setWarrant(boolean isWarrant) {
        this.isWarrant = isWarrant;
    }

    public SortOrder getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(SortOrder sortOrder) {
        this.sortOrder = sortOrder;
    }

    public int getViewType() {
        return viewType;
    }

    public void setViewType(int viewType) {
        this.viewType = viewType;
    }

    public int getStart() {
        return start;
    }

    public void setStart(int start) {
        this.start = start;
    }

    public int getRecordNum() {
        return recordNum;
    }

    public void setRecordNum(int recordNum) {
        this.recordNum = recordNum;
    }

    public boolean isStarMode() {
        return isStarMode;
    }

    public void setStarMode(boolean isStarMode) {
        this.isStarMode = isStarMode;
        tablePanel.setStarMode(isStarMode);
    }

    public TitlePanel getTitlePanel() {
        return titlePanel;
    }

    public void setTitlePanel(TitlePanel titlePanel) {
        this.titlePanel = titlePanel;
    }

    public void changeUnderlyingCode(String secCode) {
        if ((code != null) && (!code.trim().equals(""))) {
            if ((underlyingCode != null) && (!underlyingCode.trim().equals(""))) {
                screen.getCommandController().unSubscribeCode(underlyingCode, underlyingFieldIds, screen);
            }

            underlyingInfoPanel.clearData();
            this.underlyingCode = code;
            underlyingInfoPanel.setUnderlyingCode(code);
            screen.getCommandController().subscribeCode(underlyingCode, underlyingFieldIds, screen);
        }
    }
    
    public void setZoomInOut() {

        tablePanel.setZoomInOut(zoomIndex);
        // this.invalidate();
    }

    public Screen getScreen() {
        return screen;
    }
}
