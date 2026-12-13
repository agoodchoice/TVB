package com.etnet.ui.mainwindowbar.newsbar.bean;

import java.util.HashMap;
import java.util.Map;

import com.etnet.client.StaticConst;
import com.etnet.ui.comm.BaseStockInfo;

public class StockInfo extends BaseStockInfo {

    public static Map<String, String> formatMethodMap = new HashMap<String, String>();

    static {
        formatMethodMap.put(StaticConst.FIELDID_CODE, "formatCode");
        formatMethodMap.put(StaticConst.FIELDID_NAMETCHI, null);
        formatMethodMap.put(StaticConst.FIELDID_NAMEENG, null);
        formatMethodMap.put(StaticConst.FIELDID_NAMESCHI, null);
        formatMethodMap.put(StaticConst.FIELDID_NOMINAL, "priceFormat,3");
        formatMethodMap.put(StaticConst.FIELDID_CHANGE, "priceFormatWithSign,3");
        formatMethodMap.put(StaticConst.FIELDID_PERCHANGE, "percentFormatWithSignEx,3");
    }

    public Map<String, String> getFormatMethodMap() {
        return formatMethodMap;
    }

    String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.setValue(StaticConst.FIELDID_NAMETCHI, name);
    }
}
