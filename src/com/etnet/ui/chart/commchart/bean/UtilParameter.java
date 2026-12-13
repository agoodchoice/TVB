package com.etnet.ui.chart.commchart.bean;

import java.util.Date;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.axis.SegmentedTimeline;

public class UtilParameter {
    Date visibleStartValue;
    Date visibleEndValue;
    SegmentedTimeline timeline;
    ChartPanel chartPanel;
    int endDummyCount;

    public Date getVisibleStartValue() {
        return visibleStartValue;
    }

    public void setVisibleStartValue(Date visibleStartValue) {
        this.visibleStartValue = visibleStartValue;
    }

    public Date getVisibleEndValue() {
        return visibleEndValue;
    }

    public void setVisibleEndValue(Date visibleEndValue) {
        this.visibleEndValue = visibleEndValue;
    }

    public SegmentedTimeline getTimeline() {
        return timeline;
    }

    public void setTimeline(SegmentedTimeline timeline) {
        this.timeline = timeline;
    }

    public ChartPanel getChartPanel() {
        return chartPanel;
    }

    public void setChartPanel(ChartPanel chartPanel) {
        this.chartPanel = chartPanel;
    }

    public int getEndDummyCount() {
        return endDummyCount;
    }

    public void setEndDummyCount(int endDummyCount) {
        this.endDummyCount = endDummyCount;
    }
}
