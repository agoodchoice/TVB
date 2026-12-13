package com.etnet.ui.sector.bean;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.DefaultListModel;
import javax.swing.table.AbstractTableModel;

import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.sortedstruct.SortFieldInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.translog.Util;

public class DTDCDataAccess {
    public int sortType = 1;
    private String currSelectedCode;
    private static HashMap<String, String> colADMap = new HashMap<String, String>();
    public int start = 0;
    private HashMap<String, DTDCInfo> dataListMap = new HashMap<String, DTDCInfo>();
    private List<DTDCInfo> dataList = new ArrayList<DTDCInfo>();
    public DefaultListModel showListModel = new DefaultListModel();
    public static Map<Integer, DTDCColumnInfo> setupColumnMap = new HashMap<Integer, DTDCColumnInfo>();
    private DTDCComparator comparator = new DTDCComparator(this);
    HashMap<String, DTDCInfo> ashareCodes = new HashMap<String, DTDCInfo>();
    private double rate;
    private boolean isAToH = true;
    private AbstractTableModel model;
    static {
        DTDCColumnInfo setupInfo = new DTDCColumnInfo();
        setupInfo.setCode(1);
        setupInfo.setFieldId(ResManager.getFieldID("code"));
        setupInfo.setShowFieldId("code");
        setupInfo.setRealName("code");
        setupInfo.setWidth(55);
        setupColumnMap.put(1, setupInfo);

        setupInfo = new DTDCColumnInfo();
        setupInfo.setCode(2);
        setupInfo.setFieldId("name");
        setupInfo.setShowFieldId("name");
        setupInfo.setRealName("name");
        setupInfo.setWidth(170);
        setupColumnMap.put(2, setupInfo);

        setupInfo = new DTDCColumnInfo();
        setupInfo.setCode(3);
        setupInfo.setFieldId(ResManager.getFieldID("nominal"));
        setupInfo.setShowFieldId("nominal");
        setupInfo.setRealName("nominal");
        setupInfo.setWidth(105);
        setupColumnMap.put(3, setupInfo);

        setupInfo = new DTDCColumnInfo();
        setupInfo.setCode(4);
        setupInfo.setFieldId(ResManager.getFieldID("change"));
        setupInfo.setShowFieldId("change");
        setupInfo.setRealName("change");
        setupInfo.setWidth(78);
        setupColumnMap.put(4, setupInfo);

        setupInfo = new DTDCColumnInfo();
        setupInfo.setCode(5);
        setupInfo.setFieldId(ResManager.getFieldID("perChange"));
        setupInfo.setShowFieldId("perChange");
        setupInfo.setRealName("perChange");
        setupInfo.setWidth(75);
        setupColumnMap.put(5, setupInfo);

        setupInfo = new DTDCColumnInfo();
        setupInfo.setCode(6);
        setupInfo.setFieldId(ResManager.getFieldID("buySellTurnoverRatioBar"));
        setupInfo.setShowFieldId("buySellTurnoverRatioBar");
        setupInfo.setRealName("buySellTurnoverRatioBar");
        setupInfo.setWidth(108);
        setupColumnMap.put(6, setupInfo);

        setupInfo = new DTDCColumnInfo();
        setupInfo.setCode(7);
        setupInfo.setFieldId(ResManager.getFieldID("turnover"));
        setupInfo.setShowFieldId("turnover");
        setupInfo.setRealName("turnover");
        setupInfo.setWidth(95);
        setupColumnMap.put(7, setupInfo);

        setupInfo = new DTDCColumnInfo();
        setupInfo.setCode(8);
        setupInfo.setFieldId(ResManager.getFieldID("high"));
        setupInfo.setShowFieldId("high");
        setupInfo.setRealName("high");
        setupInfo.setWidth(85);
        setupColumnMap.put(8, setupInfo);

        setupInfo = new DTDCColumnInfo();
        setupInfo.setCode(9);
        setupInfo.setFieldId(ResManager.getFieldID("low"));
        setupInfo.setShowFieldId("low");
        setupInfo.setRealName("low");
        setupInfo.setWidth(85);
        setupColumnMap.put(9, setupInfo);

        setupInfo = new DTDCColumnInfo();
        setupInfo.setCode(10);
        setupInfo.setFieldId(ResManager.getFieldID("weightedAverage"));
        setupInfo.setShowFieldId("weightedAverage");
        setupInfo.setRealName("weightedAverage");
        setupInfo.setWidth(90);
        setupColumnMap.put(10, setupInfo);
    }

    public DTDCDataAccess() {
        colADMap.put("0", SortFieldInfo.SORT_ASC);
        colADMap.put("1", SortFieldInfo.SORT_ASC);
        colADMap.put("2", SortFieldInfo.SORT_ASC);
        colADMap.put("3", SortFieldInfo.SORT_DES);
        colADMap.put("4", SortFieldInfo.SORT_DES);
        colADMap.put("5", SortFieldInfo.SORT_DES);
        colADMap.put("6", SortFieldInfo.SORT_DES);
        colADMap.put("7", SortFieldInfo.SORT_DES);
        colADMap.put("8", SortFieldInfo.SORT_DES);
        colADMap.put("9", SortFieldInfo.SORT_DES);
    }

    public void setModel(AbstractTableModel model) {
        this.model = model;
    }

    public DefaultListModel setShowListModel(List<Integer> columnList) {
        showListModel = new DefaultListModel();
        for (int i = 0; i < columnList.size(); i++) {
            DTDCColumnInfo columnInfo = setupColumnMap.get(columnList.get(i));
            showListModel.addElement(columnInfo);
        }
        return showListModel;
    }

    public int getSortCol() {
        return sortType;
    }

    public DTDCInfo get(int row) {
        int realIndex = row - start;
        if (realIndex >= getSize() || realIndex < 0) {
            return null;
        }
        return dataList.get(realIndex);
    }

    public int getSize() {
        return dataList.size();
    }

    public void clear() {
        dataList.clear();
    }

    public void addStockInfo(DTDCInfo info) {
        dataList.add(info);
    }

    public String getCurrSelectedCode() {
        return currSelectedCode;
    }

    public void setCurrSelectedCode(String currSelectedCode, int col) {
        if (currSelectedCode == null) {
            return;
        }
        if (currSelectedCode.equals(this.currSelectedCode)) {
            if (col != 11) {
                this.currSelectedCode = "";
            }
        } else {
            this.currSelectedCode = currSelectedCode;
        }
    }

    public void changeCode(List<String> codeList) {
        synchronized (dataListMap) {
            dataListMap.clear();
            ArrayList<DTDCInfo> newList = new ArrayList<DTDCInfo>();
            ArrayList<String> oldCodeList = new ArrayList<String>();
            for (int i = 0; i < dataList.size(); i++) {
                DTDCInfo info = dataList.get(i);
                String code = info.getCode();
                if (codeList.contains(code)) {
                    dataListMap.put(code, info);
                    oldCodeList.add(code);
                }
            }
            for (String code : codeList) {
                if (!oldCodeList.contains(code)) {
                    DTDCInfo info = new DTDCInfo();
                    info.setCode(code);
                    String industryName = Util.getIndustryNameBySecCode(code);
                    info.setIndustryName(industryName);
                    String aShareCode = DataLoadScreen.getDTDCAShareCode(code);
                    ashareCodes.put(aShareCode, info);
                    if (aShareCode != null) {
                        info.setCnyCode(aShareCode);
                    }
                    dataListMap.put(info.getCode(), info);
                }
            }
            for (String code : codeList) {
                newList.add(dataListMap.get(code));
            }
            this.dataList = newList;
        }
    }

    public void updateData(QuoteQueue queue) {
        if (queue.size() <= 0) {
            return;
        }
        synchronized (dataListMap) {
            for (int i = 0; i < queue.size(); i++) {
                updateData(queue.getStruct(i));
            }
            sort();
        }
    }

    private void updateData(QuoteStruct struct) {
        Map<String, Object> map = struct.getFieldValueMap();
        String code = struct.getCode();
        DTDCInfo info = dataListMap.get(code);
        if (ashareCodes.keySet().contains(code)) {
            Double nominal = (Double) map.get(ResManager.getFieldID("nominal"));
            info = ashareCodes.get(code);
            if (null != nominal) {
                info.setCnyNominal(nominal);
                double rate = getRate();
                if (rate != 0) {
                    Double hkd = info.getCnyNominal() / rate;
                    info.setHkd(hkd);
                }

                Double cny = info.getCnyNominal();
                Double hkd = info.getHkdNominal();
                if (rate != 0 && cny != null && hkd != null) {
                    calPrem(info, rate, cny, hkd);
                }
            }

            Long turnover = (Long) map.get(ResManager.getFieldID("turnover"));
            if (null != turnover) {
                info.setCnyTurnover(turnover);

                getSumOfTurnover(info);
            }
            Long volume = (Long) map.get(ResManager.getFieldID("volume"));
            if (null != volume) {
                info.setCnyVol(volume);
            }

            Double change = (Double) map.get(ResManager.getFieldID("change"));
            if (null != change) {
                info.setCnyChange(change);
            }
            return;
        }
        if (info == null) {
            return;
        }
        String tcName = (String) map.get(ResManager.getFieldID("nameTChi"));
        String scName = (String) map.get(ResManager.getFieldID("nameSChi"));
        String enName = (String) map.get(ResManager.getFieldID("nameEng"));
        Long turnover = (Long) map.get(ResManager.getFieldID("turnover"));
        Double nominal = (Double) map.get(ResManager.getFieldID("nominal"));
        Long volume = (Long) map.get(ResManager.getFieldID("volume"));
        Double change = (Double) map.get(ResManager.getFieldID("change"));

        if (tcName != null) {
            info.setTcName(tcName);
        }
        if (scName != null) {
            info.setScName(scName);
        }
        if (enName != null) {
            info.setEnName(enName);
        }

        if (turnover != null) {
            info.setHkdTurnover(turnover);
            getSumOfTurnover(info);
        }
        if (volume != null) {
            info.setHkdVol(volume);
        }
        if (null != nominal) {
            info.setHkdNominal(nominal);
            if (rate != 0 && null != info.getCnyNominal()) {
                calPrem(info, rate, info.getCnyNominal(), info.getHkdNominal());
            }
        }
        if (null != change) {
            info.setHkdChange(change);
        }
    }

    private void getSumOfTurnover(DTDCInfo info) {
        Long cny = info.getCnyTurnover();
        Long hkd = info.getHkdTurnover();
        cny = cny == null ? 0 : cny;
        hkd = hkd == null ? 0 : hkd;
        rate = getRate();
        if (rate != 0) {
            Double turnoverSum = cny / rate + hkd;
            info.setTurnover(turnoverSum.longValue());
        }
    }

    private void calPrem(DTDCInfo info, double rate, Double cny, Double hkd) {
        Double temp = priceParse(cny * (1 / rate) + "") / 1000.0;
        String convert = temp.toString();
        double convertPrice = Double.parseDouble(convert);
        Double AToH = (convertPrice - hkd) / hkd * 100;
        info.setPremAToH(AToH);

        temp = priceParse(hkd * rate + "") / 1000.0;
        convert = temp.toString();
        convertPrice = Double.parseDouble(convert);
        Double HToA = (convertPrice - cny) / cny * 100;
        info.setPremHToA(HToA);
    }

    public final DecimalFormat priceFormater1 = new DecimalFormat("######.000");

    public long priceParse(String priceStr) {
        try {
            double price = priceFormater1.parse(priceStr).doubleValue();
            return Math.round(price * 1000);
        } catch (Exception e) {
            return -1;
        }
    }

    public DefaultListModel getShowListModel() {
        return showListModel;
    }

    public void sort() {
        synchronized (dataList) {
            List<DTDCInfo> tempList = new ArrayList<DTDCInfo>();
            tempList.addAll(dataList);
            comparator.order = sortType;
            comparator.setAsc(colADMap.get(sortType + "").equals(SortFieldInfo.SORT_ASC));
            Collections.sort(tempList, comparator);
            dataList = tempList;
        }
    }

    public String getSortAD() {
        return colADMap.get(sortType + "");
    }

    public void changeSortAD(int col) {
        String ad = colADMap.get(col + "");
        if (ad.equals(SortFieldInfo.SORT_DES)) {
            ad = SortFieldInfo.SORT_ASC;
        } else {
            ad = SortFieldInfo.SORT_DES;
        }
        colADMap.put(col + "", ad);
    }

    public void changeSortAD(int col, String sortInfo) {
        sortType = col;
        if (null != sortInfo && (sortInfo.equals(SortFieldInfo.SORT_DES) || sortInfo.equals(SortFieldInfo.SORT_ASC))) {
            colADMap.put(col + "", sortInfo);
        }
        sort();
    }

    public void setRate(double convRate) {
        rate = convRate;
    }

    public double getRate() {
        return rate;
    }

    public void reCalByRate() {
        synchronized (dataList) {
            if (rate != 0) {
                for (DTDCInfo info : dataList) {
                    Double cny = info.getCnyNominal();
                    Double hkd = info.getHkdNominal();
                    if (cny != null && hkd != null) {
                        calPrem(info, rate, cny, hkd);
                    }
                    if (cny != null) {
                        Double conversion = cny / rate;
                        info.setHkd(conversion);
                    }

                    getSumOfTurnover(info);
                }
            }
        }
        sort();
        fireTableDataChanged();
    }

    public void fireTableDataChanged() {
        if (model != null) {
            model.fireTableDataChanged();
        }
    }

    public boolean isAToH() {
        return isAToH;
    }

    public void setIsAToH(boolean flag) {
        isAToH = flag;
    }

    public synchronized void setAsc(boolean isAsc) {
        comparator.setAsc(isAsc);
    }

    public synchronized boolean isAsc() {
        return comparator.isAsc();
    }

    public synchronized void setOrder(int order) {
        comparator.setOrder(order);
    }

    public synchronized int getOrder() {
        return comparator.getOrder();
    }
}