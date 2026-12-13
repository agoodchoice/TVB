package com.etnet.ui.chart.commchart.panel.mini;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeSet;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.axis.DateTickMarkPosition;
import org.jfree.chart.axis.DateTickUnit;
import org.jfree.chart.axis.DateTickUnitType;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.SegmentedTimeline;
import org.jfree.chart.event.OverlayChangeListener;
import org.jfree.chart.panel.Overlay;
import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.ETXYPlot;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.Range;
import org.jfree.data.time.Minute;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.util.TextDrawUtil;

import com.etnet.client.IQClient;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.commchart.bean.ChartDataUtil;
import com.etnet.ui.chart.commchart.bean.ChartMainDataInfo;
import com.etnet.ui.chart.commchart.common.FixedLabelNumberAxis;
import com.etnet.ui.chart.commchart.common.IncludedTimeLine;
import com.etnet.ui.chart.commchart.common.NumberValueFormat;
import com.etnet.ui.chart.commchart.panel.GenerateTimeRange;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.composite.components.renderer.HighLowWaterRender;
import com.etnet.ui.chart.commchart.panel.mini.builder.IFutureMiniChartWrapper;
import com.etnet.ui.chart.commchart.panel.mini.builder.IFutureMiniChartWrapper.ValueType;
import com.etnet.ui.translog.Util;

/**
 * @author David
 * @version 1.0
 */
public class FutureMiniChartPanel extends CommonWithTIChartPanel {

    private static final long serialVersionUID = 1L;
    private Double premData;
    private String highStr;
    private String lowStr;
    private String premStr;
    private Map<String, ChartMainDataInfo> codeToMainDataInfoMap;
    private boolean autoFresh;
    private boolean isComputePrem;
    private TreeSet<String> realTimeAxisSet = new TreeSet<String>();
    private TreeSet<Date> totalTimeAxisSet = new TreeSet<Date>();
    private boolean isAHFTFuture;
    private boolean isShowTPlus1;
    private IFutureMiniChartWrapper futureMiniChartWrapper;
    private SimpleDateFormat xAxisFormat = new SimpleDateFormat("HH:mm");
    private FixedLabelNumberAxis premRangeAxis;
    private Color futureColor = new Color(75, 184, 60);
    private Color underlyingColor = new Color(251, 134, 44);
    private List<Date> xAxisDateList;
    private String futureCode = "";
    private String underlyingCode = "";

    public FutureMiniChartPanel(IFutureMiniChartWrapper futureMiniChartWrapper, String defaultTimeType,
            boolean isComputePrem) {
        super(defaultTimeType, IChart.SHAPE_TYPE_LINE, null);
        this.futureMiniChartWrapper = futureMiniChartWrapper == null ? new NullFutureMiniChartWrapper()
                : futureMiniChartWrapper;
        this.isComputePrem = isComputePrem;
        super.setChartLeftRightGap(8, 30);
        super.combinedPlot.getMainPlot().setRangeAxis(new FixedLabelNumberAxis() {
            private static final long serialVersionUID = 1L;

            public void configure() {
                super.configure();
                double lower = getLowerBound();
                double upper = getUpperBound();
                setRange(new Range(lower, upper), false, false);
                setAutoRangeIncludesZero(false);
                setLabelValueList(getYAixsPointByFixedNum(lower, upper, 4));
            }

            private List<Double> getYAixsPointByFixedNum(double lower, double upper, int pointNum) {
                double offset = (upper - lower) / pointNum;
                List<Double> yAxis = new ArrayList<Double>();
                for (int i = 0; i < pointNum; i++) {
                    yAxis.add(lower + offset * i);
                }
                yAxis.add(upper);
                return yAxis;
            }
        });
        if (this.isComputePrem) {
            createPremPlot();
        }
        super.setRefreshPeriod(500);
        super.chartPanel.setNeedDrawTi(false);
        super.mainChartDataAccess.setChartModel(IChart.CHART_MODEL_COMPARE);
    }

    private void createPremPlot() {
        Color gridLine2Color = ResManager.getColor("MainChartCommonCoordinateColor");
        Color normalTextColor = ResManager.getColor("MainChartInnerColor");
        Color bgColor = ResManager.getColor("MainChartGridColor");
        super.setCombinedPlotNum(2, false, false, normalTextColor, bgColor, gridLine2Color);
        premRangeAxis = new FixedLabelNumberAxis() {
            private static final long serialVersionUID = 1L;

            public void configure() {
                super.configure();
                double lower = getLowerBound();
                double upper = getUpperBound();
                double maxValue = Math.max(Math.abs(lower), Math.abs(upper));
                if (maxValue > 5) {
                    int offset = (int) (maxValue / 5) + 1;
                    maxValue = 5 * offset;
                }
                setRange(new Range(-maxValue, maxValue), false, false);
                List<Double> yAxis = new ArrayList<Double>();
                yAxis.add(-maxValue);
                yAxis.add(Double.valueOf(0));
                yAxis.add(maxValue);
                setLabelValueList(yAxis);
            }
        };
        ETXYPlot subplot = (ETXYPlot) this.combinedPlot.getSubplots().get(1);
        subplot.setRangeCrosshairVisible(true);
        subplot.setRangeAxis(0, premRangeAxis);
        super.setCombinePlotGap(15);
        super.getChartPanel().addOverlay(new FutureChartOverlay());
    }

    @Override
    public void changeSecCode(List<String> codeList) {
    	

    	
    	xAxisDateList = null;
        if (codeList != null && codeList.size() == 2) {
            
            // code_0 =HS1.201711
            String code0  = codeList.get(0);
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmm");
            if(code0 != null && code0.lastIndexOf(".") >0) {
                String[] codes= code0.split("\\.");
                if(codes != null & codes.length ==2 ){
                    futureCode = codes[0];
                    if(Util.isAHFTIndex(futureCode)  && IChart.TIME_TYPE_5_MIN.equalsIgnoreCase(this.getTimeType())) {
                        
                        
                        dateFormat.setTimeZone(IQClient.timeZone_GMT8);
                        String  tradeDay = StaticDataController.getToday_HK();
                        String  tradeDay_T1 = StaticDataController.getT1_TMR();
                        if(tradeDay != null && tradeDay_T1 != null){
                            tradeDay =  tradeDay + "1700";
                            tradeDay_T1 =  tradeDay_T1 + "0305";
                        }
                        
                        try {
                            Date beginDate = dateFormat.parse(tradeDay);
                            Date endDate = dateFormat.parse(tradeDay_T1);
                            xAxisDateList = GenerateTimeRange.generate(beginDate, endDate, 5 * 60000L);
                            xAxisDateList = new ArrayList<Date>(xAxisDateList);
                        } catch (ParseException e) {
                             e.printStackTrace();
                        }
                        
                    }
                }
            }
            
            if(xAxisDateList == null){
                xAxisDateList = GenerateTimeRange.generateFutureTimeRange(codeList.get(0), this.getTimeUnit());
            }
			
            this.futureCode = codeList.get(0);
            this.underlyingCode = codeList.get(1);
            super.changeSecCode(codeList);
        }
    }

    @Override
    public synchronized void update(ChartData chartData) {
        try {
            ChartData updateChartData = chartData;
            String code = chartData.getStockStock();
            // future underlying not begin to trade, not draw underlying chart
            if (!isAHFTFuture && code != null && code.equals(this.underlyingCode)
                    && chartData.getRealtime4LastRecord() != null) {
                Date beginTradeTime = GenerateTimeRange.getBeginTradingTimeByIndexOrStockCode(code);
                if (beginTradeTime != null) {
                    Date realDate = ChartDataUtil.getDateFormat(timeType).parse(chartData.getRealtime4LastRecord());
                    if (realDate.compareTo(beginTradeTime) < 0) {
                        return;
                    }
                }
            } else if (isAHFTFuture) { // handle T+1 chart.
                if (this.futureCode.equals(code)) {
                    // Handle T+1 not begin to trade , already change to T+1 screen , because storage layer keep the
                    // yesterday data, when T+1 begin to trade, can't fire data layer to clear yesterday data. so screen
                    // layer only do to filter yesterday data.
                    String tradeDay = StaticDataController.getToday_HK();
                    SortedMap<String, ChartMainStruct> dataMap = chartData.getMainMap().getMap();
                    if (dataMap.size() > 0) {
                        String firstTime = dataMap.firstKey();
                        // if first data is yesterday data, filter yesterday data.
                        if (firstTime.indexOf(tradeDay) == -1) {
                            updateChartData = chartData.copy();
                            Iterator<String> iterator = dataMap.keySet().iterator();
                            while (iterator.hasNext()) {
                                String time = iterator.next();
                                if (time.indexOf(tradeDay) == -1) {
                                    updateChartData.removeOneFromMainChart(time);
                                } else {
                                    break;
                                }
                            }
                        }
                    }
                } else if (this.underlyingCode.equals(code)) {//handle T+1 underlying.
                    if (xAxisDateList != null && xAxisDateList.size() > 1 && chartData.getMainMap().getMap().size() > 0) {
                        // The first one is begin trade time, so the second equal group time.
                        Date tPlus1FirstGroupTime = xAxisDateList.get(1);
                        String time = ChartDataUtil.getDateFormat(timeType).format(tPlus1FirstGroupTime);
                        ChartData newData = new ChartData();
                        newData.setStockStock(chartData.getStockStock());
                        newData.setRealtime4LastRecord(chartData.getRealtime4LastRecord());
                        String underlyingLastTime = chartData.getMainMap().getMap().lastKey();
                        newData.getMainMap().addToMap(time, chartData.getMainMap().getMap().get(underlyingLastTime));
                        updateChartData = newData;
                    }
                }
            }
            super.update(updateChartData);
        } catch (ParseException e) {
            //
        }
    }

    private boolean isHandle() {
        if (isAHFTFuture && !isShowTPlus1) {
            return false;
        }
        return true;
    }

    protected void fireTiRefreshHandler() {
        if (!isHandle()) {
            return;
        }
        if (totalTimeAxisSet.size() > 0 && tiDataAcess.getTiDatasetMap() != null
                && tiDataAcess.getTiDatasetMap().get("Vol") != null
                && tiDataAcess.getTiDatasetMap().get("Vol").getSeries("Vol") != null) {
            if (this.autoFresh) {
                TimeSeries timeSeries = tiDataAcess.getTiDatasetMap().get("Vol").getSeries("Vol");
                Minute day = new Minute(totalTimeAxisSet.last());
                Number vol = timeSeries.getValue(day);
                if (vol != null) {
                    futureMiniChartWrapper.refreshValue(ValueType.VOL, vol.longValue());
                } else {
                    futureMiniChartWrapper.refreshValue(ValueType.VOL, 0L);
                }
            }
        }
    }

    @Override
    protected void clearOldOperation(ETCombinedDomainXYPlot combinedPlot) {
        super.clearOldOperation(combinedPlot);
        if(this.combinedPlot.getSubplots().size() > 1){
	        ETXYPlot subplot = (ETXYPlot) this.combinedPlot.getSubplots().get(1);
	        subplot.setRangeCrosshairVisible(true);
        }
    }

    private Date searchClosedDate(long time) {
        Date aimDate = new Date(time);
        Iterator<Date> intertor = totalTimeAxisSet.iterator();
        Date preDate = null;
        while (intertor.hasNext()) {
            Date tempDate = intertor.next();
            if (preDate != null && aimDate.getTime() >= preDate.getTime() && aimDate.getTime() <= tempDate.getTime()) {
                if (Math.abs(aimDate.getTime() - preDate.getTime()) < Math.abs(aimDate.getTime() - tempDate.getTime())) {
                    return preDate;
                } else {
                    return tempDate;
                }
            } else if (preDate == null && aimDate.getTime() <= tempDate.getTime()) {
                return tempDate;
            } else if (tempDate == totalTimeAxisSet.last() && aimDate.getTime() >= tempDate.getTime()) {
                return tempDate;
            }
            preDate = tempDate;
        }
        return null;
    }

    @Override
    public synchronized void refreshChartByXAxisValue(long xAxisValue) {
        if (!isHandle()) {
            return;
        }
        boolean tempFlag = autoFresh;
        autoFresh = false;
        if (codeToMainDataInfoMap == null || xAxisValue == -1) {
            autoFresh = true;
            if (codeToMainDataInfoMap != null && xAxisValue == -1 && !tempFlag) {
                this.setDataset(codeToMainDataInfoMap);
                this.fireTiRefreshHandler();
            }
            return;
        }
        this.futureMiniChartWrapper.clearValue();
        Date closedDate = this.searchClosedDate(xAxisValue);
        if (closedDate == null) {
            return;
        }
        chartPanel.setVerticalAxisTraceValue(closedDate.getTime(), -1);
        updateLabelTimeByXAxis(closedDate.getTime());
        // last data
        ChartMainDataInfo futurDataInfo = codeToMainDataInfoMap.get(this.futureCode);
        if (futurDataInfo != null && futurDataInfo.getPriceDataset() != null) {
            DefaultHighLowDataset tempDataset = futurDataInfo.getPriceDataset();
            int index = binarySearch(tempDataset, 0, tempDataset.getItemCount(0) - 1, closedDate.getTime());
            if (index >= 0) {
                double futueClose = futurDataInfo.getPriceDataset().getCloseValue(0, index);
                this.futureMiniChartWrapper.refreshValue(ValueType.LAST, futueClose);
            }
        }
        // volume data
        if (tiDataAcess.getTiDatasetMap() != null) {
            TimeSeriesCollection timeSeriesColl = tiDataAcess.getTiDatasetMap().get("Vol");
            if (timeSeriesColl != null) {
                TimeSeries timeSeries = timeSeriesColl.getSeries("Vol");
                if (timeSeries != null) {
                    Minute day = new Minute(closedDate);
                    Number vol = timeSeries.getValue(day);
                    if (vol != null) {
                        this.futureMiniChartWrapper.refreshValue(ValueType.VOL, vol.longValue());
                    } else {
                        this.futureMiniChartWrapper.refreshValue(ValueType.VOL, 0L);
                    }
                }
            }
        }
        // underlying data
        ChartMainDataInfo underlyingInfo = codeToMainDataInfoMap.get(this.underlyingCode);
        if (underlyingInfo != null && underlyingInfo.getPriceDataset() != null) {
            DefaultHighLowDataset tempDataset = underlyingInfo.getPriceDataset();
            int index = binarySearch(tempDataset, 0, tempDataset.getItemCount(0) - 1, closedDate.getTime());
            if (index >= 0) {
                double underlyingClose = underlyingInfo.getPriceDataset().getCloseValue(0, index);
                this.futureMiniChartWrapper.refreshValue(ValueType.UNDERLYING, underlyingClose);
            }
        }
        if (this.isComputePrem) {
            refreshSeletedPremValue(closedDate);
        }
    }

    private int binarySearch(DefaultHighLowDataset dataset, int start, int end, long timeValue) {
        if (start <= end) {
            int middle = ((end - start) >> 1) + start;
            long middleValue = dataset.getXDate(0, middle).getTime();
            if (timeValue == middleValue) {
                return middle;
            } else if (timeValue < middleValue) {
                return binarySearch(dataset, start, middle - 1, timeValue);
            } else {
                return binarySearch(dataset, middle + 1, end, timeValue);
            }
        } else {
            return -1;
        }
    }

    private void refreshSeletedPremValue(Date time) {
        this.premData = null;
        XYPlot subplot = (XYPlot) this.combinedPlot.getSubplots().get(1);
        if (subplot.getDatasetCount() >= 10) {
            TimeSeriesCollection timeSeriesCollection = (TimeSeriesCollection) subplot.getDataset(10);
            if (timeSeriesCollection != null) {
                Number prem = timeSeriesCollection.getSeries(0).getValue(new Minute(time));
                if (prem != null) {
                    this.premData = prem.doubleValue();
                }
            }
        }
    }

    private void updateLabelTimeByXAxis(long time) {
        Date date = new Date();
        date.setTime((long) time);
        if (totalTimeAxisSet.size() > 0 && date.getTime() == totalTimeAxisSet.last().getTime()) {
            setTime();
        } else {
            String timeStr = ChartDataUtil.getOPHLDateFormat(timeType).format(date);
            this.futureMiniChartWrapper.refreshValue(ValueType.TIME, timeStr);
        }
    }

    private void setTime() {
        SimpleDateFormat dateFormat = ChartDataUtil.getOPHLDateFormat(timeType);
        if (realTimeAxisSet.size() > 0) {
            try {
                Date realTime = ChartDataUtil.getDateFormat(timeType).parse(realTimeAxisSet.last());
                Date showDate = null;
                if (realTime.getTime() < totalTimeAxisSet.last().getTime()) {
                    showDate = realTime;
                } else if (totalTimeAxisSet.size() > 0) {
                    showDate = totalTimeAxisSet.last();
                }
                if (showDate != null) {
                    this.futureMiniChartWrapper.refreshValue(ValueType.TIME, dateFormat.format(showDate));
                }
            } catch (ParseException e) {
                System.out.println("Real time parse have error in the class of FutureMiniChartPanel, now date="
                        + realTimeAxisSet.last());
            }
        } else {
            this.futureMiniChartWrapper.refreshValue(ValueType.TIME, dateFormat.format(totalTimeAxisSet.last()));
        }
    }

    public void clean() {
        clearChartData();
        this.premData = null;
        this.totalTimeAxisSet.clear();
        this.autoFresh = true;
        this.futureCode = "";
        this.underlyingCode = "";
    }

    public void setTPlus1(boolean isAHFTFuture) {
        this.isAHFTFuture = isAHFTFuture;
    }

    public void setShowTPlus1(boolean isShowTPlus1) {
        this.isShowTPlus1 = isShowTPlus1;
        if (this.codeToMainDataInfoMap != null) {
            this.setDataset(codeToMainDataInfoMap);
        }
    }

    @Override
    public synchronized void setDataset(Map<String, ChartMainDataInfo> codeToMainDataInfoMap) {
        this.codeToMainDataInfoMap = codeToMainDataInfoMap;
        if (!isHandle()) {
            this.premRangeAxis.setNumberFormatOverride(new NumberValueFormat("#0"));
            updateMinuteDomainAxisDate();
            return;
        }
        createHighLowDatset(codeToMainDataInfoMap);
        createMainChartData(codeToMainDataInfoMap);
        tiDataAcess.setDataset(dataset);
        this.fireTiRefreshHandler();
    }

    private void createMainChartData(Map<String, ChartMainDataInfo> codeToMainDataInfoMap) {
        TreeSet<Date> timeAxisSet = new TreeSet<Date>();
        Iterator<String> iterator = codeToMainDataInfoMap.keySet().iterator();
        TimeSeriesCollection bSeriesGroup = new TimeSeriesCollection();
        int futureIndex = -1;
        int hsiIndex = -1;
        int tempIndex = -1;
        while (iterator.hasNext()) {
            String key = iterator.next();
            DefaultHighLowDataset dataset = codeToMainDataInfoMap.get(key).getPriceDataset();
            bSeriesGroup.addSeries(createTimeSeries(key, decoratedDataset(dataset, key)));
            tempIndex++;
            for (int i = 0; i < dataset.getItemCount(0); i++) {
                timeAxisSet.add(dataset.getXDate(0, i));
            }
            if (key.equals(this.futureCode)) {
                futureIndex = tempIndex;
                this.dataset = dataset;
                if (autoFresh) {
                    double last = dataset.getCloseValue(0, dataset.getItemCount(0) - 1);
                    this.futureMiniChartWrapper.refreshValue(ValueType.LAST, last);
                }
            } else {
                hsiIndex = tempIndex;
                if (autoFresh) {
                    double value = dataset.getCloseValue(0, dataset.getItemCount(0) - 1);
                    this.futureMiniChartWrapper.refreshValue(ValueType.UNDERLYING, value);
                }
            }
        }
        this.combinedPlot.getMainPlot().setDataset(10, bSeriesGroup);
        if (futureIndex != -1) {
            this.combinedPlot.getMainPlot().getRenderer().setSeriesPaint(futureIndex, this.futureColor);
        }
        if (hsiIndex != -1) {
            this.combinedPlot.getMainPlot().getRenderer().setSeriesPaint(hsiIndex, this.underlyingColor);
        }
        this.chartPanel.setDataset(this.dataset);
        double maxValue = ((NumberAxis) this.combinedPlot.getMainPlot().getRangeAxis()).getRange().getUpperBound();
        for (int i = 0; i < super.getAllCodesList().size(); i++) {
            ChartMainDataInfo dataInfo = this.mainChartDataAccess.getMainDataInfo(super.getAllCodesList().get(i));
            if (dataInfo != null) {
                maxValue = Math.max(maxValue, dataInfo.getDatasetMax());
            }
        }
        setNumberAxisFormat((NumberAxis) this.combinedPlot.getMainPlot().getRangeAxis(), maxValue);
        if(premRangeAxis != null){
            setNumberAxisFormat(premRangeAxis, maxValue);
        }
        if (this.isupdate) {
            return;
        }
        if (ChartDataUtil.isEqualMinuteTimeType(timeType)) {
            updateMinuteDomainAxisDate();
        } else {
            updateDomainAxisDate(timeAxisSet);
        }
    }

    private DefaultHighLowDataset decoratedDataset(DefaultHighLowDataset dataset, String code) {
        if (this.isAHFTFuture) {
            if (code.equals(this.underlyingCode)) {
                try {
                    DefaultHighLowDataset newDataset = (DefaultHighLowDataset) dataset.clone();
                    if (xAxisDateList == null) {
                        return dataset;
                    }
                    int index = newDataset.getItemCount(0) - 1;
                    if (((long) newDataset.getXValue(0, index)) != xAxisDateList.get(xAxisDateList.size() - 1)
                            .getTime()) {
                        double high = newDataset.getHighValue(0, index);
                        double low = newDataset.getLowValue(0, index);
                        double close = newDataset.getCloseValue(0, index);
                        double open = newDataset.getOpenValue(0, index);
                        long volume = (long) newDataset.getVolumeValue(0, index);
                        newDataset.Add(0, xAxisDateList.get(xAxisDateList.size() - 1), high, low, close, open, volume);
                        return newDataset;
                    }
                } catch (CloneNotSupportedException e) {
                    // e.printStackTrace();
                }
            }
        }
        return dataset;
    }

    private void updateMinuteDomainAxisDate() {
        super.domainAxisDate.setDateFormatOverride(this.xAxisFormat);
        if (xAxisDateList == null || xAxisDateList.size() == 0) {
            return;
        }
        IncludedTimeLine timeline = ChartDataUtil.createIncludedTimeLine(this.timeType, xAxisDateList);
        DateTickUnit dateTickUnit = new DateTickUnit(DateTickUnitType.HOUR, 1);
        domainAxisDate.setTickMarkPosition(DateTickMarkPosition.START);
        super.domainAxisDate.setTickUnit(dateTickUnit);
        super.domainAxisDate.setTimeline(timeline);
        Date endDate = xAxisDateList.get(xAxisDateList.size() - 1);
        if (endDate.getTime() % SegmentedTimeline.HOUR_SEGMENT_SIZE < 3600000) {
            endDate = new Date(endDate.getTime() + 100000);
        }
        super.fireRangeChanged(xAxisDateList.get(0), endDate);
    }

    private void updateDomainAxisDate(TreeSet<Date> timeAxisSet) {
        int totalItemCount = 0;
        if (this.dataset != null) {
            List<Date> existedTimeList = new ArrayList<Date>();
            timeAxisSet.comparator();
            existedTimeList.addAll(timeAxisSet);
            if (existedTimeList.size() > 30) {
                existedTimeList = existedTimeList.subList(existedTimeList.size() - 30, existedTimeList.size());
            }
            IncludedTimeLine timeline = ChartDataUtil.createIncludedTimeLine(this.timeType, existedTimeList);
            DateTickUnit dateTickUnit = ChartDataUtil.createDateTickUnit(this.timeType, timeline, 5);
            super.domainAxisDate.setTimeline(timeline);
            if (totalItemCount <= super.visibleRangeModel.getMinimumVisibleCount()) {
                super.domainAxisDate.setTickUnit(dateTickUnit);
                fireVisibleRangeChanged(this.isupdate, combinedPlot);
            }
            super.visibleRangeModel.setRealTotal(this.dataset.getItemCount(0));
        }
    }

    private void setLabelTime() {
        realTimeAxisSet.clear();
        ChartData futureData = this.codeToChartDataMap.get(this.futureCode);
        ChartData underlyingData = this.codeToChartDataMap.get(this.underlyingCode);
        if (futureData != null && futureData.getRealtime4LastRecord() != null) {
            realTimeAxisSet.add(futureData.getRealtime4LastRecord());
        }
        if (underlyingData != null && underlyingData.getRealtime4LastRecord() != null) {
            realTimeAxisSet.add(underlyingData.getRealtime4LastRecord());
        }
        if (realTimeAxisSet.size() == 0) {
            return;
        }
        setTime();
    }

    private void createHighLowDatset(Map<String, ChartMainDataInfo> codeToMainDataInfoMap) {
        if (codeToMainDataInfoMap == null) {
            return;
        }
        this.totalTimeAxisSet.clear();
        ChartMainDataInfo futureDataInfo = codeToMainDataInfoMap.get(this.futureCode);
        if (futureDataInfo != null) {
            DefaultHighLowDataset dataset = futureDataInfo.getPriceDataset();
            for (int i = 0; i < dataset.getItemCount(0); i++) {
                totalTimeAxisSet.add(dataset.getXDate(0, i));
            }
        }
        
        ChartMainDataInfo underlyingDataInfo = codeToMainDataInfoMap.get(this.underlyingCode);
        if (underlyingDataInfo != null) {
            DefaultHighLowDataset dataset1 = underlyingDataInfo.getPriceDataset();
            for (int i = 0; i < dataset1.getItemCount(0); i++) {
                totalTimeAxisSet.add(dataset1.getXDate(0, i));
            }
        }
        
        if (totalTimeAxisSet.size() == 0) {
            return;
        }
        
        if (autoFresh) {
            setLabelTime();
        }
        
        if (!this.isComputePrem) {
            return;
        }
        
        Date date = totalTimeAxisSet.last();
        ChartData futureUnderlyData = super.codeToChartDataMap.get(this.underlyingCode);
        ChartMainStruct underlyingStruct = null;
        SortedMap<String, ChartMainStruct> futureUnderlyingMap = null;
        if (futureUnderlyData != null) {
            futureUnderlyingMap = futureUnderlyData.getMainMap().getMap();
            underlyingStruct = futureUnderlyingMap.get(ChartDataUtil.getDateFormat(timeType).format(date));
            if (underlyingStruct == null && underlyingDataInfo != null) {
                double close = underlyingDataInfo.getPriceDataset().getCloseValue(
                                                                                  0,
                                                                                  underlyingDataInfo.getPriceDataset()
                                                                                          .getItemCount(0) - 1);
                underlyingStruct = new ChartMainStruct();
                underlyingStruct.setClose(close);
            }
        }

        ChartData futureData = super.codeToChartDataMap.get(this.futureCode);
        SortedMap<String, ChartMainStruct> futureValueMap = null;
        ChartMainStruct futureStruct = null;
        if (futureData != null) {
            futureValueMap = futureData.getMainMap().getMap();
            futureStruct = futureValueMap.get(ChartDataUtil.getDateFormat(timeType).format(date));
        }
        
        if (this.autoFresh) {
            premData = null;
            if (underlyingStruct != null && futureStruct != null) {
                premData = futureStruct.getClose() - underlyingStruct.getClose();
            }
        }
        
        if (futureUnderlyingMap == null || futureValueMap == null) {
            return;
        }
        
        TimeSeries t1 = new TimeSeries("highLow");
        Iterator<Date> iterator = this.totalTimeAxisSet.iterator();
        SimpleDateFormat dateFormat = ChartDataUtil.getDateFormat(timeType);
        while (iterator.hasNext()) {
            Date curDate = iterator.next();
            ChartMainStruct underlyingChartMainStruct = futureUnderlyingMap.get(dateFormat.format(curDate));
            if (underlyingChartMainStruct == null && underlyingDataInfo != null) {
                DefaultHighLowDataset tmpDataset = underlyingDataInfo.getPriceDataset();
                int index = this.binarySearch(tmpDataset, 0, tmpDataset.getItemCount(0) - 1, curDate.getTime());
                if (index != -1) {
                    double close = tmpDataset.getCloseValue(0, index);
                    underlyingChartMainStruct = new ChartMainStruct();
                    underlyingChartMainStruct.setClose(close);
                }
            }
            
            ChartMainStruct futureChartMainStruct = futureValueMap.get(dateFormat.format(curDate));
            if (futureChartMainStruct != null && underlyingChartMainStruct != null) {
                double newColose = futureChartMainStruct.getClose() - underlyingChartMainStruct.getClose();
                if (ChartDataUtil.isEqualDayTimeType(timeType)) {
                    t1.addOrUpdate(ETChartUtil.convertDateToDay(curDate), newColose);
                } else if (ChartDataUtil.isEqualMinuteTimeType(timeType)) {
                    t1.addOrUpdate(ETChartUtil.convertDateToDayTime(curDate), newColose);
                }
            }
        }
        
        XYPlot subplot = (XYPlot) this.combinedPlot.getSubplots().get(1);
        TimeSeriesCollection timeCollection = new TimeSeriesCollection();
        timeCollection.addSeries(t1);
        subplot.setDataset(10, timeCollection);
        HighLowWaterRender renderer;
        if (subplot.getRendererCount() > 10 && subplot.getRenderer(10) instanceof HighLowWaterRender) {
            renderer = (HighLowWaterRender) subplot.getRenderer(10);
        } else {
            renderer = new HighLowWaterRender();
            renderer.setColorConfig(colorConfig);
            renderer.setMaxBarWidth(16);
            renderer.setMargin(0.1);
            subplot.setRenderer(10, renderer);
        }
        renderer.setDataset(timeCollection);
    }

    public SimpleDateFormat getxAxisFormat() {
        return xAxisFormat;
    }

    public void setVolumColor(Color volColor) {
        colorConfig.setMainChartVolColor(volColor);
    }

    public void setMiniFutureChartColor(Color futureColor, Color underlyingColor) {
        this.futureColor = futureColor;
        this.underlyingColor = underlyingColor;
    }

    public void setxAxisFormat(SimpleDateFormat xAxisFormat) {
        this.xAxisFormat = xAxisFormat;
    }

    public void setText() {
        super.setText();
        highStr = ResManager.getText("FutureChartHighStr");
        lowStr = ResManager.getText("FutureChartLowStr");
        premStr = ResManager.getText("FutureChartPremStr");
    }

    class FutureChartOverlay implements Overlay {

        public void addChangeListener(OverlayChangeListener listener) {
        }

        public void paintOverlay(Graphics2D g2, ChartPanel chartPanel) {
            PlotRenderingInfo plotRenderingInfo = chartPanel.getChartRenderingInfo().getPlotInfo();
            if (plotRenderingInfo.getSubplotCount() < 2) {
                return;
            }
            Rectangle2D area = plotRenderingInfo.getSubplotInfo(1).getDataArea();
            int xLocation = (int) area.getX();
            Font font = ResManager.getFont("MiniChart.FutureChartPremFont");
            Font newFont = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * ratio));
            g2.setFont(newFont);
            g2.setColor(ResManager.getColor("TextColor"));
            if (premData == null) {
                TextDrawUtil.drawString(g2, premStr, xLocation + 2, (int) (area.getY() - 3L * ratio));
                return;
            }
            double tempValue = premData;
            if (ResManager.getLanguage() != ResManager.ENG) {
                tempValue = Math.abs(premData);
            }
            String premShowText = Util.highAccuracyFormat(tempValue, 2);
            if (premData.doubleValue() > 0) {
                TextDrawUtil.drawString(g2, highStr + premShowText, xLocation + 2, (int) (area.getY() - 3L * ratio));
            } else if (premData.doubleValue() < 0) {
                TextDrawUtil.drawString(g2, lowStr + premShowText, xLocation + 2, (int) (area.getY() - 3L * ratio));
            } else {
                TextDrawUtil.drawString(g2, premStr + premShowText, xLocation + 2, (int) (area.getY() - 3L * ratio));
            }
        }

        public void removeChangeListener(OverlayChangeListener listener) {

        }
    }

    class NullFutureMiniChartWrapper implements IFutureMiniChartWrapper {

        
        public void refreshValue(ValueType valueType, Object value) {
        }

        
        public void setChartPanel(FutureMiniChartPanel chartPanel) {
        }

        
        public void clearValue() {
        }

    }
}
