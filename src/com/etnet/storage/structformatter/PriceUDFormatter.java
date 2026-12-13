package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.PriceUDStruct;

/**
 * @classname : PriceUDFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-2-8
 */
public class PriceUDFormatter extends FieldFormatter {

    private static PriceUDFormatter priceUDFormatter;

    public static PriceUDFormatter getInstance() {
        if (priceUDFormatter == null) {
            priceUDFormatter = new PriceUDFormatter();
        }
        return priceUDFormatter;
    }

    String field = "92";

    private PriceUDFormatter() {

    }

    /**
     * 92 : 14|21|37
     */

    public String getField() {
        // TODO Auto-generated method stub
        return field;
    }

    IQStorageController iqStorageController;

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public Object formatList(List value) {
        return null;
    }

    public Object formatString(String value) {
        String string = value;
        String[] values = string.split("\\|");
        PriceUDStruct priceUDStruct = new PriceUDStruct();
        if (values.length == 3) {
            long up = Long.parseLong(values[0]);
            long no = Long.parseLong(values[1]);
            long down = Long.parseLong(values[2]);

            priceUDStruct.setUp(up);
            priceUDStruct.setNo(no);
            priceUDStruct.setDown(down);
        }
        iqStorageController.getIQStorage(code).getFieldValueMap().put(field, priceUDStruct);
        return priceUDStruct;
    }

}
