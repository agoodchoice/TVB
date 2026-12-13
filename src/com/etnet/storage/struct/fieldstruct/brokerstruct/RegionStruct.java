package com.etnet.storage.struct.fieldstruct.brokerstruct;

import java.util.Vector;

import com.etnet.storage.struct.fieldstruct.FieldStruct;

/**
 * @classname : RegionStruct.java
 * @author : chris
 * @version :
 * @data : 2010-3-11
 */
public class RegionStruct implements FieldStruct {
    /** USA, EUR, CHI, HK, TW, OTH */
    Vector<Double> regionQueue = new Vector<Double>();

    public void add(Double region) {
        regionQueue.add(region);
    }

    public Vector<Double> getRegionStruct() {
        return regionQueue;
    }

}
