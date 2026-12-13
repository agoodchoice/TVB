package com.etnet.storage.struct.newsstruct;

import com.etnet.ui.ResManager;

/**
 * @classname : IndustryInfo.java
 * @author : chris
 * @version :
 * @data : 2010-6-13
 */
public class IndustryCode implements Comparable {
    private String code = null;
    private String scName = "";
    private String tcName = "";
    private String enName = "";
    private int lang = ResManager.getLanguage();

    public IndustryCode() {
    }

    public String getName(int seq) {
        String name = null;
        switch (seq) {
        case ResManager.ENG:
            name = getEnName();
            break;
        case ResManager.SC:
            name = getScName();
            break;
        case ResManager.TC:
            name = getTcName();
            break;

        default:
            break;
        }
        return name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String aCode) {
        this.code = aCode;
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

    public String getEnName() {
        return enName;
    }

    public void setEnName(String enName) {
        this.enName = enName;
    }

    public int getLang() {
        return lang;
    }

    public void setLang(int lang) {
        this.lang = lang;
    }

    public String toString() {
        String value = getName(this.lang);
        return value;
    }

    public int compareTo(Object o) {
        final IndustryCode c = (IndustryCode) o;
        return code.compareTo(c.code);
    }
}
