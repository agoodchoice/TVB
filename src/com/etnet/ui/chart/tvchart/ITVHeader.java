package com.etnet.ui.chart.tvchart;

import com.etnet.ui.comm.Screen;

public interface ITVHeader {

    // StockInfoPanel getCurrStockInfoPanel();

    Screen getScreen();

    void changeCode(String newcode, int type, int getmonth);

    void changeStockInfoPanelState(String selectedStr);

}
