package com.etnet.ui.sector.bean;

import com.etnet.ui.ResManager;

public class DTDCInfo {
    private String code;
    private String cnyCode;
    private String enName;
    private String scName;
    private String tcName;
    private Double hkdNominal;
    private Double cnyNominal;
    private Double hkd;
    private Double premAToH;
    private Double premHToA;
    private Long hkdTurnover;
    private Long cnyTurnover;
    private Long turnover;
    private Long hkdVol;
    private Long cnyVol;
    private String industryName;
    private Double hkdChange;
    private Double cnyChange;

    public Double getHkdChange() {
        return hkdChange;
    }

    public void setHkdChange(Double hkdChange) {
        this.hkdChange = hkdChange;
    }

    public Double getCnyChange() {
        return cnyChange;
    }

    public void setCnyChange(Double cnyChange) {
        this.cnyChange = cnyChange;
    }

    public String getIndustryName() {
        return industryName;
    }

    public void setIndustryName(String industryName) {
        this.industryName = industryName;
    }

    public Double getPremAToH() {
        return premAToH;
    }

    public void setPremAToH(Double premAToH) {
        this.premAToH = premAToH;
    }

    public Double getPremHToA() {
        return premHToA;
    }

    public void setPremHToA(Double premHToA) {
        this.premHToA = premHToA;
    }

    public Long getTurnover() {
        return turnover;
    }

    public void setTurnover(Long turnover) {
        this.turnover = turnover;
    }

    public Long getHkdVol() {
        return hkdVol;
    }

    public void setHkdVol(Long hkdVol) {
        this.hkdVol = hkdVol;
    }

    public Long getCnyVol() {
        return cnyVol;
    }

    public void setCnyVol(Long cnyVol) {
        this.cnyVol = cnyVol;
    }

    public String getName() {
        String name = null;
        if (ResManager.getLanguage() == ResManager.TC) {
            name = this.getTcName();
            if ((name == null) || ((name.trim().equalsIgnoreCase("")))) {
                name = this.getEnName();
            }
        } else if (ResManager.getLanguage() == ResManager.SC) {
            name = this.getScName();
            if ((name == null) || ((name.trim().equalsIgnoreCase("")))) {
                name = this.getEnName();
            }
        } else if (ResManager.getLanguage() == ResManager.ENG) {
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCnyCode() {
        return cnyCode;
    }

    public void setCnyCode(String cnyCode) {
        this.cnyCode = cnyCode;
    }

    public Double getHkdNominal() {
        return hkdNominal;
    }

    public void setHkdNominal(Double hkdNominal) {
        this.hkdNominal = hkdNominal;
    }

    public Double getCnyNominal() {
        return cnyNominal;
    }

    public void setCnyNominal(Double cnyNominal) {
        this.cnyNominal = cnyNominal;
    }

    public Double getHkd() {
        return hkd;
    }

    public void setHkd(Double hkd) {
        this.hkd = hkd;
    }

    public Long getHkdTurnover() {
        return hkdTurnover;
    }

    public void setHkdTurnover(Long hkdTurnover) {
        this.hkdTurnover = hkdTurnover;
    }

    public Long getCnyTurnover() {
        return cnyTurnover;
    }

    public void setCnyTurnover(Long cnyTurnover) {
        this.cnyTurnover = cnyTurnover;
    }
}
