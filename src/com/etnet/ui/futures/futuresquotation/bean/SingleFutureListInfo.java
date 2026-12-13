package com.etnet.ui.futures.futuresquotation.bean;

import com.etnet.ui.ResManager;

public class SingleFutureListInfo {

    private String code;
    private String dispCode;
    private String engName;
    private String chiName;
    private String chiSCName;
    private String stockcode;
    private String noSpecialSymbolEngName;
    private String noSpecialSymbolChiName;
    private String noSepecialSymbolChiScName;

    private String noAllSymbolEngName;
    private String noAllSymbolChiName;
    private String noAllSymbolChiScName;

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

    public String getStockCode() {
        return stockcode;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDispCode() {
        return dispCode;
    }

    public void setDispCode(String dispCode) {
        this.dispCode = dispCode;
    }

    public void setEngName(String engName) {
        this.engName = engName;
        this.setNoSpecialSymbolEngName(removeNotNeedSymbol(engName));
        this.setNoAllSymbolEngName(removeAllSymbol(engName));
    }

    public void setChiName(String chiName) {
        this.chiName = chiName;
        this.setNoSpecialSymbolChiName(removeNotNeedSymbol(chiName));
        this.setNoAllSymbolChiName(removeAllSymbol(chiName));
    }

    public void setChiSCName(String chiSCName) {
        this.chiSCName = chiSCName;
        this.setNoSepecialSymbolChiScName(removeNotNeedSymbol(chiSCName));
        this.setNoAllSymbolChiScName(removeAllSymbol(chiSCName));
    }

    public void setStockCode(String stockcode) {
        this.stockcode = stockcode;
    }

    public String toString() {
        String str = "code=" + this.code + "\t stockcode=" + stockcode + "\t engName=" + engName + "\n";
        return str;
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

    public String getNoAllSymbolChiScName() {
        return noAllSymbolChiScName;
    }

    public void setNoAllSymbolChiScName(String noAllSymbolChiScName) {
        this.noAllSymbolChiScName = noAllSymbolChiScName;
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
