package com.etnet.storage.staticdata;

/**
 * @classname : IndustryStruct.java
 * @author : chris
 * @version :
 * @data : 2010-4-9
 */
public class IndustryStruct {
    private String industryCode;
    private String traName;
    private String simName;
    private String engName;
    private String[] codeList;

    public String getTraName() {
        return traName;
    }

    public void setTraName(String traName) {
        this.traName = traName;
    }

    public String getSimName() {
        return simName;
    }

    public void setSimName(String simName) {
        this.simName = simName;
    }

    public String getEngName() {
        return engName;
    }

    public void setEngName(String engName) {
        this.engName = engName;
    }

    public String[] getCodeList() {
        return codeList;
    }

    public void setCodeList(String[] codeList) {
        this.codeList = codeList;
    }

    public String getIndustryCode() {
        return industryCode;
    }

    public void setIndustryCode(String industryCode) {
        this.industryCode = industryCode;
    }

}
