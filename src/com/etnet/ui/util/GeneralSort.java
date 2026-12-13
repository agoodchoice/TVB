package com.etnet.ui.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.etnet.ui.toprank.bean.AbstractComparator;

public class GeneralSort {

    public int minChangedIndex = 0;
    public int maxChangedIndex = 0;
    public boolean isChangedIndex = false;

    // Straight insert sort, I think this one is most effective one, when the list is on basic order, say only one
    // element is out of order.
    public <T> void sort(List<T> list, Comparator<? super T> comp) {
        minChangedIndex = list.size();
        maxChangedIndex = 0;
        isChangedIndex = false;

        // System.err.println("=============GeneralSort is called!=====================");
        for (int i = 1; i < list.size(); i++) {

            for (int j = i; j > 0; j--)// natural order
            {
                T pre = list.get(j - 1);
                T cur = list.get(j);
                // System.out.println("pre=" + pre +"\tcur=" + cur);
                int Ret = comp.compare(pre, cur);
                if (Ret > 0) {
                    // System.out.println("I ==" + i + ",J==" + j );//+ "   Sorted   Data =" + list);
                    // System.out.println(list);
                    Collections.swap(list, j - 1, j);
                    // System.out.println(list);

                    if (minChangedIndex > j - 1) {
                        minChangedIndex = j - 1;
                    }

                    if (maxChangedIndex < j) {
                        maxChangedIndex = j;
                    }

                    isChangedIndex = true;
                }
            }

        }

        return;
    }

    /**
     * @param args
     */
    public static void main(String[] args) {

        IntegerComparator comp = new IntegerComparator();
        // int Ret1 = comp.compare(100, 0);
        // int Ret2 = comp.compare(100, 101);
        //        
        // System.err.println("Ret1=" + Ret1 +"\tRet2=" + Ret2 );
        //        
        //        
        // if(1==1) return;

        ArrayList<Integer> list = new ArrayList<Integer>(10);
        for (int i = 0; i < 9; i++) {

            list.add(i + 100);
            // list.add(i+10);
            // list.add(i);

        }

        // System.out.println("Original Data =" + list);

        // StockInfoComparator comparator = new StockInfoComparator();

        GeneralSort generalSort = new GeneralSort();
        generalSort.sort(list, new IntegerComparator());

        // System.out.println("Sorted   Data =" + list);
        // System.out.println("Data Size=" + list.size());

        // System.out.println("minChangedIndex =" + generalSort.minChangedIndex);

        // System.out.println("maxChangedIndex =" + generalSort.maxChangedIndex);
    }

    static class IntegerComparator extends AbstractComparator implements Comparator<Integer> {

        public int compare(Integer obj1, Integer obj2) {

            return obj1.compareTo(obj2);
        }

    }

}
