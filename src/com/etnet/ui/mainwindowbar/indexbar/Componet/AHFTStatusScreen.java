package com.etnet.ui.mainwindowbar.indexbar.Componet;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;

/**
 * 2013-Apr-27 Created by Rocky
 **/

public abstract class AHFTStatusScreen extends Screen {

    String code = null;
    private static int Ahfttatus = 0; // 0 ---> T maket; 1 ---> T+1 market
    // private static CommandController commandController = null;

    List<String> fields;
    {
        fields = new ArrayList<String>(1);
        fields.add(ResManager.getFieldID("AHFTMktStatus"));
    }

    public static synchronized boolean isAhftStatus() {
        return AHFTStatusScreen.Ahfttatus == 1;
    }

    public void active(String code) {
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
            // System.out.println("CODE:"+ struct.getCode());
            Map<String, Object> resultMap = struct.getFieldValueMap();
            Object value = resultMap.get(ResManager.getFieldID("AHFTMktStatus"));

            // System.err.println("AHFTStatusScreen.update:AhftStatus= " + value);
            if (value != null) {

                int AhftStatus = Integer.parseInt((String) value);

                if (AHFTStatusScreen.Ahfttatus != AhftStatus) {
                    AHFTStatusScreen.Ahfttatus = AhftStatus;
                }

                AHFTStatusChanged(AhftStatus);

            }
        } catch (Exception e) {
            System.out.println("IndexBarScreen - AHFTStatusScreenProvider update - e: " + e.getMessage());
        }

    }

    // public abstract void update(DataStruct dataStruct);
    abstract public void AHFTStatusChanged(int AHFTStatus);
}