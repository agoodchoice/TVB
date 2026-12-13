package com.etnet.ui.mutiquote.temp;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import com.etnet.client.StaticConst;
import com.etnet.newsscreen.mutinews.HoriNewsScreen;
import com.etnet.newsscreen.mutinews.QuarterNewsScreen;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.PluginScreen;

public class NewsScreenBuilder {
    public final static int RELATED_NEWS = 0;
    public final static int CHI_NEWS = 1;
    public final static int ENG_NEWS = 2;
    public static Map<String, String> mutiNewsMap = new HashMap<String, String>();
    static {
        String cookie = CookieManager.getValue(StaticConst.COOKIE_MUTI_NEWS);
        constructMap(cookie);
    }

    protected static void constructMap(String cookie) {
        // System.out.println("In NewsScreenBuilder, constructMap()");
        if (cookie == null || cookie.trim().equals("")) {
            return;
        } else {
            String[] values = cookie.split("\\$");
            for (int i = 0; i < values.length; i++) {
                String key = values[i].split("\\|")[0];
                String value = values[i].split("\\|")[1];
                mutiNewsMap.put(key, value);
            }
        }
    }

    public static void updateMutiFutMap(String key, String value) {
        mutiNewsMap.put(key, value);
        // System.out.println("In NewsScreenBuilder, updateMutiFutMap(): key="+key+" and value="+value);
        String cookie = getCookieString(mutiNewsMap);
        // System.out.println("MutiNews : " + cookie);
        CookieManager.setValue(StaticConst.COOKIE_MUTI_NEWS, cookie);
    }

    private static String getCookieString(Map<String, String> map) {
        StringBuilder sb = new StringBuilder();
        Iterator<String> iterator = mutiNewsMap.keySet().iterator();

        for (int i = 0; iterator.hasNext(); i++) {
            String key = iterator.next();
            String value = mutiNewsMap.get(key);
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

    public static PluginScreen buildPluginScreen(IQViewPort viewPort) {
        PluginScreen screen = null;
        int viewType = viewPort.getViewType();
        int position = viewPort.getPosition();
        IQViewPortControlBar bar = viewPort.getIQViewPortControlBar();
        switch (viewType) {
        case IQViewPort.HORIZONTAL_VIEW_PORT: {
            screen = new HoriNewsScreen(bar, position, viewType, true);
            break;
        }
        case IQViewPort.QUARTER_VIEW_PORT: {
            screen = new QuarterNewsScreen(bar, position, viewType, true);
            break;
        }
        default: {
            break;
        }
        }
        return screen;
    }
}
