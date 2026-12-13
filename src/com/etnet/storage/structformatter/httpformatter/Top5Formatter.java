package com.etnet.storage.structformatter.httpformatter;

import java.util.ArrayList;
import java.util.List;

import com.etnet.storage.struct.fieldstruct.Top5TransMap;
import com.etnet.storage.struct.fieldstruct.Top5TransStruct;
import com.etnet.storage.structformatter.Formatter;

/**
 * @classname : Top5Formatter.java
 * @author : chris
 * @version :
 * @data : 2010-4-29
 */
public class Top5Formatter implements Formatter {

    private static Top5Formatter top5Formatter;

    private Top5Formatter() {

    }

    public static Top5Formatter getInstance() {
        if (top5Formatter == null) {
            top5Formatter = new Top5Formatter();
        }
        return top5Formatter;
    }

    /** 2600,7.680,4086000,180000,0,0 2600,7.670,2392000,1724000,2000,0 */
    public Object formatData(String code, String field, Object value) {
        List<String> valueList = (ArrayList<String>) value;
        if (valueList == null || valueList.size() == 0)
            return null;
        Top5TransMap top5TransMap = new Top5TransMap();
        for (int i = 0; i < valueList.size(); i++) {
            Top5TransStruct struct = new Top5TransStruct();
            String data = valueList.get(i);
            String[] datas = data.split(",");
            String stock = datas[0];
            if (datas.length > 1) {

                Double price = Double.valueOf(datas[1]);
                Long autoVol = Long.valueOf(datas[2]);
                Long nAutoVol = Long.valueOf(datas[3]);
                struct.setAutoVolume(autoVol);
                struct.setNAutoVolume(nAutoVol);
                struct.setPrice(price);
                top5TransMap.addToMap(price, struct);
            }
        }
        return top5TransMap;
    }

    public String getField() {
        // TODO Auto-generated method stub
        return null;
    }

}
