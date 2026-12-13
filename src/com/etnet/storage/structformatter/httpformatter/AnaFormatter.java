package com.etnet.storage.structformatter.httpformatter;

import java.util.ArrayList;
import java.util.List;

import com.etnet.storage.struct.fieldstruct.brokerstruct.AnaQueueStruct;
import com.etnet.storage.struct.fieldstruct.brokerstruct.AnaStruct;
import com.etnet.storage.structformatter.Formatter;

/**
 * @classname : AnaFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-3-11
 */
public class AnaFormatter implements Formatter {
    private static AnaFormatter anaFormatter;

    public static AnaFormatter getInstance() {
        if (anaFormatter == null) {
            anaFormatter = new AnaFormatter();
        }
        return anaFormatter;
    }

    private AnaFormatter() {

    }

    public Object formatData(String code, String field, Object value) {
        ArrayList<String> list = (ArrayList<String>) value;
        AnaQueueStruct anaQueueStruct = new AnaQueueStruct();
        for (int i = 1; i < list.size(); i++) {
            AnaStruct anaStruct = new AnaStruct();
            String anaString = list.get(i);
            String values[] = anaString.split(",");
            String indCode = values[0];
            anaStruct.setIndCode(indCode);
            Double fundInflow = Double.valueOf(values[1]);
            anaStruct.setFundInflow(fundInflow);
            Double turnover = Double.valueOf(values[2]);
            anaStruct.setTurnover(turnover);
            String date = values[3];
            anaStruct.setDate(date);
            List<Double> regions = new ArrayList<Double>();
            for (int j = 0; j < 6; j++) {
                regions.add(Double.valueOf(values[j + 4]));
            }
            if (values.length >= 11) {

                anaStruct.setAverage(Double.valueOf(values[10]));
            }
            anaStruct.setRegion(regions);
            anaQueueStruct.add(anaStruct);
        }
        anaQueueStruct.setIndustryCount(list.size() - 1);
        return anaQueueStruct;
    }

    public String getField() {
        return null;
    }
}
