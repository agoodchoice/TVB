package com.etnet.ui.memo.bean;

import java.util.Map;

import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;

public class Info {
    private String code;
    private String tcName;
    private String scName;
    private String enName;
    private String type;
    private Double exercisePrice;
    private Double callPrice;
    private Double chgToCallPrice;
    private Double perChgToCallPrice;
    private String lastTranDay;
    private Double GRatio;
    private Long issueQty;
    private Double issuePrice;
    private Double ERatio;
    private Double perIV;
    private Double perMoneyness;

    private UnderlyingInfo underlyingInfo = new UnderlyingInfo();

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

    public void setTcName(String issuerName) {
        this.tcName = issuerName;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Double getExercisePrice() {
        return exercisePrice;
    }

    public void setExercisePrice(Double exercisePrice) {
        this.exercisePrice = exercisePrice;
    }

    public Double getCallPrice() {
        return callPrice;
    }

    public void setCallPrice(Double callPrice) {
        this.callPrice = callPrice;
    }

    public Double getChgToCallPrice() {
        return chgToCallPrice;
    }

    public void setChgToCallPrice(Double chgToCallPrice) {
        this.chgToCallPrice = chgToCallPrice;
    }

    public Double getPerChgToCallPrice() {
        return perChgToCallPrice;
    }

    public void setPerChgToCallPrice(Double perChgToCallPrice) {
        this.perChgToCallPrice = perChgToCallPrice;
    }

    public String getLastTranDay() {
        return lastTranDay;
    }

    public void setLastTranDay(String lastTranDay) {
        this.lastTranDay = lastTranDay;
    }

    public Double getGRatio() {
        return GRatio;
    }

    public void setGRatio(Double ratio) {
        GRatio = ratio;
    }

    public Long getIssueQty() {
        return issueQty;
    }

    public void setIssueQty(Long issueQty) {
        this.issueQty = issueQty;
    }

    public Double getIssuePrice() {
        return issuePrice;
    }

    public void setIssuePrice(Double issuePrice) {
        this.issuePrice = issuePrice;
    }

    public Double getERatio() {
        return ERatio;
    }

    public void setERatio(Double ratio) {
        ERatio = ratio;
    }

    public Double getPerIV() {
        return perIV;
    }

    public UnderlyingInfo getUnderlyingInfo() {
        return underlyingInfo;
    }

    public void setUnderlyingInfo(UnderlyingInfo underlyingInfo) {
        this.underlyingInfo = underlyingInfo;
    }

    public void setPerIV(Double perIV) {
        this.perIV = perIV;
    }

    public Double getPerMoneyness() {
        return perMoneyness;
    }

    public void setPerMoneyness(Double perMoneyness) {
        this.perMoneyness = perMoneyness;
    }

    public void update(QuoteStruct struct) {
        Map<String, Object> map = struct.getFieldValueMap();
        String tcName = (String) map.get(ResManager.getFieldID("nameTChi"));
        String scName = (String) map.get(ResManager.getFieldID("nameSChi"));
        String enName = (String) map.get(ResManager.getFieldID("nameEng"));
        String type = (String) map.get(ResManager.getFieldID("secType"));
        Double callPrice = (Double) map.get(ResManager.getFieldID("callPrice"));
        Double chgToCallPrice = (Double) map.get(ResManager.getFieldID("ChgToCallPrice"));
        Double perChgToCallPrice = (Double) map.get(ResManager.getFieldID("PerChgToCallPrice"));
        Double exercisePrice = (Double) map.get(ResManager.getFieldID("exercsePrice"));
        String lastTranDay = (String) map.get(ResManager.getFieldID("lastTradingDate"));
        Double GRatio = (Double) map.get(ResManager.getFieldID("gearingRatio"));
        Long issueQty = (Long) map.get(ResManager.getFieldID("unitsIssued"));
        Double issuePrice = (Double) map.get(ResManager.getFieldID("IssuePrice"));
        Double ERatio = (Double) map.get(ResManager.getFieldID("entitlementRatio"));
        Double perIV = (Double) map.get(ResManager.getFieldID("perIV"));
        Double perMoneyness = (Double) map.get(ResManager.getFieldID("PerMoneyness"));

        // System.out.println("");
        // System.out.println("code = " + code);
        // System.out.println("issuerName = " + issuerName);
        // System.out.println("type = " + type);
        // System.out.println("callPrice = " + callPrice);
        // System.out.println("chgToCallPrice = " + chgToCallPrice);
        // System.out.println("perChgToCallPrice = " + perChgToCallPrice);
        // System.out.println("exercisePrice = " + exercisePrice);
        // System.out.println("lastTranDay = " + lastTranDay);
        // System.out.println("GRatio = " + GRatio);
        // System.out.println("issueQty = " + issueQty);
        // System.out.println("issuePrice = " + issuePrice);
        // System.out.println("ERatio = " + ERatio);
        // System.out.println("perIV = " + perIV);
        // System.out.println("perMoneyness = " + perMoneyness);
        // System.out.println("");

        if (tcName != null) {
            this.setTcName(tcName);
        }
        if (scName != null) {
            this.setScName(scName);
        }
        if (enName != null) {
            this.setEnName(enName);
        }
        if (type != null) {
            this.setType(type);
        }
        if (callPrice != null) {
            this.setCallPrice(callPrice);
        }
        if (chgToCallPrice != null) {
            this.setChgToCallPrice(chgToCallPrice);
        }
        if (perChgToCallPrice != null) {
            this.setPerChgToCallPrice(perChgToCallPrice);
        }
        if (exercisePrice != null) {
            this.setExercisePrice(exercisePrice);
        }
        if (lastTranDay != null) {
            this.setLastTranDay(lastTranDay);
        }
        if (GRatio != null) {
            this.setGRatio(GRatio);
        }
        if (issueQty != null) {
            this.setIssueQty(issueQty);
        }
        if (issuePrice != null) {
            this.setIssuePrice(issuePrice);
        }
        if (ERatio != null) {
            this.setERatio(ERatio);
        }
        if (perIV != null) {
            this.setPerIV(perIV);
        }
        if (perMoneyness != null) {
            this.setPerMoneyness(perMoneyness);
        }
    }
}
