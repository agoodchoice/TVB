package com.etnet.storage.structformatter.httpformatter;

import java.util.ArrayList;

import com.etnet.storage.struct.fieldstruct.brokerstruct.RegionStruct;
import com.etnet.storage.structformatter.Formatter;

/**
 * @classname : RegionFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-3-11
 */
public class RegionFormatter implements Formatter {
    private static RegionFormatter regionFormatter;

    public static RegionFormatter getInstance() {
        if (regionFormatter == null) {
            regionFormatter = new RegionFormatter();
        }
        return regionFormatter;
    }

    private RegionFormatter() {

    }

    public Object formatData(String code, String field, Object value) {
        ArrayList<String> list = (ArrayList<String>) value;
        RegionStruct regionStruct = new RegionStruct();
        for (int i = 0; i < list.size(); i++) {
            String string = list.get(i);
            String[] values = string.split(",");
            for (int j = 0; j < values.length; j++) {
                regionStruct.add(Double.valueOf(values[j]));
            }
        }
        return regionStruct;
    }

    public String getField() {
        return null;
    }

}
