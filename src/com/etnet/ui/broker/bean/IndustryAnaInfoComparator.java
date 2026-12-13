package com.etnet.ui.broker.bean;

import java.text.CollationKey;
import java.text.RuleBasedCollator;
import java.util.Comparator;

import com.etnet.ui.toprank.bean.AbstractComparator;

public class IndustryAnaInfoComparator extends AbstractComparator implements Comparator<IndustryAnaInfo> {

    int order;
    java.text.RuleBasedCollator collator;

    public IndustryAnaInfoComparator(int order, boolean asc, int myLanguage) {
        this.setOrder(order);
        this.setAsc(asc);
        if (myLanguage == 2) {
            collator = (RuleBasedCollator) java.text.Collator.getInstance(java.util.Locale.TRADITIONAL_CHINESE);
        } else if (myLanguage == 1) {
            collator = (RuleBasedCollator) java.text.Collator.getInstance(java.util.Locale.SIMPLIFIED_CHINESE); // SIMPLIFIED_CHINESE
        } else {
            collator = (RuleBasedCollator) java.text.Collator.getInstance(java.util.Locale.ENGLISH);
        }
    }

    public void setLang(int myLanguage) {
        if (myLanguage == 2) {
            collator = (RuleBasedCollator) java.text.Collator.getInstance(java.util.Locale.TRADITIONAL_CHINESE);
        } else if (myLanguage == 1) {
            collator = (RuleBasedCollator) java.text.Collator.getInstance(java.util.Locale.SIMPLIFIED_CHINESE);
        } else {
            collator = (RuleBasedCollator) java.text.Collator.getInstance(java.util.Locale.ENGLISH);
        }
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public int compare(IndustryAnaInfo o1, IndustryAnaInfo o2) {
        if (o1 == null || o2 == null) {
            return 0;
        } else {
            if (order == IndustryAnaInfo.ORDERBY_INDUSTRYAB) {
                String tempInd1 = o1.getIndustryName();
                String tempInd2 = o2.getIndustryName();

                // return compareCode(o1.getIndustryAB(), o2.getIndustryAB());
                // return compareName(o1.getIndustryName(), o2.getIndustryName());
                if (tempInd1 != null && !tempInd1.equals("") && tempInd2 != null && !tempInd2.equals("")) {
                    // return nameA.compareTo(nameB) * -ascNum;
                    java.text.CollationKey tempKey1 = collator.getCollationKey(tempInd1);
                    java.text.CollationKey tempKey2 = collator.getCollationKey(tempInd2);
                    return (collator.compare(((CollationKey) tempKey1).getSourceString(), ((CollationKey) tempKey2)
                            .getSourceString()))
                            * -ascNum;
                } else {
                    if (tempInd1 != null && !tempInd1.equals(""))
                        return -1;
                    if (tempInd2 != null && !tempInd2.equals("")) {
                        return 1;
                    } else
                        return 0;
                }
            } else if (order == IndustryAnaInfo.ORDERBY_FUNDINFLOW) {
                return compareDouble(o1.getFundInflow(), o2.getFundInflow());
            } else if (order == IndustryAnaInfo.ORDERBY_TURNOVER) {
                return compareDouble(o1.getTurnover(), o2.getTurnover());
            } else if (order == IndustryAnaInfo.ORDERBY_FIVEDAYAVGTURNOVER) {
                return compareDouble(o1.getFiveDayAvgTurnover(), o2.getFiveDayAvgTurnover());
            }
        }
        return 0;
    }

}
