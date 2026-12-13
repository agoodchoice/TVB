package com.etnet.ui.broker.brokerlist.bean;

import java.text.CollationKey;
import java.text.Collator;
import java.text.RuleBasedCollator;

import com.etnet.ui.ResManager;

public class AbstractComparator {
    RuleBasedCollator collator;
    int lang = -1;

    public int comapareNameEx(String nameA, String nameB, int myLang) {
        if (nameA != null && !nameA.equals("") && nameB != null && !nameB.equals("")) {
            if (collator == null || lang != myLang) {
                if (myLang == ResManager.TC) {
                    collator = (RuleBasedCollator) Collator.getInstance(java.util.Locale.TRADITIONAL_CHINESE);
                } else if (myLang == ResManager.SC) {
                    collator = (RuleBasedCollator) Collator.getInstance(java.util.Locale.SIMPLIFIED_CHINESE);
                } else {
                    collator = (RuleBasedCollator) Collator.getInstance(java.util.Locale.ENGLISH);
                }
                lang = myLang;
            }
            CollationKey keyA = collator.getCollationKey(nameA);
            CollationKey keyB = collator.getCollationKey(nameB);
            return keyA.compareTo(keyB) * -ascNum;
        } else {
            if (nameA != null && !nameA.equals(""))
                return -1;
            if (nameB != null && !nameB.equals("")) {
                return 1;
            } else
                return 0;
        }
    }

    public int compareName(String nameA, String nameB) {
        if (nameA != null && !nameA.equals("") && nameB != null && !nameB.equals("")) {
            return nameA.compareTo(nameB) * -ascNum;
        } else {
            if (nameA != null && !nameA.equals(""))
                return -1;
            if (nameB != null && !nameB.equals("")) {
                return 1;
            } else
                return 0;
        }
    }

    public int compareCode(String o1, String o2) {
        if (o1 != null && o2 != null) {
            try {
                int code1 = Integer.parseInt(o1);
                int code2 = Integer.parseInt(o2);
                return (code1 - code2) * -ascNum;
            } catch (NumberFormatException ne) {
                return o1.compareTo(o2) * -ascNum;
            }
        } else {
            if (o1 != null)
                return -1;
            if (o2 != null) {
                return 1;
            } else
                return 0;
        }
    }

    public int compareInt(Integer i1, Integer i2) {
        if (i1 != null && i2 != null) {
            int i = i1 - i2;
            if (i > 0) {
                return ascNum;
            }
            if (i < 0) {
                return -ascNum;
            } else
                return 0;
        } else {
            if (i1 != null)
                return -1;
            if (i2 != null) {
                return 1;
            } else
                return 0;
        }
    }

    public int compareDouble(Double d1, Double d2) {
        if (d1 != null && d2 != null) {
            double d = d1 - d2;
            if (d > 0) {
                return -ascNum;
            }
            if (d < 0) {
                return ascNum;
            } else
                return 0;
        } else {
            if (d1 != null)
                return -1;
            if (d2 != null) {
                return 1;
            } else
                return 0;
        }
    }

    public int compareLong(Long l1, Long l2) {
        if (l1 != null && l2 != null) {
            long l = l1 - l2;
            if (l > 0)
                return -ascNum;
            if (l < 0)
                return ascNum;
            else
                return 0;
        } else {
            if (l1 != null)
                return -1;
            if (l2 != null) {
                return 1;
            } else
                return 0;
        }
    }

    boolean isAsc = false;

    public boolean isAsc() {
        return isAsc;
    }

    public int ascNum;

    public void setAsc(boolean isAsc) {
        this.isAsc = isAsc;
        if (isAsc)
            ascNum = -1;
        else
            ascNum = 1;
    }
}
