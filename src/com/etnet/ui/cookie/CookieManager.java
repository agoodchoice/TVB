package com.etnet.ui.cookie;

import java.applet.Applet;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.resource.Resource;
import com.etnet.ui.chart.tvchart.TVFileUtil;
import com.etnet.ui.jsUtil.JSHandler;
import com.etnet.utilities.StringUtil;

public class CookieManager {
    private static final String COOKIE_KEY = "IQCookie" + "_" + IQClient.USER;
    private static final String COOKIE_KEY_4ALL_USERS = "IQCookie" + "_" + "ALL_USERS";
    private static final int cookieVer = 1;
    private static int cookieVerInLocalPC = 0;
    private static final String COOKIE_VER = "VER";
    
    private static final String ETNET_IMAGE_SCALE_FACTOR = "SCL"; // Scale
    // Scale factor = 100% for Both TV2 and TV1 max =9, min = 0.01 or 0
    // cookie4EtnetImageSacleFactor= TV2_Scale*100 + TV1_Scale. 
    // TV1_Scale1=0 means no image. TV1_Scale=100 means 100% ,no scale. 
    public static int  cookie4EtnetImageSacleFactor = 100 * 1000 + 100;
    
    private static final Applet APPLET = IQClient.getInstance();
    private static Map<String, String> cookieMap = new HashMap<String, String>();
    
    
    private static boolean isDebug = false;

    public static double getScaleRation4TV1() {
    	return (cookie4EtnetImageSacleFactor % 1000) / 100.00;
    }

    public static double getScaleRation4TV2() {
    	return (cookie4EtnetImageSacleFactor / 1000) / 100.00;
    }
    
    public static boolean writeCookies(String key, String value) {
        if ((key == null) || (key.trim().equals("")) || (value == null) || (value.trim().equals(""))) {
            return false;
        }

        boolean result = false;
        try {
            result = JSHandler.callJS(APPLET, "writeCookie", new String[] { key, value });
            // System.out.println("[writeCookie] key = " + key + ", value = " + value);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    public static boolean writeCookies(String key, Map<String, String> map) {
        if (CookieManager.isDebug) {
            saveCookieToFile(cookieConfigFile, map, COOKIE_KEY);
        }
        return writeCookies(key, convertMapToStr(map));
    }

    public static String readCookies(String key) {
        Object value = null;

        String flag = ResManager.getInstance().getSystemCfg("CookieDebug");

        if ((flag != null) && (flag.equalsIgnoreCase("true"))) {
            CookieManager.isDebug = true;
        }

        if (CookieManager.isDebug) {
        	readCookieFromFile(cookieConfigFile, cookieMap, COOKIE_KEY);
        }

        try {
            value = JSHandler.callJSWithRtnVal(APPLET, "readCookie", new String[] { key });
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return (value == null) ? null : value.toString();
    }

    public static String convertMapToStr(Map map) {
        String value = "";
        if (map != null) {
            Set keySet = map.keySet();
            Iterator iter = keySet.iterator();
            String tempKey = null;
            String tempValue = null;
            while (iter.hasNext()) {
                tempKey = (String) iter.next();
                tempValue = (String) map.get(tempKey);
                if ((tempKey != null) && (!tempKey.trim().equals("")) && (tempValue != null)
                        && (!tempValue.trim().equals(""))) {
                    // value = value + ";" + tempKey + "=" + tempValue;
                    if ((value == null) || (value.trim().equals(""))) {
                        value = (tempKey + "=" + tempValue);
                    } else {
                        value = value + ", " + (tempKey + "=" + tempValue);
                    }
                }
            }
        }
        // System.out.println("[" + CookieManager.class.getSimpleName() + "] convertMapToStr, value=" + value);
        return value;
    }

    private static void convertStrToMap(String str, Map<String, String> cookieMap) {
        if ((str != null) && (!str.trim().equals(""))) {
            String[] entrys = null;
            try {
                entrys = StringUtil.buildCsvArray(str);
            } catch (Exception e) {
                entrys = null;
                e.printStackTrace();
            }

            if ((entrys != null) && (entrys.length > 0)) {
                int pos = 0;
                for (String entry : entrys) {
                    pos = entry.indexOf('=');
                    cookieMap.put(entry.substring(0, pos), entry.substring(pos + 1));
                }
            }

            Iterator it = cookieMap.entrySet().iterator();
            Map.Entry<String, String> entry = null;
            String key = null;
            String value = null;
            while (it.hasNext()) {
                entry = (Map.Entry) it.next();
                key = entry.getKey();
                value = entry.getValue();
                // System.out.println("[" + CookieManager.class.getSimpleName() + "] convertStrToMap, key=" + key +
                // ", value=" + value);
            }
        }
    }

    public static String getValue(String key) {
        return cookieMap.get(key);
    }

    public static void setValue(String key, String value) {
        cookieMap.put(key, value);
    }

    public static void removeValue(String key) {
        cookieMap.remove(key);
    }

    // To disable some cookies, such as language, according to parameter/config
    public static void disableSomeCookies() {

        // System.err.println("IQClient.disableCookieCategory=" + IQClient.disableCookieCategory);

        // remove cookie of language
        if ((Parameters.disableCookieCategory & 0x01) != 0) {
            cookieMap.remove(StaticConst.COOKIE_SETUP_LANG);
            // System.err.println("IQClient.disableCookieCategory=" + IQClient.disableCookieCategory
            // +"\t COOKIE_SETUP_LANG is disabled!");
        }

        // remove cookie of Color style or theme
        if ((Parameters.disableCookieCategory & 0x02) != 0) {
            cookieMap.remove(StaticConst.COOKIE_SETUP_THEME);
        }

        // remove cookie of up/down arrow style
        if ((Parameters.disableCookieCategory & 0x04) != 0) {
            cookieMap.remove(StaticConst.COOKIE_SETUP_ARROW);
        }
        
        cookieMap.remove(ETNET_IMAGE_SCALE_FACTOR);
    }

    public static void saveCookies() {

        CookieManager.setValue(COOKIE_VER, Integer.toString(cookieVer));
        CookieManager.setValue(ETNET_IMAGE_SCALE_FACTOR, Integer.toString(CookieManager.cookie4EtnetImageSacleFactor));

        
        disableSomeCookies();// Added by Rocky to disable some cookies, such as language, according to parameter/config
        CookieManager.writeCookies(CookieManager.COOKIE_KEY, cookieMap);
        
        Map<String, String> cookieMap4ChartLogoScale = new HashMap<String, String>();
        cookieMap4ChartLogoScale.put(ETNET_IMAGE_SCALE_FACTOR, Integer.toString(CookieManager.cookie4EtnetImageSacleFactor));
        saveCookieToFile(tvSacleRatio4LogoFile,cookieMap4ChartLogoScale, COOKIE_KEY_4ALL_USERS);
    }
    

    
    public static void readCookies() {

        // System.err.println("==================readCookies is called!!!!!");

        String str = CookieManager.readCookies(CookieManager.COOKIE_KEY);
        // System.out.println("[" + CookieManager.class.getSimpleName() + "] readCookies, value=" + str);
        CookieManager.convertStrToMap(str, cookieMap);

        cookieMap.remove("MutiQuoteScreen.Layout01_P1C");
        cookieMap.remove("MutiQuoteScreen.Layout01_P2C");
        cookieMap.remove("MutiQuoteScreen.Layout01_P3C");
        cookieMap.remove("MutiQuoteScreen.Layout01_P4C");

        disableSomeCookies();

        try {
            String ver = CookieManager.getValue(COOKIE_VER);
            if (ver != null && !ver.equals("")) {
                cookieVerInLocalPC = Integer.parseInt(ver);
            } else {
                cookieVerInLocalPC = 0;
            }
            
        } catch (NumberFormatException e) {
            cookieVerInLocalPC = 0;
        }
        
        readCookieFromFile(tvSacleRatio4LogoFile, cookieMap, COOKIE_KEY_4ALL_USERS); 
        
        try {
            String sacle = CookieManager.getValue(ETNET_IMAGE_SCALE_FACTOR);
            if (sacle != null && !sacle.equals("")) {
            	CookieManager.cookie4EtnetImageSacleFactor = Integer.parseInt(sacle);
            } else {
            	CookieManager.cookie4EtnetImageSacleFactor = 100 * 1000 + 100; 
            }
            
        } catch (NumberFormatException e) {
        	CookieManager.cookie4EtnetImageSacleFactor = 100 * 1000 + 100;   
        }
        // System.err.println("cookieVerInLocalPC=" + cookieVerInLocalPC);
      //CookieManager.setValue(ETNET_IMAGE_SCALE_FACTOR, Integer.toString(CookieManager.cookie4EtnetImageSacleFactor));
    }

    /**************************************************************************/
    
    private static final String IQ_SAVE_BASE_PATH = System.getProperty("user.home") + File.separator + "IQ"
            + File.separator;
    
    private static final String cookieConfigFile =  IQ_SAVE_BASE_PATH+ "IQCookie.properties";

    private static final String tvSacleRatio4LogoFile = IQ_SAVE_BASE_PATH + "tvSacleRatio4Logo.setting";

    public static void readCookieFromFile(String configFile, Map<String, String> cookieMap, String COOKIE_KEY) {
        Properties prop = new Properties();
        File config = new File(configFile);
        if (!config.exists()) {
            // System.out.println("config file \"IQCookie.properties\" is not exist !");
            // System.out.println("begin creating  \"IQCookie.properties\" ...");
            try {
                config.createNewFile();
            } catch (IOException e) {
                System.out.println("creating " + configFile +" failed !");
                e.printStackTrace();
            }
        }

        try {
            InputStream in = new FileInputStream(configFile);
            prop.load(in);
            String value = prop.getProperty(COOKIE_KEY);
            CookieManager.convertStrToMap(value, cookieMap);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void saveCookieToFile(String configFile,  Map<String, String> cookieMap, String COOKIE_KEY) {
        Properties prop = new Properties();
        try {
            InputStream in = new FileInputStream(configFile);
            prop.load(in);
            OutputStream fos = new FileOutputStream(configFile);
            prop.setProperty(COOKIE_KEY, convertMapToStr(cookieMap));
            prop.store(fos, " This is a cookie emulate file for IQ ");

            in.close();
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    /**************************************************************************/
}
