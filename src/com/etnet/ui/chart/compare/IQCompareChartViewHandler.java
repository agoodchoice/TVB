package com.etnet.ui.chart.compare;

import java.awt.Color;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.renderer.xy.StandardXYItemRenderer;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.data.time.DateRange;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.xy.DefaultHighLowDataset;

import com.etnet.commandcontroller.CommandController;
import com.etnet.network.Sender;
import com.etnet.network.http.HTTPConnectController.ReqTypeOfChart;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.ui.chart.ETChartPanel;
import com.etnet.ui.chart.IQChartScreen;
import com.etnet.ui.chart.NumberValueFormat;
import com.etnet.ui.chart.commchart.bean.ChartDataUtil;
import com.etnet.ui.chart.commchart.bean.ChartField;
import com.etnet.ui.chart.commchart.bean.ChartMainDataInfo;
import com.etnet.ui.chart.commchart.bean.MainChartDataAccess;
import com.etnet.ui.chart.commchart.bean.MainChartDataAccess.DataType;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.composite.components.ETNumberAxis;
import com.etnet.ui.chart.compare.bean.CodeInfo;
import com.etnet.ui.chart.compare.bean.CompareSetupInfo;
import com.etnet.ui.translog.Util;

public class IQCompareChartViewHandler implements IChart {

    private MainChartDataAccess mainChartDataAccess = new MainChartDataAccess(this);
    private IQChartScreen chartScreen;
    private ETChartPanel etChartPanel;
    private ETCombinedDomainXYPlot combinedPlot;
    private IQCompareHeaderPanel compareHeader;
    private int index = -1;
    private Map<String, ChartData> codeToChartDataMap = new Hashtable<String, ChartData>();
    private TimeSeriesCollection percentSeriesGroup = new TimeSeriesCollection();
    private Set<String> allField = new HashSet<String>();
    public static int rangeAxisBeginPosition = 10;
    private boolean isRecreateMainTiData = false;
    private DataType dataType;
    private Map<String, ChartMainDataInfo> codeToMainDataInfoMap;
    private List<CodeInfo> codeInfoList;
    private IQCompareChartController compareChartController;
    private MainChartDataAccess mainCodeOriginDataAccess = new MainChartDataAccess();
    private Map<String, ChartData> mainCodeToChartDataMap = new Hashtable<String, ChartData>();
    private Map<String, ChartData> refreshMap = new HashMap<String, ChartData>();
    private boolean clearRangeFlag;
    private Boolean isLeftAxis;

    public IQCompareChartViewHandler(ETChartPanel etChartPanel, ETCombinedDomainXYPlot combinedPlot,
            IQChartScreen chartScreen, IQCompareHeaderPanel compareHeader,
            IQCompareChartController compareChartController) {
        this.chartScreen = chartScreen;
        this.etChartPanel = etChartPanel;
        this.combinedPlot = combinedPlot;
        this.compareHeader = compareHeader;
        this.compareChartController = compareChartController;
        mainChartDataAccess.setChartModel(IChart.CHART_MODEL_COMPARE);
    }

    public void createGUI() {

    }

    /**
     * send request by code type.
     * 
     * @param code
     * @param type
     * @param timeType
     */
    public void sendRequest(String code, int type, String timeType) {
        if (code == null || code.equals("")) {
            return;
        }
        final List<String> codeList = new ArrayList<String>();
        final List<String> fieldList = new ArrayList<String>();
        ReqTypeOfChart reqTypeOfChart = ReqTypeOfChart.Stock;
        String chartType = IChart.CHART_TYPE_STOCK;
        if (type == 0) {
            chartType = IChart.CHART_TYPE_STOCK;
            reqTypeOfChart = ReqTypeOfChart.Stock;
        } else if (type == 2) {
            chartType = IChart.CHART_TYPE_INDEX;
            reqTypeOfChart = ReqTypeOfChart.Index;
        } else if (type == 1 || type == 3) {
            chartType = IChart.CHART_TYPE_FUTURE;
            reqTypeOfChart = ReqTypeOfChart.Future;
        }
        final ReqTypeOfChart reqType = reqTypeOfChart;
        String fid = ChartField.getCompositeChartField(timeType, chartType, false);
        if (fid == null) {
            System.err.println("have a error, code=" + code + ", field=null");
            return;
        }
        this.compareChartController.clearAnnotations();
        this.mainChartDataAccess.clearSelfDefineBeginTime();
        allField.add(fid);
        codeList.add(code);
        fieldList.add(fid);
        new Thread(new Runnable() {
            public void run() {
                CommandController.getInstance().subscribeChart(codeList, fieldList, chartScreen, reqType,
                                                               Sender.COMMAND_ADD_BOTH);
            }
        }).start();
    }

    public Set<String> getFieldSet() {
        return allField;
    }

    public Map<String, Boolean> getHttpFlagMap() {
        return null;
    }

    public void initData() {
        allField.clear();
    }

    public void refresh() {
        refreshMap.clear();
        if (this.codeInfoList != null) {
            for (int i = 0; i < this.codeInfoList.size(); i++) {
                if (this.dataType == DataType.price && i > 1) {
                    break;
                }
                CodeInfo stockInfo = this.codeInfoList.get(i);
                if (stockInfo.isDisplay() && stockInfo.getCode() != null) {
                    ChartData chartData = codeToChartDataMap.get(stockInfo.getCode());
                    if (chartData != null) {
                        refreshMap.put(stockInfo.getCode(), chartData);
                    }
                }
            }
        }
        this.mainCodeOriginDataAccess.createMainDataset(mainCodeToChartDataMap);
        this.mainChartDataAccess.createMainDataset(refreshMap);
        if (isRecreateMainTiData) {
            this.etChartPanel.recreateTiData();
            isRecreateMainTiData = false;
        }
    }

    public void setRecreateMainTiData(boolean isRecreateMainTiData) {
        this.isRecreateMainTiData = isRecreateMainTiData;
        this.etChartPanel.recreateTiData();
    }

    public List<Date> getDomainAxisTimes(DefaultHighLowDataset hlDataset) {
        List<Date> totalCompareTime = this.mainChartDataAccess.getTotalDateList();
        if (totalCompareTime != null && totalCompareTime.size() > 0) {
            return totalCompareTime;
        } else if (hlDataset != null) {
            int totalItemCount = hlDataset.getItemCount(0);
            List<Date> existedTimeList = new ArrayList<Date>(totalItemCount);
            for (int i = 0; i < totalItemCount; i++) {
                existedTimeList.add(hlDataset.getXDate(0, i));
            }
            return existedTimeList;
        }
        return null;
    }

    public void clearDataAccess() {
        this.mainCodeOriginDataAccess.cleardata();
        this.mainChartDataAccess.cleardata();
    }

    public synchronized void setDataset(Map<String, ChartMainDataInfo> codeToMainDataInfoMap) {
        this.codeToMainDataInfoMap = codeToMainDataInfoMap;
        if (codeToMainDataInfoMap == null || codeToMainDataInfoMap.size() == 0 || this.codeInfoList == null) {
            clearChartData(codeToMainDataInfoMap);
            return;
        }
        if (index == -1) {
            compareHeader.freshValue(codeToMainDataInfoMap, index, codeToChartDataMap, getDomainAxisTimes(null));
        }
        percentSeriesGroup.removeAllSeries();
        clearComparePlot();
        if (clearRangeFlag && this.refreshMap.size() == codeToMainDataInfoMap.size()) {
            this.etChartPanel.clearVisibleRangeModel();
            this.clearRangeFlag = false;
        }
        boolean isInitMain = false;
        for (int i = 0; i < this.codeInfoList.size(); i++) {
            CodeInfo info = this.codeInfoList.get(i);
            String code = info.getCode();
            ChartMainDataInfo chartDataInfo = codeToMainDataInfoMap.get(code);
            if (!info.isDisplay()) {
                chartDataInfo = null;
            }
            if (chartDataInfo != null) {
                DefaultHighLowDataset dataset = chartDataInfo.getPriceDataset();
                CompareSetupInfo setupInfo = this.compareChartController.getCompareSetInfo(i);
                if (Util.getDisCode(code).equals(Util.getDisCode(etChartPanel.getCurrentCode()))) {
                    isInitMain = true;
                    etChartPanel.setDataset(dataset, false);
                    etChartPanel.configDomainAxis(dataset, getDomainAxisTimes(dataset), true);
                    combinedPlot.getMainPlot().getRenderer(0).setSeriesPaint(0, setupInfo.getColor());
                    combinedPlot.getMainPlot().getRangeAxis().setTickLabelPaint(setupInfo.getColor());
                } else if (this.dataType == DataType.price) {
                    if (setupInfo.isLeftAxis()) {
                        createPriceCompareDataset(code, dataset, i, setupInfo);
                    } else if (i == 1) {
                        ChartMainDataInfo mainInfo = codeToMainDataInfoMap.get(codeInfoList.get(0).getCode());
                        percentSeriesGroup.addSeries(createTimeSeries(codeInfoList.get(0).getCode(),
                                                                      mainInfo == null ? null : mainInfo
                                                                              .getPriceDataset()));
                        percentSeriesGroup.addSeries(createTimeSeries(code, chartDataInfo.getPriceDataset()));
                        createPercentCompareDataset(percentSeriesGroup, false);
                        configPercentageSeriesColor();
                    }
                }
            }
            if (this.dataType == DataType.percentage) {
                percentSeriesGroup.addSeries(createTimeSeries(code == null ? String.valueOf(i) : code,
                                                              chartDataInfo == null ? null : chartDataInfo
                                                                      .getPrecentDataset()));
            }
            // if not init mian code chart, use not be empty other code to init it.
            if (!isInitMain && chartDataInfo != null && chartDataInfo.getPriceDataset() != null) {
                isInitMain = true;
                etChartPanel.configDomainAxis(chartDataInfo.getPriceDataset(), getDomainAxisTimes(chartDataInfo
                        .getPriceDataset()), true);
            }
        }
        if (this.dataType == DataType.percentage) {
            createPercentCompareDataset(percentSeriesGroup, true);
            configPercentageSeriesColor();
        }
        this.etChartPanel.configFont();
        etChartPanel.getChartPanel().getChart().setNotify(true);
    }

    private void clearChartData(Map<String, ChartMainDataInfo> codeToMainDataInfoMap) {
        List<Date> emptyList = new ArrayList<Date>();
        compareHeader.freshValue(codeToMainDataInfoMap, -1, codeToChartDataMap, emptyList);
        etChartPanel.setDataset(null, false);
        etChartPanel.configDomainAxis(null, emptyList, true);
        this.combinedPlot.getDomainAxis().setRange(1, 2);
        etChartPanel.getChartPanel().getChart().setNotify(true);
    }

    private void configPercentageSeriesColor() {
        for (int i = 0; i < codeInfoList.size(); i++) {
            XYItemRenderer render = this.combinedPlot.getMainPlot().getRenderer(0);
            render.setSeriesPaint(i, this.compareChartController.getCompareSetInfo(i).getColor());
        }
    }

    private void createPercentCompareDataset(TimeSeriesCollection percentSeriesGroup, boolean isPercent) {
        ETNumberAxis rangeAxis = new ETNumberAxis();
        rangeAxis.setAxisLineVisible(false);
        rangeAxis.setUpperMargin(0.05);
        rangeAxis.setAutoRangeIncludesZero(false);
        Color labelColor = Color.LIGHT_GRAY;
        if (this.etChartPanel.getDataModel() != null) {
            labelColor = this.etChartPanel.getDataModel().getCurrentColorConfig().getAppNormalTextColor();
        }
        rangeAxis.setTickLabelPaint(labelColor);
        if (isPercent) {
            rangeAxis.setNumberFormatOverride(NumberFormat.getPercentInstance());
        }
        rangeAxis.setAutoRange(true);
        combinedPlot.getMainPlot().setRangeAxis(0, rangeAxis);
        combinedPlot.getMainPlot().setDataset(0, percentSeriesGroup);
        combinedPlot.getMainPlot().mapDatasetToRangeAxis(0, 0);
    }

    public Date getCompareChartBeginTime() {
        return this.mainChartDataAccess.getCompareChartBeginTime();
    }

    /**
     * create price compare chart data
     * 
     * @param key
     * @param dataset
     * @param position
     * @param setupInfo
     */
    private void createPriceCompareDataset(String key, DefaultHighLowDataset dataset, int position,
            CompareSetupInfo setupInfo) {
        if (position > 1) {
            return;
        }
        ETNumberAxis rangeAxis = new ETNumberAxis();
        rangeAxis.setAxisLineVisible(false);
        rangeAxis.setUpperMargin(0.05);
        rangeAxis.setAutoRangeIncludesZero(false);
        rangeAxis.setTickLabelPaint(setupInfo.getColor());
        rangeAxis.setAutoRange(true);
        if (position > 1) {
            rangeAxis.setVisible(false);
        }
        if (StaticDataController.isAShareCode(key)) {
            rangeAxis.setNumberFormatOverride(new NumberValueFormat("#0.00"));
        } else if (key != null && key.contains(".")) {
            rangeAxis.setNumberFormatOverride(new NumberValueFormat("#0"));
        } else {
            rangeAxis.setNumberFormatOverride(new NumberValueFormat("#0.000"));
        }
        StandardXYItemRenderer renderer1 = new StandardXYItemRenderer();
        renderer1.setSeriesPaint(0, setupInfo.getColor());
        combinedPlot.getMainPlot().setRangeAxis(rangeAxisBeginPosition + position, rangeAxis);
        combinedPlot.getMainPlot().setDataset(rangeAxisBeginPosition + position, dataset);
        combinedPlot.getMainPlot().setRenderer(rangeAxisBeginPosition + position, renderer1);
        combinedPlot.getMainPlot().mapDatasetToRangeAxis(rangeAxisBeginPosition + position,
                                                         rangeAxisBeginPosition + position);
    }

    /**
     * clear compare chart compared plot
     */
    public void clearComparePlot() {
        int count = combinedPlot.getMainPlot().getRangeAxisCount();
        for (int i = IQCompareChartViewHandler.rangeAxisBeginPosition; i <= count; i++) {
            combinedPlot.getMainPlot().setRangeAxis(i, null);
            combinedPlot.getMainPlot().setDataset(i, null);
            combinedPlot.getMainPlot().setRenderer(i, null);
        }
    }

    public void setCodeInfoList(List<CodeInfo> codeInfoList) {
        this.codeInfoList = codeInfoList;
    }

    /**
     * change compare data type , price or percentage
     * 
     * @param dataType
     */
    public void setDataType(DataType dataType, boolean isLeftAxis) {
        if (this.dataType != dataType) {
            this.dataType = dataType;
            this.mainChartDataAccess.setDataType(dataType);
            this.mainChartDataAccess.cleardata();
            etChartPanel.clearVisibleRangeModel();
            this.refresh();
        } else if (this.isLeftAxis == null || isLeftAxis != this.isLeftAxis) {
            this.isLeftAxis = isLeftAxis;
            this.refresh();
        }
    }

    public DataType getDataType() {
        return dataType;
    }

    /**
     * change chart time, such as , daily , weekly ,monthly
     * 
     * @param timeType
     */
    public void setChartTimeType(String timeType) {
        this.mainChartDataAccess.setTimeType(timeType);
        this.mainCodeOriginDataAccess.setTimeType(timeType);
    }

    private TimeSeries createTimeSeries(String seriesName, DefaultHighLowDataset dataset) {
        TimeSeries t1 = new TimeSeries(seriesName);
        if (dataset == null) {
            return t1;
        }
        ChartDataUtil.addOrUpdate(IChart.TIME_TYPE_DAILY, dataset, t1);
        return t1;
    }

    public void update(ChartData chartData) {
    }

    /**
     * refresh compare chart header's table data by selected index
     * 
     * @param index
     */
    public void updateHeaderInfo(int index) {
        this.index = index;
        compareHeader.freshValue(this.codeToMainDataInfoMap, index, codeToChartDataMap, this.getDomainAxisTimes(null));
    }

    /**
     * put data to map , so that refresh can get data.
     * 
     * @param chartData
     */
    public void createCodeToDataMapping(ChartData chartData, boolean isMainData) {
        // System.out.println(chartData.getMainMap().size() + "recieve========" + chartData.getStockStock());
        if (isMainData) {
            this.mainCodeToChartDataMap.clear();
            this.mainCodeToChartDataMap.put(chartData.getStockStock(), chartData);
        }
        codeToChartDataMap.put(chartData.getStockStock(), chartData);
    }

    public void clearData() {
        this.mainCodeOriginDataAccess.cleardata();
        this.mainChartDataAccess.cleardata();
        this.codeToChartDataMap.clear();
        this.allField.clear();
        this.clearComparePlot();
        this.mainCodeToChartDataMap.clear();
    }

    public void clearMainCodeOriginData() {
        this.mainCodeOriginDataAccess.cleardata();
    }

    public ChartMainDataInfo getMainCodeOriginData(String mainCode) {
        return this.mainCodeOriginDataAccess.getMainDataInfo(mainCode);
    }

    public void stopAllRequestExceptMainCode(List<CodeInfo> codeInfoList) {
        this.mainChartDataAccess.clearSelfDefineBeginTime();
        List<String> codeList = new ArrayList<String>();
        // this not need to stop main code request, it stop before this.
        for (int i = 1; i < codeInfoList.size(); i++) {
            if (codeInfoList.get(i).getCode() != null) {
                codeList.add(codeInfoList.get(i).getCode());
            }
        }
        CommandController.getInstance().unsubscribeChart(codeList, new ArrayList<String>(this.allField), chartScreen);
    }

    /**
     * stop request and fire chart refresh.
     * 
     * @param code
     */
    public void stopRequestClearData(String code) {
        this.mainChartDataAccess.clearSelfDefineBeginTime();
        if (code != null) {
            List<String> codeList = new ArrayList<String>();
            codeList.add(code);
            CommandController.getInstance().unsubscribeChart(codeList, new ArrayList<String>(this.allField),
                                                             chartScreen);
            this.codeToChartDataMap.remove(code);
        }
    }

    public void removeStoreData(String code) {
        if (code != null) {
            this.codeToChartDataMap.remove(code);
        }
    }

    public void changeCompareBeginTime(Date time) {
        this.mainChartDataAccess.setSelfDefineBeginTime(time);
        this.etChartPanel.recreateTiData();
    }

    public DateRange getOrigionTimeRange() {
        return this.mainChartDataAccess.getOrigionTimeRange();
    }

    public void setText() {
    }

    public void resetCompareTime() {
        this.mainChartDataAccess.cleardata();
        this.mainChartDataAccess.clearSelfDefineBeginTime();
        this.refresh();
    }

    public void setClearRangeFlag(boolean b) {
        this.clearRangeFlag = b;
    }
}
