package com.etnet.processor;

import java.util.Vector;

/**
 * It's the abstract class of Processors.
 * 
 * @classname : Processor.java
 * @author : Chris
 * @version :
 * @date : 2009-11-15
 */

public abstract class Processor {
    public static String LOGIN_SUCESS = "0"; // 登陆成功
    public static String LOGIN_FAIL = "1"; // 登陆失败
    public static String LOGIN_DUPLICATE = "2"; // 重复登陆
    public static String LOGIN_OVER_MAXCONNECTION = "3"; // 用户达到最大数

    public static String RECONNECT_START = "0";
    public static String RECONNECT_END = "1";

    protected String len;
    protected String reqID;
    protected String seqNo;
    protected String listSize;

    public abstract void process(Vector<String> struct);

    /** Read header of the CSV */
    public void readHeader(Vector<String> struct) {
        if (struct == null || struct.size() == 0)
            return;
        String header = struct.get(0);
        StringBuilder sb = new StringBuilder(header);
        sb.setCharAt(header.length() - 1, ' ');
        header = sb.toString().trim();
        String[] headers = header.split(",");

        len = headers[0];
        reqID = headers[1];
        if (headers.length > 2)
            seqNo = headers[2];
        else
            seqNo = "";
        if (headers.length > 3)
            listSize = headers[3];
        else
            listSize = "";

    }

    protected int codeTarget = -1;

    /** Read other lines of the CSV */
    public Vector<String> readLine(String content) {
        String[] s_Content = content.split(",");
        Vector<String> a_Content = new Vector<String>(s_Content.length);
        for (int i = 0; i < s_Content.length; i++) {
            if (s_Content[i].equals("1")) {
                codeTarget = i;
            }
            a_Content.add(s_Content[i]);
        }
        return a_Content;

    }

}
