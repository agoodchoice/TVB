package com.etnet.xml;

/**
 * Title: Internet Quotation (IQ) Description: IQ is an applet that run on IE browser.<BR>
 * The applet show data of stock quote and other finanical information.<BR>
 * This file is only source files for the client.<BR>
 * Copyright: Copyright (c) 2002 Company: ETNet Network Limited
 * 
 * @author System Team
 * @since Nov 2002
 */

public abstract class IQXMLDecoder extends XMLDecoder {

    protected String hToken = null;
    protected String resultID = null;
    protected String requestID = null;

    protected IQXMLDecoder() {
    }

    public String getHToken() {
        return hToken;
    }

    public String getResultID() {
        return resultID;
    }

    public String getRequestID() {
        return requestID;
    }

    public final void endElement(String Name) throws org.xml.sax.SAXException {
        super.endElement(Name);

        if (Name.equals("ReqID")) {
            requestID = getBuffer();
        } else {
            handleEndElement(Name);
        }

    }

    protected abstract void handleEndElement(String tagName) throws org.xml.sax.SAXException;

    /**
     * the class to overviding this method should call "super.startElement(String, AttributeList)"
     */
    public final void startElement(String tag, org.xml.sax.AttributeList attrs) throws org.xml.sax.SAXException {
        super.startElement(tag, attrs);

        if (tag.equals("ETNet")) {
            hToken = attrs.getValue("Token");
        } else if (tag.equals("Result")) {
            resultID = attrs.getValue("ResCd");
        } else {
            handleStartElement(tag, attrs);
        }
    }

    protected abstract void handleStartElement(String tagName, org.xml.sax.AttributeList attrs)
            throws org.xml.sax.SAXException;
};
