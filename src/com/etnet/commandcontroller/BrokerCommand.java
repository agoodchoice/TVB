package com.etnet.commandcontroller;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.etnet.client.IQClient;
import com.etnet.listener.ListenerController;
import com.etnet.network.http.HTTPConnectController;
import com.etnet.network.tcp.TCPConnectController;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.brokermonitorstruct.BrokerInfo;
import com.etnet.storage.struct.fieldstruct.FieldStruct;
import com.etnet.ui.broker.brokermonitor.BrokerMonitorScreen;
import com.etnet.ui.comm.Screen;

/**
 * @classname : BrokerCommand.java
 * @author : chris
 * @version :
 * @data : 2010-3-8
 */
public class BrokerCommand {

    HTTPConnectController httpConnectController;
    ListenerController listenerController;
    TCPConnectController tcpConnectController;
    /** The map records the info for resending BrokerCommands */
    Map<String, BrokerInfo> brokerInfoMap;

    public void reSubscribeCode() {
        if (brokerInfoMap != null && brokerInfoMap.size() != 0) {
            Iterator<String> iterator = brokerInfoMap.keySet().iterator();
            for (int i = 0; iterator.hasNext(); i++) {
                String seqNo = iterator.next();
                BrokerInfo brokerInfo = brokerInfoMap.get(seqNo);
                if (brokerInfo != null) {
                    String type = brokerInfo.getType();
                    List<String> brokerCodes = brokerInfo.getBrokerCodes();
                    String indCode = brokerInfo.getIndexCode();
                    String total = brokerInfo.getTotalSize();
                    Screen screen = brokerInfo.getScreen();
                    ((BrokerMonitorScreen) screen).reConnect();
                    int seqInt = tcpConnectController.getTCPSender().sendAddBrokerCommand(type, brokerCodes, indCode,
                                                                                          total, screen);
                    ((BrokerMonitorScreen) screen).setSeqNo(seqInt);
                    brokerInfoMap.remove(seqNo);
                    seqNo = String.valueOf(seqInt);
                    brokerInfoMap.put(seqNo, brokerInfo);
                }
            }
        }

    }

    public void subscribeBroker(String field, String code, String date, Screen screen) {
        String type = field.substring(1);
        String urlString = HTTPConnectController.BROKERURL;
        String postString = HTTPConnectController.BROKER_TYPE + type;
        if (code != null) {
            postString = postString + HTTPConnectController.CODE + code;
        }
        if (date != null) {
            postString = postString + HTTPConnectController.DATE + date;
        }
        postString = postString.substring(1);
        FieldStruct fieldStruct = httpConnectController.sendGetData(code, field, urlString, postString, true);
        QuoteStruct quoteStruct = new QuoteStruct(code);
        Map fieldValueMap = quoteStruct.getFieldValueMap();
        fieldValueMap.put(field, fieldStruct);
        quoteStruct.setFieldValueMap(fieldValueMap);
        QuoteQueue quoteQueue = new QuoteQueue();
        // listenerController.updateStorage(quoteStruct);
        // listenerController.informQuote(quoteStruct);
        quoteQueue.addStruct(quoteStruct);
        screen.update(quoteQueue);
    }

    public int subscribeBrokerMonitor(String type, List<String> brokerCodes, String indCode, String total, Screen screen) {
        int seqNo = tcpConnectController.getTCPSender().sendAddBrokerCommand(type, brokerCodes, indCode, total, screen);
        BrokerInfo brokerInfo = new BrokerInfo();
        brokerInfo.setType(type);
        brokerInfo.setBrokerCodes(brokerCodes);
        brokerInfo.setIndexCode(indCode);
        brokerInfo.setTotalSize(total);
        brokerInfo.setScreen(screen);
        brokerInfoMap.put(String.valueOf(seqNo), brokerInfo);
        return seqNo;
    }

    public void unsubscribeBrokerMonitor(int seqNo, String type, List<String> brokerCodes, Screen screen) {
        boolean ifRemove;
        BrokerInfo brokerInfo = brokerInfoMap.get(String.valueOf(seqNo));
        List<String> brokers = brokerInfo.getBrokerCodes();
        brokers.removeAll(brokerCodes);
        if (brokers.size() == 0) {
            brokerInfoMap.remove(String.valueOf(seqNo));
            ifRemove = true;
        } else {
            ifRemove = false;
        }
        tcpConnectController.getTCPSender().sendRemoveBrokerCommand(seqNo, type, brokerCodes, ifRemove);

    }

    public void setBrokerInfoMap(Map<String, BrokerInfo> brokerInfoMap) {
        this.brokerInfoMap = brokerInfoMap;
    }

    public void setHttpConnectController(HTTPConnectController httpConnectController) {
        this.httpConnectController = httpConnectController;
    }

    public void setListenerController(ListenerController listenerController) {
        this.listenerController = listenerController;
    }

    public void setTCPConnectController(TCPConnectController tcpConnectController) {
        this.tcpConnectController = tcpConnectController;
    }

    public static void main(String[] args) {
        IQClient iqcClient = IQClient.getInstance();
        iqcClient.initConfig();
        BrokerCommand brokerCommand = new BrokerCommand();
        brokerCommand.httpConnectController = new HTTPConnectController();
        brokerCommand.subscribeBroker("B3", "1", null, null);
    }
}
