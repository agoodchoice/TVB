package com.etnet.ui.chart.commchart.panel;

import java.awt.Point;

import javax.swing.JFrame;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.comm.Screen;

public interface ITransMsgToOuterScreen {
    JFrame getFrame();

    Screen getScreen();

    void clearPointButton();
    public boolean isInLegendArea(Point p);

    void setEditorButtonDisable(boolean b);
    
    public void setTV_showStyle(boolean isShow_TI_name_mainChart); 
    public void synQuoteDatawithChart(QuoteStruct quoteStruct);
    public void setChartTimeType(String chartTimeType);
    public void resetConfig();
    
}
