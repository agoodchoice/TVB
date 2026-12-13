package com.etnet.ui.chart;

import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import com.etnet.ui.cookie.CookieManager;

public class ChartCookieHelper {
    private static final String TrueStrValue = "1";
    private static final String FalseStrValue = "0";
    private static final String NullStrValue = "";

    public static String getString(String key, String defaultValue) {
        String result = getString(key);
        if (result != null) {
            return result;
        }
        return defaultValue;
    }

    public static String getString(String key) {
        return CookieManager.getValue(key);
    }

    public static Color getColor(String key, Color defaultValue) {
        Color result = getColor(key);
        if (result != null) {
            return result;
        }
        return defaultValue;
    }

    public static Color getColor(String key) {
        String strValue = CookieManager.getValue(key);
        Integer colorValue = parseInteger(strValue);
        if (colorValue == null) {
            return null;
        }
        return new Color(colorValue.intValue());
    }

    public static Integer getInteger(String key) {
        String strValue = CookieManager.getValue(key);
        return parseInteger(strValue);
    }

    public static int getInt(String key, int defaultValue) {
        Integer result = getInteger(key);
        if (result != null) {
            return result.intValue();
        }
        return defaultValue;
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        Boolean result = getBoolean(key);
        if (result != null) {
            return result.booleanValue();
        }
        return defaultValue;
    }

    public static Boolean getBoolean(String key) {
        String strValue = CookieManager.getValue(key);
        return parseBoolean(strValue);
    }

    public static void setValue(String key, String value) {
        CookieManager.setValue(key, value);
    }

    public static void setValue(String key, Color value) {
        if (value == null) {
            setNull(key);
            return;
        }
        setValue(key, value.getRGB());
    }

    public static void setValue(String key, boolean value) {
        if (value) {
            CookieManager.setValue(key, TrueStrValue);
        } else {
            CookieManager.setValue(key, FalseStrValue);
        }
    }

    public static void setValue(String key, int value) {
        CookieManager.setValue(key, String.valueOf(value));
    }

    public static void setNull(String key) {
        CookieManager.setValue(key, NullStrValue);
    }

    public static boolean isEmpty(String str) {
        return str == null || str.trim().length() == 0;
    }

    public static Integer parseInteger(String strValue) {
        if (isEmpty(strValue)) {
            return null;
        }
        try {
            return Integer.parseInt(strValue);
        } catch (Exception e) {
            return null;
        }
    }

    public static Color parseColor(String strValue) {
        Integer rgbValue = parseInteger(strValue);
        if (rgbValue != null) {
            return new Color(rgbValue.intValue());
        }
        return null;
    }

    public static Boolean parseBoolean(String strValue) {
        if (TrueStrValue.equals(strValue)) {
            return Boolean.TRUE;
        } else if (FalseStrValue.equals(strValue)) {
            return Boolean.FALSE;
        }
        return null;
    }

    // -------------------- Some method for full process----------------------

    /**
     * @param assignStr
     *            : the delimiting regular expression
     * @param separator
     *            : the delimiting regular expression
     * @Note: assignStr and separator both be used for String.split() parameter.
     */
    public static Map<String, String> convertStrToStrMap(String keyValueStr, String assignStr, String separator) {
        if (keyValueStr == null) {
            return null;
        }
        Map<String, String> result = new HashMap<String, String>();
        String[] keyValues = keyValueStr.split(separator);
        String keyValue = null;
        String[] keyAndValue = null;
        for (int i = 0; i < keyValues.length; i++) {
            keyValue = keyValues[i];
            if (isEmpty(keyValue)) {
                continue;
            }
            keyAndValue = keyValue.split(assignStr, 2);
            if (keyAndValue != null && keyAndValue.length == 2) {
                keyAndValue[0] = keyAndValue[0].trim();
                if (!isEmpty(keyAndValue[0])) {
                    result.put(keyAndValue[0], keyAndValue[1]);
                }
            }
        }
        return result;
    }

    public static String convertStrMapToStr(Map<String, String> map, String assignStr, String separator) {
        StringBuffer value = new StringBuffer();
        if (map != null) {
            Iterator<Entry<String, String>> entrys = map.entrySet().iterator();
            if (entrys.hasNext()) {
                Entry<String, String> entry = entrys.next();
                value.append(entry.getKey()).append(assignStr).append(parseString(entry.getValue()));
            }
            while (entrys.hasNext()) {
                Entry<String, String> entry = entrys.next();
                value.append(separator).append(entry.getKey()).append(assignStr).append(entry.getValue());
            }
        }
        return value.toString();
    }

    public static String parseString(Object value) {
        if (value == null) {
            return NullStrValue;
        }
        if (value instanceof String) {
            return (String) value;
        }
        if (value instanceof Boolean) {
            return parseBooleanToString((Boolean) value);
        }
        if (value instanceof Integer) {
            return parseIntegerToString((Integer) value);
        }
        if (value instanceof Color) {
            return parseColorToString((Color) value);
        }
        return String.valueOf(value);
    }

    private static String parseColorToString(Color value) {
        if (value == null) {
            return NullStrValue;
        }
        return String.valueOf(value.getRGB());
    }

    private static String parseIntegerToString(Integer value) {
        if (value == null) {
            return NullStrValue;
        }
        return String.valueOf(value);
    }

    private static String parseBooleanToString(Boolean value) {
        if (Boolean.TRUE.equals(value)) {
            return TrueStrValue;
        }
        if (Boolean.FALSE.equals(value)) {
            return FalseStrValue;
        }
        return NullStrValue;
    }

    public static boolean getBoolean(String key, Map<String, String> keyStrValueMap, boolean defaultValue) {
        Boolean result = parseBoolean(keyStrValueMap.get(key));
        if (result != null) {
            return result.booleanValue();
        }
        return defaultValue;
    }

    public static String getString(String key, Map<String, String> keyStrValueMap, String defaultValue) {
        String result = keyStrValueMap.get(key);
        if (!isEmpty(result)) {
            return result;
        }
        return defaultValue;
    }

    public static int getInt(String key, Map<String, String> keyStrValueMap, int defaultValue) {
        Integer result = parseInteger(keyStrValueMap.get(key));
        if (result != null) {
            return result.intValue();
        }
        return defaultValue;
    }

    // public static void main(String[] args) {
    // testConvertMethod();
    // }
    //    
    // public static void testConvertMethod() {
    // String str =
    // "s(&eq3)0(&sp3)a1(&eq3)0(&sp3)m1(&eq3)0(&sp3)a2(&eq3)0(&sp3)m2(&eq3)0(&sp3)a3(&eq3)0(&sp3)m3(&eq3)0(&sp3)a4(&eq3)0";
    // System.out.println(str);
    // Map<String, String> result1 = convertStrToStrMap(str, "\\(&eq3\\)", "\\(&sp3\\)");
    // System.out.println(result1);
    // String str2 = convertStrMapToStr(result1, "(&eq3)", "(&sp3)");
    // System.out.println(str2);
    // }
}
