package com.etnet.ui.mainwindowbar.newsbar.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etnet.client.AccessRightController;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.SortStruct;
import com.etnet.storage.struct.portfoliostruct.PortStockInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.translog.Util;

public class PriceTickerDataAccess {

    Map<String, StockInfo> dataMap = new HashMap<String, StockInfo>();

    List<String> dataList = new ArrayList<String>();
    static List<String> fieldids = new ArrayList<String>();

    static {
        fieldids.add(StaticConst.FIELDID_NOMINAL);
        fieldids.add(StaticConst.FIELDID_CHANGE);
        fieldids.add(StaticConst.FIELDID_PERCHANGE);
    }

    public PriceTickerDataAccess() {

    }

    public static void setLanguage() {
        // if (fieldids.size() == 4) {
        // fieldids.remove(3);
        // }
        // if (ResManager.getLanguage() == ResManager.TC) {
        // fieldids.add(StaticConst.FIELDID_NAMETCHI);
        // } else if (ResManager.getLanguage() == ResManager.SC) {
        // fieldids.add(StaticConst.FIELDID_NAMESCHI);
        // } else if (ResManager.getLanguage() == ResManager.ENG) {
        // fieldids.add(StaticConst.FIELDID_NAMEENG);
        // }
    }

    public StockInfo getData(int index) {
        if (dataList != null && index < dataList.size()) {
            String code = dataList.get(index);
            if (code != null)
                return dataMap.get(code);
        }
        return null;
    }

    public int getDataLength() {
        return dataList.size();
    }

    private boolean requestDataDone = false;

    Screen screen;

    public void closeConnection() {
        unRequestCode();
        if (requestDataDone) {
            if (dataList.size() > 0) {
                // if (DEBUGMODE)
                // System.out.println("unsub code:" + dataList);
                screen.getCommandController().unSubscribeCode(new ArrayList(dataList), new ArrayList(fieldids), screen);
            }
            requestDataDone = false;
        }
        dataMap.clear();
        dataList.clear();
    }

    public static final String TOP10GAINERS_STOCK = "TOP10GAINERS_STOCK";
    public static final String TOP10LOSERS_STOCK = "TOP10LOSERS_STOCK";
    public static final String TOP10TURNOVER_STOCK = "TOP10TURNOVER_STOCK";

    public static final String TOP10GAINERS_WAR = "TOP10GAINERS_WAR";
    public static final String TOP10LOSERS_WAR = "TOP10LOSERS_WAR";
    public static final String TOP10TURNOVER_WAR = "TOP10TURNOVER_WAR";

    public static final String TOP10GAINERS_CBBC = "TOP10GAINERS_CBBC";
    public static final String TOP10LOSERS_CBBC = "TOP10LOSERS_CBBC";
    public static final String TOP10TURNOVER_CBBC = "TOP10TURNOVER_CBBC";

    public static final String PORTFOLIO = "PORTFOLIO";

    static Map<String, String> showStrMap = new HashMap<String, String>();
    static Map<String, String> topFieldidMap = new HashMap<String, String>();
    static Map<String, String> topAscMap = new HashMap<String, String>();
    static Map<String, String> stockTypeMap = new HashMap<String, String>();

    static final String reqID = "6";
    static final String requestStock = "1";// index or industry
    static final String requestWarrent = "3";
    static final String requestCbbc = "2";
    static {
        topFieldidMap.put(TOP10GAINERS_STOCK, StaticConst.FIELDID_PERCHANGE);
        topFieldidMap.put(TOP10LOSERS_STOCK, StaticConst.FIELDID_PERCHANGE);
        topFieldidMap.put(TOP10TURNOVER_STOCK, StaticConst.FIELDID_TURNOVER);
        topFieldidMap.put(TOP10GAINERS_WAR, StaticConst.FIELDID_PERCHANGE);
        topFieldidMap.put(TOP10LOSERS_WAR, StaticConst.FIELDID_PERCHANGE);
        topFieldidMap.put(TOP10TURNOVER_WAR, StaticConst.FIELDID_TURNOVER);
        topFieldidMap.put(TOP10GAINERS_CBBC, StaticConst.FIELDID_PERCHANGE);
        topFieldidMap.put(TOP10LOSERS_CBBC, StaticConst.FIELDID_PERCHANGE);
        topFieldidMap.put(TOP10TURNOVER_CBBC, StaticConst.FIELDID_TURNOVER);

        topAscMap.put(TOP10GAINERS_STOCK, "D");
        topAscMap.put(TOP10LOSERS_STOCK, "A");
        topAscMap.put(TOP10TURNOVER_STOCK, "D");
        topAscMap.put(TOP10GAINERS_WAR, "D");
        topAscMap.put(TOP10LOSERS_WAR, "A");
        topAscMap.put(TOP10TURNOVER_WAR, "D");
        topAscMap.put(TOP10GAINERS_CBBC, "D");
        topAscMap.put(TOP10LOSERS_CBBC, "A");
        topAscMap.put(TOP10TURNOVER_CBBC, "D");

        stockTypeMap.put(TOP10GAINERS_STOCK, requestStock);
        stockTypeMap.put(TOP10LOSERS_STOCK, requestStock);
        stockTypeMap.put(TOP10TURNOVER_STOCK, requestStock);
        stockTypeMap.put(TOP10GAINERS_WAR, requestWarrent);
        stockTypeMap.put(TOP10LOSERS_WAR, requestWarrent);
        stockTypeMap.put(TOP10TURNOVER_WAR, requestWarrent);
        stockTypeMap.put(TOP10GAINERS_CBBC, requestCbbc);
        stockTypeMap.put(TOP10LOSERS_CBBC, requestCbbc);
        stockTypeMap.put(TOP10TURNOVER_CBBC, requestCbbc);

        textInit();
    }

    public static void textInit() {
        showStrMap.put(TOP10GAINERS_STOCK, ResManager.getText("NewsBarScreen.TOP10GAINERS_STOCK"));
        showStrMap.put(TOP10LOSERS_STOCK, ResManager.getText("NewsBarScreen.TOP10LOSERS_STOCK"));
        showStrMap.put(TOP10TURNOVER_STOCK, ResManager.getText("NewsBarScreen.TOP10TURNOVER_STOCK"));
        showStrMap.put(TOP10GAINERS_WAR, ResManager.getText("NewsBarScreen.TOP10GAINERS_WAR"));
        showStrMap.put(TOP10LOSERS_WAR, ResManager.getText("NewsBarScreen.TOP10LOSERS_WAR"));
        showStrMap.put(TOP10TURNOVER_WAR, ResManager.getText("NewsBarScreen.TOP10TURNOVER_WAR"));
        showStrMap.put(TOP10GAINERS_CBBC, ResManager.getText("NewsBarScreen.TOP10GAINERS_CBBC"));
        showStrMap.put(TOP10LOSERS_CBBC, ResManager.getText("NewsBarScreen.TOP10LOSERS_CBBC"));
        showStrMap.put(TOP10TURNOVER_CBBC, ResManager.getText("NewsBarScreen.TOP10TURNOVER_CBBC"));
        portfolioStr = ResManager.getText("NewsBarScreen.PORTFOLIO");
    }

    // List<String> requestTypeList = new ArrayList<String>();

    // {
    // requestTypeList.add(TOP10GAINERS_STOCK);
    // requestTypeList.add(TOP10LOSERS_STOCK);
    // requestTypeList.add(TOP10TURNOVER_STOCK);
    // requestTypeList.add(TOP10VOLUME_STOCK);
    // requestTypeList.add(TOP10NOOFTRANS_STOCK);
    // }

    // Map<String, Integer> typeToSeqNoMap = new HashMap<String, Integer>();
    // Map<Integer, String> seqNoToTypeMap = new HashMap<Integer, String>();

    int seqNo;
    String type;

    boolean requestCodeDone = false;
    int portCode;
    Thread oldThread;
    Thread newTread;

    public void requestCode() {
        if (type != null) {
            if (!type.equals(PORTFOLIO)) {
                String sortFieldid = topFieldidMap.get(type);
                if (sortFieldid != null) {
                    String sortOrder = topAscMap.get(type);
                    String stockType = stockTypeMap.get(type);
                    // System.out.println("reqID:" + reqID);
                    // System.out.println("stockType:" + stockType);
                    // System.out.println("sortFieldid:" + sortFieldid);
                    // System.out.println("sortOrder:" + sortOrder);
                    seqNo = screen.getCommandController().subscribeCodeSorting(reqID, -1, stockType, sortFieldid,
                                                                               sortOrder, 0, 10, screen);
                }
            } else {
                if (oldThread != null && oldThread.isAlive()) {
                    try {
                        oldThread.join();
                    } catch (InterruptedException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }
                newTread = new Thread(new Runnable() {
                    public void run() {
                        // List<String> codeList = new ArrayList<String>(); //move to below line
                        List<PortStockInfo> stockList;
                        if (Parameters.isBOC) {
                            stockList = new ArrayList<PortStockInfo>((screen.getCommandController()
                                    .getAllStocksBOC(portCode)));
                        } else {
                            stockList = new ArrayList<PortStockInfo>((screen.getCommandController()
                                    .getAllStocks(portCode)));
                        }

                        List<String> codeList = new ArrayList<String>(); // move the various place by Rocky
                        for (int i = 0; i < stockList.size(); i++) {
                            String stockCode = stockList.get(i).getStock();
                            if (!codeList.contains(stockCode)) {
                                // Check SZ /SH access right. copy the logic from SummaryDataAccess.setStocks()
                                // Added in IQ V7.6 for SZ-HK connection by Rocky
                                if (portCode == Util.getPortfolioAShareCode()
                                        && !Util.checkCodeIfHaveRightToRequest(stockCode)) {
                                    continue;
                                }
                                // end of check of access right

                                codeList.add(stockCode);
                            }
                        }
                        SortStruct struct = new SortStruct();
                        struct.setCodeList(codeList);
                        screen.update(struct);
                    }
                });
                newTread.start();
                oldThread = newTread;
            }
        }
    }

    public void unRequestCode() {
        String sortFieldid = topFieldidMap.get(type);
        screen.getCommandController().unSubscribeCodeSorting(reqID, seqNo, sortFieldid, screen);
        seqNo = -1;
    }

    public List<String>[] updateCode(SortStruct struct) {
        List<String> codeList = new ArrayList<String>();

        // Without A-share Access Right, the prefix "SH." will be remove.
        if (struct.getList() != null && !AccessRightController.getInstance().isHaveAShareAccessRight()) {
            for (String code : struct.getList()) {
                codeList.add(Util.getDisCode(code));
            }
        } else {
            codeList = struct.getList();
        }

        List<String>[] retArray = changeCodeList(codeList);
        this.dataList = new ArrayList(codeList);
        return retArray;
    }

    boolean DEBUGMODE = false;

    public void requestStock(List<String>[] retArray) {
        if (retArray[1].size() > 0) {
            if (DEBUGMODE) {
                // System.out.println("sub code:" + retArray[1]);
                // System.out.println("subDone:" + screen.hashCode());
            }
            screen.getCommandController().subscribeCode(retArray[1], new ArrayList(fieldids), screen);
            requestDataDone = true;
        }
        if (retArray[0].size() > 0) {
            // if (DEBUGMODE) {
            // System.out.println("unsub code:" + retArray[1]);
            // System.out.println("unsubDone:" + screen.hashCode());
            // }
            screen.getCommandController().unSubscribeCode(retArray[0], new ArrayList(fieldids), screen);
        }
    }

    public List<String>[] changeCodeList(List<String> codeList) {
        List<String> removeList = new ArrayList();
        List<String> addList = new ArrayList();
        List<String>[] retArray = new List[] { removeList, addList };
        if (dataList != null && codeList != null) {
            for (String code : codeList) {
                if (!dataList.contains(code)) {
                    addList.add(code);
                    StockInfo info = new StockInfo();
                    info.setCode(code);
                    // info.setValue(StaticConst.FIELDID_NAMETCHI, Util.getSecName(code));
                    dataMap.put(code, info);
                }
            }
            for (String code : dataList) {
                if (!codeList.contains(code)) {
                    removeList.add(code);
                }
            }
        }
        return retArray;
    }

    public void updateData(QuoteQueue queue) {
        for (int i = 0; i < queue.size(); i++) {
            QuoteStruct struct = queue.getStruct(i);
            updateData(struct);
        }
    }

    public void updateData(QuoteStruct struct) {
        String code = struct.getCode();
        if (dataMap.containsKey(code)) {
            StockInfo info = dataMap.get(code);
            if (info.getName() == null) {
                info.setName(Util.getSecName(code, true));
            }
            info.clearChangedField();
            Map<String, Object> map = struct.getFieldValueMap();
            Set<Map.Entry<String, Object>> set = map.entrySet();
            Iterator<Map.Entry<String, Object>> it = set.iterator();
            while (it.hasNext()) {
                Map.Entry<String, Object> entry = it.next();
                String fieldID = entry.getKey();
                Object value = entry.getValue();
                // System.out.println("fieldID:" + fieldID);
                // System.out.println("value:" + value);
                if (value != null) {
                    info.setValue(fieldID, value);
                }
            }
        }
    }

    static String portfolioStr;

    public String getPortfolioName() {
        if (portCode == Util.getPortfolioAShareCode() && AccessRightController.getInstance().isHaveAShareAccessRight()) {
            return ResManager.getText("PortfolioScreen.portfolioAShareDefaultName");
        }
        return portfolioStr + portCode;
    }

    public String getTitle() {
        // if(showStrMap.containsKey(type))
        if (!type.equals(PriceTickerDataAccess.PORTFOLIO))
            return showStrMap.get(type);
        else
            return getPortfolioName();

    }

    // public String getType() {
    // return type;
    // }

    public void setType(String type) {
        this.type = type;
    }

    public Screen getScreen() {
        return screen;
    }

    public void setScreen(Screen screen) {
        this.screen = screen;
    }

    // public int getPortCode() {
    // return portCode;
    // }

    public void setPortCode(int portCode) {
        this.portCode = portCode;
    }

}
