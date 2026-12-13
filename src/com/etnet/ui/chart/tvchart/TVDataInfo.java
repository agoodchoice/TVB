package com.etnet.ui.chart.tvchart;

import com.etnet.ui.ResManager;

public class TVDataInfo {
    private String code;
    private String tcName;
    private String scName;
    private String enName;
    private Double last;
    private Double change;
    private Double changePer;
    private Double hight;
    private Double low;
    
    private Double hight_52week;
    private Double low_52week;
	private String eventReminder = "";

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getEventReminder() {
        return eventReminder;
    }

    public void setEventReminder(String eventReminder) {
        this.eventReminder = eventReminder;
    }

    public String getName() {
        if (ResManager.getLanguage() == ResManager.TC) {
            if (this.tcName != null && !this.tcName.equals("")) {
                return this.tcName;
            } else {
                return this.enName;
            }
        } else if (ResManager.getLanguage() == ResManager.SC) {
            if (this.scName != null && !this.scName.equals("")) {
                return this.scName;
            } else {
                return this.enName;
            }
        } else if (ResManager.getLanguage() == ResManager.ENG) {
            return this.enName;
        }
        return "";
    }

    public Double getLast() {
        return last;
    }

    public String getTcName() {
        return tcName;
    }

    public void setTcName(String tcName) {
        this.tcName = tcName;
    }

    public String getScName() {
        return scName;
    }

    public void setScName(String scName) {
        this.scName = scName;
    }

    public String getEnName() {
        return enName;
    }

    public void setEnName(String ecName) {
        this.enName = ecName;
    }

    public void setLast(double last) {
        this.last = last;
    }

    public Double getChange() {
        return change;
    }

    public void setChange(double change) {
        this.change = change;
    }

    public Double getChangePer() {
        return changePer;
    }

    public void setChangePer(double changePer) {
        this.changePer = changePer;
    }

    public Double getHight() {
        return hight;
    }

    public void setHight(double hight) {
        this.hight = hight;
    }

    public Double getLow() {
        return low;
    }

    public void setLow(double low) {
        this.low = low;
    }

    public Double getHight_52week() {
		return hight_52week;
	}

	public void setHight_52week(Double hight_52week) {
		this.hight_52week = hight_52week;
	}

	public Double getLow_52week() {
		return low_52week;
	}

	public void setLow_52week(Double low_52week) {
		this.low_52week = low_52week;
	}
	
    public void clearData() {
        code = "";
        eventReminder = "";
        tcName = "";
        scName = "";
        enName = "";
        last = null;
        change = null;
        changePer = null;
        hight = null;
        low = null;
        
        low_52week = null;
        hight_52week = null;
    }
}
