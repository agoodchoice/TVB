package com.etnet.ui.chart.commchart.panel.composite.bean;

public class CompareTableDataInfo {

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

    public String getNowPrice() {
        return nowPrice;
    }

    public void setNowPrice(String nowPrice) {
        this.nowPrice = nowPrice;
    }

    public String getGatherChange() {
        return gatherChange;
    }

    public void setGatherChange(String gatherChange) {
        this.gatherChange = gatherChange;
    }

    public String getGatherChangePer() {
        return gatherChangePer;
    }

    public void setGatherChangePer(String gatherChangePer) {
        this.gatherChangePer = gatherChangePer;
    }

    public String getHighest() {
        return high;
    }

    public void setHighest(String high) {
        this.high = high;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    String code = "";
    String Name = "";
    String nowPrice = "";
    String gatherChange = "";
    String gatherChangePer;
    String high = "";
    String time;
    String low = "";
    boolean isEnName;

    public boolean isEnName() {
        return isEnName;
    }

    public void setEnName(boolean isEnName) {
        this.isEnName = isEnName;
    }

    public String getLowest() {
        return low;
    }

    public void setLowest(String low) {
        this.low = low;
    }

}
