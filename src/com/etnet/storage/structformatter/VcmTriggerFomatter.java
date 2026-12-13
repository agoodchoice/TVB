package com.etnet.storage.structformatter;

import java.util.List;
import java.util.Map;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.VcmTriggePeriodStruct;
import com.etnet.storage.struct.fieldstruct.VcmTriggeStruct;

public class VcmTriggerFomatter extends FieldFormatter {

    IQStorageController iqStorageController;
    private static final String INDICATOR_ON = "1";

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }
    
    
    private static VcmTriggerFomatter fomatter = new VcmTriggerFomatter() ;

    public static VcmTriggerFomatter getInstance() {
        if (fomatter == null) {
            fomatter = new VcmTriggerFomatter();
        }
        return fomatter;
    }
    
    public static void main(String[] args) {
        // TODO Auto-generated method stub

    }

    private static String formatPrice(String price, int decimalNumber){

         if(price != null && price.length() > 0){
             int dotIndex = price.lastIndexOf('.');
             if(dotIndex < 0){
                 price += ".";
                 dotIndex = price.lastIndexOf('.');
             }
             
             int length  = price.length();
             int howManyZenoShouldAdd = length-dotIndex - 1;
             for(int i = 0; i < decimalNumber - howManyZenoShouldAdd; i++){
                 price += "0"; 
             }
         }
         
         return price;
    }

    public static void parseOneRecord(VcmTriggePeriodStruct struct, String record){
        String[] values = record.split("\\|");

        if(values.length >= 6){
        	// Long.parseLong(seqNo)
            struct.setSeqNo( Long.parseLong(values[0]));
            
            String startTime = values[1];
            struct.setStartTime(startTime);
            
            struct.setEndTime(values[2]);
            
            struct.setRefPrice(formatPrice(values[3],3));  
            struct.setLowPrice(formatPrice(values[4],3)); 
            struct.setUpperPrice(formatPrice(values[5],3));
            
            struct.setIndicator(INDICATOR_ON.equalsIgnoreCase(values[6]));
            struct.setValid(true);
        }
    }
    
    private static void handleOneRecord(VcmTriggeStruct struct, String stringValue){
        VcmTriggePeriodStruct newInfo  = new VcmTriggePeriodStruct();
        parseOneRecord(newInfo,stringValue);
        struct.insertOneRecord(newInfo);  //insert into map
        
        String startTime  = newInfo.getStartTime();
        VcmTriggePeriodStruct prevInfo =  struct.getMoringIndicator();

        boolean isMoringRecord  = true;
        String shortStartTime = startTime.replace(":", "");
        if(shortStartTime.compareTo(StaticDataController.getStockDefCutoff()) >0){
        	isMoringRecord = false;
        	prevInfo =  struct.getAfternoonIndicator();
        }
    	newInfo.setMoringRecordIndicator(isMoringRecord);
    	
    	if(newInfo.compareTo(prevInfo) >= 0 ){
    		if(isMoringRecord){
    			struct.setMoringIndicator(newInfo);
    		}else{
    			struct.setAfternoonIndicator(newInfo);
    		}
    	}
    	
    }
    /** Format the data from SS */
    public  Object formatString(String value){
        
    
        Map<String, Object> cache = iqStorageController.getIQStorage(code).getFieldValueMap();
        
        VcmTriggeStruct struct = null;
        Object obj = cache.get(field);
        if(obj != null && (obj instanceof VcmTriggeStruct)){
            struct = (VcmTriggeStruct)obj;
        }else{
            struct = new VcmTriggeStruct();
        }
        //1|11:02:13|11:36:57|123.5|98.865|3333.456|1
        //#2|11:02:13|11:36:57|123.5|98.865|3333.456|1
        //VcmIndicatorStruct struct = new VcmIndicatorStruct();
        if(value != null){
            String[] oneRecord = value.split("#");
            for(int i=0; i<oneRecord.length; i++){
                handleOneRecord(struct,oneRecord[i]);
            }
            
            cache.put(field, struct);
            

        }
        
        return struct;
    }

    /** Format the data from HS */
    public Object formatList(List<String> value){
        return null;
    }

    public String getField() {
        // TODO Auto-generated method stub
        return null;
    }

}
