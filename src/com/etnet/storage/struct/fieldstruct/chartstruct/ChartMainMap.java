package com.etnet.storage.struct.fieldstruct.chartstruct;

import java.util.Collections;
import java.util.Iterator;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * @classname : ChartMainMap.java
 * @author : chris
 * @version :
 * @data : 2010-3-30
 */
public class ChartMainMap {
    /** key : date */
    private SortedMap<String, ChartMainStruct> chartMap = Collections
            .synchronizedSortedMap(new TreeMap<String, ChartMainStruct>());

    public boolean updateMap(String date, ChartMainStruct updateData) {
        ChartMainStruct chartDataStruct = chartMap.get(date);
        if (chartDataStruct == null) {
            addToMap(date, updateData);
            return true;
        } else {
            Double oldHigh = chartDataStruct.getHigh();
            Double newHigh = updateData.getHigh();
            Double oldLow = chartDataStruct.getLow();
            Double newLow = updateData.getLow();
            Long oldVolume = chartDataStruct.getVolume();
            Long newVolume = updateData.getVolume();
            Double oldOpen = chartDataStruct.getOpen();
            Double newOpen = updateData.getOpen();
            Double oldClose = chartDataStruct.getClose();
            Double newClose = updateData.getClose();
            Long oldTransNo = chartDataStruct.getTransno();
            Long newTransNo = updateData.getTransno();
            if (newTransNo > oldTransNo)
                chartDataStruct.setTransno(newTransNo);
            if (newVolume >= oldVolume || newVolume == 0) {
                if (newVolume > oldVolume)
                    chartDataStruct.setVolume(newVolume);
                if (oldHigh < newHigh) {
                    chartDataStruct.setHigh(newHigh);
                }
                if (newLow > 0.0000001) {
                    if (oldLow == 0d || oldLow > newLow) {
                        chartDataStruct.setLow(newLow);
                    }
                }
                if (newClose > 0.0000001) {
                    chartDataStruct.setClose(newClose);
                }
                if (oldOpen == 0d && newOpen > 0.0000001)
                    chartDataStruct.setOpen(newOpen);
            }

            if (updateData.isUpdateFromHS()) {
                if (newOpen > 0.0000001)
                    chartDataStruct.setOpen(newOpen);
                // System.err.println("newOpen = " + newOpen );
            }

            if (newClose != oldClose || newHigh != oldHigh || newLow != oldLow || newVolume != oldVolume)
                return true;
            else
                return false;
            // if (newVolume != 0 && newClose != 0) {
            // return true;
            // } else {
            // return false;
            // }
        }

    }

    public void addToMap(String date, ChartMainStruct chartDataStruct) {
        chartMap.put(date, chartDataStruct);
    }

    public void addToMap(String date, Double price) {
        ChartMainStruct chartDataStruct = new ChartMainStruct();
        chartDataStruct.setClose(price);
        chartDataStruct.setLow(price);
        chartDataStruct.setOpen(price);
        chartDataStruct.setHigh(price);

        chartDataStruct.setDate(date);
        chartDataStruct.setVolume(null);
        chartDataStruct.setNewLine(true);

        chartMap.put(date, chartDataStruct);
    }

    public SortedMap<String, ChartMainStruct> getMap() {
        return this.chartMap;
    }

    public ChartMainStruct getStruct(String date) {
        return chartMap.get(date);
    }

    public int size() {
        return chartMap.size();
    }

    public ChartMainMap copy() {

        ChartMainMap newChartMainMap = new ChartMainMap();

        // Map<String, ChartMainStruct> newChartMap = new TreeMap<String,
        // ChartMainStruct>();

        Set dataSet = this.chartMap.keySet();
        Iterator dateIt = dataSet.iterator();

        while (dateIt.hasNext()) {
            String date = "";
            try {
                date = (String) dateIt.next();
            } catch (Exception e) {
                continue;
            }

            ChartMainStruct value = this.getStruct(date);

            if (value == null) {
                newChartMainMap.addToMap(date, value);
            } else {
                newChartMainMap.addToMap(date, value.copy());
            }
        }

        return newChartMainMap;
    }

    public String toString() {

        return chartMap.toString();
    }

}
