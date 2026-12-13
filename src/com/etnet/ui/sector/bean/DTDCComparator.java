package com.etnet.ui.sector.bean;

import java.util.Comparator;

import com.etnet.ui.toprank.bean.AbstractComparator;

public class DTDCComparator extends AbstractComparator implements Comparator<DTDCInfo> {
    int order = 0;

    private DTDCDataAccess dataAccess;

    public static final int ORDERBY_NAME = 0;
    public static final int ORDERBY_CODE = 1;
    public static final int ORDERBY_ACODE = 2;
    public static final int ORDERBY_NOMINAL = 3;
    public static final int ORDERBY_CNYNOMINAL = 4;
    public static final int ORDERBY_CONVERSION = 5;
    public static final int ORDERBY_PREM = 6;
    public static final int ORDERBY_TURNOVER = 7;

    public DTDCComparator(DTDCDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public int compare(DTDCInfo o1, DTDCInfo o2) {
        if (o1 == null || o2 == null) {
            return 0;
        } else {
            if (order == ORDERBY_NAME) {
                return compareNameEx(o1.getName(), o2.getName());
            }
            if (order == ORDERBY_CODE) {
                return compareCode(o1.getCode(), o2.getCode());
            }
            if (order == ORDERBY_ACODE) {
                return compareCode(o1.getCnyCode(), o2.getCnyCode());
            }
            if (order == ORDERBY_NOMINAL) {
                return compareDouble(o1.getHkdNominal(), o2.getHkdNominal());
            }
            if (order == ORDERBY_CNYNOMINAL) {
                return compareDouble(o1.getCnyNominal(), o2.getCnyNominal());
            }
            if (order == ORDERBY_CONVERSION) {
                return compareDouble(o1.getHkd(), o2.getHkd());
            }
            if (order == ORDERBY_PREM) {
                if (dataAccess.isAToH()) {
                    return compareDouble(o1.getPremAToH(), o2.getPremAToH());
                } else {
                    return compareDouble(o1.getPremHToA(), o2.getPremHToA());
                }
            }
            if (order == ORDERBY_TURNOVER) {
                return compareLong(o1.getTurnover(), o2.getTurnover());
            }
            return 0;
        }
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }
}
