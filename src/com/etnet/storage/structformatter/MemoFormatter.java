package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.FieldInfoList;
import com.etnet.storage.struct.fieldstruct.FieldInfoStruct;
import com.etnet.storage.struct.fieldstruct.MemoStruct;

/**
 * @classname : MemoFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-3-29
 */
public class MemoFormatter extends FieldFormatter {

    private static MemoFormatter memoFormatter;

    private MemoFormatter() {

    }

    public static MemoFormatter getInstance() {
        if (memoFormatter == null) {
            memoFormatter = new MemoFormatter();
        }
        return memoFormatter;
    }

    public Object formatData(String code, String field, Object value) {
        if (value == null)
            return null;
        FieldInfoList list = (FieldInfoList) value;
        FieldInfoStruct struct = list.getStruct(0);
        String string = struct.getValue();
        if (string.trim().equals("")) {
            return null;
        }
        String[] values = string.split("\\|");
        MemoStruct memoStruct = new MemoStruct();
        memoStruct.setMemo(values);
        iqStorageController.getIQStorage(code).getFieldValueMap().put(field, memoStruct);
        return memoStruct;
    }

    public String getField() {
        return null;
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
        // TODO Auto-generated method stub
        return null;
    }

}
