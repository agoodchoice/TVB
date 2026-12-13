package com.etnet.network.tcp;

import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.network.Sender;
import com.etnet.ui.comm.Screen;
import com.etnet.utilities.LogWriter;
import com.etnet.utilities.WriteObject;

/**
 * It send commands to SS.
 * 
 * @classname : TCPReceiver.java
 * @author : Chris
 * @version :
 * @date : 2009-11-15
 */

public class TCPSender implements Sender {

    String len;
    String reqID;
    static int seqNo;

    WriteObject writeObject;
    OutputStream os;

    /**
     * The map is for updating snapshot data, And is a target for removing sortingcomannd
     */
    Map<String, Screen> seqScreenMap;

    /** The map is for recording the fieldID start with special field */
    // Map<String, List<String>> fieldMapping;
    public TCPSender(Socket tcpSocket) {
        seqScreenMap = Collections.synchronizedMap(new HashMap());
        // fieldMapping = Collections.synchronizedMap(new HashMap());
    }

    /** Test */
    public void sendTestCommand(String command, Screen screen) {

        seqScreenMap.put(command.split(",")[2], screen);
        command = command + '\n';
        try {
            os.write(command.getBytes());
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /** Send Login command */
    public void sendLoginCommand(String token) {
        len = LEN_NONE;
        reqID = REQID_LOGIN;
        writeHeader();
        writeObject.append(Sender.COMMAND_ADD_SNAPSHOT);
        writeObject.append(',');
        WriteObject writeObject1 = new WriteObject();
        writeObject1.append('\n');
        try {
            os.write(writeObject.toString().getBytes());
            os.write((token).getBytes("ISO-8859-1"));
            os.write(writeObject1.toString().getBytes());

        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    int sendAddQuoteCommand_InvokeCount = 0;

    public synchronized void sendAddQuoteCommand_Reconnect(String req, List<String> codes, List<String> fieldIDs,
            Screen screen, String commandType) {
        sendAddQuoteCommand_InvokeCount++;
        IQClient.print_reconn("calling sendAddQuoteCommand(): codes=" + codes + "\t fieldIDs=" + fieldIDs
                + "\t screen=" + screen.getClass().getSimpleName() + "\tcommandType=" + commandType + "\t req=" + req
                + "\t sendAddQuoteCommand_InvokeCount=" + sendAddQuoteCommand_InvokeCount);

        sendAddQuoteCommand(req, codes, fieldIDs, screen, commandType);
    }

    /**
     * len: reqID: seqNo: target:BC/SS/Both/Remove No of Codes: codes[]: No of Fields: Fields[]:
     */
    public synchronized void sendAddQuoteCommand(String req, List<String> codes, List<String> fieldIDs, Screen screen,
            String commandType) {
        if (codes == null || codes.size() == 0) {
            return;
        }
        if (!req.equals(Sender.REQID_NEWS)) {
            if (fieldIDs == null || fieldIDs.size() == 0) {
                return;
            }
        }
        try {
            os.flush();
        } catch (IOException e1) {
            // TODO Auto-generated catch block
            e1.printStackTrace();
        }
        len = LEN_NONE;
        reqID = req;
        writeHeader();

        // fieldIDs.add("81");
        // fieldIDs.add("82");
        // fieldIDs.add("83");
        // /**For testing*/
        // fieldIDs = new Vector<String>();
        // for(int i = 1; i < 103; i ++){
        // fieldIDs.add(String.valueOf(i));
        // }
        // fieldIDs = new Vector<String>();
        // fieldIDs.add(String.valueOf("93"));
        // fieldIDs.add(String.valueOf("103"));
        // fieldIDs.add(String.valueOf("104"));
        // fieldIDs.add(String.valueOf("105"));
        // codes = new Vector<String>();
        // codes.add("1398");
        // Added by Rocky for Chart Screen.
        // codes = convertToNewCodes(codes);
        // end of adding by Rocky for Chart Screen

        writeObject.append(commandType);
        writeObject.append(constructCodes(codes));
        if (fieldIDs != null && fieldIDs.size() != 0)
            writeObject.append(constructFields(fieldIDs, "add"));
        writeObject.append('\n');
        if (!commandType.equals(Sender.COMMAND_ADD_BROADCAST)) {
            seqScreenMap.put(String.valueOf(seqNo), screen);
        }
        try {
            os.write(writeObject.toString().getBytes());
            if (Parameters.isTest && screen != null){
                // if (writeObject.toString().contains("1") && screen != null) {
                String screenName = screen.getClass().getName();
                int index = screenName.lastIndexOf(".");
                screenName = screenName.substring(index + 1, screenName.length());

                IQClient.print("add : " + writeObject.toString() + "\t screen=" + screenName);
                com.etnet.client.IQClient.printFID_Log();
            }
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public synchronized void sendRemoveQuoteCommand(List<String> codes, List<String> fieldIDs, Screen screen) {
        if (codes == null || codes.size() == 0 || fieldIDs == null || fieldIDs.size() == 0) {
            return;
        }

        len = LEN_NONE;
        reqID = REQID_QUOTE;
        writeHeader(seqNo);

        writeObject.append(COMMAND_REMOVE);

        writeObject.append(constructCodes(codes));
        writeObject.append(constructFields(fieldIDs, "remove"));
        writeObject.append('\n');
        try {
            os.write(writeObject.toString().getBytes());
			// if (writeObject.toString().contains("CSI.000010") && screen != null) {
            if (writeObject.toString().contains("1398") && screen != null) {

                String screenName = screen.getClass().getName();
                int index = screenName.lastIndexOf(".");
                screenName = screenName.substring(index + 1, screenName.length());

                IQClient.print("remove : " + writeObject.toString() + "\t screen=" + screenName);
                com.etnet.client.IQClient.printFID_Log();
            }

        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public synchronized int sendAddSortCommand(String reqID, int seqNo, String commandType, String code,
            String sortFieldID, String order, int start, int recordNum, String sortOrder, String filters, Screen screen) {
        try {
            os.flush();
        } catch (IOException e1) {
            // TODO Auto-generated catch block
            e1.printStackTrace();
        }
        this.len = LEN_NONE;
        this.reqID = reqID;
        /** If need a new kind of sorting sorted by a different fieldID */
        if (seqNo == -1) {
            writeHeader();
            seqNo = this.seqNo;
            if (!commandType.equals(Sender.COMMAND_ADD_BROADCAST)) {
                seqScreenMap.put(String.valueOf(seqNo), screen);
            }
        }
        /** If is the same fieldID for sorting */
        else {
            writeHeader(seqNo);
        }
        writeObject.append(commandType);
        writeObject.append(sortFieldID);
        writeObject.append(code);
        writeObject.append(order);
        writeObject.append(start);
        writeObject.append(recordNum);
        writeObject.append(sortOrder);
        writeObject.append(filters);
        writeObject.append(',');
        writeObject.append('\n');
        try {
            os.write(writeObject.toString().getBytes("UTF-8"));
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return seqNo;
    }

    public synchronized int sendAddSortRecCommand(String reqID, int seqNo, String commandType, String code,
            String sortFieldID, String order, int start, int recordNum, String sortOrder, String filters, Screen screen) {
        try {
            os.flush();
        } catch (IOException e1) {
            // TODO Auto-generated catch block
            e1.printStackTrace();
        }
        this.len = LEN_NONE;
        this.reqID = reqID;
        writeHeader(seqNo);
        seqScreenMap.put(String.valueOf(seqNo), screen);

        writeObject.append(commandType);
        writeObject.append(sortFieldID);
        writeObject.append(code);
        writeObject.append(order);
        writeObject.append(start);
        writeObject.append(recordNum);
        writeObject.append(sortOrder);
        writeObject.append(filters);
        writeObject.append(',');
        writeObject.append('\n');
        try {
            os.write(writeObject.toString().getBytes("UTF-8"));
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return seqNo;
    }

    public synchronized void sendRemoveSortCommand(String reqID, int seqNo, String sortFieldIds, Screen screen) {
        try {
            os.flush();
        } catch (IOException e1) {
            // TODO Auto-generated catch block
            e1.printStackTrace();
        }
        len = LEN_NONE;
        this.reqID = reqID;
        writeHeader(seqNo);
        writeObject.append(COMMAND_REMOVE);
        writeObject.append(sortFieldIds);
        writeObject.append('\n');
        seqScreenMap.remove(String.valueOf(seqNo));
        try {
            os.write(writeObject.toString().getBytes());
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public synchronized int sendAddBrokerCommand(String type, List<String> brokers, String indCode, String total,
            Screen screen) {
        try {
            os.flush();
        } catch (IOException e1) {
            // TODO Auto-generated catch block
            e1.printStackTrace();
        }
        this.len = LEN_NONE;
        this.reqID = Sender.REQID_BROKER;
        writeHeader();
        seqScreenMap.put(String.valueOf(seqNo), screen);
        writeObject.append(COMMAND_ADD_BOTH);
        writeObject.append(type);
        String brokerCode = constructCodes(brokers);
        writeObject.append(brokerCode);
        writeObject.append(indCode);
        writeObject.append(total + "|" + total);
        writeObject.append('\n');
        try {
            os.write(writeObject.toString().getBytes());
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return seqNo;
    }

    public synchronized void sendRemoveBrokerCommand(int seqNo, String type, List<String> brokerCodes, boolean ifRemove) {
        try {
            os.flush();
        } catch (IOException e1) {
            // TODO Auto-generated catch block
            e1.printStackTrace();
        }
        len = LEN_NONE;
        this.reqID = Sender.REQID_BROKER;
        writeHeader(seqNo);
        writeObject.append(COMMAND_REMOVE);
        writeObject.append(type);
        String brokerCode = constructCodes(brokerCodes);
        writeObject.append(brokerCode);
        writeObject.append('\n');
        seqScreenMap.remove(String.valueOf(seqNo));
        try {
            os.write(writeObject.toString().getBytes());
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /** Construct the list to a CSV form */
    public String constructCodes(List v) {
        StringBuilder sb = new StringBuilder();
        if (v == null || v.size() == 0) {
            return null;
        }
        for (int i = 0; i < v.size(); i++) {
            String fieldID = (String) v.get(i);
            sb.append(fieldID);
            sb.append('|');
        }
        sb.deleteCharAt(sb.length() - 1);
        return sb.toString();
    }

    public String constructFields(List v, String target) {
        StringBuilder sb = new StringBuilder();
        if (v == null || v.size() == 0) {
            return null;
        }
        Set<String> set = new HashSet<String>();
        set.addAll(v);
        for (String fieldID : set) {
            sb.append(fieldID);
            sb.append('|');
        }
        // for (int i = 0; i < v.size(); i++) {
        // String fieldID = (String) v.get(i);
        // if (sb.indexOf(fieldID) == -1) {
        // sb.append(fieldID);
        // sb.append('|');
        // }
        // }
        sb.deleteCharAt(sb.length() - 1);
        return sb.toString();
    }

    public void writeHeader() {
        if (seqNo++ >= Integer.MAX_VALUE) {
            seqNo = 2;
        }
        writeObject = new WriteObject();
        writeObject.appendHeader(len);
        writeObject.append(reqID);
        writeObject.append(seqNo);
    }

    public void writeHeader(int seqNo) {
        writeObject = new WriteObject();
        writeObject.appendHeader(len);
        writeObject.append(reqID);
        writeObject.append(String.valueOf(seqNo));
    }

    public Map getSeqScreenMap() {
        return seqScreenMap;
    }

    /*
     * public Map getFieldMapping() { return fieldMapping; }
     */
    public void setTCPSocket(Socket tcpSocket) {
        try {
            os = tcpSocket.getOutputStream();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * Added by chris on 31-Aug-2010 for proxy login
     */
    public void connectProxyServer(String serverIP, int portNo, String logonKey) {

        String strEncode = com.etnet.utilities.Base64.encodeString(logonKey);
        String strConnect = new String("CONNECT " + serverIP + ":" + portNo
                + " HTTP/1.1\r\nProxy-Authorization: Basic " + strEncode + "\r\n\r\n");
        LogWriter.writeInfo("connect Proxy Server" + strConnect);

        IQClient
                .printProxyLogin("Send Proxy command to Proxy Server" + " serverIP=" + serverIP + "\t portNo=" + portNo);

        try {
            os.write(strConnect.getBytes());
            os.flush();
        } catch (Exception e) {
            System.err.println(strConnect);
        }
    }
}
