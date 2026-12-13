package com.etnet.storage.struct.fieldstruct.transstruct;

/**
 * Used in TransQueue
 * 
 * @classname : BlockTrade.java
 * @author : Chris
 * @version :
 * @date : 2009-12-15
 */

public class BlockTrade {
    private Long bidAMTurnover = Long.valueOf(0);
    private Long bidPMTurnover = Long.valueOf(0);
    private Long askAMTurnover = Long.valueOf(0);
    private Long askPMTurnover = Long.valueOf(0);

    private Long allTurnover = Long.valueOf(0);
    private Long allVolume = Long.valueOf(0);

    public Long getAllTurnover() {
        return allTurnover;
    }

    public Long getAllVolume() {
        return allVolume;
    }

    public Long getAskAMTurnover() {
        return askAMTurnover;
    }

    public Long getAskPMTurnover() {
        return askPMTurnover;
    }

    public Long getBidAMTurnover() {
        return bidAMTurnover;
    }

    public Long getBidPMTurnover() {
        return bidPMTurnover;
    }

    public void setAllTurnover(Long allTurnover) {
        this.allTurnover = allTurnover;
    }

    public void setAllVolume(Long allVolume) {
        this.allVolume = allVolume;
    }

    public void setAskAMTurnover(Long askAMTurnover) {
        this.askAMTurnover = askAMTurnover;
    }

    public void setAskPMTurnover(Long askPMTurnover) {
        this.askPMTurnover = askPMTurnover;
    }

    public void setBidAMTurnover(Long bidAMTurnover) {
        this.bidAMTurnover = bidAMTurnover;
    }

    public void setBidPMTurnover(Long bidPMTurnover) {
        this.bidPMTurnover = bidPMTurnover;
    }

    public void updateAllTurnover(Long allTurnover) {
        if (this.allTurnover == null)
            this.allTurnover = Long.valueOf(0);
        this.allTurnover += allTurnover;
    }

    public void updateAllVolume(Long allVolume) {
        if (this.allVolume == null)
            this.allVolume = Long.valueOf(0);
        this.allVolume += allVolume;
    }

    public void updateAskAMTurnover(Long askAMTurnover) {
        if (this.askAMTurnover == null)
            this.askAMTurnover = Long.valueOf(0);
        this.askAMTurnover += askAMTurnover;
    }

    public void updateAskPMTurnover(Long askPMTurnover) {
        if (this.askPMTurnover == null)
            this.askPMTurnover = Long.valueOf(0);
        this.askPMTurnover += askPMTurnover;
    }

    public void updateBidAMTurnover(Long bidAMTurnover) {
        if (this.bidAMTurnover == null)
            this.bidAMTurnover = Long.valueOf(0);
        this.bidAMTurnover += bidAMTurnover;
    }

    public void updateBidPMTurnover(Long bidPMTurnover) {
        if (this.bidPMTurnover == null)
            this.bidPMTurnover = Long.valueOf(0);
        this.bidPMTurnover += bidPMTurnover;
    }
}