package com.etnet.ui.marketoverview.bean;

import java.util.Map;

import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;

public class ForexInfo {
    private String code;
    private String enName;
    private String tcName;
    private String scName;
    private Double bid;
    private Double ask;
    private Double change;
    private Double perChg;
    private Double highestBid;
    private Double lowestAsk;
    private String time;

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

    public Double getChange() {
        return change;
    }

    public void setChange(Double change) {
        this.change = change;
    }

    public Double getBid() {
        return bid;
    }

    public void setBid(Double bid) {
        this.bid = bid;
    }

    public Double getAsk() {
        return ask;
    }

    public void setAsk(Double ask) {
        this.ask = ask;
    }

    public Double getPerChg() {
        return perChg;
    }

    public void setPerChg(Double perChg) {
        this.perChg = perChg;
    }

    public Double getHighestBid() {
        return highestBid;
    }

    public void setHighestBid(Double highestBid) {
        this.highestBid = highestBid;
    }

    public Double getLowestAsk() {
        return lowestAsk;
    }

    public void setLowestAsk(Double lowestAsk) {
        this.lowestAsk = lowestAsk;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void update(QuoteStruct struct) {
        Map<String, Object> map = struct.getFieldValueMap();
        // String enName = (String) map.get(ResManager.getFieldID("nameEng"));
        // String scName = (String) map.get(ResManager.getFieldID("nameSChi"));
        // String tcName = (String) map.get(ResManager.getFieldID("nameTChi"));
        Double bid = (Double) map.get(ResManager.getFieldID("bid"));
        Double ask = (Double) map.get(ResManager.getFieldID("ask"));
        Double change = (Double) map.get(ResManager.getFieldID("change"));
        Double perChg = (Double) map.get(ResManager.getFieldID("perChange"));
        Double highestBid = (Double) map.get(ResManager.getFieldID("high"));
        Double lowestAsk = (Double) map.get(ResManager.getFieldID("low"));
        String time = (String) map.get(ResManager.getFieldID("Time"));
        //
        // if (enName != null)
        // {
        // this.setEnName(enName);
        // }
        // if (scName != null)
        // {
        // this.setScName(scName);
        // }
        // if (tcName != null)
        // {
        // this.setTcName(tcName);
        // }
        if (bid != null) {
            this.setBid(bid);
        }
        if (ask != null) {
            this.setAsk(ask);
        }
        if (change != null) {
            this.setChange(change);
        }
        if (perChg != null) {
            this.setPerChg(perChg);
        }
        if (highestBid != null) {
            this.setHighestBid(highestBid);
        }
        if (lowestAsk != null) {
            this.setLowestAsk(lowestAsk);
        }
        if (time != null) {
            this.setTime(time);
        }
    }
}
