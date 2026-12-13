package com.etnet.network.http.xmlparser;

import org.xml.sax.AttributeList;

/**
 * Title: Internet Quotation (IQ) Description: IQ is an applet that run on IE browser.<BR>
 * The applet show data of stock quote and other finanical information.<BR>
 * This file is only source files for the client.<BR>
 * Copyright: Copyright (c) 2003<BR>
 * Company: ETNet Network Limited<BR>
 * 
 * @author System Team
 * @since Feb 2003
 */

public class AccessRightXMLDecoder extends XMLDecoder {
    private static final String[] EMPTY_ARRAY = new String[0];
    private java.util.List itemList = new java.util.ArrayList(32);

    public AccessRightXMLDecoder() {
    }

    protected void handleStartElement(String tagName, AttributeList attrs) throws org.xml.sax.SAXException {
        // nothing
    }

    protected void handleEndElement(String tagName) throws org.xml.sax.SAXException {
        if (tagName.equals("Item")) {
            itemList.add(getBuffer());
        }
    }

    public String[] getItemList() {
        return (String[]) itemList.toArray(EMPTY_ARRAY);
    }

    public static void main(String[] args) {
        // <ETNet P="IQ" Token="">
        // ...
        // <Module Id="1">
        // <Item>1</Item>
        // <Item>2</Item>
        // ...
        // </Module>
        // </ETNet>
    }
}