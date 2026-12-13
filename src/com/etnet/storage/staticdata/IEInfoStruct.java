package com.etnet.storage.staticdata;

import java.util.ArrayList;
import java.util.List;

/**
 * The struc is used for openning new IE.
 * 
 * @classname : IEInfoStruct.java
 * @author : chris
 * @version :
 * @data : 2010-9-13
 */
public class IEInfoStruct {

    private String en_Url;
    private String tc_Url;
    private String sc_Url;
    private List<String> targetList = new ArrayList<String>();

    public IEInfoStruct(String[] links) {
        setEn_Url(links[1]);
        if (links.length < 3) {
            setTc_Url(links[1]);
            setSc_Url(links[1]);
        } else {
            setTc_Url(links[2]);
            setSc_Url(links[3]);
        }

        if (links.length > 4) {
            for (int j = 4; j < links.length; j++) {
                targetList.add(links[j]);
            }
        }
    }

    public String getEn_Url() {
        return en_Url;
    }

    public void setEn_Url(String en_Url) {
        this.en_Url = en_Url;
    }

    public String getTc_Url() {
        return tc_Url;
    }

    public void setTc_Url(String tc_Url) {
        this.tc_Url = tc_Url;
    }

    public String getSc_Url() {
        return sc_Url;
    }

    public void setSc_Url(String sc_Url) {
        this.sc_Url = sc_Url;
    }

    public List<String> getTargetList() {
        return targetList;
    }

    public void setTargetList(List<String> targetList) {
        this.targetList = targetList;
    }

}
