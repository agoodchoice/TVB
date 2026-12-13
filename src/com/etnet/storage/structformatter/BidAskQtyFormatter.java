package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.BidAskQtyStruct;

/**
 * @classname : BidAskQtyFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-4-20
 */
public class BidAskQtyFormatter extends FieldFormatter {

    private IQStorageController iqStorageController;
    private static BidAskQtyFormatter bidAskQtyFormatter;

    private BidAskQtyFormatter() {

    }

    public static BidAskQtyFormatter getInstance() {
        if (bidAskQtyFormatter == null) {
            bidAskQtyFormatter = new BidAskQtyFormatter();
        }
        return bidAskQtyFormatter;
    }

    public String getField() {
        // TODO Auto-generated method stub
        return null;
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public Object formatList(List value) {
        return null;
    }

    @Override
    public Object formatString(String value) {
        String string = value;
        // String[] values = string.split("\\|");
        BidAskQtyStruct bidAskQtyStruct = (BidAskQtyStruct) iqStorageController.getIQStorage(code).getFieldValueMap()
                .get(field);
        if (bidAskQtyStruct == null) {
            bidAskQtyStruct = new BidAskQtyStruct();
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, bidAskQtyStruct);
        }
        int ind = string.indexOf("|");
        if (ind != -1) {

            String ask = string.substring(0, ind);
            String bid = string.substring(ind + 1, string.length());

            bidAskQtyStruct.setAsk(ask);
            bidAskQtyStruct.setBid(bid);
        }
        return bidAskQtyStruct;
    }

    public static void main(String[] args) {
        String string = "2|0";
        String ask = string.substring(0, string.indexOf("|"));
        String bid = string.substring(string.indexOf("|") + 1, string.length());
        System.out.println("ask : " + ask + ",bid : " + bid);
    }

}
