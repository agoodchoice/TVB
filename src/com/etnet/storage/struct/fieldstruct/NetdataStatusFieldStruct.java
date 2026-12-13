package com.etnet.storage.struct.fieldstruct;

public abstract class NetdataStatusFieldStruct implements FieldStruct {
    private int netdataStatus = 0; // Binary: 4 Bits(1100) /
    // first bit(0) -> current data is HTTP data
    // Second bit(0) -> current data is TCP,
    // third bit(1) --> HTTP data is ready;
    // Fourth bit(1) --> TCP data is ready;
    private static int FullStatus = 0x01 + 0x02 + 0x04 + 0x08;

    private static int TCP_FLAG_BIT = 0x01;
    private static int HTTP_FLAG_BIT = 0x02;

    private static int TCP_READY_BIT = 0x4;
    private static int HTTP_READY_BIT = 0x08;

    public synchronized int getNetdataStatus() {
        return netdataStatus;
    }

    public synchronized void setNetdataStatus(int netdataStatus) {
        this.netdataStatus = netdataStatus;
    }

    public synchronized void setTcpDataFlag() {
        // System.err.println("Step VIP2....setTcpDataFlag()  is called." );
        //        
        // System.err.println("Step VIP2.... "+ getNetdataStatus());
        netdataStatus = netdataStatus & (TCP_READY_BIT + HTTP_READY_BIT);
        netdataStatus = netdataStatus | TCP_FLAG_BIT;
        netdataStatus = netdataStatus | TCP_READY_BIT;

        // System.err.println("Step VIP2...." + getNetdataStatus());

    }

    public synchronized void setHttpDataFlag() {
        // System.err.println("Step VIP1.....setHttpDataFlag()  is called");
        // System.err.println("Step VIP1.... "+ getNetdataStatus());

        netdataStatus = netdataStatus & (TCP_READY_BIT + HTTP_READY_BIT);
        netdataStatus = netdataStatus | HTTP_FLAG_BIT;
        netdataStatus = netdataStatus | HTTP_READY_BIT;

        // System.err.println("Step VIP1.... "+getNetdataStatus());
    }

    public synchronized boolean IsCurrentUpdateFromHTTP() {
        return (netdataStatus & HTTP_FLAG_BIT) != 0;
    }

    public synchronized boolean IsCurrentUpdateFromTCP() {
        return (netdataStatus & TCP_FLAG_BIT) != 0;
    }

    public synchronized boolean isHttpDataReady() {
        return (netdataStatus & HTTP_READY_BIT) != 0;
    }

    public synchronized boolean isTcpDataReady() {
        return (netdataStatus & TCP_READY_BIT) != 0;
    }

    public synchronized boolean isBothHttpTcpDataReady() {
        // System.err.println("-!!!------" + Integer.toHexString(getNetdataStatus()));
        // System.err.println("-@@@------" + Integer.toHexString(TCP_READY_BIT + HTTP_READY_BIT));
        // int a = netdataStatus & ( TCP_READY_BIT + HTTP_READY_BIT);
        // System.err.println("-$$$------" + Integer.toHexString(a));
        // return (netdataStatus & ( TCP_READY_BIT + HTTP_READY_BIT)) != 0;
        return isTcpDataReady() && isHttpDataReady();
    }

}