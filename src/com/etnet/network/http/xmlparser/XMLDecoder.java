package com.etnet.network.http.xmlparser;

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

/**
 * @classname : XmlParser.java
 * @author : chris
 * @version :
 * @data : 2010-9-3
 */
public abstract class XMLDecoder implements DocumentHandler {

    protected static SAXParserFactory spf = SAXParserFactory.newInstance();

    protected String hToken = null;
    protected String resultID = null;
    protected String requestID = null;

    public void parse(String XMLFile) throws IOException {
        try {
            Parser parser;
            String uri = "file:" + XMLFile;
            SAXParser sp = spf.newSAXParser();
            parser = sp.getParser();

            parser.setDocumentHandler(this);
            // parser.setErrorHandler(new XMLErrorHandler());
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
            // parser.setErrorHandler(new XMLErrorHandler());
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
            System.err.println("Cant parse xml : " + Source.toString());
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

        if (tag.equals("ETNet")) {
            hToken = attrs.getValue("Token");
        } else if (tag.equals("Result")) {
            resultID = attrs.getValue("ResCd");
        } else {
            handleStartElement(tag, attrs);
        }
    }

    public void endElement(String Name) throws SAXException {
        if (Name.equals("ReqID")) {
            requestID = getBuffer();
        } else {
            handleEndElement(Name);
        }
    }

    protected abstract void handleEndElement(String tagName) throws org.xml.sax.SAXException;

    protected abstract void handleStartElement(String tagName, org.xml.sax.AttributeList attrs)
            throws org.xml.sax.SAXException;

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

}
