package com.etnet.storage.structformatter.httpformatter;

import java.util.ArrayList;

import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeStkQueueStruct;
import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeStkStruct;
import com.etnet.storage.structformatter.Formatter;

/**
 * @classname : SpeStoFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-3-11
 */
public class SpeStkFormatter implements Formatter {

    private static SpeStkFormatter speStoFormatter;

    public static SpeStkFormatter getInstance() {
        if (speStoFormatter == null) {
            speStoFormatter = new SpeStkFormatter();
        }
        return speStoFormatter;
    }

    private SpeStkFormatter() {

    }

    public Object formatData(String code, String field, Object value) {
        ArrayList<String> list = (ArrayList<String>) value;
        SpeStkQueueStruct speStkQueueStruct = new SpeStkQueueStruct();
        for (int i = 0; i < list.size(); i++) {
            SpeStkStruct speStkStruct = new SpeStkStruct();
            String speString = list.get(i);
            String[] values = speString.split(",");
            String brokerCode = values[0];
            speStkStruct.setBrokerCode(brokerCode);
            Double turnover = Double.valueOf(values[1]);
            speStkStruct.setTurnover(turnover);
            Long volume = Long.valueOf(values[2]);
            speStkStruct.setVolume(volume);
            Long sellVolume = Long.valueOf(values[3]);
            speStkStruct.setSellVolume(sellVolume);
            Long buyVolume = Long.valueOf(values[4]);
            speStkStruct.setBuyVolume(buyVolume);
            Double sellTurnover = Double.valueOf(values[5]);
            speStkStruct.setSellTurnover(sellTurnover);
            Double buyTurnover = Double.valueOf(values[6]);
            speStkStruct.setBuyTurnover(buyTurnover);
            Long differVolume = Long.valueOf(values[7]);
            speStkStruct.setDifferVolume(differVolume);
            Double differTurnover = Double.valueOf(values[8]);
            speStkStruct.setDifferTurnover(differTurnover);
            Double priceAverage = Double.valueOf(values[9]);
            speStkStruct.setAverage(priceAverage);
            speStkQueueStruct.add(speStkStruct);
        }
        return speStkQueueStruct;
    }

    public String getField() {
        return null;
    }

}
