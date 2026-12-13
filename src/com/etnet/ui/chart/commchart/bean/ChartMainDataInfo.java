package com.etnet.ui.chart.commchart.bean;

import org.jfree.data.xy.DefaultHighLowDataset;

public class ChartMainDataInfo {
    private DefaultHighLowDataset priceDataset;
    private DefaultHighLowDataset precentDataset;
    private Boolean updateFlag;
    private Double datasetMax;
    private Integer dataCount;

    public DefaultHighLowDataset getPriceDataset() {
        return priceDataset;
    }

    public void setPriceDataset(DefaultHighLowDataset priceDataset) {
        this.priceDataset = priceDataset;
    }

    public DefaultHighLowDataset getPrecentDataset() {
        return precentDataset;
    }

    public void setPrecentDataset(DefaultHighLowDataset precentDataset) {
        this.precentDataset = precentDataset;
    }

    public Boolean getUpdateFlag() {
        return updateFlag;
    }

    public void setUpdateFlag(Boolean updateFlag) {
        this.updateFlag = updateFlag;
    }

    public Double getDatasetMax() {
        return datasetMax;
    }

    public void setDatasetMax(Double datasetMax) {
        this.datasetMax = datasetMax;
    }

    public Integer getDataCount() {
        return dataCount;
    }

    public void setDataCount(Integer dataCount) {
        this.dataCount = dataCount;
    }
}
