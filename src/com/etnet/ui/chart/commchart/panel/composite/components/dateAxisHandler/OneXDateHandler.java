package com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler;

import org.jfree.chart.axis.DateAxis;

import com.etnet.ui.chart.commchart.common.ETChartVisibleRangeModel;
import com.etnet.ui.chart.commchart.panel.IChart;

public class OneXDateHandler extends FiveXDateHandler {

    public OneXDateHandler(DateAxis dateAxis, ETChartVisibleRangeModel visibleRangeModel) {
        super(dateAxis, visibleRangeModel);
    }

    @Override
    public String getTimeType() {
        return IChart.TIME_TYPE_1_MIN;
    }
}
