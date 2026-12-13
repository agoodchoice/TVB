package com.etnet.commandcontroller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import com.etnet.client.IQClient;
import com.etnet.network.Sender;
import com.etnet.network.http.HTTPConnectController.ReqTypeOfChart;
import com.etnet.network.tcp.TCPConnectController;
import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.NetdataStatusFieldStruct;
import com.etnet.ui.comm.Screen;

/**
 * Used to send quote commands
 * 
 * @classname : QuoteCommand.java
 * @author : Chris
 * @version :
 * @date : 2009-12-16
 */

public class QuoteCommand {

    Map<String, Map> codeFieldScreenMap;

    TCPConnectController tcpConnectController;

    private static IQStorageController iqStorageController;

    /** The map is for recording the current requested special fieldID */
    Map<String, Map<String, List<String>>> curReqCodeSpecialFieldMap;

    public static long invokedTimes = 0;

    /*
     * public Map<String, Map> getCodeFieldScreenMap() { return codeFieldScreenMap; }
     */

    // Added by Rocky in V7.41 to fix bug ID=11613
    public static boolean isDataInCache(String code, String fid) {
        boolean isDataAlreadyInStorage = false;
        if (iqStorageController != null) {
            QuoteStruct storage = iqStorageController.getIQStorage(code);
            if (storage != null) {
                Map<String, Object> storageMap = storage.getFieldValueMap();
                if (storageMap != null) {
                    Object fieldValue = storageMap.get(fid);
                    if (fieldValue != null) {
                        isDataAlreadyInStorage = true;

                        if ((fid.startsWith("I") || fid.startsWith("CI_"))
                                && (fieldValue instanceof NetdataStatusFieldStruct)) {
                            NetdataStatusFieldStruct netDataStatus = (NetdataStatusFieldStruct) fieldValue;
                            if (!netDataStatus.isBothHttpTcpDataReady()) {
                                isDataAlreadyInStorage = false;
                            }
                        }
                    }
                }
            }
        }

        return isDataAlreadyInStorage;
    }

    protected Map getStorageUnit(String code) {
        QuoteStruct storage = null;
        storage = iqStorageController.getIQStorage(code);
        return storage.getFieldValueMap();
    }

    /**
     * When reconnect, it will get "CI_" fieldIDs from codeFieldScreenMap, and re-send them to Chart HTTP Server
     * CI means Chart Interval. 
     */
    public void handleHttpChartReconnect(final List<String> codes, final Set<String> fields, final Screen screen){
    	
    	final ChartCommand chartCommand = CommandController.getInstance().getChartCommand();
    	
    	IQClient.print_reconn_HTTPChart("screen=" + screen.getClass().getSimpleName() + "\t fields=" +fields
				+"\t codes=" + codes);
		
    	for(final String code : codes){
    		for(final String fid : fields){
    			final ReqTypeOfChart reqTypeOfChart = CommandController.getChartType(code);


    			if(fid != null && fid.lastIndexOf("CI_") == 0){
                    Thread t = new Thread(new Runnable() {
                        public void run() {
                        	
                        	IQClient.print_reconn_HTTPChart("--In handelHttpChartReconnect()...code="+ code +"\t fid="+ 
                        			fid +"\t reqTypeOfChart=" + reqTypeOfChart 
                        			+"\t screen=" + screen.getClass().getSimpleName());
                        	
                        	chartCommand.sendGetData(code, fid, screen, reqTypeOfChart);
                        }
                    });
                    t.start();
    			}	
 
    		}
    	}
    }
    
    public synchronized void reSubscribeCode() {
        // Iterator iterator = codeFieldScreenMap.entrySet().iterator();
        // for (int i = 0; iterator.hasNext(); i++) {
        // Entry entry = (Entry) iterator.next();
        // String code = (String) entry.getKey();
        // Map fieldScreenMap = (Map) entry.getValue();
        // Set<String> keySet = fieldScreenMap.keySet();
        // if (keySet != null && keySet.size() != 0) {
        // Vector<String> fields = new Vector();
        // fields.addAll(keySet);
        // Vector<String> codes = new Vector<String>();
        // codes.add(code);
        // tcpConnectController.getTCPSender().sendAddQuoteCommand(Sender.REQID_QUOTE, codes,
        // reformToRealFieldID(fields, true), null,
        // Sender.COMMAND_ADD_BOTH);
        // }
        // }

        if (codeFieldScreenMap != null && codeFieldScreenMap.size() != 0) {
            Iterator iterator = codeFieldScreenMap.entrySet().iterator();
            Map<Screen, Map<String, Set<String>>> screenCodeFieldMap = new HashMap<Screen, Map<String, Set<String>>>();
            /** orgnize the map for resend data */
            for (int i = 0; iterator.hasNext(); i++) {
                Entry entry = (Entry) iterator.next();
                String code = (String) entry.getKey();
                Map fieldScreenMap = (Map) entry.getValue();
                if (fieldScreenMap != null && fieldScreenMap.size() != 0) {
                    Iterator iterator2 = fieldScreenMap.entrySet().iterator();
                    for (int j = 0; iterator2.hasNext(); j++) {
                        Entry fieldScreenEntry = (Entry) iterator2.next();
                        String field = (String) fieldScreenEntry.getKey();
                        List<Screen> screenList = (List<Screen>) fieldScreenMap.get(field);
                        if (screenList != null && screenList.size() != 0) {
                            for (int m = 0; m < screenList.size(); m++) {
                                Screen screen = screenList.get(m);
                                if (screen instanceof DataLoadScreen) {
                                    if (DataLoadScreen.loadComplete) {
                                        continue;
                                    }
                                }
                                Map<String, Set<String>> codeFieldMap = screenCodeFieldMap.get(screen);
                                if (codeFieldMap == null) {
                                    codeFieldMap = new HashMap<String, Set<String>>();
                                    screenCodeFieldMap.put(screen, codeFieldMap);
                                }
                                Set<String> fieldSet = codeFieldMap.get(code);
                                if (fieldSet == null) {
                                    fieldSet = new HashSet<String>();
                                    codeFieldMap.put(code, fieldSet);
                                }
                                fieldSet.add(field);
                            }
                        }

                    }
                }
            }
            /***/
            Iterator sendIterator = screenCodeFieldMap.entrySet().iterator();
            for (int i = 0; sendIterator.hasNext(); i++) {
                Entry entry = (Entry) sendIterator.next();
                Screen screen = (Screen) entry.getKey();
                Map<String, Set<String>> codeFieldMap = (Map<String, Set<String>>) entry.getValue();
                if (codeFieldMap != null && codeFieldMap.size() != 0) {
                    Iterator codeIterator = codeFieldMap.entrySet().iterator();
                    for (int j = 0; codeIterator.hasNext(); j++) {
                        Entry codeFieldEntry = (Entry) codeIterator.next();
                        String code = (String) codeFieldEntry.getKey();
                        Set<String> fields = (HashSet<String>) codeFieldEntry.getValue();
                        if (fields != null && fields.size() != 0) {
                            List<String> codes = new ArrayList<String>();
                            codes.add(code);
                            

                            
                            // System.err.println("************codes=" + codes +"\t fields=" + fields + "\t screen=" + screen);
							
                            //Step 01:  To Send the TCP connect
                            tcpConnectController.getTCPSender()
                                    .sendAddQuoteCommand_Reconnect(
                                                                   Sender.REQID_QUOTE,
                                                                   codes,
                                                                   reformToRealFieldID(new ArrayList<String>(fields),
                                                                                       false), screen,
                                                                   Sender.COMMAND_ADD_BOTH);
																   
                            //Step 02:  To Send the Http Chart connect, if the currecnt includes Chart fid.
                            handleHttpChartReconnect(codes, fields, screen);
                        }
                    }
                }
            }
        }
    }

    public synchronized void setCodeFieldScreenMap(Map<String, Map> codeFieldScreenMap) {
        this.codeFieldScreenMap = codeFieldScreenMap;
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public void setTCPConnectController(TCPConnectController tcpConnectController) {
        this.tcpConnectController = tcpConnectController;
    }

    public void setCurReqCodeSpecialFieldMap(Map curReqCodeSpecialFieldMap) {
        this.curReqCodeSpecialFieldMap = curReqCodeSpecialFieldMap;
    }

    protected synchronized void UpdateCurReqSpecialFieldMap(String action, List<String> codes, List<String> orgFieldIDs) {
        for (int i = 0; i < codes.size(); i++) {
            UpdateCurReqSpecialFieldMap(action, codes.get(i), orgFieldIDs);
        }
    }

    public synchronized void Print_Real_Mock_FID_mapping(String code) {
        Map<String, List<String>> reqSpecialFieldMap = curReqCodeSpecialFieldMap.get(code);
        if (reqSpecialFieldMap == null)
            return;

        Set fidSet = reqSpecialFieldMap.keySet();
        Iterator fidIt = fidSet.iterator();
        while (fidIt.hasNext()) {
            String realField = (String) fidIt.next();
            List<String> mappingList = reqSpecialFieldMap.get(realField);

            IQClient.print("curReqCodeSpecialFieldMap :\t" + code + "," + realField + ", " + mappingList);
        }

    }

    protected synchronized void UpdateCurReqSpecialFieldMap(String action, String code, List<String> orgFieldIDs) {
        Map<String, List<String>> reqSpecialFieldMap = curReqCodeSpecialFieldMap.get(code);
        for (int i = 0; i < orgFieldIDs.size(); i++) {
            String fieldID = orgFieldIDs.get(i);
            String[] realFields;
            String realField = null;
            if (IQClient.specialFieldMap.containsKey(fieldID)) {
                realFields = IQClient.specialFieldMap.get(fieldID);
                if (reqSpecialFieldMap == null) {
                    reqSpecialFieldMap = Collections.synchronizedMap(new HashMap());
                    curReqCodeSpecialFieldMap.put(code, reqSpecialFieldMap);
                }
                for (int j = 0; j < realFields.length; j++) {
                    realField = realFields[j];
                    if (action.endsWith("add")) {
                        if (code.equalsIgnoreCase("HSI.201010") && realField.equalsIgnoreCase("34")) {
                            IQClient.print("UpdateCurReqSpecialFieldMap.Add.Before code=" + code + "\trealField="
                                    + realField);
                            IQClient.printFID_Log();
                        }

                        List<String> mappingList = reqSpecialFieldMap.get(realField);
                        if (mappingList == null || mappingList.size() == 0) {
                            mappingList = new Vector<String>();
                            reqSpecialFieldMap.put(realField, mappingList);
                        }

                        if (mappingList.contains(fieldID) == false) {
                            mappingList.add(fieldID);
                        }

                        if (code.equalsIgnoreCase("HSI.201010") && realField.equalsIgnoreCase("34")) {

                            IQClient.print("UpdateCurReqSpecialFieldMap.Add.After code=" + code + "\trealField="
                                    + realField);
                            IQClient.printFID_Log();
                        }

                    } else if (action.endsWith("remove")) {
                        if (code.equalsIgnoreCase("HSI.201010") && realField.equalsIgnoreCase("34")) {
                            IQClient.print("UpdateCurReqSpecialFieldMap.Remove.Before code=" + code + "\trealField="
                                    + realField);
                            IQClient.printFID_Log();
                        }

                        List<String> mappingList = reqSpecialFieldMap.get(realField);
                        if (mappingList != null) {

                            mappingList.remove(fieldID);
                            if (mappingList.size() == 0) {
                                reqSpecialFieldMap.remove(realField);
                            }
                        }

                        if (code.equalsIgnoreCase("HSI.201010") && realField.equalsIgnoreCase("34")) {
                            IQClient.print("UpdateCurReqSpecialFieldMap.Remove.Before code=" + code + "\trealField="
                                    + realField);
                            IQClient.printFID_Log();
                        }

                    }
                }
            }
        }
        if (reqSpecialFieldMap != null && reqSpecialFieldMap.size() == 0) {
            curReqCodeSpecialFieldMap.remove(code);
        }
    }

    /**
     * @param orgFieldIDs
     *            : special fields like 34S1
     */
    protected synchronized Vector<String> reformToRealFieldID(List<String> orgFieldIDs, boolean filterNameID) {
        Vector<String> realFieldIDs = new Vector();
        for (int i = 0; i < orgFieldIDs.size(); i++) {
            if (filterNameID
                    && (orgFieldIDs.get(i).equals("2") || orgFieldIDs.get(i).equals("3") || orgFieldIDs.get(i)
                            .equals("4"))) {
                continue;
            }
            String[] realFields = IQClient.specialFieldMap.get(orgFieldIDs.get(i));
            if (realFields == null) {
                realFieldIDs.add(orgFieldIDs.get(i));
            } else {
                for (int j = 0; j < realFields.length; j++) {
                    if (realFieldIDs.contains(realFields[j]) == false)
                        realFieldIDs.add(realFields[j]);
                }
            }

        }
        return realFieldIDs;
    }

    /**
     * It will do 2 things in the method. 1 If the field can be found in the codeFieldScreenMap, update from storage 2
     * else, send add command to SS
     */
    public synchronized void subscribeCode(List<String> codes, List<String> newFields, Screen screen, String commandType) {

        String screenName = screen.getClass().getName();
        int index = screenName.lastIndexOf(".");
        screenName = screenName.substring(index + 1, screenName.length());

        if (newFields == null || newFields.size() == 0) {
            return;
        }

        // Added by Chris for reconnection. This code is added first for HV2
        // Avoid to put the request into codeFieldScreenMap, so that when reconnection, no need to send request of
        // dataLoading
        // Only Both/BC request is need to store into codeFieldScreen Map
        if (commandType.equals(Sender.COMMAND_ADD_SNAPSHOT)) {
            tcpConnectController.getTCPSender().sendAddQuoteCommand(Sender.REQID_QUOTE, codes,
                                                                    reformToRealFieldID(newFields, false), screen,
                                                                    commandType);
            return;
        }
        // end of adding by Chris for reconnection
        /**
         * The code which only has this new screen as an activeScreen. If the code is a normal code, it will use the
         * newFields to send command
         */
        Vector<String> normalCodes = new Vector();

        /**
         * The code which is active in other screens If the code is an abnormal code, it will organize the fields to be
         * added
         */
        // Vector<String> abNormalCode;
        // UpdateCurReqSpecialFieldMap("add", codes, newFields);
        /** The fields need to register in special field request map */
        Vector<String> regSpecialFields = new Vector();

        /** The fields to be added for the abNormalCode */
        Vector<String> tempFields = new Vector();

        if (codes.contains("HSI.201010")) {
            invokedTimes++;
            IQClient.print("SubscribeCode.Before -->HSI.201010" + "," + newFields + ", " + screenName);
            com.etnet.client.IQClient.printFID_Log();
            // Print_Real_Mock_FID_mapping("HSI.201010");
        }

        for (int i = 0; i < codes.size(); i++) {
            String code = codes.get(i);

            /** A map key-value: fields-screens */
            Map<String, Vector<Screen>> fieldScreenMap = codeFieldScreenMap.get(code);
            /** Abnormal code */
            QuoteStruct updateFromSto = new QuoteStruct(codes.get(i));
            /** The fields to be added for the abNormalCode */
            Vector<String> fieldTobeAdded = new Vector();
            if (fieldScreenMap == null) {
                fieldScreenMap = new HashMap();
                ((ConcurrentHashMap) codeFieldScreenMap).putIfAbsent(code, fieldScreenMap);
            }
            /** Separates the code is normal or abnormal */
            if (fieldScreenMap.size() == 0) {
                /** Normal code */
                // normalCodes.addElement(codes.get(i));
                for (int j = 0; j < newFields.size(); j++) {
                    String field = newFields.get(j);
                    fieldTobeAdded.addElement(field);
                    regSpecialFields.addElement(field);
                    Vector<Screen> screens = new Vector();
                    screens.addElement(screen);
                    fieldScreenMap.put(field, screens);
                    // if(code.equalsIgnoreCase("HSI.201010"))
                    // com.etnet.client.IQClient.printFID_Log();
                }
            } else {
                /** Map<String, FieldStruct> */
                Map<String, Object> storageMap = getStorageUnit(code);
                for (int j = 0; j < newFields.size(); j++) {
                    String field = newFields.get(j);
                    Vector<Screen> screens;
                    screens = fieldScreenMap.get(field);
                    if (screens == null) {
                        /** Field cant be found in the codeScreenMap */
                        screens = new Vector();
                        fieldTobeAdded.addElement(field);
                        regSpecialFields.addElement(field);
                    } else {
                        /**
                         * Field can be found in the codeScreenMap, means other screen has this fieldID ,and will get
                         * data from storage too
                         */
                        if (screens.size() != 0) {
                            /**
                             * If can find , get data from storage and put in the updateFromSto
                             */
                            Object fieldValue = storageMap.get(field);
                            boolean isDataAlreadyInStorage = QuoteCommand.isDataInCache(code, field);
                            if (isDataAlreadyInStorage) {
                                updateFromSto.put(field, fieldValue);
                            } else {
                                fieldTobeAdded.addElement(field);
                            }
                        }
                    }
                    if (screens.contains(screen) == false) {
                        screens.addElement(screen);
                    }
                    fieldScreenMap.put(field, screens);
                }
            }
            UpdateCurReqSpecialFieldMap("add", code, regSpecialFields);
            regSpecialFields.clear();
            /*
             * check whether some data found in storage, if yes, sent request individually
             */
            if ((tempFields.size() == 0 && fieldTobeAdded.size() > 0)
                    || (tempFields.size() > 0 && fieldTobeAdded.equals(tempFields))) {
                normalCodes.addElement(code);
            } else {
                if (tempFields.size() > 0) {
                    /** not all fields request from SS */
                    tcpConnectController.getTCPSender().sendAddQuoteCommand(Sender.REQID_QUOTE, normalCodes,
                                                                            reformToRealFieldID(tempFields, false),
                                                                            screen, commandType);

                    normalCodes.clear();
                    if (fieldTobeAdded.size() > 0)
                        normalCodes.addElement(code);
                }
            }
            tempFields = fieldTobeAdded;
            if (updateFromSto.size() != 0) {
                QuoteQueue quoteQueue = new QuoteQueue();
                quoteQueue.addStruct(updateFromSto);
                screen.update(quoteQueue);
            }
        }
        if (normalCodes.size() != 0) {
            tcpConnectController.getTCPSender().sendAddQuoteCommand(Sender.REQID_QUOTE, normalCodes,
                                                                    reformToRealFieldID(tempFields, false), screen,
                                                                    commandType);

        }

        if (codes.contains("HSI.201010")) {
            IQClient.print("subscribeCode.After HSI.201010" + "," + newFields + ", " + screenName);
            com.etnet.client.IQClient.printFID_Log();
            // Print_Real_Mock_FID_mapping("HSI.201010");
        }
    }

    /**
     * Judge if the code and the field is only in the screen. If so, it will do 2 things in the method. 1 Remove the
     * field 2 else, send add command to SS
     */
    public synchronized void unSubscribeCode(List<String> codes, List<String> newFields, Screen screen) {

        if (codes.size() == 0 || newFields.size() == 0) {
            return;
        }

        /** The code which only has this screen as an activeScreen */
        Vector<String> normalCodes = new Vector();

        /** The code which is active in other screens */
        Vector<String> abNormalCode;

        // UpdateCurReqSpecialFieldMap("remove", codes, newFields);
        /** The fields need to unregister in special field request map */
        Vector<String> unregSpecialFields = new Vector();

        /** The fields to be added for the abNormalCode */
        Vector<String> tempFields = new Vector();

        String screenName = screen.getClass().getName();
        int index = screenName.lastIndexOf(".");
        screenName = screenName.substring(index + 1, screenName.length());

        if (codes.contains("HSI.201010")) {
            invokedTimes++;
            IQClient.print("UnSubscribeCode.Before  HSI.201010" + "," + newFields + ", " + screenName);
            com.etnet.client.IQClient.printFID_Log();
            // Print_Real_Mock_FID_mapping("HSI.201010");
        }

        for (int i = 0; i < codes.size(); i++) {

            /** The fields to be added for the abNormalCode */
            Vector<String> fieldTobeRemoved = new Vector();
            QuoteStruct storage = iqStorageController.getIQStorage(codes.get(i));
            Map storageFieldMap = storage.getFieldValueMap();
            /** A map key-value: fields-screens */
            Map<String, Vector<Screen>> fieldScreenMap;
            if (codeFieldScreenMap.get(codes.get(i)) != null) {

                String[] realFields;

                fieldScreenMap = codeFieldScreenMap.get(codes.get(i));

                Vector<Screen> screens = null;

                /**
                 * Remove the screen in the fieldScreenMap for the field to be removed If the amount of the screen for
                 * the field is 0, set the value = null
                 */
                for (int j = 0; j < newFields.size(); j++) {
                    String field = newFields.get(j);
                    screens = fieldScreenMap.get(field);
                    if (screens == null)
                        continue;
                    screens.removeElement(screen);

                    if (screens.size() == 0) {
                        unregSpecialFields.addElement(field);
                        /** check whether fields id link to special fields */
                        String[] specialFields = IQClient.inverseSpecialFieldMap.get(field);
                        if (specialFields == null) {
                            /** field id is not a composite of special field, check wether it is special fields */
                            realFields = IQClient.specialFieldMap.get(field);
                            if (realFields == null) {
                                /** if not, send unsubscribe */
                                fieldTobeRemoved.addElement(field);
                            } else {
                                /** check whether need to send remove to SS */
                                for (int idx = 0; idx < realFields.length; idx++) {
                                    screens = fieldScreenMap.get(realFields[idx]);
                                    if (screens == null) {
                                        specialFields = IQClient.inverseSpecialFieldMap.get(realFields[idx]);
                                        boolean bInused = false;
                                        for (int idx2 = 0; idx2 < specialFields.length; idx2++) {
                                            screens = fieldScreenMap.get(specialFields[idx2]);
                                            if (screens != null && screens.size() > 0) {
                                                bInused = true;
                                                break;
                                            }
                                        }
                                        if (bInused == false) {
                                            fieldTobeRemoved.addElement(realFields[idx]);
                                        }
                                    }
                                }
                            }
                        } else {
                            /** if yes, check whether special fields were in used */
                            boolean bInused = false;
                            for (int idx = 0; idx < specialFields.length; idx++) {
                                screens = fieldScreenMap.get(specialFields[idx]);
                                if (screens != null && screens.size() > 0) {
                                    bInused = true;
                                    break;
                                }
                            }
                            if (bInused == false) {
                                /** if not, send unsubscribe */
                                fieldTobeRemoved.addElement(field);
                            }
                        }
                        fieldScreenMap.remove(field);
                        /** Remove the data from storage for this field */
                        storageFieldMap.remove(field);
                    }
                    screens = null;
                }
                UpdateCurReqSpecialFieldMap("remove", codes.get(i), unregSpecialFields);
                unregSpecialFields.clear();

                /** After remove ,judge the code is normal one or abnormal one. */
                if ((tempFields.size() == 0 && fieldTobeRemoved.size() > 0)
                        || (tempFields.size() > 0 && fieldTobeRemoved.equals(tempFields))) {
                    normalCodes.addElement(codes.get(i));
                } else {

                    tcpConnectController.getTCPSender().sendRemoveQuoteCommand(normalCodes,
                                                                               reformToRealFieldID(tempFields, true),
                                                                               screen);
                    normalCodes.clear();
                    if (fieldTobeRemoved.size() > 0)
                        normalCodes.addElement(codes.get(i));
                }
                tempFields = fieldTobeRemoved;
            }// code not fount
        }

        if (normalCodes.size() != 0) {
            tcpConnectController.getTCPSender().sendRemoveQuoteCommand(normalCodes,
                                                                       reformToRealFieldID(tempFields, true), screen);
        }
        if (codes.contains("HSI.201010")) {
            IQClient.print("unSubscribeCode.After  HSI.201010" + "," + newFields + ", " + screenName);
            com.etnet.client.IQClient.printFID_Log();
            // Print_Real_Mock_FID_mapping("HSI.201010");
        }

    }
}
