package com.etnet.ui.singlequote.bean;

import java.text.Collator;
import java.text.RuleBasedCollator;
import java.util.Comparator;

import com.etnet.ui.ResManager;
import com.etnet.ui.toprank.bean.AbstractComparator;

public class SecurityInfoComparator extends AbstractComparator implements Comparator<SecurityInfo> {

    int order;
    public static final int ORDERBY_CODE = 0;
    public static final int ORDERBY_SCNAME = 1;
    public static final int ORDERBY_ENNAME = 2;
    public static final int ORDERBY_INDUSTRY = 3;
    public static final int ORDERBY_ENNAMENOSPACE = 4;
    public static final int ORDERBY_CHNAME_AFTERHIGHLIGHT = 5;
    public static final int ORDERBY_ENNAME_AFTERHIGHLIGHT = 6;

    // Map<String, StockInfo> allSecMap = StaticDataController.getStockInfoMap();

    public SecurityInfoComparator(int order, boolean asc) {
        this.setOrder(order);
        this.setAsc(asc);
        // this.SetMap(true);
    }

    public SecurityInfoComparator(int order, boolean asc, boolean isHSec) {
        this.setOrder(order);
        this.setAsc(asc);
        this.setAllSecMap(isHSec);
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public int compare(SecurityInfo o1, SecurityInfo o2) {
        if (o1 == null || o2 == null) {
            return 0;
        } else {
            switch (getOrder()) {
            case ORDERBY_CODE:
                return compareCode(o1.getCode(), o2.getCode());
            case ORDERBY_ENNAME:
                return compareName(o1.getSecEngName(), o2.getSecEngName());
            case ORDERBY_SCNAME:
                // return compareNameEx(o1.getSecChiName(), o2.getSecChiName());
                // Edit by Stephen
                if (ResManager.getLanguage() == ResManager.ENG) {
                    setLang(ResManager.ENG);
                    setCollator((RuleBasedCollator) Collator.getInstance(java.util.Locale.TRADITIONAL_CHINESE));
                    return compareNameEx(o1.getSecChiName(), o2.getSecChiName());
                } else {
                    return compareNameEx(o1.getSecChiName(), o2.getSecChiName());
                }
            case ORDERBY_INDUSTRY:
                return compareNameEx(o1.getIndustryName(), o2.getIndustryName());
            case ORDERBY_ENNAMENOSPACE:
                return compareNameNoSpace(o1.getSecEngName(), o2.getSecEngName());
            case ORDERBY_CHNAME_AFTERHIGHLIGHT:
                return compareChNameEx(o1, o2);
            case ORDERBY_ENNAME_AFTERHIGHLIGHT:
                return compareEnName(o1, o2);
            }
        }
        return 0;
    }

}
