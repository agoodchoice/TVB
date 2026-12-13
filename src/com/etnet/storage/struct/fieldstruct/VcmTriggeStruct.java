package com.etnet.storage.struct.fieldstruct;


import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public class VcmTriggeStruct {
    
    VcmTriggePeriodStruct moringIndicator = new VcmTriggePeriodStruct();
    VcmTriggePeriodStruct afternoonIndicator =  new VcmTriggePeriodStruct();
    VcmTriggePeriodStruct lastRecord = new VcmTriggePeriodStruct();
    TreeMap<Long, VcmTriggePeriodStruct> map = new TreeMap<Long, VcmTriggePeriodStruct>();
    boolean  isVCMIndicator= false; 
    
//    VcmTriggePeriodStruct moringIndicator = new VcmTriggePeriodStruct();
//    VcmTriggePeriodStruct afternoonIndicator =  new VcmTriggePeriodStruct();
    
    public void clear() {
    	map.clear();
    }
    
    public int size() {
    	return map.size();
    }
    
    public boolean isVCMIndicator(){
    	return isVCMIndicator;
    }
    

    public VcmTriggePeriodStruct getStruct(int index) {
    	List<VcmTriggePeriodStruct> list = getRecords();
    	VcmTriggePeriodStruct retVal = null;
    	if(index < list.size()){
    		retVal = list.get(index);
    	}
    	
    	return retVal;
    }
    
    
    public List<VcmTriggePeriodStruct> getRecords(){
    	return  new ArrayList<VcmTriggePeriodStruct>(map.values());    
    }

    public VcmTriggePeriodStruct getlastRecord(){
    	return lastRecord;
    }
    
    public void insertOneRecord(VcmTriggePeriodStruct info) {
        map.put(info.getSeqNo(), info);
        
        lastRecord =map.get(map.lastKey());
        if(lastRecord != null) {
        	isVCMIndicator = lastRecord.isIndicator();
        } else {
        	isVCMIndicator = false;
        }
    }
    
    public VcmTriggePeriodStruct getMoringIndicator() {
        return moringIndicator;
    }

    public void setMoringIndicator(VcmTriggePeriodStruct moringIndicator) {
        this.moringIndicator = moringIndicator;
    }

    public VcmTriggePeriodStruct getAfternoonIndicator() {
        return afternoonIndicator;
    }

    public void setAfternoonIndicator(VcmTriggePeriodStruct afternoonIndicator) {
        this.afternoonIndicator = afternoonIndicator;
    }
    
    public String toString(){
        return moringIndicator +"\n" +afternoonIndicator;
    }
    
}

