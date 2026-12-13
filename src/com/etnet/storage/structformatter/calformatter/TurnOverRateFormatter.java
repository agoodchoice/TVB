package com.etnet.storage.structformatter.calformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.TurnOverRateStruct;
import com.etnet.storage.structformatter.FieldFormatter;

/**
 * @classname : LimitUpFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-5-7
 */
public class TurnOverRateFormatter extends FieldFormatter {

    private static TurnOverRateFormatter turnOverRateFormatter;
    private IQStorageController iqStorageController;

    private TurnOverRateFormatter() {
    }

    public static TurnOverRateFormatter getInstanc() {
        if (turnOverRateFormatter == null) {
            turnOverRateFormatter = new TurnOverRateFormatter();
        }
        return turnOverRateFormatter;
    }

    public String getField() {
        return null;
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public Object formatList(List value) {
        return null;
    }

    public Object formatString(String value) {
        String string = value;
        Long volumn = null;
        Double loatISC = null;
        Double turnOverRate = null;
        TurnOverRateStruct turnOverRateStruct = (TurnOverRateStruct) iqStorageController.getIQStorage(code)
                .getFieldValueMap().get(field);
        if (turnOverRateStruct == null) {
            turnOverRateStruct = new TurnOverRateStruct();
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, turnOverRateStruct);
        }
        if (dataField.equals("38")) {
            volumn = Long.valueOf(value);
            turnOverRateStruct.setVolumn(volumn);
        } else if (dataField.equals("324")) {
            loatISC = Double.valueOf(value);
            turnOverRateStruct.setLoatISC(loatISC);
        }
        volumn = turnOverRateStruct.getVolumn();
        loatISC = turnOverRateStruct.getLoatISC();
        if (volumn != null && loatISC != null && loatISC.intValue() != 0) {
            turnOverRate = volumn / loatISC;
            turnOverRateStruct.setTurnOverRate(turnOverRate);
            return turnOverRateStruct;
        }
        return null;
    }
}
