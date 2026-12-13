package com.etnet.storage.struct.fieldstruct;

/**
 * @classname : FieldInfoStruct.java
 * @author : chris
 * @version :
 * @data : 2010-5-5
 */
public class FieldInfoStruct {

    private String field;
    private String value;
    private boolean isSnapshot;

    public FieldInfoStruct(String field) {
        this.field = field;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public boolean isSnapshot() {
        return isSnapshot;
    }

    public void setSnapshot(boolean isSnapshot) {
        this.isSnapshot = isSnapshot;
    }
    
    public String toString() {
       return  "field=" + field  +"\t value=[" + value  +"]" +"\t isSnapshot=" + isSnapshot;
        
    }
    
}
