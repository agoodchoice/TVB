package com.etnet.ui.sector.bean;

import com.etnet.ui.ResManager;

public class EtfStockInfo {
    private String code;
    private String enName;
    private String scName;
    private String tcName;
    private String stockName;
    private Double nominal;
    private Double stockChange;
    private Double stockChangePercent;
    private Double nav;
    private Double prem;
    private String enUnderlyAsset;
    private String scUnderlyAsset;
    private String tcUnderlyAsset;
    private String enAsset;
    private String scAsset;
    private String tcAsset;

    private String eventReminder;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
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

    public Double getNav() {
        return nav;
    }

    public void setNav(Double nav) {
        this.nav = nav;
    }

    public Double getPrem() {
        return prem;
    }

    public void setPrem(Double prem) {
        this.prem = prem;
    }

    public String getEnUnderlyAsset() {
        return enUnderlyAsset;
    }

    public void setEnUnderlyAsset(String enUnderlyAsset) {
        this.enUnderlyAsset = enUnderlyAsset;
    }

    public String getScUnderlyAsset() {
        return scUnderlyAsset;
    }

    public void setScUnderlyAsset(String scUnderlyAsset) {
        this.scUnderlyAsset = scUnderlyAsset;
    }

    public String getTcUnderlyAsset() {
        return tcUnderlyAsset;
    }

    public void setTcUnderlyAsset(String tcUnderlyAsset) {
        this.tcUnderlyAsset = tcUnderlyAsset;
    }

    public String getEnAsset() {
        return enAsset;
    }

    public void setEnAsset(String enAsset) {
        this.enAsset = enAsset;
    }

    public String getScAsset() {
        return scAsset;
    }

    public void setScAsset(String scAsset) {
        this.scAsset = scAsset;
    }

    public String getTcAsset() {
        return tcAsset;
    }

    public void setTcAsset(String tcAsset) {
        this.tcAsset = tcAsset;
    }

    public String getUnderlyAssetName() {
        String name = null;
        int lang = ResManager.getLanguage();
        if (lang == ResManager.TC) {
            name = this.getTcUnderlyAsset();
            if ((name == null) || ((name.trim().equalsIgnoreCase("")))) {
                name = this.getEnUnderlyAsset();
            }
        } else if (lang == ResManager.SC) {
            name = this.getScUnderlyAsset();
            if ((name == null) || ((name.trim().equalsIgnoreCase("")))) {
                name = this.getEnUnderlyAsset();
            }
        } else if (lang == ResManager.ENG) {
            name = this.getEnUnderlyAsset();
        }

        if (name == null) {
            name = "";
        }
        return name;
    }

    public String getAssetName() {
        String name = null;
        int lang = ResManager.getLanguage();
        if (lang == ResManager.TC) {
            name = this.getTcAsset();
            if ((name == null) || ((name.trim().equalsIgnoreCase("")))) {
                name = this.getEnAsset();
            }
        } else if (lang == ResManager.SC) {
            name = this.getScAsset();
            if ((name == null) || ((name.trim().equalsIgnoreCase("")))) {
                name = this.getEnAsset();
            }
        } else if (lang == ResManager.ENG) {
            name = this.getEnAsset();
        }

        if (name == null) {
            name = "";
        }
        return name;
    }

    public String getEventReminder() {
        return eventReminder;
    }

    public void setEventReminder(String eventReminder) {
        this.eventReminder = eventReminder;
    }

}
