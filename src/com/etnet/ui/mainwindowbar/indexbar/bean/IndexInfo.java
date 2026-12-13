package com.etnet.ui.mainwindowbar.indexbar.bean;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.etnet.client.StaticConst;
import com.etnet.storage.struct.fieldstruct.TurnoverCBBCStruct;
import com.etnet.storage.struct.fieldstruct.TurnoverWarrStruct;
import com.etnet.ui.comm.BaseStockInfo;

public class IndexInfo extends BaseStockInfo {
    public static Map<String, String> formatMethodMap = new HashMap<String, String>();

    public static Set<String> fieldIds = new HashSet<String>();
    static {
        fieldIds.add(StaticConst.FIELDID_CODE);
        fieldIds.add(StaticConst.FIELDID_NAMETCHI);
        fieldIds.add(StaticConst.FIELDID_NAMEENG);
        fieldIds.add(StaticConst.FIELDID_NOMINAL);
        fieldIds.add(StaticConst.FIELDID_CHANGE);
        fieldIds.add(StaticConst.FIELDID_PERCHANGE);
        fieldIds.add(StaticConst.FIELDID_TURNOVER);
        fieldIds.add(StaticConst.FIELDID_NOOFTRANSACTION);
        fieldIds.add(StaticConst.FIELDID_VOLUME);
        fieldIds.add(StaticConst.FIELDID_FUTURELASTQTY);
        fieldIds.add(StaticConst.FIELDID_PRICEUPDOWN);
        fieldIds.add(StaticConst.FIELDID_UNDERLYINGCBBCTURNOVER);
        fieldIds.add(StaticConst.FIELDID_UNDERLYINGWARTURNOVER);
        fieldIds.add("UNDERLYINGCBBCTURNOVER");
        fieldIds.add("UNDERLYINGWARTURNOVER");
        fieldIds.add("WARTURNOVERPERCENTMT");
        fieldIds.add("CBBCTURNOVERPERCENTMT");
        fieldIds.add(StaticConst.FIELDID_CLOSE); // Added by Rocky for calculation of Premium before 9:20 AM
        fieldIds.add(StaticConst.FIELDID_SHORTSELL);
        fieldIds.add(StaticConst.FIELDID_SHORTSELLPERCEN);

        formatMethodMap.put(StaticConst.FIELDID_CODE, "formatCode");
        formatMethodMap.put(StaticConst.FIELDID_NAMETCHI, null);
        formatMethodMap.put(StaticConst.FIELDID_NAMEENG, null);
        formatMethodMap.put(StaticConst.FIELDID_NOMINAL, "priceFormat,2");
        formatMethodMap.put(StaticConst.FIELDID_CHANGE, "priceFormatWithSignNoComma,2");
        formatMethodMap.put(StaticConst.FIELDID_PERCHANGE, "percentFormatWithSignEx,2");
        formatMethodMap.put(StaticConst.FIELDID_TURNOVER, "bigNumVolumeFormat");
        formatMethodMap.put(StaticConst.FIELDID_NOOFTRANSACTION, "bigNumVolumeFormat");
        formatMethodMap.put(StaticConst.FIELDID_VOLUME, "bigNumVolumeFormat");
        formatMethodMap.put("UNDERLYINGCBBCTURNOVER", "bigNumVolumeFormat");
        formatMethodMap.put("UNDERLYINGWARTURNOVER", "bigNumVolumeFormat");
        formatMethodMap.put("WARTURNOVERPERCENTMT", "percentFormatWithSign,2");
        formatMethodMap.put("CBBCTURNOVERPERCENTMT", "percentFormatWithSign,2");
        formatMethodMap.put(StaticConst.FIELDID_SHORTSELL, "bigNumVolumeFormat");
        formatMethodMap.put(StaticConst.FIELDID_SHORTSELLPERCEN, "percentFormatWithSign,2");
    }

    public void setValue(String key, Object value) {
        if (key != null && getFieldIds().contains(key) && value != null) {
            if (StaticConst.FIELDID_PERCHANGE.equals(key)) {
                if ("".equals(value)) {
                    value = "";
                } else {
                    value = (Double) value / 100;
                }
            } else if (StaticConst.FIELDID_UNDERLYINGWARTURNOVER.equals(key)) {
                TurnoverWarrStruct struct = (TurnoverWarrStruct) value;
                Long warturnover = struct.getAllTurnover();
                Long turnover = (Long) this.getValue(StaticConst.FIELDID_TURNOVER);
                this.setValue("UNDERLYINGWARTURNOVER", warturnover);
                if (warturnover != null && turnover != null) {
                    this.setValue("WARTURNOVERPERCENTMT", (double) warturnover / turnover);
                }
            } else if (StaticConst.FIELDID_UNDERLYINGCBBCTURNOVER.equals(key)) {
                TurnoverCBBCStruct struct = (TurnoverCBBCStruct) value;
                Long cbbcturnover = struct.getAllTurnover();
                Long turnover = (Long) this.getValue(StaticConst.FIELDID_TURNOVER);
                this.setValue("UNDERLYINGCBBCTURNOVER", cbbcturnover);
                if (cbbcturnover != null && turnover != null) {
                    this.setValue("CBBCTURNOVERPERCENTMT", (double) cbbcturnover / turnover);
                }
            } else if (StaticConst.FIELDID_TURNOVER.equals(key)) {
                TurnoverCBBCStruct struct = (TurnoverCBBCStruct) this
                        .getValue(StaticConst.FIELDID_UNDERLYINGCBBCTURNOVER);
                Long turnover = (Long) value;
                if (struct != null) {
                    Long cbbcturnover = struct.getAllTurnover();
                    if (cbbcturnover != null) {
                        this.setValue("CBBCTURNOVERPERCENTMT", (double) cbbcturnover / turnover);
                    }
                }
                TurnoverWarrStruct warstruct = (TurnoverWarrStruct) this
                        .getValue(StaticConst.FIELDID_UNDERLYINGWARTURNOVER);
                if (warstruct != null) {
                    Long warturnover = warstruct.getAllTurnover();
                    if (warturnover != null) {
                        this.setValue("WARTURNOVERPERCENTMT", (double) warturnover / turnover);
                    }
                }
            } else if (StaticConst.FIELDID_SHORTSELLPERCEN.equals(key)) {
                if ("".equals(value)) {
                    value = "";
                } else {
                    value = (Double) value / 100;
                }
            }

            String formatMethod = getFormatMethodMap().get(key);
            changedFieldSet.add(key);
            setValue(key, value, formatMethod);
        }
    }

    public Set<String> getFieldIds() {
        return fieldIds;
    }

    public Map<String, String> getFormatMethodMap() {
        return formatMethodMap;
    }
}
