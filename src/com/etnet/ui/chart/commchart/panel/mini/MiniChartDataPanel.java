package com.etnet.ui.chart.commchart.panel.mini;

import java.awt.Color;
import java.awt.Font;
import java.awt.Paint;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.TreeSet;

import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import org.jfree.chart.axis.DateTickMarkPosition;
import org.jfree.chart.axis.DateTickUnit;
import org.jfree.chart.axis.DateTickUnitType;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.SegmentedTimeline;
import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.StandardXYItemRenderer;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.ui.RectangleInsets;

import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.commchart.bean.ChartDataUtil;
import com.etnet.ui.chart.commchart.bean.ChartMainDataInfo;
import com.etnet.ui.chart.commchart.bean.MainChartDataAccess;
import com.etnet.ui.chart.commchart.common.ETChartVisibleRangeModel;
import com.etnet.ui.chart.commchart.common.IncludedTimeLine;
import com.etnet.ui.chart.commchart.panel.AbstractChartGUI;
import com.etnet.ui.chart.commchart.panel.GenerateTimeRange;
import com.etnet.ui.chart.commchart.panel.GetChartLastTime;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.UpdateChartScreen;
import com.etnet.ui.chart.commchart.panel.composite.components.ETNumberAxis;

public class MiniChartDataPanel extends AbstractChartGUI {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    protected UpdateChartScreen updateChartScreen;
    protected MainChartDataAccess mainChartDataAccess;
    protected boolean isupdate;
    private List<String> allCodesList = new ArrayList<String>();
    protected Paint[] comparisonRowColors = { Color.red, Color.blue };
    private TimerTask task;
    private boolean isHaveNewData;
    private boolean isNeedStop;
    private Set<String> allfieldSet = new HashSet<String>();
    protected Map<String, ChartData> codeToChartDataMap = new Hashtable<String, ChartData>();
    protected boolean isFirstTime = true;
    protected Map<String, Boolean> httpFlagMap = new HashMap<String, Boolean>();
    public boolean isUpdateTI;
    protected int dateTickGap = 5;
    protected boolean isNeedFresh = true;
    private GetChartLastTime getChartLastTime;

  //protected int filterChartDatabyCalDays = -1;
    private Timer refreshTimer;

    public void setTimeType(String timeType) {
        this.timeType = timeType;
        this.mainChartDataAccess.setTimeType(timeType);
        this.domainAxisDate.setDateFormatOverride(ChartDataUtil.getDomainAxisDateDateFormat(timeType));
        this.domainAxisDate.setTimeType(timeType);
    }

    public MiniChartDataPanel() {
        super(true);
        this.initData();
        initRefreshTimer(1000);
    }

    public Set<String> getFieldSet() {
        return allfieldSet;
    }

    public String getTimeType() {
        return timeType;
    }

    public void setDateTickUnitGap(int dateTickGap) {
        this.dateTickGap = dateTickGap;
    }

    public void initData() {
        super.removeOrigMouseListeners();
        chartPanel.getChart().getTitle().setVisible(false);
        visibleRangeModel = new ETChartVisibleRangeModel(10, 144, 1);
        chart.setPadding(new RectangleInsets(0, 1, 1, 1));
        super.combinedPlot.getFixedRangeAxisSpace().setRight(40);
        super.combinedPlot.getFixedRangeAxisSpace().setTop(5);
        updateChartScreen = new UpdateChartScreen(this);
        mainChartDataAccess = new MainChartDataAccess(this);
        super.visibleRangeModel.getScrollBarModel().addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent e) {
                fireVisibleRangeChanged(false, combinedPlot);
            }
        });
        combinedPlot.setFixedDomainAxisSpace(null);
    }

    public void setRefreshPeriod(int time) {
        if (refreshTimer != null) {
            refreshTimer.cancel();
            refreshTimer = null;
        }
        initRefreshTimer(time);
    }

    private void initRefreshTimer(int time) {
        refreshTimer = new Timer();
        task = new TimerTask() {
            public void run() {
                if (isHaveNewData && !isNeedStop) {
                    isHaveNewData = false;
                    refresh();
                }
            }
        };
        refreshTimer.schedule(this.task, 1000, time);
    }

    public synchronized void update(ChartData chartData) {
        if (allCodesList != null && allCodesList.size() <= 0) {
            return;
        }
        if (filterChartDatabyCalDays != -1) {
            chartData = ChartData.filterChartDatabyCalendarDay(filterChartDatabyCalDays, chartData);
            Set<String> tiSet = new HashSet<String>();
            tiSet.add("Vol");
            com.etnet.ti.TiChandler.TiHnaler(false, chartData, tiSet);
        }
        if (isFirstTime && allCodesList.contains(chartData.getStockStock())) {
            isFirstTime = false;
            codeToChartDataMap.put(chartData.getStockStock(), chartData);
            mainChartDataAccess.createMainDataset(codeToChartDataMap);
            isUpdateTI = true;
            super.repaintChart();
        } else if (allCodesList.contains(chartData.getStockStock())) {
            codeToChartDataMap.put(chartData.getStockStock(), chartData);
            isHaveNewData = true;
            if (chartData.getStockStock().equals(this.allCodesList.get(0))) {
                isUpdateTI = true;
            }
        }
    }

    public synchronized void refresh() {
        this.mainChartDataAccess.createMainDataset(this.codeToChartDataMap);
        super.repaintChart();
    }

    public void setAllCodesList(List<String> codeList) {
        if (codeList != null) {
            this.allCodesList = codeList;
        } else {
            this.allCodesList = new ArrayList<String>();
        }
    }

    public List<String> getAllCodesList() {
        if (this.allCodesList != null) {
            return this.allCodesList;
        }
        return new ArrayList<String>();
    }

    public synchronized void setDataset(Map<String, ChartMainDataInfo> codeToMainDataInfoMap) {
        if (codeToMainDataInfoMap == null || codeToMainDataInfoMap.size() > 2) {
            return;
        }
        TreeSet<Date> timeAxisSet = new TreeSet<Date>();
        Iterator<String> iterator = codeToMainDataInfoMap.keySet().iterator();
        while (iterator.hasNext()) {
            String key = iterator.next();
            ChartMainDataInfo dataInfo = codeToMainDataInfoMap.get(key);
            DefaultHighLowDataset dataset = dataInfo.getPriceDataset();
            for (int i = 0; i < dataset.getItemCount(0); i++) {
                timeAxisSet.add(dataset.getXDate(0, i));
            }
            if (key.equals(this.allCodesList.get(0))) {
                this.dataset = dataset;
                this.combinedPlot.getMainPlot().setDataset(0, dataset);
                this.combinedPlot.getMainPlot().getRenderer().setSeriesPaint(0, comparisonRowColors[0]);
                double maxValue = ((NumberAxis) this.combinedPlot.getMainPlot().getRangeAxis()).getRange()
                        .getUpperBound();
                Double tempMaxValue = dataInfo.getDatasetMax();
                if (tempMaxValue != null) {
                    maxValue = Math.max(maxValue, tempMaxValue);
                }
                setNumberAxisFormat((NumberAxis) this.combinedPlot.getMainPlot().getRangeAxis(), maxValue);
                refreshHeaderLabel(this.dataset, -1, codeToChartDataMap.get(this.allCodesList.get(0))
                        .getRealtime4LastRecord());
            } else {
                TimeSeriesCollection bSeriesGroup = new TimeSeriesCollection();
                bSeriesGroup.addSeries(createTimeSeries(key, dataset));
                if (bSeriesGroup.getSeriesCount() > 0) {
                    ETNumberAxis rangeAxis = new ETNumberAxis();
                    rangeAxis.setAxisLineVisible(false);
                    rangeAxis.setAutoRangeIncludesZero(false);
                    rangeAxis.setTickLabelFont(super.newTickLabelFont);
                    StandardXYItemRenderer renderer1 = new StandardXYItemRenderer();
                    renderer1.setSeriesPaint(0, comparisonRowColors[1]);
                    combinedPlot.getMainPlot().setRangeAxis(1, rangeAxis);
                    combinedPlot.getMainPlot().setDataset(1, bSeriesGroup);
                    combinedPlot.getMainPlot().setRenderer(1, renderer1);
                    combinedPlot.getMainPlot().mapDatasetToRangeAxis(1, 1);

                    double maxValue = rangeAxis.getRange().getUpperBound();
                    maxValue = Math.max(maxValue, dataInfo.getDatasetMax());
                    setNumberAxisFormat(rangeAxis, maxValue);
                } else {
                    combinedPlot.getMainPlot().setRangeAxis(1, null);
                }
                if (this.getChartLastTime != null) {
                    getChartLastTime.refreshTime(codeToChartDataMap.get(this.allCodesList.get(1))
                            .getRealtime4LastRecord());
                }
            }
        }
        this.chartPanel.setDataset(this.dataset);
        this.domainAxisDate.setDataset(this.dataset);
        if (this.isupdate) {
            return;
        }
        if (this.timeType.equals(IChart.TIME_TYPE_5_MIN)) {
            updateFiveMinDomainAxisDate();
        } else {
            updateDomainAxisDate(timeAxisSet);
        }
        refreshVolumnValue(-1);
    }

    public void refreshVolumnValue(int i) {
        if (dataset != null && this.isNeedFresh) {
            chartPanel.setVerticalAxisTraceValue(0, i);
        }
    }

    private void updateFiveMinDomainAxisDate() {
        if (allCodesList.size() == 0) {
            return;
        }
        super.domainAxisDate.setDateFormatOverride(ETChartUtil.getDateFormat_GMT8("HH"));
        List<Date> existedTimeList = GenerateTimeRange.generateStockTimeRange(allCodesList.get(0), getTimeUnit());
        IncludedTimeLine timeline = ChartDataUtil.createIncludedTimeLine(this.timeType, existedTimeList);
        DateTickUnit dateTickUnit = new DateTickUnit(DateTickUnitType.HOUR, 1);
        domainAxisDate.setTickMarkPosition(DateTickMarkPosition.START);
        super.domainAxisDate.setTickUnit(dateTickUnit);
        super.domainAxisDate.setTimeline(timeline);
        Date endDate = existedTimeList.get(existedTimeList.size() - 1);
        if (endDate.getTime() % SegmentedTimeline.HOUR_SEGMENT_SIZE < 60000) {
            endDate = new Date(endDate.getTime() + 120000);
        }
        super.fireRangeChanged(existedTimeList.get(0), endDate);
    }

    protected int getTimeUnit() {
        if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_1_MIN)) {
            return 1;
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_5_MIN)) {
            return 5;
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_15_MIN)) {
            return 15;
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_30_MIN)) {
            return 15;
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_HOUR)) {
            return 60;
        }
        return 5;
    }

    private void updateDomainAxisDate(TreeSet<Date> timeAxisSet) {
        int totalItemCount = 0;
        if (this.dataset != null) {
            List<Date> existedTimeList = new ArrayList<Date>();
            timeAxisSet.comparator();
            existedTimeList.addAll(timeAxisSet);
            IncludedTimeLine timeline = ChartDataUtil.createIncludedTimeLine(this.timeType, existedTimeList);
            DateTickUnit dateTickUnit = ChartDataUtil.createDateTickUnit(this.timeType, timeline, dateTickGap);
            super.domainAxisDate.setTimeline(timeline);
            if (totalItemCount <= super.visibleRangeModel.getMinimumVisibleCount()) {
                super.domainAxisDate.setTickUnit(dateTickUnit);
                fireVisibleRangeChanged(this.isupdate, combinedPlot);
            }
            super.visibleRangeModel.setRealTotal(this.dataset.getItemCount(0));
        }
    }

    public void setGetChartLastTime(GetChartLastTime getChartLastTime) {
        this.getChartLastTime = getChartLastTime;
    }

    protected void refreshHeaderLabel(DefaultHighLowDataset dataset, int i, String realtime4LastRecord) {
        if (this.getChartLastTime != null) {
            getChartLastTime.refreshTime(realtime4LastRecord);
        }
    }

    protected void setAxisLabel(NumberAxis rangeAxis) {

    }

    public TimeSeries createTimeSeries(String seriesName, DefaultHighLowDataset dataset) {
        TimeSeries t1 = new TimeSeries(seriesName);
        if (dataset == null) {
            return t1;
        }
        ChartDataUtil.addOrUpdate(timeType, dataset, t1);
        return t1;
    }

    public synchronized void clearChartData() {
        this.isFirstTime = true;
        super.clearData();
        clearOldOperation(combinedPlot);
        dataset = null;
        mainChartDataAccess.cleardata();
        codeToChartDataMap.clear();
        httpFlagMap.clear();
        this.allfieldSet.clear();
        visibleRangeModel.clearProperties();
    }

    public void destory() {
        this.setGetChartLastTime(null);
        this.removeAll();
        updateChartScreen = null;
        this.task.cancel();
    }

    public final void clearData() {
        // this method should not have override and complement, so that avoid call by Outer
    }

    public Map<String, Boolean> getHttpFlagMap() {
        return httpFlagMap;
    }

    public void setRatio(double ratio, double xRatio, double yRatio) {
        super.setRatio(ratio, xRatio, yRatio);
        chart.setPadding(new RectangleInsets(2 * ratio, 1 * ratio, 1 * ratio, 1 * ratio));
        Font font = ResManager.getFont("MiniChart.ChartContentFont");
        resizeFont(font, font, font);
    }

    public void setFont() {
        super.setFont();
        Font font = ResManager.getFont("MiniChart.ChartContentFont");
        resizeFont(font, font, font);
    }

    public void setChartOuterColor(Color color) {
        chartPanel.setBackground(color);
        chartPanel.getChart().setBackgroundPaint(color);
    }

    public void setColor() {
        super.setColor();
        super.colorConfig.initColor();
        domainAxisDate.setTickLabelPaint(ResManager.getColor("MainChartCommonCoordinateColor"));
        chart.setBackgroundPaint(ResManager.getColor("MainChartOuterColor"));
        Color gridLineColor = ResManager.getColor("MainChartGridColor");
        cmbMainCandleRenderer.setDownPaint(ResManager.getColor("ChartHighLowChart_FilledColor"));
        for (int i = 0; i < this.combinedPlot.getSubplots().size(); i++) {
            XYPlot subplot = (XYPlot) this.combinedPlot.getSubplots().get(i);
            if (subplot != null) {
                subplot.setDomainGridlinePaint(gridLineColor);
                subplot.setRangeGridlinePaint(gridLineColor);
                subplot.setBackgroundPaint(ResManager.getColor("MainChartInnerColor"));
            }
            if (subplot != null && subplot.getRangeAxis() != null)
                subplot.getRangeAxis().setTickLabelPaint(ResManager.getColor("MainChartCommonCoordinateColor"));
        }
        setChartOuterColor(ResManager.getColor("MainChartOuterColor"));
        chartPanel.setSelectorLineColor(ResManager.getColor("MiniChartSelectorLineColor"));
    }

    public ETCombinedDomainXYPlot getCombinedPlot() {
        return combinedPlot;
    }

    public void setComparisonRowColors(Paint[] comparisonRowColors) {
        this.comparisonRowColors = comparisonRowColors;
    }

    protected synchronized void setRangeProperties(boolean isUpdate, ETCombinedDomainXYPlot combinedPlot) {

    }

    public void setFilterChartDatabyCalDays(int filterChartDatabyCalDays) {
        this.filterChartDatabyCalDays = filterChartDatabyCalDays;
    }
}
