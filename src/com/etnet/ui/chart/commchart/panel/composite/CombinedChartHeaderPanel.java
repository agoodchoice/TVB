package com.etnet.ui.chart.commchart.panel.composite;

import java.awt.Color;

import org.jfree.data.xy.DefaultHighLowDataset;

import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ChartColorConfig;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.layout.TableLayout;

public class CombinedChartHeaderPanel extends IQPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private OpenHighLowClosePanel openHighLowClosePanel;
    private CombinedToolMenuPanel compositeToolMenuPanel;
    private CombinedChartDataPanel combinedChartDataPanel;
    //private IQLabel showTimeTypeLabel = new IQLabel();
    private CombinedChartPanel combinedChartPanel;
    private boolean isFiveMinChart;
    private Color normalTextColor;

    public CombinedChartHeaderPanel(Screen screen, CombinedChartPanel combinedChartPanel,
            CombinedChartDataPanel combinedChartDataPanel, boolean isTV_Mode3) {
    	
    	
    	
        this.combinedChartPanel = combinedChartPanel;
        this.combinedChartDataPanel = combinedChartDataPanel;
        this.screen = screen;
        this.isTV_Mode3 = isTV_Mode3;//this.screen.isTV3_Mode();
        createGUI();
        // this.setColor();
    }

    public void setShowStyle(int showStyle) {
    	openHighLowClosePanel.setShowStyle(showStyle);
    }

    
    private void createGUI() {
        //showTimeTypeLabel.setHorizontalAlignment(IQLabel.RIGHT);
        openHighLowClosePanel = new OpenHighLowClosePanel(isTV_Mode3, OpenHighLowClosePanel.SINGLE_CHART);
        compositeToolMenuPanel = new CombinedToolMenuPanel(this.screen, this, this.combinedChartPanel);
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 28 / 43d, TableLayout.FILL } }));
        this.add(compositeToolMenuPanel, "0,0");
        this.add(openHighLowClosePanel, "0,1");
        
    }

    public void clearPointButton(){
    	// compositeToolMenuPanel.clearSelection(group);
		if(this.isTV_Mode3) {
    		compositeToolMenuPanel.clearPointButton();
		}
    }
    
    public OpenHighLowClosePanel getOpenHighLowClosePanel() {
        return openHighLowClosePanel;
    }

    public void setText() {
        openHighLowClosePanel.setText();
        compositeToolMenuPanel.setText();
    }

    public void setFont() {
        openHighLowClosePanel.setFont();
        compositeToolMenuPanel.setFont();
    }

    public void setColor() {
        //showTimeTypeLabel.setForeground(Color.blue);
//        this.setBackground(ResManager.getColor("MainChartOuterColor"));
//        this.setBackground(new Color(10,30,48));
		if(this.isTV_Mode3) {
        	openHighLowClosePanel.setColor();
		} else {
	        this.setBackground(ResManager.getColor("MainChartOuterColor"));	
				
		}
        //openHighLowClosePanel.setOpaque(false);
//        openHighLowClosePanel.setVisible(true);
        
//        this.removeAll();
//        this.setOpaque(true);
//        this.setBackground(Color.RED);
        
        compositeToolMenuPanel.setColor();
    }

    @Override
    public void clearData() {
        openHighLowClosePanel.clearData();
    }

    
    public void freshValue(DefaultHighLowDataset dataset, int index, String realyTime, long realyTime_long) {
        openHighLowClosePanel.freshValue(dataset, index, realyTime, realyTime_long);
    }
    
    public void freshValue(DefaultHighLowDataset dataset, int index, String realyTime) {
        openHighLowClosePanel.freshValue(dataset, index, realyTime);
    }

    public void changeChartTimeType(String timetype) {
        this.clearData();
        openHighLowClosePanel.setTimeType(timetype);
        combinedChartDataPanel.changeTimeType(timetype);
        if (timetype.equals(IChart.TIME_TYPE_5_MIN)) {
            isFiveMinChart = true;
        } else if (timetype.equals(IChart.TIME_TYPE_DAILY)) {
            isFiveMinChart = false;
        }
    }

    public void clearHandSelecte() {
        compositeToolMenuPanel.clearHandSelecte();
    }

    public void changeChartShapeType(String shapeType) {
        combinedChartDataPanel.changeChartShapeType(shapeType);
    }

    public void changeMouseOperationType(int type) {
        combinedChartDataPanel.setMouseOperationType(type);
        if (type != CombinedToolMenuPanel.NONE) {
            this.combinedChartPanel.clearPointButton();
            if (CombinedToolMenuPanel.HAND == type) {
                compositeToolMenuPanel.checkedHandBox();
                this.combinedChartPanel.setEditorButtonDisable(true);
            } else {
                this.combinedChartPanel.setEditorButtonDisable(false);
            }
        }
    }

    public void zoomChart(double zoomRange) {
        combinedChartDataPanel.zoomChart(zoomRange);
    }

    public void setChartTimeType(String timeType) {
        openHighLowClosePanel.setTimeType(timeType);
        compositeToolMenuPanel.setTimeTypeRadioSelected(timeType);
    }

    public void setChartShapeType(String shapeType) {
        compositeToolMenuPanel.setShapeRadioRadioSelected(shapeType);
    }

    public void setChartGridLine(String type, boolean isSelected) {
        compositeToolMenuPanel.setChartGridLine(type, isSelected);
    }

    public void setChartOperation(int type) {
        compositeToolMenuPanel.setMouseOperationType(type);
    }

    public void changeButtonEnbale(boolean b) {
        compositeToolMenuPanel.changeButtonEnbale(b);
    }

    public void setChartTimeTypeTitle(String timeTitleKey) {
        openHighLowClosePanel.setChartTimeTypeTitle(timeTitleKey);
    }

    public CombinedChartDataPanel getCombinedChartDataPanel() {
        return combinedChartDataPanel;
    }

    public boolean isFiveMinChart() {
        return isFiveMinChart;
    }

    public void configChartColor(DataModel model) {
        ChartColorConfig chartColorConfig = model.getCurrentColorConfig();
        this.compositeToolMenuPanel.setBackground(chartColorConfig.getAppToolbarBGColor());
        Color OHLCValueColor = chartColorConfig.getChartInfoValueTextColor();
        normalTextColor = chartColorConfig.getAppNormalTextColor();
        if(!this.isTV_Mode3) {
        	openHighLowClosePanel.setColor(normalTextColor, OHLCValueColor, chartColorConfig.getAppBodyBGColor());
		}
    }

    public void destory() {
        this.compositeToolMenuPanel.destory();
    }

    public CombinedToolMenuPanel getCompositeToolMenuPanel() {
        return compositeToolMenuPanel;
    }

}
