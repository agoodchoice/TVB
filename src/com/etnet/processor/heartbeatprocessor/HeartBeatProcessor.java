package com.etnet.processor.heartbeatprocessor;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Timer;
import java.util.TimerTask;
import java.util.Vector;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.listener.heartbeatlistener.HeartBeatTimeListener;
import com.etnet.network.tcp.TCPConnectController;
import com.etnet.processor.Processor;
import com.etnet.ui.mainwindowbar.envinfo.EnvInfoPanel;

/**
 * It's an instance of Processor. It will process the hearbeatdata, with the reqID = 0, to check if the net state is OK.
 * 
 * @classname : Sender.java
 * @author : Chris
 * @version :
 * @date : 2009-11-15 2010-June-03 by Rocky if struct.size < 2, ignore the heart-beat. And cancel the timer when
 *       reconnection.
 */

public class HeartBeatProcessor extends Processor {

    /** The time processed from data */
    String time;
    /** A target for judging the connection state */
    int counter = -1;

    int before_15s_counter = 0; // add by stephen
    int before_45s_Counter = 0; // add by stephen
    /** The time for the heartBeat timertask */
    long heartBeatP = 15 * 1000;
    private Timer heartbeatTimer = null;
    private Timer heartbeatTimer_45s = null; // add by stephen
    private TimerTask heartbeatTask = null;
    private TimerTask heartbeatTask_45s = null; // add by stephen
    TCPConnectController tcpConnectController;
    private static HeartBeatProcessor heartBeatProcessor;

    private HeartBeatProcessor() {

    }

    public static HeartBeatProcessor getInstance() {
        if (heartBeatProcessor == null) {
            heartBeatProcessor = new HeartBeatProcessor();
        }
        return heartBeatProcessor;
    }

    boolean isFirstHeartbeat = true;

    public void doWhenNoData() {

        // System.err.println("Reconnect by cant receiving heartbeat!");
        // System.out.println("Before reconnect");
        // IQClient.printFID_Log();
        if (IQClient.IS_CONN_TEST) {
            synchronized (tcpConnectController) {
                tcpConnectController.setCanReceiveLogin(false);
                tcpConnectController.notify();
            }

            return;
        }
        tcpConnectController.reconnect();
        IQClient.getInstance().reconnect();// Added by Rocky to call reconnect function in Screen Layer.
    }

    // ******************************************
    // test add for test missing heartbit by stephen
    // when production, this variable should remove
    // *********************************************
    // int testHeartBitCounter = 0;

    @Override
    public synchronized void process(Vector struct) {
        readHeader(struct);

        // System.out.println("heartbeat : ");
        // setNetworkIndicator(0);

        String heartBeatNo = null;
        try {
            if (struct != null && struct.size() > 1) {
                heartBeatNo = (String) struct.get(1);
                // testHeartBitCounter++;
                // System.out.println("heartBeatNo #" + testHeartBitCounter + " : " + heartBeatNo + " | Counter = "
                // + counter); // heartBeatNo : 1307939502008

                // *****************************************************
                // blow codesnaps inside if {} are only for Testing Heartbeat mssing case by stephen
                // simulate missing heartbeat in third received one.
                // if (testHeartBitCounter%3 ==0) { //Test Case One:
                // if (testHeartBitCounter == 3 ||testHeartBitCounter == 4 ) { //Test Case Two:
                // if (testHeartBitCounter == 3 ||testHeartBitCounter == 4 || testHeartBitCounter == 5 ) { //Test Case
                // Three:
                // heartBeatNo = null;
                // System.out.println("Missing heart bit at heartBeatNo #" + testHeartBitCounter + " : " + heartBeatNo
                // + " | Counter = " + counter);
                // }
                // *****************************************************
            } else {
                if (struct != null && struct.size() == 1) {
                    // System.out.println("heartbeat : " + "struct.get(0) = " + struct.get(0));
                } else {
                    // System.out.println("heartbeat : " + "struct.size < 1");
                }
            }
        } catch (java.lang.ArrayIndexOutOfBoundsException e) {
            System.out.println("heartbeat : " + "struct.size < 1");
        }

        if (heartBeatNo != null) {
            setTime(heartBeatNo, struct);

            if (isFirstHeartbeat) {
                counter = -1;
                setNetworkIndicator(0);

                isFirstHeartbeat = false;
            } else {
                receiveHeartBeat();
            }
            // System.out.println("heartBeatNo:" + heartBeatNo);

        }

    }

    public synchronized void receiveHeartBeat() {
        counter--;
    }

    /**
     * To tell the handler to reset counter.
     */
    public synchronized void resetCounter() {

        counter = -1;
        isFirstHeartbeat = true;
        setNetworkIndicator(0);

        stopCounting(); // OK.

        /*
         * heartbeatTimer = null; if (heartbeatTask != null) { heartbeatTask.cancel(); } heartbeatTask = null;
         */

        if (heartbeatTimer == null) {
            heartbeatTimer = new Timer(true);
        }

        heartbeatTask = new TimerTask() {
            @Override
            public void run() {
                synchronized (this) {
                    counter++;
                    //HeartBeatProcessor.heartbeatCount++;
                    // System.err.println("heartbeat Counter: " + counter);
                }

                // IQLogWriter.debug("network status: "+networkStatusCount);
                if (counter <= 0) {
                    setNetworkIndicator(0);
                    stop45SecTimer();
                } else if (counter >= 3) {
                    setNetworkIndicator(2);
                    isFirstHeartbeat = true;
                    stopCounting();
                    doWhenNoData();
                } else {
                    setNetworkIndicator(1);

                    // add for resume Green when continue Heartbeat received in (n x heartBeatP) by stephen
                    // System.out.println("*** Test Counter : before_15s_counter = " + before_15s_counter
                    // + " | Current Counter = " + counter);
                    if (counter != before_15s_counter) {

                        // System.out
                        // .println("*** Test Counter : counter NOT EQUAL before_15s_counter ==> Need Start 45 Sec Timer.");

                        stop45SecTimer();

                        heartbeatTimer_45s = new Timer(true);
                        heartbeatTask_45s = new TimerTask() {
                            @Override
                            public void run() {
                                // System.out.println("*** Test Continueing HeartBit : before_45s_Counter = "
                                // + before_45s_Counter + " | Current Counter = " + counter);

                                if (before_45s_Counter >= counter) {
                                    // setNetworkIndicator(0);
                                    resetCounter();
                                    // System.out
                                    // .println("*** Test Continueing HeartBit : before_45s_Counter EQUAL Current Counter! So Turn Green light!");
                                } else {
                                    // System.out
                                    // .println("*** Test Continueing HeartBit, heartBit is still missing, keep YELLOW light!");
                                }
                                before_45s_Counter = counter;
                            }
                        };
                        heartbeatTimer_45s.scheduleAtFixedRate(heartbeatTask_45s, 0, 3 * heartBeatP); // 3 X 15 Sec
                    }
                    // end of add by stephen

                } // counter = -1, 0, 1, 2, 3 case
                before_15s_counter = counter; // add for start 45Timer
                
            }
            

        };

        heartbeatTimer.scheduleAtFixedRate(heartbeatTask, 3000, heartBeatP);

    }

    public void setIQController(IQController iqController) {
        // this.iqController = iqController;
    }

    /**
     * status = 0 : net ok status = 1 : net busy status = 2 : net disconnect
     */
    private boolean afterLoading = false;
    private HeartBeatTimeListener timeListener;

    public void setAfterLoading(boolean afterLoading) {
        this.afterLoading = afterLoading;
    }

    public void setNetworkIndicator(int status) {
        // status = (int) (System.currentTimeMillis()%3);
        EnvInfoPanel.setLight(status);
        if (IQClient.getInstance().getMediumWindow() != null) {
            IQClient.getInstance().getMediumWindow().setNetStatus(status);
        }
        switch (status) {
        case 1:
            /**
             * If have not finished getting loading data, (afterLoading =false) Before loading finished, when
             * tcpreceiver receives a data, the heartbeat will reset and the light will turn to grean immediately
             */
            if (!afterLoading)
                tcpConnectController.setNeedNotifyHb(true);
            break;
        default:
            break;
        }

    }

    public void setTCPConnectController(TCPConnectController tcpcConnectController) {
        tcpConnectController = tcpcConnectController;
    }

    public void setHeartBeatTimeListener(HeartBeatTimeListener timeListener) {
        this.timeListener = timeListener;
    }

    /** Process the time */
    private void setTime(String s, Vector struct) {
        try {
            long lTime = Long.parseLong(s);
            Timestamp timestamp = new Timestamp(lTime);
            SimpleDateFormat hm = new SimpleDateFormat("HH:mm");

            time = hm.format(timestamp);

            if (timeListener != null) {
                timeListener.timeUpdated(lTime);
            }
        } catch (NumberFormatException e) {
            // for (int i = 0; i < struct.size(); i++) {
            // System.err.println(i + " : " + struct.get(i));
            // }
            // System.err.println("len:" + len + ",reqID: " + reqID + ",processor: " + processor);
        }

        // iqController.setTime(time);
    }

    /**
     * To stop the counting for heart beat.
     */
    public synchronized void stopCounting() {

        // old impl mthod
        // th.interrupt();
        counter = -1;

        if (heartbeatTask != null) {
            heartbeatTask.cancel();
        }

        if (heartbeatTimer != null) {
            heartbeatTimer.cancel();
        }

        heartbeatTask = null;
        heartbeatTimer = null;

        stop45SecTimer();

    }

    /**
     * To stop 45 sec timer.
     */
    public synchronized void stop45SecTimer() {

        before_45s_Counter = 0;
        if (heartbeatTask_45s != null) {
            heartbeatTask_45s.cancel();
        }

        if (heartbeatTimer_45s != null) {
            heartbeatTimer_45s.cancel();
        }
        heartbeatTask_45s = null;
        heartbeatTimer_45s = null;

    }

    public void resetCounterNum() {
        counter = -1;
    }

}
