package com.etnet.storage.struct.fieldstruct.brokerstruct;

import java.util.Vector;

import com.etnet.storage.struct.fieldstruct.FieldStruct;

/**
 * @classname : AnalysisQueue.java
 * @author : chris
 * @version :
 * @data : 2010-3-11
 */
public class AnaQueueStruct implements FieldStruct {
    public Vector<AnaStruct> anaQueue = new Vector<AnaStruct>();
    private int indNumber = 0;

    public void add(AnaStruct anaStruct) {
        anaQueue.add(anaStruct);
    }

    public Vector<AnaStruct> getAnaQueueStruct() {
        return anaQueue;
    }

    public void setIndustryCount(int indNumber) {
        this.indNumber = indNumber;
    }

    public int getIndustryCount() {
        return this.indNumber;
    }
}
