package com.etnet.ui.broker.bean;

import java.util.List;

import com.etnet.storage.struct.fieldstruct.brokerstruct.AnaStruct;
import com.etnet.ui.translog.Util;

public class IndustryAnaInfo {

    String industryCode;
    String industryAB;

    public final static int ORDERBY_INDUSTRYAB = 0;
    public final static int ORDERBY_FUNDINFLOW = 1;
    public final static int ORDERBY_TURNOVER = 2;
    public final static int ORDERBY_FIVEDAYAVGTURNOVER = 3;

    public String getIndustryAB() {
        return industryAB;
    }

    public void setIndustryAB(String industryAB) {
        this.industryAB = industryAB;
    }

    String industryName;
    Double fundInflow;

    public Double getFundInflow() {
        return fundInflow;
    }

    public void setFundInflow(Double fundInflow) {
        this.fundInflow = fundInflow;
    }

    List<Double> regionList;
    Double turnover;

    Double fiveDayAvgTurnover;

    public Double getFiveDayAvgTurnover() {
        return fiveDayAvgTurnover;
    }

    public void setFiveDayAvgTurnover(Double fiveDayAvgTurnover) {
        this.fiveDayAvgTurnover = fiveDayAvgTurnover;
    }

    String date;

    public String getIndustryCode() {
        return industryCode;
    }

    public void setIndustryCode(String industryCode) {
        this.industryCode = industryCode;
    }

    public String getIndustryName() {
        return industryName;
    }

    public void setIndustryName(String industryName) {
        this.industryName = industryName;
    }

    public List<Double> getRegionList() {
        return regionList;
    }

    public void setRegionList(List<Double> regionList) {
        this.regionList = regionList;
    }

    public Double getTurnover() {
        return turnover;
    }

    public void setTurnover(Double turnover) {
        this.turnover = turnover;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void update(AnaStruct struct) {
        if (industryName == null) {
            this.industryName = Util.getIndustryName(industryCode);
        }
        if (industryAB == null) {
            // Util.getIndustryName(industryCode, languageCode);
        }
        Double fundInflow = struct.getFundInflow();
        if (fundInflow != null) {
            this.fundInflow = fundInflow;
        }
        List<Double> regionList = struct.getRegion();
        if (regionList != null) {
            this.regionList = regionList;
        }
        Double turnover = struct.getTurnover();
        if (turnover != null) {
            this.turnover = turnover;
        }
        Double avgTurnover = struct.getAverage();
        if (avgTurnover != null) {
            this.fiveDayAvgTurnover = avgTurnover;
        }
        String date = struct.getDate();
        if (date != null) {
            this.date = date;
        }
    }
}
