package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.BidAskBarStruct;
import com.etnet.utilities.NumberFormatter;

/**
 * An instance of Formatter FieldID = 87 bidAskForceBar
 * 
 * @classname : BidAskFormatter.java
 * @author : Chris
 * @version :
 * @date : 2009-12-4
 */

public class BidAskFormatter extends FieldFormatter {

    private static BidAskFormatter bidAskFormatter;

    public static BidAskFormatter getInstance() {
        if (bidAskFormatter == null) {
            bidAskFormatter = new BidAskFormatter();
        }
        return bidAskFormatter;
    }

    String field;

    private BidAskFormatter() {

    }

    /**
     * 87 : 46600|32000
     */

    public BidAskBarStruct formatData(Long bid, Long ask) {
        if (bid == null) {
            bid = 0l;
        }
        if (ask == null) {
            ask = 0l;
        }
        BidAskBarStruct bidAskBarStruct = new BidAskBarStruct();

        double total = bid + ask;
        double bidPer = 0;
        double askPer = 0;
        if (total != 0) {
            bidPer = bid / total;
            askPer = ask / total;
        }
        double bidF = NumberFormatter.format(bidPer);
        double askF = NumberFormatter.format(askPer);

        bidAskBarStruct.setBidPer(bidF);
        bidAskBarStruct.setAskPer(askF);
        return bidAskBarStruct;
    }

    public String getField() {
        // TODO Auto-generated method stub
        return field;
    }

    IQStorageController iqStorageController;

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public Object formatList(List value) {
        return null;
    }

    public Object formatString(String value) {
        BidAskBarStruct bidAskBarStruct = new BidAskBarStruct();
        String string = value;
        String[] values = string.split("\\|");
        if (values.length == 2) {
            double bid = Double.parseDouble(values[1]);
            double ask = Double.parseDouble(values[0]);
            double total = bid + ask;
            double bidPer = 0;
            double askPer = 0;
            if (total != 0) {
                bidPer = bid / total;
                askPer = ask / total;
            }
            double bidF = NumberFormatter.format(bidPer);
            double askF = NumberFormatter.format(askPer);

            bidAskBarStruct.setBidPer(bidF);
            bidAskBarStruct.setAskPer(askF);
        }
        iqStorageController.getIQStorage(code).getFieldValueMap().put(field, bidAskBarStruct);
        return bidAskBarStruct;
    }

}
