package com.etnet.ui.sector.bean;

import java.util.Comparator;

import com.etnet.ui.toprank.bean.AbstractComparator;

public class IndustryInfoComparator extends AbstractComparator implements Comparator<IndustryInfo> {
    int order = 0;

    public static final int ORDERBY_INDUSTRYCODE = 0;
    public static final int ORDERBY_AVGCHG = 1; // average change
    public static final int ORDERBY_TURNOVER = 2;
    public static final int ORDERBY_PEROFMARKET = 3;
    public static final int ORDERBY_LASTDAYTURNOVER = 4;
    public static final int ORDERBY_LASTDAYPEROFMARKET = 5;
    public static final int ORDERBY_INDUSTRYNAME = 6;
    public static final int ORDERBY_INDUSTRYENNAME = 7;
    public static final int ORDERBY_NUMOFSHHK = 8;

    public int compare(IndustryInfo o1, IndustryInfo o2) {
        if (o1 == null || o2 == null) {
            return 0;
        } else {
            if (order == ORDERBY_INDUSTRYCODE) {
                try {
                    int code1 = Integer.parseInt(o1.getIndustryCode());
                    int code2 = Integer.parseInt(o2.getIndustryCode());
                    return compareInt(code1, code2);
                } catch (NumberFormatException ne) {
                }
            }
            if (order == ORDERBY_AVGCHG) {
                // System.err.println("order == ORDERBY_AVGCHG");
                return compareDouble(o1.getAvgChange(), o2.getAvgChange());
            }
            if (order == ORDERBY_TURNOVER) {
                return compareLong(o1.getTurnover(), o2.getTurnover());
            }
            if (order == ORDERBY_PEROFMARKET) {
                return compareDouble(o1.getPerOfMarket(), o2.getPerOfMarket());
            }
            if (order == ORDERBY_LASTDAYTURNOVER) {
                return compareLong(o1.getLastDayTurnover(), o2.getLastDayTurnover());
            }
            if (order == ORDERBY_LASTDAYPEROFMARKET) {
                return compareDouble(o1.getLastDayPerOfMarket(), o2.getLastDayPerOfMarket());
            }
            if (order == ORDERBY_INDUSTRYNAME) {
                return compareNameEx(o1.getIndustryName(), o2.getIndustryName());
            }
            if (order == ORDERBY_INDUSTRYENNAME) {
                return compareName(o1.getIndustryENName(), o2.getIndustryENName());
            }

            if (order == ORDERBY_NUMOFSHHK) {
                return compareInt(o2.getNoOfShHK(), o1.getNoOfShHK());
            }
            return 0;
        }
    }

    public IndustryInfoComparator() {
    }

    public IndustryInfoComparator(int order, boolean isAsc) {
        this.order = order;
        setAsc(isAsc);
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public static void main(String[] args) {
        // System.out.print(Integer.parseInt("﻿0001"));
    }
}
