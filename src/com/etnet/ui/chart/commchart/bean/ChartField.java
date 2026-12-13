package com.etnet.ui.chart.commchart.bean;

import com.etnet.client.StaticConst;
import com.etnet.ui.chart.commchart.panel.IChart;

public class ChartField {

    public static final String DAILY_CHART_FIELD_STOCK = "I100";
    public static final String DAILY_CHART_FIELD_INDEX = "I100";

    public static String getCompositeChartField(String timeType, String chartType, boolean isMiniChart) {
        if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_1_MIN)) {
            if (isMiniChart) {
                return "I1S1";
            }
            return "I1";
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_5_MIN)) {
            if (isMiniChart) {
                return "I5S1";
            }
            return "I5S2";
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_15_MIN)) {
            if (isMiniChart) {
                return "I15S1";
            }
            return "I15";
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_30_MIN)) {
            if (isMiniChart) {
                return "I30S1";
            }
            return "I30";
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_HOUR)) {
            if (isMiniChart) {
                return "I60S1";
            }
            return "I60";
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_DAILY)) {
            if (chartType.equals(IChart.CHART_TYPE_STOCK) || chartType.equals(IChart.CHART_TYPE_FUTURE)) {
                if (isMiniChart) {
                    return "I10030";
                }
                return "I100";
            } else if (chartType.equals(IChart.CHART_TYPE_INDEX)) {
                return "I103";
            }
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_WEEKLY)) {
            if (chartType.equals(IChart.CHART_TYPE_STOCK) || chartType.equals(IChart.CHART_TYPE_FUTURE)) {
                return "I101";
            } else if (chartType.equals(IChart.CHART_TYPE_INDEX)) {
                return "I104";
            }
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_MONTHLY)) {
            if (chartType.equals(IChart.CHART_TYPE_STOCK) || chartType.equals(IChart.CHART_TYPE_FUTURE)) {
                return "I102";
            } else if (chartType.equals(IChart.CHART_TYPE_INDEX)) {
                return "I105";
            }
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_DAILY_2DAYS)) {
        	return StaticConst.DAILY_LAST2_FID;
        }
        return "I100";
    }

}
