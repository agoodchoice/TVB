package com.etnet.xml;

import java.io.IOException;
import java.io.UnsupportedEncodingException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.AttributeList;
import org.xml.sax.DocumentHandler;
import org.xml.sax.InputSource;
import org.xml.sax.Locator;
import org.xml.sax.Parser;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import com.etnet.utilities.SCSChiConverter;

/**
 * Title: WebContent Project Description: This class is the superclass of all classes reading XML file by using
 * SAXParser. Copyright: Copyright (c) 2001 Company: ET Net Ltd.
 * 
 * @author Winnie
 * @version 1.0
 */

public class XMLDecoder implements DocumentHandler {

    protected static SAXParserFactory spf = SAXParserFactory.newInstance();

    public void parse(String XMLFile) throws IOException {
        try {
            Parser parser;
            String uri = "file:" + XMLFile;
            SAXParser sp = spf.newSAXParser();
            parser = sp.getParser();

            parser.setDocumentHandler(this);
            parser.setErrorHandler(new XMLErrorHandler());
            parser.parse(uri);

        } catch (SAXParseException err) {
            String msg = err.toString() + " found in XMLDecoder class of parse() function.";
            System.out.println(msg);

        } catch (SAXException e) {
            String msg = e.toString() + " found in XMLDecoder class of parse() function.";
            System.out.println(msg);
        } catch (ParserConfigurationException pce) {
            String msg = pce.toString() + " found in XMLDecoder class of parse() function.";
            System.out.println(msg);
        }
    }

    public void parse(InputSource Source) throws IOException {
        try {
            SAXParser sp = spf.newSAXParser();

            Parser parser = sp.getParser();
            parser.setDocumentHandler(this);
            parser.setErrorHandler(new XMLErrorHandler());
            parser.parse(Source);
        } catch (SAXParseException err) {
            if (err.getException() != null) {
                err.getException().printStackTrace();
            }
        } catch (SAXException e) {
            Exception x = e;
            if (e.getException() != null)
                x = e.getException();
            x.printStackTrace();
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    public void characters(char buf[], int offset, int len) throws SAXException {
        char[] cbuf = new char[len];
        for (int i = 0; i < len; i++) {
            cbuf[i] = buf[offset + i];
        } // end for
        strBuffer.append(cbuf);
    }

    public void setDocumentLocator(Locator l) {
    }

    public void ignorableWhitespace(char buf[], int offset, int len) throws SAXException {
    }

    public void processingInstruction(String target, String data) throws SAXException {
    }

    public void startDocument() throws SAXException {
    }

    public void endDocument() throws SAXException {
    }

    public void startElement(String tag, AttributeList attrs) throws SAXException {
        strBuffer = new StringBuffer(32);
    }

    public void endElement(String Name) throws SAXException {
    }

    private StringBuffer strBuffer = null;

    final public String getXMLEncoding() {
        if (strXMLEncoding != null && strXMLEncoding.length() > 0)
            return strXMLEncoding;

        // To test the system support big5
        byte[] btTest = new byte[3];
        btTest[0] = (byte) 0xA1;
        btTest[1] = (byte) 0xB1;
        btTest[2] = 0;

        if (strXMLEncoding == null) {
            try {
                new String(btTest, "Big5_HKSCS");
                strXMLEncoding = "Big5_HKSCS";
            } catch (java.io.UnsupportedEncodingException ex) {
                strXMLEncoding = null;
            }
        }

        if (strXMLEncoding == null) {
            try {
                new String(btTest, "Big5");
                strXMLEncoding = "Big5";
            } catch (java.io.UnsupportedEncodingException ex) {
                strXMLEncoding = null;
            }
        }

        if (strXMLEncoding == null) {
            // IQLogWriter.error("Xml", "Your system do not support 'Big5' charset.");
            strXMLEncoding = "ISO-8859-1";
        }

        return strXMLEncoding;
    }

    private String strXMLEncoding = null;

    protected String getBuffer() {
        return strBuffer.toString();
    }

    protected int getBufferLength() {
        return strBuffer.length();
    }

    protected byte[] getBufferBytes() {
        try {
            return strBuffer.toString().getBytes(getXMLEncoding());
        } catch (UnsupportedEncodingException uee) {
            return strBuffer.toString().getBytes();
        }
    }

    protected String getBufferConverted() {
        return SCSChiConverter.correctToChinaString(getBufferBytes());
    }

    protected String convertHKSCSWords(String strText) {
        byte[] btText = null;
        try {
            btText = strText.getBytes(getXMLEncoding());
        } catch (UnsupportedEncodingException uee) {
            btText = strText.getBytes();
        }
        return SCSChiConverter.correctToChinaString(btText);
    }
};