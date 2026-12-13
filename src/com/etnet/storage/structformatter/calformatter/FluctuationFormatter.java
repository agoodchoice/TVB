package com.etnet.storage.structformatter.calformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.FluctuationStruct;
import com.etnet.storage.structformatter.FieldFormatter;
import com.etnet.ui.ResManager;

public class FluctuationFormatter extends FieldFormatter {

    private static FluctuationFormatter fluctFormatter;
    private IQStorageController iqStorageController;

    private FluctuationFormatter() {
    }

    public static FluctuationFormatter getInstanc() {
        if (fluctFormatter == null) {
            fluctFormatter = new FluctuationFormatter();
        }
        return fluctFormatter;
    }

    public String getField() {
        return null;
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public Object formatList(List<String> value) {
        return null;
    }

    public Object formatString(String value) {
        if ((value == null) || (value.trim().equals(""))) {
            return null;
        }

        FluctuationStruct flucStruct = (FluctuationStruct) iqStorageController.getIQStorage(this.code)
                .getFieldValueMap().get(field);
        if (flucStruct == null) {
            flucStruct = new FluctuationStruct();
            iqStorageController.getIQStorage(code).getFieldValueMap().put(field, flucStruct);
        }

        if (dataField.equals(ResManager.getFieldID("high"))) {
            Double dayHigh = Double.valueOf(value);
            flucStruct.setDayHigh(dayHigh);

        } else if (dataField.equals(ResManager.getFieldID("low"))) {
            Double dayLow = Double.valueOf(value);
            flucStruct.setDayLow(dayLow);
        } else if (dataField.equals(ResManager.getFieldID("close"))) {
            Double prevousClose = Double.valueOf(value);
            flucStruct.setPrevousClose(prevousClose);
        }

        flucStruct.calculateFluctuation();
        // return flucStruct.getFluctuation();
        return flucStruct;
    }
}
