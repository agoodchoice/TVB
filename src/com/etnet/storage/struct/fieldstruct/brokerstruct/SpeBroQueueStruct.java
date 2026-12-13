package com.etnet.storage.struct.fieldstruct.brokerstruct;

import java.util.Vector;

import com.etnet.storage.struct.fieldstruct.FieldStruct;

/**
 * @classname : SpeBrokerQueueStruct.java
 * @author : chris
 * @version :
 * @data : 2010-3-11
 */
public class SpeBroQueueStruct implements FieldStruct {
    public Vector<SpeBroStruct> sepBrokerQueue = new Vector<SpeBroStruct>();

    public void add(SpeBroStruct speBrokerStruct) {
        sepBrokerQueue.add(speBrokerStruct);
    }

    public Vector<SpeBroStruct> getSpeBrokerQueueStruct() {
        return sepBrokerQueue;
    }
}
