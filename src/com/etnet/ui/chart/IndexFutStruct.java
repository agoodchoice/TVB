package com.etnet.ui.chart;

import com.etnet.ui.ResManager;

/**
 * @classname : IndexFutStruct.java
 * @author : Roger Shu
 * @version :
 * @date : 2010-8-5
 */
public class IndexFutStruct {
    private String sscode = "";// HSIS.HSI, if code =HSIS.HSI_HSI; //code in DataLoading Screen List;
    private String hscode = "";// HSI, if code =HSIS.HSI_HSI; //Dislay code in the dropdown combox

    private String engName = "";
    private String chiName = "";
    private String tcName = "";
    private String eventReminder = "";

    private String noSpecialSymbolEngName;
    private String noSpecialSymbolChiName;
    private String noSepecialSymbolTcName;

    private String noAllSymbolEngName;
    private String noAllChiSymbolName;
    private String noAllTcSymbolName;

    private int month = 0;
    private int type = 2;// 2-->index, 1--> Future(Spot Month),3--> Future(Next Month), 0 --->Stock
    private boolean isAhftCode = false;// Added for T+1 chart

    public String toString() {
        String printString = "";
        printString += "sscode: " + sscode;
        printString += ", hscode: " + hscode;
        printString += ", engName: " + engName;
        printString += ", chiName: " + chiName;
        printString += ", tcName: " + tcName;
        printString += ", month: " + month;
        printString += ", type: " + type;
        return printString;
    }

    public void setSSCode(String code) {
        this.sscode = code;
    }

    public void setHSCode(String code) {
        this.hscode = code;
    }

    public String getEventReminder() {
        return eventReminder;
    }

    public void setEventReminder(String eventReminder) {
        this.eventReminder = eventReminder;
    }

    public void setengName(String engName) {
        this.engName = engName;
        this.setNoSpecialSymbolEngName(removeNotNeedSymbol(engName));
        this.setNoAllSymbolEngName(removeAllSymbol(engName));
    }

    public void setchiName(String chiName) {
        this.chiName = chiName;
        this.setNoSpecialSymbolChiName(removeNotNeedSymbol(chiName));
        this.setNoAllChiSymbolName(removeAllSymbol(chiName));
    }

    public void settcName(String tcName) {
        this.tcName = tcName;
        this.setNoSepecialSymbolTcName(removeNotNeedSymbol(tcName));
        this.setNoAllTcSymbolName(removeAllSymbol(tcName));
    }

    public void setmonth(int month) {
        this.month = month;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getSSCode() {
        return this.sscode;
    }

    public String getHSCode() {
        return this.hscode;
    }

    public String getengName() {
        return this.engName;
    }

    public String getchiName() {
        return this.chiName;
    }

    public String gettcName() {
        return this.tcName;
    }

    public int getmonth() {
        return this.month;
    }

    public int getType() {
        return this.type;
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

    public String getNoSepecialSymbolTcName() {
        return noSepecialSymbolTcName;
    }

    public void setNoSepecialSymbolTcName(String noSepecialSymbolChiScName) {
        this.noSepecialSymbolTcName = noSepecialSymbolChiScName;
    }

    public String getNoAllSymbolEngName() {
        return noAllSymbolEngName;
    }

    public void setNoAllSymbolEngName(String noAllSymbolEngName) {
        this.noAllSymbolEngName = noAllSymbolEngName;
    }

    public String getNoAllChiSymbolName() {
        return noAllChiSymbolName;
    }

    public void setNoAllChiSymbolName(String noAllChiSymbolName) {
        this.noAllChiSymbolName = noAllChiSymbolName;
    }

    public String getNoAllTcSymbolName() {
        return noAllTcSymbolName;
    }

    public void setNoAllTcSymbolName(String noAllTcSymbolName) {
        this.noAllTcSymbolName = noAllTcSymbolName;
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

    public IndexFutStruct copy() {
        IndexFutStruct newOne = new IndexFutStruct();

        newOne.setSSCode(this.sscode);
        newOne.setHSCode(this.hscode);
        newOne.settcName(this.tcName);
        newOne.setengName(this.engName);
        newOne.setchiName(this.chiName);

        newOne.setType(this.type);
        newOne.setmonth(this.month);

        return newOne;
    }

    public boolean isAhftCode() {
        return isAhftCode;
    }

    public void setAhftCode(boolean isAhftCode) {
        this.isAhftCode = isAhftCode;
    }

    public boolean isFutureCode() {
        return this.type == 1 || this.type == 3;
    }

    public String getName() {
        if (ResManager.getLanguage() == ResManager.TC) {
            return this.tcName;
        } else if (ResManager.getLanguage() == ResManager.SC) {
            return this.chiName;
        } else if (ResManager.getLanguage() == ResManager.ENG) {
            return this.engName;
        }
        return null;
    }
}
