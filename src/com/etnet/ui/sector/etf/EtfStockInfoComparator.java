package com.etnet.ui.sector.etf;

import java.util.Comparator;

import com.etnet.ui.sector.bean.EtfStockInfo;
import com.etnet.ui.toprank.bean.AbstractComparator;

public class EtfStockInfoComparator extends AbstractComparator implements Comparator<EtfStockInfo> {
    public int order = 0;
    public static final int ORDERBY_CODE = 0;
    public static final int ORDERBY_NAME = 1;
    public static final int ORDERBY_NOMINAL = 2;
    public static final int ORDERBY_STOCKCHANGE = 3;
    public static final int ORDERBY_STOCKCHANGEPERCENT = 4;

    public static final int ORDERBY_NAV = 5;
    public static final int ORDERBY_PREM = 6;
    public static final int ORDERBY_UNDERLYASSET = 7;
    public static final int ORDERBY_ASSET = 8;

    public int compare(EtfStockInfo o1, EtfStockInfo o2) {
        if (o1 == null || o2 == null) {
            return 0;
        } else {
            if (order == ORDERBY_CODE) {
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
            if (order == ORDERBY_NAV) {
                int compareRet = compareDouble(o1.getNav(), o2.getNav());
                if (compareRet == 0)
                    return compareCode(o1.getCode(), o2.getCode());
                else
                    return compareRet;
            }
            if (order == ORDERBY_PREM) {
                int compareRet = compareDouble(o1.getPrem(), o2.getPrem());
                if (compareRet == 0)
                    return compareCode(o1.getCode(), o2.getCode());
                else
                    return compareRet;
            }
            if (order == ORDERBY_UNDERLYASSET) {
                int compareRet = compareNameEx(o1.getUnderlyAssetName(), o2.getUnderlyAssetName());
                if (compareRet == 0)
                    return compareCode(o1.getCode(), o2.getCode());
                else
                    return compareRet;
            }
            if (order == ORDERBY_ASSET) {
                int compareRet = compareNameEx(o1.getAssetName(), o2.getAssetName());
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
            return 0;
        }
    }

    public EtfStockInfoComparator() {
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

}
