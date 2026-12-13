package com.etnet.xml;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;

import org.w3c.dom.Attr;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Title: WebContent Project Description: This class is the superclass of all classes writing XML file by using
 * DOMParser. Copyright: Copyright (c) 2001 Company: ET Net Ltd.
 * 
 * @author Winnie
 * @version 1.0
 */

public class XMLEncoder {
    private static final String DEFAULT_PARSER_NAME = "dom.wrappers.DOMParser";

    //
    // Data
    //

    /** Default Encoding */
    private static String PRINTWRITER_ENCODING = "BIG5";

    private static String MIME2JAVA_ENCODINGS[] = { "Default", "UTF-8", "US-ASCII", "ISO-8859-1", "ISO-8859-2",
            "ISO-8859-3", "ISO-8859-4", "ISO-8859-5", "ISO-8859-6", "ISO-8859-7", "ISO-8859-8", "ISO-8859-9",
            "ISO-2022-JP", "SHIFT_JIS", "EUC-JP", "GB2312", "BIG5", "EUC-KR", "ISO-2022-KR", "KOI8-R", "EBCDIC-CP-US",
            "EBCDIC-CP-CA", "EBCDIC-CP-NL", "EBCDIC-CP-DK", "EBCDIC-CP-NO", "EBCDIC-CP-FI", "EBCDIC-CP-SE",
            "EBCDIC-CP-IT", "EBCDIC-CP-ES", "EBCDIC-CP-GB", "EBCDIC-CP-FR", "EBCDIC-CP-AR1", "EBCDIC-CP-HE",
            "EBCDIC-CP-CH", "EBCDIC-CP-ROECE", "EBCDIC-CP-YU", "EBCDIC-CP-IS", "EBCDIC-CP-AR2", "UTF-16" };

    /** Print writer. */
    protected PrintWriter out;
    /** Canonical output. */
    protected boolean canonical;

    protected Document doc;
    protected Element root;

    public XMLEncoder(String encoding, boolean canonical) throws UnsupportedEncodingException, IOException {
        // out = new PrintWriter(new BufferedWriter(new FileWriter(encoding + File.separator +
        // "HistoricalNewsHL.xml")));
        // out = new PrintWriter(new OutputStreamWriter(System.out, encoding));
        this.canonical = canonical;
    } // <init>(String,boolean)

    //
    // Constructors
    //

    /** Default constructor. */
    public XMLEncoder(boolean canonical) throws UnsupportedEncodingException, IOException {
        this(getWriterEncoding(), canonical);
    }

    public static String getWriterEncoding() {
        return (PRINTWRITER_ENCODING);
    }// getWriterEncoding

    /*
     * public void createDocument() throws DOMException, ParserConfigurationException { DocumentBuilderFactory dbf =
     * DocumentBuilderFactory.newInstance (); DocumentBuilder db = dbf.newDocumentBuilder (); doc = db.newDocument ();
     * root = doc.createElement ("i-Switch"); doc.appendChild(root); }
     */

    public void cleanupDocument() {
        if (out != null) {
            out.close();
            out = null;
        }
        root = null;
        doc = null;
    }

    /*
     * public void insertPacketNode(Packet APacket) throws DOMException { Element envelope =
     * doc.createElement("Envelope"); Element version = doc.createElement("Version");
     * version.appendChild(doc.createTextNode("1.0")); envelope.appendChild(version); Element TransmissionID =
     * doc.createElement("TransmissionID"); TransmissionID.appendChild(doc.createTextNode(APacket.getPacketID()));
     * envelope.appendChild(TransmissionID); Element UserAgent = doc.createElement("UserAgent");
     * UserAgent.appendChild(doc.createTextNode("EWEB")); envelope.appendChild(UserAgent); Element DateOfService =
     * doc.createElement("DateOfService"); DateOfService.appendChild(doc.createTextNode(APacket.getDateOfService()));
     * envelope.appendChild(DateOfService); Element TimeOfService = doc.createElement("TimeOfService");
     * TimeOfService.appendChild(doc.createTextNode(APacket.getTimeOfService())); envelope.appendChild(TimeOfService);
     * root.appendChild(envelope); } public void insertUserNode(Element SecurityBlk, User AUser) throws DOMException {
     * Element LogonID = doc.createElement("LogonID"); LogonID.appendChild(doc.createTextNode(AUser.getUserName()));
     * SecurityBlk.appendChild(LogonID); Element LogonPwd = doc.createElement("LogonPassword");
     * LogonPwd.appendChild(doc.createTextNode(AUser.getPassword())); SecurityBlk.appendChild(LogonPwd); Element
     * ConfirmPwd = doc.createElement("ConfirmPassword");
     * ConfirmPwd.appendChild(doc.createTextNode(AUser.getConfirmPassword())); SecurityBlk.appendChild(ConfirmPwd); }
     */

    /** Prints the resulting document tree. */
    public void print() throws DOMException, Exception {
        try {
            this.print(doc);
        } catch (Exception e) {
            // e.printStackTrace(System.err);
            String msg = e.toString() + " found in XMLEncoder class of print() function.";
            System.err.println(msg);
            // IQLogWriter.debug(msg);
            throw e;
        }

    } // print(String,String,boolean)

    public void print(Node node) {

        // is there anything to do?
        if (node == null) {
            return;
        }

        int type = node.getNodeType();
        /*
         * String value = node.getNodeValue(); if (value != null) if (value.compareTo("110223151") == 0)
         * IQLogWriter.debug("FOUND");
         */
        switch (type) {
        // print document
        case Node.DOCUMENT_NODE: {
            if (!canonical) {
                String Encoding = this.getWriterEncoding();
                if (Encoding.equalsIgnoreCase("DEFAULT"))
                    Encoding = "UTF-8";
                else if (Encoding.equalsIgnoreCase("Unicode"))
                    Encoding = "UTF-16";
                // else
                // Encoding = MIME2Java.reverse( Encoding );

                out.println("<?xml version=\"1.0\" encoding=\"" + Encoding + "\"?>");
                // IQLogWriter.debug("<?xml version=\"1.0\" encoding=\""+
                // Encoding + "\"?>");
            }
            print(((Document) node).getDocumentElement());
            out.flush();
            break;
        }

            // print element with attributes
        case Node.ELEMENT_NODE: {
            out.print('<');
            out.print(node.getNodeName());
            // System.out.print('<');
            // System.out.print(node.getNodeName());
            Attr attrs[] = sortAttributes(node.getAttributes());
            for (int i = 0; i < attrs.length; i++) {
                Attr attr = attrs[i];
                out.print(' ');
                out.print(attr.getNodeName());
                out.print("=\"");
                out.print(normalize(attr.getNodeValue()));
                out.print('"');

                // System.out.print(' ');
                // System.out.print(attr.getNodeName());
                // System.out.print("=\"");
                // System.out.print(normalize(attr.getNodeValue()));
                // System.out.print('"');

            }
            out.print('>');
            // System.out.print('>');
            NodeList children = node.getChildNodes();
            if (children != null) {
                int len = children.getLength();
                for (int i = 0; i < len; i++) {
                    print(children.item(i));
                }
            }
            break;
        }

            // handle entity reference nodes
        case Node.ENTITY_REFERENCE_NODE: {
            if (canonical) {
                NodeList children = node.getChildNodes();
                if (children != null) {
                    int len = children.getLength();
                    for (int i = 0; i < len; i++) {
                        print(children.item(i));
                    }
                }
            } else {
                out.print('&');
                out.print(node.getNodeName());
                out.print(';');

                // System.out.print('&');
                // System.out.print(node.getNodeName());
                // System.out.print(';');

            }
            break;
        }

            // print cdata sections
        case Node.CDATA_SECTION_NODE: {
            if (canonical) {
                out.print(normalize(node.getNodeValue()));
                // System.out.print(normalize(node.getNodeValue()));
            } else {
                out.print("<![CDATA[");
                out.print(node.getNodeValue());
                out.print("]]>");

                // System.out.print("<![CDATA[");
                // System.out.print(node.getNodeValue());
                // System.out.print("]]>");

            }
            break;
        }

            // print text
        case Node.TEXT_NODE: {
            out.print(normalize(node.getNodeValue()));
            // System.out.print(normalize(node.getNodeValue()));
            break;
        }

            // print processing instruction
        case Node.PROCESSING_INSTRUCTION_NODE: {
            out.print("<?");
            out.print(node.getNodeName());

            // System.out.print("<?");
            // System.out.print(node.getNodeName());
            String data = node.getNodeValue();
            if (data != null && data.length() > 0) {
                out.print(' ');
                out.print(data);

                // System.out.print(' ');
                // System.out.print(data);
            }
            out.print("?>");
            // System.out.print("?>");
            break;
        }
        }

        if (type == Node.ELEMENT_NODE) {
            out.print("</");
            out.print(node.getNodeName());
            out.print('>');

            // System.out.print("</");
            // System.out.print(node.getNodeName());
            // System.out.print('>');

        }

        out.flush();

    } // print(Node)

    /** Returns a sorted list of attributes. */
    protected Attr[] sortAttributes(NamedNodeMap attrs) {

        int len = (attrs != null) ? attrs.getLength() : 0;
        Attr array[] = new Attr[len];
        for (int i = 0; i < len; i++) {
            array[i] = (Attr) attrs.item(i);
        }
        for (int i = 0; i < len - 1; i++) {
            String name = array[i].getNodeName();
            int index = i;
            for (int j = i + 1; j < len; j++) {
                String curName = array[j].getNodeName();
                if (curName.compareTo(name) < 0) {
                    name = curName;
                    index = j;
                }
            }
            if (index != i) {
                Attr temp = array[i];
                array[i] = array[index];
                array[index] = temp;
            }
        }

        return (array);

    } // sortAttributes(NamedNodeMap):Attr[]

    protected String normalize(String s) {
        StringBuffer str = new StringBuffer();

        int len = (s != null) ? s.length() : 0;
        for (int i = 0; i < len; i++) {
            char ch = s.charAt(i);
            switch (ch) {
            case '<': {
                str.append("&lt;");
                break;
            }
            case '>': {
                str.append("&gt;");
                break;
            }
            case '&': {
                str.append("&amp;");
                break;
            }
            case '"': {
                str.append("&quot;");
                break;
            }
            case '\r':
            case '\n': {
                if (canonical) {
                    str.append("&#");
                    str.append(Integer.toString(ch));
                    str.append(';');
                    break;
                }
                // else, default append char
            }
            default: {
                str.append(ch);
            }
            }
        }

        return (str.toString());

    } // normalize(String):String

    /*
     * public static void main(String argv[]) { // vars // String parserName = DEFAULT_PARSER_NAME; // boolean canonical
     * = false; // String encoding = "UTF8"; // default encoding // print uri try { SecOrderRequest ARequest = new
     * SecOrderRequest(); ARequest.setPacketID("12345"); ARequest.setDateOfService("20000621");
     * ARequest.setTimeOfService("16:00:00"); User AUser = ARequest.getAUser(); AUser.setName("N:TESTER");
     * AUser.setUserName("U:TESTER"); AUser.setPassword("P:TESTER"); AUser.setConfirmPassword("C:TESTER");
     * ARequest.setAction(OrderRequest.BUY); SecOrder AnOrder = ARequest.getAnOrder(); AnOrder.setStockCd("01186");
     * AnOrder.setOrderQty("10000"); AnOrder.setOrderPrice("15"); AnOrder.setOrderType("L"); AnOrder.setTradeType("N");
     * AnOrder.setAllOrNothing("N"); Account AnAccount = AnOrder.getAnAccount(); AnAccount.setAccountNo("678901234");
     * AnAccount.setAccountType("C"); AnAccount.setCurrency("HKD"); XMLEncoder x = new XMLEncoder(false);
     * x.createDocument(); x.insertBuySecOrderNode(ARequest); x.print(); IQLogWriter.debug(x.outputStr); } catch
     * (ParserConfigurationException e) { } catch (UnsupportedEncodingException e) { } catch (IOException e) { }
     * IQLogWriter.error(); } // main(String[])
     */
}