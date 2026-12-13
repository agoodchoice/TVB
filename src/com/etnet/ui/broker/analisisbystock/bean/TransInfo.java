package com.etnet.ui.broker.analisisbystock.bean;

import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeBroStruct;
import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeStkStruct;

public class TransInfo {
    private Long volume;

    private Double average;
    private Long buyVolume;
    private Long sellVolume;
    private Long differVolume;
    private Double buyTurnover;
    private Double sellTurnover;
    private Double differTurnover;

    private Double turnover;
    private String type;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Double getTurnover() {
        return turnover;
    }

    public void setTurnover(Double turnover) {
        this.turnover = turnover;
    }

    public Long getVolume() {
        return volume;
    }

    public void setVolume(Long volume) {
        this.volume = volume;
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

    public void update(SpeStkStruct struct) {
        Long volume = struct.getVolume();
        if (volume != null) {
            this.volume = volume;
        }

        Double average = struct.getAverage();
        if (average != null) {
            this.average = average;
        }

        Long buyVolume = struct.getBuyVolume();
        if (buyVolume != null) {
            this.buyVolume = buyVolume;
        }

        Long sellVolume = struct.getSellVolume();
        if (sellVolume != null) {
            this.sellVolume = sellVolume;
        }

        Long differVolume = struct.getDifferVolume();
        if (differVolume != null) {
            this.differVolume = differVolume;
        }

        Double buyTurnover = struct.getBuyTurnover();
        if (buyTurnover != null) {
            this.buyTurnover = buyTurnover;
        }

        Double sellTurnover = struct.getSellTurnover();
        if (sellTurnover != null) {
            this.sellTurnover = sellTurnover;
        }

        Double differTurnover = struct.getDifferTurnover();
        if (differTurnover != null) {
            this.differTurnover = differTurnover;
        }

        Double turnover = struct.getTurnover();
        if (turnover != null) {
            this.turnover = turnover;
        }
    }

    public void update(SpeBroStruct struct) {
        Long volume = struct.getVolume();
        if (volume != null) {
            this.volume = volume;
        }

        Double average = struct.getAverage();
        if (average != null) {
            this.average = average;
        }

        Long buyVolume = struct.getBuyVolume();
        if (buyVolume != null) {
            this.buyVolume = buyVolume;
        }

        Long sellVolume = struct.getSellVolume();
        if (sellVolume != null) {
            this.sellVolume = sellVolume;
        }

        Long differVolume = struct.getDifferVolume();
        if (differVolume != null) {
            this.differVolume = differVolume;
        }

        Double buyTurnover = struct.getBuyTurnover();
        if (buyTurnover != null) {
            this.buyTurnover = buyTurnover;
        }

        Double sellTurnover = struct.getSellTurnover();
        if (sellTurnover != null) {
            this.sellTurnover = sellTurnover;
        }

        Double differTurnover = struct.getDifferTurnover();
        if (differTurnover != null) {
            this.differTurnover = differTurnover;
        }

        Double turnover = struct.getTurnover();
        if (turnover != null) {
            this.turnover = turnover;
        }

        String type = struct.getType();
        if (type != null) {
            this.type = type;
        }
    }
}
