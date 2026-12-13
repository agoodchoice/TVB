package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;

/**
 * @classname : StringFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-1-29
 */
public class StringFormatter extends FieldFormatter {

    private static StringFormatter stringFormatter;

    public static StringFormatter getInstance() {
        if (stringFormatter == null) {
            stringFormatter = new StringFormatter();
        }
        return stringFormatter;
    }

    private StringFormatter() {

    }

    public String getField() {
        return null;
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
        

//        if( code.startsWith("1001") && field.startsWith("525")) {
//        	string = "";
//        	value = "";
//    	}
//        
//
//        if( code.startsWith("1001") && field.startsWith("435")) {
//        	string = "";
//        	value = "";
//    	}


        
        iqStorageController.getIQStorage(code).getFieldValueMap().put(field, string);
        return string;
    }

}
