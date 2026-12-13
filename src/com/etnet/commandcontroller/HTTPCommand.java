package com.etnet.commandcontroller;

import java.util.Map;

import com.etnet.network.http.HTTPConnectController;
import com.etnet.network.tcp.TCPConnectController;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.FieldStruct;
import com.etnet.ui.comm.Screen;

/**
 * @classname : HTTPCommand.java
 * @author : chris
 * @version :
 * @data : 2010-4-29
 */
public class HTTPCommand {
    HTTPConnectController httpConnectController;

    public void setHTTPConnectController(HTTPConnectController httpcConnectController) {
        this.httpConnectController = httpcConnectController;
    }

    /** Get top5 struct */
    public void sendGetData(String code, String field, Screen screen) {
        if (!TCPConnectController.login) {
            return;
        }

        String urlString = HTTPConnectController.TRANSSUMMARYURL;
        String postString = HTTPConnectController.CODE + code;
        postString = postString.substring(1);
        FieldStruct struct = httpConnectController.sendGetData(code, field, urlString, postString, true);
        QuoteStruct quoteStruct = new QuoteStruct(code);
        Map fieldValueMap = quoteStruct.getFieldValueMap();
        fieldValueMap.put(field, struct);
        quoteStruct.setFieldValueMap(fieldValueMap);
        QuoteQueue quoteQueue = new QuoteQueue();
        quoteQueue.addStruct(quoteStruct);
        screen.update(quoteQueue);
    }

    /** Get top20 struct */
    public void sendGetTop20Data(String code, String field, Screen screen) {
        if (!TCPConnectController.login) {
            return;
        }

        String urlString = HTTPConnectController.TRANSSUMMARYURL;
        String postString = HTTPConnectController.CODE + code + HTTPConnectController.LIMITof20;
        postString = postString.substring(1);
        FieldStruct struct = httpConnectController.sendGetData(code, field, urlString, postString, true);
        QuoteStruct quoteStruct = new QuoteStruct(code);
        Map fieldValueMap = quoteStruct.getFieldValueMap();
        fieldValueMap.put(field, struct);
        quoteStruct.setFieldValueMap(fieldValueMap);
        QuoteQueue quoteQueue = new QuoteQueue();
        quoteQueue.addStruct(quoteStruct);
        screen.update(quoteQueue);
    }

}
