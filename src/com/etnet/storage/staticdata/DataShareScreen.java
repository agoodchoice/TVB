package com.etnet.storage.staticdata;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.FieldInfoList;
import com.etnet.storage.struct.fieldstruct.FieldInfoStruct;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.Refreshable;

/**
 * 2016-Feb-23 Created by Rocky
 **/

public class DataShareScreen extends Screen {

    String code = null;
    List<String> fields;
    List<Refreshable> refreshableObjs;

    public void active(String code, List<String> fields, List<Refreshable> refreshableObjs) {
        this.refreshableObjs = refreshableObjs;
        this.fields = fields;
        this.code = code;
        clearRequest();
        requestData();
    }

    public void active(String code, String field, Refreshable refreshableObj) {
        fields = new ArrayList<String>(1);
        fields.add(field);

        refreshableObjs = new ArrayList<Refreshable>(1);
        refreshableObjs.add(refreshableObj);

        this.code = code;
        clearRequest();
        requestData();
    }

    public void inactive() {
        clearRequest();
    }

    public void clearRequest() {
        // CommandController commandController = IndexBarScreen.this.getCommandController();
        if ((commandController == null) || (this.code == null) || (this.code.trim().length() == 0)) {
            return;
        }
        commandController.unSubscribeCode(this.code, fields, this);
    }

    public void requestData() {
        // CommandController commandController = IndexBarScreen.this.getCommandController();
        if ((commandController == null) || (this.code == null) || (this.code.trim().length() == 0)) {
            return;
        }

        commandController.subscribeCode(this.code, fields, this);
    }

    public synchronized void update(DataStruct dataStruct) {
        try {
            QuoteQueue queue = (QuoteQueue) dataStruct;

            QuoteStruct struct = queue.getStruct(0);

            Map<String, Object> resultMap = struct.getFieldValueMap();

            for (int i = 0; i < this.fields.size(); i++) {
                String fieldID = this.fields.get(i);
                Object value = resultMap.get(fieldID);

                if (value instanceof FieldInfoList) {
                    FieldInfoList list = (FieldInfoList) value;
                    FieldInfoStruct info = list.getStruct(0);
                    value = info.getValue();
                }

                if (value != null) {
                    Refreshable refreshableObj = this.refreshableObjs.get(i);
                    refreshableObj.refresh(fieldID, value, queue.isSnapShot());
                }
            }
        } catch (Exception e) {
            System.out.println("DataShareScreen update - e: " + e.getMessage());
        }

    }
}