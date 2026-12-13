package com.etnet.storage.struct.fieldstruct;

import java.util.ArrayList;

public class VcmTriggePeriodList {
//    VcmTriggePeriodStruct moringIndicator = new VcmTriggePeriodStruct();
//    VcmTriggePeriodStruct afternoonIndicator =  new VcmTriggePeriodStruct();
    ArrayList<VcmTriggePeriodStruct> list = new ArrayList<VcmTriggePeriodStruct>();
    public void addOneRecord(VcmTriggePeriodStruct oneRecord){
        list.add(oneRecord);
    }
    
    public String toString(){
        return list.toString();
    }
}
