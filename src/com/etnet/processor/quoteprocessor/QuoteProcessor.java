package com.etnet.processor.quoteprocessor;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import com.etnet.client.IQClient;
import com.etnet.listener.ListenerController;
import com.etnet.processor.Processor;
import com.etnet.storage.StructFormatter;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.FieldInfoList;
import com.etnet.storage.struct.fieldstruct.FieldInfoStruct;
import com.etnet.utilities.StringUtil;

/**
 * It's an instance of Processor. It will process the quotedata with reqID = 1
 * 
 * @classname : QuoteProcessor.java
 * @author : Chris
 * @version :
 * @date : 2009-11-15
 */

public class QuoteProcessor extends Processor {

    Map<String, List<String>> fieldMapping;
    ListenerController listenerController;

    public void process(Vector<String> struct) {
        // TODO Auto-generated method stub
        readHeader(struct);
        if (struct.size() <= 1)
            return;
        /** The fieldIDs */
        String fieldIDs = (String) struct.get(1);
        Vector<String> a_FieldIDs = readLine(fieldIDs);
        QuoteQueue quoteQueue = new QuoteQueue();

        /**
         * Process other lines to get data for each fieldValues 1,4,5,6,7,8,9\n 4,WHARF
         * HOLDINGS,40.1050,39.2690,36.4766,,41.5000\n 5,HSBC HOLDINGS,88.4650,87.5200,83.9533,,92.6500\n
         */
        for (int i = 2; i < struct.size(); i++) {
            String fieldValues = (String) struct.get(i);
            String[] a_FieldValues;
            try {
                // a_FieldValues = CSVParse.getLineContentVector(fieldValues);
                // String code = a_FieldValues.get(codeTarget);
                // QuoteStruct quoteStruct = construct(code, a_FieldIDs, a_FieldValues);

                a_FieldValues = StringUtil.buildCsvArray(fieldValues);
                String code = a_FieldValues[codeTarget];

                String shortCode = "";
                if (code.length() > 11 && code.indexOf(".") != -1 && code.indexOf("_") != -1) {
                    shortCode = code.substring(0, code.indexOf("_") + 1);
                } else {
                    shortCode = code;
                }
                // System.out.println("a_FieldIDs : " + a_FieldIDs.size() + ", a_FieldValues :" + a_FieldValues.length);
                boolean isSnapshot = false;
                if (seqNo == null || seqNo.equals("")) {
                    isSnapshot = false;
                } else {
                    isSnapshot = true;
                }
                QuoteStruct quoteStruct = construct(shortCode, a_FieldIDs, a_FieldValues, isSnapshot);

                /** Format the struct so that the screen can use it */
                StructFormatter structFormatter = StructFormatter.getInstance();
                // for (int m = 0; m < a_FieldValues.length; m++) {
                // if (a_FieldIDs.get(m).equals(ResManager.getFieldID("close")))
                // System.out.println("Code : " + code + ",Field " + a_FieldIDs.get(m) + " value:"
                // + a_FieldValues[m]);
                // }
                structFormatter.formatStruct(code, quoteStruct);
                // Iterator<String> iterator= quoteStruct.getFieldValueMap().keySet().iterator();
                // if(quoteStruct.getFieldValueMap().keySet().contains("52O1")){
                //
                // for(int w = 0; iterator.hasNext(); w ++){
                // System.out.print(iterator.next() + ",");
                // }

                // }
                // listenerController.updateStorage(quoteStruct);
                // listenerController.updateTIStorage(code, a_FieldIDs, a_FieldValues);

                if (seqNo == null || seqNo.equals("")) {// bc
                    listenerController.informQuote(quoteStruct);
                } else {// ss
                    quoteQueue.addStruct(quoteStruct);
                }

            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } catch (Exception e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }

        if (quoteQueue.size() != 0) {
            quoteQueue.setSnapShot(true);
            listenerController.informQuote(seqNo, quoteQueue);

        }

    }

    // /** Construct the quoteStruct from 2 lists(fieldIDs, fieldValues) */
    // public QuoteStruct construct(String code, Vector<String> fieldIDs, Vector<String> fieldValues) {
    // fieldMapping = listenerController.getFieldMapping();
    //
    // QuoteStruct quoteStruct = new QuoteStruct(code);
    // Map<String, Object> fieldValueMap = quoteStruct.getFieldValueMap();
    // Set<String> set = fieldMapping.keySet();
    //
    // for (int i = 0; i < fieldIDs.size(); i++) {
    // if (set.contains(fieldIDs.get(i))) {
    // List<String> fieldList = fieldMapping.get(fieldIDs.get(i));
    // if (fieldList.size() != 0) {
    // for (int j = 0; j < fieldList.size(); j++) {
    // fieldValueMap.put(fieldList.get(j), fieldValues.get(i));
    // }
    // }
    // } else {
    // fieldValueMap.put(fieldIDs.get(i), fieldValues.get(i));
    // }
    // }
    // return quoteStruct;
    // }

    // I100=34,I100=38
    public synchronized QuoteStruct construct(String code, Vector<String> fieldIDs, String[] fieldValues,
            boolean isSnapshot) {
        Map<String, List<String>> fieldMapping = listenerController.getFieldMapping(code);// 34=I100;38=I100

        QuoteStruct quoteStruct = new QuoteStruct(code);
        Map<String, Object> fieldValueMap = quoteStruct.getFieldValueMap();
        // Set<String> set = fieldMapping.keySet();

        for (int i = 0; i < fieldIDs.size(); i++) {
            String field = fieldIDs.get(i);// 34,38 --> 34
            FieldInfoStruct fieldInfoStruct = new FieldInfoStruct(field);
            String value = fieldValues[i];
            fieldInfoStruct.setValue(value);
            fieldInfoStruct.setSnapshot(isSnapshot);
            if (fieldMapping != null && fieldMapping.containsKey(field)) {
                // The case have unrealfield
                // 34, I100
                // 36, I100
                List<String> fieldList = fieldMapping.get(field);

                if (fieldList != null && fieldList.size() != 0) {
                    // fieldValueMap.remove(field);
                    for (int j = 0; j < fieldList.size(); j++) {
                        FieldInfoList arrayList = (FieldInfoList) fieldValueMap.get(fieldList.get(j));

                        // if (field.equalsIgnoreCase("161") || field.equalsIgnoreCase("82")) {
                        // System.out.println("code=" + code + "\t field=" + field + "\t---> fieldList=" + fieldList
                        // + "\t Value=" + fieldValues[i] + "\t isSnapshot=" + isSnapshot);
                        // }

                        if (arrayList == null) {
                            arrayList = new FieldInfoList();
                        }
                        arrayList.add(fieldInfoStruct);
                        try {
                            fieldValueMap.put(fieldList.get(j), arrayList);
                        } catch (java.lang.ArrayIndexOutOfBoundsException e) {
                            // System.err.println("QuoteProcessor exception");
                        }
                    }
                }
            } else {
                // The case is realfield
                FieldInfoList arrayList = new FieldInfoList();
                arrayList.add(fieldInfoStruct);
                fieldValueMap.put(fieldIDs.get(i), arrayList);
            }
        }

        if (code.equalsIgnoreCase("HSI.201010")) {// to print fieldValueMap
            Set<String> fidSet = fieldValueMap.keySet();
            IQClient.print_update("In QuoteStruct \t code=" + code + " \t QuoteStruct.keyset =" + fidSet);

            IQClient.print_update("In QuoteStruct \t code=" + code + "FID =" + fieldIDs);
            // Iterator fidIt = fidSet.iterator();
            // while (fidIt.hasNext()) {
            // String fid = (String) fidIt.next();
            // if(fid.equalsIgnoreCase("34")){
            //
            // }
            // }
        }

        return quoteStruct;
    }

    public void setListenerController(ListenerController listenerController) {
        this.listenerController = listenerController;
    }

}
