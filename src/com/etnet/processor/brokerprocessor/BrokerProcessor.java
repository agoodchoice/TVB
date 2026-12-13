package com.etnet.processor.brokerprocessor;

import java.util.Vector;

import com.etnet.listener.ListenerController;
import com.etnet.processor.Processor;
import com.etnet.storage.struct.brokermonitorstruct.BrokerMonitorQueue;
import com.etnet.storage.struct.brokermonitorstruct.BrokerMonitorStruct;
import com.etnet.utilities.StringUtil;

/**
 * @classname : BrokerProcessor.java
 * @author : chris
 * @version :
 * @data : 2010-4-2
 */
public class BrokerProcessor extends Processor {

    private ListenerController listenerController;

    /** 8319,35 69 220 8235,1 1 1 1,B,5 */
    public void process(Vector<String> struct) {
        BrokerMonitorQueue brQueue = new BrokerMonitorQueue();
        readHeader(struct);
        for (int i = 1; i < struct.size(); i++) {
            // BrokerMonitorStruct brStruct = null;
            // System.out.println("broker : " + struct.get(i));
            String[] arrays = null;
            try {
                arrays = StringUtil.buildCsvArray(struct.get(i));
            } catch (Exception e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
            if (arrays == null || arrays.length <= 1) {
                return;
            }
            String ask = arrays[0];
            String bid = arrays[1];
            if (!ask.trim().equals("")) {
                String[] askArray = ask.split(" ");
                for (int j = 0; j < askArray.length; j++) {
                    String[] spread = askArray[j].split("\\|");
                    String spreadKey = spread[0];
                    String spreadValue = spread[1];
                    BrokerMonitorStruct brStruct = brQueue.getMonitorStruct(spreadKey);
                    if (brStruct == null) {
                        brStruct = new BrokerMonitorStruct();
                        brQueue.put(spreadKey, brStruct);
                        brStruct.setSpreadNo(spreadKey);
                    }
                    String[] spreadValues = spreadValue.split(",");
                    for (int k = 0; k < spreadValues.length; k++) {
                        String codeV = spreadValues[k].split("_")[0];
                        String count = spreadValues[k].split("_")[1];
                        brStruct.updateAskMap(Integer.valueOf(codeV), Integer.parseInt(count));
                    }

                }
            }
            if (!bid.trim().equals("")) {
                String[] bidArray = bid.split(" ");
                for (int j = 0; j < bidArray.length; j++) {
                    String[] spread = bidArray[j].split("\\|");
                    String spreadKey = spread[0];
                    String spreadValue = spread[1];
                    BrokerMonitorStruct brStruct = brQueue.getMonitorStruct(spreadKey);
                    if (brStruct == null) {
                        brStruct = new BrokerMonitorStruct();
                        brQueue.put(spreadKey, brStruct);
                        brStruct.setSpreadNo(spreadKey);
                    }
                    String[] spreadValues = spreadValue.split(",");
                    for (int k = 0; k < spreadValues.length; k++) {
                        String codeV = spreadValues[k].split("_")[0];
                        String count = spreadValues[k].split("_")[1];
                        brStruct.updateBidMap(Integer.valueOf(codeV), Integer.parseInt(count));
                    }

                }
            }

            // String[] values = struct.get(i).split(",");
            // if (values.length != 5) {
            // return;
            // }
            // String spreadNo = values[4];
            // String bidaskTarget = values[3];
            // String brokerCode = values[0];
            // String[] codes = values[1].split(" ");
            // String[] numbers = values[2].split(" ");
            // brStruct = brQueue.getMonitorStruct(spreadNo);
            // if (brStruct == null) {
            // brStruct = new BrokerMonitorStruct();
            // brQueue.put(spreadNo, brStruct);
            // }
            // brStruct.setSpreadNo(spreadNo);
            //
            // if (bidaskTarget.equals("A")) {
            // for (int j = 0; j < codes.length; j++) {
            // brStruct.updateAskMap(codes[j], Integer.valueOf(numbers[j]));
            // }
            // }
            //
            // if (bidaskTarget.equals("B")) {
            // for (int j = 0; j < codes.length; j++) {
            // brStruct.updateBidMap(codes[j], Integer.valueOf(numbers[j]));
            // }
            // }
        }
        brQueue.setSeqNo(seqNo);
        listenerController.informBroker(seqNo, brQueue);
    }

    public void setListenerController(ListenerController listenerController) {
        this.listenerController = listenerController;
    }
}
