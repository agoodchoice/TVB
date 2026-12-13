package com.etnet.ui.chart.commchart.panel.mini;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.etnet.client.IQClient;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.structformatter.chartformatter.grouping.GroupingController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.commchart.bean.ChartField;
import com.etnet.ui.chart.commchart.bean.ChartMainDataInfo;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.composite.bean.TIDataAccess;
import com.etnet.ui.chart.commchart.panel.mini.action.MiniChartMouseListener;

public class CommonWithTIChartPanel extends CommonNoTIMiniChartPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    protected TIDataAccess tiDataAcess;
    private Map<Integer, List<String>> tiPositionInPlotMap = Collections
            .synchronizedMap(new HashMap<Integer, List<String>>());
    private ArrayList<String> mainTiList;
    private ArrayList<String> secondTiList;
    private DecorateWithTIChartPanel decorateWithTIChartPanel;
    private String fid;

    public CommonWithTIChartPanel(String defaultTimeType, String shapeType,
            DecorateWithTIChartPanel decorateWithTIChartPanel) {
        super(defaultTimeType, shapeType);
        this.decorateWithTIChartPanel = decorateWithTIChartPanel;
        initDates();
    }

    public MiniChartMouseListener addMouseMoveAction() {
        super.removeOrigMouseListeners();
        MiniChartMouseListener mouseListener = new MiniChartMouseListener(this);
        super.chartPanel.addMouseListener(mouseListener);
        super.chartPanel.addMouseMotionListener(mouseListener);
        return mouseListener;
    }

    private void initDates() {
        combinedPlot.setGap(15d);
        combinedPlot.setMiddledDomainAxis(false);
        tiDataAcess = new TIDataAccess(super.colorConfig);
        chartPanel.setDataAccess(tiDataAcess);
        tiDataAcess.setCombinedPlot(combinedPlot);
        tiDataAcess.setTimeType(timeType);
    }

    public synchronized void update(ChartData chartData) {
        if (super.isFirstTime) {
            super.update(chartData);
            tiDataAcess.createTiDataset(codeToChartDataMap, super.getAllCodesList().get(0));
            fireTiRefreshHandler();
            super.repaintChart();
        } else {
            super.update(chartData);
        }
    }

    protected void fireTiRefreshHandler() {
    }

    @Override
    public synchronized void refresh() {
        this.mainChartDataAccess.createMainDataset(this.codeToChartDataMap);
        if (this.codeToChartDataMap.get(super.getAllCodesList().get(0)) != null && isUpdateTI) {
            isUpdateTI = false;
            tiDataAcess.createTiDataset(codeToChartDataMap, super.getAllCodesList().get(0));
            fireTiRefreshHandler();
        }
        super.repaintChart();
    }

    public synchronized void setDataset(Map<String, ChartMainDataInfo> codeToMainDataInfoMap) {
        super.setDataset(codeToMainDataInfoMap);
        tiDataAcess.setDataset(dataset);
        ChartData firstChartData = this.codeToChartDataMap.get(super.getAllCodesList().get(0));
        if (decorateWithTIChartPanel != null && firstChartData != null && isNeedFresh) {
            decorateWithTIChartPanel.freshValue(dataset, -1, firstChartData.getRealtime4LastRecord());
        }
        this.chartPanel.repaint();
    }

    public void transWay(Map<String, ChartMainDataInfo> codeToMainDataInfoMap) {
        super.setDataset(codeToMainDataInfoMap);
    }

    public void setTI(String mainTi, String secondTi, boolean isCreatePlot) {
        mainTiList = new ArrayList<String>();
        secondTiList = new ArrayList<String>();
        if (mainTi != null && !mainTi.equals("")) {
            mainTiList.add(mainTi);
        }
        if (secondTi != null && !secondTi.equals("")) {
            secondTiList.add(secondTi);
        }
        Color gridLine2Color = ResManager.getColor("MainChartCommonCoordinateColor");
        Color normalTextColor = ResManager.getColor("MainChartInnerColor");
        Color bgColor = ResManager.getColor("MainChartGridColor");
        if (isCreatePlot) {
            super.setTiToCombinedPlot(super.combinedPlot, secondTiList, normalTextColor, bgColor, gridLine2Color);
        }
        this.tiPositionInPlotMap.put(0, mainTiList);
        for (int i = 0; i < secondTiList.size(); i++) {
            ArrayList<String> list = new ArrayList<String>();
            list.add(secondTiList.get(i));
            this.tiPositionInPlotMap.put(1 + i, list);
        }
        this.tiDataAcess.setTiMap(tiPositionInPlotMap);
        this.chartPanel.setIndex2TIsMap(tiPositionInPlotMap);
    }

    public synchronized void clearChartData() {
    	if(this.getFieldSet().size() > 0){
    		this.stopRequest();
    	}

        super.clearChartData();
        chartPanel.setMouseOperationType(-1);
        refreshChartByXAxisValue(-1);
        refreshChartInfo(-1);
        tiDataAcess.cleardata();
    }

    public void refreshChartByXAxisValue(long xAxisValue) {

    }

    @Override
    protected synchronized void sendRequestForChart() {
        super.sendRequestForChart();

        String code = super.getAllCodesList().get(0);
        int secType = GroupingController.getSecurityType(code);

        if (secType == GroupingController.FUTURE) {
            fid = ChartField.getCompositeChartField(timeType, IChart.CHART_TYPE_FUTURE, true);
        } else if (secType == GroupingController.STOCK || secType == GroupingController.STOCK_SH
                || secType == GroupingController.STOCK_SZ) {
            fid = ChartField.getCompositeChartField(timeType, IChart.CHART_TYPE_STOCK, true);
        } else if (secType == GroupingController.INDEX || secType == GroupingController.INDEX_SH) {
            fid = ChartField.getCompositeChartField(timeType, IChart.CHART_TYPE_INDEX, true);
        }

        // request data for all ti
        if (mainTiList.size() > 0) {
            Thread t1 = new Thread(new Runnable() {
                public void run() {
                    IQClient.commandController.subscribeTI(getCode(), fid, mainTiList, updateChartScreen);
                }
            });
            t1.start();
        }

        if (secondTiList.size() > 0) {
            Thread t1 = new Thread(new Runnable() {
                public void run() {
                    IQClient.commandController.subscribeTI(getCode(), fid, secondTiList, updateChartScreen);
                }
            });
            t1.start();
        }
    }

    public void stopRequest() {
        if (super.getCode() == null || super.getCode().equals("")) {
            return;
        }

        if (this.mainTiList != null && this.mainTiList.size() > 0 && fid != null && !fid.equals("")) {
            IQClient.commandController.unsubscribeTI(super.getCode(), fid, mainTiList, updateChartScreen);
        }
        if (secondTiList != null && this.secondTiList.size() > 0 && fid != null && !fid.equals("")) {
            IQClient.commandController.unsubscribeTI(super.getCode(), fid, secondTiList, updateChartScreen);
        }
        super.stopRequest();
        tiDataAcess.cleardata();
    }

    @Override
    public void setFilterChartDatabyCalDays(int filterChartDatabyCalDays) {
        this.filterChartDatabyCalDays = filterChartDatabyCalDays;
    }

    public void refreshChartInfo(int i) {
        if (i == -1) {
            this.isNeedFresh = true;
        } else {
            this.isNeedFresh = false;
        }
        if (decorateWithTIChartPanel == null || super.getAllCodesList().size() < 1
                || this.codeToChartDataMap.get(super.getAllCodesList().get(0)) == null) {
            return;
        }
        if (dataset != null && i < this.dataset.getItemCount(0) && i >= 0) {
            chartPanel.setVerticalAxisTraceValue(this.dataset.getXValue(0, i), i);
        } else if (dataset != null) {
            int count = this.dataset.getItemCount(0) - 1;
            chartPanel.setVerticalAxisTraceValue(this.dataset.getXValue(0, count), i);
        }
        decorateWithTIChartPanel.freshValue(dataset, i, this.codeToChartDataMap.get(super.getAllCodesList().get(0))
                .getRealtime4LastRecord());
    }
}
