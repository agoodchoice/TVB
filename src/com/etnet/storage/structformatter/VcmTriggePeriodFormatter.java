package com.etnet.storage.structformatter;

import java.util.List;
import java.util.Map;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.VcmTriggePeriodList;
import com.etnet.storage.struct.fieldstruct.VcmTriggePeriodStruct;

public class VcmTriggePeriodFormatter extends FieldFormatter {

    IQStorageController iqStorageController;
    private static final String INDICATOR_ON = "1";

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    private static VcmTriggePeriodFormatter fomatter = new VcmTriggePeriodFormatter();

    public static VcmTriggePeriodFormatter getInstance() {
        if (fomatter == null) {
            fomatter = new VcmTriggePeriodFormatter();
        }
        return fomatter;
    }

    public String getField() {
        // TODO Auto-generated method stub
        return null;
    }

    /** Format the data from SS */
    public Object formatString(String value) {



        Map<String, Object> cache = iqStorageController.getIQStorage(code).getFieldValueMap();
        //VcmTriggerFomatter
        VcmTriggePeriodStruct struct = null;
        Object obj = cache.get(field);
        if (obj != null && (obj instanceof VcmTriggePeriodStruct)) {
            struct = (VcmTriggePeriodStruct) obj;
        } else {
            struct = new VcmTriggePeriodStruct();
            cache.put(field, struct);
        }
        //1|11:02:13|11:36:57|123.5|98.865|3333.456|1
        //#2|11:02:13|11:36:57|123.5|98.865|3333.456|1
        //VcmIndicatorStruct struct = new VcmIndicatorStruct();
        if (value != null) {
            String[] oneRecordString = value.split("#");
            for (int i = 0; i < oneRecordString.length; i++) {
                // VcmTriggePeriodStruct oneRecordStruct = new VcmTriggePeriodStruct();
                VcmTriggerFomatter.parseOneRecord(struct, oneRecordString[i]);
                //  struct.addOneRecord(oneRecordStruct);

            }
        }
        

        return struct;
    }

 

    @Override
    public Object formatList(List<String> value) {
        // TODO Auto-generated method stub
        return null;
    }

}
