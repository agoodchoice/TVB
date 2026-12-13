package com.etnet.storage.struct.fieldstruct.chartstruct;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * It records the key : tiLineType, value : each line in the ti
 * 
 * @classname : ChartTIMap.java
 * @author : chris
 * @version :
 * @data : 2010-5-13
 */
public class ChartTIMap {

    /** key : tiLineType, RSI1, RSI2, SMA */
    private Map<String, TILineMap> chartTiMap = new HashMap<String, TILineMap>();
    private Map<String, List<Double>> chartTiList = new HashMap<String, List<Double>>();
    private boolean bIsUpdate = true;

    public boolean getIsUpdate() {
        return bIsUpdate;
    }

    public void setIsUpdate(boolean bUpdate) {
        bIsUpdate = bUpdate;
    }

    public Map<String, List<Double>> getChartTiList() {
        return chartTiList;
    }

    public void setChartTiList(Map<String, List<Double>> chartTiList) {
        this.chartTiList = chartTiList;
    }

    public Map<String, TILineMap> getChartTiMap() {
        return chartTiMap;
    }

    public void setChartTiMap(Map<String, TILineMap> chartTiMap) {
        this.chartTiMap = chartTiMap;
    }

    ChartTIMap copy() {

        ChartTIMap newChartTIMap = new ChartTIMap();
        newChartTIMap.setIsUpdate(this.getIsUpdate());

        Set tiSet = this.chartTiMap.keySet();

        Iterator it = tiSet.iterator();

        while (it.hasNext()) {
            String itSubName = (String) it.next();

            TILineMap value = this.chartTiMap.get(itSubName);
            if (value != null) {
                value = value.copy();
            }

            newChartTIMap.getChartTiMap().put(itSubName, value); // . addToMap(itName, this.getStruct(date).copy());
        }

        Set tiSet1 = this.chartTiList.keySet();

        Iterator it1 = tiSet1.iterator();

        while (it1.hasNext()) {
            String itSubName = (String) it1.next();

            List<Double> value = this.chartTiList.get(itSubName);

            newChartTIMap.getChartTiList().put(itSubName, value); // . addToMap(itName, this.getStruct(date).copy());
        }

        // newChartData.getChartTiMap(this.wholeTiMap.copy());

        return newChartTIMap;
    }
}
