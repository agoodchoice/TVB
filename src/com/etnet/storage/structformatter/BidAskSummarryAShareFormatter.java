package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.BidAskSummaryMap;
import com.etnet.storage.struct.fieldstruct.BidAskSummaryStruct;

/**
 * FieldID : 318 SummaryQueue
 * 
 * @classname : BidAskSummarryFormatter.java
 * @author : Chris
 * @version :
 * @date : 2009-12-7
 */

public class BidAskSummarryAShareFormatter extends FieldFormatter {

    IQStorageController iqStorageController;

    private static BidAskSummarryAShareFormatter bidAskSummarryFormatter;

    public static BidAskSummarryAShareFormatter getInstance() {
        if (bidAskSummarryFormatter == null) {
            bidAskSummarryFormatter = new BidAskSummarryAShareFormatter();
        }
        return bidAskSummarryFormatter;
    }

    private BidAskSummarryAShareFormatter() {

    }

    /**
     * 81 : 29K 9|A|0#1200 4|A|1#1900 3|A|2#12K 5|A|3#2500 3|A|4#5700 8|B|0#18K 13|B|1#4400 7|B|2#900 7|B|3#3000 1|B|4
     */

    public String getField() {
        // TODO Auto-generated method stub
        return field;
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public Object formatList(List value) {
        return null;
    }

    // 201000|11|A|0#162000|17|A|1#
    // AShareData : -1|5500|A|0|4.48#-1|15305|A|1|4.5
    public Object formatString(String value) {
        String string = value;
        String[] values = string.split("#");
        BidAskSummaryMap bidAskSummaryMap = (BidAskSummaryMap) iqStorageController.getIQStorage(code)
                .getFieldValueMap().get(field);
        if (bidAskSummaryMap == null) {
            bidAskSummaryMap = new BidAskSummaryMap();
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, bidAskSummaryMap);
        }
        BidAskSummaryMap bidMap = new BidAskSummaryMap();

        for (int i = 0; i < values.length; i++) {
            String data = values[i];
            String[] datas = data.split("\\|");
            if (datas.length >= 4) {
                BidAskSummaryStruct bidAskSummaryStruct = new BidAskSummaryStruct();
                if (datas[3] != null && !datas[3].trim().equals("")) {// spread no is not blank or null.
                    String volume = datas[1];
                    // if(volume.equals("")){
                    // volume = "0";
                    // }
                    String bidAskFlag = datas[2].trim();
                    String price = "";
                    if (datas.length == 5) {
                        price = datas[4];
                    }
                    // if(price.equals("")){
                    // price = "0";
                    // }
                    if (bidAskFlag.equals("B")) {
                        bidAskSummaryStruct.setBidNumber(datas[0]);
                        bidAskSummaryStruct.setBidVolume(volume);
                        bidAskSummaryStruct.setBidPrice(price);
                    } else if (bidAskFlag.equals("A")) {
                        bidAskSummaryStruct.setAskNumber(datas[0]);
                        bidAskSummaryStruct.setAskVolume(volume);
                        bidAskSummaryStruct.setAskPrice(price);
                    }

                    // String spreadNoString = datas[2];
                    String spreadNoString = datas[3];
                    Integer spreadNo = Integer.parseInt(spreadNoString);
                    bidAskSummaryStruct.setSpreadNo(spreadNo);

                    bidAskSummaryMap.updateMap(spreadNo, bidAskSummaryStruct);
                    bidMap.updateMap(spreadNo, bidAskSummaryStruct);
                }
            }
        }
        return bidMap;
    }
}
