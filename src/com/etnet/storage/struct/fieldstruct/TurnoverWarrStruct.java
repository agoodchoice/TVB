package com.etnet.storage.struct.fieldstruct;

/**
 * @classname : TurnoverWarrStruct.java
 * @author : chris
 * @version :
 * @data : 2010-1-26
 */
public class TurnoverWarrStruct {

    private Long allTurnover;
    private Long callTurnover;
    private Long putTurnover;
    private Double callPercent;
    private Double putPercent;

    public Long getAllTurnover() {
        return allTurnover;
    }

    public void setAllTurnover(Long allTurnover) {
        this.allTurnover = allTurnover;
    }

    public Long getCallTurnover() {
        return callTurnover;
    }

    public void setCallTurnover(Long callTurnover) {
        this.callTurnover = callTurnover;
    }

    public Long getPutTurnover() {
        return putTurnover;
    }

    public void setPutTurnover(Long putTurnover) {
        this.putTurnover = putTurnover;
    }

    public Double getCallPercent() {
        return callPercent;
    }

    public void setCallPercent(Double callPercent) {
        this.callPercent = callPercent;
    }

    public Double getPutPercent() {
        return putPercent;
    }

    public void setPutPercent(Double putPercent) {
        this.putPercent = putPercent;
    }

}
