package com.etnet.ui.toprank.bean;

import com.etnet.ui.ResManager;

public class StockInfo {
    private String code;
    private String enName;
    private String scName;
    private String tcName;
    private String stockName;
    private Double nominal;
    private Double stockChange;
    private Double stockChangePercent;
    private Long turnover;
    private Long turnover_HKD;
    private Long volume;
    private Long noOfTrans;

    private Double high;
    private Double low;

    private boolean called;
    private String currencyType;
    private String stockConnectType;
    private String eventReminder;
    
    String profInvtor = "";

    public String getCurrencyType() {
        // return turnover_HKD.toString();
        return currencyType;
    }

    public void setCurrencyType(String currencyType) {
        this.currencyType = currencyType;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        // switch (ResManager.getLanguage())
        // {
        // case ResManager.TC:
        // return this.getTcName();
        // case ResManager.SC:
        // return this.getScName();
        // case ResManager.ENG:
        // return this.getEnName();
        // default:
        // return "";
        // }

        String name = null;
        int lang = ResManager.getLanguage();
        if (lang == ResManager.TC) {
            name = this.getTcName();
            if ((name == null) || ((name.trim().equalsIgnoreCase("")))) {
                name = this.getEnName();
            }
        } else if (lang == ResManager.SC) {
            name = this.getScName();
            if ((name == null) || ((name.trim().equalsIgnoreCase("")))) {
                name = this.getEnName();
            }
        } else if (lang == ResManager.ENG) {
            name = this.getEnName();
        }

        if (name == null) {
            name = "";
        }
        return name;
    }

    public String getEnName() {
        return enName;
    }

    public void setEnName(String enName) {
        this.enName = enName;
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

    public String getStockName() {
        return stockName;
    }

    public void setStockName(String stockName) {
        this.stockName = stockName;
    }

    public Double getNominal() {
        return nominal;
    }

    public void setNominal(Double nominal) {
        this.nominal = nominal;
    }

    public Double getStockChange() {
        return stockChange;
    }

    public void setStockChange(Double stockChange) {
        this.stockChange = stockChange;
    }

    public Double getStockChangePercent() {
        return stockChangePercent;
    }

    public void setStockChangePercent(Double stockChangePercent) {
        this.stockChangePercent = stockChangePercent;
    }

    public Long getTurnover() {
        return turnover;
    }

    public void setTurnover(Long turnover) {
        this.turnover = turnover;
    }

    public Long getVolume() {
        return volume;
    }

    public void setVolume(Long volume) {
        this.volume = volume;
    }

    public Long getNoOfTrans() {
        return noOfTrans;
    }

    public void setNoOfTrans(Long noOfTrans) {
        this.noOfTrans = noOfTrans;
    }

    public Double getHigh() {
        return high;
    }

    public void setHigh(Double high) {
        this.high = high;
    }

    public Double getLow() {
        return low;
    }

    public void setLow(Double low) {
        this.low = low;
    }

    public boolean isCalled() {
        return called;
    }

    public void setCalled(boolean called) {
        this.called = called;
    }

    public Long getTurnover_HKD() {
        return turnover_HKD;
    }

    public void setTurnover_HKD(Long turnover_HKD) {
        this.turnover_HKD = turnover_HKD;
    }

    public String getStockConnectType() {
        return stockConnectType;
    }

    public void setStockConnectType(String stockConnectType) {
        this.stockConnectType = stockConnectType;
    }

    public String getEventReminder() {
        return eventReminder;
    }

    public void setEventReminder(String eventReminder) {
        this.eventReminder = eventReminder;
    }

    private static final String profInvtorFlag = "P";
    public boolean IsProfInvtor() {
        // TODO Auto-generated method stub
        return profInvtorFlag.equalsIgnoreCase(this.profInvtor);
    }
    public void setProfInvtor(String profInvtor) {
        this.profInvtor = profInvtor;
    }
}
