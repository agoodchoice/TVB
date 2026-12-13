package com.etnet.ui.sector.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DTDCColumnInfo implements Serializable {
    private static final long serialVersionUID = 4531373680898968372L;
    private String name;
    private Integer code;
    private String fieldId;
    private String showFieldId;
    private int width;
    private String realName;
    private String relatedFieldId;
    private List<String> fieldIds = new ArrayList<String>();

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

    public List<String> getFieldIds() {
        return fieldIds;
    }

    public void addFieldIds(String fieldId) {
        if (!this.fieldIds.contains(fieldId)) {
            this.fieldIds.add(fieldId);
        }
    }

    public DTDCColumnInfo clone() {
        DTDCColumnInfo newInfo = new DTDCColumnInfo();
        newInfo.setCode(getCode());
        newInfo.setFieldId(getFieldId());
        newInfo.setName(getName());
        newInfo.setRealName(getRealName());
        newInfo.setRelatedFieldId(getRelatedFieldId());
        newInfo.setShowFieldId(getShowFieldId());
        newInfo.setWidth(getWidth());
        for (int i = 0; i < getFieldIds().size(); i++) {
            newInfo.addFieldIds(getFieldIds().get(i));
        }
        return newInfo;
    }
}
