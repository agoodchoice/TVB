package com.etnet.ui.portfolio.summary.bean;

import java.util.HashMap;
import java.util.Map;

import com.etnet.client.StaticConst;
import com.etnet.ui.portfolio.defaultscreen.bean.StockInfo;

public class SummaryStockInfo extends StockInfo {

    private SummaryStockInfo nextStockInfo;
    private boolean nominalInited;
    private int portfolio;
    private String name;

    public static Map<String, String> formatMethodMap = new HashMap<String, String>();

    static {
        formatMethodMap.put(StaticConst.FIELDID_CODE, "formatCode");
        formatMethodMap.put(StaticConst.FIELDID_NAMETCHI, null);
        formatMethodMap.put(StaticConst.FIELDID_NAMEENG, null);
        formatMethodMap.put(StaticConst.FIELDID_NAMEENG, null);
        formatMethodMap.put(StockInfo.PROFITLOSS, "+bigNumVolumeFormat");
        formatMethodMap.put(StockInfo.PROFITLOSSPER, "percentFormatEx,2");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Map<String, String> getFormatMethodMap() {
        return formatMethodMap;
    }

    public SummaryStockInfo getNextStockInfo() {
        return nextStockInfo;
    }

    public void setNextStockInfo(SummaryStockInfo nextStockInfo) {
        this.nextStockInfo = nextStockInfo;
    }

    public boolean isNominalInited() {
        return nominalInited;
    }

    public void setNominalInited(boolean nominalInited) {
        this.nominalInited = nominalInited;
    }

    public int getPortfolio() {
        return portfolio;
    }

    public void setPortfolio(int portfolio) {
        this.portfolio = portfolio;
    }

    public String toString() {
        return (String) this.getValue("show_U_ProfitLossPer");
    }
}
