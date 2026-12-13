package com.etnet.ui.chart.commchart.panel.composite.iface;

import com.etnet.ui.chart.resource.DataModel;

public interface IDataModelAndTi {
    public void changeDataModel(DataModel model, boolean isReset);

    public void configTiNum(DataModel.ETChartPanelConfig chartPanelConfig);
}
