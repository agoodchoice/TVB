package com.etnet.ui.futures.options.bean;

import java.util.Comparator;

import com.etnet.ui.toprank.bean.AbstractComparator;

public class OptionsComparator extends AbstractComparator implements Comparator<OptionsInfo> {

    public int compare(OptionsInfo o1, OptionsInfo o2) {
        if (o1 == null || o2 == null)
            return 0;
        return compareDouble(o1.getStrike(), o2.getStrike());
    }
}
