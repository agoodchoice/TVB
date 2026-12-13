package com.etnet.ui.chart.commchart.panel.mini.builder;

import com.etnet.ui.chart.commchart.panel.mini.FutureMiniChartPanel;

public interface IFutureMiniChartWrapper {

    public enum ValueType {
        VOL, LAST, UNDERLYING, TIME
    }

    void refreshValue(ValueType valueType, Object value);

    void setChartPanel(FutureMiniChartPanel chartPanel);

    void clearValue();

}
