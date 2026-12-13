package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;

/**
 * @classname : DoubleFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-2-1
 */
public class DoubleFormatter extends FieldFormatter {

    private static DoubleFormatter doubleFormatter;

    public static DoubleFormatter getInstance() {
        if (doubleFormatter == null) {
            doubleFormatter = new DoubleFormatter();
        }
        return doubleFormatter;
    }

    private DoubleFormatter() {

    }

    public String getField() {
        // TODO Auto-generated method stub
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

        // handle SS receive "-1" and send to IQ empty string case:
        if ("".equals(value) || value == null) {

            // System.err.println("DoubleFormatter, Double value = empty, then set to value=-1");
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, value);
            // return -1.0d;

            return value;

        }

        String string = value;
        Double d = Double.parseDouble(string);
        iqStorageController.getIQStorage(code).getFieldValueMap().put(field, d);
        return d;
    }

}
