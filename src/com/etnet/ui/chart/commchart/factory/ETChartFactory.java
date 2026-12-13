package com.etnet.ui.chart.commchart.factory;

import com.etnet.ui.chart.commchart.panel.ITransMsgToOuterScreen;
import com.etnet.ui.chart.commchart.panel.composite.CombinedChartPanel;
import com.etnet.ui.chart.commchart.panel.composite.ToolOpInfo;

public class ETChartFactory {

    public static CombinedChartPanel createCompositeChart(String defaultTimeType, String defaultShapeType,
            ITransMsgToOuterScreen screen, boolean isTV_Mode3) {
        CombinedChartPanel compositeChartPanel = new CombinedChartPanel(screen, isTV_Mode3);
        ToolOpInfo toolOpInfo = new ToolOpInfo();
        if (defaultTimeType != null && !defaultTimeType.equals("")) {
            toolOpInfo.setChartShape(defaultShapeType);
        }
        if (defaultShapeType != null && !defaultShapeType.equals("")) {
            toolOpInfo.setTimeType(defaultTimeType);
        }
        compositeChartPanel.setToolOpInfo(toolOpInfo);
        return compositeChartPanel;
    }
    
    public static CombinedChartPanel createCompositeChart(String defaultTimeType, String defaultShapeType,
            ITransMsgToOuterScreen screen) {
    	
        return createCompositeChart(defaultTimeType, defaultShapeType, screen, false);
    }
}
