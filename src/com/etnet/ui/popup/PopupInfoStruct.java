package com.etnet.ui.popup;

import java.util.ArrayList;
import java.util.List;

import com.etnet.ui.ResManager;

/**
 * @classname : PopupInfoStruct.java
 * @author : chris
 * @version :
 * @data : 2010-12-24
 * @data : 2013-3-28 Modified by Rocky to add *0 to logout and show Used ID
 */
public class PopupInfoStruct {
    List<String> tcList = new ArrayList<String>();
    List<String> scList = new ArrayList<String>();
    List<String> enList = new ArrayList<String>();

    public List<String> getList(int lang) {
        switch (lang) {
        case ResManager.TC:
            return tcList;
        case ResManager.SC:
            return scList;
        case ResManager.ENG:
            return enList;
        }
        return null;
    }

    public List<String> getTcList() {
        return tcList;
    }

    public void setTcList(List<String> tcList) {
        this.tcList = tcList;
    }

    public List<String> getScList() {
        return scList;
    }

    public void setScList(List<String> scList) {
        this.scList = scList;
    }

    public List<String> getEnList() {
        return enList;
    }

    public void setEnList(List<String> enList) {
        this.enList = enList;
    }

    public int getSize(int lang) {
        int size = 0;
        switch (lang) {
        case ResManager.TC:
            size = tcList.size();
            break;
        case ResManager.SC:
            size = scList.size();
            break;
        case ResManager.ENG:
            size = enList.size();
            break;

        default:
            break;
        }
        return size;
    }

    public String toString() {
        return scList.toString();
    }

    public boolean isEmpty() {

        boolean isTextEmpty = true;

        List<String> popList = this.getList(ResManager.getLanguage());

        if (popList != null) {
            for (int i = 0; i < popList.size(); i++) {
                String oneLineText = popList.get(i);

                if (oneLineText != null && oneLineText.trim().length() > 0) {
                    isTextEmpty = false;
                }
            }
        }

        return isTextEmpty;
    }
}
