package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;

/**
 * @classname : IntegerFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-2-1 by Chris 2010-NOV-11 Added function formatLong() by Rocky in IQ V7.42 to fix the bug , bugID=11584
 *       (New-added China index can't update at minute time-interval )
 */
public class LongFormatter extends FieldFormatter {

    private static LongFormatter longFormatter;

    public static LongFormatter getInstance() {
        if (longFormatter == null) {
            longFormatter = new LongFormatter();
        }
        return longFormatter;
    }

    private LongFormatter() {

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

    public static Long formatLong(String string) {
        Long l = null;
        if (string != null && string.length() > 0) {
            string = string.trim();

            if (string.indexOf(".") > 0) {
                string = string.substring(0, string.indexOf("."));
            }

            try {
                l = Long.parseLong(string);
            } catch (java.lang.Exception e) {
                l = null;
            }
        }

        return l;
    }

    public static Long formatLong4ZeroReturn(String string) {

        Long l = formatLong(string);
        if (l == null) {
            l = 0L;
        }
        return l;
    }

    public Object formatString(String value) {
        String string = value;
        if (value == null || value.trim().equals("")) {
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, null);
            return null;
        }

        Long l = formatLong(string);

        iqStorageController.getIQStorage(code).getFieldValueMap().put(field, l);
        return l;
    }

}
