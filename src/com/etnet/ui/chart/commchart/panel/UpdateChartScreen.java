package com.etnet.ui.chart.commchart.panel;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import javax.swing.SwingUtilities;

import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.fieldstruct.FieldStruct;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.ui.comm.Screen;

public class UpdateChartScreen extends Screen {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private IChart chart;

    public UpdateChartScreen(IChart chart) {
        this.chart = chart;
    }

    @Override
    public synchronized void update(final DataStruct dataStruct) {
        if (dataStruct == null) {
            return;
        }
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                if (dataStruct instanceof QuoteQueue) {
                    QuoteQueue value = (QuoteQueue) dataStruct;
                    Set<String> charFidSet = chart.getFieldSet();
                    Map<String, Object> map = value.getStruct(0).getFieldValueMap();
                    Set<String> keys = map.keySet();
                    for (Iterator<String> it = keys.iterator(); it.hasNext();) {
                        String fid = it.next();
                        String chartField = CommandController.convertToOldChartField(fid);
                        if (chartField.indexOf("CI_") != -1 || chartField.indexOf("I") != -1) {
                            if (charFidSet.contains(chartField)) {
                               //  FieldStruct fieldStruct = (FieldStruct) map.get(fid);
                                Object fieldStruct =  map.get(fid);
                                
                                if (fieldStruct instanceof ChartData) {
                                    final ChartData chartData = (ChartData) fieldStruct;
                                    if (chartData.isHttpDataReady()) {
                                        chart.update(chartData);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        });
    }
}
