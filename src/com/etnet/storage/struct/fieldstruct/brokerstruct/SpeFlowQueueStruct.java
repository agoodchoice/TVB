package com.etnet.storage.struct.fieldstruct.brokerstruct;

import java.util.Vector;

import com.etnet.storage.struct.fieldstruct.FieldStruct;

/**
 * @classname : SepBroInflowQueueStruct.java
 * @author : chris
 * @version :
 * @data : 2010-3-11
 */
public class SpeFlowQueueStruct implements FieldStruct {
    public Vector<SpeFlowStruct> sepFlowQueue = new Vector<SpeFlowStruct>();

    public void add(SpeFlowStruct sepFlowStruct) {
        sepFlowQueue.add(sepFlowStruct);
    }

    public Vector<SpeFlowStruct> getSepFlowQueue() {
        return sepFlowQueue;
    }
}
