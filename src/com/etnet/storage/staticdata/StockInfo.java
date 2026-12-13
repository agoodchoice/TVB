package com.etnet.storage.staticdata;

import com.etnet.ui.ResManager;

/**
 * @classname : StockInfo.java
 * @author : chris
 * @version :
 * @data : 2010-6-30
 */
public class StockInfo {

	private String code;
	private String tcName;
    private String scName;
    private String enName;
    private String pyName;
    private String pyShortName;
    private String noSpecialSymbolTcName;
    private String noSpecialSymbolEnName;
    private String noSpecialSymbolScName;

    private String noSymbolTcName;
    private String noSymbolEnName;
    private String noSymbolScName;
    private int type = -1;
    private String industryCode;
    private int chHighLightBeginPostion = -1;
    private int enHighLightBeginPostion = -1;
    private int chHighLightEndPostion = -1;
    private int enHighLightEndPostion = -1;
    private int[] chSigleHighLightPostion;

    private boolean isVCM = false;
    private boolean isCAS = false; 
    private boolean isPOS = false;
    
    public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

    public boolean isVCM() {
        return isVCM;
    }

    public void setVCM(boolean isVCM) {
        this.isVCM = isVCM;
    }

    public boolean isCAS() {
        return isCAS;
    }

    public void setCAS(boolean isCAS) {
        this.isCAS = isCAS;
    }

    public boolean isPOS() {
        return isPOS;
    }

    public void setPOS(boolean isPOS) {
        this.isPOS = isPOS;
    }

    public String getTcName() {
        return tcName;
    }

    public void setTcName(String tcName) {
        this.tcName = tcName;
        this.setNoSpecialSymbolTcName(removeNotNeedSymbol(tcName));
        noSymbolTcName = removeAllSymbol(tcName);
    }

    public String getScName() {
        return scName;
    }

    public void setScName(String scName) {
        this.scName = scName;
        this.setNoSpecialSymbolScName(removeNotNeedSymbol(scName));
        noSymbolScName = removeAllSymbol(scName);
    }

    public String getEnName() {
        return enName;
    }

    public void setEnName(String enName) {
        this.enName = enName;
        this.setNoSpecialSymbolEnName(removeNotNeedSymbol(enName));
        noSymbolEnName = removeAllSymbol(enName);
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getIndustryCode() {
        return industryCode;
    }

    public void setIndustryCode(String industryCode) {
        this.industryCode = industryCode;
    }

    public String getPyName() {
        return pyName;
    }

    public void setPyName(String pyName) {
        this.pyName = pyName;
    }

    public String getPyShortName() {
        return pyShortName;
    }

    public void setPyShortName(String pyShortName) {
        this.pyShortName = pyShortName;
    }

    public int getEnHighLightEndPostion() {
        return enHighLightEndPostion;
    }

    public void setEnHighLightEndPostion(int enHighLightEndPostion) {
        this.enHighLightEndPostion = enHighLightEndPostion;
    }

    public int getEnHighLightBeginPostion() {
        return enHighLightBeginPostion;
    }

    public void setEnHighLightBeginPostion(int enHighLightBeginPostion) {
        this.enHighLightBeginPostion = enHighLightBeginPostion;
    }

    public int getChHighLightBeginPostion() {
        return chHighLightBeginPostion;
    }

    public void setChHighLightBeginPostion(int highLightBeginPostion) {
        this.chHighLightBeginPostion = highLightBeginPostion;
    }

    public int getChHighLightEndPostion() {
        return chHighLightEndPostion;
    }

    public void setChHighLightEndPostion(int highLightEndPostion) {
        this.chHighLightEndPostion = highLightEndPostion;
    }

    public int[] getChSigleHighLightPostion() {
        return chSigleHighLightPostion;
    }

    public void setChSigleHighLightPostion(int[] chSigleHighLightPostion) {
        this.chSigleHighLightPostion = chSigleHighLightPostion;
    }

    public String getNoSpecialSymbolTcName() {
        return noSpecialSymbolTcName;
    }

    public void setNoSpecialSymbolTcName(String noSpecialSymbolTcName) {
        this.noSpecialSymbolTcName = noSpecialSymbolTcName;
    }

    public String getNoSpecialSymbolEnName() {
        return noSpecialSymbolEnName;
    }

    public void setNoSpecialSymbolEnName(String noSpecialSymbolEnName) {
        this.noSpecialSymbolEnName = noSpecialSymbolEnName;
    }

    public String getNoSpecialSymbolScName() {
        return noSpecialSymbolScName;
    }

    public void setNoSpecialSymbolScName(String noSpecialSymbolScName) {
        this.noSpecialSymbolScName = noSpecialSymbolScName;
    }

    public String getNoSymbolTcName() {
        return noSymbolTcName;
    }

    public String getNoSymbolEnName() {
        return noSymbolEnName;
    }

    public String getNoSymbolScName() {
        return noSymbolScName;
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
