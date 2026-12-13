package com.etnet.ui.portfolio.defaultscreen.bean;

public class ColumnInfo {

    private String name;
    private Integer code;
    private String fieldId;
    private String showFieldId;
    private int width;
    private String realName;
    private String relatedFieldId;
    private int medWidth;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFieldId() {
        return fieldId;
    }

    public void setFieldId(String fieldId) {
        this.fieldId = fieldId;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getShowFieldId() {
        return showFieldId;
    }

    public void setShowFieldId(String showFieldId) {
        this.showFieldId = showFieldId;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getRelatedFieldId() {
        return relatedFieldId;
    }

    public void setRelatedFieldId(String relatedFieldId) {
        this.relatedFieldId = relatedFieldId;
    }

    public String toString() {
        return name;
    }

    public int getMedWidth() {
        return medWidth;
    }

    public void setMedWidth(int medWidth) {
        this.medWidth = medWidth;
    }

}
