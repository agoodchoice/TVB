package com.etnet.xml;

import java.util.Vector;

import org.xml.sax.AttributeList;

import com.etnet.xml.datastruct.DisclaimerObj;

public class DisclaimerXMLDecoder extends IQXMLDecoder {
    private String currentOrder = null;

    private Vector m_Disclaimers = new Vector();

    public DisclaimerXMLDecoder() {
    }

    public Vector getDisclaimers() {
        return (Vector) m_Disclaimers;
    }

    public boolean isEmpty() {
        return m_Disclaimers.size() == 0;
    }

    protected void handleStartElement(String tagName, AttributeList attrs) throws org.xml.sax.SAXException {
        if (tagName.equals("Disclaimer")) {
            DisclaimerObj dis = new DisclaimerObj();
            dis.company = attrs.getValue("Company");
            dis.engTitle = attrs.getValue("EngTitle");
            dis.tchiTitle = attrs.getValue("TChiTitle");
            dis.schiTitle = attrs.getValue("SChiTitle");
            dis.engDisclaimer = attrs.getValue("Eng");
            dis.tchiDisclaimer = attrs.getValue("TChi");
            dis.schiDisclaimer = attrs.getValue("SChi");
            m_Disclaimers.add(dis);
        }
    }

    protected void handleEndElement(String tagName) throws org.xml.sax.SAXException {
    }
};
