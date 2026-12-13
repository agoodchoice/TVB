package com.etnet.ui.chart.compare;

import java.util.Date;
import java.util.List;

import org.jfree.chart.axis.SegmentedTimeline;

import com.etnet.ui.chart.IncludedTimeLine;
import com.etnet.ui.chart.commchart.bean.ChartDataUtil;

public class IQCompareChartUtil {

    public static IncludedTimeLine createIncludedTimeLine(String timeType, List<Date> existedTimeList) {
        IncludedTimeLine includedTimeLine;
        if (ChartDataUtil.isEqualDayTimeType(timeType)) {
            includedTimeLine = new IncludedTimeLine(SegmentedTimeline.DAY_SEGMENT_SIZE, SegmentedTimeline
                    .firstMondayAfter1900(), existedTimeList);
        } else if (ChartDataUtil.isEqualMinuteTimeType(timeType)) {
            includedTimeLine = new IncludedTimeLine(SegmentedTimeline.MINUTE_SEGMENT_SIZE, SegmentedTimeline
                    .firstMondayAfter1900(), existedTimeList);
        } else {
            includedTimeLine = new IncludedTimeLine(SegmentedTimeline.DAY_SEGMENT_SIZE, SegmentedTimeline
                    .firstMondayAfter1900(), existedTimeList);
        }
        return includedTimeLine;
    }
}
