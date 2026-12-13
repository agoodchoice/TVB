package com.etnet.ui.mainwindowbar.indexbar.bean;

import java.util.HashMap;
import java.util.Map;

import com.etnet.client.StaticConst;

public class FutureIndexInfo extends IndexInfo {

    public static Map<String, String> formatMethodMap = new HashMap<String, String>(IndexInfo.formatMethodMap);
    static {
        formatMethodMap.put(StaticConst.FIELDID_NOMINAL, "priceFormat,0");
        formatMethodMap.put(StaticConst.FIELDID_CHANGE, "priceFormatWithSign,0");
        formatMethodMap.put(StaticConst.FIELDID_VOLUME, "toLong");
    }

    public Map<String, String> getFormatMethodMap() {
        return formatMethodMap;
    }
}
