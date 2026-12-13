package com.etnet.ui.marketoverview.bean;

import java.util.Map;

import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.BuySellBarStruct;
import com.etnet.storage.struct.fieldstruct.PriceUDStruct;
import com.etnet.ui.ResManager;

public class IndexInfo {
    private String level;
    private String code;
    private String enName;
    private String scName;
    private String tcName;
    private Double nominal;
    private Double change;
    private Double perChg;
    private Long turnover;
    private Double close;
    private Double high;
    private Double low;
    private BuySellBarStruct barStruct;
    private String hkTime;
    private PriceUDStruct priceUpDownStruct;

    public String getName() {
        switch (ResManager.getLanguage()) {
        case ResManager.TC:
            return this.getTcName();
        case ResManager.SC:
            return this.getScName();
        case ResManager.ENG:
            return this.getEnName();
        default:
            return "";
        }
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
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

    public Double getChange() {
        return change;
    }

    public void setChange(Double change) {
        this.change = change;
    }

    public Double getPerChg() {
        return perChg;
    }

    public void setPerChg(Double perChg) {
        this.perChg = perChg;
    }

    public Long getTurnover() {
        return turnover;
    }

    public void setTurnover(Long turnover) {
        this.turnover = turnover;
    }

    public Double getClose() {
        return close;
    }

    public void setClose(Double close) {
        this.close = close;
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

    public BuySellBarStruct getBarStruct() {
        return barStruct;
    }

    public void setBarStruct(BuySellBarStruct barStruct) {
        this.barStruct = barStruct;
    }

    public String getHkTime() {
        return hkTime;
    }

    public void setHkTime(String hkTime) {
        this.hkTime = hkTime;
    }

    public PriceUDStruct getPriceUpDownStruct() {
        return priceUpDownStruct;
    }

    public void setPriceUpDownStruct(PriceUDStruct priceUpDownStruct) {
        this.priceUpDownStruct = priceUpDownStruct;
    }

    public void update(QuoteStruct struct) {
        ResManager rm = ResManager.getInstance();
        Map<String, Object> map = struct.getFieldValueMap();

        String tcName = (String) map.get(rm.getFieldID("nameTChi"));
        Double nominal = (Double) map.get(rm.getFieldID("nominal"));
        Double change = (Double) map.get(rm.getFieldID("change"));
        Double perChg = (Double) map.get(rm.getFieldID("perChange"));
        Long turnover = (Long) map.get(rm.getFieldID("turnover"));
        Double close = (Double) map.get(rm.getFieldID("close"));
        Double high = (Double) map.get(rm.getFieldID("high"));
        Double low = (Double) map.get(rm.getFieldID("low"));
        String time = (String) map.get(rm.getFieldID("Time"));

        PriceUDStruct priceUpDownStruct = (PriceUDStruct) map.get(rm.getFieldID("PriceUpDown"));

        if (tcName != null) {
            this.setTcName(tcName);
        }
        if (nominal != null) {
            this.setNominal(nominal);
        }
        if ((change != null)) {
            this.setChange(change);
        }
        if (perChg != null) {
            this.setPerChg(perChg);
        }
        if (turnover != null) {
            this.setTurnover(turnover);
        }
        if (close != null) {
            this.setClose(close);
        }
        if (high != null) {
            this.setHigh(high);
        }
        if (low != null) {
            this.setLow(low);
        }
        if (time != null) {
            this.setHkTime(time);
        }
        if (priceUpDownStruct != null) {
            this.setPriceUpDownStruct(priceUpDownStruct);
        }
    }
}
