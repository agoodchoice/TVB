package com.etnet.ui.sector.bean;

import java.util.Map;

import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;

public class HShareStockInfo {
    String stockCode;
    String enName;
    String scName;
    String tcName;
    Double nominal;
    Double perChange;
    Double closingPrice;
    Long turnover;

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

    public Double getClosingPrice() {
        return closingPrice;
    }

    public void setClosingPrice(Double closingPrice) {
        this.closingPrice = closingPrice;
    }

    public String getStockCode() {
        return stockCode;
    }

    public void setStockCode(String stockCode) {
        this.stockCode = stockCode;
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

    public Double getNominal() {
        return nominal;
    }

    public void setNominal(Double nominal) {
        this.nominal = nominal;
    }

    public Double getPerChange() {
        return perChange;
    }

    public void setPerChange(Double perChange) {
        this.perChange = perChange;
    }

    public Long getTurnover() {
        return turnover;
    }

    public void setTurnover(Long turnover) {
        this.turnover = turnover;
    }

    public AShareStockInfo getAShareInfo() {
        return aShareInfo;
    }

    public void setAShareInfo(AShareStockInfo shareInfo) {
        aShareInfo = shareInfo;
    }

    public ADRPerformanceInfo getAdrPerformanceInfo() {
        return adrPerformanceInfo;
    }

    public void setAdrPerformanceInfo(ADRPerformanceInfo adrPerformanceInfo) {
        this.adrPerformanceInfo = adrPerformanceInfo;
    }

    AShareStockInfo aShareInfo = new AShareStockInfo();
    ADRPerformanceInfo adrPerformanceInfo = new ADRPerformanceInfo();

    public boolean update(QuoteStruct struct) {
    	boolean isNominalChanged = false;
        Map<String, Object> map = struct.getFieldValueMap();
        String tcName = (String) map.get(ResManager.getFieldID("nameTChi"));
        if (tcName != null) {
            this.tcName = tcName;
        }
        String scName = (String) map.get(ResManager.getFieldID("nameSChi"));
        if (scName != null) {
            this.scName = scName;
        }
        String enName = (String) map.get(ResManager.getFieldID("nameEng"));
        if (enName != null) {
            this.enName = enName;
        }
        Double nominal = (Double) map.get(ResManager.getFieldID("nominal"));
        if (nominal != null) {
            this.nominal = nominal;
            isNominalChanged = true;
        }
        Double perChange = (Double) map.get(ResManager.getFieldID("perChange"));
        if (perChange != null) {
            this.perChange = perChange / 100;
        }
        Double closingPrice = (Double) map.get(ResManager.getFieldID("close"));
        if (closingPrice != null) {
            this.closingPrice = closingPrice;
        }
        Long turnover = (Long) map.get(ResManager.getFieldID("turnover"));
        if (turnover != null) {
            this.turnover = turnover;
        }
        return isNominalChanged;
    }
}
