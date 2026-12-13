package com.etnet.ui.chart.commchart.panel.mini;

import java.awt.Color;
import java.awt.Font;
import java.util.List;
import java.util.Vector;

import org.jfree.chart.axis.AxisSpace;
import org.jfree.chart.axis.ValueAxis;

import com.etnet.client.IQClient;
import com.etnet.network.Sender;
import com.etnet.network.http.HTTPConnectController.ReqTypeOfChart;
import com.etnet.storage.structformatter.chartformatter.grouping.GroupingController;
import com.etnet.ui.chart.commchart.bean.ChartField;
import com.etnet.ui.chart.commchart.panel.IChart;

public class CommonNoTIMiniChartPanel extends MiniChartDataPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private Vector<String> stockCodeVector = new Vector<String>();
    private Vector<String> indexCodeVector = new Vector<String>();
    private Vector<String> futrueCodeVector = new Vector<String>();
    private String code;

    public CommonNoTIMiniChartPanel(String defaultTimeType, String shapType) {
        super();
        super.setTimeType(defaultTimeType);
        this.setChartShapeType(shapType);
    }

    public void setChartLeftRightGap(int leftGap, int rightGap) {
    	AxisSpace rangeSpace = this.getCombinedPlot().getFixedRangeAxisSpace();
    	
        if(rangeSpace == null){
        	rangeSpace = new AxisSpace();
            this.getCombinedPlot().setFixedRangeAxisSpace(rangeSpace);
        }
        
    	if(leftGap >= 0){
    		rangeSpace.setLeft(leftGap);
    	}
    	
    	if(rightGap >= 0){
    		rangeSpace.setRight(rightGap);
    	}
    }

    public void setChartTopBottomGap(int topGap, int bottomGap) {
		AxisSpace domainSpace = this.getCombinedPlot().getFixedDomainAxisSpace();
        if(domainSpace == null){
            domainSpace = new AxisSpace();
            this.getCombinedPlot().setFixedDomainAxisSpace(domainSpace);
        }

    	if(topGap >= 0){
            domainSpace.setTop(topGap); 
    	}
    	
    	if(bottomGap >= 0){
            domainSpace.setBottom(bottomGap);
    	}
    }
    
    public void changeSecCode(List<String> codeList) {
        if (codeList == null || codeList.size() > 2) {
            return;
        }
        this.stopRequest();
        stockCodeVector.clear();
        indexCodeVector.clear();
        futrueCodeVector.clear();
        super.setAllCodesList(codeList);
        for (int i = 0; i < codeList.size(); i++) {
            if (i == 0) {
                this.code = codeList.get(i);
            }
            httpFlagMap.put(codeList.get(i), false);

            int secType = GroupingController.getSecurityType(codeList.get(i));
            if (secType == GroupingController.STOCK || secType == GroupingController.STOCK_SH
                    || secType == GroupingController.STOCK_SZ) {
                stockCodeVector.add(codeList.get(i));
            } else if (secType == GroupingController.FUTURE) {
                futrueCodeVector.add(codeList.get(i));
            } else if (secType == GroupingController.INDEX || secType == GroupingController.INDEX_SH) {
                indexCodeVector.add(codeList.get(i));
            }
        }
        this.sendRequestForChart();
    }

    public String getCode() {
        return code;
    }

    protected void sendRequestForChart() {
        Thread t = new Thread(new Runnable() {
            public void run() {
                if (stockCodeVector.size() > 0) {
                    Vector<String> fidVector = new Vector<String>();
                    String fid = ChartField.getCompositeChartField(timeType, IChart.CHART_TYPE_STOCK, true);
                    fidVector.add(fid);
                    CommonNoTIMiniChartPanel.this.getFieldSet().addAll(fidVector);
                    IQClient.commandController.subscribeChart(stockCodeVector, fidVector, updateChartScreen,
                                                              ReqTypeOfChart.Stock, Sender.COMMAND_ADD_BOTH);
                }
                if (indexCodeVector.size() > 0) {
                    Vector<String> fidVector = new Vector<String>();
                    String fid = ChartField.getCompositeChartField(timeType, IChart.CHART_TYPE_INDEX, true);
                    fidVector.add(fid);
                    CommonNoTIMiniChartPanel.this.getFieldSet().addAll(fidVector);
                    IQClient.commandController.subscribeChart(indexCodeVector, fidVector, updateChartScreen,
                                                              ReqTypeOfChart.Index, Sender.COMMAND_ADD_BOTH);
                }
                if (futrueCodeVector.size() > 0) {
                    Vector<String> fidVector = new Vector<String>();
                    String fid = ChartField.getCompositeChartField(timeType, IChart.CHART_TYPE_FUTURE, true);
                    fidVector.add(fid);
                    CommonNoTIMiniChartPanel.this.getFieldSet().addAll(fidVector);
                    IQClient.commandController.subscribeChart(futrueCodeVector, fidVector, updateChartScreen,
                                                              ReqTypeOfChart.Future, Sender.COMMAND_ADD_BOTH);
                }
            }
        });
        t.start();
    }

    public void stopRequest() {
        Vector<String> allCodeVector = new Vector<String>();
        allCodeVector.addAll(stockCodeVector);
        allCodeVector.addAll(indexCodeVector);
        allCodeVector.addAll(futrueCodeVector);
        if (allCodeVector.size() > 0 && this.getFieldSet().size() > 0) {
            Vector<String> allfidVector = new Vector<String>(CommonNoTIMiniChartPanel.this.getFieldSet());
            IQClient.commandController.unsubscribeChart(allCodeVector, allfidVector, updateChartScreen);
        }
        super.clearChartData();
    }

    public void setChartShapeType(String shapeType) {
        if (shapeType.equalsIgnoreCase(IChart.SHAPE_TYPE_CANDLESTICK)) {
            cmbMainCandleRenderer.setFixedMaxStickWidth(15);
            this.combinedPlot.getMainPlot().setRenderer(cmbMainCandleRenderer);
        } else if (shapeType.equalsIgnoreCase(IChart.SHAPE_TYPE_HIGH_LOW)) {
            this.combinedPlot.getMainPlot().setRenderer(cmbMainHighLowRenderer);
        } else if (shapeType.equalsIgnoreCase(IChart.SHAPE_TYPE_LINE)) {
            this.combinedPlot.getMainPlot().setRenderer(cmbMainLineRenderer);
        } else if (shapeType.equalsIgnoreCase(IChart.SHAPE_TYPE_AREA)) {
            this.combinedPlot.getMainPlot().setRenderer(cmbMainAreaRenderer);
        }
        super.repaintChart();
    }

    public void hideXAxis() {
        combinedPlot.setMiddledDomainAxis(false);
        super.combinedPlot.getDomainAxis().setVisible(false);
    }

    public void setLeftLabelAndFontForAxis(String text, Font font) {
        ValueAxis axis = combinedPlot.getMainPlot().getRangeAxis(0);
        axis.setLabel(text);
        axis.setLabelFont(font);
    }

    public void setLeftAxisTextColor(Color color) {
        ValueAxis axis = combinedPlot.getMainPlot().getRangeAxis(0);
        axis.setTickLabelPaint(color);
    }
}
