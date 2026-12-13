package com.etnet.xml;

import java.util.ArrayList;
import java.util.Iterator;

/**
 * <p>
 * Title:
 * </p>
 * <p>
 * Description:
 * </p>
 * <p>
 * Copyright: Copyright 2006
 * </p>
 * <p>
 * Company: ETNet
 * </p>
 * 
 * @author unascribed
 * @version 1.0
 */

public abstract class IQCSVDecoder {
    protected String hToken = null;
    protected String resultID = null;
    protected String requestID = "";

    public String getHToken() {
        return hToken;
    }

    public String getResultID() {
        return resultID;
    }

    public String getRequestID() {
        return requestID;
    }

    private static void writeLog(String strLog) {
        // IQLogWriter.writeLog(IQLogWriter.LOG_INFO, IQLogWriter.LOG_DATA, "CSV", strLog);
    }

    private static void writeErrLog(String strLog) {
        // IQLogWriter.writeLog(IQLogWriter.LOG_ERROR, IQLogWriter.LOG_DATA, "CSV", strLog);
    }

    protected ArrayList parseAsCSV(final String strContents) {
        int iOff0 = 0;
        int iOff1 = 0;
        ArrayList lstFlds = new ArrayList();
        for (; strContents.length() > iOff0; iOff0 = iOff1 + 1) {
            iOff1 = strContents.indexOf(',', iOff0);
            if (iOff1 == iOff0) {
                lstFlds.add("");
            } else if (iOff1 < iOff0) {
                lstFlds.add(strContents.substring(iOff0));
                break;
            } else {
                lstFlds.add(strContents.substring(iOff0, iOff1));
            }
        }
        return lstFlds;
    }

    protected String sCountry = null;
    protected String sMarket = null;

    protected String sCurrency = null;
    protected String stockCode = null;
    protected String stockName = null;
    protected int interval = 0;
    protected int nItemCount = 0;

    public int getItemCount() {
        return nItemCount;
    }

    public String getStockCode() {
        return stockCode;
    }

    public String getStockName() {
        return stockName;
    }

    public void parse(String strContents) {
        ArrayList lstFlds = parseAsCSV(strContents);
        if (lstFlds == null)
            return;

        Iterator i = lstFlds.iterator();
        if (!i.hasNext())
            return;

        String strTemp = (String) i.next();
        // ETNet IQ
        if (!strTemp.equalsIgnoreCase("IQ"))
            writeLog("Product ID [" + strTemp + "] should be IQ!");

        hToken = (String) i.next();

        requestID = (String) i.next();

        resultID = (String) i.next();

        // Message
        strTemp = (String) i.next();

        // Code
        stockCode = (String) i.next();

        // Country
        sCountry = (String) i.next();
        // Currency
        sCurrency = (String) i.next();
        // Market
        sMarket = (String) i.next();

        // Name
        stockName = (String) i.next();

        // Interval
        strTemp = (String) i.next();
        try {
            interval = Integer.parseInt(strTemp);
        } catch (Exception e) {
            System.err.println("IQCSVDecoder: Error csv format (interval[" + strTemp + "] is not a number).");
            return;
        }

        // Source
        strTemp = (String) i.next();

        // No of Records
        strTemp = (String) i.next();
        try {
            nItemCount = Integer.parseInt(strTemp);
        } catch (Exception e) {
            System.err.println("IQCSVDecoder: Error csv format (Item count[" + strTemp + "] is not a number).");
            nItemCount = 0;
        }

        if (nItemCount >= 0)
            handleBody(i, nItemCount);
    }

    protected abstract void handleBody(final Iterator iterFlds, final int nItemCount);

    final public String getCSVEncoding() {
        if (strCSVEncoding != null && strCSVEncoding.length() > 0)
            return strCSVEncoding;

        // To test the system support big5
        byte[] btTest = new byte[3];
        btTest[0] = (byte) 0xA1;
        btTest[1] = (byte) 0xB1;
        btTest[2] = 0;

        if (strCSVEncoding == null) {
            try {
                new String(btTest, "Big5_HKSCS");
                strCSVEncoding = "Big5_HKSCS";
            } catch (java.io.UnsupportedEncodingException ex) {
                strCSVEncoding = null;
            }
        }

        if (strCSVEncoding == null) {
            try {
                new String(btTest, "Big5");
                strCSVEncoding = "Big5";
            } catch (java.io.UnsupportedEncodingException ex) {
                strCSVEncoding = null;
            }
        }

        if (strCSVEncoding == null) {
            // IQLogWriter.error("Csv", "Your system do not support 'Big5' charset.");
            System.err.println("Your system do not support 'Big5' charset.");
            strCSVEncoding = "ISO-8859-1";
        }

        return strCSVEncoding;
    }

    private String strCSVEncoding = null;

};