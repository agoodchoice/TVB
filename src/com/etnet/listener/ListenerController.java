package com.etnet.listener;

import java.util.List;
import java.util.Map;
import java.util.Vector;

import com.etnet.listener.brokerlistener.BrokerListener;
import com.etnet.listener.newslistener.NewsListener;
import com.etnet.listener.quotelistener.QuoteListener;
import com.etnet.listener.sortlistener.SortListener;
import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.brokermonitorstruct.BrokerMonitorQueue;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.ui.comm.Screen;

/**
 * It controls to inform Listeners to update screens using the datastruct.
 * 
 * @classname : ListenerController.java
 * @author : Chris
 * @version :
 * @date : 2009-11-15
 */

public class ListenerController extends Listener {

    /** The map is to target real code and special code */
    Map<String, Map<String, List<String>>> codeFieldMapping;
    /** The map is for the type for each newsscreen */
    Map<String, List<Screen>> typeScreenMap;

    QuoteListener quoteListener;
    SortListener sortListener;
    BrokerListener brokerListener;
    NewsListener newsListener;

    public ListenerController() {
        initListeners();
    }

    public void initListeners() {
        quoteListener = QuoteListener.getInstance();
        sortListener = SortListener.getInstance();
        brokerListener = BrokerListener.getInstance();
        newsListener = NewsListener.getInstance();
    }

    /** The data is from broadcast */
    public synchronized void informQuote(QuoteStruct struct) {
        quoteListener.inform(struct);
    }

    /** The data is from snapshot */
    public void informQuote(String seqNo, QuoteQueue quoteQueue) {
        quoteListener.inform(seqNo, quoteQueue);
    }

    /** To update storage */
    public void updateStorage(QuoteStruct quoteStruct) {
        quoteListener.updateStorage(quoteStruct);
    }

    /** To update sort code list */
    public void informSort(String seqNo, List<String> codes, String listSize) {
        sortListener.inform(seqNo, codes, listSize);
    }

    /** To update broker monitor */
    public void informBroker(String seqNo, BrokerMonitorQueue brQueue) {
        brokerListener.informBroker(seqNo, brQueue);
    }

    /** To update news */
    public void informNews(NewsInfoList update) {
        newsListener.informNews(update);
    }

    public void setCodeFieldScreenMap(Map codeFieldScreenMap) {
        quoteListener.setCodeFieldScreenMap(codeFieldScreenMap);
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        quoteListener.setIQStorageController(iqStorageController);
    }

    public void setSeqScreenMap(Map seqScreenMap) {
        quoteListener.setSeqScreenMap(seqScreenMap);
        sortListener.setSeqScreenMap(seqScreenMap);
        brokerListener.setSeqScreenMap(seqScreenMap);
    }

    public synchronized void setCodeFieldMapping(Map<String, Map<String, List<String>>> codeFieldMapping) {
        this.codeFieldMapping = codeFieldMapping;
    }

    public synchronized Map<String, List<String>> getFieldMapping(String code) {
        return this.codeFieldMapping.get(code);
    }

    public void setTypeScreenMap(Map<String, List<Screen>> typeScreenMap) {
        this.typeScreenMap = typeScreenMap;
        newsListener.setTypeScreenMap(typeScreenMap);
    }

    public void updateTIStorage(String code, Vector<String> fields, Vector<String> fieldsValue) {
        // QuoteStruct storage = iqStorageController.getIQStorage(code);
        //
        // for(int i = 0; i < fields.size(); i ++){
        // Map map = storage.getFieldValueMap();
        // map.put(fields.get(i), fieldsValue.get(i));
        // }

    }

}
