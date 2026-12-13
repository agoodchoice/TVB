package com.etnet.listener.brokerlistener;

import java.util.Map;

import com.etnet.storage.struct.brokermonitorstruct.BrokerMonitorQueue;
import com.etnet.ui.comm.Screen;

/**
 * @classname : BrokerListener.java
 * @author : chris
 * @version :
 * @data : 2010-4-2
 */
public class BrokerListener {

    private static BrokerListener brokerListener;

    Map<String, Screen> seqScreenMap;

    private BrokerListener() {

    }

    public static BrokerListener getInstance() {
        if (brokerListener == null) {
            brokerListener = new BrokerListener();
        }
        return brokerListener;
    }

    public void informBroker(String seqNo, BrokerMonitorQueue brQueue) {
        Screen screen = seqScreenMap.get(seqNo);
        if (screen != null) {
            screen.update(brQueue);
        }
    }

    public void setSeqScreenMap(Map<String, Screen> seqScreenMap) {
        this.seqScreenMap = seqScreenMap;
    }
}
