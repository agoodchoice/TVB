package com.etnet.processor;

import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

import com.etnet.client.IQController;
import com.etnet.listener.ListenerController;
import com.etnet.network.Sender;
import com.etnet.network.tcp.TCPConnectController;
import com.etnet.processor.brokerprocessor.BrokerProcessor;
import com.etnet.processor.heartbeatprocessor.HeartBeatProcessor;
import com.etnet.processor.loginprocessor.LoginProcessor;
import com.etnet.processor.newsprocessor.NewsProcessor;
import com.etnet.processor.quoteprocessor.QuoteProcessor;
import com.etnet.processor.reconnectprocessor.ReconnectProcessor;
import com.etnet.processor.sortprocessor.SortProcessor;
import com.etnet.storage.iqstorage.IQStorageController;

/**
 * The class is to control different processors to process different data.
 * 
 * @classname : ProcessorController.java
 * @author : Chris
 * @version :
 * @date : 2009-11-15
 */

public class ProcessorController {

    /** The map is to record the processor for each REQID */
    Map<String, Processor> reqProcessorMap;
    Processor processor;
    HeartBeatProcessor hbProcessor = HeartBeatProcessor.getInstance();
    QuoteProcessor quotProcessor = new QuoteProcessor();
    SortProcessor sortProcessor = new SortProcessor();
    BrokerProcessor brokerProcessor = new BrokerProcessor();
    LoginProcessor loginProcessor = new LoginProcessor();
    NewsProcessor newsProcessor = new NewsProcessor();
    ReconnectProcessor reconnectProcessor = new ReconnectProcessor();
    ListenerController listenerController;
    TCPConnectController tcpConnectController;
    IQController iqController;
    IQStorageController iqStorageController;

    String reqID;

    public ProcessorController() {

    }

    public HeartBeatProcessor getHeartBeatProcessor() {
        return hbProcessor;
    }

    /** Init the processors */
    public void initMap() {
        reqProcessorMap = new HashMap();
        reqProcessorMap.put(Sender.REQID_HEARTBEAT, hbProcessor);
        hbProcessor.setTCPConnectController(tcpConnectController);
        hbProcessor.setIQController(iqController);

        reqProcessorMap.put(Sender.REQID_QUOTE, quotProcessor);
        quotProcessor.setListenerController(listenerController);

        reqProcessorMap.put(Sender.REQID_SORTING_INDUSTRY, sortProcessor);
        reqProcessorMap.put(Sender.REQID_SORTING_INDEX, sortProcessor);
        reqProcessorMap.put(Sender.REQID_SORTING_WARRANT, sortProcessor);
        reqProcessorMap.put(Sender.REQID_SORTING_CBBC, sortProcessor);
        reqProcessorMap.put(Sender.REQID_SORTING_STOCK, sortProcessor);
        reqProcessorMap.put(Sender.REQID_SORTING_SH_SHARE_INDEX, sortProcessor);
        reqProcessorMap.put(Sender.REQID_SORTING_SH_SHARE_INDUSTRY, sortProcessor);
        reqProcessorMap.put(Sender.REQID_SORTING_SZ_SHARE_INDUSTRY, sortProcessor);
        reqProcessorMap.put(Sender.REQID_SORTING_SZ_SHARE_INDEX, sortProcessor);
        sortProcessor.setListenerController(listenerController);

        reqProcessorMap.put(Sender.REQID_BROKER, brokerProcessor);
        brokerProcessor.setListenerController(listenerController);

        reqProcessorMap.put(Sender.REQID_LOGIN, loginProcessor);

        reqProcessorMap.put(Sender.REQID_NEWS, newsProcessor);
        reqProcessorMap.put(Sender.REQID_RECONNECT, reconnectProcessor);
    }

    /**
     * It will be used in TCPReceiver, and send works to different kinds of processors, by reqID
     */
    // Vector vector = new Vector();
    public void processData(Vector struct) {

        readHeader(struct);
        if (reqID == null) {
            return;
        }
        processor = reqProcessorMap.get(reqID);
        if (processor == null) {
            return;
        }

        try {
            processor.process(struct);
            // for (int i = 0; i < struct.size(); i++) {
            // System.err.println("processData: " + i + " : " + struct.get(i));
            // }
        } catch (Exception e) {
            // for (int i = 0; i < struct.size(); i++) {
            // System.err.println("processData: " + i + " : " + struct.get(i));
            // }
            e.printStackTrace();
            // System.err.println("len:" + len + ",reqID: " + reqID + ",processor: " + processor);
        }
    }

    /** To read the reqID */
    public void readHeader(Vector struct) {
        if (struct == null || struct.size() == 0)
            return;

        // System.err.println("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa in readHeader from ProcessorController");
        // System.err.println("process Received Data Header : " + struct.get(0));
        // System.err.println("bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb in readHeader from ProcessorController");

        String header = (String) struct.get(0);

        String[] headers = header.split(",");
        // NO need to do checking, as struct's format has already checked when Receiving them in TCPReceiver.java
        // if(headers.length<2)
        // {
        // System.err.println("===============Server Resp Header Sting  start=================");
        // System.err.println(header);
        // System.err.println("===============Server Resp Header Sting  End=================");
        // return; // ignore proxy's wrongly response or SS's wrong format Streaming data
        // }
        // //Also checking valid format for reqID is no need here, as the reqID will use to lookup the processor as key,
        // //if the key cannot found, there streaming data will throw away
        // String reqIDString = headers[1]; //
        // if (reqIDString.contains("|")) {
        //
        // } else {
        // reqID = reqIDString;
        //          
        // int reqID_int=-1;
        // try {
        // reqID_int = Integer.parseInt(reqID);
        // if (!(reqID_int >= 0 && reqID_int <=10 )) {
        // reqID = null;
        // return; // ignore proxy's wrongly response
        // }
        // } catch (NumberFormatException e) {
        // // TODO Auto-generated catch block
        // //e.printStackTrace();
        // reqID = null;
        // }
        //          
        // }

        String reqIDString = headers[1];
        if (reqIDString.contains("|")) {

        } else {
            reqID = reqIDString;
        }
        // if ("0".equals(reqID) || "1".equals(reqID) ) //0-heartbeat, 1-quote, 8-login
        // if ("0".equals(reqID) || "8".equals(reqID))
        // System.err.println("SS Message Header(only heartbeat and login ReqID printout)=" + header);
    }

    public void setIQController(IQController iqController) {
        this.iqController = iqController;
    }

    public void setListenerController(ListenerController listenerController) {
        this.listenerController = listenerController;
    }

    public void setTCPConnectController(TCPConnectController tcpConnectController) {
        this.tcpConnectController = tcpConnectController;
        loginProcessor.setTCPConnectController(tcpConnectController);
        reconnectProcessor.setTCPConnectController(tcpConnectController);
        newsProcessor.setTcpConnectController(tcpConnectController);
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        newsProcessor.setIQStorageController(iqStorageController);
    }

}
