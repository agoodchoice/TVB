package com.etnet.ui.chart.commchart.panel.composite.iface;

import org.jfree.data.xy.DefaultHighLowDataset;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;

public interface IChartAction {

    public void refreshOHLCValue(DefaultHighLowDataset dataset, int i, String realtime4LastRecord);
    public void refreshOHLCValue(DefaultHighLowDataset dataset, int i, String realtime4LastRecord, long realtime4LastRecord_long);
    
    public void removeSecondTiByName(String ti);

    public void moveTiUp(int index);

    public void moveTiDown(int index);
    public void setShowStyle(int showStyle);
    
    public void synQuoteDatawithChart(QuoteStruct quoteStruct);

}
