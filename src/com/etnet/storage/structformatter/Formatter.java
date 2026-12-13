package com.etnet.storage.structformatter;

/**
 * The formater for each kind of fieldValue
 * 
 * @classname : Formatter.java
 * @author : Chris
 * @version :
 * @date : 2009-12-4
 */

public interface Formatter {
    Object formatData(String code, String field, Object value);

    String getField();
}
