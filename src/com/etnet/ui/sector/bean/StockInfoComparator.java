package com.etnet.ui.sector.bean;

import java.util.Comparator;

import com.etnet.ui.toprank.bean.AbstractComparator;

public class StockInfoComparator extends AbstractComparator implements Comparator<StockInfo> {
    int order = 0;

    public static final int ORDERBY_CODE = 0;
    public static final int ORDERBY_NOMINAL = 1;
    public static final int ORDERBY_STOCKCHANGE = 2;
    public static final int ORDERBY_STOCKCHANGEPERCENT = 3;
    public static final int ORDERBY_TURNOVER = 4;
    public static final int ORDERBY_HIGHNOMINAL = 5;
    public static final int ORDERBY_LOWNOMINAL = 6;
    public static final int ORDERBY_MARKETCAP = 7;
    public static final int ORDERBY_PERATIO = 8;
    public static final int ORDERBY_NAME = 9;
    public static final int ORDERBY_STOCKCONNECTTYPE = 10;
    public static final int ORDERBY_EVENT_REMINDER = 11;

    public int compare(StockInfo o1, StockInfo o2) {
        if (o1 == null || o2 == null) {
            return 0;
        } else {
            if (order == ORDERBY_CODE) {
                // int code1 = Integer.parseInt(o1.getCode());
                // int code2 = Integer.parseInt(o2.getCode());
                // return compareInt(code1, code2);
                return compareCode(o1.getCode(), o2.getCode());
            }
            if (order == ORDERBY_NOMINAL) {
                int compareRet = compareDouble(o1.getNominal(), o2.getNominal());
                if (compareRet == 0)
                    return compareCode(o1.getCode(), o2.getCode());
                else
                    return compareRet;
            }
            if (order == ORDERBY_STOCKCHANGE) {
                int compareRet = compareDouble(o1.getStockChange(), o2.getStockChange());
                if (compareRet == 0)
                    return compareCode(o1.getCode(), o2.getCode());
                else
                    return compareRet;
            }
            if (order == ORDERBY_STOCKCHANGEPERCENT) {
                int compareRet = compareDouble(o1.getStockChangePercent(), o2.getStockChangePercent());
                if (compareRet == 0)
                    return compareCode(o1.getCode(), o2.getCode());
                else
                    return compareRet;
            }
            if (order == ORDERBY_TURNOVER) {
                int compareRet = compareLong(o1.getTurnover(), o2.getTurnover());
                if (compareRet == 0)
                    return compareCode(o1.getCode(), o2.getCode());
                else
                    return compareRet;
            }
            if (order == ORDERBY_HIGHNOMINAL) {
                int compareRet = compareDouble(o1.getHighNominal(), o2.getHighNominal());
                if (compareRet == 0)
                    return compareCode(o1.getCode(), o2.getCode());
                else
                    return compareRet;
            }
            if (order == ORDERBY_LOWNOMINAL) {
                int compareRet = compareDouble(o1.getLowNominal(), o2.getLowNominal());
                if (compareRet == 0)
                    return compareCode(o1.getCode(), o2.getCode());
                else
                    return compareRet;
            }
            if (order == ORDERBY_MARKETCAP) {
                int compareRet = compareLong(o1.getMarketCap(), o2.getMarketCap());
                if (compareRet == 0)
                    return compareCode(o1.getCode(), o2.getCode());
                else
                    return compareRet;
            }
            if (order == ORDERBY_PERATIO) {
                int compareRet = compareDouble(o1.getPeRatio(), o2.getPeRatio());
                if (compareRet == 0)
                    return compareCode(o1.getCode(), o2.getCode());
                else
                    return compareRet;
            }
            if (order == ORDERBY_NAME) {
                int compareRet = compareNameEx(o1.getName(), o2.getName());
                if (compareRet == 0)
                    return compareCode(o1.getCode(), o2.getCode());
                else
                    return compareRet;
            }
            if (order == ORDERBY_STOCKCONNECTTYPE) {
                int compareRet = compareNameEx(o1.getStockConnectSHType(), o2.getStockConnectSHType());
                if (compareRet == 0){
                	compareRet = compareNameEx(o1.getStockConnectSZType(), o2.getStockConnectSZType());
                }
                if (compareRet == 0)
                    return compareCode(o1.getCode(), o2.getCode());
                else
                    return compareRet;

            }
            return 0;
        }
    }

    public StockInfoComparator() {
    }

    public StockInfoComparator(int order, boolean isAsc) {
        this.order = order;
        setAsc(isAsc);
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

}
