package com.etnet.ui.mutiquote.temp;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import com.etnet.client.StaticConst;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.futures.multQuoteFutures.MultiFutureScreen;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.PluginScreen;

public class FutureScreenBuilder {
    public static Map<String, String> mutiFutMap = new HashMap<String, String>();
    static {
        String cookie = CookieManager.getValue(StaticConst.COOKIE_MUTI_FUTURE);
        constructMap(cookie);
    }

    protected static void constructMap(String cookie) {
        if (cookie == null || cookie.trim().equals("")) {
            return;
        } else {
            String[] values = cookie.split("\\$");
            for (int i = 0; i < values.length; i++) {
                String key = values[i].split("\\|")[0];
                String value = values[i].split("\\|")[1];
                mutiFutMap.put(key, value);
            }
        }
    }

    public static PluginScreen buildPluginScreen(IQViewPort viewPort) {
        PluginScreen screen = null;
        int viewType = viewPort.getViewType();
        int position = viewPort.getPosition();
        IQViewPortControlBar bar = viewPort.getIQViewPortControlBar();
        screen = new MultiFutureScreen(bar, position, viewType);
        return screen;
    }

    public static void updateMutiFutMap(String key, String value) {
        mutiFutMap.put(key, value);
        String cookie = getCookieString(mutiFutMap);
        // System.out.println("MutiFutture : " + cookie);
        CookieManager.setValue(StaticConst.COOKIE_MUTI_FUTURE, cookie);
    }

    private static String getCookieString(Map<String, String> map) {
        StringBuilder sb = new StringBuilder();
        Iterator<String> iterator = mutiFutMap.keySet().iterator();

        for (int i = 0; iterator.hasNext(); i++) {
            String key = iterator.next();
            String value = mutiFutMap.get(key);
            sb.append(key);
            sb.append("|");
            sb.append(value);
            sb.append("$");
        }
        if (sb.length() != 0) {
            sb.deleteCharAt(sb.length() - 1);
        }

        return sb.toString();
    }

}
