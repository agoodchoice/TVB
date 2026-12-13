package com.etnet.ui.chart.commchart.bean;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TimeZone;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Vector;

import org.jfree.data.time.DateRange;
import org.jfree.data.xy.DefaultHighLowDataset;

import com.etnet.client.IQClient;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainStruct;
import com.etnet.storage.structformatter.chartformatter.grouping.GroupingController;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.util.IndexFutureUtil;

public class MainChartDataAccess {

    private String timeType;
    private Calendar calendar;
    private SimpleDateFormat sdf;
    private SimpleDateFormat sdf_daily;
    private IChart chart;
    private Map<String, ChartMainDataInfo> codeToMainDataInfoMap = new HashMap<String, ChartMainDataInfo>();
    private String chartModel = "";
    private List<String> totalDateList;
    private HashMap<String, SortedMap<String, ChartMainStruct>> tempCompareSortedMap;
    private ArrayList<String> keyList;
    private TreeSet<String> updateNewDatesSet;
    private Date compareRealBeginTime;
    private Map<String, ChartData> codeToChartDataMap;
    private DataType dataType = DataType.price;
    private Date selfDefineBeginTime;
    private DateRange origionDateRange;

    public enum DataType {
        price, percentage
    }

    public void setChartModel(String chartModel) {
        this.chartModel = chartModel;
    }

    public MainChartDataAccess() {
        codeToMainDataInfoMap.clear();
    }

    public MainChartDataAccess(IChart chart) {
        super();
        this.chart = chart;
        codeToMainDataInfoMap.clear();
    }

    public void setTimeType(String timeType) {
        this.timeType = timeType;
        sdf = ChartDataUtil.getDateFormat(timeType);
        sdf_daily =  ChartDataUtil.getDateFormat(IChart.TIME_TYPE_DAILY);
        calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
    }

    public ChartMainDataInfo getMainDataInfo(String key) {
        return this.codeToMainDataInfoMap.get(key);
    }

    public synchronized void createMainDataset(Map<String, ChartData> codeToChartDataMap) {
        this.codeToChartDataMap = codeToChartDataMap;
        if (chartModel.equals(IChart.CHART_MODEL_COMPARE) && codeToChartDataMap.size() > 1) {
            handleCompareData(codeToChartDataMap);
        } else {
            if (codeToMainDataInfoMap.size() > 1) {
                this.cleardata();
            }
            synchronized (codeToChartDataMap) {
                Iterator<String> iterator = codeToChartDataMap.keySet().iterator();
                while (iterator.hasNext()) {
                    String key = iterator.next();
                    ChartData chartData = codeToChartDataMap.get(key);
                    ChartMainMap chartMainMap = chartData.getMainMap();
                    if (chartMainMap == null || chartMainMap.size() <= 0) {
                        continue;
                    }
                    SortedMap<String, ChartMainStruct> itemsTimeValueMap = chartMainMap.getMap();
                    if (itemsTimeValueMap == null || itemsTimeValueMap.keySet().size() == 0) {
                        continue;
                    }
                    handleChartData(key, itemsTimeValueMap);
                }
            }
        }
        if (this.selfDefineBeginTime == null) {
            this.origionDateRange = calculateOrigionDateRange(codeToMainDataInfoMap);
        }
        if (chart != null) {
            chart.setDataset(codeToMainDataInfoMap);
        }
    }

    private DateRange calculateOrigionDateRange(Map<String, ChartMainDataInfo> codeToMainDataInfoMap) {
        if (chartModel.equals(IChart.CHART_MODEL_COMPARE)) {
            if (codeToMainDataInfoMap.size() == 1) {
                String key = (String) codeToMainDataInfoMap.keySet().toArray()[0];
                DefaultHighLowDataset dataset = codeToMainDataInfoMap.get(key).getPriceDataset();
                if (dataset.getItemCount(0) > 0) {
                    Date beginTime = dataset.getXDate(0, 0);
                    Date endTime = dataset.getXDate(0, dataset.getItemCount(0) - 1);
                    return new DateRange(beginTime, endTime);
                }
            } else if (codeToMainDataInfoMap.size() > 1) {
                List<Date> dateList = this.getTotalDateList();
                if (dateList != null && dateList.size() > 0) {
                    return new DateRange(dateList.get(0), dateList.get(dateList.size() - 1));
                }
            }
        }
        return null;
    }

    private void handleChartData(String key, SortedMap<String, ChartMainStruct> itemsTimeValueMap) {
        ChartMainDataInfo dataInfo = codeToMainDataInfoMap.get(key);
        boolean isFOREX = DataLoadScreen.isFOREX(key);
        // System.err.println("~~~~~isFOREX=" + isFOREX);
        
        boolean isDAILY_LAST2_FID =  key.endsWith(StaticConst.DAILY_LAST2_FID);
        
        // System.err.println("~~~~~~~~~~~~~~~~~~~~key=" + key +", isDAILY_LAST2_FID=" + isDAILY_LAST2_FID);
        
        if (dataInfo != null && !DataLoadScreen.isFOREX(key) && !isDAILY_LAST2_FID) {
            int totalItemCount = dataInfo.getDataCount();
            if (totalItemCount > itemsTimeValueMap.size()) {
                this.createAllHighLowDataset(key, itemsTimeValueMap);
                dataInfo.setUpdateFlag(false);
                return;
            }
            String lastValidateTime = getLastValidateTime(key, itemsTimeValueMap);
            if (totalItemCount == itemsTimeValueMap.size()) {
                if (!checkIfSameWithChartLastCandle(lastValidateTime, dataInfo)) {
                    this.createAllHighLowDataset(key, itemsTimeValueMap);
                    dataInfo.setUpdateFlag(false);
                    return;
                }
                updateTheLastOneDataset(key, dataInfo, lastValidateTime, itemsTimeValueMap);
            } else if (itemsTimeValueMap.size() - totalItemCount == 1) {
                if (!checkIfSameWithChartLastCandle(lastValidateTime, dataInfo)) {
                    this.createAllHighLowDataset(key, itemsTimeValueMap);
                    dataInfo.setUpdateFlag(false);
                    return;
                }
                dataInfo.setDataCount(itemsTimeValueMap.size());
                if (itemsTimeValueMap.size() > 1) {
                    updateTheLastOneDataset(key, dataInfo, lastValidateTime, itemsTimeValueMap);
                }
                insertDataset(key, dataInfo, lastValidateTime, itemsTimeValueMap);
                dataInfo.setUpdateFlag(true);
            } else {
                if (this.chartModel.equals(IChart.CHART_MODEL_COMPARE)) {
                    this.cleardata();
                    this.firstCreateCompareData(codeToChartDataMap);
                } else {
                    createAllHighLowDataset(key, itemsTimeValueMap);
                    dataInfo.setUpdateFlag(false);
                }
            }
           // System.err.println("~~Step001~~~chart data to create partly ");
        } else {
        	// System.err.println("~~Step002~~~isFOREX  chart data  to create totally");
            createAllHighLowDataset(key, itemsTimeValueMap);
        }
    }

    private String getLastValidateTime(String key, SortedMap<String, ChartMainStruct> itemsTimeValueMap) {
        Vector<String> timeStrList = new Vector<String>(itemsTimeValueMap.keySet());
        for (int i = timeStrList.size() - 1; i >= 0; i--) {
            ChartMainStruct struct = itemsTimeValueMap.get(timeStrList.get(i));
            if (this.isValidateDate(key, struct)) {
                return timeStrList.get(i);
            }
        }
        return null;
    }

    private void handleCompareData(Map<String, ChartData> codeToChartDataMap) {
        if (codeToChartDataMap.size() > 1) {
            if (totalDateList == null || totalDateList.size() == 0
                    || codeToChartDataMap.size() != this.tempCompareSortedMap.size()
                    || !codeToChartDataMap.keySet().equals(this.tempCompareSortedMap.keySet())) {
                this.cleardata();
                firstCreateCompareData(codeToChartDataMap);
            } else {
                Iterator<String> iterator = codeToChartDataMap.keySet().iterator();
                while (iterator.hasNext()) {
                    String key = iterator.next();
                    ChartData chartData = codeToChartDataMap.get(key);
                    ChartMainMap chartMainMap = chartData.getMainMap();
                    if (chartMainMap == null || chartMainMap.size() <= 0)
                        continue;
                    SortedMap<String, ChartMainStruct> itemsTimeValueMap = chartMainMap.getMap();
                    if (itemsTimeValueMap == null || itemsTimeValueMap.keySet().size() == 0)
                        continue;
                    List<String> itemsTimeKeyList = new ArrayList<String>();
                    itemsTimeKeyList.addAll(itemsTimeValueMap.keySet());
                    String lastTimeInChart = totalDateList.get(totalDateList.size() - 1);
                    int updateIndex = itemsTimeKeyList.indexOf(lastTimeInChart);
                    if (updateIndex != -1) {
                        for (int i = updateIndex; i < itemsTimeKeyList.size(); i++) {
                            // to fix code Suspension, Suspension but it's tcp data can be recieved,
                            // data is open=0.0, high=0.0, low=0.0 , close='the value of before Suspension'
                            // so this value is not validate , need to make up data.
                            if (this.isValidateDate(key, itemsTimeValueMap.get(itemsTimeKeyList.get(i)))) {
                                tempCompareSortedMap.get(key).put(itemsTimeKeyList.get(i),
                                                                  itemsTimeValueMap.get(itemsTimeKeyList.get(i)));
                            } else if (i > 0) {
                                tempCompareSortedMap.get(key).put(itemsTimeKeyList.get(i),
                                                                  itemsTimeValueMap.get(itemsTimeKeyList.get(i - 1)));
                            }
                            updateOthersCompareCodeMap(key, itemsTimeKeyList.get(i));
                        }
                    } else {
                        try {
                            int originLastIndex = 0;
                            TreeSet<String> set = new TreeSet<String>();
                            for (int i = itemsTimeKeyList.size() - 1; i >= 0; i--) {
                                if (this.sdf.parse(itemsTimeKeyList.get(i)).compareTo(this.sdf.parse(lastTimeInChart)) > 0) {
                                    set.add(itemsTimeKeyList.get(i));
                                } else {
                                    originLastIndex = i;
                                    break;
                                }
                            }
                            if (set.size() == 0) {
                                // this case is , current update time less than other line begin time. so need to renew
                                // create data, keep all make up data be update.
                                this.cleardata();
                                this.firstCreateCompareData(codeToChartDataMap);
                                return;
                            } else {
                                Iterator<String> its = set.iterator();
                                while (its.hasNext()) {
                                    String date = its.next();
                                    // to fix code Suspension, Suspension but it's tcp data can be recieved,
                                    // data is open=0.0, high=0.0, low=0.0 , close='the value of before Suspension'
                                    // so this value is not validate , need to make up data.
                                    if (this.isValidateDate(key, itemsTimeValueMap.get(date))) {
                                        tempCompareSortedMap.get(key).put(date, itemsTimeValueMap.get(date));
                                    } else {
                                        tempCompareSortedMap.get(key).put(
                                                                          date,
                                                                          itemsTimeValueMap.get(itemsTimeKeyList
                                                                                  .get(originLastIndex)));
                                    }
                                    updateOthersCompareCodeMap(key, date);
                                }
                            }
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }
                    }
                }
                Iterator<String> it = tempCompareSortedMap.keySet().iterator();
                while (it.hasNext()) {
                    String key = it.next();
                    handleChartData(key, tempCompareSortedMap.get(key));
                }
            }
        }
    }

    public DateRange getOrigionTimeRange() {
        return origionDateRange;
    }

    private void updateOthersCompareCodeMap(String key, String date) {
        if (!updateNewDatesSet.contains(date) && !totalDateList.contains(date)) {
            totalDateList.addAll(updateNewDatesSet);
            updateNewDatesSet.clear();
            updateNewDatesSet.add(date);
        }
        if (!totalDateList.contains(date)) {
            for (int j = 0; j < keyList.size(); j++) {
                if (!keyList.get(j).equals(key)) {
                    SortedMap<String, ChartMainStruct> currentMap = tempCompareSortedMap.get(keyList.get(j));
                    if (currentMap.get(date) == null) {
                        Object[] dates = currentMap.keySet().toArray();
                        if (dates.length > 0) {
                            currentMap.put(date, currentMap.get(dates[dates.length - 1]));
                        }
                    }
                }
            }
        }
    }

    private void firstCreateCompareData(Map<String, ChartData> codeToChartDataMap) {
        List<SortedMap<String, ChartMainStruct>> storeList = new ArrayList<SortedMap<String, ChartMainStruct>>();
        List<List<String>> dateList = new ArrayList<List<String>>();
        keyList = new ArrayList<String>();
        updateNewDatesSet = new TreeSet<String>();
        Iterator<String> iterator = codeToChartDataMap.keySet().iterator();
        while (iterator.hasNext()) {
            String key = iterator.next();
            keyList.add(key);
            ChartData chartData = codeToChartDataMap.get(key);
            ChartMainMap chartMainMap = chartData.getMainMap();
            List<String> tempDateList = new ArrayList<String>();
            if (chartMainMap == null || chartMainMap.size() <= 0) {
                dateList.add(tempDateList);
                storeList.add(null);
                continue;
            }
            SortedMap<String, ChartMainStruct> itemsTimeValueMap = copySortMap(chartMainMap.getMap());
            storeList.add(itemsTimeValueMap);
            if (itemsTimeValueMap == null || itemsTimeValueMap.keySet().size() == 0) {
                dateList.add(tempDateList);
                continue;
            }
            tempDateList.addAll(itemsTimeValueMap.keySet());
            dateList.add(tempDateList);
        }
        totalDateList = groupingDate(dateList, storeList);
        if (totalDateList.size() == 0) {
            this.codeToMainDataInfoMap.clear();
            return;
        }
        tempCompareSortedMap = new HashMap<String, SortedMap<String, ChartMainStruct>>();
        List<SortedMap<String, ChartMainStruct>> newtoreList = makeUpSomeDate(storeList, totalDateList);
        for (int i = 0; i < keyList.size(); i++) {
            tempCompareSortedMap.put(keyList.get(i), newtoreList.get(i));
            handleChartData(keyList.get(i), newtoreList.get(i));
        }
    }

    private SortedMap<String, ChartMainStruct> copySortMap(SortedMap<String, ChartMainStruct> map) {
        TreeMap<String, ChartMainStruct> copyMap = new TreeMap<String, ChartMainStruct>();
        synchronized (map) {
            Iterator<String> iterator = map.keySet().iterator();
            while (iterator.hasNext()) {
                String code = iterator.next();
                ChartMainStruct value = map.get(code);
                if (this.isValidateDate(code, value)) {
                    copyMap.put(code, value);
                }
            }
        }
        return copyMap;
    }

    private List<SortedMap<String, ChartMainStruct>> makeUpSomeDate(List<SortedMap<String, ChartMainStruct>> storeList,
            List<String> totalDateList) {
        List<SortedMap<String, ChartMainStruct>> newtoreList = new ArrayList<SortedMap<String, ChartMainStruct>>();
        for (int i = 0; i < storeList.size(); i++) {
            SortedMap<String, ChartMainStruct> newStoreMap = Collections
                    .synchronizedSortedMap(new TreeMap<String, ChartMainStruct>());
            SortedMap<String, ChartMainStruct> storeData = storeList.get(i);
            if (storeData != null) {
                for (int j = 0; j < totalDateList.size(); j++) {
                    String key = totalDateList.get(j);
                    if (j == 0) {
                        newStoreMap.put(key, storeData.get(key));
                    } else {
                        String previousKey = totalDateList.get(j - 1);
                        if (storeData.get(key) == null) {
                            newStoreMap.put(key, newStoreMap.get(previousKey));
                        } else {
                            newStoreMap.put(key, storeData.get(key));
                        }
                    }
                }
            }
            newtoreList.add(newStoreMap);
        }
        return newtoreList;
    }

    public List<Date> getTotalDateList() {
        if (totalDateList == null) {
            return null;
        }
        List<Date> dateList = new ArrayList<Date>();
        for (int i = 0; i < this.totalDateList.size(); i++) {
            try {
                dateList.add(this.sdf.parse(this.totalDateList.get(i)));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        return dateList;
    }

    private boolean isValidateDate(String code, ChartMainStruct itemValue) {
        if (itemValue == null || itemValue.getHigh() == null || itemValue.getLow() == null
                || itemValue.getOpen() == null || itemValue.getClose() == null)
            return false;
        if (IndexFutureUtil.containDisplayCodeOrRealCode(code)) {
            IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(IndexFutureUtil
                    .realCode2DisplayCode(code));
            // if is HongKong index , it not need to check open high low close is zero
            if (struct.getType() == 2 && !GroupingController.is_SH_Index(code) && !GroupingController.is_SZ_Index(code)) {
                return true;
            }
        }
        if (itemValue.getOpen() == 0.0 || itemValue.getHigh() == 0.0 || itemValue.getLow() == 0.0
                || itemValue.getClose() == 0.0)
            return false;
        return true;
    }

    private String computeCompareBeginTime(List<List<String>> dateList) {
        TreeSet<String> tempSet = new TreeSet<String>();
        for (int i = 0; i < dateList.size(); i++) {
            if (dateList.get(i).size() > 0) {
                tempSet.add(dateList.get(i).get(0));
            } else {
                if (this.dataType == DataType.percentage) {
                    return null;
                }
            }
        }
        String selfDefineDateStr = dataToString(this.selfDefineBeginTime);
        if (selfDefineDateStr != null) {
            tempSet.add(selfDefineDateStr);
        }
        if (tempSet.size() == 0) {
            return null;
        }
        if (this.dataType == DataType.price) {
            if (selfDefineDateStr != null && Long.parseLong(selfDefineDateStr) > Long.parseLong(tempSet.first())) {
                return selfDefineDateStr;
            }
            return tempSet.first();
        }
        return tempSet.last();
    }

    private String dataToString(Date date) {
        if (date != null && !"".equals(date)) {
            SimpleDateFormat format;
            if (ChartDataUtil.isEqualDayTimeType(timeType)) {
                format = ETChartUtil.getDateFormat_GMT8("yyyyMMdd");
            } else {
                format = ETChartUtil.getDateFormat_GMT8("yyyyMMdd0000");
            }
            return format.format(date);
        }
        return null;
    }

    private List<String> groupingDate(List<List<String>> dateList, List<SortedMap<String, ChartMainStruct>> storeList) {
        String beginTimeStr = computeCompareBeginTime(dateList);
        if (beginTimeStr == null) {
            return new ArrayList<String>();
        }
        TreeSet<String> set = new TreeSet<String>();
        try {
            compareRealBeginTime = sdf.parse(beginTimeStr);
            for (int i = 0; i < dateList.size(); i++) {
                List<String> tempDateList = dateList.get(i);
                SortedMap<String, ChartMainStruct> tempStoreList = storeList.get(i);
                if (tempStoreList == null) {
                    continue;
                }
                boolean isHaveCommonData = false;
                for (int j = 0; j < tempDateList.size(); j++) {
                    if (sdf.parse(tempDateList.get(j)).compareTo(compareRealBeginTime) == 0) {
                        set.addAll(tempDateList.subList(j, tempDateList.size()));
                        isHaveCommonData = true;
                        break;
                    } else if (sdf.parse(tempDateList.get(j)).compareTo(compareRealBeginTime) > 0) {
                        if (j > 0) {
                            tempStoreList.put(beginTimeStr, tempStoreList.get(tempDateList.get(j - 1)));
                        }
                        set.addAll(tempDateList.subList(j, tempDateList.size()));
                        isHaveCommonData = true;
                        break;
                    }
                }
                if (!isHaveCommonData) {// if equal , the mean is one code not have data. so not common part.
                    return new ArrayList<String>();
                }
            }
        } catch (ParseException e) {
            return new ArrayList<String>();
        }
        List<String> totalDateList = new ArrayList<String>();
        totalDateList.addAll(set);
        return totalDateList;
    }

    public void setSelfDefineBeginTime(Date date) {
        this.selfDefineBeginTime = date;
        this.cleardata();
        if (codeToChartDataMap != null) {
            this.createMainDataset(codeToChartDataMap);
        }
    }

    public void clearSelfDefineBeginTime() {
        this.selfDefineBeginTime = null;
    }

    public Date getTwoYearAgoTime() {
        Calendar compareChartCalendar = Calendar.getInstance();
        compareChartCalendar.add(Calendar.YEAR, -2);
        compareChartCalendar.add(Calendar.DATE, 1);
        return compareChartCalendar.getTime();
    }

    public void setDataType(DataType dataType) {
        this.dataType = dataType;
    }

    public Date getCompareChartBeginTime() {
        return compareRealBeginTime;
    }

    private void insertDataset(String key, ChartMainDataInfo dataInfo, String timeStr,
            SortedMap<String, ChartMainStruct> itemsTimeValueMap) {
        if (timeStr == null) {
            return;
        }
        ChartMainStruct itemValue = itemsTimeValueMap.get(timeStr);
        Date dateLast;
        try {
            calendar.setTime(sdf.parse(timeStr));
        } catch (Exception e) {
            return;
        }
        Double open = itemValue.getOpen();
        Double high = itemValue.getHigh();
        Double low = itemValue.getLow();
        Double close = itemValue.getClose();
        dateLast = ChartDataUtil.createDate(calendar, timeType);
        dataInfo.getPriceDataset().Add(0, dateLast, itemValue.getHigh(), itemValue.getLow(), itemValue.getClose(),
                                       itemValue.getOpen(), itemValue.getVolume());
        double preClose = dataInfo.getPriceDataset().getCloseValue(0, 0);
        if (this.dataType == DataType.percentage) {
            if (preClose != 0) {
                dataInfo.getPrecentDataset().update(0, dataInfo.getPriceDataset().getItemCount(0) - 1, dateLast,
                                                    (high - preClose) / preClose, (low - preClose) / preClose,
                                                    (close - preClose) / preClose, (open - preClose) / preClose,
                                                    itemValue.getVolume());
            } else {
                dataInfo.getPrecentDataset().update(0, dataInfo.getPriceDataset().getItemCount(0) - 1, dateLast, 0.0,
                                                    0.0, 0.0, 0.0, itemValue.getVolume());
            }
        }
        if (itemValue.getClose() > dataInfo.getDatasetMax()) {
            dataInfo.setDatasetMax(itemValue.getClose());
        }
    }

    private void createAllHighLowDataset(String key, SortedMap<String, ChartMainStruct> itemsTimeValueMap) {
        String date_string = "";
        ArrayList<Double> highList = new ArrayList<Double>();
        ArrayList<Double> lowList = new ArrayList<Double>();
        ArrayList<Double> openList = new ArrayList<Double>();
        ArrayList<Double> closeList = new ArrayList<Double>();
        ArrayList<Double> volumnList = new ArrayList<Double>();
        ArrayList<Date> adateList = new ArrayList<Date>();

        double maxValue = 0;
        Iterator<String> dates = itemsTimeValueMap.keySet().iterator();
        synchronized (itemsTimeValueMap) {
            while (dates.hasNext()) {
                ChartMainStruct itemValue = null;
                Date date_real= null;
                
                try {
                    date_string = dates.next();
                    TimeZone zone = ETChartUtil.getTimeZone(key);
                    sdf = ChartDataUtil.getDateFormat(timeType);
//                    sdf.setTimeZone(zone);
                    if(key.endsWith(StaticConst.DAILY_LAST2_FID)) {
                    	sdf.setTimeZone(IQClient.timeZone_GMT0);
                    	calendar.setTimeZone(IQClient.timeZone_GMT0);
                    } else if(DataLoadScreen.isFOREX(key)) { 
                    	sdf.setTimeZone(IQClient.timeZone_GMT0);
                    	calendar.setTimeZone(IQClient.timeZone_GMT0);
                    } else {
                    	sdf.setTimeZone(IQClient.timeZone_GMT8);
                    	calendar.setTimeZone(IQClient.timeZone_GMT8);
                    }
                    
                    if(key.endsWith(StaticConst.DAILY_LAST2_FID)) {
                    	date_real = sdf_daily.parse(date_string);
                    } else {
                    	date_real = sdf.parse(date_string);
                    }
                    
                    calendar.setTime(date_real);
                    if (this.chartModel.equals(IChart.CHART_MODEL_COMPARE)) {
                        if (this.compareRealBeginTime == null) {
                            this.compareRealBeginTime = this.selfDefineBeginTime;
                        }
                        if (this.compareRealBeginTime != null) {
                            if (calendar.getTime().before(this.compareRealBeginTime)) {
                                continue;
                            }
                        }
                    }
                    itemValue = itemsTimeValueMap.get(date_string);
                } catch (Exception e) {
                    e.printStackTrace();
                    this.cleardata();
                    return;
                }
                if (!isValidateDate(key, itemValue)) {
                    continue;
                }
                // This calendar is GMT 8
                // System.err.println("~~~~~~~~!!!!!!!!!!!!!-------------------------key=" + key);
                if(DataLoadScreen.isFOREX(key)){
                	calendar.setTimeZone(IQClient.timeZone_GMT0);
                }else {
                   // calendar = Calendar.getInstance();
                    calendar.setTimeZone(IQClient.timeZone_GMT8);
                }
                
               // System.err.println("~~~~Key" + key+  "---calendar.zeno=" + calendar.getTimeZone());
                ChartDataUtil.createDate(calendar, timeType);
                if(DataLoadScreen.isFOREX(key)) {
                	//Date date_real= sdf.parse(date_string);
                	Long date_long  = itemValue.getDate_long();
                	// System.err.println("--dateString2=" + date_long);
                	if(date_long != null && date_long != 0l) {
                		Date temp = new Date(date_long.longValue());
                		adateList.add(temp);
                		// System.err.println("--dateString2=" + temp.getTime());
                	} else {
                		//Date date_real= sdf.parse(date_string);
                		adateList.add(date_real);
                	}
                } else {
                	adateList.add(ChartDataUtil.createDate(calendar, timeType));
                }
                
                highList.add(itemValue.getHigh());
                lowList.add(itemValue.getLow());
                openList.add(itemValue.getOpen());
                closeList.add(itemValue.getClose());
                volumnList.add(Double.parseDouble(itemValue.getVolume().toString()));
                if (itemValue.getClose() > maxValue) {
                    maxValue = itemValue.getClose();
                }
            }
        }
        int disSize = highList.size();
        if (disSize <= 0)
            return;
        double high[] = new double[disSize];
        double low[] = new double[disSize];
        double open[] = new double[disSize];
        double close[] = new double[disSize];
        double volumn[] = new double[disSize];

        double high_p[] = new double[disSize];
        double low_p[] = new double[disSize];
        double open_p[] = new double[disSize];
        double close_p[] = new double[disSize];

        Date adate[] = new Date[disSize];
        double preClose = 0.0;
        double absPreClose = 0.0;
        boolean isInitProClose = false;
        for (int i = 0; i < disSize; i++) {
            volumn[i] = volumnList.get(i);
            adate[i] = adateList.get(i);
            high[i] = highList.get(i);
            low[i] = lowList.get(i);
            open[i] = openList.get(i);
            close[i] = closeList.get(i);
            if (this.dataType == DataType.percentage) {
                if (!isInitProClose) {
                    isInitProClose = true;
                    preClose = close[i];
                    absPreClose = Math.abs(preClose);
                }
                if (preClose != 0) {
                    high_p[i] = (high[i] - preClose) / absPreClose;
                    low_p[i] = (low[i] - preClose) / absPreClose;
                    open_p[i] = (open[i] - preClose) / absPreClose;
                    close_p[i] = (close[i] - preClose) / absPreClose;
                }
            }
        }
        ChartMainDataInfo dataInfo = new ChartMainDataInfo();
        dataInfo.setDataCount(itemsTimeValueMap.size());
        dataInfo.setDatasetMax(maxValue);
        dataInfo.setUpdateFlag(false);
        dataInfo.setPriceDataset(new DefaultHighLowDataset("Series" + key, adate, high, low, open, close, volumn));
        if (this.dataType == DataType.percentage) {
            dataInfo.setPrecentDataset(new DefaultHighLowDataset("Series" + key, adate, high_p, low_p, open_p, close_p,
                    volumn));
        }
        this.codeToMainDataInfoMap.put(key, dataInfo);
    }

    private void updateTheLastOneDataset(String key, ChartMainDataInfo dataInfo, String timeStr,
            SortedMap<String, ChartMainStruct> itemsTimeValueMap) {
        ChartMainStruct itemValue = itemsTimeValueMap.get(timeStr);
        try {
            calendar.setTime(sdf.parse(timeStr));
        } catch (Exception e) {
        }
        Double open = itemValue.getOpen();
        Double high = itemValue.getHigh();
        Double low = itemValue.getLow();
        Double close = itemValue.getClose();
        // if have same time ,update it's value
        Date dateLast = ChartDataUtil.createDate(calendar, timeType);
        int index = dataInfo.getPriceDataset().getItemCount(0) - 1;
        dataInfo.getPriceDataset().update(0, index, dateLast, high, low, close, open, itemValue.getVolume());
        double preClose = dataInfo.getPriceDataset().getCloseValue(0, 0);
        if (this.dataType == DataType.percentage) {
            if (preClose != 0) {
                dataInfo.getPrecentDataset().update(0, index, dateLast, (high - preClose) / preClose,
                                                    (low - preClose) / preClose, (close - preClose) / preClose,
                                                    (open - preClose) / preClose, itemValue.getVolume());
            } else {
                dataInfo.getPrecentDataset().update(0, index, dateLast, 0.0, 0.0, 0.0, 0.0, itemValue.getVolume());
            }
        }
        if (itemValue.getClose() > dataInfo.getDatasetMax()) {
            dataInfo.setDatasetMax(itemValue.getClose());
        }
        dataInfo.setUpdateFlag(true);
    }

    private boolean checkIfSameWithChartLastCandle(String lastValidateTime, ChartMainDataInfo dataInfo) {
        if(lastValidateTime == null){
            return false;
        }
        try {
            if (lastValidateTime != null) {
                calendar.setTime(sdf.parse(lastValidateTime));
            }
        } catch (Exception e) {
        }
        Date lastDateInChart = dataInfo.getPriceDataset().getXDate(0, dataInfo.getPriceDataset().getItemCount(0) - 1);
        if (lastDateInChart.compareTo(calendar.getTime()) != 0) {
            return false;
        }
        return true;
    }

    public void cleardata() {
        this.compareRealBeginTime = null;
        this.codeToMainDataInfoMap.clear();
        this.totalDateList = null;
        this.tempCompareSortedMap = null;
        this.keyList = null;
    }
}
