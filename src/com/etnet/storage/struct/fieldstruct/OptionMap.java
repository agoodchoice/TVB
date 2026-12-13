package com.etnet.storage.struct.fieldstruct;

import java.util.Map;
import java.util.TreeMap;

/**
 * @classname : OptionStruct.java
 * @author : chris
 * @version :
 * @data : 2010-5-6
 */
public class OptionMap implements FieldStruct {

    private Map<Double, OptionStruct> optionMap = new TreeMap<Double, OptionStruct>();

    public Map<Double, OptionStruct> getMap() {
        return this.optionMap;
    }

    public OptionStruct getStruct(Double price) {
        return optionMap.get(price);
    }

    public void updateMap(Double price, OptionStruct update) {
        OptionStruct struct = optionMap.get(price);
        if (struct == null) {
            struct = new OptionStruct();
            optionMap.put(price, struct);
        }
        String put = update.getPutValue();
        String call = update.getCallValue();
        if (put != null && !put.equals("")) {
            struct.setPutValue(put);
        }
        if (call != null && !call.equals("")) {
            struct.setCallValue(call);
        }
    }

    public void addToMap(Double price, OptionStruct optionStruct) {
        optionMap.put(price, optionStruct);
    }

    public void setOptionMap(Map<Double, OptionStruct> optionMap) {
        this.optionMap = optionMap;
    }
}
