package com.etnet.storage.iqstorage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.etnet.storage.struct.QuoteStruct;

/**
 * It's a storage in memory, it will update by the data from SS.
 * 
 * @classname : IQStorage.java
 * @author : Chris
 * @version :
 * @date : 2009-11-15
 */

public class IQStorage {

    Map<String, QuoteStruct> codeStorageMap = new ConcurrentHashMap();

    public synchronized Map getMap() {
        return codeStorageMap;
    }

    public synchronized void put(String code, QuoteStruct quoteStruct) {
        codeStorageMap.put(code, quoteStruct);
    }

    public synchronized void resetMap() {
        codeStorageMap.clear();
    }
}
