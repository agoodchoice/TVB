package com.etnet.commandcontroller;

import java.util.List;
import java.util.Map;

import com.etnet.listener.ListenerController;
import com.etnet.network.http.HTTPConnectController;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.transstruct.TransFilter;
import com.etnet.storage.struct.fieldstruct.transstruct.TransQueue;
import com.etnet.storage.structformatter.TransFormatter;
import com.etnet.ui.comm.Screen;

/**
 * This command is to send trans command,and do filter works
 * 
 * @classname : TransCommand.java
 * @author : Chris
 * @version :
 * @date : 2009-12-16
 */

public class TransCommand {
    /** It's the transaction info got from http server */
    List<String> transList;

    HTTPConnectController httpConnectController;
    ListenerController listenerController;

    public void initTransQueue() {
        TransFormatter transFormatter = TransFormatter.getInstance();
        transFormatter.initTransQueue();
    }

    /** Send command to get transaction info from http server, and update the screen */
    public void sendGetData(String code, Screen screen) {
        // transList = httpConnectController.sendGetData(HTTPConnectController.TRANS,httpConnectController.TRANSURL +
        // code);
        String urlString = HTTPConnectController.TRANSURL;
        String postString = HTTPConnectController.CODE + code;
        postString = postString.substring(1);
        TransQueue transQueue = (TransQueue) httpConnectController.sendGetData(code, "82S2", urlString, postString,
                                                                               true);
        // TransFormatter transFormatter = TransFormatter.getInstance();
        // TransQueue transQueue = (TransQueue) transFormatter.formatList(transList, new TransFilter());

        QuoteStruct quoteStruct = new QuoteStruct(code);
        Map fieldValueMap = quoteStruct.getFieldValueMap();
        fieldValueMap.put("82S2", transQueue);
        quoteStruct.setFieldValueMap(fieldValueMap);

        // quoteStruct.isHttpData = true;
        listenerController.updateStorage(quoteStruct);
        QuoteQueue queue = new QuoteQueue();
        queue.setHttpData(true);
        queue.setSnapShot(false);
        queue.addStruct(quoteStruct);
        screen.update(queue);
        // listenerController.informQuote(quoteStruct);
    }

    /** Send filter to TransFommatter, get filtered transQueue to update screen */
    public void setFilter(TransFilter transFilter, Screen screen) {
        TransFormatter transFormatter = TransFormatter.getInstance();
        transFormatter.cleanFilteredSummary();
        TransQueue transQueue = (TransQueue) transFormatter.formatList(null, transFilter, true);
        String code = transFormatter.getCode();
        QuoteStruct quoteStruct = new QuoteStruct(code);
        Map fieldValueMap = quoteStruct.getFieldValueMap();
        fieldValueMap.put("82S2", transQueue);
        quoteStruct.setFieldValueMap(fieldValueMap);
        listenerController.updateStorage(quoteStruct);
        QuoteQueue queue = new QuoteQueue();
        queue.addStruct(quoteStruct);
        screen.update(queue);
        // listenerController.informQuote(quoteStruct);
    }

    public void setHTTPConnectController(HTTPConnectController httpConnectController) {
        this.httpConnectController = httpConnectController;
    }

    public void setListenerController(ListenerController listenerController) {
        this.listenerController = listenerController;
    }

}
