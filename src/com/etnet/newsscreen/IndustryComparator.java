package com.etnet.newsscreen;

import java.text.CollationKey;
import java.text.RuleBasedCollator;
import java.util.Comparator;

import com.etnet.storage.struct.newsstruct.IndustryCode;
import com.etnet.ui.ResManager;
import com.etnet.ui.toprank.bean.AbstractComparator;

/**
 * @classname : IndustryComparator.java
 * @author : chris
 * @version :
 * @data : 2010-9-10
 */
public class IndustryComparator extends AbstractComparator implements Comparator<IndustryCode> {

    java.text.RuleBasedCollator collator;
    int myLanguage = 0;

    public IndustryComparator(boolean asc, int myLanguage) {
        this.myLanguage = myLanguage;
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
        this.myLanguage = myLanguage;
        if (myLanguage == 2) {
            collator = (RuleBasedCollator) java.text.Collator.getInstance(java.util.Locale.TRADITIONAL_CHINESE);
        } else if (myLanguage == 1) {
            collator = (RuleBasedCollator) java.text.Collator.getInstance(java.util.Locale.SIMPLIFIED_CHINESE);
        } else {
            collator = (RuleBasedCollator) java.text.Collator.getInstance(java.util.Locale.ENGLISH);
        }
    }

    public int compare(IndustryCode o1, IndustryCode o2) {
        if (o1 == null || o2 == null) {
            return 0;
        } else {
            String tempInd1 = null;
            String tempInd2 = null;

            switch (myLanguage) {
            case ResManager.ENG:
                tempInd1 = o1.getEnName();
                tempInd2 = o2.getEnName();
                break;
            case ResManager.TC:
                tempInd1 = o1.getTcName();
                tempInd2 = o2.getTcName();
                break;
            case ResManager.SC:
                tempInd1 = o1.getScName();
                tempInd2 = o2.getScName();
                break;
            default:
                break;
            }

            if (myLanguage == ResManager.ENG) {
                return tempInd1.compareTo(tempInd2);
            } else {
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
            }

        }
    }

}
