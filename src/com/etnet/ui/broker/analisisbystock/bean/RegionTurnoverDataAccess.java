package com.etnet.ui.broker.analisisbystock.bean;

import java.util.List;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.brokerstruct.RegionStruct;
import com.etnet.ui.ResManager;

public class RegionTurnoverDataAccess {
    Double[] dataList = new Double[6];
    private String chinaRegion = "中資";
    private String hongkongRegion = "港資";
    private String taiwanRegion = "台資";
    private String usRegion = "美資";
    private String europeRegion = "歐資";
    private String othersregion = "其他";

    public Double[] getDataList() {
        return dataList;
    }

    public void setDataList(Double[] dataList) {
        this.dataList = dataList;
    }

    int regionCount = 6;

    public int getRegionCount() {
        return regionCount;
    }

    public void setRegionCount(int regionCount) {
        this.regionCount = regionCount;
    }

    public Double getData(int row) {
        if (dataList != null && row < dataList.length)
            return dataList[row];
        else
            return null;
    }

    public String[] regionName = { chinaRegion, hongkongRegion, taiwanRegion, usRegion, europeRegion, othersregion };

    public String getRegionName(int row) {
        if (row >= 0 && row < 6)
            return regionName[row];
        return "";
    }

    String fieldID;

    public String getFieldID() {
        return fieldID;
    }

    public void setFieldID(String fieldID) {
        this.fieldID = fieldID;
    }

    String code = "";

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void updateData(QuoteQueue queue) {
        for (int i = 0; i < queue.size(); i++) {
            QuoteStruct struct = queue.getStruct(i);
            if (struct != null && code.equals(struct.getCode())) {
                RegionStruct regionData = (RegionStruct) struct.getFieldValueMap().get(fieldID);
                update(regionData);
            }
        }
    }

    public void update(RegionStruct struct) {
        if (struct != null && struct.getRegionStruct() != null) {
            List<Double> regionList = struct.getRegionStruct();
            for (int i = 0; i < regionList.size(); i++) {
                Double d = regionList.get(i);
                switch (i) {
                case 0:
                    dataList[3] = d;
                case 1:
                    dataList[4] = d;
                case 2:
                    dataList[0] = d;
                case 3:
                    dataList[1] = d;
                case 4:
                    dataList[2] = d;
                case 5:
                    dataList[5] = d;
                }
            }
        }
    }

    public void clearData() {
        dataList[0] = 0d;
        dataList[1] = 0d;
        dataList[2] = 0d;
        dataList[3] = 0d;
        dataList[4] = 0d;
        dataList[5] = 0d;
        code = "";
    }

    public void setColor() {

    }

    public void setFont() {

    }

    public void setText() {
        chinaRegion = ResManager.getText("BrokerTransScreen.chinaRegion");
        hongkongRegion = ResManager.getText("BrokerTransScreen.hongkongRegion");
        taiwanRegion = ResManager.getText("BrokerTransScreen.taiwanRegion");
        usRegion = ResManager.getText("BrokerTransScreen.usRegion");
        europeRegion = ResManager.getText("BrokerTransScreen.europeRegion");
        othersregion = ResManager.getText("BrokerTransScreen.othersregion");

        regionName[0] = chinaRegion;
        regionName[1] = hongkongRegion;
        regionName[2] = taiwanRegion;
        regionName[3] = usRegion;
        regionName[4] = europeRegion;
        regionName[5] = othersregion;
    }
}
