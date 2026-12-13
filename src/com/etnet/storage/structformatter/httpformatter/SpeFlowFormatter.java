package com.etnet.storage.structformatter.httpformatter;

import java.util.ArrayList;

import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeFlowQueueStruct;
import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeFlowStruct;
import com.etnet.storage.structformatter.Formatter;

/**
 * @classname : SpeFlowFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-3-11
 */
public class SpeFlowFormatter implements Formatter {
    private static SpeFlowFormatter speFlowFormatter;

    public static SpeFlowFormatter getInstance() {
        if (speFlowFormatter == null) {
            speFlowFormatter = new SpeFlowFormatter();
        }
        return speFlowFormatter;
    }

    private SpeFlowFormatter() {

    }

    public Object formatData(String code, String field, Object value) {
        ArrayList<String> list = (ArrayList<String>) value;
        SpeFlowQueueStruct speFlowQueueStruct = new SpeFlowQueueStruct();
        for (int i = 0; i < list.size(); i++) {
            String string = list.get(i);
            String[] values = string.split(",");
            if (Double.valueOf(values[1]) > 0) {
                SpeFlowStruct speFlowStruct = new SpeFlowStruct();
                String scode = values[0];
                speFlowStruct.setCode(scode);
                Double flow = Double.valueOf(values[1]);
                speFlowStruct.setFlow(flow);
                Double turnover = Double.valueOf(values[2]);
                speFlowStruct.setTurnover(turnover);
                Long volume = Long.valueOf(values[3]);
                speFlowStruct.setVolume(volume);
                Double average = Double.valueOf(values[4]);
                speFlowStruct.setAverage(average);
                Double volumeRate = Double.valueOf(values[5]);
                speFlowStruct.setVolumeRate(volumeRate);
                Double turnoverRate = Double.valueOf(values[6]);
                speFlowStruct.setTurnoverRate(turnoverRate);
                speFlowQueueStruct.add(speFlowStruct);
            }
        }
        return speFlowQueueStruct;
    }

    public String getField() {
        return null;
    }
}
