package com.etnet.ui.translog;

import java.util.Comparator;

import com.etnet.ui.toprank.bean.AbstractComparator;

public class CodeComparator extends AbstractComparator implements Comparator<String> {

    public int compare(String o1, String o2) {
        if (o1 == o2) {
            return 0;
        } else {
            try {
                int code1 = Integer.parseInt(o1);
                int code2 = Integer.parseInt(o2);
                return code1 - code2;
            } catch (NumberFormatException ne) {
                if (o1 != null) {
                    return o1.compareTo(o2);
                } else
                    return -1;
            }
        }
    }

    public static void main(String[] args) {
        CodeComparator c = new CodeComparator();
        // System.out.println(c.compare("a", "b"));
    }
}
