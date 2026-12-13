package com.etnet.storage.struct.fieldstruct.brokerstruct;

import java.util.List;

import com.etnet.storage.struct.fieldstruct.FieldStruct;

/**
 * @classname : AnalysisStruct.java
 * @author : chris
 * @version :
 * @data : 2010-3-11
 */
public class AnaStruct implements FieldStruct {
    private String indCode;
    private Double fundInflow;
    private List<Double> region;
    private Double turnover;
    private String date;
    private Double average;

    public String getIndCode() {
        return indCode;
    }

    public void setIndCode(String indCode) {
        this.indCode = indCode;
    }

    public Double getFundInflow() {
        return fundInflow;
    }

    public void setFundInflow(Double fundInflow) {
        this.fundInflow = fundInflow;
    }

    public List<Double> getRegion() {
        return region;
    }

    public void setRegion(List<Double> region) {
        this.region = region;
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

    public Double getAverage() {
        return average;
    }

    public void setAverage(Double average) {
        this.average = average;
    }

}
