package com.etnet.storage.staticdata;

/**
 * @classname : TradingTimeInfo.java
 * @author : chris
 * @version :
 * @data : 2011-1-28
 */
public class TradingTimeInfo {

    private String amOpen = null;
    private String amClose = null;
    private String cutOff = null;
    private String pmOpen = null;
    private String pmClose = null;

    public String getAmOpen() {
        return amOpen;
    }

    public void setAmOpen(String amOpen) {
        if (amOpen != null && amOpen.trim().equals(""))
            this.amOpen = null;
        else
            this.amOpen = amOpen;
    }

    public String getAmClose() {
        return amClose;
    }

    public void setAmClose(String amClose) {
        if (amClose != null && amClose.trim().equals(""))
            this.amClose = null;
        else
            this.amClose = amClose;
    }

    public String getCutOff() {
        return cutOff;
    }

    public void setCutOff(String cutOff) {
        if (cutOff != null && cutOff.trim().equals(""))
            this.cutOff = null;
        else
            this.cutOff = cutOff;
    }

    public String getPmOpen() {
        return pmOpen;
    }

    public void setPmOpen(String pmOpen) {
        if (pmOpen != null && pmOpen.trim().equals(""))
            this.pmOpen = null;
        else
            this.pmOpen = pmOpen;
    }

    public String getPmClose() {
        return pmClose;
    }

    public void setPmClose(String pmClose) {
        if (pmClose != null && pmClose.trim().equals(""))
            this.pmClose = null;
        else
            this.pmClose = pmClose;
    }

    public String toString() {
        return amOpen + "," + amClose + "," + cutOff + "," + pmOpen + "," + pmClose;
    }
}
