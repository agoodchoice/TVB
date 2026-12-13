package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.TurnoverCBBCStruct;
import com.etnet.utilities.NumberFormatter;

/**
 * @classname : TurnoverCBBCFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-1-26
 */
public class TurnoverCBBCFormatter extends FieldFormatter {
    private static TurnoverCBBCFormatter turnoverCBBCFormatter;

    public static TurnoverCBBCFormatter getInstance() {
        if (turnoverCBBCFormatter == null) {
            turnoverCBBCFormatter = new TurnoverCBBCFormatter();
        }
        return turnoverCBBCFormatter;
    }

    String field;

    private TurnoverCBBCFormatter() {

    }

    public String getField() {
        return field;
    }

    IQStorageController iqStorageController;

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    @Override
    public Object formatList(List value) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Object formatString(String value) {
        this.field = field;
        if (value == null)
            return null;
        String string = value;
        if (string.trim().equals("")) {
            return null;
        }
        String[] values = string.split("\\|");
        TurnoverCBBCStruct turnoverCBBCStruct = new TurnoverCBBCStruct();
        if (values.length == 2 && !values[0].equals("") && !values[0].equals(" ") && !values[1].equals("")
                && !values[1].equals(" ")) {

            // Long call = Long.parseLong(values[1]);
            // Long put = Long.parseLong(values[0]);

            Long call = LongFormatter.formatLong4ZeroReturn(values[1]);
            Long put = LongFormatter.formatLong4ZeroReturn(values[0]);

            Long total = call + put;
            turnoverCBBCStruct.setBullTurnover(call);
            turnoverCBBCStruct.setBearTurnover(put);
            turnoverCBBCStruct.setAllTurnover(total);
            double callPer = 0;
            double putPer = 0;
            if (total != 0) {
                callPer = (double) call / (double) total;
                putPer = (double) put / (double) total;
            }
            double callF = NumberFormatter.format(callPer);
            double putF = NumberFormatter.format(putPer);
            turnoverCBBCStruct.setBullPercent(callF);
            turnoverCBBCStruct.setBearPercent(putF);

        }
        iqStorageController.getIQStorage(code).getFieldValueMap().put(field, turnoverCBBCStruct);
        return turnoverCBBCStruct;
    }
}
