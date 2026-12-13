package com.etnet.ui.broker.brokerlist.bean;

import java.text.RuleBasedCollator;
import java.util.Comparator;

import com.etnet.ui.ResManager;

public class BrokerInfoComparator extends AbstractComparator implements Comparator<BrokerInfo> {
    java.text.RuleBasedCollator collator;
    java.text.CollationKey key1 = null;
    java.text.CollationKey key2 = null;

    int order;

    public BrokerInfoComparator(int order, boolean asc) {
        this.setOrder(order);
        this.setAsc(asc);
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

    public int compare(BrokerInfo o1, BrokerInfo o2) {
        if (o1 == null || o2 == null) {
            return 0;
        } else {
            if (getOrder() == BrokerInfo.ORDERBY_CODE) {
                return compareCode(o1.getCode(), o2.getCode());
            }
            if (getOrder() == BrokerInfo.ORDERBY_ENGNAME) {
                setLang(0);
                // key1 = collator.getCollationKey(o1.getEngName());
                // key2 = collator.getCollationKey(o2.getEngName());
                return comapareNameEx(o1.getEngName(), o2.getEngName(), 0);
            }
            if (getOrder() == BrokerInfo.ORDERBY_CHINAME) {
                setLang(ResManager.getLanguage());
                // key1 = collator.getCollationKey(o1.getChiName());
                // key2 = collator.getCollationKey(o2.getChiName());
                if (ResManager.getLanguage() == ResManager.SC) {
                    return comapareNameEx(o1.getScName(), o2.getScName(), ResManager.getLanguage());
                } else {
                    return comapareNameEx(o1.getChiName(), o2.getChiName(), ResManager.getLanguage());
                }
            }
            /*
             * if (getOrder() == BrokerInfo.ORDERBY_REGION) { return compareInt(o1.getRegion(), o2.getRegion()); } if
             * (getOrder() == BrokerInfo.ORDERBY_SCNAME) { return compareName(o1.getScName(), o2.getScName()); }
             */
        }
        return 0;
    }
}
