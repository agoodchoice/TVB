package com.etnet.storage.struct.sortedstruct;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.etnet.ui.monitorlist.bean.Info;

public class SortComparator implements Comparator<SortedStruct> {

    private SortOrder sortOrder;
    private static long sortTimes =0;
    public SortComparator(SortOrder sortOrder) {
        this.sortOrder = sortOrder;
    }

    public static void main(String[] args) {// ResManager.getFieldID("code") ResManager.getFieldID("issuerNameTChi")
    	//SortFieldInfo info0 = new SortFieldInfo("504", "A");
    	SortFieldInfo info1 = new SortFieldInfo("504", "A");
        SortFieldInfo info2 = new SortFieldInfo("37", "D");
        SortFieldInfo info3 = new SortFieldInfo("25", "D");
        
        SortOrder sortOrder = new SortOrder();
        sortOrder.addOrder(info1);
        sortOrder.addOrder(info2);
        sortOrder.addOrder(info3);
        SortComparator sortComparator = new SortComparator(sortOrder);

        
        WarrantInfo sortedStruct1 = new WarrantInfo();
        WarrantInfo sortedStruct2 = new WarrantInfo();
        WarrantInfo sortedStruct3 = new WarrantInfo();
        WarrantInfo sortedStruct4 = new WarrantInfo();

        Info Info1= new Info();
        Info Info2= new Info();
        
        Info1.setCode("47314");
        Info2.setCode("12429");
        
        Info1.setInoutofRange("Y");
        //Info2.setInoutofRange(null);
        
        //Info1.setTurnover(null);
        //Info2.setTurnover(null);
        
        List<Info> list = new ArrayList<Info>();
        list.add(Info1);
        list.add(Info2);
        
//        list.add(sortedStruct3);
//        list.add(sortedStruct4);


        
        
        
//        sortedStruct1.setCode("00022");
//        sortedStruct2.setCode(null);
//        sortedStruct3.setCode("21796");
//        sortedStruct4.setCode("18409");
//
//        sortedStruct1.setTurnover(18409L);
//        sortedStruct2.setTurnover(22L);
//        sortedStruct3.setTurnover(null);
//        sortedStruct4.setTurnover(22L);
        
        
        
//        List<WarrantInfo> list = new ArrayList<WarrantInfo>();
//        list.add(sortedStruct1);
//        list.add(sortedStruct2);
//        list.add(sortedStruct3);
//        list.add(sortedStruct4);

        Info info = null;
        System.err.println("---> before sort:");
        for (int i = 0; i < list.size(); i++) {
            info = list.get(i);
            System.err.print(info + ", ");
        }
        System.err.println();
        Collections.sort(list, sortComparator);
        System.err.println("---> after sort:");
        for (int i = 0; i < list.size(); i++) {
            info = list.get(i);
            System.err.print(info + ", ");
        }
        System.err.println();

    }
//Returns a negative integer, zero, or a positive integer as the first argument is 
//       less than, equal to, or greater than the second.
    
    public int compare(SortedStruct o, SortedStruct target) {
        // if(1==1)
        // {
        // return 0;
        // }

        if (sortOrder == null) {
            System.err.println("Sort order not found !");
        }

        int orderCtr = 0;
        int result = 0;
        SortFieldInfo sortInfo = null;
        while (sortOrder != null && sortOrder.size() > orderCtr & result == 0) {
            sortInfo = sortOrder.get(orderCtr);
            String fid = sortInfo.getFieldID();
            MyComparable value1 = o.getData(fid);
            MyComparable value2 = target.getData(fid);

            if (value1 == null && value2 == null)
                result = 0;

            if (value1 == null)
                return 1;

            if (value2 == null)
                return -1;

            result = value1.compareTo(value2, sortInfo.getOrder());

            // if (sortInfo.getOrder().equals("A"))
            // { // ascending
            // if (value1 == null )
            // return -1;
            // if (value2 == null)
            // return 1;
            // result = value1.compareTo(value2);
            // }
            // else
            // {
            // if (value1 == null)
            // return 1;
            // if (value2 == null)
            // return -1;
            // result = value2.compareTo(value1);
            // }

            orderCtr++;
        }

        if (result != 0) {
            hasSorted = true;
        }

        return result;
    }

    boolean hasSorted = false;

    public boolean isHasSorted() {
        return hasSorted;
    }

    public void setHasSorted(boolean hasSorted) {
        this.hasSorted = hasSorted;
    }

    public SortOrder getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(SortOrder sortOrder) {
        this.sortOrder = sortOrder;

    }
}
