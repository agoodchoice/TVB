package com.etnet.storage.struct.fieldstruct.brokerstruct;

/**
 * @classname : SpeCodeStruct.java
 * @author : chris
 * @version :
 * @data : 2010-3-11
 */
public class SpeStkStruct {
    private String brokerCode;
    private Long volume;
    private Double turnover;
    private Double average;
    private Long buyVolume;
    private Long sellVolume;
    private Long differVolume;
    private Double buyTurnover;
    private Double sellTurnover;
    private Double differTurnover;

    public String getBrokerCode() {
        return brokerCode;
    }

    public void setBrokerCode(String brokerCode) {
        this.brokerCode = brokerCode;
    }

    public Long getVolume() {
        return volume;
    }

    public void setVolume(Long volume) {
        this.volume = volume;
    }

    public Double getTurnover() {
        return turnover;
    }

    public void setTurnover(Double turnover) {
        this.turnover = turnover;
    }

    public Double getAverage() {
        return average;
    }

    public void setAverage(Double average) {
        this.average = average;
    }

    public Long getBuyVolume() {
        return buyVolume;
    }

    public void setBuyVolume(Long buyVolume) {
        this.buyVolume = buyVolume;
    }

    public Long getSellVolume() {
        return sellVolume;
    }

    public void setSellVolume(Long sellVolume) {
        this.sellVolume = sellVolume;
    }

    public Long getDifferVolume() {
        return differVolume;
    }

    public void setDifferVolume(Long differVolume) {
        this.differVolume = differVolume;
    }

    public Double getBuyTurnover() {
        return buyTurnover;
    }

    public void setBuyTurnover(Double buyTurnover) {
        this.buyTurnover = buyTurnover;
    }

    public Double getSellTurnover() {
        return sellTurnover;
    }

    public void setSellTurnover(Double sellTurnover) {
        this.sellTurnover = sellTurnover;
    }

    public Double getDifferTurnover() {
        return differTurnover;
    }

    public void setDifferTurnover(Double differTurnover) {
        this.differTurnover = differTurnover;
    }

}
