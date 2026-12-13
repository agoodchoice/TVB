package com.etnet.ui.chart.commchart.panel.mini.builder;

import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.mini.FutureMiniChartPanel;

public class FutureMiniChartBuilder {

    private IFutureMiniChartWrapper futureMiniChartWrapper;
    private String chartTimeType = IChart.TIME_TYPE_5_MIN;

    public IFutureMiniChartWrapper getfutureMiniChartWrapper() {
        return futureMiniChartWrapper;
    }

    public void setfutureMiniChartWrapper(IFutureMiniChartWrapper futureMiniChartWrapper) {
        this.futureMiniChartWrapper = futureMiniChartWrapper;
    }

    public String getChartTimeType() {
        return chartTimeType;
    }

    public void setChartTimeType(String chartTimeType) {
        this.chartTimeType = chartTimeType;
    }

    public FutureMiniChartPanel buildFullFutureChart() {
        FutureMiniChartPanel futureMiniChartPanel = new FutureMiniChartPanel(this.futureMiniChartWrapper,
                chartTimeType, true);
        futureMiniChartPanel.setTI("Vol", "", false);
        futureMiniChartPanel.addMouseMoveAction().setRefreshChartByXAixValue(true);
        futureMiniChartPanel.setxAxisFormat(ETChartUtil.getDateFormat_GMT8("HH:mm"));
        if (futureMiniChartWrapper != null) {
            futureMiniChartWrapper.setChartPanel(futureMiniChartPanel);
        }
        return futureMiniChartPanel;
    }

    public FutureMiniChartPanel buildSimpleFutureChart() {
        FutureMiniChartPanel futureMiniChartPanel = new FutureMiniChartPanel(this.futureMiniChartWrapper,
                chartTimeType, false);
        futureMiniChartPanel.setTI("", "", false);
        futureMiniChartPanel.setxAxisFormat(ETChartUtil.getDateFormat_GMT8("HH"));
        if (futureMiniChartWrapper != null) {
            futureMiniChartWrapper.setChartPanel(futureMiniChartPanel);
        }
        return futureMiniChartPanel;
    }

}
