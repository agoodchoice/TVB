package com.etnet.ui.memo.bean;

import java.util.Map;

import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;

public class UnderlyingInfo {
    private String code;
    private String tcName;
    private String scName;
    private String enName;
    private Double nominal;
    private Double perChg;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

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

    public Double getPerChg() {
        return perChg;
    }

    public void setPerChg(Double perChg) {
        this.perChg = perChg;
    }

    public void update(QuoteStruct struct) {
        Map<String, Object> map = struct.getFieldValueMap();
        String tcName = (String) map.get(ResManager.getFieldID("nameTChi"));
        String scName = (String) map.get(ResManager.getFieldID("nameSChi"));
        String enName = (String) map.get(ResManager.getFieldID("nameEng"));
        Double nominal = (Double) map.get(ResManager.getFieldID("nominal"));
        Double perChg = (Double) map.get(ResManager.getFieldID("perChange"));

        if (tcName != null) {
            this.setTcName(tcName);
        }
        if (scName != null) {
            this.setScName(scName);
        }
        if (enName != null) {
            this.setEnName(enName);
        }
        if (nominal != null) {
            this.setNominal(nominal);
        }
        if (perChg != null) {
            this.setPerChg(perChg);
        }
    }
}
