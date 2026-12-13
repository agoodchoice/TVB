package com.etnet.commandcontroller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Observable;
import java.util.Observer;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;

import com.etnet.client.Parameters;
import com.etnet.listener.ListenerController;
import com.etnet.network.Sender;
import com.etnet.network.http.HTTPConnectController;
import com.etnet.network.http.HTTPConnectController.ReqTypeOfChart;
import com.etnet.network.tcp.TCPConnectController;
import com.etnet.newsscreen.AlertStruct;
import com.etnet.newsscreen.SearchInfoStruct;
import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.brokermonitorstruct.BrokerInfo;
import com.etnet.storage.struct.fieldstruct.transstruct.TransFilter;
import com.etnet.storage.struct.newsstruct.NewsFilterInfo;
import com.etnet.storage.struct.portfoliostruct.PortStockInfo;
import com.etnet.storage.struct.portfoliostruct.Portfolio;
import com.etnet.storage.struct.sortedstruct.SortCommandInfo;
import com.etnet.storage.struct.sortedstruct.SortOrder;
import com.etnet.storage.structformatter.chartformatter.grouping.GroupingController;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.portfolio.defaultscreen.bean.PortfolioDataAccess;

/**
 * Screens will use it to send commands to HTTP and TCP Servers.
 * 
 * @classname : CommandController.java
 * @author : Chris
 * @version :
 * @date : 2009-11-15 1 Add a map for sending SortingCommand.
 */

public class CommandController {

    /** The map keeps the codes with active fields and screens in the IQClient which will be used in ListenerController */
    Map<String, Map> codeFieldScreenMap = new ConcurrentHashMap();

    /** The map keeps the screens observe the news */
    Map<String, List<Screen>> typeScreenMap = Collections.synchronizedMap(new HashMap<String, List<Screen>>());

    /** The map keep the codes and intervals with the TI */
    /** key: code field TI */
    public static Map<String, Map<String, List<String>>> codeInTIMap = new ConcurrentHashMap<String, Map<String, List<String>>>();

    /** The map keeps the sortingCommands that is active */
    Map<String, SortCommandInfo> sortCommandInfoMap = new HashMap<String, SortCommandInfo>();

    /**
     * The map keeps the info for broker monitor key : brokercode value : brokertype
     */
    Map<String, BrokerInfo> brokerInfoMap = new HashMap<String, BrokerInfo>();

    HTTPConnectController httpConnectController;

    IQStorageController iqStorageController;

    QuoteCommand quoteCommand;
    TransCommand transCommand;
    SortCommand sortCommand;
    BrokerCommand brokerCommand;
    ChartCommand chartCommand;
    HTTPCommand httpCommand;
    PortfolioCommand portfolioCommand;

    NewsCommand newsCommand;
    Map<String, Map<String, List<String>>> curReqCodeSpecialFieldMap = Collections.synchronizedMap(new HashMap());

    Screen newsScreen;

    Observable observablePortfolio;

    private static CommandController commandController;

    public static CommandController getInstance() {
        if (commandController == null) {
            commandController = new CommandController();
        }
        return commandController;
    }

    private CommandController() {
        initCommand();
    }

    /** Set transFilter to transCommand */
    public void filterTrans(TransFilter transFilter, Screen screen) {
        transCommand.setFilter(transFilter, screen);
    }

    public QuoteStruct getStorage(String code) {
        QuoteStruct storage = null;
        storage = iqStorageController.getIQStorage(code);
        return storage;
    }

    /** Do initial works, init commands */
    void initCommand() {
        quoteCommand = new QuoteCommand();
        quoteCommand.setCodeFieldScreenMap(codeFieldScreenMap);
        quoteCommand.setCurReqCodeSpecialFieldMap(curReqCodeSpecialFieldMap);
        transCommand = new TransCommand();
        sortCommand = new SortCommand();
        sortCommand.setSortCommandInfoMap(sortCommandInfoMap);
        brokerCommand = new BrokerCommand();
        brokerCommand.setBrokerInfoMap(brokerInfoMap);
        chartCommand = new ChartCommand();
        httpCommand = new HTTPCommand();
        portfolioCommand = new PortfolioCommand();
        newsCommand = new NewsCommand();
        newsCommand.setTypeScreenMap(typeScreenMap);

    }

    public ChartCommand getChartCommand() {
        return chartCommand;
    }

    public void reSubscribeCode() {
        // iqStorageController.resetMap();
        quoteCommand.reSubscribeCode();
        brokerCommand.reSubscribeCode();
        sortCommand.reSubscribeCode();
        sendNewsTotalBC();
    }

    public void sendNewsTotal() {
        List<String> codes = new ArrayList<String>();
        codes.add("130");
        subscribeNews(codes, this.newsScreen);
    }

    public void sendNewsTotalBC() {
        List<String> codes = new ArrayList<String>();
        codes.add("130");
        subscribeNewsBC(codes, this.newsScreen);
    }

    public void setHTTPConnectController(HTTPConnectController httpcConnectController) {
        httpConnectController = httpcConnectController;
        transCommand.setHTTPConnectController(httpConnectController);
        brokerCommand.setHttpConnectController(httpcConnectController);
        chartCommand.setHTTPConnectController(httpcConnectController);
        httpCommand.setHTTPConnectController(httpcConnectController);
        portfolioCommand.setHTTPConnectController(httpcConnectController);
        newsCommand.setHTTPConnectController(httpcConnectController);
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
        quoteCommand.setIQStorageController(iqStorageController);
        newsCommand.setIQStorageController(iqStorageController);
    }

    public void setListenerController(ListenerController listenerController) {
        listenerController.setCodeFieldScreenMap(codeFieldScreenMap);
        listenerController.setTypeScreenMap(typeScreenMap);
        transCommand.setListenerController(listenerController);
        brokerCommand.setListenerController(listenerController);
        chartCommand.setListenController(listenerController);
    }

    public void setTCPConnectController(TCPConnectController tcpConnectController) {
        quoteCommand.setTCPConnectController(tcpConnectController);
        sortCommand.setTCPConnectController(tcpConnectController);
        brokerCommand.setTCPConnectController(tcpConnectController);
        newsCommand.setTCPConnectController(tcpConnectController);
    }

    public Map<String, Map> getCodeFieldScreenMap() {
        return this.codeFieldScreenMap;
    }

    public Map<String, Map<String, List<String>>> getCurReqCodeSpecialFieldMap() {
        return this.curReqCodeSpecialFieldMap;
    }

    /** Send QuoteCommand */
    public synchronized void subscribeCode(String code, List<String> newFields, Screen screen) {
        chartCommand.setIQStorageController(iqStorageController);
        if (!TCPConnectController.login) {
            return;
        }

        List<String> codes = new Vector<String>();
        codes.add(code);

        if (codes == null || newFields == null || codes.size() == 0 || newFields.size() == 0) {
            return;
        }

        quoteCommand.subscribeCode(codes, newFields, screen, Sender.COMMAND_ADD_BOTH);
    }

    /** Send QuoteCommand */
    public synchronized void subscribeCode(String code, List<String> newFields, Screen screen, String commandtype) {
        chartCommand.setIQStorageController(iqStorageController);
        if (!TCPConnectController.login) {
            return;
        }

        List<String> codes = new Vector<String>();
        codes.add(code);
        if (code == null || newFields == null || codes.size() == 0 || newFields.size() == 0) {
            return;
        }

        quoteCommand.subscribeCode(codes, newFields, screen, commandtype);
    }

    public synchronized void subscribeCode(List<String> codes, List<String> newFields, Screen screen) {
        if (!TCPConnectController.login) {
            return;
        }

        if (codes == null || newFields == null || codes.size() == 0 || newFields.size() == 0) {
            return;
        }

        quoteCommand.subscribeCode(codes, newFields, screen, Sender.COMMAND_ADD_BOTH);
    }

    public synchronized void subscribeCode(String code, String newField, Screen screen, String commandtype) {
        if (!TCPConnectController.login) {
            return;
        }

        List<String> codes = new Vector<String>();
        codes.add(code);
        List<String> newFields = new Vector<String>();
        newFields.add(newField);

        if (codes == null || newFields == null || codes.size() == 0 || newFields.size() == 0) {
            return;
        }

        quoteCommand.subscribeCode(codes, newFields, screen, commandtype);
    }

    public synchronized void subscribeCode(List<String> codes, List<String> newFields, Screen screen, String commandtype) {

        if (codes == null || newFields == null || codes.size() == 0 || newFields.size() == 0) {
            return;
        }

        quoteCommand.subscribeCode(codes, newFields, screen, commandtype);
    }

    public synchronized void subscribeCode(String code, String newField, Screen screen) {

        if (!TCPConnectController.login) {
            return;
        }

        List<String> codes = new Vector<String>();
        codes.add(code);
        List<String> newFields = new Vector<String>();
        newFields.add(newField);

        if (codes == null || newFields == null || codes.size() == 0 || newFields.size() == 0) {
            return;
        }

        quoteCommand.subscribeCode(codes, newFields, screen, Sender.COMMAND_ADD_BOTH);
    }

    public synchronized void unSubscribeCode(List<String> codes, List<String> newFields, Screen screen) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return;
        }

        if (codes == null || newFields == null || codes.size() == 0 || newFields.size() == 0) {
            return;
        }

        quoteCommand.unSubscribeCode(codes, newFields, screen);
    }

    /** Send TransCommand */
    public synchronized void subscribeCodeTrans(String code, List<String> newFields, Screen screen) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return;
        }

        if (code == null || newFields == null || code.length() == 0 || newFields.size() == 0) {
            return;
        }

        transCommand.initTransQueue();
        Vector<String> codes = new Vector<String>();
        codes.addElement(code);
        quoteCommand.subscribeCode(codes, newFields, screen, Sender.COMMAND_ADD_BOTH);
        transCommand.sendGetData(code, screen);
    }

    /** Send TransCommand */
    public synchronized void subscribeQuoteTrans(String code, List<String> newFields, Screen screen) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return;
        }

        if (code == null || newFields == null || code.length() == 0 || newFields.size() == 0) {
            return;
        }

        transCommand.initTransQueue();
        Vector<String> codes = new Vector<String>();
        codes.addElement(code);
        quoteCommand.subscribeCode(codes, newFields, screen, Sender.COMMAND_ADD_BOTH);
    }

    /** Send MemoCommand */
    public synchronized void subscribeMemo(String date, String type, Screen screen) {

        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return;
        }
        Vector<String> codes = new Vector<String>();
        codes.addElement(date);
        Vector<String> fileds = new Vector<String>();
        fileds.addElement(type);
        quoteCommand.subscribeCode(codes, fileds, screen, Sender.COMMAND_ADD_BOTH);
    }

    /** Remove MemoCommand */
    public synchronized void unsubscribeMemo(String date, String type, Screen screen) {

        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return;
        }
        Vector<String> codes = new Vector<String>();
        codes.addElement(date);
        Vector<String> fileds = new Vector<String>();
        fileds.addElement(type);
        quoteCommand.unSubscribeCode(codes, fileds, screen);
    }

    /** Send SortCommand without filters */
    public synchronized int subscribeCodeSorting(String reqID, int seqNo, String code, String sortFieldID,
            String order, int start, int recordNum, Screen screen) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return -1;
        }

        return sortCommand.subscribeCodeSorting(reqID, seqNo, code, sortFieldID, order, start, recordNum, screen);
    }

    /** Send SortCommand with filters */
    public int subscribeCodeSorting(String reqID, int seqNo, String code, SortOrder sortOrder, List<String> filters,
            int start, int recordNum, Screen screen) {

        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return -1;
        }

        return sortCommand.subscribeCodeSorting(reqID, seqNo, code, sortOrder, filters, start, recordNum, screen);
    }

    /** Warrant command need just snapshot */
    /** Send SortCommand without filters */
    public synchronized int subscribeCodeSorting(String reqID, int seqNo, String commandType, String code,
            String sortFieldID, String order, int start, int recordNum, Screen screen) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return -1;
        }

        return sortCommand.subscribeCodeSorting(reqID, seqNo, commandType, code, sortFieldID, order, start, recordNum,
                                                screen);
    }

    /** Send SortCommand with filters */
    public int subscribeCodeSorting(String reqID, int seqNo, String commandType, String code, SortOrder sortOrder,
            List<String> filters, int start, int recordNum, Screen screen) {

        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return -1;
        }

        return sortCommand.subscribeCodeSorting(reqID, seqNo, commandType, code, sortOrder, filters, start, recordNum,
                                                screen);
    }

    /** Send SortCommand */
    public synchronized void unSubscribeCodeSorting(String reqID, int seqNo, String sortFieldIds, Screen screen) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return;
        }

        sortCommand.unSubscribeCodeSorting(reqID, seqNo, sortFieldIds, screen);
    }

    /** Send http command for Broker */
    /** Broker analysis */
    // public void subscribeBroker(String field, Screen screen) {
    // if (!TCPConnectController.isLogin()) {
    // System.err.println("this client is out of service!");
    // return;
    // }
    //
    // brokerCommand.subscribeBroker(field, null, null, screen);
    // }
    /** Other broker commands */
    public void subscribeBroker(String field, String code, String date, Screen screen) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return;
        }

        brokerCommand.subscribeBroker(field, code, date, screen);
    }

    public synchronized void unSubscribeCode(String code, List<String> newFields, Screen screen) {

        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return;
        }

        Vector<String> codes = new Vector<String>();
        codes.addElement(code);
        quoteCommand.unSubscribeCode(codes, newFields, screen);
    }

    public synchronized int subscribeBrokerMonitor(String type, List<String> brokerCodes, String indCode, String total,
            Screen screen) {

        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return -1;
        }

        return brokerCommand.subscribeBrokerMonitor(type, brokerCodes, indCode, total, screen);
    }

    public void unSubscribeBrokerMonitor(int seqNo, String type, List<String> brokerCodes, Screen screen) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return;
        }

        brokerCommand.unsubscribeBrokerMonitor(seqNo, type, brokerCodes, screen);
    }

    /** Send HTTPCommand to get top5 price */
    public void subscribeTop5(String code, String field, Screen screen) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return;
        }

        httpCommand.sendGetData(code, field, screen);
    }

    public void subscribeTop20(String code, String field, Screen screen) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return;
        }

        httpCommand.sendGetTop20Data(code, field, screen);
    }

    public static void main(String argv[]){
    	String code  = "SZSE.399001";
    	
    	int secType = GroupingController.getSecurityType(code);
    	
    	ReqTypeOfChart type =getChartType(code);
    	
    	System.err.println("type=" + type +"\t secType=" + secType);
    	
    	
    }
    
    public static ReqTypeOfChart getChartType(String code) {
        ReqTypeOfChart chartType = ReqTypeOfChart.Stock;
        int secType = GroupingController.getSecurityType(code);

        if (secType == GroupingController.FUTURE) {
            chartType = ReqTypeOfChart.Future;
        } else if (secType == GroupingController.STOCK || secType == GroupingController.STOCK_SH
                || secType == GroupingController.STOCK_SZ) {
            chartType = ReqTypeOfChart.Stock;
        } else if (secType == GroupingController.INDEX) {
            chartType = ReqTypeOfChart.Index;
        } else if (secType == GroupingController.INDEX_SH) {
            chartType = ReqTypeOfChart.Index_SH;
        } else if (secType == GroupingController.INDEX_SZ) {
            chartType = ReqTypeOfChart.Index_SZ;
        } else if (secType == GroupingController.FOREX) {
            chartType = ReqTypeOfChart.Forex;
        }
        
        
        return chartType;

    }

    private static final String[][] STOCK_FIELD = { { "I1", "CI_1_Stk", "CI_1_NonStk" }, // 1 Minuter chart
            { "I5S1", "CI_5_Stk_TO", "CI_5_NonStk_TO" }, // 5 Minuter chart
            { "I5S2", "CI_5_Stk", "CI_5_NonStk" }, // 5 Minuter chart

            { "I15", "CI_15_Stk", "CI_15_NonStk" }, // 15 Minuter chart
            { "I30", "CI_30_Stk", "CI_30_NonStk" },// 30 Minuter chart
            { "I60", "CI_60_Stk", "CI_60_NonStk" },// 60 Minuter chart

            { "I1001", "CI_1001_Future", "CI_1001_Future" },// 5-minuter Future Minuter chart
            { "I100", "CI_100_Daily", "CI_100_Daily" }, // Daily chart
            { "I10030", "CI_100_60D", "CI_100_60D" }, // Daily chart of 60 Days//
            { "CI_100_2D", "CI_100_2D", "CI_100_2D" },
            

            { "I101", "CI_101_Weekly", "CI_101_Weekly" }, // Weekly chart
            { "I102", "CI_102_Monthly", "CI_102_Monthly" },// Monthly chart

            { "I103", "CI_103_Daily_Index", "CI_103_Daily_Index" }, // Daily chart for Index
            { "I104", "CI_104_Weekly_Index", "CI_104_Weekly_Index" }, // Weekly chart for Index
            { "I105", "CI_105_Monthly_Index", "CI_105_Monthly_Index" }, // Monthly chart for Index
            
            { "I1S1", "CI_1_Stk_TO", "CI_1_NonStk_TO" }, // 1 Minuter chart
            { "I15S1", "CI_15_Stk_TO", "CI_15_NonStk_TO" }, // 15 Minuter chart
            { "I30S1", "CI_30_Stk_TO", "CI_30_NonStk_TO" }, // 30 Minuter chart
            { "I60S1", "CI_60_Stk_TO", "CI_60_NonStk_TO" }, // 60 Minuter chart

    };

    public static String convertToNewChartField(String orginalField, ReqTypeOfChart reqTypeOfChart) {
        String ret = orginalField;
        // int codeType = GroupingController.getSecurityType(code);
        for (int i = 0; i < STOCK_FIELD.length; i++) {
            if (STOCK_FIELD[i][0].equalsIgnoreCase(orginalField)) {

                // if(codeType== GroupingController.STOCK || codeType== GroupingController.STOCK_SH){
                // if stk = INDEX_SH, we use STOCK to send request
                if (reqTypeOfChart == ReqTypeOfChart.Stock || reqTypeOfChart == ReqTypeOfChart.Index_SH
                		|| reqTypeOfChart == ReqTypeOfChart.Index_SZ) {
                    ret = STOCK_FIELD[i][1];
                } else {
                    ret = STOCK_FIELD[i][2];
                }
            }
        }

        return ret;
    }

    public static List<String> convertToNewChartField(String orginalField, List<ReqTypeOfChart> reqTypeOfChartList) {
        List<String> newList = new ArrayList<String>();

        for (int i = 0; i < reqTypeOfChartList.size(); i++) {
            String newField = convertToNewChartField(orginalField, reqTypeOfChartList.get(i));
            if (!newList.contains(newField)) {
                newList.add(newField);
            }
        }

        return newList;
    }

    public static String convertToOldChartField(String newField) {
        String ret = newField;

        for (int i = 0; i < STOCK_FIELD.length; i++) {
            if (STOCK_FIELD[i][1].equalsIgnoreCase(newField) || STOCK_FIELD[i][2].equalsIgnoreCase(newField)) {
                ret = STOCK_FIELD[i][0];
            }
        }
        return ret;
    }

    /**
     * Chart Command
     * 
     * @param type
     *            : 1munite, 2m, 5m, 30m, 60m, dayly
     */
    // For Roger's Chart command
    public void subscribeChart(List<String> codes, List<String> fields, Screen screen, ReqTypeOfChart reqTypeOfChart,
            String sendType) {
    	boolean forceSendHttpRequest = false;
    	subscribeChart(codes, fields, screen, reqTypeOfChart, sendType,  forceSendHttpRequest);
    }
    
    public void subscribeChart(List<String> codes, List<String> fields, Screen screen, ReqTypeOfChart reqTypeOfChart,
            String sendType, boolean forceSendHttpRequest) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return;
        }

        if (fields == null || fields.size() <= 0) {
            System.err.println("fields is null!");
            return;
        }

        // Thread t = new Thread(new Runnable() {
        // public void run() {
        // quoteCommand.subscribeCode(codes, fields, screen, Sender.COMMAND_ADD_BOTH);
        // }
        // });
        // t.start();
        codes = convertToNewCodes(codes);

        fields = convertToNewFields(codes, fields);

        String chartField = null;
        for (int j = 0; j < codes.size(); j++) {

            for (int i = 0; i < fields.size(); i++) {
                if (fields.get(i).indexOf("I") != -1 || fields.get(i).indexOf("CI_") != -1) {
                    chartField = fields.get(i);
                    chartField = convertToNewChartField(chartField, reqTypeOfChart);
                    // fields.remove(i);
                    // fields.add(chartField);
                    fields.set(i, chartField);
                    break;
                }
            }
        }
        /**
         * the codes which should send httpcommand else, it should
         */

        List<String> codeList = new ArrayList<String>();
        Iterator<String> iterator1 = codeFieldScreenMap.keySet().iterator();
        for (int i = 0; i < codes.size(); i++) {
            String code = codes.get(i);
            Map<String, List<Screen>> screenMap = codeFieldScreenMap.get(code);

            boolean isDataAlreadyInStorage = false;

            if (screenMap != null && screenMap.get(chartField) != null && screenMap.get(chartField).size() != 0) {
                if (QuoteCommand.isDataInCache(code, chartField)) {
                    isDataAlreadyInStorage = true;
                }
            }
            
            if (!isDataAlreadyInStorage || forceSendHttpRequest) {
                codeList.add(code);
            }
        }

        // Do not subsribe quote request for Forex type.
        if(reqTypeOfChart !=  ReqTypeOfChart.Forex) {
        	// System.err.println("Pt1..Not.Forex. quoteCommand is send...., codes=" + codes);
        	quoteCommand.subscribeCode(codes, fields, screen, sendType);
        }

        if (chartField != null) {
            for (int j = 0; j < codeList.size(); j++) {
                chartCommand.sendGetData(codeList.get(j), chartField, screen, reqTypeOfChart);
            }
        }

    }

    public synchronized void unsubscribeChart(List<String> codes, List<String> fields, Screen screen) {

        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return;
        }

        codes = convertToNewCodes(codes);
        fields = convertToNewFields(codes, fields);

        quoteCommand.unSubscribeCode(codes, fields, screen);
    }

    private static List<String> convertToNewFields(String code, List<String> fields) {
        List<String> codes = new ArrayList<String>();

        codes.add(code);
        return convertToNewFields(codes, fields);
    }

    private static String convertToNewField(String code, String field) {
        ReqTypeOfChart chartType = getChartType(code);
        String newField = convertToNewChartField(field, chartType);
        return newField;
    }

    private static List<String> convertToNewFields(List<String> codes, List<String> fields) {
        List<String> newList = new ArrayList<String>();
        List<ReqTypeOfChart> chartTypeList = new ArrayList<ReqTypeOfChart>();

        for (int j = 0; j < codes.size(); j++) {
            ReqTypeOfChart chartType = getChartType(codes.get(j));
            if (!chartTypeList.contains(chartType)) {
                chartTypeList.add(chartType);
            }
        }

        for (int i = 0; i < fields.size(); i++) {
            if (fields.get(i).indexOf("I") == 0) {
                String chartField = fields.get(i);

                List<String> tempNewList = convertToNewChartField(chartField, chartTypeList);
                for (int k = 0; k < tempNewList.size(); k++) {
                    if (!newList.contains(tempNewList.get(k))) {
                        newList.add(tempNewList.get(k));
                    }
                }
            } else {
                newList.add(fields.get(i));
            }
        }

        return newList;
    }

    public static List<String> convertToNewCodes(List<String> codes) {
        List<String> newList = new ArrayList<String>();

        for (int i = 0; i < codes.size(); i++) {
            String stockCode = codes.get(i);
            newList.add(convertToNewCode(stockCode));
        }

        return newList;
    }

    public static String convertToNewCode(String stockCode) {
        String retCode = stockCode;

        if (StaticDataController.isSHShareCode(stockCode)) {
            if (!stockCode.startsWith(GroupingController.STOCK_SH_FLAG)) {
                retCode = GroupingController.STOCK_SH_FLAG + stockCode;
            }
        } else if (StaticDataController.isSZShareCode(stockCode)) {
            if (!stockCode.startsWith(GroupingController.STOCK_SZ_FLAG)) {
                retCode = GroupingController.STOCK_SZ_FLAG + stockCode;
            }
        }

        return retCode;
    }

    // Added by Rocky
    public void getWarrantata4Chart(String hCode, Screen screen) {

        chartCommand.getWarrantata4Chart(hCode, screen);
    }

    public void getPremiumData4Chart(String hCode, Screen screen) {

        chartCommand.getPremiumData4Chart(hCode, screen);
    }

    public void getDTDCData4Chart(String mainCode, String dtdcCode, String dtdcCurrency, Screen screen) {
        chartCommand.getDTDCData4Chart(mainCode, dtdcCode, dtdcCurrency, screen);
    }

    // public double getLastRMBRate() {
    // return chartCommand.getLastRMBRate();
    // }

    public synchronized void subscribeTI(String code, String field, List<String> tiNames, Screen screen) {

        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return;
        }


        ReqTypeOfChart chartType = this.getChartType(code);
        code = convertToNewCode(code);
        field = convertToNewField(code, field);


        chartCommand.subscribeTi(code, field, tiNames, screen, chartType);
    }

    public synchronized void unsubscribeTI(String code, String field, List<String> tiNames, Screen screen) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return;
        }


        code = convertToNewCode(code);
        field = convertToNewField(code, field);


        chartCommand.unsubscribeTi(code, field, tiNames, screen);
    }

    /** Porfolio command */
    public boolean changePortName(int portCode, String name) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return false;
        }
        return portfolioCommand.changePortName(portCode, name, false);
    }

    public boolean changePortNameBOC(int portCode, String name) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return false;
        }
        return portfolioCommand.changePortName(portCode, name, true);
    }

    public boolean changeFields(int portCode, List<String> fieldIDs) {

        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return false;
        }
        List<String> tempList = new ArrayList<String>();
        if (!fieldIDs.contains("24")) {
            tempList.add("24a");
        }
        tempList.addAll(fieldIDs);

        return portfolioCommand.changeFields(portCode, tempList, false);
    }

    public boolean changeFieldsBOC(int portCode, List<String> fieldIDs) {

        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return false;
        }
        List<String> tempList = new ArrayList<String>();
        if (!fieldIDs.contains("24")) {
            tempList.add("24a");
        }
        tempList.addAll(fieldIDs);

        return portfolioCommand.changeFields(portCode, tempList, true);
    }

    private Map<Integer, Portfolio> getPortForlios(int portCode, boolean isBOC) {
        Map<Integer, Portfolio> tempMap = portfolioCommand.getPortForlios(portCode, isBOC);
        Portfolio tempPortfolio = tempMap.get(portCode);
        if (tempPortfolio != null) {
            List<String> tempList = tempPortfolio.getPortFields();
            List<String> tempList2 = new ArrayList<String>();
            tempList2.clear();
            boolean hadRecord = false;
            for (int i = 0; i < tempList.size(); i++) {
                String columnField = tempList.get(i);
                if (columnField != null && !columnField.trim().equals("")) {
                    hadRecord = true;
                    break;
                }
            }
            if ((hadRecord) && (!((tempList.contains("24") || tempList.contains("24a"))))) {
                tempList2.add("24");
            }
            tempList2.addAll(tempList);
            if (tempList2.contains("24a")) {
                tempList2.remove("24a");
            }
            tempPortfolio.setPortFields(tempList2);
        }
        return tempMap;
    }

    public Map<Integer, Portfolio> getPortForlios(int portCode) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return null;
        }
        return getPortForlios(portCode, false);
    }

    public Map<Integer, Portfolio> getPortForliosBOC(int portCode) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return null;
        }
        return getPortForlios(portCode, true);
    }

    public boolean addStocks(PortStockInfo info) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return false;
        }

        return portfolioCommand.addStocks(info, false);
    }

    public boolean addStocksBOC(PortStockInfo info) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return false;
        }

        return portfolioCommand.addStocks(info, true);
    }

    public boolean addStocks(List<PortStockInfo> infolist) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return false;
        }

        return portfolioCommand.addStocks(infolist, false);
    }

    public boolean addStocksBOC(List<PortStockInfo> infolist) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return false;
        }

        return portfolioCommand.addStocks(infolist, true);
    }

    // public boolean changeStocks(PortStockInfo info) {
    // if (!TCPConnectController.isLogin()) {
    // System.err.println("this client is out of service!");
    // return false;
    // }
    //
    // return portfolioCommand.changeStocks(info);
    // }

    public boolean changeStocks(List<PortStockInfo> infolist) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return false;
        }

        return portfolioCommand.changeStocks(infolist);
    }

    // public Boolean deleteStocks(int portCode, String stocksStr) {
    // if (!TCPConnectController.isLogin()) {
    // System.err.println("this client is out of service!");
    // return false;
    // }
    //
    // return portfolioCommand.deleteStocks(portCode, stocksStr);
    // }

    public Boolean deleteStocks(int portCode, List<String> stocks) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return false;
        }

        return portfolioCommand.deleteStocks(portCode, stocks, false);
    }

    public Boolean deleteStocksBOC(int portCode, List<String> orders) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return false;
        }

        return portfolioCommand.deleteStocks(portCode, orders, true);
    }

    public List<PortStockInfo> getAllStocks(int portCode) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return null;
        }
        return portfolioCommand.getAllStocks(portCode, false);
    }
    
    public String getAllStocks4CG() {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return null;
        }
        return portfolioCommand.getAllStocks4CG();
    }

    public List<PortStockInfo> getAllStocksBOC(int portCode) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return null;
        }
        return portfolioCommand.getAllStocks(portCode, true);
    }

    public boolean changePortCode(int portCode, int newPortCode, String stocks) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return false;
        }
        return portfolioCommand.changePortCode(portCode, newPortCode, stocks, false);
    }

    public boolean changePortCodeBOC(int portCode, int newPortCode, String stocks) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return false;
        }
        return portfolioCommand.changePortCode(portCode, newPortCode, stocks, true);
    }

    public boolean changePortCode(int portCode, int newPortCode, List<String> stocks) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return false;
        }
        return portfolioCommand.changePortCode(portCode, newPortCode, stocks, false);
    }

    public boolean changePortCodeBOC(int portCode, int newPortCode, List<String> stocks) {
        if (!TCPConnectController.isLogin()) {
            System.err.println("this client is out of service!");
            return false;
        }
        return portfolioCommand.changePortCode(portCode, newPortCode, stocks, true);
    }

    /** News Command */
    // public void subscribeNews(List<String> codes, Screen screen) {
    // newsCommand.subscribeNews(codes, screen);
    /** News Command */
    /** Send command to SS to get news */
    public void subscribeNews(List<String> codes, Screen screen) {
        this.newsScreen = screen;
        newsCommand.subscribeNews(codes, screen);
    }

    public void subscribeNewsBC(List<String> codes, Screen screen) {
        this.newsScreen = screen;
        newsCommand.subscribeNewsBC(codes, screen);
    }

    /** Get the news from storage and receive bc */
    public void addNewsData(NewsFilterInfo info, Screen screen) {
        newsCommand.addNewsData(info, screen);
    }

    /** News Commentary */
    public void addCommData(NewsFilterInfo info, Screen screen) {
        newsCommand.addCommData(info, screen);
    }

    /** News Related code */
    public void addRelatedCode(NewsFilterInfo info, String lang, Screen screen) {
        newsCommand.addRelCodeData(info, lang, screen);
    }

    /** Send HTTPCommand to get the news search */
    public int getSearchNews(SearchInfoStruct infoStruct, boolean isChi, Boolean needToSend, Screen screen) {
        return newsCommand.getSearchNews(infoStruct, isChi, needToSend, screen);
    }

    public void removeNewsData(NewsFilterInfo info, Screen screen) {
        newsCommand.removeNewsData(info, screen);
    }

    /** Get the keyword search from storage */
    public void filterNewsStorage(NewsFilterInfo info, Screen screen) {
        newsCommand.filterNewsStorage(info, screen);
    }

    /** Send HTTPCommand to get NewsContent */
    public String sendGetNewsContent(String newsID, Screen screen) {
        return newsCommand.sendGetNewsContent(newsID, screen);
    }

    /** Send HTTPCommand to add the newsID to myNewsList */
    public boolean addMyNews(String newsID) {
        return newsCommand.addMyNews(newsID);
    }

    public boolean removeMyNews(String newsID) {
        return newsCommand.removeMyNews(newsID);
    }

    public List<String> getMyNewsList() {
        return newsCommand.getMyNewsList();
    }

    /** Send HTTPCommand to get editor choice */
    public void sendGetEditorChoice(Screen screen) {
        newsCommand.sendGetEditorChoice(screen);
    }

    /** Save alertSetup */
    public boolean changeNewsAlert(List<AlertStruct> list) {
        return newsCommand.changeNewsAlert(list);
    }

    public List<AlertStruct> queryNewsAlert() {
        return newsCommand.queryNewsAlert();
    }

    public QuoteCommand getQuoteCommand() {
        return this.quoteCommand;
    }

    public void setObservablePortfolio(PortfolioDataAccess observablePortfolio) {
        this.observablePortfolio = observablePortfolio;
    }

    public void addObserver(Observer observer) {
        if (portfolioCommand != null)
            portfolioCommand.addObserver(observer);
    }

    public void deleteObserver(Observer observer) {
        if (portfolioCommand != null)
            portfolioCommand.deleteObserver(observer);
    }

    public String getSortCommandString() {
        return this.sortCommandInfoMap.toString();
    }
    

    public  String[] getDisclaimers(String url) {
    	return this.httpConnectController.getDisclaimers(url);
    }
    
    public void initLocation() {
    	String countryId = this.httpConnectController.getClientLocation();
    	if(countryId !=null && countryId.length() > 0 ) {
    		Parameters.isCN = Parameters.LOCATION_ID_CN.equalsIgnoreCase(countryId);
    		Parameters.isInitLocationDone = true;
    	}
    }
}