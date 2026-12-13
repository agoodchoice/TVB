package com.etnet.storage.struct.fieldstruct.brokerstruct;

import java.util.Vector;

import com.etnet.storage.struct.fieldstruct.FieldStruct;

/**
 * @classname : SpeCodeQueueStruct.java
 * @author : chris
 * @version :
 * @data : 2010-3-11
 */
public class SpeStkQueueStruct implements FieldStruct {
    public Vector<SpeStkStruct> speCodeQueue = new Vector<SpeStkStruct>();

    public void add(SpeStkStruct speCodeStruct) {
        speCodeQueue.add(speCodeStruct);
    }

    public Vector<SpeStkStruct> getSpeCodeQueueStruct() {
        return speCodeQueue;
    }
}
