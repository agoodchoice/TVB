package com.etnet.ui.chart.compare;

public class CompareTableDataInfo {
    String code = "";
    String Name = "";
    Double nowPrice;
    Double gatherChange;
    Double gatherChangePer;
    String highValueAndTime;
    String time;
    String lowValueAndTime;
    boolean isDisplay;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }

    public Double getNowPrice() {
        return nowPrice;
    }

    public void setNowPrice(Double nowPrice) {
        this.nowPrice = nowPrice;
    }

    public Double getGatherChange() {
        return gatherChange;
    }

    public void setGatherChange(Double gatherChange) {
        this.gatherChange = gatherChange;
    }

    public Double getGatherChangePer() {
        return gatherChangePer;
    }

    public void setGatherChangePer(Double gatherChangePer) {
        this.gatherChangePer = gatherChangePer;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getHighValueAndTime() {
        return highValueAndTime;
    }

    public void setHighValueAndTime(String highValueAndTime) {
        this.highValueAndTime = highValueAndTime;
    }

    public String getLowValueAndTime() {
        return lowValueAndTime;
    }

    public void setLowValueAndTime(String lowValueAndTime) {
        this.lowValueAndTime = lowValueAndTime;
    }

    public boolean isDisplay() {
        return isDisplay;
    }

    public void setDisplay(boolean isDisplay) {
        this.isDisplay = isDisplay;
    }

    public void clearData() {
        nowPrice = null;
        gatherChange = null;
        gatherChangePer = null;
        highValueAndTime = null;
        time = null;
        lowValueAndTime = null;
    }

}
