package com.etnet.ui.chart.commchart.panel.composite.bean;

import java.util.HashMap;

import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.time.TimeSeriesDataItem;

public class TIDataAcessInfo {

    private String code;
    private HashMap<String, TimeSeriesCollection> tiDatasetMap = new HashMap<String, TimeSeriesCollection>();
    private HashMap<String, Integer> tiDataCountMap = new HashMap<String, Integer>();
    private HashMap<String, Double> tiMaxValueMap = new HashMap<String, Double>();

	public Double getSmaPrice(String tiName) {
		
		Double retVal = null;
		if(tiDatasetMap != null) {
			//tiName = "Sma"; 
			TimeSeriesCollection dataset = tiDatasetMap.get("Sma");
			
			if(dataset != null) {				
				int data_size = dataset.getSeriesCount(); // this.data.size()
				for(int series = 0; series < data_size; series++ ) {
					TimeSeries ts = dataset.getSeries(series);
					if(tiName.equals(ts.getKey())) {
						int count  = ts.getItemCount();
						if(count > 0) {
							Number l  = ts.getDataItem(count -1).getValue();
							retVal = (Double)l;
						}
						break;
					}
				}
			}
		}
		return retVal;	
    }
	
    public HashMap<String, TimeSeriesCollection> getTiDatasetMap() {
        return tiDatasetMap;
    }

    public HashMap<String, Integer> getTiDataCountMap() {
        return tiDataCountMap;
    }

    public HashMap<String, Double> getTiMaxValueMap() {
        return tiMaxValueMap;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

}
