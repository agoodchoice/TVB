package com.etnet.ui.sector.bean;

import java.util.Comparator;

import com.etnet.ui.toprank.bean.AbstractComparator;

public class AHShareStockInfoComparator extends AbstractComparator implements Comparator<HShareStockInfo> {
    int order = 0;

    public static final int ORDERBY_STOCKCODE = 0;
    public static final int ORDERBY_NOMINAL = 1;
    public static final int ORDERBY_CHANGEPERCENT = 2;
    public static final int ORDERBY_TURNOVER = 3;
    public static final int ORDERBY_ASHARECODE = 4;
    public static final int ORDERBY_ASHARENOMINAL = 5;
    public static final int ORDERBY_ASHARECHANGEPERCENT = 6;
    public static final int ORDERBY_ASHARETURNOVER = 7;
    public static final int ORDERBY_ASHAREPREMIUMPRICE = 8;
    // public static final int ORDERBY_ADRCODE = 8;
    public static final int ORDERBY_ADRCLOSINGPRICE = 9;
    public static final int ORDERBY_ADRCHANGEPERCENT = 10;
    public static final int ORDERBY_ADRPREMIUMPRICE = 11;
    public static final int ORDERBY_CLOSINGPRICE = 12;
    public static final int ORDERBY_NAME = 13;

    public int compare(HShareStockInfo o1, HShareStockInfo o2) {
        if (o1 == null || o2 == null)
            return 0;
        if (order == ORDERBY_STOCKCODE) {
            return compareCode(o1.getStockCode(), o2.getStockCode());
        }
        if (order == ORDERBY_NOMINAL) {
            int compareRet = compareDouble(o1.getNominal(), o2.getNominal());
            if (compareRet == 0)
                return compareCode(o1.getStockCode(), o2.getStockCode());
            else
                return compareRet;
        }
        if (order == ORDERBY_CHANGEPERCENT) {
            int compareRet = compareDouble(o1.getPerChange(), o2.getPerChange());
            if (compareRet == 0)
                return compareCode(o1.getStockCode(), o2.getStockCode());
            else
                return compareRet;
        }
        if (order == ORDERBY_TURNOVER) {
            int compareRet = compareLong(o1.getTurnover(), o2.getTurnover());
            if (compareRet == 0)
                return compareCode(o1.getStockCode(), o2.getStockCode());
            else
                return compareRet;
        }
        if (order == ORDERBY_ASHARECODE) {
            int compareRet = compareCode(o1.getAShareInfo().getShowCode(), o2.getAShareInfo().getShowCode());
            if (compareRet == 0)
                return compareCode(o1.getStockCode(), o2.getStockCode());
            else
                return compareRet;
        }
        if (order == ORDERBY_ASHARENOMINAL) {
            int compareRet = compareDouble(o1.getAShareInfo().getNominal(), o2.getAShareInfo().getNominal());
            if (compareRet == 0)
                return compareCode(o1.getStockCode(), o2.getStockCode());
            else
                return compareRet;
        }
        if (order == ORDERBY_ASHARECHANGEPERCENT) {
            int compareRet = compareDouble(o1.getAShareInfo().getPerChange(), o2.getAShareInfo().getPerChange());
            if (compareRet == 0)
                return compareCode(o1.getStockCode(), o2.getStockCode());
            else
                return compareRet;
        }
        if (order == ORDERBY_ASHARETURNOVER) {
            int compareRet = compareLong(o1.getAShareInfo().getTurnover(), o2.getAShareInfo().getTurnover());
            if (compareRet == 0)
                return compareCode(o1.getStockCode(), o2.getStockCode());
            else
                return compareRet;
        }
        if (order == ORDERBY_ASHAREPREMIUMPRICE) {
            int compareRet = compareDouble(o1.getAShareInfo().getPremiumPrice(), o2.getAShareInfo().getPremiumPrice());
            if (compareRet == 0)
                return compareCode(o1.getStockCode(), o2.getStockCode());
            else
                return compareRet;
        }
        // if (order == ORDERBY_ADRCODE) {
        // return compareCode(o1.getAdrPerformanceInfo().getAdrCode(), o2.getAdrPerformanceInfo().getAdrCode());
        // }
        if (order == ORDERBY_ADRCLOSINGPRICE) {
            int compareRet = compareDouble(o1.getAdrPerformanceInfo().getClosingPrice(), o2.getAdrPerformanceInfo()
                    .getClosingPrice());
            if (compareRet == 0)
                return compareCode(o1.getStockCode(), o2.getStockCode());
            else
                return compareRet;
        }
        if (order == ORDERBY_ADRCHANGEPERCENT) {
            int compareRet = compareDouble(o1.getAdrPerformanceInfo().getPerChange(), o2.getAdrPerformanceInfo()
                    .getPerChange());
            if (compareRet == 0)
                return compareCode(o1.getStockCode(), o2.getStockCode());
            else
                return compareRet;
        }
        if (order == ORDERBY_ADRPREMIUMPRICE) {
            int compareRet = compareDouble(o1.getAdrPerformanceInfo().getPremiumPrice(), o2.getAdrPerformanceInfo()
                    .getPremiumPrice());
            if (compareRet == 0)
                return compareCode(o1.getStockCode(), o2.getStockCode());
            else
                return compareRet;
        }
        if (order == ORDERBY_CLOSINGPRICE) {
            int compareRet = compareDouble(o1.getClosingPrice(), o2.getClosingPrice());
            if (compareRet == 0)
                return compareCode(o1.getStockCode(), o2.getStockCode());
            else
                return compareRet;
        }
        if (order == ORDERBY_NAME) {
            int compareRet = compareNameEx(o1.getName(), o2.getName());
            if (compareRet == 0)
                return compareCode(o1.getStockCode(), o2.getStockCode());
            else
                return compareRet;
        }
        return 0;
    }

    public AHShareStockInfoComparator() {
    }

    public AHShareStockInfoComparator(int order, boolean isAsc) {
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
