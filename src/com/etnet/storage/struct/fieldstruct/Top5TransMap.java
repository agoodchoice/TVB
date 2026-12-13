package com.etnet.storage.struct.fieldstruct;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @classname : Top5TransMap.java
 * @author : chris
 * @version :
 * @data : 2010-4-29
 */
public class Top5TransMap implements FieldStruct {

    Map<Double, Top5TransStruct> map = new LinkedHashMap<Double, Top5TransStruct>();

    public void addToMap(Double price, Top5TransStruct struct) {
        map.put(price, struct);
    }

    public Map<Double, Top5TransStruct> getMap() {
        return this.map;
    }

    public Top5TransStruct getStruct(Double price) {
        return this.map.get(price);
    }

    public int size() {
        return this.map.size();
    }
}
