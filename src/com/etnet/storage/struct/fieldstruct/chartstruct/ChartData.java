package com.etnet.storage.struct.fieldstruct.chartstruct;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.Vector;

import com.etnet.storage.struct.fieldstruct.NetdataStatusFieldStruct;

/**
 * It records the key : titype, value : the data for the titype
 * 
 * @classname : ChartDataMap.java
 * @author : chris
 * @version :
 * @data : 2010-5-13 2010-June-03 Rocky Add stock-code into the class
 */
public class ChartData extends NetdataStatusFieldStruct implements Cloneable {

    /** key : date */
    private ChartMainMap mainMap = new ChartMainMap();

    /** key : titpye, RSI, MACD */
    private Map<String, ChartTIMap> wholeTiMap = Collections.synchronizedMap(new HashMap<String, ChartTIMap>());

    /** The key for the data which need to update */
    private Set<String> refreshKeySet = new HashSet<String>();

    private String stockStock = "";
    private String FieldID = "";
    private String realtime4LastRecord = "";
    public long realtime4LastRecord_long = 0l;
    private boolean bDisTI = true;
    private long todayVol = 0l;

    private long prvVol = 0l;

    private boolean Vol_1_mock = false;

    public boolean isVol_1_mock() {
		return Vol_1_mock;
	}

	public void setVol_1_mock(boolean vol_1_mock) {
		Vol_1_mock = vol_1_mock;
	}
	
    public void setPrvVol(long vol) {
        this.prvVol = vol;
    }

    public long getPrvVol() {
        return this.prvVol;
    }

    public void setTodayVol(long vol) {
        this.todayVol = vol;
    }

    public long getTodayVol() {
        return this.todayVol;
    }

    public ChartMainMap getMainMap() {
        return mainMap;
    }

    public void setMainMap(ChartMainMap mainMap) {
        this.mainMap = mainMap;
    }

    public Map<String, ChartTIMap> getWholeTiMap() {
        return wholeTiMap;
    }

    public void setWholeTiMap(Map<String, ChartTIMap> wholeTiMap) {
        this.wholeTiMap = wholeTiMap;
    }

    public Set<String> getRefreshKeySet() {
        return refreshKeySet;
    }

    public void setRefreshKeySet(Set<String> refreshKeySet) {
        this.refreshKeySet = refreshKeySet;
    }

    public ChartData clone() { // this clone ,it only can clone the type of basic data
        ChartData cloneChartData = null;
        try {
            cloneChartData = (ChartData) super.clone();
        } catch (CloneNotSupportedException e) {
            e.printStackTrace();
        }
        return cloneChartData;
    }

    public Double getClosePrice(String date) {
        Double price = null;
        ChartMainStruct chartMainStruct = this.mainMap.getStruct(date);

        if (chartMainStruct != null) {
            price = chartMainStruct.getClose();
        }

        return price;
    }

    public void removeOneFromMainChart(String date) {
        this.mainMap.getMap().remove(date);
    }

    public String[] getLatestTwoDate() {

        List<String> tempSet = new Vector<String>(this.mainMap.getMap().keySet());

        Collections.sort(tempSet);
        String max2[] = { null, null };

        int size = 0;
        if (tempSet != null) {
            size = tempSet.size();
        }

        if (size >= 2) {
            max2[1] = tempSet.get(size - 1);
            max2[0] = tempSet.get(size - 2);
        } else {
            max2 = null;
        }

        return max2;
    }

    public ChartData copy() {
        ChartData newChartData = new ChartData();
        // Step 1: cp the mainMap
        // ChartMainMap mainMap = new ChartMainMap();
        newChartData.setMainMap(this.mainMap.copy());

        newChartData.setNetdataStatus(this.getNetdataStatus());
        // Step 2: cp wholeTiMap
        // Map<String, ChartTIMap> wholeTiMap = new HashMap<String,
        // ChartTIMap>();

        Set tiSet = this.wholeTiMap.keySet();

        Iterator it = tiSet.iterator();

        while (it.hasNext()) {
            String itName = (String) it.next();
            ChartTIMap value = wholeTiMap.get(itName);

            if (value != null) {
                value = value.copy();
            }

            newChartData.getWholeTiMap().put(itName, value); // .
            // addToMap(itName,
            // this.getStruct(date).copy());
        }

        // newChartData.setWholeTiMap(this.wholeTiMap.copy());

        // step 3:
        // Set<String> refreshKeySet = new HashSet<String>();

        it = this.refreshKeySet.iterator();
        while (it.hasNext()) {
            String refreshkey = (String) it.next();
            newChartData.getRefreshKeySet().add(refreshkey);
        }

        // Step 4: cp the code and real time for the last record.

        newChartData.setStockStock(this.getStockStock());
        newChartData.setFieldID(this.getFieldID());
        newChartData.setRealtime4LastRecord(this.realtime4LastRecord);
        newChartData.realtime4LastRecord_long = this.realtime4LastRecord_long;
        
        newChartData.setDisTI(this.bDisTI);
        newChartData.setTodayVol(this.getTodayVol());
        newChartData.setPrvVol(this.getPrvVol());
        newChartData.setNetdataStatus(this.getNetdataStatus());
        
        newChartData.setVol_1_mock(this.isVol_1_mock());
        
        return newChartData;
    }

    public String getStockStock() {
        return stockStock;
    }

    public void setStockStock(String stockStock) {
        this.stockStock = stockStock;
    }

    public String getFieldID() {
        return FieldID;
    }

    public void setFieldID(String fieldID) {
        FieldID = fieldID;
    }

    public String getRealtime4LastRecord() {
        return realtime4LastRecord;
    }

    public void setRealtime4LastRecord(String realtime4LastRecord) {
        this.realtime4LastRecord = realtime4LastRecord;
    }

    public boolean getDisTI() {
        return this.bDisTI;
    }

    public void setDisTI(boolean bTI) {
        this.bDisTI = bTI;
    }

    public static ChartData filterChartDatabyCalendarDay(int numOfDay, ChartData chartdata) {
        Date numOfDayBefore = new Date();
        ChartData newChartData = new ChartData();
        ChartMainMap mainMap = chartdata.getMainMap();
        ChartMainMap newChartMainMap = new ChartMainMap();
        SortedMap<String, ChartMainStruct> treeMap = mainMap.getMap();
        synchronized (treeMap) {
            Set dataSet = treeMap.keySet();
            Iterator tempIt = dataSet.iterator();
            Calendar tempCalendar = Calendar.getInstance();
            tempCalendar.setTime((new Date()));
            tempCalendar.add(Calendar.DAY_OF_YEAR, -(numOfDay));
            numOfDayBefore = tempCalendar.getTime();
            while (tempIt.hasNext()) {
                try {
                    Object tempObj = tempIt.next();
                    String dateString = tempObj.toString();
                    DateFormat df = new SimpleDateFormat("yyyyMMdd");
                    Date result = df.parse(dateString);
                    if (result.after(numOfDayBefore)) {
                        newChartMainMap.addToMap(dateString, treeMap.get(dateString));
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
        }
        newChartData.setMainMap(newChartMainMap);

        synchronized (chartdata.wholeTiMap) {
            Set tiSet = chartdata.wholeTiMap.keySet();
            Iterator it = tiSet.iterator();
            while (it.hasNext()) {
                String itName = (String) it.next();
                ChartTIMap value = chartdata.wholeTiMap.get(itName);
                if (value != null) {
                    value = value.copy();
                }
                newChartData.getWholeTiMap().put(itName, value); // .
            }
            it = chartdata.refreshKeySet.iterator();
            while (it.hasNext()) {
                String refreshkey = (String) it.next();
                newChartData.getRefreshKeySet().add(refreshkey);
            }
        }

        // Step 4: cp the code and real time for the last record.
        newChartData.setStockStock(chartdata.getStockStock());
        newChartData.setRealtime4LastRecord(chartdata.realtime4LastRecord);
        newChartData.setDisTI(chartdata.bDisTI);
        newChartData.setTodayVol(chartdata.getTodayVol());
        newChartData.setPrvVol(chartdata.getPrvVol());
        newChartData.setNetdataStatus(chartdata.getNetdataStatus());

        return newChartData;

    }

    public String toString() {
        return mainMap.toString();
    }

}
