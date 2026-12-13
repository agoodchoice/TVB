package com.etnet.storage.struct.fieldstruct.chartstruct;

import java.util.Set;
import java.util.TreeMap;

public class ChartMainMap4Warrant extends ChartData {

    private TreeMap<String, ChartDataStruct4Warrant> chartMap = new TreeMap<String, ChartDataStruct4Warrant>();

    public void addToMap(String date, ChartDataStruct4Warrant chartDataStruct) {
        chartMap.put(date, chartDataStruct);
    }

    public ChartDataStruct4Warrant getStruct(String date) {
        return chartMap.get(date);
    }

    public TreeMap<String, ChartDataStruct4Warrant> getChartMap() {
        return chartMap;
    }

    public Set<String> getSetofDate() {
        return chartMap.keySet();
    }

}
