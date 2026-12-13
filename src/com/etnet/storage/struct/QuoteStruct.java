package com.etnet.storage.struct;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * @classname : QuoteStruct.java
 * @author : Chris
 * @version :
 * @date : 2009-11-8
 */

public class QuoteStruct {

    private String code;
    // public boolean isHttpData;
    /**
     * key : String value : Object
     */
    private Map<String, Object> fieldValueMap = Collections.synchronizedMap(new HashMap<String, Object>());

    public QuoteStruct(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public Map<String, Object> getFieldValueMap() {
        return fieldValueMap;
    }

    public void put(String key, Object value) {
        fieldValueMap.put(key, value);
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setFieldValueMap(Map fieldValueMap) {
        this.fieldValueMap = fieldValueMap;
    }

    public int size() {
        return fieldValueMap.size();
    }

}
