package com.etnet.network.tcp;

import java.io.IOException;
import java.net.NoRouteToHostException;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Map;
import java.util.Properties;

import javax.swing.JOptionPane;

import com.etnet.client.AccessRightController;
import com.etnet.client.ConnectionTestPanel;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.listener.ListenerController;
import com.etnet.network.http.HTTPConnectController;
import com.etnet.processor.ProcessorController;
import com.etnet.processor.heartbeatprocessor.HeartBeatProcessor;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.ui.ResManager;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.jsUtil.JSHandler;
import com.etnet.ui.mainwindowbar.envinfo.EnvInfoPanel;
import com.etnet.ui.popup.UserLoginDialog;
import com.etnet.ui.translog.Util;
import com.etnet.utilities.EncryptKeyUtil;

/**
 * Control the TCP connection, and init TCPSender and Receiver
 * 
 * @classname : TCPConnectController.java
 * @author : Chris
 * @version :
 * @date : 2010-06-03 By Rocky Changed the order of Login command and heart-beat command
 * @date : 2010-06-08 By Rocky changed the function of clearOldConnection
 */

public class TCPConnectController {

    public static boolean needReconnect = true;
    public static boolean login = false;

    private ProxyLoginDialog dg = ProxyLoginDialog.getInstance();

    public String getProxyUser() {
        return dg.userName;
    }

    public String getProxyPassW() {
        return dg.passWord;
    }

    ProcessorController processorController;
    HeartBeatProcessor hbProcessor;
    ListenerController listenerController;
    CommandController commandController;
    IQClient client;
    HTTPConnectController httpConnectController;

    Socket tcpSocket = null;
    TCPSender tcpSender;
    TCPReceiver tcpReceiver;
    // IQStorage iqStorage; Deleted by Rocky. no use here. Used in IQStorageController

    Map seqScreenMap;

    boolean isTobeConnected = true;

    private static TCPConnectController tcpConnectController;

    private TCPConnectController() {

    }

    public static TCPConnectController getInstance() {
        if (tcpConnectController == null) {
            tcpConnectController = new TCPConnectController();
        }
        return tcpConnectController;
    }

    /** Before reconnect, clear old connection and TCPSender & TCPReicerver */
    public void clearOldConnection() {
        EnvInfoPanel.setLight(2);
        login = false; // Added by Rocky

        try {
            // httphanlder - logout
            if (tcpReceiver != null) {
                tcpReceiver.interrupt();
                Thread.currentThread();
                Thread.yield();

                try {
                    Thread.currentThread();
                    Thread.sleep(1000);
                } catch (Exception ex) {
                }
            }

        } catch (Exception e) {
            System.err.println("cleaning...");
            e.printStackTrace();
        } finally {
            if (tcpSocket != null) {
                try {
                    tcpSocket.close();
                    System.err.println("clearOldConection");
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
            hbProcessor = processorController.getHeartBeatProcessor();
            if (hbProcessor != null) {
                hbProcessor.stopCounting();

                hbProcessor.setNetworkIndicator(2);
            }
            if (tcpReceiver != null) {

                tcpReceiver.destroy();
            }
            seqScreenMap = null;
            tcpSocket = null;
            tcpReceiver = null;
            tcpSender = null;
            canReceiveLogin = true;
            System.gc();
        }
    }

    public void connect() {
        reconnect();
    }

    public TCPSender getTCPSender() {
        return tcpSender;
    }

    private static int TCPCONNECT_TIMEOUT = 30000;

    private boolean canReceiveLogin = true;

    public void setCanReceiveLogin(boolean canReceiveLogin) {
        this.canReceiveLogin = canReceiveLogin;
    }

    public synchronized boolean initConnection() {
        // System.err.println("Step1: IQClient.getInstance().isSocksProxy()=" + IQClient.getInstance().isSocksProxy());

        if (IQClient.getInstance().isSocksProxy()) { // only the SocksProxy=Y, will go into this logic
            return initNorConnection();
        }

        // System.err.println("Step2: IQClient.getInstance().isSocksProxy()=" + IQClient.getInstance().isSocksProxy());

        if (IQClient.NEEDPROXY.equals("true") /*
                                               * && Parameters.completePath != null &&
                                               * httpConnectController.detectProxy(Parameters.completePath)
                                               */) {
            // System.out.println("IQClient.completePath : " + Parameters.completePath + ", PROXY = "
            // + httpConnectController.getProxyHost() + ":" + httpConnectController.getProxyPort());
            // if(HTTPConnectController.proxyType.equals("SOCKS")){
            // return initSocksProxyConnection(httpConnectController.getProxyHost(),
            // httpConnectController.getProxyPort());
            // } else {
            return initProxyConnection(httpConnectController.getProxyHost(), httpConnectController.getProxyPort());
            // }
        } else
            return initNorConnection();

        // return initProxyConnection("192.168.1.149", 808);
    }

    // public boolean initSocksProxyConnection(String proxyIP, int proxyPort) {
    // long t1 = 0, t2 = 0;
    // try {
    // login = false;
    // t1 = System.currentTimeMillis();
    // String proxyUser = null;
    // String proxyPass = null;
    // if (IQClient.IS_CONN_TEST) {
    // proxyUser = dg.userName;
    // proxyPass = dg.passWord;
    // } else {
    // proxyUser = CookieManager.getValue(StaticConst.COOKIE_PROXY_USER);
    // proxyPass = CookieManager.getValue(StaticConst.COOKIE_PROXY_PASS);
    // }
    // if (proxyUser == null && proxyPass == null) {
    // dg.setSize(250, 220);
    // dg.setModal(true);
    // dg.show();
    // dg.validate();
    // dg.setResizable(false);
    // proxyUser = dg.userName;
    // proxyPass = dg.passWord;
    // }
    //
    // Proxy proxy = null;
    // proxy = new Proxy(Proxy.Type.SOCKS, new InetSocketAddress(proxyIP, proxyPort));
    //
    // // Create Socket
    // if (proxy != null)
    // tcpSocket = new Socket(proxy);
    //
    // // Authentication
    // Authenticator.setDefault(new CustomAuthenticator(proxyUser, proxyPass));
    //
    // // connect TCP socket
    // // System.out.println("SS Server IP_Port = " + SVManager.SSIP + ":" + SVManager.SSPORT);
    // InetSocketAddress inet = new InetSocketAddress(IQClient.ip, Integer.parseInt(IQClient.port));
    // tcpSocket.connect(inet, TCPCONNECT_TIMEOUT); // with timeout
    //
    // t2 = System.currentTimeMillis();
    // tcpSocket.setTcpNoDelay(true);
    // tcpSocket.setSoLinger(true, 1);
    // tcpSocket.setSoTimeout(0);
    // tcpSocket.setKeepAlive(false);
    // tcpSocket.setReceiveBufferSize(10240);
    //
    // isTobeConnected = true;
    // } catch (NumberFormatException e) {
    // // TODO Auto-generated catch block
    // e.printStackTrace();
    // } catch (UnknownHostException e) {
    // // TODO Auto-generated catch block
    // e.printStackTrace();
    // isTobeConnected = false;
    // } catch (NoRouteToHostException e) {
    // // TODO Auto-generated catch block
    // e.printStackTrace();
    // isTobeConnected = false;
    // } catch (IOException e) {
    // // TODO Auto-generated catch block
    // e.printStackTrace();
    // isTobeConnected = false;
    // }
    // if (isTobeConnected == false) {
    // System.err.println("Cannot connect Proxy " + proxyIP + ":" + proxyPort);
    //
    // return false;
    // }
    //
    // System.err.println("Can connect Proxy " + proxyIP + ":" + proxyPort);
    //
    // long t3 = System.currentTimeMillis();
    // // iqStorage = new IQStorage();
    // tcpSender = new TCPSender(tcpSocket);
    // tcpSender.setTCPSocket(tcpSocket);
    // boolean proxyLoginSave = false;
    //
    // if (isTobeConnected) {
    // processorController.getHeartBeatProcessor().resetCounter();
    // }
    //
    // seqScreenMap = tcpSender.getSeqScreenMap();
    // listenerController.setSeqScreenMap(seqScreenMap);
    // listenerController.setCodeFieldMapping(commandController.getCurReqCodeSpecialFieldMap());
    //
    // tcpReceiver = new TCPReceiver(tcpSocket);
    // tcpReceiver.setProcessorController(processorController);
    // tcpReceiver.setTCPSocket(tcpSocket);
    // tcpReceiver.setName("TCP Receive Thread");
    // tcpReceiver.setTCPConnectController(this);
    // boolean bLogonSuccess = tcpReceiver.receiveProxyResponse();
    //
    // if (IQClient.IS_CONN_TEST) {
    // if (!bLogonSuccess) {
    // dg.setPassWord(null);
    // dg.setUserName(null);
    // return false;
    // }
    // } else {
    // if (!bLogonSuccess) {
    // System.err.println("proxy user or pass wrong!");
    // CookieManager.removeValue(StaticConst.COOKIE_PROXY_USER);
    // CookieManager.removeValue(StaticConst.COOKIE_PROXY_PASS);
    // CookieManager.saveCookies();
    // return false;
    // } else {
    // CookieManager.setValue(StaticConst.COOKIE_PROXY_USER, dg.userName);
    // CookieManager.setValue(StaticConst.COOKIE_PROXY_PASS, dg.passWord);
    // CookieManager.saveCookies();
    // }
    // }
    //
    // System.err.println("Can connect Proxy Server Successfully.");
    //
    // // CookieManager.setValue(StaticConst.COOKIE_PROXY, logonKey);
    // CookieManager.saveCookies();
    // tcpReceiver.start();
    // tcpSender.sendLoginCommand(IQClient.TOKEN);
    // long t4 = System.currentTimeMillis();
    // /**
    // * wait for login LoginProcessor will release the lock
    // */
    // synchronized (this) {
    // try {
    // this.wait();
    // } catch (InterruptedException e) {
    // e.printStackTrace();
    // }
    // }
    // if (IQClient.IS_CONN_TEST) {
    // if (canReceiveLogin) {
    // setConnectionState("Success");
    //
    // } else {
    // setConnectionState("No Response");
    // }
    // return false;
    // }
    // long t5 = System.currentTimeMillis();
    // /**
    // * wait for loading data finish DataLoadScreen will release the lock
    // */
    // if (login) {
    // if (IQClient.isFirstLog) {
    // synchronized (this) {
    // try {
    // DataLoadScreen dataScreen = DataLoadScreen.getInstance();
    // dataScreen.active("");
    // commandController.sendNewsTotal();
    // wait();
    // processorController.getHeartBeatProcessor().setAfterLoading(true);
    // IQClient.isFirstLog = false;
    // } catch (InterruptedException e) {
    // e.printStackTrace();
    // }
    // }
    // } else {
    // commandController.reSubscribeCode();
    // }
    //
    // }
    // long t6 = System.currentTimeMillis();
    // System.out.println("connect : " + (t2 - t1));
    // System.out.println("Login : " + (t5 - t4));
    // System.out.println("Loading data : " + (t6 - t5));
    // return true;
    // }

    public boolean initProxyConnection(String proxyIP, int proxyPort) {
        long t1 = 0, t2 = 0;
        try {
            login = false;
            t1 = System.currentTimeMillis();
            // processorController.getHeartBeatProcessor().resetCounter();
            if (!IQClient.IS_CONN_TEST) {

                Properties prop = System.getProperties();
                prop.put("socksProxySet ", "true");
                prop.put("socksProxyHost ", proxyIP);
                prop.put("socksProxyPort ", "1080");
            }
            tcpSocket = new Socket(proxyIP, proxyPort);
            t2 = System.currentTimeMillis();
            tcpSocket.setTcpNoDelay(true);
            tcpSocket.setSoLinger(true, 1);
            tcpSocket.setSoTimeout(0);
            tcpSocket.setKeepAlive(false);
            tcpSocket.setReceiveBufferSize(10240);

            isTobeConnected = true;
        } catch (NumberFormatException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (UnknownHostException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            isTobeConnected = false;
        } catch (NoRouteToHostException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            isTobeConnected = false;
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            isTobeConnected = false;
        }
        if (isTobeConnected == false) {
            System.err.println("Cannot connect Proxy " + proxyIP + ":" + proxyPort);
            return false;
        }

        System.err.println("Can connect Proxy " + proxyIP + ":" + proxyPort);

        long t3 = System.currentTimeMillis();
        // iqStorage = new IQStorage();
        tcpSender = new TCPSender(tcpSocket);
        tcpSender.setTCPSocket(tcpSocket);
        String logonKeyCookie = null;
        String logonKey = null;
        String logonEncKey = null;
        boolean proxyLoginSave = false;

        String proxyUser = null;
        String proxyPass = null;
        // if (IQClient.IS_CONN_TEST) {
        // proxyUser = dg.userName;
        // proxyPass = dg.passWord;
        // if (proxyUser == null && proxyPass == null) {
        // dg.setSize(250, 220);
        // dg.setModal(true);
        // dg.show();
        // dg.validate();
        // dg.setResizable(false);
        // proxyUser = dg.userName;
        // proxyPass = dg.passWord;
        // logonKey = dg.userName + ":" + dg.passWord;
        // }
        // } else {
        logonEncKey = CookieManager.getValue(StaticConst.COOKIE_ENC);
        logonKeyCookie = CookieManager.getValue(StaticConst.COOKIE_PROXY);

        if (logonEncKey == null && logonKeyCookie == null) {
            // dg.setSize(230, 200);
            dg.setSize(250, 220);
            dg.setModal(true);
            dg.show();
            dg.validate();
            dg.setResizable(false);
            logonKey = dg.userName + ":" + dg.passWord;
            proxyLoginSave = dg.needCookieSave.isSelected();

        } else if (logonEncKey != null) {
            // Decrypt Enc key
            logonKey = EncryptKeyUtil.decryptText(logonEncKey);

        } else if (logonKeyCookie != null) {
            // plain key
            logonKey = logonKeyCookie;
        }
        // }

        tcpSender.connectProxyServer(IQClient.ip, Integer.parseInt(IQClient.port), logonKey);

        if (isTobeConnected) {
            processorController.getHeartBeatProcessor().resetCounter();
        }

        seqScreenMap = tcpSender.getSeqScreenMap();
        listenerController.setSeqScreenMap(seqScreenMap);
        listenerController.setCodeFieldMapping(commandController.getCurReqCodeSpecialFieldMap());

        tcpReceiver = new TCPReceiver(tcpSocket);
        tcpReceiver.setProcessorController(processorController);
        tcpReceiver.setTCPSocket(tcpSocket);
        tcpReceiver.setName("TCP Receive Thread");
        tcpReceiver.setTCPConnectController(this);
        boolean bLogonSuccess = tcpReceiver.receiveProxyResponse();

        if (!bLogonSuccess) {
            System.err.println("proxy user or pass wrong!");
            CookieManager.removeValue(StaticConst.COOKIE_PROXY);
            CookieManager.removeValue(StaticConst.COOKIE_ENC);
            CookieManager.saveCookies();
            return false;
        }
        System.err.println("Can connect Proxy Server Successfully.");
        if (proxyLoginSave || logonKeyCookie != null) {
            // logonEncKey = Encrypt input proxy login user and password text=
            // user:password key
            logonEncKey = EncryptKeyUtil.encryptText(logonKey);
            CookieManager.setValue(StaticConst.COOKIE_ENC, logonEncKey);
            CookieManager.removeValue(StaticConst.COOKIE_PROXY);
        }

        // CookieManager.setValue(StaticConst.COOKIE_PROXY, logonKey);
        CookieManager.saveCookies();
        tcpReceiver.start();
        tcpSender.sendLoginCommand(IQClient.TOKEN);
        long t4 = System.currentTimeMillis();
        /**
         * wait for login LoginProcessor will release the lock
         */
        synchronized (this) {
            try {
                this.wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        long t5 = System.currentTimeMillis();
        if (IQClient.IS_CONN_TEST) {
            if (canReceiveLogin) {
                setConnectionState(true);
            } else {
                setConnectionState(false);
            }
            return true;
        }
        /**
         * wait for loading data finish DataLoadScreen will release the lock
         */
        if (login) {
            if (IQClient.isFirstLog) {
                synchronized (this) {
                    try {
                        DataLoadScreen dataScreen = DataLoadScreen.getInstance();
                        dataScreen.active("");
                        commandController.sendNewsTotal();
                        wait();
                        dataScreen.initData();
                        processorController.getHeartBeatProcessor().setAfterLoading(true);
                        IQClient.isFirstLog = false;
                        DataLoadScreen.loadComplete = true;
                        IQClient.print_reconn("DataLoadScreen.loadComplete = true");
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            } else {
                commandController.reSubscribeCode();
            }

        }
        long t6 = System.currentTimeMillis();
        System.out.println("connect : " + (t2 - t1));
        System.out.println("Login : " + (t5 - t4));
        System.out.println("Loading data : " + (t6 - t5));
        return true;
    }

    public boolean initNorConnection() {
        long t1 = 0, t2 = 0;
        try {
            login = false;
            t1 = System.currentTimeMillis();
            // processorController.getHeartBeatProcessor().resetCounter();
            tcpSocket = new Socket(IQClient.ip, Integer.parseInt(IQClient.port));
            t2 = System.currentTimeMillis();
            tcpSocket.setTcpNoDelay(true);
            tcpSocket.setSoLinger(true, 1);
            tcpSocket.setSoTimeout(0);
            tcpSocket.setKeepAlive(false);
            tcpSocket.setReceiveBufferSize(10240);
            isTobeConnected = true;
        } catch (NumberFormatException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (UnknownHostException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            isTobeConnected = false;
        } catch (NoRouteToHostException e) {
            // TODO Auto-generated catch block
            System.err.println("No route to host : " + IQClient.ip);
            isTobeConnected = false;
        } catch (java.net.ConnectException e) {
            System.err.println("Connection refused : " + IQClient.ip);
            isTobeConnected = false;
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            isTobeConnected = false;
        }
        if (isTobeConnected == false) {
            // try {
            System.err.println("Can't connect server : " + IQClient.ip);
            // Thread.sleep(15000);
            // } catch (InterruptedException e) {
            // // TODO Auto-generated catch block
            // e.printStackTrace();
            // }
            return false;
        }

        System.err.println("Can connect " + IQClient.ip);
        long t3 = System.currentTimeMillis();
        // iqStorage = new IQStorage();
        tcpSender = new TCPSender(tcpSocket);
        tcpSender.setTCPSocket(tcpSocket);
        tcpSender.sendLoginCommand(IQClient.TOKEN);
        processorController.getHeartBeatProcessor().resetCounter();

        seqScreenMap = tcpSender.getSeqScreenMap();
        listenerController.setSeqScreenMap(seqScreenMap);
        listenerController.setCodeFieldMapping(commandController.getCurReqCodeSpecialFieldMap());

        tcpReceiver = new TCPReceiver(tcpSocket);
        tcpReceiver.setProcessorController(processorController);
        tcpReceiver.setTCPSocket(tcpSocket);
        tcpReceiver.setName("TCP Receive Thread");
        tcpReceiver.setTCPConnectController(this);
        tcpReceiver.start();
        long t4 = System.currentTimeMillis();
        /**
         * wait for login LoginProcessor will release the lock
         */

        synchronized (this) {
            try {
                this.wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        long t5 = System.currentTimeMillis();

        if (IQClient.IS_CONN_TEST) {
            if (canReceiveLogin) {
                setConnectionState(true);
            } else {
                setConnectionState(false);
            }
            return true;
        }

        /**
         * wait for loading data finish DataLoadScreen will release the lock
         */
        if (login) {
            if (IQClient.isFirstLog) {
                synchronized (this) {
                    try {
                        DataLoadScreen dataScreen = DataLoadScreen.getInstance();
                        IQClient.print_reconn("DataLoadScreen.active() called!");
                        dataScreen.active("");
                        if(Parameters.isRepeatDataload){
                            dataScreen.active("");  
                            IQClient.print_reconn("DataLoadScreen.active() called again!");
							System.err.println("DataLoadScreen.active() called again!");
                        }
                        commandController.sendNewsTotal();
                        wait();
                        dataScreen.initData();
                        processorController.getHeartBeatProcessor().setAfterLoading(true);
                        IQClient.isFirstLog = false;
                        DataLoadScreen.loadComplete = true;
                        IQClient.print_reconn("DataLoadScreen.loadComplete = true");

                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            } else {
                commandController.reSubscribeCode();
            }
            // processorController.getHeartBeatProcessor().resetCounter();
        }
        long t6 = System.currentTimeMillis();
        System.out.println("connect : " + (t2 - t1));
        System.out.println("Login : " + (t5 - t4));
        System.out.println("Loading data : " + (t6 - t5));
        return true;
    }

    private void setConnectionState(boolean state) {
        ConnectionTestPanel.getInstance().setConnectSuc(state);
    }

    public void notifyDisconnect(long t1) {
        hbProcessor = processorController.getHeartBeatProcessor();
        if (hbProcessor != null) {
            hbProcessor.stopCounting();

            hbProcessor.setNetworkIndicator(2);
        }
        reconnect();

    }

    public final static int LOGOUT_OTHER_USER = 1;
    public final static int LOGOUT_BY_SERVER = 2;
    public final static int LOGOUT_BY_MENU = 3;
    public final static int LOGIN_FAIL = 4;
    public final static int LOGOUT_BY_N_TIMES = 5;
    public final static int LOGIN_OVER_MAXCONNECTION = 6;

    public void notifyLogout(int state) {
        CookieManager.saveCookies();
        System.err.println("CookieManager.saveCookies() is called in notifyLogout!");
        switch (state) {
        case LOGOUT_OTHER_USER:
            IQController.getInstance().saveCookies();
            clearOldConnection();
            Util.showMessageDialog(client, ResManager.getText("Logout_By_User"));
            JSHandler.callJS(IQClient.getInstance(), "closeWin", new String[] { "ximen" });
            cg_close();
            System.exit(0);
            break;
        case LOGOUT_BY_SERVER:
            IQController.getInstance().saveCookies();
            clearOldConnection();
            Util.showMessageDialog(client, ResManager.getText("Logout_By_Server"));
            JSHandler.callJS(IQClient.getInstance(), "closeWin", new String[] { "ximen" });
            cg_close();
            System.exit(0);
            break;
        case LOGOUT_BY_MENU:
            int targ = Util.showYesNoOptionDialog(client, ResManager.getText("Logout_By_Menu"));
            if (targ == JOptionPane.YES_OPTION) {
                IQController.getInstance().saveCookies();
                clearOldConnection();
                JSHandler.callJS(IQClient.getInstance(), "closeWin", new String[] { "ximen" });
                cg_close();
                System.exit(0);
            } else {

            }
            break;
        case LOGOUT_BY_N_TIMES:
            IQController.getInstance().saveCookies();
            clearOldConnection();
            Util.showMessageDialog(client, ResManager.getText("LOGOUT_BY_N_TIMES"));
            JSHandler.callJS(IQClient.getInstance(), "closeWin", new String[] { "ximen" });
            cg_close();
            System.exit(0);
            break;
        case LOGIN_FAIL:
            IQController.getInstance().saveCookies();
            clearOldConnection();
            Util.showMessageDialog(client, ResManager.getText("Login_Fail"));
            JSHandler.callJS(IQClient.getInstance(), "closeWin", new String[] { "ximen" });
            cg_close();
            System.exit(0);
            break;
        case LOGIN_OVER_MAXCONNECTION:
            IQController.getInstance().saveCookies();
            clearOldConnection();
            Util.showMessageDialog(client, ResManager.getText("Login_Max_Connection"));
            JSHandler.callJS(IQClient.getInstance(), "closeWin", new String[] { "ximen" });
            cg_close();
            System.exit(0);
            break;
        default:
            break;
        }

    }
    
    // Add for 7.8 close Chart Genie: under RT: 522 and DL: 523
    private void cg_close() {
        if (AccessRightController.getInstance().isChartGenie()) {
            System.err.println("Javascript: cg_close() has been called!");
            JSHandler.callJS(IQClient.getInstance(), "cg_close", new String[] { "" });
        }
    }

    int reconnectCount = 0;
    static int MAX_COUNT = 3;

    public int getReconnectCount() {
        return reconnectCount;
    }

    public boolean reconnect() {
        boolean success = false;
        long startTime = System.currentTimeMillis();
        int i = 0;
        for (i = 0; i < 80; i++) {
        	
            clearOldConnection();
            resetH_Token();

            resetIP();
            System.err.println("Connecting " + IQClient.ip + ":" + IQClient.port + "...");
            IQClient.print_reconn("Connecting " + IQClient.ip + ":" + IQClient.port + "... at reconnect count=" + i);

            success = initConnection();
            if (success) {
                // after connect success and when UserLoginDialog's needSaveStatus true, saveUserPassIP() to file
                if (!IQClient.startFromApplet) {
                    UserLoginDialog dg = UserLoginDialog.getInstance();
                    if (dg.needSaveStatus) {
                        System.err.println("tcpConController has called UserLoginDialog saveUserPassIP()");
                        dg.saveUserPassIP();
                    }
                }

                return success;
            } else if (IQClient.IS_CONN_TEST) {
                setConnectionState(false);
                return false;
            }
            try {
                long duration = System.currentTimeMillis() - startTime;
                if (duration <= 15000) {
                    // First 15 seconds, It will wait 5 seconds
                    IQClient.print_reconn("Sleep 5s " + "\tReconnect count=" + i + "\tConnecting " + IQClient.ip + ":"
                            + IQClient.port + "...");
                    Thread.sleep(5000);
                } else if (duration <= 60000) {
                    // Between 15 and 60 seconds, It will wait 10 seconds
                    IQClient.print_reconn("Sleep 10s " + "\tReconnect count=" + i + "\tConnecting " + IQClient.ip + ":"
                            + IQClient.port + "...");
                    Thread.sleep(10000);
                } else if (duration <= 3600000) {
                    // After 60 seconds, it will wait 60 seconds
                    IQClient.print_reconn("Sleep 60s " + "\tReconnect count=" + i + "\tConnecting " + IQClient.ip + ":"
                            + IQClient.port + "...");
                    Thread.sleep(60000);
                } else {
                    IQClient.print_reconn("Break reconnect loop after 1 hour. " + "\tReconnect count=" + i
                            + "\tConnecting " + IQClient.ip + ":" + IQClient.port + "...");
                    break;
                }

            } catch (InterruptedException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
        System.err.println("It has reconnected " + i + " times.");
        notifyLogout(LOGOUT_BY_N_TIMES);

        return success;
    }

    public void resetIP() {
        client.resetIP();
    }

    public void resetH_Token() {
        client.resetH_Token();
    }

    public void setCommandController(CommandController commandController) {
        this.commandController = commandController;
    }

    public void setProcessController(ProcessorController processorController) {
        this.processorController = processorController;
    }

    public void setListenerController(ListenerController listenerController) {
        this.listenerController = listenerController;
    }

    public void setHTTPConnectController(HTTPConnectController httpConnectController) {
        this.httpConnectController = httpConnectController;
    }

    public static boolean isLogin() {
        return login;
    }

    public void setIQClient(IQClient client) {
        this.client = client;
    }

    public void setNeedNotifyHb(boolean need) {
        tcpReceiver.setNeedNotifyHb(need);
    }

    // public static void setLogin(boolean login) {
    // TCPConnectController.login = login;
    // }
}
