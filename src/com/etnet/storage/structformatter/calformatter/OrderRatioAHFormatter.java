package com.etnet.storage.structformatter.calformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.BidAskSummaryMap;
import com.etnet.storage.struct.fieldstruct.BidAskSummaryStruct;
import com.etnet.storage.struct.fieldstruct.OrderRatioStruct;
import com.etnet.storage.structformatter.FieldFormatter;

public class OrderRatioAHFormatter extends FieldFormatter {

    private static OrderRatioAHFormatter orderRatioFormatter;
    private IQStorageController iqStorageController;

    private OrderRatioAHFormatter() {
    }

    public static OrderRatioAHFormatter getInstanc() {
        if (orderRatioFormatter == null) {
            orderRatioFormatter = new OrderRatioAHFormatter();
        }
        return orderRatioFormatter;
    }

    public String getField() {
        return null;
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public Object formatList(List<String> value) {
        return null;
    }

    public Object formatString(String value) {

        OrderRatioStruct orderRatioStruct = (OrderRatioStruct) iqStorageController.getIQStorage(code)
                .getFieldValueMap().get(field);

        if (orderRatioStruct == null) {
            orderRatioStruct = new OrderRatioStruct(5);
            orderRatioStruct.setBidAskSummaryMap(new BidAskSummaryMap());
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, orderRatioStruct);
        }

        String[] values = value.split("#");

        for (int i = 0; i < values.length; i++) {
            String data = values[i];
            String[] datas = data.split("\\|");
            if (datas.length == 5) {
                BidAskSummaryStruct bidAskSummaryStruct = new BidAskSummaryStruct();
                if (datas[3] != null && !datas[3].trim().equals("")) {// spread no is not blank or null.

                    // String volume = datas[0];
                    // String number = datas[1];
                    String volume = datas[1];
                    String bidAskFlag = datas[2].trim();
                    String price = datas[4];

                    if (bidAskFlag.equals("B")) {
                        bidAskSummaryStruct.setBidVolume(volume);
                        bidAskSummaryStruct.setBidPrice(price);
                    } else if (bidAskFlag.equals("A")) {
                        bidAskSummaryStruct.setAskVolume(volume);
                        bidAskSummaryStruct.setAskPrice(price);
                    }

                    // String spreadNoString = datas[2];
                    String spreadNoString = datas[3];
                    Integer spreadNo = Integer.parseInt(spreadNoString);

                    bidAskSummaryStruct.setSpreadNo(spreadNo);
                    orderRatioStruct.getBidAskSummaryMap().updateMap(spreadNo, bidAskSummaryStruct);
                }
            }
        }

        orderRatioStruct.calculateOrderRatio();
        // return orderRatioStruct.getOrderRatio();
        return orderRatioStruct;
    }
}
