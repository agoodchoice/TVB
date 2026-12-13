package com.etnet.ui.chart;

import java.util.Date;

import org.jfree.data.xy.DefaultHighLowDataset;

public class DummyRangeOHLCDataset extends DefaultHighLowDataset {

    private static double[] dummyValue = new double[1];
    private int dummyRangeStart = 0;
    private int dummyRangeCount = 0;
    private DefaultHighLowDataset dataset;

    public DummyRangeOHLCDataset(DefaultHighLowDataset realDataset, int dummyRangeStart, int dummyRangeCount) {
        super(realDataset.getSeriesKey(0), new Date[1], dummyValue, dummyValue, dummyValue, dummyValue, dummyValue);
        setDummyRange(realDataset, dummyRangeStart, dummyRangeCount);
    }

    public DefaultHighLowDataset getRealDataset() {
        return dataset;
    }

    public int getDummyRangeStart() {
        return dummyRangeStart;
    }

    public int getDummyRangeCount() {
        return dummyRangeCount;
    }

    public void setDummyRange(DefaultHighLowDataset realDataset, int dummyRangeStart, int dummyRangeCount) {
        if (dummyRangeStart < 0) {
            return;
            // throw new IllegalArgumentException("Arg dummyRangeStart is less than 0");
        }
        if (dummyRangeStart + dummyRangeCount > realDataset.getItemCount(0)) {
            return;
            // throw new IllegalArgumentException("Dummy range is out of the real datasest range");
        }
        this.dummyRangeStart = dummyRangeStart;
        this.dummyRangeCount = dummyRangeCount;
        this.dataset = realDataset;
    }

    public Number getX(int series, int item) {
        return dataset.getX(0, item + dummyRangeStart);
    }

    public Date getXDate(int series, int item) {
        return dataset.getXDate(0, item + dummyRangeStart);
    }

    public void Add(int series, Date date, Double high, Double low, Double close, Double open, Long volume) {
        dataset.Add(series, date, high, low, close, open, volume);
    }

    public void update(int series, int item, Date date, Double high, Double low, Double close, Double open, Long volume) {
        dataset.update(series, item - dummyRangeStart, date, high, low, close, open, volume);
    }

    public Number getHigh(int series, int item) {
        return dataset.getHigh(series, item + dummyRangeStart);
    }

    public Number getLow(int series, int item) {
        return dataset.getLow(series, item + dummyRangeStart);
    }

    public Number getOpen(int series, int item) {
        return dataset.getOpen(series, item + dummyRangeStart);
    }

    public Number getClose(int series, int item) {
        return dataset.getClose(series, item + dummyRangeStart);
    }

    public Number getVolume(int series, int item) {
        return dataset.getVolume(series, item + dummyRangeStart);
    }

    public int getItemCount(int series) {
        return this.dummyRangeCount;
    }
}