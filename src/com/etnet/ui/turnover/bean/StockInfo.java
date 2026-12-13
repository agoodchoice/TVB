package com.etnet.ui.turnover.bean;

public class StockInfo {
    String code;
    String enName;
    String scName;
    String tcName;
    Long callTurnover;
    Long putTurnover;
    Long warAllTurnover;
    Long bullTurnover;
    Long bearTurnover;
    Long cbbcAllTurnover;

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

    public Long getWarAllTurnover() {
        return warAllTurnover;
    }

    public void setWarAllTurnover(Long allTurnover) {
        this.warAllTurnover = allTurnover;
    }

    public Long getBullTurnover() {
        return bullTurnover;
    }

    public void setBullTurnover(Long bullTurnover) {
        this.bullTurnover = bullTurnover;
    }

    public Long getBearTurnover() {
        return bearTurnover;
    }

    public void setBearTurnover(Long bearTurnover) {
        this.bearTurnover = bearTurnover;
    }

    public Long getCbbcAllTurnover() {
        return cbbcAllTurnover;
    }

    public void setCbbcAllTurnover(Long cbbcAllTurnover) {
        this.cbbcAllTurnover = cbbcAllTurnover;
    }

    public String toString() {
        return code;
    }
}
