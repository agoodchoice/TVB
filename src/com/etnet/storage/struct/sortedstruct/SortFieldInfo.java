package com.etnet.storage.struct.sortedstruct;

public class SortFieldInfo {

    public static final String SORT_ASC = "A";
    public static final String SORT_DES = "D";
    String fieldID;
    String order;

    public SortFieldInfo(String fieldID, String order) {
        this.fieldID = fieldID;
        this.order = order;
    }

    public String getFieldID() {
        return fieldID;
    }

    public String getOrder() {
        return order;
    }

    public void setFieldID(String fieldID) {
        this.fieldID = fieldID;
    }

    public void setOrder(String order) {
        this.order = order;
    }
}
