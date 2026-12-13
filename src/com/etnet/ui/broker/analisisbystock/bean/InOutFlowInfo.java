package com.etnet.ui.broker.analisisbystock.bean;

import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeFlowStruct;

public class InOutFlowInfo {
    private String code;
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    private Double average;
    private Double flow;
    private Long volume;
    private Double volumeRate;
    private Double turnover;

    public Double getTurnover() {
        return turnover;
    }

    public void setTurnover(Double turnover) {
        this.turnover = turnover;
    }

    private Double turnoverRate;

    public Double getTurnoverRate() {
        return turnoverRate;
    }

    public void setTurnoverRate(Double turnoverRate) {
        this.turnoverRate = turnoverRate;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Double getAverage() {
        return average;
    }

    public void setAverage(Double average) {
        this.average = average;
    }

    public Double getFlow() {
        return flow;
    }

    public void setFlow(Double flow) {
        this.flow = flow;
    }

    public Long getVolume() {
        return volume;
    }

    public void setVolume(Long volume) {
        this.volume = volume;
    }

    public Double getVolumeRate() {
        return volumeRate;
    }

    public void setVolumeRate(Double volumeRate) {
        this.volumeRate = volumeRate;
    }

    public void update(SpeFlowStruct struct) {
        Double flow = struct.getFlow();
        if (flow != null) {
            this.flow = flow;
        }
        Double average = struct.getAverage();
        if (average != null) {
            this.average = average;
        }
        Long volume = struct.getVolume();
        if (volume != null) {
            this.volume = volume;
        }
        Double volumeRate = struct.getVolumeRate();
        if (volumeRate != null) {
            this.volumeRate = volumeRate / 100;
        }
        Double turnover = struct.getTurnover();
        if (turnover != null) {
            this.turnover = turnover;
        }
        Double turnoverRate = struct.getTurnoverRate();
        if (turnoverRate != null) {
            this.turnoverRate = turnoverRate / 100;
        }
    }
}