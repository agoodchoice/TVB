package com.etnet.ui.chart.commchart.panel.composite.iface;

public interface IChartToolBarOpAction {

    public void changeMouseOperationType(int type);

    public void changeChartTimeType(String timetype, String timeTitleKey);

    public void changeChartShapeType(String shapeType);

    public void changeChartGridLine(String chartGridLines, boolean b);

    public void zoomChart(double zoomRange);
}
