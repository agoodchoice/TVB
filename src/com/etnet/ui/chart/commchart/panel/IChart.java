package com.etnet.ui.chart.commchart.panel;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;

import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.ui.chart.commchart.bean.ChartMainDataInfo;

public interface IChart {
    public final static int HAND = 0;
    public final static int RECORD_SELECTOR = 1;
    public final static int VALUE_CURSOR = 2;

    public static final String TIME_TYPE_1_MIN = "1 minute chart";
    public static final String TIME_TYPE_5_MIN = "5 minute chart";
    public static final String TIME_TYPE_15_MIN = "15 minute chart";
    public static final String TIME_TYPE_30_MIN = "30 minute chart";
    public static final String TIME_TYPE_HOUR = "hour chart";
    public static final String TIME_TYPE_DAILY = "daily chart";
    public static final String TIME_TYPE_DAILY_2DAYS = "daily chart 2Days";
    public static final String TIME_TYPE_WEEKLY = "weekly chart";
    public static final String TIME_TYPE_MONTHLY = "monthly chart";

    public static final String SHAPE_TYPE_CANDLESTICK = "candlestick renderer";
    public static final String SHAPE_TYPE_HIGH_LOW = "high low renderer";
    public static final String SHAPE_TYPE_LINE = "line renderer";
    public static final String SHAPE_TYPE_AREA = "area renderer";

    public static final String CHART_TYPE_STOCK = "stock chart";
    public static final String CHART_TYPE_INDEX = "index chart";
    public static final String CHART_TYPE_FUTURE = "future chart";

    public static final String CHART_MODEL_NORMAL = "normal chart";
    public static final String CHART_MODEL_COMPARE = "compare chart";
    public static final String CHART_MODEL_TVB_COMPARE = "tvb compare chart";

    public static final String CHART_GRID_LINES = "grid line";
    public static final String CHART_VERTICAL_GRID_LINES = "vertical line";
    public static final String CHART_HORIZONTAL_GRID_LINES = "horizontal line";

    public static final String CHART_SHOW_DUAL = "show dual";
    public static final String CHART_SHOW_SINGLE = "show single";


//'!DJI'
//'!SPX'
//'UKX',
//'PX1',
//'DAX',

//    public static final ArrayList<String> forexList =  new ArrayList<String>(){{
//    	add("!DJI-R");
//    	add("!SPX-R");
//    	add("UKX-D");
//    	add("PX1-R");
//    	add("DAX-R");
//    	
//    	add("DTRSYYC_USDT-1M");
//    	add("DTRSYYC_USDT-2Y");
//    	add("DTRSYYC_USDT-10Y");
//    	add("DTRSYYC_USDT-30Y");
//    }
//    };
//	forexList.add("!DJI-R");
//	forexList.add("!SPX-R");
//	forexList.add("UKX-D");
//	forexList.add("PX1-R");
//	forexList.add("DAX-R");
//	
//	forexList.add("DTRSYYC_USDT-1M");
//	forexList.add("DTRSYYC_USDT-2Y");
//	forexList.add("DTRSYYC_USDT-10Y");
//	forexList.add("DTRSYYC_USDT-30Y");
	
    public void initData();

    public void createGUI();

    public void setDataset(Map<String, ChartMainDataInfo> codeToMainDataInfoMap);

    public void update(ChartData chartData);

    public void refresh();

    public Set<String> getFieldSet();

    public Map<String, Boolean> getHttpFlagMap();
}
