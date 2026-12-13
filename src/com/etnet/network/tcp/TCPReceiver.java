package com.etnet.network.tcp;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.Socket;
import java.util.Vector;

import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.processor.ProcessorController;
import com.etnet.processor.heartbeatprocessor.HeartBeatProcessor;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.utilities.Queue;

/**
 * It receive data from SS, and ask processor to process data. One thread for receiving data, another for processing
 * data.
 * 
 * @classname : TCPReceiver.java
 * @author : Chris
 * @version :
 * @date : 2009-11-15
 */

public class TCPReceiver extends Thread {

    /** It's the size of the receiveQueue */
    public static final int STRUCTCOUNT = 30;
    ProcessorController processorController;

    TCPConnectController tcpConnectController;

    /** The queue is for receiving and processing data */
    Queue receiveQueue;
    /** The queue is a storage */
    Queue storageQueue;

    Socket tcpSocket = new Socket();
    DataInputStream is;
    // InputStream is;

    private boolean isRunning = false;
    private boolean needNotifyHb = false;

    public TCPReceiver(Socket tcpSocket) {
        ProcessThread processThread = new ProcessThread();
        Thread thread = new Thread(processThread);
        storageQueue = new Queue();
        this.tcpSocket = tcpSocket;

        isRunning = true;
        for (int i = 0; i < STRUCTCOUNT; i++) {
            Vector struct = new Vector();
            storageQueue.enqueue(struct);
        }
        receiveQueue = new Queue();
        processThread.setReceiveQueue(receiveQueue);
        processThread.setStorageQueue(storageQueue);
        thread.start();
    }

    @Override
    public void run() {
        System.err.println("isRunning =" + (isRunning == true));
        try {
            if (is == null) {
                is = new DataInputStream(new BufferedInputStream(tcpSocket.getInputStream()));
            }
            while (isRunning) {
                receive();
            }
        } catch (IOException e) {
            // TODO Auto-generated catch block
            if (tcpConnectController != null) {
                System.err.println("IQ Client receives network exception");
                e.printStackTrace();
                tcpConnectController.notifyDisconnect(System.currentTimeMillis());

            }
            System.err.println("TCPReceiver: IQ Client receives network exception");
        }
    }

    // static int cont = 0;

    // public void receive() throws IOException {
    public void receive() {
        Vector struct;
        try {
            struct = (Vector) storageQueue.dequeue();
            readData(struct);

            if (struct.size() == 0) {
                // storageQueue.enqueue(new Vector());
                return;
            }
            receiveQueue.enqueue(struct);
        } catch (InterruptedException e) {
            System.err.println("InterruptedException in TCPReceiver");
        } catch (IOException e) {
            System.err.println("IOException in TCPReceiver");
        }

    }

    public boolean readData(Vector struct) throws IOException {
        String header = null;
        String content = null;
        String lenString;
        int len;
        header = readHeader();

        if (header == null || header.trim().equals("")) {
            return false;
        }

        String[] headers = header.split(",");
        if (headers.length < 2) {
            // System.out
            // .println("===============Server Resp Wrong format Header Printout Start=================");
            // System.out.println(header);
            // System.out
            // .println("===============Server Resp Wrong format Header Printout End=================");
            return false; // ignore proxy's wrongly response or SS's wrong
            // format Streaming data
        }

        lenString = headers[0];
        try {
            len = Integer.valueOf(lenString);
            byte[] data = new byte[len];

            is.readFully(data);
            try {
                content = new String(data, "UTF-8");
                if (Parameters.isTest) {

                    System.out.println("=========================================");
                    System.out.println(header);
                    System.out.println(content);
                }
            } catch (UnsupportedEncodingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                return false;
            }

            // add Header and Content(in below 4th line) togather
            // System.out.println("=========================================");
            // System.out.println(header);
            struct.add(header);

            String[] strings = content.split("\n");
            for (int i = 0; i < strings.length; i++) {
                struct.add(strings[i]);
            }
            if (Parameters.loadingTest) {
                if (Integer.valueOf(header.split(",")[0]) > 100000 && header.split(",")[2].equals("\n")) {
                    // System.out.println("Receive : news : "
                    // + (System.currentTimeMillis() - DataLoadScreen.LOADING_TIME_START_LIST.get(0))
                    // + ", datalen : " + header.split(",")[0]);
                }
                if (header.split(",").length == 3) {
                    Integer index = Integer.valueOf(header.split(",")[2]
                            .substring(0, header.split(",")[2].length() - 1)) - 3;
                    if (index < DataLoadScreen.LOADINGCODE.size()) {
                        String code = DataLoadScreen.LOADINGCODE.get(index);
                        Long starttime = DataLoadScreen.LOADING_TIME_START_LIST.get(index);
                        long endtime = System.currentTimeMillis();
                        // System.out.println("Receive : Code : " + code + ", usetime : " + (endtime - starttime)
                        // + ", datalen : " + header.split(",")[0]);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return true;
    }

    // public String readHeader() throws IOException {
    // ByteBuffer bf = ByteBuffer.allocate(10240);
    // try {
    // while (true) {
    // byte b;
    // b = (byte) is.read();
    // bf.put(b);
    // if (b == '\n') {
    // bf.flip();
    // byte[] content = new byte[bf.limit()];
    // bf.get(content);
    // String string = new String(content, "UTF-8");
    // //bf.clear();
    // return string;
    // }
    // }
    // } catch (Exception e) {
    // byte[] content = new byte[bf.limit()];
    // bf.get(content);
    // String string = new String(content, "UTF-8");
    // //bf.clear();
    // System.out.println("errrrrrrrrrrrr:" + string + "   " + bf.limit() + "   " + bf.capacity());
    //
    // throw new IOException(e);
    // }
    //
    // }

    public String readHeader() {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();

        try {
            while (true) {
                byte b;
                b = (byte) is.read();
                if (b == -1)
                    break;
                stream.write(b);
                if (b == '\n') {
                    byte[] content = stream.toByteArray();
                    String string = new String(content, "UTF-8");
                    stream.flush();
                    stream.close();
                    return string;
                }
            }
        } catch (Throwable e) {
            System.out.println("Disconnect");
            return null;
        }
        return null;
    }

    public void setProcessorController(ProcessorController processorController) {
        this.processorController = processorController;
    }

    public void setTCPConnectController(TCPConnectController tcpConnectController) {
        this.tcpConnectController = tcpConnectController;
    }

    public void setTCPSocket(Socket tcpSocket) {
        this.tcpSocket = tcpSocket;
    }

    public boolean receiveProxyResponse() {
        boolean bLogonSuccess = true;
        try {
            InputStream in = tcpSocket.getInputStream();
            byte[] b = new byte[1024];
            in.read(b, 0, 500);
            String replyStr = new String(b);

            // debug for proxy response message
            // System.out
            // .println("****************** Proxy Response Start *****************");
            // System.out.println(replyStr);
            // System.out
            // .println("****************** Proxy Response End *****************");
            // System.out.println("");
            //

            IQClient.printProxyLogin("****Proxy Response Start*******");
            IQClient.printProxyLogin(replyStr);
            IQClient.printProxyLogin("****Proxy Response end*******");

            if (replyStr.indexOf("Unauthorized") >= 0 || replyStr.indexOf("407 Proxy Authentication Required") >= 0
                    || replyStr.indexOf("Access Denied") >= 0) {

                bLogonSuccess = false;
            }
            b = null;
            is = new DataInputStream(new BufferedInputStream(in));

            // Added to ignore the unread bit inside the InputStream in.
            // byte extraBit;
            // while (true) {
            // extraBit = (byte) is.read();
            // if (extraBit == -1)
            // break;
            // }

        } catch (IOException e) {
            System.err.print(new java.util.Date());
            e.printStackTrace();
        }
        return bLogonSuccess;
    }

    class ProcessThread implements Runnable {

        Queue storageQueue;
        Queue receiveQueue;

        public void run() {
            while (isRunning) {
                try {
                    Vector struct = (Vector) receiveQueue.dequeue();
                    if (struct == null) {
                        storageQueue.enqueue(new Vector());
                        continue;
                    }

                    processorController.processData(struct);
                    storageQueue.enqueue(new Vector());
                    if (needNotifyHb) {
                        HeartBeatProcessor heartBeatProcessor = HeartBeatProcessor.getInstance();
                        heartBeatProcessor.resetCounterNum();
                        needNotifyHb = false;
                        System.err.println("Notify heartbeat resetCounter.");
                    }
                    // Thread.sleep(100);
                } catch (InterruptedException e) {
                    // TODO Auto-generated catch block
                    System.err.println("ProcessThread at TCPReceiver interrupted!");
                    e.printStackTrace();
                }
            }

        }

        public void setReceiveQueue(Queue receiveQueue) {
            this.receiveQueue = receiveQueue;
        }

        public void setStorageQueue(Queue storageQueue) {
            this.storageQueue = storageQueue;
        }
    }

    public void destroy() {
        isRunning = false;
        System.err.println("TCPReceiver's destroy method is called!");
    }

    public boolean isRunning() {
        return isRunning;
    }

    public void setNeedNotifyHb(boolean need) {
        needNotifyHb = true;
    }
}
