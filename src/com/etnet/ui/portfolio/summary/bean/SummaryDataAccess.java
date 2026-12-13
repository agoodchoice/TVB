package com.etnet.ui.portfolio.summary.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etnet.client.AccessRightController;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.portfoliostruct.PortStockInfo;
import com.etnet.storage.struct.portfoliostruct.Portfolio;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.portfolio.CurrencyExchange;
import com.etnet.ui.portfolio.defaultscreen.bean.StockInfoComparator;
import com.etnet.ui.portfolio.summary.TopTenPanel;
import com.etnet.ui.translog.Util;

public class SummaryDataAccess {

    List<SummaryStockInfo> dataList = new ArrayList<SummaryStockInfo>();
    Map<String, SummaryStockInfo> dataMap = new HashMap<String, SummaryStockInfo>();
    PortfolioInfo[] portfolioArray = new PortfolioInfo[Parameters.portfolioFiles + 1];

    List<SummaryStockInfo> ascPerDataList = new ArrayList<SummaryStockInfo>();
    List<SummaryStockInfo> descPerDataList = new ArrayList<SummaryStockInfo>();
    List<SummaryStockInfo> ascAbsoluteDataList = new ArrayList<SummaryStockInfo>();
    List<SummaryStockInfo> descAbsoluteDataList = new ArrayList<SummaryStockInfo>();

    StockInfoComparator comparator = new StockInfoComparator();

    public SummaryDataAccess() {
    }

    public void clearData() {
        dataReady = false;
        dataList.clear();
        ascPerDataList.clear();
        descPerDataList.clear();
        ascAbsoluteDataList.clear();
        descAbsoluteDataList.clear();
        dataMap.clear();
        portfolioArray = new PortfolioInfo[Parameters.portfolioFiles + 1];
        for (int i = 0; i < portfolioArray.length; i++) {
            portfolioArray[i] = new PortfolioInfo();
        }
        count = 0;
        currencyExchange.inactive();
    }

    public PortfolioInfo getPortfolio(int row) {
        return portfolioArray[row];
    }

    public String getPortfolioName(int row) {
        PortfolioInfo info = portfolioArray[row];
        if (info != null)
            return info.getName();
        return null;
    }

    public List getDataList() {
        return null;
    }

    public void reOrder() {
        // without A-Share access right, remove A-Share stock
        if (!AccessRightController.getInstance().isHaveAShareAccessRight()) {
            for (int i = 0; i < dataList.size(); i++) {
                String code = dataList.get(i).getCode();
                if (!Util.checkCodeIfHaveRightToRequest(code)) {
                    dataList.remove(i);
                }
            }
        }
        ascPerDataList = new ArrayList(dataList);
        descPerDataList = new ArrayList(dataList);
        ascAbsoluteDataList = new ArrayList(dataList);
        descAbsoluteDataList = new ArrayList(dataList);

        // StockInfoComparator comparator = new StockInfoComparator();
        comparator.setFromSummary(true);
        comparator.setOrder(SummaryStockInfo.PROFITLOSSPER);
        comparator.setAsc(false);
        Collections.sort(descPerDataList, comparator);

        // comparator = new StockInfoComparator();
        comparator.setOrder(SummaryStockInfo.PROFITLOSSPER);
        comparator.setAsc(true);
        Collections.sort(ascPerDataList, comparator);

        // comparator = new StockInfoComparator();
        comparator.setOrder("U_ProfitLoss");
        comparator.setAsc(false);
        Collections.sort(descAbsoluteDataList, comparator);

        // comparator = new StockInfoComparator();
        comparator.setOrder("U_ProfitLoss");
        comparator.setAsc(true);
        Collections.sort(ascAbsoluteDataList, comparator);
    }

    int count = 0;

    public void updateData(QuoteQueue queue) {
        for (int i = 0; i < queue.size(); i++) {
            QuoteStruct struct = queue.getStruct(i);
            count += updateData(struct);
        }
        // if (count >= dataList.size()) {
        // boolean allDataReady = true;
        // for (int i = 0; i < dataList.size(); i++) {
        // allDataReady = allDataReady && dataList.get(i).isNominalInited();
        // }
        // if (allDataReady) {
        caculate();
        this.setDataReady(true);
        // }
        // }
    }

    public int updateData(QuoteStruct struct) {
        String code = struct.getCode();
        int count = 0;
        if (dataMap.containsKey(code)) {
            SummaryStockInfo info = dataMap.get(code);
            Map<String, Object> map = struct.getFieldValueMap();
            Set<Map.Entry<String, Object>> set = map.entrySet();
            do {
                Iterator<Map.Entry<String, Object>> it = set.iterator();
                while (it.hasNext()) {
                    Map.Entry<String, Object> entry = it.next();
                    String fieldID = entry.getKey();
                    Object value = entry.getValue();
                    if (value != null) {
                        info.setValue(fieldID, value);
                        count++;
                        if (StaticConst.FIELDID_NOMINAL.equals(fieldID)) {
                            info.setNominalInited(true);
                        }
                    }
                }
                info = info.getNextStockInfo();
            } while (info != null);
        }
        return count;
    }

    long updateTime = 0;

    private void setStocks(List<PortStockInfo> stockList, int portfolioCode, String portfolioName) {
        for (int i = 0; i < stockList.size(); i++) {
            PortStockInfo portStockInfo = stockList.get(i);
            if (portfolioCode == Util.getPortfolioAShareCode()
                    && !Util.checkCodeIfHaveRightToRequest(portStockInfo.getStock())) {
                continue;
            }
            SummaryStockInfo stockInfo = new SummaryStockInfo();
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
            String handFeeStr = portStockInfo.getHandingFee();
            Double handFee = null;
            if (handFeeStr != null && !handFeeStr.equals("")) {
                try {
                    handFee = Double.parseDouble(handFeeStr);
                    stockInfo.setValue("U_HandingFee", handFee);
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }

            String stockCode = portStockInfo.getStock().toString();
            stockInfo.setCode(stockCode);
            stockInfo.setPortfolio(portfolioCode);
            stockInfo.setName(portfolioName);

            String name = Util.getSecName(stockCode);
            stockInfo.setValue(StaticConst.FIELDID_NAMETCHI, name);

            dataList.add(stockInfo);
            if (!dataMap.containsKey(stockCode)) {
                dataMap.put(stockCode, stockInfo);
            } else {
                SummaryStockInfo info = dataMap.get(stockCode);
                while (info.getNextStockInfo() != null) {
                    info = info.getNextStockInfo();
                }
                info.setNextStockInfo(stockInfo);
            }
        }
    }

    public void requestPortfolio(InnerPanel panel) {
        closeConnection(panel);
        Map<Integer, Portfolio> map;
        if (Parameters.isBOC) {
            map = panel.getCommandController().getPortForliosBOC(-1);
        } else {
            map = panel.getCommandController().getPortForlios(-1);
        }
        if (map != null) {
            for (int i = 0; i < Parameters.portfolioFiles; i++) {
                Portfolio portfolio = map.get(i + 1);
                // PortfolioInfo info = new PortfolioInfo();
                PortfolioInfo info = portfolioArray[i];
                info.clear();
                info.setCode(i + 1);
                String portfolioName;
                if (portfolio != null && portfolio.getPortName() != null && !portfolio.getPortName().equals("")) {
                    portfolioName = portfolio.getPortName();
                } else {
                    portfolioName = portfolioDefaultName + (i + 1);
                }
                info.setName(portfolioName);
                // portfolioArray[i] = info;

                List<PortStockInfo> portList;
                if (Parameters.isBOC) {
                    portList = panel.getCommandController().getAllStocksBOC(i + 1);
                } else {
                    portList = panel.getCommandController().getAllStocks(i + 1);
                }
                setStocks(portList, i + 1, portfolioName);
            }
            if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
                PortfolioInfo info = portfolioArray[Parameters.portfolioFiles];
                info.clear();
                info.setCode(Util.getPortfolioAShareCode());
                info.setName(portfolioDefaultName_SH);
                List<PortStockInfo> portList;
                if (Parameters.isBOC) {
                    portList = panel.getCommandController().getAllStocksBOC(Util.getPortfolioAShareCode());
                } else {
                    portList = panel.getCommandController().getAllStocks(Util.getPortfolioAShareCode());
                }
                setStocks(portList, Util.getPortfolioAShareCode(), portfolioDefaultName_SH);
            }
            requestStockData(panel);
        }
    }

    String portfolioDefaultName;
    String portfolioDefaultName_SH;

    public void setText() {
        portfolioDefaultName = ResManager.getText("PortfolioScreen.portfolioDefaultName");
        portfolioDefaultName_SH = ResManager.getText("PortfolioScreen.portfolioAShareDefaultName");
    }

    static ArrayList<String> fieldIds = new ArrayList<String>();
    static {
        fieldIds.add(StaticConst.FIELDID_NOMINAL);
        fieldIds.add(StaticConst.FIELDID_CURRENCY);
    }

    boolean dataSubscribed = false;

    private void requestStockData(InnerPanel panel) {
        if (!dataSubscribed) {
            Set<String> set = new HashSet<String>();
            for (int i = 0; i < dataList.size(); i++) {
                set.add(dataList.get(i).getCode());
            }
            // System.out.println("subscribe code:" + set);
            // System.out.println("subscribe fieldIds:" + fieldIds);
            panel.getCommandController().subscribeCode(new ArrayList(set), fieldIds, panel.getScreen(),
                                                       Util.COMMANDTYPE_SNAPSHOT);
            dataSubscribed = true;
        }
    }

    public void closeConnection(InnerPanel panel) {
        if (dataSubscribed) {
            Set<String> set = new HashSet<String>();
            for (int i = 0; i < dataList.size(); i++) {
                set.add(dataList.get(i).getCode());
            }
            panel.getCommandController().unSubscribeCode(new ArrayList(set), fieldIds, panel.getScreen());
            dataSubscribed = false;
        }
        clearData();
    }

    public SummaryStockInfo getTopData(int index, int profitOrloss, int showMode) {
        SummaryStockInfo info = null;
        double value = 0;
        if (profitOrloss == TopTenPanel.PROFIT) {
            if (index < descPerDataList.size()) {
                if (showMode == TopTenPanel.SHOWPERCENT) {
                    info = descPerDataList.get(index);
                    if (info != null) {
                        value = Util.todouble(info.getValue(SummaryStockInfo.PROFITLOSSPER));
                    }
                } else {
                    info = descAbsoluteDataList.get(index);
                    if (info != null) {
                        value = Util.todouble(info.getValue("U_ProfitLoss"));
                    }
                }
                if (value > 0) {
                    return info;
                }
            }
        } else {
            if (index < descPerDataList.size()) {
                if (showMode == TopTenPanel.SHOWPERCENT) {
                    info = ascPerDataList.get(index);
                    if (info != null) {
                        value = Util.todouble(info.getValue(SummaryStockInfo.PROFITLOSSPER));
                    }
                } else {
                    info = ascAbsoluteDataList.get(index);
                    if (info != null) {
                        value = Util.todouble(info.getValue("U_ProfitLoss"));
                    }
                }
                if (value < 0) {
                    return info;
                }
            }
        }
        return null;
    }

    boolean dataReady = false;
    CurrencyExchange currencyExchange = CurrencyExchange.getInstance();

    public void caculate() {
        for (int i = 0; i < portfolioArray.length; i++) {
            PortfolioInfo portfolioInfo = portfolioArray[i];
            portfolioInfo.clear();
        }
        for (int i = 0; i < dataList.size(); i++) {
            SummaryStockInfo info = dataList.get(i);
            if (info != null) {
                int portfolioCode = info.getPortfolio();
                if (Parameters.isBOC && portfolioCode == Util.getPortfolioAShareCode()) {
                    portfolioCode = Parameters.portfolioFiles + 1;
                }
                PortfolioInfo portfolioInfo = portfolioArray[portfolioCode - 1];
                if (portfolioInfo != null) {
                    Double marketValue = (Double) info.getValue("U_MarketValue");
                    Double cost = (Double) info.getValue("U_Cost");
                    Double handFee = (Double) info.getValue("U_HandingFee");
                    String currency = (String) info.getValue(StaticConst.FIELDID_CURRENCY);
                    if (currency != null) {

                        currency = currency.substring(0, 3);
                        if (!currency.equals(CurrencyExchange.HKD)) {
                            marketValue = currencyExchange.exchange(currency, marketValue, false);
                            cost = currencyExchange.exchange(currency, cost, false);
                            handFee = currencyExchange.exchange(currency, handFee, false);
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
        for (int i = 0; i < portfolioArray.length; i++) {
            PortfolioInfo portfolioInfo = portfolioArray[i];
            if (portfolioInfo != null) {
                portfolioInfo.setProfitLoss(portfolioInfo.getTotalMarketValue() - portfolioInfo.getTotalCost()
                        - portfolioInfo.getTotalHandFee());
                if (portfolioInfo.getTotalCost() != 0) {
                    portfolioInfo.setPerProfitLoss(portfolioInfo.getProfitLoss() / portfolioInfo.getTotalCost());
                }
                if (portfolioInfo.getTotalCost() == 0 && portfolioInfo.getTotalMarketValue() == 0) {
                    portfolioInfo.setTotalMarketValue(0d);
                    portfolioInfo.setProfitLoss(0d);
                    portfolioInfo.setPerProfitLoss(0d);
                }
            }
        }
    }

    public boolean isDataReady() {
        return dataReady;
    }

    public void setDataReady(boolean dataReady) {
        this.dataReady = dataReady;
    }
}
