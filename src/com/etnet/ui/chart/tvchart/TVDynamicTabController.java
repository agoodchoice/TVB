package com.etnet.ui.chart.tvchart;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JFrame;

import com.etnet.client.AccessRightController;
import com.etnet.ui.chart.resource.SystemProperty;
import com.etnet.ui.chart.tvchart.TVTabSetupDialog.TabType;
import com.etnet.ui.comm.AbstractUpdateScreen;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

/**
 * @author David
 */
public class TVDynamicTabController {

    public static final String TVB_SAVE_BASE_PATH = System.getProperty("user.home") + File.separator + "IQ"
            + File.separator + "Chart" + File.separator + "TV" + File.separator;
    public static final String tabTypeKey = "tabTypeKey";
    public static final String userCodeAsTabName = "userCodeAsTabName";
    private TVChartScreen chartScreen; // real outside TV chart Screen.
    private List<TVPortfolioPanel> portfolioList = new ArrayList<TVPortfolioPanel>();
    private List<Map<String, Object>> tabsList = new ArrayList<Map<String, Object>>();
    public static int CHART_Default_TAB_NUM = 2;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    private JFrame frame;
    private static final String TAB_FILE_NAME = "tvTab.setting";
    private static final String FAIL_DIR_MIDDLE = "_fail_backup_";
    public static int[] initTVChartID = { 0, 1, 2, 3, 4 };

    // public static boolean isTV3_AcccessRight = true;
    
    public TVDynamicTabController(TVChartScreen chartScreen) {
    	// real outside TV chart Screen.
        this.chartScreen = chartScreen;
    }

    /**
     * create tab according to local file
     * 
     * @return true: create successfully by local file, false: local file not exist or create fail
     */
    @SuppressWarnings("unchecked")
    public boolean createTabAccordingToLocalFile() {
        List<Object> objList = null;
        try {
            objList = TVFileUtil.getObjectsFromFile(TVB_SAVE_BASE_PATH + TAB_FILE_NAME);
        } catch (IOException e1) {
            if (e1 instanceof FileNotFoundException) {
                System.err.println("cann't found tab local file, maybe it is first login.");
            } else {
                // create tab fail according to local file, then create default tab
                this.backupLocalFileIfExist();
                System.err.println("create tab fail by cookies, recover to default tab!, old data be backup.");
                e1.printStackTrace();
            }
            return false;
        }
        if (null != objList && objList.size() > 0) {
            if (objList.get(0) instanceof List) {
                List<Map<String, Object>> tabsList = (List<Map<String, Object>>) objList.get(0);
                try {
                    for (int i = 0; i < tabsList.size(); i++) {
                        Map<String, Object> paraMap = tabsList.get(i);
                        createTabAccrodingToType(paraMap);
                    }
                    return true;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }

    /**
     * create default tab
     */
    public void initDeafultTab() {
        this.tabsList.clear();
        this.portfolioList.clear();
        chartScreen.removeTVBLayerAllComponent();
        // default create tab
        String[] defaultCode = new String[] { "HSIS.HSI", "1" };
        for (int i = 0; i < CHART_Default_TAB_NUM; i++) {
            addSingleChart(defaultCode[i], initTVChartID[i], null, false);
        }
        
        if(AccessRightController.getInstance().isHaveSHShareAccessRight()) {
        	addDualChart("1398", "601398", initTVChartID[CHART_Default_TAB_NUM], initTVChartID[CHART_Default_TAB_NUM + 1],
                     null, false);
        }  
        
        addPortfolio(1, null, false);
        addSingleChart("CSI.000001", 4, null, false);
        // init tab name
        try {
            saveCodeTabNameToSessionMap(0, "HSI");
            saveCodeTabNameToSessionMap(1, "1");
            if(AccessRightController.getInstance().isHaveSHShareAccessRight()) {
            	saveCodeTabNameToSessionMap(2, "01398,SH 601398");
                saveFixTabNameToSessionMap(3, SystemProperty.getResource("TvbAddDlg.Portfolio"), "", "");
                saveCodeTabNameToSessionMap(4, "SHCI");
            }else {
	            saveFixTabNameToSessionMap(2, SystemProperty.getResource("TvbAddDlg.Portfolio"), "", "");
	            saveCodeTabNameToSessionMap(3, "SHCI");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void createTabAccrodingToType(Map<String, Object> map) throws Exception {
        if (map.get(tabTypeKey) == null) {
            throw new IllegalArgumentException("tabType value is null");
        }
        TabType tabType = TabType.getEnumByName(map.get(tabTypeKey).toString());
        if (tabType == null) {
            throw new IllegalArgumentException("can't get right tabType, tabName=" + map.get(tabTypeKey).toString());
        }
        switch (tabType) {
        case SINGLE_CHART:
            String defaultCode = (String) map.get(TVSingleChartPanel.defaultCodeKey);
            String backupCode = (String) map.get("tcName");
            defaultCode = convertIndexFutrueDisplayCode2ReallyCode(defaultCode, backupCode);
            Long chartId = (Long) map.get(TVSingleChartPanel.chartIDKey);
            if (chartId == null) {
                throw new Exception("chartId is null");
            }
            TVSingleChartPanel tab = addSingleChart(defaultCode, chartId, map, false);
            Object userCodeAsTab = map.get(userCodeAsTabName);
            if (userCodeAsTab == null) {
                tab.noCanChangeCodeModel(true);
            }
            break;
        case DUAL_CHART:
            String leftDefaultCode = (String) map.get(TVDualChartPanel.leftDefaultCodeKey);
            String rightDefaultCode = (String) map.get(TVDualChartPanel.rightDefaultCodeKey);
            String[] backCode = ((String) map.get("tcName")).split(",");
            if (backCode.length == 2) {
                leftDefaultCode = convertIndexFutrueDisplayCode2ReallyCode(leftDefaultCode, backCode[0]);
                rightDefaultCode = convertIndexFutrueDisplayCode2ReallyCode(rightDefaultCode, backCode[1]);
            }
            Long leftChartId = (Long) map.get(TVDualChartPanel.leftDefaultChartID);
            if (leftChartId == null) {
                throw new Exception("leftChartId is null in dual chart");
            }
            Long rightChartId = (Long) map.get(TVDualChartPanel.rightDefaultChartID);
            if (rightChartId == null) {
                throw new Exception("rightChartId is null in dual chart");
            }
            addDualChart(leftDefaultCode, rightDefaultCode, leftChartId, rightChartId, map, false);
            break;
        case PORTFOLOIE:
            Long portfolioType = (Long) map.get(TVPortfolioPanel.porfolioType);
            if (portfolioType == null) {
                throw new Exception("portfolioType is null");
            }
            addPortfolio(portfolioType, map, false);
            break;
        default:
        }
    }

    private String convertIndexFutrueDisplayCode2ReallyCode(String defaultCode, String backCode) {
        if (IndexFutureUtil.containDisplayCodeOrRealCode(defaultCode)) {
            String displayCode = IndexFutureUtil.realCode2DisplayCode(defaultCode);
            displayCode = displayCode == null ? defaultCode : displayCode;
            return IndexFutureUtil.getIndexFutRealCode(IndexFutureUtil.displayCode2IndexFutStruct(displayCode));
        } else if (IndexFutureUtil.containDisplayCodeOrRealCode(backCode)) {
            return IndexFutureUtil.getIndexFutRealCode(IndexFutureUtil.displayCode2IndexFutStruct(backCode));
        }
        return defaultCode;
    }

    public void addTabByTabType(TabType tabType, String defaultCode, boolean isCanChangeCode) {
        switch (tabType) {
        case SINGLE_CHART:
            TVSingleChartPanel chartPanel = this.addSingleChart(defaultCode, TabType.SINGLE_CHART.getUniqueId(), null,
                                                                true);
            if (defaultCode != null) {
                chartPanel.noCanChangeCodeModel(!isCanChangeCode);
            }
            break;
        case DUAL_CHART:
            long tabId = TabType.SINGLE_CHART.getUniqueId();
            this.addDualChart(defaultCode, defaultCode, tabId, tabId + 1, null, true);
            break;
        case PORTFOLOIE:
            long id = TabType.PORTFOLOIE.getUniqueId();
            this.addPortfolio(id, null, true);
            break;
        }
    }

    public void removeTab(int tabid, int selectedIndex) {
        IQPanel panel = chartScreen.removeTabInTVBLayer(String.valueOf(tabid), selectedIndex == tabid);
        tabsList.remove(tabid);
        if (panel instanceof TVPortfolioPanel) {
            this.portfolioList.remove(panel);
            ((TVPortfolioPanel) panel).destory();
        } else if (panel instanceof TVSingleChartPanel) {
            ((TVSingleChartPanel) panel).destory();
        } else if (panel instanceof TVDualChartPanel) {
            ((TVDualChartPanel) panel).destory();
        }
        panel = null;
        refreshTabNameAndSaveLocalFile(true);
    }

    public void refreshTabNameAndSaveLocalFile(boolean isReloadTabName) {
        chartScreen.refreshTabName(this.tabsList);
        TVFileUtil.saveObjectToFile(this.tabsList, TVB_SAVE_BASE_PATH + TAB_FILE_NAME, false);
    }

    private TVSingleChartPanel addSingleChart(String defaultCode, long chartId, Map<String, Object> parameteMap,
            boolean isMoreInit) {
        TVSingleChartPanel tab = new TVSingleChartPanel(chartScreen, defaultCode, null, null, chartId);
        
        chartScreen.addTabToTVBLayer(tab);
        parameteMap = configParameterSavaMap(tab, parameteMap, TabType.SINGLE_CHART);
        parameteMap.put(TVSingleChartPanel.defaultCodeKey, defaultCode);
        TabType.SINGLE_CHART.setCurrId(chartId);
        
        if (isMoreInit) {
            tab.setText();
            tab.setFont();
            tab.setColor();
        }
        
        tab.invalidate();
        return tab;
    }

    private void addPortfolio(long portfolioType, Map<String, Object> parameteMap, boolean isMoreInit) {
        TVPortfolioPanel portlolioPanel = new TVPortfolioPanel(chartScreen, portfolioType);
        if (this.frame != null) {// only for add new item, because pinYin search need to use frame
            //portlolioPanel.setFrame(frame);
        }
        this.portfolioList.add(portlolioPanel);
        chartScreen.addTabToTVBLayer(portlolioPanel);
        configParameterSavaMap(portlolioPanel, parameteMap, TabType.PORTFOLOIE);
        TabType.PORTFOLOIE.setCurrId(portfolioType);
        if (isMoreInit) {
            portlolioPanel.setFont();
            portlolioPanel.setText();
            portlolioPanel.setColor();
        }
    }

    private void addDualChart(String leftDefaultCode, String rightDefaultCode, long leftID, long rightID,
            Map<String, Object> parameteMap, boolean isMoreInit) {
        TVDualChartPanel dualChartPanel = new TVDualChartPanel(chartScreen, leftDefaultCode, rightDefaultCode, leftID,
                rightID);
        chartScreen.addTabToTVBLayer(dualChartPanel);
        parameteMap = configParameterSavaMap(dualChartPanel, parameteMap, TabType.DUAL_CHART);
        parameteMap.put(TVDualChartPanel.leftDefaultCodeKey, leftDefaultCode);
        parameteMap.put(TVDualChartPanel.rightDefaultCodeKey, rightDefaultCode);
        TabType.SINGLE_CHART.setCurrId(leftID);
        TabType.SINGLE_CHART.setCurrId(rightID);
        TabType.DUAL_CHART.setCurrId(-1);
        if (isMoreInit) {
            dualChartPanel.setFont();
            dualChartPanel.setText();
            dualChartPanel.setColor();
        }
    }

    private Map<String, Object> configParameterSavaMap(ITVBSave tab, Map<String, Object> parameteMap, TabType tabType) {
        if (parameteMap == null) {
            parameteMap = new HashMap<String, Object>();
            parameteMap.put(tabTypeKey, tabType.name());
        }
        tab.setNeedSaveParameterMap(parameteMap);
        tabsList.add(parameteMap);
        return parameteMap;
    }

    public void saveFixTabNameToSessionMap(int tabid, String tcName, String scName, String enName) throws Exception {
        if (tabid < this.tabsList.size()) {
            Map<String, Object> parameterMap = this.tabsList.get(tabid);
            parameterMap.put("tcName", tcName);
            parameterMap.put("scName", scName);
            parameterMap.put("enName", enName);
        } else {
            throw new Exception(tabid + "not exist!");
        }
    }

    public void addTabName(String tabName) {
        try {
            saveDynamicTabNameToSessionMap(this.tabsList.size() - 1, tabName);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveDynamicTabNameToSessionMap(int tabid, String tabName) throws Exception {// use code as tab name
        saveFixTabNameToSessionMap(tabid, tabName, tabName, tabName);
        if (tabid < this.tabsList.size()) {
            Map<String, Object> parameterMap = this.tabsList.get(tabid);
            parameterMap.put(userCodeAsTabName, true);
        } else {
            throw new Exception(tabid + "not exist!");
        }
    }

    public void addNewCreateTabName(String tcName, String scName, String enName) {
        try {
            saveFixTabNameToSessionMap(this.tabsList.size() - 1, tcName, scName, enName);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveCodeTabNameToSessionMap(int tabid, String defaultCode) throws Exception {// use code as tab name
        String tabName = Util.formatCodeWidthTypePostfix(defaultCode);
        if (tabName == null || tabName.equals("")) {
            return;
        }
        saveDynamicTabNameToSessionMap(tabid, tabName);
    }

    public void setText() {
        this.chartScreen.refreshTabName(tabsList);
    }

    public void setFrame(JFrame frame) {
        this.frame = frame;
        for (int i = 0; i < this.portfolioList.size(); i++) {
            //this.portfolioList.get(i).setFrame(frame);
        }
    }

    public void backupLocalFileIfExist() {
        String tvbLocalFilePath = TVB_SAVE_BASE_PATH.substring(0, TVB_SAVE_BASE_PATH.length() - 1);
        File file = new File(tvbLocalFilePath);
        if (file.exists()) {
            file.renameTo(new File(tvbLocalFilePath + FAIL_DIR_MIDDLE + dateFormat.format(new Date())));
        }
        deleteOutOfDateBackup();
    }

    private void deleteOutOfDateBackup() {
        String path = System.getProperty("user.home") + File.separator + "IQ" + File.separator + "Chart";
        File file = new File(path);
        if (!file.exists()) {
            return;
        }
        File[] fileList = file.listFiles();
        for (int i = 0; i < fileList.length; i++) {
            if (fileList[i].getName().indexOf(FAIL_DIR_MIDDLE) >= 0) {
                long time = fileList[i].lastModified();
                Calendar calendar = Calendar.getInstance();
                // delete the backup file before 5 day
                calendar.add(Calendar.DAY_OF_MONTH, -5);
                if (new Date(time).before(calendar.getTime())) {
                    TVFileUtil.deleteDirectory(fileList[i].getPath());
                }
                continue;
            }
        }
    }

    public List<Map<String, Object>> getTabsList() {
        return tabsList;
    }

}
