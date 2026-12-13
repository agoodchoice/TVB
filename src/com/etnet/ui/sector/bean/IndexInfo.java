package com.etnet.ui.sector.bean;

import java.util.Map;

import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;

public class IndexInfo {
    String code;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Double getNominal() {
        return nominal;
    }

    public void setNominal(Double nominal) {
        this.nominal = nominal;
    }

    public Double getChange() {
        return change;
    }

    public void setChange(Double change) {
        this.change = change;
    }

    public Double getChangePercent() {
        return changePercent;
    }

    public void setChangePercent(Double changePercent) {
        this.changePercent = changePercent;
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

    Double nominal;
    Double change;
    Double changePercent;
    Double high;
    Double low;
    Long turnover;

    public void update(QuoteStruct struct) {
        Map<String, Object> map = struct.getFieldValueMap();
        Double nominal = (Double) map.get(ResManager.getFieldID("nominal"));
        if (nominal != null) {
            this.nominal = nominal;
        }
        Double change = (Double) map.get(ResManager.getFieldID("change"));
        if (change != null) {
            this.change = change;
        }
        Double changePercent = (Double) map.get(ResManager.getFieldID("perChange"));
        if (changePercent != null) {
            this.changePercent = changePercent / 100;
        }
        Double high = (Double) map.get(ResManager.getFieldID("high"));
        if (high != null) {
            this.high = high;
        }
        Double low = (Double) map.get(ResManager.getFieldID("low"));
        if (low != null) {
            this.low = low;
        }
        Long turnover = (Long) map.get(ResManager.getFieldID("turnover"));
        if (turnover != null) {
            this.turnover = turnover;
        }
    }

    public void clear() {
        nominal = null;
        change = null;
        changePercent = null;
        high = null;
        low = null;
        turnover = null;
    }

    public Long getTurnover() {
        return turnover;
    }

    public void setTurnover(Long turnover) {
        this.turnover = turnover;
    }
}
