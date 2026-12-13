package com.etnet.processor.reconnectprocessor;

import java.util.Vector;

import com.etnet.network.tcp.TCPConnectController;
import com.etnet.processor.Processor;

/**
 * @classname : ReconnectProcessor.java
 * @author : chris
 * @version :
 * @data : 2010-9-10
 */
public class ReconnectProcessor extends Processor {

    TCPConnectController tcpConnectController;

    public void process(Vector<String> struct) {
        readHeader(struct);
        String value = null;
        if (struct.get(1).substring(0, 1).equals(Processor.RECONNECT_END)) {
            System.err.println("EveryDay Reconnect...");
            // tcpConnectController.reconnect();
            tcpConnectController.notifyLogout(TCPConnectController.LOGOUT_BY_SERVER);
        }
    }

    public void setTCPConnectController(TCPConnectController tcpConnectController) {
        this.tcpConnectController = tcpConnectController;
    }
}
