package com.etnet.ui.toprank.bean;

import java.util.Comparator;

public class StockInfoComparator extends AbstractComparator implements Comparator<StockInfo> {

    public static final int ORDERBY_CODE = 0;
    public static final int ORDERBY_NOMINAL = 1;
    public static final int ORDERBY_STOCKCHANGE = 2;
    public static final int ORDERBY_STOCKCHANGEPERCENT = 3;
    public static final int ORDERBY_TURNOVER = 4;
    public static final int ORDERBY_VOLUMN = 5;
    public static final int ORDERBY_NOOFTRANS = 6;
    public static final int ORDERBY_HIGH = 7;
    public static final int ORDERBY_LOW = 8;
    public static final int ORDERBY_TURNOVER_HKD = 9;
    public static final int ORDERBY_STOCK_CONNECT = 10;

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
                return compareDouble(o1.getNominal(), o2.getNominal());
            }
            if (order == ORDERBY_STOCKCHANGE) {
                return compareDouble(o1.getStockChange(), o2.getStockChange());
            }
            if (order == ORDERBY_STOCKCHANGEPERCENT) {
                return compareDouble(o1.getStockChangePercent(), o2.getStockChangePercent());
            }
            if (order == ORDERBY_TURNOVER) {
                return compareLong(o1.getTurnover(), o2.getTurnover());
            }
            if (order == ORDERBY_VOLUMN) {
                return compareLong(o1.getVolume(), o2.getVolume());
            }
            if (order == ORDERBY_NOOFTRANS) {
                return compareLong(o1.getNoOfTrans(), o2.getNoOfTrans());
            }
            if (order == ORDERBY_HIGH) {
                return compareDouble(o1.getHigh(), o2.getHigh());
            }
            if (order == ORDERBY_LOW) {
                return compareDouble(o1.getLow(), o2.getLow());
            }
            if (order == ORDERBY_TURNOVER_HKD) {
                return compareLong(o1.getTurnover_HKD(), o2.getTurnover_HKD());
            }
            if (order == ORDERBY_STOCK_CONNECT) {
                return compareNameEx(o1.getStockConnectType(), o2.getStockConnectType());
            }
            return 0;
        }
    }

    int order = 0;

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
