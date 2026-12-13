package com.etnet.storage.staticdata;

import com.etnet.ui.ResManager;

/**
 * @classname : BrokerSrchStruct.java
 * @author : chris
 * @version :
 * @data : 2010-3-29
 */
public class BrokerSrchStruct {
    private String code;
    private String engName;
    private String scName;
    private String tcName;
    private String region;
    private String[] brokers;

    private String noAllSymbolBrokerScName;
    private String noAllSymbolBrokerEngName;

    private String noAllSymbolBrokerTcName;
    private String noSpecialSymbolBrokerTcName;
    private String noSpecialSymbolBrokerScName;
    private String noSpecialSymbolBrokerEngName;

    private int EnHighLightBeginPos = -1;
    private int EnHighLightEndPos = -1;
    private int ChHighLightBeginPos = -1;
    private int ChHighLightEndPos = -1;
    private int singleChPos[];

    public int[] getSingleChPos() {
        return singleChPos;
    }

    public void setSingleChPos(int[] singleChPos) {
        this.singleChPos = singleChPos;
    }

    public String getBrokerCode() {
        return code;
    }

    public String getBrokerName() {
        String name = "test get broker name";

        if (ResManager.getLanguage() == ResManager.TC) {
            name = tcName;
        } else if (ResManager.getLanguage() == ResManager.SC) {
            name = scName;
        } else if (ResManager.getLanguage() == ResManager.ENG) {
            name = engName;
        }
        if (name == null)
            return "";
        return name;
    }

    public String getBrokerChiName() {
        String name = "test get broker name";

        if (ResManager.getLanguage() == ResManager.TC) {
            name = tcName;
        } else if (ResManager.getLanguage() == ResManager.SC) {
            name = scName;
        } else if (ResManager.getLanguage() == ResManager.ENG) {
            name = tcName;
        }
        if (name == null)
            return "";
        return name;
    }

    public String getBrokerEngName() {
        return engName;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getEngName() {
        return engName;
    }

    public void setEngName(String engName) {
        this.engName = engName;
    }

    public String getScName() {
        return scName;
    }

    public void setScName(String scName) {
        this.scName = scName;
    }

    public String getTcName() {
        return tcName;
    }

    public void setTcName(String tcName) {
        this.tcName = tcName;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String[] getBrokerss() {
        return brokers;
    }

    public void setBrokersStrings(String[] brokers) {
        this.brokers = brokers;
    }

    public String getnoAllSymbolBrokerScName() {
        noAllSymbolBrokerScName = removeAllSymbol(scName);
        return noAllSymbolBrokerScName;
    }

    public String getNoAllSymbolBrokerEngName() {
        noAllSymbolBrokerEngName = removeAllSymbol(getBrokerEngName());
        return noAllSymbolBrokerEngName;
    }

    public String getnoSpecialSymbolBrokerScName() {
        noSpecialSymbolBrokerScName = removeNotNeedSymbol(scName);
        return noSpecialSymbolBrokerScName;
    }

    public String getNoSpecialSymbolBrokerEngName() {
        noSpecialSymbolBrokerEngName = removeNotNeedSymbol(getBrokerEngName());
        return noSpecialSymbolBrokerEngName;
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

    public int getEnHighLightBeginPos() {
        return EnHighLightBeginPos;
    }

    public void setEnHighLightBeginPos(int enHighLightBeginPos) {
        EnHighLightBeginPos = enHighLightBeginPos;
    }

    public int getEnHighLightEndPos() {
        return EnHighLightEndPos;
    }

    public void setEnHighLightEndPos(int enHighLightEndPos) {
        EnHighLightEndPos = enHighLightEndPos;
    }

    public int getChHighLightBeginPos() {
        return ChHighLightBeginPos;
    }

    public void setChHighLightBeginPos(int chHighLightBeginPos) {
        ChHighLightBeginPos = chHighLightBeginPos;
    }

    public int getChHighLightEndPos() {
        return ChHighLightEndPos;
    }

    public void setChHighLightEndPos(int chHighLightEndPos) {
        ChHighLightEndPos = chHighLightEndPos;
    }

    public String getNoAllSymbolBrokerTcName() {
        noAllSymbolBrokerTcName = removeAllSymbol(tcName);
        return noAllSymbolBrokerTcName;
    }

    public String getNoSpecialSymbolBrokerTcName() {
        noSpecialSymbolBrokerTcName = removeNotNeedSymbol(tcName);
        return noSpecialSymbolBrokerTcName;
    }
}
