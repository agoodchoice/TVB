package com.etnet.ui.monitorlist.bean;

import com.etnet.ui.ResManager;

public class WarrantListInfo {
    private String code;
    private String engName;
    private String chiName;
    private String chiSCName;

    private String noSpecialSymbolEngName;
    private String noSpecialSymbolChiName;
    private String noSepecialSymbolChiScName;

    private String noAllSymbolEngName;
    private String noAllSymbolChiName;
    private String noAllSymbolChiSCName;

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
        this.setNoSpecialSymbolEngName(removeNotNeedSymbol(engName));
        this.setNoAllSymbolEngName(removeNotNeedSymbol(engName));
    }

    public void setChiName(String chiName) {
        this.chiName = chiName;
        this.setNoSpecialSymbolChiName(removeNotNeedSymbol(chiName));
        this.setNoAllSymbolChiName(removeNotNeedSymbol(chiName));
    }

    public void setChiSCName(String chiSCName) {
        this.chiSCName = chiSCName;
        this.setNoSepecialSymbolChiScName(removeNotNeedSymbol(chiSCName));
        this.setNoAllSymbolChiSCName(removeNotNeedSymbol(chiSCName));
    }

    public String getNoSpecialSymbolEngName() {
        return noSpecialSymbolEngName;
    }

    public void setNoSpecialSymbolEngName(String noSpecialSymbolEngName) {
        this.noSpecialSymbolEngName = noSpecialSymbolEngName;
    }

    public String getNoSpecialSymbolChiName() {
        return noSpecialSymbolChiName;
    }

    public void setNoSpecialSymbolChiName(String noSpecialSymbolChiName) {
        this.noSpecialSymbolChiName = noSpecialSymbolChiName;
    }

    public String getNoSepecialSymbolChiScName() {
        return noSepecialSymbolChiScName;
    }

    public void setNoSepecialSymbolChiScName(String noSepecialSymbolChiScName) {
        this.noSepecialSymbolChiScName = noSepecialSymbolChiScName;
    }

    public String getNoAllSymbolEngName() {
        return noAllSymbolEngName;
    }

    public void setNoAllSymbolEngName(String noAllSymbolEngName) {
        this.noAllSymbolEngName = noAllSymbolEngName;
    }

    public String getNoAllSymbolChiName() {
        return noAllSymbolChiName;
    }

    public void setNoAllSymbolChiName(String noAllSymbolChiName) {
        this.noAllSymbolChiName = noAllSymbolChiName;
    }

    public String getNoAllSymbolChiSCName() {
        return noAllSymbolChiSCName;
    }

    public void setNoAllSymbolChiSCName(String noAllSymbolChiSCName) {
        this.noAllSymbolChiSCName = noAllSymbolChiSCName;
    }

    public String removeNotNeedSymbol(String text) {
        String[] symbol = ResManager.getIgnorKeys(new Integer(1010));
        for (String single : symbol) {
            text = text.replace(single, "");
        }
        return text;
    }

    public String removeAllSymbol(String text) {
        String[] symbol = ResManager.getIgnorKeys(new Integer(1012));
        for (String single : symbol) {
            text = text.replace(single, "");
        }
        return text;
    }
}
