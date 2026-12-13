package com.etnet.storage.staticdata;

import java.util.Comparator;

import com.etnet.ui.toprank.bean.AbstractComparator;

public class BrokerSrchStructComparator extends AbstractComparator implements Comparator<BrokerSrchStruct> {

    int order;
    public static final int ORDERBY_CODE = 0;
    public static final int ORDERBY_ENNAME = 1;
    public static final int ORDERBY_TCNAME = 2;
    public static final int ORDERBY_SCNAME = 3;
    public static final int ORDERBY_REGION = 4;

    public BrokerSrchStructComparator(int order, boolean asc) {
        this.setOrder(order);
        this.setAsc(asc);
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public int compare(BrokerSrchStruct o1, BrokerSrchStruct o2) {
        if (o1 == null || o2 == null) {
            return 0;
        } else {
            switch (getOrder()) {
            case ORDERBY_ENNAME:
                return compareNameNoSpace(o1.getBrokerEngName(), o2.getBrokerEngName());
            default:
                System.out.println("Not yet Implemented");
            }
        }
        // XXX Auto-generated method stub
        return 0;
    }
}
