package com.etnet.ui.chart.compare;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import org.jfree.data.xy.DefaultHighLowDataset;

import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.commchart.bean.ChartMainDataInfo;
import com.etnet.ui.chart.compare.bean.CodeInfo;

public class CompareHeaderDataHandler {

    private Vector<CompareTableDataInfo> dataVector = new Vector<CompareTableDataInfo>();
    private String compareTime;
    private List<CodeInfo> codeInfoList;
    private Map<String, DataRange> codeToDataRangeMap = new HashMap<String, DataRange>();
    private DecimalFormat nf = new DecimalFormat("#0.000");
    private Map<String, CompareTableDataInfo> codeToCompareInfoMap = new HashMap<String, CompareTableDataInfo>();

    public CompareTableDataInfo getDataByRow(int rowIndex) {
        if (rowIndex < getRowCount()) {
            return this.dataVector.get(rowIndex);
        }
        return null;
    }

    public int getRowCount() {
        return this.dataVector.size();
    }

    private boolean containInCodeList(String code) {
        for (int i = 0; i < this.codeInfoList.size(); i++) {
            CodeInfo info = this.codeInfoList.get(i);
            if (info.getCode() != null && info.getCode().equals(code)) {
                return true;
            }
        }
        return false;
    }

    private void removeOutOfDateCode() {
        this.compareTime = "";
        Set<String> codeSet = this.codeToCompareInfoMap.keySet();
        Iterator<String> iterator = new HashSet<String>(codeSet).iterator();
        while (iterator.hasNext()) {
            String code = iterator.next();
            if (!this.containInCodeList(code)) {
                this.codeToCompareInfoMap.remove(code);
            }
        }
    }

    public void freshValue(Map<String, ChartMainDataInfo> codeToMainDataInfoMap, int index,
            Map<String, ChartData> codeToChartDataMap, List<Date> timeList) {
        if (codeToMainDataInfoMap == null || codeToMainDataInfoMap.size() == 0 || codeToChartDataMap == null
                || this.codeInfoList == null) {
            this.clearData();
            this.fireTableDataChanged();
            return;
        }
        removeOutOfDateCode();
        dataVector.clear();
        for (int i = 0; i < this.codeInfoList.size(); i++) {
            String code = this.codeInfoList.get(i).getCode();
            CompareTableDataInfo compareInfo = this.codeToCompareInfoMap.get(code);
            if (compareInfo == null) {
                compareInfo = new CompareTableDataInfo();
                compareInfo.setCode(code);
                this.codeToCompareInfoMap.put(code, compareInfo);
            }
            compareInfo.setDisplay(this.codeInfoList.get(i).isDisplay());
            dataVector.add(compareInfo);
            compareInfo.clearData();
            ChartMainDataInfo dataInfo = codeToMainDataInfoMap.get(code);
            if (dataInfo != null) {
                DefaultHighLowDataset dataset = dataInfo.getPriceDataset();
                ChartData data = codeToChartDataMap.get(code);
                if (dataset == null || data == null) {
                    continue;
                }
                handleEachCodeData(dataset, code, data.getRealtime4LastRecord(), index, compareInfo, timeList);
            }
        }
    }

    public void fireTableDataChanged() {
        removeOutOfDateCode();
        dataVector.clear();
        for (int i = 0; i < this.codeInfoList.size(); i++) {
            String code = this.codeInfoList.get(i).getCode();
            CompareTableDataInfo compareInfo = this.codeToCompareInfoMap.get(code);
            if (compareInfo == null) {
                compareInfo = new CompareTableDataInfo();
                compareInfo.setCode(code);
                this.codeToCompareInfoMap.put(code, compareInfo);
            }
            dataVector.add(compareInfo);
        }
    }

    public void clearData() {
        this.dataVector.clear();
        this.codeToDataRangeMap.clear();
        codeToCompareInfoMap.clear();
    }

    public String getCompareTime() {
        return compareTime;
    }

    public List<Date> getTimeList(DefaultHighLowDataset dataset) {
        int totalItemCount = dataset.getItemCount(0);
        List<Date> existedTimeList = new ArrayList<Date>(totalItemCount);
        for (int i = 0; i < totalItemCount; i++) {
            existedTimeList.add(dataset.getXDate(0, i));
        }
        return existedTimeList;
    }

    private void handleEachCodeData(DefaultHighLowDataset dataset, String code, String realyTime, int index,
            CompareTableDataInfo info, List<Date> timeList) {
        List<Date> existedTimeList = timeList;
        if (existedTimeList == null) {
            existedTimeList = getTimeList(dataset);
        }
        int itemCount = existedTimeList.size();
        if (itemCount == 0) {
            this.clearData();
            this.fireTableDataChanged();
            return;
        }
        int origIndex = index;
        if (index < 0 || index >= itemCount) {
            index = itemCount - 1;
        }
        int indexInDataset = computeIndexInDataset(dataset, existedTimeList.get(index));
        if (indexInDataset != -1) {
            double firstClose = dataset.getCloseValue(0, 0);
            double close = dataset.getCloseValue(0, indexInDataset);
            double gatherChange = close - firstClose;
            info.setGatherChange(gatherChange);
            if (firstClose == 0) {
                info.setGatherChangePer(0.00);
            } else {
                info.setGatherChangePer(gatherChange / Math.abs(firstClose));
            }
            info.setNowPrice(close);
            DataRange dataRange = null;
            if (origIndex == -1) {// not use eye to watch
                dataRange = this.codeToDataRangeMap.get(code);
                if (dataRange == null || dataRange.getDataCount() != dataset.getItemCount(0)) {
                    // if first create highest,lowest or data count change
                    dataRange = this.computeMaxMinValue(dataset, code, -1);
                    this.codeToDataRangeMap.put(code, dataRange);
                } else {
                    mergeTodayClosePrice(dataset, dataRange);
                }
            } else {
                dataRange = this.computeMaxMinValue(dataset, code, indexInDataset);
            }
            String maxTime = ETChartUtil.getDateFormat_GMT8("dd/MM/yyyy").format(dataRange.getTimeUpper());
            String minTime = ETChartUtil.getDateFormat_GMT8("dd/MM/yyyy").format(dataRange.getTimeLow());
            String high = nf.format(ETChartUtil.roundNumber(dataRange.getValueUpper(), 3));
            String low = nf.format(ETChartUtil.roundNumber(dataRange.getValueLow(), 3));
            info.setHighValueAndTime(high + " (" + maxTime + ")");
            info.setLowValueAndTime(low + " (" + minTime + ")");
        } else {
            info.setNowPrice(null);
            info.setGatherChange(null);
            info.setGatherChangePer(null);
            info.setHighValueAndTime(null);
            info.setLowValueAndTime(null);
        }
        String time = ETChartUtil.getDateFormat_GMT8("dd/MM/yyyy").format(existedTimeList.get(index));
        compareTime = ETChartUtil.getDateFormat_GMT8("dd/MM/yyyy").format(existedTimeList.get(0)) + " - " + time;
    }

    private int computeIndexInDataset(DefaultHighLowDataset dataset, Date date) {
        return binarySearch(dataset, 0, dataset.getItemCount(0) - 1, date.getTime());
    }

    public int binarySearch(DefaultHighLowDataset dataset, int start, int end, long timeValue) {
        if (start <= end) {
            int middle = (start + end) >> 1;
            long middleValue = dataset.getXDate(0, middle).getTime();
            if (timeValue == middleValue) {
                return middle;
            } else if (timeValue < middleValue) {
                return binarySearch(dataset, start, middle - 1, timeValue);
            } else {
                return binarySearch(dataset, middle + 1, end, timeValue);
            }
        } else {
            return -1;
        }
    }

    private void mergeTodayClosePrice(DefaultHighLowDataset dataset, DataRange dataRange) {
        int lastIndex = dataset.getItemCount(0) - 1;
        double close = dataset.getCloseValue(0, lastIndex);
        if (lastIndex == 0) {// only have one data, it's highest and lowest change according to today close
            dataRange.setValueUpper(close);
            dataRange.setTimeUpper(dataset.getXDate(0, lastIndex));
            dataRange.setValueLow(close);
            dataRange.setTimeLow(dataset.getXDate(0, lastIndex));
        } else {
            if (dataRange.getValueUpper() == null || close > dataRange.getValueUpper()) {
                dataRange.setValueUpper(close);
                dataRange.setTimeUpper(dataset.getXDate(0, lastIndex));
            }
            if (dataRange.getValueLow() == null || close < dataRange.getValueLow()) {
                dataRange.setValueLow(close);
                dataRange.setTimeLow(dataset.getXDate(0, lastIndex));
            }
        }
    }

    private DataRange computeMaxMinValue(DefaultHighLowDataset dataset, String code, int currIndex) {
        int count = dataset.getItemCount(0);
        int endIndex = count;
        if (currIndex > -1) {
            endIndex = Math.min(currIndex + 1, count);
        }
        double tempMax = 0;
        double tempMin = 0;
        int tempMaxIndex = 0;
        int tempMinIndex = 0;
        for (int i = 0; i < endIndex; i++) {
            if (dataset.getCloseValue(0, i) > tempMax) {
                tempMax = dataset.getCloseValue(0, i);
                tempMaxIndex = i;
            }
            if (i == 0) {
                tempMin = dataset.getCloseValue(0, i);
            } else if (dataset.getCloseValue(0, i) < tempMin) {
                tempMin = dataset.getCloseValue(0, i);
                tempMinIndex = i;
            }
        }

        DataRange dataRange = new DataRange();
        dataRange.setValueUpper(tempMax).setValueLow(tempMin).setTimeUpper(dataset.getXDate(0, tempMaxIndex))
                .setTimeLow(dataset.getXDate(0, tempMinIndex)).setDataCount(count);
        return dataRange;
    }

    public void setCodeInfoList(List<CodeInfo> codeInfoList) {
        this.codeInfoList = codeInfoList;
    }

    private class DataRange {
        private Double valueUpper;
        private Double valueLow;
        private Date timeUpper;
        private Date timeLow;
        private int dataCount;

        public Double getValueUpper() {
            return valueUpper;
        }

        public DataRange setValueUpper(Double valueUpper) {
            this.valueUpper = valueUpper;
            return this;
        }

        public Double getValueLow() {
            return valueLow;
        }

        public DataRange setValueLow(Double valueLow) {
            this.valueLow = valueLow;
            return this;
        }

        public Date getTimeUpper() {
            return timeUpper;
        }

        public DataRange setTimeUpper(Date timeUpper) {
            this.timeUpper = timeUpper;
            return this;
        }

        public Date getTimeLow() {
            return timeLow;
        }

        public DataRange setTimeLow(Date timeLow) {
            this.timeLow = timeLow;
            return this;
        }

        public int getDataCount() {
            return dataCount;
        }

        public DataRange setDataCount(int dataCount) {
            this.dataCount = dataCount;
            return this;
        }

    }

    public void clearTableHighLowTempData() {
        this.codeToDataRangeMap.clear();
    }
}
