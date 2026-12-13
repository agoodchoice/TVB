package com.etnet.ui.mutiquote.temp;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import com.etnet.client.StaticConst;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.PluginScreen;
import com.etnet.ui.portfolio.multiQuotePortfolio.MultiPortfolioScreen;

public class PortfolioScreenBuilder {
    public static Map<String, String> mutiPortMap = new HashMap<String, String>();

    static {
        String cookie = CookieManager.getValue(StaticConst.COOKIE_MUTI_PORTFOLIO);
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
                mutiPortMap.put(key, value);
            }
        }
    }

    public static PluginScreen buildPluginScreen(IQViewPort viewPort) {
        PluginScreen screen = null;
        int viewType = viewPort.getViewType();
        int position = viewPort.getPosition();
        IQViewPortControlBar bar = viewPort.getIQViewPortControlBar();
        // switch (viewType) {
        // case IQViewPort.HORIZONTAL_VIEW_PORT: {
        // screen = new PortfolioScreen(bar);
        // break;
        // }
        // case IQViewPort.VERTICAL_VIEW_PORT: {
        // screen = new PortfolioScreen(bar);
        // break;
        // }
        // case IQViewPort.QUARTER_VIEW_PORT: {
        // screen = new PortfolioScreen(bar);
        // break;
        // }
        // default: {
        // break;
        // }
        // }
        screen = new MultiPortfolioScreen(bar, position, viewType);
        return screen;

    }

    public static void updateMutiPortMap(String key, String value) {
        mutiPortMap.put(key, value);
        String cookie = getCookieString(mutiPortMap);
        // System.out.println("MutiPortfolio : " + cookie);
        CookieManager.setValue(StaticConst.COOKIE_MUTI_PORTFOLIO, cookie);
    }

    private static String getCookieString(Map<String, String> map) {
        StringBuilder sb = new StringBuilder();
        Iterator<String> iterator = mutiPortMap.keySet().iterator();

        for (int i = 0; iterator.hasNext(); i++) {
            String key = iterator.next();
            String value = mutiPortMap.get(key);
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
