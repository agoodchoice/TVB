package com.etnet.storage.structformatter.chartformatter;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainStruct;
import com.etnet.storage.structformatter.FieldFormatter;
import com.etnet.ui.mainwindowbar.envinfo.UpdatableClock;

/**
 * Chart Formatter To process second chart
 * 
 * @classname : S_ChartFormatter.java
 * @author : Rocky
 * @version :
 * @data : 2010-06-18
 */
public class S_ChartFormatter extends FieldFormatter implements ChartFormatter {// implements
    // ChartFormatter {

    private static S_ChartFormatter chartFormatter;
    public String TRADINGDAY = null;

    // Vector<String> tradeDay = StaticDataController.getTradingDay();

    private Map<String, Map<String, Set<String>>> tiMap = Collections
            .synchronizedMap(new HashMap<String, Map<String, Set<String>>>());

    private IQStorageController iqStorageController;

    private S_ChartFormatter() {

    }

    public static S_ChartFormatter getInstance() {
        if (chartFormatter == null) {
            chartFormatter = new S_ChartFormatter();
        }
        return chartFormatter;
    }

    /**
     * From SS 171.1|5500| |B|10:16|292#171.1|300| |B|10:16|293#
     */
    public synchronized Object formatString(String value) {

        long time = UpdatableClock.getTime();
        if (time == 0)
            time = System.currentTimeMillis();
        // SimpleDateFormat sdf=new SimpleDateFormat("yyyyMMdd hh:mm:ss");

        String timeString = "" + time;

        String valueString = (String) value;

        // System.out.println("ss : " + valueString);
        // System.out.println("timeString : " + timeString);

        if (value == null || valueString.trim().equals(""))
            return null;

        ChartData chartData = (ChartData) iqStorageController.getIQStorage(code).getFieldValueMap().get(field);
        if (chartData == null) {
            chartData = new ChartData();
            chartData.setStockStock(code);
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, chartData);
        }

        ChartMainMap chartMainMap = chartData.getMainMap();
        Set<String> refreshKeySet = chartData.getRefreshKeySet();
        String[] values = valueString.split("#");
        boolean needUpdate = false;
        String realTime4Max = "";

        for (int i = 0; i < values.length; i++) {
            boolean isNewLine = false;
            String data = values[i];
            String[] datas = data.split("\\|", 6);
            if (datas.length == 6) {
                String transType = null;
                if (datas[2] != null && !datas[2].equals("")) {
                    transType = datas[2];
                } else
                    transType = " ";
                if (transType.equals(" ") || transType.equals("U") || transType.equals("Y")) {
                    if (datas[4] != null && !datas[4].equals("")) {
                        ChartMainStruct chartMainStruct = new ChartMainStruct();
                        String date = timeString;
                        chartMainStruct.setDate(date);
                        refreshKeySet.add(date);

                        ChartMainStruct storageStruct = chartMainMap.getStruct(date);
                        if (storageStruct == null) {
                            storageStruct = new ChartMainStruct();
                            storageStruct.setNewLine(true);
                            chartMainMap.addToMap(date, storageStruct);
                            isNewLine = true;
                        }

                        String price = datas[0];
                        chartMainStruct.setOpen(Double.valueOf(price));
                        chartMainStruct.setHigh(Double.valueOf(price));

                        chartMainStruct.setLow(Double.valueOf(price));
                        chartMainStruct.setNewLine(true);

                        chartMainStruct.setClose(Double.valueOf(price));
                        if (datas[1] != null && !datas[1].equals("")) {
                            String volume = datas[1];
                            Long oldVolume = storageStruct.getVolume();
                            if (oldVolume != null) {
                                volume = String.valueOf(Long.valueOf(volume) + Long.valueOf(oldVolume));
                            }
                            chartMainStruct.setVolume(Long.valueOf(volume));
                        }
                        needUpdate = chartMainMap.updateMap(date, chartMainStruct);
                    }
                }
            }
        }
        ChartData chartTiData = null;

        chartData.setRealtime4LastRecord(realTime4Max);

        if (needUpdate) {
            if (this.tiMap.get(code) != null) {
                Set<String> tiList = tiMap.get(code).get(field);
                if (tiList != null && tiList.size() > 0)
                    com.etnet.ti.TiChandler.TiHnaler(false, chartData, tiList);
            }
        }
        if (chartData != null) {
            chartData.setStockStock(code);
            chartTiData = chartData.copy();

        }
        // System.err.println("realTime4Max in BC  = " + realTime4Max);
        return chartTiData;
    }

    /**
     * From HS 1995-05-16 16:06:00,4.592,5.008,4.425,4.508,5308092 1995-05-17 16:06:00,4.425,4.842,4.258,4.758,3053401
     * return ChartMainMap4Warrant
     */
    public synchronized Object formatList(List<String> value) {

        return null;
    }

    public synchronized ChartData setTI(String code, String field, List<String> tiNames) {
        ChartData chartTiData = null;
        Map<String, Set<String>> map = tiMap.get(code);
        if (map == null) {
            map = new HashMap<String, Set<String>>();
            tiMap.put(code, map);
        }
        Set<String> set = new HashSet<String>();
        set.addAll(tiNames);
        map.put(field, set);
        /** Send chartData to TiFormatter */

        ChartData chartData = (ChartData) iqStorageController.getIQStorage(code).getFieldValueMap().get(field);
        if (chartData == null) {
            return null;
        }
        if (this.tiMap.get(code) != null && tiNames.size() > 0) {
            Set<String> tiList = tiMap.get(code).get(field);
            com.etnet.ti.TiChandler.TiHnaler(true, chartData, tiList);
        }
        chartTiData = chartData.copy();

        return chartTiData;
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public String getField() {
        // TODO Auto-generated method stub
        return null;
    }

}
