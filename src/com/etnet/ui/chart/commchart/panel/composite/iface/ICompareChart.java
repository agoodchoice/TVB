package com.etnet.ui.chart.commchart.panel.composite.iface;

import java.util.Map;

import org.jfree.chart.plot.ETCombinedDomainXYPlot;

import com.etnet.ui.chart.commchart.bean.ChartMainDataInfo;

public interface ICompareChart {

    void createDataset(Map<String, ChartMainDataInfo> codeToMainDataInfoMap);

    void setTimeType(String timeType);

    ETCombinedDomainXYPlot getComparisonPlot();

    void setRatio(double ratio);

    void setCompareCode(String code);

    void setColor();

    void setFont();

    void clearData();

    void removeOverlay();

}
