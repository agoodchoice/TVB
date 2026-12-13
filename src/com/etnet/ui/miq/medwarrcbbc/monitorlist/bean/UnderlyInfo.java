package com.etnet.ui.miq.medwarrcbbc.monitorlist.bean;

import java.util.Map;

import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.TurnoverCBBCStruct;
import com.etnet.storage.struct.fieldstruct.TurnoverWarrStruct;
import com.etnet.ui.ResManager;

public class UnderlyInfo {
    private String code;
    private String tcName;
    private String scName;
    private String enName;
    private Double nominal;
    private Double change;
    private Double perChange;
    private Double high;
    private Double low;
    private Long turnover;
    private Double close;
    private TurnoverCBBCStruct turnoverCBBCStruct;
    private TurnoverWarrStruct turnoverWarrStruct;

    public void update(QuoteStruct struct) {

        String code = struct.getCode();
        if (code.equalsIgnoreCase(this.getCode())) {
            Map<String, Object> map = struct.getFieldValueMap();
            Object obj = null;
            String name = null;
            Double nominal = null;
            Double change = null;
            Double perChange = null;
            Double high = null;
            Double low = null;
            Long turnover = null;
            Double close = null;

            obj = map.get(ResManager.getFieldID("nameTChi"));
            if (obj != null) {
                name = obj.toString();
                this.setTcName(name);
            }

            obj = map.get(ResManager.getFieldID("nameSChi"));
            if (obj != null) {
                name = obj.toString();
                this.setScName(name);
            }

            obj = map.get(ResManager.getFieldID("nameEng"));
            if (obj != null) {
                name = obj.toString();
                this.setEnName(name);
            }

            obj = map.get(ResManager.getFieldID("nominal"));
            if (obj != null) {
                nominal = (Double) obj;
                this.setNominal(nominal);
            }

            obj = map.get(ResManager.getFieldID("change"));
            if (obj != null) {
                change = (Double) obj;
                this.setChange(change);
            }

            obj = map.get(ResManager.getFieldID("perChange"));
            if (obj != null) {
                perChange = (Double) obj;
                perChange = perChange / 100;
                this.setPerChange(perChange);
            }

            obj = map.get(ResManager.getFieldID("high"));
            if (obj != null) {
                high = (Double) obj;
                this.setHigh(high);
            }

            obj = map.get(ResManager.getFieldID("low"));
            if (obj != null) {
                low = (Double) obj;
                this.setLow(low);
            }

            obj = map.get(ResManager.getFieldID("turnover"));
            if (obj != null) {
                turnover = (Long) obj;
                this.setTurnover(turnover);
            }

            obj = map.get(ResManager.getFieldID("close"));
            if (obj != null) {
                close = (Double) obj;
                this.setClose(close);
            }

            obj = map.get(ResManager.getFieldID("UnderlyingWARTurnover"));
            if (obj != null) {
                TurnoverWarrStruct barStruct = (TurnoverWarrStruct) obj;
                this.setTurnoverWarrStruct(barStruct);
            }
            obj = map.get(ResManager.getFieldID("UnderlyingCBBCTurnover"));
            if (obj != null) {
                TurnoverCBBCStruct barStruct = (TurnoverCBBCStruct) obj;
                this.setTurnoverCBBCStruct(barStruct);
            }
        }
    }

    public String getName() {
        String name = null;
        switch (ResManager.getLanguage()) {
        case ResManager.TC: {
            name = this.getTcName();
            break;
        }
        case ResManager.SC: {
            name = this.getScName();
            break;
        }
        case ResManager.ENG: {
            name = this.getEnName();
            break;
        }
        }

        if ((name == null) || (name.trim().equals(""))) {
            name = this.getEnName();
        }

        if (name == null) {
            name = "";
        }

        return name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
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

    public void setEnName(String enName) {
        this.enName = enName;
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

    public Double getPerChange() {
        return perChange;
    }

    public void setPerChange(Double perChange) {
        this.perChange = perChange;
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

    public TurnoverWarrStruct getTurnoverWarrStruct() {
        return turnoverWarrStruct;
    }

    public void setTurnoverWarrStruct(TurnoverWarrStruct turnoverWarrStruct) {
        this.turnoverWarrStruct = turnoverWarrStruct;
    }

    public TurnoverCBBCStruct getTurnoverCBBCStruct() {
        return turnoverCBBCStruct;
    }

    public void setTurnoverCBBCStruct(TurnoverCBBCStruct turnoverCBBCStruct) {
        this.turnoverCBBCStruct = turnoverCBBCStruct;
    }

    public void clearData() {
        this.tcName = null;
        this.scName = null;
        this.enName = null;
        this.nominal = null;
        this.change = null;
        this.perChange = null;
        this.high = null;
        this.low = null;
        this.turnover = null;
        this.close = null;
        this.turnoverCBBCStruct = null;
        this.turnoverWarrStruct = null;
    }
}
