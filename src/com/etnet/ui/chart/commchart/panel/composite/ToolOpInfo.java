package com.etnet.ui.chart.commchart.panel.composite;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import com.etnet.ui.chart.commchart.panel.IChart;

public class ToolOpInfo implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private int mouseOp = CombinedToolMenuPanel.HAND;
    private String chartShape = IChart.SHAPE_TYPE_CANDLESTICK;
    private String timeType = IChart.TIME_TYPE_DAILY;
    private String gridType = IChart.CHART_GRID_LINES;
    private boolean isSelectedGrid = false;

    public int getMouseOp() {
        return mouseOp;
    }

    public void setMouseOp(int mouseOp) {
        this.mouseOp = mouseOp;
    }

    public String getChartShape() {
        return chartShape;
    }

    public void setChartShape(String chartShape) {
        this.chartShape = chartShape;
    }

    public String getTimeType() {
        return timeType;
    }

    public void setTimeType(String timeType) {
        this.timeType = timeType;
    }

    public String getGridType() {
        return gridType;
    }

    public void setGridType(String gridType) {
        this.gridType = gridType;
    }

    public boolean isSelectedGrid() {
        return isSelectedGrid;
    }

    public void setSelectedGrid(boolean isSelectedGrid) {
        this.isSelectedGrid = isSelectedGrid;
    }

    public Map<String, String> toMap() {
        Map<String, String> map = new HashMap<String, String>();
        map.put("mouseOp", String.valueOf(mouseOp));
        map.put("chartShape", chartShape);
        map.put("timeType", timeType);
        map.put("gridType", gridType);
        map.put("isSelectedGrid", String.valueOf(isSelectedGrid));
        return map;
    }

    public static ToolOpInfo mapToToolOpInfo(Map<String, String> map) {
        ToolOpInfo toolOpInfo = new ToolOpInfo();
        if (map.get("mouseOp") != null) {
            toolOpInfo.setMouseOp(Integer.parseInt(map.get("mouseOp")));
        }
        toolOpInfo.setChartShape(map.get("chartShape"));
        toolOpInfo.setTimeType(map.get("timeType"));
        toolOpInfo.setGridType(map.get("gridType"));
        if (map.get("isSelectedGrid") != null) {
            toolOpInfo.setSelectedGrid(Boolean.parseBoolean(map.get("isSelectedGrid")));
        }
        return toolOpInfo;
    }

}
