package com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler;

import java.util.Date;
import java.util.List;

import org.jfree.chart.axis.DateAxis;
import org.jfree.ui.RectangleEdge;

import com.etnet.ui.chart.commchart.common.ETChartVisibleRangeModel;
import com.etnet.ui.chart.commchart.panel.IChart;

public class FiveXDateHandler extends AbstractDateAxisHandler {

    public FiveXDateHandler(DateAxis dateAxis, ETChartVisibleRangeModel visibleRangeModel) {
        super(dateAxis, visibleRangeModel);
    }

    @Override
    public String getTimeType() {
        return IChart.TIME_TYPE_5_MIN;
    }

    @Override
    protected TickInfo handleData(List<Date> timeList, RectangleEdge edge) {
        Date prevDate = null;
        for (int i = 0; i < timeList.size(); i++) {
            Date date = timeList.get(i);
            super.rule3FirstRow(date, prevDate, edge);
            super.rule3SecondRow(date, prevDate, edge);
            prevDate = date;
        }
        return super.tickInfo;
    }

}
