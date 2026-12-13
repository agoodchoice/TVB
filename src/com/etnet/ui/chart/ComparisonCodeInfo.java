package com.etnet.ui.chart;

import java.io.Serializable;
import java.util.Date;

public class ComparisonCodeInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String code;
    private String name;
    private Double curPrice;
    private Double change;
    private Double percentChange;
    private Double highPrice;
    private Date highDate;
    private Double lowPrice;
    private Date lowDate;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getCurPrice() {
        return curPrice;
    }

    public void setCurPrice(Double curPrice) {
        this.curPrice = curPrice;
    }

    public Double getChange() {
        return change;
    }

    public void setChange(Double change) {
        this.change = change;
    }

    public Double getPercentChange() {
        return percentChange;
    }

    public void setPercentChange(Double percentChange) {
        this.percentChange = percentChange;
    }

    public Double getHighPrice() {
        return highPrice;
    }

    public void setHighPrice(Double highPrice) {
        this.highPrice = highPrice;
    }

    public Date getHighDate() {
        return highDate;
    }

    public void setHighDate(Date highDate) {
        this.highDate = highDate;
    }

    public Double getLowPrice() {
        return lowPrice;
    }

    public void setLowPrice(Double lowPrice) {
        this.lowPrice = lowPrice;
    }

    public Date getLowDate() {
        return lowDate;
    }

    public void setLowDate(Date lowDate) {
        this.lowDate = lowDate;
    }

    public static long getSerialversionuid() {
        return serialVersionUID;
    }
}
