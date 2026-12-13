package com.etnet.ui.portfolio.defaultscreen.bean;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Observable;
import java.util.Set;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.portfoliostruct.PortStockInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.miq.medportfolio.defaultscreen.MedPortfolioPanel;
import com.etnet.ui.miq.medportfolio.defaultscreen.MedPortfolioTablePanel;
import com.etnet.ui.miq.medportfolio.dualquote.MiqPortfolioPanel4DQ;
import com.etnet.ui.portfolio.CurrencyExchange;
import com.etnet.ui.portfolio.defaultscreen.PortfolioPanel;
import com.etnet.ui.portfolio.defaultscreen.test.TestStruct;
import com.etnet.ui.portfolio.multiQuotePortfolio.MultiPortfolioPanel;
import com.etnet.ui.portfolio.summary.bean.PortfolioInfo;
import com.etnet.ui.portfolio.summary.bean.SummaryStockInfo;
import com.etnet.ui.translog.Util;

public class PortfolioDataAccess extends Observable {
    private int portfolioCode;
    boolean dataRequested = false;
    private MedPortfolioTablePanel medPortfolioTablePanel;

    private static List<Integer> defaultColumnList;
    private static List<Integer> tempColumnList;
    private static List<Integer> otherColumnList;
    static {
        defaultColumnList = Arrays.asList(new Integer[] { 2, 4, 6, 7, 8, 14, 24, 19, 20, 22, 18, 17 });
        tempColumnList = Arrays.asList(new Integer[] { 0, 1, 2, 4, 6, 7, 8, 14, 24, 19, 20, 22, 18, 17 });
        otherColumnList = Arrays.asList(new Integer[] { 3, 5, 9, 10, 11, 12, 13, 15, 16, 21 });
    }

    public PortfolioDataAccess() {
        CommandController commandController = CommandController.getInstance();
        commandController.setObservablePortfolio(this);
    }

    public PortfolioDataAccess(MedPortfolioTablePanel medPortfolioTablePanel) {
        this();
        this.medPortfolioTablePanel = medPortfolioTablePanel;
    }

    public void setText() {
        ColumnInfo info;
        info = columnMap.get(0);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.Confirm"));
        info = columnMap.get(1);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.Code"));
        info = columnMap.get(2);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.ChiName"));
        info = columnMap.get(3);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.EngName"));
        info = columnMap.get(4);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.Nominal"));
        info = columnMap.get(5);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.Change"));
        info = columnMap.get(6);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.perChange"));
        info = columnMap.get(7);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.Bid"));
        info = columnMap.get(8);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.Ask"));
        info = columnMap.get(9);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.High"));
        info = columnMap.get(10);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.Low"));
        info = columnMap.get(11);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.PreClose"));
        info = columnMap.get(12);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.BidVolume"));
        info = columnMap.get(13);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.AskVolume"));
        info = columnMap.get(14);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.Turnover"));
        info = columnMap.get(15);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.Volume"));
        info = columnMap.get(16);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.NoofTransaction"));
        info = columnMap.get(17);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.AveragePrice"));
        info = columnMap.get(18);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.HoldingShares"));
        info = columnMap.get(19);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.Cost"));
        info = columnMap.get(20);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.MarketValue"));
        info = columnMap.get(21);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.ProfitLoss"));
        info = columnMap.get(22);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.PerProfitLoss"));
        // add by jason
        info = columnMap.get(23);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.Open"));
        info = columnMap.get(24);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.EventReminder"));
        // add by Kiki
        info = columnMap.get(25);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.upLimit"));
        info = columnMap.get(26);
        info.setName(ResManager.getText("PortfolioScreen.tableTitle.downLimit"));
    }

    List<Integer> columnList = tempColumnList;
    static Map<Integer, ColumnInfo> columnMap = new HashMap<Integer, ColumnInfo>();
    static Map<String, ColumnInfo> fieldToColumnMap = new HashMap<String, ColumnInfo>();

    static {
        ColumnInfo info = new ColumnInfo();
        info.setCode(0);
        info.setWidth(26);
        info.setMedWidth(26);
        info.setRealName("checkbox");
        columnMap.put(0, info);

        info = new ColumnInfo();
        info.setCode(1);
        info.setWidth(68);
        info.setMedWidth(49);
        info.setFieldId(StaticConst.FIELDID_CODE);
        info.setShowFieldId(StaticConst.FIELDID_CODE);
        info.setRealName("code");
        columnMap.put(1, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(2);
        info.setWidth(124);
        info.setMedWidth(124);
        // info.setFieldId(StaticConst.FIELDID_NAMETCHI);
        info.setShowFieldId(StaticConst.FIELDID_NAMETCHI);
        info.setRealName("cname");
        columnMap.put(2, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(3);
        info.setWidth(127);
        info.setMedWidth(127);
        info.setFieldId(StaticConst.FIELDID_NAMEENG);
        info.setShowFieldId(StaticConst.FIELDID_NAMEENG);
        info.setRealName("ename");
        columnMap.put(3, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(4);
        info.setWidth(75);
        info.setMedWidth(70);
        info.setFieldId(StaticConst.FIELDID_NOMINAL);
        info.setShowFieldId(StaticConst.FIELDID_NOMINAL);
        info.setRelatedFieldId(StaticConst.FIELDID_CHANGE);
        info.setRealName("nominal");
        columnMap.put(4, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(5);
        info.setWidth(62);
        info.setMedWidth(62);
        info.setFieldId(StaticConst.FIELDID_CHANGE);
        info.setShowFieldId(StaticConst.FIELDID_CHANGE);
        info.setRealName("change");
        columnMap.put(5, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(6);
        info.setWidth(70);
        info.setMedWidth(62);
        info.setFieldId(StaticConst.FIELDID_PERCHANGE);
        info.setShowFieldId(StaticConst.FIELDID_PERCHANGE);
        info.setRealName("perchange");
        columnMap.put(6, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(7);
        info.setWidth(70);
        info.setMedWidth(60);
        info.setFieldId(StaticConst.FIELDID_BID);
        info.setShowFieldId(StaticConst.FIELDID_BID);
        info.setRealName("bid");
        columnMap.put(7, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(8);
        info.setWidth(70);
        info.setMedWidth(60);
        info.setFieldId(StaticConst.FIELDID_ASK);
        info.setShowFieldId(StaticConst.FIELDID_ASK);
        info.setRealName("ask");
        columnMap.put(8, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(9);
        info.setWidth(61);
        info.setMedWidth(61);
        info.setFieldId(StaticConst.FIELDID_HIGH);
        info.setRelatedFieldId(StaticConst.FIELDID_52WKHIGH);
        info.setShowFieldId(StaticConst.FIELDID_HIGH);
        info.setRealName("high");
        columnMap.put(9, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(10);
        info.setWidth(61);
        info.setMedWidth(61);
        info.setFieldId(StaticConst.FIELDID_LOW);
        info.setRelatedFieldId(StaticConst.FIELDID_52WKLOW);
        info.setShowFieldId(StaticConst.FIELDID_LOW);
        info.setRealName("low");
        columnMap.put(10, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(11);
        info.setWidth(72);
        info.setMedWidth(61);
        info.setFieldId(StaticConst.FIELDID_CLOSE);
        info.setShowFieldId(StaticConst.FIELDID_CLOSE);
        info.setRealName("close");
        columnMap.put(11, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(12);
        info.setWidth(80);
        info.setMedWidth(80);
        // TODO
        info.setRelatedFieldId(StaticConst.FIELDID_SUMMARYQUEUE);
        info.setRealName("bidvolume");
        info.setShowFieldId(StockInfo.BIDVOLUME);
        columnMap.put(12, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(13);
        info.setWidth(80);
        info.setMedWidth(80);
        // TODO
        info.setRelatedFieldId(StaticConst.FIELDID_SUMMARYQUEUE);
        info.setShowFieldId(StockInfo.ASKVOLUME);
        info.setRealName("askvolume");
        columnMap.put(13, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(14);
        info.setWidth(71);
        info.setMedWidth(71);
        info.setFieldId(StaticConst.FIELDID_TURNOVER);
        info.setShowFieldId(StaticConst.FIELDID_TURNOVER);
        info.setRealName("turnover");
        columnMap.put(14, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(15);
        info.setWidth(71);
        info.setMedWidth(71);
        info.setFieldId(StaticConst.FIELDID_VOLUME);
        info.setShowFieldId(StaticConst.FIELDID_VOLUME);
        info.setRealName("volume");
        columnMap.put(15, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(16);
        info.setWidth(71);
        info.setMedWidth(71);
        info.setFieldId(StaticConst.FIELDID_NOOFTRANSACTION);
        info.setShowFieldId(StaticConst.FIELDID_NOOFTRANSACTION);
        info.setRealName("nooftransaction");
        columnMap.put(16, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(17);
        info.setWidth(85);
        info.setMedWidth(76);
        info.setShowFieldId("U_AveragePrice");
        info.setRealName("averageprice");
        columnMap.put(17, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(18);
        info.setWidth(79);
        info.setMedWidth(79);
        info.setShowFieldId("U_HoldingShares");
        info.setRealName("holdingshares");
        columnMap.put(18, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(19);
        info.setWidth(59);
        info.setMedWidth(59);
        info.setShowFieldId("U_Cost");
        info.setRealName("cost");
        columnMap.put(19, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(20);
        info.setWidth(87);
        info.setMedWidth(87);
        info.setRelatedFieldId(StaticConst.FIELDID_NOMINAL);
        info.setShowFieldId("U_MarketValue");
        info.setRealName("marketvalue");
        columnMap.put(20, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(21);
        info.setWidth(80);
        info.setMedWidth(80);
        info.setRelatedFieldId(StaticConst.FIELDID_NOMINAL);
        info.setShowFieldId("U_ProfitLoss");
        info.setRealName("profitloss");
        columnMap.put(21, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(22);
        info.setWidth(90);
        info.setMedWidth(90);
        info.setRelatedFieldId(StaticConst.FIELDID_NOMINAL);
        info.setShowFieldId(SummaryStockInfo.PROFITLOSSPER);
        info.setRealName("profitlossper");
        columnMap.put(22, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        // add by jason
        info = new ColumnInfo();
        info.setCode(23);
        info.setWidth(80);
        info.setMedWidth(80);
        info.setRelatedFieldId(StaticConst.FIELDID_OPEN);
        info.setShowFieldId(StaticConst.FIELDID_OPEN);
        info.setRealName("open");
        columnMap.put(23, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(24);
        info.setWidth(92);
        info.setMedWidth(80);
        info.setRelatedFieldId(StaticConst.FIELDID_EVENTREMINDER);
        info.setShowFieldId(StaticConst.FIELDID_EVENTREMINDER);
        info.setRealName("eventReminder");
        columnMap.put(24, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        // add by Kiki
        info = new ColumnInfo();
        info.setCode(25);
        info.setWidth(80);
        info.setMedWidth(80);
        info.setRelatedFieldId(StaticConst.FIELDID_ASHARE_UPLIMIT);
        info.setShowFieldId(StaticConst.FIELDID_ASHARE_UPLIMIT);
        info.setRealName("upLimit");
        columnMap.put(25, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

        info = new ColumnInfo();
        info.setCode(26);
        info.setWidth(92);
        info.setMedWidth(80);
        info.setRelatedFieldId(StaticConst.FIELDID_ASHARE_DOWNLIMIT);
        info.setShowFieldId(StaticConst.FIELDID_ASHARE_DOWNLIMIT);
        info.setRealName("downLimit");
        columnMap.put(26, info);
        fieldToColumnMap.put(info.getShowFieldId(), info);

    }

    public synchronized int getColumnCount() {
        return columnList.size();
    }

    private String[] columnsName;

    public String[] getColumnsName() {
        if (columnsName == null) {
            columnsName = new String[columnList.size()];
            for (int i = 0; i < columnList.size(); i++) {
                Integer tempInt = columnList.get(i);
                ColumnInfo info = columnMap.get(tempInt);
                if (info != null) {
                    columnsName[i] = info.getName();
                }
            }
        }
        return columnsName;
    }

    public String getColumnsCode(int columnIndex) {
        Integer tempInt = columnList.get(columnIndex);
        ColumnInfo info = columnMap.get(tempInt);
        return info.getCode().toString();
    }

    private int[] columnsWidth;
    private int[] medColumnsWidth;

    public int[] getColumnsWidth() {
        if (columnsWidth == null) {
            columnsWidth = new int[columnList.size()];
            for (int i = 0; i < columnList.size(); i++) {
                Integer tempInt = columnList.get(i);
                ColumnInfo info = columnMap.get(tempInt);
                if (info != null) {
                    columnsWidth[i] = info.getWidth();
                }
            }
        }
        if (dataMode == NEW_ORDER_MODE) {
            columnsWidth[0] = 50;
            
//        	if(autoResizeRatio==1){
//        		columnsWidth[0] = 50;        		
//        	}
//        	else{
////        	    columnsWidth[0] = 25;
//        		columnsWidth[0] = (int)(25 * IQController.embedIQRatio);
//        	}
        } else {
            Integer tempInt = columnList.get(0);
            ColumnInfo info = columnMap.get(tempInt);
            if (info != null) {
                columnsWidth[0] = info.getWidth();
            } else
                columnsWidth[0] = 26;
//            	if (autoResizeRatio==1){
//            		columnsWidth[0] = 26;            		
//            	}else{
//            		//columnsWidth[0]=18;
//            	    columnsWidth[0] = (int)(18 * IQController.embedIQRatio);
//            	}
        }
        return columnsWidth;
    }

    public int[] getMedColumnsWidth() {
        if (medColumnsWidth == null) {
            initMedColumnWidth();
        }
        if (dataMode == NEW_ORDER_MODE)
//        	if(autoResizeRatio==1){
//        		medColumnsWidth[0] = 50;        		
//        	}else{
////        		medColumnsWidth[0] = 25;
//        	    medColumnsWidth[0] = (int)(25 * IQController.embedIQRatio);
//        	}
            medColumnsWidth[0] = 50;
        else {
            Integer tempInt = columnList.get(0);
            ColumnInfo info = columnMap.get(tempInt);
            if (info != null) {
                medColumnsWidth[0] = info.getMedWidth();
            } else
//            	if (autoResizeRatio==1){
//            		medColumnsWidth[0] = 26;            		
//            	}else{
////            		medColumnsWidth[0]=18;
//            	    medColumnsWidth[0] = (int)(18 * IQController.embedIQRatio);
//            	}
                medColumnsWidth[0] = 26;
        }
        return medColumnsWidth;
    }

    private void initMedColumnWidth() {
        medColumnsWidth = new int[columnList.size()];
        for (int i = 0; i < columnList.size(); i++) {
            Integer tempInt = columnList.get(i);
            ColumnInfo info = columnMap.get(tempInt);
            if (info != null) {
                medColumnsWidth[i] = info.getMedWidth();
            }
        }
        if (medPortfolioTablePanel != null) {
            medPortfolioTablePanel.setTableColumnWidth();
        }
    }

    private String[] columnsKey;
    private String[] columnsKey_Ex;

    public String[] getShowFieldIds() {
        String[] retArray = new String[columnList.size()];
        for (int i = 0; i < columnList.size(); i++) {
            Integer tempInt = columnList.get(i);
            ColumnInfo info = columnMap.get(tempInt);
            if (info != null) {
                String key = info.getShowFieldId();
                if (key != null && !key.equals(""))
                    retArray[i] = "show_" + key;
            }
        }
        return retArray;
    }

    private int getColumnUseField(String field) {
        for (int i = 0; i < columnList.size(); i++) {
            Integer tempInt = columnList.get(i);
            ColumnInfo info = columnMap.get(tempInt);
            if (info != null) {
                String key = info.getShowFieldId();
                if (key != null && key.equals(field)) {
                    return i;
                }
            }
        }
        return -1;
    }

    public String[] getShowFieldIds_Ex() {
        String[] retArray = new String[columnList.size()];
        for (int i = 0; i < columnList.size(); i++) {
            Integer tempInt = columnList.get(i);
            ColumnInfo info = columnMap.get(tempInt);
            if (info != null) {
                String key = info.getShowFieldId();
                if (key != null && !key.equals(""))
                    retArray[i] = key;
            }
        }
        return retArray;
    }

    public String getShowFieldId_Ex(int column) {
        if (columnsKey_Ex == null)
            columnsKey_Ex = getShowFieldIds_Ex();
        if (column < columnList.size()) {
            return columnsKey_Ex[column];
        }
        return null;
    }

    public String getShowFieldId(int column) {
        if (columnsKey == null)
            columnsKey = getShowFieldIds();
        if (column < columnList.size()) {
            return columnsKey[column];
        }
        return null;
    }

    int orderColumn = -1;

    String[] columnRealName;

    public String getColumnRealName(int column) {
        if (columnRealName == null) {
            columnRealName = new String[columnList.size()];
            for (int i = 0; i < columnList.size(); i++) {
                Integer tempInt = columnList.get(i);
                ColumnInfo info = columnMap.get(tempInt);
                if (info != null) {
                    String realName = info.getRealName();
                    columnRealName[i] = realName;
                }
            }
        }
        if (column < columnRealName.length)
            return columnRealName[column];
        else
            return null;
    }

    List<String> columnsFieldIds;

    private Set<String> getField(boolean isRealField) {
        Set<String> set = new HashSet<String>();
        for (int i = 0; i < columnList.size(); i++) {
            Integer tempInt = columnList.get(i);
            ColumnInfo info = columnMap.get(tempInt);
            if (info != null) {
                if (isRealField) {
                    String fieldid = info.getFieldId();
                    if (fieldid != null) {
                        set.add(fieldid);
                    }
                    fieldid = info.getRelatedFieldId();
                    if (fieldid != null) {
                        set.add(fieldid);
                    }
                } else {
                    String fieldid = info.getShowFieldId();
                    if (fieldid != null) {
                        set.add(fieldid);
                    }
                }
            }
        }
        return set;
    }

    public List<String> getColumnsFieldIds() {
        if (columnsFieldIds == null) {
            // columnsFieldIds = new ArrayList<String>();
            Set<String> set = getField(true);
            if (set.contains(StaticConst.FIELDID_EVENTREMINDER)) {
                set.add(StaticConst.FIELDID_AVAILABLETRADINGDAY);
                set.add(StaticConst.FIELDID_LASTTRADINGDATE);
                set.add(StaticConst.FIELDID_SUSPENDREMINDER);
                set.add(StaticConst.FIELDID_PREFIXGBNAME);
                set.add(StaticConst.FIELDID_VCM_TRIGGER);
            }
            /** Add currency for the culculation */
            set.add(StaticConst.FIELDID_CURRENCY);

            columnsFieldIds = new ArrayList(set);
        }
        return columnsFieldIds;
    }

    List<StockInfo> dataList = new ArrayList<StockInfo>();
    Map<String, StockInfo> dataMap = new HashMap<String, StockInfo>();
    Map<String, List<StockInfo>> codeToInfoList = new HashMap<String, List<StockInfo>>();

    List<StockInfo> originalInfoList = new ArrayList<StockInfo>();
    List<StockInfo> orderOperateList = new ArrayList<StockInfo>();

    int dataMode = DB_ORDER_MODE;
    public static final int DB_ORDER_MODE = 0; // the order is accordant with data order in Mysql
    public static final int NEW_ORDER_MODE = 1; // the user is adjusting the order, in order to store it in mysql, after
    // confirm button is clicked.
    public static final int SHOW_ORDER_MODE = 2;// the user has clicked the sort order in Table , but this sort order

    // will not store in mysql.

    public int getRowCount() {
        return dataList.size();
    }

    public StockInfo getData(int row) {
        if (dataList != null && row < dataList.size()) {

            if (dataMode == DB_ORDER_MODE) {
                // System.err.println("dataMode == UN_ORDER_MODE");
                if (row < originalInfoList.size()) {
                    StockInfo codeInfo = originalInfoList.get(row);
                    return dataMap.get(constructMapKey(codeInfo.getCode(), codeInfo.getOrderNo()));
                }
            } else if (dataMode == NEW_ORDER_MODE) {
                // System.err.println("dataMode == NEW_ORDER_MODE");
                if (row < orderOperateList.size()) {
                    StockInfo codeInfo = orderOperateList.get(row);
                    return dataMap.get(constructMapKey(codeInfo.getCode(), codeInfo.getOrderNo()));
                }
            } else if (dataMode == SHOW_ORDER_MODE) {
                // System.err.println("dataMode == ORDER_MODE");
                if (row < dataList.size()) {
                    return dataList.get(row);
                }
            }
        }
        return null;
    }

    public Object getData(int row, int column) {
        StockInfo info = getData(row);
        if (info != null) {
            if (column < this.getColumnCount()) {
                if (("show_" + StaticConst.FIELDID_ASHARE_UPLIMIT).equals(this.getShowFieldId(column))
                        || ("show_" + StaticConst.FIELDID_ASHARE_DOWNLIMIT).equals(this.getShowFieldId(column))) {
                    DecimalFormat df = new DecimalFormat("#0.00");

                    Object returnValuse = info.getValue(this.getShowFieldId(column));
                    if (returnValuse != null) {
                        returnValuse = df.format(returnValuse);
                    }
                    return returnValuse;
                }
                return info.getValue(this.getShowFieldId(column));
            }
        }
        return null;
    }

    public void clearData() {
        dataList.clear();
        isActiveFirst = true;
        dataMap.clear();
        codeToInfoList.clear();
        this.setAllSelected(false);
        this.setSelectedRow(-1);
        currencyExchange.inactive();
        comparator.clearData();
    }

    StockInfoComparator comparator = new StockInfoComparator();

    public String getOrder() {
        return comparator.getOrder();
    }

    String orderRelatedField;
    private boolean isActiveFirst;

    public String getOrderRelatedField() {
        return orderRelatedField;
    }

    public void setOrder(String order) {
        comparator.setOrder(order);
        ColumnInfo info = fieldToColumnMap.get(order);
        if (info != null) {
            orderRelatedField = info.getRelatedFieldId();
        }
    }

    public boolean isAsc() {
        return comparator.isAsc();
    }

    public void setAsc(boolean isAsc) {
        comparator.setAsc(isAsc);
    }

    public void reOrder() {
        renewComputeSortColumn();
        Collections.sort(dataList, comparator);
    }

    public void renewComputeSortColumn() {
        String order = comparator.getOrder();
        if (order != null) {
            this.setOrderColumn(getColumnUseField(order));
        }
    }

    public void updateData(QuoteQueue queue) {
        int count = 0;
        for (int i = 0; i < queue.size(); i++) {
            QuoteStruct struct = queue.getStruct(i);
            count += updateData(struct);
        }

        if (dataMode == SHOW_ORDER_MODE && count > 0 || isActiveFirst) {
            reOrder();
            isActiveFirst = false;
        }
        caculate();
    }

    PortfolioInfo portfolioInfo = new PortfolioInfo();

    CurrencyExchange currencyExchange = CurrencyExchange.getInstance();
    private int maxOrderNum = 0;

    public void caculate() {
        portfolioInfo.clear();
        for (int i = 0; i < dataList.size(); i++) {
            StockInfo info = dataList.get(i);
            if (info != null) {
                if (portfolioInfo != null) {
                    Double marketValue = (Double) info.getValue("U_MarketValue");
                    Double cost = (Double) info.getValue("U_Cost");
                    Double handFee = (Double) info.getValue("U_HandingFee");
                    String currency = (String) info.getValue(StaticConst.FIELDID_CURRENCY);
                    if (portfolioCode != Util.getPortfolioAShareCode()) {
                        if (currency != null) {

                            currency = currency.substring(0, 3);

                            if (!currency.equals(CurrencyExchange.HKD)) {
                                marketValue = currencyExchange.exchange(currency, marketValue, false);
                                cost = currencyExchange.exchange(currency, cost, false);
                                handFee = currencyExchange.exchange(currency, handFee, false);
                            }
                        }
                    }
                    if (marketValue != null && cost != null) {
                        portfolioInfo.setTotalCost(portfolioInfo.getTotalCost() + cost);
                        portfolioInfo.setTotalMarketValue(portfolioInfo.getTotalMarketValue() + marketValue);
                    }
                    if (handFee != null) {
                        portfolioInfo.setTotalHandFee(portfolioInfo.getTotalHandFee() + handFee);
                    }
                }
            }
        }
        portfolioInfo.setProfitLoss(portfolioInfo.getTotalMarketValue() - portfolioInfo.getTotalCost()
                - portfolioInfo.getTotalHandFee());
        if (portfolioInfo.getTotalCost() != 0) {
            portfolioInfo.setPerProfitLoss(portfolioInfo.getProfitLoss() / portfolioInfo.getTotalCost());
        }
    }

    public int updateData(QuoteStruct struct) {
        int count = 0;
        String code = struct.getCode();
        List<StockInfo> infoList = this.codeToInfoList.get(code);
        if (infoList != null) {
            for (int i = 0; i < infoList.size(); i++) {
                StockInfo info = infoList.get(i);
                Map<String, Object> map = struct.getFieldValueMap();
                Set<Map.Entry<String, Object>> set = map.entrySet();
                Iterator<Map.Entry<String, Object>> it = set.iterator();
                while (it.hasNext()) {
                    Map.Entry<String, Object> entry = it.next();
                    String fieldID = entry.getKey();
                    Object value = entry.getValue();
                    if (value != null) {
                        info.setValue(fieldID, value);
                        if (dataMode == SHOW_ORDER_MODE
                                && (fieldID.equals(this.getOrder()) || fieldID.equals(this.getOrderRelatedField()))) {
                            count++;
                        }
                    }
                }
            }
        }
        return count;
    }

    private List<String> getCodeList(List<StockInfo> stockInfoList) {
        List<String> codeList = new ArrayList<String>();
        if (stockInfoList != null) {
            for (int i = 0; i < stockInfoList.size(); i++) {
                codeList.add(stockInfoList.get(i).getCode());
            }
        }
        return codeList;
    }

    public void closeDataRequest(InnerPanel outterPanel) {
        List<String> codeList = getCodeList(this.originalInfoList);
        if (dataRequested && codeList != null && codeList.size() > 0) {
            outterPanel.getCommandController().unSubscribeCode(codeList, getColumnsFieldIds(), outterPanel.getScreen());
            // System.out.println("unsubscribe");
            // System.out.println("codeList:" + codeList);
            // System.out.println("getColumnList():" + getColumnList());
        }
        dataRequested = false;
    }

    public void requestData(InnerPanel outterPanel) {
        List<String> codeList = getCodeList(this.originalInfoList);
        if (!dataRequested && codeList != null && codeList.size() > 0) {
            List<String> requestList = new ArrayList<String>();
            requestList.clear();
            for (int i = 0; i < codeList.size(); i++) {
                if (Util.checkCodeIfHaveRightToRequest(codeList.get(i))) {
                    requestList.add(codeList.get(i));
                }
            }
            outterPanel.getCommandController()
                    .subscribeCode(requestList, getColumnsFieldIds(), outterPanel.getScreen());
            dataRequested = true;
        }
    }

    public void setCodeList(List<String> codeList) {
        clearData();
        for (int i = 0; i < codeList.size(); i++) {
            String code = codeList.get(i);
            StockInfo info = new StockInfo();
            info.setCode(code);
            dataList.add(info);
            dataMap.put(code, info);
            addCodeToInfoListMap(code, info);
            this.originalInfoList.add(info);
        }
    }

    private void addCodeToInfoListMap(String code, StockInfo info) {
        List<StockInfo> stockInfoList = codeToInfoList.get(code);
        if (stockInfoList == null) {
            stockInfoList = new ArrayList<StockInfo>();
            codeToInfoList.put(code, stockInfoList);
        }
        stockInfoList.add(info);
    }

    private void removeCodeToInfoListMap(String code, StockInfo info) {
        List<StockInfo> stockInfoList = codeToInfoList.get(code);
        if (stockInfoList != null) {
            stockInfoList.remove(info);
            if (stockInfoList.size() == 0) {
                codeToInfoList.remove(code);
            }
        }
    }

    private boolean isAhareCode(String code) {
        if (code.startsWith("6") && code.length() == 6 || code.startsWith("SH")) {
            return true;
        }
        return false;
    }

    public static String constructMapKey(String code, int orderNum) {
        if (isDuplicateCodeAndDynamicGroup()) {
            return code + "_" + orderNum;
        }
        return code;
    }

    public void setStockList(List<PortStockInfo> stockList) {
        if (stockList != null) {
            clearData();

            this.originalInfoList = new ArrayList<StockInfo>();
            maxOrderNum = 0;
            for (int i = 0; i < stockList.size(); i++) {
                PortStockInfo portStockInfo = stockList.get(i);
                StockInfo stockInfo = new StockInfo();
                String stockCode = portStockInfo.getStock().toString();
                stockInfo.setCode(stockCode);
                stockInfo.setValue(StaticConst.FIELDID_NAMETCHI, Util.getSecChiName(stockCode));
                dataList.add(stockInfo);
                dataMap.put(constructMapKey(stockCode, Integer
                        .parseInt(portStockInfo.getOrderno() != null ? portStockInfo.getOrderno() : "-1")), stockInfo);
                addCodeToInfoListMap(stockCode, stockInfo);
                String avgPriceStr = portStockInfo.getAvgPrice();
                if (!Util.checkCodeIfHaveRightToRequest(stockCode)) {
                    avgPriceStr = null;
                }
                Double avgPrice = null;
                if (avgPriceStr != null && !avgPriceStr.equals("")) {
                    try {
                        avgPrice = Double.parseDouble(avgPriceStr);
                        stockInfo.setValue("U_AveragePrice", avgPrice);
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }
                }
                String handingFeeStr = portStockInfo.getHandingFee();
                if (!Util.checkCodeIfHaveRightToRequest(stockCode)) {
                    handingFeeStr = null;
                }
                Double handingFee = null;
                if (handingFeeStr != null && !handingFeeStr.equals("")) {
                    try {
                        handingFee = Double.parseDouble(handingFeeStr);
                        stockInfo.setValue("U_HandingFee", handingFee);
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }
                }
                String volumeSTR = portStockInfo.getVolume();
                if (!Util.checkCodeIfHaveRightToRequest(stockCode)) {
                    volumeSTR = null;
                }
                Long volume = null;
                if (volumeSTR != null && !volumeSTR.equals("")) {
                    try {
                        volume = Long.parseLong(volumeSTR);
                        stockInfo.setValue("U_HoldingShares", volume);
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }
                }

                String orderNoStr = portStockInfo.getOrderno();
                int orderNo = 100;
                if (orderNoStr != null && !orderNoStr.equals("")) {
                    orderNo = Integer.parseInt(orderNoStr);
                }
                if (orderNo > maxOrderNum) {
                    maxOrderNum = orderNo;
                }
                stockInfo.setOrderNo(orderNo);

                originalInfoList.add(stockInfo);
            }

            orderOperateList = new ArrayList<StockInfo>(originalInfoList);
        }
    }

    private boolean allSelected = false;

    public void setAllSelected(boolean allSelected) {
        this.allSelected = allSelected;
    }

    public List<Integer> getColumnList() {
        return columnList;
    }

    public synchronized void setColumnList(List<Integer> columnList) {
        this.columnList = new ArrayList<Integer>();
        this.columnList.add(0);
        this.columnList.add(1);
        if (columnList != null && columnList.size() != 0) {
            this.columnList.addAll(columnList);
        } else {
            this.columnList.addAll(defaultColumnList);
        }
        // System.out.println("columnList.size():" + this.columnList.size());
        columnsKey = null;
        columnsKey = getShowFieldIds();// show fieldid
        columnsWidth = null;
        columnsWidth = getColumnsWidth();
        medColumnsWidth = null;
        initMedColumnWidth();
        columnsName = null;
        columnsName = getColumnsName();
        columnsFieldIds = null;
        columnsFieldIds = getColumnsFieldIds();
        columnRealName = null;
        getColumnRealName(0);
        columnsKey_Ex = null;
        this.comparator.setExistColumnField(this.getField(false));
    }

    // for multiscreen portfolio
    public void setColumnListMulti(List<Integer> columnList) {
        this.columnList = new ArrayList<Integer>();
        // this.columnList.add(0);
        this.columnList.add(1);
        ColumnInfo info = columnMap.get(1);
        info.setWidth(26 + 49);
        if (columnList != null && columnList.size() != 0) {
            this.columnList.addAll(columnList);
        } else {
            this.columnList.addAll(defaultColumnList);
        }
        // System.out.println("columnList.size():" + this.columnList.size());
        columnsKey = null;
        columnsKey = getShowFieldIds();// show fieldid
        columnsWidth = null;
        columnsWidth = getColumnsWidth();
        medColumnsWidth = null;
        initMedColumnWidth();
        columnsName = null;
        columnsName = getColumnsName();
        columnsFieldIds = null;
        columnsFieldIds = getColumnsFieldIds();
        columnRealName = null;
        getColumnRealName(0);
        columnsKey_Ex = null;
        this.comparator.setExistColumnField(this.getField(false));
    }

    private static boolean isDuplicateCodeAndDynamicGroup() {
        if (Parameters.isBOC && IQController.getInstance().getIQMode() == IQClient.FIQ_MODE) {
            return true;
        }
        return false;
    }

    public int getDataMode() {
        return dataMode;
    }

    public void setDataMode(int dataMode) {
        this.dataMode = dataMode;
        if (dataMode == NEW_ORDER_MODE) {
            orderOperateList = new ArrayList(originalInfoList);
        }
    }

    public void requestPortfolio(final int portfolioCode, final PortfolioPanel outterPanel) {
        this.portfolioCode = portfolioCode;
        Thread t = new Thread(new Runnable() {
            public void run() {
                List<PortStockInfo> list;
                if (isDuplicateCodeAndDynamicGroup()) {
                    list = outterPanel.getCommandController().getAllStocksBOC(portfolioCode);
                } else {
                    list = outterPanel.getCommandController().getAllStocks(portfolioCode);
                }
                if (list != null) {
                    outterPanel.getTablePanel().update(list);
                }
            }
        });
        t.start();
        // if this profile not have stock code, so the way of update not be call, need we call reorder fire table header
        // order
        // arrow repaint right
        this.reOrder();
    }

    public void requestPortfolio(final int portfolioCode, final MultiPortfolioPanel outterPanel) {
        this.portfolioCode = portfolioCode;
        Thread t = new Thread(new Runnable() {
            public void run() {
                List<PortStockInfo> list;
                if (isDuplicateCodeAndDynamicGroup()) {
                    list = outterPanel.getCommandController().getAllStocksBOC(portfolioCode);
                } else {
                    list = outterPanel.getCommandController().getAllStocks(portfolioCode);
                }
                if (list != null) {
                    outterPanel.getTablePanel().update(list);
                }
            }
        });
        t.start();
        // if this profile not have stock code, so the way of update not be call, need we call reorder fire table header
        // order
        // arrow repaint right
        this.reOrder();
    }

    public void requestPortfolio(final int portfolioCode, final MedPortfolioPanel outterPanel) {
        this.portfolioCode = portfolioCode;
        if (Util.DEBUGMODE) {
            List<String> codeList = new ArrayList<String>();
            if (portfolioCode == 1) {
                codeList.add("1398");
                codeList.add("2628");
                codeList.add("5");
                codeList.add("939");
                codeList.add("941");
            } else if (portfolioCode == 2) {
                codeList.add("2823");
                codeList.add("3988");
                codeList.add("930");
                codeList.add("1088");
                codeList.add("2318");
            }
            TestStruct struct = new TestStruct();
            struct.setCodeList(codeList);
            outterPanel.update(struct);
        } else {
            Thread t = new Thread(new Runnable() {
                public void run() {
                    List<PortStockInfo> list;
                    if (isDuplicateCodeAndDynamicGroup()) {
                        list = outterPanel.getCommandController().getAllStocksBOC(portfolioCode);
                    } else {
                        list = outterPanel.getCommandController().getAllStocks(portfolioCode);
                    }
                    if (list != null) {
                        outterPanel.getTablePanel().update(list);
                    }
                }
            });
            t.start();
        }
        // if this profile not have stock code, so the way of update not be call, need we call reorder fire table header
        // order
        // arrow repaint right
        this.reOrder();
    }

    public void requestPortfolio(final int portfolioCode, final MiqPortfolioPanel4DQ outterPanel) {
        this.portfolioCode = portfolioCode;
        if (Util.DEBUGMODE) {
            List<String> codeList = new ArrayList<String>();
            if (portfolioCode == 1) {
                codeList.add("1398");
                codeList.add("2628");
                codeList.add("5");
                codeList.add("939");
                codeList.add("941");
            } else if (portfolioCode == 2) {
                codeList.add("2823");
                codeList.add("3988");
                codeList.add("930");
                codeList.add("1088");
                codeList.add("2318");
            }
            TestStruct struct = new TestStruct();
            struct.setCodeList(codeList);
            outterPanel.update(struct);
        } else {
            Thread t = new Thread(new Runnable() {
                public void run() {
                    List<PortStockInfo> list;
                    if (isDuplicateCodeAndDynamicGroup()) {
                        list = outterPanel.getCommandController().getAllStocksBOC(portfolioCode);
                    } else {
                        list = outterPanel.getCommandController().getAllStocks(portfolioCode);
                    }
                    if (list != null) {
                        outterPanel.getTablePanel().update(list);
                    }
                }
            });
            t.start();
        }
        // if this profile not have stock code, so the way of update not be call, need we call reorder fire table header
        // order
        // arrow repaint right
        this.reOrder();
    }

    public void addStock(PortStockInfo info, InnerPanel outterPanel) {
        StockInfo stockInfo = new StockInfo();
        String stockCode = info.getStock();
        stockInfo.setCode(stockCode);
        if (this.maxOrderNum == 0 && originalInfoList.size() == 0) {
            stockInfo.setOrderNo(0);
        } else {
            stockInfo.setOrderNo(++this.maxOrderNum);
        }
        stockInfo.setValue(StaticConst.FIELDID_NAMETCHI, Util.getSecChiName(stockCode));
        originalInfoList.add(stockInfo);
        dataList.add(stockInfo);
        dataMap.put(constructMapKey(stockCode, stockInfo.getOrderNo()), stockInfo);
        addCodeToInfoListMap(stockCode, stockInfo);
        if (Util.checkCodeIfHaveRightToRequest(stockCode)) {
            outterPanel.getCommandController().subscribeCode(stockCode, getColumnsFieldIds(), outterPanel.getScreen());
        }
    }

    public void swapStock(int first, int next) {
        if (first >= 0 && first < orderOperateList.size() && next >= 0 && next < orderOperateList.size()) {
            StockInfo firstCode = orderOperateList.get(first);
            StockInfo nextCode = orderOperateList.get(next);
            orderOperateList.set(first, nextCode);
            orderOperateList.set(next, firstCode);
        }
    }

    public boolean isAllSelected() {
        return allSelected;
    }

    public List<String> getCodeList() {
        return this.getCodeList(this.originalInfoList);
    }

    int selectedRow = -1;

    public int setSelectedRow(int row) {
        int oldRow = selectedRow;
        this.selectedRow = row;
        return oldRow;
    }

    public int getSelectedRow() {
        return selectedRow;
    }

    public boolean changeStockOrder(InnerPanel outterPanel, int portfolioCode) {
        List<PortStockInfo> list = new ArrayList<PortStockInfo>();
        for (int i = 0; i < orderOperateList.size(); i++) {
            StockInfo oldCodeInfo = originalInfoList.get(i);
            StockInfo codeInfo = orderOperateList.get(i);
            StockInfo stockInfo = dataMap.get(this.constructMapKey(codeInfo.getCode(), codeInfo.getOrderNo()));
            if (!oldCodeInfo.getCode().equals(stockInfo.getCode())
                    || (stockInfo != null && stockInfo.getOrderNo() != i)) {
                PortStockInfo info = new PortStockInfo();
                info.setStock(codeInfo.getCode());
                info.setPost(portfolioCode);
                info.setOldOrderNo(String.valueOf(codeInfo.getOrderNo()));

                info.setOrderno(Integer.toString(i));

                // *******************************************************************
                // 17/2/2015 Stephen fix after change order, do remove stock function will delete another stock bug:
                // Step 1: remove old stockInfo from storage
                dataMap.remove(stockInfo);
                // dataList.remove(stockInfo); //cannot do here, it will make order wrong in datalist
                removeCodeToInfoListMap(stockInfo.getCode(), stockInfo);

                // Step 2: update change stock order 's OrderNo
                stockInfo.setOrderNo(i);
                // codeInfo.setOrderNo(i); //no need set orderOperateList codeInfo's orderNo,
                // as swapStock(first, next) has done

                // Step 3: add the update stockInfo to storage
                dataMap.put(this.constructMapKey(codeInfo.getCode(), i), stockInfo);
                // dataList.add(stockInfo); //cannot do here, it will make order wrong in datalist
                addCodeToInfoListMap(stockInfo.getCode(), stockInfo);
                // ************* End of fix *************

                list.add(info);
                if (isDuplicateCodeAndDynamicGroup()) {
                    info.setAvgPrice(String.valueOf(stockInfo.getValue(StockInfo.AVERAGEPRICE)));
                    info.setHandingFee(String.valueOf(stockInfo.getValue(StockInfo.HANDINGFEE)));
                    info.setRemarks(String.valueOf(stockInfo.getValue(StockInfo.REMARKS)));
                    info.setTransDate(String.valueOf(stockInfo.getValue(StockInfo.TRANSDATE)));
                    info.setVolume(String.valueOf(stockInfo.getValue(StockInfo.HOLDINGSHARES)));
                }
            }
        }
        boolean actionSuccessed = outterPanel.getCommandController().changeStocks(list);
        if (actionSuccessed) {
            originalInfoList = new ArrayList(orderOperateList);

            // 17/2/2015 Stephen add system refresh latest dataList
            dataList = new ArrayList(orderOperateList);

            this.maxOrderNum = originalInfoList.size() - 1;

            // ****************************************
            // debug message, when release, need hide
            // *****************************************

        }
        return actionSuccessed;
    }

    public boolean removeStock(int portfolioCode, InnerPanel outterPanel) {
        List<StockInfo> listInfo = new ArrayList<StockInfo>();
        List<String> orderList = new ArrayList<String>();
        int tempExistMaxNum = 0;
        for (int i = 0; i < originalInfoList.size(); i++) {
            StockInfo codeInfo = originalInfoList.get(i);

            StockInfo stockInfo = dataMap.get(this.constructMapKey(codeInfo.getCode(), codeInfo.getOrderNo()));
            if (stockInfo.isSelected()) {
                if (isDuplicateCodeAndDynamicGroup()) {
                    orderList.add(String.valueOf(codeInfo.getOrderNo()));
                }
                listInfo.add(codeInfo);
            } else if (stockInfo.getOrderNo() > tempExistMaxNum) {
                tempExistMaxNum = stockInfo.getOrderNo();
            }
        }
        boolean actionSuccessed = false;
        List<String> codeList = this.getCodeList(listInfo);
        if (isDuplicateCodeAndDynamicGroup()) {
            actionSuccessed = outterPanel.getCommandController().deleteStocksBOC(portfolioCode, orderList);
        } else {
            actionSuccessed = outterPanel.getCommandController().deleteStocks(portfolioCode, codeList);
        }
        if (isDuplicateCodeAndDynamicGroup()) {
            codeList.clear();
        }
        if (actionSuccessed) {
            this.maxOrderNum = tempExistMaxNum;
            for (int i = 0; i < listInfo.size(); i++) {
                StockInfo info = listInfo.get(i);
                dataList.remove(dataMap.get(this.constructMapKey(info.getCode(), info.getOrderNo())));
                originalInfoList.remove(info);
                dataMap.remove(this.constructMapKey(info.getCode(), info.getOrderNo()));
                removeCodeToInfoListMap(info.getCode(), info);
                if (isDuplicateCodeAndDynamicGroup()) {
                    if (this.codeToInfoList.get(listInfo.get(i).getCode()) == null) {
                        codeList.add(listInfo.get(i).getCode());
                    }
                }
            }
            outterPanel.getCommandController().unSubscribeCode(codeList, getColumnsFieldIds(), outterPanel.getScreen());
        }
        return actionSuccessed;
    }

    public int removeStockCheck(int portfolioCode, InnerPanel outterPanel) {
        int count = 0;
        for (int i = 0; i < originalInfoList.size(); i++) {
            StockInfo codeInfo = originalInfoList.get(i);
            StockInfo stockInfo = dataMap.get(this.constructMapKey(codeInfo.getCode(), codeInfo.getOrderNo()));
            if (stockInfo.isSelected()) {
                count++;
            }
        }
        if (count == 0)
            return 1;
        else
            return 0;
    }

    public boolean moveStocks(int portfolioCode, int newPortfolioCode, InnerPanel outterPanel) {
        List<StockInfo> listInfo = new ArrayList<StockInfo>();
        List<String> orderList = new ArrayList<String>();
        for (int i = 0; i < originalInfoList.size(); i++) {
            StockInfo codeInfo = originalInfoList.get(i);
            StockInfo stockInfo = dataMap.get(constructMapKey(codeInfo.getCode(), codeInfo.getOrderNo()));
            if (stockInfo.isSelected()) {
                if (isDuplicateCodeAndDynamicGroup()) {
                    orderList.add(String.valueOf(codeInfo.getOrderNo()));
                }
                listInfo.add(codeInfo);
            }
        }
        List<String> codeList = this.getCodeList(listInfo);

        boolean actionSuccessed = false;
        if (isDuplicateCodeAndDynamicGroup()) {
            actionSuccessed = outterPanel.getCommandController().changePortCodeBOC(portfolioCode, newPortfolioCode,
                                                                                   orderList);
        } else {
            actionSuccessed = outterPanel.getCommandController().changePortCode(portfolioCode, newPortfolioCode,
                                                                                codeList);
        }
        List<String> removeCode = new ArrayList<String>();
        if (actionSuccessed) {
            for (int i = 0; i < listInfo.size(); i++) {
                StockInfo info = listInfo.get(i);
                dataList.remove(dataMap.get(this.constructMapKey(info.getCode(), info.getOrderNo())));
                originalInfoList.remove(info);
                dataMap.remove(this.constructMapKey(info.getCode(), info.getOrderNo()));
                removeCodeToInfoListMap(info.getCode(), info);
                if (isDuplicateCodeAndDynamicGroup()) {
                    if (this.codeToInfoList.get(listInfo.get(i).getCode()) == null) {
                        removeCode.add(listInfo.get(i).getCode());
                    }
                } else {
                    removeCode.add(listInfo.get(i).getCode());
                }
            }
            if (removeCode.size() > 0) {
                outterPanel.getCommandController().unSubscribeCode(removeCode, getColumnsFieldIds(),
                                                                   outterPanel.getScreen());
            }
        }
        return actionSuccessed;
    }

    public final int MAXNUM = 50;

    public int moveStocksCheck(int portfolioCode, int newPortfolioCode, InnerPanel outterPanel) {
        List<PortStockInfo> portStockList;
        if (isDuplicateCodeAndDynamicGroup()) {
            portStockList = outterPanel.getCommandController().getAllStocksBOC(newPortfolioCode);
        } else {
            portStockList = outterPanel.getCommandController().getAllStocks(newPortfolioCode);
        }
        Set<String> set = new HashSet<String>();
        for (int i = 0; i < portStockList.size(); i++) {
            PortStockInfo info = portStockList.get(i);
            set.add(info.getStock());
        }
        int count = 0;
        int existCount = 0;
        for (int i = 0; i < originalInfoList.size(); i++) {
            StockInfo codeInfo = originalInfoList.get(i);
            StockInfo info = dataMap.get(this.constructMapKey(codeInfo.getCode(), codeInfo.getOrderNo()));
            if (info.isSelected()) {
                if (set.contains(codeInfo.getCode())) {
                    existCount++;
                }
                count++;
            }
        }
        int size = portStockList.size();
        if (count == 0) {
            return 2;
        }
        if ((size + count - existCount) > MAXNUM) {
            return 3;
        }
        if (existCount > 0 && !isDuplicateCodeAndDynamicGroup()) {
            return 1;
        }
        return 0;
    }

    public int getOrderColumn() {
        return orderColumn;
    }

    public void setOrderColumn(int orderColumn) {
        this.orderColumn = orderColumn;
    }

    public static List<Integer> getDefaultColumnList() {
        return defaultColumnList;
    }

    public static Map<Integer, ColumnInfo> getColumnMap() {
        return columnMap;
    }

    public static List<Integer> getOtherColumnList() {
        return otherColumnList;
    }

    public PortfolioInfo getPortfolioInfo() {
        return portfolioInfo;
    }

    public void setPortfolioInfo(PortfolioInfo portfolioInfo) {
        this.portfolioInfo = portfolioInfo;
    }
}
