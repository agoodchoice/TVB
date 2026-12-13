package com.etnet.newsscreen;

import java.text.CollationKey;
import java.text.RuleBasedCollator;
import java.util.Comparator;

/**
 * @classname : TCComparator.java
 * @author : chris
 * @version :
 * @data : 2010-9-25
 */
public class TCComparator implements Comparator<String> {

    RuleBasedCollator collator = (RuleBasedCollator) java.text.Collator
            .getInstance(java.util.Locale.TRADITIONAL_CHINESE);

    public int compare(String o1, String o2) {
        if (o1 == null || o2 == null) {
            return 0;
        } else {
            {
                if (o1 != null && !o1.equals("") && o2 != null && !o2.equals("")) {
                    // return nameA.compareTo(nameB) * -ascNum;
                    java.text.CollationKey tempKey1 = collator.getCollationKey(o1);
                    java.text.CollationKey tempKey2 = collator.getCollationKey(o2);
                    return (collator.compare(((CollationKey) tempKey1).getSourceString(), ((CollationKey) tempKey2)
                            .getSourceString()));
                } else {
                    if (o1 != null && !o1.equals(""))
                        return -1;
                    if (o2 != null && !o2.equals("")) {
                        return 1;
                    } else
                        return 0;
                }
            }

        }
    }

}
