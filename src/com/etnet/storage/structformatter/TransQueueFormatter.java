package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.TransQueueStruct;
import com.etnet.storage.struct.fieldstruct.TransStruct;

/**
 * FieldID : 82 Latest Transaction
 * 
 * @classname : TransQueueFormatter.java
 * @author : Chris
 * @version :
 * @date : 2009-12-7
 */

public class TransQueueFormatter extends FieldFormatter {

    IQStorageController iqStorageController;
    private static TransQueueFormatter transQueueFormatter;

    public static TransQueueFormatter getInstance() {
        if (transQueueFormatter == null) {
            transQueueFormatter = new TransQueueFormatter();
        }
        return transQueueFormatter;
    }

    private TransQueueFormatter() {

    }

    /**
     * 82S1 : 171.1|5500| |B|10:16|292#171.1|300| |B|10:16|293#171.1|300| |B|10:16|293#171.2|1000|
     * |A|10:17|299#171.2|1000| |A|10:17|299#171.2|1800| |A|10:17|300#171.2|1800| |A|10:17|300#171.2|400|
     * |A|10:17|301#171.2|400| |A|10:17|301#171.1|300|X|-|10:17|302#171.1|300|X|-|10:17|302#171.2|300|
     * |A|10:18|306#171.2|400| |A|10:18|307#171.2|300| |A|10:18|306#171.2|400| |A|10:18|307
     */
    public String getField() {
        return field;
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public Object formatList(List value) {
        return null;
    }

    public Object formatString(String value) {
        String string = value;
        String[] values = string.split("#");

        TransQueueStruct transQueueStruct = (TransQueueStruct) iqStorageController.getIQStorage(code)
                .getFieldValueMap().get(field);
        if (transQueueStruct == null) {
            transQueueStruct = new TransQueueStruct();
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, transQueueStruct);
        }
        TransStruct lastItemStruct = transQueueStruct.getLastQueueItem();
        TransQueueStruct queue = new TransQueueStruct();
        for (int i = 0; i < values.length; i++) {
            String data = values[i];
            String[] datas = data.split("\\|");
            if (datas.length == 6) {
                TransStruct transStruct = new TransStruct();
                if (datas[0] != null && !datas[0].equals("")) {
                    transStruct.setPrice(Double.parseDouble(datas[0]));
                }
                if (datas[1] != null && !datas[1].equals("")) {
                    transStruct.setVolume(Long.parseLong(datas[1]));
                }
                if (datas[2] != null) {
                    transStruct.setTransType(datas[2]);
                }
                if (datas[3] != null && !datas[3].equals("")) {
                    transStruct.setBidAskFlag(datas[3]);
                }
                if (datas[4] != null && !datas[4].equals("")) {
                    transStruct.setTime(datas[4]);
                }
                if (datas[5] != null && !datas[5].equals("")) {
                    transStruct.setTransNo(datas[5]);
                }
                queue.add(transStruct);

                if (lastItemStruct == null
                        || Integer.parseInt(lastItemStruct.getTransNo()) < Integer.parseInt(datas[5]))
                    transQueueStruct.add(transStruct);
            }
        }
        return queue;
    }

}
