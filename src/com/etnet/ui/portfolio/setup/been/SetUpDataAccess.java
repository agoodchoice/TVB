package com.etnet.ui.portfolio.setup.been;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.portfoliostruct.PortStockInfo;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.portfolio.defaultscreen.bean.PortfolioDataAccess;
import com.etnet.ui.portfolio.defaultscreen.bean.StockInfo;
import com.etnet.ui.portfolio.setup.PortfolioSetPanel;
import com.etnet.ui.translog.Util;

public class SetUpDataAccess {
    List<SetupSecurityInfo> dataList = new ArrayList<SetupSecurityInfo>();
    Map<String, SetupSecurityInfo> dataMap = new HashMap<String, SetupSecurityInfo>();
    private int maxOrderNo;

    public void clearData() {
        dataList.clear();
        dataMap.clear();
        addStockSet.clear();
        removeStockInfoSet.clear();
        modiStockSet.clear();
        stockSet.clear();
    }

    public StockInfo getData(int row) {
        if (dataList != null && row < dataList.size()) {
            return dataList.get(row);
        }
        return null;
    }

    public List getDataList() {
        return dataList;
    }

    public void setDataList(List<SetupSecurityInfo> dataList) {
        this.dataList = dataList;
    }

    public void setStockList(List<PortStockInfo> stockList) {
        if (stockList != null) {
            clearData();
            maxOrderNo = -1;
            for (int i = 0; i < stockList.size(); i++) {
                PortStockInfo portStockInfo = stockList.get(i);
                SetupSecurityInfo stockInfo = new SetupSecurityInfo();
                String avgPriceStr = portStockInfo.getAvgPrice();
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
                Long volume = null;
                if (volumeSTR != null && !volumeSTR.equals("")) {
                    try {
                        volume = Long.parseLong(volumeSTR);
                        stockInfo.setValue("U_HoldingShares", volume);
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }
                }

                String transDate = portStockInfo.getTransDate();
                stockInfo.setValue("U_TransDate", transDate);
                String remarks = portStockInfo.getRemarks();
                stockInfo.setValue("U_Remarks", remarks);

                String orderNoStr = portStockInfo.getOrderno();

                int orderNo = 100;
                if (orderNoStr != null && !orderNoStr.equals("")) {
                    orderNo = Integer.parseInt(orderNoStr);
                }
                stockInfo.setOrderNo(orderNo);
                if (orderNo > maxOrderNo) {
                    maxOrderNo = orderNo;
                }
                String stockCode = portStockInfo.getStock().toString();
                stockInfo.setCode(stockCode);
                stockSet.add(stockCode);

                String name = Util.getSecName(stockCode);
                stockInfo.setValue(StaticConst.FIELDID_NAMETCHI, name);

                dataList.add(stockInfo);
                dataMap.put(PortfolioDataAccess.constructMapKey(stockCode, orderNo), stockInfo);
            }
        }
    }

    public void requestPortfolio(final int portfolioCode, final PortfolioSetPanel portfolioSetPanel) {
        Thread t = new Thread(new Runnable() {
            public void run() {
                List<PortStockInfo> list;
                if (Parameters.isBOC) {
                    list = portfolioSetPanel.getParentPanel().getScreen().getCommandController()
                            .getAllStocksBOC(portfolioCode);
                } else {
                    list = portfolioSetPanel.getParentPanel().getScreen().getCommandController()
                            .getAllStocks(portfolioCode);
                }
                if (list != null) {
                    portfolioSetPanel.update(list);
                }
            }
        });
        t.start();
    }

    // Set<String> modiStockSet = new HashSet<String>();
    // Set<String> addStockSet = new HashSet<String>();
    // Set<String> removeStockSet = new HashSet<String>();
    // Set<String> stockSet = new HashSet<String>();

    Set<StockInfo> modiStockSet = new LinkedHashSet<StockInfo>();
    Set<SetupSecurityInfo> addStockSet = new LinkedHashSet<SetupSecurityInfo>();
    List<StockInfo> removeStockInfoSet = new ArrayList<StockInfo>();
    Set<String> stockSet = new LinkedHashSet<String>();

    public int addStock(AddInfo info) {
        if (info != null) {
            String code = info.getCode();
            if (info.isBuyOrSell()) {
                if (dataMap.containsKey(code) && !Parameters.isBOC) {
                    StockInfo stockInfo = dataMap.get(code);
                    caculateStockInfo(info, stockInfo);
                    modiStock(stockInfo);
                } else {
                    SetupSecurityInfo stockInfo = new SetupSecurityInfo();
                    stockInfo.setCode(code);
                    stockInfo.setValue(StaticConst.FIELDID_NAMETCHI, Util.getSecName(code));
                    stockInfo.setOrderNo(++this.maxOrderNo);
                    caculateStockInfo(info, stockInfo);
                    if (removeStockInfoSet.contains(info)) {
                        removeStockInfoSet.remove(info);
                    } else {
                        addStockSet.add(stockInfo);
                    }
                    dataList.add(stockInfo);
                    dataMap.put(PortfolioDataAccess.constructMapKey(code, stockInfo.getOrderNo()), stockInfo);
                }
            } else {
                if (dataMap.containsKey(code) && !Parameters.isBOC) {
                    StockInfo stockInfo = dataMap.get(code);
                    if (caculateStockInfo(info, stockInfo) >= 0)
                        modiStock(stockInfo);
                    else {
                        return 2;
                    }
                } else
                    return 1;
            }
        }
        return 0;
    }

    public int caculateStockInfo(AddInfo info, StockInfo stockInfo) {
        long u_holdingShares = Util.tolong((Long) stockInfo.getValue("U_HoldingShares"));
        double u_averagePrice = Util.todouble((Double) stockInfo.getValue("U_AveragePrice"));
        if (info.isBuyOrSell()) {
            if (info.getVolume() != null && info.getPrice() != null) {
                double handFee = Util.todouble((Double) stockInfo.getValue("U_HandingFee"))
                        + Util.todouble(info.getHandFee());
                double total = u_holdingShares * u_averagePrice + info.getVolume() * info.getPrice();
                u_holdingShares = info.getVolume() + u_holdingShares;
                u_averagePrice = Math.rint((total / u_holdingShares) * 1000) / 1000;
                stockInfo.setValue("U_HoldingShares", u_holdingShares);
                stockInfo.setValue("U_AveragePrice", u_averagePrice);
                stockInfo.setValue("U_HandingFee", handFee);
                stockInfo.setValue("U_TransDate", info.getTransDate());
            }
        } else {
            if (info.getVolume() != null) {
                u_holdingShares = u_holdingShares - info.getVolume();
                // double total = u_holdingShares * u_averagePrice;
                if (u_holdingShares < 0)
                    return -1;
                // if (u_holdingShares > 0)
                // u_averagePrice = Math.rint((total / u_holdingShares) * 1000) / 1000;
                else
                    u_averagePrice = 0;
                stockInfo.setValue("U_HoldingShares", u_holdingShares);
                // stockInfo.setValue("U_AveragePrice", u_averagePrice);
                // stockInfo.setValue("U_HandingFee", info.getHandFee());
                stockInfo.setValue("U_TransDate", info.getTransDate());
            }
        }
        return 0;
    }

    public void modiStock(StockInfo info) {
        if (!addStockSet.contains(info))
            modiStockSet.add(info);
    }

    public void removeStock(StockInfo info) {
        if (addStockSet.contains(info)) {
            addStockSet.remove(info);
            modiStockSet.remove(info);
        } else if (modiStockSet.contains(info)) {
            modiStockSet.remove(info);
            removeStockInfoSet.add(info);
        } else {
            removeStockInfoSet.add(info);
        }
        dataList.remove(info);
        dataMap.remove(PortfolioDataAccess.constructMapKey(info.getCode(), info.getOrderNo()));
    }

    public boolean storeStock(int portCode, InnerPanel screen) {
        // if (addStockSet.size() != 0) {
        // for (Iterator<String> it = addStockSet.iterator(); it.hasNext();) {
        // String code = it.next();
        // if (stockSet.contains(code)) {
        // addStockSet.remove(code);
        // modiStockSet.add(code);
        // }
        // }
        // }
        List<SetupSecurityInfo> addList = new ArrayList(addStockSet);
        List<PortStockInfo> infolist = new ArrayList<PortStockInfo>();
        for (SetupSecurityInfo codeInfo : addList) {
            StockInfo stockInfo = dataMap.get(PortfolioDataAccess.constructMapKey(codeInfo.getCode(), codeInfo
                    .getOrderNo()));
            PortStockInfo portStockInfo = getPortStockInfo(stockInfo, portCode);
            infolist.add(portStockInfo);
        }
        boolean b1 = false;
        if (infolist.size() > 0) {
            if (Parameters.isBOC) {
                b1 = screen.getCommandController().addStocksBOC(infolist);
            } else {
                b1 = screen.getCommandController().addStocks(infolist);
            }
        }
        List<StockInfo> modifyList = new ArrayList(modiStockSet);
        infolist = new ArrayList<PortStockInfo>();
        for (StockInfo codeInfo : modifyList) {
            StockInfo stockInfo = dataMap.get(PortfolioDataAccess.constructMapKey(codeInfo.getCode(), codeInfo
                    .getOrderNo()));
            PortStockInfo portStockInfo = getPortStockInfo(stockInfo, portCode);
            infolist.add(portStockInfo);
        }
        boolean b2 = false;
        if (infolist.size() > 0)
            b2 = screen.getCommandController().changeStocks(infolist);
        List<String> removeList = new ArrayList();
        for (int i = 0; i < removeStockInfoSet.size(); i++) {
            StockInfo info = removeStockInfoSet.get(i);
            if (Parameters.isBOC) {
                removeList.add(String.valueOf(info.getOrderNo()));
            } else {
                removeList.add(info.getCode());
            }
        }
        boolean b3 = false;
        if (removeList.size() > 0)
            if (Parameters.isBOC) {
                b3 = screen.getCommandController().deleteStocksBOC(portCode, removeList);
            } else {
                b3 = screen.getCommandController().deleteStocks(portCode, removeList);
            }
        if (b1)
            addStockSet.clear();
        if (b2)
            modiStockSet.clear();
        if (b3)
            removeStockInfoSet.clear();
        return b1 || b2 || b3;
    }

    public PortStockInfo getPortStockInfo(StockInfo stockInfo, int portCode) {
        PortStockInfo portStockInfo = new PortStockInfo();
        portStockInfo.setPost(portCode);
        portStockInfo.setStock(stockInfo.getCode());
        portStockInfo.setOldOrderNo(String.valueOf(stockInfo.getOrderNo()));
        portStockInfo.setOrderno(String.valueOf(stockInfo.getOrderNo()));
        Long u_holdingShares = (Long) stockInfo.getValue("U_HoldingShares");
        portStockInfo.setVolume(Util.toString(u_holdingShares));
        Double u_averagePrice = (Double) stockInfo.getValue("U_AveragePrice");
        portStockInfo.setAvgPrice(Util.toString(u_averagePrice));
        Double u_handingFee = (Double) stockInfo.getValue("U_HandingFee");
        portStockInfo.setHandingFee(Util.toString(u_handingFee));
        String u_transDate = (String) stockInfo.getValue("U_TransDate");
        portStockInfo.setTransDate(Util.toString(u_transDate));
        String u_remark = (String) stockInfo.getValue("U_Remarks");
        portStockInfo.setRemarks(Util.toString(u_remark));
        return portStockInfo;
    }

    public int checkData() {
        for (int i = 0; i < dataList.size(); i++) {
            SetupSecurityInfo info = dataList.get(i);
            Long u_holdingShares = (Long) info.getValue("U_HoldingShares");
            Double u_averagePrice = (Double) info.getValue("U_AveragePrice");
            // Double handFee = (Double) info.getValue("U_HandingFee");
            // String transDate = (String) info.getValue("U_TransDate");
            if (u_holdingShares == null && u_averagePrice != null) {
                return 1;
            } else if (u_holdingShares != null && u_averagePrice == null) {
                return 2;
            }
        }
        return 0;
    }

    public int getRowCount() {
        return dataList.size();
    }

    public boolean isDataChanged() {
        if (modiStockSet.size() > 0 || addStockSet.size() > 0 || removeStockInfoSet.size() > 0)
            return true;
        else
            return false;
    }

    public Map<String, SetupSecurityInfo> getDataMap() {
        return dataMap;
    }

    public void setDataMap(Map<String, SetupSecurityInfo> dataMap) {
        this.dataMap = dataMap;
    }
}
