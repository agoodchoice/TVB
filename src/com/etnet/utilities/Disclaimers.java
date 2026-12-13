package com.etnet.utilities;

import java.util.Vector;

import org.xml.sax.InputSource;

import com.etnet.xml.DisclaimerXMLDecoder;

public class Disclaimers {

    static DisclaimerXMLDecoder configXMLDecoder = null;

    public static Vector getDisclaimers() {
        return configXMLDecoder.getDisclaimers();
    }

    public static boolean readConfigFile(String filename, ClassLoader loader) {
        try {
            configXMLDecoder = new DisclaimerXMLDecoder();
            configXMLDecoder.parse(new InputSource(loader.getResourceAsStream(filename)));
        } catch (Exception e) {
            e.printStackTrace(System.err);
        }

        return !isEmpty();
    }

    public static boolean isEmpty() {
        return configXMLDecoder != null ? configXMLDecoder.isEmpty() : true;
    }
};
