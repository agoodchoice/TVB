package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.FutureDepthMap;
import com.etnet.storage.struct.fieldstruct.FutureDepthStruct;

/**
 * @classname : FutureDepthFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-4-20
 */
public class FutureDepthFormatter extends FieldFormatter {

    private IQStorageController iqStorageController;

    private static FutureDepthFormatter futureDepthFormatter;

    private FutureDepthFormatter() {

    }

    public static FutureDepthFormatter getInstance() {
        if (futureDepthFormatter == null) {
            futureDepthFormatter = new FutureDepthFormatter();
        }
        return futureDepthFormatter;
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

    public Object formatString(String value) {
        String string = value;
        String[] values = string.split("#");
        FutureDepthMap futureDepthMap = (FutureDepthMap) iqStorageController.getIQStorage(code).getFieldValueMap()
                .get(field);
        if (futureDepthMap == null) {
            futureDepthMap = new FutureDepthMap();
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, futureDepthMap);
        }
        FutureDepthMap futureMap = new FutureDepthMap();

        for (int i = 0; i < values.length; i++) {
            FutureDepthStruct futureDepthStruct = new FutureDepthStruct();
            String spreadNo = values[i].split("\\|")[3];
            futureDepthStruct.setSpreadNo(spreadNo);
            String bidAskTarg = values[i].split("\\|")[2];
            String price = values[i].split("\\|")[0];
            String qty = values[i].split("\\|")[1];
            if (bidAskTarg.equals("A")) {
                futureDepthStruct.setAskPrice(price);
                futureDepthStruct.setAskQty(qty);
            } else if (bidAskTarg.endsWith("B")) {
                futureDepthStruct.setBidPrice(price);
                futureDepthStruct.setBidQty(qty);
            }
            futureDepthMap.updateMap(spreadNo, futureDepthStruct);
            futureMap.updateMap(spreadNo, futureDepthStruct);
        }
        return futureMap;
    }
}
