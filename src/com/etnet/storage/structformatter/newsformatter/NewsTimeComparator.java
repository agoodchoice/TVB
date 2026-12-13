package com.etnet.storage.structformatter.newsformatter;

import java.util.Comparator;

import com.etnet.storage.struct.newsstruct.NewsInfo;

/**
 * @classname : NewsTimeComparator.java
 * @author : chris
 * @version :
 * @data : 2010-6-4
 */
public class NewsTimeComparator implements Comparator {
    boolean isASC = true;

    public NewsTimeComparator(boolean isASC) {
        this.isASC = isASC;
    }

    public boolean equals(Object o) {
        return o == this;
    }

    public int compare(Object o1, Object o2) {
        if (o1 == null || o2 == null) {
            return 0;
        }
        int idDef = sign(((NewsInfo) o1).getId(), ((NewsInfo) o2).getId());
        int timeDef = sign(((NewsInfo) o1).getNewsTimeL(), ((NewsInfo) o2).getNewsTimeL());
        int def = timeDef * 10 + idDef;
        // lazy comparsion, may produce bugs Mar 2003
        return isASC ? def : -def;
    }

    private int sign(long a, long b) {
        return a == b ? 0 : (a > b ? 1 : -1);
    }
}
