package com.etnet.storage.structformatter.calformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.LimitUDStruct;
import com.etnet.storage.structformatter.FieldFormatter;
import com.etnet.ui.translog.Util;

/**
 * @classname : LimitDownFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-5-7
 */
public class LimitDownFormatter extends FieldFormatter {

    private static LimitDownFormatter limitDownFormatter;
    private IQStorageController iqStorageController;

    private LimitDownFormatter() {
    }

    public static LimitDownFormatter getInstanc() {
        if (limitDownFormatter == null) {
            limitDownFormatter = new LimitDownFormatter();
        }
        return limitDownFormatter;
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
        Double preClose = null;
        Double rate = null;
        Double limitDown = null;
        String remindType = null;

        LimitUDStruct limitUDStruct = (LimitUDStruct) iqStorageController.getIQStorage(code).getFieldValueMap()
                .get(field);
        if (limitUDStruct == null) {
            limitUDStruct = new LimitUDStruct();
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, limitUDStruct);
        }
        if (dataField.equals("315")) {
            remindType = value;
            limitUDStruct.setRemindType(remindType);
        } else if (dataField.equals("49")) {
            preClose = Double.valueOf(value);
            limitUDStruct.setPreClose(preClose);
        } else if (dataField.equals("118")) {
            rate = 1.0d - Double.valueOf(value) / 100d;
            limitUDStruct.setRate(rate);
        }
        preClose = limitUDStruct.getPreClose();
        rate = limitUDStruct.getRate();
        remindType = limitUDStruct.getRemindType();
        if (preClose != null && rate != null && !(remindType != null && remindType.equals("N"))) {
            limitDown = Util.highAccuracyMultiply(preClose, rate);
            limitUDStruct.setLimPrice(limitDown);
        }
        return limitUDStruct;
    }
}
