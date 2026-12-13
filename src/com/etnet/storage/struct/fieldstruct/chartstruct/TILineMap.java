package com.etnet.storage.struct.fieldstruct.chartstruct;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.etnet.storage.struct.fieldstruct.chartstruct.tilinestruct.TiPointStruct;

/**
 * It records the key : date, value : each data for the date
 * 
 * @classname : TILineMap.java
 * @author : chris
 * @version :
 * @data : 2010-5-13
 */

public class TILineMap {

    /** key : date */
    private Map<String, TiPointStruct> tiLineMap = new TreeMap<String, TiPointStruct>();

    public Map<String, TiPointStruct> getTiLineMap() {
        return tiLineMap;
    }

    public void setTiLineMap(Map<String, TiPointStruct> tiLineMap) {
        this.tiLineMap = tiLineMap;
    }

    TILineMap copy() {

        TILineMap newTILineMap = new TILineMap();

        Set dataSet = this.tiLineMap.keySet();
        Iterator dateIt = dataSet.iterator();

        while (dateIt.hasNext()) {
            String date = (String) dateIt.next();
            TiPointStruct value = this.tiLineMap.get(date);

            if (value != null) {
                value = value.copy();
            }

            newTILineMap.getTiLineMap().put(date, value);
        }

        return newTILineMap;
    }
}
