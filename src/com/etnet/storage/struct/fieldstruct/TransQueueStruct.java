package com.etnet.storage.struct.fieldstruct;

import java.util.Vector;

/**
 * It's used in SingleQuateScreen. FieldID: 82S1
 * 
 * @classname : TransQueueStruct.java
 * @author : Chris
 * @version :
 * @date : 2009-12-7
 */

public class TransQueueStruct implements FieldStruct {
    private Integer limitedNo = 20;
    Vector<TransStruct> transQueue = new Vector<TransStruct>();

    public void add(TransStruct transStruct) {

        if (transQueue.size() < 20) {
            transQueue.add(transStruct);
        } else {
            transQueue.remove(0);
            transQueue.add(transStruct);
        }
    }

    public TransStruct getLastQueueItem() {
        if (transQueue.size() <= 0) {
            return null;
        } else {
            return transQueue.lastElement();
        }
    }

    public Vector<TransStruct> getTransQueueStruct() {
        return transQueue;
    }

    public void setLimitedNo(Integer limitedNo) {
        this.limitedNo = limitedNo;
    }

    public int size() {
        return transQueue.size();
    }
}
