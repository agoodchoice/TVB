package com.etnet.processor.loginprocessor;

import java.text.SimpleDateFormat;
import java.util.Vector;

import com.etnet.client.IQClient;
import com.etnet.network.tcp.TCPConnectController;
import com.etnet.processor.Processor;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.mainwindowbar.envinfo.UpdatableClock;

/**
 * @classname : LoginProcessor.java
 * @author : chris
 * @version :
 * @data : 2010-5-6
 */
public class LoginProcessor extends Processor {

    TCPConnectController tcpConnectController;

    public void process(Vector<String> struct) {
        readHeader(struct);
        if (IQClient.IS_CONN_TEST) {
            synchronized (tcpConnectController) {
                tcpConnectController.notify();
            }
            return;
        }

        if (struct.get(1).equals(Processor.LOGIN_FAIL)) {// 1
            System.err.println("Login fail");
            synchronized (tcpConnectController) {
                tcpConnectController.notify();
                tcpConnectController.notifyLogout(TCPConnectController.LOGIN_FAIL);
            }
        } else if (struct.get(1).equals(Processor.LOGIN_SUCESS)) {// 0
            synchronized (tcpConnectController) {
                tcpConnectController.notifyAll();
                TCPConnectController.needReconnect = false;
                TCPConnectController.login = true;
                java.util.Date time = new java.util.Date(UpdatableClock.getTime());
                // UpdatableClock.getTime();
                SimpleDateFormat sdf = ETChartUtil.getDateFormat_GMT8("yyyy-MM-dd HH:mm:ss");

                // System.err.println("Login Successfully at " + sdf.format(time));

                System.err.println("Login Successfully at " + sdf.format(time));
            }

        } else if (struct.get(1).equals(Processor.LOGIN_OVER_MAXCONNECTION)) {
            System.err.println("Over max connection");
            synchronized (tcpConnectController) {
                tcpConnectController.notify();
                tcpConnectController.notifyLogout(TCPConnectController.LOGIN_OVER_MAXCONNECTION);
            }
        }
        if (struct.get(1).equals(Processor.LOGIN_DUPLICATE)) {// 2
            System.err.println("Others login");
            synchronized (tcpConnectController) {
                tcpConnectController.notify();
                tcpConnectController.notifyLogout(TCPConnectController.LOGOUT_OTHER_USER);
            }
        }

    }

    public void setTCPConnectController(TCPConnectController tcpConnectController) {
        this.tcpConnectController = tcpConnectController;
    }

}
