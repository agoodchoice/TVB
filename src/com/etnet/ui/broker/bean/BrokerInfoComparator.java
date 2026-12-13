package com.etnet.ui.broker.bean;

import java.text.Collator;
import java.text.RuleBasedCollator;
import java.util.Comparator;

import com.etnet.storage.staticdata.BrokerSrchStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.toprank.bean.AbstractComparator;

public class BrokerInfoComparator extends AbstractComparator implements Comparator<BrokerSrchStruct> {

    int order;

    public static final int ORDERBY_CODE = 0;
    public static final int ORDERBY_SCNAME = 1;
    public static final int ORDERBY_ENNAME = 2;
    public static final int ORDERBY_INDUSTRY = 3;
    public static final int ORDERBY_CHNAME_AFTERHIGHLIGHT = 4;
    public static final int ORDERBY_ENNAME_AFTERHIGHLIGHT = 5;

    public BrokerInfoComparator(int order, boolean asc) {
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
            case ORDERBY_CODE:
                return compareCode(o1.getCode(), o2.getCode());
            case ORDERBY_ENNAME:
                return compareName(o1.getBrokerEngName(), o2.getBrokerEngName());
            case ORDERBY_SCNAME:
                // return compareNameEx(o1.getSecChiName(), o2.getSecChiName());
                // Edit by Stephen
                if (ResManager.getLanguage() == ResManager.ENG) {
                    setLang(ResManager.ENG);
                    setCollator((RuleBasedCollator) Collator.getInstance(java.util.Locale.TRADITIONAL_CHINESE));
                    return compareNameEx(o1.getBrokerName(), o2.getBrokerName());
                } else {
                    return compareNameEx(o1.getBrokerName(), o2.getBrokerName());
                }
            case ORDERBY_CHNAME_AFTERHIGHLIGHT:
                return compareChNameEx(o1, o2);
            case ORDERBY_ENNAME_AFTERHIGHLIGHT:
                return compareEnName(o1, o2);
            }
        }
        return 0;
    }

    public int compareChNameEx(BrokerSrchStruct o1, BrokerSrchStruct o2) {
        int index1 = o1.getChHighLightEndPos();
        int index2 = o2.getChHighLightEndPos();
        if (index1 == -1) {
            index1 = o1.getSingleChPos()[o1.getSingleChPos().length - 1] + 1;
        }
        if (index2 == -1) {
            index2 = o2.getSingleChPos()[o2.getSingleChPos().length - 1] + 1;
        }
        String nameA = o1.getBrokerChiName().substring(index1);
        String nameB = o2.getBrokerChiName().substring(index2);
        if (nameA != null && nameB != null) {
            if (collator == null || lang != ResManager.getLanguage()) {
                if (ResManager.getLanguage() == ResManager.TC) {
                    collator = (RuleBasedCollator) Collator.getInstance(java.util.Locale.TRADITIONAL_CHINESE);
                } else if (ResManager.getLanguage() == ResManager.SC) {
                    collator = (RuleBasedCollator) Collator.getInstance(java.util.Locale.SIMPLIFIED_CHINESE);
                } else {
                    collator = (RuleBasedCollator) Collator.getInstance(java.util.Locale.TRADITIONAL_CHINESE);
                }
                lang = ResManager.getLanguage();
            }
            if (collator.compare(nameA, nameB) == 0) {
                return collator.compare(o1.getBrokerChiName(), o2.getBrokerChiName()) * -ascNum;
            } else {
                return collator.compare(nameA, nameB) * -ascNum;
            }
        } else {
            return 0;
        }
    }

    public int compareEnName(BrokerSrchStruct o1, BrokerSrchStruct o2) {
        int index1 = o1.getEnHighLightEndPos();
        int index2 = o2.getEnHighLightEndPos();
        String nameA = o1.getBrokerEngName().substring(index1);
        String nameB = o2.getBrokerEngName().substring(index2);
        if (nameA != null && nameB != null) {
            if (nameA.compareTo(nameB) == 0) {
                return o1.getBrokerEngName().compareTo(o2.getBrokerEngName()) * -ascNum;
            } else {
                return nameA.compareTo(nameB) * -ascNum;
            }
        } else {
            return 0;
        }
    }
}
