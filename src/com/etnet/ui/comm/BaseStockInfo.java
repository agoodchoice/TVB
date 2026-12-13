package com.etnet.ui.comm;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.etnet.client.StaticConst;
import com.etnet.ui.translog.Util;

public class BaseStockInfo {
    private String code;

    protected Map<String, Object> fieldToValueMap = new HashMap<String, Object>();
    protected Set<String> changedFieldSet = new HashSet<String>();

    public void clearChangedField() {
        changedFieldSet.clear();
    }

    public void setNullValue(String key) {
        fieldToValueMap.put(key, null);
        fieldToValueMap.put("show_" + key, null);
    }

    public void setValue(String key, Object value) {
        if (key != null && getFieldIds().contains(key) && value != null) {
            if (StaticConst.FIELDID_CODE.equals(key)) {
                ;
            } else if (StaticConst.FIELDID_PERCHANGE.equals(key)) {
                value = (Double) value / 100;
            }
            String formatMethod = getFormatMethodMap().get(key);
            changedFieldSet.add(key);
            setValue(key, value, formatMethod);
        }
    }

    public boolean fieldChange(String field) {
        if (changedFieldSet.contains(field)) {
            return true;
        }
        return false;
    }

    public void setValue(String key, Object value, String formatMethod) {
        fieldToValueMap.put(key, value);
        if (formatMethod != null) {
            Object newValue = value;

            // handle clear screen feature's empty String case
            if ("".equals(value)) {
                newValue = "";
                fieldToValueMap.put("show_" + key, newValue);
                return;
            }

            if (formatMethod.equals("formatCode")) {
                newValue = Util.formatCode((String) value);
            } else if (formatMethod.equals("priceFormat,3")) {
                newValue = Util.priceFormat((Double) value, 3);
            } else if (formatMethod.equals("priceFormat,2")) {
                newValue = Util.priceFormat((Double) value, 2);
            } else if (formatMethod.equals("priceFormat,1")) {
                newValue = Util.priceFormat((Double) value, 1);
            } else if (formatMethod.equals("priceFormat,0")) {
                newValue = Util.priceFormat((Double) value, 0);
            } else if (formatMethod.equals("priceFormatEx,3")) {
                newValue = Util.priceFormat((Double) value, 3, Util.NORMALNEGATIVESIGN, false);
            } else if (formatMethod.equals("priceFormatEx,2")) {
                newValue = Util.priceFormat((Double) value, 2, Util.NORMALNEGATIVESIGN, false);
            } else if (formatMethod.equals("priceFormatEx,1")) {
                newValue = Util.priceFormat((Double) value, 1, Util.NORMALNEGATIVESIGN, false);
            } else if (formatMethod.equals("priceFormatEx,0")) {
                newValue = Util.priceFormat((Double) value, 0, Util.NORMALNEGATIVESIGN, false);
            } else if (formatMethod.equals("priceFormatWithOutSign,3")) {
                newValue = Util.priceFormat((Double) value, 3, Util.NONEGATIVESIGN, true);
            } else if (formatMethod.equals("priceFormatWithOutSign,2")) {
                newValue = Util.priceFormat((Double) value, 2, Util.NONEGATIVESIGN, true);
            } else if (formatMethod.equals("priceFormatWithOutSign,1")) {
                newValue = Util.priceFormat((Double) value, 1, Util.NONEGATIVESIGN, true);
            } else if (formatMethod.equals("priceFormatWithOutSign,0")) {
                newValue = Util.priceFormat((Double) value, 0, Util.NONEGATIVESIGN, true);
            } else if (formatMethod.equals("priceFormatWithSign,3")) {
                newValue = Util.priceFormat((Double) value, 3, Util.WITHNEGATIVESIGN, true);
            } else if (formatMethod.equals("priceFormatWithSign,2")) {
                newValue = Util.priceFormat((Double) value, 2, Util.WITHNEGATIVESIGN, true);
            } else if (formatMethod.equals("priceFormatWithSign,1")) {
                newValue = Util.priceFormat((Double) value, 1, Util.WITHNEGATIVESIGN, true);
            } else if (formatMethod.equals("priceFormatWithSign,0")) {
                newValue = Util.priceFormat((Double) value, 0, Util.WITHNEGATIVESIGN, true);
            } else if (formatMethod.equals("priceFormatWithSignNoComma,3")) {
                newValue = Util.priceFormat((Double) value, 3, Util.WITHNEGATIVESIGN, false);
            } else if (formatMethod.equals("priceFormatWithSignNoComma,2")) {
                newValue = Util.priceFormat((Double) value, 2, Util.WITHNEGATIVESIGN, false);
            } else if (formatMethod.equals("priceFormatWithSignNoComma,1")) {
                newValue = Util.priceFormat((Double) value, 1, Util.WITHNEGATIVESIGN, false);
            } else if (formatMethod.equals("priceFormatWithSignNoComma,0")) {
                newValue = Util.priceFormat((Double) value, 0, Util.WITHNEGATIVESIGN, false);
            } else if (formatMethod.equals("percentFormat,3")) {
                newValue = Util.percentFormat((Double) value, 3, false, false);
            } else if (formatMethod.equals("percentFormat,2")) {
                newValue = Util.percentFormat((Double) value, 2, false, false);
            } else if (formatMethod.equals("percentFormatEx,3")) {
                newValue = Util.percentFormat((Double) value, 3, true, false);
            } else if (formatMethod.equals("percentFormatEx,2")) {
                newValue = Util.percentFormat((Double) value, 2, true, false);
            } else if (formatMethod.equals("percentFormatWithSign,3")) {
                newValue = Util.percentFormat((Double) value, 3, false, true);
            } else if (formatMethod.equals("percentFormatWithSign,2")) {
                newValue = Util.percentFormat((Double) value, 2, false, true);
            } else if (formatMethod.equals("percentFormatWithSignEx,3")) {
                newValue = Util.percentFormat((Double) value, 3, true, true);
            } else if (formatMethod.equals("percentFormatWithSignEx,2")) {
                newValue = Util.percentFormat((Double) value, 2, true, true);
            } else if (formatMethod.equals("bigNumVolumeFormat")) {
                if (value instanceof Double)
                    newValue = Util.bigNumVolumeFormat(Util.toLong((Double) value));
                else if (value instanceof Long)
                    newValue = Util.bigNumVolumeFormat((Long) value);
            } else if (formatMethod.equals("+bigNumVolumeFormat")) {
                if (value instanceof Double) {
                    newValue = Util.plusBigNumVolumeFormat(Util.toLong((Double) value));
                } else if (value instanceof Long) {
                    newValue = Util.plusBigNumVolumeFormat((Long) value);
                }
            } else if (formatMethod.equals("bigNumVolumeFormatEx")) {
                if (value instanceof Double) {
                    newValue = Util.bigNumVolumeFormatEx(Util.toLong((Double) value));
                } else if (value instanceof Long) {
                    newValue = Util.plusBigNumVolumeFormat((Long) value);
                }
            } else if (formatMethod.equals("toLong")) {
                newValue = Util.toString(value);
            }
            fieldToValueMap.put("show_" + key, newValue);
        } else {
            fieldToValueMap.put("show_" + key, value);
        }
    }

    public void valueFormat(String preStr, String key, Object value) {
        ;
    }

    public static Map<String, String> formatMethodMap = new HashMap<String, String>();

    public static Set<String> fieldIds = new HashSet<String>();
    static {
        fieldIds.add(StaticConst.FIELDID_CODE);
        fieldIds.add(StaticConst.FIELDID_NAMETCHI);
        fieldIds.add(StaticConst.FIELDID_NAMEENG);
        fieldIds.add(StaticConst.FIELDID_NAMESCHI);
        fieldIds.add(StaticConst.FIELDID_NOMINAL);
        fieldIds.add(StaticConst.FIELDID_CHANGE);
        fieldIds.add(StaticConst.FIELDID_PERCHANGE);
        fieldIds.add(StaticConst.FIELDID_TURNOVER);
        fieldIds.add(StaticConst.FIELDID_NOOFTRANSACTION);
        fieldIds.add(StaticConst.FIELDID_VOLUME);

        formatMethodMap.put(StaticConst.FIELDID_CODE, "formatCode");
        formatMethodMap.put(StaticConst.FIELDID_NAMETCHI, null);
        formatMethodMap.put(StaticConst.FIELDID_NAMEENG, null);
        formatMethodMap.put(StaticConst.FIELDID_NOMINAL, "priceFormat,3");
        formatMethodMap.put(StaticConst.FIELDID_CHANGE, "priceFormat,3");
        formatMethodMap.put(StaticConst.FIELDID_PERCHANGE, "percentFormatWithSign,3");
        formatMethodMap.put(StaticConst.FIELDID_TURNOVER, "bigNumVolumeFormat");
        formatMethodMap.put(StaticConst.FIELDID_NOOFTRANSACTION, "bigNumVolumeFormat");
        formatMethodMap.put(StaticConst.FIELDID_VOLUME, "bigNumVolumeFormat");
    }

    public Object getValue(String key) {
        return fieldToValueMap.get(key);
    }

    public Object getShowValue(String key) {
        return fieldToValueMap.get("show_" + key);
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
        setValue(StaticConst.FIELDID_CODE, code);
    }

    public Set<String> getFieldIds() {
        return fieldIds;
    }

    public Map<String, String> getFormatMethodMap() {
        return formatMethodMap;
    }
}
