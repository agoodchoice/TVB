package com.etnet.utilities;

/**
 * It's a StringBuilder that will be used in TCPSender.
 * 
 * @classname : WriteObject.java
 * @author : Chris
 * @version :
 * @date : 2009-12-9
 */

public class WriteObject {

    private final StringBuilder writeObject;

    public WriteObject() {
        writeObject = new StringBuilder();
    }

    public void append(char s) {
        writeObject.append(s);
    }

    public void append(int i) {
        writeObject.append(",");
        writeObject.append(String.valueOf(i));
    }

    /** It will be used to add strings except the first one */
    public void append(String s) {
        if (s == null)
            s = "";
        writeObject.append(",");
        writeObject.append(s);
    }

    /** It will be used to add first String */
    public void appendHeader(String s) {
        writeObject.append(s);
    }

    @Override
    public String toString() {
        return writeObject.toString();
    }
}
