package com.etnet.ui.turnover.bean;

import java.util.Comparator;

import com.etnet.ui.toprank.bean.AbstractComparator;

public class StockInfoComparator extends AbstractComparator implements Comparator<StockInfo> {
    int order = 0;
    boolean isAsc = false;

    public static final int ORDERBY_WAR_ALL_TURNOVER = 0;
    public static final int ORDERBY_CBBC_ALL_TURNOVER = 1;

    // public static final int ORDERBY_WAR_PER_OUTQTY = 2;
    // public static final int ORDERBY_CBBC_PER_OUTQTY = 3;

    public int compare(StockInfo o1, StockInfo o2) {
        if (o1 == null || o2 == null) {
            return 0;
        } else {
            if (order == ORDERBY_WAR_ALL_TURNOVER) {
                return compareLong(o1.getWarAllTurnover(), o2.getWarAllTurnover());
            }
            if (order == ORDERBY_CBBC_ALL_TURNOVER) {
                return compareLong(o1.getCbbcAllTurnover(), o2.getCbbcAllTurnover());
            }
            // if (order == ORDERBY_WAR_PER_OUTQTY)
            // {
            // return compareDouble(o1.getWarPerOutQty(), o2.getWarPerOutQty());
            // }
            // if (order == ORDERBY_CBBC_PER_OUTQTY)
            // {
            // return compareDouble(o1.getCbbcPerOutQty(), o2.getCbbcPerOutQty());
            // }
            return 0;
        }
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
