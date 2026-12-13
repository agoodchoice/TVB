package com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler;

import java.util.Date;
import java.util.List;

import org.jfree.chart.axis.DateAxis;
import org.jfree.ui.RectangleEdge;

import com.etnet.ui.chart.commchart.common.ETChartVisibleRangeModel;
import com.etnet.ui.chart.commchart.panel.IChart;

public class WeeklyXAxisHandler extends AbstractDateAxisHandler {

    public WeeklyXAxisHandler(DateAxis dateAxis, ETChartVisibleRangeModel visibleRangeModel) {
        super(dateAxis, visibleRangeModel);
    }

    @Override
    public TickInfo handleData(List<Date> timeList, RectangleEdge edge) {
        int visibleNum = visibleRangeModel.getVisibleCount();
        Date prevDate = null;
        for (int i = 0; i < timeList.size(); i++) {
            Date date = timeList.get(i);
            if (visibleNum > 20) {
                super.rule2FirstRow(date, prevDate, edge, true);
                super.rule2SecondRow(date, prevDate, edge);
            } else {
                super.rule1FirstRow(date, edge);
                super.rule1SecondRow(date, prevDate, edge);
            }
            prevDate = date;
        }
        return super.tickInfo;
    }

    @Override
    public String getTimeType() {
        return IChart.TIME_TYPE_WEEKLY;
    }

}
