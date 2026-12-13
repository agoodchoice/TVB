/**
 * 
 */
package com.etnet.utilities;

import java.text.CollationKey;
import java.text.RuleBasedCollator;
import java.util.Comparator;

/**
 * @author henry
 */
public class CharSort implements Comparator {
    java.text.RuleBasedCollator collator;

    public CharSort(int myLanguage) {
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

    public String[] doSort(String[] str) {
        String sortedString[] = new String[str.length];
        java.text.CollationKey[] keys = new java.text.CollationKey[str.length];
        for (int i = 0; i < keys.length; i++) {
            keys[i] = collator.getCollationKey(str[i]);
        }
        java.util.Arrays.sort(keys);
        // BufferedWriter bw=new BufferedWriter(new OutputStreamWriter(new FileOutputStream("cjk.txt"),"UTF8"));
        for (int i = 0; i < keys.length; i++) {
            // bw.write(keys[i].getSourceString()+"\r\n");
            sortedString[i] = keys[i].getSourceString();
        }
        // bw.close();
        return sortedString;
    }

    /*
     * (non-Javadoc)
     * @see java.util.Comparator#compare(java.lang.Object, java.lang.Object)
     */
    public int compare(Object c1, Object c2) throws IllegalArgumentException {
        if ((c1 instanceof CollationKey) && (c2 instanceof CollationKey)) {
            return collator.compare(((CollationKey) c1).getSourceString(), ((CollationKey) c2).getSourceString());
        } else
            throw new IllegalArgumentException();
    }

    public boolean equals(Object c1, Object c2) {
        if (this.compare(c1, c2) == 0)
            return true;
        else
            return false;
    }
}
