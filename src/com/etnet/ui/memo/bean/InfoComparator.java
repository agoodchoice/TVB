package com.etnet.ui.memo.bean;

import java.util.Comparator;

import com.etnet.ui.toprank.bean.AbstractComparator;

public class InfoComparator extends AbstractComparator implements Comparator<Info> {
    int order = 0;

    public static final int ORDER_BY_CODE = 0;
    public static final int ORDER_BY_NAME = 1;
    public static final int ORDER_BY_TYPE = 2;
    public static final int ORDER_BY_EXERCISE_PRICE = 3;
    public static final int ORDER_BY_CALL_PRICE = 4;
    public static final int ORDER_BY_CHG_TO_CALL_PRICE = 5;
    public static final int ORDER_BY_PER_CHG_TO_CALL_PRICE = 6;
    public static final int ORDER_BY_LAST_TRAN_DAY = 7;
    public static final int ORDER_BY_G_RATIO = 8;
    public static final int ORDERY_BY_ISSUE_QTY = 9;
    public static final int ORDER_BY_ISSUE_PRICE = 10;
    public static final int ORDER_BY_E_RATIO = 11;
    public static final int ORDER_BY_PER_IV = 12;
    public static final int ORDER_BY_PER_MONEYNESS = 13;
    public static final int ORDER_BY_UNDERLYING_NAME = 14;
    public static final int ORDER_BY_UNDERLYING_NOMINAL = 15;

    public InfoComparator() {
    }

    public InfoComparator(int order, boolean isAsc) {
        this.order = order;
        setAsc(isAsc);
    }

    public int compare(Info o1, Info o2) {

        if (o1 == null || o2 == null)
            return 0;

        switch (order) {
        case ORDER_BY_CODE:
            return compareCode(o1.getCode(), o2.getCode());
        case ORDER_BY_NAME:
            // return compareName(o1.getTcName(), o2.getTcName());
            return compareName(o1.getName(), o2.getName());
        case ORDER_BY_TYPE:
            return compareName(o1.getType(), o2.getType());
        case ORDER_BY_EXERCISE_PRICE:
            return compareDouble(o1.getExercisePrice(), o2.getExercisePrice());
        case ORDER_BY_CALL_PRICE:
            return compareDouble(o1.getCallPrice(), o2.getCallPrice());
        case ORDER_BY_CHG_TO_CALL_PRICE:
            return compareDouble(o1.getChgToCallPrice(), o2.getChgToCallPrice());
        case ORDER_BY_PER_CHG_TO_CALL_PRICE:
            return compareDouble(o1.getPerChgToCallPrice(), o2.getPerChgToCallPrice());
        case ORDER_BY_LAST_TRAN_DAY:
            return compareName(o1.getLastTranDay(), o2.getLastTranDay());
        case ORDER_BY_G_RATIO:
            return compareDouble(o1.getGRatio(), o2.getGRatio());
        case ORDERY_BY_ISSUE_QTY:
            return compareLong(o1.getIssueQty(), o2.getIssueQty());
        case ORDER_BY_ISSUE_PRICE:
            return compareDouble(o1.getIssuePrice(), o2.getIssuePrice());
        case ORDER_BY_E_RATIO:
            return compareDouble(o1.getERatio(), o2.getERatio());
        case ORDER_BY_PER_IV:
            return compareDouble(o1.getPerIV(), o2.getPerIV());
        case ORDER_BY_PER_MONEYNESS:
            return compareDouble(o1.getPerMoneyness(), o2.getPerMoneyness());
        case ORDER_BY_UNDERLYING_NAME:
            return compareName(o1.getUnderlyingInfo().getName(), o2.getUnderlyingInfo().getName());
        case ORDER_BY_UNDERLYING_NOMINAL:
            return compareDouble(o1.getUnderlyingInfo().getNominal(), o2.getUnderlyingInfo().getNominal());
        default:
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
