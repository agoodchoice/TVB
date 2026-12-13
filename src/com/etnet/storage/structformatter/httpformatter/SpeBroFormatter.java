package com.etnet.storage.structformatter.httpformatter;

import java.util.ArrayList;

import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeBroQueueStruct;
import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeBroStruct;
import com.etnet.storage.structformatter.Formatter;

/**
 * @classname : SpeBroFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-3-11
 */
public class SpeBroFormatter implements Formatter {

    private static SpeBroFormatter speBroFormatter;

    public static SpeBroFormatter getInstance() {
        if (speBroFormatter == null) {
            speBroFormatter = new SpeBroFormatter();
        }
        return speBroFormatter;
    }

    private SpeBroFormatter() {

    }

    public Object formatData(String code, String field, Object value) {
        ArrayList<String> list = (ArrayList<String>) value;
        SpeBroQueueStruct speBroQueueStruct = new SpeBroQueueStruct();
        for (int i = 0; i < list.size(); i++) {

            SpeBroStruct speBroStruct = new SpeBroStruct();
            String speString = list.get(i);
            String[] values = speString.split(",");

            if (values.length >= 12) {
                String stockCode = values[0];
                speBroStruct.setStockCode(stockCode);
                Double turnover = Double.valueOf(values[1]);
                speBroStruct.setTurnover(turnover);
                Long volume = Long.valueOf(values[2]);
                speBroStruct.setVolume(volume);
                Long sellVolume = Long.valueOf(values[3]);
                speBroStruct.setSellVolume(sellVolume);
                Long buyVolume = Long.valueOf(values[4]);
                speBroStruct.setBuyVolume(buyVolume);
                Double sellTurnover = Double.valueOf(values[5]);
                speBroStruct.setSellTurnover(sellTurnover);
                Double buyTurnover = Double.valueOf(values[6]);
                speBroStruct.setBuyTurnover(buyTurnover);
                Long differVolume = Long.valueOf(values[7]);
                speBroStruct.setDifferVolume(differVolume);
                Double differTurnover = Double.valueOf(values[8]);
                speBroStruct.setDifferTurnover(differTurnover);
                Double averagePrice = Double.valueOf(values[9]);
                speBroStruct.setAverage(averagePrice);

                speBroStruct.setType(values[11]); // Added by Rocky
            }

            speBroQueueStruct.add(speBroStruct);
        }
        return speBroQueueStruct;
    }

    public String getField() {
        return null;
    }
}
