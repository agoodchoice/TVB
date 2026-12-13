package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.FieldInfoList;
import com.etnet.storage.struct.fieldstruct.FieldInfoStruct;
import com.etnet.storage.struct.fieldstruct.OptionMap;
import com.etnet.storage.struct.fieldstruct.OptionStruct;

/**
 * @classname : OptionFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-5-6
 */
public class OptionFormatter extends FieldFormatter {
    private IQStorageController iqStorageController;
    private static OptionFormatter optionFormatter;
    boolean isSnapshot;

    private OptionFormatter() {

    }

    public static OptionFormatter getInstance() {
        if (optionFormatter == null) {
            optionFormatter = new OptionFormatter();
        }
        return optionFormatter;
    }

    public Object formatData(String code, String field, Object value) {
        Object struct = null;
        this.field = field;
        this.code = code;
        if (value == null)
            return null;
        FieldInfoList valueList = (FieldInfoList) value;
        List<FieldInfoStruct> list = valueList.getList();
        for (int i = 0; i < list.size(); i++) {
            FieldInfoStruct valueStruct = list.get(i);
            String string = valueStruct.getValue();
            this.dataField = valueStruct.getField();
            isSnapshot = valueStruct.isSnapshot();
            if (!string.trim().equals("")) {
                struct = formatString(string);
            }
        }
        return struct;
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
        if (string.trim().equals("")) {
            return null;
        }
        String shortCode = "";
        if (code.length() > 14 && code.indexOf(".") != -1 && code.indexOf("_") != -1) {
            shortCode = code.substring(0, code.indexOf("_") + 1);
        } else
            shortCode = code;
        OptionMap optionMap = (OptionMap) iqStorageController.getIQStorage(shortCode).getFieldValueMap().get(field);
        OptionMap map = new OptionMap();
        if (optionMap == null) {
            optionMap = new OptionMap();
            iqStorageController.getIQStorage(shortCode).getFieldValueMap().put(field, optionMap);
        }

        if (isSnapshot) {
            String[] datas = string.split("\\$");
            for (int i = 0; i < datas.length; i++) {
                String data = datas[i];
                String target = data.substring(0, 1);
                String realData = data.substring(1, data.length());
                String[] realDatas = realData.split(":");
                Double strike = Double.valueOf(realDatas[0]);
                OptionStruct optionStruct = optionMap.getStruct(strike);
                OptionStruct option = new OptionStruct();
                if (optionStruct == null) {
                    optionStruct = new OptionStruct();
                    optionMap.addToMap(strike, optionStruct);
                }
                String realV = null;
                if (realDatas.length == 2) {
                    realV = realDatas[1];
                    if (target.equals("C")) {
                        optionStruct.setCallValue(realV);
                        option.setCallValue(realV);
                    } else if (target.equals("P")) {
                        optionStruct.setPutValue(realV);
                        option.setPutValue(realV);
                    }
                    map.updateMap(strike, option);
                }
            }
        } else {
            if (value == null) {
                return null;
            }
            String fieldString = (String) string;
            String[] strickInfo = code.split("_");
            String target = strickInfo[1].substring(0, 1);
            String strike = strickInfo[1].substring(1, strickInfo[1].length());
            Double strikeD = Double.valueOf(strike);
            OptionStruct optionStruct = optionMap.getStruct(strikeD);
            if (optionStruct == null) {
                optionStruct = new OptionStruct();
                optionMap.addToMap(strikeD, optionStruct);
            }
            OptionStruct option = new OptionStruct();
            if (target.equals("C")) {
                optionStruct.setCallValue(fieldString);
                option.setCallValue(fieldString);
            } else if (target.equals("P")) {
                optionStruct.setPutValue(fieldString);
                option.setPutValue(fieldString);
            }

            map.updateMap(strikeD, option);

        }
        return map;
    }

}
