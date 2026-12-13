package com.etnet.storage.structformatter;

import java.text.SimpleDateFormat;
import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.DividendListStruct;
import com.etnet.storage.struct.fieldstruct.DividendStruct;
import com.etnet.ui.ResManager;
import com.etnet.utilities.StringUtil;

public class AllDividendFormatter extends FieldFormatter {
    private static AllDividendFormatter formatter;
    private IQStorageController iqStorageController;
    
    public static AllDividendFormatter getInstance() {
        if (formatter == null) {
            formatter = new AllDividendFormatter();
        }
        return formatter;
    }

    private AllDividendFormatter() {
    }

    public String getField() {
        return field;
    }

    public Object formatList(List<String> value) {
        return null;
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }
    
    public Object formatString(String value) {
        DividendListStruct structs = new DividendListStruct();
        SimpleDateFormat desDateFormat = new SimpleDateFormat("dd/MM/yyyy");
        SimpleDateFormat srcDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
        String nonDataStr = ResManager.getText("SingleQuoteScreen.NonData");
        // System.err.println("***--" + this.code  +"\t fid=" + this.field  +  "\t value=" + value);
        
        if (value != null) {
            String[] records = value.split("\\|");
            if (records != null && records.length > 0) {
                try {
                    for (String record : records) {
                        String[] fields = StringUtil.buildCsvArray(record);
                        if (fields != null && fields.length == 7) {
                            DividendStruct struct = new DividendStruct();
                            if(fields[0] != null &&  fields[0].length() >0){
	                            String exdate = desDateFormat.format(srcDateFormat.parse(fields[0]));
	                            struct.setExDate(exdate);
                            }else {
                            	struct.setExDate(nonDataStr);
                            }
                            
                            // System.err.println("--------exdate=" + exdate); 
                            
                            if(fields[1] != null &&  fields[1].length() >0) {
                            	struct.setBookClosedFromDate(desDateFormat.format(srcDateFormat.parse(fields[1])));
                            }else {
                            	struct.setBookClosedFromDate(nonDataStr);
                            }
                            
                            if(fields[2] != null &&  fields[2].length() >0) {
                            	struct.setBookClosedToDate(" - " + desDateFormat.format(srcDateFormat.parse(fields[2])));
                            }else {
                            	struct.setBookClosedToDate("");
                            }
                            
                            if(fields[3] != null &&  fields[3].length() >0) {
	                            String paydate = desDateFormat.format(srcDateFormat.parse(fields[3]));
	                            struct.setPayableDate(paydate);
                            }else {
                            	struct.setPayableDate(nonDataStr);
                            }
                            
                            struct.setTcParticular(fields[4]);
                            struct.setScParticular(fields[5]);
                            struct.setEnParticular(fields[6]);
                            structs.add(struct);
                        }
                    }
                } catch (Exception e) {
                	System.err.println("there is something wrong with parse DividendAnnouncement, value=" + value);
                   // LogUtils.log.error(this, "there is something wrong with parse DividendAnnouncement, value=" + value);
                }
            }
        }
        
        // SVStorageController.getSVStorage(code).getFieldValueMap().put(field, structs);
        this.iqStorageController.getIQStorage(code).getFieldValueMap().put(field, structs);
        return structs;
    }
}
