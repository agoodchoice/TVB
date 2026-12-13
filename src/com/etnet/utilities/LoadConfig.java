package com.etnet.utilities;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Map.Entry;

import com.etnet.ui.popup.PopupInfoStruct;

/**
 * It's for reading config file
 * 
 * @classname : LoadConfig.java
 * @author : Chris
 * @version :
 * @date : 2009-11-8
 */

public class LoadConfig {

    public static String readValue(String filePath, String key) {
        Properties props = new Properties();
        BufferedInputStream in = null;
        String value = null;
        try {
            in = new BufferedInputStream(LoadConfig.class.getClassLoader().getResourceAsStream("config/" + filePath));
            props.load(in);
            value = props.getProperty(key);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
        }
        return value;
    }

    public static Map<String, String> readValues(String filePath) {
        Properties prop = new Properties();
        BufferedInputStream in = null;
        String name = null;
        String value = null;
        Map<String, String> map = new HashMap<String, String>();
        try {
            in = new BufferedInputStream(LoadConfig.class.getClassLoader().getResourceAsStream(
                                                                                               "resource/config/"
                                                                                                       + filePath));
            prop.load(in);
            Set<String> nameSet = (Set) (prop.keySet());
            Iterator<String> iter = nameSet.iterator();
            while (iter.hasNext()) {
                name = (String) iter.next();
                value = prop.getProperty(name);
                // System.out.println("name = " + name + ", value = " + value);
                map.put(name, value);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
        }
        return map;
    }

    public static Map<Integer, String[]> readKeyIgnor(String filePath) {
        Properties prop = new Properties();
        BufferedInputStream in = null;
        String name = null;
        Integer intName = null;
        String value = null;
        Map<Integer, String[]> map = new HashMap<Integer, String[]>();
        try {
            in = new BufferedInputStream(LoadConfig.class.getClassLoader().getResourceAsStream(
                                                                                               "resource/config/"
                                                                                                       + filePath));
            prop.load(in);
            Set<String> nameSet = (Set) (prop.keySet());
            Iterator<String> iter = nameSet.iterator();
            while (iter.hasNext()) {
                name = iter.next();
                intName = Integer.parseInt(name);
                value = prop.getProperty(name);
                String[] keys = value.split(",");
                // System.out.println("name = " + name + ", value = " + value);
                map.put(intName, keys);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
        }
        return map;
    }

    public static Map<String, PopupInfoStruct> readKeyPadInfo(String filePath) {
        Properties prop = new Properties();
        BufferedInputStream in = null;
        String name = null;
        String value = null;
        Map<String, PopupInfoStruct> map = new HashMap<String, PopupInfoStruct>();
        try {
            in = new BufferedInputStream(LoadConfig.class.getClassLoader().getResourceAsStream(
                                                                                               "resource/config/"
                                                                                                       + filePath));
            prop.load(in);
            Set<String> nameSet = (Set) (prop.keySet());
            Iterator<String> iter = nameSet.iterator();
            while (iter.hasNext()) {
                name = iter.next();
                value = prop.getProperty(name);
                String[] keys = value.split("\\|");
                PopupInfoStruct infoStruct = new PopupInfoStruct();
                String tcString = keys[0];
                List<String> tcList = Arrays.asList(tcString.split("\\$"));
                infoStruct.setTcList(tcList);

                String scString = keys[1];
                List<String> scList = Arrays.asList(scString.split("\\$"));
                infoStruct.setScList(scList);

                String enString = keys[2];
                List<String> enList = Arrays.asList(enString.split("\\$"));
                infoStruct.setEnList(enList);
                // System.out.println("name = " + name + ", value = " + value);
                map.put(name, infoStruct);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
        }
        return map;
    }

    /** To change the String with "," to String[] format */
    public static Map<String, String[]> construct(Map<String, String> map) {
        Map<String, String[]> formatMap = new HashMap();
        Iterator<Entry<String, String>> iterator = map.entrySet().iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            Entry<String, String> entry = iterator.next();
            String key = entry.getKey();
            String value = entry.getValue();
            String[] values = value.split(",");
            formatMap.put(key, values);
        }
        return formatMap;
    }

    /** To change the String with "," to String[] format */
    public static Map<String, String[]> constructInverse(Map<String, String> map) {
        Map<String, String[]> formatMap = new HashMap();
        Iterator<Entry<String, String>> iterator = map.entrySet().iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            Entry<String, String> entry = iterator.next();
            String key = entry.getKey();
            String value = entry.getValue();
            String[] values = value.split(",");
            for (int j = 0; j < values.length; j++) {
                if (formatMap.get(values[j]) == null) {
                    formatMap.put(values[j], new String[] { key });
                } else {
                    String[] val = formatMap.get(values[j]);
                    String[] temp = new String[val.length + 1];
                    System.arraycopy(val, 0, temp, 0, val.length);
                    temp[val.length] = key;
                    formatMap.put(values[j], temp);
                }
            }
        }
        return formatMap;
    }

    public Map<String, List<String>> constructMap(Map<String, String> map) {
        Map<String, List<String>> formatMap = new HashMap<String, List<String>>();
        Iterator<String> iterator = map.keySet().iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            String realCode = iterator.next();
            String culCode = map.get(realCode);
            List<String> list = formatMap.get(culCode);
            if (list == null) {
                list = new ArrayList<String>();
                formatMap.put(culCode, list);
            }
            list.add(realCode);
        }
        return formatMap;
    }
}