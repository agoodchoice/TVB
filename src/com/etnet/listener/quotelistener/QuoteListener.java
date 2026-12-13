package com.etnet.listener.quotelistener;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import java.util.Map.Entry;

import com.etnet.client.IQClient;
import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.comm.Screen;
import com.etnet.utilities.LogWriter;

/**
 * @classname : QuoteListener.java
 * @author : Chris
 * @version :
 * @date : 2009-12-29
 */

public class QuoteListener {

    private static QuoteListener quoteListener;
    /**
     * The map is set in CommandController codeFieldScreenMap : key code value fieldScreenMap fieldScreenMap : key
     * fields value Screens
     */
    Map<String, Map> codeFieldScreenMap;

    /** The map is for seperating 2 kinds of structs using the same fieldID */
    Map<String, List> fieldsMap;

    /** The map is to target the snapshot is for which screen to update */
    Map<String, Screen> seqScreenMap;

    IQStorageController iqStorageController;

    private QuoteListener() {

    }

    public static QuoteListener getInstance() {
        if (quoteListener == null)
            quoteListener = new QuoteListener();
        return quoteListener;
    }

    /** The data is from broadcast */
    public synchronized void inform(QuoteStruct struct) {
        String code = struct.getCode();

        Map<String, Vector> fieldScreenMap = codeFieldScreenMap.get(code);
        if (fieldScreenMap == null || fieldScreenMap.size() == 0) {
            // LogWriter.writeLog("ssssssssss");
            return;
        }
        /** Two steps */
        /**
         * 1 To construct the quoteStruct for each screen, saving in a map
         */
        Screen screen;
        QuoteStruct quoteStruct;
        Map<Screen, QuoteStruct> screenQuoteStructMap = new HashMap<Screen, QuoteStruct>(10);
        Vector<Screen> screensVector;

        Map fieldValueMap = struct.getFieldValueMap();
        Iterator iterator1 = fieldValueMap.entrySet().iterator();
        for (int i = 0; iterator1.hasNext(); i++) {
            Entry entry = (Entry) iterator1.next();
            String field = (String) entry.getKey();
            Object fieldValue = entry.getValue();

            if (fieldValue != null) {
                screensVector = fieldScreenMap.get(field);
                if (screensVector != null) {
                    for (int j = 0; j < screensVector.size(); j++) {
                        screen = screensVector.get(j);
                        quoteStruct = screenQuoteStructMap.get(screen);
                        if (quoteStruct == null) {
                            quoteStruct = new QuoteStruct(code);
                            screenQuoteStructMap.put(screen, quoteStruct);
                        }
                        Map map = quoteStruct.getFieldValueMap();
                        map.put(field, fieldValue);
                    }
                } else {
                    LogWriter.writeWarning("The field is not needed in IQ < code :" + code + ", + fieldID :" + field
                            + " >");
                }
            }
        }

        /**
         * 2 Get the screens and the QuoteStruct and update the screens
         */
        Iterator iterator = screenQuoteStructMap.entrySet().iterator();

        for (int m = 0; iterator.hasNext(); m++) {
            Entry entry = (Entry) iterator.next();
            Screen notifyScreen = (Screen) entry.getKey();
            QuoteStruct qStruct = (QuoteStruct) entry.getValue();

            QuoteQueue quoteQueue = new QuoteQueue();
            quoteQueue.addStruct(qStruct);
            quoteQueue.setSnapShot(false);

            if (qStruct.getCode().equals("HSI.201010")) {
                Set key = qStruct.getFieldValueMap().keySet();
                if (key.contains("34") || key.contains("82") || key.contains("I100") || key.contains("I101")
                        || key.contains("I5") || key.contains("I102")) {

                    String ouput = "code=" + code + "\t keyset=" + key;
                    String screenName = notifyScreen.getClass().getName();
                    if (screenName.indexOf("IndexBarScreen") >= 0) {
                        ouput += "\t IndexBar is updated now.";
                        IQClient.print_update(ouput);
                    }
                    if (screenName.indexOf("IQChartScreen") >= 0) {
                        ouput += "\t IQChartScreen is updated now.";
                        IQClient.print_update(ouput);
                    }
                }
            }

            notifyScreen.update(quoteQueue);
        }
    }

    /** The data is from snapshot */
    public void inform(String seqNo, QuoteQueue quoteQueue) {
        Screen screen = seqScreenMap.get(seqNo);
        if (screen != null) {
            seqScreenMap.remove(seqNo);
            screen.update(quoteQueue);
            // Map map = quoteQueue.getStruct(0).getFieldValueMap();
            // Iterator iterator = map.entrySet().iterator();
            // for(int i = 0; iterator.hasNext(); i ++){
            // System.out.println("FieldID: " + ((Entry)iterator.next()).getKey() + ", value : " +
            // ((Entry)iterator.next()).getValue());
            // }
        } else {
            if (screen != null)
                LogWriter.writeWarning("The snapshot is not needed in IQ < seqNo :" + seqNo + ", + screen :"
                        + screen.getClass().getSimpleName() + " >");
        }
    }

    /** To update storage */
    public void updateStorage(QuoteStruct quoteStruct) {
        String code = quoteStruct.getCode();
        QuoteStruct storage = iqStorageController.getIQStorage(code);
        Map fieldValueMap = quoteStruct.getFieldValueMap();
        Map storageMap = storage.getFieldValueMap();

        Iterator iterator = fieldValueMap.entrySet().iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            Entry entry = (Entry) iterator.next();
            String field = (String) entry.getKey();
            Object value = entry.getValue();
            storageMap.put(field, value);

        }

    }

    public void setCodeFieldScreenMap(Map codeFieldScreenMap) {
        this.codeFieldScreenMap = codeFieldScreenMap;
    }

    public Map<String, Map> getCodeFieldScreenMap() {
        return codeFieldScreenMap;
    }

    public Map<String, List> getFieldsMap() {
        return fieldsMap;
    }

    public void setFieldsMap(Map<String, List> fieldsMap) {
        this.fieldsMap = fieldsMap;
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public void setSeqScreenMap(Map seqScreenMap) {
        this.seqScreenMap = seqScreenMap;
    }

}
