package com.etnet.ui.portfolio.setup.been;

import java.util.HashMap;
import java.util.Map;

import com.etnet.client.StaticConst;
import com.etnet.ui.portfolio.defaultscreen.bean.StockInfo;

public class SetupSecurityInfo extends StockInfo {

    public static Map<String, String> formatMethodMap = new HashMap<String, String>();

    static {
        formatMethodMap.put(StaticConst.FIELDID_CODE, "formatCode");
        formatMethodMap.put(StaticConst.FIELDID_NAMETCHI, null);
        formatMethodMap.put(StaticConst.FIELDID_NAMEENG, null);
        formatMethodMap.put(StaticConst.FIELDID_NAMEENG, null);
        formatMethodMap.put("U_AveragePrice", "priceFormat,3");
        formatMethodMap.put("U_HoldingShares", "bigNumVolumeFormat");
        formatMethodMap.put("U_Cost", "bigNumVolumeFormat");
        formatMethodMap.put("U_HandingFee", "priceFormat,2");
        formatMethodMap.put("U_TransDate", null);
        formatMethodMap.put("U_Remarks", null);
    }

    public Map<String, String> getFormatMethodMap() {
        return formatMethodMap;
    }
}
