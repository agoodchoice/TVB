package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.TurnoverWarrStruct;
import com.etnet.utilities.NumberFormatter;

/**
 * @classname : TurnoverWarrFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-1-26
 */
public class TurnoverWarrFormatter extends FieldFormatter {

    private static TurnoverWarrFormatter turnoverWarrFormatter;

    public static TurnoverWarrFormatter getInstance() {
        if (turnoverWarrFormatter == null) {
            turnoverWarrFormatter = new TurnoverWarrFormatter();
        }
        return turnoverWarrFormatter;
    }

    private TurnoverWarrFormatter() {

    }

    public String getField() {
        return field;
    }

    IQStorageController iqStorageController;

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public Object formatList(List value) {
        return null;
    }

    public Object formatString(String value) {
        String string = value;
        String[] values = string.split("\\|");
        TurnoverWarrStruct turnoverWarrStruct = new TurnoverWarrStruct();
        if (values.length == 2 && !values[0].equals("") && !values[0].equals(" ") && !values[1].equals("")
                && !values[1].equals(" ")) {
            // String callString = values[1] + ".99";
            // String putString = values[0] + ".88";
            // Long call = 0l;
            // Long put = 0l;
            //            
            // try {
            // call = Long.parseLong(callString);
            // put = Long.parseLong(putString);
            // } catch (NumberFormatException e) {
            // if (callString.contains(".") || putString.contains(".")) {
            // call = Long.parseLong(callString.split("\\.")[0]);
            // put = Long.parseLong(putString.split("\\.")[0]);
            // }
            // }

            Long call = LongFormatter.formatLong4ZeroReturn(values[1]);
            Long put = LongFormatter.formatLong4ZeroReturn(values[0]);

            Long total = call + put;
            turnoverWarrStruct.setCallTurnover(call);
            turnoverWarrStruct.setPutTurnover(put);
            turnoverWarrStruct.setAllTurnover(total);
            double callPer = 0;
            double putPer = 0;
            if (total != 0) {
                callPer = (double) call / (double) total;
                putPer = (double) put / (double) total;
            }
            double callF = NumberFormatter.format(callPer);
            double putF = NumberFormatter.format(putPer);
            turnoverWarrStruct.setCallPercent(callF);
            turnoverWarrStruct.setPutPercent(putF);
        }
        iqStorageController.getIQStorage(code).getFieldValueMap().put(field, turnoverWarrStruct);
        return turnoverWarrStruct;
    }

}
