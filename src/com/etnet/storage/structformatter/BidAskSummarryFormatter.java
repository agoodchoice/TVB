package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.BidAskSummaryMap;
import com.etnet.storage.struct.fieldstruct.BidAskSummaryStruct;

/**
 * FieldID : 81 SummaryQueue
 * 
 * @classname : BidAskSummarryFormatter.java
 * @author : Chris
 * @version :
 * @date : 2009-12-7
 */

public class BidAskSummarryFormatter extends FieldFormatter {

    IQStorageController iqStorageController;

    private static BidAskSummarryFormatter bidAskSummarryFormatter;

    public static BidAskSummarryFormatter getInstance() {
        if (bidAskSummarryFormatter == null) {
            bidAskSummarryFormatter = new BidAskSummarryFormatter();
        }
        return bidAskSummarryFormatter;
    }

    private BidAskSummarryFormatter() {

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

    // 81 : 29K 9|A|0 #1200 4|A|1 #1900 3|A|2 #12K 5|A|3 #2500 3|A|4
    // #5700 8|B|0#18K 13|B|1#4400 7|B|2#900 7|B|3#3000 1|B|4

    // 6|6|A|0#18|8|A|1#20|10|A|5#23|13|A|9#5|5|B|0#17|7|B|1#19|9|B|5#22|12|B|9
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
            if (datas.length == 4) {
                BidAskSummaryStruct bidAskSummaryStruct = new BidAskSummaryStruct();
                if (datas[3] != null && !datas[3].trim().equals("")) {// spread no is not blank or null.
                    String volume = datas[0];
                    String number = datas[1];

                    String bidAskFlag = datas[2].trim();
                    if (bidAskFlag.equals("B")) {
                        bidAskSummaryStruct.setBidNumber(number);
                        bidAskSummaryStruct.setBidVolume(volume);
                    } else if (bidAskFlag.equals("A")) {
                        bidAskSummaryStruct.setAskNumber(number);
                        bidAskSummaryStruct.setAskVolume(volume);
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
