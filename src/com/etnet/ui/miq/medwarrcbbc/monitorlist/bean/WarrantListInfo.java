package com.etnet.ui.miq.medwarrcbbc.monitorlist.bean;

public class WarrantListInfo {
    private String code;
    private String engName;
    private String chiName;
    private String chiSCName;

    public String getSecEngName() {
        return engName;
    }

    public String getSecChiName() {
        return chiName;
    }

    public String getSecChiSCName() {
        return chiSCName;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setEngName(String engName) {
        this.engName = engName;
    }

    public void setChiName(String chiName) {
        this.chiName = chiName;
    }

    public void setChiSCName(String chiSCName) {
        this.chiSCName = chiSCName;
    }
}
