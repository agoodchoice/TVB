package com.etnet.ui.futures.options.bean;

import java.util.Comparator;

import com.etnet.ui.toprank.bean.AbstractComparator;

public class SingleOptionListInfoComparator extends AbstractComparator implements Comparator<SingleOptionListInfo> {

    int order;

    public static final int ORDERBY_CODE = 0;
    public static final int ORDERBY_ENNAME = 1;
    public static final int ORDERBY_TCNAME = 2;
    public static final int ORDERBY_SCNAME = 3;
    public static final int ORDERBY_STOCKCODE = 4;

    public SingleOptionListInfoComparator(int order, boolean asc) {
        this.setOrder(order);
        this.setAsc(asc);
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public int compare(SingleOptionListInfo o1, SingleOptionListInfo o2) {
        if (o1 == null || o2 == null) {
            return 0;
        } else {
            switch (getOrder()) {
            case ORDERBY_ENNAME:
                return compareNameNoSpace(o1.getSecEngName(), o2.getSecEngName());
            default:
                System.out.println("Not yet Implemented");
            }
        }
        // XXX Auto-generated method stub
        return 0;

    }
}
