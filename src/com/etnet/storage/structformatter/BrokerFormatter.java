package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.BrokerMap;
import com.etnet.storage.struct.fieldstruct.BrokerStruct;

/**
 * FieldID : 83 Brokercode list
 * 
 * @classname : BrokerFormatter.java
 * @author : Chris
 * @version :
 * @date : 2009-12-7
 */

public class BrokerFormatter extends FieldFormatter {

    IQStorageController iqStorageController;

    private static BrokerFormatter brokerFormatter;

    public static BrokerFormatter getInstance() {
        if (brokerFormatter == null) {
            brokerFormatter = new BrokerFormatter();
        }
        return brokerFormatter;
    }

    private BrokerFormatter() {

    }

    /**
     * 83 :
     * A|0|4088,2846,4088,4088,4087,2847,7384#A|1|2847,3379,5468,2846#A|2|5465,9028,9068#A|3|5344,8428,9028,9068,8137
     * #A|4
     * |5360,8428,9054#A|5|5360,6965,2398#A|6|5909,5360,8137#A|7|5360#A|8|8167,8186,8946#B|0|4977,7219,3174,6568,4085
     * ,2846
     * ,5465#B|1|339,3379,7178,7178,8424,8168,8319,8428,8199,9055,5469,5467,5468#B|2|338,339,5729,335,337,9426,8735#
     * B|3|8924,8924,331,336,5219,8375,6968,9046#B|4|8666#B|5|9426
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

    public Object formatString(String value) {
        String string = value;
        // System.out.println("broker : " + string);
        String[] values = string.split("#");
        BrokerMap brokerMap = (BrokerMap) iqStorageController.getIQStorage(code).getFieldValueMap().get(this.field);
        BrokerMap map = new BrokerMap();
        if (brokerMap == null) {
            brokerMap = new BrokerMap();
            iqStorageController.getIQStorage(code).getFieldValueMap().put(this.field, brokerMap);
        }
        for (int i = 0; i < values.length; i++) {
            String data = values[i];
            String[] datas = data.split("\\|");
            BrokerStruct brokerStruct = null;

            if (datas.length == 2 || datas.length == 3) {
                String targ = datas[0];
                String[] brokerCodes = null;
                if (datas.length == 3) {
                    brokerCodes = datas[2].split(",");
                }
                Integer spreadNo = Integer.parseInt(datas[1]);
                brokerStruct = brokerMap.getStruct(spreadNo);
                if (brokerStruct == null) {
                    brokerStruct = new BrokerStruct();
                }
                map.setAskLim(brokerMap.getAskLim());
                map.setBidLim(brokerMap.getBidLim());

                if (targ.equals("A")) {
                    if (brokerCodes != null && brokerCodes.length == 1 && brokerCodes[0].equals("-1")) {
                        brokerMap.reduceAskLim(spreadNo - 1);
                        map.reduceAskLim(spreadNo - 1);
                    } else {
                        brokerStruct.setAskBrokers(brokerCodes);
                        brokerMap.setAskLim(spreadNo);
                        map.setAskLim(spreadNo);
                        brokerStruct.setSpreadNo(spreadNo);
                        brokerMap.updateMap(spreadNo, brokerStruct);
                        map.updateMap(spreadNo, brokerStruct);
                    }
                } else if (targ.equals("B")) {
                    if (brokerCodes != null && brokerCodes.length == 1 && brokerCodes[0].equals("-1")) {
                        brokerMap.reduceBidLim(spreadNo - 1);
                        map.reduceBidLim(spreadNo - 1);
                    } else {
                        brokerStruct.setBidBrokers(brokerCodes);
                        brokerMap.setBidLim(spreadNo);
                        map.setBidLim(spreadNo);
                        brokerStruct.setSpreadNo(spreadNo);
                        brokerMap.updateMap(spreadNo, brokerStruct);
                        map.updateMap(spreadNo, brokerStruct);
                    }
                }
            }
        }
        return map;
    }

}
