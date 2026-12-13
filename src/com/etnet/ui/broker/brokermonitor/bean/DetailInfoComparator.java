package com.etnet.ui.broker.brokermonitor.bean;

import java.util.Comparator;

public class DetailInfoComparator implements Comparator<DetailInfo> {

    public DetailInfoComparator() {
    }

    public int compare(DetailInfo o1, DetailInfo o2) {

        if (o1 == null || o2 == null) {
            return 0;
        }
        String code1 = o1.code;
        String code2 = o2.code;
        // int spread1 = o1.spread;
        // int spread2 = o2.spread;
        if (code1.equals(code2)) {
            return 0;
        } else if (Integer.valueOf(code1) > Integer.valueOf(code2)) {
            return 1;
        } else {
            return -1;
        }
    }
}
