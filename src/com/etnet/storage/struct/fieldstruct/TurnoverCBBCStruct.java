package com.etnet.storage.struct.fieldstruct;

/**
 * @classname : TurnoverCBBC.java
 * @author : chris
 * @version :
 * @data : 2010-1-26
 */
public class TurnoverCBBCStruct {
    private Long allTurnover;
    private Long bullTurnover;
    private Long bearTurnover;
    private Double bullPercent;
    private Double bearPercent;

    public Long getAllTurnover() {
        return allTurnover;
    }

    public void setAllTurnover(Long allTurnover) {
        this.allTurnover = allTurnover;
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

    public Double getBullPercent() {
        return bullPercent;
    }

    public void setBullPercent(Double bullPercent) {
        this.bullPercent = bullPercent;
    }

    public Double getBearPercent() {
        return bearPercent;
    }

    public void setBearPercent(Double bearPercent) {
        this.bearPercent = bearPercent;
    }

}
